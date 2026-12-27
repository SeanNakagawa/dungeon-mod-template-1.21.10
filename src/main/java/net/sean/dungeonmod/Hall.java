package net.sean.dungeonmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The throne room under floor 10. Everything in it is measured from MIDDLE, which is also the middle of every scene that was made
 * for it: x to the side, z toward the throne. A long nave with aisles, and behind an arch the stairs and the throne.
 */
public final class Hall {
	public static final Vec3 MIDDLE = new Vec3(2300.5, Places.FLOOR, 0.5);
	public static final Vec3 SPAWN = MIDDLE.add(0, 0, -36), EXIT = MIDDLE.add(0, 0, -41);
	/** How far the floor goes: the nave and its aisles, the front, and where the stairs begin. */
	public static final double SIDE = 25, FRONT = -44, STAIRS = 15.5;
	private static final int FIRST = -46, LAST = 29, WIDE = 29, TALL = 25;
	public static final int SLICES = LAST - FIRST + 1;
	private static final int OX = (int) Math.floor(MIDDLE.x), OZ = (int) Math.floor(MIDDLE.z), Y = Places.FLOOR;

	private static final BlockState AIR = Blocks.AIR.defaultBlockState(), LIGHT = Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 15);

	private Hall() {
	}

	public static AABB bounds() {
		return new AABB(MIDDLE.x - WIDE - 2, Y - 3, MIDDLE.z + FIRST - 2, MIDDLE.x + WIDE + 2, Y + TALL + 3, MIDDLE.z + LAST + 2);
	}

	/** One slice from side to side, from the front wall to the one behind the throne. */
	public static void build(ServerLevel level, int slice) {
		int z = FIRST + slice;
		for (int x = -WIDE; x <= WIDE; x++) {
			for (int h = -2; h <= TALL; h++) {
				put(level, x, h, z, at(x, h, z));
			}
		}
	}

	private static void put(ServerLevel level, int x, int h, int z, BlockState state) {
		level.setBlock(new BlockPos(OX + x, Y + h, OZ + z), state, 2 | 16);
	}

	/** How high the floor is there, in blocks: 0 in the nave, and up five half steps to the throne. */
	public static double floor(double z) {
		return Math.max(0, Math.min(5, Math.ceil(z - STAIRS))) / 2;
	}

	private static int random(int x, int h, int z, int most) {
		return Math.floorMod((int) (x * 374761393L ^ h * 668265263L ^ z * 2147483647L) * 31 >> 7, most);
	}

	private static double arch(double from, double middle, double wide, double base, double rise) {
		double part = Math.abs(from - middle) / wide;
		return part >= 1 ? 0 : base + rise * Math.sqrt(1 - part * part);
	}

	private static Block color(String color, String what) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(color + "_" + what));
	}

	private static BlockState slab(Block slab, SlabType half) {
		return slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, half);
	}

	private static BlockState facing(Block block, Direction way) {
		return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, way);
	}

	private static BlockState banner(Direction way, int part) {
		return facing(HallBlocks.BANNER, way).setValue(HallBlocks.Banner.PART, part);
	}

	private static BlockState stone(int x, int h, int z) {
		int pick = random(x, h, z, 24);
		return (pick < 2 ? Blocks.CRACKED_STONE_BRICKS : pick == 2 && h < 5 ? Blocks.MOSSY_STONE_BRICKS : pick < 5 ? Blocks.ANDESITE : Blocks.STONE_BRICKS).defaultBlockState();
	}

	private static BlockState at(int x, int h, int z) {
		int side = Math.abs(x);
		boolean nave = z >= -44 && z <= 13, neck = z >= 14 && z <= 16, apse = z >= 17 && z <= 26;
		if (h < -1) {
			return Blocks.DEEPSLATE.defaultBlockState();
		}
		if (nave) {
			return nave(x, side, h, z);
		}
		if (neck) {
			return neck(x, side, h, z);
		}
		if (apse) {
			return apse(x, side, h, z);
		}
		return z < 0 ? front(x, side, h, z) : back(x, side, h, z);
	}

	/** The arched ceiling: ribs every ten blocks, and half blocks where the curve is between two whole ones. */
	private static BlockState vault(double top, int h, int z, int every) {
		boolean rib = Math.floorMod(z, every) == 0;
		if (rib && h >= top - 1) {
			return h < top + 2 ? HallBlocks.RIB.defaultBlockState() : null;
		}
		if (h >= top) {
			return h < top + 2 ? HallBlocks.VAULT.defaultBlockState() : null;
		}
		return h + 0.5 >= top ? slab(HallBlocks.VAULT_SLAB, SlabType.TOP) : AIR;
	}

	private static BlockState nave(int x, int side, int h, int z) {
		int bay = Math.floorMod(z + 5, 10) - 5; // 0 at a pillar, up to 5 between two
		boolean pillar = bay >= -1 && bay <= 1 && z < 12;
		int gap = 5 - Math.abs(bay);
		if (h == -1) {
			return floor(x, side, z);
		}
		if (side <= 13) {
			BlockState roof = vault(arch(x, 0, 14.6, 12, 10), h, z, 10);
			if (roof == null) {
				return Blocks.DEEPSLATE.defaultBlockState();
			}
			if (!roof.isAir()) {
				return roof;
			}
			if (h == 0 && side <= 2) {
				return side < 2 ? HallBlocks.CARPET.defaultBlockState() : facing(HallBlocks.CARPET_EDGE, x > 0 ? Direction.EAST : Direction.WEST);
			}
			if (side == 13 && bay == 0 && pillar && h >= 7 && h <= 9) {
				return banner(x > 0 ? Direction.WEST : Direction.EAST, 9 - h);
			}
			// Lanterns on chains, one ring of them over every other bay.
			if (Math.floorMod(z, 20) == 5 && z < 10 && x == 0 && h > 15) {
				return Blocks.IRON_CHAIN.defaultBlockState();
			}
			int near = Math.floorMod(z, 20) - 5;
			if (z < 12 && Math.abs(near) <= 2 && side <= 2) {
				if (h == 15 && (near == 0 || x == 0)) {
					return HallBlocks.TRIM.defaultBlockState();
				}
				if (h == 14 && (near == 0 && side == 2 || x == 0 && Math.abs(near) == 2)) {
					return Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
				}
			}
			return (h == 4 || h == 11) && Math.floorMod(x, 5) == 3 && Math.floorMod(z, 5) == 0 ? LIGHT : AIR;
		}
		if (side <= 16) { // the pillars, and the arches from one to the next
			if (pillar && h < 11) {
				boolean core = side == 15 || bay == 0;
				return (h == 0 ? HallBlocks.PILLAR_BASE : h == 10 ? HallBlocks.PILLAR_CAPITAL : h == 6 ? HallBlocks.PILLAR_BAND : core ? HallBlocks.PILLAR : HallBlocks.PILLAR).defaultBlockState();
			}
			if (h >= 11) {
				return h == 12 ? HallBlocks.TRIM.defaultBlockState() : h > 21 ? Blocks.DEEPSLATE.defaultBlockState() : stone(x, h, z);
			}
			double open = z >= 12 ? 9 : arch(gap, 0, 4.2, 7.4, 3);
			return h >= open ? (h == 10 ? HallBlocks.SLATE : HallBlocks.VAULT).defaultBlockState() : h == 4 && gap == 0 && side == 15 ? LIGHT : AIR;
		}
		if (side <= 25) {
			double top = arch(side, 21, 5.4, 8.5, 3.5);
			BlockState roof = vault(top, h, z, 10);
			if (roof == null) {
				return Blocks.DEEPSLATE.defaultBlockState();
			}
			if (!roof.isAir()) {
				return roof;
			}
			if (side == 25 && bay == 0) {
				return (h == 0 ? HallBlocks.PILLAR_BASE : h == 8 ? HallBlocks.PILLAR_CAPITAL : HallBlocks.PILLAR).defaultBlockState();
			}
			if (h == 0 && side == 25 && (bay == 2 || bay == -2)) {
				return HallBlocks.BRAZIER.defaultBlockState();
			}
			if (h == 0 && side >= 24 && random(x, 3, z, 7) == 0) { // it creeps in along the edges, and no further
				return Blocks.MOSS_CARPET.defaultBlockState();
			}
			return h == 3 && Math.floorMod(z, 5) == 0 && side == 21 ? LIGHT : AIR;
		}
		return wall(x, side - 26, h, z, bay);
	}

	/** An outer wall, seen from the inside. deep is 0 for what you see. */
	private static BlockState wall(int x, int deep, int h, int z, int bay) {
		int gap = 5 - Math.abs(bay);
		boolean window = gap <= 1 && h >= 4 && h <= (gap == 0 ? 9 : 8);
		if (window) { // tall and narrow, with something pale behind the glass
			return deep == 0 ? color(gap == 0 ? "yellow" : "red", "stained_glass").defaultBlockState() : deep == 1 ? LIGHT.setValue(BlockStateProperties.LEVEL, 13) : Blocks.SMOOTH_QUARTZ.defaultBlockState();
		}
		if (deep > 0) {
			return Blocks.DEEPSLATE_BRICKS.defaultBlockState();
		}
		return h <= 0 ? HallBlocks.SLATE.defaultBlockState() : h == 3 ? HallBlocks.TRIM.defaultBlockState() : h == 2 && gap <= 2 || h == 1 && gap <= 2 ? HallBlocks.RELIEF.defaultBlockState()
				: gap == 2 && h >= 3 && h <= 9 ? HallBlocks.SLATE.defaultBlockState() : stone(x, h, z);
	}

	private static BlockState floor(int x, int side, int z) {
		double round = Math.hypot(x, z + 12);
		if (round < 9.6 && round > 8.4 || side == 3) {
			return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
		}
		if (round <= 8.4 && round > 7.4 && Math.floorMod((int) Math.round(Math.atan2(z + 12, x) * 6 / Math.PI * 2), 3) == 0) {
			return HallBlocks.INLAY.defaultBlockState();
		}
		if (side == 13 || side == 17) {
			return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
		}
		if (side == 8 && Math.floorMod(z, 10) == 5) {
			return HallBlocks.INLAY.defaultBlockState();
		}
		if (side > 17 && random(x, 0, z, 9) == 0) {
			return (side > 22 ? Blocks.MOSS_BLOCK : Blocks.CRACKED_STONE_BRICKS).defaultBlockState();
		}
		boolean light = Math.floorMod(Math.floorDiv(x, 2) + Math.floorDiv(z, 2), 2) == 0;
		return (side > 17 ? light ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE : light ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE).defaultBlockState();
	}

	/** Steps are half a block high and one deep. height is where the top of this one is, in halves. */
	private static BlockState step(int side, int h, int height) {
		boolean runner = side <= 2;
		int full = height / 2;
		if (h < full) {
			return (runner ? Blocks.RED_NETHER_BRICKS : side == 3 ? HallBlocks.SLATE : Blocks.POLISHED_ANDESITE).defaultBlockState();
		}
		return h == full && height % 2 == 1 ? slab(runner ? Blocks.RED_NETHER_BRICK_SLAB : side == 3 ? HallBlocks.SLATE_SLAB : Blocks.POLISHED_ANDESITE_SLAB, SlabType.BOTTOM) : null;
	}

	/** The arch between the nave and the throne. The two pillars under it are models, because one of them has to fall. */
	private static BlockState neck(int x, int side, int h, int z) {
		if (h == -1) {
			return side < 26 ? floor(x, side, z) : Blocks.DEEPSLATE.defaultBlockState();
		}
		if (side > 12) {
			boolean front = z == 14;
			return !front ? Blocks.STONE_BRICKS.defaultBlockState() : side > 25 || h > 21 ? Blocks.DEEPSLATE.defaultBlockState() : side == 13 || h == 0 ? HallBlocks.SLATE.defaultBlockState()
					: h == 12 || h == 3 ? HallBlocks.TRIM.defaultBlockState() : side >= 19 && side <= 22 && h >= 4 && h <= 6 ? HallBlocks.RELIEF.defaultBlockState() : stone(x, h, z);
		}
		if (side >= 6 && side <= 8 && h < 14) {
			return Blocks.BARRIER.defaultBlockState();
		}
		double open = side <= 5 ? arch(x, 0, 5.8, 14, 4.6) : side >= 9 ? arch(side, 11, 2.9, 11.6, 2.4) : 14;
		if (h >= open) {
			return h > 22 ? Blocks.DEEPSLATE.defaultBlockState() : z == 15 || h < open + 1 ? HallBlocks.RIB.defaultBlockState() : h == 20 ? HallBlocks.TRIM.defaultBlockState() : stone(x, h, z);
		}
		if (z == 16) {
			BlockState step = step(side, h, 1);
			if (step != null) {
				return step;
			}
		}
		if (z < 16 && h == 0 && side <= 2) {
			return side < 2 ? HallBlocks.CARPET.defaultBlockState() : facing(HallBlocks.CARPET_EDGE, x > 0 ? Direction.EAST : Direction.WEST);
		}
		return AIR;
	}

	private static BlockState apse(int x, int side, int h, int z) {
		if (h == -1) {
			return Blocks.DEEPSLATE.defaultBlockState();
		}
		if (side > 12) {
			// A dead space behind the right wall. Something is going to come through there.
			if (x >= 15 && x <= 22 && h >= 3 && h <= 9 && z >= 19 && z <= 23) {
				return AIR;
			}
			return side > 14 ? Blocks.DEEPSLATE.defaultBlockState() : side == 14 ? Blocks.STONE_BRICKS.defaultBlockState()
					: h == 3 || h == 12 ? HallBlocks.TRIM.defaultBlockState() : z % 5 == 0 ? HallBlocks.PILLAR.defaultBlockState() : stone(x, h, z);
		}
		int height = Math.min(5, z - 15);
		BlockState step = step(side, h, height);
		if (step != null) {
			return step;
		}
		BlockState roof = vault(arch(x, 0, 13.4, 12.5, 8), h, z, 5);
		if (roof == null) {
			return Blocks.DEEPSLATE.defaultBlockState();
		}
		if (!roof.isAir()) {
			return roof;
		}
		if (side == 12 && z == 18 && h >= 7 && h <= 9) {
			return banner(x > 0 ? Direction.WEST : Direction.EAST, 9 - h);
		}
		return h == 5 && Math.floorMod(x, 5) == 0 && (z == 18 || z == 22 || z == 26) || h == 12 && x == 0 && z == 20 ? LIGHT : AIR;
	}

	private static BlockState back(int x, int side, int h, int z) {
		if (side > 12 || h > 20 || h < 0 || z > 28) {
			return Blocks.DEEPSLATE.defaultBlockState();
		}
		int from = Math.floorMod(x + 2, 4) - 2; // five narrow windows, the middle one the tallest
		int top = 17 - side / 2;
		if (side <= 9 && (from == 0) && h >= 9 && h <= top) {
			return z == 27 ? color(side < 3 ? "yellow" : "red", "stained_glass").defaultBlockState() : LIGHT.setValue(BlockStateProperties.LEVEL, 13);
		}
		return z > 27 ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : h == 3 || h == 8 ? HallBlocks.TRIM.defaultBlockState() : h > 3 && h < 8 && side > 3 ? HallBlocks.RELIEF.defaultBlockState()
				: h < 3 ? HallBlocks.SLATE.defaultBlockState() : stone(x, h, z);
	}

	private static BlockState front(int x, int side, int h, int z) {
		if (side > 25 || h > 21 || h < 0 || z < -45) {
			return Blocks.DEEPSLATE.defaultBlockState();
		}
		boolean gate = side <= 3 && h <= (side < 3 ? 6 : 5), frame = side <= 4 && h <= 7;
		return gate ? (h % 3 == 2 ? Blocks.DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS).defaultBlockState() : frame ? HallBlocks.SLATE.defaultBlockState()
				: h == 0 ? HallBlocks.SLATE.defaultBlockState() : h == 3 || h == 12 ? HallBlocks.TRIM.defaultBlockState() : stone(x, h, z);
	}

	// ---- What happens to it ----

	/** The wall to the right of the throne is gone, and it's dark behind it. */
	static void breakWall(ServerLevel level) {
		for (int z = 18; z <= 24; z++) {
			for (int h = 3; h <= 9; h++) {
				double far = Math.hypot((z - 21) / 2.9, (h - 5.8) / 3.1);
				if (far < 1 || far < 1.15 && random(3, h, z, 2) == 0) {
					put(level, 13, h, z, AIR);
					put(level, 14, h, z, AIR);
				}
			}
		}
		for (int i = 0; i < 9; i++) { // what's left of it lies on the floor
			int x = 9 + random(i, 1, 0, 4), z = 18 + random(i, 2, 0, 7);
			put(level, x, 3, z, slab(i % 2 == 0 ? Blocks.STONE_BRICK_SLAB : Blocks.COBBLESTONE_SLAB, SlabType.BOTTOM));
		}
	}

	/** Nothing stands in the way anymore where the left pillar was, except for its foot. */
	static void dropPillar(ServerLevel level) {
		for (int x = -8; x <= -6; x++) {
			for (int z = 14; z <= 16; z++) {
				for (int h = 3; h < 14; h++) {
					put(level, x, h, z, AIR);
				}
			}
		}
	}
}
