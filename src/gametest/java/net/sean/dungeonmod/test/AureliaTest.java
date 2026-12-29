package net.sean.dungeonmod.test;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Actor;
import net.sean.dungeonmod.Ballroom;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.Beasts;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.Hit;
import net.sean.dungeonmod.Status;

/** Floor 8 from the first portrait to the last candle: the hall, every part of the fight and every scene in it, and her servants. */
@SuppressWarnings("UnstableApiUsage")
public class AureliaTest extends BeastTest {
	private static final List<Beasts.Kind> SERVANTS = List.of(Beasts.HANDMAID, Beasts.MIRROR_MOTH, Beasts.KEPT_ONE);

	@Override
	protected void all() {
		step("servants", () -> gallery(SERVANTS::contains));
		for (Beasts.Kind kind : SERVANTS) {
			step(kind.id, () -> fights(kind));
		}
		step("aurelia", this::aurelia);
		step("skipped", this::skipped);
	}

	private String part() {
		return ask(server -> Dungeon.fight() == null ? "" : Dungeon.fight().part());
	}

	/** Stands somewhere on the ballroom's plan, whole again, looking at another place on it. */
	private void stand(double x, double y, double z, double lookX, double lookY, double lookZ) {
		Vec3 at = Ballroom.at(x, y, z), to = Ballroom.at(lookX, lookY, lookZ).subtract(at.add(0, 1.62, 0));
		server(server -> {
			ServerPlayer player = player(server);
			Hero.of(player).startFresh();
			player.setHealth(player.getMaxHealth());
			player.teleportTo(at.x, at.y, at.z);
			player.setDeltaMovement(Vec3.ZERO);
		});
		context.waitTicks(2);
		context.getInput().lookAt((float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
	}

	private void hit(Mob mob, double strength) {
		server(server -> Combat.hit(hero(server), mob, Hit.melee(strength)));
	}

	private void watch(String name, int every) {
		int frame = 0;
		for (int t = 0; t < 1000 && ask(server -> Cutscenes.isPlaying()); t++) {
			if (t % every == every / 2) {
				shot(name + "-" + String.format("%02d", frame++));
			}
			context.waitTick();
		}
	}

	/** One attack from this far away, with pictures. Says how much it hurt. */
	private float attack(Beast her, String name, String attack, double near, int... when) {
		Vec3 from = ask(server -> Ballroom.plan(her.position()));
		boolean stage = from.y > 3;
		if (stage) {
			stand(3, 0, -8, 0, 5, -25);
		} else {
			stand(from.x + 1, 0, from.z + (from.z > 10 ? -near : near), from.x, 2, from.z);
		}
		context.waitTicks(attack.equals("gaze") ? 64 : 2); // that one is for whoever stands still
		float full = ask(server -> {
			player(server).setHealth(player(server).getMaxHealth());
			Brain.of(her).force(attack);
			return player(server).getHealth();
		}), least = full;
		for (int t = 0; t < 230; t++) {
			context.waitTick();
			least = Math.min(least, ask(server -> player(server).getHealth()));
			for (int at : when) {
				if (at == t) {
					shot(name + "-" + attack + "-" + String.format("%03d", t));
				}
			}
			if (t > 70 && !ask(server -> Brain.of(her) != null && Brain.of(her).isAttacking())) {
				break;
			}
		}
		System.out.println("POWER " + name + " " + attack + " " + Math.round((full - least) * 5));
		context.waitTicks(4);
		return full - least;
	}

	private Beast find(String look, double x) {
		return (Beast) ask(server -> Dungeon.mobs().stream().filter(mob -> mob.isAlive() && mob instanceof Beast beast && beast.look().startsWith(look) && Math.signum(Ballroom.plan(mob.position()).x) == Math.signum(x))
				.min(java.util.Comparator.comparingDouble(mob -> Math.abs(Ballroom.plan(mob.position()).x - x))).orElse(null));
	}

	private Beast vessel(double x, double z) {
		return (Beast) ask(server -> Dungeon.mobs().stream().filter(mob -> mob.isAlive() && mob instanceof Beast beast && beast.look().startsWith("vessel") && Ballroom.plan(mob.position()).multiply(1, 0, 1).distanceTo(new Vec3(x, 0, z)) < 1)
				.findFirst().orElse(null));
	}

	private long actors(String look) {
		return ask(server -> player(server).level().getEntitiesOfClass(Actor.class, Ballroom.bounds()).stream().filter(actor -> actor.look().equals(look)).count());
	}

	private void aurelia() {
		goTo(8);
		context.waitTicks(40);
		shot("a0-intro-2");
		context.waitTicks(30);
		shot("a0-intro-3");
		Beast her = (Beast) ask(server -> Dungeon.boss());
		waitFor(server -> !Cutscenes.isPlaying(), 200, "the intro never ended");
		sturdy(true);
		server(server -> Brain.of(her).quiet());
		camera(CameraType.FIRST_PERSON);
		stand(0, 0, 19, 0, 6, -25);
		context.waitTicks(10);
		shot("a1-hall-door");
		stand(0, 5, 24, 0, 5, -25);
		context.waitTicks(6);
		check(ask(server -> Ballroom.plan(player(server).position()).y > 4.8), "the gallery has no floor");
		shot("a1-hall-gallery");
		stand(-6, 0, -9, -20, 5, 8);
		context.waitTicks(6);
		shot("a1-hall-west");
		stand(4, 0, 0, 20, 5, 12);
		context.waitTicks(6);
		shot("a1-hall-east");
		stand(0, 4, -23, 0, 6, 25);
		context.waitTicks(6);
		shot("a1-hall-back");

		// Nothing gets through the Dial, and it says where to go instead.
		stand(1, 4, -22.5, 0, 6, -25);
		float full = ask(server -> her.getHealth());
		context.waitTicks(4);
		hit(her, 5);
		context.waitTicks(5);
		shot("a2-dial-near");
		check(ask(server -> her.getHealth()) == full && ask(server -> Brain.isUntouchable(her)), "she got hurt");
		context.waitTicks(12);
		check(ask(server -> Ballroom.plan(player(server).position()).z) > -21.5, "it should have thrown me back");
		stand(-4, 0, -4, 0, 6, -25);
		hit(her, 5);
		context.waitTicks(8);
		shot("a2-dial-far");
		camera(CameraType.THIRD_PERSON_BACK);

		Beast west = vessel(-19.2, -1.2);
		check(west != null, "nobody hangs on the west wall");
		attack(her, "a3", "bolt", 0, 24, 40);
		attack(her, "a3", "curse", 0, 34, 58);
		check(attack(her, "a3", "gaze", 0, 14, 25) > 0, "standing still should have been a mistake");
		attack(her, "a3", "summon", 0, 36, 60);
		check(ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && SERVANTS.contains(beast.kind())).count()) == 2, "her servants didn't come");
		server(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && SERVANTS.contains(beast.kind())).toList().forEach(mob -> mob.kill(player(server).level())));

