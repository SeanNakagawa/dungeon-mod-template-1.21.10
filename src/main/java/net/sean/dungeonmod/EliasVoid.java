package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/** The Hollow Valentine: no circles any more, only what they used to hold. Black hurts, and red shows where it ends. From half health everything here gets worse. */
final class EliasVoid {
	private static final Beasts.Touch NOTHING = (brain, player) -> {
	};
	/** What throws a shadow there: x, z and how wide it is. The tree, and what's left of two benches. */
	private static final double[][] SHELTERS = {{0, -8, 1.1}, {2.6, -4.4, 1.4}, {-4.2, -6.6, 1.4}};
	private static final int PALE = 0xE8EDF7;

	private final Elias fight;
	private final EliasMagic magic;
	private int nextSide;

	EliasVoid(Elias fight, EliasMagic magic) {
		this.fight = fight;
		this.magic = magic;
	}

	Attack[] attacks() {
		return new Attack[] {voidfall().every(100), rupture().every(100), unbound().every(260).weight(1.8), grasp().every(280).weight(1.2), oblivion().every(640).weight(1.2), damned().every(160).weight(1.2),
				silence().every(640).weight(1.1), pain().every(800).weight(1.6)};
	}

	private boolean half() {
		return fight.main().getHealth() < fight.main().getMaxHealth() / 2;
	}

	/** Some of it happens without him. */
	void tick() {
		Brain brain = fight.brain();
		String doing = brain.doing();
		if (nextSide == 0) {
			nextSide = fight.ticks + 160;
		}
		if (fight.ticks < nextSide || doing.isEmpty() || doing.equals("oblivion") || doing.equals("silence") || doing.equals("pain") || doing.equals("damned")) {
			return;
		}
		nextSide = fight.ticks + (half() ? 90 : 130);
		if (doing.equals("rupture") || doing.equals("unbound") || fight.random() < 0.5) {
			falls(brain, half() ? 4 : 2, 0.6);
		} else {
			cracks(brain, fight.around(fight.main().position(), 3, 8), 5, 1.5);
		}
	}

	private Vec3 middle() {
		return fight.at(0, 0, 0);
	}

	// ---- Voidfall ----

	private Attack voidfall() {
		return magic.cast("voidfall", 5.8, brain -> {
			brain.sound(SoundEvents.WARDEN_SONIC_CHARGE, 2, 0.5F);
			if (!half()) {
				for (int wave = 0; wave < 4; wave++) {
					int count = wave == 3 ? 3 : 2;
					EliasMagic.after(brain, 0.4 + wave * 0.75, () -> falls(brain, count, 0));
				}
				return;
			}
			List<ServerPlayer> all = fight.some(3); // a line of them, right behind whoever runs
			for (int i = 0; i < 9; i++) {
				int number = i;
				EliasMagic.after(brain, 0.4 + i * 0.32, () -> {
					if (!all.isEmpty()) {
						fall(brain, all.get(number % all.size()).position());
					}
				});
			}
		});
	}

	private void falls(Brain brain, int many, double apart) {
		List<ServerPlayer> some = fight.some(many);
		for (int i = 0; i < many; i++) {
			Vec3 at = i < Math.max(1, (many + 1) / 2) && i < some.size() ? some.get(i).position() : fight.around(some.isEmpty() ? middle() : some.get(i % some.size()).position(), 4, 9);
			EliasMagic.after(brain, i * apart, () -> fall(brain, at));
		}
	}

	private void fall(Brain brain, Vec3 near) {
		Vec3 at = fight.floor(near);
		double wide = 3.1, when = 1.6, torn = 4;
		Area area = Area.circle(at.x, at.z, wide);
		brain.mark(area, 32, Net.HARM);
		Rite.send(fight.level, Rite.FALL, null, at, when + torn, at.x, at.y, at.z, wide, when, torn);
		EliasMagic.after(brain, when, () -> {
			fight.blast(brain, area, 24, 0.7);
			fight.sound(at, SoundEvents.GENERIC_EXPLODE.value(), 1.4, 0.5);
			for (int pulse = 1; pulse < 7; pulse++) { // and don't step on it
				brain.after(pulse * 11, () -> fight.strike(brain, area, 5, Vec3.ZERO, NOTHING));
			}
		});
	}

