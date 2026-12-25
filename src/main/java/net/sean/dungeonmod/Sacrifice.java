package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.RandomSource;

/**
 * A card on a Runic Altar: something good and something bad, for the whole party, until the dungeon ends. stats go to every
 * player. The rest changes the dungeon itself and is read from Run. Numbers are in Config. theme keeps two alike from being
 * offered together.
 */
public record Sacrifice(String id, String name, String icon, Rarity rarity, int color, String gain, String cost, String theme, StatBlock stats) {
	public static List<Sacrifice> all() {
		Config.Altars c = Config.get().altars;
		return List.of(
				new Sacrifice("blood_offering", "Blood Offering", "drop", Rarity.EPIC, 0xD0213A, "The boss drops far better loot", "The boss has " + more(c.bossHealth) + " more health", "loot", StatBlock.NONE),
				new Sacrifice("soul_contract", "Soul Contract", "skull", Rarity.RARE, 0x8E5AC8, "Everyone deals " + n(c.damage) + "% more damage", "Everyone loses " + n(-c.health) + "% of their health", "damage",
						StatBlock.of(Stat.DAMAGE, c.damage)),
				new Sacrifice("cursed_fortune", "Cursed Fortune", "clover", Rarity.RARE, 0x7BE07A, n(c.luck) + " Luck for everyone", "Many more elite enemies", "loot", StatBlock.of(Stat.LUCK, c.luck)),
				new Sacrifice("times_price", "Time's Price", "clock", Rarity.EPIC, 0xE8C87A, n(c.damage) + "% more damage and " + n(c.attackSpeed) + "% attack speed", "The dungeon falls apart twice as soon", "damage",
						StatBlock.of(Stat.DAMAGE, c.damage, Stat.ATTACK_SPEED, c.attackSpeed)),
				new Sacrifice("arcane_sacrifice", "Arcane Sacrifice", "rune", Rarity.RARE, 0x9B7BFF, "Abilities deal " + n(c.abilityDamage) + "% more damage", n(-c.manaRegen) + " less mana a second", "magic",
						StatBlock.of(Stat.ABILITY_DAMAGE, c.abilityDamage, Stat.MANA_REGEN, c.manaRegen)),
				new Sacrifice("guardians_burden", "Guardian's Burden", "shield", Rarity.RARE, 0x7FD4FF, n(c.defense) + " Defense for everyone", "Enemies have " + more(c.foeHealth) + " more health", "defense", StatBlock.of(Stat.DEFENSE, c.defense)),
				new Sacrifice("blood_pact", "Blood Pact", "heart", Rarity.EPIC, 0xE8402C, n(c.lifesteal) + "% Lifesteal for everyone", "Other healing does " + n(-c.healing) + "% less", "healing",
						StatBlock.of(Stat.LIFESTEAL, c.lifesteal, Stat.HEALING, c.healing)),
				new Sacrifice("the_collector", "The Collector", "eye", Rarity.LEGENDARY, 0xFFB43C, more(c.essence) + " more Essence and Aether at the end", "Enemies are " + c.foeLevels + " levels higher", "riches", StatBlock.NONE));
	}

	private static String n(float number) {
		return Stat.LUCK.show(number);
	}

	private static String more(float times) {
		return Math.round((times - 1) * 100) + "%";
	}

	public static Sacrifice byId(String id) {
		return all().stream().filter(one -> one.id.equals(id)).findFirst().orElse(null);
	}

	/** Two that aren't alike, and none that's already been made this run. */
	public static List<Sacrifice> offer(List<Sacrifice> made, RandomSource random) {
		List<Sacrifice> pool = new ArrayList<>(all());
		pool.removeIf(one -> made.stream().anyMatch(before -> before.id.equals(one.id)));
		List<Sacrifice> two = new ArrayList<>();
		while (two.size() < 2 && !pool.isEmpty()) {
			Sacrifice next = pool.remove(random.nextInt(pool.size()));
			two.add(next);
			pool.removeIf(one -> one.theme.equals(next.theme));
		}
		return two;
	}
}
