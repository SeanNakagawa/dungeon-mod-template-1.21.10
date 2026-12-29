package net.sean.dungeonmod.test;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Status;

/** The Assassin's deeper abilities and ultimates, normal and at full Velocity. */
@SuppressWarnings("UnstableApiUsage")
public class AssaultsTest extends AssassinTest {
	private static final int[] BOTH = {0, 100};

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
			step("tree", this::tree);
			step("updraft", this::updraft);
			step("rewind", this::rewind);
			step("velocity vault", this::vault);
			step("sonic break", this::sonicBreak);
			step("crosscut", this::crosscut);
			step("windbreak", this::windbreak);
			step("aftershock", this::aftershock);
			step("perforation", this::perforation);
			step("chain reaction", this::chainReaction);
			step("negative zone", this::negativeZone);
			step("thousandfold", this::thousandfold);
			step("terminal incision", this::incision);
			step("walls", this::walls);
			step("stunned", this::stunned);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	// ---- Helpers ----

	/** Counts as an ability press, and gives a moment for it to get there. */
	private Vec3 use(String ability, Slot slot, int velocity) {
		ready(ability, slot, velocity);
		return where();
	}

	private Vec3 at(Mob mob) {
		return ask(server -> mob.position());
	}

	private float ultimate() {
		return ask(server -> hero(server).ultimate());
	}

	private float health() {
		return ask(server -> player(server).getHealth());
	}

	private void wall(boolean there, int ahead) {
		server(server -> {
			BlockPos feet = BlockPos.containing(PIT.x, PIT.y, PIT.z - 10);
			for (int x = -7; x <= 7; x++) {
				for (int y = 0; y < 7; y++) {
					player(server).level().setBlockAndUpdate(feet.offset(x, y, ahead), (there ? Blocks.STONE : Blocks.AIR).defaultBlockState());
				}
			}
		});
		context.waitTicks(4);
	}

	// ---- Motion ----

	private void updraft() {
		for (int velocity : BOTH) {
			Vec3 from = use("updraft", Slot.ABILITY_1, velocity);
			press(Slot.ABILITY_1);
			context.waitTicks(3);
			boolean safe = ask(server -> hero(server).isSafe());
			check(safe == (velocity > 0), "safe at " + velocity + ": " + safe);
			if (velocity > 0) {
				Mob mob = target(2, 0);
				server(server -> net.sean.dungeonmod.Combat.strike(mob, player(server), 5));
				context.waitTicks(1);
				shot("t01-updraft-slip");
			}
			context.waitTicks(3);
			shot("t01-updraft-" + velocity);
			double high = where().y - from.y;
			System.out.println("POWER updraft went up " + high);
			check(high > 4.5 && high < 7, "went up " + high);
			context.waitTicks(40);
			check(Math.abs(where().y - from.y) < 0.1, "should be down again");
			check(ask(server -> player(server).getHealth() >= player(server).getMaxHealth() - 0.01F), "the fall shouldn't hurt");
			check(!isUp("updraft"), "no cooldown");
			calmly();
		}
	}

	private void rewind() {
		// Pressed again.
		Vec3 from = use("rewind", Slot.ABILITY_1, 0);
		float whole = health();
		press(Slot.ABILITY_1);
		context.waitTicks(12);
		shot("t02-rewind-marker");
		server(server -> {
			player(server).setHealth(whole / 2);
			player(server).teleportTo(PIT.x + 4, PIT.y, PIT.z - 3);
		});
		context.waitTicks(6);
		check(isUp("rewind"), "it shouldn't rest before you're back");
		press(Slot.ABILITY_1);
		context.waitTicks(4);
		shot("t02-rewind-back");
		context.waitTicks(10);
		check(where().distanceTo(from) < 0.6, "should be back, but it's " + where().distanceTo(from));
		check(Math.abs(health() - whole) < 0.1, "health should be " + whole + " but it's " + health());
		check(!isUp("rewind"), "no cooldown");
		calmly();
		// By itself, and down as well as up.
		Vec3 low = use("rewind", Slot.ABILITY_1, 100);
		server(server -> player(server).setHealth(6));
		press(Slot.ABILITY_1);
		context.waitTicks(10);
		server(server -> player(server).setHealth(player(server).getMaxHealth()));
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(30);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(50);
		check(where().distanceTo(low) > 2, "too early");
		context.waitTicks(50);
		check(where().distanceTo(low) < 0.6, "after 6 seconds they should be back, but it's " + where().distanceTo(low));
		check(health() < 9, "exactly the health they had: " + health());
		calmly();
		// A door shut in between: the health, but no trip.
		use("rewind", Slot.ABILITY_1, 0);
		press(Slot.ABILITY_1);
		context.waitTicks(10);
		server(server -> {
			player(server).setHealth(5);
			player(server).teleportTo(PIT.x, PIT.y, PIT.z - 4);
		});
		wall(true, 3);
		// Its sides are open, but nobody ever walked there.
		Vec3 stood = where();
		press(Slot.ABILITY_1);
		context.waitTicks(14);
		check(where().distanceTo(stood) < 0.6, "it went through a wall");
		check(health() > 10, "the health should still come back: " + health());
		wall(false, 3);
	}

