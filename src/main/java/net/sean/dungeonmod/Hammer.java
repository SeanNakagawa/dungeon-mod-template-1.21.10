package net.sean.dungeonmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * The War Hammer. Holding left click swings it from side to side, and every swing finishes a stage of Momentum, hit or miss: four of
 * them, each faster, the last two harder. Right click brings it down with everything that's built up.
 */
final class Hammer {
	private final Hero hero;
	private final Arms arms;
	private int now, turn, stage, pressed = -99, swingUntil, restAt;
	private boolean left; // it stopped on the left, in front of them, and isn't dragging

	Hammer(Hero hero, Arms arms) {
		this.hero = hero;
		this.arms = arms;
	}

	private static Config.Weapons config() {
		return Config.get().weapons;
	}

	void press() {
		pressed = now;
	}

	void tick() {
		now++;
		if (Gear.held(hero.player).type() != WeaponType.HAMMER) {
			return;
		}
		hero.quietBuff("hammer", StatBlock.of(Stat.MOVE_SPEED, -config().hammerSlow - (now < swingUntil ? config().hammerSwingSlow : 0)), 3);
		if (stage > 0 && now - pressed > 3 + config().hammerGrace) {
			stage = 0;
		}
		if (left && now >= restAt) { // nobody followed up, so it goes back to dragging behind them
			left = false;
			hero.form(Motion.HAMMER_RETURN, Motion.HAMMER_RETURN.ticks);
			hero.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.5F, 0.6F);
		}
	}

	void reset() {
		turn++;
		stage = 0;
		left = false;
		swingUntil = 0;
	}

	/** Momentum: swings finished in a row, up to 4. The one being swung belongs to the next. */
	int stage() {
		return stage;
	}

	boolean isLeft() {
		return left;
	}

	int swing(Gear.Weapon weapon) {
		int n = Math.min(4, stage + 1), id = ++turn;
		int ticks = arms.beat(arms.swing(weapon) * 100 / config().hammerSpeed[n - 1]);
		boolean toLeft = !left;
		left = toLeft;
		swingUntil = now + ticks;
		restAt = swingUntil + config().hammerReturn;
		hero.form(toLeft ? Motion.HAMMER_LEFT : Motion.HAMMER_RIGHT, ticks);
		hero.after(Math.max(1, Math.round(ticks * 0.34F)), () -> {
			if (id == turn) {
				hero.sound(SoundEvents.PLAYER_ATTACK_STRONG, 0.9F, 0.5F + n * 0.06F);
				hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 0.5F + n * 0.05F);
			}
		});
		hero.after(Math.max(1, Math.round(ticks * 0.5F)), () -> {
			if (id == turn) {
				land(weapon, n, toLeft ? 1 : -1);
			}
		});
		hero.after(Math.max(2, ticks - 1), () -> {
			if (id == turn && now - pressed <= 3 && stage < 4) {
				stage++;
				hero.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F, 0.7F + stage * 0.2F);
				if (stage == 4) {
					hero.sound(SoundEvents.ANVIL_LAND, 0.35F, 1.5F);
				}
			}
		});
		return ticks;
	}

	/** way is 1 when it goes from right to left. Everyone flies the way the head is moving where it meets them. */
	private void land(Gear.Weapon weapon, int n, int way) {
		ServerPlayer player = hero.player;
		double far = hero.reach(config().hammerReach), power = config().hammerPush * (1 + (n - 1) * config().hammerPushUp / 100);
		Area area = Area.cone(player.getX(), player.getZ(), player.getYRot(), Math.min(359, config().hammerArc + hero.stats().get(Stat.BRUTE) / 3), far);
		int hits = 0;
		for (Mob mob : Spell.around(hero.world(), player.position(), far)) {
			if (!area.contains(mob.getX(), mob.getZ(), mob.getBbWidth() / 2) && mob.distanceTo(player) >= 1.3) {
				continue;
			}
			Vec3 to = Spell.away(player.position(), mob);
			Vec3 push = new Vec3(to.z * way, 0, -to.x * way).add(to.scale(0.3)).normalize();
			if (Combat.hit(hero, mob, Hit.melee(config().hammerDamage[n - 1] / 100.0).using(weapon).push(push.scale(power).add(0, 0.12, 0)))) {
				hits++;
				if (n == 4 && mob.isAlive() && config().hammerDown > 0 && !isHeavy(mob)) {
					knockDown(hero, mob, push, config().hammerDown);
				}
			}
		}
		Crates.sweep(player, far);
		if (hits > 0) {
			hero.sound(SoundEvents.MACE_SMASH_GROUND, 0.7F, 0.8F + n * 0.05F);
			hero.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.8F, 0.6F);
		}
	}

	/** Too big, or too stubborn, to be thrown around. */
	static boolean isHeavy(Mob mob) {
		return Brain.isSteady(mob) || mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.6;
	}

	/** Flat on the ground for a while. */
	static void knockDown(Hero hero, Mob mob, Vec3 way, int ticks) {
		Status.put(mob, Status.STUN, ticks, 1, 0, hero);
		Net.fell(mob, way, ticks);
	}

	// ---- Earthshatter ----

	void shatter() {
		if (!hero.isReady(Abilities.SHATTER)) {
			return;
		}
		int ticks = config().shatterTicks, power = stage, id = ++turn;
		Gear.Weapon weapon = Gear.held(hero.player);
		stage = 0;
		left = false;
		swingUntil = now + ticks;
		hero.cool(Abilities.SHATTER, config().shatterCooldown);
		hero.busyFor(ticks);
		hero.restPrimary(ticks);
		hero.form(Motion.HAMMER_SMASH, ticks);
		hero.casted(Abilities.get(Abilities.SHATTER));
		hero.after(Math.round(ticks * 0.4F), () -> hero.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1, 0.45F));
		hero.after(Math.round(ticks * 0.52F), () -> {
			if (id == turn) {
				impact(weapon, power / 4F);
			}
		});
	}

	/** power goes from 0 with no Momentum to 1 with all of it. The ground is only broken for show. */
	private void impact(Gear.Weapon weapon, float power) {
		Config.Weapons c = config();
		Vec3 at = hero.player.position().add(hero.ahead().scale(2.05));
		double most = c.shatterLeast + (c.shatterMost - c.shatterLeast) * power, strength = c.shatterWeak + (c.shatterStrong - c.shatterWeak) * power, size = 0.4 + 0.6 * power;
		hero.soundAt(at, SoundEvents.GENERIC_EXPLODE.value(), 0.5F + power * 0.7F, 1.1F - power * 0.4F);
		hero.soundAt(at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.7F + power * 0.5F, 1 - power * 0.3F);
		hero.world().sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 6 + Math.round(power * 14), 0.3 + power * 0.5, 0.05, 0.3 + power * 0.5, 0.08 + power * 0.1);
		Net.crack(hero.world(), at, most, Math.round(32));
		java.util.Set<Mob> done = new java.util.HashSet<>();
		int steps = 2 + Math.round(power * 5);
		for (int i = 1; i <= steps; i++) { // it rolls outward
			double reach = most * i / steps;
			hero.after(i, () -> {
				Abilities.groundBurst(hero.world(), at, reach, (int) (6 + reach * 5));
				for (Mob mob : Spell.around(hero.world(), at, reach)) {
					if (!done.add(mob)) {
						continue;
					}
					double far = Math.min(1, new Vec3(mob.getX() - at.x, 0, mob.getZ() - at.z).length() / most), near = 1 + (c.shatterEdge / 100 - 1) * far;
					Vec3 away = far < 0.02 ? hero.ahead() : Spell.away(at, mob);
					Combat.hit(hero, mob, Hit.melee(strength).using(weapon).push(away.scale(c.shatterPush * near * size).add(0, c.shatterLift * near * size, 0)).with(Status.SLOW, c.shatterSlow));
				}
			});
		}
	}
}
