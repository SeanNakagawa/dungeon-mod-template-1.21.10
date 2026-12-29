package net.sean.dungeonmod;

import java.util.Set;

/** All the math in one place, so balancing the game means editing this file. Nothing here touches Minecraft. */
public final class Formulas {
	/** One point of the game's own health is this much on our bars and in our damage numbers. */
	public static final float SHOWN = 5;

	/** How much a weapon loses in the hands of a class it wasn't made for. */
	public static final float WRONG_WEAPON = 0.6F;

	public static final int MAX_LEVEL = 50;
	private static final float FULL_LONGSHOT = 24, NO_LONGSHOT = 6; // blocks
	private static final float WORST_SPREAD = 4; // degrees off, with no Deadeye

	public enum Kind { MELEE, PROJECTILE, MAGIC }

	private Formulas() {
	}

	/** What a class really gets out of its stats: capped, and halved for stats meant for someone else. */
	public static StatBlock effective(StatBlock raw, Set<Stat.Role> roles) {
		java.util.EnumMap<Stat, Float> out = new java.util.EnumMap<>(Stat.class);
		for (Stat stat : Stat.values()) {
			float value = raw.get(stat);
			if (stat.role != Stat.Role.ANY && !roles.contains(stat.role) && value > 0) {
				value *= Stat.OFF_ROLE;
			}
			out.put(stat, Math.min(stat.cap, value));
		}
		return StatBlock.of(out);
	}

	/**
	 * Damage for one hit, before crits.
	 * weapon is the weapon's own damage, strength is how hard this move hits (1 is a normal swing),
	 * health is how full the attacker is from 0 to 1, and distance is how far it flew.
	 */
	public static float damage(Kind kind, School school, float weapon, float strength, boolean fits, StatBlock stats, float health, double distance) {
		float damage = weapon * strength * (fits ? 1 : WRONG_WEAPON) * (1 + stats.get(Stat.DAMAGE) / 100);
		return damage * switch (kind) {
			case MELEE -> (1 + stats.get(Stat.ATTACK_POWER) / 100) * (1 + stats.get(Stat.BLOODLUST) / 100 * (1 - clamp(health)));
			case PROJECTILE -> (1 + stats.get(Stat.DEADEYE) / 100)
					* (1 + stats.get(Stat.LONGSHOT) / 100 * clamp((float) (distance - NO_LONGSHOT) / (FULL_LONGSHOT - NO_LONGSHOT)));
			case MAGIC -> 1 + (stats.get(Stat.ARCANA) + (school == null || school.stat == null ? 0 : stats.get(school.stat))) / 100; // only its own school
		};
	}

	/** roll is a random number from 0 to 1. Magic never crits. */
	public static boolean crits(Kind kind, StatBlock stats, float roll) {
		return kind != Kind.MAGIC && roll < stats.get(Stat.CRIT_CHANCE) / 100;
	}

	public static float crit(float damage, StatBlock stats) {
		return damage * (1 + stats.get(Stat.CRIT_DAMAGE) / 100);
	}

	/** The tier above a crit: a headshot is always a crit, so Crit Chance is the chance for this instead. */
	public static float enhanced(float damage, StatBlock stats) {
		return damage * (1 + stats.get(Stat.CRIT_DAMAGE) / 100 * Config.get().marksman.enhancedScale);
	}

	/** What's left of a hit after Defense. Negative Defense makes it worse, up to double. */
	public static float afterDefense(float damage, float defense) {
		return defense >= 0 ? damage * 100 / (100 + defense) : damage * Math.min(2, 1 - defense / 100);
	}

	/** For stats like Multishot and Pierce: every full 100% is one for sure, and what's left is the chance for one more. */
	public static int extra(float percent, float roll) {
		int sure = (int) Math.floor(Math.max(0, percent) / 100);
		return sure + (roll * 100 < Math.max(0, percent) - sure * 100 ? 1 : 0);
	}

	// ---- Mobs ----

	public static final float HEALTH_PER_LEVEL = 0.07F, DAMAGE_PER_LEVEL = 0.05F, DEFENSE_PER_LEVEL = 1.5F;
	private static final int LEVELS_PER_FLOOR = 5;

	/** The level of a plain mob on this floor. roll is 0 to 1 and spreads them out a little. */
	public static int mobLevel(int floor, float roll) {
		return 1 + (floor - 1) * LEVELS_PER_FLOOR + (int) (roll * 3.99F);
	}

	public static float mobHealth(int level) {
		return 1 + (level - 1) * HEALTH_PER_LEVEL;
	}

	public static float mobDamage(int level) {
		return 1 + (level - 1) * DAMAGE_PER_LEVEL;
	}

	/** Melee reach with Brute. */
	public static double reach(double blocks, StatBlock stats) {
		return blocks * (1 + stats.get(Stat.BRUTE) / 100);
	}

	/** The furthest a shot can stray, in degrees. */
	public static float spread(StatBlock stats) {
		return WORST_SPREAD / (1 + stats.get(Stat.DEADEYE) / 25);
	}

	public static int cooldown(int ticks, StatBlock stats) {
		return Math.max(1, Math.round(ticks * (1 - stats.get(Stat.COOLDOWN) / 100)));
	}

	/** Ticks a swing takes with Attack Speed. */
	public static int swing(int ticks, StatBlock stats) {
		return Math.max(2, Math.round(ticks / (1 + stats.get(Stat.ATTACK_SPEED) / 100)));
	}

	/** Multiplies the odds of the good stuff. 100 Luck doubles them. */
	public static float luck(StatBlock stats) {
		return 1 + Math.max(0, stats.get(Stat.LUCK)) / 100;
	}

	/** What an ability costs with Mana Efficiency. Nothing for now: abilities only have to recharge. */
	public static int cost(int mana, StatBlock stats) {
		return !Config.get().abilitiesCostMana ? 0 : Math.max(0, Math.round(mana * (1 - stats.get(Stat.THRIFT) / 100)));
	}

	/** XP to get from this level to the next. */
	public static int xpFor(int level) {
		return 60 + 40 * level;
	}

	public static int level(int xp) {
		int level = 1;
		while (level < MAX_LEVEL && xp >= xpFor(level)) {
			xp -= xpFor(level++);
		}
		return level;
	}

	/** XP into the current level. */
	public static int xpInto(int xp) {
		int level = 1;
		while (level < MAX_LEVEL && xp >= xpFor(level)) {
			xp -= xpFor(level++);
		}
		return level == MAX_LEVEL ? 0 : xp;
	}

	private static float clamp(float value) {
		return Math.max(0, Math.min(1, value));
	}
}