		camera(CameraType.FIRST_PERSON);
		stand(-13, 0, 1.5, -19.2, 4, -1.2);
		context.waitTicks(6);
		shot("a4-vessel-0");
		hit(west, 1);
		server(server -> Brain.of(her).force("curtain"));
		context.waitTicks(50);
		stand(-9, 0, 2, -14.2, 3, -1.2);
		context.waitTicks(4);
		shot("a4-curtain-0");
		Beast drape = find("curtain", -14.2);
		check(drape != null, "she never drew the curtain");
		hit(drape, 500);
		context.waitTicks(8);
		shot("a4-curtain-1");
		stand(-16.4, 0, -0.2, -19.2, 4, -1.2);
		server(server -> west.setHealth(west.getMaxHealth() * 0.7F));
		for (int i = 0; i < 30 && ask(server -> west.stance().equals("idle")); i++) {
			hit(west, 1);
			context.waitTicks(3);
		}
		check(ask(server -> west.stance().equals("bare") && west.isAlive()), "the roots should have come off first");
		context.waitTicks(8);
		shot("a4-vessel-1");
		hit(west, 5000);
		context.waitTicks(24);
		shot("a4-vessel-2");
		context.waitTicks(50);
		shot("a4-vessel-3");
		check(ask(server -> !west.isAlive()), "they should be free now");
		check(part().equals("YOUTH"), "three are still up there");

		// The high one has to come down first.
		Beast high = vessel(18.6, 13), knot = find("crown", 17.6);
		check(high != null && ask(server -> Ballroom.plan(high.position()).y) > 5, "that one should hang high");
		check(knot != null, "there's nothing to cut");
		stand(13, 0, 14, 18, 4, 15);
		context.waitTicks(4);
		shot("a5-root-0");
		hit(knot, 5000);
		context.waitTicks(26);
		shot("a5-root-1");
		check(ask(server -> Ballroom.plan(high.position()).y) < 1.5, "cutting the root didn't bring it down");
		stand(-12, 5, 25, -17, 8, 24.4);
		context.waitTicks(6);
		shot("a5-gallery");
		for (int i = 0; i < 6 && part().equals("YOUTH"); i++) {
			server(server -> Dungeon.fight().hurry());
			context.waitTicks(10);
		}
		waitFor(server -> Cutscenes.isPlaying(), 40, "she never came down: " + part());
		watch("b0-fall", 22);

