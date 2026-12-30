package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * What Elias's magic looks like. This sends it, client/Rites draws it. Times are seconds from when it's sent, angles are Minecraft's.
 * It never decides what hurts: the marks and the hits do.
 */
public final class Rite {
	public static final int CIRCLE = 0, BEAM = 1, CRUSH = 2, PILLAR = 3, CORRIDOR = 4, DISCHARGE = 5, BURST = 6, MOTES = 7, STREAM = 8, EMERGE = 9, LETTER = 10, UNMAKE = 11, REFLECTION = 12, FALL = 13, RUPTURE = 14, UNBOUND = 15, SMOKE = 16,
			ORB = 17, TEAR = 18, WALL = 19, TENDRILS = 20, WAVE = 21, LEAVES = 22, SHOT = 23, ARCS = 24, SILENCE = 25, STOP = 99;
	/** Colors: his magic, darkness, the last form, stage 3, stone dust, broken wood, warm light, ashes, the last of him, dead leaves, spring. */
	public static final int SKY = 0, DARK = 1, CRIMSON = 2, FADED = 3, DUST = 4, WOOD = 5, WARM = 6, ASH = 7, LAST = 8, LEAF = 9, SPRING = 10;
	private static int seeds;

	private Rite() {
	}

	/** The first three numbers are where it is, or how far from the entity it follows. */
	public static void send(ServerLevel level, int kind, Entity follows, Vec3 near, double seconds, double... values) {
		float[] numbers = new float[values.length];
		for (int i = 0; i < values.length; i++) {
			numbers[i] = (float) values[i];
		}
		Net.near(level, new Net.Rite(kind, follows == null ? -1 : follows.getId(), seeds++ & 0xFFFF, (float) seconds, numbers), near.x, near.z, 120);
	}

	/** Everything that's still on its way comes apart now. */
	public static void stop(ServerLevel level, Vec3 near) {
		send(level, STOP, null, near, 1);
	}

	/** Bits that fly out from a point. up lifts them, falls pulls them down again. */
	static void burst(ServerLevel level, Vec3 at, double when, int many, double speed, double life, double size, int colors, boolean flat, double up, double falls, double wide, double tall) {
		send(level, BURST, null, at, when + life, at.x, at.y, at.z, when, many, speed, life, size, colors, flat ? 1 : 0, up, falls, wide, tall);
	}

	/** Bits that hang around and drift up. */
	static void motes(ServerLevel level, Entity follows, Vec3 at, double seconds, double radius, double high, int many, double size, int colors) {
		send(level, MOTES, follows, follows == null ? at : follows.position(), seconds, at.x, at.y, at.z, radius, high, many, size, colors);
	}

	static Circle circle(Vec3 at, double radius, int stage) {
		return new Circle(at, radius, stage);
	}

	/** One of his formations. It lies on the floor unless it's told to stand. */
	static final class Circle {
		private final double[] v = new double[25];
		private Entity follows;
		private double life = 3;

		private Circle(Vec3 at, double radius, int stage) {
			v[0] = at.x;
			v[1] = at.y;
			v[2] = at.z;
			v[3] = 1;
			v[5] = v[17] = radius;
			v[6] = stage;
			v[8] = 0.4;
			v[9] = 999;
			v[10] = 0.5;
			v[11] = 0.5;
			v[12] = v[13] = 0.2;
			v[14] = 1;
			v[18] = 999;
			v[19] = 1;
			v[20] = 1.25;
		}

		/** Upright, facing this way. */
		Circle stand(double yaw) {
			v[3] = 0;
			v[4] = yaw;
			return this;
		}

		Circle open(double from, double takes) {
			v[7] = from;
			v[8] = takes;
			return this;
		}

		Circle shatter(double at, double takes) {
			v[9] = at;
			v[10] = takes;
			life = at + takes;
			return this;
		}

		/** How strong the color inside is, and when it's at its strongest. */
		Circle fill(double from, double to, double at) {
			v[12] = from;
			v[13] = to;
			v[14] = at;
			v[22] = 1;
			return this;
		}

		Circle spin(double speed) {
			v[11] = speed;
			return this;
		}

		Circle drift(Vec3 perSecond, double from) {
			v[15] = perSecond.x;
			v[16] = perSecond.z;
			v[21] = from;
			return this;
		}

		Circle grow(double radius, double from, double takes) {
			v[17] = radius;
			v[18] = from;
			v[19] = takes;
			return this;
		}

		Circle thick(double thick) {
			v[20] = thick;
			return this;
		}

		/** Goes out now and then, the way his ward does. */
		Circle blinks() {
			v[23] = 1;
			return this;
		}

		Circle shakes(double much) {
			v[24] = much;
			return this;
		}

		/** Where it is counts from this one's feet, and turns with them. */
		Circle follow(Entity entity) {
			follows = entity;
			return this;
		}

		Circle last(double seconds) {
			life = seconds;
			return this;
		}

		void send(ServerLevel level) {
			Rite.send(level, CIRCLE, follows, follows == null ? new Vec3(v[0], v[1], v[2]) : follows.position(), life, v);
		}
	}

	// ---- The Unbound: both sides have to agree where they are ----

	/** Where one of them is, part of the way from 0 to 1, counted from the middle. */
	public static double[] unbound(int which, int many, double part, double radius) {
		double a = which / (double) many * Math.PI * 2 + part * Math.PI * 2 * (which % 2 > 0 ? -0.8 : 0.7), r = Math.sin(part * Math.PI) * (radius + 3 * Math.sin(which * 2 + part * 9));
		return new double[] {Math.cos(a) * r, Math.sin(a) * r};
	}

	/** How far along they are after this many seconds. In the second half of the fight they stop once, for half a second. */
	public static double along(double seconds, double takes, boolean stops) {
		double half = takes / 2, t = stops && seconds > half ? Math.max(half, seconds - 0.7) : seconds;
		return Math.max(0, Math.min(1, t / takes));
	}

	/** Cracks for Crimson Rupture: for each one its corners, x and z by turns. */
	static List<double[]> cracks(java.util.Random random, Vec3 from, int many, double turn, int joints) {
		List<double[]> all = new java.util.ArrayList<>();
		for (int i = 0; i < many; i++) {
			double a = i * Math.PI * 2 / many + turn, x = from.x + Math.cos(a) * 0.8, z = from.z + Math.sin(a) * 0.8;
			double[] crack = new double[joints * 2];
			for (int j = 0; j < joints; j++) {
				crack[j * 2] = x;
				crack[j * 2 + 1] = z;
				double b = a + (random.nextDouble() - 0.5) * 1.1;
				x += Math.cos(b) * 2;
				z += Math.sin(b) * 2;
				a += (random.nextDouble() - 0.5) * 0.3;
			}
			all.add(crack);
		}
		return all;
	}
}
