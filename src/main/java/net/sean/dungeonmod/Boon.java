package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.RandomSource;

/**
 * An upgrade that lasts one dungeon. Players pick one of three from their own pool, or walk over a shard that helps the whole
 * party. hero is the class it's for, or null for anyone. level is the class level that unlocks it and floor the floor.
 * tag is what it builds on: ones with the same tag work together, and the screen says so. Change them here.
 */
public record Boon(String id, String name, String icon, Rarity rarity, HeroClass hero, StatBlock stats, String perk, String tag, int level, int floor) {
	private static final Rarity COMMON = Rarity.COMMON, UNCOMMON = Rarity.UNCOMMON, RARE = Rarity.RARE,
			EPIC = Rarity.EPIC, LEGENDARY = Rarity.LEGENDARY;

	private Boon(String id, String name, String icon, Rarity rarity, HeroClass hero, StatBlock stats) {
		this(id, name, icon, rarity, hero, stats, null, null, 1, 1);
	}

	private Boon(String id, String name, String icon, Rarity rarity, HeroClass hero, StatBlock stats, String perk, String tag) {
		this(id, name, icon, rarity, hero, stats, perk, tag, 1, 1);
	}

	/** When it can be put in the pool. */
	private Boon at(int level, int floor) {
		return new Boon(id, name, icon, rarity, hero, stats, perk, tag, level, floor);
	}

	private static final List<Boon> ALL = List.of(
			new Boon("vigor", "Vigor", "heart", COMMON, null, StatBlock.of(Stat.MAX_HEALTH, 25)),
			new Boon("plating", "Plating", "shield", COMMON, null, StatBlock.of(Stat.DEFENSE, 20)),
			new Boon("fresh_legs", "Fresh Legs", "boot", COMMON, null, StatBlock.of(Stat.MOVE_SPEED, 10)),
			new Boon("spare_mana", "Spare Mana", "drop", COMMON, null, StatBlock.of(Stat.MANA, 30, Stat.MANA_REGEN, 1)),
			new Boon("sharp_eye", "Sharp Eye", "star", UNCOMMON, null, StatBlock.of(Stat.CRIT_CHANCE, 8, Stat.CRIT_DAMAGE, 15)),
			new Boon("tempo", "Tempo", "sword", UNCOMMON, null, StatBlock.of(Stat.ATTACK_SPEED, 15)),
			new Boon("clear_mind", "Clear Mind", "eye", UNCOMMON, null, StatBlock.of(Stat.COOLDOWN, 12)),
			new Boon("fortune", "Fortune", "clover", UNCOMMON, null, StatBlock.of(Stat.LUCK, 40)),
			new Boon("glass_edge", "Glass Edge", "star", RARE, null, StatBlock.of(Stat.CRIT_DAMAGE, 60, Stat.DEFENSE, -15)),
			new Boon("guardian_angel", "Guardian Angel", "star", LEGENDARY, null, StatBlock.of(Stat.HEAVENBLESSED, 20)),
			// Fire: set them alight, then make the most of it.
			new Boon("burning_soul", "Burning Soul", "flame", UNCOMMON, null, StatBlock.of(Stat.FIRE_ARCANA, 25), "fire_touch", "Burn"),
			new Boon("inferno", "Inferno", "meteor", RARE, null, StatBlock.NONE, "inferno", "Burn").at(3, 1),
			new Boon("kindling", "Kindling", "drop", UNCOMMON, null, StatBlock.NONE, "kindling", "Burn").at(2, 1),
			// Cold
			new Boon("rime", "Rime", "frost", UNCOMMON, null, StatBlock.of(Stat.WATER_ARCANA, 25), "frost_touch", "Chill").at(1, 2),
			new Boon("shatter", "Shatter", "frost", RARE, null, StatBlock.NONE, "shatter", "Chill").at(4, 2),
			new Boon("static", "Static", "zap", RARE, null, StatBlock.of(Stat.STORM_ARCANA, 15), "static", null).at(6, 3),

			new Boon("heavy_hands", "Heavy Hands", "sword", COMMON, HeroClass.BERSERKER, StatBlock.of(Stat.ATTACK_POWER, 18)),
			new Boon("wide_swings", "Wide Swings", "sword", UNCOMMON, HeroClass.BERSERKER, StatBlock.of(Stat.BRUTE, 25)),
			new Boon("red_mist", "Red Mist", "drop", RARE, HeroClass.BERSERKER, StatBlock.of(Stat.BLOODLUST, 60)),
			new Boon("vampire", "Vampire", "drop", EPIC, HeroClass.BERSERKER, StatBlock.of(Stat.LIFESTEAL, 6)),
			new Boon("barbed", "Barbed Edge", "drop", UNCOMMON, HeroClass.BERSERKER, StatBlock.NONE, "barbed", "Bleed").at(2, 1),
			new Boon("open_wounds", "Open Wounds", "sword", RARE, HeroClass.BERSERKER, StatBlock.NONE, "open_wounds", "Bleed").at(4, 1),
			new Boon("red_harvest", "Red Harvest", "heart", RARE, HeroClass.BERSERKER, StatBlock.NONE, "red_harvest", "Bleed").at(6, 1),

			new Boon("bright_spark", "Bright Spark", "star", COMMON, HeroClass.MAGE, StatBlock.of(Stat.ARCANA, 18)),
			new Boon("overflow", "Overflow", "drop", UNCOMMON, HeroClass.MAGE, StatBlock.of(Stat.MANA, 60, Stat.MANA_REGEN, 2)),
			new Boon("crimson_rite", "Crimson Rite", "drop", RARE, HeroClass.MAGE, StatBlock.of(Stat.BLOOD_ARCANA, 50)),
			new Boon("archmage", "Archmage", "star", EPIC, HeroClass.MAGE, StatBlock.of(Stat.ARCANA, 45, Stat.COOLDOWN, 10)),
			new Boon("echoing_mind", "Echoing Mind", "rune", RARE, HeroClass.MAGE, StatBlock.NONE, "astral_echo", null).at(5, 1),
			new Boon("thrifty", "Thrifty", "drop", UNCOMMON, HeroClass.MAGE, StatBlock.of(Stat.THRIFT, 20), null, null).at(3, 1),

			new Boon("true_aim", "True Aim", "eye", COMMON, HeroClass.MARKSMAN, StatBlock.of(Stat.DEADEYE, 18)),
			new Boon("long_view", "Long View", "eye", UNCOMMON, HeroClass.MARKSMAN, StatBlock.of(Stat.LONGSHOT, 35)),
			new Boon("hair_trigger", "Hair Trigger", "sword", RARE, HeroClass.MARKSMAN, StatBlock.of(Stat.ATTACK_SPEED, 30)),
			new Boon("bullseye", "Bullseye", "star", EPIC, HeroClass.MARKSMAN, StatBlock.of(Stat.CRIT_CHANCE, 15, Stat.CRIT_DAMAGE, 50)),
			new Boon("splinters", "Splinters", "arrows", RARE, HeroClass.MARKSMAN, StatBlock.NONE, "splinter", null).at(5, 1),
			new Boon("first_blood", "First Blood", "target", UNCOMMON, HeroClass.MARKSMAN, StatBlock.NONE, "opening_move", null).at(3, 1));

