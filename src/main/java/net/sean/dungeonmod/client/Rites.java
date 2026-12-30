package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Actor;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Rite;

/** Draws Elias's magic: formations that can't hold themselves together, what comes out of them, and the darkness that leaks out of him. See Rite for what the server says about it. */
public final class Rites {
	private static final double TAU = Math.PI * 2;
	private static final int[][] COLORS = {{0x9CC6F7, 0xE9F3FF, 0x5F92DA}, {0x07070C, 0x11121B, 0x1B1D29}, {0xC42A3E, 0xEE4A50, 0x7D1626, 0x0A0A10}, {0xAAA5A8, 0xD2CDCE, 0x0E0F18, 0xB3293D}, {0x6E6964, 0x8B8078, 0x0E0F18},
			{0x6B4630, 0x7A2F33, 0xDDD3BA, 0x2F4A72, 0xC9BD9C}, {0xFFF1CF, 0xB9D6FB, 0xFFF1CF}, {0x9A9AA8, 0x30415F, 0x7D3F22}, {0xCFE0F7, 0xCFE0F7, 0x0E0F18}, {0x9B9284, 0x77706A, 0x8B8173}, {0x83AD55, 0x83AD55, 0xE8EEF8}};
	private static final int[] DARK = COLORS[Rite.DARK];
	/** The colors of a formation in his first, third and fourth stage. */
	private static final int[] CALM = {0x9CC6F7, 0xE9F3FF, 0x5F92DA, 0x9CC6F7}, FADED = {0xAAA5A8, 0xD2CDCE, 0x6D696F, 0xA63A40, 0x7C7478, 0x8C2F36, 0x0E0F18}, LOST = {0xC42A3E, 0x8D8589, 0x0E0F18, 0xE03A45, 0xA49CA1, 0x7D1626, 0x0E0F18};

	private static final class Shown {
		private final Net.Rite rite;
		private final float[] v;
		private int age, stopped = -1;

		private Shown(Net.Rite rite) {
			this.rite = rite;
			v = rite.values();
		}
	}

	private static final List<Shown> SHOWN = new ArrayList<>();
	private static float warp, warpBefore;

	private Rites() {
	}

	static void clear() {
		SHOWN.clear();
		warp = warpBefore = 0;
	}

	/** For tests: how many are being drawn. */
	public static int count() {
		return SHOWN.size();
	}

	static void add(Net.Rite rite) {
		if (rite.kind() == Rite.STOP) {
			SHOWN.forEach(shown -> shown.stopped = shown.stopped < 0 ? shown.age : shown.stopped);
		} else if (rite.values().length >= 3 && SHOWN.size() < 220) {
			SHOWN.add(new Shown(rite));
		}
	}

	static void tick(Minecraft client) {
		SHOWN.removeIf(shown -> ++shown.age > shown.rite.seconds() * 20 || shown.stopped >= 0 && shown.age - shown.stopped > 12 || shown.rite.entity() >= 0 && client.level.getEntity(shown.rite.entity()) == null);
		warpBefore = warp;
		warp += ((Overlay.has(client.player.getId(), net.sean.dungeonmod.Status.WARPED) ? 1 : 0) - warp) * 0.09F;
	}

	/** How much the room bends for whoever is playing here. */
	public static float warp(float partial) {
		float now = warpBefore + (warp - warpBefore) * partial;
		return now < 0.01F ? 0 : now;
	}

	/** How far the picture is tilted, in radians. */
	public static float tilt(float partial) {
		float much = warp(partial), time = seconds();
		return much * (0.13F * Mth.sin(time * 0.9F) + 0.05F * Mth.sin(time * 2.1F));
	}

