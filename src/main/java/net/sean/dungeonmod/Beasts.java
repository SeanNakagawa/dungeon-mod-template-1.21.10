package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Who lives in the Overgrown Catacombs, and how each of them fights. An attack here names a move of its model, and the second in
 * that move when it lands, so what you see and what hits you are the same thing. Damage is for level 1.
 */
public final class Beasts {
	/** One kind of monster. Its looks are the names of its models, and every one of it is a random one of those. */
	public static final class Kind {
		public final String id, label;
		public final List<String> looks;
		public final Archetype type;
		public float wide = 1, high = 2, size = 1;
		/** How many blocks it covers in a second of its walk. */
		public float pace = 2.4F;
		String death = "death";
		int deathTicks = 60;
		SoundEvent hurt = SoundEvents.CREAKING_SWAY, dies = SoundEvents.CREAKING_DEATH, steps = SoundEvents.ROOTED_DIRT_STEP;
		Block bits = Blocks.MUDDY_MANGROVE_ROOTS;

		private Kind(String id, String label, Archetype type, String... looks) {
			this.id = id;
			this.label = label;
			this.type = type;
			this.looks = List.of(looks);
			ALL.put(id, this);
			for (String look : looks) {
				BY_LOOK.put(look, this);
			}
		}

		private Kind body(double wide, double high, double size, double pace) {
			this.wide = (float) wide;
			this.high = (float) high;
			this.size = (float) size;
			this.pace = (float) pace;
			return this;
		}

		private Kind dies(double seconds) {
			deathTicks = (int) (seconds * 20);
			return this;
		}

		private Kind made(Block bits, SoundEvent hurt, SoundEvent dies, SoundEvent steps) {
			this.bits = bits;
			this.hurt = hurt;
			this.dies = dies;
			this.steps = steps;
			return this;
		}
	}

	private static final Map<String, Kind> ALL = new LinkedHashMap<>();
	private static final Map<String, Kind> BY_LOOK = new HashMap<>();

	private Beasts() {
	}

	/** Who died last in each group, for the ones who bring them back. */
	private record Dead(Kind kind, String look, Vec3 at, int level, int home) {
	}

	private static final Map<Squad, Dead> DEAD = new java.util.WeakHashMap<>();

	public static Kind of(String look) {
		return BY_LOOK.getOrDefault(look, SPORELING);
	}

	public static Kind byId(String id) {
		return ALL.get(id);
	}

	public static List<Kind> all() {
		return List.copyOf(ALL.values());
	}

	/** Every model there is, for getting them ready. */
	public static Set<String> looks() {
		Set<String> all = new HashSet<>(BY_LOOK.keySet());
		all.addAll(SCENERY);
		return all;
	}

	private static Archetype fights(String label, Archetype.Role role, double health, double defense, double speed, double push, double near, double far, Footwork feet, Archetype.Eyes eyes, double dodge,
			int pause, IntFunction<List<Attack>> attacks) {
		return new Archetype(label, role).body(health, defense, speed, push).stands(near, far, feet).sees(eyes, dodge).fights(pause, attacks);
	}

	private static final Archetype.Eyes CLOSE = new Archetype.Eyes(1, 0.2, 0, 1.6, 0.3, 0), WEAK = new Archetype.Eyes(0.5, 2, 2, 0.3, 0.8, 0), FAR = new Archetype.Eyes(0.6, 0.6, 0.3, 0.6, 0.3, 2.5);
	private static final Footwork STAYS = (foe, target) -> null;

	// ---- Pieces for attacks ----

	/** What else happens to whoever is hit. */
	interface Touch {
		void on(Brain brain, ServerPlayer player);
	}

	private static final Touch NOTHING = (brain, player) -> {
	};

	private static Touch leaves(Status status, double seconds, int stacks, float damage) {
		return (brain, player) -> Status.put(player, status, (int) (seconds * 20), stacks, damage * Formulas.mobDamage(1), null);
	}

	private static int ticks(double seconds) {
		return (int) Math.round(seconds * 20);
	}

	/** A move from the second it starts at, to the one it lands at, to its end. */
	static Attack move(String clip, double from, double lands, double ends) {
		int warn = ticks(lands - from), after = Math.max(4, ticks(ends - lands));
		return new Attack(clip, warn, after * 3 / 5, after / 5).clip(clip, from);
	}

	static Attack move(String clip, double lands, double ends) {
		return move(clip, 0, lands, ends);
	}

	private static void hit(Brain brain, Area area, float damage, double push, Touch touch) {
		for (ServerPlayer player : brain.inside(area)) {
			boolean safe = Hero.of(player).isSafe();
			brain.hurt(player, damage, push < 0 ? brain.mob.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(-push).add(0, 0.25, 0)
					: Spell.away(brain.mob.position(), player).scale(push).add(0, 0.12 + push * 0.25, 0));
			if (!safe) {
				touch.on(brain, player);
			}
		}
	}

	private static Vec3 front(Brain brain, double far) {
		return brain.mob.position().add(brain.ahead().scale(far));
	}

