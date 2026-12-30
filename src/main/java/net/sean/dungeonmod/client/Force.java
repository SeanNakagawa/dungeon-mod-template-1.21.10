package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Vanguard.Show;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What the Vanguard's hits throw around: dust and sparks for nearly all of them, and stone out of the ground for the ones that were almost fully charged. */
public final class Force {
	private static final int MOST = 900;
	private static final double WEIGHT = 0.045; // blocks a tick, every tick

	/** A spark or a piece of stone. size is half its width. */
	private static final class Bit {
		private final boolean stone;
		private final float size, spinX, spinY;
		private final int color, life;
		private final double floor;
		private Vec3 before, at, speed;
		private int age;

		private Bit(boolean stone, Vec3 at, Vec3 speed, float size, int color, int life, double floor, Random random) {
			this.stone = stone;
			this.at = before = at;
			this.speed = speed;
			this.size = size;
			this.color = color;
			this.life = life;
			this.floor = floor;
			spinX = (random.nextFloat() - 0.5F) * 0.5F;
			spinY = (random.nextFloat() - 0.5F) * 0.5F;
		}
	}

	private static final List<Bit> BITS = new ArrayList<>();
	private static final Random RANDOM = new Random();

	private Force() {
	}

	static void clear() {
		BITS.clear();
	}

	/** For testing. */
	public static int count() {
		return BITS.size();
	}

	/** For testing. */
	public static int stones() {
		return (int) BITS.stream().filter(bit -> bit.stone).count();
	}

