package net.sean.dungeonmod;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * One player's three floating orbs. At home they're drawn by each player's own game (client/Props), circling and bobbing out
 * of step. Sent somewhere, they fly there, do something, and come back. home() is the same on both sides, so they never jump.
 *
 * To make a new orb: a line in OrbKind, a case in idle() for what it does by itself, and an ability for its Extra button.
 */
public final class Orbs {
	private static final double SPEED = 0.95;

	private static final class Orb {
		Prop prop;
		Vec3 at;
		LivingEntity target;
		Vec3 spot;
		Consumer<Vec3> arrive;
		int ready, flight;
		boolean out, back;
	}

	private final Hero hero;
	private final Orb[] orbs = {new Orb(), new Orb(), new Orb()};
	private OrbKind kind;
	private int now;
	private int domeUntil;

	Orbs(Hero hero) {
		this.hero = hero;
	}

	/** Where an orb floats when it isn't doing anything. time is the world's clock plus part of a tick. */
	public static Vec3 home(Vec3 feet, double time, int index) {
		double turn = time * 0.085 + index * Math.PI * 2 / OrbKind.COUNT;
		double bob = Math.sin(time * 0.11 + index * 2.3) * 0.22 + Math.sin(time * 0.053 + index * 1.1) * 0.1;
		double far = 1.05 + Math.sin(time * 0.037 + index * 1.7) * 0.12;
		return feet.add(Math.cos(turn) * far, 1.15 + bob, Math.sin(turn) * far);
	}

	private Vec3 home(int index) {
		return home(hero.player.position(), hero.world().getGameTime(), index);
	}

	/** How strong they are for this player: anyone but a mage gets a third. */
	private double strength() {
		return hero.heroClass() == HeroClass.MAGE ? 1 : Gear.BORROWED_ORB / Formulas.WRONG_WEAPON;
	}

	private Gear.Weapon weapon() {
		return hero.player.getOffhandItem().getOrDefault(Gear.WEAPON, Gear.FISTS);
	}

	private Hit hit(double strength) {
		return Hit.magic(weapon().school(), strength * strength()).using(weapon());
	}

	private float power() {
		return weapon().damage() * (float) strength();
	}

	void tick() {
		now++;
		OrbKind held = Gear.orb(hero.player);
		if (held != kind) {
			callBack();
			kind = held;
		}
		if (kind == null) {
			return;
		}
		for (int i = 0; i < orbs.length; i++) {
			if (orbs[i].out) {
				fly(i);
			} else if (kind.every > 0 && orbs[i].ready <= now && Status.isHelpless(hero.player) == false) {
				idle(i);
			}
		}
		if (now < domeUntil) {
			dome();
		}
	}

	/** Every orb home at once, like when it's taken off. */
	void callBack() {
		for (Orb orb : orbs) {
			if (orb.prop != null) {
				orb.prop.remove();
			}
			orb.prop = null;
			orb.out = orb.back = false;
			orb.ready = now + 20;
		}
		domeUntil = 0;
	}

	boolean isHome(int index) {
		return !orbs[index].out;
	}

	/** What each kind does on its own. */
	private void idle(int index) {
		switch (kind) {
			case MENDING -> {
				ServerPlayer hurt = Spell.allies(hero.world(), hero.player.position(), 16).stream().filter(p -> p.getHealth() < p.getMaxHealth() * 0.95F && !Downed.is(p))
						.min(java.util.Comparator.comparingDouble(p -> p.getHealth() / p.getMaxHealth())).orElse(null);
				if (hurt != null) {
					send(index, hurt, at -> heal(hurt, 0.7F));
				}
			}
			case STINGING -> {
				Mob near = Spell.around(hero.world(), hero.player.position(), weapon().type().reach * 0.7).stream()
						.min(java.util.Comparator.comparingDouble(mob -> mob.distanceToSqr(hero.player) + index * 2 % 3)).orElse(null);
				if (near != null) {
					send(index, near, at -> sting(near, 1));
				}
			}
			case WARDING -> {
				if (deflect(2.6, 1)) {
					orbs[index].ready = now + kind.every;
				}
			}
			default -> {
			}
		}
	}

