package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The two walls a Vanguard can put up. Guardian's Wall is only force: it takes shots and swings from its far side until its health is
 * gone. Seismic Rupture's is solid: real, invisible blocks, with pieces of the floor drawn over them. client/Barriers draws both.
 */
public final class Walls {
	private static final List<Force> FORCE = new ArrayList<>();
	private static final List<Stone> STONE = new ArrayList<>();
	private static int next = 1, now;

	private Walls() {
	}

	private static Config.Vanguard config() {
		return Config.get().vanguard;
	}

	/** Where this straight wall is crossed, from 0 to 1 on the way there, or -1. Only from the far side unless it's both. */
	private static double crossing(Vec3 middle, Vec3 out, double half, Vec3 from, Vec3 to, boolean both) {
		double a = from.subtract(middle).multiply(1, 0, 1).dot(out), b = to.subtract(middle).multiply(1, 0, 1).dot(out);
		if (a * b >= 0 || !both && a < 0) {
			return -1;
		}
		double t = a / (a - b);
		Vec3 at = from.lerp(to, t).subtract(middle);
		return Math.abs(at.x * -out.z + at.z * out.x) <= half ? t : -1;
	}

	// ---- Guardian's Wall ----

	static final class Force {
		private final int id = next++;
		private final Hero from;
		private final ServerLevel level;
		final Vec3 middle, out;
		private final float full;
		float left;
		private int until;
		private final Map<LivingEntity, Integer> took = new HashMap<>();

		private Force(Hero from, Vec3 middle, Vec3 out, float health, int ticks) {
			this.from = from;
			this.middle = middle;
			this.out = out;
			level = from.world();
			full = left = health;
			until = now + ticks;
		}

		private void show() {
			Net.near(level, new Net.Gust(id, Vanguard.Show.WALL, id * 71, Math.max(0, until - now), left / full, 0, List.of(middle, middle.add(out))), middle.x, middle.z, 96);
		}

		private void ripple(Vec3 at, boolean theirs) {
			Net.near(level, new Net.Gust(id, Vanguard.Show.RIPPLE, 0, 12, 1, theirs ? 1 : 0, List.of(at)), middle.x, middle.z, 64);
		}

		/** One attack only counts once, however many people are behind the wall. In shown health. */
		private void hurt(LivingEntity by, float damage, Vec3 at) {
			if (took.getOrDefault(by, -9) == now) {
				return;
			}
			took.put(by, now);
			left = Math.max(0, left - damage);
			ripple(at, true);
			from.soundAt(at, Sounds.BRACE, 0.8F, 1.3F - 0.4F * left / full);
			show();
			if (left <= 0) {
				end(true);
			}
		}

		private void end(boolean broken) {
			if (!FORCE.remove(this)) {
				return;
			}
			until = now;
			if (broken) {
				from.soundAt(middle, net.minecraft.sounds.SoundEvents.SHIELD_BREAK.value(), 1, 0.7F);
				from.soundAt(middle, Sounds.RELEASE, 0.6F, 1.3F);
			}
			show();
			from.vanguard.guards.wallGone();
		}

		int left() {
			return until - now;
		}
	}

	static Force force(Hero from, Vec3 middle, Vec3 out) {
		Force wall = new Force(from, middle, out, from.player.getMaxHealth() * Formulas.SHOWN * config().wallHealth, config().wallTicks);
		FORCE.add(wall);
		wall.show();
		return wall;
	}

	/** For testing: what's left of someone's wall, from 0 to 1. */
	public static float left(Hero hero) {
		return FORCE.stream().filter(wall -> wall.from == hero).map(wall -> wall.left / wall.full).findFirst().orElse(0F);
	}

	// ---- Seismic Rupture's ----

	private static final class Stone {
		private final int id = next++;
		private final Hero from;
		private final ServerLevel level;
		private final List<BlockPos> blocks = new ArrayList<>();
		private final List<Vec3> pieces;
		private final int until;
		private final double top;
		private int hits;
		private final Map<LivingEntity, Integer> took = new HashMap<>();

		private Stone(Hero from, List<Vec3> pieces) {
			this.from = from;
			this.pieces = pieces;
			level = from.world();
			until = now + config().stoneTicks;
			top = pieces.stream().mapToDouble(piece -> piece.y).max().orElse(0);
		}

		private void show(int ticks) {
			Net.near(level, new Net.Gust(id, Vanguard.Show.STONES, id * 71, ticks, hits, 0, pieces), pieces.getFirst().x, pieces.getFirst().z, 96);
		}

		private void clear(double above) {
			blocks.removeIf(pos -> {
				if (pos.getY() < above) {
					return false;
				}
				if (level.getBlockState(pos).is(Blocks.BARRIER)) {
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				}
				return true;
			});
		}

