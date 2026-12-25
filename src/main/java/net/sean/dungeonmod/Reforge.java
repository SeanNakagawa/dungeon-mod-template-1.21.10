package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

/**
 * An extra set of stats the smithing table can put on an item, one at a time. This takes the place of enchanting.
 * stats is for a common item, and better rarities get more of it. To add one, add a line.
 */
public record Reforge(String id, String name, For use, StatBlock stats) {
	/** What it can go on. */
	public enum For { MELEE, RANGED, MAGIC, WEAPON, WORN, ANY }

	public static final List<Reforge> ALL = List.of(
			new Reforge("swift", "Swift", For.WEAPON, StatBlock.of(Stat.ATTACK_SPEED, 8, Stat.MOVE_SPEED, 3)),
			new Reforge("keen", "Keen", For.WEAPON, StatBlock.of(Stat.CRIT_CHANCE, 6)),
			new Reforge("brutal", "Brutal", For.WEAPON, StatBlock.of(Stat.CRIT_DAMAGE, 16)),
			new Reforge("mighty", "Mighty", For.MELEE, StatBlock.of(Stat.ATTACK_POWER, 12)),
			new Reforge("sweeping", "Sweeping", For.MELEE, StatBlock.of(Stat.BRUTE, 10, Stat.MULTI_HIT, 4)),
			new Reforge("steady", "Steady", For.RANGED, StatBlock.of(Stat.DEADEYE, 12)),
			new Reforge("scattering", "Scattering", For.RANGED, StatBlock.of(Stat.MULTISHOT, 14)),
			new Reforge("piercing", "Piercing", For.RANGED, StatBlock.of(Stat.PIERCE, 30)),
			new Reforge("arcane", "Arcane", For.MAGIC, StatBlock.of(Stat.ARCANA, 12)),
			new Reforge("flowing", "Flowing", For.MAGIC, StatBlock.of(Stat.MANA, 15, Stat.MANA_REGEN, 0.8)),
			new Reforge("sturdy", "Sturdy", For.WORN, StatBlock.of(Stat.DEFENSE, 8)),
			new Reforge("vital", "Vital", For.WORN, StatBlock.of(Stat.MAX_HEALTH, 10)),
			new Reforge("fleet", "Fleet", For.WORN, StatBlock.of(Stat.MOVE_SPEED, 4)),
			new Reforge("lucky", "Lucky", For.ANY, StatBlock.of(Stat.LUCK, 10)));

	private static final int[] COST = {5, 10, 20, 40, 80, 150}, SALVAGE = {3, 6, 14, 32, 75, 160};

	public static Reforge byId(String id) {
		return ALL.stream().filter(reforge -> reforge.id.equals(id)).findFirst().orElse(null);
	}

	public StatBlock statsFor(Rarity rarity) {
		return Loot.round(stats.times((float) rarity.power));
	}

	public static List<Reforge> optionsFor(ItemStack stack) {
		Gear.Weapon weapon = stack.get(Gear.WEAPON);
		List<Reforge> options = new ArrayList<>();
		for (Reforge reforge : ALL) {
			boolean fits = switch (reforge.use) {
				case ANY -> true;
				case WORN -> weapon == null;
				case WEAPON -> weapon != null;
				case MELEE -> weapon != null && weapon.kind() == Formulas.Kind.MELEE;
				case RANGED -> weapon != null && weapon.kind() == Formulas.Kind.PROJECTILE;
				case MAGIC -> weapon != null && weapon.kind() == Formulas.Kind.MAGIC;
			};
			if (fits) {
				options.add(reforge);
			}
		}
		return options;
	}

	public static int cost(ItemStack stack) {
		return COST[Gear.rarity(stack).ordinal()];
	}

	/** What the blacksmith gives for it. */
	public static int salvage(ItemStack stack) {
		return SALVAGE[Gear.rarity(stack).ordinal()];
	}

	/** Magic items turn into Aether, and take Aether. Everything else is Essence. */
	public static boolean usesAether(ItemStack stack) {
		Gear.Weapon weapon = stack.get(Gear.WEAPON);
		if (weapon != null) {
			return weapon.kind() == Formulas.Kind.MAGIC;
		}
		return stack.getOrDefault(Gear.STATS, StatBlock.NONE).values().entrySet().stream()
				.anyMatch(entry -> (entry.getKey().group == Stat.Group.MAGIC || entry.getKey().group == Stat.Group.SCHOOLS) && entry.getKey() != Stat.COOLDOWN && entry.getValue() > 0);
	}
}
