package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * One tree per class. A node either raises stats, or unlocks an ability you can put in a slot.
 * x and y are where it sits on the screen, in steps, with the start in the middle at 0, 0. Everything here is easy to
 * change: the screen, the saving and the point counting all read from these lists. Current nodes are placeholders.
 */
public final class SkillTree {
	/** A PATH is a direction for the whole class. You can only be on one of them until you reset. */
	public enum Kind { NORMAL, PASSIVE, PATH }

	/** needs is any of the nodes that lead here. An empty one can always be bought. */
	public record Node(String id, String name, String icon, int x, int y, int ranks, int level, List<String> needs, StatBlock perRank, Slot slot, String ability, Kind kind, String about) {
		public boolean isAbility() {
			return ability != null;
		}

		/** Works by itself, and can be switched off. */
		public boolean isPassive() {
			return kind == Kind.PASSIVE;
		}
	}

	private static final Map<HeroClass, List<Node>> TREES = new EnumMap<>(HeroClass.class);
	private static List<Node> building;

	static {
		start(HeroClass.BERSERKER);
		stat("might", "Might", "sword", 0, 0, 5, 1, StatBlock.of(Stat.ATTACK_POWER, 4));
		stat("thick_skin", "Thick Skin", "heart", 0, 1, 5, 1, StatBlock.of(Stat.MAX_HEALTH, 8, Stat.DEFENSE, 3), "might");
		stat("blood_hunger", "Blood Hunger", "drop", 0, -1, 3, 3, StatBlock.of(Stat.BLOODLUST, 15), "might");
		stat("wide_arcs", "Wide Arcs", "sword", -1, 0, 3, 2, StatBlock.of(Stat.BRUTE, 8), "might");
		stat("keen_edge", "Keen Edge", "star", 1, 0, 5, 2, StatBlock.of(Stat.CRIT_CHANCE, 2, Stat.CRIT_DAMAGE, 5), "might");
		ability("throwing", -2, 0, 4, Slot.ABILITY_1, "axe_throw", "wide_arcs");
		stat("frenzy", "Frenzy", "sword", -1, -2, 3, 8, StatBlock.of(Stat.ATTACK_SPEED, 5), "blood_hunger");
		stat("leech", "Leech", "drop", 1, -2, 3, 8, StatBlock.of(Stat.LIFESTEAL, 1), "blood_hunger");
		ability("endless", 0, -3, 12, Slot.ULTIMATE, "endless_rage", "frenzy", "leech");
		stat("iron_will", "Iron Will", "shield", -1, 2, 3, 6, StatBlock.of(Stat.DEFENSE, 8), "thick_skin");
		stat("second_wind", "Second Wind", "star", 1, 2, 2, 10, StatBlock.of(Stat.HEAVENBLESSED, 4), "thick_skin");

		// The Assassin, off to the right. The levels are a first guess.
		special(Kind.PATH, Assassin.PATH, "Assassin", "assassin", 4, 0, 4, "A path for the whole class: speed. You're hard to catch, hit from every side, and get out again. You can only be on one path until you reset your skills.", "might");
		ability("flashstep", 5, -1, 4, Slot.ABILITY_1, Assassin.FLASHSTEP, Assassin.PATH);
		ability("ricochet", 5, 0, 4, Slot.ABILITY_2, Assassin.RICOCHET, Assassin.PATH);
		ability("dead_stop", 5, 1, 4, Slot.ABILITY_2, Assassin.DEAD_STOP, Assassin.PATH);
		special(Kind.PASSIVE, Assassin.VELOCITY, "Velocity", "velocity", 6, 0, 5, "Running and movement abilities fill a bar, and the fuller it is the faster you run. From 80% your Assassin abilities go off in a stronger version. It holds for a moment when you stop, longer while you keep hitting. Getting hit costs you some.", "flashstep", "ricochet", "dead_stop");
		// Three directions: staying in motion, one enemy, many enemies. You can cross over from the one next to it.
		ability("updraft", 7, -2, 8, Slot.ABILITY_1, Assaults.UPDRAFT, Assassin.VELOCITY);
		ability("rewind", 8, -2, 9, Slot.ABILITY_1, Assaults.REWIND, "updraft", "perforation");
		ability("eyewall", 9, -2, 10, Slot.ULTIMATE, Assassin.EYEWALL, "rewind", "chain_reaction");
		ability("velocity_vault", 10, -2, 12, Slot.ABILITY_2, Assaults.VAULT, "eyewall", "thousandfold_assault");
		ability("sonic_break", 7, 0, 8, Slot.ABILITY_2, Assaults.SONIC_BREAK, Assassin.VELOCITY);
		ability("perforation", 8, 0, 9, Slot.ABILITY_2, Assaults.PERFORATION, "sonic_break", "rewind", "aftershock");
		ability("chain_reaction", 9, 0, 10, Slot.ULTIMATE, Assaults.CHAIN_REACTION, "perforation", "eyewall", "negative_zone");
		ability("thousandfold_assault", 10, 0, 12, Slot.ULTIMATE, Assaults.THOUSANDFOLD, "chain_reaction", "velocity_vault", "windbreak");
		ability("crosscut", 7, 2, 8, Slot.ABILITY_1, Assaults.CROSSCUT, Assassin.VELOCITY);
		ability("aftershock", 8, 2, 9, Slot.ABILITY_1, Assaults.AFTERSHOCK, "crosscut", "perforation");
		ability("negative_zone", 9, 2, 10, Slot.ULTIMATE, Assaults.NEGATIVE_ZONE, "aftershock", "chain_reaction");
		ability("windbreak", 10, 2, 12, Slot.ABILITY_2, Assaults.WINDBREAK, "negative_zone", "thousandfold_assault");
		ability("terminal_incision", 11, 0, 14, Slot.ULTIMATE, Assaults.INCISION, "velocity_vault", "thousandfold_assault", "windbreak");

		// The Vanguard, off to the left. The levels are a first guess here too.
		special(Kind.PATH, Vanguard.PATH, "Vanguard", "vanguard", -4, 0, 4, "A path for the whole class: force. You stand in the middle of them, take their hits and give them back. You can only be on one path until you reset your skills.", "might");
		ability("bulldoze", -5, -1, 4, Slot.ABILITY_1, Vanguard.BULLDOZE, Vanguard.PATH);
		ability("groundbreaker", -5, 0, 4, Slot.ABILITY_1, Vanguard.GROUNDBREAKER, Vanguard.PATH);
		ability("power_absorption", -5, 1, 4, Slot.ABILITY_2, Vanguard.ABSORPTION, Vanguard.PATH);
		special(Kind.PASSIVE, Vanguard.DEFIANCE, "Defiance", "defiance", -6, 0, 5, "The more enemies are within 6 blocks of you, the harder you hit and the less you take. Six of them fill the bar, for 21% more melee damage and 15% less damage taken. A miniboss counts as three and a boss as four.", "bulldoze", "groundbreaker", "power_absorption");
		// Three directions: hitting the ground, taking hits, looking after others. You can cross over from the one next to it.
		ability("landfall", -7, -2, 8, Slot.ABILITY_1, Upheaval.LANDFALL, Vanguard.DEFIANCE);
		ability("razor_ward", -8, -2, 9, Slot.ABILITY_2, Bulwark.RAZOR, "landfall", "defiant_counter");
		ability("seismic_rupture", -9, -2, 10, Slot.ABILITY_1, Upheaval.SEISMIC, "razor_ward", "iron_bastion");
		ability("skybreaker", -10, -2, 12, Slot.ABILITY_1, Upheaval.SKYBREAKER, "seismic_rupture", "unbreakable");
		ability("calibrated_severance", -7, 0, 8, Slot.ABILITY_2, Bulwark.SEVERANCE, Vanguard.DEFIANCE);
		ability("defiant_counter", -8, 0, 9, Slot.ABILITY_2, Bulwark.COUNTER, "calibrated_severance", "razor_ward", "guardians_wall");
		ability("iron_bastion", -9, 0, 10, Slot.ABILITY_2, Vanguard.BASTION, "defiant_counter", "seismic_rupture", "intercept");
		ability("unbreakable", -10, 0, 12, Slot.ABILITY_2, Bulwark.UNBREAKABLE, "iron_bastion", "skybreaker", "vanguard_rally");
		ability("challenge", -7, 2, 8, Slot.ABILITY_1, Bulwark.CHALLENGE, Vanguard.DEFIANCE);
		ability("guardians_wall", -8, 2, 9, Slot.ABILITY_2, Bulwark.WALL, "challenge", "defiant_counter");
		ability("intercept", -9, 2, 10, Slot.ABILITY_1, Bulwark.INTERCEPT, "guardians_wall", "iron_bastion");
		ability("vanguard_rally", -10, 2, 12, Slot.ABILITY_1, Bulwark.RALLY, "intercept", "unbreakable");

		start(HeroClass.MAGE);
		stat("focus", "Focus", "star", 0, 0, 5, 1, StatBlock.of(Stat.ARCANA, 4));
		stat("deep_well", "Deep Well", "drop", -1, 0, 5, 1, StatBlock.of(Stat.MANA, 10), "focus");
		stat("flow", "Flow", "drop", 1, 0, 5, 2, StatBlock.of(Stat.MANA_REGEN, 0.5), "focus");
		stat("wards", "Wards", "shield", 0, 1, 3, 3, StatBlock.of(Stat.MENDING, 10, Stat.DEFENSE, 4), "focus");
		ability("spark", -2, 0, 4, Slot.ABILITY_1, "chain_spark", "deep_well");
		ability("step", 2, 0, 6, Slot.ABILITY_2, "blink", "flow");
		ability("empowering", 1, 1, 5, Slot.ABILITY_2, "empower", "wards");
		ability("dooming", -1, 1, 7, Slot.ABILITY_1, "doom", "wards");
		stat("quick_hands", "Quick Hands", "eye", 0, 2, 3, 8, StatBlock.of(Stat.COOLDOWN, 4), "wards");
		stat("blood_pact", "Blood Pact", "drop", 0, -1, 5, 5, StatBlock.of(Stat.BLOOD_ARCANA, 8, Stat.MAX_HEALTH, -3), "focus");
		ability("crimson", 0, -2, 12, Slot.ULTIMATE, "blood_beam", "blood_pact");

		// The spells, one branch for each school. They all hang from Spellcraft.
		stat("spellcraft", "Spellcraft", "rune", 0, 3, 3, 2, StatBlock.of(Stat.ARCANA, 3), "wards", "quick_hands");
		ability("flame-dance", -5, 4, 2, Slot.ABILITY_1, "flame-dance", "spellcraft");
		ability("salamander", -5, 5, 5, Slot.ABILITY_2, "salamander", "flame-dance");
		ability("firebird", -5, 6, 10, Slot.ULTIMATE, "firebird", "salamander");
		ability("koi-pond", -4, 4, 3, Slot.ABILITY_1, "koi-pond", "spellcraft");
		ability("frostbloom", -4, 5, 5, Slot.ABILITY_2, "frostbloom", "koi-pond");
		ability("high-tide", -4, 6, 10, Slot.ULTIMATE, "high-tide", "frostbloom");
		ability("white-silence", -4, 7, 14, Slot.ULTIMATE, "white-silence", "high-tide");
		ability("swarm-song", -3, 4, 2, Slot.ABILITY_1, "swarm-song", "spellcraft");
		ability("ember-dandelion", -3, 5, 4, Slot.ABILITY_1, "ember-dandelion", "swarm-song");
		ability("toadstool-hop", -3, 6, 5, Slot.ABILITY_2, "toadstool-hop", "ember-dandelion");
		ability("heartwood", -3, 7, 11, Slot.ULTIMATE, "heartwood", "toadstool-hop");
		ability("puppet-strings", -2, 4, 4, Slot.ABILITY_2, "puppet-strings", "spellcraft");
		ability("nightstep", -2, 5, 6, Slot.ABILITY_2, "nightstep", "puppet-strings");
		ability("long-night", -2, 6, 11, Slot.ULTIMATE, "long-night", "nightstep");
		ability("runewheel", -1, 4, 3, Slot.ABILITY_1, "runewheel", "spellcraft");
		ability("ward", -1, 5, 5, Slot.ABILITY_2, "ward", "runewheel");
		ability("grand-seal", -1, 6, 12, Slot.ULTIMATE, "grand-seal", "ward");
		ability("thunderhead", 0, 4, 4, Slot.ABILITY_1, "thunderhead", "spellcraft");
		ability("eye-of-the-storm", 0, 5, 12, Slot.ULTIMATE, "eye-of-the-storm", "thunderhead");
		ability("fall-up", 1, 4, 5, Slot.ABILITY_2, "fall-up", "spellcraft");
		ability("worldpull", 1, 5, 13, Slot.ULTIMATE, "worldpull", "fall-up");
		ability("echoes", 2, 4, 6, Slot.ABILITY_1, "echoes", "spellcraft");
		ability("twelve-strikes", 2, 5, 13, Slot.ULTIMATE, "twelve-strikes", "echoes");
		ability("constellation", 3, 4, 5, Slot.ABILITY_2, "constellation", "spellcraft");
		ability("pocket-galaxy", 3, 5, 13, Slot.ULTIMATE, "pocket-galaxy", "constellation");
		ability("missing-pieces", 4, 4, 6, Slot.ABILITY_1, "missing-pieces", "spellcraft");
		ability("broken-sky", 4, 5, 14, Slot.ULTIMATE, "broken-sky", "missing-pieces");
		ability("heartbeat", 5, 4, 5, Slot.ABILITY_1, "heartbeat", "spellcraft");
		ability("red-harvest", 5, 5, 14, Slot.ULTIMATE, "red-harvest", "heartbeat");

		start(HeroClass.MARKSMAN);
		stat("steady", "Steady Aim", "eye", 0, 0, 5, 1, StatBlock.of(Stat.DEADEYE, 5));
		stat("far_sight", "Far Sight", "eye", -1, 0, 5, 1, StatBlock.of(Stat.LONGSHOT, 6), "steady");
		stat("weak_points", "Weak Points", "star", 1, 0, 5, 2, StatBlock.of(Stat.CRIT_DAMAGE, 8), "steady");
		stat("light_feet", "Light Feet", "boot", 0, 1, 3, 3, StatBlock.of(Stat.MOVE_SPEED, 3), "steady");
		ability("reel", -2, 0, 4, Slot.ABILITY_1, "deadmans_reel", "far_sight");
		ability("retreat", 2, 0, 5, Slot.ABILITY_2, "backstep", "weak_points");
		stat("scavenger", "Scavenger", "clover", 0, 2, 3, 6, StatBlock.of(Stat.LUCK, 8), "light_feet");
		stat("quick_draw", "Quick Draw", "eye", 0, -1, 3, 8, StatBlock.of(Stat.ATTACK_SPEED, 5), "steady");
		ability("calm", 0, -2, 12, Slot.ULTIMATE, "dead_calm", "quick_draw");
	}

