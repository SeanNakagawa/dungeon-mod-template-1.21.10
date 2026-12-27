package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.OrbKind;
import net.sean.dungeonmod.Orbs;

/** Draws items in the air: thrown weapons, arrows, harpoons, and the orbs floating around players. Also chains, wires and aiming lines. */
public final class Props {
	private static final int FORGET = 8; // ticks without news before one disappears

	private static final class Shown {
		Net.Prop before, now;
		int updated;
		final ItemStack stack;

		Shown(Net.Prop prop) {
			before = now = prop;
			stack = new ItemStack(BuiltInRegistries.ITEM.byId(prop.item()));
		}
	}

	private record Drawn(Net.Line line, long until) {
	}

	private static final Map<Integer, Shown> SHOWN = new HashMap<>();
	private static final Map<Integer, Drawn> LINES = new HashMap<>();
	private static int ticks, loose = Integer.MIN_VALUE;

	private Props() {
	}

	static void add(Net.Prop prop) {
		if (prop.gone()) {
			SHOWN.remove(prop.id());
			return;
		}
		Shown shown = SHOWN.computeIfAbsent(prop.id(), id -> new Shown(prop));
		shown.before = shown.now;
		shown.now = prop;
		shown.updated = ticks;
	}

	static void add(Net.Line line) {
		LINES.put(line.key() == 0 ? loose++ : line.key(), new Drawn(line, Util.getMillis() + line.ticks() * 50L + 20));
	}

	static void clear() {
		SHOWN.clear();
		LINES.clear();
	}

	static int count() {
		return SHOWN.size();
	}

	static void tick() {
		ticks++;
		SHOWN.values().removeIf(shown -> ticks - shown.updated > FORGET);
		for (Shown shown : SHOWN.values()) {
			if (ticks - shown.updated >= 1) {
				shown.before = shown.now; // it stopped moving
			}
		}
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null) {
				return;
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			SubmitNodeCollector collector = context.submitNodeCollector();
			Set<Long> away = new HashSet<>();
			for (Shown shown : List.copyOf(SHOWN.values())) {
				Net.Prop now = shown.now, before = shown.before;
				if (now.owner() >= 0) {
					away.add((long) now.owner() * 8 + now.index());
				}
				Vec3 at = new Vec3(Mth.lerp(partial, before.x(), now.x()), Mth.lerp(partial, before.y(), now.y()), Mth.lerp(partial, before.z(), now.z()));
				float yaw = Mth.rotLerp(partial, before.yaw(), now.yaw()), pitch = Mth.lerp(partial, before.pitch(), now.pitch());
				if (at.distanceTo(camera) < 0.5 + now.size() * 0.6) {
					continue; // right in your face, like the head of a flail on its way back
				}
				item(client, poses, collector, camera, at, shown.stack, yaw, pitch, now.spin(), now.size(), ticks + partial);
			}
			for (AbstractClientPlayer player : client.level.players()) {
				OrbKind kind = Gear.orb(player);
				if (kind == null || player.isSpectator() || player.isInvisible() || CutscenePlayer.isPlaying()) {
					continue;
				}
				double time = client.level.getGameTime() + partial;
				for (int i = 0; i < OrbKind.COUNT; i++) {
					if (!away.contains((long) player.getId() * 8 + i)) {
						item(client, poses, collector, camera, Orbs.home(player.getPosition(partial), time, i), player.getOffhandItem(), 0, 0, Net.Prop.FLOAT, 1, (float) (time % 100000) + i * 40);
					}
				}
			}
			long millis = Util.getMillis();
			LINES.values().removeIf(drawn -> drawn.until < millis);
			if (!LINES.isEmpty()) {
				List<Drawn> now = new ArrayList<>(LINES.values());
				poses.pushPose();
				poses.translate(-camera.x, -camera.y, -camera.z);
				collector.submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
					for (Drawn drawn : now) {
						// A flat strip that always turns its face to the camera.
						Net.Line line = drawn.line;
						Vec3 from = new Vec3(line.x(), line.y(), line.z()), to = new Vec3(line.x2(), line.y2(), line.z2());
						Vec3 side = to.subtract(from).cross(from.add(to).scale(0.5).subtract(camera));
						if (side.lengthSqr() < 1.0E-8) {
							continue;
						}
						side = side.normalize().scale(line.width());
						for (Vec3 corner : new Vec3[] {from.add(side), from.subtract(side), to.subtract(side), to.add(side)}) {
							buffer.addVertex(pose, (float) corner.x, (float) corner.y, (float) corner.z).setColor(line.color());
						}
					}
				});
				poses.popPose();
			}
		});
	}

	private static void item(Minecraft client, PoseStack poses, SubmitNodeCollector collector, Vec3 camera, Vec3 at, ItemStack stack, float yaw, float pitch, int spin, float size, float time) {
		ItemStackRenderState state = new ItemStackRenderState();
		// FIXED is the context our orbs use for their round model.
		client.getItemModelResolver().updateForTopItem(state, stack, spin == Net.Prop.FLOAT ? ItemDisplayContext.FIXED : ItemDisplayContext.NONE, client.level, null, 0);
		if (state.isEmpty()) {
			return;
		}
		poses.pushPose();
		poses.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
		switch (spin) {
			case Net.Prop.FLAT -> {
				poses.rotate(Axis.YP, (float) Math.toRadians(-yaw)); // tipped along the way it flies, so it always leads with the edge
				poses.rotate(Axis.XP, (float) Math.toRadians(pitch + 90));
				poses.rotate(Axis.ZP, (float) Math.toRadians(time * 55));
			}
			case Net.Prop.FLOAT -> {
				poses.rotate(Axis.YP, (float) Math.toRadians(time * 4));
				poses.rotate(Axis.XP, (float) Math.toRadians((float) Math.sin(time * 0.07) * 20));
			}
			default -> {
				// Item pictures point up and to the right, so an eighth of a turn lines them up with where they're going.
				poses.rotate(Axis.YP, (float) Math.toRadians(-yaw - 90));
				poses.rotate(Axis.ZP, (float) Math.toRadians(-pitch));
				poses.rotate(Axis.ZP, (float) Math.toRadians(-45 - (spin == Net.Prop.TUMBLE ? time * 45 : 0)));
			}
		}
		poses.scale(size, size, size);
		int light = spin == Net.Prop.FLOAT ? LightCoordsUtil.FULL_BRIGHT : LightCoordsUtil.getLightCoords(client.level, BlockPos.containing(at));
		state.submit(poses, collector, light, OverlayTexture.NO_OVERLAY, 0);
		poses.popPose();
	}
}
