package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Turns a Layout into blocks, one cell at a time so the game doesn't freeze. These rooms are stand-ins.
 *
 * A cell is 24x24 blocks with its outer ring as wall, so a one-cell room is 22x22 inside, two cells are
 * 46x22 and four are 46x46. Ceilings are 9 up. Doorways are 4 wide and 5 tall, in the middle of a cell's side.
 */
public final class Rooms {
	public static final int CELL = 24, HEIGHT = 9;
	public static final int ORIGIN_X = 1000, ORIGIN_Z = 0;
	public static final int DOOR_FROM = 10, DOOR_TO = 13, DOOR_HEIGHT = 5;
	private static final int CLEARANCE = 14; // blocks above the floor that get rewritten every time

	/** green is how overgrown it is, from 0 to 5. */
	private record Look(Block[] floor, Block[] wall, Block pillar, Block trim, int green) {
	}

	private Rooms() {
	}

	/**
	 * The first theme: catacombs that nature is taking back. Every kind of room has its own stone and its own amount of green,
	 * so they feel like parts of one place without looking the same.
	 */
	private static Look look(Layout.Kind kind) {
		return switch (kind) {
			case START -> new Look(all(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSS_BLOCK),
					all(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS), Blocks.CHISELED_STONE_BRICKS, Blocks.LANTERN, 3);
			case BOSS -> new Look(all(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.MOSS_BLOCK),
					all(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.MOSSY_COBBLESTONE), Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK, 2);
			case TREASURE -> new Look(all(Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF), all(Blocks.TUFF_BRICKS, Blocks.CHISELED_TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.MOSSY_STONE_BRICKS),
					Blocks.CHISELED_TUFF, Blocks.GOLD_BLOCK, 2);
			case SHRINE -> new Look(all(Blocks.POLISHED_DIORITE, Blocks.CALCITE, Blocks.MOSS_BLOCK), all(Blocks.CALCITE, Blocks.DIORITE, Blocks.POLISHED_DIORITE),
					Blocks.QUARTZ_PILLAR, Blocks.SEA_LANTERN, 4);
			// Burial chambers
			case CRYPT -> new Look(all(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE), all(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS),
					Blocks.CHISELED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, 2);
			// Where the bones went
			case BONES -> new Look(all(Blocks.TUFF, Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL), all(Blocks.COBBLED_DEEPSLATE, Blocks.TUFF_BRICKS, Blocks.DEEPSLATE_BRICKS),
					Blocks.BONE_BLOCK, Blocks.SOUL_LANTERN, 1);
			// Given up to the roots
			case NEST -> new Look(all(Blocks.MOSS_BLOCK, Blocks.ROOTED_DIRT, Blocks.MOSS_BLOCK, Blocks.COARSE_DIRT), all(Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS, Blocks.PACKED_MUD),
					Blocks.MANGROVE_ROOTS, Blocks.BROWN_MUSHROOM_BLOCK, 5);
			case LAIR -> new Look(all(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE), all(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.DEEPSLATE_BRICKS),
					Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.LANTERN, 1);
			// An abandoned chapel
			case BARRACKS -> new Look(all(Blocks.SPRUCE_PLANKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS), all(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSSY_STONE_BRICKS),
					Blocks.DARK_OAK_LOG, Blocks.BOOKSHELF, 2);
			// Still warm, for some reason
			case EMBER -> new Look(all(Blocks.MUD_BRICKS, Blocks.PACKED_MUD, Blocks.NETHER_BRICKS), all(Blocks.MUD_BRICKS, Blocks.MUD_BRICKS, Blocks.RED_NETHER_BRICKS),
					Blocks.CHISELED_NETHER_BRICKS, Blocks.SHROOMLIGHT, 1);
		};
	}

	private static Block[] all(Block... blocks) {
		return blocks;
	}

	// ---- Where things are ----

	/** Which room a position is in, or -1. */
	public static int roomAt(Layout layout, Vec3 at) {
		return layout.roomAt(Math.floorDiv((int) Math.floor(at.x) - ORIGIN_X, CELL), Math.floorDiv((int) Math.floor(at.z) - ORIGIN_Z, CELL));
	}

	public static Vec3 center(Layout.Cell cell) {
		return new Vec3(ORIGIN_X + cell.x() * CELL + CELL / 2.0, Places.FLOOR, ORIGIN_Z + cell.z() * CELL + CELL / 2.0);
	}

