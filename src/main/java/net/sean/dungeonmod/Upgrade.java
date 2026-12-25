package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

/**
 * An upgrade you buy once and keep forever. It only does something while it's in one of your slots, and slots can only be
 * changed in town. Nobody can own or equip the same one twice. Everything they give is added to the same sum as gear and skills.
 */
public record Upgrade(String id, String name, String icon, Rarity rarity, Kind kind, HeroClass hero, School school, StatBlock stats, String perk, Where where,
		int level, int floor, String clash) {
	public enum Kind {
		OFFENSE("Offense"), DEFENSE("Defense"), UTILITY("Utility"), RESOURCE("Resource"), MAGIC("Magic");

		public final String label;

		Kind(String label) {
			this.label = label;
		}
	}

	/** Who sells it. REWARD ones can't be bought: bosses and secrets give them. */
	public enum Where { TOWN, DUNGEON, REWARD }

	private static final Rarity COMMON = Rarity.COMMON, UNCOMMON = Rarity.UNCOMMON, RARE = Rarity.RARE, EPIC = Rarity.EPIC, LEGENDARY = Rarity.LEGENDARY, MYTHIC = Rarity.MYTHIC;

	public static final List<Upgrade> ALL = List.of(
			// ---- In town, always there ----
			of("hearty", "Hearty", "heart", COMMON, Kind.DEFENSE, StatBlock.of(Stat.MAX_HEALTH, 20), null),
			of("padded", "Padded", "shield", COMMON, Kind.DEFENSE, StatBlock.of(Stat.DEFENSE, 12), null),
			of("light_step", "Light Step", "boot", COMMON, Kind.UTILITY, StatBlock.of(Stat.MOVE_SPEED, 4), null),
			of("deep_breath", "Deep Breath", "drop", COMMON, Kind.RESOURCE, StatBlock.of(Stat.MANA, 25), null),
			of("sharp", "Sharp", "star", COMMON, Kind.OFFENSE, StatBlock.of(Stat.CRIT_CHANCE, 4), null),
			of("giantslayer", "Giantslayer", "sword", UNCOMMON, Kind.OFFENSE, StatBlock.NONE, "giantslayer").not("opener"),
			of("finisher", "Finisher", "skull", UNCOMMON, Kind.OFFENSE, StatBlock.NONE, "finisher"),
			of("rush", "Rush", "boot", UNCOMMON, Kind.UTILITY, StatBlock.NONE, "rush"),
			of("last_stand", "Last Stand", "shield", UNCOMMON, Kind.DEFENSE, StatBlock.NONE, "last_stand"),
			of("soul_sip", "Soul Sip", "drop", UNCOMMON, Kind.RESOURCE, StatBlock.NONE, "soul_sip"),
			of("quick_wits", "Quick Wits", "clock", RARE, Kind.UTILITY, StatBlock.NONE, "quick_wits"),
			of("kind_hands", "Kind Hands", "heart", RARE, Kind.UTILITY, StatBlock.of(Stat.MENDING, 10), "kind_hands"),
			of("steady_stance", "Steady Stance", "eye", RARE, Kind.OFFENSE, StatBlock.NONE, "steady_stance").only(HeroClass.MARKSMAN),
			of("thick_blood", "Thick Blood", "drop", RARE, Kind.DEFENSE, StatBlock.of(Stat.LIFESTEAL, 2, Stat.MAX_HEALTH, 10), null).only(HeroClass.BERSERKER).needs(5, 1),
			of("clear_channel", "Clear Channel", "rune", RARE, Kind.RESOURCE, StatBlock.of(Stat.THRIFT, 10), null).only(HeroClass.MAGE).needs(5, 1),
			of("opening_move", "Opening Move", "target", EPIC, Kind.OFFENSE, StatBlock.NONE, "opening_move").not("opener").needs(8, 1),
			// ---- Schools of magic ----
			of("ember_study", "Ember Study", "flame", COMMON, Kind.MAGIC, StatBlock.of(Stat.FIRE_ARCANA, 12), null).in(School.FIRE),
			of("lingering_flames", "Lingering Flames", "flame", UNCOMMON, Kind.MAGIC, StatBlock.NONE, "lingering_flames").in(School.FIRE),
			of("stoke", "Stoke", "flame", RARE, Kind.MAGIC, StatBlock.NONE, "stoke").in(School.FIRE).needs(1, 2),
			of("tide_study", "Tide Study", "water", COMMON, Kind.MAGIC, StatBlock.of(Stat.WATER_ARCANA, 12), null).in(School.WATER),
			of("cold_snap", "Cold Snap", "frost", RARE, Kind.MAGIC, StatBlock.NONE, "cold_snap").in(School.WATER).needs(1, 2),
			of("grove_study", "Grove Study", "leaf", COMMON, Kind.MAGIC, StatBlock.of(Stat.NATURE_ARCANA, 10, Stat.MENDING, 5), null).in(School.NATURE),
			of("deep_roots", "Deep Roots", "leaf", UNCOMMON, Kind.MAGIC, StatBlock.NONE, "deep_roots").in(School.NATURE),
			of("grave_study", "Grave Study", "skull", COMMON, Kind.MAGIC, StatBlock.of(Stat.DARK_ARCANA, 12), null).in(School.DARK),
			of("grave_debt", "Grave Debt", "skull", RARE, Kind.MAGIC, StatBlock.NONE, "grave_debt").in(School.DARK).needs(1, 2),
			of("rune_study", "Rune Study", "rune", COMMON, Kind.MAGIC, StatBlock.of(Stat.RUNE_ARCANA, 10, Stat.THRIFT, 3), null).in(School.ARCANE),
			of("storm_study", "Storm Study", "zap", COMMON, Kind.MAGIC, StatBlock.of(Stat.STORM_ARCANA, 12), null).in(School.STORM),
			of("far_arc", "Far Arc", "zap", RARE, Kind.MAGIC, StatBlock.NONE, "far_arc").in(School.STORM).needs(1, 2),
			// ---- Only from the peddler inside dungeons ----
			of("thunderstep", "Thunderstep", "zap", RARE, Kind.OFFENSE, StatBlock.NONE, "thunderstep").from(Where.DUNGEON),
			of("event_horizon", "Event Horizon", "zone", EPIC, Kind.UTILITY, StatBlock.NONE, "event_horizon").from(Where.DUNGEON),
			of("second_skin", "Second Skin", "shield", EPIC, Kind.DEFENSE, StatBlock.NONE, "second_skin").from(Where.DUNGEON),
			of("treasure_nose", "Treasure Nose", "clover", RARE, Kind.UTILITY, StatBlock.of(Stat.LUCK, 25), null).from(Where.DUNGEON),
			of("glass_heart", "Glass Heart", "star", LEGENDARY, Kind.OFFENSE, StatBlock.of(Stat.CRIT_DAMAGE, 45, Stat.MAX_HEALTH, -25), null).from(Where.DUNGEON).not("heart").needs(1, 3),
			of("stone_heart", "Stone Heart", "shield", LEGENDARY, Kind.DEFENSE, StatBlock.of(Stat.TOUGHNESS, 12, Stat.MOVE_SPEED, -5), null).from(Where.DUNGEON).not("heart").needs(1, 3),
			of("borrowed_time", "Borrowed Time", "clock", LEGENDARY, Kind.RESOURCE, StatBlock.NONE, "borrowed_time").from(Where.DUNGEON).needs(1, 4),
			of("phoenix", "Phoenix", "flame", MYTHIC, Kind.DEFENSE, StatBlock.NONE, "phoenix").from(Where.DUNGEON).needs(1, 5),
			// ---- Earned ----
			of("unburied_will", "Unburied Will", "sword", RARE, Kind.OFFENSE, StatBlock.of(Stat.BLOODLUST, 20, Stat.DEFENSE, 8), null).from(Where.REWARD),
			of("old_growth", "Old Growth", "leaf", RARE, Kind.DEFENSE, StatBlock.of(Stat.HEALING, 15, Stat.MAX_HEALTH, 10), null).from(Where.REWARD),
			of("unchained", "Unchained", "dash", EPIC, Kind.UTILITY, StatBlock.of(Stat.MOVE_SPEED, 6, Stat.COOLDOWN, 5), null).from(Where.REWARD),
			of("two_as_one", "Two as One", "heart", EPIC, Kind.UTILITY, StatBlock.NONE, "twin_bond").from(Where.REWARD),
			of("last_lesson", "The Last Lesson", "rune", LEGENDARY, Kind.MAGIC, StatBlock.of(Stat.ABILITY_DAMAGE, 15, Stat.THRIFT, 5), null).from(Where.REWARD));

	private static Upgrade of(String id, String name, String icon, Rarity rarity, Kind kind, StatBlock stats, String perk) {
		return new Upgrade(id, name, icon, rarity, kind, null, null, stats, perk, Where.TOWN, 1, 1, null);
	}

	private Upgrade only(HeroClass hero) {
		return new Upgrade(id, name, icon, rarity, kind, hero, school, stats, perk, where, level, floor, clash);
	}

	private Upgrade in(School school) {
		return new Upgrade(id, name, icon, rarity, kind, hero, school, stats, perk, where, level, floor, clash);
	}

	private Upgrade from(Where where) {
		return new Upgrade(id, name, icon, rarity, kind, hero, school, stats, perk, where, level, floor, clash);
	}

	/** Which class level and which floor it takes to buy it. */
	private Upgrade needs(int level, int floor) {
		return new Upgrade(id, name, icon, rarity, kind, hero, school, stats, perk, where, level, floor, clash);
	}

	/** Two with the same word can't be equipped together. */
	private Upgrade not(String clash) {
		return new Upgrade(id, name, icon, rarity, kind, hero, school, stats, perk, where, level, floor, clash);
	}

	public static Upgrade byId(String id) {
		return ALL.stream().filter(upgrade -> upgrade.id.equals(id)).findFirst().orElse(null);
	}

	public int price() {
		Config.Merchants prices = Config.get().merchants;
		return Math.round(prices.prices[rarity.ordinal()] * (where == Where.DUNGEON ? prices.dungeonMarkup : 1));
	}

	/** Every line about what it does, stats first. */
	public List<String> lines() {
		return lines(stats, perk);
	}

	static List<String> lines(StatBlock stats, String perk) {
		List<String> lines = new ArrayList<>();
		stats.values().forEach((stat, amount) -> lines.add(stat.showChange(amount) + " " + stat.label));
		if (Perks.get(perk) != null) {
			lines.add(Perks.get(perk).description);
		}
		return lines;
	}

	// ---- Owning and equipping. Both sides use these, and only the server's answer counts. ----

	/** How many can be equipped. floor is the deepest one this player can enter. */
	public static int slots(Progress progress, int floor) {
		Config.Upgrades config = Config.get().upgrades;
		int best = progress.tracks.values().stream().mapToInt(track -> Formulas.level(track.xp)).max().orElse(1);
		return config.slots + (best >= config.seventhLevel ? 1 : 0) + (floor >= config.eighthFloor ? 1 : 0) + (floor >= config.ninthFloor ? 1 : 0);
	}

	/** What the next slot takes, or null when they have them all. */
	public static String nextSlot(Progress progress, int floor) {
		Config.Upgrades config = Config.get().upgrades;
		int best = progress.tracks.values().stream().mapToInt(track -> Formulas.level(track.xp)).max().orElse(1);
		return best < config.seventhLevel ? "Reach level " + config.seventhLevel + " with any class for another slot"
				: floor < config.eighthFloor ? "Unlock floor " + config.eighthFloor + " for another slot"
				: floor < config.ninthFloor ? "Unlock floor " + config.ninthFloor + " for another slot" : null;
	}

	/** Why this can't be bought yet, or null. Doesn't look at coins. */
	public String locked(Progress progress, int floor) {
		if (Formulas.level(progress.track().xp) < level) {
			return "Needs level " + level;
		}
		if (floor < this.floor) {
			return "Needs floor " + this.floor + " unlocked";
		}
		return hero != null && hero != progress.heroClass() ? "For " + hero.label + "s" : null;
	}

	/** Where to get it, for the ones you don't have. */
	public String source() {
		return switch (where) {
			case TOWN -> "Sold in town";
			case DUNGEON -> "Sold by the peddler inside dungeons";
			case REWARD -> "From a boss collection";
		};
	}

	/** What's equipped and really counts: owned, for this class, once each, no clashes, and no more than fit. */
	public static List<Upgrade> equipped(Progress progress, int floor) {
		List<Upgrade> on = new ArrayList<>();
		for (String id : progress.track().equipped) {
			Upgrade upgrade = byId(id);
			if (upgrade != null && progress.owned.contains(id) && !on.contains(upgrade) && on.size() < slots(progress, floor)
					&& (upgrade.hero == null || upgrade.hero == progress.heroClass()) && upgrade.clashing(on) == null) {
				on.add(upgrade);
			}
		}
		return on;
	}

	/** The one in this list it can't be with, or null. */
	public Upgrade clashing(List<Upgrade> others) {
		return clash == null ? null : others.stream().filter(other -> other != this && clash.equals(other.clash)).findFirst().orElse(null);
	}

	/** Puts it in a slot. instead is what to take out first, or empty. Returns whether anything changed. */
	static boolean equip(Progress progress, int floor, String id, String instead) {
		Upgrade upgrade = byId(id);
		if (upgrade == null || !progress.owned.contains(id) || upgrade.hero != null && upgrade.hero != progress.heroClass()) {
			return false;
		}
		List<String> next = new ArrayList<>(equipped(progress, floor).stream().map(Upgrade::id).toList());
		if (next.contains(id)) {
			return false;
		}
		int at = next.indexOf(instead);
		if (at >= 0) {
			next.set(at, id);
		} else if (next.size() < slots(progress, floor)) {
			next.add(id);
		} else {
			return false;
		}
		if (upgrade.clashing(next.stream().map(Upgrade::byId).toList()) != null) {
			return false;
		}
		progress.track().equipped = next;
		return true;
	}
}
