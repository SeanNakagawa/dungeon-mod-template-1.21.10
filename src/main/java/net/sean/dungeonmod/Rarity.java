package net.sean.dungeonmod;

import java.util.Locale;

import net.minecraft.util.RandomSource;

/** How good an item is. It decides the color of its name, how strong its stats are, and how many extra ones it gets. */
public enum Rarity {
	COMMON("Common", 0xA8A8A8, 34, 1), UNCOMMON("Uncommon", 0x8CFF3D, 30, 1.15), RARE("Rare", 0x4D8DFF, 21, 1.35),
	EPIC("Epic", 0xB250FF, 10, 1.6), LEGENDARY("Legendary", 0xFFDD33, 4, 2), MYTHIC("Mythic", 0xDC143C, 1, 2.5);

	public final String label;
	public final int color, weight;
	/** Stats are multiplied by this. With SPREAD, the worst of one rarity still beats the best of the one before. */
	public final double power;

	/** How far a rolled stat can be from its middle, as a part of it. */
	public static final double SPREAD = 0.06;

	Rarity(String label, int color, int weight, double power) {
		this.label = label;
		this.color = color;
		this.weight = weight;
		this.power = power;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Rarity byId(String id) {
		for (Rarity rarity : values()) {
			if (rarity.id().equals(id)) {
				return rarity;
			}
		}
		return COMMON;
	}

	/** luck multiplies the odds of rare and better. */
	public static Rarity roll(RandomSource random, float luck, Rarity least) {
		float total = 0;
		for (Rarity rarity : values()) {
			total += rarity.odds(luck, least);
		}
		float left = random.nextFloat() * total;
		for (Rarity rarity : values()) {
			left -= rarity.odds(luck, least);
			if (left < 0) {
				return rarity;
			}
		}
		return least;
	}

	private float odds(float luck, Rarity least) {
		return ordinal() < least.ordinal() ? 0 : ordinal() >= RARE.ordinal() ? weight * luck : weight;
	}
}
