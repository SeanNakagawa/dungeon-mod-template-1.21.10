package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The bouncing chakram. There's one for each player: out, off walls and enemies like light off a mirror, then home. However odd its trip, it always comes back. */
public final class Disc {
	private static final List<Disc> ALL = new ArrayList<>();
	private static final int AGAIN = 8, LOST = 220; // ticks before the same enemy can be hit again, and before it's simply home

	private final Hero hero;
	private final Gear.Weapon weapon;
	private final Prop prop;
	private final Map<LivingEntity, Integer> hit = new HashMap<>();
	private Vec3 at, speed;
	private double flown;
	private int age, bounces, back = -1;

	private Disc(Hero hero, Gear.Weapon weapon, Item item, Vec3 way) {
		this.hero = hero;
		this.weapon = weapon;
		at = hero.player.getEyePosition().add(0, -0.25, 0);
		speed = way.normalize().scale(config().discSpeed);
		prop = new Prop(hero.world(), item, Net.Prop.FLAT).size(1.25);
	}

	private static Config.Marksman config() {
		return Config.get().marksman;
	}

	static Disc of(Hero hero) {
		return ALL.stream().filter(disc -> disc.hero == hero).findFirst().orElse(null);
	}

	/** Returns false while the last one is still out. */
	static boolean launch(Hero hero, Gear.Weapon weapon, Item item, Vec3 way) {
		if (of(hero) != null) {
			return false;
		}
		ALL.add(new Disc(hero, weapon, item, way));
		return true;
	}

	/** Turns it around wherever it is. */
	void recall() {
		if (back < 0) {
			back = 0;
			hit.clear(); // everyone on the way home gets another one
			hero.soundAt(at, SoundEvents.TRIDENT_RETURN, 0.9F, 1.4F);
		}
	}

	public boolean isComing() {
		return back >= 0;
	}

	public int bounces() {
		return bounces;
	}

	public Vec3 position() {
		return at;
	}

	public static int count() {
		return ALL.size();
	}

	public static void clearAll() {
		ALL.clear();
	}

	public static void tickAll() {
		for (Disc disc : List.copyOf(ALL)) {
			if (disc.hero.player.isRemoved() || disc.hero.player.level() != disc.prop.level() || !disc.step()) {
				disc.prop.remove();
				ALL.remove(disc);
			}
		}
	}

	private boolean step() {
		if (++age > LOST) {
			return false;
		}
		if (back >= 0) {
			Vec3 home = hero.hand(), to = home.subtract(at);
			double pace = Math.min(2.6, 0.9 + back * 0.12);
			if (to.length() <= pace || ++back > 90) {
				hero.shots.caught();
				return false;
			}
			Vec3 next = at.add(to.normalize().scale(pace));
			for (Mob mob : along(at, next)) {
				strike(mob, to);
			}
			trail(at, next, 0xFFB45A);
			at = next;
			prop.move(at, to);
			return true;
		}
		double left = speed.length();
		for (int turn = 0; turn < 5 && left > 0.01 && back < 0; turn++) { // it can bounce more than once in the same tick
			Vec3 end = at.add(speed.normalize().scale(left));
			BlockHitResult wall = hero.world().clip(new ClipContext(at, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
			boolean blocked = wall.getType() != HitResult.Type.MISS;
			Vec3 stop = blocked ? wall.getLocation() : end;
			Mob mob = along(at, stop).stream().findFirst().orElse(null);
			if (mob != null) {
				stop = mob.getBoundingBox().inflate(0.25).clip(at, stop).orElse(at);
			}
			trail(at, stop, 0xBFE6FF);
			double gone = at.distanceTo(stop);
			flown += gone;
			left -= Math.max(0.02, gone);
			at = stop;
			if (mob != null) {
				strike(mob, speed);
				Vec3 off = new Vec3(at.x - mob.getX(), 0, at.z - mob.getZ());
				bounce(off.lengthSqr() < 1.0E-4 ? speed.scale(-1).normalize() : off.normalize());
			} else if (blocked) {
				Crates.hit(hero.player, wall.getBlockPos());
				bounce(new Vec3(wall.getDirection().getStepX(), wall.getDirection().getStepY(), wall.getDirection().getStepZ()));
			}
			if (flown >= config().discRange || bounces > config().discBounces) {
				recall();
			}
		}
		prop.move(at, speed);
		return true;
	}

	/** Out at the same angle it came in. */
	private void bounce(Vec3 normal) {
		double into = speed.dot(normal);
		if (into < 0) {
			speed = speed.subtract(normal.scale(2 * into)).normalize().scale(speed.length() * config().discKeeps);
		}
		at = at.add(normal.scale(0.05));
		bounces++;
		hero.soundAt(at, SoundEvents.TRIDENT_HIT_GROUND, 0.7F, 1.5F + bounces * 0.05F);
		hero.world().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 6, 0.05, 0.05, 0.05, 0.25);
	}

	/** Whoever it reaches, nearest first. */
	private List<Mob> along(Vec3 from, Vec3 to) {
		return hero.world().getEntitiesOfClass(Mob.class, new AABB(from, to).inflate(1.5), mob -> {
			if (!Spell.isTarget(mob) || hit.getOrDefault(mob, -99) > (back >= 0 ? -1 : age - AGAIN)) {
				return false;
			}
			AABB box = mob.getBoundingBox().inflate(back >= 0 ? 0.5 : 0.25);
			Optional<Vec3> in = box.clip(from, to);
			return in.isPresent() || back >= 0 && box.contains(from);
		}).stream().sorted(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(from))).toList();
	}

	private void strike(Mob mob, Vec3 way) {
		hit.put(mob, age);
		Heads.now = new Heads.Path(at, way, 0.3);
		Combat.hit(hero, mob, Hit.projectile(back >= 0 ? config().discReturn : 1, hero.player.distanceTo(mob)).using(weapon).push(way.normalize().scale(0.15)));
		Heads.now = null;
		hero.soundAt(at, SoundEvents.TRIDENT_HIT, 0.7F, 1.5F);
	}

	private void trail(Vec3 from, Vec3 to, int color) {
		int steps = Math.max(1, (int) (from.distanceTo(to) / 0.45));
		for (int i = 0; i < steps; i++) {
			Vec3 spot = from.lerp(to, i / (double) steps);
			hero.world().sendParticles(new DustParticleOptions(color, 0.7F), spot.x, spot.y, spot.z, 1, 0, 0, 0, 0);
		}
	}
}