		waitFor(server -> Dungeon.fight().part().equals("YOUNG"), 20, "the fight never started");
		server(server -> Brain.of(her).quiet());
		camera(CameraType.THIRD_PERSON_BACK);
		check(ask(server -> her.isAlive() && !Brain.isUntouchable(her) && her.look().equals("aurelia_1") && her.getHealth() == her.getMaxHealth()), "she can't be fought");
		server(server -> her.setHealth(her.getMaxHealth() * 0.9F));
		float before = ask(server -> her.getHealth());
		attack(her, "b1", "bolt", 9, 20);
		check(attack(her, "b1", "drain", 5, 30) > 0, "Life Drain did nothing");
		check(ask(server -> her.getHealth()) <= before, "she healed");
		attack(her, "b1", "ward", 4, 6, 24);
		attack(her, "b1", "vanish", 5, 18, 50);
		hit(her, 1);

		server(server -> her.setHealth(her.getMaxHealth() * 0.1F));
		context.waitTicks(5);
		check(part().equals("AGE"), "she should have looked at her hands: " + part());
		check(Math.abs(ask(server -> her.getHealth() / her.getMaxHealth()) - 0.66F) < 0.01F, "nobody gets past 66% in one go");
		watch("c0-age", 22);
		waitFor(server -> Dungeon.fight().part().equals("AGING"), 20, "she stayed young");
		server(server -> Brain.of(her).quiet());
		check(ask(server -> her.look()).equals("aurelia_2"), "she looks the same");
		attack(her, "c1", "bolt", 9, 20);
		attack(her, "c1", "drain", 5, 30);
		attack(her, "c1", "gaze", 6, 14, 25);
		attack(her, "c1", "ward_breaks", 3, 20, 34, 42, 70);

		server(server -> her.setHealth(her.getMaxHealth() * 0.05F));
		context.waitTicks(5);
		check(part().equals("YEARS") && Math.abs(ask(server -> her.getHealth() / her.getMaxHealth()) - 0.33F) < 0.01F, "nobody gets past 33% either: " + part());
		stand(6, 0, 15, 0, 2, 0);
		context.waitTicks(50);
		shot("d0-years-0");
		check(ask(server -> her.look()).equals("aurelia_1"), "she should be young for a moment");
		context.waitTicks(70);
		shot("d0-years-1");
		waitFor(server -> Dungeon.fight().part().equals("CLOTHS"), 80, "she never got old");
		server(server -> Brain.of(her).quiet());
		context.waitTicks(14);
		shot("d1-storm");
		check(ask(server -> her.look().equals("aurelia_3") && Brain.isUntouchable(her)), "the storm should keep everyone out");
		attack(her, "d1", "runes", 6, 16, 32, 50);

		// One cloth by hand, the way everyone has to, and with nothing in it.
		ItemStack weapon = ask(server -> player(server).getMainHandItem().copy());
		server(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
		context.waitTicks(3);
		stand(-21.6, 0, -8.4, -23.6, 2, -8.4);
		context.waitTicks(8);
		shot("d2-cloth-0");
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(4);
		context.getInput().holdKey(options -> options.keyDown);
		int took = 0;
		while (took < 400 && ask(server -> !Brain.of(her).doing().equals("recoil"))) {
			context.waitTick();
			took++;
			if (took == 40 || took == 90) {
				shot("d2-cloth-" + took);
			}
		}
		context.getInput().releaseKey(options -> options.keyDown);
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		System.out.println("POWER cloth took " + took + " ticks");
		check(took < 400, "the cloth never came down with bare hands");
		server(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, weapon));
		context.waitTicks(14);
		shot("d2-cloth-down");
		stand(-6, 0, 0, 0, 2, -4);
		context.waitTicks(4);
		shot("d3-recoil");
		for (int i = 0; i < 3; i++) {
			server(server -> Dungeon.fight().hurry());
			context.waitTicks(30);
		}
		check(part().equals("CLOTHS"), "the great one is still covered");
		context.waitTicks(40);
		stand(5, 0, -8, 0, 7, -28);
		context.waitTicks(30);
		shot("d4-great");
		server(server -> Dungeon.fight().hurry());
		waitFor(server -> Cutscenes.isPlaying(), 20, "she never looked");
		watch("e0-mirror", 20);

