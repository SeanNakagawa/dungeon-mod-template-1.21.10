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

	private record Look(Block[] floor, Block[] wall, Block pillar, Block trim) {
	}

	private Rooms() {
	}

	private static Look look(Layout.Kind kind) {
		return switch (kind) {
			case START -> new Look(all(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS),
					all(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS), Blocks.CHISELED_STONE_BRICKS, Blocks.LANTERN);
			case BOSS -> new Look(all(Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES),
					all(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS), Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK);
			case TREASURE -> new Look(all(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE), all(Blocks.SANDSTONE, Blocks.CUT_SANDSTONE),
					Blocks.CHISELED_SANDSTONE, Blocks.GOLD_BLOCK);
			case SHRINE -> new Look(all(Blocks.SMOOTH_QUARTZ, Blocks.QUARTZ_BRICKS), all(Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_BLOCK),
					Blocks.QUARTZ_PILLAR, Blocks.SEA_LANTERN);
			case CRYPT -> new Look(all(Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_TILES), all(Blocks.DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE),
					Blocks.POLISHED_BASALT, Blocks.AMETHYST_BLOCK);
			case BONES -> new Look(all(Blocks.SMOOTH_BASALT, Blocks.BLACKSTONE), all(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS),
					Blocks.BONE_BLOCK, Blocks.SOUL_LANTERN);
			case NEST -> new Look(all(Blocks.MOSS_BLOCK, Blocks.ROOTED_DIRT, Blocks.COARSE_DIRT), all(Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE),
					Blocks.MOSSY_STONE_BRICKS, Blocks.BROWN_MUSHROOM);
			case LAIR -> new Look(all(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE), all(Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS),
					Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.LANTERN);
			case BARRACKS -> new Look(all(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_LOG), all(Blocks.STONE_BRICKS, Blocks.COBBLESTONE),
					Blocks.SPRUCE_LOG, Blocks.HAY_BLOCK);
			case EMBER -> new Look(all(Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, Blocks.BLACKSTONE), all(Blocks.RED_NETHER_BRICKS, Blocks.NETHER_BRICKS),
					Blocks.CHISELED_NETHER_BRICKS, Blocks.SHROOMLIGHT);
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
		return new AABB(ORIGIN_X - 4, Places.FLOOR - 30, ORIGIN_Z - 4, ORIGIN_X + Layout.MAX_WIDTH * CELL + 4, Places.FLOOR + 40, ORIGIN_Z + Layout.MAX_DEPTH * CELL + 4);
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
		int cx = (int) Math.floor(ARENA.x), cz = (int) Math.floor(ARENA.z), y = Places.FLOOR - 1, half = ARENA_RADIUS + 2, tall = 13;
		int i = slice - half;
		RandomSource random = RandomSource.create(slice * 17L);
		Look look = look(Layout.Kind.BOSS);
		for (int k = -half; k <= half; k++) {
			double far = Math.hypot(i, k);
			for (int h = -1; h <= tall + 1; h++) {
				Block block = Blocks.AIR;
				if (far <= half) {
					boolean wall = far > ARENA_RADIUS;
					if (h == -1 || h == tall + 1) {
						block = Blocks.DEEPSLATE;
					} else if (h == 0) {
						block = wall ? look.wall[0] : Math.abs(far - 9) < 0.6 || Math.abs(far - 18) < 0.6 ? Blocks.CRYING_OBSIDIAN
								: (Math.abs(i) < 1 || Math.abs(k) < 1) && far > 9 ? Blocks.POLISHED_DEEPSLATE : Places.pick(random, look.floor);
					} else if (wall) {
						block = h % 5 == 3 && Math.floorMod(i + k, 6) == 0 ? Blocks.AMETHYST_BLOCK : Places.pick(random, look.wall);
					} else if (h == 5 && Math.floorMod(i, 5) == 0 && Math.floorMod(k, 5) == 0) {
						block = Blocks.LIGHT;
					}
				}
				put(level, cx + i, y + h, cz + k, block);
			}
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
