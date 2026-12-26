package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Runic Altars. One player at a time looks at the two cards, and at most one card is ever played on each altar. */
public final class Altar {
	private static final class State {
		List<Sacrifice> offer = List.of();
		boolean used;
		UUID holder;
		int until;
	}

	private static final Map<BlockPos, State> ALL = new HashMap<>();
	private static int now;

	private Altar() {
	}

	static void clearAll() {
		ALL.clear();
	}

	public static java.util.Set<BlockPos> all() {
		return ALL.keySet();
	}

	static void place(ServerLevel level, BlockPos pos) {
		level.setBlock(pos, Blocks.ENCHANTING_TABLE.defaultBlockState(), 2);
		level.setBlock(pos.below(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
		ALL.put(pos.immutable(), new State());
	}

	/** Returns whether there's an altar there. */
	static boolean click(ServerPlayer player, BlockPos pos) {
		State state = ALL.get(pos);
		if (state == null) {
			return false;
		}
		if (state.used) {
			player.sendOverlayMessage(Component.literal("This altar has taken its price"));
		} else if (state.holder != null && !state.holder.equals(player.getUUID())) {
			ServerPlayer holder = player.level().getServer().getPlayerList().getPlayer(state.holder);
			player.sendOverlayMessage(Component.literal((holder == null ? "Someone" : holder.getName().getString()) + " is deciding"));
		} else {
			if (state.offer.isEmpty()) { // the cards stay the same, however often someone looks
				state.offer = Sacrifice.offer(Run.now() == null ? List.of() : Run.now().sacrifices(), player.getRandom());
			}
			state.holder = player.getUUID();
			state.until = now + Config.get().altars.lockSeconds * 20;
			Net.tell(player, "altar", String.join(",", state.offer.stream().map(Sacrifice::id).toList()));
			Hero.of(player).sound(SoundEvents.ENCHANTMENT_TABLE_USE, 1, 0.7F);
		}
		return true;
	}

	/** Looks at the cards and takes the first one, for testing. */
	public static void pick(ServerPlayer player, BlockPos pos) {
		if (click(player, pos) && !ALL.get(pos).offer.isEmpty()) {
			answer(player, ALL.get(pos).offer.getFirst().id());
		}
	}

	/** what is a card's id, or empty for walking away. */
	static void answer(ServerPlayer player, String what) {
		for (Map.Entry<BlockPos, State> entry : ALL.entrySet()) {
			State state = entry.getValue();
			if (!player.getUUID().equals(state.holder)) {
				continue;
			}
			state.holder = null;
			Sacrifice card = state.offer.stream().filter(one -> one.id().equals(what)).findFirst().orElse(null);
			if (card == null || state.used || Run.now() == null || !Dungeon.isFighting(player) || player.position().distanceTo(Vec3.atCenterOf(entry.getKey())) > 8) {
				return;
			}
			state.used = true;
			accept(player.level(), entry.getKey(), player, card);
			return;
		}
	}

	private static void accept(ServerLevel level, BlockPos pos, ServerPlayer by, Sacrifice card) {
		Run.now().accept(card);
		for (ServerPlayer player : Dungeon.fighters(level)) {
			Net.tell(player, "sacrifice", card.id() + "|" + by.getName().getString());
		}
		level.playSound(null, pos, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.BLOCKS, 2, 0.7F);
		level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 0.5F, 1.4F);
		// Light winding outward from the card.
		Vec3 at = Vec3.atCenterOf(pos).add(0, 0.4, 0);
		DustParticleOptions dust = new DustParticleOptions(card.color(), 1.6F);
		Hero.of(by).repeat(50, tick -> {
			for (int arm = 0; arm < 4; arm++) {
				double turn = tick * 0.32 + arm * Math.PI / 2, far = tick * 0.13;
				level.sendParticles(dust, at.x + Math.cos(turn) * far, at.y + Math.sin(tick * 0.2) * 0.4, at.z + Math.sin(turn) * far, 2, 0.05, 0.05, 0.05, 0);
			}
			if (tick % 5 == 0) {
				level.sendParticles(ParticleTypes.ENCHANT, at.x, at.y + 1, at.z, 14, 0.8, 0.8, 0.8, 0.6);
			}
			if (tick == 40) {
				Spell.ripple(level, at, 6, card.color());
			}
		});
	}

	static void tick(ServerLevel level) {
		now++;
		for (Map.Entry<BlockPos, State> entry : new ArrayList<>(ALL.entrySet())) {
			State state = entry.getValue();
			BlockPos pos = entry.getKey();
			if (state.holder != null) { // gone, walked off, or taking forever
				ServerPlayer holder = level.getServer().getPlayerList().getPlayer(state.holder);
				if (holder == null || now > state.until || !Dungeon.isFighting(holder) || holder.position().distanceTo(Vec3.atCenterOf(pos)) > 8 || Downed.is(holder)) {
					state.holder = null;
					if (holder != null) {
						Net.tell(holder, "altar", "");
					}
				}
			}
			if (!state.used && now % 8 == 0) {
				level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 3, 0.5, 0.4, 0.5, 0.3);
			}
		}
	}
}
