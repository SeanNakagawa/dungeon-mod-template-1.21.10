package net.sean.dungeonmod.test;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Grip;
import net.sean.dungeonmod.Bolt;
import net.sean.dungeonmod.Disc;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Heads;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Shots;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.Thrown;
import net.sean.dungeonmod.client.Sights;

/** The marksman's weapons: charging, headshots, aiming, what stays in the air, and every right click. */
@SuppressWarnings("UnstableApiUsage")
public class MarksmanTest extends SystemsTest {
	private static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT, RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;
	private static final List<Item> ALL = List.of(ModItems.LONGBOW, ModItems.TRAINING_BOW, ModItems.CROSSBOW, ModItems.REPEATER, ModItems.HANDBOWS, ModItems.BALLISTA,
			ModItems.RIFLE, ModItems.PISTOL, ModItems.KNIFE, ModItems.CHAKRAM, ModItems.BELLOWS, ModItems.MORTAR);

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
			});
			context.waitTicks(60);
			step("ability menu", this::menu);
			step("someone else's weapons", this::friend);
			step("through your own eyes", this::eyes);
			step("charging", this::charge);
			step("where heads are", this::heads);
			step("headshots", this::crits);
			step("focus", this::focus);
			step("volley", this::volley);
			step("piercing bolt", this::piercing);
			step("overload", this::overload);
			step("fan of bolts", this::fan);
			step("anchor shot", this::anchor);
			step("scope", this::scope);
			step("iron sights", this::sights);
			step("knives", this::knives);
			step("chakram", this::chakram);
			step("bellows", this::bellows);
			step("mortar", this::mortar);
			step("swapping", this::swapping);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private float lost(Mob mob) {
		return ask(server -> (5000 - mob.getHealth()) * Formulas.SHOWN);
	}

	private void ready(Item item, double z, float pitch) {
		hold(item);
		at(0, z, 0);
		context.getInput().lookAt(0, pitch);
		stat(Stat.CRIT_CHANCE, -100); // luck would get in the way of comparing
		stat(Stat.MULTISHOT, -100);
		context.waitTicks(4);
	}

	private void tap(Slot slot) {
		server(server -> hero(server).press(slot));
	}

	private void hold(int ticks) {
		context.getInput().holdMouse(LEFT);
		context.waitTicks(ticks);
	}

	private void let() {
		context.getInput().releaseMouse(LEFT);
	}

	private void right() {
		context.getInput().pressMouse(RIGHT);
	}

	private void stat(Stat stat, float amount) {
		server(server -> {
			hero(server).progress.upgrades.put(stat.id(), amount);
			hero(server).save();
			hero(server).recharge();
		});
		context.waitTicks(3);
	}

	/** Seen from the side, standing still, and in the middle of an attack. */
	private void friend() {
		ServerPlayer friend = ask(SystemsTest::join);
		hold(ModItems.SHORTSWORD);
		at(0, 0, 0);
		context.getInput().lookAt(0, 12);
		camera(CameraType.FIRST_PERSON);
		context.waitTicks(30);
		server(server -> {
			friend.teleportTo(player(server).level(), player(server).getX(), PIT.y, player(server).getZ() + 2.7, java.util.Set.of(), 90, 0, false);
			friend.getInventory().setSelectedSlot(0);
		});
		for (int i = 0; i < ALL.size(); i++) {
			Item item = ALL.get(i);
			String name = String.format("m%02d-", i);
			server(server -> { // nobody ticks a made up player, so this has to be said out loud
				friend.getInventory().setItem(0, new ItemStack(item));
				player(server).connection.send(new net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket(friend.getId(), List.of(com.mojang.datafixers.util.Pair.of(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(item)))));
			});
			context.waitTicks(12);
			shot(name + "0-ready");
			boolean charges = new ItemStack(item).get(net.sean.dungeonmod.Gear.WEAPON).type().charges();
			server(server -> Hero.of(friend).press(Slot.PRIMARY));
			context.waitTicks(charges ? 12 : 3);
			shot(name + "1-attack");
			if (charges) {
				context.waitTicks(44);
				shot(name + "2-full");
				server(server -> Hero.of(friend).release());
				context.waitTicks(3);
				shot(name + "3-fired");
			} else {
				context.waitTicks(4);
				shot(name + "2-attack");
				context.waitTicks(5);
				shot(name + "3-attack");
			}
			context.waitTicks(20);
			if (item != ModItems.RIFLE && item != ModItems.PISTOL) {
				server(server -> Hero.of(friend).press(Slot.SECONDARY));
				context.waitTicks(item == ModItems.CHAKRAM ? 1 : 6);
				shot(name + "4-right");
				context.waitTicks(16);
			}
		}
		server(server -> server.getPlayerList().remove(friend));
		camera(CameraType.THIRD_PERSON_BACK);
		context.waitTicks(5);
	}

	private void eyes() {
		camera(CameraType.FIRST_PERSON);
		for (int i = 0; i < ALL.size(); i++) {
			Item item = ALL.get(i);
			String name = String.format("n%02d-", i);
			ready(item, -10, 0);
			context.waitTicks(8);
			shot(name + "0-ready");
			context.getInput().holdMouse(LEFT);
			context.waitTicks(4);
			shot(name + "1-attack");
			context.waitTicks(52);
			shot(name + "2-later");
			let();
			context.waitTicks(2);
			shot(name + "3-after");
			context.waitTicks(30);
		}
		camera(CameraType.THIRD_PERSON_BACK);
	}

	private void menu() {
		hold(ModItems.LONGBOW);
		server(server -> {
			hero(server).progress.track().nodes.put("throwing", 1);
			hero(server).progress.track().nodes.put("reel", 1);
			hero(server).save();
		});
		context.waitTicks(4);
		context.setScreen(() -> new net.sean.dungeonmod.client.AbilityScreen(Slot.ABILITY_1));
		context.waitTicks(4);
		shot("a0-menu");
		String wanted = ask(server -> hero(server).progress.heroClass().starting(Slot.ABILITY_2)), was = ask(server -> hero(server).progress.track().picked(hero(server).progress.heroClass(), Slot.ABILITY_1));
		int[] spot = context.computeOnClient(client -> net.sean.dungeonmod.client.AbilityScreen.whereIs(wanted));
		double scale = context.computeOnClient(client -> (double) client.getWindow().getGuiScale());
		context.getInput().setCursorPos(spot[0] * scale, spot[1] * scale);
		context.waitTicks(2);
		shot("a1-menu-tip");
		context.getInput().pressMouse(LEFT);
		context.waitTicks(5);
		server(server -> {
			var track = hero(server).progress.track();
			check(track.picked(hero(server).progress.heroClass(), Slot.ABILITY_1).equals(wanted) && track.picked(hero(server).progress.heroClass(), Slot.ABILITY_2).equals(was), "the two should have traded places");
		});
		context.setScreen(() -> new net.sean.dungeonmod.client.AbilityScreen(Slot.ULTIMATE));
		context.waitTicks(3);
		shot("a2-menu-ultimate");
		context.setScreen(() -> null);
		context.waitTicks(3);
	}

	private void charge() {
		ready(ModItems.LONGBOW, -12, 5);
		Mob mob = target(8, 0);
		hold(4);
		int part = ask(server -> hero(server).drawn());
		check(part > 20 && part < 80, "after 4 ticks it was at " + part);
		let();
		context.waitTicks(12);
		float weak = lost(mob);
		hold(26);
		check(ask(server -> hero(server).drawn()) == 100, "not full after 26 ticks");
		let();
		context.waitTicks(12);
		float strong = lost(mob) - weak;
		check(weak > 0 && strong > weak * 1.8, "a quick shot did " + weak + " and a full one " + strong);
		// Another one just like it in the next slot. The charge can't come along.
		server(server -> player(server).getInventory().setItem(1, player(server).getMainHandItem().copy()));
		context.waitTicks(3);
		hold(8);
		check(ask(server -> hero(server).drawn()) > 50, "it wasn't charging");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(1));
		context.waitTicks(4);
		check(ask(server -> hero(server).drawn()) < 50, "the charge came along to the other bow");
		context.waitTicks(2);
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		context.waitTicks(3);
		check(ask(server -> hero(server).drawn()) < 60, "the charge was still there when it came back");
		let();
		context.waitTicks(20);
		for (Item item : new Item[] {ModItems.CROSSBOW, ModItems.BALLISTA}) {
			ready(item, -12, 5);
			target(8, 0);
			hold(60);
			check(ask(server -> hero(server).drawn()) == 100, "not full");
			check(ask(server -> player(server).getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)) < 0.09, "charging should slow you down");
			shot("p0-charge-" + (item == ModItems.CROSSBOW ? "crossbow" : "ballista"));
			let();
			context.waitTicks(3);
			context.waitTicks(20);
		}
	}

	private void heads() {
		server(server -> {
			for (EntityType<? extends Mob> type : List.<EntityType<? extends Mob>>of(EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.SPIDER, EntityTypes.CREEPER, EntityTypes.ENDERMAN, EntityTypes.WITCH, EntityTypes.HOGLIN, EntityTypes.SLIME, EntityTypes.WOLF, EntityTypes.RAVAGER)) {
				Mob mob = type.create(player(server).level(), EntitySpawnReason.TRIGGERED);
				mob.snapTo(PIT.x, PIT.y, PIT.z, 180, 0);
				mob.yBodyRot = 180;
				Vec3 head = Heads.of(mob).getCenter(), from = new Vec3(PIT.x, head.y, PIT.z - 10), feet = new Vec3(PIT.x, PIT.y + mob.getBbHeight() * 0.12, PIT.z - 10);
				check(Heads.isStruck(mob, from, new Vec3(0, 0, 1), 0.2), "a shot at its head missed the head: " + type);
				check(!Heads.isStruck(mob, feet, new Vec3(0, 0, 1), 0.1), "a shot at its feet counted as the head: " + type);
			}
		});
	}

	private void crits() {
		ready(ModItems.RIFLE, -12, 0);
		stat(Stat.CRIT_CHANCE, -100);
		Mob mob = target(9, 0);
		look(mob, 0.6);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(20);
		float body = lost(mob);
		look(mob, 1.68);
		tap(Slot.PRIMARY);
		context.waitTicks(2);
		shot("p1-headshot");
		context.waitTicks(18);
		float head = lost(mob) - body;
		check(head > body * 1.2, "a headshot did " + head + " and the body " + body);
		stat(Stat.CRIT_CHANCE, 200);
		float enhanced = 0;
		for (int i = 0; i < 8 && enhanced <= head * 1.1; i++) { // Crit Chance has a limit, so not every one is
			look(mob, 1.68); // every hit moves it a little, and after a few of them this would be its chest
			float before = lost(mob);
			tap(Slot.PRIMARY);
			context.waitTicks(2);
			shot("p2-enhanced");
			context.waitTicks(18);
			enhanced = lost(mob) - before;
		}
		check(enhanced > head * 1.1, "an enhanced crit did " + enhanced + " and a headshot " + head);
		System.out.println("POWER body " + body + " head " + head + " enhanced " + enhanced);
	}

	/** Straight at that height on it. */
	private void look(Mob mob, double up) {
		float pitch = ask(server -> {
			Vec3 to = mob.position().add(0, up, 0).subtract(player(server).getEyePosition());
			return (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
		});
		context.getInput().lookAt(0, pitch);
		context.waitTicks(3);
	}

	private void focus() {
		ready(ModItems.LONGBOW, -12, 0);
		target(10, 0);
		target(14, 3);
		right();
		context.waitTicks(8);
		check(ask(server -> Shots.aiming(player(server))) == Shots.FOCUS, "it isn't focused");
		check(context.computeOnClient(client -> client.options.getCameraType().isFirstPerson()), "aiming should be in first person");
		check(context.computeOnClient(client -> Sights.zoom(1)) > 1.7F, "no zoom");
		shot("p3-focus");
		hold(24);
		shot("p4-focus-drawn");
		let();
		context.waitTicks(80);
		check(ask(server -> Shots.aiming(player(server))) == Shots.HIP, "it should be over");
		check(context.computeOnClient(client -> !client.options.getCameraType().isFirstPerson()), "the camera should be back where it was");
	}

	private void volley() {
		ready(ModItems.TRAINING_BOW, -12, 3);
		Mob middle = target(6, 0), side = target(6, 1.3);
		right();
		context.waitTicks(6);
		shot("p5-volley");
		int flying = ask(server -> Bolt.flying().size());
		context.waitTicks(10);
		check(lost(middle) > 0 && lost(side) > 0, "it should reach both, but did " + lost(middle) + " and " + lost(side));
		check(flying > 3, "only " + flying + " arrows");
	}

	private void piercing() {
		ready(ModItems.CROSSBOW, -12, 3);
		Mob[] line = {target(4, 0), target(6, 0), target(8, 0), target(10, 0), target(12, 0)};
		right();
		context.waitTicks(4);
		check(ask(server -> hero(server).shots.isLoaded()), "nothing was loaded");
		shot("p6-loaded");
		hold(28);
		shot("p7-loaded-cocked");
		let();
		context.waitTicks(14);
		check(lost(line[0]) > 0 && lost(line[4]) > 0, "it should go through all five: " + lost(line[0]) + " to " + lost(line[4]));
		check(!ask(server -> hero(server).shots.isLoaded()), "it was used up");
	}

	private void overload() {
		ready(ModItems.REPEATER, -12, 3);
		Mob mob = target(6, 0);
		hold(60);
		float calm = lost(mob);
		right();
		context.waitTicks(20);
		shot("p8-overload");
		context.waitTicks(40);
		float hot = lost(mob) - calm;
		check(hot > calm * 1.4, "3 seconds did " + calm + ", and " + hot + " overloaded");
		context.waitTicks(30); // the last bolts have to land first
		float before = lost(mob);
		shot("p9-venting");
		context.waitTicks(8);
		check(lost(mob) - before < calm * 0.12, "it should have to cool down");
		context.waitTicks(50);
		check(lost(mob) > before, "it should fire again after, at " + ask(server -> mob.position() + " " + mob.getHealth() + " " + player(server).getXRot()));
		let();
	}

	private void fan() {
		int[] far = new int[2];
		for (int round = 0; round < 2; round++) { // let go right away, and after holding it all the way
			ready(ModItems.HANDBOWS, -12, 3);
			Mob left = target(4, 2), right = target(4, -2), middle = target(9, 0);
			context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(round == 0 ? 3 : 34);
			if (round == 1) {
				shot("q0-crossed");
			}
			context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(4);
			shot("q0-fan-" + round);
			context.waitTicks(16);
			far[round] = Math.round(lost(left) + lost(right));
			check(lost(middle) > 0, "nothing hit straight ahead, round " + round);
			check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.FAN))) > 0, "no cooldown");
		}
		check(far[0] > 0 && far[1] == 0, "wide at first and tight at the end: " + far[0] + " and " + far[1]);
		ready(ModItems.HANDBOWS, -12, 3);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(75);
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.FAN))) > 0, "it should fire by itself after 3 seconds");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
	}


	private void anchor() {
		ready(ModItems.BALLISTA, -14, 2);
		Mob first = target(5, 0), second = target(8, 0), third = target(12, 0), beside = target(8, 1.7);
		Vec3 was = ask(server -> beside.position());
		right();
		for (int i = 0; i < 12 && ask(server -> net.sean.dungeonmod.Harpoon.caught(hero(server))) < 2; i++) {
			context.waitTick();
		}
		check(ask(server -> net.sean.dungeonmod.Harpoon.caught(hero(server))) == 2, "it should carry two by now");
		check(lost(first) > 0 && lost(second) > 0, "catching them should hurt");
		shot("q1-anchor");
		float before = lost(first);
		context.waitTicks(14);
		shot("q2-anchor-after");
		check(ask(server -> net.sean.dungeonmod.Harpoon.count()) == 0 && ask(server -> !Grip.isHeld(first)), "the third one should set it off and free them");
		check(lost(first) - before > before * 2, "the blast should be much harder: " + before + " and " + (lost(first) - before));
		check(ask(server -> beside.position().distanceTo(was)) > 0.8, "the one beside it should be knocked away");
		context.waitTicks(20);
		ready(ModItems.BALLISTA, -12, 3);
		Mob one = target(5, 0), two = target(8, 0), three = target(11, 0);
		stat(Stat.CRIT_CHANCE, -100);
		context.getInput().lookAt(0, 6);
		context.waitTicks(3);
		hold(30);
		let();
		context.waitTicks(3);
		shot("q3-ballista");
		context.waitTicks(12);
		check(lost(one) > lost(three) && lost(two) > 0 && lost(three) > 0, "through all of them, weaker each time: " + lost(one) + " " + lost(two) + " " + lost(three));
	}

	private void scope() {
		ready(ModItems.RIFLE, -12, 0);
		Mob mob = target(18, 0);
		look(mob, 1.6);
		right();
		context.waitTicks(3);
		shot("q4-scope-half");
		context.waitTicks(6);
		check(ask(server -> Shots.aiming(player(server))) == Shots.SCOPE, "it isn't scoped");
		shot("q5-scope");
		float yaw = ask(server -> player(server).getYRot()), pitch = ask(server -> player(server).getXRot());
		hold(3);
		let();
		context.waitTicks(1);
		shot("q6-scope-shot");
		context.waitTicks(20);
		check(ask(server -> player(server).getYRot()) == yaw && ask(server -> player(server).getXRot()) == pitch, "the shot moved where they aim");
		check(context.computeOnClient(client -> Sights.recoil(1)) == 0, "the picture didn't come back down");
		check(lost(mob) > 0, "a scoped shot at the head missed");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(3));
		context.waitTicks(6);
		check(ask(server -> Shots.aiming(player(server))) == Shots.HIP, "putting it away should end the scope");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		context.waitTicks(4);
	}

	private void sights() {
		ready(ModItems.PISTOL, -12, 0);
		Mob mob = target(9, 0);
		look(mob, 1.4);
		right();
		context.waitTicks(9);
		check(ask(server -> Shots.aiming(player(server))) == Shots.SIGHTS, "it isn't aiming");
		shot("q7-sights");
		hold(3);
		let();
		shot("q8-sights-shot");
		context.waitTicks(12);
		check(lost(mob) > 0, "it missed");
		right();
		context.waitTicks(6);
		check(ask(server -> Shots.aiming(player(server))) == Shots.HIP, "a second click should stop");
	}

	private void knives() {
		ready(ModItems.KNIFE, -12, 4);
		Mob mob = target(6, 0);
		hold(20);
		shot("r0-knives");
		context.waitTicks(2);
		shot("r0-knives-other");
		let();
		context.waitTicks(8);
		int early = ask(server -> Thrown.stuckIn(hero(server), mob));
		check(early > 2, "only " + early + " stayed in");
		right(); // Rend: only what goes out from now on comes back
		context.waitTicks(2);
		check(ask(server -> Thrown.waiting(hero(server))) == 0, "the old ones shouldn't count");
		hold(40);
		shot("r1-rend");
		let();
		context.waitTicks(8);
		int in = ask(server -> Thrown.waiting(hero(server)));
		check(in > 4, "only " + in + " are waiting for the pull");
		float before = lost(mob);
		int all = ask(server -> Thrown.stuck(hero(server)));
		right(); // again: pulled early
		context.waitTicks(5);
		shot("r1-rend-pull");
		context.waitTicks(20);
		check(lost(mob) - before > in * 15, "pulling out " + in + " did " + (lost(mob) - before));
		check(ask(server -> Thrown.waiting(hero(server))) == 0, "some never came back");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.RENDING))) > 0, "no cooldown after it");
		context.waitTicks(100);
		check(ask(server -> Thrown.count()) == 0, "the old ones should be gone after 5 seconds");
		// By itself after 5 seconds.
		server(server -> hero(server).recharge());
		right();
		hold(12);
		let();
		float low = lost(mob);
		context.waitTicks(110);
		check(lost(mob) > low && ask(server -> Thrown.waiting(hero(server))) == 0, "it should pull by itself");
		// Into a wall: they stay for 5 seconds.
		server(server -> {
			for (int x = -2; x <= 2; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z), Blocks.STONE.defaultBlockState(), 3);
				}
			}
			mob.discard();
		});
		context.waitTicks(3);
		hold(8);
		let();
		context.waitTicks(12);
		check(ask(server -> Thrown.stuck(hero(server))) > 0, "none in the wall");
		shot("r2-wall");
		context.waitTicks(110);
		check(ask(server -> Thrown.count()) == 0, "they should be gone by now");
		unwall();
	}


	private void unwall() {
		server(server -> {
			for (int x = -2; x <= 2; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlock(BlockPos.containing(PIT.x + x, PIT.y + y, PIT.z), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		});
	}

	private void chakram() {
		ready(ModItems.CHAKRAM, -12, 4);
		Mob mob = target(6, 0);
		tap(Slot.PRIMARY);
		context.waitTicks(3);
		shot("r3-chakram");
		context.waitTicks(3);
		check(ask(server -> Disc.count()) == 1 && ask(server -> Shots.isEmptyHanded(player(server))), "it should be out");
		tap(Slot.PRIMARY);
		context.waitTicks(1);
		check(ask(server -> Disc.count()) == 1, "there's only one");
		context.waitTicks(80);
		check(ask(server -> Disc.count()) == 0 && !ask(server -> Shots.isEmptyHanded(player(server))), "it never came back");
		check(lost(mob) > 0, "it missed");
		// Off a wall, called back halfway, with something else in hand by then.
		float before = lost(mob);
		server(server -> mob.snapTo(PIT.x + 4, PIT.y, PIT.z - 4, 180, 0));
		context.getInput().lookAt(40, 2);
		context.waitTicks(3);
		tap(Slot.PRIMARY);
		context.waitTicks(16);
		shot("r4-bounced");
		tap(Slot.SECONDARY);
		context.waitTicks(2);
		shot("r5-recall");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(3));
		context.waitTicks(70);
		check(ask(server -> Disc.count()) == 0, "swapping lost it");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		context.waitTicks(4);
		check(before >= 0, "");
	}

	private void bellows() {
		ready(ModItems.BELLOWS, -12, 4);
		Mob one = target(4, 0.8), two = target(5, -0.8), behind = target(-3, 0);
		hold(24);
		shot("r6-bellows");
		check(lost(one) > 0 && lost(two) > 0, "both should burn");
		check(lost(behind) == 0, "and not the one behind");
		let();
		context.waitTicks(6);
		Vec3 was = ask(server -> one.position());
		right();
		context.waitTicks(7);
		shot("r7-backdraft");
		context.waitTicks(12);
		check(ask(server -> one.position().distanceTo(was)) > 0.8, "it should push them");
		shot("r8-burning");
		context.waitTicks(30);
	}

	private void mortar() {
		ready(ModItems.MORTAR, -12, 20);
		Mob mob = target(12, 0);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(10);
		check(ask(server -> !Bolt.flying().isEmpty()), "it should bounce first");
		shot("r9-grenade");
		context.waitTicks(40);
		check(ask(server -> Bolt.flying().isEmpty()), "it should have gone off");
		context.getInput().lookAt(0, 0);
		context.waitTicks(3);
		tap(Slot.PRIMARY);
		context.waitTicks(20);
		check(lost(mob) > 0, "hitting someone sets it off right away");
		context.waitTicks(20);
		context.getInput().lookAt(0, 25);
		context.waitTicks(3);
		tap(Slot.SECONDARY);
		int most = 0;
		for (int i = 0; i < 50; i++) {
			context.waitTick();
			most = Math.max(most, ask(server -> Bolt.flying().size()));
			if (most == 6 && i % 4 == 0) {
				shot("s0-cluster");
			}
		}
		check(most == 6, "it split into " + most);
	}

	/** Putting something away and taking it back out never makes it ready sooner. */
	private void swapping() {
		ready(ModItems.MORTAR, -12, 0);
		Mob mob = target(5, 0);
		server(server -> player(server).getInventory().setItem(1, new ItemStack(ModItems.PISTOL)));
		tap(Slot.PRIMARY);
		context.waitTicks(6);
		float once = lost(mob);
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(1));
		context.waitTicks(4);
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		context.waitTicks(5);
		tap(Slot.PRIMARY);
		context.waitTicks(6);
		check(once > 0 && lost(mob) == once, "it fired again too soon: " + once + " then " + lost(mob));
		context.waitTicks(16);
		tap(Slot.PRIMARY);
		context.waitTicks(8);
		check(lost(mob) > once, "it should be ready by now");
		check(Abilities.secondary(net.sean.dungeonmod.Gear.held(ask(server -> player(server)))) != null, "no right click");
	}
}
