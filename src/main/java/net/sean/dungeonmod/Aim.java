package net.sean.dungeonmod;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Who a player is pointing at. Abilities where you pick someone, ultimate combos and pings all use this, on both sides: the
 * player's game draws the highlight with it, and the server uses it again to decide who really gets it.
 */
public final class Aim {
	/** Ally is blue on screen, and enemy is red. */
	public enum Side {
		ALLY(0x5AB4FF), ENEMY(0xFF4A4A);

		public final int color;

		Side(int color) {
			this.color = color;
		}
	}

	/** How long you can take to pick someone. */
	public static final int TICKS = 120;

	private Aim() {
	}

	private static Predicate<Entity> fits(Player from, Side side) {
		return entity -> entity != from && (side == Side.ALLY ? entity instanceof Player other && other.isAlive() && !other.isSpectator() && !Downed.is(other) : Spell.isTarget(entity));
	}

	/** The one closest to the middle of the screen, in range and in sight, or null. A little off still counts. */
	public static LivingEntity find(Player from, Side side, double range) {
		return find(from, range, fits(from, side), 0.13);
	}

	static LivingEntity find(Player from, double range, Predicate<Entity> fits, double loose) {
		Vec3 eye = from.getEyePosition(), look = from.getLookAngle();
		LivingEntity best = null;
		double least = loose;
		List<LivingEntity> near = from.level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye.add(look.scale(range))).inflate(4), fits::test);
		for (LivingEntity one : near) {
			Vec3 to = one.getBoundingBox().getCenter().subtract(eye);
			double far = to.length();
			// How far off the line they are, less their own size, as an angle.
			double off = Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(look)))) - Math.atan((one.getBbWidth() / 2 + one.getBbHeight() / 4) / far);
			if (far <= range && off < least && sees(from, one)) {
				least = off;
				best = one;
			}
		}
		return best;
	}

	/** Nothing solid between their eyes and any part of it. */
	public static boolean sees(Player from, Entity to) {
		Vec3 eye = from.getEyePosition();
		for (Vec3 spot : List.of(to.getBoundingBox().getCenter(), to.getEyePosition(), to.position().add(0, 0.2, 0))) {
			if (from.level().clip(new ClipContext(eye, spot, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from)).getType() == HitResult.Type.MISS) {
				return true;
			}
		}
		return false;
	}
}