	private void vault() {
		for (int velocity : BOTH) {
			Vec3 from = use("velocity_vault", Slot.ABILITY_2, velocity);
			press(Slot.ABILITY_2);
			context.waitTicks(10);
			context.getInput().holdKey(options -> options.keyUp);
			context.waitTicks(18);
			context.getInput().releaseKey(options -> options.keyUp);
			shot("t03-vault-" + velocity + "-a");
			int stored = ask(server -> hero(server).assassin.stored());
			System.out.println("POWER vault " + velocity + " stored " + stored);
			check(stored > (velocity > 0 ? 35 : 8), "stored " + stored);
			Vec3 before = where();
			Mob beside = target(-0.5, 2), there = target(velocity == 0 ? 6.5 : 10.5, 2);
			context.waitTicks(1);
			context.getInput().pressKey(options -> options.keyJump);
			context.waitTicks(7);
			shot("t03-vault-" + velocity + "-b");
			check(where().y > from.y + 1, "should be in the air, at " + (where().y - from.y));
			context.waitTicks(14);
			shot("t03-vault-" + velocity + "-c");
			context.waitTicks(16);
			double far = where().z - before.z;
			System.out.println("POWER vault " + velocity + " went " + far + ", hit " + lost(beside) + " and " + lost(there));
			check(lost(beside) > 0 == velocity > 0, "the burst at the jump is for full Velocity: " + lost(beside));
			check(lost(there) > 0 == velocity > 0, "and so is the one at the landing: " + lost(there));
			check(far > 4 && far < 17, "went " + far);
			check(!isUp("velocity_vault"), "no cooldown");
			calmly();
		}
		// Called off, and left alone: both cost half.
		use("velocity_vault", Slot.ABILITY_2, 0);
		press(Slot.ABILITY_2);
		context.waitTicks(12);
		press(Slot.ABILITY_2);
		context.waitTicks(4);
		int half = ask(server -> hero(server).cooldownLeft(net.sean.dungeonmod.Abilities.get("velocity_vault")));
		check(half > 60 && half < 130, "calling it off should cost half: " + half);
	}

	// ---- One and many ----

	private void sonicBreak() {
		for (int velocity : BOTH) {
			Vec3 from = use("sonic_break", Slot.ABILITY_2, velocity);
			Mob one = target(3, 0.4), two = target(6, -0.6), out = target(5, 4);
			context.waitTicks(3);
			Vec3 stood = at(one);
			press(Slot.ABILITY_2);
			context.waitTicks(3);
			shot("t04-sonic-" + velocity);
			context.waitTicks(20);
			double far = where().z - from.z;
			System.out.println("POWER sonic break " + velocity + ": " + lost(one) + " and " + lost(two) + ", went " + far);
			check(Math.abs(far - (velocity == 0 ? 9 : 13)) < 1, "went " + far);
			check(lost(one) > 0 && lost(two) > 0, "both should be hit");
			check(lost(out) == 0, "that one was out of it");
			check(at(one).distanceTo(stood) > 1, "should be thrown aside");
			check(!isUp("sonic_break"), "no cooldown");
			calmly();
		}
	}

	private void crosscut() {
		for (int velocity : BOTH) {
			Vec3 from = use("crosscut", Slot.ABILITY_1, velocity);
			List<Mob> mobs = List.of(target(3, 1), target(6, -1.5), target(9, 0.5), target(12, 1.5));
			context.waitTicks(3);
			press(Slot.ABILITY_1);
			context.waitTicks(7);
			shot("t05-crosscut-" + velocity + "-a");
			context.waitTicks(6);
			shot("t05-crosscut-" + velocity + "-b");
			context.waitTicks(16);
			StringBuilder all = new StringBuilder();
			mobs.forEach(mob -> all.append(' ').append(lost(mob)));
			System.out.println("POWER crosscut " + velocity + ":" + all + ", went " + (where().z - from.z));
			check(mobs.stream().allMatch(mob -> lost(mob) > 0), "everyone in the lane should be hit:" + all);
			check(where().z - from.z > 13, "went " + (where().z - from.z));
			calmly();
		}
	}

