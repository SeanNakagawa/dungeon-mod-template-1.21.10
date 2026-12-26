package net.sean.dungeonmod.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Motion;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.WeaponType;
import org.joml.Vector3f;

/** What the 3D weapons leave behind: a streak after every blade, the red sash of a grapple, and broken ground. */
final class Swings {
	private static final long LIFE = 170;
	private static final int SASH = 0xFFB3262B, SASH_DARK = 0xFF7A1519;

	/** Swords thrown at a spot, still tied to their owner. since is the tick they left the hand. */
	record Sash(Vec3 at, int since) {
		/** How far out they are, from 0 to 1. */
		float out(float partial) {
			return Math.min(1, (ticks - since + partial) / 6);
		}
	}

	private record Edge(Vec3 near, Vec3 far, long when, int color) {
	}

	private record Broken(Net.Crack crack, long from) {
	}

	private static final Map<Integer, Sash> SASHES = new HashMap<>();
	private static final Map<Integer, List<Deque<Edge>>> STREAKS = new HashMap<>();
	private static final Map<Integer, Float> SEEN = new HashMap<>();
	private static final List<Broken> BROKEN = new ArrayList<>();
	private static int ticks;

	private Swings() {
	}

	static Sash sash(Player player) {
		return SASHES.get(player.getId());
	}

	static void add(Net.Sash sash) {
		if (sash.state() == 0) {
			SASHES.remove(sash.owner());
		} else {
			SASHES.put(sash.owner(), new Sash(new Vec3(sash.x(), sash.y(), sash.z()), ticks));
		}
	}

	static void add(Net.Crack crack) {
		BROKEN.add(new Broken(crack, Util.getMillis()));
	}

	static void clear() {
		SASHES.clear();
		STREAKS.clear();
		SEEN.clear();
		BROKEN.clear();
	}

	static void tick() {
		ticks++;
		SASHES.values().removeIf(sash -> ticks - sash.since > 120);
	}

	/** Which part of it leaves a streak. */
	private static boolean cuts(Motion motion, float part) {
		return switch (motion) {
			case HAMMER_LEFT, HAMMER_RIGHT -> part > 0.34F && part < 0.72F;
			case HAMMER_SMASH -> part > 0.4F && part < 0.54F;
			case SPEAR_JAB -> part > 0.24F && part < 0.48F;
			case SPEAR_DRIVE -> part > 0.16F && part < 0.42F;
			case SPEAR_REVERSAL -> part > 0.56F && part < 0.8F;
			case SPEAR_VAULT -> part > 0.7F && part < 0.82F;
			case HOOK_WEAVE -> part < 0.7F;
			case HOOK_GUARD -> part > 0.04F && part < 0.7F;
			case HOOK_ORBIT -> part > 0.28F;
			case HOOK_ORBIT_ON -> true;
			case HOOK_ORBIT_END -> part < 0.4F;
			case HOOK_FLY -> part < 0.7F;
			case HOOK_SLAM -> part > 0.06F && part < 0.58F;
			case HOOK_MISS -> part > 0.15F && part < 0.6F;
			default -> false;
		};
	}

	private static Vector3f along(float[] item, float far) {
		return Poses.turn(item).transform(new Vector3f(0, far, 0)).add(item[0], item[1], item[2]);
	}