		waitFor(server -> Dungeon.fight().part().equals("THROW"), 20, "she never threw it");
		stand(2, 0, 4, 0, 9, -26);
		context.waitTicks(24);
		shot("e1-throw-0");
		context.waitTicks(20);
		shot("e1-throw-1");
		float whole = ask(server -> player(server).getHealth());
		for (int i = 0; i < 4; i++) {
			context.waitTicks(6);
			shot("e1-throw-" + (i + 2));
		}
		waitFor(server -> Dungeon.fight().part().equals("LAST"), 120, "it never broke");
		float left = ask(server -> player(server).getHealth());
		check(left < whole * 0.4F && left > 0, "that should have hurt a lot, and not killed: " + left + " of " + whole);
		check(actors("shard") == 12 && actors("great_mirror") == 0, "there should be twelve pieces of it");
		server(server -> Brain.of(her).quiet());
		check(ask(server -> !Brain.isUntouchable(her)), "nothing protects her anymore");
		stand(-7, 0, 9, 0, 2, 2);
		context.waitTicks(40);
		shot("f0-last");
		server(server -> her.teleportTo(Ballroom.MIDDLE.x, Ballroom.MIDDLE.y, Ballroom.MIDDLE.z));
		context.waitTicks(4);
		attack(her, "f1", "bolt", 12, 24, 36);
		attack(her, "f1", "recall", 8, 24, 46);
		boolean both = false; // one attack, but the other hand joins in most of the time
		for (int i = 0; i < 3 && !both; i++) {
			attack(her, "f1-both" + i, "bolt", 12, 40, 66);
			context.waitTicks(16); // the clock runs on after she's done
			both = ask(server -> Status.has(player(server), Status.CURSED));
		}
		check(both, "she only ever does one thing at a time");
		server(server -> her.teleportTo(Ballroom.MIDDLE.x, Ballroom.MIDDLE.y, Ballroom.MIDDLE.z));
		attack(her, "f1", "rejuvenation", 7, 60, 120, 134);
		attack(her, "f1", "drain", 5, 30);
		check(actors("shard") == 12, "the pieces should all come back");
		hit(her, 5000);
		context.waitTicks(4);
		check(part().equals("END"), "that should have been it: " + part());
		watch("f2-death", 20);
		context.waitTicks(20);
		shot("f3-silence");
		home();
	}

	private void skip() {
		context.waitTicks(4);
		for (int i = 0; i < 40 && ask(server -> Cutscenes.isPlaying()); i++) {
			act("skip", "");
			context.waitTicks(3);
		}
	}

	/** Everyone has seen it now, so every scene can be skipped, and the fight has to be just as whole afterwards. */
	private void skipped() {
		goTo(8);
		Beast her = (Beast) ask(server -> Dungeon.boss());
		sturdy(true);
		skip();
		check(ask(server -> !Cutscenes.isPlaying()), "the second time it can be skipped");
		for (int i = 0; i < 8 && part().equals("YOUTH"); i++) {
			server(server -> Dungeon.fight().hurry());
			context.waitTicks(6);
		}
		skip();
		waitFor(server -> Dungeon.fight().part().equals("YOUNG"), 30, "skipping lost her");
		context.waitTicks(200); // she does whatever she likes
		server(server -> her.setHealth(1));
		context.waitTicks(4);
		skip();
		waitFor(server -> Dungeon.fight().part().equals("AGING"), 30, "skipping kept her young");
		context.waitTicks(200);
		server(server -> her.setHealth(1));
		waitFor(server -> Dungeon.fight().part().equals("CLOTHS"), 260, "she never got old");
		context.waitTicks(160);
		for (int i = 0; i < 5; i++) {
			server(server -> Dungeon.fight().hurry());
			context.waitTicks(6);
		}
		skip();
		waitFor(server -> Dungeon.fight().part().equals("THROW"), 30, "skipping lost the mirror");
		check(actors("great_mirror") == 1 && actors("dial_3") == 0, "the scene left something behind");
		stand(16, 0, 9.4, 0, 6, -26); // behind a pillar
		float whole = ask(server -> player(server).getHealth());
		waitFor(server -> Dungeon.fight().part().equals("LAST"), 200, "it never broke");
		check(ask(server -> player(server).getHealth()) > whole * 0.5F, "the pillar should have taken it");
		context.waitTicks(300);
		hit(her, 5000);
		context.waitTicks(4);
		skip();
		home();
	}
}