	private void windbreak() {
		for (int velocity : BOTH) {
			Vec3 from = use("windbreak", Slot.ABILITY_2, velocity);
			Mob ahead = target(5, 0.3), beside = target(5, 4);
			context.waitTicks(3);
			Vec3 stood = at(ahead);
			press(Slot.ABILITY_2);
			context.waitTicks(10);
			shot("t06-windbreak-" + velocity + "-a");
			context.waitTicks(3);
			shot("t06-windbreak-" + velocity + "-b");
			context.waitTicks(20);
			double pushed = at(ahead).z - stood.z, in = Math.abs(at(beside).x - from.x);
			System.out.println("POWER windbreak " + velocity + ": pushed " + pushed + ", side now at " + in + ", " + lost(ahead));
			check(pushed > 2, "whoever's ahead should be pushed on: " + pushed);
			check(in < 3, "whoever's beside should come in: " + in);
			check(lost(ahead) > 0 && lost(beside) > 0, "both should be hurt");
			check(where().distanceTo(from) < 0.6, "should be back, but it's " + where().distanceTo(from));
			calmly();
		}
	}

	private void aftershock() {
		for (int velocity : BOTH) {
			Vec3 from = use("aftershock", Slot.ABILITY_1, velocity);
			Mob one = target(3, 0.5), late = target(6, 6);
			context.waitTicks(3);
			press(Slot.ABILITY_1);
			context.waitTicks(6);
			check(lost(one) == 0, "not yet");
			check(Math.abs(where().z - from.z - (velocity == 0 ? 8 : 12)) < 1, "went " + (where().z - from.z));
			server(server -> late.teleportTo(from.x, from.y, from.z + 5));
			shot("t07-aftershock-" + velocity + "-a");
			context.waitTicks(12);
			shot("t07-aftershock-" + velocity + "-b");
			context.waitTicks(6);
			System.out.println("POWER aftershock " + velocity + ": " + lost(one) + " and " + lost(late));
			check(lost(one) > 0, "the one they passed should be hit");
			check(lost(late) > 0, "and whoever walked into it");
			calmly();
		}
	}

	private void perforation() {
		for (int velocity : BOTH) {
			use("perforation", Slot.ABILITY_2, velocity);
			Mob one = target(8, 0), other = target(10, 3);
			context.waitTicks(3);
			pick(Slot.ABILITY_2);
			context.waitTicks(4);
			check(ask(server -> hero(server).isSafe()), "nothing should be able to hurt them");
			shot("t08-perforation-" + velocity + "-a");
			context.waitTicks(6);
			shot("t08-perforation-" + velocity + "-b");
			context.waitTicks(20);
			System.out.println("POWER perforation " + velocity + ": " + lost(one));
			check(lost(one) > 0 && lost(other) == 0, "only the one they picked: " + lost(one) + " and " + lost(other));
			check(where().distanceTo(at(one)) < 3.5, "should end next to it: " + where().distanceTo(at(one)));
			calmly();
		}
		use("perforation", Slot.ABILITY_2, 0);
		Mob weak = target(6, 0);
		server(server -> weak.setHealth(1));
		context.waitTicks(3);
		pick(Slot.ABILITY_2);
		context.waitTicks(16);
		int left = ask(server -> hero(server).cooldownLeft(net.sean.dungeonmod.Abilities.get("perforation")));
		check(left > 0 && left < 130, "an early kill should give half back: " + left);
		check(ask(server -> !hero(server).assassin.isMoving()), "it should be over");
	}

	// ---- Ultimates ----

