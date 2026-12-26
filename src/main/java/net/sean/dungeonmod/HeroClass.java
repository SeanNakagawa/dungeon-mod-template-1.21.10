package net.sean.dungeonmod;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The classes. A class is a starting set of stats, what it gains each level, which special stats it gets in full,
 * and its default abilities. To add one: add an entry here, a tree in SkillTree, and a starter weapon in Hero.giveKit.
 */
public enum HeroClass {
	BERSERKER("Berserker", 0xE8402C, Set.of(),
			StatBlock.of(Stat.MAX_HEALTH, 30, Stat.ATTACK_POWER, 15, Stat.BLOODLUST, 60),
			StatBlock.of(Stat.MAX_HEALTH, 4, Stat.ATTACK_POWER, 2),
			"red_cyclone", "blood_rage", "worldbreaker", "Gets stronger as the fight gets worse."),
	MAGE("Mage", 0x9B7BFF, Set.of(Stat.Role.MAGIC),
			StatBlock.of(Stat.MAX_HEALTH, -10, Stat.MANA, 60, Stat.MANA_REGEN, 3, Stat.ARCANA, 20),
			StatBlock.of(Stat.MAX_HEALTH, 2, Stat.MANA, 3, Stat.ARCANA, 2),
			"frost_field", "arcane_shield", "starfall", "Eleven schools of magic. Big mana, big spells."),
	MARKSMAN("Marksman", 0x5FBF6A, Set.of(Stat.Role.MARKSMAN),
			StatBlock.of(Stat.DEADEYE, 20, Stat.LONGSHOT, 25, Stat.CRIT_CHANCE, 10),
			StatBlock.of(Stat.MAX_HEALTH, 3, Stat.DEADEYE, 2),
			"multishot", "mark_target", "arrow_storm", "Bows, crossbows, guns and blades. Best from a distance.");

	public final String label, description;
	public final int color;
	public final Set<Stat.Role> roles;
	public final StatBlock base, perLevel;
	private final String ability1, ability2, ultimate;

	HeroClass(String label, int color, Set<Stat.Role> roles, StatBlock base, StatBlock perLevel, String ability1, String ability2, String ultimate, String description) {
		this.label = label;
		this.color = color;
		this.roles = roles;
		this.base = base;
		this.perLevel = perLevel;
		this.ability1 = ability1;
		this.ability2 = ability2;
		this.ultimate = ultimate;
		this.description = description;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static HeroClass byId(String id) {
		for (HeroClass hero : values()) {
			if (hero.id().equals(id)) {
				return hero;
			}
		}
		return BERSERKER;
	}

	/** What's in this slot until the skill tree puts something else there. */
	public String starting(Slot slot) {
		return switch (slot) {
			case ABILITY_1 -> ability1;
			case ABILITY_2 -> ability2;
			case ULTIMATE -> ultimate;
			default -> "";
		};
	}

	/** The three slots the skill tree can change. */
	public static final List<Slot> CHOICES = List.of(Slot.ABILITY_1, Slot.ABILITY_2, Slot.ULTIMATE);
}
