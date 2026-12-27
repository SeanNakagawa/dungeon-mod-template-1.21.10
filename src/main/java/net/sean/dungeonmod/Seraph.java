package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Floor 6. A broken statue on strings. Nothing can hurt the stone: every now and then the vines between two pieces stretch, and
 * that's the only thing you can cut. When they're through, the piece comes off, stays where it falls, and what's left fights on.
 */
final class Seraph extends BeastFights.Fight {
	private static final String[] TIES = {"First Leg", "Second Leg", "First Arm", "Second Arm", "The Neck", "The Last Strings"};
	private static final int WAKE = 180, OPEN = 80, APART = 97;
	private static final double HIGH = 15;

	private int stage, waking = WAKE, open, closed, apart;

	@Override
	protected void start() {
		Beast statue = beast("seraph_0", 0.16, 0.13);
		statue.play("rise");
		Actor.place(level, "seraph_rest", Dungeon.middle(), 180, "idle");
		Brain.of(statue).halt(true).seal(true).pause(20);
		level.playSound(null, statue.blockPosition(), SoundEvents.CREAKING_HEART_IDLE, net.minecraft.sounds.SoundSource.HOSTILE, 3, 0.5F);
		learn();
	}

	/** What it can do with what it has left. */
	private void learn() {
		Brain brain = Brain.of(main());
		List<Attack> all = new ArrayList<>(List.of(yank(), thorns(), thornwake()));
		if (stage == 0) {
			all.addAll(List.of(groundfall(), sweep(), weight(), lash()));
		} else if (stage == 1) {
			all.addAll(List.of(sweep(), weight(), lash(), grasp(), snare()));
		} else if (stage == 2) {
			all.addAll(List.of(chain("chain_r", 9.4), chain("chain_l", 7.6), grasp()));
		} else if (stage == 3) {
			all.addAll(List.of(chain("chain_l", 7.6), canopy(), wall(), snare()));
		} else {
			all.addAll(List.of(briar(), grasp(), wall(), canopy(), collapse()));
			if (stage == 5) {
				all.addAll(List.of(lash(), snare()));
			}
		}
		brain.pause(Math.max(9, 22 - stage * 3)).only(1, all.toArray(Attack[]::new));
	}

	// ---- The stone ----