	private void chainReaction() {
		for (int velocity : BOTH) {
			ready("chain_reaction", Slot.ULTIMATE, velocity);
			at(0, 0, 0);
			server(server -> hero(server).assassin.set(velocity));
			List<Mob> mobs = List.of(target(3, 0), target(5, 4), target(-4, 2), target(-3, -5), target(7, -3));
			context.waitTicks(3);
			press(Slot.ULTIMATE);
			context.waitTicks(12);
			shot("t09-chain-" + velocity + "-a");
			context.waitTicks(14);
			shot("t09-chain-" + velocity + "-b");
			check(ask(server -> hero(server).isSafe()), "nothing should be able to hurt them");
			context.waitTicks(60);
			StringBuilder all = new StringBuilder();
			mobs.forEach(mob -> all.append(' ').append(lost(mob)));
			System.out.println("POWER chain reaction " + velocity + ":" + all);
			check(mobs.stream().allMatch(mob -> lost(mob) > 0), "everyone should get one:" + all);
			check(ultimate() < 30, "charge left " + ultimate());
			check(ask(server -> !hero(server).assassin.isMoving()), "it should be over");
			calmly();
		}
		// How it's shared out.
		Map<Integer, String> want = new HashMap<>();
		want.put(1, "[7]");
		want.put(3, "[2, 2, 3]");
		want.put(7, "[1, 1, 1, 1, 1, 1, 1]");
		ready("chain_reaction", Slot.ULTIMATE, 0);
		for (int many : new int[] {1, 3, 7}) {
			List<Mob> mobs = new java.util.ArrayList<>();
			for (int i = 0; i < many; i++) {
				mobs.add(target(3 + i, 0));
			}
			String got = ask(server -> net.sean.dungeonmod.Assassin.shares(mobs, 7).stream().sorted().toList().toString());
			check(got.equals(want.get(many)), many + " enemies share it like " + got);
			calmly();
		}
		// With nobody around it stays full.
		ready("chain_reaction", Slot.ULTIMATE, 0);
		press(Slot.ULTIMATE);
		context.waitTicks(6);
		check(ultimate() >= 100, "it shouldn't cost anything with nobody there");
	}

	private void negativeZone() {
		for (int velocity : BOTH) {
			Vec3 from = use("negative_zone", Slot.ULTIMATE, velocity);
			Mob one = target(5, 4), two = target(-1, -6);
			context.waitTicks(3);
			press(Slot.ULTIMATE);
			context.waitTicks(16);
			shot("t10-zone-" + velocity + "-charge");
			check(!ask(server -> hero(server).isSafe()), "they can be hit while it charges");
			check(where().distanceTo(from) < 0.3, "they shouldn't move yet");
			context.waitTicks(11);
			shot("t10-zone-" + velocity + "-dash");
			context.waitTicks(9);
			double in = at(one).distanceTo(from);
			context.getInput().lookAt(180, 8);
			context.waitTicks(2);
			shot("t10-zone-" + velocity + "-pull");
			context.waitTicks(4);
			shot("t10-zone-" + velocity + "-blast");
			context.waitTicks(20);
			System.out.println("POWER negative zone " + velocity + ": " + lost(one) + " and " + lost(two) + ", went " + (where().z - from.z) + ", pulled to " + in);
			check(in < 5, "they should be pulled in: " + in);
			check(lost(one) > 0 && lost(two) > 0, "the blast should hit both");
			check(where().z - from.z > 17, "went " + (where().z - from.z));
			check(at(one).distanceTo(from) > in, "and throw them out again");
			calmly();
		}
	}

