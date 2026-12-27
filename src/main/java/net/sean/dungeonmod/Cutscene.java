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

	private static final Map<String, Cutscene> ALL = new HashMap<>();

	static {
		// Placeholder: the same shots for every boss, with its own name.
		for (Bosses.Boss boss : Bosses.ALL) {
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
	public int ticks;

	public Cutscene(String id) {
		this.id = id;
		ALL.put(id, this);
	}

	public static Cutscene get(String id) {
		return ALL.get(id);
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
