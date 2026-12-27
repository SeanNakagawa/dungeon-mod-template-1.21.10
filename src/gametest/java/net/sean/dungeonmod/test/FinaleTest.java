package net.sean.dungeonmod.test;

import java.util.List;

import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Actor;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.Beasts;
import net.sean.dungeonmod.Brain;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Hall;
import net.sean.dungeonmod.HallBlocks;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.Hit;

/** The four newest minibosses, the Seven Sins, the Hanged Seraph, and everything that happens on floor 10. */
@SuppressWarnings("UnstableApiUsage")
public class FinaleTest extends BeastTest {
	@Override
	protected void all() {
		step("blocks", () -> check(ask(server -> HallBlocks.items().size()) == 19, "some blocks are missing"));
		step("creative tab", () -> {
			server(server -> player(server).setGameMode(net.minecraft.world.level.GameType.CREATIVE));
			context.waitTicks(5);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen) {
					screen.setSelectedTab(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.sean.dungeonmod.DungeonMod.id("blocks")));
				}
			});
			context.waitTicks(4);
			shot("a0-blocks-tab");
			context.setScreen(() -> null);
			server(server -> player(server).setGameMode(net.minecraft.world.level.GameType.ADVENTURE));
			context.waitTicks(4);
		});
		step("gallery", () -> gallery(kind -> LATEST.contains(kind.id)));
		step("seraph", this::seraph);
		step("finale", this::finale);
		step("too late", this::tooLate);
		for (Beasts.Kind kind : Beasts.all()) {
			if (LATEST.contains(kind.id)) {
				step(kind.id, () -> fights(kind));
			}
		}
	}

	private String part() {
		return ask(server -> Dungeon.fight() == null ? "" : Dungeon.fight().part());
	}

	/** Stands somewhere in the arena, whole again, looking at a point. */
	private void stand(double x, double y, double z, double lookX, double lookY, double lookZ) {
		Vec3 at = ask(server -> Dungeon.middle()).add(x, y, z), to = ask(server -> Dungeon.middle()).add(lookX, lookY, lookZ).subtract(at.add(0, 1.62, 0));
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

	/** Every attack it has right now, from close by, with pictures. */
	private void attacks(Beast boss, String name, double near) {
		for (String attack : ask(server -> Brain.of(boss).names())) {
			for (int i = 0; i < 300 && (part().startsWith("OPEN") || part().equals("APART")); i++) {
				context.waitTicks(1); // it can't do anything while its vines hang open
			}
			Vec3 from = ask(server -> boss.position().subtract(Dungeon.middle()));
			double z = from.z - near;
			stand(from.x, 0, z, from.x, 3.4, from.z);
			float full = ask(server -> {
				Brain.of(boss).force(attack);
				return player(server).getHealth();
			}), least = full;
			for (int t = 0; t < 150; t++) {
				context.waitTick();
				least = Math.min(least, ask(server -> player(server).getHealth()));
				if (t == 30 || t == 52) {
					shot(name + "-" + attack + "-" + t);
				}
				if (t > 53 && !ask(server -> Brain.of(boss) != null && Brain.of(boss).isAttacking())) {
					break;
				}
			}
			System.out.println("POWER " + name + " " + attack + " " + Math.round((full - least) * 5));
			context.waitTicks(4);
		}
	}

	private void seraph() {
		Beast statue = enter(6);
		context.waitTicks(2);
		server(server -> player(server).addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000000, 0, false, false)));
		waitFor(server -> Dungeon.fight().part().startsWith("CLOSED"), 300, "it never woke up");
		for (int stage = 0; stage < 6; stage++) {
			int now = stage;
			server(server -> Brain.of(statue).quiet());
			context.waitTicks(3);
			float full = ask(server -> statue.getHealth());
			hit(statue, 1);
			check(ask(server -> statue.getHealth()) == full, "the stone got hurt");
			if (stage % 2 == 0 || stage == 5) {
				attacks(statue, "s1-" + stage, 4);
			}
			for (int i = 0; i < 200 && !part().startsWith("OPEN"); i++) {
				server(server -> Dungeon.fight().hurry());
				context.waitTicks(2);
			}
			check(part().equals("OPEN " + stage), "nothing opened: " + part());
			Vec3 at = ask(server -> statue.position().subtract(Dungeon.middle()));
			stand(at.x + 2, 0, at.z - 8, at.x, 3.2, at.z);
			context.waitTicks(12);
			shot("s2-weak-" + stage);
			hit(statue, 1);
			check(ask(server -> statue.getHealth()) < full, "the vines can't be cut");
			hit(statue, 5000);
			if (stage < 5) {
				check(part().equals("APART"), "it didn't come off: " + part());
				context.waitTicks(56);
				shot("s3-off-" + stage);
				waitFor(server -> Dungeon.fight().part().equals("CLOSED " + (now + 1)), 120, "it stayed apart");
				check(ask(server -> statue.isAlive() && statue.look().equals("seraph_" + (now + 1))), "it didn't change");
			} else {
				context.waitTicks(50);
				shot("s4-end-0");
				context.waitTicks(60);
				shot("s4-end-1");
			}
		}
		home();
	}

	/** Watches a scene to its end, with a picture now and then. */
	private void watch(String name, int every) {
		int frame = 0;
		for (int t = 0; t < 4000 && ask(server -> Cutscenes.isPlaying()); t++) {
			if (t % every == every / 2) {
				shot(name + "-" + String.format("%02d", frame++));
			}
			context.waitTick();
		}
	}

	private void finale() {
		goTo(10);
		Beast body = (Beast) ask(server -> Dungeon.boss());
		sturdy(true);
		for (int i = 0; i < 24 && !part().equals("SINS"); i++) {
			context.waitTicks(20);
			shot("f1-summon-" + String.format("%02d", i));
		}
		waitFor(server -> Dungeon.fight().part().equals("SINS"), 60, "nobody came");
		camera(CameraType.FIRST_PERSON);
		stand(0, 0, -34, 0, 6, 0);
		context.waitTicks(8);
		shot("f0-hall-door");
		stand(17, 0, -30, 25, 4, -14);
		context.waitTicks(6);
		shot("f0-hall-aisle");
		stand(0, 0, -20, 0, 14, 6);
		context.waitTicks(6);
		shot("f0-hall-vault");
		stand(0, 2.5, 19, 0, 7, -30);
		context.waitTicks(6);
		shot("f0-hall-back");
		stand(9, 0, 4, 0, 5, 24);
		context.waitTicks(20);
		shot("f0-hall-throne");
		camera(CameraType.THIRD_PERSON_BACK);
		stand(0, 0, -12, 0, 2, 0);
		context.waitTicks(80);
		shot("f2-sins");
		// Nothing keeps them down.
		Mob wrath = ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof Beast beast && beast.look().equals("wrath")).findFirst().orElse(null));
		check(wrath != null, "there's no Wrath");
		hit(wrath, 5000);
		context.waitTicks(3);
		check(ask(server -> wrath.isAlive() && ((Beast) wrath).move().equals("down")), "it should only fall over");
		context.waitTicks(20);
		shot("f2-down");
		waitFor(server -> !((Beast) wrath).move().equals("down") && wrath.getHealth() > wrath.getMaxHealth() * 0.9F, 140, "it never got back up");
		server(server -> Dungeon.fight().hurry());
		waitFor(server -> Dungeon.fight().part().equals("RISE"), 20, "he stayed on his throne");
		stand(5, 0, -4, 0, 5, 20);
		context.waitTicks(70);
		shot("f3-rise-0");
		context.waitTicks(80);
		shot("f3-rise-1");
		waitFor(server -> Dungeon.fight().part().equals("SWEEP"), 100, "he never swung");
		stand(3, 0, -9, -2, 3, 11);
		context.waitTicks(36);
		shot("f3-sweep-0");
		context.waitTicks(18);
		shot("f3-sweep-1");
		context.waitTicks(16);
		shot("f3-sweep-2");
		waitFor(server -> Dungeon.fight().part().equals("KNIGHT"), 160, "the fight never started");
		check(ask(server -> Dungeon.mobs().stream().noneMatch(mob -> mob != Dungeon.boss() && mob.isAlive())), "some of them lived");
		server(server -> Brain.of(body).quiet());
		stand(-8, 0, 6, -7, 4, 15);
		context.waitTicks(4);
		shot("f3-pillar");
		context.waitTicks(20);
		server(server -> body.setHealth(body.getMaxHealth() * 0.3F));
		context.waitTicks(60);
		server(server -> body.teleportTo(Hall.MIDDLE.x, Hall.MIDDLE.y, Hall.MIDDLE.z));
		attacks(body, "f4", 5);
		hit(body, 5000);
		context.waitTicks(4);
		check(part().equals("STORY"), "he should have had enough: " + part());
		watch("f5-story", 36);
		waitFor(server -> Dungeon.fight().part().equals("WIZARD"), 60, "the Wizard never came");
		check(ask(server -> body.look().equals("wizard_d") && body.isAlive() && body.getHealth() == body.getMaxHealth()), "that's not him");
		server(server -> Brain.of(body).quiet());
		stand(0, 0, -2, -4, 5, 20);
		context.waitTicks(10);
		shot("f6-start");
		for (float part : new float[] {1, 0.6F, 0.37F}) {
			server(server -> {
				Brain.of(body).quiet();
				body.setHealth(body.getMaxHealth() * part);
			});
			context.waitTicks(60);
			server(server -> body.teleportTo(Hall.MIDDLE.x, Hall.MIDDLE.y, Hall.MIDDLE.z));
			attacks(body, "f6-" + (part == 1 ? "a" : part > 0.5F ? "b" : "c"), 8);
		}
		server(server -> body.setHealth(body.getMaxHealth() * 0.2F));
		waitFor(server -> Dungeon.fight().part().equals("RECLAIM"), 200, "Reclamation never started");
		stand(0, 0, -14, 0, 6, 12);
		context.waitTicks(50);
		shot("f7-form-0");
		context.waitTicks(60);
		shot("f7-form-1");
		context.waitTicks(50);
		Beast reclaimed = (Beast) ask(server -> Dungeon.fight().bodies().getLast());
		check(reclaimed != body, "nothing stood up");
		server(server -> Brain.of(reclaimed).quiet());
		context.waitTicks(20);
		attacks(reclaimed, "f7", 7);
		stand(0, 0, -14, 0, 6, 12);
		context.waitTicks(20);
		shot("f7-charge");
		hit(reclaimed, 5000);
		context.waitTicks(4);
		watch("f8-topple", 24);
		waitFor(server -> Dungeon.fight().part().equals("WIZARD"), 60, "it didn't stop him");
		stand(3, 0, 0, -1, 4, 18);
		context.waitTicks(16);
		shot("f8-after");
		hit(body, 5000);
		context.waitTicks(4);
		check(part().equals("END"), "that should have been it: " + part());
		watch("f9-end", 40);
		context.waitTicks(20);
		shot("f9-silence");
		check(ask(server -> player(server).level().getEntitiesOfClass(Actor.class, Hall.bounds()).stream().filter(actor -> List.of("knight", "crown", "wizard_d", "spear").contains(actor.look())).count()) == 4, "something that should lie there is gone");
		home();
	}

	private void skip() {
		context.waitTicks(4);
		for (int i = 0; i < 40 && ask(server -> Cutscenes.isPlaying()); i++) {
			act("skip", "");
			context.waitTicks(3);
		}
	}

	/** Everything skipped, and then nobody touches the Reclaimed. */
	private void tooLate() {
		goTo(10);
		Beast body = (Beast) ask(server -> Dungeon.boss());
		sturdy(true);
		skip();
		skip();
		waitFor(server -> Dungeon.fight().part().equals("SINS"), 60, "skipping lost the Sins");
		server(server -> Dungeon.fight().hurry());
		waitFor(server -> Dungeon.fight().part().equals("KNIGHT"), 500, "the Knight never came");
		check(ask(server -> player(server).getHealth() < player(server).getMaxHealth()), "standing still should have hurt");
		hit(body, 5000);
		context.waitTicks(4);
		skip();
		waitFor(server -> Dungeon.fight().part().equals("WIZARD"), 60, "skipping lost the Wizard");
		check(ask(server -> body.look().equals("wizard_d") && !Brain.isUntouchable(body)), "he can't be fought");
		shot("g0-skipped");
		hit(body, 5000);
		waitFor(server -> Dungeon.fight().part().equals("RECLAIM"), 100, "he should always get to do this");
		context.waitTicks(150);
		server(server -> Dungeon.fight().hurry());
		context.waitTicks(6);
		watch("g1-late", 20);
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 100, "nobody should survive that");
		context.waitTicks(20);
		context.setScreen(() -> null);
		choose();
		context.setScreen(() -> null);
	}
}