	/** Small ones that drop from mobs now and then. Whoever grabs it, everyone gets it. */
	public static final List<Boon> SHARDS = List.of(
			new Boon("health_shard", "Health Shard", "heart", COMMON, null, StatBlock.of(Stat.MAX_HEALTH, 8)),
			new Boon("armor_shard", "Armor Shard", "shield", COMMON, null, StatBlock.of(Stat.DEFENSE, 6)),
			new Boon("mana_shard", "Mana Shard", "drop", COMMON, null, StatBlock.of(Stat.MANA, 8, Stat.MANA_REGEN, 0.3)));

	public static Boon byId(String id) {
		return java.util.stream.Stream.concat(ALL.stream(), SHARDS.stream()).filter(boon -> boon.id.equals(id)).findFirst().orElse(null);
	}

	/** Everything about what it does, stats first. */
	public List<String> lines() {
		return Upgrade.lines(stats, perk);
	}

	/** Names of the others that build on the same thing. */
	public List<String> partners() {
		return tag == null ? List.of() : ALL.stream().filter(other -> other != this && tag.equals(other.tag) && (other.hero == null || other.hero == hero || hero == null)).map(Boon::name).toList();
	}

	/** Whether it can be put in the pool yet, or what it still takes. */
	public String locked(Progress progress, int unlockedFloor) {
		return Formulas.level(progress.track().xp) < level ? "Unlocks at level " + level : unlockedFloor < floor ? "Unlocks with floor " + floor : null;
	}

