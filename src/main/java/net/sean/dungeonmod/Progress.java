package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

/** What a player keeps forever, saved as text on the player: which class they are, and each class's XP, skills and picks. */
public final class Progress {
	private static final Gson GSON = new Gson();

	/** One class's progress. Every class levels by itself. */
	public static final class Track {
		public int xp;
		public Map<String, Integer> nodes = new LinkedHashMap<>();
		/** Slot name to ability id, only for slots that were changed. */
		public Map<String, String> picks = new HashMap<>();
		public boolean kit;
		/** Passive skills they switched off. */
		public List<String> off = new ArrayList<>();
		/** Permanent upgrades in this class's slots. */
		public List<String> equipped = new ArrayList<>();
		/** Run rewards they want to come up, or null while it's left to the game. */
		public List<String> pool;

		public int rank(SkillTree.Node node) {
			return nodes.getOrDefault(node.id(), 0);
		}

		public String picked(HeroClass hero, Slot slot) {
			String pick = picks.get(slot.name());
			// Falls back if the skill was reset or the ability no longer exists.
			return pick != null && Abilities.get(pick) != null && SkillTree.options(hero, this, slot).contains(pick) ? pick : hero.starting(slot);
		}

		/** Puts it on that button. If it was on the other one, they trade places. */
		public void pick(HeroClass hero, Slot slot, String ability) {
			for (Slot other : HeroClass.CHOICES) {
				if (other != slot && picked(hero, other).equals(ability)) {
					picks.put(other.name(), picked(hero, slot));
				}
			}
			picks.put(slot.name(), ability);
		}
	}

	public String hero = HeroClass.BERSERKER.id();
	/** From salvaging, for reforging. Magic items use Aether. */
	public int essence, aether;
	public Map<String, Track> tracks = new HashMap<>();
	/** Permanent stat upgrades by stat id, for shops and quests later. */
	public Map<String, Float> upgrades = new HashMap<>();

	/** Permanent upgrades by id, oldest first. */
	public List<String> owned = new ArrayList<>();
	/** Bosses beaten by id, and which milestones were claimed. */
	public Map<String, Integer> bosses = new HashMap<>();
	public Map<String, List<Integer>> claimed = new HashMap<>();
	/** Titles earned, and the pages of the dungeon's story they found. */
	public List<String> titles = new ArrayList<>(), pages = new ArrayList<>();
	/** Counts everything they pick up, so new things can be sorted first. */
	public int found;

	/** Returns whether it's new. */
	public boolean own(String id) {
		if (Upgrade.byId(id) == null || owned.contains(id)) {
			return false;
		}
		owned.add(id);
		return true;
	}

	public HeroClass heroClass() {
		return HeroClass.byId(hero);
	}

	public Track track() {
		return track(heroClass());
	}

	public Track track(HeroClass which) {
		return tracks.computeIfAbsent(which.id(), id -> new Track());
	}

	public StatBlock upgradeStats() {
		Map<Stat, Float> stats = new java.util.EnumMap<>(Stat.class);
		upgrades.forEach((id, amount) -> {
			if (Stat.byId(id) != null) {
				stats.put(Stat.byId(id), amount);
			}
		});
		return StatBlock.of(stats);
	}

	public String save() {
		return GSON.toJson(this);
	}

	public static Progress load(String text) {
		try {
			Progress loaded = GSON.fromJson(text, Progress.class);
			if (loaded == null) {
				return new Progress();
			}
			loaded.tracks.forEach((hero, track) -> { // skills that aren't in the game anymore give their points back
				if (track != null && track.nodes != null && HeroClass.byId(hero) != null) {
					track.nodes.keySet().removeIf(id -> SkillTree.find(HeroClass.byId(hero), id) == null);
				}
			});
			return loaded;
		} catch (JsonSyntaxException broken) {
			DungeonMod.LOGGER.error("Couldn't read saved progress, starting fresh: {}", text, broken);
			return new Progress();
		}
	}
}
