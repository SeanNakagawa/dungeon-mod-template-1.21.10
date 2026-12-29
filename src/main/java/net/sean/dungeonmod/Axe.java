package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Hook and Haul, the axe's right click: step in, catch someone with the head of the axe and heave them to your feet, off balance.
 * Each axe takes one. Bosses and minibosses are too heavy, so there it's you who moves. Either way the next left click is the slam.
 */
final class Axe {
	private record Caught(Mob mob, Vec3 from, double aside) {
	}

	private final Hero hero;
	private final List<Caught> caught = new ArrayList<>();
	private int now, reachFrom = -1, pullFrom = -1, slamUntil;
	private Vec3 start = Vec3.ZERO;

	Axe(Hero hero) {
		this.hero = hero;
	}

	private static Config.Weapons config() {
		return Config.get().weapons;
	}

	void press() {
		if (reachFrom >= 0 || pullFrom >= 0 || !hero.isReady(Abilities.HAUL)) {
			return;
		}
		reachFrom = now;
		start = hero.player.position();
		slamUntil = 0;
		hero.cool(Abilities.HAUL, config().haulMiss); // catching someone makes it longer
		hero.busyFor(config().haulReach + 1);
		hero.play(Gear.second(hero.player) != null ? Move.HAUL_BOTH : Move.HAUL);
		hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.8F);
		Vec3 step = hero.ahead().scale(config().haulStep);
		List<Mob> close = targets();
		if (close.isEmpty() || close.getFirst().distanceTo(hero.player) - close.getFirst().getBbWidth() / 2 > 1.4 + config().haulStep) {
			ride(step, config().haulReach);
		}
		hero.casted(Abilities.get(Abilities.HAUL));
	}

	void tick(boolean helpless) {
		now++;
		if (reachFrom < 0 && pullFrom < 0) {
			return;
		}
		if (helpless) {
			reset();
		} else if (reachFrom >= 0 && now - reachFrom >= config().haulReach) {
			reachFrom = -1;
			hook();
		} else if (pullFrom >= 0) {
			pull();
		}
	}

	/** Lets go of everyone. Another weapon came out, they went down, or something stopped them. */
	void reset() {
		if (reachFrom >= 0 || pullFrom >= 0) {
			Net.tell(hero.player, "ride", "stop");
		}
		caught.forEach(one -> Grip.free(one.mob, one.mob.position()));
		caught.clear();
		reachFrom = pullFrom = -1;
		slamUntil = 0;
	}

	/** Percent of the time left to go straight to the slam. */
	int shownSlam() {
		return now >= slamUntil ? 0 : Math.max(1, (slamUntil - now) * 100 / Math.max(1, config().haulSlam));
	}

	boolean isPulling() {
		return pullFrom >= 0;
	}

	/** Bosses and minibosses don't come to you. */
	private static boolean isHeavy(Mob mob) {
		return Brain.isSteady(mob) || Dungeon.isMini(mob);
	}

	/** Whoever the axe could catch from where they started, nearest first. Not through walls, and not out of someone else's hands. */
	private List<Mob> targets() {
		ServerPlayer player = hero.player;
		Area lane = Area.lane(start.x, start.z, player.getYRot(), config().haulWidth, hero.reach(config().haulRange));
		return Spell.inside(hero.world(), lane, start.y).stream()
				.filter(mob -> !Grip.isHeld(mob) && !Brain.isUntouchable(mob) && Math.abs(mob.getY() - start.y) <= 2 && player.hasLineOfSight(mob))
				.sorted(Comparator.comparingDouble((Mob mob) -> mob.distanceToSqr(start))).toList();
	}

	private void hook() {
		Gear.Weapon weapon = Gear.held(hero.player), second = Gear.second(hero.player);
		List<Mob> close = targets();
		if (close.isEmpty()) { // off balance themselves for a moment
			hero.busyFor(config().haulStumble);
			hero.sound(SoundEvents.PLAYER_ATTACK_WEAK, 0.8F, 0.7F);
			return;
		}
		hero.cool(Abilities.HAUL, config().haulCooldown);
		hero.busyFor(config().haulTicks + 1);
		pullFrom = now;
		hero.sound(SoundEvents.CHAIN_HIT, 1.2F, 0.7F);
		hero.sound(SoundEvents.TRIDENT_HIT, 0.8F, 0.7F);
		Mob first = close.getFirst();
		if (isHeavy(first)) {
			bite(first, weapon);
			Vec3 way = first.position().subtract(hero.player.position());
			double far = way.horizontalDistance() - first.getBbWidth() / 2 - 1.4;
			ride(far > 0 ? new Vec3(way.x, 0, way.z).normalize().scale(far) : Vec3.ZERO, config().haulTicks);
			return;
		}
		ride(Vec3.ZERO, config().haulTicks); // feet planted
		List<Mob> light = close.stream().filter(mob -> !isHeavy(mob)).limit(second != null && second.type() == WeaponType.AXE ? 2 : 1).toList();
		Vec3 ahead = hero.ahead(), right = new Vec3(-ahead.z, 0, ahead.x);
		for (int i = 0; i < light.size(); i++) {
			Mob mob = light.get(i);
			bite(mob, i == 0 ? weapon : second);
			if (!mob.isAlive()) {
				continue;
			}
			double aside = 0;
			if (light.size() > 1) { // side by side, each on the side they came from
				Mob other = light.get(1 - i);
				double mine = mob.position().dot(right), theirs = other.position().dot(right);
				aside = mine > theirs || mine == theirs && i == 0 ? 0.6 : -0.6;
			}
			Grip.take(mob, hero);
			caught.add(new Caught(mob, mob.position(), aside));
		}
	}

	private void bite(Mob mob, Gear.Weapon weapon) {
		Combat.hit(hero, mob, Hit.melee(config().haulStrength).using(weapon).push(Vec3.ZERO));
		hero.world().sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.7), mob.getZ(), 10, 0.2, 0.2, 0.2, 0.3);
	}

	private void pull() {
		double part = Math.min(1, (now - pullFrom) / (double) Math.max(1, config().haulTicks));
		Vec3 ahead = hero.ahead(), right = new Vec3(-ahead.z, 0, ahead.x);
		for (Caught one : List.copyOf(caught)) {
			if (!one.mob.isAlive() || one.mob.isRemoved()) {
				Grip.free(one.mob, one.mob.position());
				caught.remove(one);
				continue;
			}
			Vec3 feet = hero.player.position().add(ahead.scale(1.3 + one.mob.getBbWidth() / 2)).add(right.scale(one.aside));
			// Slow to give, and then all at once.
			Vec3 at = one.from.lerp(feet, part * part * (3 - 2 * part)).add(0, Math.sin(part * Math.PI) * 0.25, 0);
			if (part < 1) {
				Grip.hold(one.mob, at);
				continue;
			}
			Grip.free(one.mob, feet);
			Status.put(one.mob, Status.STUN, config().haulStun, 1, 0, hero);
			Status.put(one.mob, Status.EXPOSED, Math.round(config().haulExposed * hero.lasting(Status.EXPOSED)), 1, 0, hero);
			hero.world().sendParticles(ParticleTypes.CLOUD, feet.x, feet.y + 0.1, feet.z, 6, 0.3, 0.05, 0.3, 0.05);
		}
		if (part >= 1) {
			caught.clear();
			pullFrom = -1;
			slamUntil = now + config().haulSlam;
			hero.skipTo(2, config().haulSlam); // the axe's third swing is the slam
			hero.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.6F);
			hero.sound(SoundEvents.MACE_SMASH_GROUND, 0.5F, 0.8F);
		}
	}

	/** Their own game moves them, this far in this many ticks. */
	private void ride(Vec3 way, int ticks) {
		Net.tell(hero.player, "ride", "pull " + way.x + " " + way.z + " " + ticks);
	}

	/** The slam went off, so the mark for it goes away. */
	void slammed() {
		slamUntil = 0;
	}
}