	private void thousandfold() {
		Map<String, Item> weapons = new java.util.LinkedHashMap<>();
		weapons.put("dagger", ModItems.DAGGER);
		weapons.put("hammer", ModItems.HAMMER);
		weapons.put("spear", ModItems.SPEAR);
		weapons.forEach((name, item) -> {
			int velocity = name.equals("dagger") ? 0 : 100;
			ready("thousandfold_assault", Slot.ULTIMATE, velocity);
			hold(item);
			at(0, -4, 0);
			context.waitTicks(10);
			server(server -> {
				hero(server).assassin.set(velocity);
				hero(server).recharge();
			});
			Mob main = target(6, 0), near = target(8, 2), out = target(15, 4);
			context.waitTicks(3);
			pick(Slot.ULTIMATE);
			context.waitTicks(20);
			shot("t11-thousand-" + name + "-a");
			context.waitTicks(20);
			shot("t11-thousand-" + name + "-b");
			context.waitTicks(16);
			float before = lost(main);
			int waited = 0;
			while (ask(server -> hero(server).assassin.isMoving()) && waited++ < 60 && lost(main) <= before * 1.3F) {
				context.waitTicks(1);
			}
			shot("t11-thousand-" + name + "-end");
			context.waitTicks(20);
			System.out.println("POWER thousandfold " + name + ": " + lost(main) + " (" + before + " before the end), " + lost(near));
			check(lost(main) > before && before > 0, "both the storm and the end should hit");
			check(lost(near) > 0 && lost(near) < lost(main), "whoever's near gets some of it");
			check(lost(out) == 0, "that one was too far away");
			check(ask(server -> !hero(server).assassin.isMoving()), "it should be over");
			calmly();
		});
		server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.DAGGER)));
	}

	private void incision() {
		for (int velocity : BOTH) {
			Vec3 from = use("terminal_incision", Slot.ULTIMATE, velocity);
			Mob one = target(6, 0.5), two = target(12, 5);
			context.waitTicks(3);
			press(Slot.ULTIMATE);
			context.waitTicks(12);
			shot("t12-incision-" + velocity + "-aim");
			check(where().distanceTo(from) < 0.3, "it should wait for them");
			click();
			context.waitTicks(8);
			double far = where().z - from.z;
			check(Math.abs(far - (velocity == 0 ? 14 : 18)) < 1.2, "first cut went " + far);
			shot("t12-incision-" + velocity + "-one");
			context.getInput().lookAt(-150, 8);
			context.waitTicks(8);
			Vec3 second = where();
			click();
			context.waitTicks(8);
			check(where().distanceTo(second) > 6, "second cut went " + where().distanceTo(second));
			context.getInput().lookAt(90, 25);
			context.waitTicks(8);
			click();
			context.waitTicks(5);
			shot("t12-incision-" + velocity + "-three");
			context.waitTicks(10);
			check(ask(server -> !hero(server).assassin.isMoving()), "after three it's over");
			context.waitTicks(40);
			System.out.println("POWER incision " + velocity + ": " + lost(one) + " and " + lost(two));
			check(lost(one) > 0, "the lane should cut");
			check(ultimate() < 30, "charge left " + ultimate());
			calmly();
		}
		// Called off.
		use("terminal_incision", Slot.ULTIMATE, 0);
		press(Slot.ULTIMATE);
		context.waitTicks(12);
		press(Slot.SECONDARY);
		context.waitTicks(4);
		check(ultimate() > 70 && ultimate() < 80, "calling it off should cost a quarter: " + ultimate());
		check(ask(server -> !hero(server).assassin.isMoving()), "it should be over");
		calmly();
		// Left alone.
		use("terminal_incision", Slot.ULTIMATE, 0);
		press(Slot.ULTIMATE);
		context.waitTicks(60);
		check(ask(server -> hero(server).assassin.isMoving()), "it should still wait");
		context.waitTicks(30);
		check(ask(server -> !hero(server).assassin.isMoving()), "4 seconds, and then it ends");
	}

	private void click() {
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
	}

	// ---- What can go wrong ----

	private void walls() {
		wall(true, 5);
		for (String ability : new String[] {"sonic_break", "crosscut", "windbreak", "aftershock"}) {
			Slot slot = ability.equals("crosscut") || ability.equals("aftershock") ? Slot.ABILITY_1 : Slot.ABILITY_2;
			Vec3 from = use(ability, slot, 100);
			Mob behind = target(8, 0);
			context.waitTicks(3);
			press(slot);
			context.waitTicks(30);
			check(where().z - from.z < 5, ability + " went through a wall");
			check(lost(behind) == 0, ability + " hit someone through a wall");
			calmly();
		}
		Vec3 from = use("chain_reaction", Slot.ULTIMATE, 0);
		Mob behind = target(8, 0);
		context.waitTicks(3);
		press(Slot.ULTIMATE);
		context.waitTicks(10);
		check(ultimate() >= 100 && lost(behind) == 0 && where().distanceTo(from) < 0.5, "Chain Reaction shouldn't reach through a wall");
		calmly();
		// A low ceiling.
		wall(false, 5);
		server(server -> player(server).level().setBlockAndUpdate(BlockPos.containing(PIT.x, PIT.y + 4, PIT.z - 10), Blocks.STONE.defaultBlockState()));
		use("updraft", Slot.ABILITY_1, 0);
		press(Slot.ABILITY_1);
		context.waitTicks(7);
		check(where().y - PIT.y < 2.4, "it went through the ceiling: " + (where().y - PIT.y));
		server(server -> player(server).level().setBlockAndUpdate(BlockPos.containing(PIT.x, PIT.y + 4, PIT.z - 10), Blocks.AIR.defaultBlockState()));
		context.waitTicks(20);
	}

	private void stunned() {
		Vec3 from = use("negative_zone", Slot.ULTIMATE, 0);
		press(Slot.ULTIMATE);
		context.waitTicks(10);
		server(server -> Status.put(player(server), Status.STUN, 20, 1, 0, null));
		context.waitTicks(8);
		check(ask(server -> !hero(server).assassin.isMoving()), "a stun should end it");
		check(ultimate() > 45 && ultimate() < 60, "and give half back: " + ultimate());
		context.waitTicks(30);
		check(where().distanceTo(from) < 0.5, "they shouldn't dash after that");
		// And they can act again.
		ready("updraft", Slot.ABILITY_1, 0);
		press(Slot.ABILITY_1);
		context.waitTicks(6);
		check(where().y > PIT.y + 3, "they should be able to go on after");
		context.waitTicks(40);
	}
}
