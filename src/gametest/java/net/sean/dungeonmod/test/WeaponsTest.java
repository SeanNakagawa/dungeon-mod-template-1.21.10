package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Archetype;
import net.sean.dungeonmod.Bolt;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Grip;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.client.DungeonModClient;
import net.sean.dungeonmod.client.Ride;

/** The three weapons modeled in 3D: War Hammer, Guard Spear and Hook Swords. */
@SuppressWarnings("UnstableApiUsage")
public class WeaponsTest extends SystemsTest {
	private static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT, RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;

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
			step("someone else's weapons", this::friend);
			step("hammer swings", this::swings);
			step("hammer goes back", this::back);
			step("earthshatter", this::shatter);
			step("thrust", this::thrust);
			step("lance and release", this::release);
			step("lance and wall", this::wall);
			step("lance and boss", this::boss);
			step("reversal", this::reversal);
			step("vault", this::vault);
			step("lance interrupted", this::interrupted);
			step("hooks and the off hand", this::pair);
			step("weaver and its meter", this::weaver);
			step("passing guard", this::guard);
			step("orbit", this::orbit);
			step("slingshot", this::sling);
			step("shoulder throw", this::slam);
			step("button rules", this::buttons);
			step("first person", this::eyes);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private void down(int button) {
		context.getInput().holdMouse(button);
	}

	private void up(int button) {
		context.getInput().releaseMouse(button);
	}

	private float lost(Mob mob) {
		return ask(server -> 5000 - mob.getHealth());
	}

	private boolean isHeld(Mob mob) {
		return ask(server -> Grip.isHeld(mob));
	}

	private void ready(Item item, double z) {
		hold(item);
		at(0, z, 0);
		context.getInput().lookAt(0, 5);
		context.waitTicks(3);
	}

	/** Free from the grip, able to act, and not inside a wall. */
	private void fine(Mob mob, String when) {
		server(server -> {
			check(!Grip.isHeld(mob), when + " it's still held");
			check(mob.level().noCollision(mob), when + " it's stuck in something");
		});
	}

	private void friend() {
		ServerPlayer friend = ask(SystemsTest::join);
		hold(ModItems.SHORTSWORD);
		at(0, 0, 0);
		context.waitTicks(30);
		record Look(Item item, Slot slot, String name, int[] at) {
		}
		for (Look look : List.of(new Look(ModItems.HAMMER, Slot.PRIMARY, "hammer", new int[] {0, 6, 4, 4, 5, 20}), new Look(ModItems.GATEBREAKER, Slot.SECONDARY, "smash", new int[] {0, 9, 3, 3}),
				new Look(ModItems.SPEAR, Slot.PRIMARY, "spear", new int[] {0, 3, 2}), new Look(ModItems.HOOK_SWORDS, Slot.PRIMARY, "hooks", new int[] {0, 4, 3, 3}))) {
			server(server -> {
				friend.teleportTo(player(server).level(), player(server).getX(), PIT.y, player(server).getZ() + 3.6, java.util.Set.of(), 90, 0, false);
				friend.getInventory().clearContent();
				friend.getInventory().setItem(0, new ItemStack(look.item));
				friend.getInventory().setSelectedSlot(0);
				Hero.of(friend).recharge();
			});
			context.waitTicks(10);
			for (int i = 0; i < look.at.length; i++) {
				if (i == 1) {
					server(server -> Hero.of(friend).press(look.slot));
				}
				context.waitTicks(Math.max(1, look.at[i]));
				shot("w01-" + look.name + "-" + i);
			}
			context.waitTicks(12);
		}
		server(server -> server.getPlayerList().remove(friend));
		context.waitTicks(5);
	}

	// ---- Hammer ----

