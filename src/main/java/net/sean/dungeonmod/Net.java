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

	/** Cooldowns are in ticks, each followed by its full length. */
	public enum Stat {
		MANA, ULTIMATE, RAGE, COOL_1, FULL_1, COOL_2, FULL_2, COOL_3, FULL_3, PHASE, READY, PLAYERS, READY_COUNT, SECONDS, ROOM
	}

	private Net() {
	}

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Press.TYPE, Press.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Play.TYPE, Play.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Status.TYPE, Status.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(Press.TYPE, (payload, context) -> {
			if (payload.slot >= 0 && payload.slot < Slot.values().length) {
				Hero.of(context.player()).press(context.player(), Slot.values()[payload.slot]);
			}
		});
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