	// ---- Crimson Rupture ----

	private Attack rupture() {
		return magic.cast("rupture", 5.2, brain -> EliasMagic.after(brain, 0.6, () -> {
			double turn = fight.random();
			cracks(brain, fight.floor(brain.mob.position()), 9, turn);
			if (half()) { // the gaps don't stay gaps
				EliasMagic.after(brain, 0.8, () -> cracks(brain, fight.floor(brain.mob.position()), 9, turn + Math.PI / 9));
			}
		}));
	}

	private void cracks(Brain brain, Vec3 from, int many, double turn) {
		double when = 1.5, step = 0.03;
		int joints = 13;
		fight.sound(from, SoundEvents.DEEPSLATE_BREAK, 2, 0.5);
		Map<UUID, Integer> done = new HashMap<>();
		for (double[] crack : Rite.cracks(new java.util.Random(fight.level.getRandom().nextLong()), from, many, turn, joints)) {
			double[] sent = new double[5 + crack.length];
			sent[0] = from.x;
			sent[1] = from.y;
			sent[2] = from.z;
			sent[3] = when;
			sent[4] = step;
			System.arraycopy(crack, 0, sent, 5, crack.length);
			Rite.send(fight.level, Rite.RUPTURE, null, from, when + joints * step + 1.3, sent);
			for (int j = 0; j < joints - 1; j++) {
				double ax = crack[j * 2], az = crack[j * 2 + 1], bx = crack[j * 2 + 2], bz = crack[j * 2 + 3];
				float yaw = (float) Math.toDegrees(Math.atan2(-(bx - ax), bz - az));
				Area piece = Area.lane(ax, az, yaw, 1.3, Math.hypot(bx - ax, bz - az));
				EliasMagic.after(brain, when + j * step, () -> {
					for (ServerPlayer player : brain.inside(piece)) {
						if (done.putIfAbsent(player.getUUID(), 1) == null) {
							fight.harm(brain, player, 21, new Vec3(0, 0.75, 0));
						}
					}
				});
			}
		}
		EliasMagic.after(brain, when, () -> fight.sound(from, SoundEvents.TRIDENT_THUNDER.value(), 1.6, 0.5));
	}

	// ---- The Unbound ----

	/** All of him at once, each on a path of its own. What they drag behind them stays bad for a while. */
	private Attack unbound() {
		return magic.cast("unbound", 8.4, brain -> {
			boolean half = half();
			int many = half ? 7 : 5;
			double takes = 5.2, wide = 13, begins = 1.1;
			Vec3 middle = middle();
			brain.sound(SoundEvents.WARDEN_ROAR, 2, 0.7F);
			EliasMagic.after(brain, begins, () -> {
				Rite.send(fight.level, Rite.UNBOUND, null, middle, takes + 3.6, middle.x, middle.y, middle.z, many, wide, takes, half ? 1 : 0);
				Map<UUID, Integer> trails = new HashMap<>();
				int all = Elias.ticks(takes + 2.8);
				for (int tick = 0; tick <= all; tick++) {
					double now = tick / 20.0;
					int at = tick;
					brain.after(tick + 1, () -> {
						for (int i = 0; i < many; i++) {
							runs(brain, middle, i, many, now - i * 0.12, takes, wide, half, at, trails);
						}
						if (at % 12 == 0 && at < takes * 20) {
							fight.sound(middle, SoundEvents.PHANTOM_SWOOP, 2, 0.5);
						}
					});
				}
				if (half) {
					for (int i = 0; i < many; i++) { // once they stop, and hit whoever is close
						double[] stop = Rite.unbound(i, many, 0.5, wide);
						Area area = Area.circle(middle.x + stop[0], middle.z + stop[1], 3);
						EliasMagic.after(brain, takes / 2 + i * 0.12 - 0.2, () -> brain.mark(area, 16, Net.HARM));
						EliasMagic.after(brain, takes / 2 + i * 0.12 + 0.6, () -> fight.blast(brain, area, 18, 0.6));
					}
				}
			});
		});
	}

