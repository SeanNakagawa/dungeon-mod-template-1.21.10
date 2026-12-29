package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Grow;
import net.sean.dungeonmod.Net;
import org.joml.Vector3f;

/** Draws roots, vines, thorns, flowers and everything else in Grow, and the vines on the Hanged Seraph. All of it is square ropes that get thinner toward the end. */
public final class Growths {
	static final Identifier TEXTURE = DungeonMod.id("textures/entity/growth.png");
	/** Which strip of the picture. */
	static final int ROOT = 0, VINE = 1, BONE = 2, PETAL = 3, LIGHT = 4, IRON = 5, GRASS = 6, SPORE = 7, SPARK = -1; // a spark is one bright pixel, lit the same from every side
	static final int BRIGHT = LightCoordsUtil.FULL_BRIGHT;

	private record One(Net.Growth what, Grow kind, long from, int light, long until) {
	}

	private static final List<One> ALL = new ArrayList<>();

	private Growths() {
	}

	static void add(Net.Growth what) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		long from = Util.getMillis();
		if (what.key() != 0) { // the old one's place, and its age
			for (One old : ALL) {
				if (old.what.key() == what.key()) {
					from = Math.min(from, old.from);
				}
			}
			ALL.removeIf(old -> old.what.key() == what.key());
			if (what.ticks() <= 0) {
				return;
			}
		}
		Grow kind = Grow.values()[what.kind()];
		boolean shines = kind == Grow.STREAM || kind == Grow.LANCE || kind == Grow.FLAME || kind == Grow.LIFE || kind == Grow.PULSE;
		ALL.add(new One(what, kind, from, shines ? BRIGHT : LightCoordsUtil.getLightCoords(level, BlockPos.containing(what.x(), what.y() + 1, what.z())), Util.getMillis() + what.ticks() * 50L));
	}

	static void clear() {
		ALL.clear();
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			if (Minecraft.getInstance().level == null || ALL.isEmpty()) {
				return;
			}
			long now = Util.getMillis();
			ALL.removeIf(one -> now > one.until + (one.what.key() == 0 ? 0 : 400));
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			for (One one : ALL) {
				poses.pushPose();
				poses.translate(one.what.x() - camera.x, one.what.y() - camera.y, one.what.z() - camera.z);
				Vector3f to = new Vector3f((float) (one.what.x2() - one.what.x()), (float) (one.what.y2() - one.what.y()), (float) (one.what.z2() - one.what.z()));
				float t = (now - one.from) / 1000F, life = one.kind == Grow.LIFE ? (one.until - one.from) / 1000F : one.what.ticks() / 20F;
				context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.entityCutout(TEXTURE), (last, buffer) -> draw(last, buffer, one, to, t, life));
				poses.popPose();
			}
		});
	}

	private static float random(int a, int b) {
		double s = Math.sin(a * 127.1 + b * 311.7) * 43758.5;
		return (float) (s - Math.floor(s));
	}

	private static float ease(float x) {
		x = Mth.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	/** Pops up a little too far, stays, and shrinks at the end. */
	private static float grown(float t, float life, float in, float away) {
		float up = t < in ? t / in * 1.1F : 1 + 0.1F * Math.max(0, 1 - (t - in) / 0.15F);
		return Math.min(up, Mth.clamp((life - t) / away, 0, 1.1F));
	}

	private static void draw(PoseStack.Pose last, VertexConsumer buffer, One one, Vector3f to, float t, float life) {
		int seed = one.what.seed(), light = one.light;
		float size = one.what.size();
		Vector3f none = new Vector3f();
		switch (one.kind) {
			case BRIAR -> {
				float g = grown(t, life, 0.13F, 0.4F);
				for (int i = 0; i < 6 && g > 0.02F; i++) {
					double turn = i * Math.PI / 3 + random(i, seed) * 1.2, out = random(i, seed + 1) * size * 0.12;
					float high = size * (0.6F + random(i, seed + 2) * 0.6F) * g, lean = 0.25F + random(i, seed + 3) * 0.75F;
					Vector3f[] line = new Vector3f[6];
					for (int j = 0; j < 6; j++) {
						float k = j / 5F;
						line[j] = new Vector3f((float) (Math.cos(turn) * (out + lean * high * 0.5 * k * k) + Math.sin(k * 5 + i) * size * 0.03), (k - 0.06F) * high * (1 - 0.12F * k * lean),
								(float) (Math.sin(turn) * (out + lean * high * 0.5 * k * k) + Math.cos(k * 4 + i) * size * 0.03));
					}
					rope(last, buffer, line, size * 0.05F * (1 - 0.1F * i / 6), 0.18F, ROOT, -1, light, 1.6F, i + seed);
				}
			}
			case SPIKE -> {
				float g = t < 0.16F ? t / 0.16F : Mth.clamp((life - t) / 0.45F, 0, 1);
				if (g > 0.02F) {
					int many = size > 0.5F ? 3 : 1;
					Vector3f side = new Vector3f(to).cross(0.3F, 1, 0.2F).normalize(), other = new Vector3f(side).cross(to).normalize();
					for (int i = 0; i < many; i++) {
						Vector3f[] line = new Vector3f[9];
						for (int j = 0; j < 9; j++) {
							float k = j / 8F, wide = size * 0.55F * (1 - k * 0.6F);
							line[j] = new Vector3f(to).mul(k * g).add(new Vector3f(side).mul(wide * (float) Math.sin(k * 7 + i * 2.1 + seed))).add(new Vector3f(other).mul(wide * (float) Math.cos(k * 6 + i * 2.1 + seed)));
						}
						rope(last, buffer, line, size * (many == 1 ? 0.5F : 0.36F), 0.2F, ROOT, -1, light, 0.9F, i + seed);
					}
				}
			}
			case WHIP -> {
				float out = Math.min(ease(t / (life * 0.3F)), Mth.clamp((life - t) / 0.4F, 0, 1)), hit = life * 0.6F;
				float k = t < hit - 0.13F ? 0.25F * (1 - ease(t / (life * 0.35F))) : t < hit ? (t - hit + 0.13F) / 0.13F : Math.max(0.35F, 1 - (t - hit) / (life - hit) * 0.7F);
				float far = (float) Math.hypot(to.x, to.z), x = to.x / Math.max(0.01F, far), z = to.z / Math.max(0.01F, far), high = size * out;
				if (out > 0.02F) {
					rope(last, buffer, curve(14, new Vector3f(0, -0.2F, 0), new Vector3f(x * (-0.5F + k * 0.9F), high * 0.42F, z * (-0.5F + k * 0.9F)),
							new Vector3f(x * (-1.6F * (1 - k) + far * 0.45F * k), high * (1 - 0.45F * k), z * (-1.6F * (1 - k) + far * 0.45F * k)),
							new Vector3f(x * (-2.5F * (1 - k) + far * k), high * 1.12F * (1 - k) + 0.1F, z * (-2.5F * (1 - k) + far * k))), 0.2F, 0.25F, VINE, -1, light, 1.4F, seed);
				}
			}
			case ROPE -> {
				float g = one.what.key() != 0 ? 1 : Math.min(ease(t / 0.3F), Mth.clamp((life - t) / 0.4F, 0, 1)), long_ = to.length();
				Vector3f end = new Vector3f(to).mul(g);
				rope(last, buffer, curve(12, none, new Vector3f(end).mul(0.5F).add((float) Math.sin(t * 2 + seed) * 0.05F * long_, -0.05F * long_, (float) Math.cos(t * 1.7F + seed) * 0.05F * long_), end), size * 0.5F, 0.7F, VINE, -1, light, 0.8F, seed);
			}
			case FLOWER -> {
				float g = Math.min(ease(t / 0.7F), Mth.clamp((life - t) / 0.4F, 0, 1)), open = ease((t - (float) one.what.x2()) / 0.25F + 1) * (t < one.what.x2() - 0.25F ? 0 : 1), high = size * g;
				if (g > 0.03F) {
					Vector3f top = new Vector3f((float) Math.sin(seed) * 0.12F * size, high, (float) Math.cos(seed) * 0.12F * size);
					rope(last, buffer, curve(5, none, new Vector3f(0.08F * size, high * 0.5F, -0.06F * size), top), 0.075F * size, 0.7F, VINE, -1, light, 0, seed);
					for (int i = 0; i < 8; i++) {
						double turn = i * Math.PI / 4 + seed, fold = 0.35 + open * 1.15;
						Vector3f tip = new Vector3f((float) (Math.cos(turn) * Math.sin(fold)), (float) Math.cos(fold), (float) (Math.sin(turn) * Math.sin(fold))).mul(0.5F * high).add(top);
						rope(last, buffer, new Vector3f[] {top, tip}, 0.13F * high, 0.75F, PETAL, -1, light, 0, i);
					}
					rope(last, buffer, new Vector3f[] {new Vector3f(top).add(0, -0.05F * size, 0), new Vector3f(top).add(0, 0.14F * high, 0)}, 0.12F * high, 0.8F, open > 0.5F ? SPORE : PETAL, -1, light, 0, 9);
				}
			}
			case STREAM -> {
				float g = Math.min(ease(t / 0.4F), Mth.clamp((life - t) / 0.3F, 0, 1));
				Vector3f[] line = curve(18, none, new Vector3f(to).mul(0.5F).add(0, 0.18F * to.length() + (float) Math.sin(t * 1.4F + seed) * 0.4F, 0), to);
				rope(last, buffer, line, size * 0.5F * g, 1, LIGHT, -1, BRIGHT, 0, seed);
				for (int i = 0; i < 5; i++) {
					Vector3f at = line[(int) ((t * 0.7F + i / 5F) % 1 * 17)];
					rope(last, buffer, new Vector3f[] {new Vector3f(at).add(0, -size * g, 0), new Vector3f(at).add(0, size * g, 0)}, size * g, 1, LIGHT, -1, BRIGHT, 0, i);
				}
			}
			case CAGE -> {
				float g = Math.min(ease(t / 0.2F), Mth.clamp((life - t) / 0.25F, 0, 1));
				for (int i = 0; i < 11 && g > 0.03F; i++) {
					double turn = i * Math.PI * 2 / 11;
					Vector3f[] line = new Vector3f[8];
					for (int j = 0; j < 8; j++) {
						float k = j / 7F * g, in = size * (1 - k * k * k * 0.92F);
						line[j] = new Vector3f((float) Math.cos(turn + k * 0.5) * in, size * 2.9F * k, (float) Math.sin(turn + k * 0.5) * in);
					}
					rope(last, buffer, line, 0.1F, 0.55F, ROOT, -1, light, 0.9F, i + seed);
				}
			}
			case GRASS -> {
				float out = size * Math.min(1, t / life * 1.15F);
				for (int ring = 0; ring < 3; ring++) {
					float at = out - ring * 0.7F, high = 0.7F * (1 - t / life) * (1 - ring * 0.25F);
					int many = (int) Math.min(90, at * 9);
					for (int i = 0; i < many && at > 0.4F; i++) {
						double turn = i * Math.PI * 2 / many + ring;
						float x = (float) Math.cos(turn) * at, z = (float) Math.sin(turn) * at;
						rope(last, buffer, new Vector3f[] {new Vector3f(x, 0, z), new Vector3f(x * 1.02F, high * (0.7F + random(i, ring) * 0.6F), z * 1.02F)}, 0.06F, 0.3F, ring == 2 ? ROOT : GRASS, -1, light, 0, i);
					}
				}
			}
			case BARS -> {
				float g = Math.min(ease(t / 0.2F), Mth.clamp((life - t) / 0.3F, 0, 1)), long_ = to.length();
				int many = Math.max(2, Math.round(long_ / 0.55F));
				for (int i = 0; i <= many && g > 0.03F; i++) {
					Vector3f foot = new Vector3f(to).mul(i / (float) many);
					float high = size * g * (0.9F + random(i, seed) * 0.2F);
					rope(last, buffer, new Vector3f[] {new Vector3f(foot).add(0, -0.1F, 0), new Vector3f(foot).add(0, high, 0)}, 0.07F, 1, IRON, -1, light, 0, i);
					rope(last, buffer, new Vector3f[] {new Vector3f(foot).add(0, high, 0), new Vector3f(foot).add(0, high + 0.32F * g, 0)}, 0.07F, 0.1F, IRON, -1, light, 0, i);
				}
				for (float at : new float[] {0.3F, 0.78F}) {
					rope(last, buffer, new Vector3f[] {new Vector3f(0, size * at * g, 0), new Vector3f(to).add(0, size * at * g, 0)}, 0.08F * g, 1, IRON, -1, light, 0, 1);
				}
			}
			case ARM -> {
				float g = Math.min(ease(t / 0.22F), Mth.clamp((life - t) / 0.35F, 0, 1));
				Vector3f hand = new Vector3f(to).mul(g), elbow = new Vector3f(hand).mul(0.5F).add(0, 0.5F * g, 0), way = new Vector3f(hand).sub(elbow).normalize(), side = new Vector3f(way).cross(0, 1, 0).normalize();
				rope(last, buffer, new Vector3f[] {none, elbow}, 0.075F, 1, BONE, -1, light, 0, 1);
				rope(last, buffer, new Vector3f[] {elbow, hand}, 0.065F, 1, BONE, -1, light, 0, 2);
				for (int i = -2; i <= 2 && g > 0.1F; i++) {
					Vector3f root = new Vector3f(side).mul(i * 0.1F).add(hand), tip = new Vector3f(way).mul(0.36F - Math.abs(i) * 0.05F).add(root).add(new Vector3f(side).mul(i * 0.05F)).add(0, -0.12F, 0);
					rope(last, buffer, new Vector3f[] {root, tip}, 0.035F, 0.6F, BONE, -1, light, 0, i);
				}
			}
			case LIFE, PULSE -> {
				boolean pulse = one.kind == Grow.PULSE;
				float g = pulse ? 1 : Math.min(ease(t / 0.4F), Mth.clamp((life - t) / 0.3F, 0, 1)), long_ = to.length();
				Vector3f[] line = curve(40, none, new Vector3f(to).mul(0.35F).add(0, 0.13F * long_, 0), new Vector3f(to).mul(0.7F).add(0, 0.08F * long_, 0), to);
				int many = pulse ? 16 : Mth.clamp((int) (long_ * 3.5F), 32, 110);
				for (int i = 0; i < many; i++) {
					float at = pulse ? t / life * 1.3F - i * 0.018F : (t * 0.07F + i / (float) many) % 1;
					if (at < 0 || at >= 1) {
						continue;
					}
					float along = at * 39.99F, beat = pulse ? 2.4F * (1 - i / 16F) : 0.6F + 0.7F * (float) Math.pow(Math.max(0, Math.sin(at * 22 - t * 4.2F)), 3), big = 0.045F * beat * size * g;
					Vector3f here = new Vector3f(line[(int) along]).lerp(line[(int) along + 1], along % 1);
					double turn = i * 2.4 + t * 2;
					here.add((float) Math.cos(turn) * 0.12F, (float) Math.sin(turn) * 0.12F, (float) Math.sin(turn * 0.7) * 0.12F);
					Vector3f way = new Vector3f(line[(int) along + 1]).sub(line[(int) along]).normalize(big * 2.2F);
					rope(last, buffer, new Vector3f[] {new Vector3f(here).sub(way), new Vector3f(here).add(way)}, big, 1, SPARK, i % 5 == 1 ? 0xFFD3F08A : pulse ? 0xFFFFF0BC : 0xFFFFDA6B, BRIGHT, 0, i);
				}
			}
			case LANCE, FLAME -> {
				float head = Math.min(1, t / 0.12F), tail = Mth.clamp((t - life * 0.35F) / (life * 0.6F), 0, 1), thin = 1 - tail;
				int color = one.kind == Grow.LANCE ? -1 : 0xFFFFA93C, inner = one.kind == Grow.LANCE ? -1 : 0xFFFFE6A0, strip = one.kind == Grow.LANCE ? LIGHT : BONE;
				rope(last, buffer, new Vector3f[] {new Vector3f(to).mul(tail * 0.4F), new Vector3f(to).mul(head)}, size * 0.5F * thin, 0.8F, strip, color, BRIGHT, 0, 1);
				rope(last, buffer, new Vector3f[] {new Vector3f(to).mul(tail * 0.4F), new Vector3f(to).mul(head * 1.02F)}, size * 0.3F * thin, 0.8F, BONE, inner, BRIGHT, 0, 2);
			}
		}
	}

	/** A smooth line through three or four points. */
	private static Vector3f[] curve(int pieces, Vector3f... through) {
		Vector3f[] line = new Vector3f[pieces + 1];
		int last = through.length - 1;
		for (int i = 0; i <= pieces; i++) {
			float at = i / (float) pieces * last;
			int from = Math.min(last - 1, (int) at);
			float k = at - from;
			Vector3f a = from > 0 ? through[from - 1] : new Vector3f(through[0]).mul(2).sub(through[1]), b = through[from], c = through[from + 1], d = from + 2 <= last ? through[from + 2] : new Vector3f(c).mul(2).sub(b);
			line[i] = new Vector3f();
			for (int axis = 0; axis < 3; axis++) {
				line[i].setComponent(axis, 0.5F * (2 * b.get(axis) + (c.get(axis) - a.get(axis)) * k + (2 * a.get(axis) - 5 * b.get(axis) + 4 * c.get(axis) - d.get(axis)) * k * k
						+ (3 * b.get(axis) - a.get(axis) - 3 * c.get(axis) + d.get(axis)) * k * k * k));
			}
		}
		return line;
	}

	/** One vine that hangs between two points. */
	static void vine(PoseStack.Pose last, VertexConsumer buffer, Vector3f from, Vector3f to, float thick, float sag, int strip, int color, int light, boolean thorns, int seed) {
		int pieces = from.distance(to) > 4 ? 8 : 5;
		Vector3f[] line = new Vector3f[pieces + 1];
		for (int i = 0; i <= pieces; i++) {
			float k = i / (float) pieces, bend = (float) Math.sin(k * Math.PI);
			line[i] = new Vector3f(from).lerp(to, k).add((float) Math.sin(seed * 2.4 + k * 7) * bend * 0.05F, -sag * bend, (float) Math.cos(seed * 1.7 + k * 6) * bend * 0.05F);
		}
		rope(last, buffer, line, thick, 1, strip, color, light, thorns ? 1.4F : 0, seed);
	}

	/** thick is half its width at the start, and tip how much of that is left at the end. thorns are that many times its thickness long. */
	static void rope(PoseStack.Pose last, VertexConsumer buffer, Vector3f[] line, float thick, float tip, int strip, int color, int light, float thorns, int seed) {
		Vector3f side = new Vector3f(), up = new Vector3f(), way = new Vector3f(), sideWas = new Vector3f(), upWas = new Vector3f();
		int end = line.length - 1;
		for (int i = 0; i <= end; i++) {
			way.set(line[Math.min(end, i + 1)]).sub(line[Math.max(0, i - 1)]);
			if (way.lengthSquared() < 1.0E-9F) {
				way.set(0, 1, 0);
			}
			way.normalize();
			way.cross(Math.abs(way.y) > 0.92F ? 1 : 0, Math.abs(way.y) > 0.92F ? 0 : 1, 0, side).normalize();
			side.cross(way, up).normalize();
			float wide = thick * (1 + (tip - 1) * i / end);
			side.mul(wide);
			up.mul(wide);
			if (i > 0) {
				Vector3f a = line[i - 1], b = line[i];
				float v = (i + seed & 3) / 4F;
				face(last, buffer, a, b, sideWas, upWas, side, up, 1, true, strip, v, color, light);
				face(last, buffer, a, b, sideWas, upWas, side, up, -1, false, strip, v, color, light);
				face(last, buffer, a, b, upWas, sideWas, up, side, -1, true, strip, v, color, light);
				face(last, buffer, a, b, upWas, sideWas, up, side, 1, false, strip, v, color, light);
				if (thorns > 0 && i < end) {
					double turn = i * 2.4 + seed;
					Vector3f out = new Vector3f(side).mul((float) Math.cos(turn)).add(new Vector3f(up).mul((float) Math.sin(turn))).mul(1 + thorns).add(b), foot = new Vector3f(way).mul(wide * 0.5F).add(b);
					thorn(last, buffer, new Vector3f(b).sub(new Vector3f(way).mul(wide * 0.4F)), foot, out.add(new Vector3f(way).mul(wide * 0.8F)), light);
				}
			}
			sideWas.set(side);
			upWas.set(up);
		}
	}

	private static void face(PoseStack.Pose last, VertexConsumer buffer, Vector3f a, Vector3f b, Vector3f acrossA, Vector3f outA, Vector3f acrossB, Vector3f outB, int sign, boolean turned, int strip, float v, int color, int light) {
		boolean spark = strip == SPARK;
		float nx = outA.x * sign, ny = outA.y * sign, nz = outA.z * sign, long_ = Math.max(1.0E-5F, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)), u = strip / 8F;
		for (int corner = 0; corner < 4; corner++) {
			int i = turned ? 3 - corner : corner;
			boolean far = i == 1 || i == 2;
			float side = i < 2 ? -1 : 1;
			Vector3f at = far ? b : a, across = far ? acrossB : acrossA, out = far ? outB : outA;
			buffer.addVertex(last, at.x + across.x * side + out.x * sign, at.y + across.y * side + out.y * sign, at.z + across.z * side + out.z * sign).setColor(color)
					.setUv(spark ? 20.5F / 64 : u + (side < 0 ? 0.004F : 0.121F), spark ? 12.5F / 32 : v + (far ? 0.24F : 0.01F)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
					.setNormal(last, spark ? 0 : nx / long_, spark ? 1 : ny / long_, spark ? 0 : nz / long_);
		}
	}

	private static void thorn(PoseStack.Pose last, VertexConsumer buffer, Vector3f a, Vector3f b, Vector3f tip, int light) {
		for (int corner = 0; corner < 8; corner++) { // seen from both sides
			int i = corner < 4 ? corner : 7 - corner;
			Vector3f at = i == 0 ? a : i == 1 ? b : tip;
			buffer.addVertex(last, at.x, at.y, at.z).setColor(-1).setUv(0.02F + 0.08F * (i % 2), 0.1F + i * 0.05F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, 0, 1, 0);
		}
	}
}
