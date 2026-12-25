package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Where an enemy wants to stand next. Archetypes pick one of these. Null means it's fine where it is. */
public interface Footwork {
	Vec3 next(Foe foe, ServerPlayer target);

	/** Straight at them, but around to protect: if a friend in the back has someone on it, go there instead. */
	Footwork ADVANCE = (foe, target) -> {
		for (Foe friend : foe.squad.foes) {
			if (friend != foe && friend.type.role != Archetype.Role.FRONT && friend.mob.isAlive() && foe.mob.distanceTo(friend.mob) < 9) {
				ServerPlayer threat = foe.brain.players().stream().filter(p -> p.distanceTo(friend.mob) < 3.5).findFirst().orElse(null);
				if (threat != null) {
					return threat.position();
				}
			}
		}
		return foe.mob.distanceTo(target) > foe.type.far ? target.position() : null;
	};

	/** Around to the side or the back first, each one its own way, and only then in. */
	Footwork FLANK = (foe, target) -> {
		Vec3 out = foe.mob.position().subtract(target.position());
		double now = Math.atan2(out.z, out.x), away = Math.hypot(out.x, out.z);
		double behind = Math.toRadians(target.getYRot() - 90) + foe.squad.slot(foe, Archetype.Role.FLANK) * 0.7;
		double left = wrap(behind - now);
		if (away < foe.type.far + 0.6 || Math.abs(left) < 0.9 || away > 14) {
			return away > foe.type.far ? target.position() : null;
		}
		// A step around the circle, wide enough to stay out of reach.
		double turn = now + Math.signum(left) * Math.min(0.9, Math.abs(left)), wide = Math.max(4.5, Math.min(7, away));
		Vec3 spot = target.position().add(Math.cos(turn) * wide, 0, Math.sin(turn) * wide);
		return foe.canStand(spot) ? spot : target.position();
	};

	/** Everyone gets their own side of the target. */
	Footwork SURROUND = (foe, target) -> {
		int many = Math.max(1, foe.squad.count(Archetype.Role.FRONT));
		double turn = foe.squad.slot(foe, Archetype.Role.FRONT) * Math.PI * 2 / many + foe.squad.turn;
		Vec3 out = foe.mob.position().subtract(target.position());
		double now = Math.atan2(out.z, out.x), left = wrap(turn - now), away = Math.hypot(out.x, out.z);
		if (away < 6 && Math.abs(left) > 0.8) { // around the outside first, not through the middle
			double step = now + Math.signum(left) * 0.8;
			Vec3 around = target.position().add(Math.cos(step) * 3, 0, Math.sin(step) * 3);
			if (foe.canStand(around)) {
				return around;
			}
		}
		Vec3 spot = target.position().add(Math.cos(turn) * 1.4, 0, Math.sin(turn) * 1.4);
		return foe.mob.position().distanceTo(spot) < 0.8 ? null : foe.canStand(spot) ? spot : target.position();
	};

	/** Not too close, not too far, with a clear shot and some room between them and others who do the same. */
	Footwork KEEP_AWAY = (foe, target) -> {
		double close = foe.nearestPlayer();
		boolean crowded = close < foe.type.near * 0.75, sees = foe.mob.hasLineOfSight(target);
		boolean fine = !crowded && close <= foe.type.far && sees && foe.squad.nearby(foe, Archetype.Role.BACK, 2.5) == 0;
		if (fine) {
			return null;
		}
		if (crowded && foe.tiredOfRunning()) {
			return null; // cornered, so it stands and fights for a while
		}
		Vec3 spot = best(foe, target, true, null);
		return spot != null ? spot : sees ? null : target.position();
	};

	/** Behind friends, away from players. */
	Footwork HIDE = (foe, target) -> {
		Vec3 friends = foe.squad.middle(foe);
		double close = foe.nearestPlayer();
		if (friends == null) {
			return KEEP_AWAY.next(foe, target);
		}
		Vec3 back = friends.subtract(target.position());
		Vec3 shelter = friends.add(new Vec3(back.x, 0, back.z).normalize().scale(4));
		if (close >= foe.type.near * 0.8 && foe.mob.position().distanceTo(shelter) < 3.5 || close < foe.type.near * 0.6 && foe.tiredOfRunning()) {
			return null;
		}
		Vec3 spot = best(foe, target, false, shelter);
		return spot != null ? spot : foe.canStand(shelter) ? shelter : null;
	};

	/** Tries some spots around it and keeps the best one. */
	private static Vec3 best(Foe foe, ServerPlayer target, boolean needsSight, Vec3 wish) {
		var level = foe.brain.level();
		var random = foe.mob.getRandom();
		List<ServerPlayer> players = foe.brain.players();
		Vec3 here = foe.mob.position(), best = null;
		double most = -99;
		double start = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < 12; i++) {
			double turn = start + i * Math.PI * 2 / 12, step = 3 + random.nextDouble() * 4;
			Vec3 spot = here.add(Math.cos(turn) * step, 0, Math.sin(turn) * step);
			if (!foe.canStand(spot)) {
				continue;
			}
			double close = players.stream().mapToDouble(p -> p.position().distanceTo(spot)).min().orElse(20);
			double score = -Math.max(0, foe.type.near - close) * 1.4 - Math.max(0, close - foe.type.far);
			if (needsSight) {
				Vec3 eye = spot.add(0, foe.mob.getEyeHeight(), 0);
				score += level.clip(new ClipContext(eye, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, foe.mob)).getType() == HitResult.Type.MISS ? 4 : 0;
			}
			if (wish != null) {
				score -= spot.distanceTo(wish) * 0.6;
			}
			score -= foe.squad.crowd(foe, spot, 3) * 1.5;
			// Not past the player it's running from.
			Vec3 past = here.lerp(spot, 0.5);
			score -= players.stream().anyMatch(p -> p.position().distanceTo(past) < 2.2) ? 5 : 0;
			score += random.nextDouble() * 0.6;
			if (score > most) {
				most = score;
				best = spot;
			}
		}
		return best;
	}

	private static double wrap(double angle) {
		while (angle > Math.PI) {
			angle -= Math.PI * 2;
		}
		while (angle < -Math.PI) {
			angle += Math.PI * 2;
		}
		return angle;
	}

	/** Solid ground with room for it, and a straight walk to get there. */
	static boolean clear(Foe foe, Vec3 spot) {
		var level = foe.brain.level();
		Vec3 by = spot.subtract(foe.mob.position());
		if (level.getBlockState(BlockPos.containing(spot.x, spot.y - 0.5, spot.z)).isAir() || !level.noCollision(foe.mob, foe.mob.getBoundingBox().move(by))) {
			return false;
		}
		Vec3 up = new Vec3(0, 0.6, 0);
		return level.clip(new ClipContext(foe.mob.position().add(up), spot.add(up), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, foe.mob)).getType() == HitResult.Type.MISS;
	}
}
