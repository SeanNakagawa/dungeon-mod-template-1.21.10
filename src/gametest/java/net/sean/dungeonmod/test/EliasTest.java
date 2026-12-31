package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Actor;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.Beasts;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.Hit;
import net.sean.dungeonmod.Library;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.client.CutscenePlayer;

/** Floor 9: the library and what breaks in it, what gets out of him, every attack of every stage and every scene. */
@SuppressWarnings("UnstableApiUsage")
public class EliasTest extends BeastTest {
	private static final List<Beasts.Kind> SHADES = List.of(Beasts.CLUSTER, Beasts.ENTANGLED, Beasts.MASS);
	private Library.Place place = Library.ROOM;

	@Override
	protected void all() {
		step("shades", () -> gallery(SHADES::contains));
		for (Beasts.Kind kind : SHADES) {
			step(kind.id, () -> fights(kind));
		}
		step("elias", this::elias);
		step("skipped", this::skipped);
	}

	/** Says so and goes on, because there's a lot of him to look at. */
	private void expect(boolean good, String problem) {
		if (!good) {
			problems.add(problem);
			System.out.println("PROBLEM elias: " + problem);
		}
	}

	private String part() {
		return ask(server -> Dungeon.fight() == null ? "" : Dungeon.fight().part());
	}

	/** Stands somewhere on the plan of the place he's in, whole again, looking at somewhere else on it. */
	private void stand(double x, double y, double z, double lookX, double lookY, double lookZ) {
		Vec3 at = place.at(x, y, z), to = place.at(lookX, lookY, lookZ).subtract(at.add(0, 1.62, 0));
		server(server -> {
			ServerPlayer player = player(server);
			Hero.of(player).startFresh();
			player.setHealth(player.getMaxHealth());
			player.teleportTo(at.x, at.y, at.z);
			player.setDeltaMovement(Vec3.ZERO);
		});
		context.waitTicks(2);
		look(to);
	}