	private SkillTree() {
	}

	private static void start(HeroClass hero) {
		building = new ArrayList<>();
		TREES.put(hero, building);
	}

	private static void stat(String id, String name, String icon, int x, int y, int ranks, int level, StatBlock perRank, String... needs) {
		building.add(new Node(id, name, icon, x, y, ranks, level, List.of(needs), perRank, null, null, Kind.NORMAL, ""));
	}

	/** A rule instead of a number. */
	private static void special(Kind kind, String id, String name, String icon, int x, int y, int level, String about, String... needs) {
		building.add(new Node(id, name, icon, x, y, 1, level, List.of(needs), StatBlock.NONE, null, null, kind, about));
	}

	private static void ability(String id, int x, int y, int level, Slot slot, String ability, String... needs) {
		Ability made = Abilities.get(ability);
		building.add(new Node(id, made.name(), made.icon(), x, y, 1, level, List.of(needs), StatBlock.NONE, slot, ability, Kind.NORMAL, ""));
	}

	public static List<Node> of(HeroClass hero) {
		return TREES.get(hero);
	}

	public static Node find(HeroClass hero, String id) {
		return of(hero).stream().filter(node -> node.id.equals(id)).findFirst().orElse(null);
	}

	public static int points(HeroClass hero, Progress.Track track) {
		return Formulas.level(track.xp) - track.nodes.values().stream().mapToInt(Integer::intValue).sum();
	}

