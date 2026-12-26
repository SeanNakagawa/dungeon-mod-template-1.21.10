package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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

	/** Calls small ones out of the ground. */
	public static Attack summon(int count) {
		return new Attack("summon", 24, 0, 20).every(400).onWarn(brain -> brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.8F)).onStrike(brain -> {
			for (int i = 0; i < count; i++) {
				double a = Math.PI * 2 * i / count + 0.7;
				Dungeon.reinforce(brain.level(), brain.mob.position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4));
			}
		});
	}

	// ---- Smaller ones, for regular enemies ----

	/** A plain hit up close. The raised arm is the warning. */
	public static Attack strike(int warn, double reach, float damage) {
		return new Attack("strike", warn, 0, 4).range(0, reach).follow().onWarn(brain -> brain.sound(SoundEvents.PLAYER_ATTACK_WEAK, 0.4F, 0.6F)).onStrike(brain -> swat(brain, reach, damage, 0.35));
	}

	/** Quick, and then it hops back out of reach. */
	public static Attack stab(int warn, double reach, float damage) {
		return new Attack("stab", warn, 0, 10).range(0, reach).follow().onStrike(brain -> {
			swat(brain, reach, damage, 0.1);
			Vec3 back = brain.ahead().scale(-0.8);
			brain.mob.setDeltaMovement(back.x, 0.28, back.z);
			brain.mob.needsSync = true;
		});
	}

	private static void swat(Brain brain, double reach, float damage, double push) {
		brain.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
		brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4F, 0.9F);
		Area area = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 110, reach + 0.5);
		for (ServerPlayer player : brain.inside(area)) {
			brain.hurt(player, damage, brain.ahead().scale(push).add(0, 0.15, 0));
		}
	}

	/** Crouches for a moment, then shoots forward through you. */
	public static Attack lunge(int warn, double length, float damage) {
		Set<ServerPlayer> done = new HashSet<>();
		return new Attack("lunge", warn, 6, 14).range(2.5, length).onWarn(brain -> {
			brain.face();
			done.clear();
			brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 1.3, length), 0xC8FF5A);
			brain.sound(SoundEvents.BREEZE_INHALE, 0.7F, 1.6F);
		}).onActive((brain, tick) -> {
			Vec3 way = brain.ahead();
			brain.mob.setDeltaMovement(way.x * length / 6, tick == 0 ? 0.12 : brain.mob.getDeltaMovement().y, way.z * length / 6);
			brain.mob.needsSync = true;
			brain.level().sendParticles(ParticleTypes.CRIT, brain.mob.getX(), brain.mob.getY(0.5), brain.mob.getZ(), 4, 0.2, 0.3, 0.2, 0.05);
			for (ServerPlayer player : brain.inside(Area.circle(brain.mob.getX(), brain.mob.getZ(), 1.1))) {
				if (done.add(player)) {
					brain.hurt(player, damage, way.scale(0.4).add(0, 0.2, 0));
				}
			}
		});
	}

	/** Aims along a thin line, which stops following you right before the shot. */
	public static Attack snipe(int warn, float damage, int color) {
		Vec3[] way = {Vec3.ZERO};
		return new Attack("snipe", warn, 0, 8).range(3, 24).when(brain -> brain.target() != null && brain.mob.hasLineOfSight(brain.target())).onWarn(brain -> {
			brain.mob.setAggressive(true);
			brain.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.9F, 0.8F);
		}).onWarning((brain, tick) -> {
			ServerPlayer target = brain.target();
			Vec3 eye = brain.mob.getEyePosition().add(0, -0.15, 0);
			boolean locked = tick > warn - 6;
			if (target != null && !locked) {
				brain.face();
				way[0] = target.getBoundingBox().getCenter().subtract(eye).normalize();
			}
			Vec3 end = brain.level().clip(new net.minecraft.world.level.ClipContext(eye, eye.add(way[0].scale(26)), net.minecraft.world.level.ClipContext.Block.COLLIDER,
					net.minecraft.world.level.ClipContext.Fluid.NONE, brain.mob)).getLocation();
			Net.line(brain.level(), brain.mob.getId() * 4 + 1, eye, end, locked ? 0.06 : 0.025, (locked ? 0xFF000000 : 0xA0000000) | color, 2);
		}).onStrike(brain -> {
			brain.mob.setAggressive(false);
			brain.sound(SoundEvents.ARROW_SHOOT, 1, 0.8F);
			Vec3 aim = way[0];
			Bolt.from(brain.mob).at(brain.mob.getEyePosition().add(0, -0.15, 0)).speed(1.9).size(0.25).range(30).color(color).look(net.minecraft.world.item.Items.ARROW, Net.Prop.POINT, 0.9).quiet()
					.onHit((player, far) -> brain.hurt((ServerPlayer) player, damage, aim.scale(0.3).add(0, 0.1, 0))).fire(aim);
		});
	}

	/** A circle under you, and then it goes off. */
	public static Attack burst(int warn, double radius, float damage, int color) {
		return new Attack("burst", warn, 0, 12).range(0, 20).onWarn(brain -> {
			ServerPlayer target = brain.target();
			brain.face();
			Vec3 at = target == null ? brain.mob.position() : target.position();
			brain.aim = brain.warn(Area.circle(at.x, at.z, radius), color);
			brain.sound(SoundEvents.EVOKER_PREPARE_ATTACK, 0.9F, 1.3F);
		}).onWarning((brain, tick) -> casting(brain, color)).onStrike(brain -> {
			brain.hit(brain.aim, damage, 0.35);
			brain.level().sendParticles(ParticleTypes.WITCH, brain.aim.x(), brain.y() + 0.4, brain.aim.z(), 30, radius / 2, 0.4, radius / 2, 0.1);
			Spell.ripple(brain.level(), new Vec3(brain.aim.x(), brain.y(), brain.aim.z()), radius, color);
			brain.soundAt(brain.aim.x(), brain.aim.z(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.9F, 1.3F);
		});
	}

	/** A slow bolt that follows you a little. leaves is what it puts on you, or null. */
	public static Attack hex(int warn, float damage, Status leaves, int color) {
		return new Attack("hex", warn, 0, 10).range(3, 20).follow().when(brain -> brain.target() != null && brain.mob.hasLineOfSight(brain.target()))
				.onWarn(brain -> brain.sound(SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 0.7F, 1.4F)).onWarning((brain, tick) -> casting(brain, color)).onStrike(brain -> {
					ServerPlayer target = brain.target();
					if (target == null) {
						return;
					}
					brain.sound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.8F, 1.2F);
					Vec3 way = target.getBoundingBox().getCenter().subtract(brain.mob.getEyePosition());
					Bolt.from(brain.mob).speed(0.5).size(0.4).range(22).homing(0.05).color(color).onHit((hit, far) -> {
						brain.hurt((ServerPlayer) hit, damage, Vec3.ZERO);
						if (leaves != null && !Hero.of((ServerPlayer) hit).isSafe()) {
							Status.put(hit, leaves, 80, 1, 0, null);
						}
					}).fire(way);
				});
	}

	/** Heals the friend who needs it most, along a green line you can follow to see who. cleans also takes off burns, chills and so on. */
	public static Attack mend(int warn, float part, boolean cleans) {
		int color = 0x7BE07A;
		return new Attack("mend", warn, 0, 16).when(brain -> Foe.of(brain.mob) != null && Foe.of(brain.mob).hurtFriend() != null).onWarn(brain -> {
			brain.friend = Foe.of(brain.mob).hurtFriend();
			brain.sound(SoundEvents.EVOKER_PREPARE_WOLOLO, 0.7F, 1.5F);
		}).onWarning((brain, tick) -> {
			if (brain.friend != null && brain.friend.mob.isAlive()) {
				brain.mob.getLookControl().setLookAt(brain.friend.mob);
				Net.line(brain.level(), brain.mob.getId() * 4 + 2, brain.mob.getEyePosition(), brain.friend.mob.getBoundingBox().getCenter(), 0.05, 0xC0000000 | color, 2);
				casting(brain, color);
			}
		}).onStrike(brain -> {
			if (brain.friend == null || !brain.friend.mob.isAlive()) {
				return;
			}
			Mob friend = brain.friend.mob;
			float amount = friend.getMaxHealth() * part;
			friend.heal(amount);
			if (cleans) {
				Status.cleanse(friend);
			}
			Net.number(brain.level(), friend, Math.round(amount * Formulas.SHOWN), Combat.HEAL, color, Combat.NO_ICON);
			brain.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, friend.getX(), friend.getY(0.6), friend.getZ(), 10, 0.4, 0.5, 0.4, 0);
			brain.soundAt(friend.getX(), friend.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8F);
		});
	}

	/** Everyone near it takes less damage for a while. */
	public static Attack shelter(int warn, int ticks) {
		int color = 0x7FD4FF;
		return new Attack("shelter", warn, 0, 14).when(brain -> Foe.of(brain.mob) != null && Foe.of(brain.mob).squad.foes.size() > 1)
				.onWarn(brain -> brain.sound(SoundEvents.BEACON_ACTIVATE, 0.7F, 1.6F)).onWarning((brain, tick) -> casting(brain, color)).onStrike(brain -> {
					Spell.ripple(brain.level(), brain.mob.position(), 7, color);
					for (Foe friend : Foe.of(brain.mob).squad.foes) {
						if (friend.mob.distanceTo(brain.mob) < 7) {
							friend.shelter(ticks);
							Net.mark(brain.level(), Area.circle(friend.mob.getX(), friend.mob.getZ(), 0.9), friend.mob.getY(), 14, Net.HEAL, false);
						}
					}
				});
	}

	/** Sparks around the hands, so you can tell who's up to something. */
	private static void casting(Brain brain, int color) {
		brain.level().sendParticles(new net.minecraft.core.particles.DustParticleOptions(color, 1), brain.mob.getX(), brain.mob.getY(0.75), brain.mob.getZ(), 2, 0.35, 0.25, 0.35, 0);
	}

	static void boom(Brain brain, double x, double z, double radius) {
		brain.level().sendParticles(ParticleTypes.EXPLOSION, x, brain.y() + 0.5, z, (int) (radius * 2.5), radius / 2, 0.2, radius / 2, 0);
		Abilities.groundBurst(brain.level(), new Vec3(x, brain.y(), z), radius, (int) (radius * 10));
		brain.soundAt(x, z, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, 0.8F);
	}
}