	private void runs(Brain brain, Vec3 middle, int which, int many, double now, double takes, double wide, boolean stops, int tick, Map<UUID, Integer> trails) {
		if (now <= 0) {
			return;
		}
		double part = Rite.along(now, takes, stops);
		for (ServerPlayer player : fight.players()) {
			double dx = player.getX() - middle.x, dz = player.getZ() - middle.z;
			double[] at = Rite.unbound(which, many, part, wide);
			if (part < 1 && Math.hypot(dx - at[0], dz - at[1]) < 1.25) {
				fight.harm(brain, player, 22, Spell.away(new Vec3(middle.x + at[0], 0, middle.z + at[1]), player).scale(0.7).add(0, 0.3, 0));
				continue;
			}
			if (tick - trails.getOrDefault(player.getUUID(), -20) < 10 || player.getY() > middle.y + 0.6) {
				continue;
			}
			for (double back = 0.15; back < 1.9; back += 0.15) {
				double was = Rite.along(now - back, takes, stops);
				if (was <= 0) {
					break;
				}
				double[] trail = Rite.unbound(which, many, was, wide);
				if (Math.hypot(dx - trail[0], dz - trail[1]) < 0.8) {
					trails.put(player.getUUID(), tick);
					fight.harm(brain, player, 6, Vec3.ZERO);
					break;
				}
			}
		}
	}

	// ---- Abyssal Grasp ----

