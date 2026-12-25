package net.sean.dungeonmod;

import java.util.List;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class Net {
	/** The player pressed one of the class buttons. */
	public record Press(int slot) implements CustomPacketPayload {
		public static final Type<Press> TYPE = new Type<>(DungeonMod.id("press"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Press::slot, Press::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Someone started a move. Everyone nearby sees it, and the player doing it also gets pushed. */
	public record Play(int entity, int move) implements CustomPacketPayload {
		public static final Type<Play> TYPE = new Type<>(DungeonMod.id("play"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Play::entity, ByteBufCodecs.VAR_INT, Play::move, Play::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Everything the HUD shows, in the order of Stat. */
	public record Status(List<Integer> values) implements CustomPacketPayload {
		public static final Type<Status> TYPE = new Type<>(DungeonMod.id("status"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Status::values, Status::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Someone in town picked a floor. */
	public record Choose(int floor) implements CustomPacketPayload {
		public static final Type<Choose> TYPE = new Type<>(DungeonMod.id("choose"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Choose::floor, Choose::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/**
	 * What you've found of the dungeon so far: width and depth, then a room number, state and kind for each cell,
	 * then x, z, direction and whether it's the boss's for each door. Rooms you haven't found are sent as 0.
	 */
	public record Chart(List<Integer> values) implements CustomPacketPayload {
		public static final Type<Chart> TYPE = new Type<>(DungeonMod.id("chart"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Chart> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), Chart::values, Chart::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Cooldowns are in ticks, each followed by its full length. Damage is in tenths. */
	public enum Stat {
		MANA, ULTIMATE, RAGE, COOL_1, FULL_1, COOL_2, FULL_2, COOL_3, FULL_3, PHASE, READY, PLAYERS, READY_COUNT, SECONDS,
		COINS, FLOOR, UNLOCKED, CLEARED, NEEDED, BOSS, DAMAGE
	}

	private Net() {
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Play.TYPE, Play.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Status.TYPE, Status.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Chart.TYPE, Chart.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(Choose.TYPE, Choose.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Choose.TYPE, (payload, context) -> Dungeon.chooseFloor(context.player(), payload.floor));
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (payload, context) -> {
			if (payload.slot >= 0 && payload.slot < Slot.values().length) {
				Hero.of(context.player()).press(context.player(), Slot.values()[payload.slot]);
			}
		});
	}

	/** Sends the map when something on it changed. */
	public static void sendMap(ServerPlayer player) {
		List<Integer> chart = Dungeon.chart(player);
		Hero hero = Hero.of(player);
		if (!chart.equals(hero.chart) && ServerPlayNetworking.canSend(player, Chart.TYPE)) {
			hero.chart = chart;
			ServerPlayNetworking.send(player, new Chart(chart));
		}
	}

	public static void play(ServerPlayer player, Move move) {
		Play payload = new Play(player.getId(), move.ordinal());
		ServerPlayNetworking.send(player, payload);
		for (ServerPlayer other : PlayerLookup.tracking(player)) {
			if (other != player) {
				ServerPlayNetworking.send(other, payload);
			}
		}
	}
}