	/** Most of the time it only sways toward you. And then something pulls. */
	private Attack yank() {
		Vec3[] way = {Vec3.ZERO};
		return new Attack("yank", 18, 20, 6).clip("yank", 0).range(6, 40).every(70 + level.getRandom().nextInt(60)).weight(1.6).onWarn(brain -> brain.sound(SoundEvents.VINE_BREAK, 1.6F, 0.5F)).onStrike(brain -> {
			ServerPlayer target = brain.target();
			brain.face();
			double far = target == null ? 5 : Math.min(9, Math.max(2, target.distanceTo(brain.mob) - 3.5));
			way[0] = brain.ahead().scale(far / 13);
			brain.sound(SoundEvents.LEAD_TIED, 2, 0.5F);
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.4F);
		}).onActive((brain, tick) -> {
			if (tick < 13) {
				brain.mob.setDeltaMovement(way[0].x, brain.mob.getDeltaMovement().y, way[0].z);
				brain.mob.needsSync = true;
				if (tick % 4 == 0) {
					Area area = Area.circle(brain.mob.getX(), brain.mob.getZ(), 2);
					Beasts.strike(brain, area, 9, way[0].normalize().scale(0.8).add(0, 0.25, 0), (b, player) -> {
					});
				}
			} else if (tick == 13) {
				brain.mob.setDeltaMovement(0, 0, 0);
			}
		});
	}

	private Attack groundfall() {
		return Beasts.move("groundfall", 1.62, 3.6).range(0, 6).weight(1.4).onWarn(brain -> {
			Vec3 at = Beasts.spot(brain, 1, 2.6);
			brain.aim = brain.warn(Area.circle(at.x, at.z, 3), Net.HARM);
		}).onStrike(brain -> {
			Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
			brain.hit(brain.aim, 28, 0.6);
			shake(brain, 2);
			Beasts.slam(brain, at, 3);
			Beasts.ring(brain, at, 3, 10, 0.45, 14, (b, player) -> {
			});
		});
	}

	private Attack sweep() {
		return Beasts.cone(Beasts.move("sweep", 1.95, 4.2), 150, 7.2, 27, 1.3, (brain, player) -> {
		}).weight(1.3);
	}

	/** Everything behind it goes slack, and all of it topples forward. */
	private Attack weight() {
		return Beasts.lane(Beasts.move("weight", 1.75, 4.6), 5.6, 8.4, 34, 0.7, (brain, player) -> Status.put(player, Status.STUN, 14, 1, 0, null)).every(130).onStrike(brain -> {
			brain.hit(brain.aim, 34, 0.7);
			Vec3 at = Beasts.spot(brain, 0, 5);
			shake(brain, 3);
			Beasts.slam(brain, at, 3.6);
			Beasts.ring(brain, at, 3.5, 15, 0.55, 16, (b, player) -> {
			});
		});
	}

	/** The whole arm goes around on its vines. Close by they knock you over, but at the end of them is a ton of stone. */
	private Attack chain(String clip, double reach) {
		return Beasts.move(clip, 2.2, 4.8).range(0, reach).weight(1.5).every(70).onWarn(brain -> brain.aim = brain.warn(Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 240, reach), Net.HARM)).onStrike(brain -> {
			for (ServerPlayer player : brain.inside(brain.aim)) {
				boolean stone = player.position().subtract(brain.mob.position()).horizontalDistance() > reach - 3.2;
				if (player.getY() < brain.y() + 0.9) {
					brain.hurt(player, stone ? 44 : 14, Spell.away(brain.mob.position(), player).scale(stone ? 1.7 : 0.6).add(0, 0.45, 0));
				}
			}
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.35F);
			Beasts.dust(brain, Beasts.spot(brain, 0, reach - 1.5), 3, 90);
		});
	}

	// ---- What pulls the strings ----

	private Attack thorns() {
		double wide = stage < 2 ? 4.5 : 5.6;
		return Beasts.move("thorns", 1.35, 3.8).range(0, wide).every(80).onWarn(brain -> brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), wide), Net.HARM)).onStrike(brain -> {
			for (ServerPlayer player : brain.inside(brain.aim)) {
				brain.hurt(player, 24, Spell.away(brain.mob.position(), player).scale(0.8).add(0, 0.3, 0));
				Status.put(player, Status.BLEED, 80, 2, 2, null);
			}
			Vec3 heart = brain.mob.position().add(0, 2.6, 0);
			for (int i = 0; i < 12; i++) {
				double turn = i * Math.PI / 6;
				Grow.SPIKE.to(level, heart, heart.add(Math.cos(turn) * (wide - 0.4), i % 3 * 1.1 - 2.3, Math.sin(turn) * (wide - 0.4)), 0.24, 1.6);
			}
			brain.sound(SoundEvents.CREAKING_ACTIVATE, 2, 0.5F);
		});
	}

	/** Three of them come up around you, lean back, and strike one after another. */
	private Attack lash() {
		return new Attack("lash", 14, 40, 6).range(0, 30).every(60).onStrike(brain -> {
			for (ServerPlayer player : some(2)) {
				double turn = level.getRandom().nextDouble() * 6.28;
				for (int i = 0; i < 3; i++) {
					Vec3 at = player.position(), out = new Vec3(Math.cos(turn + i * 2.1), 0, Math.sin(turn + i * 2.1)), from = at.add(out.scale(4.5)).with(net.minecraft.core.Direction.Axis.Y, brain.y());
					brain.after(1 + i * 6, () -> {
						Grow.WHIP.to(level, from, from.add(out.scale(-8)), 3.4, 1.6);
						Beasts.strip(brain, from, from.add(out.scale(-8)), 1.2, 19, 17, new Vec3(0, 0.35, 0), (b, hit) -> {
						}, () -> brain.soundAt(at.x, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F));
					});
				}
			}
			brain.sound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.6F);
		});
	}

	/** Cracks run toward you, and then branches break out of them one after another. */
	private Attack thornwake() {
		return new Attack("thornwake", 22, 30, 6).range(2, 40).every(80).onWarn(brain -> brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 2, 17), Net.HARM)).onStrike(brain -> wake(brain, brain.mob.position(), brain.ahead(), 17, 1.1, 1, 21, 4));
	}

	/** Bushes of thorns along a line, faster than you can run. They stay for a while. */
	static void wake(Brain brain, Vec3 from, Vec3 way, double length, double wide, double every, float damage, double stays) {
		int number = 0;
		for (double far = 1.5; far < length; far += 1.3) {
			Vec3 at = from.add(way.scale(far));
			brain.after(1 + (int) (number++ * every), () -> {
				Grow.BRIAR.at(brain.level(), at, wide * 1.5, stays + 0.6);
				Beasts.strike(brain, Area.circle(at.x, at.z, wide), damage, new Vec3(0, 0.6, 0), (b, player) -> Status.put(player, Status.BLEED, 80, 1, 2, null));
				brain.soundAt(at.x, at.z, SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.7F);
			});
			int middle = number;
			if (middle % 2 == 0 && stays > 1) {
				brain.after(14 + middle, () -> Beasts.pool(brain, at, wide, stays - 0.8, 4, 0x4B5A34, null));
			}
		}
	}

	/** One thick vine goes straight at someone and winds around them. A friend can cut it. */
	private Attack snare() {
		return new Attack("snare", 20, 20, 6).range(3, 30).every(180).onWarn(brain -> {
			ServerPlayer target = brain.target();
			if (target != null) {
				brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 1.4, Math.min(24, target.distanceTo(brain.mob) + 1.5)), Net.HARM);
			}
		}).onStrike(brain -> {
			brain.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.5F);
			Vec3 from = brain.mob.position().add(0, 1.4, 0);
			ServerPlayer hit = brain.aim == null ? null : brain.inside(brain.aim).stream().findFirst().orElse(null);
			if (hit == null) {
				Grow.SPIKE.to(level, from, brain.mob.position().add(brain.ahead().scale(brain.aim == null ? 8 : brain.aim.b())).add(0, 0.6, 0), 0.3, 1);
				return;
			}
			caught(brain, hit, from, 44);
		});
	}

	private void caught(Brain brain, ServerPlayer player, Vec3 from, int ticks) {
		Vec3 at = player.position();
		int key = Grow.KEYED + 9000 + player.getId();
		Grow.ROPE.from(level, key, from, at.add(0, 1, 0), 0.24, ticks / 20.0);
		Grow.CAGE.at(level, at, 0.6, ticks / 20.0);
		boolean[] free = {false};
		knot(at.add(from.subtract(at).multiply(1, 0, 1).normalize().scale(1.3)), 0.1, ticks, () -> free[0] = true);
		brain.hurt(player, 12, Vec3.ZERO);
		Beasts.hold(brain, player, () -> at, ticks, 5, () -> !free[0], () -> Grow.ROPE.from(level, key, from, at, 0.1, 0));
	}

	/** Something comes down from the ceiling, and for a moment you hang there the way it does. */
	private Attack grasp() {
		return new Attack("grasp", 24, 46, 8).range(0, 40).every(170).onWarn(brain -> {
			ServerPlayer target = brain.target();
			if (target != null) {
				brain.aim = brain.warn(Area.circle(target.getX(), target.getZ(), 1.3), Net.HARM);
				Grow.ROPE.to(level, target.position().add(0, HIGH, 0), target.position().add(0, 3, 0), 0.2, 1.3);
			}
		}).onStrike(brain -> {
			if (brain.aim == null) {
				return;
			}
			Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
			brain.soundAt(at.x, at.z, SoundEvents.VINE_BREAK, 2, 0.5F);
			brain.inside(brain.aim).stream().findFirst().ifPresentOrElse(player -> {
				Vec3 up = at.add(0, 5, 0);
				Grow.ROPE.to(level, at.add(0, HIGH, 0), up.add(0, 1.4, 0), 0.24, 1.9);
				brain.hurt(player, 10, Vec3.ZERO);
				boolean throwsYou = level.getRandom().nextBoolean();
				Beasts.hold(brain, player, () -> up, 34, 4, () -> true, () -> {
					Hero.of(player).push(throwsYou ? Spell.away(brain.mob.position(), player).scale(1.5).add(0, 0.2, 0) : new Vec3(0, -1.2, 0));
					brain.after(throwsYou ? 16 : 6, () -> brain.hurt(player, throwsYou ? 14 : 22, Vec3.ZERO));
				});
			}, () -> Grow.ROPE.to(level, at.add(0, HIGH, 0), at, 0.24, 0.8));
		});
	}

	/** Roots let go of the ceiling and stay stuck in the floor, so there's less and less room. */
	private Attack canopy() {
		return new Attack("canopy", 10, 50, 8).range(0, 40).every(160).onStrike(brain -> {
			brain.sound(SoundEvents.CREAKING_ACTIVATE, 2.4F, 0.4F);
			for (int i = 0; i < 6 + stage; i++) {
				List<ServerPlayer> players = players();
				Vec3 at = i < players.size() * 2 && !players.isEmpty() ? players.get(i % players.size()).position().add(i < players.size() ? Vec3.ZERO : anywhere(3, 3).subtract(Dungeon.middle())) : anywhere(15, 15);
				stab(brain, at, 1.3, 1 + i * 4, 26, 27, 0.7, 5);
			}
		});
	}

	/** One of them: a mark, and then it's there. */
	static void stab(Brain brain, Vec3 at, double wide, int in, int warn, float damage, double thick, double stays) {
		Vec3 floor = new Vec3(at.x, brain.y(at.x, at.z), at.z);
		brain.after(in, () -> {
			Area area = Area.circle(at.x, at.z, wide);
			brain.mark(area, warn, Net.HARM);
			brain.after(Math.max(1, warn - 3), () -> Grow.SPIKE.to(brain.level(), floor.add(0, HIGH, 0), floor.add(0, -0.4, 0), thick, stays + 0.6));
			brain.after(warn, () -> {
				Beasts.strike(brain, area, damage, new Vec3(0, 0.3, 0), (b, player) -> {
				});
				Beasts.slam(brain, floor, wide);
			});
		});
	}

	/** The edge of the room isn't a safe place either. */
	private Attack wall() {
		return new Attack("wallbreaker", 28, 36, 8).range(0, 40).every(200).weight(players().stream().anyMatch(p -> p.position().distanceTo(Dungeon.middle()) > 15) ? 1.6 : 0.8).onWarn(brain -> {
			brain.aim = brain.warn(Area.ring(Dungeon.middle().x, Dungeon.middle().z, Rooms.ARENA_RADIUS - 7, Rooms.ARENA_RADIUS), Net.HARM);
			brain.sound(SoundEvents.DEEPSLATE_BREAK, 2, 0.5F);
		}).onStrike(brain -> {
			for (int i = 0; i < 22; i++) {
				double turn = i * Math.PI / 11, bend = turn + 0.35;
				Vec3 from = Dungeon.middle().add(Math.cos(turn) * (Rooms.ARENA_RADIUS + 0.5), 1 + i % 3, Math.sin(turn) * (Rooms.ARENA_RADIUS + 0.5)),
						to = Dungeon.middle().add(Math.cos(bend) * (Rooms.ARENA_RADIUS - 6.5), 0.4 + i % 2, Math.sin(bend) * (Rooms.ARENA_RADIUS - 6.5));
				Grow.SPIKE.to(level, from, to, 0.6, 2.2);
				if (i % 4 == 0) {
					Beasts.slam(brain, from.with(net.minecraft.core.Direction.Axis.Y, brain.y()), 2);
				}
			}
			for (ServerPlayer player : brain.inside(brain.aim)) {
				brain.hurt(player, 28, Dungeon.middle().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.1).add(0, 0.4, 0));
			}
		});
	}

	private Attack briar() {
		return new Attack("briarburst", 26, 34, 8).range(0, 40).every(130).weight(1.4).onWarn(brain -> {
			List<Vec3> spots = new ArrayList<>();
			players().forEach(player -> spots.add(player.position()));
			while (spots.size() < 12) {
				spots.add(anywhere(16, 16));
			}
			for (Vec3 at : spots) {
				Beasts.at(brain, at, 1.6, 26, 22, 0.55, Blocks.SWEET_BERRY_BUSH, (b, player) -> Status.put(player, Status.BLEED, 80, 2, 2, null));
				brain.after(25, () -> Grow.BRIAR.at(level, new Vec3(at.x, brain.y(), at.z), 1.9, 4.6));
				brain.after(40, () -> Beasts.pool(brain, at, 1.4, 3.6, 4, 0x4B5A34, null));
			}
		});
	}

	/** The mass overhead comes loose. */
	private Attack collapse() {
		return new Attack("ceiling", 16, 60, 8).range(0, 40).every(240).onStrike(brain -> {
			brain.sound(SoundEvents.RAVAGER_ROAR, 2, 0.4F);
			rocks(brain, 10 + players().size() * 2, 21);
		});
	}

	// ---- Cutting it down ----

	@Override
	protected void tick() {
		knots();
		Brain brain = Brain.of(main());
		if (brain == null) {
			return;
		}
		Beast statue = beast();
		if (waking > 0) {
			if (--waking == 0) {
				statue.rest();
				brain.halt(false);
				closed = 130;
			}
			return;
		}
		if (apart > 0) {
			apart(brain, statue);
			return;
		}
		if (open > 0) {
			if (--open == 0) {
				close(brain, statue);
			}
			return;
		}
		chase(statue, 4.5);
		if (--closed <= 0 && !brain.isAttacking()) {
			open = OPEN + level.getRandom().nextInt(17);
			brain.halt(true).seal(false);
			statue.rest();
			statue.stand("weak");
			brain.sound(SoundEvents.LEAD_TIED, 3, 0.6F);
			if (stage == 0 && closed > -30) {
				say("The vines stretch", "Cut the red ones while you can");
			}
		}
	}

	private void close(Brain brain, Beast statue) {
		statue.stand("idle");
		brain.halt(false).seal(true);
		closed = 170 + level.getRandom().nextInt(60) - stage * 10;
	}

	@Override
	boolean refuseDeath(Mob mob) {
		if (mob != main() || stage == 5) {
			return false;
		}
		mob.setHealth(mob.getMaxHealth());
		if (apart == 0) {
			open = 0;
			apart = 1;
			Brain brain = Brain.of(mob);
			brain.halt(true).seal(true);
			beast().stand("idle");
			beast().play("off");
			brain.sound(SoundEvents.VINE_BREAK, 3, 0.5F);
			brain.sound(SoundEvents.STONE_BREAK, 2, 0.5F);
			if (stage == 2) { // once, and never again: the last strings on it pull back, snap, and throw it
				Vec3 at = Beasts.spot(brain, -1.9, 10.5), from = brain.mob.position();
				brain.mark(Area.circle(at.x, at.z, 3), 51, Net.HARM);
				Beasts.strip(brain, from, at, 3, 51, 40, brain.ahead().scale(1.4).add(0, 0.5, 0), (b, player) -> {
				}, () -> {
					Beasts.strike(brain, Area.circle(at.x, at.z, 3), 40, new Vec3(0, 0.7, 0), (b, player) -> {
					});
					Beasts.slam(brain, at, 3);
				});
			}
		}
		return true;
	}

	private void apart(Brain brain, Beast statue) {
		if (++apart == 61) {
			Beasts.slam(brain, statue.position(), 2);
		}
		if (apart < APART) {
			return;
		}
		apart = 0;
		// The piece stays right there.
		Actor.place(level, "seraph_" + stage, statue.position(), statue.getYRot(), "lie");
		stage++;
		statue.become("seraph_" + stage);
		statue.play("");
		statue.setHealth(statue.getMaxHealth());
		if (stage >= 2) { // no legs to drag along
			Dungeon.set(statue, net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.17);
		}
		learn();
		close(brain, statue);
		say(new String[] {"", "One leg is gone", "It hangs by its arms now", "It lets go of what it can't use", "There is more plant than stone", "Only the strings are left"}[stage], TIES[stage] + " is next");
	}

	@Override
	protected List<Double> marks() {
		return List.of();
	}

	@Override
	protected void dress(Bar bar) {
		bar.name = boss.name() + ": " + TIES[stage];
		bar.sealed = open == 0;
	}

	@Override
	protected String hint() {
		return waking > 0 ? "It's waking up" : apart > 0 ? "" : open > 0 ? "Cut the red vines now" : "Nothing hurts the stone. Wait for the vines to stretch";
	}

	@Override
	public String part() {
		return waking > 0 ? "WAKING" : apart > 0 ? "APART" : open > 0 ? "OPEN " + stage : "CLOSED " + stage;
	}

	@Override
	public void hurry() {
		closed = Math.min(closed, 0);
	}
}