	private Attack grasp() {
		return magic.cast("grasp", 6.6, brain -> {
			int many = half() ? 3 : 2;
			List<ServerPlayer> some = fight.some(many);
			Vec3 from = fight.floor(brain.mob.position());
			double runs = 1.4, until = 4.8, gone = half() ? 9 : 6;
			double[] sent = new double[5 + many * 2];
			sent[0] = from.x;
			sent[1] = from.y;
			sent[2] = from.z;
			sent[3] = runs;
			sent[4] = until;
			List<Vec3> pools = new ArrayList<>();
			for (int i = 0; i < many; i++) {
				Vec3 at = i < some.size() ? fight.keep(some.get(i).position()) : fight.around(some.isEmpty() ? from : some.get(0).position(), 6, 10);
				pools.add(at);
				sent[5 + i * 2] = at.x;
				sent[6 + i * 2] = at.z;
			}
			brain.sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.6F, 0.5F);
			Rite.send(fight.level, Rite.SMOKE, null, from, gone, sent);
			for (int i = 0; i < many; i++) {
				Vec3 at = pools.get(i);
				Area area = Area.circle(at.x, at.z, 2.9);
				brain.mark(area, 40, Net.HARM);
				if (fight.shadesLeft(4) > 0) {
					Beasts.Kind kind = i == 0 && half() ? Beasts.ENTANGLED : Beasts.CLUSTER;
					EliasMagic.after(brain, 1.8 + i * 0.25, () -> fight.shade(kind, at, "reach", 48));
				}
				for (int tick = 40; tick < until * 20; tick += 4) {
					brain.after(tick, () -> brain.inside(area).forEach(player -> grab(brain, player, at)));
				}
			}
		});
	}

	private final Map<UUID, Integer> held = new HashMap<>();

	/** They hold on until someone hits them, and whoever they have can do that too. */
	private void grab(Brain brain, ServerPlayer player, Vec3 at) {
		if (Hero.of(player).isSafe() || fight.ticks < held.getOrDefault(player.getUUID(), 0)) {
			return;
		}
		held.put(player.getUUID(), fight.ticks + 90);
		boolean[] free = {false};
		Status.put(player, Status.ROOT, 60, 1, 0, null);
		fight.sound(player.position(), SoundEvents.SCULK_CLICKING, 1.6, 0.5);
		fight.knot(player.position(), 0.004, 60, () -> {
			free[0] = true;
			Status.end(player, Status.ROOT);
		});
		for (int i = 0; i < 6; i++) {
			brain.after(1 + i * 10, () -> {
				if (!free[0] && player.isAlive() && !Downed.is(player)) {
					fight.harm(brain, player, 5, Vec3.ZERO);
					Rite.burst(fight.level, player.position().add(0, 0.6, 0), 0, 14, 1.5, 0.6, 0.2, Rite.DARK, false, 0.4, 0, 0.8, 0.8);
				}
			});
		}
	}

	// ---- Oblivion ----

	/** There's only one way to live through it: something between you and the ball. */
	private Attack oblivion() {
		return new Attack("oblivion", 144, 1, 4).clip("vanish", 0).range(0, 90).onWarn(brain -> {
			brain.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.6F, 0.5F);
			boolean half = half();
			brain.after(8, () -> {
				magic.moves(brain, fight.floor(fight.at(0, 0, 2)));
				((Beast) brain.mob).play("oblivion");
				double side = fight.random() < 0.5 ? -1 : 1;
				Vec3 from = brain.mob.position().add(half ? -side * 3.4 : 0, 5.6, 0), drift = half ? new Vec3(side * 2.2, 0, 0) : Vec3.ZERO;
				double grows = 3;
				brain.after(8, () -> {
					Rite.send(fight.level, Rite.ORB, null, from, grows + 1.2, from.x, from.y, from.z, 2.6, grows, 30, drift.x, drift.z, middle().y);
					brain.sound(SoundEvents.WARDEN_SONIC_CHARGE, 3, 0.4F);
					Net.mark(fight.level, Area.circle(middle().x, middle().z, 26), middle().y, 60, Net.HARM, true);
				});
				for (int beat = 0; beat < 10; beat++) {
					double now = beat * 0.3;
					brain.after(9 + beat * 6, () -> shadows(from.add(drift.scale(now)), beat(now)));
				}
				brain.after(68, () -> {
					Vec3 ball = from.add(drift.scale(grows));
					fight.sound(ball, SoundEvents.WARDEN_SONIC_BOOM, 4, 0.4);
					fight.sound(ball, SoundEvents.GENERIC_EXPLODE.value(), 4, 0.4);
					for (ServerPlayer player : fight.players()) {
						if (!isShaded(ball, player.position())) {
							fight.harm(brain, player, 46, Spell.away(ball, player).scale(1.6).add(0, 0.5, 0));
						}
					}
				});
			});
		});
	}

	private static int beat(double now) {
		return now > 2.6 ? 7 : 6;
	}

	/** The part of the floor that the ball can't see. */
	private void shadows(Vec3 ball, int ticks) {
		for (double[] shelter : SHELTERS) {
			Vec3 at = fight.at(shelter[0], 0, shelter[1]);
			Net.mark(fight.level, Area.lane(at.x, at.z, Elias.yaw(ball, at), shelter[2] * 2 + 0.6, 6), at.y + 0.03, ticks, PALE, false);
		}
	}

	private boolean isShaded(Vec3 ball, Vec3 player) {
		for (double[] shelter : SHELTERS) {
			Vec3 at = fight.at(shelter[0], 0, shelter[1]);
			if (Area.lane(at.x, at.z, Elias.yaw(ball, at), shelter[2] * 2 + 0.6, 6).contains(player.x, player.z, 0.35)) {
				return true;
			}
		}
		return false;
	}

	// ---- Rift of the Damned ----

	private Attack damned() {
		return magic.cast("damned", 6.4, brain -> {
			double[][] tears = {{0, -1, 0.4}, {-1, 0, 1.4}, {0, 1, 2.6}, {1, 0, 3.4}};
			for (double[] tear : tears) {
				EliasMagic.after(brain, tear[2], () -> tear(brain, tear[0], tear[1]));
			}
		});
	}

	/** It opens at the edge, and a wall comes out of it. There's one way through. */
	private void tear(Brain brain, double dx, double dz) {
		Vec3 middle = middle(), from = middle.add(dx * 21, 0, dz * 21);
		float yaw = Elias.yaw(from, middle);
		Vec3 way = Elias.way(yaw);
		double when = 1.5, takes = 1.7, far = 42, gap = (fight.random() - 0.5) * 20, wide = 4;
		double sx = way.z, sz = -way.x; // to its side
		Rite.send(fight.level, Rite.TEAR, null, from, 3, from.x, from.y, from.z, yaw, 5);
		Rite.send(fight.level, Rite.WALL, null, from, when + takes + 0.1, from.x, from.y, from.z, yaw, far, when, takes, 44, gap, wide, middle.x, middle.z, 25);
		fight.sound(from, SoundEvents.PORTAL_TRIGGER, 1, 0.5);
		Vec3 side = from.add(sx * gap, 0, sz * gap);
		Net.mark(fight.level, Area.lane(side.x, side.z, yaw, wide, far), from.y + 0.03, Elias.ticks(when + takes * 0.6), PALE, false);
		if (half()) { // hands, close to where it opened
			Area hands = Area.circle(from.x + way.x * 3, from.z + way.z * 3, 4);
			brain.mark(hands, 24, Net.HARM);
			EliasMagic.after(brain, 1.2, () -> {
				Vec3 at = new Vec3(hands.x(), from.y, hands.z());
				Rite.send(fight.level, Rite.TENDRILS, null, at, 1.6, at.x, at.y + 1.5, at.z, 4);
				brain.inside(hands).forEach(player -> grab(brain, player, at));
			});
		}
		java.util.Set<ServerPlayer> done = new java.util.HashSet<>();
		int all = Elias.ticks(takes);
		EliasMagic.after(brain, when, () -> fight.sound(middle, SoundEvents.WITHER_SHOOT, 1.6, 0.4));
		for (int tick = 0; tick <= all; tick++) {
			double front = far * tick / all;
			brain.after(Elias.ticks(when) + tick, () -> {
				for (ServerPlayer player : fight.players()) {
					double x = player.getX() - from.x, z = player.getZ() - from.z, along = x * way.x + z * way.z, across = x * sx + z * sz;
					if (Math.abs(along - front) < 1.3 && Math.abs(across - gap) > wide / 2 - 0.1 && player.getY() < middle.y + 2.4 && done.add(player)) {
						fight.harm(brain, player, 21, way.scale(1.1).add(0, 0.4, 0));
					}
				}
			});
		}
	}

	// ---- Devouring Silence ----

	private Attack silence() {
		return magic.cast("silence", 7.2, brain -> {
			brain.sound(SoundEvents.WARDEN_HEARTBEAT, 3, 0.4F);
			brain.after(5, () -> fight.players().forEach(player -> player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 125, 0, false, false))));
			for (int i = 0; i < 9; i++) {
				int number = i;
				EliasMagic.after(brain, 1 + i * 0.32, () -> {
					List<ServerPlayer> some = fight.some(1);
					Vec3 at = fight.floor(some.isEmpty() ? middle() : number % 2 == 0 ? some.getFirst().position() : fight.around(some.getFirst().position(), 3, 8));
					Area area = Area.circle(at.x, at.z, 3.2);
					Rite.send(fight.level, Rite.SILENCE, null, at, 2.8, at.x, at.y, at.z, 3.2, 2);
					brain.mark(area, 40, Net.HARM);
					fight.sound(at, SoundEvents.SCULK_CLICKING, 1.4, 0.5);
					EliasMagic.after(brain, 2, () -> {
						fight.strike(brain, area, 20, new Vec3(0, 0.5, 0), NOTHING);
						fight.sound(at, SoundEvents.TRIDENT_THUNDER.value(), 0.8, 0.8);
					});
				});
			}
			if (half()) { // he isn't where he was
				brain.after(30, () -> magic.moves(brain, fight.around(middle(), 4, 14)));
				brain.after(43, () -> ((Beast) brain.mob).play("silence", 2.2));
			}
			EliasMagic.after(brain, 4.5, () -> {
				Vec3 at = fight.floor(brain.mob.position());
				Area area = Area.circle(at.x, at.z, 13);
				brain.mark(area, 28, Net.HARM);
				Rite.send(fight.level, Rite.DISCHARGE, null, at, 2.6, at.x, at.y, at.z, 13, 1.4, 5);
				EliasMagic.after(brain, 1.4, () -> {
					fight.blast(brain, area, 26, 1.2);
					brain.sound(SoundEvents.WARDEN_SONIC_BOOM, 3, 0.5F);
				});
			});
		});
	}

	/** Even now it hurts. */
	private Attack pain() {
		return magic.cast("pain", 4, brain -> {
			brain.sound(SoundEvents.WARDEN_HEARTBEAT, 3, 0.7F);
			Rite.send(fight.level, Rite.TENDRILS, brain.mob, brain.mob.position(), 3.4, 0, 1.4, 0, 2.6);
		});
	}
}
