package net.sean.dungeonmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Builds the starter town and arena out of blocks. Raise a VERSION to have it rebuilt in old worlds. */
public final class Places {
	public static final int FLOOR = 65; // where feet go
	public static final Vec3 TOWN_SPAWN = new Vec3(0.5, FLOOR, 13.5);
	public static final Vec3 ARENA = new Vec3(400.5, FLOOR, 0.5);
	public static final int ARENA_HALF = 17;
	public static final Vec3 ARENA_SPAWN = ARENA.add(0, 0, -12);

	private static final int TOWN_VERSION = 1, ARENA_VERSION = 2;
	private static final int TOWN_RADIUS = 27;

	private Places() {
	}

	private static void put(ServerLevel level, int x, int y, int z, Block block) {
		put(level, x, y, z, block.defaultBlockState());
	}

	private static void put(ServerLevel level, int x, int y, int z, BlockState state) {
		level.setBlock(new BlockPos(x, y, z), state, 2);
	}

	// A stack of bedrock under each place says which version is standing there.
	private static boolean standing(ServerLevel level, int x, int z, int version) {
		return level.getBlockState(new BlockPos(x, 10 + version, z)).is(Blocks.BEDROCK);
	}

	public static void buildTown(ServerLevel level) {
		if (standing(level, 0, 0, TOWN_VERSION)) {
			return;
		}
		RandomSource random = RandomSource.create(7);
		int y = FLOOR - 1;
		for (int x = -TOWN_RADIUS; x <= TOWN_RADIUS; x++) {
			for (int z = -TOWN_RADIUS; z <= TOWN_RADIUS; z++) {
				double far = Math.hypot(x, z);
				if (far > TOWN_RADIUS + 0.3) {
					continue;
				}
				boolean path = Math.abs(x) < 3 || Math.abs(z) < 3 && Math.abs(x) < 18 || far < 9;
				put(level, x, y, z, path ? pick(random, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.ANDESITE) : Blocks.GRASS_BLOCK);
				// The island tapers off underneath.
				int depth = 2 + (int) ((TOWN_RADIUS - far) * 0.45) + random.nextInt(2);
				for (int d = 1; d <= depth; d++) {
					put(level, x, y - d, z, d < 3 ? Blocks.DIRT : Blocks.STONE);
				}
				if (far > TOWN_RADIUS - 1 && Math.abs(x) > 2) {
					put(level, x, y + 1, z, Blocks.COBBLESTONE_WALL);
				} else if (!path && random.nextInt(9) == 0) {
					put(level, x, y + 1, z, pick(random, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.POPPY, Blocks.OXEYE_DAISY));
				}
			}
		}
		// Fountain
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				double far = Math.hypot(x, z);
				if (far < 3.4) {
					put(level, x, y + 1, z, far > 2.3 ? Blocks.POLISHED_ANDESITE : Blocks.WATER);
				}
			}
		}
		for (int i = 1; i <= 3; i++) {
			put(level, 0, y + i, 0, Blocks.CHISELED_STONE_BRICKS);
		}
		put(level, 0, y + 4, 0, Blocks.SEA_LANTERN);

		house(level, -14, -10, Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS);
		house(level, 14, -10, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.DEEPSLATE_TILES);
		house(level, -14, 9, Blocks.DARK_OAK_LOG, Blocks.BIRCH_PLANKS, Blocks.SPRUCE_PLANKS);
		house(level, 14, 9, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.DARK_OAK_PLANKS);
		for (int[] at : new int[][] {{-6, 6}, {6, 6}, {-6, -6}, {6, -6}, {-4, 17}, {4, 17}, {-4, -14}, {4, -14}}) {
			put(level, at[0], y + 1, at[1], Blocks.COBBLESTONE_WALL);
			put(level, at[0], y + 2, at[1], Blocks.OAK_FENCE);
			put(level, at[0], y + 3, at[1], Blocks.OAK_FENCE);
			put(level, at[0], y + 4, at[1], Blocks.LANTERN);
		}
		for (int[] at : new int[][] {{-8, 20}, {8, 20}, {-22, 0}, {22, 1}}) {
			tree(level, at[0], y + 1, at[1]);
		}
		// Dungeon gate at the north end
		for (int x = -4; x <= 4; x++) {
			for (int h = 1; h <= 8; h++) {
				boolean opening = Math.abs(x) < 3 && h < 7;
				put(level, x, y + h, -22, opening ? Blocks.SCULK : h == 8 && Math.abs(x) == 4 ? Blocks.AIR : Blocks.DEEPSLATE_BRICKS);
				if (!opening && h < 8) {
					put(level, x, y + h, -21, Blocks.POLISHED_DEEPSLATE);
				}
			}
		}
		put(level, 0, y + 7, -20, Blocks.AMETHYST_BLOCK);
		for (int s : new int[] {-3, 3}) {
			put(level, s, y + 1, -20, Blocks.SOUL_SAND);
			put(level, s, y + 2, -20, Blocks.SOUL_FIRE);
		}
		put(level, 0, 10 + TOWN_VERSION, 0, Blocks.BEDROCK);
	}

	private static void house(ServerLevel level, int cx, int cz, Block post, Block wall, Block roof) {
		int side = cx < 0 ? 1 : -1; // the door faces the middle of town
		for (int x = -4; x <= 4; x++) {
			for (int z = -3; z <= 3; z++) {
				boolean edge = Math.abs(x) == 4 || Math.abs(z) == 3;
				put(level, cx + x, FLOOR - 1, cz + z, Blocks.SPRUCE_PLANKS);
				for (int h = 0; h < 4; h++) {
					boolean corner = Math.abs(x) == 4 && Math.abs(z) == 3;
					boolean door = x == 4 * side && z == 0 && h < 2;
					boolean window = !corner && h == 1 && (Math.abs(x) == 4 ? Math.abs(z) == 2 : Math.abs(x) == 2);
					Block block = !edge || door ? Blocks.AIR : corner ? post : window ? Blocks.GLASS : wall;
					put(level, cx + x, FLOOR + h, cz + z, block);
				}
			}
			for (int z = -4; z <= 4; z++) { // a stepped roof with its ridge along x
				int h = 4 + (4 - Math.abs(z));
				put(level, cx + x, FLOOR + h, cz + z, roof);
				if (Math.abs(x) == 4) {
					for (int fill = 4; fill < h; fill++) {
						put(level, cx + x, FLOOR + fill, cz + z, wall);
					}
				}
			}
		}
		put(level, cx, FLOOR + 3, cz, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
		put(level, cx, FLOOR + 4, cz, roof);
		put(level, cx - 3 * side, FLOOR, cz - 2, Blocks.BARREL);
		put(level, cx - 3 * side, FLOOR, cz + 2, Blocks.CRAFTING_TABLE);
	}

	private static void tree(ServerLevel level, int cx, int y, int cz) {
		BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
		for (int x = -2; x <= 2; x++) {
			for (int z = -2; z <= 2; z++) {
				for (int h = 3; h <= 6; h++) {
					if (Math.hypot(x, z) < (h < 5 ? 2.6 : 1.5)) {
						put(level, cx + x, y + h, cz + z, leaves);
					}
				}
			}
		}
		for (int h = 0; h < 5; h++) {
			put(level, cx, y + h, cz, Blocks.OAK_LOG);
		}
	}

	public static void buildArena(ServerLevel level) {
		int cx = (int) Math.floor(ARENA.x), cz = (int) Math.floor(ARENA.z);
		if (standing(level, cx, cz, ARENA_VERSION)) {
			return;
		}
		RandomSource random = RandomSource.create(11);
		int y = FLOOR - 1, half = ARENA_HALF;
		for (int x = -half - 1; x <= half + 1; x++) {
			for (int z = -half - 1; z <= half + 1; z++) {
				boolean wall = Math.abs(x) > half || Math.abs(z) > half;
				boolean lamp = Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0;
				put(level, cx + x, y - 1, cz + z, Blocks.DEEPSLATE);
				put(level, cx + x, y, cz + z, lamp ? Blocks.SEA_LANTERN
						: pick(random, Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_TILES));
				for (int h = 1; h <= 11; h++) {
					put(level, cx + x, y + h, cz + z, wall ? pick(random, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS) : Blocks.AIR);
				}
				put(level, cx + x, y + 12, cz + z, lamp ? Blocks.SEA_LANTERN : Blocks.DEEPSLATE_BRICKS);
			}
		}
		for (int sx : new int[] {-11, 11}) {
			for (int sz : new int[] {-11, 11}) {
				for (int x = -1; x <= 1; x++) {
					for (int z = -1; z <= 1; z++) {
						for (int h = 1; h <= 11; h++) {
							boolean base = h == 1 || h == 11;
							if (base || x == 0 || z == 0) {
								put(level, cx + sx + x, y + h, cz + sz + z, base ? Blocks.POLISHED_DEEPSLATE : h % 4 == 2 ? Blocks.AMETHYST_BLOCK : Blocks.POLISHED_BASALT);
							}
						}
					}
				}
			}
		}
		for (int x = -15; x <= 15; x += 5) { // unseen lights, so you can read the fight
			for (int z = -15; z <= 15; z += 5) {
				BlockPos at = new BlockPos(cx + x, y + 4, cz + z);
				if (level.getBlockState(at).isAir()) {
					level.setBlock(at, Blocks.LIGHT.defaultBlockState(), 2);
				}
			}
		}
		for (int i = 0; i < 14; i++) { // amethyst along the walls
			int along = random.nextInt(half * 2 - 3) - half + 2;
			int edge = random.nextBoolean() ? half : -half;
			boolean flip = random.nextBoolean();
			for (int h = 1; h <= 1 + random.nextInt(3); h++) {
				put(level, cx + (flip ? edge : along), y + h, cz + (flip ? along : edge), Blocks.AMETHYST_BLOCK);
			}
		}
		put(level, cx, 10 + ARENA_VERSION, cz, Blocks.BEDROCK);
	}

	private static Block pick(RandomSource random, Block... blocks) {
		return blocks[random.nextInt(blocks.length)];
	}
}
