package net.sean.dungeonmod.spells;

import java.util.Map;
import java.util.Set;

/** The way in from the rest of the mod. Everything else in here is only about what a spell looks like. */
public final class Spells {
	/** Things from the look test that the game has for real: walls to bounce off, and arrows. */
	private static final Map<String, Set<String>> PROPS = Map.of("stray-spark", Set.of("wall", "stone"), "red-harvest", Set.of("oak", "iron", "straw"));
	private static final double AIM = -2; // where every spell was aimed

	private Spells() {
	}

	/** Between the space a spell was drawn in and the real one, along the line from the caster to the aim. */
	public record Frame(double caster, double from, double to, double extra) {
		/** From how it was designed to how far behind the caster it really is. */
		public double world(double z) {
			return z - caster - extra * (1 - near(z));
		}

		/** 1 beside the caster, 0 at the aim. */
		public double near(double z) {
			return z <= from ? 0 : z >= to ? 1 : (z - from) / (to - from);
		}

		public double design(double world) {
			double there = from - caster - extra, here = to - caster;
			return world <= there ? world + caster + extra : world >= here ? world + caster : from + (world - there) / (here - there) * (to - from);
		}
	}

	/** One spell being cast. */
	public static final class Show {
		private final String id;
		private final Obj spell;
		private Obj choices;

		public Show(String id, String choices) {
			this.id = id;
			spell = J.spell(id);
			choose(choices);
		}

		/** What differs from the way it normally looks, like "now=misses". */
		public void choose(String text) {
			choices = J.obj();
			((Arr) spell.get("opts")).forEach(a -> {
				Obj option = (Obj) a[0];
				choices.put((String) option.get("id"), ((Arr) ((Arr) option.get("list")).at(0)).at(0));
				return null;
			});
			for (String one : text.split(",")) {
				String[] parts = one.split("=");
				if (parts.length == 2) {
					choices.put(parts[0].intern(), parts[1].intern());
				}
			}
		}

		public double seconds() {
			return spell.n("dur");
		}

		public boolean isProp(Mat mat) {
			return PROPS.getOrDefault(id, Set.of()).contains(mat.name());
		}

		public Frame frame(double dist, boolean free) {
			double caster = spell.n("cz");
			if (free) {
				return new Frame(caster, 0, 1, 0);
			}
			boolean basic = "Left click".equals(spell.get("slot")), big = J.t(spell.get("ult"));
			double to = caster - (basic ? 1.2 : 1.6), from = basic ? -1.4 : big ? caster - 3 : 0.8;
			return new Frame(caster, from, to, Math.max(0.3 - (to - from), dist - (caster - AIM)));
		}

		/** shot is which of a basic attack's three shots to draw, or -1 for a whole spell. path is where a bouncing one goes: seconds, x, z and the way the wall faces. */
		public synchronized void draw(Cuboids g, double t, int rarity, int shot, double[][] targets, java.util.List<Float> path, double eyeX, double eyeY, double eyeZ) {
			J.only = shot;
			J.flight = path.isEmpty() ? null : flight(path, spell.n("cz"));
			try {
				Spells.draw(id, g, t, rarity, choices, spread(targets, shot), eyeX, eyeY, eyeZ);
			} finally {
				J.only = -1;
				J.flight = null;
			}
		}
	}

	/** The least room a caster needs in front of them for it to land where they aim. */
	public static double least(String id) {
		Obj spell = J.spell(id);
		double caster = spell.n("cz");
		return J.t(spell.get("ult")) ? caster + 2 - 1.1 : "Left click".equals(spell.get("slot")) ? 2.1 : caster + 2 - (caster - 2.4) + 0.3;
	}

	/** They were all made for five enemies. With fewer, some get hit more than once, and with none it lands around the aim. */
	private static Arr spread(double[][] targets, int shot) {
		if (targets.length == 0) {
			return shot >= 0 ? Arr.all(Arr.of(0, AIM), Arr.of(0, AIM), Arr.of(0, AIM), Arr.of(0, AIM), Arr.of(0, AIM)) : J.FOES;
		}
		Object[] all = new Object[Math.max(5, targets.length)];
		for (int i = 0; i < all.length; i++) {
			double[] at = targets[(shot >= 0 ? i + all.length * 3 - shot : i) % targets.length];
			all[i] = Arr.of(at[0], at[1]);
		}
		return Arr.all(all);
	}

	/** The whole way of something that bounces, in small steps like the drawing code wants it. */
	private static Obj flight(java.util.List<Float> path, double caster) {
		Arr points = new Arr(), bounces = new Arr();
		int steps = 1000, corners = path.size() / 4;
		double first = path.get(0), last = path.get((corners - 1) * 4);
		int at = 0;
		for (int i = 0; i <= steps; i++) {
			double t = first + (last - first) * i / steps;
			while (at < corners - 2 && path.get((at + 1) * 4) <= t) {
				at++;
			}
			double t0 = path.get(at * 4), t1 = path.get(at * 4 + 4), u = t1 <= t0 ? 0 : Math.min(1, (t - t0) / (t1 - t0));
			points.push(Arr.of(path.get(at * 4 + 1) + (path.get(at * 4 + 5) - path.get(at * 4 + 1)) * u, caster + path.get(at * 4 + 2) + (path.get(at * 4 + 6) - path.get(at * 4 + 2)) * u));
		}
		for (int i = 1; i < corners - 1; i++) {
			bounces.push(J.obj("t", (double) path.get(i * 4), "x", (double) path.get(i * 4 + 1), "z", caster + path.get(i * 4 + 2), "n", (double) path.get(i * 4 + 3)));
		}
		return J.obj("P", points, "B", bounces);
	}

	/** Adds everything one spell shows at that moment. t is seconds since it began, rarity 0 to 3. */
	static void draw(String id, Cuboids g, double t, double rarity, Obj choices, Arr targets, double eyeX, double eyeY, double eyeZ) {
		Obj env = J.obj("amb", Arr.of(1, 1, 1), "sky", Arr.of(1, 1, 1), "lights", new Arr());
		Kit.perform(J.spell(id), g, t, env, rarity, choices, targets, J.obj("eye", Arr.of(eyeX, eyeY, eyeZ), "look", Arr.of(0, 1, 0)));
	}
}
