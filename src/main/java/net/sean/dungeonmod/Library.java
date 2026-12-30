package net.sean.dungeonmod;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Where Elias is fought: his library under floor 9, the schoolyard he remembers, and what's left when that's gone too. All three stand
 * next to each other from the start, so nobody waits while the fight moves from one to the next.
 *
 * What's made of blocks comes from data/dungeon-mod/places, and the rest is models made on the same plan, which stand in the middle
 * with yaw 180. Unlike the ballroom the plan isn't turned around: everyone walks in at +z, looking toward -z.
 */
public final class Library {
	public static final int FLOOR = 9;
	public static final Place ROOM = new Place("library", 3000), YARD = new Place("alive", 3200), VOID = new Place("void", 3400);
	private static final Place DEAD = new Place("dead", 3200); // only its blocks, over the living one
	private static final List<Place> PLACES = List.of(ROOM, YARD, VOID);
	public static final int SLICES = PLACES.stream().mapToInt(place -> place.deep).max().orElseThrow();
	/** Which of them the fight is in. */
	private static Place now = ROOM;

	/** The order the blocks have in those files. */
	private static final BlockState[] BLOCKS = {state(Blocks.AIR), state(Blocks.STONE_BRICKS), state(Blocks.DEEPSLATE_BRICKS), state(Blocks.DEEPSLATE_TILES), state(Blocks.POLISHED_ANDESITE), state(Blocks.SMOOTH_STONE), state(Blocks.CALCITE),
			state(Blocks.DARK_OAK_PLANKS), named("blue_wool"), named("light_gray_wool"), state(Blocks.GRASS_BLOCK), state(Blocks.DIRT_PATH), state(Blocks.PALE_MOSS_BLOCK), state(Blocks.GRAVEL), state(Blocks.SHORT_GRASS), state(Blocks.CORNFLOWER),
			state(Blocks.OXEYE_DAISY), state(Blocks.AZURE_BLUET), state(Blocks.DEAD_BUSH), slab(Blocks.DARK_OAK_SLAB, SlabType.TOP), slab(Blocks.SMOOTH_STONE_SLAB, SlabType.BOTTOM), slab(Blocks.SMOOTH_STONE_SLAB, SlabType.BOTTOM),
			state(Blocks.BARRIER), state(Blocks.DEEPSLATE), state(Blocks.LIGHT).setValue(BlockStateProperties.LEVEL, 15), slab(Blocks.STONE_BRICK_SLAB, SlabType.BOTTOM), slab(Blocks.DEEPSLATE_BRICK_SLAB, SlabType.BOTTOM), state(Blocks.DIRT)};
	private static final int BARRIER = 22, HALF = 20;

	private Library() {
	}

	private static BlockState state(Block block) {
		return block.defaultBlockState();
	}

