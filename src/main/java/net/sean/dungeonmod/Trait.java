package net.sean.dungeonmod;

import java.util.Locale;

/**
 * A special effect on an item, beyond its stats. An item can have any number of them.
 * The effect itself lives where it happens: look for the trait's name to find it.
 */
public enum Trait {
	HOMING("Seeker", "Shots chase their target until they hit it or a wall."),
	BLOOD_PACT("Blood Pact", "When you're out of mana, abilities cost health instead, at a tenth of the price. Abilities need no mana right now, so it has nothing to do."),
	FINAL_STAND("Final Stand", "Below 20% health: 50% damage reduction and 50% more damage for 10 seconds. Once per dungeon."),
	THORNS("Bramble", "Enemies that hit you up close take some of it back."),
	LODESTONE("Lodestone", "Coins and loot fly to you from three times as far."),
	RAZOR("Razor Whip", "Cuts everyone in a wide circle in front of you instead of stopping at the first."),
	SECOND_BREATH("Second Breath", "Clearing a room gives back a tenth of your health and mana.");

	public final String label, description;

	Trait(String label, String description) {
		this.label = label;
		this.description = description;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Trait byId(String id) {
		for (Trait trait : values()) {
			if (trait.id().equals(id)) {
				return trait;
			}
		}
		return null;
	}
}
