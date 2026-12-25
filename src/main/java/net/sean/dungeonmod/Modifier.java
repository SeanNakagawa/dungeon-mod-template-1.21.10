package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.util.RandomSource;

/**
 * What makes an elite an elite. Any enemy can have some, and what each one does is in Foe under its name.
 * Pairs that would be too much together, or do nearly the same thing, are in CLASHES and never come up at once.
 */
public enum Modifier {
	AGILE("Agile", 0x9DFFB0, "Fast, and dodges more."),
	ARMORED("Armored", 0xB9BECC, "Extra Defense, and hard to push."),
	VAMPIRIC("Vampiric", 0xD0213A, "Heals from the damage it deals."),
	EMPOWERED("Empowering", 0xFFB43C, "Enemies near it hit harder."),
	EXPLOSIVE("Explosive", 0xFF7A2A, "Blows up a moment after it dies."),
	FRENZIED("Frenzied", 0xFF4A3A, "Faster the more it's hurt."),
	REGENERATING("Regenerating", 0x7BE07A, "Slowly heals."),
	CURSED("Cursed", 0xB06CFF, "Its hits leave something behind."),
	GUARDIAN("Guardian", 0x7FD4FF, "Enemies near it take less damage."),
	REFLECTIVE("Reflective", 0xFFF1B8, "Sends some shots back.");

	/** The strongest each effect gets, however many enemies give it. */
	public static final float ARMOR = 60, LIFE_FROM_DAMAGE = 0.5F, MOST_LIFE = 0.05F, EMPOWER = 1.25F, GUARD = 0.75F, REGEN = 0.008F, FRENZY = 0.5F,
			REFLECT_CHANCE = 0.35F, BLAST_DAMAGE = 34, AURA = 7;

	private static final List<Set<Modifier>> CLASHES = List.of(Set.of(ARMORED, REFLECTIVE), Set.of(VAMPIRIC, REGENERATING), Set.of(AGILE, FRENZIED),
			Set.of(EMPOWERED, GUARDIAN), Set.of(ARMORED, REGENERATING));

	public final String label, description;
	public final int color;

	Modifier(String label, int color, String description) {
		this.label = label;
		this.color = color;
		this.description = description;
	}

	public boolean goesWith(List<Modifier> others) {
		return !others.contains(this) && CLASHES.stream().noneMatch(pair -> pair.contains(this) && others.stream().anyMatch(pair::contains));
	}

	public static float eliteChance(int floor) {
		return Math.min(0.3F, 0.04F + 0.025F * floor);
	}

	/** How many an elite gets on this floor. */
	public static int most(int floor) {
		return floor < 3 ? 1 : floor < 7 ? 2 : 3;
	}

	public static List<Modifier> pick(int count, RandomSource random) {
		List<Modifier> picked = new ArrayList<>();
		for (int tries = 0; picked.size() < count && tries < 40; tries++) {
			Modifier next = values()[random.nextInt(values().length)];
			if (next.goesWith(picked)) {
				picked.add(next);
			}
		}
		return picked;
	}
}
