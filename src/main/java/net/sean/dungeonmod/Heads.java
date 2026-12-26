package net.sean.dungeonmod;

import java.util.Optional;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Where an enemy's head is, and whether a shot really went into it. Every weapon asks here, so it works the same for all of them. */
public final class Heads {
	/** The path of whatever is hitting someone right now: a shot in the air, or a bullet. Explosions and swings have none. */
	record Path(Vec3 from, Vec3 way, double size) {
	}

	static Path now;

	private Heads() {
	}

	/** A box around the head. Things that stand up have it at the top, long ones in front, and blobs are all face, so for them it's the top third. */
	public static AABB of(Mob mob) {
		double tall = mob.getBbHeight(), wide = mob.getBbWidth(), eye = mob.getEyeY();
		AABB body = mob.getBoundingBox();
		if (mob instanceof AbstractCubeMob) {
			return new AABB(body.minX, mob.getY() + tall * 0.67, body.minZ, body.maxX, body.maxY + 0.05, body.maxZ);
		}
		if (tall >= wide * 1.25) {
			double half = Math.max(0.22, Math.min(wide * 0.5, tall * 0.19)), low = eye - tall * 0.14;
			return new AABB(mob.getX() - half, low, mob.getZ() - half, mob.getX() + half, Math.max(body.maxY + 0.05, eye + tall * 0.12), mob.getZ() + half);
		}
		double yaw = Math.toRadians(mob.yBodyRot), half = Math.max(0.2, Math.min(wide, tall) * 0.3), out = wide * 0.42; // spiders, wolves, hoglins
		Vec3 middle = new Vec3(mob.getX() - Math.sin(yaw) * out, Math.min(eye, body.maxY - half * 0.5), mob.getZ() + Math.cos(yaw) * out);
		return new AABB(middle.subtract(half, half, half), middle.add(half, half, half));
	}

	/** Whether this path enters the head, and not some other part of the body well before it. */
	public static boolean isStruck(Mob mob, Vec3 from, Vec3 way, double size) {
		Vec3 end = from.add(way.normalize().scale(12)), start = from.subtract(way.normalize().scale(0.6));
		AABB head = of(mob).inflate(size * 0.35);
		Optional<Vec3> in = head.contains(start) ? Optional.of(start) : head.clip(start, end);
		if (in.isEmpty()) {
			return false;
		}
		Optional<Vec3> body = mob.getBoundingBox().clip(start, end);
		return body.isEmpty() || in.get().distanceTo(start) - body.get().distanceTo(start) < 0.3 + mob.getBbWidth() * 0.12;
	}

	static boolean isStruck(Mob mob) {
		return now != null && isStruck(mob, now.from, now.way, now.size);
	}
}
