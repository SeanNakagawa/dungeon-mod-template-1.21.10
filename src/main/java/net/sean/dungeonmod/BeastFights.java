package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The bosses of the Overgrown Catacombs. Their attacks are built from the pieces in Beasts, on the moves of their models. */
final class BeastFights {
	private static final Vec3 MIDDLE = Rooms.ARENA;

	private BeastFights() {
	}

	abstract static class Fight extends BossFight {
		protected Beast beast(String look, double health, double speed) {
			Beast beast = ((Beast) body(Beast.TYPE, Dungeon.middle(), health, 1, speed, ItemStack.EMPTY)).become(look);
			beast.setYRot(180);
			return beast;
		}

		protected Beast beast() {
			return (Beast) main();
		}

		protected <T> T pick(List<T> from) {
			return from.get(level.getRandom().nextInt(from.size()));
		}

		/** Rocks out of the ceiling: a mark first, and then they're there. */
		protected void rocks(Brain brain, int many, float damage) {
			for (int i = 0; i < many; i++) {
				List<ServerPlayer> players = players();
				Vec3 at = i % 2 == 0 && !players.isEmpty() ? players.get(i / 2 % players.size()).position() : Dungeon.middle().add((level.getRandom().nextDouble() - 0.5) * 34, 0, (level.getRandom().nextDouble() - 0.5) * 34);
				brain.after(1 + i * 5, () -> {
					Beasts.at(brain, at, 1.8, 24, damage, 0.1, Blocks.COBBLESTONE, (b, player) -> {
					});
					for (int fall = 0; fall < 8; fall++) {
						double high = 11 - fall * 1.4;
						brain.after(16 + fall, () -> level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), at.x, at.y + high, at.z, 14, 0.4, 0.4, 0.4, 0.02));
					}
				});
			}
		}

		/**
		 * Roots that hold on to something until they're cut or their time is over. key is what Grow drew for them, or 0. A few hits
		 * are enough, and whoever is caught in them can hit them too.
		 */
		protected Beast knot(Vec3 at, double hits, int ticks, Runnable cut) {
			Beast knot = ((Beast) Dungeon.spawn(level, Beast.TYPE, at, ItemStack.EMPTY)).become("crown");
			Foe.strip(knot);
			knot.play("hidden");
			knot.setNoAi(true);
			Dungeon.set(knot, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, Math.max(4, main().getMaxHealth() * hits));
			knot.setHealth(knot.getMaxHealth());
			knots.add(new Knot(knot, ticks + this.ticks, cut));
			return knot;
		}

		private record Knot(Beast body, int until, Runnable cut) {
		}

		private final List<Knot> knots = new java.util.ArrayList<>();

		/** Every tick, for the roots that are still there. */
		protected void knots() {
			for (Knot knot : List.copyOf(knots)) {
				if (!knot.body.isAlive()) {
					knots.remove(knot);
					Beasts.column(level, knot.body.position(), 0.8, Blocks.MUDDY_MANGROVE_ROOTS);
					knot.cut.run();
				} else if (ticks >= knot.until) {
					knots.remove(knot);
					knot.body.discard();
				}
			}
		}

		/** Somewhere on the floor of the arena, at least this far from everything given. */
		protected Vec3 anywhere(double wide, double deep) {
			return Dungeon.middle().add((level.getRandom().nextDouble() - 0.5) * 2 * wide, 0, (level.getRandom().nextDouble() - 0.5) * 2 * deep);
		}

		/** Everyone, in some order, or just the first few of them. */
		protected List<ServerPlayer> some(int most) {
			List<ServerPlayer> all = new java.util.ArrayList<>(players());
			java.util.Collections.shuffle(all);
			return all.subList(0, Math.min(most, all.size()));
		}

		protected void shake(Brain brain, double radius) {
			Beasts.slam(brain, brain.mob.position(), radius);
			level.playSound(null, brain.mob.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2, 0.5F);
		}
	}

	/** Floor 1. Everyone who was buried here, walking. It hits hard and slowly, and running into a wall leaves it open. */
	static final class Stag extends Fight {
		private static final int STUNNED = 70;
		private int stunned;

		@Override
		protected void start() {
			Beast stag = beast(level.getRandom().nextBoolean() ? "hollowstag_b" : pick(List.of("hollowstag_c", "hollowstag_d")), 1, 0.27);
			stag.play("call");
			Brain.of(stag).pause(26).phase(1, sweep(), charge().every(140), slam().every(160).weight(0.8), growth().every(110))
					.phase(0.65, sweep(), charge().every(120), slam().every(130).weight(0.8), growth().every(100), grasp().every(260))
					.phase(0.35, sweep(), charge().every(110), slam().every(120), growth().every(90), grasp().every(240), call().every(420).weight(3)).onPhase(phase -> {
						Brain.of(stag).pause(phase == 1 ? 20 : 14);
						say(phase == 1 ? "Its skull opens" : "The vines pull tight", phase == 1 ? "What lives in it comes out" : "Run when it throws back its head");
					});
		}

		private Attack sweep() {
			return Beasts.cone(Beasts.move("sweep", 1.2, 3.8), 170, 7, 26, 1.2, (brain, player) -> {
			}).weight(1.6);
		}

		/** Picks one of you and runs until it meets a wall. The crash shakes the ceiling loose, and then it's your turn. */
		private Attack charge() {
			int run = 19;
			double[] length = {0};
			java.util.Set<ServerPlayer> done = new java.util.HashSet<>();
			return new Attack("charge", 44, run + STUNNED, 6).clip("charge", 0).range(7, 40).onWarn(brain -> {
				done.clear();
				Vec3 from = brain.mob.position(), way = brain.ahead();
				double far = 4;
				while (far < 40 && Math.hypot(from.x + way.x * far - MIDDLE.x, from.z + way.z * far - MIDDLE.z) < Rooms.ARENA_RADIUS - 2) {
					far += 0.5;
				}
				length[0] = Math.min(far, 34);
				brain.aim = brain.warn(Area.lane(from.x, from.z, brain.yaw, 3.6, length[0] + 1.5), Net.HARM);
				brain.sound(SoundEvents.RAVAGER_ROAR, 2, 0.7F);
			}).onWarning((brain, tick) -> {
				if (tick > 22 && tick % 9 == 0) {
					Beasts.dust(brain, brain.mob.position(), 0.8, 20);
					brain.sound(SoundEvents.RAVAGER_STEP, 1.5F, 0.6F);
				}
			}).onActive((brain, tick) -> {
				Vec3 way = brain.ahead();
				if (tick < run) {
					brain.mob.setDeltaMovement(way.x * length[0] / run, brain.mob.getDeltaMovement().y, way.z * length[0] / run);
					brain.mob.needsSync = true;
					Beasts.dust(brain, brain.mob.position(), 1, 12);
					Vec3 nose = brain.mob.position().add(way.scale(1.6));
					for (ServerPlayer player : brain.inside(Area.circle(nose.x, nose.z, 2.2))) {
						if (done.add(player)) {
							brain.hurt(player, 38, way.scale(1.5).add(0, 0.7, 0));
						}
					}
				} else if (tick == run) {
					brain.mob.setDeltaMovement(0, 0, 0);
					shake(brain, 4);
					rocks(brain, 7, 20);
					stunned = STUNNED;
					Status.put(brain.mob, Status.EXPOSED, STUNNED, 1, 0, null);
				}
			});
		}

		/** Rears up, screams, and comes down with everything it has. */
		private Attack slam() {
			return Beasts.move("slam", 2.12, 6).range(0, 24).onWarn(brain -> {
				brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 5.5), Net.HARM);
				brain.sound(SoundEvents.RAVAGER_ROAR, 2, 0.9F);
			}).onStrike(brain -> {
				brain.hit(brain.aim, 34, 0.9);
				shake(brain, 5.5);
				Beasts.ring(brain, brain.mob.position(), 5.5, 19, 0.62, 18, (b, player) -> Status.put(player, Status.SLOW, 30, 1, 0, null));
				rocks(brain, 4, 18);
			});
		}

		private Attack growth() {
			return Beasts.move("growth", 1.1, 5).range(0, 30).onStrike(brain -> {
				brain.sound(SoundEvents.CREAKING_ACTIVATE, 2, 0.6F);
				for (int wave = 0; wave < 3; wave++) {
					brain.after(1 + wave * 16, () -> Beasts.under(brain, 3 + players().size(), 1.7, 21, 24, 0.75, Blocks.BONE_BLOCK, (b, player) -> Status.put(player, Status.BLEED, 80, 2, 2, null)));
				}
			});
		}

		/** Vines lash at your feet while others drop out and hunt you. */
		private Attack grasp() {
			return Beasts.move("grasp", 1.15, 7).range(0, 30).onStrike(brain -> {
				brain.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.5F);
				for (int i = 0; i < 6; i++) {
					brain.after(1 + i * 14, () -> Beasts.under(brain, Math.max(1, players().size()), 1.5, 14, 18, 0.3, Blocks.MUDDY_MANGROVE_ROOTS, (b, player) -> Status.put(player, Status.ROOT, 14, 1, 0, null)));
				}
				if (helpers() < 4) {
					Beasts.call(brain, 3, "thorncrawler", 3.5);
				}
			});
		}

		/** Its signature. The roar slows you, so start running early. */
		private Attack call() {
			return Beasts.move("call", 3.65, 7).range(0, 40).onWarn(brain -> {
				brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 11), Net.HARM);
				say("The Hollow Call", "Get away from it");
			}).onWarning((brain, tick) -> {
				if (tick == 24) {
					brain.sound(SoundEvents.WARDEN_ROAR, 3, 0.6F);
					brain.players().forEach(player -> Status.put(player, Status.SLOW, 30, 1, 0, null));
				}
				if (tick > 24 && tick % 4 == 0) {
					double turn = tick * 0.7;
					Beasts.dust(brain, brain.mob.position().add(Math.cos(turn) * tick * 0.13, 0.2, Math.sin(turn) * tick * 0.13), 0.7, 14);
				}
			}).onStrike(brain -> {
				brain.hit(brain.aim, 58, 1.6);
				shake(brain, 9);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), brain.mob.getX(), brain.mob.getY(0.6), brain.mob.getZ(), 260, 2, 1.5, 2, 0.9);
			});
		}

		@Override
		protected void tick() {
			if (stunned > 0) {
				stunned--;
				main().getNavigation().stop();
			} else {
				chase(main(), 4);
			}
		}

		@Override
		protected List<Double> marks() {
			return List.of(0.65, 0.35);
		}

		@Override
		protected String hint() {
			return stunned > 0 ? "It's stunned. Hit it now" : Brain.of(main()) != null && Brain.of(main()).doing().equals("charge") ? "Get out of its lane" : "Make it run into a wall";
		}
	}

	/** Floor 5. A tomb that got up. Slow, enormous, and the ground around it is never safe for long. */
	static final class Reliquary extends Fight {
		private int waking = 130, open;

		@Override
		protected void start() {
			String look = pick(List.of("reliquary_a", "reliquary_b", "reliquary_c", "reliquary_b2"));
			Beast tomb = beast(look, 1.15, 0.15);
			tomb.play("emerge_uneven", 0.6);
			Brain.of(tomb).halt(true).pause(28).phase(1, stamp("break_front", 4.4), stamp("break_side", 4.4).weight(0.6), sweep("sweep_front", 200), charge().every(200), collapse().every(260).weight(0.7))
					.phase(0.6, stamp("break_front", 4.6), sweep("sweep_flank", 220), sweep("sweep_cross", 360).weight(0.7), charge().every(170), collapse().every(230), offering().every(420).weight(3))
					.phase(0.3, stamp("break_front", 4.8), sweep("sweep_cross", 360), charge().every(140), collapse().every(170), offering().every(340).weight(3)).onPhase(phase -> {
						Brain.of(tomb).pause(phase == 1 ? 22 : 15);
						say(phase == 1 ? "The doors are knocking" : "The walls are coming loose", phase == 1 ? "Stay away when they open" : "It won't stand much longer");
					});
		}

		/** One leg goes up, and comes down on somebody. */
		private Attack stamp(String clip, double reach) {
			return Beasts.move(clip, 2.1, 5).range(0, 14).onWarning((brain, tick) -> {
				if (tick == 14) {
					ServerPlayer target = brain.target();
					Vec3 way = target == null ? brain.ahead() : Spell.away(brain.mob.position(), target);
					double far = target == null ? reach : Math.max(3.5, Math.min(7.5, target.distanceTo(brain.mob)));
					Vec3 at = brain.mob.position().add(way.scale(far));
					brain.aim = Area.circle(at.x, at.z, 2.8);
					brain.mark(brain.aim, 28, Net.HARM);
				}
			}).onStrike(brain -> {
				brain.hit(brain.aim, 32, 0.4);
				Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
				Beasts.slam(brain, at, 3);
				Beasts.ring(brain, at, 2.8, 9, 0.5, 15, (b, player) -> {
				});
			}).weight(1.4);
		}

		private Attack sweep(String clip, double degrees) {
			return Beasts.move(clip, 1.95, 5).range(0, 11).onWarn(brain -> brain.aim = brain.warn(degrees >= 360 ? Area.ring(brain.mob.getX(), brain.mob.getZ(), 3, 9) : Area.cone(brain.mob.getX(), brain.mob.getZ(), brain.yaw, degrees, 9), Net.HARM))
					.onStrike(brain -> {
						for (ServerPlayer player : brain.inside(brain.aim)) {
							if (player.getY() < brain.y() + 0.9) { // over it is fine too
								brain.hurt(player, 28, Spell.away(brain.mob.position(), player).scale(1.2).add(0, 0.4, 0));
							}
						}
						brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4F);
						Beasts.dust(brain, brain.mob.position().add(brain.ahead().scale(5)), 3, 80);
					});
		}

		/** Every leg on its own beat, and it only stops when it has to. */
		private Attack charge() {
			java.util.Set<ServerPlayer> done = new java.util.HashSet<>();
			double[] length = {0};
			return new Attack("charge", 36, 100, 10).clip("charge_wall", 0).range(6, 40).onWarn(brain -> {
				done.clear();
				Vec3 from = brain.mob.position(), way = brain.ahead();
				double far = 4;
				while (far < 30 && Math.hypot(from.x + way.x * far - MIDDLE.x, from.z + way.z * far - MIDDLE.z) < Rooms.ARENA_RADIUS - 4) {
					far += 0.5;
				}
				length[0] = far;
				brain.aim = brain.warn(Area.lane(from.x, from.z, brain.yaw, 6, far + 2.5), Net.HARM);
				brain.sound(SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
			}).onActive((brain, tick) -> {
				Vec3 way = brain.ahead();
				if (tick < 56) {
					double part = (0.35 + 1.3 * tick / 56) * length[0] / 56;
					brain.mob.setDeltaMovement(way.x * part, brain.mob.getDeltaMovement().y, way.z * part);
					brain.mob.needsSync = true;
					if (tick % 6 == 0) {
						Beasts.dust(brain, brain.mob.position(), 2, 40);
						brain.sound(SoundEvents.RAVAGER_STEP, 2, 0.4F);
					}
					Vec3 nose = brain.mob.position().add(way.scale(1.8));
					for (ServerPlayer player : brain.inside(Area.circle(nose.x, nose.z, 3.2))) {
						if (done.add(player)) {
							brain.hurt(player, 38, way.scale(1.4).add(0, 0.6, 0));
						}
					}
				} else if (tick == 56) {
					brain.mob.setDeltaMovement(0, 0, 0);
					shake(brain, 5);
					rocks(brain, 6, 18);
					open = 44;
					Status.put(brain.mob, Status.EXPOSED, 44, 1, 0, null);
				}
			});
		}

		/** Goes as high as it can, and lets everything fall. */
		private Attack collapse() {
			return Beasts.move("collapse_drop", 2.98, 6.4).range(0, 16).onWarn(brain -> brain.aim = brain.warn(Area.circle(brain.mob.getX(), brain.mob.getZ(), 6), Net.HARM)).onStrike(brain -> {
				brain.hit(brain.aim, 42, 1.1);
				shake(brain, 6);
				Beasts.ring(brain, brain.mob.position(), 6, 21, 0.6, 18, (b, player) -> {
				});
				open = 40;
				Status.put(brain.mob, Status.EXPOSED, 40, 1, 0, null);
			});
		}

		/** The doors open, and whatever is in there reaches for you. */
		private Attack offering() {
			return new Attack("offering", 80, 90, 14).clip("offering", 0).range(0, 40).onWarn(brain -> say("Grave Offering", "Don't let it pull you in")).onWarning((brain, tick) -> {
				if (tick > 24 && tick % 9 == 0) {
					brain.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, 0.6F);
				}
			}).onStrike(brain -> brain.sound(SoundEvents.WARDEN_EMERGE, 2, 0.7F)).onActive((brain, tick) -> {
				Vec3 door = brain.mob.position().add(brain.ahead().scale(3.4));
				if (tick % 3 == 0) {
					level.sendParticles(ParticleTypes.LARGE_SMOKE, door.x, door.y + 4, door.z, 16, 1.2, 1.6, 1.2, 0.03);
					level.sendParticles(ParticleTypes.SCULK_SOUL, door.x, door.y + 4, door.z, 3, 1.4, 1.6, 1.4, 0.05);
				}
				for (ServerPlayer player : brain.players()) { // everyone, wherever they are, a little stronger the closer they get
					Vec3 way = door.subtract(player.position()).multiply(1, 0, 1);
					if (way.length() > 1.6 && way.length() < 26 && !Hero.of(player).isSafe() && tick % 2 == 0) {
						Hero.of(player).push(way.normalize().scale(0.1 + 0.9 / Math.max(3, way.length())));
					}
				}
				if (tick % 10 == 5) {
					Area mouth = Area.circle(door.x, door.z, 2.6);
					brain.mark(mouth, 10, Net.HARM);
					for (ServerPlayer player : brain.inside(mouth)) {
						brain.hurt(player, 13, Vec3.ZERO);
						Status.put(player, Status.CURSED, 80, 1, 0, null);
					}
				}
			});
		}

		@Override
		protected void tick() {
			open = Math.max(0, open - 1);
			if (waking > 0) {
				waking--;
				if (waking % 4 == 0) {
					Beasts.dust(Brain.of(main()), main().position(), 3, 40);
				}
				if (waking == 0) {
					beast().rest();
					Brain.of(main()).halt(false);
				}
				return;
			}
			if (open == 0) {
				chase(main(), 5);
			}
		}

		@Override
		protected List<Double> marks() {
			return List.of(0.6, 0.3);
		}

		@Override
		protected String hint() {
			String doing = Brain.of(main()) == null ? "" : Brain.of(main()).doing();
			return waking > 0 ? "It's getting up" : open > 0 ? "It has to pull itself together. Hit it now" : doing.equals("offering") ? "Run from the doors" : "Jump over the rings";
		}
	}

	/** Floor 9. She was young for a very long time. The more you hurt her, the older she gets, and the less her magic listens. */
	static final class Aurelia extends Fight {
		private int age;

		@Override
		protected void start() {
			beast("aurelia_1", 1, 0.24);
			grow(0);
			Brain.of(main()).onPhase(this::grow);
		}

		private static final int[] COLORS = {0x9A6BEA, 0xC0509A, 0xA9C274};
		private static final String[] AGES = {"", "She remembers how old she is", "This is what she hid from"};

		private void grow(int phase) {
			age = phase;
			Brain brain = Brain.of(main());
			beast().become("aurelia_" + (phase + 1));
			if (phase == 0) {
				brain.pause(24).phase(1, bolts(), curse().every(120), servants().every(320), vanish().every(140), drain().every(260)).phase(0.66, bolts(), curse().every(110), servants().every(300), vanish().every(120), drain().every(220))
						.phase(0.33, bolts(), curse().every(90), vanish().every(100), drain().every(200), rejuvenation().every(500).weight(4));
			} else {
				brain.pause(phase == 1 ? 19 : 13);
				say(phase == 1 ? "Her hands begin to shake" : "The Eternal Bloom", AGES[phase]);
				petals(main().position(), 80);
			}
		}

		private void petals(Vec3 at, int many) {
			level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y + 1.6, at.z, many, 0.8, 1.2, 0.8, 0.1);
			level.sendParticles(new DustParticleOptions(COLORS[age], 2), at.x, at.y + 1.4, at.z, many / 2, 0.6, 1, 0.6, 0);
		}

		private void spark(Vec3 at, int many, double wide) {
			level.sendParticles(new DustParticleOptions(COLORS[age], 1.8F), at.x, at.y, at.z, many, wide, wide, wide, 0);
		}

		/** Three small ones when she's young. One huge one she can hardly hold when she's not. */
		private Attack bolts() {
			return Beasts.move("bolt", 0.9, 2.6).range(0, 40).weight(1.6).follow().onWarning((brain, tick) -> spark(brain.mob.getEyePosition().add(brain.ahead().scale(0.8)), 2, 0.2)).onStrike(brain -> {
				int many = age == 0 ? 3 : age == 1 ? 2 : 1;
				for (int i = 0; i < many; i++) {
					int turn = i;
					brain.after(1 + i * 5, () -> {
						ServerPlayer target = brain.target();
						if (target == null) {
							return;
						}
						Vec3 from = brain.mob.getEyePosition().add(brain.ahead().scale(0.9)), look = target.getBoundingBox().getCenter().subtract(from).normalize();
						brain.sound(SoundEvents.ILLUSIONER_CAST_SPELL, 1.2F, 1.5F - age * 0.4F);
						for (Vec3 way : age == 2 ? List.of(look) : Spell.fan(look, 3, 26 + turn * 14)) {
							Bolt.from(brain.mob).at(from).speed(age == 2 ? 0.62 : 0.85).size(age == 2 ? 1.1 : 0.4).range(34).color(COLORS[age]).onHit((player, far) -> {
								brain.hurt((ServerPlayer) player, age == 2 ? 34 : 15, way.scale(age == 2 ? 1.1 : 0.3).add(0, age == 2 ? 0.35 : 0, 0));
							}).fire(way);
						}
						if (age == 2) {
							Beasts.under(brain, 1, 2.6, 22, 22, 0.4, Blocks.CRYING_OBSIDIAN, (b, player) -> {
							});
						}
					});
				}
			});
		}

		/** A clock closes around everyone. When the last hour is gone, it goes off. */
		private Attack curse() {
			return Beasts.move("curse", 0.8, 3).range(0, 40).onStrike(brain -> {
				brain.sound(SoundEvents.BELL_RESONATE, 1.4F, 1.4F - age * 0.3F);
				for (ServerPlayer player : players()) {
					for (int hour = 0; hour < 12; hour++) {
						double turn = hour * Math.PI / 6;
						int now = hour;
						brain.after(1 + hour * 3, () -> {
							spark(player.position().add(Math.sin(turn) * 1.6, 0.3, Math.cos(turn) * 1.6), 3, 0.08);
							if (now % 3 == 0) {
								brain.soundAt(player.getX(), player.getZ(), SoundEvents.UI_BUTTON_CLICK.value(), 0.8F, 1.4F);
							}
						});
					}
					brain.after(38, () -> Beasts.at(brain, player.position(), 2.4, 12, 26, 0.5, Blocks.AMETHYST_BLOCK, (b, hit) -> Status.put(hit, Status.CURSED, 100, 1, 0, null)));
				}
			});
		}

		/** What she made for herself, and never let go. */
		private Attack servants() {
			return Beasts.move("summon", 1, 3.2).range(0, 40).when(brain -> helpers() < 2).onStrike(brain -> {
				brain.sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.6F, 1.2F);
				Beasts.call(brain, 2, "briarhound", 3);
				Beasts.call(brain, 1, "gravebloom", 5);
			});
		}

		private Vec3 away() {
			for (int i = 0; i < 20; i++) {
				double turn = level.getRandom().nextDouble() * Math.PI * 2, far = 5 + level.getRandom().nextDouble() * 12;
				Vec3 at = MIDDLE.add(Math.cos(turn) * far, 0, Math.sin(turn) * far);
				if (players().stream().allMatch(player -> player.position().distanceTo(at) > 6)) {
					return at;
				}
			}
			return MIDDLE;
		}

		/** Comes apart in ribbons and petals, and steps out of them somewhere else. */
		private Attack vanish() {
			return Beasts.move("vanish", 1.1, 2.4).range(0, 40).when(brain -> brain.target() != null && brain.target().distanceTo(brain.mob) < 7).weight(3).onWarning((brain, tick) -> {
				if (tick == 8) {
					brain.seal(true);
				}
				if (tick > 5) {
					petals(brain.mob.position(), 6);
				}
			}).onStrike(brain -> {
				Vec3 was = brain.mob.position(), to = away();
				petals(was, 60);
				if (age > 0) {
					Beasts.at(brain, was, 3.2, 14, 24, 0.7, Blocks.CHERRY_LEAVES, (b, player) -> {
					});
				}
				brain.mob.teleportTo(to.x, to.y, to.z);
				brain.face();
				petals(to, 60);
				brain.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.4F, 1.2F - age * 0.3F);
				brain.after(8, () -> brain.seal(false));
			});
		}

		/** Takes years from everyone near her. Get away. */
		private Attack drain() {
			return new Attack("drain", 22, 62, 14).clip("drain", 0).range(0, 14).onWarn(brain -> Net.mark(level, Area.circle(brain.mob.getX(), brain.mob.getZ(), 9), brain.y(), 84, Net.HARM, false)).onActive((brain, tick) -> {
				if (tick % 2 != 0) {
					return;
				}
				Vec3 heart = brain.mob.position().add(0, 2, 0);
				for (ServerPlayer player : brain.players()) {
					if (player.distanceTo(brain.mob) < 9 && brain.mob.hasLineOfSight(player) && !Hero.of(player).isSafe()) {
						Net.line(level, player.getId() * 4 + 3, player.getBoundingBox().getCenter(), heart, 0.05 + age * 0.03, 0xC0000000 | (tick % 4 == 0 ? 0xFFD58A : COLORS[age]), 3);
						if (tick % 10 == 0) {
							brain.hurt(player, 7, Vec3.ZERO);
							brain.mob.heal(brain.mob.getMaxHealth() * 0.004F);
							Status.put(player, Status.WEAK, 60, 1, 0, null);
						}
					}
				}
			});
		}

		/** Her signature. She turns the clock back over the whole arena until it slips. Then all the years come back at once. */
		private Attack rejuvenation() {
			return Beasts.move("rejuvenation", 6.5, 8).range(0, 60).onWarn(brain -> {
				say("Desperate Rejuvenation", "Hurt her while the magic slips, then get out of the circle");
				Net.mark(level, Area.circle(MIDDLE.x, MIDDLE.z, 13), brain.y(), 130, Net.HARM, true);
				brain.mob.teleportTo(MIDDLE.x, MIDDLE.y, MIDDLE.z);
				petals(MIDDLE, 80);
			}).onWarning((brain, tick) -> {
				if (tick % 40 == 8) { // for a moment she's young again
					beast().become("aurelia_" + (tick < 45 ? 2 : tick < 100 ? 1 : 3));
				}
				if (tick < 100) {
					brain.mob.heal(brain.mob.getMaxHealth() * 0.0006F);
				}
				for (int i = 0; i < 12; i++) { // twelve hours that run the wrong way
					double turn = i * Math.PI / 6 - tick * 0.035 - Math.max(0, tick - 90) * 0.06;
					if (tick < 90 || i < 12 - (tick - 90) / 3) {
						spark(MIDDLE.add(Math.sin(turn) * 12, 0.4 + (tick + i) % 5 * 0.4, Math.cos(turn) * 12), 2, 0.1);
					}
				}
				if (tick % 20 == 0) {
					brain.sound(SoundEvents.BELL_BLOCK, 2, 1.8F - tick * 0.008F);
				}
			}).onStrike(brain -> {
				beast().become("aurelia_3");
				brain.hit(Area.circle(MIDDLE.x, MIDDLE.z, 13), 52, 1.5);
				Spell.ripple(level, MIDDLE, 13, COLORS[2]);
				shake(brain, 8);
				petals(MIDDLE, 200);
				Status.put(brain.mob, Status.EXPOSED, 80, 1, 0, null);
			});
		}

		@Override
		protected void tick() {
			chase(main(), 9);
			if (ticks % 6 == 0 && Brain.of(main()) != null && !Brain.of(main()).isAttacking()) {
				spark(main().position().add(0, 0.2, 0), 2, 0.5);
			}
		}

		@Override
		protected List<Double> marks() {
			return List.of(0.66, 0.33);
		}

		@Override
		protected String hint() {
			String doing = Brain.of(main()) == null ? "" : Brain.of(main()).doing();
			return doing.equals("drain") ? "Get away from her" : doing.equals("rejuvenation") ? "Hurt her now, then get out" : age == 0 ? "She disappears when you get close" : age == 1 ? "She's getting old" : "Her magic doesn't listen anymore";
		}
	}
}