		private boolean touches(AABB box) {
			return blocks.stream().anyMatch(pos -> new AABB(pos).intersects(box));
		}

		/** Three hits, or one from something big. */
		private void hurt(Mob by, float damage) {
			boolean big = by != null && Assassin.isHeavy(by) && !(by instanceof Dummy) && (!Dungeon.isMini(by) || damage >= config().stoneHeavy);
			if (!big && now - took.getOrDefault(by, -99) < 10) {
				return;
			}
			took.put(by, now);
			hits += big ? config().stoneHits : 1;
			from.soundAt(pieces.getFirst(), Sounds.STONE, 0.5F, 1.4F);
			if (hits >= config().stoneHits) {
				end();
			} else {
				show(until - now);
			}
		}

		private void end() {
			if (STONE.remove(this)) {
				clear(-999);
				show(0);
				from.soundAt(pieces.get(pieces.size() / 2), Sounds.STONE, 0.9F, 0.9F);
			}
		}
	}

	/** Raises one here, curved a little toward them. Returns how many pieces found a place. */
	static int stone(Hero from, Vec3 middle, Vec3 out) {
		Vec3 side = new Vec3(-out.z, 0, out.x);
		int wide = config().stoneWide, high = config().stoneHigh;
		double half = wide / 2.0;
		List<Vec3> pieces = new ArrayList<>();
		Map<Integer, List<BlockPos>> under = new LinkedHashMap<>();
		for (double along = -half + 0.125; along < half; along += 0.25) {
			Vec3 at = curve(middle, out, side, along, half);
			under.computeIfAbsent((int) Math.floor(along + half), key -> new ArrayList<>());
			List<BlockPos> column = under.get((int) Math.floor(along + half));
			BlockPos floor = floor(from, at);
			if (floor != null && !column.contains(floor)) {
				column.add(floor);
			}
		}
		List<BlockPos> all = new ArrayList<>();
		under.forEach((which, columns) -> {
			Vec3 at = curve(middle, out, side, which + 0.5 - half, half);
			BlockPos floor = floor(from, at);
			if (floor != null) {
				pieces.add(new Vec3(at.x, floor.getY(), at.z));
				for (BlockPos column : columns) {
					for (int h = 0; h < high; h++) {
						BlockPos pos = column.above(h);
						if (from.world().getBlockState(pos).isAir() && !all.contains(pos)) { // never in the place of something else
							all.add(pos);
						}
					}
				}
			}
		});
		if (pieces.isEmpty()) {
			return 0;
		}
		Stone wall = new Stone(from, pieces);
		wall.blocks.addAll(all);
		all.forEach(pos -> wall.level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
		STONE.add(wall);
		wall.show(config().stoneTicks);
		// Nobody gets stuck in it: they go to the side they were closer to.
		for (LivingEntity one : wall.level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(half + 2, 5, half + 2), one -> !(one instanceof Mob mob && Assassin.isHeavy(mob)) && !one.isSpectator())) {
			if (!wall.touches(one.getBoundingBox().deflate(0.01))) {
				continue;
			}
			double near = one.position().subtract(middle).multiply(1, 0, 1).dot(out) < 0 ? -1 : 1;
			search:
			for (double far = 0.25; far <= 4; far += 0.25) {
				for (double way : new double[] {near, -near}) {
					Vec3 by = out.scale(way * far);
					if (wall.level.noCollision(one, one.getBoundingBox().deflate(0.01).move(by))) {
						one.teleportTo(one.getX() + by.x, one.getY(), one.getZ() + by.z);
						break search;
					}
				}
			}
		}
		return pieces.size();
	}

	private static Vec3 curve(Vec3 middle, Vec3 out, Vec3 side, double along, double half) {
		return middle.add(side.scale(along)).subtract(out.scale(config().stoneCurve * along * along / (half * half)));
	}

	/** The free block right above the floor there, if it's no more than a step up or down, in this room and away from doorways. */
	private static BlockPos floor(Hero from, Vec3 at) {
		BlockPos start = BlockPos.containing(at.x, from.player.getY() + 0.1, at.z);
		if (!Dungeon.sameRoom(from.player.position(), at) || Dungeon.nearDoorway(at, config().stoneDoor)) {
			return null;
		}
		for (int up : new int[] {0, 1, -1}) {
			BlockPos pos = start.above(up);
			if (from.world().getBlockState(pos).isAir() && from.world().getBlockState(pos.below()).isCollisionShapeFullBlock(from.world(), pos.below())
					&& !from.world().getBlockState(pos.below()).is(Blocks.BARRIER)) {
				return pos;
			}
		}
		return null;
	}

	/** For testing: how many solid blocks are standing. */
	public static int blocks() {
		return STONE.stream().mapToInt(wall -> wall.blocks.size()).sum();
	}

	// ---- What enemies do to them ----

