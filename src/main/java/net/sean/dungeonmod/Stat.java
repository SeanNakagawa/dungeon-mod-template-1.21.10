package net.sean.dungeonmod;

import java.util.Locale;

/**
 * Every number a player can grow. To add one, add a line here and use it in Formulas or wherever it applies.
 * It shows up in the inventory, on gear, in the skill tree and in run rewards by itself.
 *
 * Numbers are what the player sees: 100 health on the bar is 20 in the game.
 */
public enum Stat {
	MAX_HEALTH("Max Health", "Health", 100, false, 1000, Group.BODY, Role.ANY, "How much you can take before going down."),
	DEFENSE("Defense", "Defense", 0, false, 500, Group.BODY, Role.ANY, "Softens every hit. 100 Defense halves damage."),
	TOUGHNESS("Damage Reduction", "Reduction", 0, true, 75, Group.BODY, Role.ANY, "Takes this much off every hit, after Defense."),
	MOVE_SPEED("Move Speed", "Speed", 0, true, 60, Group.BODY, Role.ANY, "How much faster you run."),
	HEALING("Healing Received", "Healing", 0, true, 100, Group.BODY, Role.ANY, "How much more or less heals do for you."),
	HEAVENBLESSED("Heavenblessed", "Heaven", 0, true, 30, Group.BODY, Role.ANY, "Chance to survive a killing blow at a third of your health. Once a minute at most."),

	ATTACK_POWER("Strength", "Strength", 0, true, 500, Group.MELEE, Role.ANY, "Adds to a melee weapon's Attack."),
	BLOODLUST("Bloodlust", "Bloodlust", 0, true, 300, Group.MELEE, Role.ANY, "More melee damage the lower your health is. This is the bonus at the very bottom."),
	BRUTE("Brute", "Brute", 0, true, 150, Group.MELEE, Role.ANY, "Bigger sweeps. Melee hits reach further and catch more enemies."),
	MULTI_HIT("Multi-Hit", "Multi-Hit", 0, true, 100, Group.MELEE, Role.ANY, "Chance for a melee hit to land twice."),
	LIFESTEAL("Lifesteal", "Lifesteal", 0, true, 25, Group.MELEE, Role.ANY, "Heals you for part of your weapon damage."),

	DAMAGE("Damage", "Damage", 0, true, 300, Group.WEAPON, Role.ANY, "More damage with everything."),
	ABILITY_DAMAGE("Ability Damage", "Abilities", 0, true, 200, Group.WEAPON, Role.ANY, "More damage with abilities and ultimates, not your main attack."),
	CRIT_CHANCE("Crit Chance", "Crit", 10, true, 75, Group.WEAPON, Role.ANY, "Chance for a weapon hit to crit. Spells don't crit."),
	CRIT_DAMAGE("Crit Damage", "Crit Dmg", 50, true, 400, Group.WEAPON, Role.ANY, "How much extra a crit does."),
	ATTACK_SPEED("Attack Speed", "Atk Speed", 0, true, 100, Group.WEAPON, Role.ANY, "How much faster you attack."),

	MULTISHOT("Multishot", "Multishot", 0, true, 299, Group.RANGED, Role.MARKSMAN, "Chance to shoot one more. Past 100% that one is certain, and the rest is the chance for another."),
	PIERCE("Pierce", "Pierce", 0, true, 500, Group.RANGED, Role.ANY, "Chance for a shot to go through an enemy. Every full 100% is one more for sure."),
	DEADEYE("Deadeye", "Deadeye", 0, true, 500, Group.RANGED, Role.MARKSMAN, "Projectiles fly straighter and hit harder."),
	LONGSHOT("Longshot", "Longshot", 0, true, 300, Group.RANGED, Role.MARKSMAN, "More projectile damage the further away you are. Full bonus at 24 blocks."),

	ARCANA("Arcana", "Arcana", 0, true, 500, Group.MAGIC, Role.MAGIC, "More damage with all magic."),
	MENDING("Mending", "Mending", 0, true, 300, Group.MAGIC, Role.MAGIC, "Your heals and shields are stronger."),
	MANA("Mana", "Mana", 100, false, 1000, Group.MAGIC, Role.ANY, "What abilities cost. It refills by itself."),
	MANA_REGEN("Mana Regen", "Regen", 3.5F, false, 50, Group.MAGIC, Role.ANY, "Mana back per second."),
	THRIFT("Mana Efficiency", "Mana Eff", 0, true, 50, Group.MAGIC, Role.ANY, "Abilities cost less mana."),
	COOLDOWN("Cooldown Reduction", "Cooldown", 0, true, 50, Group.MAGIC, Role.ANY, "Abilities come back sooner."),

	FIRE_ARCANA("Fire Arcana", "Fire Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with fire magic only, on top of Arcana."),
	WATER_ARCANA("Water Arcana", "Water Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with water and ice magic only, on top of Arcana."),
	NATURE_ARCANA("Nature Arcana", "Nature Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with nature magic only, on top of Arcana."),
	DARK_ARCANA("Dark Arcana", "Dark Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with dark magic only, on top of Arcana."),
	RUNE_ARCANA("Rune Arcana", "Rune Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with pure arcane magic only, on top of Arcana."),
	STORM_ARCANA("Storm Arcana", "Storm Arc", 0, true, 200, Group.SCHOOLS, Role.MAGIC, "More damage with lightning and wind only, on top of Arcana."),
	BLOOD_ARCANA("Blood Arcana", "Blood Arc", 0, true, 500, Group.SCHOOLS, Role.MAGIC, "More damage with blood magic only, on top of Arcana."),

	LUCK("Luck", "Luck", 0, false, 300, Group.FORTUNE, Role.ANY, "Better odds of rare drops and rewards.");

	public enum Group { BODY, MELEE, WEAPON, RANGED, MAGIC, SCHOOLS, FORTUNE }

	/** Who a stat is meant for. Everyone else gets OFF_ROLE of it. */
	public enum Role { ANY, MARKSMAN, MAGIC }

	public static final float OFF_ROLE = 0.5F;

	public final String label, brief, description;
	public final float base, cap;
	public final boolean percent;
	public final Group group;
	public final Role role;

	Stat(String label, String brief, float base, boolean percent, float cap, Group group, Role role, String description) {
		this.label = label;
		this.brief = brief;
		this.base = base;
		this.percent = percent;
		this.cap = cap;
		this.group = group;
		this.role = role;
		this.description = description;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Stat byId(String id) {
		for (Stat stat : values()) {
			if (stat.id().equals(id)) {
				return stat;
			}
		}
		return null;
	}

	/** 12, 3.5 or 15%. */
	public String show(float value) {
		String number = value == Math.round(value) ? Integer.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
		return percent ? number + "%" : number;
	}

	/** +12, -3.5 or +15%. */
	public String showChange(float value) {
		return (value >= 0 ? "+" : "") + show(value);
	}
}
