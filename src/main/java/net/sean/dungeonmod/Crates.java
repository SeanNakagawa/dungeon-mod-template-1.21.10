package net.sean.dungeonmod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Treasure chests, which pop open when you right click them, and crates, which break after a few hits. Everyone gets their own loot. */
public final class Crates {
	public static final int HITS = 3;
	/** Something that takes a few hits to break, and what happens when it does. */
	private static final class Weak {
		final Block look;
		final int most;
		final Runnable then;
		int left;

		Weak(Block look, int hits, Runnable then) {
			this.look = look;
			most = left = hits;
			this.then = then;
		}
	}

	private static final Map<BlockPos, Weak> CRATES = new HashMap<>();
	private static final Set<BlockPos> CHESTS = new HashSet<>();
	private static final Map<BlockPos, Integer> LAST = new HashMap<>(); // so one swing is one hit

	private static final Set<Block> CLICKABLE = Set.of(Blocks.CHEST, Blocks.SMITHING_TABLE, Blocks.ENCHANTING_TABLE, Blocks.LECTERN, Blocks.STONE_BUTTON, Blocks.CANDLE,
			Blocks.SKELETON_SKULL, Blocks.LODESTONE, Blocks.ENDER_CHEST, Blocks.AMETHYST_CLUSTER);

	private Crates() {
	}

	public static void clearAll() {
		CRATES.clear();
		CHESTS.clear();
		LAST.clear();
	}

	public static Set<BlockPos> crates() {
		return CRATES.entrySet().stream().filter(entry -> entry.getValue().then == null).map(Map.Entry::getKey).collect(java.util.stream.Collectors.toSet());
	}

	/** Makes a block that's already there breakable. then runs when it gives way. */
	static void placeWeak(ServerLevel level, BlockPos pos, int hits, Runnable then) {
		CRATES.put(pos.immutable(), new Weak(level.getBlockState(pos).getBlock(), hits, then));
	}

	static void forget(BlockPos pos) {
		CRATES.remove(pos);
	}

	public static Set<BlockPos> chests() {
		return CHESTS;
	}

	public static void placeCrate(ServerLevel level, BlockPos pos) {
		level.setBlock(pos, Blocks.BARREL.defaultBlockState(), 2);
		CRATES.put(pos.immutable(), new Weak(Blocks.BARREL, HITS, null));
	}

	public static void placeChest(ServerLevel level, BlockPos pos) {
		level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 2);
		CHESTS.add(pos.immutable());
	}

	/** Returns true if there was treasure in it. */
	public static boolean open(ServerPlayer player, BlockPos pos) {
		ServerLevel level = player.level();
		if (!Dungeon.isHere(player) || !CHESTS.remove(pos)) {
			return false;
		}
		level.blockEvent(pos, Blocks.CHEST, 1, 1); // the lid stays up
		Vec3 at = Vec3.atBottomCenterOf(pos).add(0, 0.9, 0);
		level.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1, 0.9F);
		level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.4F, 1.6F);
		level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, at.x, at.y, at.z, 25, 0.2, 0.2, 0.2, 0.25);
		Dungeon.treasure(level, at, 40, 0.75F, Rarity.UNCOMMON);
		return true;
	}

	/** One hit on this block from any main attack. */
	public static void hit(ServerPlayer player, BlockPos pos) {
		Weak weak = CRATES.get(pos);
		ServerLevel level = player.level();
		int now = level.getServer().getTickCount();
		if (weak == null || now - LAST.getOrDefault(pos, -99) < 2) {
			return;
		}
		LAST.put(pos.immutable(), now);
		BlockParticleOption chips = new BlockParticleOption(ParticleTypes.BLOCK, weak.look.defaultBlockState());
		level.sendParticles(chips, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, weak.left == 1 ? 40 : 12, 0.3, 0.3, 0.3, 0.1);
		if (weak.left > 1) {
			weak.left--;
			level.destroyBlockProgress(pos.hashCode(), pos, (weak.most - weak.left) * 9 / weak.most);
			level.playSound(null, pos, weak.then == null ? SoundEvents.WOOD_BREAK : SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.7F, 1.4F);
			return;
		}
		CRATES.remove(pos);
		level.destroyBlockProgress(pos.hashCode(), pos, -1);
		if (weak.then != null) {
			level.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.5F, 0.6F);
			weak.then.run();
			return;
		}
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.2F, 0.8F);
		level.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 0.6F, 1.1F);
		Dungeon.treasure(level, Vec3.atCenterOf(pos), 8, 0.12F, Rarity.COMMON);
	}

	/** Every crate a swing in front of the player would reach. */
	static void sweep(ServerPlayer player, double reach) {
		Vec3 eye = player.position().add(0, 0.8, 0);
		double yaw = Math.toRadians(player.getYRot());
		Vec3 ahead = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
		for (BlockPos pos : List.copyOf(CRATES.keySet())) {
			Vec3 to = Vec3.atCenterOf(pos).subtract(eye);
			if (to.length() < reach + 0.7 && (to.length() < 1.6 || to.normalize().dot(ahead) > 0.45)) {
				hit(player, pos);
			}
		}
	}

	static void around(ServerPlayer player, Vec3 at, double radius) {
		for (BlockPos pos : List.copyOf(CRATES.keySet())) {
			if (Vec3.atCenterOf(pos).distanceTo(at) < radius + 0.5) {
				hit(player, pos);
			}
		}
	}

	/** Blocks right click should reach even with a weapon out. */
	public static boolean isClickable(Block block) {
		return CLICKABLE.contains(block);
	}
}
