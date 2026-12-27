package net.sean.dungeonmod.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Net;

/** The chain between a flail and whoever is swinging it: a loose rope of points, drawn as links that alternate between their flat and their thin side. */
final class Chains {
	private static final int POINTS = 14, FORGET = 6;
	private static final double LINK = 0.17;

	private static final class Chain {
		Net.Chain before, now;
		int updated;
		long drawn;
		final Vec3[] at = new Vec3[POINTS], was = new Vec3[POINTS];
	}

	private static final Map<Integer, Chain> ALL = new HashMap<>();
	private static int ticks;

	private Chains() {
	}

	static void add(Net.Chain news) {
		if (news.gone()) {
			ALL.remove(news.owner());
			return;
		}
		Chain chain = ALL.computeIfAbsent(news.owner(), id -> new Chain());
		chain.before = chain.now == null ? news : chain.now;
		chain.now = news;
		chain.updated = ticks;
	}

	static void clear() {
		ALL.clear();
	}

	static int count() {
		return ALL.size();
	}

	static void tick() {
		ticks++;
		ALL.values().removeIf(chain -> ticks - chain.updated > FORGET);
	}

	/** The end of the handle. */
	private static Vec3 hand(Minecraft client, Player player, boolean high, float partial) {
		Vec3 feet = player.getPosition(partial);
		if (player == client.player && client.options.getCameraType().isFirstPerson() && WeaponMotion.of(player) != null && WeaponMotion.weapon(player) == net.sean.dungeonmod.WeaponType.CHAIN) {
			float[] handle = WeaponMotion.of(player).at(partial, true)[Poses.RIGHT_ITEM]; // the ring at its end
			return WeaponMotion.world(player, Poses.turn(handle).transform(new org.joml.Vector3f(0, 0.34F, 0)).add(handle[0], handle[1], handle[2]), partial, true);
		}
		if (high) {
			return feet.add(0, 2.05, 0);
		}
		double yaw = Math.toRadians(player.getViewYRot(partial));
		Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), right = new Vec3(-ahead.z, 0, ahead.x);
		boolean own = player == client.player && client.options.getCameraType().isFirstPerson();
		return own ? player.getEyePosition(partial).add(player.getViewVector(partial).scale(1.15)).add(right.scale(0.12)).add(0, -0.24, 0) : feet.add(0, 1.35, 0).add(ahead.scale(0.75)).add(right.scale(0.3));
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (ALL.isEmpty() || client.level == null) {
				return;
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			for (Chain chain : List.copyOf(ALL.values())) {
				if (!(client.level.getEntity(chain.now.owner()) instanceof Player player)) {
					continue;
				}
				Net.Chain a = chain.before, b = chain.now;
				Vec3 head = new Vec3(a.x(), a.y(), a.z()).lerp(new Vec3(b.x(), b.y(), b.z()), partial), hand = hand(client, player, b.high(), partial);
				settle(chain, hand, head);
				Vec3[] points = chain.at.clone();
				poses.pushPose();
				poses.translate(-camera.x, -camera.y, -camera.z);
				context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> links(pose, buffer, points, camera, b.color()));
				poses.popPose();
			}
		});
	}

	/** Lets the rope follow both ends, with a little of its own weight and speed. */
	private static void settle(Chain chain, Vec3 hand, Vec3 head) {
		long now = Util.getMillis();
		double time = Math.min(0.05, (now - chain.drawn) / 1000.0);
		chain.drawn = now;
		double rest = hand.distanceTo(head) * 1.03 / (POINTS - 1);
		for (int i = 0; i < POINTS; i++) {
			Vec3 straight = hand.lerp(head, i / (POINTS - 1.0));
			if (chain.at[i] == null || chain.at[i].distanceTo(straight) > 4) {
				chain.at[i] = chain.was[i] = straight;
				continue;
			}
			Vec3 speed = chain.at[i].subtract(chain.was[i]).scale(0.88);
			if (speed.length() > 0.8) {
				speed = speed.normalize().scale(0.8);
			}
			chain.was[i] = chain.at[i];
			chain.at[i] = chain.at[i].add(speed).add(0, -11 * time * time, 0);
		}
		for (int round = 0; round < 12; round++) {
			chain.at[0] = hand;
			chain.at[POINTS - 1] = head;
			for (int i = 1; i < POINTS; i++) {
				Vec3 apart = chain.at[i].subtract(chain.at[i - 1]);
				double far = Math.max(1.0E-4, apart.length());
				Vec3 fix = apart.scale((far - rest) / far / 2);
				chain.at[i - 1] = chain.at[i - 1].add(fix);
				chain.at[i] = chain.at[i].subtract(fix);
			}
		}
		chain.at[0] = hand;
		chain.at[POINTS - 1] = head;
	}

	private static void links(PoseStack.Pose pose, VertexConsumer buffer, Vec3[] points, Vec3 camera, int color) {
		int dark = 0xFF000000 | SkillScreen.mix(color & 0xFFFFFF, 0x000000, 0.45F), light = 0xFF000000 | color & 0xFFFFFF;
		double left = 0;
		int count = 0;
		for (int i = 1; i < points.length; i++) {
			Vec3 from = points[i - 1], way = points[i].subtract(from);
			double far = way.length();
			if (far < 1.0E-4) {
				continue;
			}
			way = way.scale(1 / far);
			for (double at = left; at < far; at += LINK) {
				Vec3 middle = from.add(way.scale(at)), side = way.cross(camera.subtract(middle));
				if (side.lengthSqr() > 1.0E-8) {
					side = side.normalize();
					double half = LINK * 0.62;
					if (count++ % 2 == 0) { // the flat side, with a hole in it
						strip(pose, buffer, middle.add(side.scale(0.05)), way, side, half, 0.018, light);
						strip(pose, buffer, middle.subtract(side.scale(0.05)), way, side, half, 0.018, dark);
						strip(pose, buffer, middle.add(way.scale(half - 0.015)), side, way, 0.05, 0.018, light);
						strip(pose, buffer, middle.subtract(way.scale(half - 0.015)), side, way, 0.05, 0.018, dark);
					} else {
						strip(pose, buffer, middle, way, side, half, 0.024, SkillScreen.mix(light & 0xFFFFFF, 0x000000, 0.2F) | 0xFF000000);
					}
				}
				left = at + LINK;
			}
			left -= far;
		}
	}

	/** half is along way, and thin is half its width along side. */
	private static void strip(PoseStack.Pose pose, VertexConsumer buffer, Vec3 middle, Vec3 way, Vec3 side, double half, double thin, int color) {
		Vec3 along = way.scale(half), across = side.scale(thin);
		for (Vec3 corner : new Vec3[] {middle.subtract(along).add(across), middle.subtract(along).subtract(across), middle.add(along).subtract(across), middle.add(along).add(across)}) {
			buffer.addVertex(pose, (float) corner.x, (float) corner.y, (float) corner.z).setColor(color);
		}
	}
}
