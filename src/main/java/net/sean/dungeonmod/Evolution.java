package net.sean.dungeonmod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Weapons that grow with use. What you do with one is counted on that very item, and once it has done enough, the blacksmith
 * can turn it into one of its paths for good. Its rarity, rolled stats and reforge stay. To add one: a line in ALL.
 */
public record Evolution(Item item, Map<String, Integer> needs, List<Path> paths) {
	public record Path(String id, String name, String icon, StatBlock stats, String perk) {
		public List<String> lines() {
			return Upgrade.lines(stats, perk);
		}
	}

	/** What can be counted, and how it reads. */
	public static final Map<String, String> COUNTS = new LinkedHashMap<>();

	static {
		COUNTS.put("hits", "Hits");
		COUNTS.put("kills", "Kills");
		COUNTS.put("crits", "Critical hits");
		COUNTS.put("damage", "Damage dealt");
		COUNTS.put("bosses", "Bosses defeated");
		COUNTS.put("runs", "Dungeons cleared");
	}

	public static final List<Evolution> ALL = List.of(
			new Evolution(ModItems.TRAINING_BOW, Map.of("hits", 500, "kills", 50, "crits", 100), List.of(
					new Path("splinterbow", "Splinterbow", "arrows", StatBlock.of(Stat.CRIT_CHANCE, 5), "splinter"),
					new Path("wardens_bow", "Watcher's Bow", "eye", StatBlock.of(Stat.LONGSHOT, 15), "patience"))),
			new Evolution(ModItems.BERSERKER_AXE, Map.of("kills", 80, "damage", 40000), List.of(
					new Path("gorefeast", "Gorefeast", "drop", StatBlock.of(Stat.ATTACK_POWER, 8), "gorefeast"),
					new Path("bulwark", "Bulwark", "shield", StatBlock.of(Stat.MAX_HEALTH, 20), "bulwark"))),
			new Evolution(ModItems.TRAINING_STAFF, Map.of("hits", 400, "kills", 60), List.of(
					new Path("wellspring", "Wellspring Staff", "drop", StatBlock.of(Stat.MANA_REGEN, 1), "wellspring"),
					new Path("stormglass", "Shatterglass Staff", "zap", StatBlock.of(Stat.ARCANA, 10), "shockburst"))),
			new Evolution(ModItems.UNBURIED_GREATSWORD, Map.of("bosses", 5, "runs", 3), List.of(
					new Path("kingsfall", "Kingsfall", "sword", StatBlock.of(Stat.ATTACK_POWER, 15, Stat.BLOODLUST, 25), "finisher"),
					new Path("oathkeeper", "Oathkeeper", "shield", StatBlock.of(Stat.DEFENSE, 20), "bulwark"))));

	private static final class Pending {
		ItemStack stack = ItemStack.EMPTY;
		final Map<String, Integer> counts = new HashMap<>();
		float damage;
	}

	/** Kept aside while fighting, because every change to an item makes your hand put it away and take it out again. */
	private static final Map<Hero, Pending> PENDING = new WeakHashMap<>();

	public static Evolution of(ItemStack stack) {
		return stack.isEmpty() ? null : ALL.stream().filter(evolution -> stack.is(evolution.item)).findFirst().orElse(null);
	}

	/** The path this one took, or null. */
	public static Path taken(ItemStack stack) {
		Evolution evolution = of(stack);
		String id = stack.getOrDefault(Gear.PATH, "");
		return evolution == null || id.isEmpty() ? null : evolution.paths.stream().filter(path -> path.id.equals(id)).findFirst().orElse(null);
	}

	public int need(String count) {
		return Math.max(1, Math.round(needs.getOrDefault(count, 0) * Config.get().evolution.effort));
	}

	public static int done(ItemStack stack, String count) {
		return stack.getOrDefault(Gear.GROWTH, Map.<String, Integer>of()).getOrDefault(count, 0);
	}

	public boolean isReady(ItemStack stack) {
		return taken(stack) == null && needs.keySet().stream().allMatch(count -> done(stack, count) >= need(count));
	}

	// ---- Counting ----

	private static Pending pending(Hero hero) {
		ItemStack held = hero.player.getMainHandItem();
		Evolution evolution = of(held);
		if (evolution == null || taken(held) != null || !Dungeon.isFighting(hero.player)) {
			return null;
		}
		Pending pending = PENDING.computeIfAbsent(hero, key -> new Pending());
		if (pending.stack != held) {
			settle(hero);
			pending.stack = held;
		}
		return pending;
	}

	/** Only enemies the dungeon put there count, so nobody can farm what a boss keeps calling. */
	static void hit(Hero hero, Mob mob, Hit hit, float damage, boolean crit) {
		Pending pending = Dungeon.counts(mob) && !hit.proc ? pending(hero) : null;
		if (pending != null) {
			pending.counts.merge("hits", 1, Integer::sum);
			pending.damage += damage;
			if (crit) {
				pending.counts.merge("crits", 1, Integer::sum);
			}
		}
	}

	static void add(Hero hero, String count) {
		Pending pending = pending(hero);
		if (pending != null) {
			pending.counts.merge(count, 1, Integer::sum);
		}
	}

	/** Writes what was counted onto the weapon. */
	static void settle(Hero hero) {
		Pending pending = PENDING.get(hero);
		if (pending == null || pending.stack.isEmpty() || pending.counts.isEmpty() && pending.damage < 1) {
			return;
		}
		Evolution evolution = of(pending.stack);
		pending.counts.put("damage", (int) pending.damage);
		if (evolution != null && taken(pending.stack) == null) {
			boolean before = evolution.isReady(pending.stack);
			Map<String, Integer> now = new HashMap<>(pending.stack.getOrDefault(Gear.GROWTH, Map.<String, Integer>of()));
			evolution.needs.keySet().forEach(count -> now.put(count, Math.min(evolution.need(count), now.getOrDefault(count, 0) + pending.counts.getOrDefault(count, 0))));
			pending.stack.set(Gear.GROWTH, now);
			if (!before && evolution.isReady(pending.stack)) {
				Net.tell(hero.player, "notice", "Your " + pending.stack.getHoverName().getString() + " can evolve|Bring it to the blacksmith");
			}
		}
		pending.counts.clear();
		pending.damage = 0;
	}

	/** which is the inventory slot, then the path: 3:bulwark */
	static void evolve(Hero hero, String which) {
		String[] parts = which.split(":");
		if (parts.length != 2 || !Smith.isOpenFor(hero)) {
			return;
		}
		ItemStack stack = Smith.stack(hero.player, parts[0]);
		Evolution evolution = of(stack);
		Path path = evolution == null ? null : evolution.paths.stream().filter(one -> one.id.equals(parts[1])).findFirst().orElse(null);
		if (path == null || !evolution.isReady(stack)) {
			return;
		}
		stack.set(Gear.PATH, path.id);
		stack.remove(Gear.GROWTH);
		Gear.Weapon weapon = stack.get(Gear.WEAPON);
		stack.set(Gear.WEAPON, weapon.withDamage(Math.round(weapon.damage() * Config.get().evolution.attack)));
		hero.save();
		hero.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8F, 1.1F);
		hero.sound(SoundEvents.ANVIL_USE, 0.6F, 0.7F);
		hero.world().sendParticles(net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING, hero.player.getX(), hero.player.getY() + 1.2, hero.player.getZ(), 50, 0.5, 0.6, 0.5, 0.3);
		Net.tell(hero.player, "notice", path.name + "|Your weapon evolved");
	}
}