	private void look(Vec3 to) {
		context.getInput().lookAt((float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
	}

	/** Turns to a place on the plan from wherever they are. */
	private void watchAt(double x, double y, double z) {
		Vec3 eye = ask(server -> player(server).getEyePosition());
		Library.Place place = List.of(Library.ROOM, Library.YARD, Library.VOID).stream().min(java.util.Comparator.comparingDouble(one -> one.middle.distanceTo(eye))).orElseThrow(); // scenes take you along
		look(place.at(x, y, z).subtract(eye));
	}

	private void hit(Mob mob, double strength) {
		server(server -> Combat.hit(hero(server), mob, Hit.melee(strength)));
	}

	private void scene(String name, int every, double x, double y, double z) {
		expect(context.computeOnClient(client -> CutscenePlayer.isPlaying()), name + " doesn't play");
		expect(!context.computeOnClient(client -> CutscenePlayer.holdsCamera()), name + " took the camera");
		int frame = 0;
		for (int t = 0; t < 1300 && ask(server -> Cutscenes.isPlaying()); t++) {
			if (t % every == every / 2) {
				watchAt(x, y, z);
				context.waitTick();
				shot(name + "-" + String.format("%02d", frame++));
			}
			context.waitTick();
		}
		expect(!ask(server -> Cutscenes.isPlaying()), name + " never ended");
	}

	private Vec3 plan(Vec3 at) {
		return at.subtract(place.middle);
	}

	/** One attack from this far away, with pictures. Says how much it hurt. */
	private float attack(Beast him, String name, String attack, double near, int... when) {
		server(server -> {
			Vec3 to = place.at(0, 0, place == Library.ROOM ? 0 : 2);
			him.teleportTo(to.x, to.y, to.z);
			Status.end(player(server), Status.WARPED);
			Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && SHADES.contains(beast.kind())).forEach(mob -> mob.kill(player(server).level()));
		});
		stand(1.5, 0, (place == Library.ROOM ? 0 : 2) + near, 0, 1.6, place == Library.ROOM ? 0 : 2);
		float full = ask(server -> {
			player(server).setHealth(player(server).getMaxHealth());
			Brain.of(him).force(attack);
			return player(server).getHealth();
		}), least = full;
		expect(ask(server -> Brain.of(him).doing()).equals(attack), "he can't do " + attack + " here");
		for (int t = 0; t < 230; t++) {
			context.waitTick();
			least = Math.min(least, ask(server -> player(server).getHealth()));
			for (int at : when) {
				if (at == t) {
					shot(name + "-" + attack + "-" + String.format("%03d", t));
				}
			}
			if (t > 40 && !ask(server -> Brain.of(him) != null && Brain.of(him).isAttacking())) {
				break;
			}
		}
		System.out.println("POWER " + name + " " + attack + " " + Math.round((full - least) * 5));
		context.waitTicks(4);
		return full - least;
	}

	private void stage(Beast him, String name, Object... attacks) {
		List<String> harmless = new ArrayList<>();
		for (int i = 0; i < attacks.length; i += 3) {
			String attack = (String) attacks[i];
			float hurt = attack(him, name, attack, ((Number) attacks[i + 1]).doubleValue(), (int[]) attacks[i + 2]);
			for (int again = 0; again < 3 && hurt < 0.5F && attack.equals("unmaking"); again++) { // it comes from the shelves, so you can be between two of them or behind a third
				hurt = attack(him, name, attack, ((Number) attacks[i + 1]).doubleValue());
			}
			if (hurt < 0.5F && !List.of("ward", "spatial", "read", "sees", "struggle", "blink", "pain").contains(attack)) {
				harmless.add(attack);
			}
		}
		expect(harmless.isEmpty(), name + ": these never hit someone standing still: " + harmless);
	}

	private static int[] ticks(int... all) {
		return all;
	}

	private long things(String look) {
		return ask(server -> Dungeon.mobs().stream().filter(mob -> mob.isAlive() && mob instanceof Beast beast && beast.look().startsWith(look)).count());
	}

	private long actors(String look) {
		Vec3 middle = place.middle;
		return ask(server -> player(server).level().getEntitiesOfClass(Actor.class, net.minecraft.world.phys.AABB.ofSize(middle, 90, 80, 90)).stream().filter(actor -> actor.look().startsWith(look)).count());
	}

	private void noShades() {
		server(server -> List.copyOf(Dungeon.mobs()).stream().filter(mob -> mob instanceof Beast beast && SHADES.contains(beast.kind())).forEach(mob -> mob.kill(player(server).level())));
	}

	/** What the room does by itself, for each quarter of the meter. It may get in the way, but it may never hurt. */
	private void unrest() {
		long before = 0;
		expect(actors("loose_chair") == 8, "there should be chairs: " + actors("loose_chair"));
		for (double much : new double[] {0.1, 0.4, 0.65, 0.9}) {
			String name = "l6-unrest-" + Math.round(much * 100);
			noShades();
			server(server -> Dungeon.fight().hurry(much));
			stand(much == 0.4 ? -14 : 3, 0, much == 0.4 ? 5 : 12, much == 0.4 ? -24 : -6, 2.4, much == 0.4 ? -6 : -20);
			int staggers = 0, slow = 0;
			long most = 0;
			float least = 1;
			boolean close = false;
			for (int t = 0; t < 420; t++) {
				context.waitTick();
				boolean slowed = ask(server -> Status.has(player(server), Status.SLOW));
				staggers += slowed && slow == 0 ? 1 : 0;
				slow = slowed ? 1 : 0;
				if (t % 10 == 0) {
					most = Math.max(most, actors("loose_"));
					close |= ask(server -> Dungeon.mobs().stream().anyMatch(mob -> mob instanceof Beast beast && SHADES.contains(beast.kind()) && mob.distanceTo(player(server)) < 9));
					noShades(); // only what the room does counts here
				}
				least = Math.min(least, ask(server -> player(server).getHealth() / player(server).getMaxHealth()));
				if (t % 35 == 30) {
					shot(name + "-" + String.format("%03d", t));
				}
			}
			System.out.println("POWER unrest " + much + ": " + most + " loose, " + staggers + " staggers in 21 s, health " + least + ", a shade close " + close);
			expect(least > 0.98F, "the room shouldn't hurt: " + least + " at " + much);
			expect(most > before, "it should get worse at " + much + ": " + most + " after " + before);
			expect(much > 0.3 || staggers == 0, "it should still be peaceful");
			expect(staggers <= 8, "that's too much shoving at " + much + ": " + staggers);
			expect(much != 0.65 || close, "something should have reached for them");
			before = most;
		}
		// Old wards: a whole shelf takes longer, but never twice as long.
		noShades();
		server(server -> Dungeon.fight().hurry(0.3));
		Beast shelf = (Beast) ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && beast.look().startsWith("book_shelf_0") && plan(mob.position()).distanceTo(new Vec3(17.2, 0, -12)) < 1).findFirst().orElse(null));
		expect(shelf != null, "that shelf should still stand");
		stand(12, 0, -12, 17, 2.4, -12);
		int hits = 0;
		while (shelf != null && hits < 30 && !ask(server -> shelf.isRemoved())) {
			hit(shelf, 1);
			hits++;
			context.waitTicks(3);
			if (hits < 8) {
				shot("l7-ward-" + hits);
			}
			context.waitTicks(8);
		}
		System.out.println("POWER wards: " + hits + " hits for a shelf");
		expect(hits >= 12 && hits <= 19, "a warded shelf took " + hits + " hits");
		// A ladder that comes down by itself.
		noShades();
		server(server -> Dungeon.fight().hurry(0.8));
		stand(16, 0, 14, 25, 2, 11);
		for (int t = 0; t < 900 && actors("book_ladder_1") == 0; t += 4) {
			context.waitTicks(4);
			if (actors("book_ladder_0") > 0) {
				shot("l8-ladder-" + String.format("%03d", t));
			}
		}
		context.waitTicks(4);
		shot("l8-ladder-z");
		expect(actors("book_ladder_1") > 0, "no ladder ever fell");
		// All of it goes to him.
		noShades();
		stand(6, 0, -8, 0, 3, -21);
		for (int t = 0; t < 260; t += 13) {
			context.waitTicks(13);
			shot("l9-pull-" + String.format("%03d", t));
		}
		noShades();
	}

	private void elias() {
		place = Library.ROOM;
		goTo(9);
		context.waitTicks(30);
		shot("l0-intro-2");
		Beast him = (Beast) ask(server -> Dungeon.boss());
		waitFor(server -> !Cutscenes.isPlaying(), 200, "the intro never ended");
		sturdy(true);
		camera(CameraType.FIRST_PERSON);
		shot("l0-intro-3");
		expect(part().equals("STUDY"), "he should be working");
		expect(things("book_") == 56, "the library is missing something: " + things("book_"));

		// The library, before anybody touches it.
		stand(0, 0, 29, 0, 6, -24);
		context.waitTicks(20);
		shot("l1-library-door");
		stand(-3, 0, 14, -27, 4, -4);
		context.waitTicks(6);
		shot("l1-library-west");
		stand(3, 0, -6, 27, 5, 10);
		context.waitTicks(6);
		shot("l1-library-east");
		stand(0, 0, -12, 0, 5, -28);
		context.waitTicks(6);
		shot("l1-library-desk");
		stand(0, 0, -20, 0, 14, 10);
		context.waitTicks(6);
		shot("l1-library-back");

		// Nothing gets to him, but it does get to a jar.
		stand(0, 0, -18, 0, 2, -24);
		long jars = things("book_jar_0");
		hit(him, 50);
		context.waitTicks(4);
		shot("l2-warded");
		context.waitTicks(20);
		expect(ask(server -> him.getHealth() == him.getMaxHealth()), "he shouldn't be hurt");
		expect(things("book_jar") == jars - 1, "his circle should have broken a jar");

		// A shelf falls apart in steps, and only hits count.
		Beast shelf = (Beast) ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && beast.look().startsWith("book_shelf") && plan(mob.position()).distanceTo(new Vec3(-17.2, 0, 10)) < 1).findFirst().orElse(null));
		stand(-12, 0, 10, -17, 3.4, 10);
		context.waitTicks(6);
		shot("l3-shelf-0");
		hit(shelf, 9000);
		context.waitTicks(4);
		hit(shelf, 9000);
		expect(ask(server -> shelf.look()).startsWith("book_shelf_0"), "how hard it is shouldn't matter, or how fast");
		for (int i = 1; i < 12; i++) {
			context.waitTicks(11);
			hit(shelf, 0.1);
			if (i == 4 || i == 8) {
				context.waitTicks(3);
				shot("l3-shelf-" + i / 4);
			}
		}
		context.waitTicks(6);
		shot("l3-shelf-3");
		expect(ask(server -> shelf.isRemoved()) && actors("book_shelf_3") == 1, "it should lie there now");
		for (int round = 0; round < 60 && ask(server -> Dungeon.mobs().stream().noneMatch(mob -> mob instanceof Beast beast && SHADES.contains(beast.kind()))); round++) {
			server(server -> List.copyOf(Dungeon.mobs()).stream().filter(mob -> mob instanceof Beast beast && beast.look().startsWith("book_") && plan(mob.position()).z > 8).forEach(mob -> Combat.hit(hero(server), mob, Hit.melee(0.1))));
			context.waitTicks(11);
			if (round == 3) {
				stand(0, 0, 0, 0, 1.5, -20);
			}
			if (round > 3 && round % 2 == 0) {
				shot("l4-leaks-" + String.format("%02d", round));
			}
		}
		context.waitTicks(10);
		shot("l4-leaks-z");
		expect(things("cluster") > 0, "nothing came out of him");
		context.waitTicks(80);
		unrest();
		stand(0, 0, -10, 0, 1.6, -21);
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(3);
		scene("l5-turning", 20, 0, 1.6, -21);
		context.waitTicks(2);
		expect(part().equals("FIRST") && things("book_") == 0 && actors("book_") >= 55, "what's left of the library should stay: " + actors("book_"));
		server(server -> Brain.of(him).quiet());
		stand(0, 0, 2.6, 0, 1.6, 0);
		server(server -> {
			him.teleportTo(place.middle.x, place.middle.y, place.middle.z);
			him.setYRot(0);
			him.yBodyRot = him.yHeadRot = 0;
		});
		context.waitTicks(12);
		shot("m0-close");
		stage(him, "m1", "rift", 9, ticks(16, 28, 36, 48, 60), "gravitic", 8, ticks(24, 38, 48, 62), "runes", 8, ticks(18, 32, 74, 90, 110), "spatial", 9, ticks(20, 40), "discharge", 6, ticks(12, 21, 25), "ward", 7, ticks(20, 60, 104));
		stand(6, 0, 9, 0, 3, -20);
		server(server -> Status.put(player(server), Status.WARPED, 100, 1, 0, null));
		context.waitTicks(50);
		shot("m1-distorted");

		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		expect(part().equals("APPARITION"), "she never came");
		scene("n1-apparition", 40, 2, 2, -1);
		context.waitTicks(2);
		expect(part().equals("SECOND"), "he should be fighting again");
		expect(actors("loose_") == 0, "he took all of it, so nothing loose should be left: " + actors("loose_"));
		server(server -> Brain.of(him).quiet());
		stage(him, "n2", "rift", 9, ticks(28, 40, 56), "gravitic", 8, ticks(24, 40), "runes", 8, ticks(34, 74, 110), "scripture", 7, ticks(20, 50, 80), "unmaking", 8, ticks(24, 48, 61, 66), "reflection", 9, ticks(24, 34, 46, 80), "read", 5, ticks(20), "sees", 6, ticks(40, 80), "struggle",
				5, ticks(40), "blink", 6, ticks(5, 14), "ward", 7, ticks(40, 104));
		// It stops when you close the book.
		stand(0, 0, 6, 0, 1.6, 0);
		server(server -> {
			him.teleportTo(place.middle.x, place.middle.y, place.middle.z);
			Brain.of(him).force("scripture");
		});
		context.waitTicks(20);
		Beast book = (Beast) ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && beast.look().equals("open_book")).findFirst().orElse(null));
		expect(book != null, "there's no book");
		for (int i = 0; i < 8 && book != null; i++) {
			hit(book, 1);
			context.waitTicks(4);
		}
		expect(book != null && ask(server -> book.isRemoved() && !Brain.of(him).isAttacking()), "the book should have closed");

		// Everything that gets out of him, close by.
		stand(4, 0, 8, 0, 1.6, 0);
		server(server -> him.teleportTo(place.middle.x, place.middle.y, place.middle.z));
		for (int i = 0; i < 14 && ask(server -> Dungeon.mobs().stream().noneMatch(mob -> mob instanceof Beast beast && SHADES.contains(beast.kind()))); i++) {
			context.waitTicks(20);
			shot("n3-emerges-" + String.format("%02d", i));
		}
		context.waitTicks(30);
		shot("n3-emerges-z");

		stand(0, 0, 16, 0, 5, -8);
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		expect(part().equals("SEPARATION"), "he should have lost his patience");
		scene("o1-separation", 30, 0, 5, -8);
		context.waitTicks(2);
		place = Library.YARD;
		expect(part().equals("YARD") && ask(server -> plan(player(server).position()).length() < 34), "nobody is in the schoolyard");
		stand(8, 0, 14, 0, 6, -10);
		context.waitTicks(6);
		shot("o2-yard");
		server(server -> Brain.of(him).quiet());
		stage(him, "o3", "rift", 9, ticks(28, 40, 56), "gravitic", 8, ticks(24, 40), "runes", 8, ticks(34, 74, 100, 116), "discharge", 6, ticks(12, 23, 33), "scripture", 7, ticks(40, 80));
		expect(ask(server -> him.getHealth() > him.getMaxHealth() * 0.9F), "he should be healing");
		server(server -> Combat.hit(hero(server), him, Hit.melee(100000)));
		context.waitTicks(4);
		expect(ask(server -> him.isAlive()) && part().equals("YARD"), "he can't be beaten here");
		stand(-3.4, 0, 0.5, 0, 1.6, -2);
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		expect(part().equals("MEMORY"), "it never ended");
		scene("p1-memory", 40, 0, 1.6, -2);
		context.waitTicks(2);
		place = Library.VOID;
		expect(part().equals("VOID"), "there should be nothing left");
		stand(0, 0, 18, 0, 4, -8);
		context.waitTicks(10);
		shot("p2-void");
		server(server -> Brain.of(him).quiet());
		stage(him, "q1", "voidfall", 9, ticks(20, 36, 44, 70), "rupture", 7, ticks(30, 42, 46), "unbound", 9, ticks(30, 60, 90, 120), "grasp", 7, ticks(20, 44, 60), "oblivion", 9, ticks(40, 70, 78, 82), "damned", 8, ticks(20, 44, 62, 80), "silence", 8, ticks(40, 62, 80, 118), "pain", 5, ticks(30));
		server(server -> him.setHealth(him.getMaxHealth() * 0.4F));
		stage(him, "q2", "voidfall", 9, ticks(40, 60), "rupture", 7, ticks(44, 60), "unbound", 9, ticks(60, 90), "oblivion", 9, ticks(50, 74), "damned", 8, ticks(44, 80), "silence", 8, ticks(60));
		// Behind the tree it can't see you.
		stand(0, 0, -11, 0, 3, 0);
		float whole = ask(server -> {
			him.setHealth(him.getMaxHealth());
			player(server).setHealth(player(server).getMaxHealth());
			Brain.of(him).force("oblivion");
			return player(server).getHealth();
		});
		context.waitTicks(60);
		shot("q3-shadow");
		context.waitTicks(40);
		expect(ask(server -> player(server).getHealth()) > whole * 0.98F, "the shadow should have kept them safe");
		context.waitTicks(60);
		stand(1, 0, 4.4, 1, 1.6, 0);
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		expect(part().equals("REUNION"), "he should have stopped");
		for (int frame = 0; ask(server -> Cutscenes.isPlaying()) && frame < 40; frame++) {
			if (frame > 23) {
				place = Library.ROOM;
				watchAt(3, frame > 25 ? 6 : 1.5, frame > 25 ? -26 : 0);
			} else {
				watchAt(2, 1.5, 0);
			}
			context.waitTick();
			shot("r1-reunion-" + String.format("%02d", frame));
			context.waitTicks(39);
		}
		context.waitTicks(10);
		shot("r2-after");
		home();
	}

	private void skip() {
		context.waitTicks(4);
		for (int i = 0; i < 40 && ask(server -> Cutscenes.isPlaying()); i++) {
			act("skip", "");
			context.waitTicks(3);
		}
	}

	private void on(String to) {
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		skip();
		waitFor(server -> Dungeon.fight().part().equals(to), 30, "skipping lost him before " + to);
	}

	/** Everyone has seen it now, so every scene can be skipped. In between he does whatever he likes. */
	private void skipped() {
		place = Library.ROOM;
		goTo(9);
		sturdy(true);
		skip();
		on("FIRST");
		context.waitTicks(260);
		shot("s1-first");
		System.out.println("POWER s1 stands at " + ask(server -> plan(player(server).position())));
		on("SECOND");
		context.waitTicks(360);
		shot("s2-second");
		on("YARD");
		place = Library.YARD;
		expect(ask(server -> plan(player(server).position()).length() < 34), "skipping left them in the library");
		expect(actors("tree_dead") == 1 && actors("tree_alive") == 0, "the tree should be dead");
		context.waitTicks(260);
		shot("s3-yard");
		on("VOID");
		place = Library.VOID;
		expect(ask(server -> plan(player(server).position()).length() < 34), "skipping left them in the yard");
		context.waitTicks(360);
		shot("s4-void");
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(4);
		skip();
		home();
	}
}
