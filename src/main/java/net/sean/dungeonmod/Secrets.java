package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Builds the hidden rooms, and opens them when someone works out how. */
public final class Secrets {
	private static final int DEEP = 10, TALL = 5;

	/** The story of the place, one page for each archive. The books are placeholders like everything else you can read here. */
	public static final List<String> PAGES = List.of(
			"The first keepers built down, not up. They said the roots would hold the roof.",
			"We buried the warrior standing. Nobody was willing to take the sword out of his hands.",
			"The tree was here before the stairs. Every year it is a little closer to the door.",
			"She paid for the chains herself, and asked us to use them if she ever came back.",
			"Two brothers kept this gate. Bury one, and the other digs.",
			"The Magister asked for the lowest room. He said it was the quiet he wanted.");

	private static final Set<Integer> FOUND = new HashSet<>();
	private static final Map<Integer, Integer> LIT = new HashMap<>();
	/** Things in hidden rooms that do something when clicked. */
	private static final Map<BlockPos, Runnable> TAKES = new HashMap<>();

	private Secrets() {
	}

	static void clearAll() {
		FOUND.clear();
		LIT.clear();
		TAKES.clear();
	}

	public static boolean isFound(Secret secret) {
		return FOUND.contains(secret.id());
	}

	/** deep counts out from the wall, which is 0, and across runs along it with the opening at -1 and 0. */
	public static BlockPos at(Secret secret, int deep, int across, int up) {
		int x = Rooms.ORIGIN_X + secret.cell().x() * Rooms.CELL, z = Rooms.ORIGIN_Z + secret.cell().z() * Rooms.CELL, half = Rooms.CELL / 2;
		return switch (secret.side()) {
			case 0 -> new BlockPos(x - deep, Places.FLOOR - 1 + up, z + half + across);
			case 1 -> new BlockPos(x + Rooms.CELL - 1 + deep, Places.FLOOR - 1 + up, z + half + across);
			default -> new BlockPos(x + half + across, Places.FLOOR - 1 + up, z - deep);
		};
	}

	public static Vec3 center(Secret secret) {
		return Vec3.atBottomCenterOf(at(secret, 5, 0, 1));
	}

	/** Which way is into the dungeon. */
	private static Direction inward(Secret secret) {
		return secret.side() == 0 ? Direction.EAST : secret.side() == 1 ? Direction.WEST : Direction.SOUTH;
	}