	private void swings() {
		ready(ModItems.HAMMER, -10);
		shot("w02-drag");
		Mob mob = target(2.4, 0);
		down(LEFT);
		context.waitTicks(8);
		shot("w03-first-swing");
		context.waitTicks(5);
		check(lost(mob) > 0, "the first swing missed");
		Vec3 flew = ask(server -> mob.position().subtract(player(server).position()));
		check(flew.x > 0.15, "it should fly to their left, the way the hammer goes, but went " + flew.x);
		shot("w04-first-swing-end");
		int[] stages = new int[5];
		for (int t = 0; t < 90; t++) {
			stages[ask(server -> hero(server).arms.hammerStage())]++;
			context.waitTick();
		}
		check(ask(server -> hero(server).arms.hammerStage()) == 4, "it never got to the top");
		System.out.println("POWER hammer ticks at each stage: " + java.util.Arrays.toString(stages));
		check(stages[1] >= stages[2] && stages[2] >= stages[3], "every stage should be faster");
		server(server -> mob.discard());
		Mob next = target(2.4, 0);
		for (int i = 0; i < 20 && lost(next) == 0; i++) {
			context.waitTick();
		}
		context.waitTicks(3);
		check(ask(server -> Status.has(next, Status.STUN)), "stage four should knock it down");
		shot("w05-knocked-down");
		up(LEFT);
		context.waitTicks(8);
		check(ask(server -> hero(server).arms.hammerStage()) == 0, "letting go should lose the Momentum");
	}

	private void back() {
		ready(ModItems.HAMMER, -10);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(24);
		check(ask(server -> hero(server).arms.isHammerUp()), "it should stay in front of them after the first swing");
		shot("w06-held");
		camera(CameraType.THIRD_PERSON_FRONT);
		shot("w07-held-front");
		camera(CameraType.THIRD_PERSON_BACK);
		context.waitTicks(12);
		check(ask(server -> hero(server).arms.isHammerUp()), "it went back too soon");
		context.waitTicks(10);
		shot("w08-going-back");
		check(!ask(server -> hero(server).arms.isHammerUp()), "after a second and a half it should go back");
		context.waitTicks(14);
		shot("w09-dragging-again");
	}

