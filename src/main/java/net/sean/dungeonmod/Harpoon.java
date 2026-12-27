package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Heavy Ballista's Anchor Shot: a huge bolt that takes enemies along like a spear does. It knocks aside whoever it only grazes, and
 * blows up when it's full, when it meets something solid, a boss or a miniboss, or when it has flown for long enough.
 */
public final class Harpoon {
	private static final List<Harpoon> ALL = new ArrayList<>();

	private final Hero hero;
	private final Gear.Weapon weapon;
	private final Prop prop;
	private final Vec3 way;
	private final List<Mob> caught = new ArrayList<>();
	private final Set<Mob> bumped = new HashSet<>();
	private Vec3 at;
	private int age;

	private Harpoon(Hero hero, Gear.Weapon weapon, Vec3 way) {
		this.hero = hero;
		this.weapon = weapon;
		this.way = way.normalize();
		at = hero.player.getEyePosition().add(0, -0.2, 0);
		prop = new Prop(hero.world(), ModItems.BALLISTA_BOLT, Net.Prop.POINT).size(2.2);
	}

	private static Config.Marksman config() {
		return Config.get().marksman;
	}

	static void launch(Hero hero, Gear.Weapon weapon, Vec3 way) {
		ALL.add(new Harpoon(hero, weapon, way));
	}

	public static int count() {
		return ALL.size();
	}

	/** How many are on this player's bolt right now. */
	public static int caught(Hero hero) {
		return ALL.stream().filter(one -> one.hero == hero).mapToInt(one -> one.caught.size()).sum();
	}

	public static void clearAll() {
		ALL.clear();
	}

	public static void tickAll() {
		for (Harpoon one : List.copyOf(ALL)) {
			if (one.hero.player.isRemoved() || one.hero.player.level() != one.prop.level()) {
				one.letGo();
				one.end();
			} else if (!one.step()) {
				one.burst();
				one.end();
			}
		}
	}

	private void end() {
		prop.remove();
		ALL.remove(this);
	}

	private boolean step() {
		if (++age > config().anchorFlight) {
			return false;
		}
		caught.removeIf(mob -> !mob.isAlive() || mob.isRemoved() || !Grip.isHeld(mob));
		Vec3 end = at.add(way.scale(config().anchorSpeed));
		HitResult wall = hero.world().clip(new ClipContext(at, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player));
		boolean blocked = wall.getType() != HitResult.Type.MISS;
		Vec3 to = blocked ? wall.getLocation().subtract(way.scale(0.15)) : end;
		List<Mob> near = hero.world().getEntitiesOfClass(Mob.class, new AABB(at, to).inflate(2.4), mob -> Spell.isTarget(mob) && !Grip.isHeld(mob) && !bumped.contains(mob)).stream()
				.sorted(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(at))).toList();
		for (Mob mob : near) {
			boolean straight = mob.getBoundingBox().inflate(0.35).contains(at) || mob.getBoundingBox().inflate(0.35).clip(at, to).isPresent();
			boolean grazed = straight || mob.getBoundingBox().inflate(1.1).clip(at, to).isPresent();
			if (Brain.isSteady(mob)) { // a boss or a miniboss stops it
				if (straight) {
					at = mob.getBoundingBox().inflate(0.35).clip(at, to).orElse(at);
					return false;
				}
				continue;
			}
			if (straight) {
				take(mob);
				if (caught.size() >= config().anchorMost) {
					at = mob.getBoundingBox().getCenter();
					return false;
				}
			} else if (grazed) {
				bumped.add(mob);
				Vec3 off = mob.getBoundingBox().getCenter().subtract(at), aside = off.subtract(way.scale(off.dot(way)));
				Combat.hit(hero, mob, Hit.projectile(config().anchorBump, hero.player.distanceTo(mob)).using(weapon).push(aside.normalize().scale(0.8).add(way.scale(0.3)).add(0, 0.2, 0)));
				hero.soundAt(mob.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.8F, 0.8F);
			}
		}
		at = to;
		prop.move(at, way);
		for (int i = 0; i < caught.size(); i++) {
			Mob mob = caught.get(i);
			Vec3 spot = at.subtract(way.scale(0.5 + 0.55 * (caught.size() - 1 - i))).subtract(0, mob.getBbHeight() * 0.55, 0);
			Grip.hold(mob, spot);
			mob.needsSync = true;
		}
		if (age % 2 == 0) {
			hero.world().sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 2, 0.1, 0.1, 0.1, 0.01);
			hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 3, 0.15, 0.15, 0.15, 0.1);
		}
		return !blocked;
	}

	private void take(Mob mob) {
		Combat.hit(hero, mob, Hit.projectile(config().anchorCatch, hero.player.distanceTo(mob)).using(weapon).push(Vec3.ZERO));
		if (!mob.isAlive()) {
			return;
		}
		Grip.take(mob, hero);
		caught.add(mob);
		hero.soundAt(at, SoundEvents.TRIDENT_HIT, 1, 0.6F + caught.size() * 0.1F);
		hero.soundAt(at, SoundEvents.CHAIN_HIT, 1, 0.8F);
	}

	private void letGo() {
		for (Mob mob : List.copyOf(caught)) {
			Grip.free(mob, mob.position());
		}
		caught.clear();
	}

	private void burst() {
		letGo();
		Config.Marksman c = config();
		Vec3 ground = hero.world().clip(new ClipContext(at.add(0, 0.2, 0), at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player)).getLocation();
		hero.soundAt(at, SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.8F);
		hero.soundAt(at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, 0.8F);
		hero.world().sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
		hero.world().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 40, 0.4, 0.4, 0.4, 0.9);
		Net.crack(hero.world(), ground, c.anchorRadius * 0.7, 26);
		Spell.ripple(hero.world(), ground, c.anchorRadius, 0xBFD8FF);
		for (Mob mob : Spell.around(hero.world(), at, c.anchorRadius)) {
			double near = 1 - 0.4 * Math.min(1, mob.getBoundingBox().getCenter().distanceTo(at) / c.anchorRadius);
			Combat.hit(hero, mob, Hit.projectile(c.anchorStrength * near, 0).using(weapon).push(Spell.away(at, mob).scale(c.anchorPush * near).add(0, 0.35, 0)).with(Status.SLOW, c.anchorSlow));
		}
		Crates.around(hero.player, at, c.anchorRadius);
	}
}
