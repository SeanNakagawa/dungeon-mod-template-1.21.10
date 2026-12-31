package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Decor;
import net.sean.dungeonmod.DungeonMod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The vines in Decor that move by themselves. Whatever keeps still is a normal block model, and this draws the rest: square pieces, 16 units
 * to the block, in the same shapes as on the design page. Nothing here touches the game, it's only for looks.
 */
public final class Tendrils implements BlockEntityRenderer<Decor.Vines, Tendrils.State> {
	private static final Identifier TEXTURE = DungeonMod.id("textures/entity/tendrils.png");
	/** Which square of the picture. */
	private static final int BONE = 0, OLD_BONE = 1, WOOD = 2, VINE = 3, MOSS = 4, STONE = 5, DARK = 6;
	private static final double TURN = Math.PI * 2;

	/** One square piece: where its middle is, how big, how it's turned, and which part of the picture it shows. That goes by its number, so it never changes. */
	private record Piece(Vector3f at, Vector3f size, Quaternionf turn, int look, int number, float texels) {
	}

	static final class State extends BlockEntityRenderState {
		List<Piece> pieces = List.of();
		float yaw;
	}

	static void register() {
		BlockEntityRenderers.register(Decor.VINES, Tendrils::new);
		// The game's own plants are gray and get their color here: leaves first, then dead leaves.
		BlockColorRegistry.register(List.of(state -> 0xFF6F8F3C, state -> 0xFF8A6A38), Decor.CROSS, Decor.HEADSTONE, Decor.MOSSY_LOG, Decor.BRANCHES, Decor.MOSSY_BRICKS);
	}