	private void shatter() {
		float[] dealt = new float[2];
		for (int full = 0; full < 2; full++) {
			ready(ModItems.HAMMER, -10);
			if (full == 1) {
				down(LEFT);
				waitFor(server -> hero(server).arms.hammerStage() == 4, 160, "no Momentum");
			}
			Mob near = target(2.2, 0), far = target(7, 0);
			press(Slot.SECONDARY);
			up(LEFT);
			context.waitTicks(9);
			shot("w10-raise-" + full);
			context.waitTicks(6);
			shot("w11-shatter-" + full);
			context.waitTicks(8);
			dealt[full] = lost(near);
			check((lost(far) > 0) == (full == 1), full == 1 ? "a full one should reach 5 blocks from where it lands" : "an empty one shouldn't reach that far");
			check(ask(server -> hero(server).arms.hammerStage()) == 0, "it should use up all the Momentum");
			check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.SHATTER))) > 20, "no cooldown");
			server(server -> {
				near.discard();
				far.discard();
			});
		}
		check(dealt[1] > dealt[0] * 2, "Momentum should make it hit much harder: " + dealt[0] + " and " + dealt[1]);
	}

	// ---- Spear ----

	private void thrust() {
		ready(ModItems.SPEAR, -10);
		shot("w12-spear");
		Mob front = target(4.3, 0), behind = target(5.4, 0), beside = target(3.5, 1.3);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(4);
		shot("w13-thrust");
		context.waitTicks(4);
		check(lost(front) > 0, "it should reach 4 blocks");
		check(lost(behind) > 0 && lost(behind) < lost(front) * 0.85, "the one right behind should take about half: " + lost(front) + " and " + lost(behind));
		check(lost(beside) == 0, "it's a thrust, not a sweep");
	}

	private List<Mob> charge(int many, double z) {
		ready(ModItems.SPEAR, z);
		List<Mob> line = new ArrayList<>();
		for (int i = 0; i < many; i++) {
			line.add(target(6 + i * 1.4, 0));
		}
		down(RIGHT);
		context.waitTicks(4);
		check(ask(server -> hero(server).arms.isCharging()), "it isn't charging");
		return line;
	}

	private void caught(int many) {
		waitFor(server -> hero(server).arms.caught() >= many, 50, "should have caught " + many);
	}

	private void release() {
		List<Mob> line = charge(2, -14);
		Mob side = target(8, 0.95);
		caught(2);
		context.waitTicks(3);
		shot("w14-carried");
		check(context.computeOnClient(client -> client.options.getCameraType()) == CameraType.THIRD_PERSON_BACK, "wrong camera");
		check(isHeld(line.getFirst()) && !isHeld(side), "wrong ones on the spear");
		float before = lost(line.getFirst());
		server(server -> net.sean.dungeonmod.Combat.hit(hero(server), line.getFirst(), net.sean.dungeonmod.Hit.melee(1)));
		check(lost(line.getFirst()) == before, "nobody can hurt someone on the spear");
		up(RIGHT);
		context.waitTicks(8);
		shot("w15-release");
		context.waitTicks(10);
		for (Mob mob : line) {
			fine(mob, "after the release");
			check(ask(server -> Status.has(mob, Status.BLEED)), "it should bleed");
		}
		check(lost(side) > 0, "the one beside the line should be shoved");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.LANCE))) > 60, "no cooldown");
		check(context.computeOnClient(client -> Ride.doing()).equals("NONE"), "still riding");
	}

	private void wall() {
		BlockPos spot = BlockPos.containing(PIT.add(0, 0, 4));
		server(server -> {
			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().setBlock(spot.offset(x, y, 0), Blocks.STONE.defaultBlockState(), 3);
				}
			}
		});
		List<Mob> line = charge(3, -10);
		caught(3);
		waitFor(server -> !hero(server).arms.isCharging(), 60, "the wall didn't stop it");
		context.waitTicks(2);
		shot("w16-wall");
		up(RIGHT);
		for (Mob mob : line) {
			fine(mob, "after the wall");
		}
		context.waitTicks(16);
		server(server -> {
			for (int x = -3; x <= 3; x++) {
				for (int y = 0; y < 4; y++) {
					player(server).level().removeBlock(spot.offset(x, y, 0), false);
				}
			}
		});
	}

	private void boss() {
		ready(ModItems.SPEAR, -12);
		Mob boss = target(9, 0);
		server(server -> net.sean.dungeonmod.Brain.give(boss).steady());
		down(RIGHT);
		context.waitTicks(4);
		waitFor(server -> !hero(server).arms.isCharging(), 50, "a boss should stop it");
		check(!isHeld(boss), "nobody carries a boss");
		up(RIGHT);
		context.waitTicks(16);
		server(server -> net.sean.dungeonmod.Brain.clearAll());
	}

	private void reversal() {
		List<Mob> line = charge(2, -14);
		caught(2);
		context.waitTicks(4);
		press(Slot.PRIMARY);
		for (int i = 0; i < 6; i++) {
			context.waitTicks(i == 0 ? 3 : 4);
			shot("w17-reversal-" + i);
		}
		up(RIGHT);
		context.waitTicks(10);
		for (Mob mob : line) {
			fine(mob, "after the reversal");
			check(lost(mob) > 90, "it should hurt, but did " + lost(mob));
		}
	}

	private void vault() {
		List<Mob> line = charge(5, -14);
		caught(5);
		context.waitTicks(3);
		shot("w18-five");
		press(Slot.PRIMARY);
		for (int i = 0; i < 9; i++) {
			context.waitTicks(i == 0 ? 3 : 5);
			shot("w19-vault-" + i);
		}
		up(RIGHT);
		context.waitTicks(12);
		int hurt = 0;
		for (Mob mob : line) {
			fine(mob, "after the vault");
			hurt += lost(mob) > 90 ? 1 : 0;
		}
		check(hurt >= 4, "the landing should hit nearly everyone, not " + hurt);
		// Nobody caught: left click only stops it.
		server(server -> line.forEach(Mob::discard));
		ready(ModItems.SPEAR, -14);
		down(RIGHT);
		context.waitTicks(8);
		press(Slot.PRIMARY);
		context.waitTicks(4);
		check(!ask(server -> hero(server).arms.isCharging()), "it should just stop");
		up(RIGHT);
	}

	private void interrupted() {
		for (int how = 0; how < 3; how++) {
			List<Mob> line = charge(how == 2 ? 5 : 2, -14);
			caught(how == 2 ? 5 : 2);
			context.waitTicks(3);
			int now = how;
			if (how == 2) { // another weapon in the middle of a vault
				press(Slot.PRIMARY);
				context.waitTicks(9);
			}
			server(server -> {
				if (now == 1) {
					Status.put(player(server), Status.STUN, 10, 1, 0, null);
				} else {
					player(server).getInventory().setItem(0, new ItemStack(ModItems.SHORTSWORD));
				}
			});
			context.waitTicks(5);
			up(RIGHT);
			for (Mob mob : line) {
				fine(mob, "after being interrupted " + how);
			}
			check(context.computeOnClient(client -> Ride.doing()).equals("NONE"), "still riding " + how);
			server(server -> line.forEach(Mob::discard));
			context.waitTicks(12);
		}
	}

	// ---- Hook Swords ----

	private void pair() {
		ready(ModItems.HOOK_SWORDS, -10);
		server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.STINGING_ORB)));
		context.waitTicks(6);
		shot("w20-hooks");
		camera(CameraType.THIRD_PERSON_FRONT);
		shot("w21-hooks-front");
		camera(CameraType.THIRD_PERSON_BACK);
		check(ask(server -> Gear.orb(player(server)) == null), "the off hand should do nothing");
		check(ask(server -> player(server).getOffhandItem().is(ModItems.STINGING_ORB)), "it should still be there");
		server(server -> player(server).getInventory().setItem(0, new ItemStack(ModItems.LONGSWORD)));
		context.waitTicks(4);
		check(ask(server -> Gear.orb(player(server)) != null), "it should work again with something else out");
		server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY));
	}

	private void weaver() {
		ready(ModItems.HOOK_SWORDS, -10);
		check(ask(server -> hero(server).arms.hookMeter()) == 0, "it should start empty");
		Mob a = target(2, 0), b = target(2.1, 0.7);
		down(LEFT);
		for (int i = 0; i < 6; i++) {
			context.waitTicks(i == 0 ? 5 : 5);
			shot("w22-weaver-" + i);
		}
		context.waitTicks(8);
		up(LEFT);
		context.waitTicks(4);
		float after = ask(server -> hero(server).arms.hookMeter());
		System.out.println("POWER hooks: one combo on two dealt " + lost(a) + " and " + lost(b) + ", meter " + after);
		check(after >= 30 && after % 3 == 0, "3% for each enemy hit, but it's at " + after);
		check(ask(server -> Status.has(a, Status.BLEED)), "the X should make it bleed");
		server(server -> hero(server).arms.setHookMeter(80));
		context.waitTicks(95);
		check(ask(server -> hero(server).arms.hookMeter()) == 80, "it should hold for five seconds");
		context.waitTicks(16);
		float one = ask(server -> hero(server).arms.hookMeter());
		context.waitTicks(20);
		float two = ask(server -> hero(server).arms.hookMeter());
		check(Math.abs(one - two - 20) < 2.1, "it should lose 20% a second, not " + (one - two));
	}

	private void guard() {
		ready(ModItems.HOOK_SWORDS, -10);
		Mob mob = target(6, 0);
		server(server -> hero(server).arms.setHookMeter(100));
		press(Slot.SECONDARY);
		context.waitTicks(1);
		check(ask(server -> hero(server).arms.hooksDoing()).equals("guard"), "letting go should guard, but it's " + ask(server -> hero(server).arms.hooksDoing()));
		check(Math.abs(ask(server -> hero(server).arms.hookMeter()) - 35) < 1, "it costs 65");
		// A shot from the front during the parry goes back.
		server(server -> Bolt.from(mob).at(player(server).position().add(0, 1.2, 1.6)).speed(1).onHit((who, far) -> net.sean.dungeonmod.Combat.strike(mob, (ServerPlayer) who, 40)).fire(new Vec3(0, 0, -1)));
		context.waitTicks(2);
		shot("w23-parry");
		context.waitTicks(8);
		shot("w24-guard-left");
		check(ask(server -> player(server).getHealth() == player(server).getMaxHealth()), "that should have been parried");
		check(lost(mob) > 0, "a parried shot should go back where it came from");
		context.waitTicks(7);
		shot("w25-guard-right");
		context.waitTicks(20);
		// Not enough for a second one.
		press(Slot.SECONDARY);
		context.waitTicks(3);
		check(!ask(server -> hero(server).arms.hooksDoing()).equals("guard"), "35% isn't enough");
	}

	private void orbit() {
		ready(ModItems.HOOK_SWORDS, -10);
		Mob front = target(3, 0), behind = target(-3, 0);
		server(server -> hero(server).arms.setHookMeter(100));
		down(RIGHT);
		context.waitTicks(6);
		shot("w26-listening");
		check(ask(server -> hero(server).arms.hooksDoing()).equals("listen"), "it should be listening");
		down(LEFT);
		for (int i = 0; i < 9; i++) {
			context.waitTicks(i < 2 ? 6 : 5);
			shot("w27-orbit-" + i);
		}
		check(ask(server -> hero(server).arms.hooksDoing()).equals("linked"), "holding it should keep it going");
		check(lost(front) > 0 && lost(behind) > 0, "it goes all the way around");
		up(LEFT);
		waitFor(server -> !hero(server).arms.hooksDoing().equals("linked"), 20, "it never stopped");
		context.waitTicks(6);
		shot("w28-unlink");
		up(RIGHT);
		context.waitTicks(12);
		check(Math.abs(ask(server -> hero(server).arms.hookMeter()) - 25) < 1.1, "it costs 75, and letting go afterwards shouldn't guard");
	}

	private void sling() {
		ready(ModItems.HOOK_SWORDS, -12);
		BlockPos wall = BlockPos.containing(PIT.add(0, 0, 3));
		server(server -> {
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 7; y++) {
					player(server).level().setBlock(wall.offset(x, y, 0), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
				}
			}
			hero(server).arms.setHookMeter(100);
		});
		context.getInput().lookAt(0, -14);
		context.waitTicks(3);
		Vec3 from = ask(server -> player(server).position());
		down(RIGHT);
		context.waitTicks(3);
		context.getInput().holdKey(DungeonModClient.KEYS.get(Slot.ABILITY_1));
		context.waitTicks(5);
		shot("w29-throw");
		context.waitTicks(4);
		shot("w30-pull");
		context.waitTicks(5);
		shot("w31-pull");
		Vec3 pulled = ask(server -> player(server).position());
		check(pulled.z - from.z > 2, "it should pull, but went " + (pulled.z - from.z));
		context.getInput().lookAt(0, -50);
		context.waitTicks(1);
		context.getInput().releaseKey(DungeonModClient.KEYS.get(Slot.ABILITY_1));
		context.waitTicks(4);
		shot("w32-launched");
		check(context.computeOnClient(client -> Ride.doing()).equals("FLY"), "letting go should launch");
		double high = 0;
		for (int i = 0; i < 40; i++) {
			context.waitTick();
			high = Math.max(high, ask(server -> player(server).getY()) - from.y);
		}
		System.out.println("POWER sling: pulled " + (pulled.z - from.z) + ", launched up to " + high + ", landed " + ask(server -> player(server).position().subtract(from)));
		check(high > 4, "launching up should go up, not " + high);
		check(Math.abs(ask(server -> hero(server).arms.hookMeter()) - 10) < 1.1, "it costs 90");
		up(RIGHT);
		context.waitTicks(20);
		// Held to the end, it goes all the way.
		ready(ModItems.HOOK_SWORDS, -10);
		context.getInput().lookAt(0, -10);
		server(server -> hero(server).arms.setHookMeter(100));
		context.waitTicks(3);
		down(RIGHT);
		context.waitTicks(2);
		context.getInput().holdKey(DungeonModClient.KEYS.get(Slot.ABILITY_1));
		waitFor(server -> hero(server).arms.hooksDoing().equals("sling"), 6, "it never started");
		waitFor(server -> !hero(server).arms.hooksDoing().equals("sling"), 60, "it never got there");
		check(ask(server -> player(server).getZ()) > wall.getZ() - 3.2, "it stopped short");
		context.getInput().releaseKey(DungeonModClient.KEYS.get(Slot.ABILITY_1));
		up(RIGHT);
		context.waitTicks(15);
		// Nothing in reach: no cost.
		server(server -> {
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 7; y++) {
					player(server).level().removeBlock(wall.offset(x, y, 0), false);
				}
			}
			hero(server).arms.setHookMeter(100);
		});
		context.getInput().lookAt(0, -88);
		context.waitTicks(3);
		down(RIGHT);
		context.waitTicks(2);
		press(Slot.ABILITY_1);
		context.waitTicks(3);
		check(ask(server -> hero(server).arms.hooksDoing()).equals("listen") && ask(server -> hero(server).arms.hookMeter()) == 100, "a miss should be free, and it should keep listening");
		up(RIGHT);
		context.waitTicks(30);
	}

	private void slam() {
		ready(ModItems.HOOK_SWORDS, -10);
		Mob mob = target(3.2, 0.8), other = target(2.5, -3);
		server(server -> hero(server).arms.setHookMeter(100));
		down(RIGHT);
		context.waitTicks(4);
		press(Slot.ABILITY_2);
		for (int i = 0; i < 11; i++) {
			context.waitTicks(i == 0 ? 4 : 3);
			shot("w33-slam-" + (char) ('a' + i));
			if (i == 4) {
				check(isHeld(mob), "it should be on the hooks");
			}
		}
		check(ask(server -> Status.has(mob, Status.STUN)), "it should be out for a moment");
		up(RIGHT);
		context.waitTicks(16);
		fine(mob, "after the throw");
		System.out.println("POWER shoulder throw dealt " + lost(mob));
		check(lost(mob) > 250 && lost(other) == 0, "one enemy, very hard: " + lost(mob) + " and " + lost(other));
		check(ask(server -> mob.getZ() < player(server).getZ()), "it should land behind where they started");
		float yaw = context.computeOnClient(client -> client.player.getYRot());
		check(Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw)) > 130, "they should end up facing it: " + yaw);
		check(Math.abs(ask(server -> hero(server).arms.hookMeter()) - 5) < 1.1, "it costs 95");
	}

	private void buttons() {
		ready(ModItems.HOOK_SWORDS, -10);
		Mob mob = target(2, 0);
		// Left click while listening is never an attack, and it has to come up before it's one again.
		down(RIGHT);
		context.waitTicks(4);
		down(LEFT);
		context.waitTicks(12);
		check(lost(mob) == 0, "it attacked while listening");
		up(RIGHT);
		context.waitTicks(12);
		check(lost(mob) == 0, "left click has to come up first");
		up(LEFT);
		context.waitTicks(3);
		down(LEFT);
		context.waitTicks(8);
		up(LEFT);
		check(lost(mob) > 0, "a new click should attack");
		// A menu calls it off.
		server(server -> hero(server).arms.setHookMeter(100));
		down(RIGHT);
		context.waitTicks(4);
		context.setScreen(() -> new net.minecraft.client.gui.screens.PauseScreen(false));
		context.waitTicks(4);
		check(ask(server -> hero(server).arms.hooksDoing()).isEmpty() && ask(server -> hero(server).arms.hookMeter()) == 100, "opening a menu shouldn't guard");
		context.setScreen(() -> null);
		up(RIGHT);
		context.waitTicks(3);
		// G and Z are the class's own again once right click is up.
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		check(ask(server -> hero(server).arms.hooksDoing()).isEmpty(), "G alone isn't the grapple");
	}

	private void eyes() {
		camera(CameraType.FIRST_PERSON);
		ready(ModItems.HAMMER, -10);
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(10);
		shot("w40-hammer-eyes");
		context.waitTicks(14);
		shot("w41-hammer-held-eyes");
		ready(ModItems.SPEAR, -10);
		shot("w42-spear-eyes");
		server(server -> hero(server).press(Slot.PRIMARY));
		context.waitTicks(4);
		shot("w43-thrust-eyes");
		context.waitTicks(8);
		down(RIGHT);
		context.waitTicks(16);
		shot("w44-lance-from-eyes");
		check(context.computeOnClient(client -> client.options.getCameraType()) == CameraType.THIRD_PERSON_BACK, "the camera should step back");
		up(RIGHT);
		context.waitTicks(30);
		check(context.computeOnClient(client -> client.options.getCameraType()) == CameraType.FIRST_PERSON, "and come back");
		ready(ModItems.HOOK_SWORDS, -10);
		shot("w45-hooks-eyes");
		down(LEFT);
		context.waitTicks(6);
		shot("w46-weaver-eyes");
		context.waitTicks(12);
		shot("w47-weaver-eyes");
		up(LEFT);
		context.waitTicks(10);
		server(server -> hero(server).arms.setHookMeter(100));
		press(Slot.SECONDARY);
		context.waitTicks(6);
		shot("w48-guard-eyes");
		context.waitTicks(30);
		camera(CameraType.THIRD_PERSON_BACK);
	}
}