	/** Every one this class could ever have in its pool, open or not. */
	public static List<Boon> all(HeroClass hero) {
		return ALL.stream().filter(boon -> boon.hero == null || boon.hero == hero).toList();
	}

	/** What can come up in a run: what this player picked, or the first ones that fit if they never touched it. */
	public static List<Boon> pool(Progress progress, int floor) {
		List<Boon> open = all(progress.heroClass()).stream().filter(boon -> boon.locked(progress, floor) == null).toList();
		List<String> picked = progress.track().pool;
		if (picked != null) {
			List<Boon> mine = open.stream().filter(boon -> picked.contains(boon.id)).limit(Config.get().rewards.pool).toList();
			if (mine.size() >= Math.min(Config.get().rewards.least, open.size())) {
				return mine;
			}
		}
		// Their own class's come first, then the ones that build on each other.
		return open.stream().sorted(java.util.Comparator.comparingInt(boon -> boon.hero != null ? 0 : boon.tag != null ? 1 : 2)).limit(Config.get().rewards.pool).toList();
	}

	/** Puts one in the pool or takes it out. */
	static boolean toggle(Progress progress, int floor, String id) {
		Boon boon = byId(id);
		if (boon == null || !all(progress.heroClass()).contains(boon) || boon.locked(progress, floor) != null) {
			return false;
		}
		List<String> next = new ArrayList<>(pool(progress, floor).stream().map(Boon::id).toList());
		if (next.contains(id) ? next.size() <= Config.get().rewards.least : next.size() >= Config.get().rewards.pool) {
			return false;
		}
		if (!next.remove(id)) {
			next.add(id);
		}
		progress.track().pool = next;
		return true;
	}

	/** Three different ones from this player's pool. Luck helps with the rare ones. ownOnly prefers the class's own. */
	public static List<Boon> offer(Hero hero, boolean ownOnly, RandomSource random) {
		float luck = Formulas.luck(hero.stats());
		List<Boon> mine = pool(hero.progress, Hero.unlocked(hero.player)).stream()
				.filter(boon -> boon.perk == null || hero.boons().stream().noneMatch(had -> boon.perk.equals(had.perk))).toList(); // an effect only counts once
		List<Boon> pool = new ArrayList<>(mine.stream().filter(boon -> !ownOnly || boon.hero != null).toList());
		if (pool.size() < 3) {
			mine.stream().filter(boon -> !pool.contains(boon)).forEach(pool::add);
		}
		return pick(pool, luck, random);
	}

	/** Three different ones. */
	private static List<Boon> pick(List<Boon> pool, float luck, RandomSource random) {
		List<Boon> offer = new ArrayList<>();
		while (offer.size() < 3 && !pool.isEmpty()) {
			float total = 0;
			for (Boon boon : pool) {
				total += boon.weight(luck);
			}
			float left = random.nextFloat() * total;
			for (Boon boon : pool) {
				left -= boon.weight(luck);
				if (left <= 0 || boon == pool.getLast()) {
					offer.add(boon);
					pool.remove(boon);
					break;
				}
			}
		}
		return offer;
	}

	/** Three for the whole party: nothing that's only for one class, and only what everyone could get. The luckiest one's Luck counts. */
	static List<Boon> shared(List<Hero> heroes, RandomSource random) {
		java.util.function.Predicate<Boon> open = boon -> boon.hero == null && heroes.stream().allMatch(hero -> boon.locked(hero.progress, Hero.unlocked(hero.player)) == null
				&& (boon.perk == null || hero.boons().stream().noneMatch(had -> boon.perk.equals(had.perk))));
		List<Boon> pool = new ArrayList<>(ALL.stream().filter(open).filter(boon -> heroes.stream().allMatch(hero -> pool(hero.progress, Hero.unlocked(hero.player)).contains(boon))).toList());
		if (pool.size() < 6) { // they picked very different ones, so anything open to all of them
			ALL.stream().filter(open).filter(boon -> !pool.contains(boon)).forEach(pool::add);
		}
		float luck = (float) heroes.stream().mapToDouble(hero -> Formulas.luck(hero.stats())).max().orElse(1);
		return pick(pool, luck, random);
	}

	private float weight(float luck) {
		return rarity.weight * (rarity.ordinal() >= RARE.ordinal() ? luck : 1);
	}
}
