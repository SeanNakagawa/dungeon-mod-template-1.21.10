package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.Beasts;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Foe;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.Hit;
import net.sean.dungeonmod.Layout;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.client.DungeonModClient;

/** Everyone who lives in the Overgrown Catacombs: how they look, that every attack does what it should, how they die, and the first two bosses. */
@SuppressWarnings("UnstableApiUsage")
public class BeastTest extends SystemsTest {
	private static final List<String> BOSSES = List.of("hollowstag", "reliquary", "aurelia", "hanged_seraph", "throne_knight", "grand_wizard", "amalgam", "knot", "vessel", "curtain", "elias", "scripture", "book_shelf", "book_table", "book_jar", "book_orrery", "book_ladder", "book_stand");
	/** These have a test of their own. */
	protected static final List<String> LATEST = List.of("headsman", "procession", "pallbearer", "gatekeeper", "pride", "wrath", "greed", "envy", "sloth", "gluttony", "lust", "cluster", "entangled", "mass");

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(60);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
				player(server).addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000000, 0, false, false));
			});
			context.waitTicks(60);
			hold(ModItems.LONGSWORD);
			sturdy(true);
			camera(CameraType.FIRST_PERSON);
			all();
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	protected void all() {
		step("gallery", () -> gallery(kind -> !LATEST.contains(kind.id)));
		for (Beasts.Kind kind : Beasts.all()) {
			if (!BOSSES.contains(kind.id) && !LATEST.contains(kind.id)) {
				step(kind.id, () -> fights(kind));
			}
		}
		step("wandering", this::wandering);
		for (int floor : new int[] {2, 4}) {
			step("boss of floor " + floor, () -> boss(floor));
		}
	}

	private Foe make(Beasts.Kind kind, String look, double x, double z) {
		return ask(server -> {
			Foe foe = Dungeon.spawnBeast(player(server).level(), kind, look, PIT.add(x, 0, z), 1, -1, List.of());
			Brain.of(foe.mob).quiet();
			return foe;
		});
	}

	protected void gallery(java.util.function.Predicate<Beasts.Kind> which) {
		List<String> looks = new ArrayList<>();
		Beasts.all().stream().filter(kind -> !BOSSES.contains(kind.id)).filter(which).forEach(kind -> looks.addAll(kind.looks));
		context.getInput().lookAt(0, 6);
		for (int i = 0; i < looks.size(); i += 4) {
			at(0, looks.size() < 14 ? -15 : -11, 0);
			List<Foe> row = new ArrayList<>();
			for (int k = i; k < Math.min(looks.size(), i + 4); k++) {
				String look = looks.get(k);
				Foe foe = make(Beasts.of(look), look, (k - i - 1.5) * (looks.size() < 14 ? -6.5 : -4), k - i == 1 || k - i == 2 ? -3 : -2);
				row.add(foe);
				server(server -> {
					foe.mob.setNoAi(true);
					foe.mob.setYRot(160);
					foe.mob.yBodyRot = foe.mob.yHeadRot = 160;
				});
			}
			context.waitTicks(12);
			shot("c0-gallery-" + looks.get(i));
			server(server -> row.forEach(foe -> foe.mob.discard()));
			context.waitTicks(2);
		}
	}

	protected void fights(Beasts.Kind kind) {
		at(0, -9, 0);
		context.getInput().lookAt(0, 8);
		String look = kind.looks.getLast();
		Foe foe = make(kind, look, 0, -5);
		context.waitTicks(3);
		List<String> bad = new ArrayList<>();
		float full = ask(server -> player(server).getMaxHealth());
		context.waitTicks(3);
		List<String> names = ask(server -> Brain.of(foe.mob).names());
		check(!names.isEmpty(), "it can't do anything");
		for (String name : names) {
			double away = switch (name) {
				case "pounce", "lunge", "hook", "scrap", "roots", "shove", "seeds", "walk", "erupt", "drop", "shot", "toss", "snare", "rain", "bloom_drag" -> kind == Beasts.RELICBEARER ? 3.4 : 5;
				case "drag", "haul", "hand", "dark", "loose", "a1" -> kind == Beasts.PRIDE || kind == Beasts.GLUTTONY || kind == Beasts.LUST ? 2.4 : kind == Beasts.SLOTH ? 4 : 5.5;
				case "line", "a1_b" -> 7;
				case "swing", "sentence_hit", "blockdrop" -> 3.6;
				case "cleave", "lid", "bar_a", "a2" -> kind == Beasts.GREED ? 5 : 2.8;
				default -> 1.4 + kind.wide / 3;
			};
			server(server -> {
				ServerPlayer player = player(server);
				Hero.of(player).startFresh();
				player.setHealth(player.getMaxHealth());
				player.teleportTo(PIT.x, PIT.y, PIT.z - 5 - away);
				player.setDeltaMovement(Vec3.ZERO);
				foe.mob.teleportTo(PIT.x, PIT.y, PIT.z - 5);
				foe.mob.setTarget(player);
				foe.wake();
				if (name.equals("rites")) { // someone has to have died first
					Foe other = Dungeon.spawnBeast(player.level(), Beasts.SPORELING, null, PIT.add(3, 0, -3), 1, -1, List.of());
					other.mob.setHealth(0.1F);
					net.sean.dungeonmod.Combat.hit(hero(server), other.mob, Hit.melee(500));
				}
				Brain.of(foe.mob).force(name);
			});
			float least = full;
			boolean pictured = false;
			for (int t = 0; t < 150; t++) {
				context.waitTick();
				float now = ask(server -> player(server).getHealth());
				least = Math.min(least, now);
				if (now < full - 0.01F && !pictured) {
					pictured = true;
					context.waitTicks(1);
					shot("c1-" + kind.id + "-" + name);
				}
				if (!ask(server -> Brain.of(foe.mob).isAttacking()) && t > 80) {
					break;
				}
			}
			System.out.println("POWER " + kind.id + " " + name + " " + Math.round((full - least) * 5));
			boolean harmless = List.of("rattle", "walk", "brace", "block", "burrow", "rites", "harvest", "growth_far", "roll", "bar_a", "bar_b", "pools_a").contains(name) || name.equals("a2") && kind == Beasts.GLUTTONY;
			if (!pictured) {
				shot("c1-" + kind.id + "-" + name);
				if (!harmless) {
					bad.add(name);
				}
			}
		}
		// And its end: dead at once, but there until its last move is over.
		server(server -> {
			player(server).teleportTo(PIT.x, PIT.y, PIT.z - 10);
			foe.mob.teleportTo(PIT.x, PIT.y, PIT.z - 5);
			foe.mob.setHealth(0.2F);
			net.sean.dungeonmod.Combat.hit(hero(server), foe.mob, Hit.melee(500));
		});
		check(ask(server -> !foe.mob.isAlive() && !foe.mob.isRemoved()), "it should be dying");
		context.waitTicks(22);
		shot("c2-" + kind.id + "-death-0");
		context.waitTicks(20);
		shot("c2-" + kind.id + "-death-1");
		context.waitTicks(180);
		check(ask(server -> foe.mob.isRemoved()), "it never went away");
		check(bad.isEmpty(), "these never hit someone standing still: " + bad);
	}

	/** Left to themselves for a while: they come, they attack, and they get where they're going. */
	private void wandering() {
		for (Beasts.Kind kind : List.of(Beasts.BRIARHOUND, Beasts.BRIARBOUND, Beasts.GRAVEBLOOM, Beasts.VIGIL, Beasts.GNARLEROT, Beasts.GRAVE_ARCHER)) {
			at(0, -10, 0);
			Foe foe = ask(server -> {
				ServerPlayer player = player(server);
				player.setHealth(player.getMaxHealth());
				Foe one = Dungeon.spawnBeast(player.level(), kind, null, PIT.add(0, 0, 5), 1, -1, List.of());
				one.wake();
				return one;
			});
			float full = ask(server -> player(server).getHealth());
			boolean hit = false;
			for (int i = 0; i < 100 && !hit; i++) {
				context.waitTicks(4);
				hit = ask(server -> player(server).getHealth()) < full;
				if (i == 12) {
					shot("c3-" + kind.id);
				}
				if (kind == Beasts.VIGIL && i == 20) {
					context.getInput().lookAt(180, 8); // look away
				}
			}
			server(server -> foe.mob.discard());
			context.getInput().lookAt(0, 8);
			check(hit, kind.id + " never got anywhere");
		}
	}

	/** Into the arena, right as its intro begins. */
	protected void goTo(int floor) {
		server(server -> {
			Hero.unlock(player(server), Layout.FLOORS);
			hero(server).startFresh();
		});
		context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.sean.dungeonmod.Net.Act("floor", String.valueOf(floor))));
		context.waitTicks(5);
		server(server -> player(server).teleportTo(0.5, PIT.y, 6.5));
		context.waitTicks(20);
		press(Slot.READY);
		context.waitTicks(3);
		context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 300, "floor " + floor + " didn't start");
		context.waitTicks(10);
		check(ask(Dungeon::skipToBoss), "couldn't skip to the boss");
		context.waitTicks(50);
		shot("d" + floor + "-intro-0");
		context.waitTicks(45);
		shot("d" + floor + "-intro-1");
	}

	protected Beast enter(int floor) {
		goTo(floor);
		waitFor(server -> Dungeon.fight() != null && !Cutscenes.isPlaying(), 400, "the intro never ended");
		sturdy(true);
		camera(CameraType.THIRD_PERSON_BACK);
		return (Beast) ask(server -> Dungeon.boss());
	}

	private void boss(int floor) {
		Beast boss = enter(floor);
		if (floor == 4) {
			context.waitTicks(60);
			shot("d4-waking");
			context.waitTicks(90);
		}
		server(server -> {
			player(server).addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000000, 0, false, false));
			Brain.of(boss).quiet();
		});
		context.waitTicks(40);
		for (float part : new float[] {0.25F}) {
			server(server -> boss.setHealth(boss.getMaxHealth() * part));
			context.waitTicks(95);
			for (String name : ask(server -> Brain.of(boss).names())) {
				server(server -> {
					ServerPlayer player = player(server);
					Hero.of(player).startFresh();
					player.setHealth(player.getMaxHealth());
					boolean far = name.equals("charge") || name.equals("bolt");
					boss.teleportTo(PIT.x, PIT.y, PIT.z);
					player.teleportTo(PIT.x, PIT.y, PIT.z - (far ? 14 : floor == 2 ? 5.5 : 6.5));
					Brain.of(boss).force(name);
				});
				context.getInput().lookAt(0, -4);
				float full = ask(server -> player(server).getHealth()), least = full;
				String at = "d" + floor + "-" + name;
				for (int t = 0; t < 190; t++) {
					context.waitTick();
					least = Math.min(least, ask(server -> player(server).getHealth()));
					if (t == 22 || t == 44 || t == 62) {
						shot(at + "-" + t);
					}
					if (t > 64 && !ask(server -> Brain.of(boss) != null && Brain.of(boss).isAttacking())) {
						break;
					}
				}
				System.out.println("POWER " + at + " " + Math.round((full - least) * 5));
			}
		}
		server(server -> {
			boss.teleportTo(PIT.x, PIT.y, PIT.z);
			player(server).teleportTo(PIT.x, PIT.y, PIT.z - 12);
		});
		clear();
		context.waitTicks(30);
		shot("d" + floor + "-death-0");
		context.waitTicks(50);
		shot("d" + floor + "-death-1");
		home();
	}

	protected void home() {
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 200, "the boss didn't count");
		context.setScreen(() -> null);
		choose();
		context.setScreen(() -> null);
		camera(CameraType.FIRST_PERSON);
		server(server -> player(server).teleportTo(Dungeon.exit().x, Dungeon.exit().y, Dungeon.exit().z));
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 900, "never went home");
		context.waitTicks(20);
	}
}