	/** Remembers where the blades are right now, and a few times in between since the last picture. */
	private static void follow(AbstractClientPlayer player, WeaponMotion motion, WeaponType type, float partial, boolean eyes, long now) {
		float before = SEEN.getOrDefault(player.getId(), 0F), from = before < partial ? before : 0;
		SEEN.put(player.getId(), partial);
		Motion playing = motion.playing();
		if (playing == null || sash(player) != null) {
			return;
		}
		List<Deque<Edge>> streaks = STREAKS.computeIfAbsent(player.getId(), id -> List.of(new ArrayDeque<>(), new ArrayDeque<>()));
		boolean linked = playing == Motion.HOOK_ORBIT || playing == Motion.HOOK_ORBIT_ON || playing == Motion.HOOK_ORBIT_END;
		for (int i = 1; i <= 4; i++) {
			float at = from + (partial - from) * i / 4;
			if (!cuts(playing, motion.part(at))) {
				continue;
			}
			float[][] pose = motion.at(at, eyes);
			for (int hand = 0; hand < 2; hand++) {
				boolean sidearm = playing == Motion.SPEAR_REVERSAL;
				if (type != WeaponType.HOOKS && (hand == 1) != sidearm) {
					continue;
				}
				float near = type == WeaponType.HAMMER ? 1.05F : type == WeaponType.SPEAR && !sidearm ? 1.75F : linked && hand == 1 ? -0.4F : 0.62F;
				float far = type == WeaponType.HAMMER ? 1.6F : type == WeaponType.SPEAR && !sidearm ? 2.4F : linked && hand == 1 ? 0.35F : sidearm ? 1.1F : 1.22F;
				int color = type == WeaponType.HAMMER ? ClientState.get(Net.Field.HAMMER) == 5 && player == Minecraft.getInstance().player ? 0xFF7A3A : 0xD8DEE8 : type == WeaponType.SPEAR ? 0xE6ECF6 : hand == 0 ? 0xFF6A5E : 0xFFB45A;
				float[] item = pose[hand == 0 ? Poses.RIGHT_ITEM : Poses.LEFT_ITEM];
				streaks.get(hand).add(new Edge(WeaponMotion.world(player, along(item, near), at, eyes), WeaponMotion.world(player, along(item, far), at, eyes), now, color));
			}
		}
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null) {
				return;
			}
			long now = Util.getMillis();
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			boolean first = client.options.getCameraType().isFirstPerson();
			Map<Vec3[], int[]> quads = new java.util.LinkedHashMap<>();
			for (AbstractClientPlayer player : client.level.players()) {
				WeaponMotion motion = WeaponMotion.of(player);
				WeaponType type = motion == null || !motion.isActive() ? null : WeaponMotion.weapon(player);
				if (type == null) {
					continue;
				}
				boolean eyes = player == client.player && first;
				follow(player, motion, type, partial, eyes, now);
				Sash sash = sash(player);
				if (sash != null) {
					float[][] pose = motion.at(partial, eyes);
					Vec3 hand = WeaponMotion.world(player, WeaponMotion.hand(pose, Poses.RIGHT_ARM), partial, eyes), tail = WeaponMotion.world(player, along(pose[Poses.LEFT_ITEM], -0.3F), partial, eyes);
					ribbon(quads, hand, tail, camera, sash.out(partial) < 1 ? 0.05 : 0.004, now);
				}
			}
			for (List<Deque<Edge>> streaks : STREAKS.values()) {
				for (Deque<Edge> streak : streaks) {
					while (!streak.isEmpty() && now - streak.peekFirst().when > LIFE) {
						streak.removeFirst();
					}
					Edge last = null;
					for (Edge edge : streak) {
						if (last != null && edge.when - last.when < 80 && last.far.distanceTo(edge.far) < 3) {
							int a = alpha(last, now), b = alpha(edge, now);
							quads.put(new Vec3[] {last.near, last.far, edge.far, edge.near}, new int[] {last.color, a << 24 | last.color, b << 24 | edge.color, edge.color});
						}
						last = edge;
					}
				}
			}
			BROKEN.removeIf(broken -> now - broken.from > broken.crack.ticks() * 50L);
			for (Broken broken : BROKEN) {
				crack(quads, broken, now);
			}
			if (quads.isEmpty()) {
				return;
			}
			PoseStack poses = context.poseStack();
			poses.pushPose();
			poses.translate(-camera.x, -camera.y, -camera.z);
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> quads.forEach((corners, colors) -> {
				for (int i = 0; i < 4; i++) {
					vertex(pose, buffer, corners[i], colors[i]);
				}
			}));
			poses.popPose();
		});
	}

	private static int alpha(Edge edge, long now) {
		float left = Math.max(0, 1 - (now - edge.when) / (float) LIFE);
		return (int) (165 * left * left);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vec3 at, int color) {
		buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color);
	}

	/** Cloth between two points. It sags while it's loose, and is tight once the hooks bite. */
	private static void ribbon(Map<Vec3[], int[]> quads, Vec3 from, Vec3 to, Vec3 camera, double sag, long now) {
		double far = from.distanceTo(to);
		int parts = Math.max(6, (int) (far * 2.5));
		Vec3 last = null, lastSide = null;
		for (int i = 0; i <= parts; i++) {
			double t = i / (double) parts, wave = Math.sin(t * Math.PI);
			Vec3 at = from.lerp(to, t).add(0, -wave * far * sag + Math.sin(t * 14 - now / 60.0) * wave * 0.03, 0);
			Vec3 side = to.subtract(from).cross(at.subtract(camera));
			side = side.lengthSqr() < 1.0E-8 ? new Vec3(0, 0.05, 0) : side.normalize().scale(0.055);
			if (last != null) {
				quads.put(new Vec3[] {last.add(lastSide), last, at, at.add(side)}, new int[] {SASH, SASH, SASH, SASH});
				quads.put(new Vec3[] {last, last.subtract(lastSide), at.subtract(side), at}, new int[] {SASH_DARK, SASH_DARK, SASH_DARK, SASH_DARK});
			}
			last = at;
			lastSide = side;
		}
	}

	/** Jagged lines running out from where it hit, and a ring ahead of them. */
	private static void crack(Map<Vec3[], int[]> quads, Broken broken, long now) {
		Net.Crack c = broken.crack;
		float age = (now - broken.from) / (c.ticks() * 50F), grown = Math.min(1, (now - broken.from) / 160F);
		int dark = (int) (200 * Math.min(1, (1 - age) * 2.5F)) << 24 | 0x14100E;
		Vec3 middle = new Vec3(c.x(), c.y() + 0.035, c.z());
		java.util.Random random = new java.util.Random((long) (c.x() * 31 + c.z() * 17));
		int rays = 9 + (int) c.radius();
		for (int r = 0; r < rays; r++) {
			double angle = Math.PI * 2 * r / rays + random.nextDouble() * 0.4, reach = c.radius() * (0.55 + random.nextDouble() * 0.4) * grown, wide = 0.1 + c.radius() * 0.018;
			Vec3 at = middle;
			for (int s = 1; s <= 5; s++) {
				angle += (random.nextDouble() - 0.5) * 0.7;
				Vec3 next = at.add(Math.cos(angle) * reach / 5, 0, Math.sin(angle) * reach / 5), side = new Vec3(-Math.sin(angle), 0, Math.cos(angle));
				double a = wide * (6 - s) / 5, b = wide * (5 - s) / 5;
				quads.put(new Vec3[] {at.add(side.scale(a)), at.subtract(side.scale(a)), next.subtract(side.scale(b)), next.add(side.scale(b))}, new int[] {dark, dark, dark, dark});
				at = next;
			}
		}
		float ring = (now - broken.from) / 320F;
		if (ring < 1) {
			double out = c.radius() * ring, in = Math.max(0, out - 0.3 - c.radius() * 0.06);
			int bright = (int) (150 * (1 - ring)) << 24 | 0xE9D3A8, clear = 0xE9D3A8;
			for (int i = 0; i < 40; i++) {
				double a = Math.PI * 2 * i / 40, b = Math.PI * 2 * (i + 1) / 40;
				quads.put(new Vec3[] {middle.add(Math.cos(a) * in, 0.01, Math.sin(a) * in), middle.add(Math.cos(a) * out, 0.01, Math.sin(a) * out),
						middle.add(Math.cos(b) * out, 0.01, Math.sin(b) * out), middle.add(Math.cos(b) * in, 0.01, Math.sin(b) * in)}, new int[] {clear, bright, bright, clear});
			}
		}
	}
}