	/** Everyone in front of it. */
	static Attack cone(Attack attack, double degrees, double reach, float damage, double push, Touch touch) {
		return attack.range(0, reach * 0.9).onWarn(brain -> brain.aim = brain.warn(Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, degrees, reach), Net.HARM)).onStrike(brain -> {
			hit(brain, brain.aim, damage, push, touch);
			dust(brain, front(brain, reach * 0.6), reach / 4, 14);
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, 0.7F);
		});
	}

	/** A cone that lands again, this many seconds after the first time. */
	private static Attack again(Attack attack, double degrees, double reach, float damage, double push, double... later) {
		java.util.function.Consumer<Brain> first = attack.onStrike;
		return attack.onStrike(brain -> {
			first.accept(brain);
			for (double when : later) {
				brain.after(Math.max(1, ticks(when) - 9), () -> {
					brain.face();
					Area area = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, degrees, reach);
					brain.mark(area, 9, Net.HARM);
					brain.after(9, () -> {
						hit(brain, area, damage, push, NOTHING);
						brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, 0.6F);
					});
				});
			}
		});
	}

	/** A circle that far in front of it, or around it at 0. */
	static Attack circle(Attack attack, double ahead, double radius, float damage, double push, Touch touch) {
		return attack.range(0, ahead + radius * 0.85).onWarn(brain -> {
			Vec3 at = front(brain, ahead);
			brain.aim = brain.warn(Area.circle(at.x, at.z, radius), Net.HARM);
		}).onStrike(brain -> {
			hit(brain, brain.aim, damage, push, touch);
			slam(brain, new Vec3(brain.aim.x(), brain.y(), brain.aim.z()), radius);
		});
	}

	/** A straight line. */
	static Attack lane(Attack attack, double width, double length, float damage, double push, Touch touch) {
		return attack.range(0, length * 0.95).onWarn(brain -> brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, width, length), Net.HARM)).onStrike(brain -> {
			hit(brain, brain.aim, damage, push, touch);
			for (double far = 1.5; far < length; far += 1.5) {
				dust(brain, front(brain, far), width / 4, 6);
			}
			brain.sound(SoundEvents.MACE_SMASH_GROUND, 1.1F, 0.8F);
		});
	}

	/** Circles under up to this many players, which go off after a while. The move only starts them. */
	static void under(Brain brain, int many, double radius, int warn, float damage, double push, Block bits, Touch touch) {
		List<ServerPlayer> near = new ArrayList<>(brain.players().stream().filter(p -> p.distanceTo(brain.mob) < 26).toList());
		if (near.isEmpty()) {
			return;
		}
		for (int i = 0; i < many; i++) {
			ServerPlayer player = near.get(i % near.size());
			double wide = i < near.size() ? 0 : 3.5;
			at(brain, player.position().add((brain.mob.getRandom().nextDouble() - 0.5) * 2 * wide, 0, (brain.mob.getRandom().nextDouble() - 0.5) * 2 * wide), radius, warn + i / near.size() * 3, damage, push, bits, touch);
		}
	}

	/** One circle, right there. */
	static void at(Brain brain, Vec3 spot, double radius, int warn, float damage, double push, Block bits, Touch touch) {
		Area area = Area.circle(spot.x, spot.z, radius);
		brain.mark(area, warn, Net.HARM);
		brain.after(warn, () -> {
			for (ServerPlayer player : brain.inside(area)) {
				boolean safe = Hero.of(player).isSafe();
				brain.hurt(player, damage, new Vec3(0, push, 0));
				if (!safe) {
					touch.on(brain, player);
				}
			}
			column(brain.level(), new Vec3(spot.x, brain.y(spot.x, spot.z), spot.z), radius, bits);
		});
	}

	/** Bits of something shooting out of the floor. */
	static void column(ServerLevel level, Vec3 at, double radius, Block bits) {
		for (double high = 0.2; high < 2.6; high += 0.4) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bits.defaultBlockState()), at.x, at.y + high, at.z, 5, radius * 0.4 * (1.2 - high / 3), 0.2, radius * 0.4 * (1.2 - high / 3), 0.25);
		}
		level.playSound(null, at.x, at.y, at.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.6F, 0.6F);
	}

	static void dust(Brain brain, Vec3 at, double wide, int many) {
		Block bits = brain.mob instanceof Beast beast ? beast.kind().bits : Blocks.STONE;
		brain.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bits.defaultBlockState()), at.x, at.y + 0.3, at.z, many, wide, 0.25, wide, 0.2);
	}

	static void slam(Brain brain, Vec3 at, double radius) {
		Abilities.groundBurst(brain.level(), at, radius, (int) (radius * 10));
		dust(brain, at, radius / 2, (int) (radius * 12));
		brain.soundAt(at.x, at.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, radius > 3 ? 1.6F : 1, radius > 3 ? 0.6F : 0.9F);
	}

	/** A ring along the floor. Jump over it, or be somewhere else. */
	static void ring(Brain brain, Vec3 from, double start, double most, double speed, float damage, Touch touch) {
		Set<ServerPlayer> done = new HashSet<>();
		int last = (int) Math.ceil((most - start) / speed);
		for (int i = 0; i <= last; i++) {
			double now = start + i * speed;
			int tick = i;
			brain.after(i + 1, () -> {
				for (ServerPlayer player : brain.players()) {
					double far = Math.hypot(player.getX() - from.x, player.getZ() - from.z);
					if (far < now + 0.5 && far > now - speed - 0.4 && player.getY() < from.y + 0.45 && done.add(player)) {
						boolean safe = Hero.of(player).isSafe();
						brain.hurt(player, damage, Spell.away(from, player).scale(0.6).add(0, 0.42, 0));
						if (!safe) {
							touch.on(brain, player);
						}
					}
				}
				if (tick % 2 == 0) {
					int around = (int) Math.min(46, now * 5);
					for (int k = 0; k < around; k++) {
						double turn = k * Math.PI * 2 / around + tick;
						double x = from.x + Math.cos(turn) * now, z = from.z + Math.sin(turn) * now;
						brain.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, brain.level().getBlockState(BlockPos.containing(x, from.y - 0.5, z)).isAir() ? Blocks.COBBLESTONE.defaultBlockState()
								: brain.level().getBlockState(BlockPos.containing(x, from.y - 0.5, z))), x, from.y + 0.15, z, 2, 0.1, 0.05, 0.1, 0.12);
					}
				}
			});
		}
		Spell.ripple(brain.level(), from, most, 0xB8AE90);
	}

	/** Something that stays on the floor for a while. */
	static void pool(Brain brain, Vec3 at, double radius, double seconds, float damage, int color, Status leaves) {
		Area area = Area.circle(at.x, at.z, radius);
		double floor = brain.y(at.x, at.z);
		Net.mark(brain.level(), area, floor, ticks(seconds), Net.HARM, false);
		for (int pulse = 0; pulse < seconds * 2; pulse++) {
			brain.after(1 + pulse * 10, () -> {
				brain.level().sendParticles(new DustParticleOptions(color, 1.8F), at.x, floor + 0.5, at.z, (int) (radius * 7), radius / 2, 0.45, radius / 2, 0);
				for (ServerPlayer player : brain.inside(area)) {
					boolean safe = Hero.of(player).isSafe();
					brain.hurt(player, damage, Vec3.ZERO);
					if (!safe && leaves != null) {
						Status.put(player, leaves, 60, 1, leaves == Status.POISON ? 1 : 0, null);
					}
				}
			});
		}
	}

	/** Goes somewhere in a hop or a run: from this second to that one, and hits whoever is there. */
	static Attack leap(Attack attack, double air, double least, double most, double radius, float damage, Touch touch) {
		int flight = ticks(air);
		Vec3[] to = {Vec3.ZERO};
		return attack.range(least, most).onWarn(brain -> {
			ServerPlayer target = brain.target();
			Vec3 way = target == null ? brain.ahead() : target.position().subtract(brain.mob.position()).multiply(1, 0, 1);
			to[0] = way.normalize().scale(Math.min(most, Math.max(0.5, way.length() - 0.7)));
			Vec3 at = brain.mob.position().add(to[0]);
			brain.aim = Area.circle(at.x, at.z, radius);
			brain.mark(brain.aim, attack.warn + flight, Net.HARM);
			brain.sound(brain.mob instanceof Beast beast ? beast.kind().hurt : SoundEvents.SPIDER_AMBIENT, 1, 0.7F);
		}).onActive((brain, tick) -> {
			if (tick < flight) {
				brain.mob.setDeltaMovement(to[0].x / flight * 1.12, tick == 0 ? 0.3 : brain.mob.getDeltaMovement().y, to[0].z / flight * 1.12);
				brain.mob.needsSync = true;
			} else if (tick == flight) {
				brain.mob.setDeltaMovement(0, brain.mob.getDeltaMovement().y, 0);
				hit(brain, brain.aim, damage, 0.15, touch);
				dust(brain, brain.mob.position(), 0.6, 16);
				brain.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1, 0.7F);
			}
		});
	}

	/** Runs down a lane and takes whoever is in the way with it. */
	static Attack run(Attack attack, double seconds, double width, double length, float damage, double push) {
		int flight = ticks(seconds);
		Set<ServerPlayer> done = new HashSet<>();
		return attack.range(2.5, length).onWarn(brain -> {
			done.clear();
			brain.aim = brain.warn(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, width, length), Net.HARM);
		}).onActive((brain, tick) -> {
			if (tick >= flight) {
				if (tick == flight) {
					brain.mob.setDeltaMovement(0, brain.mob.getDeltaMovement().y, 0);
				}
				return;
			}
			Vec3 way = brain.ahead();
			brain.mob.setDeltaMovement(way.x * length / flight, brain.mob.getDeltaMovement().y, way.z * length / flight);
			brain.mob.needsSync = true;
			dust(brain, brain.mob.position(), 0.6, 5);
			if (tick % 5 == 0) {
				brain.sound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
			}
			Vec3 nose = front(brain, brain.mob.getBbWidth() / 2);
			for (ServerPlayer player : brain.inside(Area.circle(nose.x, nose.z, width / 2 + 0.3))) {
				if (done.add(player)) {
					brain.hurt(player, damage, way.scale(push).add(0, 0.35, 0));
				}
			}
		});
	}

	// ---- Pieces for the big ones ----

	/** A place on the floor, that far to its right and that far in front of it. */
	static Vec3 spot(Brain brain, double right, double ahead) {
		Vec3 way = brain.ahead();
		return brain.mob.position().add(way.x * ahead - way.z * right, 0, way.z * ahead + way.x * right);
	}

	private static double size(Brain brain) {
		return brain.mob.getScale() * (brain.mob instanceof Beast beast ? beast.kind().size : 1);
	}

	/** The move itself says where the body goes. Whatever it runs into stops it. */
	static Attack travels(Attack attack) {
		java.util.function.BiConsumer<Brain, Integer> warning = attack.onWarning, active = attack.onActive;
		return attack.onWarning((brain, tick) -> {
			carry(brain, attack.clip, tick);
			warning.accept(brain, tick);
		}).onActive((brain, tick) -> {
			carry(brain, attack.clip, attack.warn + tick);
			active.accept(brain, tick);
		});
	}

	static void carry(Brain brain, String clip, int tick) {
		Vec3 way = Ways.step(brain.mob instanceof Beast beast ? beast.look() : "", clip, tick, brain.yaw, size(brain));
		brain.mob.setDeltaMovement(way.x, brain.mob.getDeltaMovement().y, way.z);
		brain.mob.needsSync = true;
	}

	/** Shows a line, and hits whoever is in it that many ticks later. */
	static void strip(Brain brain, Vec3 from, Vec3 to, double width, int warn, float damage, Vec3 push, Touch touch, Runnable then) {
		Vec3 way = to.subtract(from);
		Area area = Area.lane(from.x, from.z, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), width, way.horizontalDistance());
		brain.mark(area, warn, Net.HARM);
		brain.after(warn, () -> {
			strike(brain, area, damage, push, touch);
			then.run();
		});
	}

	static void strike(Brain brain, Area area, float damage, Vec3 push, Touch touch) {
		for (ServerPlayer player : brain.inside(area)) {
			boolean safe = Hero.of(player).isSafe();
			brain.hurt(player, damage, push);
			if (!safe) {
				touch.on(brain, player);
			}
		}
	}

	static final Touch BURNS = (brain, player) -> {
		Status.put(player, Status.BURN, 90, 2, 2 * Formulas.mobDamage(1), null);
		brain.level().sendParticles(ParticleTypes.FLAME, player.getX(), player.getY(0.5), player.getZ(), 24, 0.35, 0.6, 0.35, 0.02);
	};

	static void flames(ServerLevel level, Vec3 at, double wide, int many) {
		level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, many, wide, 0.25, wide, 0.03);
		level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, many / 8, wide, 0.1, wide, 0);
	}

	/** Holds someone at a place for a while, with something every ten ticks. Whoever is dodging slips out. */
	static void hold(Brain brain, ServerPlayer player, java.util.function.Supplier<Vec3> where, int ticks, float damage, java.util.function.BooleanSupplier still, Runnable then) {
		if (Hero.of(player).isSafe()) {
			return;
		}
		boolean[] over = {false};
		Status.put(player, Status.STUN, ticks, 1, 0, null);
		for (int i = 0; i <= ticks; i++) {
			int tick = i;
			brain.after(i + 1, () -> {
				if (over[0] || !player.isAlive() || Downed.is(player)) {
					return;
				}
				if (tick == ticks || !still.getAsBoolean()) {
					over[0] = true;
					Status.end(player, Status.STUN);
					then.run();
					return;
				}
				Vec3 way = where.get().subtract(player.position());
				Hero.of(player).push(way.scale(way.length() > 1 ? 0.3 : 0.2));
				Hero.of(player).noFallFor(20);
				if (tick % 10 == 9 && damage > 0) {
					brain.hurt(player, damage, Vec3.ZERO);
				}
			});
		}
	}

	private static boolean near(Brain brain, ServerPlayer player, double far) {
		return player.distanceTo(brain.mob) < far;
	}

	/** Bars nobody gets through while they stand: whoever tries is thrown back to their side. */
	private static void fence(Brain brain, java.util.function.ToDoubleFunction<Vec3> side, java.util.function.Function<Vec3, Vec3> back, int ticks) {
		Map<ServerPlayer, Boolean> sides = new HashMap<>();
		for (int i = 0; i < ticks; i++) {
			brain.after(i + 1, () -> {
				for (ServerPlayer player : brain.players()) {
					double now = side.applyAsDouble(player.position());
					boolean was = sides.computeIfAbsent(player, p -> now > 0);
					if (now > 0 != was || Math.abs(now) < 0.7) {
						Hero.of(player).push(back.apply(player.position()).scale(was ? 0.55 : -0.55).add(0, 0.1, 0));
						if (now > 0 != was && Math.abs(now) > 1.5) {
							sides.put(player, now > 0); // they found a way after all
						}
					}
				}
			});
		}
	}

	private static double nextWide(Brain brain, double wide) {
		return (brain.mob.getRandom().nextDouble() - 0.5) * 2 * wide;
	}

	/** Pools of its light that crawl over the floor. Either they burn you, or they're the only place where the dark doesn't bite. */
	private static void lights(Brain brain, boolean safe) {
		Vec3 middle = brain.mob.position();
		int many = safe ? 3 : 5, ticks = 110;
		double radius = safe ? 2.6 : 2;
		double[] x = new double[many], z = new double[many], turn = new double[many];
		for (int i = 0; i < many; i++) {
			double far = safe ? 3 + i : 2.5 + i, way = i * 2.4 + brain.mob.getRandom().nextDouble();
			x[i] = middle.x + Math.cos(way) * far;
			z[i] = middle.z + Math.sin(way) * far;
			turn[i] = brain.mob.getRandom().nextDouble() * 6.28;
			Net.mark(brain.level(), Area.circle(x[i], z[i], radius), brain.y(), 24, safe ? 0xFFC46B : Net.HARM, !safe);
		}
		for (int now = 0; now < ticks; now += 5) {
			int tick = now;
			brain.after(24 + now, () -> {
				List<Area> pools = new ArrayList<>();
				for (int i = 0; i < many; i++) {
					turn[i] += nextWide(brain, 0.5);
					double back = Math.hypot(x[i] - middle.x, z[i] - middle.z) > 8 ? 1 : 0;
					x[i] += Math.cos(turn[i]) * 0.28 + (middle.x - x[i]) * 0.05 * back;
					z[i] += Math.sin(turn[i]) * 0.28 + (middle.z - z[i]) * 0.05 * back;
					Area pool = Area.circle(x[i], z[i], radius);
					pools.add(pool);
					Net.mark(brain.level(), pool, brain.y(), 6, safe ? 0xFFC46B : 0xFF7A2A, false);
					if (!safe) {
						flames(brain.level(), new Vec3(x[i], brain.y(), z[i]), radius * 0.45, 10);
					} else {
						brain.level().sendParticles(new DustParticleOptions(0xFFC46B, 1.6F), x[i], brain.y() + 0.3, z[i], 8, radius * 0.4, 0.2, radius * 0.4, 0);
					}
				}
				if (tick % 10 != 0) {
					return;
				}
				for (ServerPlayer player : brain.players()) {
					boolean in = pools.stream().anyMatch(pool -> pool.contains(player.getX(), player.getZ(), 0.1));
					if (safe && !in && near(brain, player, 13)) {
						brain.hurt(player, 5, Vec3.ZERO);
						brain.level().sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 0.2, player.getZ(), 8, 0.4, 0.1, 0.4, 0.02);
					} else if (!safe && in && !Hero.of(player).isSafe()) {
						brain.hurt(player, 4, Vec3.ZERO);
						BURNS.on(brain, player);
					}
				}
			});
		}
		if (safe) {
			brain.players().stream().filter(p -> near(brain, p, 14)).forEach(p -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, ticks, 0, false, false)));
		}
	}

	private static final Touch PINNED = leaves(Status.ROOT, 0.8, 1, 0), FLAT = leaves(Status.STUN, 0.9, 1, 0), SLOWED = leaves(Status.SLOW, 2.5, 1, 0), BLEEDS = leaves(Status.BLEED, 4, 2, 2), POISONS = leaves(Status.POISON, 5, 2, 2);

	private static boolean sees(Brain brain) {
		return brain.target() != null && brain.mob.hasLineOfSight(brain.target());
	}

	/** Aims along a thin line that stops following you right before it shoots. */
	private static Attack shot(Attack attack, float damage, net.minecraft.world.item.Item looks, double speed, double size, int color, Touch touch) {
		Vec3[] way = {Vec3.ZERO};
		return attack.range(3, 24).when(Beasts::sees).onWarn(brain -> brain.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.9F, 0.7F)).onWarning((brain, tick) -> {
			ServerPlayer target = brain.target();
			Vec3 eye = brain.mob.position().add(0, Math.min(1.7, brain.mob.getBbHeight() * 0.6), 0).add(brain.ahead().scale(0.6));
			boolean locked = tick > attack.warn - 6;
			if (target != null && !locked) {
				brain.face();
				way[0] = target.getBoundingBox().getCenter().subtract(eye).normalize();
			}
			Vec3 end = brain.level().clip(new ClipContext(eye, eye.add(way[0].scale(26)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, brain.mob)).getLocation();
			Net.line(brain.level(), brain.mob.getId() * 4 + 1, eye, end, locked ? 0.06 : 0.025, (locked ? 0xFF000000 : 0xA0000000) | color, 2);
		}).onStrike(brain -> {
			Vec3 aim = way[0], eye = brain.mob.position().add(0, Math.min(1.7, brain.mob.getBbHeight() * 0.6), 0).add(brain.ahead().scale(0.6));
			brain.sound(SoundEvents.ARROW_SHOOT, 1.2F, 0.6F);
			Bolt.from(brain.mob).at(eye).speed(speed).size(size).range(30).color(color).look(looks, looks == Items.ARROW ? Net.Prop.POINT : Net.Prop.TUMBLE, 0.9).quiet().onHit((player, far) -> {
				boolean safe = Hero.of((ServerPlayer) player).isSafe();
				brain.hurt((ServerPlayer) player, damage, aim.scale(0.3).add(0, 0.1, 0));
				if (!safe) {
					touch.on(brain, (ServerPlayer) player);
				}
			}).fire(aim);
		});
	}

	/** Takes less damage until its move is over. */
	private static Attack guards(Attack attack, double seconds) {
		return attack.onWarn(brain -> {
			if (Foe.of(brain.mob) != null) {
				Foe.of(brain.mob).brace(ticks(seconds));
			}
			brain.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.6F);
		});
	}

	// ---- The ones you meet everywhere ----

	public static final Kind MOSSBOUND = new Kind("mossbound", "Mossbound Skeleton", fights("Bruiser", Archetype.Role.FRONT, 1.1, 10, 0.24, 0.2, 0, 1.9, Footwork.ADVANCE, CLOSE, 0, 20, floor -> List.of(
			cone(move("claw", 0.42, 1.5), 80, 2.6, 13, 0.3, NOTHING).weight(1.6),
			lane(move("whip", 0.8, 2.3), 1.8, 4.6, 20, 0.5, leaves(Status.SLOW, 1.5, 1, 0)).every(70))), "mossbound_b", "mossbound_c")
			.body(0.9, 2.3, 1, 1.9).dies(3.4).made(Blocks.BONE_BLOCK, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH, SoundEvents.MOSS_STEP);

	public static final Kind BRIARHOUND = new Kind("briarhound", "Briarhound", fights("Assassin", Archetype.Role.FLANK, 0.75, 0, 0.35, 0, 0, 1.8, Footwork.FLANK, WEAK, 0.3, 24, floor -> List.of(
			again(cone(move("maul", 0.42, 1.8), 70, 2.8, 6, 0.05, NOTHING), 70, 2.8, 8, 0.7, 0.6).weight(1.3),
			leap(move("pounce", 0.54, 2.0), 0.34, 3, 7, 1.3, 15, PINNED).every(80),
			move("rattle", 0.8, 2.4).range(0, 30).every(320).weight(0.8).when(brain -> friends(brain).size() > 1).onStrike(brain -> {
				brain.sound(SoundEvents.CREAKING_ACTIVATE, 1.8F, 1.5F);
				Spell.ripple(brain.level(), brain.mob.position(), 7, 0xB7C46A);
				friends(brain).forEach(foe -> foe.empower(120));
			}))), "briarhound_a", "briarhound_b", "briarhound_c").body(1.25, 1.5, 1, 4.6).dies(3.4);

	public static final Kind GRAVEBLOOM = new Kind("gravebloom", "Gravebloom", fights("Caster", Archetype.Role.BACK, 1.3, 5, 0, 1, 0, 40, STAYS, FAR, 0, 26, floor -> List.of(
			circle(move("snap", 0.74, 2.6), 1.6, 1.9, 9, 0.1, (brain, player) -> {
				Status.put(player, Status.STUN, 17, 1, 0, null);
				brain.after(9, () -> brain.hurt(player, 7, Vec3.ZERO));
				brain.after(18, () -> brain.hurt(player, 7, Spell.away(brain.mob.position(), player).scale(0.9).add(0, 0.4, 0)));
			}).weight(3),
			move("seeds", 0.9, 2.6).range(3, 17).when(Beasts::sees).onWarn(brain -> brain.sound(SoundEvents.CREAKING_HEART_IDLE, 1.6F, 0.7F)).onStrike(brain -> {
				brain.sound(SoundEvents.LLAMA_SPIT, 1.4F, 0.6F);
				under(brain, 3, 1.4, 14, 15, 0.45, Blocks.SWEET_BERRY_BUSH, BLEEDS);
			}),
			// It folds up, sinks into its grave, and comes up closer to someone.
			move("walk", 1.2, 2.4).range(9, 40).every(120).weight(4).onWarning((brain, tick) -> {
				if (tick > 8) {
					dust(brain, brain.mob.position(), 0.8, 4);
				}
				if (tick == 16) {
					brain.seal(true);
				}
			}).onStrike(brain -> {
				ServerPlayer target = brain.target();
				Foe foe = Foe.of(brain.mob);
				for (int i = 0; target != null && i < 12; i++) {
					double turn = brain.mob.getRandom().nextDouble() * Math.PI * 2;
					Vec3 spot = target.position().add(Math.cos(turn) * 3.5, 0, Math.sin(turn) * 3.5);
					if (foe == null || foe.canStand(spot)) {
						brain.mob.teleportTo(spot.x, brain.y(), spot.z);
						break;
					}
				}
				column(brain.level(), brain.mob.position(), 1.4, Blocks.ROOTED_DIRT);
				brain.after(6, () -> brain.seal(false));
			}))), "gravebloom_a", "gravebloom_b", "gravebloom_c").body(1.9, 1.9, 1, 1).dies(3.8).made(Blocks.PINK_PETALS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	public static final Kind ROTGRUB = new Kind("rotgrub", "Rotgrub", fights("Bruiser", Archetype.Role.FRONT, 1.4, 0, 0.2, 0.4, 0, 2.4, Footwork.ADVANCE, CLOSE, 0, 26, floor -> List.of(
			circle(move("thrash", 0.68, 2), 0, 3, 15, 0.8, NOTHING).weight(1.4),
			cone(move("spew", 0.95, 2.8), 50, 5, 10, 0.1, POISONS).every(110).onStrike(brain -> {
				hit(brain, brain.aim, 10, 0.1, POISONS);
				brain.sound(SoundEvents.PLAYER_BURP, 1.4F, 0.5F);
				for (double far = 1; far < 5; far += 0.6) {
					Vec3 at = front(brain, far);
					brain.level().sendParticles(new DustParticleOptions(0xB9B04A, 2), at.x, at.y + 0.9 - far * 0.12, at.z, 8, 0.12 * far, 0.15, 0.12 * far, 0);
				}
				pool(brain, front(brain, 3.4), 1.7, 4, 3, 0xB9B04A, Status.POISON);
			}),
			// Dives, and comes up under you.
			move("erupt", 1.9, 3.2).range(4, 18).every(150).onWarning((brain, tick) -> {
				ServerPlayer target = brain.target();
				if (tick == 12) {
					brain.seal(true);
					column(brain.level(), brain.mob.position(), 1.4, Blocks.ROOTED_DIRT);
				}
				if (tick == 18) {
					Foe foe = Foe.of(brain.mob);
					if (target != null && (foe == null || foe.canStand(target.position()))) {
						brain.mob.teleportTo(target.getX(), brain.y(), target.getZ());
					}
					brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), 1.7);
					brain.mark(brain.aim, 20, Net.HARM);
				}
				if (tick > 18 && tick % 3 == 0) {
					dust(brain, brain.mob.position(), 0.9, 8);
					brain.sound(SoundEvents.ROOTED_DIRT_BREAK, 1, 0.5F);
				}
			}).onStrike(brain -> {
				brain.seal(false);
				column(brain.level(), brain.mob.position(), 1.7, Blocks.ROOTED_DIRT);
				for (ServerPlayer player : brain.inside(brain.aim)) {
					brain.hurt(player, 18, new Vec3(0, 0.85, 0));
				}
			}))), "rotgrub_a", "rotgrub_b").body(1.4, 1.5, 1, 1.7).dies(3.2).made(Blocks.MUSHROOM_STEM, SoundEvents.SILVERFISH_HURT, SoundEvents.SILVERFISH_DEATH, SoundEvents.HONEY_BLOCK_STEP);

	public static final Kind SPORELING = new Kind("sporeling", "Sporeling", fights("Skirmisher", Archetype.Role.FRONT, 0.35, 0, 0.29, 0, 0, 1.4, Footwork.SURROUND, new Archetype.Eyes(1.6, 0.4, 0.5, 0.4, 0, 0), 0.1, 12, floor -> List.of(
			leap(move("bump", 0.34, 1.2), 0.18, 0, 2.6, 0.9, 6, NOTHING).weight(3),
			move("puff", 0.78, 1.8).range(0, 2.4).every(120).onWarn(brain -> brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 1.9), Net.HARM)).onStrike(brain -> {
				hit(brain, brain.aim, 4, 0.1, leaves(Status.POISON, 4, 1, 1));
				spores(brain.level(), brain.mob.position(), 1.6, 26);
				brain.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 1, 1.2F);
			}))), "sporeling_a", "sporeling_b", "sporeling_c").body(0.8, 0.95, 1, 2.3).dies(1.9).made(Blocks.BROWN_MUSHROOM_BLOCK, SoundEvents.FUNGUS_HIT, SoundEvents.FUNGUS_BREAK, SoundEvents.FUNGUS_STEP);

	public static final Kind BRIARBOUND = new Kind("briarbound", "Briarbound", fights("Bruiser", Archetype.Role.FRONT, 1.6, 20, 0.23, 0.4, 0, 2.2, Footwork.ADVANCE, CLOSE, 0, 24, floor -> List.of(
			again(cone(move("flurry", 0.5, 2.4), 100, 3.4, 11, 0.15, NOTHING), 100, 3.4, 14, 0.6, 0.45, 0.95).weight(1.5),
			lane(move("scrap", 0.85, 2.4), 1.1, 9, 13, 0.1, NOTHING).range(4, 9).every(90).onStrike(brain -> {
				Area line = brain.aim;
				brain.sound(SoundEvents.TRIDENT_THROW.value(), 1, 0.7F);
				Vec3 from = brain.mob.position().add(0, 1.3, 0), to = from.add(brain.ahead().scale(8.5));
				Bolt.from(brain.mob).at(from).speed(1.4).size(0.4).range(9).color(0xD8CFB0).look(Items.BONE, Net.Prop.TUMBLE, 1.4).quiet().onHit((player, far) -> brain.hurt((ServerPlayer) player, 13, Vec3.ZERO)).fire(brain.ahead());
				for (int i = 0; i < 16; i++) {
					double part = i < 7 ? (i + 1) / 7.0 : 1 - (i - 8) / 8.0;
					brain.after(i + 1, () -> Net.line(brain.level(), brain.mob.getId() * 4 + 2, from, from.add(to.subtract(from).scale(Math.max(0.02, part))), 0.09, 0xFF4B392B, 3));
				}
				brain.after(9, () -> hit(brain, line, 8, -0.7, NOTHING)); // on its way back in
			}))), "briarbound_a", "briarbound_b", "briarbound_c").body(1.5, 2.7, 1, 2.1).dies(3.6).made(Blocks.BONE_BLOCK, SoundEvents.CREAKING_SWAY, SoundEvents.SKELETON_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	public static final Kind RELICBEARER = new Kind("relicbearer", "Relicbearer", fights("Bruiser", Archetype.Role.FRONT, 2.4, 45, 0.17, 0.9, 0, 2.6, Footwork.ADVANCE, CLOSE, 0, 30, floor -> List.of(
			circle(move("drop", 1.12, 3.2), 2.1, 2.7, 24, 0.3, FLAT).weight(1.4),
			run(move("shove", 0.85, 2.8), 0.8, 2.6, 6.5, 18, 1.3).every(110),
			guards(move("brace", 0.4, 3.6), 3.2).range(0, 12).every(200).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.8F))),
			"relicbearer_a", "relicbearer_b", "relicbearer_c").body(2, 2.7, 1, 1.5).dies(3.8).made(Blocks.MOSSY_STONE_BRICKS, SoundEvents.STONE_HIT, SoundEvents.DEEPSLATE_BREAK, SoundEvents.STONE_STEP);

	public static final Kind GRAVEHOOK = new Kind("gravehook", "Gravehook", fights("Assassin", Archetype.Role.FLANK, 1.2, 5, 0.25, 0.2, 0, 2.4, Footwork.FLANK, WEAK, 0.1, 26, floor -> List.of(
			cone(move("reap", 0.8, 2.4), 170, 3.9, 13, 0.3, BLEEDS).weight(1.4),
			lane(move("hook", 0.92, 3), 1.3, 9, 9, 0, NOTHING).range(4, 9).every(110).onStrike(brain -> {
				brain.sound(SoundEvents.TRIDENT_THROW.value(), 1.3F, 0.5F);
				brain.inside(brain.aim).stream().min(java.util.Comparator.comparingDouble(p -> p.distanceTo(brain.mob))).ifPresent(player -> {
					if (Hero.of(player).isSafe()) {
						return;
					}
					brain.hurt(player, 9, Vec3.ZERO);
					Status.put(player, Status.SLOW, 30, 1, 0, null);
					brain.sound(SoundEvents.CHAIN_HIT, 1.4F, 0.6F);
					for (int i = 0; i < 9; i++) { // and in you go
						boolean first = i == 0;
						brain.after(4 + i, () -> {
							Vec3 way = brain.mob.position().subtract(player.position()).multiply(1, 0, 1);
							if (way.length() > 2.2 && !Hero.of(player).isSafe()) {
								Hero.of(player).push(way.normalize().scale(Math.min(1, way.length() * 0.18)).add(0, first ? 0.25 : 0.02, 0));
							}
						});
					}
				});
			}))), "gravehook_a", "gravehook_b", "gravehook_c").body(1.5, 2.3, 1, 2.3).dies(3.4).made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.CHAIN_STEP);

	public static final Kind GRAVE_ARCHER = new Kind("grave_archer", "Grave Archer", fights("Ranger", Archetype.Role.BACK, 0.8, 0, 0.25, 0, 7, 14, Footwork.KEEP_AWAY, FAR, 0.2, 30, floor -> List.of(
			shot(move("shot", 1.2, 2.6), 20, Items.ARROW, 2, 0.25, 0xFF5A48, NOTHING).weight(2),
			move("rain", 1, 3.4).range(5, 22).every(140).when(Beasts::sees).onStrike(brain -> {
				brain.sound(SoundEvents.ARROW_SHOOT, 1.4F, 0.5F);
				under(brain, 5, 1.2, 15, 14, 0, Blocks.BONE_BLOCK, NOTHING);
			}),
			cone(move("snap", 0.5, 1.6), 120, 3, 8, 1.1, NOTHING).every(60).weight(5))), "grave_archer_a", "grave_archer_b", "grave_archer_c")
			.body(1.3, 2.4, 1, 2).dies(3).made(Blocks.BONE_BLOCK, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	// ---- The bestiary ----

	public static final Kind OSSUARY_GUARD = new Kind("ossuary_guard", "Ossuary Guard", fights("Bruiser", Archetype.Role.FRONT, 1.7, 30, 0.24, 0.5, 0, 2, Footwork.ADVANCE, CLOSE, 0, 22, floor -> List.of(
			again(cone(move("slash", 0.52, 3.4), 100, 3, 10, 0.1, NOTHING), 100, 3.2, 14, 0.7, 0.56, 1.28).weight(1.6),
			cone(move("bash", 0.62, 2.4), 90, 2.8, 8, 1.3, NOTHING).every(80),
			guards(move("block", 0.2, 3), 2.6).range(0, 9).every(180),
			shot(move("toss", 1.08, 4), 15, Items.SHIELD, 1.1, 0.5, 0xC8D0D8, NOTHING).range(5, 18).every(160))), "ossuary_guard_b", "ossuary_guard_c")
			.body(1, 2.5, 1, 2.2).dies(3.6).made(Blocks.BONE_BLOCK, SoundEvents.SKELETON_HURT, SoundEvents.SKELETON_DEATH, SoundEvents.CHAIN_STEP);

	public static final Kind THORNCRAWLER = new Kind("thorncrawler", "Thorncrawler", fights("Skirmisher", Archetype.Role.FRONT, 0.7, 0, 0.33, 0, 0, 1.8, Footwork.SURROUND, WEAK, 0.25, 18, floor -> List.of(
			again(cone(move("rake", 0.4, 1.9), 100, 2.6, 7, 0.1, NOTHING), 100, 2.6, 8, 0.4, 0.34).weight(1.4),
			leap(move("lunge", 0.62, 2.6), 0.4, 3, 6.5, 1.2, 14, BLEEDS).every(90),
			// Once, when it's nearly dead: it digs in, and comes back healthier.
			move("burrow", 0.75, 5).range(0, 40).weight(50).when(brain -> brain.mob instanceof Beast beast && !beast.once && beast.getHealth() < beast.getMaxHealth() * 0.34F).onWarning((brain, tick) -> dust(brain, brain.mob.position(), 0.7, 8))
					.onStrike(brain -> {
						((Beast) brain.mob).once = true;
						brain.seal(true);
						brain.after(44, () -> {
							brain.seal(false);
							brain.mob.setHealth(brain.mob.getMaxHealth() * 0.7F);
							column(brain.level(), brain.mob.position(), 1.2, Blocks.ROOTED_DIRT);
						});
					}))), "thorncrawler").body(1.3, 1.15, 1, 2.8).dies(2.6).made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH, SoundEvents.SPIDER_STEP);

	public static final Kind CRYPTWEAVER = new Kind("cryptweaver", "Cryptweaver", fights("Assassin", Archetype.Role.FLANK, 1, 5, 0.3, 0.1, 0, 2, Footwork.FLANK, WEAK, 0.2, 24, floor -> List.of(
			cone(move("bite", 0.65, 2.2), 70, 2.9, 12, 0.2, POISONS).weight(1.5),
			shot(move("snare", 1.1, 4.6), 5, Items.COBWEB, 0.95, 0.5, 0xF0F0F0, leaves(Status.ROOT, 2.2, 1, 0)).range(4, 16).every(150),
			// Up to the ceiling, and down again on top of someone.
			move("drop", 1.94, 4).range(4, 16).every(200).onWarning((brain, tick) -> {
				ServerPlayer target = brain.target();
				if (tick == 6) {
					brain.seal(true);
					brain.sound(SoundEvents.SPIDER_AMBIENT, 1.4F, 0.6F);
				}
				if (tick == 14) {
					Foe foe = Foe.of(brain.mob);
					if (target != null && (foe == null || foe.canStand(target.position()))) {
						brain.mob.teleportTo(target.getX(), brain.y(), target.getZ());
					}
					brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), 1.9);
					brain.mark(brain.aim, 25, Net.HARM);
				}
			}).onStrike(brain -> {
				brain.seal(false);
				hit(brain, brain.aim, 18, 0.6, POISONS);
				slam(brain, brain.mob.position(), 1.9);
			}))), "cryptweaver").body(1.8, 1.7, 0.95, 2.6).dies(4.4).made(Blocks.BONE_BLOCK, SoundEvents.SPIDER_HURT, SoundEvents.SPIDER_DEATH, SoundEvents.SPIDER_STEP);

	public static final Kind PALLWALKER = new Kind("pallwalker", "Pallwalker", fights("Bruiser", Archetype.Role.FRONT, 2.3, 30, 0.22, 0.7, 0, 2.4, Footwork.ADVANCE, CLOSE, 0, 26, floor -> List.of(
			circle(move("club", 1.16, 3.8), 0, 3.4, 17, 1, NOTHING).weight(1.4),
			cone(move("shut", 0.9, 6), 60, 3, 6, -0.9, (brain, player) -> { // in you go, and the lid closes
				Status.put(player, Status.STUN, 40, 1, 0, null);
				for (int i = 1; i <= 4; i++) {
					brain.after(i * 10, () -> {
						if (brain.mob.distanceTo(player) < 4) {
							brain.hurt(player, 5, Vec3.ZERO);
						}
					});
				}
				brain.after(44, () -> Hero.of(player).push(brain.ahead().scale(0.9).add(0, 0.35, 0)));
			}).every(180),
			guards(move("closed", 0.3, 5.2), 3.1).range(0, 8).every(240).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.6F).onStrike(brain -> {
				Area area = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 100, 3.4);
				brain.after(48, () -> brain.mark(area, 18, Net.HARM));
				brain.after(66, () -> hit(brain, area, 14, 1.5, NOTHING));
			}))), "pallwalker").body(1.4, 3.3, 1, 1.8).dies(4).made(Blocks.DARK_OAK_PLANKS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.WOOD_STEP);

	public static final Kind MOURNER = new Kind("mourner", "Candle Mourner", fights("Healer", Archetype.Role.HELP, 0.9, 5, 0.22, 0.2, 8, 16, Footwork.HIDE, FAR, 0.1, 34, floor -> List.of(
			cone(move("wail", 1.15, 4), 64, 6.5, 8, 1.2, SLOWED).weight(1.5).every(90),
			// Calls back whoever died last in its room, unless you hurt it enough while it does.
			move("rites", 2.1, 5.2).range(0, 40).every(260).weight(6).when(brain -> last(brain) != null).onWarn(brain -> {
				((Beast) brain.mob).kept = brain.mob.getHealth();
				Dead dead = last(brain);
				if (dead == null) {
					return;
				}
				Net.mark(brain.level(), Area.circle(dead.at.x, dead.at.z, 1.4), brain.y(), 42, 0xFFB43C, false);
				brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.2F, 0.7F);
			}).onWarning((brain, tick) -> {
				Dead dead = last(brain);
				if (dead != null) {
					brain.level().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, dead.at.x, dead.at.y + 0.2, dead.at.z, 2, 0.6, 0.1, 0.6, 0.02);
				}
			}).onStrike(brain -> {
				Dead dead = last(brain);
				if (dead == null || brain.mob.getHealth() < ((Beast) brain.mob).kept - brain.mob.getMaxHealth() * 0.12F) {
					brain.sound(SoundEvents.FIRE_EXTINGUISH, 1.2F, 0.8F);
					return;
				}
				DEAD.remove(Foe.of(brain.mob).squad);
				column(brain.level(), dead.at, 1.2, Blocks.BONE_BLOCK);
				Dungeon.raise(brain.level(), dead.kind, dead.look, dead.at, dead.level, dead.home, 0.45F);
			}),
			// Pinches the light out, and is behind you when it comes back.
			move("snuff", 4, 6).range(3, 18).every(300).onWarning((brain, tick) -> {
				ServerPlayer target = brain.target();
				if (tick == 14) {
					brain.sound(SoundEvents.CANDLE_EXTINGUISH, 2, 0.6F);
					brain.players().stream().filter(p -> p.distanceTo(brain.mob) < 18).forEach(p -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false)));
				}
				if (tick == 48 && target != null) {
					Vec3 back = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2));
					Foe foe = Foe.of(brain.mob);
					if (foe == null || foe.canStand(back)) {
						brain.mob.teleportTo(back.x, brain.y(), back.z);
					}
				}
				if (tick == 66) {
					brain.face();
					brain.aim = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 90, 3);
					brain.mark(brain.aim, 14, Net.HARM);
				}
			}).onStrike(brain -> hit(brain, brain.aim, 14, 0.5, NOTHING)))), "mourner").body(1, 3, 1, 1.6).dies(5)
			.made(Blocks.SOUL_SAND, SoundEvents.VEX_HURT, SoundEvents.VEX_DEATH, SoundEvents.WOOL_STEP);

	public static final Kind VIGIL = new Kind("vigil", "Vigil Statue", fights("Assassin", Archetype.Role.FLANK, 1.5, 35, 0.4, 0.8, 0, 2.2, Footwork.FLANK, WEAK, 0, 18, floor -> List.of(
			lane(move("cleave", 1.25, 4), 1.8, 7, 20, 0.5, FLAT).every(40),
			cone(move("rush", 2.5, 3.36, 5.6), 90, 3.2, 17, 0.6, FLAT).when(brain -> !isWatched(brain.mob)).weight(4),
			cone(move("cracked", 2.9, 3.58, 5), 100, 3.2, 14, 0.8, NOTHING).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() / 2).weight(2))), "vigil")
			.body(1.2, 2.9, 1, 3.6).dies(4.2).made(Blocks.ANDESITE, SoundEvents.STONE_HIT, SoundEvents.STONE_BREAK, SoundEvents.GRINDSTONE_USE);

	public static final Kind GNARLEROT = new Kind("gnarlerot", "Gnarlerot", fights("Bruiser", Archetype.Role.FRONT, 3, 25, 0.18, 0.9, 0, 3, Footwork.ADVANCE, CLOSE, 0, 28, floor -> List.of(
			lane(move("slam", 1.38, 3.6), 3.4, 6.5, 24, 0.4, (brain, player) -> Hero.of(player).push(new Vec3(0, 0.8, 0))).weight(1.3),
			cone(move("sweep", 1.23, 4.4), 145, 5, 18, 0.5, FLAT),
			move("roots", 1.32, 4.4).range(6, 20).every(110).weight(2).onStrike(brain -> under(brain, 3, 1.5, 10, 17, 0.7, Blocks.MUDDY_MANGROVE_ROOTS, NOTHING)))), "gnarlerot")
			.body(2.1, 3.6, 0.8, 1.5).dies(4.6).made(Blocks.DARK_OAK_LOG, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	// ---- Minibosses ----

	public static final Kind MARROWBLOOM = new Kind("marrowbloom", "Marrowbloom", fights("Miniboss", Archetype.Role.FRONT, 1, 20, 0.17, 1, 0, 3.2, Footwork.ADVANCE, CLOSE, 0, 28, floor -> List.of(
			circle(move("slam", 1.6, 4.4), 3.2, 3, 26, 0.5, NOTHING).weight(1.3).onStrike(brain -> {
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				hit(brain, brain.aim, 26, 0.5, NOTHING);
				slam(brain, at, 3);
				ring(brain, at, 3, 10, 0.42, 14, NOTHING);
			}),
			cone(move("briar", 1.4, 4.4), 180, 5.2, 20, 0.9, BLEEDS),
			move("graves", 1.2, 4.6).range(4, 26).every(120).onStrike(brain -> under(brain, 5, 1.6, 18, 18, 0.6, Blocks.BONE_BLOCK, NOTHING)),
			move("spores", 1.8, 6).range(0, 14).every(240).onStrike(brain -> {
				spores(brain.level(), brain.mob.position().add(0, 1, 0), 4.5, 90);
				brain.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2, 0.5F);
				pool(brain, brain.mob.position(), 4.8, 5, 4, 0x9FB04A, Status.POISON);
			}),
			move("harvest", 2.4, 5.4).range(0, 26).every(420).onStrike(brain -> call(brain, 3, "mossbound", 4)))), "marrowbloom")
			.body(2.8, 4.8, 0.82, 1.3).dies(7.4).made(Blocks.BONE_BLOCK, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	public static final Kind DREADRINGER = new Kind("dreadringer", "Dreadringer", fights("Miniboss", Archetype.Role.FRONT, 1, 35, 0.2, 1, 0, 3.4, Footwork.ADVANCE, CLOSE, 0, 26, floor -> List.of(
			move("toll", 1.62, 4.2).range(0, 9).weight(1.2).onWarn(brain -> brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 3.4), Net.HARM)).onStrike(brain -> {
				hit(brain, brain.aim, 24, 0.8, NOTHING);
				slam(brain, brain.mob.position(), 3.4);
				toll(brain, 0.6F);
				ring(brain, brain.mob.position(), 3.4, 12, 0.45, 13, NOTHING);
			}),
			cone(move("chain", 1.3, 4.2), 190, 5.6, 20, 1.3, NOTHING),
			lane(move("slam", 1.42, 3.8), 3, 7, 22, 0.6, FLAT),
			move("squish", 0.7, 5.6).range(0, 8).every(130).onStrike(brain -> {
				for (int i = 0; i < 3; i++) {
					brain.after(i * 26 + 1, () -> {
						ServerPlayer target = brain.target();
						if (target != null && target.distanceTo(brain.mob) < 8) {
							at(brain, target.position(), 1.7, 12, 24, 0, Blocks.DEEPSLATE, FLAT);
						}
					});
				}
			}),
			move("chime", 1.1, 6).range(0, 26).every(260).onStrike(brain -> {
				for (int i = 0; i < 4; i++) {
					brain.after(new int[] {1, 15, 33, 45}[i], () -> {
						toll(brain, 1.1F);
						ring(brain, brain.mob.position(), 1.6, 11, 0.5, 11, NOTHING);
					});
				}
			}),
			// Its last trick, below a third of its health. Get behind something.
			move("final", 3.6, 7).range(0, 40).every(700).weight(20).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.34F).onWarn(brain -> {
				Net.mark(brain.level(), Area.circle(brain.mob.getX(), brain.mob.getZ(), 15), brain.y(), 72, Net.HARM, true);
				brain.players().forEach(player -> Net.tell(player, "notice", "Final Toll|Get behind something|" + 0xFFB43C));
			}).onWarning((brain, tick) -> {
				if (tick % 9 == 0) {
					toll(brain, 0.8F + tick * 0.006F);
				}
			}).onStrike(brain -> {
				toll(brain, 0.4F);
				Spell.ripple(brain.level(), brain.mob.position(), 15, 0xFFB43C);
				for (ServerPlayer player : brain.inside(Area.circle(brain.mob.getX(), brain.mob.getZ(), 15))) {
					if (brain.mob.hasLineOfSight(player)) {
						brain.hurt(player, 44, Spell.away(brain.mob.position(), player).scale(1.6).add(0, 0.5, 0));
					}
				}
			}))), "dreadringer").body(3, 5.4, 0.72, 2).dies(8).made(Blocks.DEEPSLATE_BRICKS, SoundEvents.BELL_BLOCK, SoundEvents.DEEPSLATE_BREAK, SoundEvents.DEEPSLATE_STEP);

	public static final Kind CHOIR = new Kind("choir", "Mycelial Choir", fights("Miniboss", Archetype.Role.BACK, 1, 10, 0, 1, 0, 40, STAYS, FAR, 0, 22, floor -> List.of(
			// Every voice on its own beat, each one a ring from where it stands.
			move("cacophony", 1.2, 6).range(0, 26).weight(1.4).every(120).onStrike(brain -> {
				for (int i = 0; i < 6; i++) {
					double turn = i * 2.4;
					brain.after(1 + i * 13, () -> {
						Vec3 from = brain.mob.position().add(Math.cos(turn) * 1.5, 0, Math.sin(turn) * 1.5);
						brain.sound(List.of(SoundEvents.GHAST_SCREAM, SoundEvents.VEX_CHARGE, SoundEvents.ALLAY_HURT).get(brain.mob.getRandom().nextInt(3)), 0.9F, 0.5F + brain.mob.getRandom().nextFloat() * 0.9F);
						ring(brain, from, 1, 10, 0.4, 10, NOTHING);
					});
				}
			}),
			move("spores_flip", 1.8, 6).range(0, 14).every(200).onStrike(brain -> {
				brain.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2, 0.6F);
				for (int i = 0; i < 3; i++) {
					double turn = brain.mob.getRandom().nextDouble() * 6.28;
					Vec3 at = brain.mob.position().add(Math.cos(turn) * 3.4, 0, Math.sin(turn) * 3.4);
					spores(brain.level(), at.add(0, 1, 0), 2.4, 40);
					pool(brain, at, 2.7, 6, 4, 0xA59D5C, Status.POISON);
				}
			}),
			lane(move("tether_single", 2.2, 5), 2, 8.5, 20, -1, SLOWED).weight(1.5),
			move("bloom_drag", 3.7, 8).range(0, 20).every(300).onWarn(brain -> brain.sound(SoundEvents.WARDEN_AGITATED, 1.6F, 0.6F)).onStrike(brain -> {
				Vec3 way = brain.target() == null ? new Vec3(0, 0, 1) : Spell.away(brain.mob.position(), brain.target());
				for (int i = -1; i <= 1; i++) {
					Vec3 at = brain.mob.position().add(way.yRot(i * 0.75F).scale(5));
					at(brain, at, 2.4, 14, 22, 0.5, Blocks.BROWN_MUSHROOM_BLOCK, POISONS);
				}
			}),
			move("growth_far", 2.8, 6.5).range(0, 26).every(340).onStrike(brain -> call(brain, 4, "sporeling", 4)))), "choir_a", "choir_b", "choir_c")
			.body(2.8, 3.6, 1.25, 1).dies(10).made(Blocks.MUSHROOM_STEM, SoundEvents.FUNGUS_HIT, SoundEvents.GHAST_DEATH, SoundEvents.FUNGUS_STEP);

	public static final Kind HEADSMAN = new Kind("headsman", "Headsman", fights("Miniboss", Archetype.Role.FRONT, 1.1, 30, 0.18, 1, 0, 3.4, Footwork.ADVANCE, CLOSE, 0, 28, floor -> List.of(
			// It holds the axe up longer than you'd like. If it hits nobody, the blade is stuck.
			move("sentence_hit", 2.5, 5).range(0, 6).weight(1.5).onWarn(brain -> brain.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.5F)).onWarning((brain, tick) -> {
				if (tick < 22) {
					brain.face();
				} else if (tick == 22) {
					brain.aim = Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 1.9, 5.8);
					brain.mark(brain.aim, 28, Net.HARM);
				}
			}).onStrike(brain -> {
				boolean any = !brain.inside(brain.aim).isEmpty();
				hit(brain, brain.aim, 34, 0.7, BLEEDS);
				slam(brain, front(brain, 4.4), 2);
				if (!any && brain.mob instanceof Beast beast) {
					beast.play("sentence_miss", 2.5);
					Status.put(beast, Status.EXPOSED, 60, 1, 0, null);
				}
			}),
			circle(move("cleave", 1.97, 4.2), 0, 5.4, 24, 1.2, BLEEDS).onStrike(brain -> {
				for (ServerPlayer player : brain.inside(brain.aim)) {
					if (player.getY() < brain.y() + 0.9 && player.distanceTo(brain.mob) > 1.6) { // over it, or right against its body
						brain.hurt(player, 24, Spell.away(brain.mob.position(), player).scale(1.2).add(0, 0.4, 0));
					}
				}
				brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
			}),
			travels(lane(move("drag", 0.8, 4), 2.6, 9.5, 0, 0, NOTHING).range(4, 10).every(120)).onStrike(brain -> {
				Vec3 from = brain.mob.position();
				brain.sound(SoundEvents.GRINDSTONE_USE, 1.6F, 0.6F);
				for (int i = 0; i < 6; i++) { // the groove it leaves stays sharp
					Vec3 at = from.add(brain.ahead().scale(1 + i * 1.4));
					brain.after(6 + i * 4, () -> {
						dust(brain, at, 0.4, 14);
						pool(brain, at, 0.9, 3.5, 4, 0x8A8378, Status.BLEED);
					});
				}
				brain.after(29, () -> {
					Area end = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 90, 5);
					hit(brain, end, 26, 0.9, BLEEDS);
					slam(brain, front(brain, 3), 2);
				});
			}),
			circle(move("prop", 1.25, 3.6), 2, 1.7, 16, 0, NOTHING).weight(1.2).onStrike(brain -> {
				slam(brain, front(brain, 2), 1.6);
				Status.put(brain.mob, Status.EXPOSED, 40, 1, 0, null);
				for (ServerPlayer player : brain.inside(brain.aim)) {
					Vec3 at = player.position();
					brain.hurt(player, 14, Vec3.ZERO);
					hold(brain, player, () -> at, 26, 5, () -> true, () -> {
					});
				}
			}),
			circle(move("blockdrop", 1.55, 3.8), 2.6, 2, 28, 0.3, FLAT).every(110).onStrike(brain -> {
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				hit(brain, brain.aim, 28, 0.3, FLAT);
				slam(brain, at, 3.2);
				ring(brain, at, 2, 10, 0.42, 15, NOTHING);
			}))), "headsman_c").body(3, 5.6, 0.9, 1.15).dies(5.4).made(Blocks.CHISELED_STONE_BRICKS, SoundEvents.CREAKING_SWAY, SoundEvents.DEEPSLATE_BREAK, SoundEvents.GRINDSTONE_USE);

	public static final Kind PROCESSION = new Kind("procession", "Lantern Procession", fights("Miniboss", Archetype.Role.FRONT, 1, 10, 0.2, 1, 0, 4.4, Footwork.ADVANCE, CLOSE, 0, 24, floor -> List.of(
			// Five low waves, one from each lantern. There are gaps between them.
			move("swing", 1.35, 4.2).range(0, 9).weight(1.4).onWarn(brain -> brain.sound(SoundEvents.LANTERN_HIT, 1.6F, 0.6F)).onStrike(brain -> {
				float yaw = brain.yaw;
				for (int i = 0; i < 5; i++) {
					double turn = Math.toRadians(-44 + (i * 2 % 5) * 22);
					brain.after(1 + i * 5, () -> {
						Vec3 way = brain.ahead().yRot((float) turn), from = brain.mob.position().add(way.scale(1.2));
						strip(brain, from, from.add(way.scale(8)), 1.3, 8, 13, way.scale(0.4), BURNS, () -> {
							Grow.FLAME.to(brain.level(), from.add(0, 0.4, 0), from.add(way.scale(8)).add(0, 0.4, 0), 0.7, 0.5);
							for (double far = 0.5; far < 8; far += 0.8) {
								flames(brain.level(), from.add(way.scale(far)), 0.25, 5);
							}
							brain.sound(SoundEvents.FIRECHARGE_USE, 0.9F, 0.8F);
						});
					});
				}
			}),
			// Arms that are far too long come out of the biggest one.
			lane(move("hand", 1.3, 4.6), 1.2, 7.5, 8, 0, NOTHING).range(2, 7.5).every(120).onStrike(brain -> brain.inside(brain.aim).stream().min(java.util.Comparator.comparingDouble(p -> p.distanceTo(brain.mob))).ifPresent(player -> {
				brain.sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.2F, 0.6F);
				Grow.ARM.to(brain.level(), brain.mob.position().add(0, 2.2, 0), player.position().add(0, 1.2, 0), 0.16, 1);
				hold(brain, player, () -> front(brain, 2), 30, 5, () -> true, () -> Hero.of(player).push(brain.ahead().scale(0.8).add(0, 0.3, 0)));
			})),
			// One lets go, runs at someone, and bursts.
			move("loose", 2.1, 5.6).range(3, 14).every(130).onWarning((brain, tick) -> {
				ServerPlayer target = brain.target();
				if (tick == 24 && target != null) {
					brain.aim = Area.circle(target.getX(), target.getZ(), 2.4);
					brain.mark(brain.aim, 18, Net.HARM);
				}
			}).onStrike(brain -> {
				if (brain.aim == null) {
					return;
				}
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				hit(brain, brain.aim, 20, 0.6, BURNS);
				flames(brain.level(), at, 1.1, 70);
				brain.soundAt(at.x, at.z, SoundEvents.GENERIC_EXPLODE.value(), 1, 1.3F);
			}),
			move("pools_a", 0.6, 5).range(0, 26).every(260).onStrike(brain -> lights(brain, false)),
			move("pools_b", 0.6, 5).range(0, 26).every(420).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.7F).onStrike(brain -> {
				brain.players().forEach(player -> Net.tell(player, "notice", "Stay in the light|The dark bites|" + 0xFFC46B));
				lights(brain, true);
			}),
			lane(move("line", 2.4, 5.2), 1.5, 15, 30, 0.8, BURNS).range(3, 15).every(150).onStrike(brain -> {
				hit(brain, brain.aim, 30, 0.8, BURNS);
				Vec3 from = front(brain, 2.5).add(0, 1.2, 0);
				Grow.FLAME.to(brain.level(), from, front(brain, 15).add(0, 1.2, 0), 1.1, 0.8);
				for (double far = 2; far < 15; far += 0.7) {
					flames(brain.level(), front(brain, far).add(0, 0.6, 0), 0.4, 7);
				}
				brain.sound(SoundEvents.BLAZE_SHOOT, 1.8F, 0.5F);
			}),
			// The room goes black, and all you have is the lights sliding by.
			move("dark", 3.4, 6).range(3, 22).every(360).weight(1.2).onWarning((brain, tick) -> {
				ServerPlayer target = brain.target();
				if (tick == 10) {
					brain.sound(SoundEvents.CANDLE_EXTINGUISH, 2, 0.5F);
					brain.players().stream().filter(p -> near(brain, p, 24)).forEach(p -> p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 74, 0, false, false)));
				}
				if (tick >= 20 && tick < 66) {
					brain.face();
					double far = target == null ? 0 : Math.max(0, target.distanceTo(brain.mob) - 2.6);
					Vec3 way = brain.ahead().scale(Math.min(0.34, far * 0.12));
					brain.mob.setDeltaMovement(way.x, brain.mob.getDeltaMovement().y, way.z);
					brain.mob.needsSync = true;
					if (tick % 9 == 0) {
						brain.sound(SoundEvents.BONE_BLOCK_STEP, 1.6F, 0.7F);
					}
				}
				if (tick == 54) {
					brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), 4.4);
					brain.mark(brain.aim, 14, Net.HARM);
				}
			}).onStrike(brain -> {
				brain.aim = Area.circle(brain.mob.getX(), brain.mob.getZ(), 4.4);
				hit(brain, brain.aim, 26, 0.9, BURNS);
				flames(brain.level(), brain.mob.position(), 2, 90);
				slam(brain, brain.mob.position(), 3);
			}))), "procession_a").body(2.6, 4, 0.9, 1.15).dies(6).made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.LANTERN_HIT, SoundEvents.CREAKING_DEATH, SoundEvents.BONE_BLOCK_STEP);

	public static final Kind PALLBEARER = new Kind("pallbearer", "Pallbearer", fights("Miniboss", Archetype.Role.FRONT, 1.2, 35, 0.17, 1, 0, 3.6, Footwork.ADVANCE, CLOSE, 0, 28, floor -> List.of(
			// It can't turn while it hauls. Whatever is in the way stops it cold.
			travels(lane(move("haul", 1.05, 4.2), 3.4, 11.5, 0, 0, NOTHING).range(4, 12).every(120)).onStrike(brain -> brain.counter = 0).onActive(new java.util.function.BiConsumer<Brain, Integer>() {
				@Override
				public void accept(Brain brain, Integer tick) {
					if (tick > 28 || brain.counter < 0) {
						return;
					}
					carry(brain, "haul", 21 + tick);
					Vec3 nose = front(brain, 1.8);
					for (ServerPlayer player : brain.inside(Area.circle(nose.x, nose.z, 2.4))) {
						if ((brain.counter & 1 << player.getId() % 30) == 0) {
							brain.counter |= 1 << player.getId() % 30;
							brain.hurt(player, 28, brain.ahead().scale(1.4).add(0, 0.5, 0));
						}
					}
					if (tick % 3 == 0) {
						dust(brain, brain.mob.position(), 1.2, 16);
						brain.sound(SoundEvents.GRINDSTONE_USE, 1.2F, 0.4F);
					}
					if (tick > 6 && brain.mob.horizontalCollision) {
						brain.counter = -1;
						slam(brain, nose, 2.6);
						Status.put(brain.mob, Status.EXPOSED, 70, 1, 0, null);
					}
				}
			}),
			move("slam", 1.7, 3.8).range(0, 5).weight(1.5).onWarn(brain -> {
				Vec3 at = spot(brain, 1.9, 0.4);
				brain.aim = brain.warn(Area.circle(at.x, at.z, 2.9), Net.HARM);
			}).onStrike(brain -> {
				hit(brain, brain.aim, 26, 0.7, FLAT);
				slam(brain, new Vec3(brain.aim.x(), brain.y(), brain.aim.z()), 2.9);
			}),
			// All of it falls over to one side. Then its limbs are in the air for a while.
			travels(move("roll", 1.75, 5.6).range(0, 7).every(200).onWarn(brain -> {
				Vec3 from = spot(brain, -4.3, 3.6), to = spot(brain, -4.3, -3.6);
				brain.aim = brain.warn(Area.lane(from.x, from.z, brain.yaw + 180, 4.8, from.distanceTo(to)), Net.HARM);
			}).onStrike(brain -> {
				hit(brain, brain.aim, 34, 0.9, FLAT);
				slam(brain, spot(brain, -4.3, 0), 4);
				Status.put(brain.mob, Status.EXPOSED, 48, 1, 0, null);
			})),
			// Roots shoot out along the floor in every direction, and come back with whoever they found.
			move("grab", 1.35, 4.6).range(0, 8).every(170).onWarn(brain -> brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 6.6), Net.HARM)).onStrike(brain -> {
				Vec3 middle = brain.mob.position().add(0, 0.3, 0);
				for (int i = 0; i < 13; i++) {
					double turn = i * Math.PI * 2 / 13;
					Grow.SPIKE.to(brain.level(), middle, middle.add(Math.cos(turn) * 6.4, -0.1, Math.sin(turn) * 6.4), 0.22, 1.5);
				}
				brain.sound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5F);
				for (ServerPlayer player : brain.inside(brain.aim)) {
					if (player.getY() < brain.y() + 0.5) {
						brain.hurt(player, 10, Vec3.ZERO);
						hold(brain, player, () -> brain.mob.position().add(brain.ahead().scale(1.6)), 32, 5, () -> true, () -> Hero.of(player).push(Spell.away(brain.mob.position(), player).scale(0.9).add(0, 0.4, 0)));
					}
				}
			}),
			// The lid grinds up. Everything inside takes a lot more while it's open.
			cone(move("lid", 1.9, 5.4), 85, 7.2, 24, 0.7, BLEEDS).every(190).onStrike(brain -> {
				Status.put(brain.mob, Status.EXPOSED, 66, 1, 0, null);
				brain.sound(SoundEvents.CREAKING_ACTIVATE, 2, 0.5F);
				for (int i = 0; i < 3; i++) {
					brain.after(1 + i * 12, () -> {
						hit(brain, brain.aim, 13, 0.4, BLEEDS);
						dust(brain, front(brain, 4.5), 1.6, 40);
						brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
					});
				}
			}))), "pallbearer_a", "pallbearer_c").body(3.4, 4, 0.9, 1).dies(6).made(Blocks.MOSSY_STONE_BRICKS, SoundEvents.DEEPSLATE_HIT, SoundEvents.DEEPSLATE_BREAK, SoundEvents.DEEPSLATE_STEP);

	public static final Kind GATEKEEPER = new Kind("gatekeeper", "Gatekeeper", fights("Miniboss", Archetype.Role.FRONT, 1.1, 45, 0.19, 1, 0, 3.6, Footwork.ADVANCE, CLOSE, 0, 26, floor -> List.of(
			// It opens, walks over you, and closes. Hitting it hard enough opens the lock.
			travels(lane(move("shut", 1.9, 4.8), 2.6, 6, 14, 0, NOTHING).range(1, 6).every(150)).onStrike(brain -> {
				float health = brain.mob.getHealth();
				brain.sound(SoundEvents.IRON_DOOR_CLOSE, 2, 0.5F);
				brain.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.6F);
				for (ServerPlayer player : brain.inside(Area.circle(front(brain, 0.3).x, front(brain, 0.3).z, 3))) {
					brain.hurt(player, 12, Vec3.ZERO);
					hold(brain, player, () -> front(brain, 1), 40, 7, () -> brain.mob.getHealth() > health - brain.mob.getMaxHealth() * 0.05F, () -> Hero.of(player).push(brain.ahead().scale(1).add(0, 0.35, 0)));
				}
			}),
			// Bars come up and cut the room in two.
			move("bar_a", 1.5, 5.6).range(0, 14).every(280).onWarn(brain -> {
				Vec3 from = spot(brain, -9, 3.6);
				brain.aim = brain.warn(Area.lane(from.x, from.z, brain.yaw + 90, 0.8, 18), Net.HARM);
			}).onStrike(brain -> {
				Vec3 from = spot(brain, -9, 3.6), to = spot(brain, 9, 3.6), middle = spot(brain, 0, 3.6), way = brain.ahead();
				hit(brain, brain.aim, 16, 0.8, NOTHING);
				Grow.BARS.to(brain.level(), from, to, 3.4, 4.6);
				brain.sound(SoundEvents.IRON_DOOR_CLOSE, 2, 0.6F);
				fence(brain, at -> at.subtract(middle).dot(way), at -> way, 84);
			}),
			// Or in a ring, with one of you on the inside.
			move("bar_b", 1.5, 5.6).range(0, 5.5).every(340).onWarn(brain -> brain.warn(Area.ring(brain.mob.getX(), brain.mob.getZ(), 5.4, 6.2), Net.HARM)).onStrike(brain -> {
				Vec3 middle = brain.mob.position();
				for (int i = 0; i < 12; i++) {
					double a = i * Math.PI / 6, b = a + Math.PI / 6;
					Grow.BARS.to(brain.level(), middle.add(Math.cos(a) * 5.8, 0, Math.sin(a) * 5.8), middle.add(Math.cos(b) * 5.8, 0, Math.sin(b) * 5.8), 3.2, 4.6);
				}
				brain.sound(SoundEvents.IRON_DOOR_CLOSE, 2, 0.5F);
				fence(brain, at -> at.subtract(middle).horizontalDistance() - 5.8, at -> at.subtract(middle).multiply(1, 0, 1).normalize(), 84);
			}),
			// Low first, so jump. Then at head height, so don't.
			move("chain", 1.6, 4.6).range(0, 7).weight(1.3).every(80).onWarn(brain -> brain.aim = brain.warn(Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 220, 7.4), Net.HARM)).onStrike(brain -> {
				Area area = brain.aim;
				chain(brain, area, true);
				brain.after(2, () -> brain.mark(area, 16, Net.HARM));
				brain.after(18, () -> chain(brain, area, false));
			}),
			guards(move("block", 0.4, 5), 3.8).range(0, 10).every(260).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.85F),
			circle(move("slam", 1.6, 5), 2.6, 3.4, 32, 0.6, FLAT).every(110).onStrike(brain -> {
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				hit(brain, brain.aim, 32, 0.6, FLAT);
				slam(brain, at, 3.4);
				Status.put(brain.mob, Status.EXPOSED, 48, 1, 0, null);
			}),
			// Hooks you like a fish and throws you over its back.
			circle(move("throw", 1.1, 3.8), 2.4, 1.7, 8, 0, NOTHING).every(90).onStrike(brain -> brain.inside(brain.aim).stream().findFirst().ifPresent(player -> {
				Vec3 back = brain.ahead().scale(-1.7).add(0, 0.75, 0);
				brain.hurt(player, 10, Vec3.ZERO);
				hold(brain, player, () -> front(brain, 1.4).add(0, 2.4, 0), 14, 0, () -> true, () -> {
					Hero.of(player).push(back);
					brain.after(14, () -> brain.hurt(player, 12, Vec3.ZERO));
				});
			})))), "gatekeeper_a", "gatekeeper_c").body(3.4, 3.8, 0.85, 1.35).dies(6).made(Blocks.IRON_BARS, SoundEvents.ANVIL_LAND, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.CHAIN_STEP);

	private static void chain(Brain brain, Area area, boolean low) {
		brain.sound(SoundEvents.CHAIN_HIT, 2, low ? 0.5F : 0.8F);
		brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
		for (ServerPlayer player : brain.inside(area)) {
			double feet = player.getY() - brain.y();
			if (low ? feet < 0.45 : feet > 0.2 || !player.isShiftKeyDown() && feet + player.getBbHeight() > 1.7) {
				brain.hurt(player, 17, Spell.away(brain.mob.position(), player).scale(0.8).add(0, 0.3, 0));
			}
		}
	}

	// ---- The Seven Sins. They live under floor 10, and nothing kills them as long as someone sits on that throne ----

	private static Kind sin(String id, String label, Archetype.Role role, double health, double speed, double near, Footwork feet, int pause, IntFunction<List<Attack>> attacks) {
		return new Kind(id, label, fights("Sin", role, health, 15, speed, 1, 0, near, feet, CLOSE, 0, pause, attacks), id);
	}

	private static final double SIN = 0.82;

	public static final Kind PRIDE = sin("pride", "Pride", Archetype.Role.FRONT, 2, 0.19, 3, Footwork.ADVANCE, 30, floor -> List.of(
			circle(move("a1", 1.5, 4), 0, 4.1, 16, 1.7, NOTHING).every(70),
			cone(move("a2", 1.35, 3.8), 150, 3.9, 21, 0.4, FLAT).weight(1.3))).body(2, 4.3, SIN, 1.13 * SIN).dies(3).made(Blocks.CHISELED_STONE_BRICKS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.DEEPSLATE_STEP);

	public static final Kind WRATH = sin("wrath", "Wrath", Archetype.Role.FLANK, 1.5, 0.33, 2, Footwork.SURROUND, 16, floor -> List.of(
			travels(lane(move("a1", 1.4, 3.6), 2.2, 12, 0, 0, NOTHING).range(3, 13).every(70)).onStrike(brain -> brain.counter = 0).onActive((brain, tick) -> {
				carry(brain, "a1", 28 + tick);
				Vec3 nose = front(brain, 1.6);
				for (ServerPlayer player : tick < 18 ? brain.inside(Area.circle(nose.x, nose.z, 1.7)) : List.<ServerPlayer>of()) {
					if ((brain.counter & 1 << player.getId() % 30) == 0) {
						brain.counter |= 1 << player.getId() % 30;
						brain.hurt(player, 22, brain.ahead().scale(1.3).add(0, 0.5, 0));
					}
				}
				if (tick < 18) {
					dust(brain, brain.mob.position(), 0.6, 10);
				}
			}),
			circle(move("a2", 1.2, 3.4), 0, 3.4, 15, 0.4, BLEEDS).onStrike(brain -> {
				hit(brain, brain.aim, 15, 0.4, BLEEDS);
				brain.sound(SoundEvents.TRIDENT_HIT, 1.4F, 0.7F);
				for (int i = 0; i < 6; i++) {
					double turn = i * Math.PI / 3;
					Grow.SPIKE.to(brain.level(), brain.mob.position().add(0, 1.6, 0), brain.mob.position().add(Math.cos(turn) * 3.2, 0, Math.sin(turn) * 3.2), 0.12, 0.8);
				}
			}))).body(2.2, 3, SIN, 4 * SIN).dies(3).made(Blocks.BONE_BLOCK, SoundEvents.RAVAGER_HURT, SoundEvents.RAVAGER_DEATH, SoundEvents.RAVAGER_STEP);

	public static final Kind GREED = sin("greed", "Greed", Archetype.Role.FRONT, 1.7, 0.21, 5, Footwork.ADVANCE, 26, floor -> List.of(
			lane(move("a1", 1.2, 4.2), 1.9, 6.4, 13, -0.9, SLOWED).weight(1.3).onStrike(brain -> {
				hit(brain, brain.aim, 13, -1.1, SLOWED);
				brain.sound(SoundEvents.CHAIN_HIT, 1.3F, 0.7F);
			}),
			cone(move("a2", 1.45, 3.8), 58, 9, 0, 0, NOTHING).range(3, 12).every(80).onStrike(brain -> {
				brain.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.7F);
				Vec3 from = front(brain, 1.4).add(0, 1.8, 0);
				for (int i = 0; i < 9; i++) {
					ServerPlayer target = brain.target(); // two of them go right at you, the rest wherever they like
					Vec3 way = i < 2 && target != null ? target.getBoundingBox().getCenter().subtract(from).normalize()
							: brain.ahead().yRot((float) nextWide(brain, 0.45)).add(0, nextWide(brain, 0.06) - 0.06, 0).normalize();
					Bolt.from(brain.mob).at(from).speed(0.9 + i * 0.03).size(0.3).range(14).color(0xE0B94F).look(Items.GOLD_NUGGET, Net.Prop.TUMBLE, 1.1).quiet().onHit((player, far) -> brain.hurt((ServerPlayer) player, 8, Vec3.ZERO)).fire(way);
				}
			}))).body(2.2, 2.8, SIN, 1.63 * SIN).dies(3).made(Blocks.GOLD_BLOCK, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.CHAIN_STEP);

	/** It uses whatever hurt it last. */
	public static final Kind ENVY = sin("envy", "Envy", Archetype.Role.FLANK, 1.1, 0.27, 2, Footwork.FLANK, 20, floor -> List.of(
			travels(move("a1_a", 0.9, 4.4)).range(0, 4).weight(1.4).onStrike(brain -> {
				for (int i = 0; i < 3; i++) { // your own three swings
					brain.after(1 + i * 14, () -> {
						Area area = Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 100, 2.9);
						brain.mark(area, 9, Net.HARM);
						brain.after(9, () -> {
							hit(brain, area, 9, 0.35, NOTHING);
							brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1);
						});
					});
				}
			}),
			shot(move("a1_b", 2.5, 4.4), 17, Items.ARROW, 1.9, 0.25, 0x7BE07A, NOTHING).range(4, 26),
			travels(move("a2", 3.3, 4.6).range(3, 8).every(120).onWarning((brain, tick) -> {
				if (tick == 56) { // it doesn't stop when you do
					brain.face();
					Vec3 at = front(brain, 1.4);
					brain.aim = Area.circle(at.x, at.z, 2.2);
					brain.mark(brain.aim, 10, Net.HARM);
				}
			}).onStrike(brain -> {
				hit(brain, brain.aim, 19, 0.6, NOTHING);
				brain.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.2F, 0.8F);
			})))).body(0.9, 2.8, SIN, 2.13 * SIN).dies(3).made(Blocks.MOSS_BLOCK, SoundEvents.PLAYER_HURT, SoundEvents.PLAYER_DEATH, SoundEvents.ROOTED_DIRT_STEP);

	public static final Kind SLOTH = sin("sloth", "Sloth", Archetype.Role.BACK, 2.8, 0.09, 9, Footwork.ADVANCE, 50, floor -> List.of(
			cone(move("a1", 1.7, 6), 70, 7, 6, 0, leaves(Status.SLOW, 4, 1, 0)).range(0, 12).onStrike(brain -> {
				hit(brain, brain.aim, 6, 0, leaves(Status.SLOW, 4, 1, 0));
				brain.sound(SoundEvents.SNIFFER_IDLE, 2, 0.4F);
				spores(brain.level(), front(brain, 4), 4, 70);
				pool(brain, front(brain, 4), 2.6, 9, 2, 0x8F9A6A, Status.SLOW);
			}),
			move("a2", 1.9, 5.2).range(0, 6).every(160).weight(1.4).onWarn(brain -> {
				Vec3 at = spot(brain, 2.4, 1.1);
				brain.aim = brain.warn(Area.circle(at.x, at.z, 2.7), Net.HARM);
			}).onStrike(brain -> {
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				hit(brain, brain.aim, 26, 0.5, FLAT);
				slam(brain, at, 2.7);
				for (int i = 0; i < 4; i++) { // what grows there stays for a long time
					Grow.BRIAR.at(brain.level(), at.add(nextWide(brain, 1.6), 0, nextWide(brain, 1.6)), 1.5, 14);
				}
				pool(brain, at, 2.3, 14, 3, 0x5B4632, Status.SLOW);
			}))).body(3, 3.8, SIN, 0.44 * SIN).dies(3).made(Blocks.MOSS_BLOCK, SoundEvents.SNIFFER_HURT, SoundEvents.SNIFFER_DEATH, SoundEvents.MOSS_STEP);

	public static final Kind GLUTTONY = sin("gluttony", "Gluttony", Archetype.Role.FRONT, 2.1, 0.21, 2.6, Footwork.ADVANCE, 26, floor -> List.of(
			travels(lane(move("a1", 1.35, 4), 2.3, 5.2, 10, 0, BLEEDS)).weight(1.4).onStrike(brain -> brain.inside(Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 2.4, 3.6)).forEach(player -> {
				brain.hurt(player, 11, Vec3.ZERO);
				hold(brain, player, () -> front(brain, 1.2), 22, 7, () -> true, () -> Hero.of(player).push(brain.ahead().scale(1).add(0, 0.4, 0)));
				brain.sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.3F, 0.6F);
			})),
			// Anyone who's down next to it is food. It stays bigger.
			move("a2", 2.8, 5.4).range(0, 30).every(300).weight(4).when(brain -> friends(brain).stream().anyMatch(foe -> foe.mob != brain.mob && foe.mob instanceof Beast beast && beast.move().equals("down") && beast.distanceTo(brain.mob) < 7)).onStrike(brain -> {
				brain.mob.heal(brain.mob.getMaxHealth() * 0.4F);
				Dungeon.set(brain.mob, net.minecraft.world.entity.ai.attributes.Attributes.SCALE, Math.min(1.35, brain.mob.getScale() + 0.1));
				brain.sound(SoundEvents.PLAYER_BURP, 2, 0.5F);
			}))).body(2.2, 3.3, SIN, 1.5 * SIN).dies(3).made(Blocks.BONE_BLOCK, SoundEvents.HOGLIN_HURT, SoundEvents.HOGLIN_DEATH, SoundEvents.HONEY_BLOCK_STEP);

	public static final Kind LUST = sin("lust", "Lust", Archetype.Role.BACK, 1.2, 0.21, 6, Footwork.ADVANCE, 28, floor -> List.of(
			// Look at it and your feet walk by themselves. Look away.
			move("a1", 3.2, 5.6).range(0, 12).every(170).weight(1.3).onWarn(brain -> {
				Net.mark(brain.level(), Area.circle(brain.mob.getX(), brain.mob.getZ(), 2.3), brain.y(), 64, Net.HARM, true);
				brain.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.6F);
			}).onWarning((brain, tick) -> {
				if (tick < 24) {
					return;
				}
				for (ServerPlayer player : brain.players()) {
					Vec3 way = brain.mob.position().subtract(player.position()).multiply(1, 0, 1);
					if (way.length() < 12 && way.length() > 1.4 && way.normalize().dot(player.getLookAngle()) > 0.3 && !Hero.of(player).isSafe()) {
						Hero.of(player).push(way.normalize().scale(0.17));
						if (tick % 4 == 0) {
							brain.level().sendParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 1.4, player.getZ(), 3, 0.3, 0.4, 0.3, 0);
						}
					}
				}
			}).onStrike(brain -> hit(brain, Area.circle(brain.mob.getX(), brain.mob.getZ(), 2.4), 25, 0.9, BLEEDS)),
			circle(move("a2", 1.2, 3.8), 0, 4.8, 11, 0.4, BLEEDS).every(60).onStrike(brain -> {
				hit(brain, brain.aim, 11, 0.4, BLEEDS);
				brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.2F);
				Area area = brain.aim;
				brain.mark(area, 11, Net.HARM);
				brain.after(11, () -> {
					hit(brain, area, 11, 0.4, BLEEDS);
					brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.9F);
				});
			}))).body(1.4, 3.6, SIN, 1.63 * SIN).dies(3).made(Blocks.RED_NETHER_BRICKS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.WOOL_STEP);

	public static final List<Kind> SINS = List.of(PRIDE, WRATH, GREED, ENVY, SLOTH, GLUTTONY, LUST);

	// ---- Bosses. Their fights are in BeastFights ----

	public static final Kind STAG = new Kind("hollowstag", "The Hollow Stag", Archetype.BRUISER, "hollowstag_b", "hollowstag_c", "hollowstag_d").body(2.8, 6.2, 0.95, 3).dies(9)
			.made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.CREAKING_SWAY, SoundEvents.RAVAGER_DEATH, SoundEvents.RAVAGER_STEP);
	public static final Kind RELIQUARY = new Kind("reliquary", "The Graven Reliquary", Archetype.BRUISER, "reliquary_a", "reliquary_b", "reliquary_c", "reliquary_b2").body(5, 7, 0.85, 1.8).dies(10.5)
			.made(Blocks.MOSSY_COBBLESTONE, SoundEvents.DEEPSLATE_HIT, SoundEvents.DEEPSLATE_BREAK, SoundEvents.DEEPSLATE_STEP);
	public static final Kind AURELIA = new Kind("aurelia", "Aurelia", Archetype.BRUISER, "aurelia_1", "aurelia_2", "aurelia_3").body(0.9, 3, 1.45, 2).dies(1)
			.made(Blocks.AMETHYST_BLOCK, SoundEvents.WITCH_HURT, SoundEvents.WITCH_DEATH, SoundEvents.WOOL_STEP);
	/** What she made for herself: someone to dress her, something to look at, and the last one who asked for her hand. */
	public static final Kind HANDMAID = new Kind("handmaid", "Porcelain Handmaid", fights("Bruiser", Archetype.Role.FRONT, 0.7, 5, 0.27, 0, 0, 1.9, Footwork.ADVANCE, CLOSE, 0, 20, floor -> List.of(
			lane(move("stab", 0.6, 1.5), 1.2, 3.2, 11, 0.25, NOTHING))), "handmaid").body(0.8, 1.9, 1, 1.9).dies(1.5).made(Blocks.QUARTZ_BLOCK, SoundEvents.DECORATED_POT_HIT, SoundEvents.DECORATED_POT_BREAK, SoundEvents.WOOL_STEP);
	public static final Kind MIRROR_MOTH = new Kind("mirror_moth", "Vanity Moth", fights("Caster", Archetype.Role.BACK, 0.45, 0, 0.3, 0, 3.5, 6, Footwork.KEEP_AWAY, FAR, 0.15, 26, floor -> List.of(
			cone(move("flash", 0.75, 1.7), 70, 6.5, 9, 0.1, NOTHING).onStrike(brain -> {
				hit(brain, brain.aim, 9, 0.1, NOTHING);
				Vec3 at = brain.mob.position().add(0, 1.4, 0);
				for (double far = 0.6; far < 6.5; far += 0.6) {
					Vec3 there = at.add(brain.ahead().scale(far));
					brain.level().sendParticles(new DustParticleOptions(0xDDE2F6, 1.3F), there.x, there.y, there.z, (int) (2 + far), far * 0.22, 0.25, far * 0.22, 0);
				}
				brain.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.7F);
			}))), "mirror_moth").body(0.9, 2, 1, 2.6).dies(1.4).made(Blocks.GLASS, SoundEvents.GLASS_HIT, SoundEvents.GLASS_BREAK, SoundEvents.WOOL_STEP);
	public static final Kind KEPT_ONE = new Kind("kept_one", "Kept One", fights("Skirmisher", Archetype.Role.FRONT, 0.55, 0, 0.31, 0, 0, 3.4, Footwork.SURROUND, WEAK, 0.1, 22, floor -> List.of(
			leap(move("leap", 0.6, 1.8), 0.45, 0, 5.5, 1.3, 12, NOTHING))), "kept_one").body(0.9, 1.4, 1, 3).dies(1.5).made(Blocks.GLASS, SoundEvents.GLASS_HIT, SoundEvents.GLASS_BREAK, SoundEvents.SPIDER_STEP);
	static final List<Kind> SERVANTS = List.of(HANDMAID, MIRROR_MOTH, KEPT_ONE);

	/** Someone she keeps alive to drink from, wound into the roots under the ceiling. */
	static final Kind VESSEL = new Kind("vessel", "Life Vessel", Archetype.BRUISER, "vessel_a", "vessel_b").body(2, 5.6, 1.25, 1).dies(1)
			.made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.VINE_BREAK, SoundEvents.ROOTED_DIRT_BREAK, SoundEvents.ROOTED_DIRT_STEP);
	/** A third of the curtain she draws across the floor. */
	static final Kind CURTAIN = new Kind("curtain", "Drawn Curtain", Archetype.BRUISER, "curtain").body(2.3, 7, 1, 1).dies(1.2)
			.made(Blocks.NETHER_WART_BLOCK, SoundEvents.WOOL_HIT, SoundEvents.WOOL_BREAK, SoundEvents.WOOL_STEP);

	/** Floor 9. He's himself almost to the end, and then there's only a shape left. */
	public static final Kind ELIAS = new Kind("elias", "Elias", Archetype.BRUISER, "elias", "elias_hollow", "elias_student").body(0.9, 2.1, 1, 1.6).dies(1)
			.made(Blocks.SCULK, SoundEvents.ILLUSIONER_HURT, SoundEvents.ILLUSIONER_DEATH, SoundEvents.WOOL_STEP);
	/** They want whoever is closest. Now and then one of them stays with him instead. */
	private static final Footwork LOST = (foe, target) -> {
		if (!(foe.mob instanceof Beast shade) || !shade.once) {
			return Footwork.ADVANCE.next(foe, target);
		}
		net.minecraft.world.entity.Mob him = Dungeon.fight() == null ? null : Dungeon.fight().main();
		if (him == null || foe.mob.distanceTo(target) < 5) {
			shade.once = false;
			return target.position();
		}
		Vec3 out = foe.mob.position().subtract(him.position());
		double turn = Math.atan2(out.z, out.x) + 0.7;
		return him.position().add(Math.cos(turn) * 4.5, 0, Math.sin(turn) * 4.5);
	};

	/** What gets out of him. A bigger one only takes longer: the same arm, the same dash. */
	private static Kind shade(String id, double health, double reach, double wide, double high) {
		return new Kind(id, "Manifestation", fights("Skirmisher", Archetype.Role.FRONT, health, 0, 0.27, 0.3, 0, reach * 0.75, LOST, CLOSE, 0, 24, floor -> List.of(
				cone(move("swipe", 0.75, 1.5), 110, reach, 12, 0.35, NOTHING).weight(1.4),
				run(move("dash", 0.7, 1.7), 0.35, wide, 5, 14, 0.8).every(70))), id).body(wide, high, 1, 2).dies(1.5)
				.made(Blocks.SCULK, SoundEvents.SCULK_BLOCK_HIT, SoundEvents.SCULK_SHRIEKER_BREAK, SoundEvents.SCULK_BLOCK_STEP);
	}

	public static final Kind CLUSTER = shade("cluster", 0.5, 2.6, 1.5, 1.7), ENTANGLED = shade("entangled", 1.5, 3.1, 2, 2.6), MASS = shade("mass", 4.5, 4, 3.2, 4);
	static final List<Kind> SHADES = List.of(CLUSTER, ENTANGLED, MASS);

	/** What can be broken in his library. Hits count there, not how hard they are. */
	private static Kind thing(String id, double wide, double high, Block bits, SoundEvent hurt, SoundEvent dies, String... looks) {
		return new Kind("book_" + id, "", Archetype.BRUISER, looks).body(wide, high, 1, 1).dies(1).made(bits, hurt, dies, SoundEvents.WOOD_STEP);
	}

	static final Kind SHELF = thing("shelf", 4, 6, Blocks.BOOKSHELF, SoundEvents.CHISELED_BOOKSHELF_HIT, SoundEvents.CHISELED_BOOKSHELF_BREAK, "book_shelf_0a", "book_shelf_0b", "book_shelf_0c", "book_shelf_1a", "book_shelf_1b", "book_shelf_1c", "book_shelf_2a",
			"book_shelf_2b", "book_shelf_2c", "book_shelf_3a", "book_shelf_3b", "book_shelf_3c"), TABLE = thing("table", 2.8, 2.2, Blocks.DARK_OAK_PLANKS, SoundEvents.WOOD_HIT, SoundEvents.WOOD_BREAK, "book_table_0", "book_table_1", "book_table_2"),
			JAR = thing("jar", 1.8, 3.6, Blocks.GLASS, SoundEvents.GLASS_HIT, SoundEvents.GLASS_BREAK, "book_jar_0", "book_jar_1", "book_jar_2"), ORRERY = thing("orrery", 2.4, 4, Blocks.GOLD_BLOCK, SoundEvents.COPPER_HIT, SoundEvents.COPPER_BREAK, "book_orrery_0", "book_orrery_1",
					"book_orrery_2"), LADDER = thing("ladder", 1.6, 6, Blocks.LADDER, SoundEvents.LADDER_HIT, SoundEvents.LADDER_BREAK, "book_ladder_0", "book_ladder_1"),
			STAND = thing("stand", 1.1, 2.9, Blocks.CANDLE, SoundEvents.CHAIN_HIT, SoundEvents.CHAIN_BREAK, "book_stand_0", "book_stand_1");
	/** The book he holds up in Scripture of Ruin, and the hands that hold on to someone in Abyssal Grasp. */
	static final Kind BOOK = new Kind("scripture", "Scripture", Archetype.BRUISER, "open_book").body(1.3, 1.1, 1.6, 1).dies(1).made(Blocks.BOOKSHELF, SoundEvents.CHISELED_BOOKSHELF_HIT, SoundEvents.CHISELED_BOOKSHELF_BREAK, SoundEvents.WOOL_STEP);

	public static final Kind SERAPH = new Kind("hanged_seraph", "The Hanged Seraph", Archetype.BRUISER, "seraph_0", "seraph_1", "seraph_2", "seraph_3", "seraph_4", "seraph_5").body(2.6, 6.4, 1, 3.4).dies(8)
			.made(Blocks.STONE_BRICKS, SoundEvents.STONE_HIT, SoundEvents.VINE_BREAK, SoundEvents.ROOTED_DIRT_STEP);
	public static final Kind AMALGAM = new Kind("amalgam", "The Reclaimed", Archetype.BRUISER, "amalgam").body(5.4, 9, 0.88, 1.88 * 0.88).dies(1)
			.made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.CREAKING_SWAY, SoundEvents.CREAKING_DEATH, SoundEvents.RAVAGER_STEP);
	public static final Kind KNIGHT = new Kind("throne_knight", "The Throne Knight", Archetype.BRUISER, "knight").body(1.5, 4.4, 1, 1.56).dies(1)
			.made(Blocks.IRON_BLOCK, SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.IRON_GOLEM_STEP);
	public static final Kind WIZARD = new Kind("grand_wizard", "The Grand Wizard", Archetype.BRUISER, "wizard_d").body(1.4, 4.4, 1, 3).dies(1)
			.made(Blocks.AZALEA_LEAVES, SoundEvents.ILLUSIONER_HURT, SoundEvents.ILLUSIONER_DEATH, SoundEvents.AZALEA_LEAVES_STEP);
	/** Roots that hold something, and can be cut. What you see of it is drawn by Grow. */
	static final Kind KNOT = new Kind("knot", "Knot", Archetype.BRUISER, "crown").body(1.3, 2.2, 1, 1).dies(1).made(Blocks.MUDDY_MANGROVE_ROOTS, SoundEvents.VINE_BREAK, SoundEvents.ROOTED_DIRT_BREAK, SoundEvents.ROOTED_DIRT_STEP);

	/** Models nobody fights: they stand around, or belong to a scene. */
	private static final List<String> SCENERY = List.of("seraph_rest", "spear", "spillar", "throne", "creatures", "ballroom", "ballroom_clock", "vessel_root", "cloth_side", "cloth_great", "great_mirror", "shard",
			"dial_1", "dial_2", "dial_3", "locks", "loose", "gaze", "elizabeth", "bouquet", "bouquet_withered", "held_book", "scene_floats", "book_seat", "loose_page", "loose_sheet", "loose_book", "loose_tome", "loose_open", "loose_candle", "loose_glass", "loose_chair", "library_0", "library_1", "library_2", "library_chalk", "library_floats", "void_floats",
			"yard_bench_alive", "yard_bench_dead", "yard_far_alive", "yard_far_dead", "tree_alive", "tree_dead", "tree_void", "void_near", "void_far");

	static {
		SERAPH.death = "off";
		KNIGHT.death = WIZARD.death = AMALGAM.death = KNOT.death = AURELIA.death = VESSEL.death = ELIAS.death = BOOK.death = "hidden";
		CURTAIN.death = "cut";
		for (Kind thing : List.of(SHELF, TABLE, JAR, ORRERY, LADDER, STAND)) {
			thing.death = "hidden";
		}
		CRYPTWEAVER.death = "burst";
		CHOIR.death = "death_tear";
		RELIQUARY.death = "death_front";
	}

	// ---- Helpers ----

	static void toll(Brain brain, float pitch) {
		brain.sound(SoundEvents.BELL_BLOCK, 3, pitch);
		brain.sound(SoundEvents.BELL_RESONATE, 1.6F, pitch);
	}

	static void spores(ServerLevel level, Vec3 at, double wide, int many) {
		level.sendParticles(new DustParticleOptions(0xA59D5C, 2.4F), at.x, at.y + 0.6, at.z, many, wide / 2, 0.6, wide / 2, 0);
		level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y + 1, at.z, many / 2, wide / 2, 0.8, wide / 2, 0);
	}

	static List<Foe> friends(Brain brain) {
		Foe me = Foe.of(brain.mob);
		return me == null ? List.of() : me.squad.foes.stream().filter(foe -> foe.mob.isAlive() && foe.mob.distanceTo(brain.mob) < 16).toList();
	}

	/** Others come out of the floor around it, unless there are enough already. */
	static void call(Brain brain, int many, String kind, double wide) {
		Foe me = Foe.of(brain.mob);
		int home = me == null ? -1 : me.home();
		long there = me == null ? 0 : me.squad.foes.stream().filter(foe -> foe != me && foe.mob.isAlive()).count();
		for (int i = 0; i < many && there + i < 7; i++) {
			double turn = i * Math.PI * 2 / many + brain.mob.getRandom().nextDouble();
			Vec3 at = brain.mob.position().add(Math.cos(turn) * wide, 0, Math.sin(turn) * wide);
			if (me != null && !me.canStand(at)) {
				at = brain.mob.position().add(Math.cos(turn) * 1.5, 0, Math.sin(turn) * 1.5);
			}
			column(brain.level(), at, 0.8, Blocks.ROOTED_DIRT);
			Kind which = byId(kind);
			Dungeon.raise(brain.level(), which, which.looks.get(brain.mob.getRandom().nextInt(which.looks.size())), at, Math.max(1, me == null ? 1 : me.level - 2), home, 0.6F);
		}
	}

	private static Dead last(Brain brain) {
		return Foe.of(brain.mob) == null ? null : DEAD.get(Foe.of(brain.mob).squad);
	}

	static void clearAll() {
		DEAD.clear();
	}

	/** Someone is looking right at it. */
	static boolean isWatched(net.minecraft.world.entity.Mob mob) {
		Vec3 middle = mob.position().add(0, mob.getBbHeight() * 0.6, 0);
		for (ServerPlayer player : ((ServerLevel) mob.level()).players()) {
			Vec3 way = middle.subtract(player.getEyePosition());
			if (!player.isSpectator() && way.length() < 26 && way.normalize().dot(player.getLookAngle()) > 0.72 && player.hasLineOfSight(mob)) {
				return true;
			}
		}
		return false;
	}

	/** On the server, every tick. */
	static void tick(Beast beast) {
		if (beast.kind() == VIGIL && beast.tickCount % 2 == 0) {
			Foe foe = Foe.of(beast);
			if (foe != null && foe.isAwake() && !foe.isAttacking()) {
				boolean seen = isWatched(beast), cracked = beast.getHealth() < beast.getMaxHealth() / 2;
				if (seen && !cracked) { // stone, for as long as you look
					beast.getNavigation().stop();
					foe.brace(3);
				}
				foe.still = seen && !cracked;
			}
		}
	}

	/** Its last move has begun. */
	static void dying(Beast beast) {
		ServerLevel level = (ServerLevel) beast.level();
		Foe foe = Foe.of(beast);
		if (foe != null && beast.kind() != MOURNER && !foe.isBig()) {
			DEAD.put(foe.squad, new Dead(beast.kind(), beast.look(), beast.position(), foe.level, foe.home()));
		}
		double wide = beast.getBbWidth() / 2;
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, beast.kind().bits.defaultBlockState()), beast.getX(), beast.getY(0.5), beast.getZ(), (int) (20 + wide * 30), wide, beast.getBbHeight() / 4, wide, 0.12);
		if (beast.move().equals("hidden")) {
			return;
		}
		if (beast.kind() == SPORELING || beast.kind() == ROTGRUB || beast.kind() == CHOIR) {
			spores(level, beast.position(), wide * 2, 20);
		}
	}
}
