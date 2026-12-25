package net.sean.dungeonmod.client;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Move;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Slot;

public class DungeonModClient implements ClientModInitializer {
	private static final Identifier LAYER = DungeonMod.id("combat");
	private static final int BUFFER = 6; // a press this many ticks early still counts

	// These share buttons with the normal game, but only while you hold a class weapon.
	private static final KeyMappingContext FIGHTING = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null && fighting();
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return other == this;
		}
	};
	private static final KeyMappingContext IN_DUNGEON = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null;
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return other == this || other == FIGHTING || other == IN_GAME;
		}
	};

	public static final Map<Slot, KeyMapping> KEYS = new EnumMap<>(Slot.class);
	private static List<Integer> status = List.of();
	static List<Integer> chart = List.of(); // the map, as Net.Chart describes
	private static Slot wanted;
	private static int wantedFor;
	private static int lastPhase;
	private static int pushTicks;
	private static Vec3 push = Vec3.ZERO;

	public static boolean fighting() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && !player.isSpectator() && ModItems.isFighting(player);
	}

	public static int stat(Net.Field stat) {
		return stat.ordinal() < status.size() ? status.get(stat.ordinal()) : 0;
	}

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(DungeonMod.id("dungeon"));
		key(Slot.PRIMARY, "primary", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_LEFT, category, FIGHTING);
		key(Slot.SECONDARY, "secondary", InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_RIGHT, category, FIGHTING);
		key(Slot.ABILITY_1, "ability_1", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, category, FIGHTING);
		key(Slot.ABILITY_2, "ability_2", InputConstants.Type.KEYBOARD, InputConstants.KEY_Z, category, FIGHTING);
		key(Slot.ULTIMATE, "ultimate", InputConstants.Type.KEYBOARD, InputConstants.KEY_Q, category, FIGHTING);
		key(Slot.EXTRA, "extra", InputConstants.Type.KEYBOARD, InputConstants.KEY_LCONTROL, category, FIGHTING);
		key(Slot.READY, "ready", InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, category, IN_DUNGEON);

		PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500, player -> new CombatAnimation());
		ClientPlayNetworking.registerGlobalReceiver(Net.Fieldus.TYPE, (payload, context) -> {
			int before = stat(Net.Field.COINS);
			boolean known = !status.isEmpty();
			status = payload.values();
			if (known && stat(Net.Field.COINS) > before) {
				Hud.earned(stat(Net.Field.COINS) - before);
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(Net.Play.TYPE, (payload, context) -> {
			Minecraft client = context.client();
			if (client.level != null && client.level.getEntity(payload.entity()) instanceof AbstractClientPlayer player) {
				play(client, player, Move.values()[payload.move()]);
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			status = List.of();
			chart = List.of();
			lastPhase = 0;
		});
		// Q is the ultimate, so it can't also throw your weapon on the floor. This runs before the game reads it.
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			while (fighting() && client.options.keyDrop.consumeClick()) {
			}
		});
		ClientTickEvents.END_CLIENT_TICK.register(DungeonModClient::tick);
		ClientPlayNetworking.registerGlobalReceiver(Net.Chart.TYPE, (payload, context) -> chart = payload.values());
		Hud.register();
		StatsPanel.register();
	}

	private static void key(Slot slot, String name, InputConstants.Type type, int code, KeyMapping.Category category, KeyMappingContext context) {
		KEYS.put(slot, KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dungeon-mod." + name, type, code, category), context));
	}

	private static void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null) {
			return;
		}
		for (AbstractClientPlayer other : client.level.players()) {
			CombatAnimation animation = animation(other);
			if (animation != null && animation.isActive()) {
				animation.tick();
				other.yBodyRot = other.getYRot(); // face where you're swinging
			}
		}
		if (client.isPaused()) {
			return;
		}
		if (pushTicks > 0) {
			pushTicks--;
			player.setDeltaMovement(push.x, player.getDeltaMovement().y, push.z);
		}

		for (Slot slot : Slot.values()) {
			while (KEYS.get(slot).consumeClick()) {
				if (slot == Slot.READY && stat(Net.Field.PHASE) == 1 && stat(Net.Field.READY) == 0) {
					client.gui.setScreen(new GateScreen());
					continue;
				}
				wanted = slot;
				wantedFor = slot == Slot.READY ? 1 : BUFFER;
			}
		}
		if (wantedFor > 0) {
			wantedFor--;
			ClientPlayNetworking.send(new Net.Press(wanted.ordinal()));
		} else if (KEYS.get(Slot.PRIMARY).isDown()) {
			ClientPlayNetworking.send(new Net.Press(Slot.PRIMARY.ordinal())); // hold to keep swinging
		}

		// The run is made to be seen from behind. F5 still changes it.
		int phase = stat(Net.Field.PHASE);
		if (phase == 3 && lastPhase != 3 && stat(Net.Field.READY) == 2 && client.options.getCameraType().isFirstPerson()) {
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		lastPhase = phase;
	}

	private static CombatAnimation animation(AbstractClientPlayer player) {
		return PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER) instanceof CombatAnimation animation ? animation : null;
	}

	private static void play(Minecraft client, AbstractClientPlayer player, Move move) {
		CombatAnimation animation = animation(player);
		if (animation != null) {
			animation.play(move);
		}
		if (player != client.player) {
			return;
		}
		if (move != Move.LAND) {
			wantedFor = 0; // that press was used
		}
		double yaw = Math.toRadians(player.getYRot());
		Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		Vec3 speed = player.getDeltaMovement();
		switch (move) {
			case SLASH_RIGHT, SLASH_LEFT -> {
				if (player.onGround()) {
					player.setDeltaMovement(speed.add(ahead.scale(0.22)));
				}
			}
			case SLAM -> player.setDeltaMovement(speed.x * 0.3 + ahead.x * 0.3, 0.36, speed.z * 0.3 + ahead.z * 0.3);
			case CHARGE -> {
				push = ahead.scale(1.05);
				pushTicks = 7;
			}
			case LEAP -> {
				player.setDeltaMovement(ahead.x * 0.55, 0.95, ahead.z * 0.55);
				push = ahead.scale(0.42);
				pushTicks = 14;
			}
			default -> {
			}
		}
		if (client.options.getCameraType().isFirstPerson() && move != Move.RAGE) {
			InteractionHand hand = move == Move.SLASH_LEFT ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
			player.swing(hand, SwingAnimation.DEFAULT, false);
		}
	}
}
