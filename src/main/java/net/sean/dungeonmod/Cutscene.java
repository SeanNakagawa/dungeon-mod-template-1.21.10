package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A camera sequence. Positions are blocks from where it's played: x to the side, y up, z forward, and they turn with it,
 * so one cutscene works in any room.
 *
 * new Cutscene("id").shot(60, 0,3,-8, 0,2,0, 4,3,-6, 0,2,0).title(10, 50, "Name", "Subtitle").fade(0, 10, true)
 */
public final class Cutscene {
	/** Moves the camera from one spot to another while looking from one point to another. */
	public record Shot(int start, int ticks, double[] from, double[] lookFrom, double[] to, double[] lookTo) {
	}

	public record Text(int start, int ticks, String title, String subtitle) {
	}

	/** To black, or in from black. */
	public record Fade(int start, int ticks, boolean in) {
	}

	/** Something somebody says, at the bottom of the screen. */
	public record Line(int start, int ticks, String text) {
	}

	private static final Map<String, Cutscene> ALL = new HashMap<>();

	/** What's in data/dungeon-mod/films.json: where the camera is and what it looks at every other tick, and how much it shakes. */
	private static final class Film {
		int ticks, old;
		float[][] view;
		List<List<Object>> lines;
	}

	private static void films() {
		try (java.io.Reader reader = new java.io.InputStreamReader(Cutscene.class.getResourceAsStream("/data/dungeon-mod/films.json"), java.nio.charset.StandardCharsets.UTF_8)) {
			Map<String, Film> films = new com.google.gson.Gson().fromJson(reader, new com.google.gson.reflect.TypeToken<Map<String, Film>>() {
			}.getType());
			films.forEach((id, film) -> {
				Cutscene cutscene = new Cutscene(id);
				cutscene.ticks = film.ticks;
				cutscene.view = film.view;
				cutscene.memory = film.old > 0;
				for (List<Object> line : film.lines) {
					cutscene.lines.add(new Line(((Number) line.get(0)).intValue(), ((Number) line.get(1)).intValue(), (String) line.get(2)));
				}
			});
		} catch (java.io.IOException problem) {
			throw new java.io.UncheckedIOException(problem);
		}
		for (String id : List.of("story_flash1", "story_flash2", "story_drain", "story_wave", "story_summon")) { // from one time or place to another
			get(id).fade(0, 12, true);
		}
		for (String id : List.of("story_arrive", "story_flash1", "story_flash2", "story_death")) {
			get(id).fade(get(id).ticks - 11, 11, false);
		}
	}

	/** Moments in a fight where everybody keeps their own eyes. Only the lines and the fades are shown. */
	private static Cutscene free(String id, double seconds, Object... lines) {
		Cutscene scene = new Cutscene(id);
		scene.free = true;
		scene.ticks = (int) (seconds * 20);
		for (int i = 0; i < lines.length; i += 4) {
			int start = (int) (((Number) lines[i]).doubleValue() * 20);
			scene.lines.add(new Line(start, (int) (((Number) lines[i + 1]).doubleValue() * 20) - start, lines[i + 2] + ": " + lines[i + 3]));
		}
		return scene;
	}

	/** Elias's. The times are the ones his moves in them were made with, and the first scene starts at second 9 of its move. */
	private static void elias() {
		free("elias_turning", 10, 1.2, 2.6, "Elias", "What...?", 5, 7.6, "Elias", "Do you have any idea what you're interrupting?", 8, 9.9, "Elias", "Please. I'm working.");
		free("elias_apparition", 26, 9.4, 11.2, "Elias", "You're here again...", 11.8, 14, "Elias", "I'm getting closer. I know I am.", 14.4, 16, "Elias", "Just a little longer...", 22.6, 25.6, "Elias", "You made her leave.");
		free("elias_separation", 23, 7.3, 9.6, "Elias", "WHERE ARE YOU?!").fade(196, 10, false).fade(206, 12, true);
		// Placeholder: what he says at the end of this one isn't decided.
		free("elias_memory", 32.5, 10.6, 12, "Elias", "Elizabeth...", 14, 16.2, "Elizabeth", "Elias, are these for me?", 18.2, 20.4, "Elizabeth", "I thought you'd never ask.", 28.4, 31.4, "Elias", "...").fade(632, 16, false);
		free("elias_reunion", 57, 9, 11.2, "Elizabeth", "It's time, my love.", 11.8, 14.4, "Elias", "I can do this. I can bring you back...", 14.6, 17.2, "Elias", "We can have the life we were meant to have...", 18.4, 21.8, "Elizabeth",
				"You don't have to anymore. Come home.", 40.4, 43, "Elias", "I'm coming, my love.").fade(892, 28, false).fade(924, 34, true);
	}