	/** Why this can't be bought, or null if it can. */
	public static String problem(HeroClass hero, Progress.Track track, Node node) {
		if (track.rank(node) >= node.ranks) {
			return "Maxed out";
		}
		if (!node.needs.isEmpty() && node.needs.stream().noneMatch(id -> track.nodes.getOrDefault(id, 0) > 0)) {
			return "Unlock a skill next to it first";
		}
		if (node.kind == Kind.PATH && of(hero).stream().anyMatch(other -> other != node && other.kind == Kind.PATH && track.rank(other) > 0)) {
			return "You already chose another path. Reset to change it";
		}
		if (Formulas.level(track.xp) < node.level) {
			return "Needs level " + node.level;
		}
		return points(hero, track) <= 0 ? "No skill points left" : null;
	}

	public static StatBlock stats(HeroClass hero, Progress.Track track) {
		StatBlock total = StatBlock.NONE;
		for (Node node : of(hero)) {
			int rank = track.rank(node);
			if (rank > 0) {
				total = total.plus(node.perRank.times(rank));
			}
		}
		return total;
	}

	/** Ability ids this player can put in a slot. */
	public static List<String> options(HeroClass hero, Progress.Track track, Slot slot) {
		List<String> options = new ArrayList<>(List.of(hero.starting(slot)));
		boolean ultimate = slot == Slot.ULTIMATE;
		if (!ultimate) { // the two ability buttons share everything
			options.add(hero.starting(slot == Slot.ABILITY_1 ? Slot.ABILITY_2 : Slot.ABILITY_1));
		}
		of(hero).stream().filter(node -> node.isAbility() && (node.slot == Slot.ULTIMATE) == ultimate && track.rank(node) > 0).forEach(node -> options.add(node.ability));
		return options;
	}
}
