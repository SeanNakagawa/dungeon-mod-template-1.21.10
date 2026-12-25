package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Anything that flies: arrows, fireballs, boss shots. It's drawn with particles for now, and can carry a model later.
 *
 * Bolt.from(player).speed(1.6).color(0x9B7BFF).onHit((target, distance) -> ...).fire(direction)
 */
public final class Bolt {
	private static final List<Bolt> FLYING = new ArrayList<>();

	private final LivingEntity owner;
	private final ServerLevel level;
	private final Set<LivingEntity> hit = new HashSet<>();
	private Vec3 at, speed;
	private double pace = 1.5, size = 0.3, gravity, homing, flown, range = 40;
	private int pierce;
	private float dot = 1, glow = 1;
	private int color = 0xFFFFFF;
	private ParticleOptions trail;
	private Predicate<LivingEntity> targets;
	private BiConsumer<LivingEntity, Double> onHit = (target, distance) -> {
	};
	private Consumer<Vec3> onEnd = spot -> {
	};

	private Bolt(LivingEntity owner) {
		this.owner = owner;
		level = (ServerLevel) owner.level();
		at = owner.getEyePosition().add(0, -0.2, 0);
		if (owner instanceof Mob) {
			glow = 1.7F; // what you have to dodge should be easy to see
		}
		// Players hit mobs, and mobs hit players.
		targets = owner instanceof Mob ? target -> target instanceof ServerPlayer player && !player.isSpectator() && !player.isCreative() : Spell::isTarget;
	}

	public static Bolt from(LivingEntity owner) {
		return new Bolt(owner);
	}

	public Bolt at(Vec3 start) {
		at = start;
		return this;
	}

	/** Blocks per tick. */
	public Bolt speed(double pace) {
		this.pace = pace;
		return this;
	}

	public Bolt size(double size) {
		this.size = size;
		dot = (float) (0.7 + size);
		return this;
	}

	public Bolt range(double blocks) {
		range = blocks;
		return this;
	}

	/** 0.03 falls like an arrow. */
	public Bolt gravity(double pull) {
		gravity = pull;
		return this;
	}

	/** How hard it turns toward the nearest target, from 0 to 1. */
	public Bolt homing(double turn) {
		homing = turn;
		return this;
	}

	/** How many targets it goes through before it stops. */
	public Bolt pierce(int count) {
		pierce = count;
		return this;
	}

	public Bolt color(int color) {
		this.color = color;
		return this;
	}

	public Bolt trail(ParticleOptions particle) {
		trail = particle;
		return this;
	}

	public Bolt onHit(BiConsumer<LivingEntity, Double> action) {
		onHit = action;
		return this;
	}

	/** When it hits a wall, runs out of range or stops in someone. */
	public Bolt onEnd(Consumer<Vec3> action) {
		onEnd = action;
		return this;
	}

	public void fire(Vec3 direction) {
		speed = direction.normalize().scale(pace);
		FLYING.add(this);
	}

	public static void clearAll() {
		FLYING.clear();
	}

	public static void tickAll() {
		for (Bolt bolt : List.copyOf(FLYING)) {
			if (bolt.owner.isRemoved() || !bolt.step()) {
				FLYING.remove(bolt);
			}
		}
	}

	private boolean step() {
		if (homing > 0) {
			LivingEntity near = level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 24, 12, 24), target -> target.isAlive() && targets.test(target) && !hit.contains(target))
					.stream().min(java.util.Comparator.comparingDouble(target -> target.distanceToSqr(at))).orElse(null);
			if (near != null) {
				Vec3 want = near.getBoundingBox().getCenter().subtract(at).normalize();
				speed = speed.normalize().scale(1 - homing).add(want.scale(homing)).normalize().scale(pace);
			}
		}
		speed = speed.add(0, -gravity, 0);
		Vec3 next = at.add(speed);
		HitResult wall = level.clip(new ClipContext(at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
		boolean blocked = wall.getType() != HitResult.Type.MISS;
		if (blocked) {
			next = wall.getLocation();
		}
		Vec3 from = at, to = next;
		List<LivingEntity> inWay = level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(size + 1),
				target -> target != owner && target.isAlive() && targets.test(target) && !hit.contains(target)
						&& (target.getBoundingBox().inflate(size).contains(from) || target.getBoundingBox().inflate(size).clip(from, to).isPresent()));
		inWay.sort(java.util.Comparator.comparingDouble(target -> target.distanceToSqr(from)));
		for (LivingEntity target : inWay) {
			hit.add(target);
			onHit.accept(target, flown + from.distanceTo(target.position()));
			if (pierce-- <= 0) {
				draw(from, target.getBoundingBox().getCenter());
				onEnd.accept(target.getBoundingBox().getCenter());
				return false;
			}
		}
		draw(from, to);
		at = to;
		flown += from.distanceTo(to);
		if (blocked || flown >= range) {
			onEnd.accept(to);
			return false;
		}
		return true;
	}

	private void draw(Vec3 from, Vec3 to) {
		ParticleOptions dust = new DustParticleOptions(color, Math.min(4, dot * glow));
		int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) / 0.3));
		for (int i = 0; i < steps; i++) {
			Vec3 spot = from.lerp(to, (i + 1.0) / steps);
			level.sendParticles(dust, spot.x, spot.y, spot.z, 1, 0, 0, 0, 0);
		}
		if (trail != null) {
			level.sendParticles(trail, to.x, to.y, to.z, 1, 0.05, 0.05, 0.05, 0.01);
		}
	}
}