	private static float seconds() {
		return Util.getMillis() % 3600000 / 1000F;
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null) {
				return;
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			List<LivingEntity> bodies = new ArrayList<>();
			List<Entity> leaking = new ArrayList<>();
			for (Entity entity : client.level.entitiesForRendering()) {
				String look = entity instanceof Beast beast ? beast.move().equals("hidden") || beast.move().equals("vanish") ? "" : beast.look() : entity instanceof Actor actor && !actor.move().startsWith("story") ? actor.look() : "";
				if (entity instanceof Actor actor) {
					Sky.sees(actor.look());
				}
				if ((look.equals("elias") || look.equals("elias_hollow")) && entity.distanceToSqr(camera) < 60 * 60) {
					leaking.add(entity);
				}
			}
			boolean sky = Sky.changes();
			if (SHOWN.isEmpty() && leaking.isEmpty() && !sky) {
				return;
			}
			List<Shown> now = List.copyOf(SHOWN);
			PoseStack poses = context.poseStack();
			SubmitNodeCollector collector = context.submitNodeCollector();
			for (Shown shown : now) {
				if (shown.rite.kind() == Rite.REFLECTION || shown.rite.kind() == Rite.UNBOUND) {
					copies(shown, (shown.age + partial) / 20, poses, collector, camera);
				}
			}
			collector.submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
				Pen pen = new Pen(pose, buffer, camera);
				if (sky) {
					Sky.draw(pen);
				}
				for (Entity entity : leaking) {
					Vec3 at = entity.getPosition(partial);
					float yaw = entity instanceof LivingEntity living ? Mth.rotLerp(partial, living.yBodyRotO, living.yBodyRot) : entity.getYRot();
					boolean hollow = entity instanceof Beast beast ? beast.look().equals("elias_hollow") : ((Actor) entity).look().equals("elias_hollow");
					if (hollow) {
						smoke(pen, at.x, at.y, at.z, yaw, seconds() + entity.getId());
					} else {
						shed(pen, at.x, at.y, at.z, seconds() + entity.getId());
					}
				}
				for (Shown shown : now) {
					draw(client, pen, shown, partial);
				}
			});
		});
	}

	/** For finding out why it doesn't show. */
	public static String sky(float away) {
		Sky.away = away;
		return Sky.seen + " " + (Util.getMillis() - Sky.last) + "ms " + Sky.r + " " + Sky.g + " " + Sky.b + " " + Sky.glow + " far " + Minecraft.getInstance().options.getEffectiveRenderDistance();
	}

	/** His places aren't under the game's own sky. This hangs in front of it, and the scenery says which one it is. */
	private static final class Sky {
		private static float away = 250;
		private static final int AROUND = 28;
		/** How high each ring is, from straight down to straight up. The horizon gets most of them. */
		private static final float[] RINGS = {-1, -0.7F, -0.45F, -0.3F, -0.2F, -0.12F, -0.05F, 0.02F, 0.09F, 0.16F, 0.24F, 0.34F, 0.5F, 0.75F, 1};
		private static final int LIBRARY = 0x17151A, ALIVE = 0xF0D9B4, DEAD = 0xAEB0B8, NOTHING = 0x030305;
		private static String seen = "";
		private static long last, before;
		private static float r, g, b, glow, blood;

		static void sees(String look) {
			String now = look.startsWith("library_") ? "library" : look.equals("yard_far_alive") ? "alive" : look.equals("yard_far_dead") ? "dead" : look.startsWith("void_") ? "void" : "";
			if (!now.isEmpty()) {
				seen = now;
				last = Util.getMillis();
			}
		}

		static boolean changes() {
			long now = Util.getMillis();
			if (now - last > 1500) { // it stays for a moment, so nothing flashes while a place is put away
				before = 0;
				return false;
			}
			int want = switch (seen) {
				case "alive" -> ALIVE;
				case "dead" -> DEAD;
				case "void" -> NOTHING;
				default -> LIBRARY;
			};
			boolean nothing = seen.equals("void");
			float much = before == 0 ? 1 : Math.min(1, (now - before) / 700F);
			before = now;
			r += ((want >> 16 & 255) - r) * much;
			g += ((want >> 8 & 255) - g) * much;
			b += ((want & 255) - b) * much;
			glow += ((nothing ? 1 : 0) - glow) * much;
			blood += ((nothing && !ClientState.boss.name.isEmpty() && ClientState.boss.part < 0.5F ? 1 : 0) - blood) * much;
			return true;
		}

		private static int color(float high) {
			float haze = (float) Math.exp(-Math.pow((high - 0.04) * 3.6, 2)) * glow * 0.85F;
			float one = Mth.lerp(haze, r, 56 + 20 * blood), two = Mth.lerp(haze, g, 59 - 46 * blood), three = Mth.lerp(haze, b, 76 - 57 * blood);
			return 0xFF000000 | (int) Mth.clamp(one, 0, 255) << 16 | (int) Mth.clamp(two, 0, 255) << 8 | (int) Mth.clamp(three, 0, 255);
		}

		static void draw(Pen pen) {
			for (int ring = 1; ring < RINGS.length; ring++) {
				float low = RINGS[ring - 1], high = RINGS[ring], lowWide = Mth.sqrt(1 - low * low) * away, highWide = Mth.sqrt(1 - high * high) * away;
				int under = color(low), over = color(high);
				for (int i = 0; i < AROUND; i++) {
					double a = TAU * i / AROUND, c = TAU * (i + 1) / AROUND;
					pen.far(Math.cos(a) * lowWide, low * away, Math.sin(a) * lowWide, under);
					pen.far(Math.cos(c) * lowWide, low * away, Math.sin(c) * lowWide, under);
					pen.far(Math.cos(c) * highWide, high * away, Math.sin(c) * highWide, over);
					pen.far(Math.cos(a) * highWide, high * away, Math.sin(a) * highWide, over);
				}
			}
		}
	}

	// ---- What everything's drawn with ----

	/** Works in the world's own coordinates. Nothing in here makes objects, because there can be thousands of pieces. */
	private static final class Pen {
		private final PoseStack.Pose pose;
		private final VertexConsumer buffer;
		private final double cx, cy, cz;
		private float alpha = 1;

		private Pen(PoseStack.Pose pose, VertexConsumer buffer, Vec3 camera) {
			this.pose = pose;
			this.buffer = buffer;
			cx = camera.x;
			cy = camera.y;
			cz = camera.z;
		}

		private void at(double x, double y, double z, int color) {
			buffer.addVertex(pose, (float) (x - cx), (float) (y - cy), (float) (z - cz)).setColor(color);
		}

		/** From where you are, not from the middle of the world. */
		void far(double x, double y, double z, int color) {
			buffer.addVertex(pose, (float) x, (float) y, (float) z).setColor(color);
		}

		private int color(int rgb, double much) {
			return (int) (Math.max(0, Math.min(1, much * alpha)) * 255) << 24 | rgb & 0xFFFFFF;
		}

		/** A square bit that faces you, turned a little. long_ stretches it. */
		void bit(double x, double y, double z, double size, int rgb, double turn, double much) {
			if (size < 0.004 || much * alpha < 0.02) {
				return;
			}
			double dx = x - cx, dy = y - cy, dz = z - cz, far = Math.sqrt(dx * dx + dy * dy + dz * dz), flat = Math.sqrt(dx * dx + dz * dz);
			if (far < 0.3) {
				return;
			}
			double rx = flat < 1e-4 ? 1 : -dz / flat, rz = flat < 1e-4 ? 0 : dx / flat, ux = -rz * dy / far, uy = (rz * dx - rx * dz) / far, uz = rx * dy / far;
			double c = Math.cos(turn) * size / 2, s = Math.sin(turn) * size / 2;
			double ax = rx * c + ux * s, ay = uy * s, az = rz * c + uz * s, bx = ux * c - rx * s, by = uy * c, bz = uz * c - rz * s;
			int color = color(rgb, much);
			at(x - ax - bx, y - ay - by, z - az - bz, color);
			at(x + ax - bx, y + ay - by, z + az - bz, color);
			at(x + ax + bx, y + ay + by, z + az + bz, color);
			at(x - ax + bx, y - ay + by, z - az + bz, color);
		}

		void bit(double x, double y, double z, double size, int rgb, double turn) {
			bit(x, y, z, size, rgb, turn, 1);
		}

		/** A strip that always turns its face to you. */
		void line(double ax, double ay, double az, double bx, double by, double bz, double wide, int rgb, double much) {
			if (wide < 0.003 || much * alpha < 0.02) {
				return;
			}
			double wx = bx - ax, wy = by - ay, wz = bz - az, mx = (ax + bx) / 2 - cx, my = (ay + by) / 2 - cy, mz = (az + bz) / 2 - cz;
			double sx = wy * mz - wz * my, sy = wz * mx - wx * mz, sz = wx * my - wy * mx, long_ = Math.sqrt(sx * sx + sy * sy + sz * sz);
			if (long_ < 1e-6) {
				return;
			}
			double k = wide / 2 / long_;
			sx *= k;
			sy *= k;
			sz *= k;
			int color = color(rgb, much);
			at(ax + sx, ay + sy, az + sz, color);
			at(ax - sx, ay - sy, az - sz, color);
			at(bx - sx, by - sy, bz - sz, color);
			at(bx + sx, by + sy, bz + sz, color);
		}

		void line(double ax, double ay, double az, double bx, double by, double bz, double wide, int rgb) {
			line(ax, ay, az, bx, by, bz, wide, rgb, 1);
		}

		/** A strip that lies on the floor. */
		void flat(double ax, double az, double bx, double bz, double y, double wide, int rgb, double much) {
			double wx = bx - ax, wz = bz - az, long_ = Math.sqrt(wx * wx + wz * wz);
			if (long_ < 1e-6 || wide < 0.003) {
				return;
			}
			double sx = -wz / long_ * wide / 2, sz = wx / long_ * wide / 2;
			int color = color(rgb, much);
			at(ax + sx, y, az + sz, color);
			at(ax - sx, y, az - sz, color);
			at(bx - sx, y, bz - sz, color);
			at(bx + sx, y, bz + sz, color);
		}

		void quad(double ax, double ay, double az, double bx, double by, double bz, double gx, double gy, double gz, double dx, double dy, double dz, int rgb, double much, double end) {
			int color = color(rgb, much), last = color(rgb, end);
			at(ax, ay, az, color);
			at(bx, by, bz, color);
			at(gx, gy, gz, last);
			at(dx, dy, dz, last);
		}
	}

	private static double rnd(int a, int b, int c) {
		int mix = a * 0x9E3779B1 ^ b * 0x85EBCA77 ^ c * 0xC2B2AE3D;
		mix = (mix ^ mix >>> 15) * 0x2C1B3C6D;
		mix = (mix ^ mix >>> 12) * 0x297A2D39;
		return ((mix ^ mix >>> 15) & 0xFFFF) / 65536.0;
	}

	private static double rnd(int a, int b) {
		return rnd(a, b, 0);
	}

	private static double part(double t, double from, double to) {
		return Math.max(0, Math.min(1, (t - from) / (to - from)));
	}

	private static double ease(double t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	private static double mix(double a, double b, double k) {
		return a + (b - a) * k;
	}

	private static int step(double t) {
		return (int) Math.floor(t);
	}

	// ---- Small things made of them ----

	private static void burst(Pen pen, double t, double x, double y, double z, int many, double speed, double life, double size, int[] colors, int seed, boolean flat, double up, double falls, double wide, double tall, double floor) {
		if (t < 0 || t > life) {
			return;
		}
		double drag = (1 - Math.exp(-t * 2.2)) / 2.2, left = 1 - Math.pow(t / life, 3);
		for (int i = 0; i < many; i++) {
			int r = i + seed * 131;
			double a = rnd(r, 1) * TAU, h = rnd(r, 2) * 2 - 1, q = Math.sqrt(1 - h * h) * (flat ? 1.6 : 1), v = speed * (0.35 + 0.65 * rnd(r, 3)) * drag;
			pen.bit(x + Math.cos(a) * q * v + wide * (rnd(r, 6) - 0.5), Math.max(floor + 0.05, y + ((flat ? Math.abs(h) * 0.3 : h) + up) * v - falls * t * t / 2 + tall * (rnd(r, 7) - 0.5)), z + Math.sin(a) * q * v + wide * (rnd(r, 8) - 0.5),
					size * (0.4 + rnd(r, 4)) * left, colors[i % colors.length], t * (2 + rnd(r, 5) * 6) + i);
		}
	}

	private static void burst(Pen pen, double t, double x, double y, double z, int many, double speed, double life, double size, int[] colors, int seed, boolean flat, double up, double falls) {
		burst(pen, t, x, y, z, many, speed, life, size, colors, seed, flat, up, falls, 0, 0, y - 0.6);
	}

	private static void motes(Pen pen, double t, double x, double y, double z, double r, double high, int many, double size, int[] colors, int seed, boolean up) {
		for (int j = 0; j < many; j++) {
			double u = Mth.frac(t * (0.5 + rnd(j, seed)) * 1.2 + rnd(j, seed, 2)), a = j * 2.4 + t * (rnd(j, 3) - 0.5) * 3, q = r * Math.sqrt(rnd(j, seed, 4));
			pen.bit(x + Math.cos(a) * q, y + (up ? u : 1 - u) * high, z + Math.sin(a) * q, size * (0.4 + rnd(j, 5)) * Math.sin(u * Math.PI), colors[j % colors.length], u * 7 + j);
		}
	}

	private static void helix(Pen pen, double t, double x, double z, double r, double y0, double y1, double turns, double wide, int color, double phase) {
		double px = 0, py = 0, pz = 0;
		for (int i = 0; i <= 30; i++) {
			double u = i / 30.0, q = u * turns * TAU + t * 9 + phase, rr = r * (1 + 0.18 * Math.sin(u * 17 + t * 13)), nx = x + Math.cos(q) * rr, ny = mix(y0, y1, u), nz = z + Math.sin(q) * rr;
			if (i > 0) {
				pen.line(px, py, pz, nx, ny, nz, wide, color);
			}
			px = nx;
			py = ny;
			pz = nz;
		}
	}

	private static void arc(Pen pen, double t, double ax, double ay, double az, double bx, double by, double bz, double wild, double wide, int color, int seed, int pieces) {
		int f = step(t * 22);
		double px = ax, py = ay, pz = az;
		for (int i = 1; i <= pieces; i++) {
			double u = i / (double) pieces, j = i == pieces ? 0 : wild * Math.sin(u * Math.PI) + wild * 0.3;
			double nx = mix(ax, bx, u) + (rnd(i, f, seed) - 0.5) * j, ny = mix(ay, by, u) + (rnd(i, f, seed + 2) - 0.5) * j, nz = mix(az, bz, u) + (rnd(i, f, seed + 4) - 0.5) * j;
			pen.line(px, py, pz, nx, ny, nz, wide, color);
			px = nx;
			py = ny;
			pz = nz;
		}
	}

	/** A thick strand of darkness from a over b to c. */
	private static void strand(Pen pen, double t, double ax, double ay, double az, double bx, double by, double bz, double gx, double gy, double gz, double from, double to, double wobble) {
		double px = ax, py = ay, pz = az;
		for (int i = 1; i <= 12; i++) {
			double u = i / 12.0, v = 1 - u, e = Math.sin(u * Math.PI) * wobble, k0 = v * v, k1 = 2 * u * v, k2 = u * u;
			// The middle point is on the curve, not beside it.
			double mx = bx * 2 - (ax + gx) / 2, my = by * 2 - (ay + gy) / 2, mz = bz * 2 - (az + gz) / 2;
			double nx = ax * k0 + mx * k1 + gx * k2 + Math.sin(t * 3 + u * 9) * e, ny = ay * k0 + my * k1 + gy * k2 + Math.cos(t * 2.6 + u * 8) * e, nz = az * k0 + mz * k1 + gz * k2;
			double w = mix(from, to, u);
			pen.line(px, py, pz, nx, ny, nz, w, DARK[i % 3], 0.95);
			pen.bit(nx, ny, nz, w * 1.15, DARK[(i + 1) % 3], u * 9 + t, 0.9);
			px = nx;
			py = ny;
			pz = nz;
		}
	}

	private static void ring(Pen pen, double x, double y, double z, double r, double wide, int color, double much, int pieces) {
		for (int i = 0; i < pieces; i++) {
			double a = i * TAU / pieces, b = (i + 1) * TAU / pieces;
			pen.line(x + Math.cos(a) * r, y, z + Math.sin(a) * r, x + Math.cos(b) * r, y, z + Math.sin(b) * r, wide, color, much);
		}
	}

	// ---- What leaks out of him all the time ----

	/** Pieces that fall out of him and find their way back. */
	private static void shed(Pen pen, double x, double y, double z, double t) {
		for (int i = 0; i < 34; i++) {
			double w = Math.sin(Mth.frac(t * 0.33 + rnd(i, 0)) * Math.PI), a = i * 2.4;
			if (w > 0.12) {
				pen.bit(x + Math.cos(a) * (0.3 + w * 0.75), y + 0.3 + rnd(i, 3) * 1.7 + w * 0.2, z + Math.sin(a) * (0.2 + w * 0.6), 0.045 + rnd(i, 2) * 0.06, i % 5 > 0 ? 0x0A0B12 : 0x2F4A72, t * 2 + i);
			}
		}
	}

	private static void smoke(Pen pen, double x, double y, double z, double yaw, double t) {
		double rad = Math.toRadians(yaw), fx = -Math.sin(rad), fz = Math.cos(rad);
		for (int i = 0; i < 100; i++) {
			double u = Mth.frac(t * (0.25 + rnd(i, 1) * 0.3) + rnd(i, 0)), a = i % 46 / 46.0 * TAU, r = 0.3 + u * (0.6 + rnd(i, 2) * 0.8);
			double back = Math.cos(a) * r * 0.8 - 0.25, side = Math.sin(a) * r;
			pen.bit(x + fx * back + fz * side, y + 0.2 + rnd(i, 3) * 1.7 + u * 1.4, z + fz * back - fx * side, 0.05 + 0.17 * Math.sin(u * Math.PI), DARK[i % 3], a + t * 0.3, 0.9);
		}
		for (int j = 0; j < 6; j++) {
			double q = j / 6.0 * TAU + t * 0.25, s = rnd(j, step(t * 1.5 + j * 0.3)) > 0.5 ? 1 : 0.5;
			strand(pen, t + j, x - fx * 0.15, y + 1.5, z - fz * 0.15, x + Math.cos(q) * 0.9, y + 2.1 + Math.sin(t * 2 + j) * 0.4, z + Math.sin(q) * 0.9, x + Math.cos(q + 0.7) * 1.9 * s, y + 1.9 + Math.sin(t * 1.4 + j * 2) * 0.9, z + Math.sin(q + 0.7) * 1.9 * s, j > 2 ? 0.12 : 0.18, 0.04, 0.2);
		}
		if (rnd(step(t * 5), 3) > 0.55) {
			int f = step(t * 9);
			for (int i = 0; i < 2; i++) {
				double px = x + rnd(i, f) - 0.5, py = y + 0.6 + rnd(i, f, 2) * 1.6, pz = z + rnd(i, f, 5) * 0.5 - 0.25;
				for (int j = 0; j < 4; j++) {
					double nx = px + (rnd(j, i, f) - 0.5) * 0.9, ny = py + (rnd(j, i, f + 3) - 0.5) * 0.9, nz = pz + (rnd(j, i + 4, f) - 0.5) * 0.9;
					pen.line(px, py, pz, nx, ny, nz, 0.026, j % 2 > 0 ? 0xEE4A50 : 0xC42A3E);
					px = nx;
					py = ny;
					pz = nz;
				}
			}
		}
	}

	// ---- A formation ----

	/** Where a piece is in a circle one wide, how long it is, which way, how thick, and which ring it turns with. */
	private record Piece(double x, double y, double long_, double turn, double wide, int ring) {
	}

	private static final Piece[][] FORMS = new Piece[8][];

	private static void piece(List<Piece> to, double ax, double ay, double bx, double by, double wide, int ring) {
		to.add(new Piece((ax + bx) / 2, (ay + by) / 2, Math.hypot(bx - ax, by - ay), Math.atan2(by - ay, bx - ax), wide, ring));
	}

	private static void hoop(List<Piece> to, double r, int many, double wide, int ring, int gap) {
		for (int i = 0; i < many; i++) {
			if (gap == 0 || i % gap > 0) {
				double a = i * TAU / many, b = (i + 1) * TAU / many;
				piece(to, Math.cos(a) * r, Math.sin(a) * r, Math.cos(b) * r, Math.sin(b) * r, wide, ring);
			}
		}
	}

	private static final double[][] STROKES = {{-0.03, -0.06, -0.03, 0.06}, {-0.03, 0.06, 0.04, 0.02}, {0.04, 0.02, -0.03, -0.01}, {0.04, -0.06, 0.04, 0.06}, {-0.03, -0.06, 0.04, -0.06}, {0, -0.06, 0, 0.05}};

	private static Piece[] form(int seed) {
		int which = seed & 7;
		if (FORMS[which] == null) {
			List<Piece> all = new ArrayList<>();
			hoop(all, 1, 40, 0.024, 0, 0);
			hoop(all, 0.93, 40, 0.012, 0, 5);
			hoop(all, 0.7, 28, 0.018, 1, 0);
			hoop(all, 0.42, 20, 0.014, 2, 0);
			int points = new int[] {5, 7, 8, 6}[which % 4], over = new int[] {2, 3, 3, 2}[which % 4];
			for (int i = 0; i < points; i++) {
				double a = i * TAU / points, b = (i + over) * TAU / points;
				for (int q = 0; q < 3; q++) {
					piece(all, mix(Math.cos(a), Math.cos(b), q / 3.0) * 0.7, mix(Math.sin(a), Math.sin(b), q / 3.0) * 0.7, mix(Math.cos(a), Math.cos(b), (q + 1) / 3.0) * 0.7, mix(Math.sin(a), Math.sin(b), (q + 1) / 3.0) * 0.7, 0.013, 1);
				}
			}
			for (int i = 0; i < 18; i++) { // letters between the rings
				for (int q = 0; q < 6; q++) {
					if (rnd(i, q, which) > 0.45) {
						double[] s = STROKES[q];
						double a = i * TAU / 18, r = 0.815 + s[1], e = 0.815 + s[3], one = a + s[0] / r, two = a + s[2] / e;
						piece(all, Math.cos(one) * r, Math.sin(one) * r, Math.cos(two) * e, Math.sin(two) * e, 0.014, 3);
					}
				}
			}
			for (int i = 0; i < 6; i++) {
				double a = i * TAU / 6 + 0.2;
				piece(all, Math.cos(a) * 0.2, Math.sin(a) * 0.2, Math.cos(a) * 0.42, Math.sin(a) * 0.42, 0.012, 2);
			}
			FORMS[which] = all.toArray(new Piece[0]);
		}
		return FORMS[which];
	}

	/** One plane, and how big everything on it is. Its third axis comes out of it. */
	private static final class Plane {
		double x, y, z, r;
		double ax, az, by, bz; // where its own x and y go; the rest of them is 0
		double nx, ny, nz;

		void lie(double x, double y, double z) {
			this.x = x;
			this.y = y;
			this.z = z;
			ax = 1;
			az = 0;
			by = 0;
			bz = 1;
			nx = nz = 0;
			ny = 1;
		}

		void stand(double x, double y, double z, double yaw) {
			this.x = x;
			this.y = y;
			this.z = z;
			double rad = Math.toRadians(yaw);
			ax = Math.cos(rad);
			az = Math.sin(rad);
			by = 1;
			bz = 0;
			nx = -Math.sin(rad);
			nz = Math.cos(rad);
			ny = 0;
		}

		void put(Pen pen, double u, double v, double out, int color) {
			pen.at(x + (u * ax + out * nx) * r, y + (v * by + out * ny) * r, z + (u * az + v * bz + out * nz) * r, color);
		}
	}

	private static void formation(Pen pen, Plane plane, double t, int seed, double open, int stage, double shatter, double fill, double spin, double thick, boolean hot) {
		if (open < 0.01 || shatter >= 1) {
			return;
		}
		double full = plane.r, bad = stage == 1 ? 0.35 : stage == 3 ? 0.75 : 1;
		plane.r = full * (0.6 + 0.4 * open);
		int[] colors = stage == 1 ? CALM : stage == 3 ? FADED : LOST;
		int frame = step(t * 13 + seed), beat = step(t * 1.6 + seed * 0.37);
		double turn = t * spin, flare = rnd(beat, 3, seed) > (stage == 1 ? 0.72 : stage == 3 ? 0.45 : 0.25) ? Math.sin(Mth.frac(t * 1.6 + seed * 0.37) * Math.PI) : 0;
		double sx = 1 + Math.sin(t * 2.3 + seed) * 0.05 * bad + (rnd(frame, 1) - 0.5) * 0.05 * bad, sy = 1 + Math.cos(t * 1.9 + seed) * 0.05 * bad;
		// What it does to the floor under it.
		int under = hot ? stage == 4 ? 0x8D1022 : stage == 3 ? 0x74343C : 0x3C74C4 : stage == 1 ? 0x0B1020 : 0x140A0D;
		int glow = pen.color(under, fill * open * (1 - shatter));
		if (glow >>> 24 > 4) {
			for (int i = 0; i < 20; i++) {
				double a = i * TAU / 20, b = (i + 0.5) * TAU / 20, c = (i + 1) * TAU / 20;
				plane.put(pen, 0, 0, -0.002, glow);
				plane.put(pen, Math.cos(a), Math.sin(a), -0.002, glow);
				plane.put(pen, Math.cos(b), Math.sin(b), -0.002, glow);
				plane.put(pen, Math.cos(c), Math.sin(c), -0.002, glow);
			}
		}
		Piece[] form = form(seed);
		int slow = step(t * 7 + seed);
		double seen = (1 - shatter * 0.8) * 0.95, blinks = stage == 1 ? 0.08 : stage == 3 ? 0.2 : 0.26;
		for (int i = 0; i < form.length; i++) {
			Piece p = form[i];
			if (rnd(i >> 2, slow, 9) < blinks || p.ring / 4.0 + rnd(i, 3) * 0.25 > open * 1.3) {
				continue;
			}
			double a = turn * (p.ring % 2 > 0 ? -1 : 1) * (p.ring == 1 ? 0.7 : 1), ca = Math.cos(a), sa = Math.sin(a), x = p.x * ca - p.y * sa, y = p.x * sa + p.y * ca;
			boolean slips = rnd(i, step(t * 2.3 + i * 0.1), 4) < 0.12 * bad;
			double off = flare * bad * (rnd(i, 5) > 0.55 ? rnd(i, 6) * 0.3 : 0) + shatter * (0.25 + rnd(i, 7) * 1.5);
			x = x * sx * (1 + off) + (rnd(frame, i, 1) - 0.5) * 0.022 * bad + (slips ? (rnd(i, 8) - 0.5) * 0.16 : 0);
			y = y * sy * (1 + off) + (rnd(frame, i, 2) - 0.5) * 0.022 * bad + (slips ? (rnd(i, 9) - 0.5) * 0.16 : 0);
			double out = (rnd(i, 4) - 0.5) * (flare * 0.25 * bad + shatter * 1.5), way = p.turn + a + off * 2, half = p.long_ * 0.515 * (1 - shatter * 0.6), wide = Math.max(0.025 / plane.r, p.wide * thick / 2) * (1 - shatter * 0.5);
			double lx = Math.cos(way) * half, ly = Math.sin(way) * half, wx = -Math.sin(way) * wide, wy = Math.cos(way) * wide;
			int color = pen.color(colors[(i * 7 + p.ring) % colors.length], seen);
			plane.put(pen, x - lx - wx, y - ly - wy, out, color);
			plane.put(pen, x + lx - wx, y + ly - wy, out, color);
			plane.put(pen, x + lx + wx, y + ly + wy, out, color);
			plane.put(pen, x - lx + wx, y - ly + wy, out, color);
		}
		if (stage >= 3) { // it spits black, and a little red
			for (int j = 0; j < 56; j++) {
				double when = t * (0.7 + rnd(j, seed)) + rnd(j, 3), u = Mth.frac(when), a = rnd(j, step(when), seed) * TAU, r = 0.55 + 0.45 * rnd(j, 5) + u * 0.5, size = (0.018 + 0.03 * rnd(j, 8)) * plane.r * open * (1 - shatter) * Math.sin(u * Math.PI);
				double px = Math.cos(a) * r, py = Math.sin(a) * r, out = (0.05 + rnd(j, 9) * 0.7 * u) * (plane.ny > 0 || j % 2 > 0 ? 1 : -1);
				pen.bit(plane.x + (px * plane.ax + out * plane.nx) * plane.r, plane.y + (py * plane.by + out * plane.ny) * plane.r, plane.z + (px * plane.az + py * plane.bz + out * plane.nz) * plane.r, size * 1.6, j % 5 > 0 ? 0x07070B : stage == 4 ? 0xEE4A50 : 0xA63A40, t * 6 + j);
			}
		}
		plane.r = full;
	}

	/** A ragged blot of black with a red edge, for when there are no formations any more. */
	private static void blot(Pen pen, double x, double y, double z, double radius, double open, double fill, int seed, double t, double much) {
		if (open < 0.01) {
			return;
		}
		double r = radius * (0.4 + 0.6 * open), jump = (rnd(step(t * 14), seed) - 0.5) * 0.06;
		int many = 36;
		for (int i = 0; i < many; i++) {
			double a = i * TAU / many + jump, b = (i + 1) * TAU / many + jump, one = r * (1 + (rnd(i, seed) - 0.5) * 0.2), two = r * (1 + (rnd((i + 1) % many, seed) - 0.5) * 0.2);
			double ax = Math.cos(a), az = Math.sin(a), bx = Math.cos(b), bz = Math.sin(b);
			pen.quad(x, y, z, x + ax * one * 0.95, y, z + az * one * 0.95, x + bx * two * 0.95, y, z + bz * two * 0.95, x, y, z, 0x0A0A10, 0.86 * much, 0.86 * much);
			pen.quad(x + ax * one * 0.93, y + 0.012, z + az * one * 0.93, x + ax * one * 1.05, y + 0.012, z + az * one * 1.05, x + bx * two * 1.05, y + 0.012, z + bz * two * 1.05, x + bx * two * 0.93, y + 0.012, z + bz * two * 0.93, 0xD0263C, 0.95 * much, 0.95 * much);
			if (fill > 0.01) {
				double f = fill * 0.95;
				pen.quad(x, y + 0.02, z, x + ax * one * f, y + 0.02, z + az * one * f, x + bx * two * f, y + 0.02, z + bz * two * f, x, y + 0.02, z, 0xD0263C, 0.6 * much, 0.6 * much);
			}
		}
	}

	// ---- Every kind the server can ask for ----

	private static void draw(Minecraft client, Pen pen, Shown shown, float partial) {
		float[] v = shown.v;
		double t = (shown.age + partial) / 20, now = seconds() % 600 + shown.rite.seed() % 100, x = v[0], y = v[1], z = v[2], yaw = 0;
		int seed = shown.rite.seed();
		Entity entity = shown.rite.entity() < 0 ? null : client.level.getEntity(shown.rite.entity());
		if (entity != null) {
			Vec3 at = entity.getPosition(partial);
			yaw = entity instanceof LivingEntity living ? Mth.rotLerp(partial, living.yBodyRotO, living.yBodyRot) : entity.getYRot();
			double rad = Math.toRadians(yaw), fx = -Math.sin(rad), fz = Math.cos(rad);
			x = at.x + fx * v[2] + fz * v[0];
			y = at.y + v[1];
			z = at.z + fz * v[2] - fx * v[0];
		}
		double stopped = shown.stopped < 0 ? 0 : (shown.age - shown.stopped + partial) / 12.0;
		pen.alpha = (float) (stopped > 0 && shown.rite.kind() != Rite.CIRCLE ? Math.max(0, 1 - stopped) : 1);
		double life = shown.rite.seconds();
		switch (shown.rite.kind()) {
			case Rite.CIRCLE -> circle(pen, v, t, now, x, y, z, yaw, seed, stopped, life);
			case Rite.BEAM -> beam(pen, v, t, now, seed);
			case Rite.CRUSH -> crush(pen, v, t, now, seed);
			case Rite.PILLAR -> pillar(pen, v, t, now, seed);
			case Rite.CORRIDOR -> corridor(pen, v, t, now, seed);
			case Rite.DISCHARGE -> discharge(pen, v, t, now, x, y, z);
			case Rite.BURST -> burst(pen, t - v[3], x, y, z, (int) v[4], v[5], v[6], v[7], COLORS[(int) v[8]], seed, v[9] > 0, v[10], v[11], v[12], v[13], y - 1.4);
			case Rite.MOTES -> {
				pen.alpha *= (float) Math.min(1, Math.min(t, life - t) * 1.5);
				motes(pen, now * 0.55, x, y, z, v[3], v[4], (int) v[5], v[6], COLORS[(int) v[7]], seed, true);
			}
			case Rite.STREAM -> { // v: how wide, how high, how many, colors
				double much = Math.min(1, Math.min(t * 0.7, (life - t) * 3));
				for (int i = 0; i < v[5]; i++) {
					double q = Mth.frac(now * 0.7 + rnd(i, 0)), a = i * 2.4 + now * 2, r = v[3] * (1 - q);
					pen.bit(x + Math.cos(a) * r, y + 0.3 + rnd(i, 2) * v[4] * q, z + Math.sin(a) * r, 0.2 * much, COLORS[(int) v[6]][i % 3], a);
				}
			}
			case Rite.EMERGE -> emerge(pen, v, t, now, entity, x, y, z, seed);
			case Rite.LETTER -> letter(pen, v, t, now, seed);
			case Rite.UNMAKE -> unmake(pen, v, t, now, seed);
			case Rite.REFLECTION -> reflection(pen, v, t, now);
			case Rite.FALL -> fall(pen, v, t, now, seed);
			case Rite.RUPTURE -> rupture(pen, v, t, seed);
			case Rite.UNBOUND -> unbound(pen, v, t, now);
			case Rite.SMOKE -> creep(pen, v, t, now, seed, life);
			case Rite.ORB -> orb(pen, v, t, now, seed);
			case Rite.TEAR -> tear(pen, v, t, now, seed, life);
			case Rite.WALL -> wall(pen, v, t, now);
			case Rite.TENDRILS -> { // v: how far they reach
				double much = Math.min(1, Math.min(t * 1.4, (life - t) * 1.2));
				for (int j = 0; j < 8; j++) {
					double q = j / 8.0 * TAU + now * 0.3, far = v[3] * much;
					strand(pen, now + j, x, y, z, x + Math.cos(q) * far * 0.46, y + 0.8 + Math.sin(now * 3 + j) * 0.5, z + Math.sin(q) * far * 0.46, x + Math.cos(q + 0.5) * far, y - 0.4 + Math.sin(now * 2 + j), z + Math.sin(q + 0.5) * far, 0.4 * much, 0.08 * much, 0.4);
				}
			}
			case Rite.WAVE -> { // what the great circle leaves of the room. v: speed along z, how wide, how high, when, how long
				double u = t - v[6];
				if (u > 0 && u < v[7] + 0.6) {
					double at = z + v[3] * ease(u / v[7]) * v[7];
					for (int i = 0; i < 620; i++) {
						double a = rnd(i, 1) * TAU, r = Math.sqrt(rnd(i, 2)), back = rnd(i, step(now * 10), 3) * 7;
						pen.bit(x + Math.cos(a) * r * v[4], y + Math.abs(v[5] * 0.4 + Math.sin(a) * r * v[5]), at - Math.signum(v[3]) * back, 0.35 + rnd(i, 4) * 0.8, i % 5 == 4 ? 0x5F92DA : COLORS[Rite.WOOD][i % 4], now * 4 + i);
					}
				}
			}
			case Rite.LEAVES -> { // v: how wide, how high, how many, colors
				for (int i = 0; i < v[5]; i++) {
					double u = t - rnd(i, 1) * 2.6, down = v[4] * (0.5 + rnd(i, 6) * 0.6) - u * (1.6 + rnd(i, 2));
					if (u > 0 && down > 0.05) {
						double a = i * 2.4, r = v[3] * Math.sqrt(rnd(i, 3));
						pen.bit(x + Math.cos(a) * r + Math.sin(u * 2 + i) * 0.8, y + down, z + Math.sin(a) * r, 0.34, COLORS[(int) v[6]][i % 3], u * 3 + i);
					}
				}
			}
			case Rite.SHOT -> { // something small that flies from one place to another and breaks there. v: to, when it's there, colors
				double u = part(t, 0, v[6]);
				if (u < 1) {
					for (int i = 0; i < 8; i++) {
						double k = Math.max(0, u - i * 0.02);
						pen.bit(mix(x, v[3], k), mix(y, v[4], k) + Math.sin(k * Math.PI) * v[8], mix(z, v[5], k), 0.16 * (1 - i / 9.0), COLORS[(int) v[7]][i % 3], now * 9 + i);
					}
				}
				burst(pen, t - v[6], v[3], v[4], v[5], 30, 6, 0.5, 0.18, COLORS[(int) v[7]], seed, false, 0, 4);
			}
			case Rite.ARCS -> { // v: how far, how many, colors, how thick
				for (int q = 0; q < v[4]; q++) {
					double a = rnd(q, step(now * 9), seed) * TAU, b = (rnd(q, step(now * 9), 7) - 0.4) * 1.4;
					arc(pen, now, x, y, z, x + Math.cos(a) * v[3], y + b * v[3], z + Math.sin(a) * v[3], v[3] * 0.4, v[6], COLORS[(int) v[5]][q % 3], q + seed, 7);
				}
			}
			case Rite.SILENCE -> { // the marks that are left in the dark. v: radius, when
				double h = v[4];
				blot(pen, x, y + 0.06, z, v[3], ease(part(t, 0, 0.3)) * (1 - part(t, h, h + 0.2)), part(t, 0, h), seed, now, 1);
				if (t > h && t < h + 0.25) {
					pen.line(x, y, z, x, y + 9, z, v[3] * (1 - (t - h) / 0.25), 0xC42A3E, 0.9);
				}
				burst(pen, t - h, x, y + 0.4, z, 80, 9, 0.7, 0.4, COLORS[Rite.CRIMSON], seed, true, 0.7, 0);
			}
			default -> {
			}
		}
		pen.alpha = 1;
	}

	private static final Plane PLANE = new Plane();

	private static void circle(Pen pen, float[] v, double t, double now, double x, double y, double z, double turned, int seed, double stopped, double life) {
		double moved = Math.max(0, t - v[21]), shake = v[24], open = ease(part(t, v[7], v[7] + v[8])), shatter = Math.max(part(t, v[9], v[9] + v[10]), stopped);
		if (v[9] > life) { // nobody breaks it, so it closes
			open *= ease((life - t) / 0.35);
		}
		if (v[23] > 0 && rnd(seed, step(t * 1.1 + seed)) < 0.24) {
			open *= 0.1;
		}
		x += v[15] * moved + (shake > 0 ? Math.sin(now * 41) * shake : 0);
		z += v[16] * moved;
		y += shake > 0 ? Math.cos(now * 37) * shake : 0;
		if (v[3] > 0) {
			PLANE.lie(x, y + 0.07 + seed % 9 * 0.003, z);
		} else {
			PLANE.stand(x, y, z, v[4] + turned);
		}
		PLANE.r = mix(v[5], v[17], ease(part(t, v[18], v[18] + v[19])));
		formation(pen, PLANE, now, seed, open, (int) v[6], shatter, mix(v[12], v[13], part(t, v[7], v[14])), v[11], v[20], v[22] > 0);
	}

	private static int[] of(double stage) {
		return stage >= 4 ? COLORS[Rite.CRIMSON] : stage >= 3 ? COLORS[Rite.FADED] : COLORS[Rite.SKY];
	}

	private static int halo(double stage) {
		return stage >= 4 ? 0xE03A45 : stage >= 3 ? 0xB9A9AD : 0x8FBCF0;
	}

	/** v: from, to, how wide, when, stage. */
	private static void beam(Pen pen, float[] v, double t, double now, int seed) {
		double k = t - v[7], stage = v[8];
		double dx = v[3] - v[0], dy = v[4] - v[1], dz = v[5] - v[2], long_ = Math.sqrt(dx * dx + dy * dy + dz * dz);
		dx /= long_;
		dy /= long_;
		dz /= long_;
		if (k < 0) {
			double c = part(t, v[7] - 0.9, v[7]);
			pen.line(v[0], v[1], v[2], v[3], v[4], v[5], 0.02 + 0.05 * c, halo(stage), 0.35 + 0.4 * c);
			motes(pen, now, v[0], v[1] - 0.5, v[2], 0.6, 1, (int) (12 * c), 0.1, of(stage), seed, true);
			return;
		}
		if (k < 0.5) {
			double w = v[6] * (1 - Math.pow(k / 0.5, 2));
			pen.line(v[0], v[1], v[2], v[3], v[4], v[5], w * 2.4, halo(stage), 0.35);
			pen.line(v[0], v[1], v[2], v[3], v[4], v[5], w * 1.6, halo(stage), 0.9);
			pen.line(v[0], v[1], v[2], v[3], v[4], v[5], w * 0.8, stage >= 4 ? 0x0A0A10 : 0xFFFFFF);
			for (int j = 0; j * 3.3 < long_ - 2; j++) {
				double s = 2 + j * 3.3, o = (rnd(j, step(now * 20), seed) - 0.5) * 1.4;
				pen.line(v[0] + dx * s - dz * o, v[1] + dy * s + o * 0.6, v[2] + dz * s + dx * o, v[0] + dx * (s + 2) + dz * o, v[1] + dy * s - o * 0.5, v[2] + dz * (s + 2) - dx * o, 0.07, of(stage)[1]);
			}
		}
		burst(pen, k, v[3], v[4], v[5], 26, 6, 0.6, 0.22, of(stage), seed, false, 0, 0);
	}

	/** v: where, radius, when, stage, how it drifts. The weight that comes down in Gravitic Collapse. */
	private static void crush(Pen pen, float[] v, double t, double now, int seed) {
		double h = v[4], r = v[3], x = v[0] + v[6] * Math.min(t, h), z = v[2] + v[7] * Math.min(t, h), y = v[1], ch = part(t, 0.3, h), k = t - h;
		int[] colors = of(v[5]);
		if (k < 0) {
			motes(pen, now, x, y + 0.2, z, r * 0.85, 6, (int) (26 * ch), 0.13, colors, seed, false);
			helix(pen, now, x, z, r * (1 - ch * 0.4), y + 0.2 + 5 * (1 - ch), y + 0.3 + 6 * (1 - ch), 0.6, 0.06, halo(v[5]), seed);
			return;
		}
		if (k < 0.45) {
			double f = 1 - k / 0.45;
			for (int q = 0; q < 3; q++) {
				helix(pen, now, x, z, r * (0.2 + q * 0.23), y, y + 11, 2.2, 0.09 * f + 0.02, colors[q % 2 == 0 ? 0 : 1], q * 2.1 + seed);
			}
			for (int j = 0; j < 70; j++) {
				double q = rnd(j, seed, 7) * TAU, s = Math.sqrt(rnd(j, seed, 8)) * r * 0.92, high = 12 * f * rnd(j, 9);
				boolean thick = j % 3 == 0;
				pen.line(x + Math.cos(q) * s, y + high + (thick ? 2.6 : 1.6), z + Math.sin(q) * s, x + Math.cos(q) * s * 0.96, y + Math.max(0, high), z + Math.sin(q) * s * 0.96, thick ? 0.1 : 0.04, j % 7 == 0 ? 0x0E0F18 : colors[j % 2]);
			}
			ring(pen, x, y + 0.12, z, r * (0.4 + k * 1.7), 0.24 * f, colors[0], 1, 30);
		}
		burst(pen, k, x, y + 0.2, z, 60, 4, 0.8, 0.22, COLORS[Rite.DUST], seed, true, 0.4, 8, r * 1.2, 0, y);
	}

	/** v: where, how wide, when, stage. */
	private static void pillar(Pen pen, float[] v, double t, double now, int seed) {
		double x = v[0], y = v[1], z = v[2], k = t - v[4], wide = v[3] * 1.1;
		int[] colors = of(v[5]);
		if (k < 0) {
			double c = part(t, 0, v[4]);
			motes(pen, now, x, y + 0.1, z, v[3] * 0.9, 3, (int) (26 * c), 0.12, colors, seed, true);
			helix(pen, now, x, z, v[3], y + 0.1, y + 0.1 + 2 * c, 0.5, 0.05, colors[0], seed);
		} else if (k < 0.9) {
			double w = wide * Math.min(1, k * 8) * (1 - Math.pow(k / 0.9, 3)), f = 1 - Math.pow(k / 0.9, 2);
			pen.line(x, y, z, x, y + 16, z, w * 1.5, halo(v[5]), 0.3);
			pen.line(x, y, z, x, y + 16, z, w, halo(v[5]), 0.9);
			pen.line(x, y, z, x, y + 16, z, w * 0.55, v[5] >= 4 ? 0x0A0A10 : 0xFFFFFF);
			for (int q = 0; q < 3; q++) {
				helix(pen, now, x, z, w * 0.5 + 0.35 + q * 0.35, y, y + 15, 3, 0.08 * f, colors[q % 2], q * 2.1);
			}
			for (int q = 0; q < 4; q++) {
				arc(pen, now, x, y, z, x + Math.cos(q * 1.6) * 2.8 * f, y + 0.3, z + Math.sin(q * 1.6) * 2.8 * f, 0.9, 0.06 * f, colors[1], q + seed, 8);
			}
			motes(pen, now * 2, x, y + 0.2, z, v[3] * 1.1, 9, 50, 0.16, colors, seed, true);
		}
	}

	/** v: middle, how wide, how long, yaw, when, stage, how it drifts. Spikes of light out of a whole strip of floor. */
	private static void corridor(Pen pen, float[] v, double t, double now, int seed) {
		double k = t - v[6], rad = Math.toRadians(v[5]), fx = -Math.sin(rad), fz = Math.cos(rad), y = v[1], mx = v[0] + v[8] * t, mz = v[2] + v[9] * t;
		int[] colors = of(v[7]);
		if (k > 0.85) {
			return;
		}
		if (k < 0) {
			double c = part(t, 0, v[6]);
			for (int j = 0; j < 40 * c; j++) {
				double u = Mth.frac(now * (0.6 + rnd(j, 5)) + rnd(j, seed)), a = (rnd(j, 1, seed) - 0.5) * v[3], b = (rnd(j, 2, seed) - 0.5) * v[4];
				pen.bit(mx + fz * a + fx * b, y + u * 1.6, mz - fx * a + fz * b, 0.12 * Math.sin(u * Math.PI), colors[j % 2], u * 5);
			}
			return;
		}
		int many = (int) (v[3] * v[4] * 0.32);
		for (int j = 0; j < many; j++) {
			double a = (rnd(j, 1, seed) - 0.5) * v[3], b = (rnd(j, 2, seed) - 0.5) * v[4], x = mx + fz * a + fx * b, z = mz - fx * a + fz * b, high = 3.4 * Math.sin(part(k, rnd(j, 3) * 0.15, 0.75) * Math.PI);
			pen.line(x, y, z, x + 0.2, y + high, z + 0.2, 0.4, colors[j % 3 > 0 ? 0 : 1], 0.92);
			pen.line(x + 0.3, y, z - 0.2, x + 0.2, y + high * 1.25, z + 0.2, 0.08, colors[1]);
			pen.bit(x + rnd(j, 7) - 0.5, y + high * (0.4 + rnd(j, 8)), z + rnd(j, 9) - 0.5, 0.16, colors[j % colors.length], now * 6 + j);
		}
	}

	/** v: where, radius, when, stage. */
	private static void discharge(Pen pen, float[] v, double t, double now, double x, double y, double z) {
		double h = v[4], r = v[3];
		int[] colors = of(v[5]);
		if (t < h) {
			double k = part(t, 0, h);
			for (int i = 0; i < 190; i++) {
				double a = i * 2.4, q = 1 - Mth.frac(now * 1.6 + rnd(i, 0));
				pen.bit(x + Math.cos(a) * r * q, y + 0.4 + rnd(i, 2) * 2.4, z + Math.sin(a) * r * q, 0.2 * k, colors[i % 3], now * 4 + a);
			}
			return;
		}
		double k = t - h, u = part(k, 0, 0.35);
		burst(pen, k, x, y + 1.3, z, 420, r * 2.5, 0.7, 0.34, colors, 5, true, 0, 0, 0, 0, y);
		burst(pen, k, x, y + 0.4, z, 170, r * 2.2, 1, 0.24, COLORS[Rite.DUST], 9, true, 0.2, 6, 0, 0, y);
		if (u < 1) {
			ring(pen, x, y + 0.5 + u, z, r * 1.03 * u, 0.6 * (1 - u) + 0.1, colors[1], 1, 72);
			ring(pen, x, y + 1.6 + u, z, r * 0.8 * u, 0.3 * (1 - u) + 0.1, colors[0], 1, 60);
			ring(pen, x, y + 0.2 + u, z, r * 0.62 * u, 0.45 * (1 - u) + 0.1, colors[0], 1, 50);
			for (int q = 0; q < 14; q++) {
				double g = q / 14.0 * TAU;
				arc(pen, now, x, y + 1.2, z, x + Math.cos(g) * r * u, y + 0.3, z + Math.sin(g) * r * u, 1.6, 0.09 * (1 - u) + 0.02, colors[1], q, 12);
			}
		}
	}

	/** Darkness that leaves him and turns into something. It follows him; v has where it lands, how big it is, and how many strands. */
	private static void emerge(Pen pen, float[] v, double t, double now, Entity entity, double x, double y, double z, int seed) {
		double tx = v[3], ty = v[4], tz = v[5], size = v[6], out = ease(part(t, 0.5, 2.7)), snap = part(t, 4.5, 5.1), gone = part(t, 4.1, 5.5);
		int many = 14 + (int) (size * 6);
		for (int i = 0; i < many; i++) {
			double a = i * 2.4, sx = x + (i % 4 - 1.5) * 0.25, sy = y + 0.2 + i % 3 * 0.15, sz = z + (i % 2 - 0.5) * 0.4;
			double ex = tx + Math.cos(a) * size * 0.6, ey = ty + 0.4 + rnd(i, seed) * size, ez = tz + Math.sin(a) * size * 0.6, off = 1 - snap;
			if (out < 0.02 || off < 0.02) {
				continue;
			}
			double from = snap * 0.9, ax = mix(sx, ex, from * out), ay = mix(sy, ey, from * out), az = mix(sz, ez, from * out), bx = mix(sx, ex, out), by = mix(sy, ey, out), bz = mix(sz, ez, out);
			strand(pen, now + i, ax, ay, az, (ax + bx) / 2 + Math.sin(a) * 0.9, (ay + by) / 2 + (0.8 + 0.5 * Math.sin(i)) * out, (az + bz) / 2 + Math.cos(a) * 0.9, bx, by, bz, (0.13 + 0.04 * size) * off, (0.1 + 0.08 * size) * off, 0.16);
		}
		int clouds = 420 + (int) (size * 180);
		for (int i = 0; i < clouds; i++) {
			double u = part(t - 0.7 - rnd(i, seed) * 2.4, 0, 1.1);
			if (u <= 0 || gone >= 1) {
				continue;
			}
			double a = i * 2.4, r = size * Math.sqrt(rnd(i, 2)), k = ease(u);
			pen.bit(mix(x, tx + Math.cos(a) * r, k), mix(y, ty + 0.2 + rnd(i, 3) * size * 1.5, k) + Math.sin(u * Math.PI) * 0.8, mix(z, tz + Math.sin(a) * r, k), (0.12 + rnd(i, 4) * 0.24) * (1 - gone) * (1 + size * 0.15), DARK[i % 3], i + t, 0.94);
		}
	}

	/** v: from, to, when it lands. A letter thrown out of a book. */
	private static void letter(Pen pen, float[] v, double t, double now, int seed) {
		double k = t / v[6];
		if (k < 1) {
			double high = 3 * Math.sin(k * Math.PI), x = mix(v[0], v[3], k), y = mix(v[1], v[4], k) + high, z = mix(v[2], v[5], k);
			for (double[] s : STROKES) {
				pen.line(x + s[0] * 5, y + s[1] * 5, z, x + s[2] * 5, y + s[3] * 5, z, 0.09, 0xD6D0D3);
			}
			for (int m = 1; m < 10; m++) {
				double u = Math.max(0, k - m * 0.035);
				pen.bit(mix(v[0], v[3], u) + (rnd(m, seed) - 0.5) * 0.3, mix(v[1], v[4], u) + 3 * Math.sin(u * Math.PI), mix(v[2], v[5], u), 0.24 * (1 - m / 10.0), m % 3 > 0 ? 0x07070B : 0xA63A40, now * 5 + m);
			}
		}
	}

	private static final int[] PLANKS = {0x6B4630, 0x4A2F22, 0x8A6242, 0x3A241A, 0x9A744C, 0x5A3B2A}, STONES = {0x7B7A7B, 0x5F5E60, 0x8E8C8E, 0x4A4A50, 0x9A989A, 0x66646A};

	/** v: where it stood, how high and wide it was, which way it goes, how far, when, and whether it's stone. */
	private static void unmake(Pen pen, float[] v, double t, double now, int seed) {
		double h = v[7], rad = Math.toRadians(v[5]), fx = -Math.sin(rad), fz = Math.cos(rad), falls = part(t, 0, h * 0.6);
		int[] colors = v[8] > 0 ? STONES : PLANKS;
		for (int j = 0; j < 420; j++) {
			double begun = part(falls, rnd(j, seed) * 0.8, rnd(j, seed) * 0.8 + 0.2), f = t > h ? t - h - rnd(j, 4) * 0.35 : 0;
			if (begun <= 0 || f > 1.4) {
				continue;
			}
			double hang = ease(part(t, h * 0.4, h)), y = v[1] + mix((1 - rnd(j, seed) * 0.95) * v[3], 0.6 + rnd(j, 5) * 3.4, hang) + Math.sin(now * 3 + j) * 0.08 * hang;
			double along = rnd(j, seed, 3) * 1.2 + begun * rnd(j, 6) * 1.4 + Math.pow(Math.max(0, f), 1.4) * v[6] * 0.9, across = (rnd(j, seed, 2) - 0.5) * v[4] + (rnd(j, 7) - 0.5) * begun * 1.4;
			double x = v[0] + fx * along + fz * across, z = v[2] + fz * along - fx * across;
			int kind = j % 8;
			if (kind < 4) {
				double a = now * (1 + rnd(j, 8) * 3) + j, l = 0.22 + rnd(j, 9) * 0.55, dx = f > 0 ? l : Math.cos(a) * l * 0.5, dy = f > 0 ? 0.02 : Math.sin(a) * l * 0.5;
				pen.line(x - fx * dx, y - dy, z - fz * dx, x + fx * dx, y + dy, z + fz * dx, 0.06 + 0.12 * rnd(j, 10), colors[j % 6]);
			} else if (kind < 6) {
				pen.bit(x, y, z, 0.14 + rnd(j, 8) * 0.16, 0xDDD3BA, now * 3 + j);
			} else {
				pen.bit(x, y, z, 0.05 + 0.08 * rnd(j, 8), kind == 6 ? j % 2 > 0 ? 0xE05A62 : 0xD2CDCE : 0x0E0F18, now + j);
			}
			if (f > 0 && j % 3 == 0) {
				double back = 1.2 + rnd(j, 11) * 1.8;
				pen.line(x - fx * back, y, z - fz * back, x, y, z, 0.025, j % 2 > 0 ? 0x8C2F36 : 0x8C8589);
			}
		}
	}

	// ---- His copies ----

	/** How far out the copy in this lane is, and whether it's on its way back. v: where, how long, takes, when they turn round, and a yaw for each. */
	private static double lane(double t, int i, double takes, double back, double far) {
		double start = i * 0.6;
		return far * (ease(part(t, start, start + takes)) - ease(part(t, back, back + 0.55)));
	}

	private static void copies(Shown shown, double t, PoseStack poses, SubmitNodeCollector collector, Vec3 camera) {
		float[] v = shown.v;
		if (shown.stopped >= 0) {
			return;
		}
		if (shown.rite.kind() == Rite.REFLECTION) {
			for (int i = 0; i + 6 < v.length; i++) {
				double r = lane(t, i, v[4], v[5], v[3]), rad = Math.toRadians(v[6 + i]);
				if (t > i * 0.6 && t < v[5] + 0.55 && r > 0.3) {
					copy(poses, collector, camera, v[0] - Math.sin(rad) * r, v[1] + Math.sin(t * 7 + i) * 0.15, v[2] + Math.cos(rad) * r, v[6 + i] + (t > v[5] ? 180 : 0), "dart", t + i);
				}
			}
			return;
		}
		int many = (int) v[3];
		for (int i = 0; i < many; i++) {
			double u = Rite.along(t - i * 0.12, v[5], v[6] > 0);
			if (u > 0 && u < 1) {
				double[] at = Rite.unbound(i, many, u, v[4]), next = Rite.unbound(i, many, Math.min(1, u + 0.012), v[4]);
				copy(poses, collector, camera, v[0] + at[0], v[1] + 0.3, v[2] + at[1], Math.toDegrees(Math.atan2(-(next[0] - at[0]), next[1] - at[1])), "copy", t + i);
			}
		}
	}

	private static void copy(PoseStack poses, SubmitNodeCollector collector, Vec3 camera, double x, double y, double z, double yaw, String move, double t) {
		BeastRenderer.State state = new BeastRenderer.State();
		state.look = "elias_hollow";
		state.move = move;
		state.whole = true;
		state.yaw = (float) yaw;
		state.size = 1;
		state.seconds = (float) t;
		state.since = 99;
		state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		poses.pushPose();
		poses.translate(x - camera.x, y - camera.y, z - camera.z);
		BeastRenderer.draw(state, poses, collector);
		poses.popPose();
	}

	private static void reflection(Pen pen, float[] v, double t, double now) {
		for (int i = 0; i + 6 < v.length; i++) {
			double rad = Math.toRadians(v[6 + i]), fx = -Math.sin(rad), fz = Math.cos(rad), start = i * 0.6, r = lane(t, i, v[4], v[5], v[3]);
			boolean back = t > v[5];
			if (t < start || t > v[5] + 0.55) {
				continue;
			}
			if (t < start + v[4] || back) {
				for (int j = 0; j < 420; j++) {
					double u = j / 420.0, along = r - (back ? -1 : 1) * u * 11;
					if (along < 0 || along > v[3] + 1) {
						continue;
					}
					double wide = 0.7 + u * 1.9, off = (rnd(j, i) - 0.5) * wide * 2, high = 0.1 + (rnd(j, i, 2) - 0.5) * wide * 1.6;
					pen.bit(v[0] + fx * along + fz * off, Math.max(v[1] - 0.95, v[1] + high + Math.sin(now * 9 + j) * 0.2), v[2] + fz * along - fx * off, (1 - u * 0.75) * (0.2 + Math.pow(rnd(j, 3), 2) * 0.8), j % 11 == 0 ? 0x7D1626 : DARK[j % 3], j + now * 2, 0.95);
				}
				for (int j = 0; j < 34; j++) {
					double off = (rnd(j, i, 5) - 0.5) * 5, along = r - rnd(j, step(now * 18)) * 7, y = v[1] - 0.8 + rnd(j, 6) * 2.4;
					if (along > 2) {
						pen.line(v[0] + fx * along + fz * off, y, v[2] + fz * along - fx * off, v[0] + fx * (along - 2) + fz * off, y, v[2] + fz * (along - 2) - fx * off, 0.05, j % 4 > 0 ? 0x0A0A10 : 0xC42A3E);
					}
				}
			}
		}
	}

	/** v: middle, how many, how far, takes, whether they stop once. */
	private static void unbound(Pen pen, float[] v, double t, double now) {
		int many = (int) v[3];
		double y = v[1];
		for (int i = 0; i < many; i++) {
			double u = Rite.along(t - i * 0.12, v[5], v[6] > 0), late = t - i * 0.12 - v[5];
			if (t < i * 0.12) {
				continue;
			}
			double[] last = Rite.unbound(i, many, u, v[4]);
			for (int j = 1; j < 38; j++) { // the ground stays bad behind them for two seconds
				double k = Rite.along(t - i * 0.12 - j * 0.055, v[5], v[6] > 0);
				double[] at = Rite.unbound(i, many, k, v[4]);
				double much = 1 - j / 38.0;
				if (k <= 0) {
					break;
				}
				pen.flat(v[0] + last[0], v[2] + last[1], v[0] + at[0], v[2] + at[1], y + 0.07 + i * 0.004, 1.9 * (0.35 + 0.65 * much), j % 4 == 0 ? 0x7D1626 : 0x0A0A10, 0.9);
				pen.bit(v[0] + at[0] + rnd(j, i) - 0.5, y + 0.3 + rnd(j, step(now * 12), i) * 1.6 * much, v[2] + at[1] + rnd(j, i, 2) - 0.5, 0.55 * much, j % 5 > 0 ? DARK[j % 3] : 0xC42A3E, j + now);
				last = at;
			}
			if (late < 0) {
				for (int j = 1; j < 16; j++) { // and this is where it's going
					double[] a = Rite.unbound(i, many, Math.min(1, u + j * 0.012), v[4]), b = Rite.unbound(i, many, Math.min(1, u + j * 0.012 + 0.006), v[4]);
					pen.flat(v[0] + a[0], v[2] + a[1], v[0] + b[0], v[2] + b[1], y + 0.1, 0.32, 0xC42A3E, 1);
				}
			}
		}
	}

	// ---- The last form ----

	/** v: where, radius, when, how long the ground stays torn. */
	private static void fall(Pen pen, float[] v, double t, double now, int seed) {
		double h = v[4], x = v[0], y = v[1], z = v[2], k = t - h;
		blot(pen, x, y + 0.06 + seed % 7 * 0.004, z, v[3], ease(part(t, 0, 0.4)) * (1 - part(k, v[5] - 0.5, v[5])), k < 0 ? part(t, 0, h) : 0.35 + 0.15 * Math.sin(now * 5), seed, now, 1);
		if (k < 0) {
			double c = part(t, 0, 0.6);
			for (int j = 0; j < 14; j++) {
				double q = j * 2.4 + now;
				pen.bit(x + Math.cos(q) * 1.5, y + 17 + Math.sin(q * 2) * 0.6, z + Math.sin(q) * 1.5, c, j % 3 > 0 ? 0x07070C : 0x7D1626, q);
			}
		}
		if (k > -0.75 && k < 0.05) {
			double high = mix(26, 0.8, Math.pow(part(k, -0.75, 0), 2));
			for (int j = 0; j < 44; j++) {
				double q = rnd(j, seed) * TAU, s = rnd(j, seed, 2) * 1.4;
				pen.bit(x + Math.cos(q) * s, y + high + rnd(j, seed, 3) * 4, z + Math.sin(q) * s, 0.8 + rnd(j, 4) * 0.8, j % 4 == 0 ? 0xC42A3E : DARK[j % 3], j + now * 3);
			}
		}
		if (k > 0) {
			burst(pen, k, x, y + 0.3, z, 90, 11, 0.9, 0.46, COLORS[Rite.CRIMSON], seed, true, 0.5, 12, 0, 0, y);
			motes(pen, now * 0.8, x, y + 0.1, z, v[3] * 0.9, 1.4, (int) (24 * (1 - part(k, v[5] - 1, v[5]))), 0.12, COLORS[Rite.CRIMSON], seed, true);
		}
	}

	/** v: where it begins, when, how much later each piece goes, then x and z of every corner. */
	private static void rupture(Pen pen, float[] v, double t, int seed) {
		double h = v[3], y = v[1];
		int joints = (v.length - 5) / 2 - 1;
		double go = part(t, 0, h - 0.2) * joints;
		for (int j = 0; j < joints && j < go; j++) {
			double ax = v[5 + j * 2], az = v[6 + j * 2], bx = v[7 + j * 2], bz = v[8 + j * 2], grown = Math.min(1, go - j), hot = part(t, h - 0.6, h), over = 1 - part(t, h + j * v[4] + 0.6, h + j * v[4] + 1.2);
			bx = mix(ax, bx, grown);
			bz = mix(az, bz, grown);
			pen.flat(ax, az, bx, bz, y + 0.07, 0.2 + 0.3 * hot, t < h ? 0x7D1626 : 0xEE4A50, over);
			pen.flat(ax, az, bx, bz, y + 0.085, 0.09, 0xFF8A80, over);
			if (j == 4 || j == 8) {
				double b = Math.atan2(bz - az, bx - ax) + (seed % 2 > 0 ? 0.8 : -0.8);
				pen.flat(bx, bz, bx + Math.cos(b) * 3, bz + Math.sin(b) * 3, y + 0.07, 0.13, 0xC42A3E, over);
			}
			double u = part(t, h + j * v[4], h + j * v[4] + 0.6);
			if (u > 0 && u < 1) {
				double high = Math.sin(u * Math.PI) * (4.4 - j * 0.12);
				for (int m = 0; m < 5; m++) {
					double s = m / 5.0, x = mix(ax, bx, s), z = mix(az, bz, s);
					pen.line(x, y, z, x + (rnd(seed, j, m) - 0.5) * 1.4, y + high * (0.5 + rnd(m, j) * 0.6), z + (rnd(j, seed, m) - 0.5) * 1.4, 0.45 * (1 - u * 0.5), m % 3 > 0 ? 0x0A0A10 : 0xC42A3E);
				}
			}
		}
	}

	/** v: where he is, until when it runs, until when hands grab, then x and z of every pool. */
	private static void creep(Pen pen, float[] v, double t, double now, int seed, double life) {
		double go = ease(part(t, 0, v[3])), y = v[1], left = Math.min(1, (life - t) * 1.2);
		for (int i = 0; 5 + i * 2 + 1 < v.length; i++) {
			double x = v[5 + i * 2], z = v[6 + i * 2];
			for (int j = 0; j < 170; j++) {
				double u = j / 170.0;
				if (u > go) {
					break;
				}
				double w = 0.5 + u * 3.4;
				pen.bit(mix(v[0], x, u) + (rnd(j, i) - 0.5) * w * 1.6, y + 0.16 + 0.16 * Math.sin(now * 2 + j), mix(v[2], z, u) + (rnd(j, i, 2) - 0.5) * w * 1.6, (0.4 + rnd(j, i, 3) * 0.7) * left, DARK[j % 3], j + now * 0.2, 0.92);
			}
			for (int j = 0; j < 6; j++) {
				double h = part(t, v[3] - 0.1 + rnd(j, i), v[3] + 0.5 + rnd(j, i)) * (1 - part(t, v[4], v[4] + 0.8)), a = j * 1.05 + i, r = 2.6 * rnd(j, 3) + 0.4, hx = x + Math.cos(a) * r, hz = z + Math.sin(a) * r, lean = Math.sin(now * 2 + j);
				if (h > 0) {
					strand(pen, now + j, hx, y, hz, hx + lean * 0.2, y + h * 0.8, hz, hx + lean * 0.5, y + h * 1.7, hz + 0.3, 0.3, 0.18, 0.1);
					for (int f = 0; f < 4; f++) {
						pen.line(hx + lean * 0.5, y + h * 1.7, hz + 0.3, hx + lean * 0.5 + (f - 1.5) * 0.16, y + h * 2.1, hz + 0.3 + Math.cos(now * 4 + f) * 0.12, 0.07, 0x1B1D29);
					}
				}
			}
		}
	}

	/** v: where, how big it gets, when it goes off, how far that reaches, how it moves. */
	private static void orb(Pen pen, float[] v, double t, double now, int seed) {
		double h = v[4], k = ease(part(t, 0, h)), r = v[3] * k * (1 + 0.03 * Math.sin(now * 30)), x = v[0] + v[6] * Math.min(t, h), y = v[1], z = v[2] + v[7] * Math.min(t, h);
		if (t < h) {
			int rows = 9, columns = 16;
			for (int i = 0; i < rows; i++) { // a ball, blocky like everything else
				double a = i * Math.PI / rows, b = (i + 1) * Math.PI / rows;
				for (int j = 0; j < columns; j++) {
					double c = j * TAU / columns, d = (j + 1) * TAU / columns;
					pen.quad(x + Math.sin(a) * Math.cos(c) * r, y + Math.cos(a) * r, z + Math.sin(a) * Math.sin(c) * r, x + Math.sin(a) * Math.cos(d) * r, y + Math.cos(a) * r, z + Math.sin(a) * Math.sin(d) * r,
							x + Math.sin(b) * Math.cos(d) * r, y + Math.cos(b) * r, z + Math.sin(b) * Math.sin(d) * r, x + Math.sin(b) * Math.cos(c) * r, y + Math.cos(b) * r, z + Math.sin(b) * Math.sin(c) * r, rnd(i, j, step(now * 6)) > 0.93 ? 0x3A0A14 : 0x050507, 1, 1);
				}
			}
			for (int i = 0; i < 110; i++) {
				double a = i * 2.4 + now * (1 + rnd(i, 0)), b = rnd(i, 2) * Math.PI - Math.PI / 2, far = r + 4 * (1 - Mth.frac(now * 0.7 + rnd(i, 3)));
				pen.bit(x + Math.cos(a) * Math.cos(b) * far, y + Math.sin(b) * far, z + Math.sin(a) * Math.cos(b) * far, 0.28 * k, i % 4 > 0 ? 0x07070C : 0xEE4A50, a);
			}
			for (int i = 0; i < 22; i++) {
				int f = step(now * 8);
				double a = rnd(i, f) * TAU, b = (rnd(i, f, 2) - 0.5) * Math.PI, c = Math.cos(b);
				pen.line(x + Math.cos(a) * c * r, y + Math.sin(b) * r, z + Math.sin(a) * c * r, x + Math.cos(a + 0.2) * c * r * 1.5, y + Math.sin(b) * r * 1.5, z + Math.sin(a + 0.2) * c * r * 1.5, 0.1, 0xEE4A50);
			}
			return;
		}
		double u = part(t, h, h + 0.55);
		if (u < 1) {
			double ry = v[8] + 1.4;
			for (int i = 0; i < 64; i++) {
				double a = i * TAU / 64, b = (i + 1) * TAU / 64, far = v[5] * u;
				pen.line(x + Math.cos(a) * far, ry, z + Math.sin(a) * far, x + Math.cos(b) * far, ry, z + Math.sin(b) * far, 2.8 * (1 - u * 0.6), i % 5 > 0 ? 0x0A0A10 : 0xC42A3E, 0.96);
			}
		}
		burst(pen, t - h, x, v[8] + 2, z, 420, 30, 1.1, 0.7, COLORS[Rite.CRIMSON], seed, true, 0, 0, 0, 0, v[8]);
	}

	/** v: where, which way it faces, how big. A split in the air. */
	private static void tear(Pen pen, float[] v, double t, double now, int seed, double life) {
		double open = ease(part(t, 0, 0.8)) * (1 - part(t, life - 0.4, life)), rad = Math.toRadians(v[3]), rx = Math.cos(rad), rz = Math.sin(rad), high = v[4];
		double px = 0, py = 0, pz = 0, pw = 0;
		for (int j = 0; j < 22; j++) {
			double u = j / 21.0 * 2 - 1, y = v[1] + high + u * high * open, w = (1 - u * u) * high * 0.3 * open * (1 + 0.2 * Math.sin(now * 20 + j)), s = (rnd(j, seed) - 0.5) * 1.2, x = v[0] + rx * s, z = v[2] + rz * s;
			if (j > 0) {
				pen.quad(px - rx * (pw + 0.22), py, pz - rz * (pw + 0.22), px + rx * (pw + 0.22), py, pz + rz * (pw + 0.22), x + rx * (w + 0.22), y, z + rz * (w + 0.22), x - rx * (w + 0.22), y, z - rz * (w + 0.22), 0xEE4A50, open, open);
				double front = 0.03;
				for (int side = -1; side <= 1; side += 2) {
					double ox = -rz * front * side, oz = rx * front * side;
					pen.quad(px - rx * pw + ox, py, pz - rz * pw + oz, px + rx * pw + ox, py, pz + rz * pw + oz, x + rx * w + ox, y, z + rz * w + oz, x - rx * w + ox, y, z - rz * w + oz, 0x050508, open, open);
				}
			}
			px = x;
			py = y;
			pz = z;
			pw = w;
		}
		motes(pen, now, v[0], v[1] + 0.5, v[2], 1.6, high * 2, (int) (40 * open), 0.2, COLORS[Rite.CRIMSON], seed, true);
	}

	/** v: where it begins, which way it goes, how far, when, takes, how wide, where its gap is, how wide that is, and the middle and the edge of the ground. */
	private static void wall(Pen pen, float[] v, double t, double now) {
		double k = part(t, v[5], v[5] + v[6]), rad = Math.toRadians(v[3]), fx = -Math.sin(rad), fz = Math.cos(rad);
		if (k <= 0 || k >= 1) {
			return;
		}
		double x = v[0] + fx * v[4] * k, z = v[2] + fz * v[4] * k;
		int many = (int) v[7];
		for (int j = 0; j < many; j++) {
			double side = j + 0.5 - many / 2.0;
			if (Math.abs(side - v[8]) < v[9] / 2) {
				continue;
			}
			double wx = x + fz * side, wz = z - fx * side;
			if (Math.hypot(wx - v[10], wz - v[11]) > v[12]) {
				continue;
			}
			double high = 2.6 + Math.sin(j * 1.7 + now * 9) * 0.8, ax = wx - fz * 0.5, az = wz + fx * 0.5, bx = wx + fz * 0.5, bz = wz - fx * 0.5;
			pen.quad(ax, v[1], az, bx, v[1], bz, bx, v[1] + high, bz, ax, v[1] + high, az, j % 4 > 0 ? 0x0A0A10 : 0x8D1022, 0.95, 0.95);
			pen.quad(ax, v[1] + high - 0.25, az, bx, v[1] + high - 0.25, bz, bx, v[1] + high, bz, ax, v[1] + high, az, 0xEE4A50, 1, 1);
			for (int m = 0; m < 3; m++) {
				double back = rnd(j, step(now * 10), m) * 2.4;
				pen.bit(wx - fx * back, v[1] + rnd(j, m, 4) * high, wz - fz * back, 0.5, m == 0 ? 0xC42A3E : DARK[m], j + now * 3, 0.9);
			}
		}
	}
}
