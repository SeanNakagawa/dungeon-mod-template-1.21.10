package net.sean.dungeonmod.test;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Dummy;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Slot;

/** The training dummies in town: they take everything, stay put, and only break by hand in creative. */
@SuppressWarnings("UnstableApiUsage")
public class DummyTest extends SystemsTest {
	private static final int LEFT = InputConstants.MOUSE_BUTTON_LEFT, RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(140);
			step("dummies in town", this::standing);
			step("dummies get hit", this::hits);
			step("dummies stay put", this::still);
			step("dummies break and get placed", this::breaking);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private static List<Dummy> all(MinecraftServer server) {
		return player(server).level().getEntitiesOfClass(Dummy.class, new AABB(-40, 0, -40, 40, 200, 40));
	}

	private void count(String when) {
		System.out.println("POWER " + when + ": " + ask(server -> all(server).stream().map(dummy -> dummy.position() + " " + dummy.getHealth()).toList()));
	}

	private void stand(double x, double z, float yaw, float pitch) {
		server(server -> player(server).teleportTo(player(server).level(), x, 65, z, java.util.Set.of(), yaw, pitch, false));
		context.waitTicks(6);
		context.getInput().lookAt(yaw, pitch);
		context.waitTicks(4);
	}

	private void standing() {
		check(ask(server -> all(server).size()) == 3, "there should be three, not " + ask(server -> all(server).size()));
		camera(CameraType.FIRST_PERSON);
		stand(2.5, -18.5, -90, 4);
		shot("y0-all");
		for (int i = 0; i < 3; i++) {
			stand(i == 1 ? 6 : 5, -15.5 - i * 3, -90, 8);
			shot("y1-look-" + i);
		}
		stand(12.5, -15.5, 90, 8);
		shot("y1-back");
	}

	private void hits() {
		stand(6.4, -15.5, -90, 6);
		count("before holding");
		hold(ModItems.LONGSWORD);
		count("after holding");
		for (int i = 0; i < 3; i++) {
			context.getInput().pressMouse(LEFT);
			context.waitTicks(5);
			shot("y2-sword-" + i);
			context.waitTicks(7);
		}
		count("after sword");
		float mana = ask(server -> hero(server).ultimate());
		check(mana > 0, "hitting one should charge the ultimate");
		server(server -> player(server).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.STICK)));
		context.waitTicks(10);
		context.getInput().pressMouse(LEFT);
		context.waitTicks(3);
		shot("y3-stick");
		hold(ModItems.TRAINING_STAFF);
		server(server -> Abilities.get("flame-dance").cast().accept(hero(server)));
		context.waitTicks(40);
		shot("y4-fire");
		context.waitTicks(80);
		check(ask(server -> all(server).stream().allMatch(dummy -> dummy.isAlive() && dummy.getHealth() == dummy.getMaxHealth())), "they should always be at full health");
	}

	private void still() {
		List<Vec3> before = ask(server -> all(server).stream().map(Dummy::position).toList());
		stand(5, -18.5, -90, 10);
		for (String id : List.of("worldpull", "fall-up", "high-tide", "swarm-song")) {
			server(server -> Abilities.get(id).cast().accept(hero(server)));
			context.waitTicks(50);
		}
		shot("y5-pull");
		hold(ModItems.HAMMER);
		context.getInput().pressMouse(RIGHT);
		context.waitTicks(40);
		hold(ModItems.SPEAR);
		context.getInput().pressMouse(RIGHT);
		context.waitTicks(40);
		context.waitTicks(60);
		check(before.size() == 3 && before.equals(ask(server -> all(server).stream().map(Dummy::position).toList())), "nothing should move them");
	}

	private void breaking() {
		stand(6.6, -15.5, -90, 6);
		server(server -> {
			player(server).getInventory().clearContent();
			player(server).setGameMode(GameType.SURVIVAL);
		});
		context.waitTicks(5);
		context.getInput().pressMouse(LEFT);
		context.waitTicks(8);
		check(ask(server -> all(server).size()) == 3, "a fist in survival shouldn't break one");
		server(server -> player(server).setGameMode(GameType.CREATIVE));
		context.waitTicks(10);
		context.getInput().pressMouse(LEFT);
		context.waitTicks(3);
		shot("y6-broken");
		context.waitTicks(80);
		check(ask(server -> all(server).size()) == 2, "a fist in creative should break one for good, and there are " + ask(server -> all(server).size()));
		server(server -> player(server).getInventory().setItem(0, new ItemStack(ModItems.DUMMIES.get(0))));
		stand(6.6, -12.5, -90, 45);
		context.getInput().pressMouse(RIGHT);
		context.waitTicks(12);
		check(ask(server -> all(server).size()) == 3, "placing one should work");
		context.getInput().lookAt(-90, 5);
		context.waitTicks(4);
		shot("y7-placed");
	}
}