	private static void put(ServerLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, 2 | 16);
	}

	private static void put(ServerLevel level, BlockPos pos, Block block) {
		put(level, pos, block.defaultBlockState());
	}

	/** After the rooms are up. */
	static void build(ServerLevel level, Layout layout) {
		for (Secret secret : layout.secrets) {
			RandomSource random = RandomSource.create(secret.id() * 31L + layout.floor);
			for (int deep = 1; deep <= DEEP; deep++) {
				for (int across = -6; across <= 5; across++) {
					for (int up = -1; up <= TALL + 1; up++) {
						boolean edge = deep == DEEP || across == -6 || across == 5 || up <= 0 || up == TALL + 1;
						put(level, at(secret, deep, across, up), !edge ? Blocks.AIR : up == 0 ? Places.pick(random, Blocks.MOSS_BLOCK, Blocks.MOSSY_COBBLESTONE, Blocks.STONE_BRICKS)
								: Places.pick(random, Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE));
					}
				}
			}
			for (int[] light : new int[][] {{3, -3}, {3, 2}, {7, -3}, {7, 2}}) {
				put(level, at(secret, light[0], light[1], 4), Blocks.LIGHT);
			}
			clue(level, secret, random);
			mechanism(level, secret);
		}
	}

	/** Older, greener stone where the way in is. Something you can notice without anything pointing at it. */
	private static void clue(ServerLevel level, Secret secret, RandomSource random) {
		for (int across = -2; across <= 1; across++) {
			for (int up = 1; up <= 4; up++) {
				boolean opening = across >= -1 && across <= 0 && up <= 3;
				put(level, at(secret, 0, across, up), secret.way() == Secret.Way.CRACKS && opening ? Blocks.CRACKED_STONE_BRICKS
						: Places.pick(random, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS));
			}
		}
		put(level, at(secret, 0, -1, 0), Blocks.MOSS_BLOCK);
		put(level, at(secret, -1, 0, 0), Blocks.MOSS_BLOCK);
		put(level, at(secret, -1, -1, 0), Blocks.MOSS_BLOCK);
		put(level, at(secret, -1, 1, 1), Blocks.MOSS_CARPET);
	}

	private static BlockPos[] candles(Secret secret) {
		return new BlockPos[] {at(secret, -3, -8, 1), at(secret, -4, 7, 1), at(secret, -19, -7, 1)};
	}

	private static void mechanism(ServerLevel level, Secret secret) {
		switch (secret.way()) {
			case CRACKS -> {
				for (int across = -1; across <= 0; across++) {
					for (int up = 1; up <= 3; up++) {
						Crates.placeWeak(level, at(secret, 0, across, up), Config.get().secrets.wallHits, () -> open(level, secret));
					}
				}
			}
			case BUTTON -> put(level, at(secret, -1, 5, 2), Blocks.STONE_BUTTON.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL).setValue(BlockStateProperties.HORIZONTAL_FACING, inward(secret)));
			case CANDLES -> {
				for (BlockPos pos : candles(secret)) {
					put(level, pos.below(), Blocks.CHISELED_STONE_BRICKS);
					put(level, pos, Blocks.CANDLE);
				}
			}
			case SKULL -> {
				put(level, at(secret, -2, 5, 1), Blocks.CHISELED_STONE_BRICKS);
				put(level, at(secret, -2, 5, 2), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 3 + secret.id() * 5 % 13));
			}
		}
	}

	/** Every spot where nothing else should be placed. */
	static List<Vec3> keepClear(Layout layout, Layout.Room room) {
		List<Vec3> spots = new ArrayList<>();
		for (Secret secret : layout.secrets) {
			if (secret.room() == room) {
				spots.add(Vec3.atBottomCenterOf(at(secret, -2, 0, 1)));
				for (BlockPos pos : candles(secret)) {
					spots.add(Vec3.atBottomCenterOf(pos));
				}
			}
		}
		return spots;
	}

	/** A right click on something. Returns whether it was part of a secret. */
	public static boolean click(ServerPlayer player, BlockPos pos) {
		ServerLevel level = player.level();
		Runnable take = TAKES.remove(pos);
		if (take != null) {
			take.run();
			return true;
		}
		Layout layout = Dungeon.layout();
		if (layout == null) {
			return false;
		}
		for (Secret secret : layout.secrets) {
			boolean mine = switch (secret.way()) {
				case BUTTON -> pos.equals(at(secret, -1, 5, 2));
				case SKULL -> pos.equals(at(secret, -2, 5, 2));
				case CANDLES -> List.of(candles(secret)).contains(pos);
				case CRACKS -> false;
			};
			if (!mine) {
				continue;
			}
			if (isFound(secret)) {
				return true;
			}
			switch (secret.way()) {
				case CANDLES -> {
					BlockState state = level.getBlockState(pos);
					if (state.is(Blocks.CANDLE) && !state.getValue(BlockStateProperties.LIT)) {
						put(level, pos, state.setValue(BlockStateProperties.LIT, true));
						int lit = LIT.merge(secret.id(), 1, Integer::sum);
						level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 0.9F + lit * 0.15F);
						level.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 6, 0.1, 0.1, 0.1, 0.01);
						if (lit == 3) {
							open(level, secret);
						}
					}
				}
				case SKULL -> {
					put(level, pos, level.getBlockState(pos).setValue(BlockStateProperties.ROTATION_16, inward(secret).get2DDataValue() * 4));
					level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.8F, 0.6F);
					open(level, secret);
				}
				default -> {
					level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 1, 0.8F);
					open(level, secret);
				}
			}
			return true;
		}
		return false;
	}

	public static void open(ServerLevel level, Secret secret) {
		if (!FOUND.add(secret.id())) {
			return;
		}
		for (int across = -1; across <= 0; across++) {
			for (int up = 1; up <= 3; up++) {
				BlockPos pos = at(secret, 0, across, up);
				Crates.forget(pos);
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_STONE_BRICKS.defaultBlockState()), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
				put(level, pos, Blocks.AIR);
			}
		}
		BlockPos door = at(secret, 0, 0, 1);
		level.playSound(null, door, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.5F, 0.5F);
		level.playSound(null, door, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 0.6F, 1.4F);
		Run.now().facts.secrets++;
		for (ServerPlayer player : Dungeon.fighters(level)) {
			Net.tell(player, "notice", secret.what().label + "|You found a secret|" + 0xFFD35C);
			Hero.of(player).gainXp(20 + 8 * Dungeon.floor());
		}
		fill(level, secret);
	}

	/** Puts what's inside inside. */
	private static void fill(ServerLevel level, Secret secret) {
		Vec3 middle = center(secret);
		BlockPos center = BlockPos.containing(middle);
		switch (secret.what()) {
			case VAULT -> {
				Crates.placeChest(level, at(secret, 7, -3, 1));
				Crates.placeChest(level, at(secret, 7, 2, 1));
				put(level, at(secret, 8, 0, 1), Blocks.GOLD_BLOCK);
				put(level, at(secret, 8, -1, 1), Blocks.GOLD_BLOCK);
				Dungeon.treasure(level, middle.add(0, 1, 0), 60, 0, Rarity.COMMON);
			}
			case VEIN -> {
				for (int[] spot : new int[][] {{8, -3}, {8, 2}, {6, -4}, {5, 3}}) {
					BlockPos pos = at(secret, spot[0], spot[1], 1);
					put(level, pos.below(), Blocks.AMETHYST_BLOCK);
					put(level, pos, Blocks.AMETHYST_CLUSTER);
					TAKES.put(pos, () -> {
						put(level, pos, Blocks.AIR);
						level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1.5F, 1);
						for (ServerPlayer player : Dungeon.fighters(level)) {
							Hero hero = Hero.of(player);
							int aether = 1 + Dungeon.floor() / 3, essence = 4 + 2 * Dungeon.floor();
							hero.progress.aether += aether;
							hero.progress.essence += essence;
							hero.save();
							player.sendOverlayMessage(Component.literal("+" + aether + " Aether, +" + essence + " Essence"));
						}
					});
				}
			}
			case SHRINE -> Dungeon.reward(level, middle, true);
			case CHAMPION -> Foe.of(Dungeon.miniboss(level, secret.room(), middle, Dungeon.fighters(level).size())).wake();
			case HERMIT -> Npc.HERMIT.appear(level, middle, inward(secret).toYRot());
			case RELIC -> {
				put(level, center, Blocks.CHISELED_STONE_BRICKS);
				for (ServerPlayer player : Dungeon.fighters(level)) {
					ItemStack relic = Drops.one("secret", Dungeon.floor(), level.getRandom());
					Dungeon.item(level, middle.add(0, 1.4, 0), player, relic);
				}
			}
			case ARCHIVE -> {
				put(level, center, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, inward(secret)));
				for (int across = -5; across <= 4; across++) {
					for (int up = 1; up <= 3; up++) {
						put(level, at(secret, 9, across, up), Blocks.BOOKSHELF);
					}
				}
			}
		}
	}

	/** Someone read the book in an archive. Everyone gets the next page they don't have. */
	static void read(ServerPlayer reader) {
		for (ServerPlayer player : Dungeon.fighters(reader.level())) {
			Hero hero = Hero.of(player);
			int next = hero.progress.pages.size();
			if (next < PAGES.size() && Run.now() != null && Run.now().read.add(player.getUUID())) {
				hero.progress.pages.add(Integer.toString(next));
				hero.gainXp(40 + 15 * Dungeon.floor());
				hero.save();
				Net.tell(player, "page", "Page " + (next + 1) + " of " + PAGES.size() + "|" + PAGES.get(next));
			} else if (player == reader) {
				int last = Math.max(0, next - 1);
				Net.tell(player, "page", "Page " + (last + 1) + " of " + PAGES.size() + "|" + PAGES.get(Math.min(last, PAGES.size() - 1)));
			}
		}
	}

	/** Dust falls from a hidden door when you're near it. */
	static void hint(ServerLevel level, Layout layout, List<ServerPlayer> players) {
		for (Secret secret : layout.secrets) {
			Vec3 at = Vec3.atCenterOf(at(secret, -1, 0, 3));
			if (!isFound(secret) && players.stream().anyMatch(player -> player.position().distanceTo(at) < 11)) {
				level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 5, 0.6, 0.3, 0.6, 0);
			}
		}
	}
}