	private Tendrils(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Decor.Vines vines, State state, float partial, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
		BlockEntityRenderer.super.extractRenderState(vines, state, partial, camera, cracks);
		if (vines.getLevel() == null) {
			return;
		}
		int own = (int) Math.floorMod(vines.getBlockPos().asLong() * 31, 1000L); // no two of them move together
		double t = (vines.getLevel().getGameTime() % 72000 + partial) / 20.0 + own * 0.37;
		state.yaw = -vines.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot();
		state.pieces = new Maker().make(vines.getBlockState().getBlock(), t);
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.pieces.isEmpty()) {
			return;
		}
		poses.pushPose();
		poses.translate(0.5F, 0, 0.5F);
		poses.mulPose(new Matrix4f().rotationY((float) Math.toRadians(state.yaw)));
		poses.translate(-0.5F, 0, -0.5F);
		poses.scale(1 / 16F, 1 / 16F, 1 / 16F);
		List<Piece> pieces = state.pieces;
		int light = state.lightCoords;
		collector.submitCustomGeometry(poses, RenderTypes.entityCutout(TEXTURE), (last, buffer) -> pieces.forEach(piece -> draw(last, buffer, piece, light)));
		poses.popPose();
	}

	/** Out, right and up for each side, looking at it from outside. */
	private static final float[][] SIDES = {{0, 1, 0, 1, 0, 0, 0, 0, -1}, {0, -1, 0, 1, 0, 0, 0, 0, 1}, {0, 0, 1, 1, 0, 0, 0, 1, 0}, {0, 0, -1, -1, 0, 0, 0, 1, 0}, {1, 0, 0, 0, 0, -1, 0, 1, 0}, {-1, 0, 0, 0, 0, 1, 0, 1, 0}};

	private static void draw(PoseStack.Pose last, VertexConsumer buffer, Piece piece, int light) {
		float u = piece.look * 64 + piece.number * 11 % 48, v = piece.number * 17 % 48;
		Vector3f half = new Vector3f(piece.size).mul(0.5F), out = new Vector3f(), corner = new Vector3f();
		for (int i = 0; i < SIDES.length; i++) {
			float[] side = SIDES[i];
			float wide = i < 4 ? piece.size.x : piece.size.z, high = i < 2 ? piece.size.z : piece.texels > 0 ? piece.texels : piece.size.y;
			piece.turn.transform(out.set(side[0], side[1], side[2]));
			for (int n = 0; n < 4; n++) {
				int right = n < 2 ? -1 : 1, up = n == 0 || n == 3 ? 1 : -1;
				corner.set(side[0] + side[3] * right + side[6] * up, side[1] + side[4] * right + side[7] * up, side[2] + side[5] * right + side[8] * up).mul(half);
				piece.turn.transform(corner).add(piece.at);
				buffer.addVertex(last, corner.x, corner.y, corner.z).setColor(-1).setUv((u + (right > 0 ? wide : 0)) / 512, (v + (up > 0 ? 0 : high)) / 64)
						.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, out.x, out.y, out.z);
			}
		}
	}

	private static Vector3f at(double x, double y, double z) {
		return new Vector3f((float) x, (float) y, (float) z);
	}

	private static double smooth(double x) {
		x = Math.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	/** Every nine seconds: tighten, hold, let go. 0 is loose and 1 is tight. */
	private static double squeeze(double t) {
		double k = t % 9;
		return smooth((k - 3) / 1.6) * (1 - smooth((k - 6) / 2));
	}

	/** Puts one of them together as it is right now. */
	private static final class Maker {
		private final List<Piece> pieces = new ArrayList<>();
		private long seed = 4321; // the same every time, so each leaf stays where it is
		private int number;

		private double random() {
			seed = seed * 48271 % 2147483647;
			return seed / 2147483647.0;
		}

		private double random(double from, double to) {
			return from + random() * (to - from);
		}

		List<Piece> make(Block block, double t) {
			if (block == Decor.FEELERS) {
				feelers(t);
			} else if (block == Decor.STRANGLED_BONES) {
				bones(t);
			} else if (block == Decor.CREEPER) {
				creeper(t);
			} else if (block == Decor.BOUND_PILLAR) {
				pillar(t);
			} else if (block == Decor.CRADLED_SKULL) {
				cradle(t);
			}
			return pieces;
		}

		private void feelers(double t) {
			double[][] strands = {{4, 6, 13}, {8, 9, 16}, {12, 7, 10}, {6, 11.5, 8}, {11, 11, 14}};
			for (int s = 0; s < strands.length; s++) {
				int n = 10;
				double a = s * 1.9, curl = 0.5 + 0.5 * Math.sin(t * 0.55 + s * 2.1), bend = 0;
				Vector3f[] line = new Vector3f[n + 1];
				line[0] = at(strands[s][0], 15, strands[s][1]);
				for (int i = 1; i <= n; i++) {
					double k = i / (double) n, step = strands[s][2] / n;
					bend += k * k * k * curl * 1.1;
					double lean = Math.sin(t * 0.8 + s * 1.3 - k * 3.2) * 0.34 * k + Math.sin(t * 0.33 + s) * 0.2 * k + bend;
					line[i] = at(Math.sin(lean) * Math.cos(a) * step, -Math.cos(lean) * step, (Math.sin(lean) * Math.sin(a) + Math.cos(t * 0.6 + s - k * 2) * 0.18 * k) * step).add(line[i - 1]);
				}
				chain(line, 0.55, 0.15, VINE, 2);
				thorns(line, 0.4, 3);
				for (int i = 2; i < n - 1; i += 2) {
					tuft(line[i], i + s);
				}
			}
		}

		private void bones(double t) {
			double q = squeeze(t);
			bone(8, 1.6 + q * 0.5, 8.5, 9, 80 + q * 7, 1.5, 0.7);
			skull(8.4, 2.4 + q * 0.7, 8, 15, -8 - q * 9, 0.9, q * 6, BONE);
			coil(0.4, 7.5, 1.5, k -> 7.6 - q * 3.1 * Math.sin(Math.PI * Math.min(1, k * 1.15)) - k * 1.4, 0.6 + q * 0.5, 1.15, WOOD, 4);
			coil(0.2, 5, -1.1, k -> 7.8 - q * 2.6 - k * 1.2 + Math.sin(t * 0.9 + k * 5) * 0.25, 3.5 - q * 0.4, 0.7, VINE, 8);
			for (int i = 0; i < 3; i++) {
				double a = i * 2.2 + 0.7, b = a + 0.5 + Math.sin(t * 0.7 + i) * 0.3;
				vine(0.45, 3, VINE, 5, at(8 + Math.cos(a) * 8, 0, 8 + Math.sin(a) * 8), at(8 + Math.cos(a) * 6, 3, 8 + Math.sin(a) * 6),
						at(8 + Math.cos(b) * 6.5, 5 + Math.sin(t * 0.9 + i * 2) * 1.2, 8 + Math.sin(a + 0.5) * 6.5));
			}
		}

		private void creeper(double t) {
			for (int s = 0; s < 5; s++) {
				int n = 10;
				double a = s * 1.256 + 0.3, rear = s == 1 || s == 3 ? smooth(Math.sin(t * 0.42 + s * 2) * 2 - 0.4) : 0;
				Vector3f[] line = new Vector3f[n + 1];
				for (int i = 0; i <= n; i++) {
					double k = i / (double) n, aside = Math.sin(k * 7 - t * 0.9 + s * 2) * 1.3 * k + Math.sin(t * 1.4 + s) * rear * k * k * 3, far = k * (8.5 - rear * 3.5 * k);
					line[i] = at(8 + Math.cos(a) * far - Math.sin(a) * aside, 0.8 + Math.max(0, Math.sin(k * 6 - t * 0.7 + s)) * 1.1 * (1 - k) + rear * smooth((k - 0.45) / 0.55) * 7.5,
							8 + Math.sin(a) * far + Math.cos(a) * aside);
				}
				chain(line, 0.7, 0.2, s % 2 == 1 ? VINE : WOOD, 2);
				thorns(line, 0.5, 4);
				for (int i = 2; i <= n; i += 2) {
					tuft(line[i], i + s);
				}
			}
		}

		private void pillar(double t) {
			double q = squeeze(t + 2);
			coil(0, 16, 1.75, k -> 6.9 - q * 1.5, t * 0.07, 1.1, WOOD, 7);
			coil(2, 14, -1.3, k -> 6.6 - q * 1.2 + Math.sin(t * 1.1 + k * 8) * 0.3, 2 - t * 0.05, 0.6, VINE, 12);
			for (double[] chip : new double[][] {{0.4, 9}, {2.6, 5}, {4.6, 12}}) {
				double out = 5.6 + q * 1.2;
				box(at(8 + Math.cos(chip[0]) * out, chip[1] - q * q * 3 + 0.6, 8 + Math.sin(chip[0]) * out), 1.2, 1.2, 1.2, STONE, 0, 0, 0);
			}
		}

		private void cradle(double t) {
			double q = squeeze(t + 4);
			skull(8, 5 + Math.sin(t * 0.8) * 0.3 - q * 0.6, 8, Math.sin(t * 0.35) * 26, -6 + q * 8, 1, Math.sin(t * 0.5) * 5, OLD_BONE);
			for (int i = 0; i < 4; i++) {
				double a = i * 1.571 + 2.4, wide = 5.8 - q * 1.6, b = a + Math.sin(t * 0.7 + i * 1.7) * 0.2;
				vine(0.8, 4, i % 2 == 1 ? WOOD : VINE, 8, at(8 + Math.cos(a) * 5.5, 0, 8 + Math.sin(a) * 5.5), at(8 + Math.cos(a) * (wide + 1), 4, 8 + Math.sin(a) * (wide + 1)),
						at(8 + Math.cos(b + 0.6) * wide, 8.5, 8 + Math.sin(b + 0.6) * wide), at(8 + Math.cos(b + 1.4) * wide * 0.55, 11.8 - q, 8 + Math.sin(b + 1.4) * wide * 0.55));
			}
		}

		// ---- What they're made of ----

		private void add(Vector3f at, Vector3f size, Quaternionf turn, int look, float texels) {
			pieces.add(new Piece(at, size, turn, look, ++number, texels));
		}

		/** Turned in degrees. */
		private void box(Vector3f at, double x, double y, double z, int look, double yaw, double tilt, double roll) {
			add(at, at(x, y, z), new Quaternionf().rotationYXZ((float) Math.toRadians(yaw), (float) Math.toRadians(tilt), (float) Math.toRadians(roll)), look, 0);
		}

		private void beam(Vector3f a, Vector3f b, double wide, int look, Quaternionf turn, float texels) {
			add(new Vector3f(a).add(b).mul(0.5F), at(wide, a.distance(b), wide), turn, look, texels);
		}

		private void beam(Vector3f a, Vector3f b, double wide, int look, double roll) {
			beam(a, b, wide, look, new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(b).sub(a).normalize()).rotateY((float) roll), 0);
		}

		/** A run of beams that gets thinner. Each carries on from how the one before it was turned, or they'd spin while they move. */
		private void chain(Vector3f[] line, double from, double to, int look, float texels) {
			Vector3f before = null;
			Quaternionf turn = new Quaternionf();
			for (int i = 0; i + 1 < line.length; i++) {
				double wide = 2 * (from + (to - from) * i / Math.max(1, line.length - 2));
				Vector3f way = new Vector3f(line[i + 1]).sub(line[i]);
				float over = (float) Math.min(wide * 0.3, 0.5);
				way.normalize();
				if (before != null) {
					turn = new Quaternionf().rotationTo(before, way).mul(turn);
				} else if (way.y < -0.5F) {
					turn = new Quaternionf().rotationTo(new Vector3f(0, -1, 0), way).mul(new Quaternionf(1, 0, 0, 0));
				} else {
					turn = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), way);
				}
				before = way;
				Vector3f more = new Vector3f(way).mul(over);
				beam(new Vector3f(line[i]).sub(more), new Vector3f(line[i + 1]).add(more), wide, look, new Quaternionf(turn).rotateY(0.35F * (i % 3)), texels);
			}
		}

		private void thorns(Vector3f[] line, double thick, int every) {
			for (int i = 1; i < line.length - 1; i += every) {
				double a = i * 2.3;
				beam(line[i], at(Math.cos(a) * thick * 2.6, thick * 1.2, Math.sin(a) * thick * 2.6).add(line[i]), thick * 0.8, WOOD, 0);
			}
		}

		private void tuft(Vector3f on, int i) {
			box(at(Math.cos(i * 2.1) * 0.9, 0.5, Math.sin(i * 2.1) * 0.9).add(on), 1, 0.7, 1, i % 3 != 0 ? MOSS : VINE, i * 37, 15, 0);
		}

		private void coil(double low, double high, double turns, DoubleUnaryOperator wide, double from, double thick, int look, int leaves) {
			int n = (int) Math.round(Math.abs(turns) * 11);
			Vector3f[] line = new Vector3f[n + 1];
			for (int i = 0; i <= n; i++) {
				double k = i / (double) n, a = from + k * turns * TURN, w = wide.applyAsDouble(k);
				line[i] = at(8 + Math.cos(a) * w, low + (high - low) * k + Math.sin(a * 1.7) * 0.4, 8 + Math.sin(a) * w);
			}
			chain(line, thick * 0.75, thick * 0.35, look, 4);
			thorns(line, thick * 0.5, 4);
			for (int i = 0; i < Math.ceil(leaves * 0.6); i++) {
				int on = 1 + (int) (random() * (n - 1));
				tuft(line[on], on + i);
			}
		}

		/** A smooth line through a few points, with small leaves along it. */
		private void vine(double thick, int leaves, int look, int n, Vector3f... through) {
			Vector3f[] line = new Vector3f[n + 1];
			int last = through.length - 1;
			for (int i = 0; i <= n; i++) {
				float s = i / (float) n * last;
				int k = Math.min((int) s, last - 1);
				float t = s - k;
				Vector3f a = through[Math.max(0, k - 1)], b = through[k], c = through[k + 1], d = through[Math.min(last, k + 2)];
				line[i] = new Vector3f(b).mul(2).add(new Vector3f(c).sub(a).mul(t)).add(new Vector3f(a).mul(2).sub(new Vector3f(b).mul(5)).add(new Vector3f(c).mul(4)).sub(d).mul(t * t))
						.add(new Vector3f(b).mul(3).sub(a).sub(new Vector3f(c).mul(3)).add(d).mul(t * t * t)).mul(0.5F);
			}
			chain(line, thick * 0.8, thick * 0.35, look, 3);
			double out = thick + 0.6, size = 1;
			for (int i = 0; i < Math.ceil(leaves * 0.55); i++) {
				Vector3f on = line[1 + (int) (random() * (n - 1))];
				Vector3f leaf = at(random(-out, out), random(-0.4, 0.8), random(-out, out)).add(on).add(at(random(-0.4, 0.4), random(-0.3, 0.5), random(-0.4, 0.4)));
				double x = size * random(0.9, 1.3), y = size * random(0.6, 0.9), z = size * random(0.9, 1.3);
				box(leaf, x, y, z, random() < 0.7 ? MOSS : VINE, random(0, 90), random(-25, 25), random(-25, 25));
			}
		}

		private void bone(double x, double y, double z, double length, double yaw, double rise, double thick) {
			double a = Math.toRadians(yaw);
			Vector3f half = at(Math.cos(a) * length / 2, rise / 2, -Math.sin(a) * length / 2), from = at(x, y + thick, z).sub(half), way = new Vector3f(half).mul(2);
			Vector3f side = at(-way.z, 0, way.x).normalize(), ahead = new Vector3f(way).normalize();
			beam(along(from, way, 0.08), along(from, way, 0.92), thick * 1.5, BONE, 0);
			for (int end = 0; end < 2; end++) {
				int in = end == 0 ? 1 : -1;
				beam(along(from, way, end + in * 0.08), along(from, way, end + in * 0.2), thick * 2.1, BONE, 0);
				for (int q = -1; q <= 1; q += 2) {
					Vector3f knob = along(from, way, end + in * 0.03).add(new Vector3f(side).mul((float) (q * thick * 0.85))), deep = new Vector3f(ahead).mul((float) (thick * 0.8));
					beam(new Vector3f(knob).sub(deep), new Vector3f(knob).add(deep), thick * 1.55, BONE, q * 0.2);
				}
			}
		}

		private static Vector3f along(Vector3f from, Vector3f way, double k) {
			return new Vector3f(way).mul((float) k).add(from);
		}

		private void skull(double x, double y, double z, double yaw, double tilt, double size, double roll, int look) {
			int first = pieces.size();
			List<double[]> parts = new ArrayList<>(List.of(new double[] {-3, 2.6, -3.6, 3, 6.8, 2}, new double[] {-2.4, 6.8, -3, 2.4, 7.5, 1.2}, new double[] {-2.2, 3, -4.3, 2.2, 6, -3.6}));
			for (int q = -1; q <= 1; q += 2) {
				parts.add(new double[] {q * 2.7 - 0.6, 3, -2.4, q * 2.7 + 0.6, 5.8, 1}); // temple
				parts.add(new double[] {q * 1.6 - 1.5, 5.3, 1.8, q * 1.6 + 1.5, 6.4, 3.2}); // brow
				parts.add(new double[] {q * 2.75 - 0.5, 2.4, 1.2, q * 2.75 + 0.5, 5.4, 2.9}); // side of the eye
				parts.add(new double[] {q * 1.6 - 1.3, 2.3, 1.6, q * 1.6 + 1.3, 3.3, 3}); // cheek
				parts.add(new double[] {q * 1.55 - 0.95, 3.3, 1.9, q * 1.55 + 0.95, 5.3, 2.15, 1}); // eye
				parts.add(new double[] {q * 2.5 - 0.5, 0.2, -1, q * 2.5 + 0.5, 2.6, 0.2}); // jaw
				parts.add(new double[] {q * 2 - 0.5, -0.1, -0.2, q * 2 + 0.5, 1, 2.8});
			}
			parts.add(new double[] {-0.55, 3.3, 1.8, 0.55, 5.4, 2.9});
			parts.add(new double[] {-0.5, 2.5, 2.4, 0.5, 3.4, 2.6, 1});
			parts.add(new double[] {-2, 1.6, 0.4, 2, 2.4, 3.1});
			parts.add(new double[] {-1.9, 0.6, 0, 1.9, 1.7, 2.2, 1});
			for (double tooth : new double[] {-1.7, -0.8, 0.1, 1}) {
				parts.add(new double[] {tooth, 0.9, 2.55, tooth + 0.7, 1.6, 3.1});
				parts.add(new double[] {tooth + 0.1, 0.6, 2.4, tooth + 0.6, 1.1, 2.9});
			}
			parts.add(new double[] {-2.3, -0.3, 2, 2.3, 0.7, 3});
			for (double[] p : parts) {
				box(at((p[0] + p[3]) / 2 * size, ((p[1] + p[4]) / 2 - 2) * size, (p[2] + p[5]) / 2 * size), (p[3] - p[0]) * size, (p[4] - p[1]) * size, (p[5] - p[2]) * size, p.length > 6 ? DARK : look, 0, 0, 0);
			}
			Quaternionf turn = new Quaternionf().rotationYXZ((float) Math.toRadians(yaw), (float) Math.toRadians(tilt), (float) Math.toRadians(roll));
			for (Piece piece : pieces.subList(first, pieces.size())) {
				turn.transform(piece.at).add((float) x, (float) (y + 2 * size), (float) z);
				piece.turn.set(turn);
			}
		}
	}
}
