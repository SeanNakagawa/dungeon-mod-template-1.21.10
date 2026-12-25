package net.sean.dungeonmod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The plan of one dungeon: a grid of cells carved into rooms of different shapes, joined by doors.
 * Only the plan, no blocks. Rooms builds it and Dungeon runs it.
 */
public final class Layout {
	/** What a room is about. Its mobs are in Dungeon and its blocks in Rooms. firstFloor is where it starts to appear. */
	public enum Kind {
		START(1), BOSS(1), TREASURE(1), SHRINE(1), CRYPT(1), BONES(1), NEST(1), BARRACKS(2), EMBER(3), LAIR(1);

		public final int firstFloor;

		Kind(int firstFloor) {
			this.firstFloor = firstFloor;
		}

		public boolean hasMobs() {
			return ordinal() >= CRYPT.ordinal();
		}
	}

	public record Cell(int x, int z) {
	}

	public static final class Room {
		public final int id;
		public final List<Cell> cells;
		public Kind kind = Kind.CRYPT;
		/** The id of its RoomEvent, or null. */
		public String event;
		public List<RoomModifier> modifiers = List.of();
		/** Whether a Runic Altar or a peddler is in here. */
		public boolean altar, merchant;

		Room(int id, List<Cell> cells) {
			this.id = id;
			this.cells = cells;
		}
	}

	/** Between a cell and the next one along x, or along z. from is the room on the near side. */
	public record Door(Cell cell, boolean alongX, int from, int to, boolean boss) {
		public Cell next() {
			return alongX ? new Cell(cell.x + 1, cell.z) : new Cell(cell.x, cell.z + 1);
		}

		public boolean touches(int room) {
			return from == room || to == room;
		}

		public int other(int room) {
			return from == room ? to : from;
		}
	}

	/** Width and depth in cells for each floor. Add a line for a bigger floor. */
	private static final int[][] SIZES = {{3, 4}, {4, 4}, {4, 5}, {5, 5}, {5, 6}, {5, 6}, {5, 6}, {5, 6}, {5, 6}, {5, 6}};
	public static final int FLOORS = SIZES.length;
	public static final int MAX_WIDTH = 5, MAX_DEPTH = 6;
	private static final double LOOPS = 0.25; // how often two neighbors get an extra door
	private static final double BOSS_AFTER = 0.6; // how much of the floor to clear before the boss door opens

	// Shapes as cells from the first one. Everything fits in 2x2, which is the most a structure block can save.
	private static final int[][][] SHAPES = {
			{{0, 0}, {1, 0}, {0, 1}, {1, 1}},
			{{0, 0}, {1, 0}, {0, 1}}, {{0, 0}, {1, 0}, {1, 1}}, {{0, 0}, {0, 1}, {1, 1}}, {{0, 0}, {0, 1}, {-1, 1}},
			{{0, 0}, {1, 0}}, {{0, 0}, {0, 1}}, {{0, 0}, {-1, 0}}, {{0, 0}, {0, -1}},
			{{0, 0}}};
	private static final int[] WEIGHTS = {2, 1, 1, 1, 1, 3, 3, 3, 3, 9};

	public final int floor, width, depth;
	public final List<Room> rooms = new ArrayList<>();
	public final List<Door> doors = new ArrayList<>();
	public final List<Secret> secrets = new ArrayList<>();
	public final Room start, boss;
	/** Rooms with mobs to clear before the boss door opens. */
	public final int needed;
	private final int[][] at;

	public Layout(int floor, long seed) {
		this.floor = floor;
		width = SIZES[floor - 1][0];
		depth = SIZES[floor - 1][1];
		at = new int[width][depth];
		for (int[] row : at) {
			java.util.Arrays.fill(row, -1);
		}
		Random random = new Random(seed);
		start = place(List.of(new Cell(random.nextInt(width), 0)));
		start.kind = Kind.START;
		int bx = random.nextInt(width - 1), bz = depth - 2;
		boss = place(List.of(new Cell(bx, bz), new Cell(bx + 1, bz), new Cell(bx, bz + 1), new Cell(bx + 1, bz + 1)));
		boss.kind = Kind.BOSS;
		fill(random);
		connect(random);
		decorate(random);
		surprise(random);
		int fights = (int) rooms.stream().filter(room -> room.kind.hasMobs()).count();
		needed = Math.max(1, (int) Math.ceil(fights * BOSS_AFTER));
	}

	public int roomAt(int x, int z) {
		return x < 0 || z < 0 || x >= width || z >= depth ? -1 : at[x][z];
	}

