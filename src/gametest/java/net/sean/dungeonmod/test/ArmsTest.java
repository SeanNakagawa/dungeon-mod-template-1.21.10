package net.sean.dungeonmod.test;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Altar;
import net.sean.dungeonmod.Arms;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Cutscenes;
import net.sean.dungeonmod.Downed;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Loot;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Pings;
import net.sean.dungeonmod.Rarity;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Run;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Status;
import net.sean.dungeonmod.client.AltarScreen;
import net.sean.dungeonmod.client.SmithScreen;

/** The four weapons with their own right clicks, and what changed after playing with two people. */
@SuppressWarnings("UnstableApiUsage")
public class ArmsTest extends SystemsTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.THIRD_PERSON_BACK);
			step("ultimate in town", this::townUltimate);
			step("smith layout", this::smithLayout);
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
			});
			context.waitTicks(60);
			step("momentum", this::momentum);
			step("blade flurry", this::flurry);
			step("dagger", this::dagger);
			step("phantom rush", this::rush);
			step("flail", this::flail);
			step("flail in first person", this::flailEyes);
			step("orb and bare hands", this::bare);
			step("tooltips", this::tooltips);
			step("class trainer", this::trainer);
			step("chain cyclone", this::cyclone);
			step("razor whip", this::razor);
			step("guard", this::guard);
			step("guard camera", this::guardView);
			step("rocket jump", this::rocket);
			step("orb beside a longsword", this::orb);
			step("party", this::party);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private void offHand(net.minecraft.world.item.Item item) {
		server(server -> player(server).setItemSlot(EquipmentSlot.OFFHAND, item == null ? ItemStack.EMPTY : new ItemStack(item)));
		context.waitTicks(6);
	}

	/** The server's side of holding a button down. */
	private void keep(Slot slot, int ticks) {
		for (int i = 0; i < ticks; i++) {
			server(server -> hero(server).press(slot));
			context.waitTick();
		}
	}

	private void townUltimate() {
		context.waitTicks(10);
		check(ask(server -> hero(server).ultimate()) == 0, "it charges in town");
		server(server -> hero(server).chargeUltimate(60));
		context.waitTicks(3);
		check(ask(server -> hero(server).ultimate()) == 0, "it kept a charge in town");
	}

	private void smithLayout() {
		server(server -> {
			ServerPlayer player = player(server);
			for (int i = 9; i < 27; i++) {
				player.getInventory().setItem(i, i % 5 == 0 ? new ItemStack(net.minecraft.world.item.Items.BREAD) : Loot.roll(player.getRandom(), 1 + i % 5, 4, HeroClass.BERSERKER, Rarity.COMMON));
			}
		});
		context.waitTicks(5);
		context.setScreen(() -> new SmithScreen("salvage"));
		context.waitTicks(3);
		int[] spot = context.computeOnClient(client -> ((SmithScreen) client.gui.screen()).spot(0));
		context.getInput().setCursorPos(spot[0] * scale(), spot[1] * scale());
		context.waitTicks(2);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(3);
		context.getInput().setCursorPos(5, 5);
		context.waitTicks(3);
		shot("a01-smith");
		context.setScreen(() -> null);
	}

	private void momentum() {
		hold(ModItems.SHORTSWORD);
		offHand(ModItems.SHORTSWORD);
		at(0, -10, 0);
		Mob mob = target(1.9, 0);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(20);
		shot("a02-rhythm");
		int early = ask(server -> hero(server).arms.momentum());
		check(early >= 2, "only " + early + " stacks after a second");
		for (int i = 0; i < 9 && ask(server -> hero(server).arms.momentum()) < 10; i++) {
			context.waitTicks(10);
		}
		check(ask(server -> hero(server).arms.momentum()) == 10, "it never filled: " + ask(server -> hero(server).arms.momentum()));
		context.waitTicks(3);
		shot("a03-momentum-full");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		check(mob.getHealth() < 5000, "no damage");
		context.waitTicks(20);
		server(server -> mob.snapTo(mob.getX(), mob.getY(), mob.getZ() + 12, 180, 0));
		context.waitTicks(2);
		keep(Slot.PRIMARY, 12); // only air
		check(ask(server -> hero(server).arms.momentum()) == 10, "a miss shouldn't cost any");
		context.waitTicks(10);
		context.waitTicks(95);
		check(ask(server -> hero(server).arms.momentum()) == 0, "it never ran out");
		keep(Slot.PRIMARY, 1);
		context.waitTicks(6);
		server(server -> mob.discard());
	}

	private void flurry() {
		for (boolean pair : new boolean[] {true, false}) {
			hold(ModItems.SHORTSWORD);
			offHand(pair ? ModItems.SHORTSWORD : null);
			server(server -> {
				hero(server).startFresh();
				hero(server).recharge();
			});
			at(0, -10, 0);
			Mob mob = target(1.8, 0);
			context.waitTicks(3);
			double from = ask(server -> player(server).getZ());
			press(Slot.SECONDARY);
			context.waitTicks(9);
			shot("a04-flurry-" + (pair ? "two" : "one"));
			context.waitTicks(20);
			int stacks = ask(server -> hero(server).arms.momentum());
			check(stacks == (pair ? 4 : 2), "should be " + (pair ? 4 : 2) + " stacks, got " + stacks);
			check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.FLURRY))) > 100, "no cooldown");
			double moved = ask(server -> player(server).getZ()) - from;
			check(moved < 2.5, "it's not a dash, but it went " + moved);
			check(mob.getHealth() < 5000, "no damage");
			server(server -> mob.discard());
		}
	}

	private void dagger() {
		hold(ModItems.DAGGER);
		offHand(ModItems.DAGGER);
		at(0, -10, 0);
		Mob mob = target(1.8, 0);
		int[] landed = new int[2];
		float before = mob.getHealth();
		keep(Slot.PRIMARY, 1);
		context.waitTicks(16);
		float four = before - ask(server -> mob.getHealth());
		check(four > 0, "one click did nothing");
		// Two daggers against a dagger and something else, over the same time.
		for (int i = 0; i < 2; i++) {
			offHand(i == 0 ? ModItems.DAGGER : ModItems.SHORTSWORD);
			server(server -> hero(server).recharge());
			int[] count = {0};
			for (int t = 0; t < 120; t++) {
				boolean went = ask(server -> {
					mob.snapTo(player(server).getX(), player(server).getY(), player(server).getZ() + 1.8, 180, 0);
					float health = mob.getHealth();
					hero(server).press(Slot.PRIMARY);
					return health < 5000;
				});
				float was = ask(server -> mob.getHealth());
				context.waitTick();
				count[0] += ask(server -> mob.getHealth()) < was ? 1 : 0;
			}
			landed[i] = count[0];
		}
		System.out.println("POWER dagger strikes in 6s: pair " + landed[0] + ", odd pair " + landed[1]);
		check(landed[0] > landed[1], "a different off hand should be slower: " + landed[0] + " and " + landed[1]);
		server(server -> mob.discard());
	}

	private void rush() {
		hold(ModItems.DAGGER);
		offHand(ModItems.DAGGER);
		at(0, -10, 0);
		context.getInput().lookAt(0, 5);
		context.waitTicks(5);
		Mob mob = target(4, 0);
		Vec3 from = ask(server -> player(server).position());
		press(Slot.SECONDARY);
		context.waitTicks(3);
		shot("a05-rush");
		context.waitTicks(5);
		Vec3 there = ask(server -> player(server).position());
		check(there.z - from.z > 5.5 && there.z - from.z < 8, "went " + (there.z - from.z) + " blocks");
		check(mob.getHealth() < 5000 && ask(server -> Status.has(mob, Status.BLEED)), "whoever it goes through should bleed");
		check(ask(server -> hero(server).arms.canReturn()), "no way back");
		shot("a06-return-meter");
		press(Slot.SECONDARY);
		context.waitTicks(7);
		Vec3 back = ask(server -> player(server).position());
		check(back.distanceTo(from) < 0.3, "it should end exactly where it began, but it's off by " + back.distanceTo(from));
		check(!ask(server -> hero(server).arms.canReturn()), "only once");
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.RUSH))) > 100, "it should start to rest once the way back is used");
		// Into a wall, and without going back.
		server(server -> hero(server).recharge());
		BlockPos wall = BlockPos.containing(from.add(0, 0, 3.5));
		server(server -> {
			mob.discard();
			for (int x = -2; x <= 2; x++) {
				for (int y = 0; y < 3; y++) {
					player(server).level().setBlock(wall.offset(x, y, 0), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
				}
			}
		});
		context.waitTicks(3);
		press(Slot.SECONDARY);
		context.waitTicks(8);
		double short0 = ask(server -> player(server).getZ()) - from.z;
		check(short0 > 1 && short0 < 3.3, "a wall should stop it, went " + short0);
		check(ask(server -> hero(server).cooldownLeft(Abilities.get(Abilities.RUSH))) == 0, "no cooldown while the way back is open");
		context.waitTicks(30);
		check(!ask(server -> hero(server).arms.canReturn()), "the way back should be gone");
		server(server -> {
			for (int x = -2; x <= 2; x++) {
				for (int y = 0; y < 3; y++) {
					player(server).level().removeBlock(wall.offset(x, y, 0), false);
				}
			}
		});
	}

	private void flailEyes() {
		camera(CameraType.FIRST_PERSON);
		hold(ModItems.CHAIN_WHIP);
		offHand(null);
		at(0, -10, 0);
		context.getInput().lookAt(0, 4);
		context.waitTicks(8);
		shot("b1-flail-rest");
		Mob near = target(8, 0);
		for (int side = 0; side < 2; side++) {
			keep(Slot.PRIMARY, 1);
			context.waitTicks(1);
			shot("b2-flail-back-" + side);
			context.waitTicks(3);
			shot("b2-flail-out-" + side);
			context.waitTicks(18);
		}
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(16);
		shot("b3-flail-spin");
		context.waitTicks(3);
		shot("b3-flail-spin-on");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(5);
		shot("b4-flail-sweep");
		context.waitTicks(3);
		shot("b4-flail-sweep-on");
		context.waitTicks(25);
		server(server -> near.discard());
		camera(CameraType.THIRD_PERSON_BACK);
	}

	/** An orb in the off hand and nothing in the other one. */
	private void bare() {
		server(server -> {
			player(server).setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			player(server).setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.STINGING_ORB));
		});
		at(0, -10, 0);
		context.waitTicks(20);
		check(ask(server -> net.sean.dungeonmod.Gear.orb(player(server))) == net.sean.dungeonmod.OrbKind.STINGING, "it should float beside bare hands");
		check(ask(server -> net.sean.dungeonmod.Gear.rarity(player(server).getOffhandItem())) == Rarity.EPIC, "orbs are epic at least");
		check(ask(server -> Loot.roll(ModItems.MENDING_ORB, Rarity.COMMON, 3, HeroClass.MAGE, player(server).getRandom()).get(net.sean.dungeonmod.Gear.RARITY)).equals("epic"), "a common orb dropped");
		Mob mob = target(4, 0);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(30);
		shot("b5-bare-orb");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		check(mob.getHealth() < 5000, "it did nothing");
		press(Slot.EXTRA);
		context.waitTicks(4);
		check(ask(server -> hero(server).cooldownLeft(hero(server).equipped(Slot.EXTRA))) > 0, "its extra ability didn't go off");
		server(server -> mob.discard());
		offHand(null);
	}

	private void tooltips() {
		int i = 0;
		for (net.minecraft.world.item.Item item : List.of(ModItems.SHORTSWORD, ModItems.HOOK_SWORDS, ModItems.BALLISTA, ModItems.EMBERWAKE)) {
			hold(item);
			context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
			context.waitTicks(3);
			double[] at = context.computeOnClient(client -> new double[] {client.getWindow().getGuiScale(), client.gui.screen().width, client.gui.screen().height});
			context.getInput().setCursorPos(((at[1] - 176) / 2 + 16) * at[0], ((at[2] - 166) / 2 + 150) * at[0]);
			context.waitTicks(3);
			shot("b6-tooltip-" + i++);
			context.setScreen(() -> null);
		}
	}

	private void trainer() {
		check(java.util.Arrays.stream(net.sean.dungeonmod.Npc.values()).anyMatch(npc -> npc.name().equals("TRAINER")), "nobody to change your class with");
		context.setScreen(() -> new net.sean.dungeonmod.client.SkillScreen());
		context.waitTicks(3);
		shot("b7-skills");
		context.setScreen(() -> null);
		context.waitTicks(2);
	}

	private void flail() {
		hold(ModItems.CHAIN_WHIP);
		at(0, -10, 0);
		context.getInput().lookAt(0, 4);
		context.waitTicks(4);
		Mob near = target(6, 0), behind = target(8, 0);
		keep(Slot.PRIMARY, 1);
		context.waitTicks(4);
		shot("a07-flail-out");
		context.waitTicks(1);
		check(ask(server -> hero(server).arms.isOut()), "it should still be out");
		context.waitTicks(12);
		shot("a08-flail-back");
		check(near.getHealth() < 5000, "it missed");
		check(behind.getHealth() == 5000, "a plain one stops at the first");
		check(ask(server -> near.getZ() - player(server).getZ()) > 6.3, "it should be knocked the way the flail went");
		check(!ask(server -> hero(server).arms.isOut()), "it never came back");
		// And with nobody there, all the way out and home again.
		server(server -> {
			near.discard();
			behind.discard();
		});
		int out = 0;
		keep(Slot.PRIMARY, 1);
		for (int i = 0; i < 40; i++) {
			context.waitTick();
			if (ask(server -> hero(server).arms.isOut())) {
				out++;
			}
		}
		System.out.println("POWER flail empty throw takes " + out + " ticks");
		check(out > 6 && out < 24, "a throw takes " + out + " ticks");
	}

	private void cyclone() {
		// Three taps, as a lucky crit would make a tap look strong, and then one wound all the way up.
		float[] dealt = {5000, 0};
		for (int round = 0; round < 4; round++) {
			int i = round < 3 ? 0 : 1;
			server(server -> hero(server).recharge());
			hold(ModItems.CHAIN_WHIP);
			at(0, -10, 0);
			Mob front = target(3.4, 0), side = target(1.5, 3), far = target(8, 0);
			context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(i == 0 ? 5 : 22);
			if (i == 1) {
				shot("a09-cyclone-charge");
				context.waitTicks(14);
				shot("a10-cyclone-ready");
			}
			context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(7);
			shot("a11-cyclone-" + i);
			context.waitTicks(20);
			float hurt = 5000 - ask(server -> front.getHealth());
			dealt[i] = i == 0 ? Math.min(dealt[0], hurt) : hurt;
			check(hurt > 0, "missed the one in front");
			check((ask(server -> far.getHealth()) < 5000) == (i == 1), i == 1 ? "a full charge should reach 8 blocks" : "a tap shouldn't");
			check(!ask(server -> hero(server).arms.isOut()), "it never came back");
			server(server -> {
				front.discard();
				side.discard();
				far.discard();
			});
		}
		check(dealt[1] > dealt[0] * 1.6, "charging it up should hit harder: " + dealt[0] + " and " + dealt[1]);
	}

	private void razor() {
		hold(ModItems.RAZOR_WHIP);
		at(0, -10, 0);
		List<Mob> all = List.of(target(3, 0), target(5, 2.5), target(5, -2.5), target(8, 0));
		keep(Slot.PRIMARY, 1);
		context.waitTicks(6);
		shot("a12-razor");
		context.waitTicks(20);
		check(ask(server -> all.stream().allMatch(mob -> mob.getHealth() < 5000)), "it should cut everyone in the circle");
		server(server -> all.forEach(Mob::discard));
	}

	private void guard() {
		hold(ModItems.LONGSWORD);
		at(0, -10, 0);
		Mob front = target(3, 0), behind = target(-6, 0);
		server(server -> hero(server).arms.setGuard(100));
		float full = ask(server -> player(server).getHealth());
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(8);
		check(ask(server -> Arms.isBlocking(player(server))), "right click should raise it");
		check(context.computeOnClient(client -> Arms.isBlocking(client.player)), "the player's own game doesn't know");
		shot("a13-guard");
		camera(CameraType.THIRD_PERSON_FRONT);
		shot("a13-guard-front");
		camera(CameraType.THIRD_PERSON_BACK);
		server(server -> Combat.strike(front, player(server), 40));
		context.waitTicks(3);
		float after = ask(server -> player(server).getHealth()), left = ask(server -> hero(server).arms.guard());
		check((full - after) * Formulas.SHOWN < 10, "too much got through: " + (full - after) * Formulas.SHOWN);
		check(left < 80 && left > 40, "40 damage should cost a good part of it, but " + left + " is left");
		server(server -> {
			player(server).setHealth(player(server).getMaxHealth());
			Combat.strike(behind, player(server), 40);
		});
		context.waitTicks(3);
		check(ask(server -> player(server).getMaxHealth() - player(server).getHealth()) * Formulas.SHOWN > 25, "the back should be open");
		check(ask(server -> hero(server).arms.guard()) == left, "a hit from behind shouldn't cost Integrity");
		// Counter: costs 45 at once, and only one goes off however often it's pressed.
		server(server -> {
			player(server).setHealth(player(server).getMaxHealth());
			hero(server).arms.setGuard(60);
		});
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(6);
		shot("a14-counter");
		check(Math.abs(ask(server -> hero(server).arms.guard()) - 15) < 0.6, "a counter should cost 45, left " + ask(server -> hero(server).arms.guard()));
		check(ask(server -> front.getHealth()) < 5000, "the counter missed");
		context.waitTicks(12);
		check(ask(server -> Arms.isBlocking(player(server))), "it should go back to blocking");
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(4);
		check(ask(server -> hero(server).arms.guard()) > 14, "15 isn't enough for another");
		// Broken, and it can't come back up right away.
		server(server -> Combat.strike(front, player(server), 80));
		context.waitTicks(5);
		check(!ask(server -> Arms.isBlocking(player(server))), "it should break at 0");
		shot("a15-broken");
		context.waitTicks(20);
		check(!ask(server -> Arms.isBlocking(player(server))), "it's back too soon");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(60);
		check(ask(server -> hero(server).arms.guard()) > 15, "it doesn't refill");
		server(server -> {
			front.discard();
			behind.discard();
			hero(server).arms.setGuard(100);
		});
	}

	private void guardView() {
		hold(ModItems.LONGSWORD);
		at(0, -10, 0);
		camera(CameraType.FIRST_PERSON);
		shot("a16-first");
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(4);
		shot("a17-stepping-back");
		context.waitTicks(8);
		check(context.computeOnClient(client -> client.options.getCameraType()) == CameraType.THIRD_PERSON_BACK, "the camera stayed in");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(16);
		check(context.computeOnClient(client -> client.options.getCameraType()) == CameraType.FIRST_PERSON, "the camera never came back");
		hold(ModItems.CHAIN_WHIP);
		keep(Slot.PRIMARY, 1);
		context.waitTicks(4);
		shot("a18-flail-first");
		context.waitTicks(20);
		camera(CameraType.THIRD_PERSON_BACK);
	}

	private void rocket() {
		hold(ModItems.HANDCANNON);
		at(0, -10, 0);
		context.getInput().lookAt(0, 88);
		context.waitTicks(4);
		double from = ask(server -> player(server).getY()), top = from;
		float full = ask(server -> player(server).getHealth());
		keep(Slot.PRIMARY, 1);
		for (int i = 0; i < 16; i++) {
			context.waitTick();
			top = Math.max(top, ask(server -> player(server).getY()));
			if (i == 6) {
				shot("a19-rocket");
			}
		}
		float lost = full - ask(server -> player(server).getHealth());
		System.out.println("POWER rocket jump " + (top - from) + " blocks for " + lost * Formulas.SHOWN);
		check(top - from > 2 && top - from < 6.5, "it went up " + (top - from));
		check(lost > 0 && lost < full * 0.1F, "it should sting a little: " + lost);
		context.getInput().lookAt(0, 1);
		context.waitTicks(20);
	}

	private void orb() {
		hold(ModItems.LONGSWORD);
		offHand(ModItems.STINGING_ORB);
		at(0, -10, 0);
		Mob mob = target(6, 1);
		context.waitTicks(10);
		shot("a20-orb-longsword");
		context.waitTicks(25);
		check(mob.getHealth() < 5000, "it never stung");
		offHand(null);
		server(server -> mob.discard());
	}

	// ---- Two people ----

	private void party() {
		hold(ModItems.LONGSWORD);
		ServerPlayer friend = ask(SystemsTest::join);
		context.waitTicks(40);
		server(server -> Dungeon.toTown(player(server)));
		context.waitTicks(20);
		server(server -> {
			Dungeon.toggleReady(player(server));
			Dungeon.toggleReady(friend);
		});
		waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 400, "the run never started");
		context.waitTicks(20);
		sturdy(true);
		// Loot: yours is yours, except the really good things.
		server(server -> {
			var level = player(server).level();
			Vec3 at = Rooms.center(Dungeon.layout().start).add(6, 1, 6);
			Dungeon.drop(level, at, friend, Loot.roll(ModItems.HAMMER, Rarity.RARE, 1, HeroClass.BERSERKER, level.getRandom()));
			Dungeon.drop(level, at, friend, Loot.roll(ModItems.HAMMER, Rarity.LEGENDARY, 1, HeroClass.BERSERKER, level.getRandom()));
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(4))) {
				boolean great = Gear.rarity(item.getItem()) == Rarity.LEGENDARY;
				check(item.broadcastToPlayer(friend) && item.broadcastToPlayer(player(server)) == great, "wrong people see " + item.getItem());
			}
		});
		context.waitTicks(3);
		check(context.computeOnClient(client -> {
			int seen = 0;
			for (Entity entity : client.level.entitiesForRendering()) {
				seen += entity instanceof ItemEntity item && Gear.isGear(item.getItem()) ? 1 : 0;
			}
			return seen;
		}) == 1, "only the Legendary should be on this screen");
		// The same three for both.
		server(server -> {
			Vec3 at = Rooms.center(Dungeon.layout().start);
			player(server).teleportTo(at.x, at.y, at.z);
			friend.teleportTo(at.x + 0.5, at.y, at.z);
			Dungeon.reward(player(server).level(), at, false);
		});
		context.waitTicks(4);
		server(server -> {
			List<Boon> mine = hero(server).offered(), theirs = Hero.of(friend).offered();
			check(mine != null && mine.size() == 3 && mine.equals(theirs), "different offers: " + mine + " and " + theirs);
			Hero.of(friend).choose(theirs.getFirst().id());
		});
		choose();
		// The filter: gone the moment you reach it.
		server(server -> {
			hero(server).filter("{\"rarities\":[false,true,true,true,true,true],\"discard\":true}");
			player(server).getInventory().clearContent();
			player(server).getInventory().setItem(0, new ItemStack(ModItems.LONGSWORD));
			Dungeon.drop(player(server).level(), player(server).position().add(0, 0.5, 0), player(server), new ItemStack(ModItems.HAMMER));
			Dungeon.drop(player(server).level(), player(server).position().add(0, 0.5, 0), player(server), Loot.roll(ModItems.SPEAR, Rarity.RARE, 1, HeroClass.BERSERKER, player(server).getRandom()));
		});
		context.waitTicks(50);
		server(server -> {
			var bag = player(server).getInventory();
			check(!bag.contains(new ItemStack(ModItems.HAMMER)) && java.util.stream.IntStream.range(0, 36).anyMatch(i -> bag.getItem(i).is(ModItems.SPEAR)), "the filter kept the wrong one");
			check(player(server).level().getEntitiesOfClass(ItemEntity.class, player(server).getBoundingBox().inflate(5), item -> item.getItem().is(ModItems.HAMMER)).isEmpty(), "it's still floating around");
			hero(server).filter("{}");
		});
		// Pings have a rest in between.
		context.getInput().lookAt(0, 30);
		context.waitTicks(3);
		int[] rings = new int[1];
		act("ping", "");
		context.waitTicks(4);
		Vec3 first = ask(server -> Pings.where(player(server)));
		context.getInput().lookAt(90, 30);
		act("ping", "");
		context.waitTicks(4);
		check(first != null && first.equals(ask(server -> Pings.where(player(server)))), "a second ping right away should do nothing");
		// Someone else's sacrifice, on this screen.
		server(server -> {
			check(Dungeon.force(player(server), "altar"), "no altar");
			BlockPos altar = Altar.all().stream().min(java.util.Comparator.comparingDouble(pos -> pos.distSqr(player(server).blockPosition()))).get();
			friend.teleportTo(altar.getX() + 1.5, altar.getY(), altar.getZ());
			Altar.pick(friend, altar);
		});
		context.waitTicks(14);
		check(ask(server -> Run.now().sacrifices().size()) == 1 && context.computeOnClient(client -> AltarScreen.isRevealing()), "the card never showed up");
		shot("a21-sacrifice");
		context.waitTicks(70);
		check(!context.computeOnClient(client -> AltarScreen.isRevealing()), "the card is still there");
		// A teammate goes down.
		server(server -> {
			Vec3 at = player(server).position();
			friend.teleportTo(at.x, at.y, at.z + 5);
			friend.setHealth(1);
			friend.hurtServer(player(server).level(), friend.damageSources().genericKill(), 100000);
		});
		context.getInput().lookAt(0, 15);
		context.waitTicks(14);
		check(ask(server -> Downed.is(friend)), "the friend should be down");
		shot("a22-teammate-down");
		server(server -> friend.teleportTo(player(server).getX(), player(server).getY(), player(server).getZ() + 1.4));
		context.waitTicks(4);
		keep(Slot.PRIMARY, 40);
		shot("a23-teammate-up");
		keep(Slot.PRIMARY, 60);
		check(!ask(server -> Downed.is(friend)), "helping didn't work");
		// Portals stay where they are.
		server(server -> {
			var room = Dungeon.layout().rooms.stream().filter(one -> one.kind.hasMobs() && one.cells.size() == 1).findFirst().orElse(Dungeon.layout().start);
			for (Mob mob : List.copyOf(Dungeon.mobs())) {
				mob.discard();
			}
			Vec3 at = Rooms.center(room);
			player(server).teleportTo(at.x, at.y, at.z - 8);
			friend.teleportTo(at.x, at.y, at.z - 8);
			player(server).setHealth(player(server).getMaxHealth());
			check(Dungeon.force(player(server), "portals"), "couldn't start the portals");
		});
		context.getInput().lookAt(0, 10);
		context.waitTicks(10);
		List<Mob> portals = ask(server -> Dungeon.mobs().stream().filter(mob -> mob instanceof net.minecraft.world.entity.monster.cubemob.AbstractCubeMob && mob.isAlive()).toList());
		check(!portals.isEmpty(), "no portals");
		List<Vec3> spots = ask(server -> portals.stream().map(Entity::position).toList());
		for (int i = 0; i < 12; i++) {
			server(server -> portals.forEach(portal -> portal.hurtServer(player(server).level(), player(server).damageSources().playerAttack(player(server)), 1)));
			context.waitTicks(4);
		}
		shot("a24-portals");
		server(server -> {
			for (int i = 0; i < portals.size(); i++) {
				check(portals.get(i).position().distanceTo(spots.get(i)) < 0.3, "a portal moved");
			}
			hero(server).filter("{}");
			player(server).setHealth(player(server).getMaxHealth());
			for (Mob mob : List.copyOf(Dungeon.mobs())) {
				mob.discard();
			}
		});
		// Both have to be able to skip.
		check(ask(Dungeon::skipToBoss), "couldn't skip to the boss");
		waitFor(server -> Cutscenes.isPlaying(), 200, "no intro");
		context.waitTicks(10);
		server(server -> Cutscenes.vote(friend));
		context.waitTicks(6);
		check(ask(server -> Cutscenes.isPlaying()), "one vote isn't enough");
		shot("a25-one-vote");
		context.getInput().holdKey(options -> options.keyJump);
		context.waitTicks(3);
		context.getInput().releaseKey(options -> options.keyJump);
		waitFor(server -> !Cutscenes.isPlaying(), 10, "the second vote never counted");
		server(server -> {
			Dungeon.toTown(player(server));
			Dungeon.toTown(friend);
			server.getPlayerList().remove(friend);
		});
		context.waitTicks(20);
	}
}
