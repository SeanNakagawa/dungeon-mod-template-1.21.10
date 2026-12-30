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
import net.minecraft.world.item.Item;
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

	/** What one of them does to whoever it hits is happening right now. */
	static boolean landing;

	private LivingEntity owner, chasing;
	private Item look;
	private int spin;
	private double lookSize = 1;
	private Prop prop;
	private boolean quiet, swallowed;
	private final ServerLevel level;
	private final Set<LivingEntity> hit = new HashSet<>();
	private Vec3 at, speed;
	private double pace = 1.5, size = 0.3, gravity, homing, flown, range = 40;
	private int pierce, bounces, fuse = -1, age;
	private double keeps = 1;
	private boolean touched;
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
		targets = owner instanceof Mob ? target -> target instanceof ServerPlayer player && !player.isSpectator() && !player.isCreative() && !Downed.is(player) : Spell::isTarget;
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

	/** How hard it turns toward a target, from 0 to 1. It picks the one it's best lined up with and stays on it. */
	public Bolt homing(double turn) {
		homing = turn;
		return this;
	}

	/** How many targets it goes through before it stops. */
	public Bolt pierce(int count) {
		pierce = count;
		return this;
	}

	/** Comes off walls and floors at the angle it went in, this many times, keeping this much of its speed. */
	public Bolt bounce(int count, double keeps) {
		bounces = count;
		this.keeps = keeps;
		return this;
	}

	/** Goes off by itself this many ticks after it first touches something. */
	public Bolt fuse(int ticks) {
		fuse = ticks;
		return this;
	}

	/** Goes right past anyone this says no to. */
	public Bolt only(Predicate<LivingEntity> who) {
		Predicate<LivingEntity> before = targets;
		targets = target -> before.test(target) && who.test(target);
		return this;
	}

	public Bolt color(int color) {
		this.color = color;
		return this;
	}

	/** Flies as this item instead of a streak. spin is one of the ones in Net.Prop. */
	public Bolt look(Item item, int spin, double size) {
		look = item;
		this.spin = spin;
		lookSize = size;
		return this;
	}

	/** Leaves only a thin streak behind. */
	public Bolt quiet() {
		quiet = true;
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

	// ---- For anything that wants to know about shots in the air ----

	public static List<Bolt> flying() {
		return FLYING;
	}

	public Vec3 position() {
		return at;
	}

	public Vec3 velocity() {
		return speed;
	}

	public LivingEntity owner() {
		return owner;
	}

	/** Gone, without going off. */
	public void swallow() {
		swallowed = true;
	}

	/** Sends it back the other way, as someone else's shot. */
	public void turn(LivingEntity by, Vec3 direction, BiConsumer<LivingEntity, Double> onHit) {
		owner = by;
		speed = direction.normalize().scale(pace);
		homing = 0;
		chasing = null;
		gravity = 0;
		flown = 0;
		hit.clear();
		this.onHit = onHit;
		onEnd = spot -> {
		};
		targets = by instanceof Mob ? target -> target instanceof ServerPlayer player && !player.isSpectator() && !player.isCreative() && !Downed.is(player) : Spell::isTarget;
	}

	public static void clearAll() {
		FLYING.clear();
	}

	public static void tickAll() {
		for (Bolt bolt : List.copyOf(FLYING)) {
			if (bolt.owner.isRemoved() || !bolt.step()) {
				FLYING.remove(bolt);
				if (bolt.prop != null) {
					bolt.prop.remove();
				}
			}
		}
	}

	private boolean step() {
		if (swallowed) {
			return false;
		}
		if (++age > 400 || touched && fuse >= 0 && fuse-- == 0) { // nothing stays in the air forever
			onEnd.accept(at);
			return false;
		}
		if (homing > 0) {
			if (chasing == null || !chasing.isAlive() || hit.contains(chasing) || !targets.test(chasing)) {
				Vec3 way = speed.normalize();
				chasing = level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 36, 16, 36), target -> target.isAlive() && targets.test(target) && !hit.contains(target)
						&& level.clip(new ClipContext(at, target.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS)
						.stream().filter(target -> target.getBoundingBox().getCenter().subtract(at).normalize().dot(way) > (flown < 3 ? 0.3 : -1))
						.min(java.util.Comparator.comparingDouble(target -> {
							Vec3 to = target.getBoundingBox().getCenter().subtract(at);
							return to.length() * (2 - to.normalize().dot(way));
						})).orElse(null);
			}
			if (chasing != null) {
				Vec3 want = chasing.getBoundingBox().getCenter().subtract(at).normalize();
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
		Vec3 shield = Walls.stops(this, at, next);
		if (shield != null) {
			draw(at, shield);
			onEnd.accept(shield.subtract(speed.normalize().scale(0.3)));
			return false;
		}
		Vec3 from = at, to = next;
		List<LivingEntity> inWay = level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(size + 1),
				target -> target != owner && target.isAlive() && targets.test(target) && !hit.contains(target)
						&& (target.getBoundingBox().inflate(size).contains(from) || target.getBoundingBox().inflate(size).clip(from, to).isPresent()));
		inWay.sort(java.util.Comparator.comparingDouble(target -> target.distanceToSqr(from)));
		for (LivingEntity target : inWay) {
			hit.add(target);
			if (target instanceof Mob mob && owner instanceof ServerPlayer && Foe.reflects(mob, this)) {
				draw(from, at = target.getBoundingBox().getCenter());
				return true; // it's theirs now
			}
			if (target instanceof ServerPlayer player && owner instanceof Mob && Hero.of(player).arms.hooks.deflects(this, owner, from)) {
				at = from;
				return !swallowed;
			}
			if (target instanceof ServerPlayer player && owner instanceof Mob && Hero.of(player).vanguard.guards.severs(this, owner, from)) {
				at = from;
				return true;
			}
			Heads.now = new Heads.Path(from, speed, size);
			landing = true;
			onHit.accept(target, flown + from.distanceTo(target.position()));
			landing = false;
			Heads.now = null;
			if (pierce-- <= 0) {
				draw(from, target.getBoundingBox().getCenter());
				onEnd.accept(target.getBoundingBox().getCenter());
				return false;
			}
		}
		draw(from, to);
		at = to;
		flown += from.distanceTo(to);
		if (blocked && owner instanceof ServerPlayer player && wall instanceof net.minecraft.world.phys.BlockHitResult block) {
			Crates.hit(player, block.getBlockPos());
		}
		if (blocked && bounces > 0 && wall instanceof net.minecraft.world.phys.BlockHitResult block) {
			bounces--;
			touched = true;
			Vec3 normal = new Vec3(block.getDirection().getStepX(), block.getDirection().getStepY(), block.getDirection().getStepZ());
			double into = speed.dot(normal);
			speed = speed.subtract(normal.scale(into * (1 + keeps))).multiply(normal.y != 0 ? 0.82 : 1, 1, normal.y != 0 ? 0.82 : 1);
			at = at.add(normal.scale(0.06));
			if (Math.abs(into) > 0.12) {
				level.playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.TRIDENT_HIT_GROUND, net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 0.8F);
			}
			return true;
		}
		if (blocked || flown >= range) {
			onEnd.accept(to);
			return false;
		}
		return true;
	}

	private void draw(Vec3 from, Vec3 to) {
		ParticleOptions dust = new DustParticleOptions(color, Math.min(4, dot * glow));
		if (look != null) {
			if (prop == null) {
				prop = new Prop(level, look, spin).size(lookSize);
			}
			prop.move(to, speed);
		}
		int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) / (quiet ? 1.2 : 0.3)));
		for (int i = 0; i < steps; i++) {
			Vec3 spot = from.lerp(to, (i + 1.0) / steps);
			level.sendParticles(dust, spot.x, spot.y, spot.z, 1, 0, 0, 0, 0);
		}
		if (trail != null) {
			level.sendParticles(trail, to.x, to.y, to.z, 1, 0.05, 0.05, 0.05, 0.01);
		}
	}
}
