package net.sean.dungeonmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Aurelia's Gilded Hall under floor 8: 48 wide, 60 long and 18 high, with her platform at one end and a gallery at the other. No
 * windows, and the only light is candles.
 *
 * It was designed with her at -z. Here everyone walks in looking toward +z, so the whole plan is turned around once: at() turns a
 * place on the plan into one in the world, and everything else in here is measured on the plan. The gilding, mirrors, portraits and
 * chandeliers are one model, made on the same plan, that stands in the middle.
 */
public final class Ballroom {
	public static final int FLOOR = 8;
	public static final Vec3 MIDDLE = new Vec3(2600, Places.FLOOR, 0);
	public static final Vec3 SPAWN = at(0, 0, 18.5), EXIT = at(0, 0, 27);
	private static final int FIRST = -38, LAST = 32, WIDE = 26, TALL = 20;
	public static final int SLICES = LAST - FIRST + 1;
	/** Where the ribs of the vault are, the pillars, and how far those are from the middle line. */
	private static final double[] RIBS = {-29, -14, -4, 6, 17, 29};
	static final double[] PILLARS = {-14, -4, 6, 17};
	static final double PILLAR = 16, SIDE = 24, NEAR = 30, FAR = -30;

	private static final BlockState AIR = Blocks.AIR.defaultBlockState(), DEEP = Blocks.DEEPSLATE.defaultBlockState();

	private Ballroom() {
	}

	/** From the plan to the world. */
	public static Vec3 at(double x, double y, double z) {
		return new Vec3(MIDDLE.x - x, MIDDLE.y + y, MIDDLE.z - z);
	}

	/** And back. */
	public static Vec3 plan(Vec3 at) {
		return new Vec3(MIDDLE.x - at.x, at.y - MIDDLE.y, MIDDLE.z - at.z);
	}

	public static AABB bounds() {
		return new AABB(MIDDLE.x - WIDE - 2, MIDDLE.y - 3, MIDDLE.z - LAST - 2, MIDDLE.x + WIDE + 2, MIDDLE.y + TALL + 3, MIDDLE.z - FIRST + 2);
	}

	public static boolean contains(Vec3 at) {
		return bounds().contains(at);
	}

	/** One slice from side to side. */
	public static void build(ServerLevel level, int slice) {
		int z = FIRST + slice;
		for (int x = -WIDE; x < WIDE; x++) {
			for (int h = -2; h <= TALL; h++) {
				put(level, x, h, z, block(x, h, z));
			}
		}
	}

	/** x, h and z count blocks on the plan. */
	private static void put(ServerLevel level, int x, int h, int z, BlockState state) {
		level.setBlock(new BlockPos((int) MIDDLE.x - x - 1, Places.FLOOR + h, -z - 1), state, 2 | 16);
	}

	/** How high the floor is there, from the middle of the room. up is for someone who's on the gallery, and not under it. */
	public static double floor(double x, double z, boolean up) {
		double side = Math.abs(x);
		if (z < -21) {
			return side <= PILLAR ? 4 : 0;
		}
		if (z < -13) {
			int step = (int) Math.floor(z + 21);
			return side <= stairs(step) ? 4 - (step + 1) * 0.5 : 0;
		}
		if (z >= 21) {
			return up ? 5 : 0;
		}
		if (z >= 11 && side >= 20) {
			return 5 - ((int) Math.floor(21 - z - 0.0001) + 1) * 0.5;
		}
		return 0;
	}

	/** The same in the world, for something at this height or above it. */
	public static double floor(Vec3 at) {
		Vec3 plan = plan(at);
		return MIDDLE.y + floor(plan.x, plan.z, plan.y > 4.2);
	}

	private static double stairs(int step) {
		return 6.5 + step * 0.65;
	}

	static double vault(double x) {
		return 12.4 + Math.sqrt(Math.max(0, 1 - x / 24.4 * (x / 24.4))) * 5.6;
	}