	private Room place(List<Cell> cells) {
		Room room = new Room(rooms.size(), cells);
		cells.forEach(cell -> at[cell.x][cell.z] = room.id);
		rooms.add(room);
		return room;
	}

	private void fill(Random random) {
		List<Cell> open = new ArrayList<>();
		for (int x = 0; x < width; x++) {
			for (int z = 0; z < depth; z++) {
				open.add(new Cell(x, z));
			}
		}
		Collections.shuffle(open, random);
		for (Cell cell : open) {
			while (at[cell.x][cell.z] < 0) {
				List<Cell> cells = new ArrayList<>();
				for (int[] step : SHAPES[shape(random)]) {
					int x = cell.x + step[0], z = cell.z + step[1];
					if (x < 0 || z < 0 || x >= width || z >= depth || at[x][z] >= 0) {
						cells.clear();
						break;
					}
					cells.add(new Cell(x, z));
				}
				if (!cells.isEmpty()) {
					place(cells);
				}
			}
		}
	}

	private static int shape(Random random) {
		int left = random.nextInt(java.util.Arrays.stream(WEIGHTS).sum());
		int i = 0;
		while ((left -= WEIGHTS[i]) >= 0) {
			i++;
		}
		return i;
	}

	private void connect(Random random) {
		// Every place where two different rooms share a wall.
		List<Door> walls = new ArrayList<>();
		for (int x = 0; x < width; x++) {
			for (int z = 0; z < depth; z++) {
				int here = at[x][z], east = roomAt(x + 1, z), south = roomAt(x, z + 1);
				if (east >= 0 && east != here) {
					walls.add(new Door(new Cell(x, z), true, here, east, false));
				}
				if (south >= 0 && south != here) {
					walls.add(new Door(new Cell(x, z), false, here, south, false));
				}
			}
		}
		Collections.shuffle(walls, random);

		// A winding path that reaches every room except the boss.
		boolean[] seen = new boolean[rooms.size()];
		seen[start.id] = seen[boss.id] = true;
		ArrayDeque<Integer> path = new ArrayDeque<>(List.of(start.id));
		while (!path.isEmpty()) {
			int here = path.peek();
			Door next = walls.stream().filter(door -> door.touches(here) && !seen[door.other(here)]).findFirst().orElse(null);
			if (next == null) {
				path.pop();
				continue;
			}
			doors.add(next);
			seen[next.other(here)] = true;
			path.push(next.other(here));
		}
		// A few loops, so there's more than one way around.
		for (Door door : walls) {
			if (!door.touches(boss.id) && !door.touches(start.id) && !joined(door.from, door.to) && random.nextDouble() < LOOPS) {
				doors.add(door);
			}
		}
		// The boss gets one door, on the neighbor that's the longest walk away.
		int[] far = distances();
		walls.stream().filter(door -> door.touches(boss.id) && door.other(boss.id) != start.id)
				.max(java.util.Comparator.comparingInt(door -> far[door.other(boss.id)]))
				.ifPresent(door -> doors.add(new Door(door.cell, door.alongX, door.from, door.to, true)));
	}

	private boolean joined(int a, int b) {
		return doors.stream().anyMatch(door -> door.touches(a) && door.touches(b));
	}

	/** Doors to walk through from the start to each room, or -1 if there's no way. */
	public int[] distances() {
		int[] far = new int[rooms.size()];
		java.util.Arrays.fill(far, -1);
		far[start.id] = 0;
		ArrayDeque<Integer> queue = new ArrayDeque<>(List.of(start.id));
		while (!queue.isEmpty()) {
			int here = queue.poll();
			for (Door door : doors) {
				if (door.touches(here) && far[door.other(here)] < 0) {
					far[door.other(here)] = far[here] + 1;
					queue.add(door.other(here));
				}
			}
		}
		return far;
	}