	private void heal(ServerPlayer target, float part) {
		hero.mend(target, power() * part);
		target.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY(0.6), target.getZ(), 6, 0.35, 0.5, 0.35, 0);
		hero.soundAt(target.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 1.5F);
	}

	private void sting(Mob mob, double strength) {
		if (mob.isAlive()) {
			Combat.hit(hero, mob, hit(strength).push(Spell.away(hero.player.position(), mob).scale(0.08)));
			hero.soundAt(mob.position(), SoundEvents.SHULKER_BULLET_HIT, 0.6F, 1.6F);
		}
	}

	/** Turns shots around. most is how many at once. Returns true if there was one. */
	private boolean deflect(double radius, int most) {
		int done = 0;
		Vec3 middle = hero.player.position().add(0, 1, 0);
		for (Bolt bolt : List.copyOf(Bolt.flying())) {
			if (done < most && bolt.owner() instanceof Mob && bolt.position().distanceTo(middle) < radius + bolt.velocity().length()) {
				bolt.turn(hero.player, bolt.velocity().scale(-1), (mob, far) -> Combat.hit(hero, (Mob) mob, hit(1)));
				clang(bolt.position());
				done++;
			}
		}
		for (Projectile shot : hero.world().getEntitiesOfClass(Projectile.class, new AABB(middle, middle).inflate(radius + 1.5))) {
			if (done < most && shot.getOwner() instanceof Mob && !shot.onGround() && shot.getDeltaMovement().lengthSqr() > 0.05) {
				clang(shot.position());
				shot.discard();
				done++;
			}
		}
		return done > 0;
	}

	private void clang(Vec3 at) {
		hero.world().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 8, 0.1, 0.1, 0.1, 0.3);
		hero.soundAt(at, SoundEvents.BREEZE_DEFLECT, 0.8F, 1.6F);
	}

	private void dome() {
		if (now % 5 == 0) {
			Vec3 at = hero.player.position();
			Net.mark(hero.world(), Area.circle(at.x, at.z, 4), at.y, 6, kind.color, false);
		}
		deflect(4, 99);
	}

	// ---- Sending them out ----

	/** Off to someone. arrive runs when it gets there, then it comes home. */
	private void send(int index, LivingEntity target, Consumer<Vec3> arrive) {
		go(index, arrive);
		orbs[index].target = target;
	}

	private void sendTo(int index, Vec3 spot, Consumer<Vec3> arrive) {
		go(index, arrive);
		orbs[index].spot = spot;
	}

	private void go(int index, Consumer<Vec3> arrive) {
		Orb orb = orbs[index];
		if (orb.prop == null) {
			Item item = hero.player.getOffhandItem().getItem();
			orb.prop = new Prop(hero.world(), item, Net.Prop.FLOAT).orbOf(hero.player.getId(), index);
		}
		if (!orb.out) {
			orb.at = home(index);
		}
		orb.out = true;
		orb.back = false;
		orb.flight = 0;
		orb.target = null;
		orb.spot = null;
		orb.arrive = arrive;
	}

	private void fly(int index) {
		Orb orb = orbs[index];
		Entity target = orb.target;
		if (!orb.back && target != null && (!target.isAlive() || target.isRemoved()) || ++orb.flight > 60) {
			orb.back = true;
		}
		Vec3 goal = orb.back ? home(index) : target != null ? target.getBoundingBox().getCenter() : orb.spot;
		Vec3 to = goal.subtract(orb.at);
		double speed = SPEED + (orb.back ? orb.flight * 0.03 : 0);
		if (to.length() <= speed + 0.2) {
			orb.at = goal;
			if (orb.back) {
				orb.prop.remove();
				orb.prop = null;
				orb.out = false;
				orb.ready = now + Formulas.cooldown(Math.max(10, kind.every), hero.stats());
				return;
			}
			orb.back = true; // before arrive, which may send it on somewhere else
			orb.flight = 0;
			orb.arrive.accept(goal);
		} else {
			// A little curve on the way, different for each one.
			Vec3 side = new Vec3(-to.z, 0, to.x).normalize().scale(Math.sin(Math.min(1, orb.flight / 14.0) * Math.PI) * 0.25 * (index - 1));
			orb.at = orb.at.add(to.normalize().scale(speed)).add(side);
		}
		hero.world().sendParticles(new DustParticleOptions(kind.color, 0.9F), orb.at.x, orb.at.y, orb.at.z, 2, 0.05, 0.05, 0.05, 0);
		orb.prop.move(orb.at, Vec3.ZERO);
	}

	// ---- The Extra button ----

	void burst() {
		List<ServerPlayer> allies = Spell.allies(hero.world(), hero.player.position(), 20);
		hero.sound(SoundEvents.BEACON_POWER_SELECT, 0.8F, 1.7F);
		for (int i = 0; i < orbs.length; i++) {
			ServerPlayer ally = allies.isEmpty() ? hero.player : allies.get(i % allies.size());
			send(i, ally, at -> {
				heal(ally, 1.6F);
				Hero.of(ally).shield(power(), 100);
				Spell.ripple(hero.world(), ally.position(), 1.8, kind.color);
			});
		}
	}

	void ward() {
		domeUntil = now + 80;
		hero.shield(power() * 1.5F, 80);
		hero.sound(SoundEvents.BEACON_ACTIVATE, 0.8F, 1.9F);
	}

	/** Each one jumps between three enemies. */
	void swarm() {
		hero.sound(SoundEvents.ALLAY_THROW, 1, 1.4F);
		for (int i = 0; i < orbs.length; i++) {
			hop(i, 3, new java.util.HashSet<>());
		}
	}

	private void hop(int index, int left, java.util.Set<Mob> done) {
		Vec3 from = orbs[index].out ? orbs[index].at : hero.player.position();
		List<Mob> near = Spell.around(hero.world(), from, 12);
		Mob next = near.stream().filter(mob -> !done.contains(mob)).skip(done.isEmpty() ? Math.min(index, Math.max(0, near.size() - 1)) : 0).findFirst().orElse(null);
		if (next == null) {
			return;
		}
		done.add(next);
		send(index, next, at -> {
			sting(next, 1.6);
			if (left > 1) {
				hop(index, left - 1, done);
			}
		});
	}

	/** They gather and whirl in front of your fist, then shoot out one after another, and come back through everything again. */
	void storm() {
		hero.play(Move.CAST_LONG);
		hero.busyFor(38);
		hero.sound(SoundEvents.BREEZE_CHARGE, 1, 0.9F);
		int charge = 16;
		for (int i = 0; i < orbs.length; i++) {
			go(i, at -> {
			});
			orbs[i].spot = orbs[i].at;
		}
		boolean[] gone = new boolean[orbs.length];
		hero.repeat(charge + 11, tick -> {
			double close = 0.75 - Math.min(charge, tick) * 0.025, turn = tick * tick * 0.07;
			Vec3 look = hero.look(), side = new Vec3(-look.z, 0, look.x).normalize(), up = side.cross(look);
			Vec3 middle = hero.player.getEyePosition().add(look.scale(1.5)).add(0, -0.35, 0);
			for (int i = 0; i < orbs.length; i++) {
				if (gone[i] || orbs[i].prop == null) {
					continue; // on its way, or taken off halfway
				}
				double a = turn + i * Math.PI * 2 / 3;
				Vec3 spot = middle.add(side.scale(Math.cos(a) * close)).add(up.scale(Math.sin(a) * close));
				orbs[i].at = orbs[i].at.lerp(spot, 0.45);
				orbs[i].spot = spot.add(look.scale(3)); // never quite there, so it doesn't turn home
				orbs[i].flight = 0;
			}
			if (tick < charge && tick % 4 == 0) {
				hero.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8F, 0.8F + tick * 0.06F);
			}
		});
		for (int i = 0; i < orbs.length; i++) {
			int index = i;
			hero.after(charge + 1 + i * 5, () -> {
				gone[index] = true;
				launch(index);
			});
		}
	}

	private void launch(int index) {
		if (kind == null || orbs[index].prop == null) {
			return;
		}
		Vec3 start = hero.player.getEyePosition().add(0, -0.3, 0), look = hero.look();
		Vec3 end = Spell.straight(hero, 18);
		hero.sound(SoundEvents.WARDEN_SONIC_BOOM, 0.5F, 1.7F);
		hero.push(hero.player.getDeltaMovement().add(look.x * -0.12, 0, look.z * -0.12));
		orbs[index].at = start;
		pass(start, end, 1.4);
		Net.line(hero.world(), 0, start, end, 0.16, 0xFF000000 | kind.color, 5);
		sendTo(index, end, at -> {
			Spell.ripple(hero.world(), at, 2.4, kind.color);
			for (Mob mob : Spell.around(hero.world(), at, 2.6)) {
				Combat.hit(hero, mob, hit(1.2).push(new Vec3(0, 0.45, 0)));
			}
			hero.after(3, () -> pass(at, hero.player.getEyePosition(), 0.8));
		});
		orbs[index].flight = 0;
	}

	/** Hits everyone along a line once. */
	private void pass(Vec3 from, Vec3 to, double strength) {
		for (Mob mob : hero.world().getEntitiesOfClass(Mob.class, new AABB(from, to).inflate(1.2), Spell::isTarget)) {
			if (mob.getBoundingBox().inflate(0.8).clip(from, to).isPresent()) {
				Combat.hit(hero, mob, hit(strength).push(to.subtract(from).normalize().scale(0.35).add(0, 0.12, 0)));
			}
		}
	}
}