	/** An attack that started at from is about to reach this player. True when a wall takes it instead. */
	static boolean stops(Mob mob, Vec3 from, ServerPlayer player, float damage) {
		for (Force wall : List.copyOf(FORCE)) {
			double height = player.getY() - wall.middle.y;
			double at = wall.level != player.level() || height < -1.5 || height > config().wallHigh ? -1 : crossing(wall.middle, wall.out, config().wallWide / 2, from, player.position(), false);
			if (at >= 0) {
				wall.hurt(mob, damage, new Vec3(from.x + (player.getX() - from.x) * at, player.getY() + 1.2, from.z + (player.getZ() - from.z) * at));
				return true;
			}
		}
		for (Stone wall : List.copyOf(STONE)) {
			if (wall.level != player.level() || player.getY() > wall.top + config().stoneHigh - 0.5) {
				continue;
			}
			Vec3 to = player.position().add(0, 1, 0), start = new Vec3(from.x, to.y, from.z);
			if (wall.blocks.stream().anyMatch(pos -> new AABB(pos).clip(start, to).isPresent())) {
				wall.hurt(mob, damage);
				return true;
			}
		}
		return false;
	}

	/** An attack that covers this much ground: solid walls in it take a hit too. */
	static void swung(Mob mob, Area area, float damage) {
		for (Stone wall : List.copyOf(STONE)) {
			if (wall.level == mob.level() && wall.blocks.stream().anyMatch(pos -> area.contains(pos.getX() + 0.5, pos.getZ() + 0.5, 0.3))) {
				wall.hurt(mob, damage);
			}
		}
	}

	/** A shot on its way from one place to another. Returns where a wall stops it, or null. */
	static Vec3 stops(Bolt bolt, Vec3 from, Vec3 to) {
		for (Force wall : List.copyOf(FORCE)) {
			boolean theirs = bolt.owner() instanceof Mob;
			double at = wall.level != bolt.owner().level() ? -1 : crossing(wall.middle, wall.out, config().wallWide / 2, from, to, !theirs);
			if (at < 0) {
				continue;
			}
			Vec3 spot = from.lerp(to, at);
			if (spot.y < wall.middle.y - 1 || spot.y > wall.middle.y + config().wallHigh) {
				continue;
			}
			if (!theirs) { // friends shoot right through
				wall.ripple(spot, false);
				continue;
			}
			wall.hurt(bolt.owner(), Bulwark.worth((Mob) bolt.owner()), spot);
			return spot;
		}
		return null;
	}

	// ---- Every tick ----

	static void tickAll() {
		now++;
		for (Force wall : List.copyOf(FORCE)) {
			if (now >= wall.until || wall.from.player.isRemoved()) {
				wall.end(false);
				continue;
			}
			if (now % 20 == 0) {
				wall.show(); // for whoever only just came close
			}
			if (now % 4 == 0) {
				for (Mob mob : Spell.around(wall.level, wall.middle, config().wallWide)) {
					Vec3 to = mob.position().subtract(wall.middle);
					if (Math.abs(to.dot(wall.out)) < 0.5 + mob.getBbWidth() / 2 && Math.abs(to.x * -wall.out.z + to.z * wall.out.x) < config().wallWide / 2 + mob.getBbWidth() / 2 && !Assassin.isHeavy(mob)) {
						if (!Status.has(mob, Status.SLOW)) {
							wall.ripple(mob.getBoundingBox().getCenter(), true);
						}
						Status.put(mob, Status.SLOW, config().wallSlow, 1, 0, wall.from);
					}
				}
			}
		}
		for (Stone wall : List.copyOf(STONE)) {
			int left = wall.until - now;
			if (left <= 0) {
				wall.end();
				continue;
			}
			if (left <= 20 && left % 7 == 6) { // from the top down
				wall.clear(wall.top + config().stoneHigh * (left - 6) / 21.0 - 0.01);
			}
			if (now % 4 == 0 && wall.level.getEntitiesOfClass(Mob.class, new AABB(wall.pieces.getFirst(), wall.pieces.getLast()).inflate(4), mob -> Assassin.isHeavy(mob) && !Dungeon.isMini(mob) && !(mob instanceof Dummy) && mob.isAlive())
					.stream().anyMatch(boss -> wall.touches(boss.getBoundingBox().inflate(0.6, 0, 0.6)))) {
				wall.end(); // a boss just walks through
			}
		}
	}

	/** Only what this one put up. */
	static void clear(Hero hero) {
		List.copyOf(FORCE).stream().filter(wall -> wall.from == hero).forEach(wall -> wall.end(false));
		List.copyOf(STONE).stream().filter(wall -> wall.from == hero).forEach(Stone::end);
	}

	static void clearAll() {
		List.copyOf(FORCE).forEach(wall -> wall.end(false));
		List.copyOf(STONE).forEach(Stone::end);
	}
}
