package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Assassin;
import net.sean.dungeonmod.Assassin.Gust;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.WeaponType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Speed you can see: afterimages, wind, broken air and thin cuts. All of it is only drawn, none of it is an entity. The server
 * says what kind and where (Net.Gust), and the trail behind someone who's running fast is worked out right here.
 */
public final class Gusts {
	/** Never more than this on screen. The oldest go first. */
	private static final int IMAGES = 320, STRIPS = 700;
	private static final int PALE = 0xDCE8F8;

	/** What a body is doing in an afterimage. */
	enum Pose { RUN, CUT_RIGHT, CUT_LEFT, STAND, CHOP, THRUST, RISE }

	/** A see-through copy of someone, in one pale color. */
	private record Image(Vec3 at, float yaw, Pose pose, float phase, WeaponType weapon, long born, int life, float alpha, int color, Vec3 drift) {
	}

	/** A thin band through these points. It runs along them from the first to the last in reach milliseconds, and then fades. */
	private record Strip(Vec3[] points, float width, long born, int reach, int life, float alpha, int color) {
	}

	/** A ring that grows from one size to another, facing the way it's going. */
	private record Ring(Vec3 at, Vec3 way, float from, float to, float width, long born, int life, float alpha, int color) {
	}

	/** Shakes someone in place. */
	private record Blur(int entity, long until, float power) {
	}

	private static final List<Image> SEEN = new ArrayList<>();
	private static final List<Strip> WIND = new ArrayList<>();
	private static final List<Ring> RINGS = new ArrayList<>();
	private static final List<Blur> BLURS = new ArrayList<>();
	private static final Random RANDOM = new Random();
	private static int ticks;

	private Gusts() {
	}

	static void clear() {
		SEEN.clear();
		WIND.clear();
		RINGS.clear();
		BLURS.clear();
	}

	/** For testing. */
	public static int count() {
		return SEEN.size() + WIND.size() + RINGS.size();
	}

	// ---- What the server says ----