	/** Everything that makes one dungeon different from the next: events, modifiers, altars, peddlers and secrets. */
	private void surprise(Random random) {
		Config config = Config.get();
		List<RoomEvent.Kind> bag = new ArrayList<>(RoomEvent.KINDS.stream().filter(kind -> kind.firstFloor() <= floor).toList());
		int many = 0;
		List<Room> order = new ArrayList<>(rooms);
		Collections.shuffle(order, random);
		for (Room room : order) {
			boolean fight = room.kind.hasMobs() && room.kind != Kind.LAIR;
			// Optional ones only fit their own kind of room, so they don't use up the chances of the rest.
			float chance = fight ? config.events.chance + floor * config.events.perFloor : 0.55F;
			boolean first = joined(room.id, start.id); // the first fight is a plain one, and already waiting behind the door
			if ((!fight || many < config.events.most && !first) && random.nextFloat() < chance) {
				List<RoomEvent.Kind> fits = bag.stream().filter(kind -> kind.where() == room.kind || kind.where() == null && fight).toList();
				RoomEvent.Kind kind = pick(fits, RoomEvent.Kind::weight, random);
				if (kind != null) {
					room.event = kind.id();
					bag.remove(kind); // never the same one twice
					many += fight ? 1 : 0;
				}
			}
			if (room.kind.hasMobs() && !first) {
				room.modifiers = RoomModifier.pick(floor, random);
			}
		}
		List<Room> quiet = new ArrayList<>(order.stream().filter(room -> room != start && room != boss && room.event == null).toList());
		if (floor >= config.altars.firstFloor && random.nextFloat() < config.altars.chance && !quiet.isEmpty()) {
			quiet.removeFirst().altar = true;
		}
		if (random.nextFloat() < config.merchants.dungeonChance && !quiet.isEmpty()) {
			quiet.removeFirst().merchant = true;
		}
		hide(config.secrets, random);
	}

	/** Hidden rooms go against the outside of the grid, where there's space behind the wall. */
	private void hide(Config.Secrets config, Random random) {
		List<Secret> spots = new ArrayList<>();
		for (Room room : rooms) {
			for (Cell cell : room.cells) {
				for (int side = 0; side < 3; side++) {
					if (room != boss && room.event == null && (side == 0 && cell.x == 0 || side == 1 && cell.x == width - 1 || side == 2 && cell.z == 0)) {
						spots.add(new Secret(0, room, cell, side, null, null));
					}
				}
			}
		}
		Collections.shuffle(spots, random);
		List<Secret.What> whats = new ArrayList<>(List.of(Secret.What.values()));
		List<Secret.Way> ways = new ArrayList<>(List.of(Secret.Way.values()));
		Collections.shuffle(ways, random);
		for (Secret spot : spots) {
			if (secrets.size() >= 2 || random.nextFloat() >= (secrets.isEmpty() ? config.first : config.second)) {
				break;
			}
			if (secrets.stream().anyMatch(other -> other.room() == spot.room())) {
				continue;
			}
			Secret.What what = pick(whats, one -> one.weight, random);
			whats.remove(what);
			secrets.add(new Secret(secrets.size(), spot.room(), spot.cell(), spot.side(), ways.removeLast(), what));
		}
	}

	/** One of these, more often the ones with more weight, or null if there are none. */
	private static <T> T pick(List<T> from, java.util.function.ToDoubleFunction<T> weight, Random random) {
		double left = random.nextDouble() * from.stream().mapToDouble(weight).sum();
		for (T one : from) {
			left -= weight.applyAsDouble(one);
			if (left <= 0) {
				return one;
			}
		}
		return from.isEmpty() ? null : from.getLast();
	}

	private void decorate(Random random) {
		List<Kind> choices = java.util.Arrays.stream(Kind.values()).filter(kind -> kind.hasMobs() && kind != Kind.LAIR && kind.firstFloor <= floor).toList();
		List<Room> rest = new ArrayList<>(rooms);
		rest.remove(start);
		rest.remove(boss);
		// One treasure room, best at a dead end.
		List<Room> small = rest.stream().filter(room -> room.cells.size() == 1
				&& doors.stream().noneMatch(door -> door.boss && door.touches(room.id))
				&& !joined(room.id, start.id)).toList();
		if (!small.isEmpty() && rest.size() > 3) {
			Room treasure = small.stream().min(java.util.Comparator.comparingLong(
					room -> doors.stream().filter(door -> door.touches(room.id)).count())).get();
			treasure.kind = Kind.TREASURE;
			rest.remove(treasure);
			// And a shrine, if there's another spare small room.
			List<Room> spare = small.stream().filter(room -> room != treasure).toList();
			if (!spare.isEmpty() && rest.size() > 3) {
				Room shrine = spare.get(random.nextInt(spare.size()));
				shrine.kind = Kind.SHRINE;
				rest.remove(shrine);
			}
		}
		// One miniboss has a room to itself, away from the start.
		List<Room> lairs = rest.stream().filter(room -> !joined(room.id, start.id)).toList();
		if (!lairs.isEmpty() && rest.size() > 3) {
			Room lair = lairs.get(random.nextInt(lairs.size()));
			lair.kind = Kind.LAIR;
			rest.remove(lair);
		}
		List<Kind> bag = new ArrayList<>();
		for (Room room : rest) { // every kind comes up before any repeats
			if (bag.isEmpty()) {
				bag.addAll(choices);
				Collections.shuffle(bag, random);
			}
			room.kind = bag.removeLast();
		}
	}
}