	private static BlockState named(String name) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(name)).defaultBlockState();
	}

	private static BlockState slab(Block slab, SlabType half) {
		return slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, half);
	}

	/** One of the three. */
	public static final class Place {
		public final String name;
		public final Vec3 middle;
		private final int ox, oy, oz, wide, high, deep;
		private final byte[] blocks;

		private Place(String name, int x) {
			this.name = name;
			middle = new Vec3(x, Places.FLOOR, 0);
			try (DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(Library.class.getResourceAsStream("/data/dungeon-mod/places/" + name + ".bin")))) {
				ox = in.readShort();
				oy = in.readShort();
				oz = in.readShort();
				wide = in.readShort();
				high = in.readShort();
				deep = in.readShort();
				blocks = new byte[wide * high * deep];
				for (int i = 0; i < blocks.length;) {
					byte what = in.readByte();
					for (int left = in.readUnsignedShort(); left > 0; left--) {
						blocks[i++] = what;
					}
				}
			} catch (IOException problem) {
				throw new UncheckedIOException("No place called " + name, problem);
			}
		}

		/** From the plan to the world. */
		public Vec3 at(double x, double y, double z) {
			return middle.add(x, y, z);
		}

		private int block(int x, int y, int z) {
			x -= ox;
			y -= oy;
			z -= oz;
			return x < 0 || y < 0 || z < 0 || x >= wide || y >= high || z >= deep ? 0 : blocks[(y * deep + z) * wide + x];
		}

		private BlockPos pos(int x, int y, int z) {
			return new BlockPos((int) middle.x + x, Places.FLOOR + y, z);
		}

		private void slice(ServerLevel level, int slice) {
			for (int x = ox; slice < deep && x < ox + wide; x++) {
				for (int y = oy; y < oy + high; y++) {
					put(level, x, y, oz + slice);
				}
			}
		}

		private void put(ServerLevel level, int x, int y, int z) {
			BlockPos at = pos(x, y, z);
			BlockState state = BLOCKS[block(x, y, z)];
			if (level.getBlockState(at) != state) {
				level.setBlock(at, state, 2 | 16);
			}
		}

		AABB bounds() {
			return new AABB(middle.x + ox - 2, middle.y + oy - 2, oz - 2, middle.x + ox + wide + 2, middle.y + oy + high + 2, oz + deep + 2);
		}

		/** How high the floor is there: he works on a low platform. */
		double floor(double x, double z) {
			int what = block((int) Math.floor(x - middle.x), 0, (int) Math.floor(z));
			return middle.y + (this != ROOM || what == 0 || what == BARRIER || x > middle.x + 11 || x < middle.x - 11 || z > -22 ? 0 : what == HALF || what == HALF + 1 ? 0.5 : 1);
		}

		/** Whether something this wide fits there without standing in a wall or in the furniture. */
		boolean isFree(double x, double z, double wide) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					int cx = (int) Math.floor(x + dx * wide - middle.x), cz = (int) Math.floor(z + dz * wide);
					if (block(cx, 1, cz) != 0 && block(cx, 1, cz) != 24 || block(cx, -1, cz) == 0) {
						return false;
					}
				}
			}
			return true;
		}
	}

	static Place now() {
		return now;
	}

	static void go(Place place) {
		now = place;
	}

	static Place of(Vec3 at) {
		return PLACES.stream().filter(place -> place.bounds().contains(at)).findFirst().orElse(null);
	}

	static Vec3 spawn() {
		return now == ROOM ? ROOM.at(0, 0, 27) : now.at(0, 0, 14);
	}

	static List<AABB> bounds() {
		return PLACES.stream().map(Place::bounds).toList();
	}

	/** One slice of each of them. */
	static void build(ServerLevel level, int slice) {
		if (slice == 0) {
			now = ROOM;
		}
		PLACES.forEach(place -> place.slice(level, slice));
	}

	/** The schoolyard dies, or comes back, as far as this from the tree. Returns whether that was all of it. */
	static void wither(ServerLevel level, double from, double to, boolean dies) {
		for (int x = DEAD.ox; x < DEAD.ox + DEAD.wide; x++) {
			for (int z = DEAD.oz; z < DEAD.oz + DEAD.deep; z++) {
				double far = Math.hypot(x + 0.5, z + 10.5);
				if (far < from || far >= to) {
					continue;
				}
				for (int y = DEAD.oy; y < DEAD.oy + DEAD.high; y++) {
					if (DEAD.block(x, y, z) != YARD.block(x, y, z)) {
						(dies ? DEAD : YARD).put(level, x, y, z);
					}
				}
			}
		}
	}

	/** Something that stood there is gone, and so is what kept people from walking through it. Against a wall it stays. */
	static void open(ServerLevel level, Vec3 at, double wide) {
		int mx = (int) Math.floor(at.x - ROOM.middle.x), mz = (int) Math.floor(at.z), r = (int) Math.ceil(wide);
		for (int x = mx - r; x <= mx + r; x++) {
			for (int z = mz - r; z <= mz + r; z++) {
				for (int y = 0; y < 12; y++) {
					int what = ROOM.block(x, y, z);
					if (what == BARRIER && Math.abs(x + 0.5) < 26 && z > -32 && Math.abs(x + 0.5 + ROOM.middle.x - at.x) <= wide && Math.abs(z + 0.5 - at.z) <= wide) {
						level.setBlock(ROOM.pos(x, y, z), BLOCKS[0], 2 | 16);
					}
				}
			}
		}
	}
}