	static {
		films();
		elias();
		// Placeholder: the same shots for every boss, with its own name.
		for (Bosses.Boss boss : Bosses.ALL) {
			if (boss.id().equals("throne_knight")) { // down the whole hall first
				new Cutscene("intro_throne_knight").fade(22, 14, true).shot(85, 5, 3.2, -33, 0, 6, 10, 2, 4.6, -9, 0, 5.4, 23)
						.shot(75, 5.2, 6, 13, -0.2, 5.4, 23.2, 3.4, 5.4, 15.4, -0.1, 5.3, 23.2).title(98, 52, boss.name(), boss.title());
				continue;
			}
			if (boss.id().equals("hanged_seraph")) { // it takes its time to get up
				new Cutscene("intro_hanged_seraph").fade(22, 14, true).shot(95, 8, 1.4, -13, 0, 1.5, 0, 5.5, 2.4, -11.5, 0, 3, 0)
						.shot(85, -7, 1.2, -11, 0, 4.6, 0, -4.5, 1.6, -11.5, 0, 5.2, 0).title(122, 44, boss.name(), boss.title()).fade(172, 8, false);
				continue;
			}
			if (boss.id().equals("aurelia")) { // hers was filmed, and only needs her name
				get("intro_aurelia").fade(0, 14, true).title(128, 50, boss.name(), boss.title()).fade(178, 10, false);
				get("aurelia_fall").fade(0, 8, true);
				get("aurelia_mirror").fade(0, 6, true);
				get("aurelia_death").fade(0, 8, true).fade(168, 12, false);
				continue;
			}
			if (boss.id().equals("elias")) { // Placeholder: his opening is still to be made. Down the library to where he works
				new Cutscene("intro_elias").fade(22, 14, true).shot(95, 0, 4.2, 24, 0, 5, -24, -5, 3.6, 6, 0, 4.6, -24)
						.shot(75, 6, 3.2, -9, 0, 3.6, -24, 3.4, 3, -14, 0, 3.4, -24).title(108, 50, boss.name(), boss.title()).fade(162, 8, false);
				continue;
			}
			if (boss.id().equals("hollow_stag") || boss.id().equals("reliquary")) { // these don't fit in the usual picture
				new Cutscene("intro_" + boss.id()).fade(22, 14, true)
						.shot(70, 13, 2, -17, 0, 4, 0, 7, 2.5, -15, 0, 5, 0)
						.shot(45, -6, 1, -9, 0, 6, 0, -4, 1.6, -11, 0, 6.5, 0).title(76, 38, boss.name(), boss.title())
						.fade(107, 8, false);
				continue;
			}
			new Cutscene("intro_" + boss.id()).fade(22, 14, true)
					.shot(70, 9, 2.5, -12, 0, 2, 0, 5, 3, -9, 0, 3, 0)
					.shot(45, -3, 1.2, -5, 0, 3.2, 0, 3, 1.6, -5, 0, 3.6, 0).title(76, 38, boss.name(), boss.title())
					.fade(107, 8, false);
		}
	}

	public final String id;
	public final List<Shot> shots = new ArrayList<>();
	public final List<Text> texts = new ArrayList<>();
	public final List<Fade> fades = new ArrayList<>();
	public final List<Line> lines = new ArrayList<>();
	/** For the ones that were filmed: six numbers for the camera and one for the shaking, every other tick. */
	public float[][] view;
	/** Something that happened long ago. */
	public boolean memory;
	/** Everyone keeps their own camera, and can walk around. */
	public boolean free;
	public int ticks;

	public Cutscene(String id) {
		this.id = id;
		ALL.put(id, this);
	}

	private Cutscene() {
		id = "";
	}

	/** id:40 is the same one without its first 40 ticks, and id:40:90 only what's between those two. They fade in, because it's another place. */
	public static Cutscene get(String id) {
		String[] parts = id.split(":");
		if (parts.length < 2) {
			return ALL.get(id);
		}
		Cutscene whole = ALL.get(parts[0]);
		int from = Integer.parseInt(parts[1]), to = whole == null ? 0 : parts.length > 2 ? Integer.parseInt(parts[2]) : whole.ticks;
		if (whole == null || whole.view == null || from >= to) {
			return null;
		}
		Cutscene part = new Cutscene();
		part.ticks = to - from;
		part.memory = whole.memory;
		part.view = java.util.Arrays.copyOfRange(whole.view, from / 2, Math.min(whole.view.length, to / 2 + 1));
		whole.lines.stream().filter(line -> line.start >= from && line.start < to).forEach(line -> part.lines.add(new Line(line.start - from, line.ticks, line.text)));
		return part.fade(4, 14, true).fade(part.ticks - 9, 9, false);
	}

	public static List<String> ids() {
		return List.copyOf(ALL.keySet());
	}

	/** Adds a shot after the last one: camera, what it looks at, then where both end up. */
	public Cutscene shot(int ticks, double x, double y, double z, double lookX, double lookY, double lookZ,
			double toX, double toY, double toZ, double lookToX, double lookToY, double lookToZ) {
		shots.add(new Shot(this.ticks, ticks, new double[] {x, y, z}, new double[] {lookX, lookY, lookZ},
				new double[] {toX, toY, toZ}, new double[] {lookToX, lookToY, lookToZ}));
		this.ticks += ticks;
		return this;
	}

	public Cutscene title(int start, int ticks, String title, String subtitle) {
		texts.add(new Text(start, ticks, title, subtitle));
		return this;
	}

	public Cutscene fade(int start, int ticks, boolean in) {
		fades.add(new Fade(start, ticks, in));
		return this;
	}
}