	/** The middle of the room. An L has its middle in a corner, so that one uses its first cell. */
	public static Vec3 center(Layout.Room room) {
		if (room.cells.size() == 3) {
			return center(room.cells.getFirst());
		}
		Vec3 sum = Vec3.ZERO;
		for (Layout.Cell cell : room.cells) {
			sum = sum.add(center(cell));
		}
		return sum.scale(1.0 / room.cells.size());
	}

	/** Far enough in that you've left the doorway. */
	public static boolean isInside(Vec3 at) {
		double x = Math.floorMod((int) Math.floor(at.x) - ORIGIN_X, CELL), z = Math.floorMod((int) Math.floor(at.z) - ORIGIN_Z, CELL);
		return x >= 2 && x <= CELL - 3 && z >= 2 && z <= CELL - 3;
	}

	public static AABB bounds() {
		return new AABB(ORIGIN_X - 14, Places.FLOOR - 30, ORIGIN_Z - 14, ORIGIN_X + Layout.MAX_WIDTH * CELL + 14, Places.FLOOR + 40, ORIGIN_Z + Layout.MAX_DEPTH * CELL + 14);
	}

	/** A free spot to stand in this room, away from everyone in it. */
	public static Vec3 spot(ServerLevel level, Layout.Room room, List<Vec3> avoid, RandomSource random) {
		Vec3 best = center(room);
		double bestGap = -1;
		for (int i = 0; i < 24; i++) {
			Layout.Cell cell = room.cells.get(random.nextInt(room.cells.size()));
			BlockPos pos = new BlockPos(ORIGIN_X + cell.x() * CELL + 3 + random.nextInt(CELL - 6), Places.FLOOR, ORIGIN_Z + cell.z() * CELL + 3 + random.nextInt(CELL - 6));
			if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir() || level.getBlockState(pos.below()).isAir()) {
				continue;
			}
			Vec3 at = Vec3.atBottomCenterOf(pos);
			double gap = avoid.stream().mapToDouble(at::distanceTo).min().orElse(99);
			if (gap >= 8) {
				return at;
			}
			if (gap > bestGap) {
				bestGap = gap;
				best = at;
			}
		}
		return best;
	}

	// ---- Building ----

	/** Writes one cell of the grid. Cells this floor doesn't use are emptied. */
	public static void buildCell(ServerLevel level, Layout layout, int cx, int cz) {
		int x0 = ORIGIN_X + cx * CELL, z0 = ORIGIN_Z + cz * CELL, y = Places.FLOOR - 1;
		int id = layout.roomAt(cx, cz);
		RandomSource random = RandomSource.create(cx * 31L + cz * 7L + layout.floor * 1009L);
		Look look = id < 0 ? null : look(layout.rooms.get(id).kind);
		for (int i = 0; i < CELL; i++) {
			for (int k = 0; k < CELL; k++) {
				int sideX = i == 0 ? -1 : i == CELL - 1 ? 1 : 0, sideZ = k == 0 ? -1 : k == CELL - 1 ? 1 : 0;
				// Open toward cells of the same room. The corner of an L still needs its post.
				boolean wall = sideX != 0 && layout.roomAt(cx + sideX, cz) != id || sideZ != 0 && layout.roomAt(cx, cz + sideZ) != id
						|| sideX != 0 && sideZ != 0 && layout.roomAt(cx + sideX, cz + sideZ) != id;
				for (int h = -1; h <= CLEARANCE; h++) {
					Block block = Blocks.AIR;
					if (look != null) {
						if (h == -1) {
							block = Blocks.DEEPSLATE;
						} else if (h == 0) {
							block = wall ? look.wall[0] : Places.pick(random, look.floor);
						} else if (h <= HEIGHT) {
							block = wall ? Places.pick(random, look.wall) : Blocks.AIR;
						} else if (h == HEIGHT + 1) {
							block = look.wall[0];
						}
					}
					put(level, x0 + i, y + h, z0 + k, block);
				}
			}
		}
		if (look == null) {
			return;
		}
		furnish(level, layout.rooms.get(id), look, x0, y, z0, random);
		overgrow(level, layout.rooms.get(id), look, x0, y, z0, random);
		// Unseen lights, so you can read the fight.
		for (int i = 4; i < CELL; i += 5) {
			for (int k = 4; k < CELL; k += 5) {
				if (level.getBlockState(new BlockPos(x0 + i, y + 5, z0 + k)).isAir()) {
					put(level, x0 + i, y + 5, z0 + k, Blocks.LIGHT);
				}
			}
		}
		for (Layout.Door door : layout.doors) {
			if (door.cell().equals(new Layout.Cell(cx, cz)) || door.next().equals(new Layout.Cell(cx, cz))) {
				hang(level, door, cx, cz);
			}
		}
	}

	private static void furnish(ServerLevel level, Layout.Room room, Look look, int x0, int y, int z0, RandomSource random) {
		int[] spots = {5, 17};
		for (int i : spots) {
			for (int k : spots) {
				if (room.kind == Layout.Kind.START || room.kind == Layout.Kind.BOSS || room.kind == Layout.Kind.SHRINE || random.nextInt(10) < 6) {
					for (int h = 1; h <= HEIGHT; h++) {
						put(level, x0 + i, y + h, z0 + k, look.pillar);
						put(level, x0 + i + 1, y + h, z0 + k, look.pillar);
						put(level, x0 + i, y + h, z0 + k + 1, look.pillar);
						put(level, x0 + i + 1, y + h, z0 + k + 1, look.pillar);
					}
				} else if (look.trim != Blocks.SOUL_LANTERN && look.trim != Blocks.LANTERN) {
					for (int n = 0; n < 3; n++) {
						put(level, x0 + i + random.nextInt(2), y + 1, z0 + k + random.nextInt(2), look.trim);
					}
				}
			}
		}
		if (room.kind == Layout.Kind.BOSS) {
			portal(level, room, x0, y, z0);
		}
		switch (room.kind) {
			case START -> {
				put(level, x0 + 11, y + 1, z0 + 11, Blocks.CAMPFIRE);
				put(level, x0 + 15, y + 1, z0 + 4, Blocks.CRAFTING_TABLE);
			}
			case TREASURE -> {
				for (int[] at : new int[][] {{11, 11, 2}, {12, 11, 1}, {11, 12, 1}, {12, 12, 3}, {10, 12, 1}, {13, 11, 1}}) {
					for (int h = 1; h <= at[2]; h++) {
						put(level, x0 + at[0], y + h, z0 + at[1], Blocks.GOLD_BLOCK);
					}
				}
			}
			case SHRINE -> {
				for (int i = 10; i <= 13; i++) {
					for (int k = 10; k <= 13; k++) {
						put(level, x0 + i, y, z0 + k, Blocks.SEA_LANTERN);
					}
				}
			}
			case NEST -> {
				for (int n = 0; n < 14; n++) { // webs up high, where they don't catch you
					put(level, x0 + 2 + random.nextInt(CELL - 4), y + HEIGHT - random.nextInt(2), z0 + 2 + random.nextInt(CELL - 4), Blocks.COBWEB);
				}
			}
			case BONES -> {
				for (int i : spots) {
					put(level, x0 + i, y + 1, z0 + 11, Blocks.SOUL_LANTERN);
				}
			}
			default -> {
			}
		}
	}

	/** Everything that makes it old: plants, broken things and graves. Kept away from doorways and the middle, where people fight. */
	private static void overgrow(ServerLevel level, Layout.Room room, Look look, int x0, int y, int z0, RandomSource random) {
		// Vines down the walls and roots from the ceiling.
		for (int n = 0; n < look.green * 7; n++) {
			boolean alongX = random.nextBoolean(), near = random.nextBoolean();
			int along = 2 + random.nextInt(CELL - 4), x = x0 + (alongX ? along : near ? 1 : CELL - 2), z = z0 + (alongX ? near ? 1 : CELL - 2 : along);
			int wx = alongX ? x : x + (near ? -1 : 1), wz = alongX ? z + (near ? -1 : 1) : z;
			if (along >= DOOR_FROM - 1 && along <= DOOR_TO + 1 || level.getBlockState(new BlockPos(wx, y + 5, wz)).isAir()) {
				continue;
			}
			var side = alongX ? near ? net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH : net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH
					: near ? net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST : net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST;
			for (int h = HEIGHT, end = HEIGHT - 2 - random.nextInt(6); h >= Math.max(1, end); h--) {
				if (level.getBlockState(new BlockPos(x, y + h, z)).isAir()) {
					level.setBlock(new BlockPos(x, y + h, z), Blocks.VINE.defaultBlockState().setValue(side, true), 2 | 16);
				}
			}
		}
		for (int n = 0; n < look.green * 5; n++) {
			int x = x0 + 2 + random.nextInt(CELL - 4), z = z0 + 2 + random.nextInt(CELL - 4);
			if (level.getBlockState(new BlockPos(x, y + HEIGHT, z)).isAir()) {
				put(level, x, y + HEIGHT, z, random.nextInt(3) == 0 ? Blocks.SPORE_BLOSSOM : Blocks.HANGING_ROOTS);
			}
			x = x0 + 2 + random.nextInt(CELL - 4);
			z = z0 + 2 + random.nextInt(CELL - 4);
			if (level.getBlockState(new BlockPos(x, y + 1, z)).isAir() && level.getBlockState(new BlockPos(x, y, z)).isCollisionShapeFullBlock(level, new BlockPos(x, y, z))) {
				put(level, x, y + 1, z, Blocks.MOSS_CARPET);
			}
		}
		// One or two bigger things, each in its own corner of the cell.
		int[][] corners = {{2, 8}, {8, 2}, {15, 21}, {21, 15}, {2, 15}, {15, 2}, {21, 8}, {8, 21}};
		int first = random.nextInt(corners.length);
		for (int n = 0; n < 1 + random.nextInt(2); n++) {
			int[] at = corners[(first + n * 3) % corners.length];
			int x = x0 + at[0], z = z0 + at[1];
			boolean free = level.getBlockState(new BlockPos(x, y + 1, z)).canBeReplaced() && !level.getBlockState(new BlockPos(x, y, z)).isAir();
			if (!free) {
				continue;
			}
			switch (room.kind) {
				case CRYPT, BONES, LAIR -> { // a stone coffin, one half of it open
					boolean along = at[0] == 2 || at[0] == 21;
					put(level, x, y + 1, z, Blocks.POLISHED_TUFF);
					put(level, x + (along ? 0 : 1), y + 1, z + (along ? 1 : 0), random.nextBoolean() ? Blocks.POLISHED_TUFF : Blocks.BONE_BLOCK);
					put(level, x, y + 2, z, Blocks.POLISHED_TUFF_SLAB);
				}
				case START, BARRACKS, SHRINE -> { // what's left of a statue
					put(level, x, y + 1, z, Blocks.CHISELED_STONE_BRICKS);
					put(level, x, y + 2, z, Blocks.STONE_BRICK_WALL);
					if (random.nextBoolean()) {
						put(level, x, y + 3, z, Blocks.CHISELED_STONE_BRICKS);
					} else {
						put(level, x + (at[0] < 12 ? 1 : -1), y + 1, z, Blocks.STONE_BRICK_SLAB);
					}
				}
				case NEST, TREASURE -> { // a shallow pool
					for (int a = 0; a < 2; a++) {
						for (int b = 0; b < 2; b++) {
							int px = x + (at[0] < 12 ? a : -a), pz = z + (at[1] < 12 ? b : -b);
							if (level.getBlockState(new BlockPos(px, y + 1, pz)).canBeReplaced()) {
								put(level, px, y, pz, Blocks.WATER);
								put(level, px, y + 1, pz, Blocks.AIR);
							}
						}
					}
				}
				default -> {
					put(level, x, y + 1, z, Blocks.DECORATED_POT);
				}
			}
		}
		// Old seals in the floor.
		if ((room.kind == Layout.Kind.CRYPT || room.kind == Layout.Kind.LAIR || room.kind == Layout.Kind.START) && random.nextInt(3) > 0) {
			for (int n = 0; n < 16; n++) {
				double turn = n * Math.PI / 8;
				int x = x0 + 12 + (int) Math.round(Math.cos(turn) * 3.4 - 0.5), z = z0 + 12 + (int) Math.round(Math.sin(turn) * 3.4 - 0.5);
				put(level, x, y, z, n % 4 == 0 ? Blocks.CRYING_OBSIDIAN : Blocks.CHISELED_TUFF);
			}
		}
		// Traps, in the open where you'd run.
		if (room.kind.hasMobs() && random.nextFloat() < Config.get().traps.chance) {
			Block trap = room.kind == Layout.Kind.EMBER ? ModItems.FLAME_VENT : ModItems.SPIKE_TRAP;
			boolean along = random.nextBoolean();
			int from = 7 + random.nextInt(2), row = random.nextBoolean() ? 8 : 15;
			for (int n = 0; n < 8; n += 1 + random.nextInt(2)) {
				int x = x0 + (along ? from + n : row), z = z0 + (along ? row : from + n);
				if (level.getBlockState(new BlockPos(x, y + 1, z)).canBeReplaced()) {
					put(level, x, y, z, trap);
					put(level, x, y + 1, z, Blocks.AIR);
				}
			}
		}
	}

	/** Beside the way through, for something you can walk up to: an altar or someone to trade with. */
	public static Vec3 nook(Layout.Room room, boolean far) {
		Layout.Cell cell = far ? room.cells.getLast() : room.cells.getFirst();
		return new Vec3(ORIGIN_X + cell.x() * CELL + (far ? 15.5 : 8.5), Places.FLOOR, ORIGIN_Z + cell.z() * CELL + (far ? 19.5 : 4.5));
	}

	/** Clears the space around the grid, where the last dungeon's secrets were. One strip each time it's called. */
	public static final int EDGES = Layout.MAX_DEPTH * 2 + Layout.MAX_WIDTH;

	public static void clearEdge(ServerLevel level, int strip) {
		boolean north = strip >= Layout.MAX_DEPTH * 2;
		int along = north ? strip - Layout.MAX_DEPTH * 2 : strip / 2;
		for (int a = 0; a < CELL; a++) {
			for (int out = 1; out <= 11; out++) {
				int x = ORIGIN_X + (north ? along * CELL + a : strip % 2 == 0 ? -out : Layout.MAX_WIDTH * CELL - 1 + out), z = ORIGIN_Z + (north ? -out : along * CELL + a);
				for (int h = -1; h <= 7; h++) {
					put(level, x, Places.FLOOR - 1 + h, z, Blocks.AIR);
				}
			}
		}
	}

	/** Where the way to the arena is: the middle of the boss's room. */
	public static final double PORTAL_RADIUS = 3;

	/** One cell's share of the round platform the portal sits on. */
	private static void portal(ServerLevel level, Layout.Room room, int x0, int y, int z0) {
		Vec3 middle = center(room);
		for (int i = 0; i < CELL; i++) {
			for (int k = 0; k < CELL; k++) {
				double far = Math.hypot(x0 + i + 0.5 - middle.x, z0 + k + 0.5 - middle.z);
				if (far < PORTAL_RADIUS + 1.6) {
					put(level, x0 + i, y, z0 + k, far < PORTAL_RADIUS ? Blocks.SCULK : Blocks.CRYING_OBSIDIAN);
				}
			}
		}
	}

	// ---- The arena ----

	/** Far from the rooms, with no doors. A placeholder until there's a build for it. */
	public static final Vec3 ARENA = new Vec3(2000.5, Places.FLOOR, 0.5);
	public static final int ARENA_RADIUS = 25;
	public static final Vec3 ARENA_SPAWN = ARENA.add(0, 0, -17);
	/** Slices buildArena is done in, so it doesn't freeze the game. */
	public static final int ARENA_SLICES = ARENA_RADIUS * 2 + 5;

	public static void buildArena(ServerLevel level, int slice) {
		buildArena(level, slice, 1);
	}

	/** On the Seraph's floor the ceiling is one thick mass of leaves and roots. */
	public static void buildArena(ServerLevel level, int slice, int floor) {
		boolean canopy = floor == 6;
		int cx = (int) Math.floor(ARENA.x), cz = (int) Math.floor(ARENA.z), y = Places.FLOOR - 1, half = ARENA_RADIUS + 2, tall = 18;
		int i = slice - half;
		RandomSource random = RandomSource.create(slice * 17L);
		Look look = look(Layout.Kind.BOSS);
		for (int k = -half; k <= half; k++) {
			double far = Math.hypot(i, k);
			for (int h = -1; h <= tall + 1; h++) {
				Block block = Blocks.AIR;
				if (far <= half) {
					boolean wall = far > ARENA_RADIUS;
					int moss = random.nextInt(9);
					if (h == -1 || h == tall + 1) {
						block = Blocks.DEEPSLATE;
					} else if (h == 0) {
						block = wall ? look.wall[0] : far > 20 && moss < 4 || moss == 0 ? Blocks.MOSS_BLOCK : Math.abs(far - 9) < 0.6 || Math.abs(far - 18) < 0.6 ? Blocks.CRYING_OBSIDIAN
								: (Math.abs(i) < 1 || Math.abs(k) < 1) && far > 9 ? Blocks.POLISHED_DEEPSLATE : Places.pick(random, look.floor);
					} else if (wall) {
						block = h % 5 == 3 && Math.floorMod(i + k, 6) == 0 ? Blocks.AMETHYST_BLOCK : moss < 2 ? Blocks.MOSSY_COBBLESTONE : Places.pick(random, look.wall);
					} else if (h == 5 && Math.floorMod(i, 5) == 0 && Math.floorMod(k, 5) == 0) {
						block = Blocks.LIGHT;
					} else if (canopy) {
						block = canopy(random, far, h, tall);
					}
				}
				put(level, cx + i, y + h, cz + k, block);
			}
		}
	}

	private static Block canopy(RandomSource random, double far, int h, int tall) {
		double low = tall - 2 - Math.max(0, far - 9) * 0.32 - random.nextInt(3) * 0.7; // it comes down along the walls
		if (h > low) {
			return random.nextInt(9) < 2 ? Blocks.MUDDY_MANGROVE_ROOTS : random.nextInt(3) == 0 ? Blocks.MANGROVE_LEAVES : Blocks.AZALEA_LEAVES;
		}
		return h > low - 1 && random.nextInt(4) == 0 ? Blocks.HANGING_ROOTS : Blocks.AIR;
	}

	/** Where the way out opens once the boss is gone: under an arch against the south wall. */
	public static final Vec3 EXIT = ARENA.add(0, 0, -21);

	public static void buildExit(ServerLevel level, Vec3 at) {
		int cx = (int) Math.floor(at.x), cz = (int) Math.floor(at.z) - 1;
		for (int x = -3; x <= 3; x++) {
			for (int h = 0; h < 6; h++) {
				boolean frame = Math.abs(x) == 3 || h == 5;
				put(level, cx + x, Places.FLOOR + h, cz, !frame ? Blocks.AIR : (x + h) % 3 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
			}
		}
		for (int x = -2; x <= 2; x++) {
			put(level, cx + x, Places.FLOOR + 4, cz, Blocks.HANGING_ROOTS);
		}
		for (int side : new int[] {-3, 3}) {
			put(level, cx + side, Places.FLOOR + 6, cz, Blocks.LANTERN);
		}
	}

	public static AABB arenaBounds() {
		return new AABB(ARENA, ARENA).inflate(ARENA_RADIUS + 6, 30, ARENA_RADIUS + 6);
	}

	/** Frames and shuts a doorway, on this cell's half of it. */
	private static void hang(ServerLevel level, Layout.Door door, int cx, int cz) {
		boolean near = door.cell().equals(new Layout.Cell(cx, cz));
		int edge = near ? CELL - 1 : 0;
		Block frame = door.boss() ? Blocks.CRYING_OBSIDIAN : Blocks.POLISHED_DEEPSLATE;
		for (int across = DOOR_FROM - 1; across <= DOOR_TO + 1; across++) {
			for (int h = 0; h <= DOOR_HEIGHT + 1; h++) {
				boolean opening = across >= DOOR_FROM && across <= DOOR_TO && h >= 1 && h <= DOOR_HEIGHT;
				place(level, door, cx, cz, edge, across, h, opening ? door.boss() ? Blocks.REDSTONE_BLOCK : Blocks.DARK_OAK_PLANKS : frame);
			}
		}
	}

	public static void open(ServerLevel level, Layout.Door door) {
		for (int across = DOOR_FROM; across <= DOOR_TO; across++) {
			for (int h = 1; h <= DOOR_HEIGHT; h++) {
				place(level, door, door.cell().x(), door.cell().z(), CELL - 1, across, h, Blocks.AIR);
				place(level, door, door.next().x(), door.next().z(), 0, across, h, Blocks.AIR);
			}
		}
	}

	/** The middle of a doorway, on the floor. */
	public static Vec3 doorway(Layout.Door door) {
		return center(door.cell()).add(door.alongX() ? CELL / 2.0 : 0, 0, door.alongX() ? 0 : CELL / 2.0);
	}

	private static void place(ServerLevel level, Layout.Door door, int cx, int cz, int edge, int across, int h, Block block) {
		int x = ORIGIN_X + cx * CELL + (door.alongX() ? edge : across), z = ORIGIN_Z + cz * CELL + (door.alongX() ? across : edge);
		put(level, x, Places.FLOOR - 1 + h, z, block);
	}

	private static void put(ServerLevel level, int x, int y, int z, Block block) {
		level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), 2 | 16);
	}
}
