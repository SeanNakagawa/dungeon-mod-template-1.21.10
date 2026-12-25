package net.sean.dungeonmod.test;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Hero;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.client.DungeonModClient;

/** Plays one run with real key presses: town, ready up, every ability, all three rooms, loot, and back to town. */
@SuppressWarnings("UnstableApiUsage")
public class PlaythroughTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty()
					&& Dungeon.isHere(server.getPlayerList().getPlayers().getFirst()), 400);
			context.waitTicks(60);
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(10);
			context.takeScreenshot("01-town-front");
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(10);
			context.takeScreenshot("02-town-back");

			press(context, Slot.READY);
			context.waitTicks(10);
			context.takeScreenshot("03-ready");
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 200);
			world.getServer().waitFor(server -> Dungeon.room() == 1, 200);
			context.waitTicks(40);
			context.takeScreenshot("04-room-1");

			shoot(context, Slot.PRIMARY, "05-slash-right", 2, 2);
			context.waitTicks(3);
			shoot(context, Slot.PRIMARY, "06-slash-left", 2, 2);
			context.waitTicks(3);
			shoot(context, Slot.PRIMARY, "07-slam", 3, 4);
			context.waitTicks(12);
			shoot(context, Slot.SECONDARY, "08-charge", 4);
			context.waitTicks(10);
			shoot(context, Slot.ABILITY_1, "09-cyclone", 8, 5);
			context.waitTicks(30);
			shoot(context, Slot.ABILITY_2, "10-rage", 5, 6);
			context.waitTicks(14);
			world.getServer().runOnServer(server -> Hero.of(server.getPlayerList().getPlayers().getFirst()).ultimate = 100);
			context.waitTicks(3);
			shoot(context, Slot.ULTIMATE, "11-ultimate", 5, 4, 4, 6, 6);
			context.waitTicks(15);

			for (int room = 2; room <= 3; room++) {
				int next = room;
				clear(world);
				world.getServer().waitFor(server -> Dungeon.room() == next, 300);
				context.waitTicks(room == 3 ? 45 : 20);
				context.takeScreenshot("12-room-" + room);
			}
			context.waitTicks(20);
			context.takeScreenshot("13-boss-slam");
			clear(world);
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 300);
			context.waitTicks(20);
			context.takeScreenshot("14-loot");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				int coins = player.getInventory().countItem(ModItems.COIN), axes = player.getInventory().countItem(ModItems.BERSERKER_AXE);
				System.out.println("LOOT coins=" + coins + " axes=" + axes);
				if (player.getFoodData().getFoodLevel() != 17) {
					throw new AssertionError("hunger is still moving");
				}
			});
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 400);
			context.waitTicks(30);
			context.takeScreenshot("15-back-in-town");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				int coins = player.getInventory().countItem(ModItems.COIN), axes = player.getInventory().countItem(ModItems.BERSERKER_AXE);
				System.out.println("HOME coins=" + coins + " axes=" + axes);
				if (coins < 26 || axes != 3) {
					throw new AssertionError("the boss loot didn't come home");
				}
			});

			// Q with the axe out must not throw it.
			press(context, Slot.ULTIMATE);
			context.waitTicks(5);
			if (!context.computeOnClient(client -> ModItems.isFighting(client.player))) {
				throw new AssertionError("the ultimate key dropped the axe");
			}
			context.setScreen(() -> new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(null, net.minecraft.client.Minecraft.getInstance().options));
			context.waitTicks(5);
			for (int i = 0; i < 60; i++) {
				context.getInput().scroll(-3);
			}
			context.waitTicks(5);
			context.takeScreenshot("16-controls");
			context.setScreen(() -> null);
		}
	}

	private static void press(ClientGameTestContext context, Slot slot) {
		// Real mouse buttons, so a wrong default can't slip through.
		if (slot == Slot.PRIMARY || slot == Slot.SECONDARY) {
			context.getInput().pressMouse(slot == Slot.PRIMARY ? InputConstants.MOUSE_BUTTON_LEFT : InputConstants.MOUSE_BUTTON_RIGHT);
			return;
		}
		context.getInput().pressKey(DungeonModClient.KEYS.get(slot));
	}

	private static void shoot(ClientGameTestContext context, Slot slot, String name, int... waits) {
		press(context, slot);
		for (int i = 0; i < waits.length; i++) {
			context.waitTicks(waits[i]);
			context.takeScreenshot(name + "-" + (i + 1));
		}
	}

	private static void clear(TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> java.util.List.copyOf(Dungeon.mobs()).forEach(mob -> mob.hurtServer(
				(net.minecraft.server.level.ServerLevel) mob.level(), mob.damageSources().genericKill(), 100000)));
	}
}
