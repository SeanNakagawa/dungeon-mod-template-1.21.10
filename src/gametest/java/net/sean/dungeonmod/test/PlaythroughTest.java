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
			context.waitTicks(5);
			context.takeScreenshot("03-gate");
			context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY)); // again to go
			context.waitTicks(10);
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 200);
			context.waitTicks(40);
			context.takeScreenshot("04-start-room");
			visit(context, world, false);
			context.waitTicks(15);
			context.takeScreenshot("04-first-fight");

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

			clear(world);
			context.waitTicks(5);
			java.util.Set<net.sean.dungeonmod.Layout.Kind> shot = new java.util.HashSet<>();
			int fights = 1;
			while (visit(context, world, false)) {
				context.waitTicks(12);
				var kind = world.getServer().computeOnServer(server -> Dungeon.layout().rooms.get(
						net.sean.dungeonmod.Rooms.roomAt(Dungeon.layout(), player(server).position())).kind);
				if (shot.add(kind)) {
					context.takeScreenshot("12-room-" + kind.name().toLowerCase(java.util.Locale.ROOT));
				}
				if (kind.hasMobs() && Dungeon.mobs().isEmpty()) {
					throw new AssertionError("nothing woke up in " + kind);
				}
				clear(world);
				context.waitTicks(5);
				fights++;
				if (fights > 40) {
					throw new AssertionError("rooms never finish");
				}
			}
			if (!visit(context, world, true)) {
				throw new AssertionError("the boss door never opened");
			}
			context.waitTicks(48);
			context.takeScreenshot("12-room-boss");
			context.waitTicks(4);
			context.takeScreenshot("13-boss-slam");
			clear(world);
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.CLEARED, 300);
			context.waitTicks(20);
			context.takeScreenshot("14-loot");
			world.getServer().runOnServer(server -> {
				ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
				int coins = Hero.coins(player), axes = player.getInventory().countItem(ModItems.BERSERKER_AXE);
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
				int coins = Hero.coins(player), axes = player.getInventory().countItem(ModItems.BERSERKER_AXE);
				System.out.println("HOME coins=" + coins + " axes=" + axes);
				if (coins < 26 || axes != 3 || player.getInventory().countItem(ModItems.COIN) != 0) {
					throw new AssertionError("the loot didn't come home");
				}
				if (Hero.unlocked(player) != 2) {
					throw new AssertionError("floor 2 didn't unlock");
				}
				// Nothing wears out, ours or the game's.
				for (var item : java.util.List.of(ModItems.BERSERKER_CHESTPLATE, net.minecraft.world.item.Items.WOODEN_SWORD)) {
					var stack = new net.minecraft.world.item.ItemStack(item);
					stack.hurtAndBreak(500, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
					if (stack.isEmpty() || stack.getDamageValue() != 0) {
						throw new AssertionError(item + " can still break");
					}
				}
			});

			// Q with the axe out must not throw it.
			press(context, Slot.ULTIMATE);
			context.waitTicks(5);
			if (!context.computeOnClient(client -> ModItems.isFighting(client.player))) {
				throw new AssertionError("the ultimate key dropped the axe");
			}
			context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
			context.waitTicks(5);
			context.takeScreenshot("15-stats");
			context.setScreen(() -> null);
			press(context, Slot.READY);
			context.waitTicks(5);
			context.takeScreenshot("15-gate-floor-2");
			context.setScreen(() -> null);

			// Floor 2, and going down alone: back to town, alive, with nothing lost.
			context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.sean.dungeonmod.Net.Choose(2)));
			context.waitTicks(5);
			press(context, Slot.READY);
			context.waitTicks(3);
			context.getInput().pressKey(DungeonModClient.KEYS.get(Slot.READY));
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.FIGHT, 200);
			visit(context, world, false);
			context.waitTicks(10);
			world.getServer().runOnServer(server -> {
				if (Dungeon.floor() != 2 || Dungeon.layout().floor != 2) {
					throw new AssertionError("floor 2 didn't start");
				}
				player(server).hurtServer(player(server).level(), player(server).damageSources().genericKill(), 100000);
			});
			world.getServer().waitFor(server -> Dungeon.phase() == Dungeon.Phase.LOBBY, 100);
			context.waitTicks(20);
			world.getServer().runOnServer(server -> {
				ServerPlayer player = player(server);
				if (!Dungeon.isHere(player) || player.getX() > 100 || player.isSpectator() || player.getHealth() < player.getMaxHealth()
						|| Hero.coins(player) < 26 || !ModItems.isFighting(player)) {
					throw new AssertionError("going down didn't bring you home");
				}
			});

			// The biggest floor, from above.
			world.getServer().runOnServer(server -> {
				var layout = new net.sean.dungeonmod.Layout(5, 5);
				for (int x = 0; x < net.sean.dungeonmod.Layout.MAX_WIDTH; x++) {
					for (int z = 0; z < net.sean.dungeonmod.Layout.MAX_DEPTH; z++) {
						net.sean.dungeonmod.Rooms.buildCell(player(server).level(), layout, x, z);
					}
				}
				var level = player(server).level();
				for (int x = 0; x < 120; x++) { // lift the roof off for the picture
					for (int z = 0; z < 144; z++) {
						for (int y = 74; y <= 74; y++) {
							level.setBlock(new net.minecraft.core.BlockPos(1000 + x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				player(server).setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
				player(server).teleportTo(1060, 172, 72);
			});
			context.runOnClient(client -> {
				client.options.setCameraType(CameraType.FIRST_PERSON);
				client.options.renderDistance().set(14);
			});
			context.getInput().lookAt(180, 90);
			context.waitTicks(300);
			context.takeScreenshot("17-floor-5-from-above");
			world.getServer().runOnServer(server -> player(server).setGameMode(net.minecraft.world.level.GameType.CREATIVE));
			context.waitTicks(5);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen) {
					screen.setSelectedTab(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.sean.dungeonmod.DungeonMod.id("dungeon")));
				}
			});
			context.waitTicks(5);
			context.takeScreenshot("18-creative-tab");
			context.setScreen(() -> null);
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

	private static ServerPlayer player(net.minecraft.server.MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	/** Steps into a room that's found but not entered, if its door is open. Returns false when there's none left. */
	private static boolean visit(ClientGameTestContext context, TestSingleplayerContext world, boolean boss) {
		boolean went = world.getServer().computeOnServer(server -> {
			var layout = Dungeon.layout();
			for (var door : layout.doors) {
				if (door.boss() != boss || !Dungeon.isOpen(door)) {
					continue;
				}
				for (int id : new int[] {door.from(), door.to()}) {
					if (Dungeon.state(id) == Dungeon.SEEN) {
						var spot = net.sean.dungeonmod.Rooms.center(id == door.from() ? door.cell() : door.next()).add(0, 0, -4);
						player(server).setHealth(20);
						player(server).teleportTo(spot.x, spot.y, spot.z);
						return true;
					}
				}
			}
			return false;
		});
		context.waitTicks(3);
		return went;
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
