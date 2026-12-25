package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Ready-made attack patterns. Damage is in shown health and grows with the floor. Mix them, tune them, or write new ones the same way. */
public final class Attacks {
	private static final int WARNING = 0xFF3B20;

	private Attacks() {
	}

	/** A circle under the attacker, or under its target if it's near. */
	public static Attack slam(int warn, double radius, float damage) {
		return new Attack("slam", warn, 0, 16).range(0, radius + 3).onWarn(brain -> {
			ServerPlayer target = brain.target();
			Vec3 at = target != null && target.distanceTo(brain.mob) < radius + 2 ? target.position() : brain.mob.position();
			brain.aim = brain.warn(Area.circle(at.x, at.z, radius), WARNING);
		}).onStrike(brain -> {
			brain.hit(brain.aim, damage, 0.7);
			boom(brain, brain.aim.x(), brain.aim.z(), radius);
		});
	}

	/** Rushes down a lane. */
	public static Attack charge(int warn, double width, double length, float damage) {
		Set<ServerPlayer> done = new HashSet<>();
		return new Attack("charge", warn, 10, 20).range(5, length + 4).onWarn(brain -> {
			brain.face();
			done.clear();
			brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, width, length), WARNING);
		}).onStrike(brain -> brain.sound(SoundEvents.RAVAGER_ATTACK, 1.5F, 0.8F)).onActive((brain, tick) -> {
			Vec3 way = brain.ahead();
			brain.mob.setDeltaMovement(way.x * length / 10, brain.mob.getDeltaMovement().y, way.z * length / 10);
			brain.mob.needsSync = true;
			brain.level().sendParticles(ParticleTypes.CLOUD, brain.mob.getX(), brain.mob.getY() + 0.3, brain.mob.getZ(), 4, 0.5, 0.2, 0.5, 0.02);
			Area body = Area.circle(brain.mob.getX(), brain.mob.getZ(), width / 2);
			for (ServerPlayer player : brain.inside(body)) {
				if (done.add(player)) {
					brain.hurt(player, damage, way.scale(1.1).add(0, 0.4, 0));
				}
			}
		});
	}

	/** Rings that spread outward. The gap between them is safe. */
	public static Attack shockwave(int warn, int rings, double width, float damage) {
		return new Attack("shockwave", warn, rings * 12, 20).onWarn(brain -> {
			brain.mark(Area.circle(brain.mob.getX(), brain.mob.getZ(), width), warn, WARNING);
			brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), width);
		}).onStrike(brain -> {
			brain.hit(brain.aim, damage, 0.5);
			boom(brain, brain.aim.x(), brain.aim.z(), width);
		}).onActive((brain, tick) -> {
			int ring = tick / 12 + 1;
			Area next = Area.ring(brain.aim.x(), brain.aim.z(), width * ring, width * (ring + 1));
			if (tick % 12 == 0) {
				brain.mark(next, 11, WARNING);
			} else if (tick % 12 == 11) {
				brain.hit(next, damage, 0.4);
				Spell.ripple(brain.level(), new Vec3(next.x(), brain.y(), next.z()), width * (ring + 0.5), 0xC9B8E8);
				brain.soundAt(next.x(), next.z(), SoundEvents.MACE_SMASH_GROUND, 1.2F, 0.8F);
			}
		});
	}

	/** A wide swipe in front. */
	public static Attack swipe(int warn, double degrees, double length, float damage) {
		return new Attack("swipe", warn, 0, 12).range(0, length).onWarn(brain -> {
			brain.face();
			brain.aim = brain.warn(Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, degrees, length), WARNING);
		}).onStrike(brain -> {
			brain.hit(brain.aim, damage, 0.5);
			Vec3 way = brain.ahead();
			for (int i = 1; i <= 3; i++) {
				brain.level().sendParticles(ParticleTypes.SWEEP_ATTACK, brain.mob.getX() + way.x * i * length / 4, brain.y() + 1.2, brain.mob.getZ() + way.z * i * length / 4, 3, i * 0.6, 0.2, i * 0.6, 0);
			}
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
		});
	}

	/** Circles that keep landing where players are standing. */
	public static Attack barrage(int waves, int every, double radius, float damage, int color) {
		int warn = 18;
		return new Attack("barrage", 14, waves * every, 20).onWarn(brain -> brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 1.2F)).onActive((brain, tick) -> {
			if (tick % every != 0) {
				return;
			}
			for (ServerPlayer player : brain.players()) {
				Area at = Area.circle(player.getX(), player.getZ(), radius);
				brain.mark(at, warn, color);
				brain.after(warn, () -> {
					brain.hit(at, damage, 0.3);
					boom(brain, at.x(), at.z(), radius);
				});
			}
		});
	}

	/** Shots in a fan toward the target, or all the way around at 360. */
	public static Attack volley(int warn, int shots, double degrees, int bursts, float damage, int color) {
		return new Attack("volley", warn, bursts * 8, 14).follow().range(4, 40)
				.onWarn(brain -> brain.sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.2F, 1.4F)).onActive((brain, tick) -> {
					ServerPlayer target = brain.target();
					if (tick % 8 != 0 || target == null) {
						return;
					}
					Vec3 from = brain.mob.getEyePosition();
					Vec3 look = degrees >= 360 ? new Vec3(1, 0, 0).yRot(tick * 0.05F) : target.getBoundingBox().getCenter().subtract(from).normalize();
					double spread = degrees >= 360 ? 360 - 360.0 / shots : degrees;
					brain.sound(SoundEvents.ILLUSIONER_CAST_SPELL, 1, 1.4F);
					for (Vec3 way : Spell.fan(look, shots, spread)) {
						Bolt.from(brain.mob).at(degrees >= 360 ? new Vec3(from.x, brain.y() + 1, from.z) : from).speed(0.6).size(0.35).range(30).color(color)
								.onHit((player, far) -> brain.hurt((ServerPlayer) player, damage, way.scale(0.3))).fire(way);
					}
				});
	}

	public static Attack summon(EntityType<? extends Mob> type, int count, float health) {
		return new Attack("summon", 24, 0, 20).every(400).onWarn(brain -> brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.8F)).onStrike(brain -> {
			for (int i = 0; i < count; i++) {
				double a = Math.PI * 2 * i / count + 0.7;
				Dungeon.reinforce(brain.level(), type, brain.mob.position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4), health);
			}
		});
	}

	static void boom(Brain brain, double x, double z, double radius) {
		brain.level().sendParticles(ParticleTypes.EXPLOSION, x, brain.y() + 0.5, z, (int) (radius * 2.5), radius / 2, 0.2, radius / 2, 0);
		Abilities.groundBurst(brain.level(), new Vec3(x, brain.y(), z), radius, (int) (radius * 10));
		brain.soundAt(x, z, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, 0.8F);
	}
}
