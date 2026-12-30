package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Area;
import net.sean.dungeonmod.Net;

/** Draws the shapes on the ground: warnings that fill up until they land, and zones that stay a while. */
public final class Marks {
	private static final int SIDES = 48;
	private static final double LIFT = 0.04, EDGE = 0.14;

	private record Shown(Net.Mark mark, long from) {
		float age() {
			return (Util.getMillis() - from) / (mark.ticks() * 50F);
		}
	}

	private static final List<Shown> SHOWN = new ArrayList<>();

	private Marks() {
	}

	static void add(Net.Mark mark) {
		SHOWN.add(new Shown(mark, Util.getMillis()));
	}

	static void clear() {
		SHOWN.clear();
	}

	private static final java.util.Map<Integer, Float> GROWN = new java.util.HashMap<>();
	private static List<Double> HEIGHTS = List.of();
	private static Vec3 landing; // the circle of Skybreaker, which follows their look smoothly

	/** Around everyone in an Iron Bastion: how far it would reach right now. It grows smoothly in between. */
	private static List<Area> bastions() {
		List<Area> all = new ArrayList<>();
		List<Double> heights = new ArrayList<>();
		net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
		if (client.level != null) {
			for (var player : client.level.players()) {
				float blast = net.sean.dungeonmod.Vanguard.blast(player);
				if (blast <= 0) {
					GROWN.remove(player.getId());
					continue;
				}
				float shown = GROWN.getOrDefault(player.getId(), blast);
				shown += (blast - shown) * 0.12F;
				GROWN.put(player.getId(), shown);
				all.add(Area.circle(player.getX(), player.getZ(), shown));
				heights.add(player.getY());
			}
		}
		HEIGHTS = heights;
		return all;
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			SHOWN.removeIf(shown -> shown.age() >= 1);
			List<Area> bastions = bastions();
			net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
			boolean hovering = player != null && Ride.isHovering();
			Vec3 found = hovering ? net.sean.dungeonmod.Upheaval.spot(player) : null, spot = found == null && hovering ? Ride.below() : found;
			landing = spot == null ? null : landing == null || landing.distanceTo(spot) > 6 ? spot : landing.lerp(spot, 0.45);
			Vec3 land = landing;
			if (SHOWN.isEmpty() && bastions.isEmpty() && land == null) {
				return;
			}
			List<Shown> now = List.copyOf(SHOWN);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			poses.pushPose();
			poses.translate(-camera.x, -camera.y, -camera.z);
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
				double lift = LIFT;
				if (land != null) { // where they'd come down
					Area area = Area.circle(land.x, land.z, net.sean.dungeonmod.Config.get().vanguard.skyRadius);
					float beat = 0.05F * (float) Math.sin(Util.getMillis() / 110.0);
					shape(pose, buffer, area, land.y + lift, 0, 1, argb(Net.OWN, found == null ? 0.1F : 0.26F + beat));
					outline(pose, buffer, area, land.y + lift + 0.002, argb(found == null ? Net.OWN : 0x8FC4FF, found == null ? 0.4F : 1));
					shape(pose, buffer, Area.circle(land.x, land.z, 0.35), land.y + lift + 0.003, 0, 1, argb(0xFFFFFF, found == null ? 0.2F : 0.8F));
					lift += 0.006;
				}
				for (int i = 0; i < bastions.size(); i++) {
					shape(pose, buffer, bastions.get(i), HEIGHTS.get(i) + lift, 0, 1, argb(Net.OWN, 0.16F));
					outline(pose, buffer, bastions.get(i), HEIGHTS.get(i) + lift + 0.002, argb(Net.OWN, 0.9F));
					lift += 0.004;
				}
				for (Shown shown : now) {
					draw(pose, buffer, shown, lift);
					lift += 0.004; // so overlapping ones don't flicker
				}
			});
			poses.popPose();
		});
	}

	private static void draw(PoseStack.Pose pose, VertexConsumer buffer, Shown shown, double lift) {
		Net.Mark mark = shown.mark;
		Area area = mark.area();
		float age = shown.age();
		int rgb = mark.color() & 0xFFFFFF;
		double y = mark.y() + lift;
		if (!mark.fills()) {
			// A calm zone that fades at the end.
			float fade = Math.min(1, (1 - age) * mark.ticks() / 6F);
			shape(pose, buffer, area, y, 0, 1, argb(rgb, 0.22F * fade));
			outline(pose, buffer, area, y + 0.002, argb(rgb, 0.8F * fade));
			return;
		}
		boolean landing = (1 - age) * mark.ticks() < 2; // a flash right before it hits
		shape(pose, buffer, area, y, 0, 1, argb(rgb, 0.24F));
		shape(pose, buffer, area, y + 0.002, 0, age, landing ? 0xB0FFFFFF : argb(rgb, 0.42F));
		outline(pose, buffer, area, y + 0.004, landing ? 0xFFFFFFFF : argb(rgb, 0.95F));
	}

	/** from and to are how much of it to fill, starting from the inside or the near end. */
	private static void shape(PoseStack.Pose pose, VertexConsumer buffer, Area area, double y, double from, double to, int color) {
		switch (area.shape()) {
			case CIRCLE -> band(pose, buffer, area, y, area.a() * from, area.a() * to, 0, 360, color);
			case RING -> band(pose, buffer, area, y, area.a() + (area.b() - area.a()) * from, area.a() + (area.b() - area.a()) * to, 0, 360, color);
			case CONE -> band(pose, buffer, area, y, area.b() * from, area.b() * to, area.yaw() - area.a() / 2, area.yaw() + area.a() / 2, color);
			case LANE -> strip(pose, buffer, area, y, -area.a() / 2, area.a() / 2, area.b() * from, area.b() * to, color);
		}
	}

	private static void outline(PoseStack.Pose pose, VertexConsumer buffer, Area area, double y, int color) {
		float a = area.a(), b = area.b();
		switch (area.shape()) {
			case CIRCLE -> band(pose, buffer, area, y, a - EDGE, a, 0, 360, color);
			case RING -> {
				band(pose, buffer, area, y, a, a + EDGE, 0, 360, color);
				band(pose, buffer, area, y, b - EDGE, b, 0, 360, color);
			}
			case CONE -> {
				float left = area.yaw() - a / 2, right = area.yaw() + a / 2;
				band(pose, buffer, area, y, b - EDGE, b, left, right, color);
				double turn = Math.toDegrees(EDGE / b) * 1.6;
				band(pose, buffer, area, y, 0, b, left, left + turn, color);
				band(pose, buffer, area, y, 0, b, right - turn, right, color);
			}
			case LANE -> {
				strip(pose, buffer, area, y, -a / 2, -a / 2 + EDGE, 0, b, color);
				strip(pose, buffer, area, y, a / 2 - EDGE, a / 2, 0, b, color);
				strip(pose, buffer, area, y, -a / 2, a / 2, 0, EDGE, color);
				strip(pose, buffer, area, y, -a / 2, a / 2, b - EDGE, b, color);
			}
		}
	}

	/** Part of a ring, between two angles in yaw degrees. */
	private static void band(PoseStack.Pose pose, VertexConsumer buffer, Area area, double y, double inner, double outer, double start, double end, int color) {
		int sides = Math.max(1, (int) Math.ceil(SIDES * (end - start) / 360));
		for (int i = 0; i < sides; i++) {
			double one = Math.toRadians(start + (end - start) * i / sides), two = Math.toRadians(start + (end - start) * (i + 1) / sides);
			quad(pose, buffer, y, color,
					area.x() - Math.sin(one) * inner, area.z() + Math.cos(one) * inner, area.x() - Math.sin(one) * outer, area.z() + Math.cos(one) * outer,
					area.x() - Math.sin(two) * outer, area.z() + Math.cos(two) * outer, area.x() - Math.sin(two) * inner, area.z() + Math.cos(two) * inner);
		}
	}

	private static void strip(PoseStack.Pose pose, VertexConsumer buffer, Area area, double y, double left, double right, double near, double far, int color) {
		double rad = Math.toRadians(area.yaw()), fx = -Math.sin(rad), fz = Math.cos(rad);
		// Across is a quarter turn from forward, matching Area.contains.
		quad(pose, buffer, y, color,
				area.x() + fx * near + fz * left, area.z() + fz * near - fx * left, area.x() + fx * near + fz * right, area.z() + fz * near - fx * right,
				area.x() + fx * far + fz * right, area.z() + fz * far - fx * right, area.x() + fx * far + fz * left, area.z() + fz * far - fx * left);
	}

	private static void quad(PoseStack.Pose pose, VertexConsumer buffer, double y, int color, double... xz) {
		for (int i = 0; i < 8; i += 2) {
			buffer.addVertex(pose, (float) xz[i], (float) y, (float) xz[i + 1]).setColor(color);
		}
	}

	private static int argb(int rgb, float alpha) {
		return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb;
	}
}
