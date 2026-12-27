package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Floor 10, from the first raised hand to the last wave. One body is the boss the whole way: it's the Knight, then the Wizard. While
 * the story has someone doing something in the throne room, an Actor plays that part and the body is hidden and can't be hurt.
 */
final class Finale extends BeastFights.Fight {
	enum Part {
		SUMMON, SINS, RISE, SWEEP, KNIGHT, STORY, WIZARD, RECLAIM, FALLEN, END
	}

	private static final Vec3 O = Hall.MIDDLE;
	/** Where each of them stands once they've come out of the walls, in the order of Beasts.SINS. */
	private static final double[][] SPOTS = {{0, 10.6}, {-4.4, 1.5}, {4.6, 6.5}, {1.6, 3.75}, {-4.9, 9.4}, {4.5, -0.4}, {-1.6, 5.5}};
	private static final Vec3 SEAT = O.add(0, 2.5, 23.25), DRAWN = O.add(-0.4, 0, 11), FLOATS = O.add(-3.25, 2.5, 20.5), CHARGES = O.add(1.4, 2.5, 18.5);
	private static final int SURVIVE = 60 * 20, RISES = 208, SWEEPS = 152, HIT = 53, CHARGE = 50 * 20, FORMS = 140;
	private static final int GREEN = 0x7BE07A;

	private Part part = Part.SUMMON;
	private int left = SURVIVE, since;
	private final Map<String, Actor> actors = new HashMap<>();
	private final List<Foe> sins = new ArrayList<>();
	private Beast reclaimed;
	private boolean done, once, over;

	@Override
	protected void start() {
		Beast body = beast("knight", 1, 0.21);
		hide(body, SEAT);
		show("throne", "idle");
		show("spillar", "whole");
		Actor.place(level, "spillar", O.add(14, 0, 0), 180, "whole"); // the one that nothing happens to
		show("knight", "throne");
	}

	// ---- Who's standing around ----

	/** This part is played by a model for now. It stands in the middle of the room, and its move takes it from there. */
	private Actor show(String look, String move) {
		return show(look, move, 0);
	}

	private Actor show(String look, String move, double from) {
		Actor actor = actors.get(look);
		if (actor == null || actor.isRemoved()) {
			actor = Actor.place(level, look, O, 180, move);
			actors.put(look, actor);
		}
		return actor.play(move, from, 1);
	}

	private void remove(String... looks) {
		for (String look : looks) {
			Actor actor = actors.remove(look);
			if (actor != null) {
				actor.discard();
			}
		}
	}

	private void hide(Beast body, Vec3 at) {
		body.play("hidden");
		body.setHealth(body.getMaxHealth());
		body.teleportTo(at.x, at.y, at.z);
		body.setYRot(180);
		body.yBodyRot = body.yHeadRot = 180;
		Brain.of(body).halt(true).seal(true);
	}

	/** Out of the scene and into the fight, right where the scene left them. */
	private void appear(String look, Vec3 at) {
		Beast body = beast();
		body.teleportTo(at.x, at.y, at.z);
		body.setYRot(180);
		body.yBodyRot = body.yHeadRot = 180;
		body.play("");
		remove(look);
		Brain.of(body).halt(false).seal(false);
	}

