package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.RandomSource;

/**
 * An upgrade that lasts one dungeon. Players pick one of three, or walk over a shard that helps the whole party.
 * hero is the class it's for, or null for anyone. These are simple on purpose: change them here.
 */
public record Boon(String id, String name, String icon, ModItems.Rarity rarity, HeroClass hero, StatBlock stats) {
	private static final ModItems.Rarity COMMON = ModItems.Rarity.COMMON, UNCOMMON = ModItems.Rarity.UNCOMMON, RARE = ModItems.Rarity.RARE,
			EPIC = ModItems.Rarity.EPIC, LEGENDARY = ModItems.Rarity.LEGENDARY;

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

			new Boon("heavy_hands", "Heavy Hands", "sword", COMMON, HeroClass.BERSERKER, StatBlock.of(Stat.ATTACK_POWER, 18)),
			new Boon("wide_swings", "Wide Swings", "sword", UNCOMMON, HeroClass.BERSERKER, StatBlock.of(Stat.BRUTE, 25)),
			new Boon("red_mist", "Red Mist", "drop", RARE, HeroClass.BERSERKER, StatBlock.of(Stat.BLOODLUST, 60)),
			new Boon("vampire", "Vampire", "drop", EPIC, HeroClass.BERSERKER, StatBlock.of(Stat.LIFESTEAL, 6)),

			new Boon("bright_spark", "Bright Spark", "star", COMMON, HeroClass.MAGE, StatBlock.of(Stat.ARCANA, 18)),
			new Boon("overflow", "Overflow", "drop", UNCOMMON, HeroClass.MAGE, StatBlock.of(Stat.MANA, 60, Stat.MANA_REGEN, 2)),
			new Boon("crimson_rite", "Crimson Rite", "drop", RARE, HeroClass.MAGE, StatBlock.of(Stat.BLOOD_ARCANA, 50)),
			new Boon("archmage", "Archmage", "star", EPIC, HeroClass.MAGE, StatBlock.of(Stat.ARCANA, 45, Stat.COOLDOWN, 10)),

			new Boon("true_aim", "True Aim", "eye", COMMON, HeroClass.MARKSMAN, StatBlock.of(Stat.DEADEYE, 18)),
			new Boon("long_view", "Long View", "eye", UNCOMMON, HeroClass.MARKSMAN, StatBlock.of(Stat.LONGSHOT, 35)),
			new Boon("hair_trigger", "Hair Trigger", "sword", RARE, HeroClass.MARKSMAN, StatBlock.of(Stat.ATTACK_SPEED, 30)),
			new Boon("bullseye", "Bullseye", "star", EPIC, HeroClass.MARKSMAN, StatBlock.of(Stat.CRIT_CHANCE, 15, Stat.CRIT_DAMAGE, 50)));

	/** Small ones that drop from mobs now and then. Whoever grabs it, everyone gets it. */
	public static final List<Boon> SHARDS = List.of(
			new Boon("health_shard", "Health Shard", "heart", COMMON, null, StatBlock.of(Stat.MAX_HEALTH, 8)),
			new Boon("armor_shard", "Armor Shard", "shield", COMMON, null, StatBlock.of(Stat.DEFENSE, 6)),
			new Boon("mana_shard", "Mana Shard", "drop", COMMON, null, StatBlock.of(Stat.MANA, 8, Stat.MANA_REGEN, 0.3)));

	public static Boon byId(String id) {
		return java.util.stream.Stream.concat(ALL.stream(), SHARDS.stream()).filter(boon -> boon.id.equals(id)).findFirst().orElse(null);
	}

	/** Three different ones this class can use. Luck helps with the rare ones. ownOnly offers only the class's own. */
	public static List<Boon> offer(HeroClass hero, float luck, boolean ownOnly, RandomSource random) {
		List<Boon> pool = new ArrayList<>(ALL.stream().filter(boon -> boon.hero == hero || boon.hero == null && !ownOnly).toList());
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

	private float weight(float luck) {
		return rarity.weight * (rarity.ordinal() >= RARE.ordinal() ? luck : 1);
	}
}