	static void add(Net.Gust gust) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null || gust.points().isEmpty()) {
			return;
		}
		Random random = new Random(gust.seed());
		Vec3 first = gust.points().getFirst(), second = gust.points().size() > 1 ? gust.points().get(1) : first.add(0, 0, 1);
		switch (gust.kind()) {
			case Show.BLAST -> {
				float radius = gust.power();
				ring(level, first, radius, 0, 360, random);
				if (gust.color() == 2) {
					rocks(level, first, radius, 0, 360, random);
				}
			}
			case Show.FAN -> {
				Vec3 way = second.subtract(first);
				float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z)), radius = (float) way.horizontalDistance();
				ring(level, first, radius, yaw - gust.color() / 2F, yaw + gust.color() / 2F, random);
				if (gust.power() >= 2) {
					rocks(level, first, radius, yaw - gust.color() / 2F, yaw + gust.color() / 2F, random);
				}
			}
			case Show.SPARKS -> {
				Vec3 way = first.subtract(second).multiply(1, 0.4, 1).normalize();
				for (int i = 0; i < 12 * gust.power(); i++) {
					spark(first, way.scale(0.16 + random.nextDouble() * 0.25).add(any(random, 0.2)).add(0, 0.12, 0), first.y - 1.2, random);
				}
				for (int i = 0; i < 4; i++) {
					Vec3 go = way.scale(0.06).add(any(random, 0.05));
					level.addParticle(ParticleTypes.POOF, first.x, first.y, first.z, go.x, go.y + 0.02, go.z);
				}
			}
			case Show.DUST -> {
				Vec3 back = second.subtract(first).scale(0.12), side = new Vec3(-back.z, 0, back.x).normalize();
				BlockState ground = ground(level, first);
				for (int i = 0; i < 4; i++) {
					Vec3 at = first.add(side.scale((i % 2 == 0 ? 0.3 : -0.3) + (random.nextDouble() - 0.5) * 0.3)).add(0, 0.08, 0);
					level.addParticle(i < 2 ? ParticleTypes.DUST_PLUME : ParticleTypes.POOF, at.x, at.y, at.z, back.x, 0.04, back.z);
					level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y, at.z, back.x * 2, 0.15, back.z * 2);
					spark(at, back.scale(1.2 + random.nextDouble()).add(any(random, 0.09)).add(0, 0.12, 0), first.y, random);
				}
			}
			case Show.PULL -> {
				float part = gust.power();
				for (int i = 0; i < 6 + 10 * part; i++) {
					double a = random.nextDouble() * Math.PI * 2, far = 1.6 + random.nextDouble() * (1.5 + 2 * part);
					Vec3 at = first.add(Math.cos(a) * far, 0.1 + random.nextDouble() * 0.5, Math.sin(a) * far), in = first.add(0, 0.9, 0).subtract(at).scale(0.09);
					level.addParticle(i % 3 == 0 ? ParticleTypes.DUST_PLUME : ParticleTypes.POOF, at.x, at.y, at.z, in.x, in.y * 0.5, in.z);
					if (i % 2 == 0) {
						spark(at, in.scale(1.5).add(0, 0.12, 0), first.y - 1, random);
					}
				}
				if (part >= 0.8F) { // the ground starts to give
					for (int i = 0; i < 4; i++) {
						double a = random.nextDouble() * Math.PI * 2, far = 1 + random.nextDouble() * 1.8;
						rock(level, first.add(Math.cos(a) * far, 0, Math.sin(a) * far), new Vec3(0, 0.2 + random.nextDouble() * 0.1, 0), 0.07F + random.nextFloat() * 0.07F, random);
					}
				}
			}
			default -> {
			}
		}
	}

	private static Vec3 any(Random random, double most) {
		return new Vec3((random.nextDouble() - 0.5) * 2 * most, (random.nextDouble() - 0.5) * 2 * most, (random.nextDouble() - 0.5) * 2 * most);
	}

	private static Vec3 way(double yaw) {
		return new Vec3(-Math.sin(Math.toRadians(yaw)), 0, Math.cos(Math.toRadians(yaw)));
	}

	/** What they're standing on, for its dust and the color of its stone. */
	private static BlockState ground(ClientLevel level, Vec3 at) {
		for (int i = 0; i < 3; i++) {
			BlockState state = level.getBlockState(BlockPos.containing(at.x, at.y - 0.1 - i * 0.5, at.z));
			if (!state.isAir()) {
				return state;
			}
		}
		return Blocks.DEEPSLATE_TILES.defaultBlockState();
	}

	private static void ring(ClientLevel level, Vec3 center, float radius, float from, float to, Random random) {
		BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, ground(level, center));
		float share = (to - from) / 360;
		int many = Math.round((26 + 12 * radius) * (0.3F + 0.7F * share));
		for (int i = 0; i < many; i++) {
			Vec3 way = way(from + (to - from) * random.nextFloat());
			double fast = radius * (0.05 + random.nextDouble() * 0.05), start = 0.3 + random.nextDouble() * radius * 0.35;
			Vec3 at = center.add(way.scale(start)).add(0, 0.1, 0);
			level.addParticle(i % 3 == 0 ? ParticleTypes.DUST_PLUME : i % 3 == 1 ? ParticleTypes.POOF : ParticleTypes.CLOUD, at.x, at.y, at.z, way.x * fast, 0.03 + random.nextDouble() * 0.05, way.z * fast);
			level.addParticle(dirt, at.x, at.y, at.z, way.x * fast * 3, 0.2 + random.nextDouble() * 0.2, way.z * fast * 3);
			spark(at, way.scale(radius * (0.04 + random.nextDouble() * 0.07)).add(0, 0.12 + random.nextDouble() * 0.24, 0), center.y, random);
		}
	}

	/** Chunks that come up all over the shape, later and smaller toward its edge. */
	private static void rocks(ClientLevel level, Vec3 center, float radius, float from, float to, Random random) {
		int many = Math.round((14 + 6 * radius) * (0.35F + 0.65F * (to - from) / 360));
		for (int i = 0; i < many; i++) {
			Vec3 way = way(from + (to - from) * random.nextFloat());
			double far = 0.8 + random.nextDouble() * (radius - 1);
			rock(level, center.add(way.scale(far)), way.scale(0.03 + random.nextDouble() * 0.07).add(0, 0.28 + random.nextDouble() * 0.24, 0), 0.1F + random.nextFloat() * 0.17F, random);
		}
	}

	private static void rock(ClientLevel level, Vec3 at, Vec3 speed, float size, Random random) {
		BlockState state = ground(level, at);
		int color = state.getMapColor(level, BlockPos.containing(at.x, at.y - 0.1, at.z)).col;
		float light = 0.75F + random.nextFloat() * 0.35F;
		put(new Bit(true, at.add(0, -size, 0), speed, size, shade(color == 0 ? 0x565560 : color, light), 34 + random.nextInt(14), at.y, random));
	}

	private static void spark(Vec3 at, Vec3 speed, double floor, Random random) {
		put(new Bit(false, at, speed, 0.018F + random.nextFloat() * 0.018F, random.nextInt(3) == 0 ? 0xFFD98A : random.nextBoolean() ? 0xFF9A3A : 0xFF6A14, 9 + random.nextInt(11), floor, random));
	}

	/** A few sparks that fly off in every direction. */
	static void burst(Vec3 at, int many) {
		for (int i = 0; i < many; i++) {
			spark(at, any(RANDOM, 0.16).add(0, 0.08, 0), at.y - 2.5, RANDOM);
		}
	}

	/** Pieces of the floor that come off something. */
	static void rubble(Vec3 at, int many) {
		ClientLevel level = Minecraft.getInstance().level;
		BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, ground(level, at.add(0, -1, 0)));
		for (int i = 0; i < many; i++) {
			Vec3 from = at.add(any(RANDOM, 0.4));
			int color = ground(level, at.add(0, -1, 0)).getMapColor(level, BlockPos.containing(at)).col;
			put(new Bit(true, from, any(RANDOM, 0.09).add(0, 0.06, 0), 0.09F + RANDOM.nextFloat() * 0.13F, shade(color == 0 ? 0x565560 : color, 0.75F + RANDOM.nextFloat() * 0.35F), 26 + RANDOM.nextInt(14), Math.floor(at.y - 0.4), RANDOM));
			for (int k = 0; k < 3; k++) {
				level.addParticle(dirt, from.x, from.y, from.z, 0, 0, 0);
			}
			level.addParticle(ParticleTypes.POOF, from.x, from.y, from.z, 0, 0.01, 0);
		}
	}

	/** One that floats up from a charged hand. */
	static void ember(Vec3 at) {
		put(new Bit(false, at.add(any(RANDOM, 0.14)), new Vec3(0, 0.075 + RANDOM.nextDouble() * 0.03, 0).add(any(RANDOM, 0.012)), 0.014F + RANDOM.nextFloat() * 0.012F, RANDOM.nextBoolean() ? 0xFF8A2A : 0xFFB45A, 8 + RANDOM.nextInt(6), -1000, RANDOM));
	}

	private static void put(Bit bit) {
		if (BITS.size() >= MOST) {
			BITS.removeFirst();
		}
		BITS.add(bit);
	}

	private static int shade(int rgb, float by) {
		int r = Math.min(255, (int) ((rgb >> 16 & 255) * by)), g = Math.min(255, (int) ((rgb >> 8 & 255) * by)), b = Math.min(255, (int) ((rgb & 255) * by));
		return r << 16 | g << 8 | b;
	}

	static void tick(Minecraft client) {
		for (Bit bit : BITS) {
			bit.age++;
			bit.before = bit.at;
			bit.at = bit.at.add(bit.speed);
			bit.speed = bit.floor < -900 ? bit.speed.scale(0.94) : bit.speed.scale(0.97).add(0, -WEIGHT, 0);
			if (bit.at.y < bit.floor && bit.speed.y < 0) {
				bit.at = new Vec3(bit.at.x, bit.floor, bit.at.z);
				bit.speed = new Vec3(bit.speed.x * 0.5, Math.abs(bit.speed.y) < 0.12 ? 0 : -bit.speed.y * 0.3, bit.speed.z * 0.5);
			}
		}
		BITS.removeIf(bit -> bit.age >= bit.life);
	}

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			if (BITS.isEmpty()) {
				return;
			}
			float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
			Vec3 camera = context.levelState().cameraRenderState.pos;
			List<Bit> bits = List.copyOf(BITS);
			PoseStack poses = context.poseStack();
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> {
				for (Bit bit : bits) {
					Vec3 at = bit.before.lerp(bit.at, partial).subtract(camera);
					if (at.lengthSqr() > 0.2) {
						float left = 1 - (bit.age + partial) / bit.life;
						if (bit.stone) {
							stone(pose, buffer, bit, at, partial, Math.min(1, left * 4));
						} else {
							streak(pose, buffer, bit, at, left);
						}
					}
				}
			});
		});
	}

	/** A short bright line the way it flies. */
	private static void streak(PoseStack.Pose pose, VertexConsumer buffer, Bit bit, Vec3 at, float left) {
		Vec3 along = bit.speed.lengthSqr() < 0.0004 ? new Vec3(0, bit.size * 1.5, 0) : bit.speed.scale(0.55), out = along.cross(at);
		out = out.lengthSqr() < 1e-8 ? new Vec3(bit.size, 0, 0) : out.normalize().scale(bit.size * (0.4 + 0.6 * left));
		int color = (int) (255 * Math.min(1, left * 2.2F)) << 24 | bit.color;
		Vec3 end = at.subtract(along);
		corner(pose, buffer, at.add(out), color);
		corner(pose, buffer, at.subtract(out), color);
		corner(pose, buffer, end.subtract(out.scale(0.4)), color);
		corner(pose, buffer, end.add(out.scale(0.4)), color);
	}

	private static void corner(PoseStack.Pose pose, VertexConsumer buffer, Vec3 at, int color) {
		buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color);
	}

	private static final int[][] SIDES = {{0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}};

	private static void stone(PoseStack.Pose pose, VertexConsumer buffer, Bit bit, Vec3 at, float partial, float size) {
		float turned = bit.at.y <= bit.floor + 0.001 ? 0 : 1, s = bit.size * size;
		Matrix4f place = new Matrix4f().translate((float) at.x, (float) at.y, (float) at.z).rotateX((bit.age + partial * turned) * bit.spinX).rotateY((bit.age + partial * turned) * bit.spinY);
		Vector3f[] c = new Vector3f[8];
		for (int i = 0; i < 8; i++) {
			c[i] = place.transformPosition(new Vector3f((i & 1) == 0 ? -s : s, (i & 2) == 0 ? -s : s, (i & 4) == 0 ? -s * 0.8F : s * 0.8F));
		}
		for (int[] side : SIDES) {
			Vector3f out = new Vector3f(c[side[1]]).sub(c[side[0]]).cross(new Vector3f(c[side[2]]).sub(c[side[0]]));
			if (out.dot(c[side[0]]) >= 0 || out.lengthSquared() < 1e-12) { // the camera is at 0, 0, 0
				continue;
			}
			out.normalize();
			int color = 0xFF000000 | shade(bit.color, 0.72F + 0.28F * out.y + 0.08F * out.x);
			for (int corner : side) {
				buffer.addVertex(pose, c[corner].x, c[corner].y, c[corner].z).setColor(color);
			}
		}
	}

	/** A clock for things that move by themselves. */
	static double seconds() {
		return Util.getMillis() / 1000.0;
	}
}