	static void add(Net.Gust gust) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || gust.points().isEmpty()) {
			return;
		}
		Random random = new Random(gust.seed());
		long now = Util.getMillis();
		List<Vec3> points = gust.points();
		Vec3 first = points.getFirst(), second = points.size() > 1 ? points.get(1) : first.add(0, 0, 1);
		Player who = client.level.getEntity(gust.entity()) instanceof Player player ? player : null;
		WeaponType weapon = who == null || !Gear.isFighting(who) ? null : Gear.held(who).type();
		switch (gust.kind()) {
			case Gust.TRAIL -> trail(points, gust, weapon, now, random);
			case Gust.CONE -> {
				Vec3 way = second.subtract(first).normalize();
				for (int i = 0; i < 3; i++) {
					ring(first.add(way.scale(i * 0.45 * gust.power())), way, 0.2F, (0.75F + i * 0.4F) * gust.power(), 0.16F * gust.power(), now + i * 25L, gust.ticks() * 50, 0.42F - i * 0.1F, gust.color());
				}
			}
			case Gust.RING -> {
				Vec3 way = second.subtract(first).normalize();
				ring(first, way, 0.3F, Math.max(1.6F, gust.power()), 0.3F, now, gust.ticks() * 50, 0.4F, gust.color());
				ring(first, way, 0.1F, Math.max(1.6F, gust.power()) * 0.7F, 0.16F, now + 40, gust.ticks() * 50, 0.3F, gust.color());
			}
			case Gust.SLASH -> slash(first, second, gust.power(), gust.color(), now, gust.ticks() * 50, random);
			case Gust.CIRCLE -> circle(first, gust, weapon, now, random);
			case Gust.STAND -> image(first, yaw(second), Pose.STAND, 0, weapon, now, gust.ticks() * 50, 0.4F, gust.color(), Vec3.ZERO);
			case Gust.STRAIN -> { // the air that keeps going when they don't
				Vec3 way = second.subtract(first);
				Vec3 side = new Vec3(-way.z, 0, way.x).normalize();
				for (int i = 0; i < 14 * gust.power(); i++) {
					double off = (random.nextDouble() - 0.5) * 1.4, up = 0.15 + random.nextDouble() * 1.7, near = random.nextDouble() * 0.3;
					Vec3 start = first.add(way.scale(near)).add(side.scale(off)).add(0, up, 0), end = first.add(way.scale(0.7 + random.nextDouble() * 0.5)).add(side.scale(off * (2 + gust.power()))).add(0, up * 1.1, 0);
					strip(new Vec3[] {start, start.lerp(end, 0.33), start.lerp(end, 0.66), end}, 0.035F, now + random.nextInt(60), 130, 170, 0.5F, gust.color());
				}
			}
			case Gust.BLUR -> {
				BLURS.removeIf(blur -> blur.entity == gust.entity());
				if (gust.ticks() > 0) {
					BLURS.add(new Blur(gust.entity(), now + gust.ticks() * 50L, gust.power()));
				}
			}
			case Gust.RISE -> {
				double high = second.y - first.y;
				for (int i = 0; i < 5; i++) {
					image(first.add(0, high * i / 5, 0), who == null ? 0 : who.getYRot(), Pose.RISE, 0, weapon, now + i * 30L, 300 + i * 40, 0.3F, gust.color(), new Vec3(0, 0.3, 0));
				}
				for (int i = 0; i < 9 * gust.power(); i++) { // threads that twist upward
					double a = random.nextDouble() * Math.PI * 2, far = 0.35 + random.nextDouble() * 0.6, twist = 1.5 + random.nextDouble();
					Vec3[] line = new Vec3[10];
					for (int k = 0; k < line.length; k++) {
						double t = k / 9.0, b = a + twist * t;
						line[k] = first.add(Math.cos(b) * far * (1 - t * 0.4), t * (high + 1) * (0.7 + 0.3 * random.nextDouble()), Math.sin(b) * far * (1 - t * 0.4));
					}
					strip(line, 0.05F, now + random.nextInt(80), 200, 260, 0.45F, gust.color());
				}
			}
			case Gust.TURNS -> { // a ring of broken air and a cut at every corner
				for (int i = 1; i < points.size() - 1; i++) {
					long when = now + (long) gust.ticks() * 50 * i / (points.size() - 1);
					Vec3 at = points.get(i).add(0, 0.95, 0), way = points.get(i + 1).subtract(points.get(i));
					if (way.lengthSqr() > 0.01) {
						ring(at, way.normalize(), 0.2F, 0.8F * gust.power(), 0.15F, when, 260, 0.4F, gust.color());
						slash(at, way, 1.3F, gust.color(), when, 200, random);
						image(points.get(i), yaw(way), i % 2 == 0 ? Pose.CUT_LEFT : Pose.CUT_RIGHT, 1, weapon, when, 420, 0.4F, gust.color(), Vec3.ZERO);
					}
				}
			}
			case Gust.SIDES -> { // wind coming in from both sides
				Vec3 way = second.subtract(first), side = new Vec3(-way.z, 0, way.x).normalize();
				for (int i = 0; i < 30 * gust.power(); i++) {
					Vec3 middle = first.add(way.scale(random.nextDouble())).add(0, 0.2 + random.nextDouble() * 1.8, 0), out = side.scale(random.nextBoolean() ? 1 : -1);
					Vec3 start = middle.add(out.scale(3 + random.nextDouble() * 2)), end = middle.add(out.scale(0.4)).add(way.normalize().scale(1.2));
					strip(new Vec3[] {start, start.lerp(end, 0.35), start.lerp(end, 0.7), end}, 0.045F, now + random.nextInt(150), 200, 200, 0.45F, gust.color());
				}
			}
			case Gust.LINE -> { // hangs there and gets thinner and brighter until it goes
				int time = gust.ticks() * 50;
				for (int i = 0; i < 6; i++) {
					double t = i / 5.0;
					strip(line(first, second, (1 - t) * 0.5, random), 0.03F + 0.05F * (float) t * gust.power(), now + (long) (time * t * 0.8), i == 0 ? 120 : 1, time / 3, 0.35F + 0.35F * (float) t, gust.color());
				}
			}
			case Gust.SNAP -> {
				Vec3 way = second.subtract(first), side = new Vec3(-way.z, 0, way.x).normalize();
				strip(line(first, second, 0, random), 0.3F * gust.power(), now, 1, 260, 0.75F, 0xF4F8FF);
				int parts = Math.max(3, (int) (way.length() / 1.6));
				for (int i = 0; i <= parts; i++) {
					Vec3 at = first.add(way.scale(i / (double) parts));
					ring(at, way.normalize(), 0.2F, 1.5F * gust.power(), 0.2F, now + i * 8L, 320, 0.36F, gust.color());
					for (int k = -1; k <= 1; k += 2) {
						Vec3 out = at.add(side.scale(k * (1.4 + random.nextDouble()))).add(0, random.nextDouble() - 0.4, 0);
						strip(new Vec3[] {out, out.lerp(at, 0.5), at}, 0.05F, now, 70, 160, 0.6F, gust.color());
					}
				}
			}
			case Gust.BURST -> {
				for (int i = 0; i < 46; i++) {
					double a = random.nextDouble() * Math.PI * 2, up = random.nextDouble() * 1.1 - 0.05;
					Vec3 way = new Vec3(Math.cos(a) * Math.cos(up), Math.sin(up), Math.sin(a) * Math.cos(up));
					Vec3 start = first.add(way.scale(0.6)), end = first.add(way.scale(gust.power() * (0.6 + random.nextDouble() * 0.5)));
					strip(new Vec3[] {start, start.lerp(end, 0.33), start.lerp(end, 0.66), end}, 0.09F, now + random.nextInt(40), 110, 260, 0.6F, gust.color());
				}
				for (int i = 0; i < 3; i++) {
					double a = random.nextDouble() * Math.PI;
					ring(first, new Vec3(Math.cos(a), 0.3, Math.sin(a)).normalize(), 0.4F, gust.power() * 0.75F, 0.5F, now + i * 30L, 380, 0.26F, gust.color());
				}
			}
			case Gust.PULL -> { // threads that spiral in, faster and faster
				int time = gust.ticks() * 50, many = Math.min(90, (int) (gust.ticks() * 5));
				for (int i = 0; i < many; i++) {
					double a = random.nextDouble() * Math.PI * 2, far = gust.power() * (0.5 + random.nextDouble() * 0.5), up = 0.1 + random.nextDouble() * 2.2;
					Vec3[] line = new Vec3[9];
					for (int k = 0; k < line.length; k++) {
						double t = k / 8.0, b = a + t * 1.1, out = far * (1 - t * 0.93);
						line[k] = first.add(Math.cos(b) * out, up + (1 - up) * t, Math.sin(b) * out);
					}
					double when = Math.sqrt(random.nextDouble());
					strip(line, 0.05F, now + (long) (when * Math.max(1, time - 220)), 220, 160, 0.3F + 0.3F * (float) when, gust.color());
				}
			}
			case Gust.STORM -> storm(first, gust, weapon, now, random);
			case Gust.CUTS -> {
				int time = gust.ticks() * 50;
				Vec3 way = second.subtract(first), ahead = way.normalize(), side = new Vec3(-way.z, 0, way.x).normalize();
				for (int i = 0; i < gust.ticks() * 2; i++) {
					Vec3 at = first.add(way.scale(random.nextDouble())).add(side.scale((random.nextDouble() - 0.5) * gust.power())).add(0, 0.3 + random.nextDouble() * 1.6, 0);
					double a = random.nextDouble() * Math.PI * 2;
					slash(at, ahead.scale(Math.cos(a)).add(side.scale(Math.sin(a))), 0.9F + random.nextFloat() * 0.7F, gust.color(), now + random.nextInt(Math.max(1, time - 150)), 170, random);
				}
			}
			default -> {
			}
		}
	}

	private static float yaw(Vec3 way) {
		return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
	}

	/** power is 1 for a normal dash and 2 at full Velocity. */
	private static void trail(List<Vec3> points, Net.Gust gust, WeaponType weapon, long now, Random random) {
		boolean strong = gust.power() > 1.5F;
		int reach = gust.ticks() * 50;
		double length = 0;
		for (int i = 1; i < points.size(); i++) {
			length += points.get(i).distanceTo(points.get(i - 1));
		}
		int images = Math.max(2, (int) Math.round(length * (strong ? 0.85 : 0.45)));
		for (int i = 0; i < images; i++) {
			double t = (i + 0.3) / images;
			image(along(points, t), yaw(along(points, Math.min(1, t + 0.06)).subtract(along(points, Math.max(0, t - 0.06)))), Pose.RUN, i % 2 == 0 ? 1 : -1, weapon,
					now + (long) (reach * t), strong ? 380 : 260, (strong ? 0.34F : 0.24F) + 0.1F * (float) t, gust.color(), Vec3.ZERO);
		}
		int lines = strong ? 13 : 7;
		for (int i = 0; i < lines; i++) {
			double a = Math.PI * 2 * i / lines + random.nextDouble() * 0.5, wide = 0.45 + random.nextDouble() * (strong ? 0.75 : 0.4);
			double begin = random.nextDouble() * 0.25, end = 0.75 + random.nextDouble() * 0.25;
			Vec3[] line = new Vec3[10];
			for (int k = 0; k < line.length; k++) {
				double t = begin + (end - begin) * k / (line.length - 1);
				Vec3 way = along(points, Math.min(1, t + 0.05)).subtract(along(points, Math.max(0, t - 0.05))).normalize(), side = new Vec3(-way.z, 0, way.x).normalize();
				line[k] = along(points, t).add(side.scale(Math.cos(a) * wide)).add(0, 1 + Math.sin(a) * wide * 1.1, 0);
			}
			strip(line, strong ? 0.05F : 0.035F, now, reach + 40, strong ? 260 : 180, strong ? 0.5F : 0.38F, gust.color());
		}
	}

	private static Vec3 along(List<Vec3> points, double t) {
		double at = Math.max(0, Math.min(1, t)) * (points.size() - 1);
		int i = Math.min(points.size() - 2, (int) at);
		return points.get(i).lerp(points.get(i + 1), at - i);
	}

	/** One quick curved cut through a spot, tilted at random. */
	private static void slash(Vec3 at, Vec3 way, float size, int color, long now, int life, Random random) {
		Vec3 ahead = way.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : way.normalize(), side = new Vec3(-ahead.z, 0, ahead.x).normalize();
		double tilt = (random.nextDouble() - 0.5) * 2.2, turn = random.nextBoolean() ? 1 : -1;
		Vec3 across = side.scale(Math.cos(tilt) * turn).add(0, Math.sin(tilt), 0);
		Vec3[] line = new Vec3[14];
		for (int i = 0; i < line.length; i++) {
			double a = (i / (double) (line.length - 1) - 0.5) * 2.4;
			line[i] = at.add(across.scale(Math.sin(a) * size)).add(ahead.scale((Math.cos(a) - 0.75) * size * 0.8));
		}
		strip(line, 0.11F * size, now, 70, life, 0.85F, color);
	}

	/** A straight line, a little off to one side or the other. */
	private static Vec3[] line(Vec3 from, Vec3 to, double off, Random random) {
		Vec3 way = to.subtract(from), out = new Vec3(-way.z, 0, way.x).normalize().scale((random.nextDouble() - 0.5) * 2 * off).add(0, (random.nextDouble() - 0.5) * 2 * off, 0);
		Vec3[] line = new Vec3[8];
		for (int i = 0; i < line.length; i++) {
			line[i] = from.lerp(to, i / 7.0).add(out);
		}
		return line;
	}

	/** Far too many of them around one spot, each with this weapon's own kind of attack, all closing in. The second point is the radius away. */
	private static void storm(Vec3 center, Net.Gust gust, WeaponType weapon, long now, Random random) {
		int time = gust.ticks() * 50, many = (int) (gust.ticks() * 8 * gust.power());
		boolean heavy = weapon == WeaponType.HAMMER || weapon == WeaponType.AXE, stabs = weapon == WeaponType.SPEAR;
		float size = weapon == WeaponType.DAGGER ? 1 : weapon == WeaponType.LONGSWORD || weapon == WeaponType.CHAIN || weapon == WeaponType.HAMMER ? 2 : 1.4F;
		for (int i = 0; i < many; i++) {
			double a = random.nextDouble() * Math.PI * 2, far = 1.4 + random.nextDouble() * 3.4, up = random.nextInt(4) == 0 ? random.nextDouble() * 1.6 : 0;
			Vec3 at = center.add(Math.cos(a) * far, up, Math.sin(a) * far), in = center.subtract(at).multiply(1, 0, 1).normalize();
			long when = now + (long) (random.nextDouble() * time);
			Pose pose = heavy ? Pose.CHOP : stabs ? Pose.THRUST : random.nextBoolean() ? Pose.CUT_RIGHT : Pose.CUT_LEFT;
			image(at, yaw(in), pose, 1, weapon, when, 330, 0.3F, gust.color(), in.scale(0.9));
			if (i % 3 == 0) {
				Vec3 hit = at.add(in.scale(1.1)).add(0, 1, 0);
				if (stabs) {
					strip(line(hit.subtract(in), hit.add(in.scale(2)), 0.1, random), 0.07F, when + 40, 60, 170, 0.75F, 0xF4F8FF);
				} else {
					slash(hit, in, size * (0.8F + random.nextFloat() * 0.4F), 0xF4F8FF, when + 40, 190, random);
				}
			}
		}
	}

	/** Wind around a circle, and the runner's afterimages all along it. power is the radius, and the second point's x how far they turn each tick. */
	private static void circle(Vec3 center, Net.Gust gust, WeaponType weapon, long now, Random random) {
		int time = gust.ticks() * 50;
		for (int i = 0; i < 130; i++) {
			double a = random.nextDouble() * Math.PI * 2, far = gust.power() * (0.92 + random.nextDouble() * 0.22), up = 0.1 + random.nextDouble() * 2.6, long_ = 0.7 + random.nextDouble() * 0.9;
			Vec3[] line = new Vec3[12];
			for (int k = 0; k < line.length; k++) {
				double b = a + long_ * k / (line.length - 1);
				line[k] = center.add(-Math.sin(b) * far, up, Math.cos(b) * far);
			}
			strip(line, 0.07F, now + 60 + (long) (random.nextDouble() * (time - 260)), 170, 300, 0.5F, gust.color());
		}
	}

	private static void image(Vec3 at, float yaw, Pose pose, float phase, WeaponType weapon, long born, int life, float alpha, int color, Vec3 drift) {
		if (SEEN.size() >= IMAGES) {
			SEEN.removeFirst();
		}
		SEEN.add(new Image(at, yaw, pose, phase, weapon, born, life, alpha, color, drift));
	}

	private static void strip(Vec3[] points, float width, long born, int reach, int life, float alpha, int color) {
		if (WIND.size() >= STRIPS) {
			WIND.removeFirst();
		}
		WIND.add(new Strip(points, width, born, reach, life, alpha, color));
	}

	private static void ring(Vec3 at, Vec3 way, float from, float to, float width, long born, int life, float alpha, int color) {
		RINGS.add(new Ring(at, way, from, to, width, born, life, alpha, color));
	}

	// ---- Behind someone who runs ----

	static void tick(Minecraft client) {
		ticks++;
		long now = Util.getMillis();
		if (client.level == null) {
			return;
		}
		boolean first = client.options.getCameraType().isFirstPerson();
		for (AbstractClientPlayer player : client.level.players()) {
			int velocity = Assassin.shown(player);
			boolean storming = net.sean.dungeonmod.Arms.action(player) == net.sean.dungeonmod.Arms.STORMING;
			Vec3 speed = new Vec3(player.getX() - player.xo, player.getY() - player.yo, player.getZ() - player.zo);
			double fast = speed.length();
			WeaponType weapon = Gear.isFighting(player) ? Gear.held(player).type() : null;
			if (storming && fast > 0.5) { // two for every step, so the ring closes
				for (int i = 0; i < 2; i++) {
					image(new Vec3(player.xo, player.yo, player.zo).add(speed.scale(i / 2.0)), yaw(speed), i == 0 ? Pose.RUN : ticks % 2 == 0 ? Pose.CUT_RIGHT : Pose.CUT_LEFT, ticks % 2 == 0 ? 1 : -1, weapon, now, 420, 0.32F, PALE, Vec3.ZERO);
				}
				continue;
			}
			boolean own = player == client.player;
			if (velocity < 35 || fast < 0.14 || fast > 2.2 || player.isSpectator()) {
				continue;
			}
			boolean full = velocity >= 80 || own && ClientState.get(Net.Field.FULL_SPEED) > 0;
			Vec3 way = speed.normalize(), side = new Vec3(-way.z, 0, way.x).normalize(), at = new Vec3(player.xo, player.yo, player.zo);
			if (!(own && first)) {
				if (ticks % (full ? 2 : 4) == 0) {
					image(at.subtract(way.scale(0.35)), yaw(way), Pose.RUN, ticks / 2 % 2 == 0 ? 1 : -1, weapon, now, full ? 340 : 240, full ? 0.22F : 0.13F, PALE, Vec3.ZERO);
				}
				int lines = full ? 2 : ticks % 2;
				for (int i = 0; i < lines; i++) {
					wisp(at.add(side.scale((RANDOM.nextDouble() - 0.5) * 1.1)).add(0, 0.2 + RANDOM.nextDouble() * 1.6, 0), way, full ? 1.7 : 1, 0.03F, full ? 0.4F : 0.25F, now);
				}
				if (full && ticks % 6 == 0) {
					ring(at.add(0, 0.95, 0), way, 0.35F, 1, 0.09F, now, 280, 0.24F, PALE);
				}
			} else if (ticks % (full ? 1 : 3) == 0) { // through their own eyes: only at the edges, so the middle stays clear
				double out = 1.3 + RANDOM.nextDouble() * 1.4, a = RANDOM.nextDouble() * Math.PI * 2;
				Vec3 start = player.getEyePosition().add(way.scale(3 + RANDOM.nextDouble() * 4)).add(side.scale(Math.cos(a) * out)).add(0, Math.max(-1.3, Math.sin(a) * out), 0);
				wisp(start, way, full ? 1.8 : 1.1, 0.014F, full ? 0.4F : 0.22F, now);
			}
			if (player.onGround() && ticks % (full ? 3 : 6) == 0) {
				client.level.addParticle(ParticleTypes.POOF, at.x, at.y + 0.05, at.z, -way.x * 0.08, 0.02, -way.z * 0.08);
			}
			if (full && !(own && first) && ticks % 9 == 0) {
				client.level.addParticle(ParticleTypes.ELECTRIC_SPARK, at.x + side.x * 0.3, at.y + 0.4 + RANDOM.nextDouble(), at.z + side.z * 0.3, -way.x * 0.4, 0.2, -way.z * 0.4);
			}
		}
		BLURS.removeIf(blur -> now > blur.until);
		for (Blur blur : BLURS) {
			if (client.level.getEntity(blur.entity) instanceof Player player && !(player == client.player && first)) {
				WeaponType weapon = Gear.isFighting(player) ? Gear.held(player).type() : null;
				for (int i = 0; i < 2; i++) {
					Vec3 off = new Vec3((RANDOM.nextDouble() - 0.5) * 0.55 * blur.power, 0, (RANDOM.nextDouble() - 0.5) * 0.55 * blur.power);
					image(player.position().add(off), player.getYRot(), Pose.RUN, RANDOM.nextBoolean() ? 0.5F : -0.5F, weapon, now + i * 25L, 130, 0.3F, PALE, Vec3.ZERO);
				}
			}
		}
		SEEN.removeIf(image -> now > image.born + image.life);
		WIND.removeIf(strip -> now > strip.born + strip.reach + strip.life);
		RINGS.removeIf(ring -> now > ring.born + ring.life);
	}

	/** A short thread of wind that stays where it is. */
	private static void wisp(Vec3 from, Vec3 way, double length, float width, float alpha, long now) {
		strip(new Vec3[] {from, from.subtract(way.scale(length / 2)), from.subtract(way.scale(length))}, width, now, 60, 200, alpha, PALE);
	}

	// ---- Drawing ----

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			if (count() == 0) {
				return;
			}
			long now = Util.getMillis();
			Vec3 camera = context.levelState().cameraRenderState.pos;
			List<Image> images = List.copyOf(SEEN);
			List<Strip> strips = List.copyOf(WIND);
			List<Ring> rings = List.copyOf(RINGS);
			PoseStack poses = context.poseStack();
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
				images.forEach(image -> draw(pose, buffer, image, camera, now));
				rings.forEach(ring -> draw(pose, buffer, ring, camera, now));
				strips.forEach(strip -> draw(pose, buffer, strip, camera, now));
			});
		});
	}

	private static int argb(int rgb, double alpha) {
		return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb & 0xFFFFFF;
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, double x, double y, double z, int color) {
		buffer.addVertex(pose, (float) x, (float) y, (float) z).setColor(color);
	}

	/** Fades whatever is right in front of the camera. */
	private static double close(double away) {
		return Math.max(0, Math.min(1, (away - 0.6) / 2));
	}

	/** Bands turn toward whoever's looking, get thin at both ends and fade from the tail. */
	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Strip strip, Vec3 camera, long now) {
		if (now < strip.born) {
			return;
		}
		int n = strip.points.length;
		double head = strip.reach == 0 ? 1 : Math.min(1, (now - strip.born) / (double) strip.reach);
		Vec3 a0 = null, b0 = null;
		int c0 = 0;
		for (int i = 0; i < n; i++) {
			double t = i / (double) (n - 1);
			if (t > head + 1.0 / (n - 1)) {
				break;
			}
			Vec3 point = strip.points[i].subtract(camera);
			if (t > head && i > 0) { // the front moves smoothly
				double part = 1 - (t - head) * (n - 1);
				point = strip.points[i - 1].lerp(strip.points[i], part).subtract(camera);
			}
			Vec3 along = strip.points[Math.min(n - 1, i + 1)].subtract(strip.points[Math.max(0, i - 1)]);
			Vec3 out = along.cross(point);
			out = out.lengthSqr() < 1e-6 ? new Vec3(0, 1, 0) : out.normalize();
			double near = point.length(); // right by the camera a thread would be as wide as a wall
			double wide = Math.min(strip.width, near * 0.04) * Math.sin(Math.PI * Math.min(0.97, Math.max(0.03, t)));
			double age = (now - strip.born - strip.reach * t) / strip.life;
			int color = argb(strip.color, strip.alpha * Math.max(0, 1 - Math.max(0, age)) * close(near));
			Vec3 a = point.add(out.scale(wide)), b = point.subtract(out.scale(wide));
			if (a0 != null) {
				vertex(pose, buffer, a0.x, a0.y, a0.z, c0);
				vertex(pose, buffer, b0.x, b0.y, b0.z, c0);
				vertex(pose, buffer, b.x, b.y, b.z, color);
				vertex(pose, buffer, a.x, a.y, a.z, color);
			}
			a0 = a;
			b0 = b;
			c0 = color;
		}
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Ring ring, Vec3 camera, long now) {
		if (now < ring.born) {
			return;
		}
		double t = Math.min(1, (now - ring.born) / (double) ring.life), out = 1 - (1 - t) * (1 - t);
		double outer = ring.from + (ring.to - ring.from) * out, inner = Math.max(0, outer - ring.width * (1 - t * 0.6));
		int edge = argb(ring.color, ring.alpha * (1 - t) * close(ring.at.distanceTo(camera) - ring.to * 0.5)), none = argb(ring.color, 0);
		Vec3 way = ring.way, one = Math.abs(way.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(-way.z, 0, way.x).normalize(), two = way.cross(one).normalize();
		Vec3 at = ring.at.subtract(camera);
		int sides = 32;
		for (int i = 0; i < sides; i++) {
			double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
			Vec3 p = one.scale(Math.cos(a)).add(two.scale(Math.sin(a))), q = one.scale(Math.cos(b)).add(two.scale(Math.sin(b)));
			vertex(pose, buffer, at.x + p.x * inner, at.y + p.y * inner, at.z + p.z * inner, none);
			vertex(pose, buffer, at.x + p.x * outer, at.y + p.y * outer, at.z + p.z * outer, edge);
			vertex(pose, buffer, at.x + q.x * outer, at.y + q.y * outer, at.z + q.z * outer, edge);
			vertex(pose, buffer, at.x + q.x * inner, at.y + q.y * inner, at.z + q.z * inner, none);
		}
	}

	// A body in Minecraft's own proportions, in sixteenths: where the part hangs from, and its box around that.
	private static final float SCALE = 0.9375F / 16;
	private static final float[][] PARTS = {
			{0, 24, 0, -4, 0, -4, 4, 8, 4}, // head
			{0, 12, 0, -4, 0, -2, 4, 12, 2}, // torso
			{-6, 22, 0, -2, -10, -2, 2, 2, 2}, // right arm
			{6, 22, 0, -2, -10, -2, 2, 2, 2}, // left arm
			{-2, 12, 0, -2, -12, -2, 2, 0, 2}, // right leg
			{2, 12, 0, -2, -12, -2, 2, 0, 2}}; // left leg

	/** Turns in degrees for each part, x then y then z, and first how far the whole body leans. */
	private static float[] turns(Pose pose, float phase) {
		return switch (pose) {
			case RUN -> new float[] {24, -18, 0, 0, 6, 0, 0, 55 * phase, 0, -8, -55 * phase, 0, 8, -58 * phase, 0, 0, 58 * phase, 0, 0};
			case CUT_RIGHT -> new float[] {16, -10, 0, 0, 6, 30, 0, -85, 50, 0, 40, 0, 20, -45, 0, 0, 40, 0, 0};
			case CUT_LEFT -> new float[] {16, -10, 0, 0, 6, -35, 0, -85, -50, 0, 20, 0, 30, 40, 0, 0, -45, 0, 0};
			case CHOP -> new float[] {20, -10, 0, 0, 10, 0, 0, -150, 0, 0, -140, 0, 0, -40, 0, 0, 35, 0, 0};
			case THRUST -> new float[] {22, -14, 0, 0, 4, 25, 0, -88, -5, 0, 45, 0, 15, -50, 0, 0, 50, 0, 0};
			case RISE -> new float[] {0, -20, 0, 0, 0, 0, 0, -165, 0, -8, 15, 0, 10, 10, 0, 0, 25, 0, 0};
			case STAND -> new float[] {0, 0, 0, 0, 0, 0, 0, 0, 0, -3, 0, 0, 3, 0, 0, 0, 0, 0, 0};
		};
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Image image, Vec3 camera, long now) {
		if (now < image.born) {
			return;
		}
		float t = Math.min(1, (now - image.born) / (float) image.life);
		Vec3 at = image.at.add(image.drift.scale(t)).subtract(camera);
		if (at.add(0, 1, 0).lengthSqr() < 1.6) {
			return; // never right in your face
		}
		int color = argb(image.color, image.alpha * (1 - t) * (1 - t * 0.4F));
		float[] turns = turns(image.pose, image.phase);
		Matrix4f body = new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z).rotateY((float) Math.toRadians(-image.yaw)).rotateX((float) Math.toRadians(turns[0])).scale(SCALE);
		for (int i = 0; i < PARTS.length; i++) {
			float[] part = PARTS[i];
			Matrix4f here = new Matrix4f(body).translate(part[0], part[1], part[2])
					.rotateZ((float) Math.toRadians(turns[i * 3 + 3])).rotateY((float) Math.toRadians(turns[i * 3 + 2])).rotateX((float) Math.toRadians(turns[i * 3 + 1]));
			box(pose, buffer, here, part[3], part[4], part[5], part[6], part[7], part[8], color);
			if (i == 2 && image.weapon != null || i == 3 && image.weapon == WeaponType.DAGGER) {
				float long_ = switch (image.weapon) {
					case DAGGER, KNIFE -> 10;
					case LONGSWORD, SPEAR -> 30;
					case HAMMER -> 26;
					default -> 19;
				};
				box(pose, buffer, here, -0.6F, -10, -4, 0.6F, -8.6F, long_, color);
				if (image.weapon == WeaponType.HAMMER || image.weapon == WeaponType.AXE) {
					box(pose, buffer, here, -1.5F, -13, long_ - 6, 1.5F, -5.5F, long_, color);
				}
			}
		}
	}

	/** Only the sides that face you, so it doesn't look twice as thick from some angles. */
	private static void box(PoseStack.Pose pose, VertexConsumer buffer, Matrix4f place, float x1, float y1, float z1, float x2, float y2, float z2, int color) {
		Vector3f[] c = new Vector3f[8];
		for (int i = 0; i < 8; i++) {
			c[i] = place.transformPosition(new Vector3f((i & 1) == 0 ? x1 : x2, (i & 2) == 0 ? y1 : y2, (i & 4) == 0 ? z1 : z2));
		}
		int[][] sides = {{0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}};
		for (int[] side : sides) {
			Vector3f out = new Vector3f(c[side[1]]).sub(c[side[0]]).cross(new Vector3f(c[side[2]]).sub(c[side[0]]));
			if (out.dot(c[side[0]]) >= 0) { // the camera is at 0, 0, 0
				continue;
			}
			for (int corner : side) {
				vertex(pose, buffer, c[corner].x, c[corner].y, c[corner].z, color);
			}
		}
	}
}