	private void sound(Vec3 at, SoundEvent sound, double volume, double pitch) {
		level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, (float) volume, (float) pitch);
	}

	private void bits(Vec3 at, Block block, int many, double wide, double speed) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState()), at.x, at.y, at.z, many, wide, wide * 0.7, wide, speed);
	}

	private void next(Part to) {
		part = to;
		since = 0;
	}

	// ---- Tick by tick ----

	@Override
	protected void tick() {
		since++;
		knots();
		switch (part) {
			case SUMMON -> summon();
			case SINS -> sins();
			case RISE -> rise();
			case SWEEP -> sweep();
			case KNIGHT -> chase(main(), 3.6);
			case WIZARD -> wizard();
			case RECLAIM -> reclaim();
			default -> {
			}
		}
	}

	// ---- One: he doesn't even get up ----

	private void summon() {
		if (once) {
			return;
		}
		once = true;
		show("knight", "story_summon");
		Beasts.SINS.forEach(kind -> show(kind.id, "story_summon"));
		Cutscenes.play("story_summon", Dungeon.fighters(level), O, 0, () -> {
			show("knight", "throne");
			for (int i = 0; i < Beasts.SINS.size(); i++) {
				Beasts.Kind kind = Beasts.SINS.get(i);
				remove(kind.id);
				Vec3 at = O.add(SPOTS[i][0], 0, SPOTS[i][1]);
				Foe foe = Dungeon.raise(level, kind, kind.id, at, strength - 2, Dungeon.layout().boss.id, 2.2F * party);
				foe.mob.setYRot(180);
				foe.mob.yBodyRot = foe.mob.yHeadRot = 180;
				Brain.of(foe.mob).steady().power(Formulas.mobDamage(strength) * 0.62F).waitFor(() -> mayAttack(foe));
				sins.add(foe);
			}
			left = SURVIVE;
			next(Part.SINS);
			say("The Seven Sins", "Nothing kills them while he watches. Survive");
		});
		Cutscenes.during(tick -> {
			if (tick == 20) {
				sound(SEAT, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.5, 0.6);
			}
			for (int i = 0; i < SPOTS.length; i++) {
				int from = 38 + i * 6;
				if (tick >= from && tick < from + 26 && tick % 3 == 0) {
					Vec3 at = O.add(i == 0 ? 0 : Math.signum(SPOTS[i][0]) * (12.5 - (tick - from) * 0.1), 0.6, SPOTS[i][1]);
					bits(at, i % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.MUDDY_MANGROVE_ROOTS, 26, 0.7, 0.2);
					if (tick == from + (3 - from % 3) % 3) {
						sound(at, SoundEvents.DEEPSLATE_BREAK, 2, 0.5);
					}
				}
			}
		});
	}

	/** Only a few of the seven at a time, so there's always somewhere to go. */
	private boolean mayAttack(Foe foe) {
		int most = 2 + (players().size() + 1) / 2;
		return !Status.isHelpless(foe.mob) && sins.stream().filter(other -> other != foe && other.isAttacking()).count() < most;
	}

	private void sins() {
		left--;
		up();
		if (left == 600 || left == 200) {
			say(left / 20 + " seconds", "Stay alive");
		}
		if (left <= 0) {
			next(Part.RISE);
			show("knight", "story_rise");
			sound(SEAT, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 2, 0.5);
			say("He gets up", "And he isn't happy");
		}
	}

	private final Map<Mob, Integer> down = new HashMap<>();

	/** They fall over like anything else. They just don't stay there. */
	private void up() {
		for (Map.Entry<Mob, Integer> one : List.copyOf(down.entrySet())) {
			if (one.getValue() > 1) {
				down.put(one.getKey(), one.getValue() - 1);
				continue;
			}
			down.remove(one.getKey());
			Mob mob = one.getKey();
			mob.setHealth(mob.getMaxHealth());
			((Beast) mob).rest();
			Brain.of(mob).halt(false).seal(false);
			Foe.of(mob).still = false;
		}
	}

	// ---- Two: he does ----

	private void rise() {
		up();
		if (since == 24 || since == 62 || since == 100) {
			sound(SEAT, SoundEvents.CHAIN_STEP, 2, 0.5);
		}
		if (since == 84) { // the sword goes into the floor once
			Beasts.slam(Brain.of(main()), O.add(0, 2.5, 20.3), 2);
			sound(SEAT, SoundEvents.ANVIL_LAND, 1.4, 0.5);
		}
		if (since > 110 && since % 22 == 0) {
			sound(O.add(0, 1, 16), SoundEvents.IRON_GOLEM_STEP, 2, 0.5);
			sound(O.add(0, 1, 16), SoundEvents.GRINDSTONE_USE, 0.7, 0.4);
		}
		if (since >= RISES) {
			next(Part.SWEEP);
			show("knight", "story_sweep");
			show("spillar", "story_sweep");
			say("Jump", "One swing for the whole room");
			Net.mark(level, Area.circle(DRAWN.x, DRAWN.z, 40), O.y, HIT, Net.HARM, true);
		}
	}

	private void sweep() {
		if (since < HIT) {
			up();
			if (since == 30) {
				sound(DRAWN, SoundEvents.RAVAGER_ROAR, 1.4, 0.5);
			}
			return;
		}
		Brain brain = Brain.of(main());
		if (since == HIT) {
			sound(DRAWN, SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.3);
			sound(DRAWN, SoundEvents.TRIDENT_THUNDER.value(), 1.4, 1.2);
			brain.halt(false); // a halted one doesn't get to finish anything
			Beasts.ring(brain, DRAWN, 2, 46, 1.6, 62, (b, player) -> {
			});
			for (Foe foe : sins) {
				Brain.of(foe.mob).seal(false).halt(true);
				down.remove(foe.mob);
				double far = foe.mob.position().distanceTo(DRAWN);
				late(1 + (int) (far / 1.6), () -> {
					sound(foe.mob.position(), SoundEvents.CREAKING_DEATH, 1.6, 0.7);
					bits(foe.mob.position().add(0, 1.4, 0), ((Beast) foe.mob).kind().bits, 60, 0.8, 0.3);
					swept = true;
					foe.mob.kill(level);
				});
			}
			late(4, () -> {
				Vec3 pillar = O.add(-7, 2.6, 14.9);
				bits(pillar, Blocks.STONE, 160, 1.4, 0.5);
				sound(pillar, SoundEvents.DEEPSLATE_BREAK, 3, 0.4);
				sound(pillar, SoundEvents.ANVIL_LAND, 1.4, 0.7);
			});
		}
		if (since == HIT + 34) {
			brain.halt(true).seal(true);
		}
		if (since >= SWEEPS) {
			sins.clear();
			show("spillar", "idle");
			appear("knight", DRAWN);
			beast().stand("idle");
			brain.pause(24).only(1, cleave(), descent(), advance("advance_a"), advance("advance_b"), breaker("breaker_a"), breaker("breaker_b"))
					.phase(0.7, cleave(), descent(), advance("advance_a"), advance("advance_b"), breaker("breaker_a"), breaker("breaker_b"), dash(), decree())
					.phase(0.35, cleave(), descent(), advance("advance_b"), breaker("breaker_a"), breaker("breaker_b"), dash(), dash(), decree()).onPhase(phase -> {
						brain.pause(phase == 1 ? 17 : 11);
						say(phase == 1 ? "He straightens his crown" : "The runes don't go out anymore", phase == 1 ? "Now he means it" : "He's losing, and he knows it");
					});
			next(Part.KNIGHT);
			say(boss.name(), boss.title());
		}
	}

	private boolean swept;

	/** Runs that many ticks later, whatever the Brain is doing. */
	private void late(int ticks, Runnable action) {
		Foe.later(ticks, action);
	}

	// ---- The Knight ----

	private static final Beasts.Touch FLAT = (brain, player) -> Status.put(player, Status.STUN, 14, 1, 0, null);

	private Attack cleave() {
		return Beasts.travels(Beasts.cone(Beasts.move("cleave", 1.74, 3.8), 195, 7.8, 34, 1.6, (brain, player) -> {
		})).weight(1.6);
	}

	/** The hooks stay in the floor for a second. That second is yours. */
	private Attack descent() {
		return Beasts.lane(Beasts.move("descent", 1.6, 4), 1.9, 8.6, 42, 0.3, FLAT).weight(1.3).onStrike(brain -> {
			Vec3 at = Beasts.spot(brain, 0.1, 7);
			brain.hit(brain.aim, 42, 0.3);
			Beasts.slam(brain, at, 2.4);
			Beasts.ring(brain, at, 2, 13, 0.55, 18, (b, player) -> {
			});
			Status.put(brain.mob, Status.EXPOSED, 34, 1, 0, null);
		});
	}

	/** Never looks away from you, and never hurries. Until the end. */
	private Attack advance(String clip) {
		boolean up = clip.endsWith("b");
		return Beasts.travels(Beasts.move(clip, 3.55, 5.4).range(4, 16).every(160).onWarning((brain, tick) -> {
			if (tick < 50) {
				brain.face();
				if (tick % 8 == 0) {
					brain.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 0.4F);
				}
			} else if (tick == 50) {
				brain.aim = Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 1.8, 8.6);
				brain.mark(brain.aim, 21, Net.HARM);
			}
		}).onStrike(brain -> {
			brain.aim = Area.lane(brain.mob.getX(), brain.mob.getZ(), brain.yaw, 1.8, 8);
			Beasts.strike(brain, brain.aim, 37, up ? new Vec3(0, 1.05, 0) : brain.ahead().scale(1.8).add(0, 0.35, 0), (b, player) -> {
			});
			brain.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.5F);
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
		}));
	}

	private void trail(Brain brain) { // what's left of where he just was
		level.sendParticles(new DustParticleOptions(0x5C6470, 2.6F), brain.mob.getX(), brain.mob.getY() + 1.8, brain.mob.getZ(), 26, 0.4, 1, 0.4, 0);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, brain.mob.getX(), brain.mob.getY() + 0.4, brain.mob.getZ(), 5, 0.4, 0.1, 0.4, 0.01);
	}

	private Attack dash() {
		return Beasts.travels(Beasts.lane(Beasts.move("dash", 1.32, 3.4), 2.2, 13, 36, 1.2, (brain, player) -> {
		}).range(5, 14).every(90).onWarning((brain, tick) -> {
			if (tick > 17) {
				trail(brain);
			}
			if (tick == 18) {
				brain.sound(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.6F);
			}
		}).onStrike(brain -> {
			for (ServerPlayer player : brain.inside(brain.aim)) {
				brain.hurt(player, 36, brain.ahead().scale(1.2).add(0, 0.4, 0));
			}
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
			brain.sound(SoundEvents.TRIDENT_HIT, 1.5F, 0.6F);
		}));
	}

	private Attack breaker(String clip) {
		return Beasts.travels(Beasts.lane(Beasts.move(clip, 0.86, 3), clip.endsWith("a") ? 1.6 : 2.8, 7, 25, 0.2, (brain, player) -> Hero.of(player).push(new Vec3(0, 0.75, 0))).range(2, 8).every(50).onWarning((brain, tick) -> {
			if (tick > 9) {
				trail(brain);
			}
		}));
	}

	/** Somebody else's magic, copied badly. It works anyway. */
	private Attack decree() {
		return Beasts.move("decree", 3.5, 6).range(0, 40).every(420).weight(2).onWarn(brain -> {
			Vec3 at = Beasts.spot(brain, 0, 2.5);
			brain.aim = brain.warn(Area.circle(at.x, at.z, 10.8), Net.HARM);
			say("Final Decree", "Get out of the circle");
		}).onWarning((brain, tick) -> {
			if (tick % 14 == 0) {
				brain.sound(SoundEvents.BEACON_ACTIVATE, 1.6F, 0.6F + tick * 0.012F);
			}
			double turn = tick * 0.35;
			Vec3 at = brain.mob.position().add(Math.cos(turn) * (6 - tick * 0.07), 0.4 + tick * 0.05, Math.sin(turn) * (6 - tick * 0.07));
			level.sendParticles(new DustParticleOptions(GREEN, 1.8F), at.x, at.y, at.z, 6, 0.15, 0.15, 0.15, 0);
		}).onStrike(brain -> {
			brain.hit(brain.aim, 60, 1.6);
			shake(brain, 9);
			Spell.ripple(level, brain.mob.position(), 11, GREEN);
		});
	}

	// ---- Three: everything between them. Nobody can move until it's over ----

	/** One piece of the story: which film, who's in it, and where it's played. */
	private record Scene(String film, boolean elsewhere, List<String> cast, Runnable before) {
	}

	private void play(List<Scene> scenes, Runnable then) {
		if (scenes.isEmpty()) {
			then.run();
			return;
		}
		Scene scene = scenes.getFirst();
		List<ServerPlayer> watching = Dungeon.fighters(level);
		Vec3 at = scene.elsewhere ? Rooms.ARENA : O;
		String[] film = scene.film.split(":");
		int from = film.length > 1 ? Integer.parseInt(film[1]) : 0;
		for (int i = 0; i < watching.size(); i++) { // side by side, where everything can be seen
			ServerPlayer player = watching.get(i);
			Dungeon.place(player, level, at.add((i - (watching.size() - 1) / 2.0) * 2.4, 0, scene.elsewhere ? -17 : -5));
		}
		for (String look : List.of("knight", "wizard_d", "crown", "spear", "amalgam", "creatures", "spillar", "throne")) {
			String move = scene.cast.stream().filter(one -> one.startsWith(look + " ")).map(one -> one.substring(look.length() + 1)).findFirst().orElse(null);
			if (move == null) {
				if (!look.equals("spillar") && !look.equals("throne")) {
					remove(look);
				}
				continue;
			}
			if (scene.elsewhere) {
				remove(look);
				actors.put(look, Actor.place(level, look, Rooms.ARENA, 180, move).play(move, from / 20.0, 1));
			} else if (actors.get(look) == null || !actors.get(look).move().equals(move) || move.startsWith("story_")) {
				if (from == 0 || !move.equals("story_death")) {
					show(look, move, move.startsWith("story_") ? from / 20.0 : 0);
				}
			}
		}
		scene.before.run();
		// The first time, you see how it goes. After that a vote skips it.
		boolean known = watching.stream().allMatch(player -> Hero.of(player).progress.bosses.getOrDefault(boss.id(), 0) > 0);
		Runnable after = () -> {
			remove("creatures");
			play(Cutscenes.wasSkipped() ? List.of() : scenes.subList(1, scenes.size()), then);
		};
		if (known) {
			Cutscenes.play(scene.film, watching, at, 0, after);
		} else {
			Cutscenes.playAll(scene.film, watching, at, 0, after);
		}
		Cutscenes.during(tick -> cue(film[0], tick + from));
	}

	private static Scene scene(String film, String... cast) {
		return new Scene(film, false, List.of(cast), () -> {
		});
	}

	private void story() {
		next(Part.STORY);
		hide(beast(), SEAT);
		Status.cleanse(main());
		String wall = "knight wall", spear = "spear idle";
		play(List.of(scene("story_enough", "knight story_enough"), scene("story_cane_a", "knight story_cane_a"), scene("story_pin", "knight story_pin", "spear story_pin"),
				scene("story_arrive", "knight story_arrive", "wizard_d story_arrive", spear),
				new Scene("story_flash1:0:104", false, List.of("wizard_d story_flash1", "spillar whole"), () -> {
				}), new Scene("story_flash1:104", true, List.of("creatures story_flash1"), () -> {
				}), new Scene("story_flash2", false, List.of("knight story_flash2", "wizard_d story_flash2", "crown story_flash2", "spillar whole"), () -> {
				}), scene("story_drain", "knight story_drain", "wizard_d story_drain", "crown story_drain", spear, "spillar idle")), () -> {
					if (!broken) {
						Hall.breakWall(level);
						broken = true;
					}
					show("knight", "wall");
					show("spear", "idle");
					show("spillar", "idle");
					remove("crown", "creatures");
					List<ServerPlayer> all = Dungeon.fighters(level);
					for (int i = 0; i < all.size(); i++) { // skipped or not, everyone starts from the same place
						Dungeon.place(all.get(i), level, O.add((i - (all.size() - 1) / 2.0) * 2.4, 0, -5));
					}
					wizardBegins();
				});
	}

	private boolean broken;

	/** Sounds and dust, at the moment they belong to. */
	private void cue(String film, int tick) {
		double t = tick / 20.0;
		switch (film) {
			case "story_enough" -> {
				if (tick == 30) {
					Vec3 at = O.add(0, 0, 5);
					sound(at, SoundEvents.ANVIL_LAND, 2, 0.4);
					sound(at, SoundEvents.GENERIC_EXPLODE.value(), 2.4, 0.5);
					Abilities.groundBurst(level, at, 9, 90);
					bits(at.add(0, 0.4, 0), Blocks.POLISHED_ANDESITE, 200, 2, 0.6);
				}
			}
			case "story_cane_a" -> {
				if (t < 8.6 && tick % 30 == 14) {
					sound(O.add(0, 1, 17), SoundEvents.IRON_GOLEM_STEP, 1.6, 0.6);
				}
				if (t < 8.6 && tick % 30 == 26) {
					sound(O.add(0, 1, 17), SoundEvents.ANVIL_PLACE, 0.5, 1.3);
				}
				if (tick == 196) {
					sound(SEAT, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.6, 0.6);
				}
			}
			case "story_pin" -> {
				if (tick >= 14 && tick < 74 && (tick - 14) % 13 == 0) {
					sound(SEAT, SoundEvents.BEACON_ACTIVATE, 1.4, 0.7 + tick * 0.01);
				}
				if (tick == 74 && !broken) {
					broken = true;
					Hall.breakWall(level);
					Vec3 at = O.add(12.4, 5.6, 20.9);
					bits(at, Blocks.STONE_BRICKS, 260, 1.5, 0.7);
					level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x - 1, at.y, at.z, 40, 1.5, 1.6, 1.6, 0.03);
					sound(at, SoundEvents.GENERIC_EXPLODE.value(), 3, 0.6);
					sound(at, SoundEvents.TRIDENT_THROW.value(), 3, 0.5);
				}
				if (tick == 80) {
					sound(SEAT, SoundEvents.TRIDENT_HIT, 3, 0.5);
				}
				if (tick == 87) {
					Vec3 at = O.add(-12, 5.4, 20.9);
					bits(at, Blocks.STONE_BRICKS, 120, 0.8, 0.4);
					sound(at, SoundEvents.ANVIL_LAND, 1.6, 0.5);
				}
				if (tick == 92) { // the sword, and it rings for a while
					sound(SEAT, SoundEvents.ANVIL_LAND, 2.4, 0.8);
					sound(SEAT, SoundEvents.BELL_RESONATE, 1.6, 0.7);
				}
			}
			case "story_arrive" -> {
				if (tick % 34 == 8) {
					sound(O.add(0, 4, 20), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6, 0.6);
				}
				petals(O.add(12.5 - Math.min(16, t * 3.4), 4.5, 20.3), 2);
			}
			case "story_flash1" -> {
				if (tick < 78 && tick % 13 == 0) {
					sound(O.add(0, 5, 18), SoundEvents.BEACON_ACTIVATE, 1.6, 0.5 + t * 0.2);
				}
				if (tick == 78) {
					sound(O.add(0, 5, 18), SoundEvents.TOTEM_USE, 2, 0.5);
				}
				if (tick >= 78 && tick < 104) {
					green(O.add(0, 1, 18), (tick - 78) * 1.2);
				}
				if (tick > 116 && tick < 136) { // and it arrives where they lie
					across(Rooms.ARENA, 14 - (tick - 116) * 1.4);
				}
				if (tick > 104 && tick % 11 == 0) {
					sound(Rooms.ARENA.add(0, 1, -6), tick % 22 == 0 ? SoundEvents.CREAKING_SWAY : SoundEvents.BONE_BLOCK_STEP, 1.6, 0.6);
				}
			}
			case "story_flash2" -> {
				if (tick == 68) {
					sound(O.add(0, 2, 7), SoundEvents.TRIDENT_HIT, 2, 0.5);
					sound(O.add(0, 2, 7), SoundEvents.ILLUSIONER_HURT, 1.6, 0.6);
				}
				if (tick == 94) {
					sound(O.add(0, 1, 7), SoundEvents.WOOL_BREAK, 2, 0.5);
				}
				if (tick > 112 && tick < 164 && tick % 7 == 0) {
					sound(O.add(0, 1, 2.5), SoundEvents.AMETHYST_BLOCK_STEP, 1.2, 1.4);
				}
				if (tick == 164 || tick == 272) {
					sound(O.add(1, 1, 2.5), SoundEvents.ARMOR_EQUIP_GOLD.value(), 2, 0.8);
				}
				if (tick > 172 && tick < 204 && tick % 14 == 0) {
					sound(O.add(1, 1, 5), SoundEvents.IRON_GOLEM_STEP, 1.4, 0.6);
				}
			}
			case "story_drain" -> {
				if (tick > 34 && tick < 154 && tick % 5 == 0) {
					Vec3 at = O.add(-11.2, 5.6, 20.9);
					level.sendParticles(new DustParticleOptions(GREEN, 1.4F), at.x, at.y, at.z, 6, 0.4, 0.8, 0.4, 0);
				}
				if (tick > 20 && tick < 130 && tick % (9 + tick / 20) == 0) {
					sound(O.add(-11.5, 4, 21), SoundEvents.CHAIN_HIT, 1.4 - t * 0.12, 0.8);
				}
				if (tick == 40) {
					sound(O.add(-8, 4, 21), SoundEvents.BEACON_AMBIENT, 2, 0.5);
				}
				if (tick == 188) {
					sound(O.add(-11, 7, 21), SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.8);
				}
				if (tick == 206 || tick == 242) {
					sound(O.add(-4, 6, 20.5), SoundEvents.ARMOR_EQUIP_GOLD.value(), 2, tick == 206 ? 1.3 : 0.8);
				}
			}
			case "story_recl_a" -> {
				if (tick >= 100 && tick < 172 && tick % 9 == 0) {
					sound(O.add(-3, 2, 8), tick % 2 == 0 ? SoundEvents.DEEPSLATE_BREAK : SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5);
				}
				if (tick == 157) {
					sound(O.add(-7, 3, 15), SoundEvents.RAVAGER_STEP, 3, 0.4);
				}
				if (tick == 178) {
					sound(O.add(-6, 8, 15), SoundEvents.CREAKING_SWAY, 3, 0.4);
				}
				if (tick == 200) {
					Hall.dropPillar(level);
					Vec3 at = CHARGES.add(0, 1, 0);
					sound(at, SoundEvents.GENERIC_EXPLODE.value(), 4, 0.4);
					sound(at, SoundEvents.ANVIL_LAND, 1.6, 0.4);
					bits(at, Blocks.STONE_BRICKS, 300, 3, 0.7);
					level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 60, 4, 0.8, 3, 0.03);
				}
				if (tick == 226) {
					sound(CHARGES, SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.5);
				}
				if (tick == 246) {
					sound(CHARGES, SoundEvents.DEEPSLATE_BREAK, 2, 0.6);
				}
			}
			case "story_recl_b" -> {
				if (tick == 207) {
					sound(CHARGES, SoundEvents.TOTEM_USE, 4, 0.4);
					sound(CHARGES, SoundEvents.WARDEN_SONIC_BOOM, 3, 0.6);
				}
				if (tick >= 207 && tick < 240) {
					green(CHARGES, (tick - 207) * 1.1);
				}
			}
			case "story_death" -> {
				Vec3 at = O.add(0, 1, 7.5);
				if (tick < 80 && tick % 13 == 0) {
					sound(at, SoundEvents.BEACON_DEACTIVATE, 0.9, 0.8 + tick % 3 * 0.2);
				}
				if (tick == 88 || tick == 95) {
					sound(at, SoundEvents.WOOD_FALL, 2, 0.6);
				}
				if (tick == 146) {
					sound(at, SoundEvents.WOOL_BREAK, 2, 0.5);
				}
				if (tick == 150) {
					sound(at, SoundEvents.ARMOR_EQUIP_GOLD.value(), 2, 1);
				}
				if (tick > 156 && tick < 186 && tick % 6 == 0) {
					sound(at, SoundEvents.AMETHYST_BLOCK_STEP, 1.4, 1.5);
				}
				if (tick > 186 && tick < 252 && tick % Math.max(3, 9 - (tick - 186) / 10) == 0) { // faster and faster, and then nothing
					sound(at, SoundEvents.AMETHYST_BLOCK_STEP, 1.2 - (tick - 186) * 0.012, 1.7);
				}
				if (tick == 308) {
					sound(at, SoundEvents.TOTEM_USE, 2.4, 0.5);
					Dungeon.fighters(level).forEach(player -> Hero.of(player).push(new Vec3(0, 0.15, -0.5)));
				}
				if (tick >= 308 && tick < 344) {
					green(at, (tick - 308) * 1.05);
				}
			}
			case "story_wave" -> {
				if (tick < 300 && tick % 76 > 16 && tick % 76 < 42) {
					across(Rooms.ARENA, 13 - (tick % 76 - 16) * 1.03);
				}
				if (tick == 77) { // the roots along the walls, still looking for something
					roots(false);
				}
				if (tick == 107) {
					roots(true);
				}
				if (tick < 300 && tick % 76 == 30) {
					sound(Rooms.ARENA.add(0, 1, -4), SoundEvents.TOTEM_USE, 1.4, 0.6);
				}
				if (tick < 300 && tick % 76 < 30 && tick % 9 == 0) {
					sound(Rooms.ARENA.add(0, 1, -4), tick % 2 == 0 ? SoundEvents.CREAKING_SWAY : SoundEvents.SKELETON_STEP, 1.4, 0.7);
				}
				if (tick < 300 && tick % 76 == 40) {
					sound(Rooms.ARENA.add(0, 1, -4), SoundEvents.BONE_BLOCK_FALL, 2, 0.6);
				}
			}
			default -> {
			}
		}
	}

	/** A ring of green light that runs over the floor. */
	private void green(Vec3 from, double r) {
		int many = (int) Math.min(70, 14 + r * 3);
		for (int i = 0; i < many; i++) {
			double turn = i * Math.PI * 2 / many + r, x = from.x + Math.cos(turn) * r, z = from.z + Math.sin(turn) * r;
			level.sendParticles(new DustParticleOptions(i % 3 == 0 ? 0xD8FFC8 : GREEN, 3), x, from.y + 0.9, z, 3, 0.2, 0.7, 0.2, 0);
		}
	}

	/** The same thing a long way from where it started: a straight front that comes toward you. */
	private void across(Vec3 middle, double z) {
		for (int i = -10; i <= 10 && z > -1; i++) { // it stops being drawn before it's in your face
			level.sendParticles(new DustParticleOptions(i % 3 == 0 ? 0xD8FFC8 : GREEN, 1.7F), middle.x + i * 1.1, middle.y + 0.8, middle.z + z, 1, 0.4, 0.7, 0.2, 0);
		}
	}

	private void roots(boolean still) {
		for (int i = 0; i < 16; i++) {
			int side = i % 2 == 0 ? 1 : -1;
			double z = 11 - i * 1.4;
			Vec3 from = Rooms.ARENA.add(side * 11, still ? 0.2 : 0, z), to = Rooms.ARENA.add(side * (still ? 5.5 : 3), still ? 0.05 : 2.2 + i % 3 * 0.8, z - 1);
			Grow.ROPE.from(level, Grow.KEYED + 6000 + i, from, to, 0.22, still ? 2.2 : 4);
			Grow.ROPE.from(level, Grow.KEYED + 6100 + i, Rooms.ARENA.add(side * 8, 12, z), Rooms.ARENA.add(side * (still ? 8 : 6.6), still ? 5.5 : 4.4, z + 0.5), 0.14, still ? 2.2 : 4);
		}
	}

	private void petals(Vec3 at, int many) {
		level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y, at.z, many, 0.9, 0.9, 0.9, 0.02);
	}

	// ---- Four: the one who made all of this ----

	private int stance;

	private void wizardBegins() {
		Beast body = beast();
		body.become("wizard_d");
		Dungeon.set(body, Attributes.MAX_HEALTH, 360 * 1.15 * Formulas.mobHealth(strength) * party);
		Dungeon.set(body, Attributes.MOVEMENT_SPEED, 0.23);
		body.setHealth(body.getMaxHealth());
		body.setCustomName(net.minecraft.network.chat.Component.literal("The Grand Wizard"));
		appear("wizard_d", FLOATS);
		body.stand("idle");
		remove("crown");
		Brain brain = Brain.of(body);
		brain.pause(26).only(1, lance("lance_a"), thornwake(), grasp("grasp_a"), bloom(), growth())
				.phase(0.72, lance("lance_a"), lance("lance_b"), thornwake(), grasp("grasp_b"), growth(), ruin(), briarfall(), prison(), lifebinder(), thousand())
				.phase(0.4, lance("lance_b"), growth(), ruin(), briarfall(), prison(), grasp("grasp_b"), lifebinder(), thousand(), cataclysm("cataclysm_a"), cataclysm("cataclysm_b")).onPhase(phase -> {
					stance = phase;
					body.stand(phase == 1 ? "p2" : "p3");
					brain.pause(phase == 1 ? 18 : 11);
					petals(body.position().add(0, 2, 0), 80);
					if (phase == 1) {
						say("The Overgrowth", "The room answers him now");
						overgrow(brain);
					} else {
						say("The Unbound", "He lets go of the staff");
					}
				});
		next(Part.WIZARD);
		say("The Grand Wizard", "He made this place, and everything in it");
	}

	/** Roots come through the walls, and stay. */
	private void overgrow(Brain brain) {
		for (int i = 0; i < 16; i++) {
			int side = i % 2 == 0 ? 1 : -1;
			double z = -38 + i * 3.2;
			Vec3 from = O.add(side * 26, 3 + i % 4 * 1.6, z), to = O.add(side * (17.5 + i % 3), 0.2, z + 3 - i % 5);
			late(i * 3, () -> {
				Grow.SPIKE.to(level, from, to, 0.7, 400);
				sound(from, SoundEvents.DEEPSLATE_BREAK, 1.6, 0.5);
				bits(from, Blocks.STONE_BRICKS, 40, 0.6, 0.3);
			});
		}
	}

	private void wizard() {
		Brain brain = Brain.of(main());
		chase(main(), 9);
		if (ticks % 7 == 0) {
			petals(main().position().add(0, 2.4, 0), 1 + stance * 2);
		}
		if (!done && !brain.isAttacking() && !Brain.isUntouchable(main()) && main().getHealth() < main().getMaxHealth() * 0.3F) {
			done = true;
			startReclaim();
		}
	}

	/** Where whoever he's looking at is, or somewhere in front of him. */
	private Vec3 aimed(Brain brain) {
		ServerPlayer target = brain.target();
		return target == null ? Beasts.spot(brain, 0, 8) : target.position();
	}

	private Attack lance(String clip) {
		boolean fan = clip.endsWith("b");
		return Beasts.move(clip, 1.5, 3.4).range(3, 40).weight(1.5).onWarning((brain, tick) -> {
			if (tick < 12) {
				brain.face();
			} else if (tick == 12) {
				for (int i = fan ? -1 : 0; i <= (fan ? 1 : 0); i++) {
					Vec3 from = brain.mob.position(), way = brain.ahead().yRot(i * 0.3F);
					Beasts.strip(brain, from.add(way), from.add(way.scale(28)), fan ? 1.1 : 1.6, 18, fan ? 26 : 36, way.scale(0.9).add(0, 0.2, 0), (b, player) -> {
					}, () -> Grow.LANCE.to(level, from.add(way).add(0, 2, 0), from.add(way.scale(28)).add(0, 0.9, 0), fan ? 0.5 : 0.8, 0.6));
				}
			}
			spark(brain.mob.position().add(brain.ahead().scale(1.4)).add(0, 2.2, 0), 3, 0.25);
		}).onStrike(brain -> brain.sound(SoundEvents.TRIDENT_THUNDER.value(), 1, 1.7F));
	}

	private void spark(Vec3 at, int many, double wide) {
		level.sendParticles(new DustParticleOptions(GREEN, 1.4F), at.x, at.y, at.z, many, wide, wide, wide, 0);
	}

	private Attack thornwake() {
		return Beasts.lane(Beasts.move("thornwake", 1.6, 4.2), 2, 20, 0, 0, (brain, player) -> {
		}).range(0, 40).every(70).weight(1.2).onStrike(brain -> {
			brain.sound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5F);
			for (int i = stance > 0 ? -1 : 0; i <= (stance > 0 ? 1 : 0); i++) {
				Seraph.wake(brain, brain.mob.position().with(net.minecraft.core.Direction.Axis.Y, O.y), brain.ahead().yRot(i * 0.5F), 20, 1.1, 0.8, 24, 5);
			}
		});
	}

	/** Vines take somebody. Everyone else can cut them down, and so can they. */
	private Attack grasp(String clip) {
		boolean walls = clip.endsWith("b");
		return Beasts.move(clip, 1.6, 5).range(0, 40).every(240).onStrike(brain -> {
			for (ServerPlayer player : some(stance > 1 ? 2 : 1)) {
				Vec3 at = player.position();
				Area area = Area.circle(at.x, at.z, 1.3);
				brain.mark(area, 16, Net.HARM);
				List<Vec3> from = walls ? List.of(new Vec3(O.x - 25.5, O.y + 3, at.z), new Vec3(O.x + 25.5, O.y + 3, at.z)) : List.of(at.add(-1, 17, 0), at.add(1, 17, 0.6));
				brain.after(16, () -> {
					brain.soundAt(at.x, at.z, SoundEvents.VINE_BREAK, 2, 0.5F);
					boolean caught = brain.inside(area).contains(player) && !Hero.of(player).isSafe();
					Vec3 up = at.add(0, walls ? 1.4 : 3.2, 0);
					int key = Grow.KEYED + 5000 + player.getId() * 2;
					for (int i = 0; i < 2; i++) {
						Grow.ROPE.from(level, caught ? key + i : 0, from.get(i), caught ? up.add(0, 1, 0) : at.add(0, 0.4, 0), 0.2, caught ? 3.4 : 0.9);
					}
					if (!caught) {
						return;
					}
					boolean[] free = {false};
					knot(at.add(0.9, 0, 0.9), 0.012, 64, () -> free[0] = true);
					brain.hurt(player, 12, Vec3.ZERO);
					Beasts.hold(brain, player, () -> up, 62, 6, () -> !free[0], () -> {
						Grow.ROPE.from(level, key, from.getFirst(), at, 0.1, 0);
						Grow.ROPE.from(level, key + 1, from.getLast(), at, 0.1, 0);
					});
				});
			}
		});
	}

	private Attack bloom() {
		return Beasts.move("bloom", 1.1, 5.6).range(0, 40).every(150).onStrike(brain -> {
			List<Vec3> spots = new ArrayList<>(players().stream().map(ServerPlayer::position).toList());
			while (spots.size() < 6) {
				spots.add(aimed(brain).add(anywhere(9, 9).subtract(O)));
			}
			for (Vec3 at : spots) {
				Vec3 floor = new Vec3(at.x, O.y + Hall.floor(at.z - O.z), at.z);
				Grow.FLOWER.from(level, 0, floor, new Vec3(1.2, 0, 0), 2, 6);
				Net.mark(level, Area.circle(at.x, at.z, 2.3), floor.y, 26, Net.HARM, true);
				brain.after(26, () -> {
					Beasts.spores(level, floor, 2.3, 30);
					Beasts.pool(brain, floor, 2.3, 4.5, 7, 0xC78AA8, Status.POISON);
					sound(floor, SoundEvents.PUFFER_FISH_BLOW_OUT, 1.2, 0.8);
				});
			}
		});
	}

	/** For anyone who comes too close. */
	private Attack growth() {
		return Beasts.cone(Beasts.move("growth", 1.3, 3.6), 210, 6.8, 26, 1.7, (brain, player) -> {
		}).weight(2).onStrike(brain -> {
			brain.hit(brain.aim, 26, 1.7);
			Vec3 at = brain.mob.position().add(0, 0.02, 0);
			Grow.GRASS.at(level, at, 16, 1.4);
			Beasts.ring(brain, at, 5, 16, 0.6, 14, (b, player) -> {
			});
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
			brain.sound(SoundEvents.AZALEA_LEAVES_BREAK, 2, 0.5F);
		});
	}

	private Attack ruin() {
		return Beasts.move("ruin", 0.7, 4.6).range(3, 40).every(100).weight(1.2).onStrike(brain -> {
			Vec3 from = brain.mob.position().multiply(1, 0, 1).add(0, O.y, 0), way = brain.ahead();
			for (int i = 0; i < 6; i++) {
				Vec3 at = from.add(way.scale(3 + i * 3)).add(way.yRot(1.57F).scale(i % 2 == 0 ? 1 : -1));
				brain.after(1 + i * 7, () -> {
					Grow.FLOWER.from(level, 0, at, new Vec3(0.75, 0, 0), 1.7, 1.2);
					Beasts.at(brain, at, 2, 20, 27, 0.8, Blocks.PINK_PETALS, (b, player) -> {
					});
				});
			}
		});
	}

	private Attack briarfall() {
		return Beasts.move("briarfall", 0.6, 4.8).range(0, 40).every(110).weight(1.2).onStrike(brain -> {
			for (int i = 0; i < 7 + stance * 2; i++) {
				List<ServerPlayer> players = players();
				Vec3 at = i < players.size() ? players.get(i).position() : aimed(brain).add(anywhere(8, 8).subtract(O));
				Seraph.stab(brain, new Vec3(at.x, O.y, at.z), 1.3, 1 + i * 4, 23, 29, 0.6, 6);
			}
		});
	}

	private Attack prison() {
		return Beasts.move("prison", 0.6, 5.2).range(0, 40).every(260).onStrike(brain -> {
			for (ServerPlayer player : some(1 + stance / 2)) {
				Vec3 at = player.position();
				Area area = Area.circle(at.x, at.z, 1.4);
				brain.mark(area, 18, Net.HARM);
				brain.after(18, () -> {
					boolean caught = brain.inside(area).contains(player) && !Hero.of(player).isSafe();
					Grow.CAGE.at(level, at, 1, caught ? 4 : 1.2);
					brain.soundAt(at.x, at.z, SoundEvents.ROOTED_DIRT_BREAK, 2, 0.6F);
					if (caught) {
						boolean[] free = {false};
						knot(at.add(0.8, 0, -0.8), 0.014, 80, () -> free[0] = true);
						Beasts.hold(brain, player, () -> at, 78, 5, () -> !free[0], () -> {
						});
					}
				});
			}
		});
	}

	private final List<Beast> streams = new ArrayList<>();

	/** Drinks from the room. Cut where it comes out of the walls. */
	private Attack lifebinder() {
		int[] cut = {0};
		return new Attack("lifebinder", 30, 105, 6).clip("lifebinder", 0).range(0, 60).every(700).weight(2.2).when(brain -> brain.mob.getHealth() < brain.mob.getMaxHealth() * 0.68F).onWarn(brain -> {
			cut[0] = 0;
			say("Lifebinder", "Cut the roots the light comes from");
		}).onStrike(brain -> {
			double z = Math.max(O.z - 34, Math.min(O.z + 6, brain.mob.getZ() - 6));
			Vec3 heart = brain.mob.position().add(0, 2.4, 0);
			for (int i = 0; i < 4; i++) {
				Vec3 at = new Vec3(O.x + (i % 2 == 0 ? 11 : -11), O.y, z + (i < 2 ? -5 : 5));
				int key = Grow.KEYED + 7000 + i;
				Grow.BRIAR.at(level, at, 1.6, 5.2);
				Grow.STREAM.from(level, key, at.add(0, 1, 0), heart, 0.16, 5.2);
				knot(at, 0.012, 104, () -> {
					Grow.STREAM.from(level, key, at, heart, 0.1, 0);
					sound(at, SoundEvents.BEACON_DEACTIVATE, 1.4, 1.2);
					if (++cut[0] == 4) {
						brain.halt(true).halt(false);
						beast().rest();
						Status.put(brain.mob, Status.EXPOSED, 90, 1, 0, null);
						say("Cut off", "Hit him now");
					}
				});
			}
			brain.sound(SoundEvents.BEACON_AMBIENT, 2, 0.6F);
		}).onActive((brain, tick) -> {
			if (tick % 5 == 0 && tick < 104) {
				brain.mob.heal(brain.mob.getMaxHealth() * 0.0011F * (4 - cut[0]));
			}
		});
	}

	/** One root becomes two, two become four. Only the lines hurt. */
	private Attack thousand() {
		return Beasts.move("thousand", 0.6, 5.6).range(0, 60).every(260).weight(1.3).onStrike(brain -> {
			Vec3 from = brain.mob.position().multiply(1, 0, 1).add(0, O.y, 0);
			for (int i = 0; i < 7; i++) {
				branch(brain, from, i * Math.PI * 2 / 7 + level.getRandom().nextDouble() * 0.4, 0);
			}
			brain.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.4F, 0.4F);
		});
	}

	private void branch(Brain brain, Vec3 from, double turn, int deep) {
		Vec3 way = new Vec3(Math.cos(turn), 0, Math.sin(turn)), to = from.add(way.scale(6.5 - deep));
		if (Math.abs(to.x - O.x) > 25 || to.z < O.z - 43 || to.z > O.z + 13) {
			return;
		}
		Beasts.strip(brain, from, to, 1, 40 - deep * 5, 30, new Vec3(0, 0.6, 0), (b, player) -> {
		}, () -> Grow.SPIKE.to(level, from.add(0, 0.2, 0), to.add(0, 0.2, 0), 0.45, 1.4));
		if (deep < 3) {
			brain.after(5, () -> {
				branch(brain, to, turn + 0.42 + level.getRandom().nextDouble() * 0.2, deep + 1);
				if (deep < 2 || level.getRandom().nextBoolean()) {
					branch(brain, to, turn - 0.42 - level.getRandom().nextDouble() * 0.2, deep + 1);
				}
			});
		}
	}

	/** The walls give in, or the ceiling does. */
	private Attack cataclysm(String clip) {
		boolean roof = clip.endsWith("b");
		return Beasts.move(clip, 1, 7).range(0, 60).every(320).weight(1.6).onWarn(brain -> say("Cataclysmic Growth", roof ? "Look up" : "Jump over it")).onStrike(brain -> {
			brain.sound(SoundEvents.WARDEN_DIG, 2, 0.5F);
			if (roof) {
				for (int i = 0; i < 7; i++) {
					int turn = i;
					brain.after(1 + i * 9, () -> {
						Vec3 at = turn % 2 == 0 ? aimed(brain) : aimed(brain).add(anywhere(7, 7).subtract(O));
						Seraph.stab(brain, new Vec3(at.x, O.y, at.z), 2.4, 1, 24, 42, 1.7, 2.5);
					});
				}
				return;
			}
			// As thick as a tree, from one end of the room to the other.
			Vec3 middle = aimed(brain);
			double from = Math.min(O.z + 12, middle.z + 13), to = Math.max(O.z - 42, middle.z - 15);
			int key = Grow.KEYED + 8000;
			Net.mark(level, Area.lane(O.x - 25, from, -90, 3, 50), O.y, 27, Net.HARM, true);
			java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();
			int last = (int) ((from - to) / 0.6);
			for (int i = 0; i <= last; i++) {
				double z = from - i * 0.6;
				boolean end = i == last;
				int now = i;
				brain.after(27 + i, () -> {
					if (now % 2 == 0 || end) {
						Grow.SPIKE.from(level, key, new Vec3(O.x - 26, O.y + 0.7, z), new Vec3(O.x + 25, O.y + 0.5, z - 1), 1, end ? 0 : 3);
					}
					if (now % 4 == 0) {
						bits(new Vec3(O.x + (level.getRandom().nextDouble() - 0.5) * 40, O.y + 0.4, z), Blocks.STONE_BRICKS, 40, 3, 0.3);
						brain.soundAt(middle.x, z, SoundEvents.ROOTED_DIRT_BREAK, 2, 0.4F);
					}
					for (ServerPlayer player : brain.players()) {
						if (Math.abs(player.getZ() - z) < 1.1 && player.getY() < O.y + 0.75 && hit.add(player)) {
							brain.hurt(player, 44, new Vec3(0, 0.55, -1.2));
						}
					}
				});
			}
		});
	}

	// ---- Five: Reclamation ----

	private void startReclaim() {
		next(Part.RECLAIM);
		hide(beast(), CHARGES);
		beast().setHealth(beast().getMaxHealth() * 0.3F);
		show("wizard_d", "charge");
		left = CHARGE + FORMS;
		reclaimed = ((Beast) body(Beast.TYPE, O.add(0, 0, 4), 0.62, 1, 0.2, ItemStack.EMPTY)).become("amalgam");
		reclaimed.setHealth(reclaimed.getMaxHealth());
		reclaimed.setCustomName(net.minecraft.network.chat.Component.literal("The Reclaimed"));
		reclaimed.play("form");
		Brain brain = Brain.of(reclaimed);
		brain.pause(18).halt(true).seal(true).phase(1, both(), low(), exhale(), devour()).power(Formulas.mobDamage(strength) * 0.85F);
		sound(O.add(0, 2, 4), SoundEvents.WARDEN_EMERGE, 2.4, 0.5);
		say("Reclamation", "Tear it apart before he finishes");
	}

	private void reclaim() {
		left--;
		if (since < FORMS) {
			for (int i = 0; i < 4; i++) {
				double turn = since * 0.21 + i * 1.57, far = 9 * (1 - since / (double) FORMS) + 1;
				bits(O.add(Math.cos(turn) * far, 0.6 + since * 0.03, 4 + Math.sin(turn) * far), i % 2 == 0 ? Blocks.BONE_BLOCK : Blocks.MUDDY_MANGROVE_ROOTS, 5, 0.3, 0.05);
			}
			return;
		}
		if (since == FORMS) {
			reclaimed.rest();
			Brain.of(reclaimed).halt(false).seal(false);
		}
		chase(reclaimed, 5.5);
		if (left % 100 == 0) {
			sound(CHARGES.add(0, 4, 0), SoundEvents.BEACON_ACTIVATE, 2, 0.5 + 1.2 * (1 - left / (double) CHARGE));
		}
		if (left == 400 || left == 200) {
			say(left / 20 + " seconds", "The circles are lining up");
		}
		if (left <= 200 && left % 20 == 0) {
			sound(CHARGES.add(0, 4, 0), SoundEvents.BELL_BLOCK, 3, 1.6 - left * 0.004);
		}
		if (left <= 0) {
			next(Part.FALLEN);
			reclaimed.play("hidden");
			play(List.of(scene("story_recl_b:180", "knight wall", "spear idle", "wizard_d story_recl_b", "amalgam story_recl_b")), () -> Dungeon.wipe(level, "He took it all back"));
		}
	}

	private Attack both() {
		return Beasts.circle(Beasts.move("slam", 1.7, 4.4), 6.8, 3.7, 38, 0.8, FLAT).weight(1.5).onStrike(brain -> {
			Vec3 at = new Vec3(brain.aim.x(), brain.y(), brain.aim.z());
			brain.hit(brain.aim, 38, 0.8);
			Beasts.slam(brain, at, 3.7);
			Beasts.ring(brain, at, 3.7, 16, 0.55, 18, (b, player) -> {
			});
		});
	}

	private Attack low() {
		return Beasts.cone(Beasts.move("sweep", 1.7, 4.2), 180, 9.6, 30, 1.4, (brain, player) -> {
		}).weight(1.3).onStrike(brain -> {
			for (ServerPlayer player : brain.inside(brain.aim)) {
				if (player.getY() < brain.y() + 0.7) {
					brain.hurt(player, 30, Spell.away(brain.mob.position(), player).scale(1.4).add(0, 0.4, 0));
				}
			}
			brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4F);
		});
	}

	/** Two clouds. Between them is the safest place there is. */
	private Attack exhale() {
		return Beasts.move("spores", 1.8, 5.4).range(0, 16).every(150).onWarn(brain -> {
			for (int side = -1; side <= 1; side += 2) {
				Vec3 at = Beasts.spot(brain, side * 4, 6.8);
				brain.warn(Area.circle(at.x, at.z, 3.1), Net.HARM);
			}
		}).onStrike(brain -> {
			for (int side = -1; side <= 1; side += 2) {
				Vec3 at = Beasts.spot(brain, side * 4, 6.8);
				Beasts.spores(level, at, 3, 60);
				Beasts.pool(brain, at, 3.1, 5, 8, 0xC78AA8, Status.POISON);
			}
			brain.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2, 0.4F);
		});
	}

	private Attack devour() {
		return Beasts.circle(Beasts.move("devour", 1.6, 5), 7.6, 2.1, 0, 0, (brain, player) -> {
		}).every(170).onStrike(brain -> {
			brain.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.4F);
			brain.inside(brain.aim).stream().findFirst().ifPresent(player -> {
				float health = brain.mob.getHealth();
				brain.hurt(player, 14, Vec3.ZERO);
				Beasts.hold(brain, player, () -> Beasts.spot(brain, 0, 5).add(0, 5, 0), 40, 9, () -> brain.mob.getHealth() > health - brain.mob.getMaxHealth() * 0.05F, () -> Hero.of(player).push(brain.ahead().scale(0.9).add(0, 0.2, 0)));
			});
		});
	}

	/** It comes apart, right into the pillar he cut. */
	private void toppled() {
		next(Part.FALLEN);
		Brain.of(reclaimed).halt(true).seal(true);
		reclaimed.play("hidden");
		play(List.of(scene("story_recl_a:100", "knight wall", "spear idle", "wizard_d story_recl_a", "amalgam story_recl_a", "spillar story_recl_a")), () -> {
			Hall.dropPillar(level);
			bodies.remove(reclaimed);
			reclaimed.discard();
			remove("amalgam");
			show("spillar", "down");
			appear("wizard_d", CHARGES);
			beast().stand("p3");
			Status.put(main(), Status.EXPOSED, 60, 1, 0, null);
			next(Part.WIZARD);
			say("It didn't hurt him", "But he had to stop. Finish this");
		});
	}

	// ---- Six: the end of it ----

	private void dies() {
		next(Part.END);
		hide(beast(), O.add(0, 0, 4));
		String wall = "knight wall", spear = "spear idle";
		play(List.of(scene("story_death", wall, spear, "wizard_d story_death", "crown story_death"), new Scene("story_wave:0:300", true, List.of("creatures story_wave"), () -> {
		}), new Scene("story_wave:300", false, List.of(wall, spear), () -> {
			show("wizard_d", "story_death", 19.9);
			show("crown", "story_death", 19.9);
		})), () -> {
			show("knight", "wall");
			show("spear", "idle");
			show("wizard_d", "story_death", 19.9);
			show("crown", "story_death", 19.9);
			List<ServerPlayer> all = Dungeon.fighters(level);
			for (int i = 0; i < all.size(); i++) {
				Dungeon.place(all.get(i), level, O.add((i - (all.size() - 1) / 2.0) * 2.4, 0, -5));
			}
			over = true;
			Brain.of(main()).seal(false);
			main().kill(level);
		});
	}

	@Override
	boolean refuseDeath(Mob mob) {
		if (sins.stream().anyMatch(foe -> foe.mob == mob)) {
			if (swept) {
				return false;
			}
			mob.setHealth(1);
			if (!down.containsKey(mob)) {
				down.put(mob, 108);
				Brain.of(mob).halt(true).seal(true);
				Foe.of(mob).still = true;
				((Beast) mob).play("down");
				sound(mob.position(), ((Beast) mob).kind().dies, 1.2, 0.8);
			}
			return true;
		}
		if (mob == reclaimed) {
			mob.setHealth(1);
			if (part == Part.RECLAIM) {
				next(Part.FALLEN);
				Brain.of(mob).halt(true).seal(true);
				late(1, this::toppled);
			}
			return true;
		}
		if (mob != main() || over) {
			return false;
		}
		mob.setHealth(1);
		if (part == Part.KNIGHT) { // not in the middle of somebody's swing
			next(Part.STORY);
			Brain.of(mob).halt(true).seal(true);
			late(1, this::story);
		} else if (part == Part.WIZARD) {
			if (!done) { // whoever is this fast still has to see it
				done = true;
				next(Part.FALLEN);
				Brain.of(mob).halt(true).seal(true);
				late(1, this::startReclaim);
			} else {
				next(Part.END);
				Brain.of(mob).halt(true).seal(true);
				late(1, this::dies);
			}
		}
		return true;
	}

	@Override
	boolean isLast(Mob mob) {
		return mob == main() && part == Part.END && over;
	}

	// ---- What the bar says ----

	@Override
	protected List<Double> marks() {
		return part == Part.KNIGHT ? List.of(0.7, 0.35) : part == Part.WIZARD ? List.of(0.72, 0.4, 0.3) : List.of();
	}

	@Override
	protected void dress(Bar bar) {
		switch (part) {
			case SUMMON, SINS -> {
				bar.name = "The Seven Sins";
				bar.part = Math.max(0, left) / (float) SURVIVE;
				bar.sealed = true;
			}
			case RISE, SWEEP -> {
				bar.name = boss.name();
				bar.part = 1;
				bar.sealed = true;
			}
			case RECLAIM -> {
				bar.name = "The Reclaimed";
				bar.part = reclaimed == null ? 1 : reclaimed.getHealth() / reclaimed.getMaxHealth();
				bar.sealed = since < FORMS;
				bar.color = GREEN;
			}
			case WIZARD -> {
				bar.name = "The Grand Wizard";
				bar.part = main().getHealth() / main().getMaxHealth();
				bar.color = GREEN;
			}
			default -> {
			}
		}
	}

	@Override
	protected String hint() {
		return switch (part) {
			case SINS -> "Survive for " + (left + 19) / 20 + " seconds";
			case RISE -> "He's coming";
			case SWEEP -> "Jump over the blade";
			case RECLAIM -> since < FORMS ? "Everything that's left of them" : "Break it before he finishes: " + (left + 19) / 20 + "s";
			case WIZARD -> done ? "He's nearly done" : "";
			default -> "";
		};
	}

	@Override
	public String part() {
		return part.name();
	}

	@Override
	public void hurry() {
		if (part == Part.SINS) {
			left = 1;
		} else if (part == Part.RECLAIM) {
			left = Math.min(left, 2);
		}
	}
}