	private static BlockState slab(net.minecraft.world.level.block.Block slab, SlabType half) {
		return slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, half);
	}

	private static BlockState light(int level) {
		return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
	}

	private static int random(int x, int h, int z, int most) {
		return Math.floorMod((int) (x * 374761393L ^ h * 668265263L ^ z * 2147483647L) * 31 >> 7, most);
	}

	private static BlockState brick(int x, int h, int z) {
		return (random(x, h, z, 3) == 0 ? HallBlocks.OLD_VAULT_DARK : HallBlocks.OLD_VAULT).defaultBlockState();
	}

	private static BlockState block(int x, int h, int z) {
		double mx = x + 0.5, mz = z + 0.5, side = Math.abs(mx);
		if (h < -1) {
			return DEEP;
		}
		if (z < FAR) {
			return behind(x, h, z, side);
		}
		if (z >= NEAR || side > SIDE) {
			boolean seen = z == NEAR && side < SIDE || side < SIDE + 1 && z < NEAR;
			return seen ? wall(x, h, z) : DEEP;
		}
		if (h == -1) {
			return (Math.floorMod(Math.floorDiv(x, 2) + Math.floorDiv(z, 2), 2) == 0 ? HallBlocks.BALLROOM_FLOOR : HallBlocks.BALLROOM_FLOOR_DARK).defaultBlockState();
		}
		double top = vault(mx);
		boolean rib = false;
		for (double at : RIBS) {
			rib |= Math.abs(mz - at) < 1;
		}
		if (rib && h >= top - 1) {
			return h < top + 2 ? HallBlocks.BALLROOM_PLASTER.defaultBlockState() : DEEP;
		}
		if (h >= top) {
			return h < top + 2 ? brick(x, h, z) : DEEP;
		}
		if (h + 0.5 >= top) {
			return slab(HallBlocks.OLD_VAULT_SLAB, SlabType.TOP);
		}
		for (double at : PILLARS) {
			if (Math.abs(mz - at) < 1 && Math.abs(side - PILLAR) < 1) {
				return HallBlocks.BALLROOM_PILLAR.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Y);
			}
		}
		if (z >= 21) {
			if (h == 4) {
				return HallBlocks.BALLROOM_IVORY.defaultBlockState();
			}
			return h == 5 && z == 21 && side < 19.6 ? Blocks.BARRIER.defaultBlockState() : lamp(x, h, z, top);
		}
		double floor = floor(mx, mz, false);
		if (h + 1 <= floor) {
			return HallBlocks.BALLROOM_MARBLE.defaultBlockState();
		}
		if (h < floor) {
			return slab(HallBlocks.BALLROOM_MARBLE_SLAB, SlabType.BOTTOM);
		}
		if (z == -22 && h == 4 && side > 7 && side < PILLAR) {
			return Blocks.BARRIER.defaultBlockState();
		}
		return lamp(x, h, z, top);
	}

	private static BlockState wall(int x, int h, int z) {
		return h < 0 || h > 15 ? DEEP : h < 2 ? HallBlocks.BALLROOM_PANEL.defaultBlockState() : h < 11 ? HallBlocks.BALLROOM_DAMASK.defaultBlockState()
				: h == 11 ? HallBlocks.BALLROOM_TRIM.defaultBlockState() : brick(x, h, z);
	}

	/** The wall behind her, and the place behind the great mirror where the one in it stands. */
	private static BlockState behind(int x, int h, int z, double side) {
		boolean open = side < 4 && h >= 4 && h < 14;
		if (open && z > -37) {
			return z == -31 ? Blocks.BARRIER.defaultBlockState() : h == 8 && side < 1 && (z == -33 || z == -36) ? light(13) : AIR;
		}
		if (z < -31 && side < 5 && h >= 3 && h < 15) {
			return h == 3 ? HallBlocks.BALLROOM_CARPET.defaultBlockState() : z < -36 ? HallBlocks.BALLROOM_DAMASK.defaultBlockState() : HallBlocks.BALLROOM_PLASTER.defaultBlockState();
		}
		if (z < -31 || side > SIDE) {
			return DEEP;
		}
		return h > 15 ? brick(x, h, z) : wall(x, h, z);
	}

	// ---- Candles ----

	private static final int LIT = 15, OUT = 13, LAST_LIGHT = 8, HIGHEST = 13;

	/** Close together, because light fades fast and this is the one bright room down here. */
	private static boolean lights(int x, int h, int z, double top) {
		return Math.floorMod(x, 3) == 1 && Math.floorMod(z, 3) == 1 && h < top - 1 && h <= HIGHEST && (h % 3 == 1 || h == 5 && (z >= 21 || z < -21));
	}

	private static BlockState lamp(int x, int h, int z, double top) {
		return lights(x, h, z, top) ? light(LIT) : AIR;
	}

	/** Which of the four groups of candles lights this place: hers on both sides, and then the ones by the gallery. */
	private static int group(double x, double z) {
		return (z > 4 ? 2 : 0) + (x > 0 ? 1 : 0);
	}

	/** One of the four groups goes out, or 4 for whatever still burns. */
	static void snuff(ServerLevel level, int group) {
		for (int x = -24; x < 24; x++) {
			for (int z = -30; z < 30; z++) {
				if (group < 4 && group(x + 0.5, z + 0.5) != group) {
					continue;
				}
				for (int h = 1; h <= HIGHEST; h++) {
					BlockPos at = new BlockPos((int) MIDDLE.x - x - 1, Places.FLOOR + h, -z - 1);
					if (level.getBlockState(at).is(Blocks.LIGHT)) {
						level.setBlock(at, light(group == 4 ? LAST_LIGHT : OUT), 2 | 16);
					}
				}
			}
		}
	}

	/** The great mirror is off the wall, and there's only wall behind it. */
	static void close(ServerLevel level) {
		for (int x = -4; x < 4; x++) {
			for (int h = 4; h < 14; h++) {
				put(level, x, h, -31, HallBlocks.BALLROOM_PLASTER.defaultBlockState());
			}
		}
	}

	/** Whether a straight line on the plan runs into a pillar, for things that fly low. */
	static boolean isPillar(double x, double z, double wide) {
		for (double at : PILLARS) {
			if (Math.abs(z - at) < 1.1 + wide && Math.abs(Math.abs(x) - PILLAR) < 1.1 + wide) {
				return true;
			}
		}
		return false;
	}
}
