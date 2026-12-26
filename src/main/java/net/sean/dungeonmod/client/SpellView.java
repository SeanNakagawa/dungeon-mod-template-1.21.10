package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.spells.Cuboids;
import net.sean.dungeonmod.spells.Spells;

/**
 * Draws the mage's spells. The server only says which spell, where, and when it began; every game works out the same cubes for every
 * moment by itself. A spell was designed with its aim point at a fixed distance, so what's between the caster and the aim is stretched to
 * fit, and both ends keep their shape.
 */
public final class SpellView {
	/** Every texture: its name, then which picture is on its sides, top and bottom, front and back. */
	private static final String[] TEXTURES = {
			"mote 0 0 0 0",
			"foam 1 1 1 1",
			"ice 2 2 2 2",
			"puff 3 3 3 3",
			"snow 4 4 4 4",
			"black 5 5 5 5",
			"iron 6 6 6 6",
			"stone 7 7 7 7",
			"timZ 8 9 10 10",
			"feather 11 11 11 11",
			"featherRed 12 12 12 12",
			"straw 13 14 13 13",
			"sack 15 15 15 15",
			"white 16 16 16 16",
			"dirt 17 17 17 17",
			"ashY 18 19 18 18",
			"water0 20 20 20 20",
			"water1 21 21 21 21",
			"water2 22 22 22 22",
			"water3 23 23 23 23",
			"water4 24 24 24 24",
			"water5 25 25 25 25",
			"deep0 26 26 26 26",
			"deep1 27 27 27 27",
			"deep2 28 28 28 28",
			"deep3 29 29 29 29",
			"deep4 30 30 30 30",
			"deep5 31 31 31 31"
	};
	private static final int ACROSS = 32, DOWN = 16;
	private static final float CELL = 4; // blocks of texture in one cell of the picture
	private static final Map<String, int[]> SIDES = new HashMap<>();
	private static final float[][] N = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}, U = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {-1, 0, 0}},
			V = {{0, 1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}};
	private static final int[] PICTURE = {0, 0, 1, 1, 3, 2};

	static {
		for (String line : TEXTURES) {
			String[] parts = line.split(" ");
			SIDES.put(parts[0], new int[] {Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), Integer.parseInt(parts[4])});
		}
	}

	private static final class Shown {
		final Net.Cast cast;
		final Spells.Show show;
		final int since = ticks;
		final double[][] last; // where each target was, in case it's gone
		Vec3 drift = Vec3.ZERO;

		Shown(Net.Cast cast) {
			this.cast = cast;
			show = new Spells.Show(cast.id(), cast.choices());
			last = new double[cast.mobs().size()][];
		}

		double time(float partial) {
			return cast.from() + (ticks - since + partial) / 20.0;
		}
	}

	private static final List<Shown> SHOWN = new ArrayList<>();
	private static final Cuboids PIECES = new Cuboids();
	private static int ticks;
	/** How many cubes the last picture had, and how long working them out took, for tests. */
	public static int pieces;
	public static long took;

	private SpellView() {
	}

	static void add(Net.Cast cast) {
		if ((cast.flags() & Net.Cast.AGAIN) != 0) { // the same one goes on, but differently
			for (Shown shown : SHOWN) {
				if (shown.cast.entity() == cast.entity() && shown.cast.id().equals(cast.id())) {
					shown.show.choose(cast.choices());
				}
			}
			return;
		}
		SHOWN.add(new Shown(cast));
		if (SHOWN.size() > 24) {
			SHOWN.removeFirst();
		}
	}

	public static int count() {
		return SHOWN.size();
	}

	static void clear() {
		SHOWN.clear();
	}

	static void tick(Minecraft client) {
		ticks++;
		SHOWN.removeIf(shown -> shown.time(0) > Math.min(shown.cast.until(), shown.show.seconds() + 0.3));
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null || SHOWN.isEmpty() || CutscenePlayer.isPlaying()) {
				return;
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			PoseStack poses = context.poseStack();
			long start = System.nanoTime();
			int count = 0;
			for (Shown shown : List.copyOf(SHOWN)) {
				Vec3 feet = new Vec3(shown.cast.x(), shown.cast.y(), shown.cast.z());
				if (feet.distanceTo(camera) > 72 || shown.time(partial) > shown.cast.until()) {
					continue;
				}
				List<float[]> quads = new ArrayList<>();
				work(client, shown, partial, camera, quads);
				count += quads.size();
				int light = LightCoordsUtil.getLightCoords(client.level, BlockPos.containing(feet.add(0, 1, 0)));
				context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.entityCutoutCull(DungeonMod.id("textures/spells/atlas.png")), (pose, buffer) -> {
					for (float[] quad : quads) {
						emit(pose, buffer, quad, light);
					}
				});
			}
			pieces = count;
			took = System.nanoTime() - start;
		});
	}

	/** Twelve numbers for the corners, eight for the texture, then color, flash, whether it glows, and which way it faces. */
	private static void emit(PoseStack.Pose pose, VertexConsumer buffer, float[] q, int light) {
		int color = Float.floatToRawIntBits(q[20]), overlay = OverlayTexture.pack(OverlayTexture.u(q[21]), OverlayTexture.v(false));
		boolean glows = q[22] > 0;
		for (int i = 0; i < 4; i++) {
			buffer.addVertex(pose, q[i * 3], q[i * 3 + 1], q[i * 3 + 2]).setColor(color).setUv(q[12 + i * 2], q[13 + i * 2]).setOverlay(overlay).setLight(glows ? LightCoordsUtil.FULL_BRIGHT : light)
					.setNormal(pose, glows ? 0 : q[23], glows ? 1 : q[24], glows ? 0 : q[25]);
		}
	}

	private static void work(Minecraft client, Shown shown, float partial, Vec3 camera, List<float[]> out) {
		Net.Cast cast = shown.cast;
		Spells.Frame frame = shown.show.frame(cast.dist(), (cast.flags() & Net.Cast.FREE) != 0);
		boolean turns = (cast.flags() & Net.Cast.TURNS) != 0 && client.level.getEntity(cast.entity()) != null;
		double yaw = Math.toRadians(turns ? client.level.getEntity(cast.entity()).getViewYRot(partial) : cast.yaw()), fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = -fz, rz = fx, rise = cast.rise();
		Vec3 feet = new Vec3(cast.x(), cast.y(), cast.z());
		// Enemies walk, and the spell goes where they are.
		double[][] targets = new double[last(shown)][];
		boolean basic = cast.shot() >= 0;
		for (int i = 0; i < shown.last.length; i++) {
			Entity mob = client.level.getEntity(cast.mobs().get(i));
			if (mob != null && (shown.last[i] == null || (cast.flags() & Net.Cast.FROZEN) == 0)) {
				Vec3 at = mob.getPosition(partial).subtract(feet);
				shown.last[i] = new double[] {at.x * rx + at.z * rz, at.x * fx + at.z * fz, at.y + (basic ? mob.getBbHeight() * 0.6 - 1.25 : 0)};
			}
			double[] at = shown.last[i] == null ? new double[] {0, cast.dist(), 0} : shown.last[i];
			targets[i] = new double[] {at[0], frame.design(-at[1])};
			if (basic && i == 0) {
				rise = at[2];
			}
		}
		Entity caster = client.level.getEntity(cast.entity());
		if (caster != null && (cast.flags() & Net.Cast.STAYS) == 0) {
			shown.drift = caster.getPosition(partial).subtract(feet);
			if ((cast.flags() & Net.Cast.FLOATS) != 0) {
				shown.drift = shown.drift.multiply(1, 0, 1);
			}
		}
		Vec3 eye = camera.subtract(feet);
		PIECES.reset();
		shown.show.draw(PIECES, shown.time(partial), cast.rarity(), cast.shot(), targets, cast.path(), eye.x * rx + eye.z * rz, eye.y, frame.design(-(eye.x * fx + eye.z * fz)));
		if (turns) { // all of it goes along
			feet = feet.add(shown.drift);
			shown.drift = Vec3.ZERO;
		}
		float[] f = PIECES.f, p = new float[12];
		boolean first = client.options.getCameraType().isFirstPerson();
		double bx = feet.x - camera.x, by = feet.y - camera.y, bz = feet.z - camera.z;
		for (int i = 0; i < PIECES.n; i++) {
			int[] sides = SIDES.get(PIECES.mats[i].name());
			if (sides == null || shown.show.isProp(PIECES.mats[i])) {
				continue;
			}
			int k = i * Cuboids.STRIDE;
			float sx = f[k + 12], sy = f[k + 13], sz = f[k + 14];
			double reach = Math.max(sx * len(f, k, 0), Math.max(sy * len(f, k, 1), sz * len(f, k, 2)));
			boolean bends = reach > 1.6; // a long one reaches from one end to the other
			double midZ = f[k + 11], mid = frame.world(midZ) - midZ, near = frame.near(midZ);
			double wx = bx + rx * f[k + 3] - fx * (midZ + mid) + shown.drift.x * near, wz = bz + rz * f[k + 3] - fz * (midZ + mid) + shown.drift.z * near;
			double wy = by + f[k + 7] + rise * (1 - near) + shown.drift.y * near, clear = Math.min(2.8, 0.45 + reach * 2);
			if (first && wx * wx + wy * wy + wz * wz < clear * clear) {
				continue; // right in their face
			}
			int level = Math.max(1, Math.min(16, Math.round(f[k + 15] * 16)));
			int color = 0xFF000000 | channel(f[k + 16]) << 16 | channel(f[k + 17]) << 8 | channel(f[k + 18]);
			boolean glows = f[k + 22] >= 0.5F || PIECES.mats[i].name().startsWith("water") || PIECES.mats[i].name().startsWith("deep");
			for (int face = 0; face < 6; face++) {
				float[] n = N[face], u = U[face], v = V[face];
				double nx = f[k] * n[0] + f[k + 1] * n[1] + f[k + 2] * n[2], ny = f[k + 4] * n[0] + f[k + 5] * n[1] + f[k + 6] * n[2], nz = f[k + 8] * n[0] + f[k + 9] * n[1] + f[k + 10] * n[2];
				float ul = Math.abs(u[0]) * sx + Math.abs(u[1]) * sy + Math.abs(u[2]) * sz, vl = Math.abs(v[0]) * sx + Math.abs(v[1]) * sy + Math.abs(v[2]) * sz;
				int nu = Math.max(1, (int) Math.ceil(ul / 3)), nv = Math.max(1, (int) Math.ceil(vl / 3));
				double wnx = rx * nx - fx * nz, wnz = rz * nx - fz * nz;
				for (int a = 0; a < nu; a++) {
					for (int b = 0; b < nv; b++) {
						for (int j = 0; j < 4; j++) {
							float cu = (j == 1 || j == 2 ? a + 1F : a) / nu - 0.5F, cv = (j >= 2 ? b + 1F : b) / nv - 0.5F;
							float x = (n[0] * 0.5F + cu * u[0] + cv * v[0]) * sx, y = (n[1] * 0.5F + cu * u[1] + cv * v[1]) * sy, z = (n[2] * 0.5F + cu * u[2] + cv * v[2]) * sz;
							double px = f[k] * x + f[k + 1] * y + f[k + 2] * z + f[k + 3], py = f[k + 4] * x + f[k + 5] * y + f[k + 6] * z + f[k + 7], pz = f[k + 8] * x + f[k + 9] * y + f[k + 10] * z + f[k + 11];
							double way = bends ? frame.world(pz) : pz + mid, close = bends ? frame.near(pz) : near;
							p[j * 3] = (float) (bx + rx * px - fx * way + shown.drift.x * close);
							p[j * 3 + 1] = (float) (by + py + rise * (1 - close) + shown.drift.y * close);
							p[j * 3 + 2] = (float) (bz + rz * px - fz * way + shown.drift.z * close);
						}
						if (p[0] * wnx + p[1] * ny + p[2] * wnz >= 0) {
							continue; // the far side
						}
						float[] quad = new float[26];
						System.arraycopy(p, 0, quad, 0, 12);
						int cell = sides[PICTURE[face]] * 16 + level - 1;
						float du = ul / nu, dv = vl / nv, u0 = part(a * du + f[k + 20] / 16), v0 = part((nv - 1 - b) * dv + f[k + 21] / 16);
						for (int j = 0; j < 4; j++) {
							float tu = u0 + (j == 1 || j == 2 ? du : 0), tv = v0 + (j >= 2 ? 0 : dv);
							quad[12 + j * 2] = (cell % ACROSS + Math.min(tu / CELL, 0.9999F)) / ACROSS;
							quad[13 + j * 2] = (cell / ACROSS + Math.min(tv / CELL, 0.9999F)) / DOWN;
						}
						quad[20] = Float.intBitsToFloat(color);
						quad[21] = Math.min(1, f[k + 19] * 0.62F);
						quad[22] = glows ? 1 : 0;
						quad[23] = (float) wnx;
						quad[24] = (float) ny;
						quad[25] = (float) wnz;
						out.add(quad);
					}
				}
			}
		}
	}

	private static int last(Shown shown) {
		return shown.last.length;
	}

	private static float part(float x) {
		return x - (float) Math.floor(x);
	}

	private static double len(float[] f, int k, int column) {
		double a = f[k + column], b = f[k + 4 + column], c = f[k + 8 + column];
		return Math.sqrt(a * a + b * b + c * c);
	}

	private static int channel(float x) {
		return Math.max(0, Math.min(255, Math.round(x * 255)));
	}
}
