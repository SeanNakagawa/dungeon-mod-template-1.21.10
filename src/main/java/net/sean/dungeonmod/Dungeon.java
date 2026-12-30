package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;

/** The town and the one dungeon run that everybody shares. */
public final class Dungeon {
	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DungeonMod.id("dungeon"));

	/** LOBBY and COUNTDOWN happen in town. CLEARED leaves time to pick up loot. */
	public enum Phase { LOBBY, COUNTDOWN, FIGHT, CLEARED }

	/** What the map shows for each room. */
	public static final int HIDDEN = 0, SEEN = 1, FIGHTING = 2, DONE = 3;

	private static final int COUNTDOWN_TICKS = 60;
	private static final float HEALTH_PER_PLAYER = 0.4F;
	private static final float CHEST_CHANCE = 0.22F, CRATE_CHANCE = 0.6F, STRAY_MINIBOSS = 0.06F;
	private static final float MOB_LOOT = 0.025F, ELITE_LOOT = 0.18F;
	private static final int PORTAL_TICKS = 30; // everyone standing in it
	private static final int REWARD_EVERY = 2; // a pick 1 of 3 after this many fights
	private static final float SHARD_CHANCE = 0.03F;

	private static Phase phase = Phase.LOBBY;
	private static int timer, built, slices, portal;
	private static boolean atBoss;
	private static int floor = 1;
	private static Layout layout;
	private static int[] states = {};
	private static final Set<Layout.Door> open = new HashSet<>();
	private static final Map<Mob, Integer> homes = new HashMap<>();
	private static final Set<UUID> ready = new HashSet<>();
	private static final Set<UUID> party = new HashSet<>();
	private static final Set<UUID> down = new HashSet<>();
	private static final List<Mob> mobs = new ArrayList<>();
	private static final List<Drop> drops = new ArrayList<>();
	/** Rooms with something going on, by their number. */
	private static final Map<Integer, Encounter> encounters = new HashMap<>();
	/** Called in the middle of a fight. They give no loot and count for nothing, so nobody can farm them. */
	private static final Set<Mob> summoned = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
	/** The boss, and whether its last body just fell. */
	private static BossFight boss;
	private static final Map<UUID, Integer> leaving = new HashMap<>();
	/** Minibosses and the bar over the screen of anyone close to one. */
	private static final Map<Mob, ServerBossEvent> minis = new HashMap<>();

	/** Something on the floor and whose it is. coins is what it's worth, shard is what it gives everyone, and with neither it's an item. */
	private record Drop(ItemEntity item, UUID owner, int coins, Boon shard) {
	}

	/** A place that gives each player a choice of upgrades once. */
	private record Reward(ItemEntity orb, boolean ownOnly, Set<UUID> taken, Map<String, List<Boon>> offers) {
	}

	private static final List<Reward> rewards = new ArrayList<>();

	private Dungeon() {
	}

	/** Everywhere a run can take place. */
	private static List<net.minecraft.world.phys.AABB> places() {
		List<net.minecraft.world.phys.AABB> all = new ArrayList<>(List.of(Rooms.bounds(), Rooms.arenaBounds(), Hall.bounds(), Ballroom.bounds()));
		all.addAll(Library.bounds());
		return all;
	}

	/** Whether the rooms and the arena are held in memory. Without that the game puts away far off enemies, and they'd look beaten. */
	private static boolean kept = true;

	private static void keep(ServerLevel level, boolean on) {
		if (kept == on) {
			return;
		}
		kept = on;
		for (net.minecraft.world.phys.AABB place : places()) {
			for (int x = (int) Math.floor(place.minX) >> 4; x <= (int) Math.floor(place.maxX) >> 4; x++) {
				for (int z = (int) Math.floor(place.minZ) >> 4; z <= (int) Math.floor(place.maxZ) >> 4; z++) {
					level.setChunkForced(x, z, on);
				}
			}
		}
	}

	/** Another world, so nobody has picked a floor yet. */
	static void firstFloor() {
		floor = 1;
	}

	public static void reset() {
		phase = Phase.LOBBY;
		timer = built = portal = 0;
		atBoss = false;
		rewards.clear();
		layout = null;
		states = new int[0];
		open.clear();
		homes.clear();
		ready.clear();
		party.clear();
		down.clear();
		mobs.clear();
		drops.clear();
		boss = null;
		kept = true; // so the next look at the lobby lets go of them
		encounters.values().forEach(Encounter::mend);
		encounters.clear();
		summoned.clear();
		leaving.clear();
		Secrets.clearAll();
		Altar.clearAll();
		Merchant.clearAll();
		Combos.clearAll();
		Walls.clearAll();
		Run.end();
		minis.values().forEach(ServerBossEvent::removeAllPlayers);
		minis.clear();
		Crates.clearAll();
		Downed.clearAll();
	}

	public static Phase phase() {
		return phase;
	}

	public static Layout layout() {
		return layout;
	}

	public static int state(int room) {
		return states[room];
	}

	public static boolean isOpen(Layout.Door door) {
		return open.contains(door);
	}

	public static int floor() {
		return floor;
	}

	public static List<Mob> mobs() {
		return mobs;
	}

	public static boolean isHere(ServerPlayer player) {
		return player.level().dimension() == LEVEL;
	}

	/** In the middle of a run. */
	public static boolean isFighting(ServerPlayer player) {
		return inParty(player) && isHere(player);
	}

	/** The face of the boss fight, or null when there isn't one. */
	public static Mob boss() {
		return boss == null ? null : boss.main();
	}

	public static BossFight fight() {
		return boss;
	}

	// ---- What events and other parts of a run ask for ----

	static List<ServerPlayer> fighters(ServerLevel level) {
		return here(level.getServer(), true);
	}

	/** The number of the room they're in, or -1. */
	static int roomOf(ServerPlayer player) {
		return layout == null || atBoss ? -1 : Rooms.roomAt(layout, player.position());
	}

	public static Encounter encounterOf(ServerPlayer player) {
		return inParty(player) && isHere(player) ? encounters.get(roomOf(player)) : null;
	}

	static List<Mob> mobsOf(int room) {
		return mobs.stream().filter(mob -> mob.isAlive() && homes.getOrDefault(mob, -1) == room).toList();
	}

	/** One of the dungeon's own enemies, worth something. */
	static boolean counts(Mob mob) {
		return Run.now() != null && homes.containsKey(mob) && !summoned.contains(mob);
	}

	/** Sends one more enemy into a room, already awake. type and elite can be left to chance with null and false. */
	static Foe send(ServerLevel level, Layout.Room room, Archetype type, boolean elite, boolean extra) {
		RandomSource random = level.getRandom();
		List<Part> roster = roster(room.kind).stream().filter(part -> part.firstFloor <= floor && (type == null ? part.type.role != Archetype.Role.HELP : part.type.role == type.role && !(type == Archetype.SUPPORT && part.beast != null))).toList();
		if (roster.isEmpty()) {
			roster = java.util.Arrays.stream(Layout.Kind.values()).filter(Layout.Kind::hasMobs).flatMap(kind -> plain(kind).stream()).filter(part -> part.type == type).toList();
		}
		Part part = roster.get(random.nextInt(roster.size()));
		List<Vec3> avoid = fighters(level).stream().map(Entity::position).toList();
		List<Modifier> modifiers = elite ? Modifier.pick(Modifier.most(floor), random) : List.of();
		Foe foe = foe(level, part, Rooms.spot(level, room, avoid, random), Formulas.mobLevel(floor, random.nextFloat()), room.id, modifiers, party(fighters(level).size()));
		if (extra) {
			summoned.add(foe.mob);
			Run.now().facts.killsMost--;
		}
		foe.wake();
		return foe;
	}

	/** Something that stands still and has health, for enemies to come out of. */
	static Mob portal(ServerLevel level, Layout.Room room, boolean armored) {
		List<Vec3> avoid = new ArrayList<>(mobsOf(room.id).stream().map(Entity::position).toList());
		Mob mob = spawn(level, EntityTypes.MAGMA_CUBE, Rooms.spot(level, room, avoid, level.getRandom()), ItemStack.EMPTY);
		if (mob instanceof net.minecraft.world.entity.monster.cubemob.AbstractCubeMob cube) {
			cube.setSize(1, true); // the smallest never splits when it dies
		}
		mob.setNoAi(true);
		mob.setSilent(true);
		set(mob, Attributes.SCALE, 3);
		Foe.strip(mob);
		homes.put(mob, room.id);
		summoned.add(mob);
		int strength = Formulas.mobLevel(floor, 0);
		set(mob, Attributes.MAX_HEALTH, (armored ? 60 : 85) * Formulas.mobHealth(strength) * party(fighters(level).size()));
		mob.setHealth(mob.getMaxHealth());
		set(mob, Attributes.KNOCKBACK_RESISTANCE, 1);
		Foe.boss(mob, strength, floor, room.id, armored ? List.of(Modifier.ARMORED) : List.of()).name("Portal");
		mob.setCustomNameVisible(true);
		return mob;
	}

	/** Everyone left in a room goes up in smoke. */
	static void dismiss(int room) {
		for (Mob mob : mobsOf(room)) {
			((ServerLevel) mob.level()).sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.6, mob.getZ(), 10, 0.3, 0.5, 0.3, 0.03);
			mob.discard();
		}
	}

	/** What an event gives. score is 0 to 1. */
	static void prize(ServerLevel level, Layout.Room room, double score) {
		Vec3 at = Rooms.center(room).add(0, 1, 0);
		treasure(level, at, (int) (40 + 70 * score), (float) (0.4 + 0.5 * score), score >= 0.95 ? Rarity.RARE : score >= 0.6 ? Rarity.UNCOMMON : Rarity.COMMON);
		here(level.getServer(), true).forEach(player -> Hero.of(player).gainXp((int) ((15 + 8 * floor) * (0.5 + score))));
		if (score >= 0.55) {
			reward(level, Rooms.center(room).add(0, 0, 3), false);
		}
	}

	/** Right clicked a block in the dungeon. */
	public static void clicked(ServerPlayer player, BlockPos pos) {
		if (!isHere(player) || layout == null || !inParty(player) || !isUp(player)) {
			return;
		}
		if (boss != null && boss.click(player, pos) || Altar.click(player, pos)) {
			return;
		}
		Encounter encounter = encounterOf(player);
		if (encounter != null && encounter.event != null && !encounter.event.over && states[encounter.room.id] >= FIGHTING && encounter.event.click(player, pos)) {
			return;
		}
		if (Secrets.click(player, pos)) {
			return;
		}
		if (player.level().getBlockState(pos).is(net.minecraft.world.level.block.Blocks.LECTERN)) {
			Secrets.read(player);
		} else {
			Crates.open(player, pos);
		}
	}

	/** A boss that isn't done yet, see BossFight. */
	static boolean refusesDeath(LivingEntity entity) {
		return boss != null && entity instanceof Mob mob && boss.refuseDeath(mob);
	}

	public static boolean atBoss() {
		return atBoss;
	}

	private static boolean inParty(ServerPlayer player) {
		return party.contains(player.getUUID());
	}

	private static List<ServerPlayer> here(MinecraftServer server, boolean fighting) {
		return server.getPlayerList().getPlayers().stream().filter(p -> isHere(p) && inParty(p) == fighting).toList();
	}

	// ---- Getting around ----

	public static void toTown(ServerPlayer player) {
		ServerLevel level = player.level().getServer().getLevel(LEVEL);
		if (level == null) {
			player.sendSystemMessage(Component.literal("The dungeon world didn't load."));
			return;
		}
		Places.buildTown(level);
		leave(player);
		if (player.gameMode() == GameType.SURVIVAL || player.gameMode() == GameType.SPECTATOR) {
			player.setGameMode(GameType.ADVENTURE);
		}
		send(player, level, Places.TOWN_SPAWN, 180);
		player.setRespawnPosition(new ServerPlayer.RespawnConfig(new LevelData.RespawnData(
				GlobalPos.of(LEVEL, BlockPos.containing(Places.TOWN_SPAWN)), 180, 0), true), false);
	}

	public static void toOverworld(ServerPlayer player) {
		ServerLevel level = player.level().getServer().overworld();
		BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(0, 0, 0));
		leave(player);
		if (player.gameMode() != GameType.CREATIVE) {
			player.setGameMode(GameType.SURVIVAL);
		}
		player.setRespawnPosition(null, false);
		send(player, level, Vec3.atBottomCenterOf(top), 0);
	}

	private static void leave(ServerPlayer player) {
		ready.remove(player.getUUID());
		if (inParty(player) && phase == Phase.CLEARED) {
			bringHome(player); // you can go while the others look around
		}
		down.remove(player.getUUID());
		if (party.remove(player.getUUID())) {
			Evolution.settle(Hero.of(player));
			Hero.of(player).sentBoard = "";
			BossFight.show(List.of(player), null);
			Encounter.show(player, null, "");
			player.setCamera(player);
			Hero.of(player).startFresh(); // this dungeon's upgrades stay in this dungeon
		}
	}

	/** Came back to a saved world: a run you left is over. */
	public static void rejoined(ServerPlayer player) {
		if (isHere(player) && !inParty(player)) {
			toTown(player);
		}
	}

	private static void send(ServerPlayer player, ServerLevel level, Vec3 to, float yaw) {
		player.teleport(new TeleportTransition(level, to, Vec3.ZERO, yaw, 0, TeleportTransition.DO_NOTHING));
	}

	// ---- Ready up ----

	public static void toggleReady(ServerPlayer player) {
		if (!isHere(player)) {
			toTown(player);
			return;
		}
		if (inParty(player)) {
			return;
		}
		if (phase == Phase.FIGHT || phase == Phase.CLEARED) {
			player.sendOverlayMessage(Component.literal("A run is going. You can join the next one."));
			return;
		}
		if (!ready.remove(player.getUUID())) {
			ready.add(player.getUUID());
		}
		player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F,
				ready.contains(player.getUUID()) ? 1.4F : 0.8F);
	}

	public static void fillStatus(ServerPlayer player, Integer[] values) {
		boolean here = isHere(player);
		values[Net.Field.PHASE.ordinal()] = here ? 1 + phase.ordinal() : 0;
		if (!here) {
			return;
		}
		List<ServerPlayer> town = here(player.level().getServer(), false);
		values[Net.Field.READY.ordinal()] = inParty(player) ? 2 : ready.contains(player.getUUID()) ? 1 : 0;
		values[Net.Field.PLAYERS.ordinal()] = town.size();
		values[Net.Field.READY_COUNT.ordinal()] = (int) town.stream().filter(p -> ready.contains(p.getUUID())).count();
		values[Net.Field.SECONDS.ordinal()] = (timer + 19) / 20;
		values[Net.Field.FLOOR.ordinal()] = floor;
		values[Net.Field.UNLOCKED.ordinal()] = unlocked(player.level().getServer());
		if (layout != null) {
			values[Net.Field.CLEARED.ordinal()] = fightsWon();
			values[Net.Field.NEEDED.ordinal()] = layout.needed;
			values[Net.Field.BOSS.ordinal()] = atBoss ? 2 : states[layout.boss.id] == HIDDEN ? 0 : 1;
			values[Net.Field.LEFT.ordinal()] = Run.now() == null || phase != Phase.FIGHT ? 0 : Run.now().secondsLeft();
			values[Net.Field.TIME.ordinal()] = Run.now() == null ? 0 : Run.now().ticks / 20;
			values[Net.Field.MINI.ordinal()] = (int) minis.values().stream().filter(bar -> bar.getPlayers().contains(player)).count();
			List<ServerPlayer> alive = alive(player.level().getServer());
			values[Net.Field.ALIVE.ordinal()] = alive.size();
			values[Net.Field.IN_PORTAL.ordinal()] = (int) alive.stream().filter(Dungeon::inPortal).count();
		}
	}

	/** The highest floor anyone in town has reached. Beating a floor's boss opens the next one. */
	private static int unlocked(MinecraftServer server) {
		return here(server, false).stream().mapToInt(Hero::unlocked).max().orElse(1);
	}

	public static void chooseFloor(ServerPlayer player, int wanted) {
		if (phase != Phase.LOBBY && phase != Phase.COUNTDOWN || !isHere(player) || wanted == floor
				|| wanted < 1 || wanted > Math.min(Layout.FLOORS, unlocked(player.level().getServer()))) {
			return;
		}
		floor = wanted;
		ready.clear(); // everyone agrees to the new floor
		for (ServerPlayer other : here(player.level().getServer(), false)) {
			other.sendOverlayMessage(Component.literal(player.getName().getString() + " picked floor " + wanted));
		}
	}

	private static List<ServerPlayer> alive(MinecraftServer server) {
		return here(server, true).stream().filter(Dungeon::isUp).toList();
	}

	/** In the run and on their feet. */
	static boolean isUp(ServerPlayer player) {
		return !player.isSpectator() && !down.contains(player.getUUID()) && !Downed.is(player);
	}

	private static boolean inPortal(ServerPlayer player) {
		return layout != null && states[layout.boss.id] != HIDDEN && player.position().distanceTo(Rooms.center(layout.boss)) < Rooms.PORTAL_RADIUS;
	}

	private static Vec3 spawn() {
		return atBoss ? arenaSpawn() : Rooms.center(layout.start).add(0, 0, -5);
	}

	private static int fightsWon() {
		return (int) layout.rooms.stream().filter(room -> room.kind.hasMobs() && states[room.id] == DONE).count();
	}

	/** The map for this player, in the order Net.Chart describes. */
	public static List<Integer> chart(ServerPlayer player) {
		if (layout == null || atBoss || !inParty(player) || !isHere(player)) {
			return List.of();
		}
		List<Integer> chart = new ArrayList<>(List.of(layout.width, layout.depth));
		for (int z = 0; z < layout.depth; z++) {
			for (int x = 0; x < layout.width; x++) {
				Layout.Room room = layout.rooms.get(layout.roomAt(x, z));
				boolean found = states[room.id] != HIDDEN;
				chart.add(found ? room.id + 1 : 0);
				chart.add(states[room.id]);
				chart.add(found ? room.kind.ordinal() : 0);
			}
		}
		for (Layout.Door door : layout.doors) {
			if (states[door.from()] == DONE || states[door.to()] == DONE) {
				chart.addAll(List.of(door.cell().x(), door.cell().z(), door.alongX() ? 1 : 0, open.contains(door) ? 0 : 1));
			}
		}
		return chart;
	}

	// ---- The run ----

	public static void tick(MinecraftServer server) {
		ServerLevel level = server.getLevel(LEVEL);
		if (level == null) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (isHere(player) && player.getY() < 40) { // fell off the edge
				if (inParty(player)) {
					Encounter encounter = encounterOf(player); // the floor gave way, or something odd happened
					send(player, level, encounter == null || !encounter.isFighting() ? spawn() : Rooms.spot(level, encounter.room, List.of(), level.getRandom()), player.getYRot());
					Hero.of(player).noFallFor(40);
					Combat.trap(player, 15);
				} else {
					toTown(player);
				}
			}
		}
		switch (phase) {
			case LOBBY, COUNTDOWN -> lobby(server, level);
			case FIGHT -> fight(server, level);
			case CLEARED -> {
				tidy(level);
				exit(level);
				if (timer == Config.get().run.secondsAfterBoss * 20 - 50) { // a moment to enjoy it first
					here(server, true).forEach(player -> Run.show(player, Run.now().finish(true, List.of())));
				}
				if (--timer <= 0 || here(server, true).isEmpty()) {
					finish(server);
				}
			}
		}
		Pings.tick(level);
		Combos.tick();
		if (server.getTickCount() % 10 == 0) {
			Run.board(server.getPlayerList().getPlayers().stream().filter(Dungeon::isHere).toList());
		}
	}

	private static boolean inExit(ServerPlayer player) {
		return Math.hypot(player.getX() - exit().x, player.getZ() - exit().z) < 2.2 && Math.abs(player.getY() - exit().y) < 3;
	}

	/** The way home after the last boss. Whoever stands in it for a moment goes by themselves. */
	private static void exit(ServerLevel level) {
		Vec3 at = exit();
		if (timer % 20 == 0) {
			Net.mark(level, Area.circle(at.x, at.z, 2.2), at.y, 21, 0x7BE07A, false);
		}
		for (int i = 0; i < 3; i++) {
			double turn = timer * 0.2 + i * 2.09;
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x + Math.cos(turn) * 1.8, at.y + 0.3 + timer % 30 * 0.08, at.z + Math.sin(turn) * 1.8, 1, 0, 0, 0, 0);
		}
		for (ServerPlayer player : here(level.getServer(), true)) {
			boolean in = inExit(player);
			int stood = in ? leaving.merge(player.getUUID(), 1, Integer::sum) : 0;
			if (!in) {
				leaving.remove(player.getUUID());
			} else if (stood >= Config.get().run.exitSeconds * 20) {
				leaving.remove(player.getUUID());
				Hero.of(player).sound(SoundEvents.ENDERMAN_TELEPORT, 0.6F, 1.4F);
				toTown(player);
				player.setHealth(player.getMaxHealth());
			}
		}
	}

	private static void lobby(MinecraftServer server, ServerLevel level) {
		List<ServerPlayer> town = here(server, false);
		if (!town.isEmpty() && server.getTickCount() % 60 == 0) {
			Npc.tick(level);
			Dummy.tickTown(level);
		}
		boolean all = !town.isEmpty() && town.stream().allMatch(p -> ready.contains(p.getUUID()));
		if (!all) {
			phase = Phase.LOBBY;
			timer = 0;
			layout = null;
			keep(level, false);
			return;
		}
		if (phase == Phase.LOBBY) {
			phase = Phase.COUNTDOWN;
			timer = COUNTDOWN_TICKS;
			keep(level, true);
			layout = new Layout(floor, level.getRandom().nextLong());
			Crates.clearAll(); // the last run's
			Secrets.clearAll();
			states = new int[layout.rooms.size()];
			built = slices = 0;
		}
		// The dungeon goes up a cell at a time during the countdown.
		int cells = Layout.MAX_WIDTH * Layout.MAX_DEPTH;
		if (built < cells) {
			Rooms.buildCell(level, layout, built % Layout.MAX_WIDTH, built / Layout.MAX_WIDTH);
			built++;
		}
		if (slices < arenaSlices()) { // the last floor gets the round one too: some of its scenes are somewhere else in the catacombs
			if (slices < Rooms.ARENA_SLICES) {
				Rooms.buildArena(level, slices++, floor);
			} else {
				int slice = slices++ - Rooms.ARENA_SLICES;
				if (floor == Ballroom.FLOOR) {
					Ballroom.build(level, slice);
				} else if (floor == Library.FLOOR) {
					Library.build(level, slice);
				} else {
					Hall.build(level, slice);
				}
			}
		}
		if (built <= Rooms.EDGES && built > 0) {
			Rooms.clearEdge(level, built - 1);
		}
		if (timer % 20 == 0) {
			town.forEach(p -> level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.7F, 1));
		}
		timer = Math.max(built < cells || slices < arenaSlices() ? 1 : 0, timer - 1);
		if (timer > 0) {
			return;
		}
		for (net.minecraft.world.phys.AABB place : places()) {
			level.getEntitiesOfClass(Mob.class, place).forEach(Entity::discard);
			level.getEntitiesOfClass(ItemEntity.class, place).forEach(Entity::discard);
			level.getEntitiesOfClass(Actor.class, place).forEach(Entity::discard);
		}
		Secrets.build(level, layout);
		for (Layout.Room room : layout.rooms) {
			if (room.altar) {
				Altar.place(level, BlockPos.containing(Rooms.nook(room, false)));
			}
			if (room.merchant) {
				Npc.PEDDLER.appear(level, Rooms.nook(room, true), 180);
			}
		}
		encounters.clear();
		summoned.clear();
		Run.begin(floor, town);
		Score.Facts facts = Run.now().facts;
		facts.roomsMost = (int) layout.rooms.stream().filter(room -> room != layout.start && room != layout.boss).count();
		facts.treasuresMost = (int) layout.rooms.stream().filter(room -> room.kind == Layout.Kind.TREASURE).count();
		facts.eventsMost = (int) layout.rooms.stream().filter(room -> room.event != null).count();
		facts.secretsMost = layout.secrets.size();
		ready.clear();
		down.clear();
		mobs.clear();
		homes.clear();
		drops.clear();
		rewards.clear();
		open.clear();
		atBoss = false;
		portal = 0;
		int i = 0;
		for (ServerPlayer player : town) {
			party.add(player.getUUID());
			Hero.of(player).startFresh();
			send(player, level, spawn().add((i++ - (town.size() - 1) / 2.0) * 1.5, 0, 0), 0);
			Net.tell(player, "notice", "Floor " + floor + "|Overgrown Catacombs|" + 0x9FB8A8);
		}
		phase = Phase.FIGHT;
		clear(level, layout.start);
	}

	private static void fight(MinecraftServer server, ServerLevel level) {
		tidy(level);
		Run run = Run.now();
		run.ticks++;
		List<ServerPlayer> fighters = here(server, true);
		for (ServerPlayer player : Cutscenes.isPlaying() ? List.<ServerPlayer>of() : Downed.tick(fighters)) { // nobody bleeds out while a scene plays
			out(player);
		}
		int late = run.limit - run.ticks;
		if (late == 60 * 20 || late == 10 * 20) {
			fighters.forEach(p -> Net.tell(p, "notice", "The dungeon is falling apart|" + late / 20 + " seconds left|" + 0xE8402C));
		}
		if (fighters.stream().noneMatch(p -> isUp(p))) {
			lose(server, fighters, "Party down");
			return;
		}
		if (late <= 0) {
			lose(server, fighters, "Out of time");
			return;
		}
		mobs.removeIf(mob -> {
			if (mob.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK) {
				DungeonMod.LOGGER.warn("PROBLEM {} was put away", mob);
			}
			return !mob.isAlive() || mob.isRemoved();
		});
		for (Mob mob : mobs) {
			if (mob.getY() < 40) {
				mob.discard();
				continue;
			}
		}
		minis.entrySet().removeIf(entry -> {
			Mob mini = entry.getKey();
			if (!mini.isAlive() || mini.isRemoved()) {
				entry.getValue().removeAllPlayers();
				return true;
			}
			entry.getValue().setProgress(Math.max(0, mini.getHealth() / mini.getMaxHealth()));
			for (ServerPlayer player : fighters) {
				if (player.distanceTo(mini) < 24 && Foe.of(mini) != null && Foe.of(mini).isAwake()) {
					entry.getValue().addPlayer(player);
				} else {
					entry.getValue().removePlayer(player);
				}
			}
			return false;
		});
		if (atBoss) {
			if (!Cutscenes.isPlaying()) {
				if (boss == null) {
					win(level, fighters);
				} else {
					boss.step();
					if (boss != null && boss.isGone()) { // something other than a player took it away, so it comes back
						DungeonMod.LOGGER.warn("PROBLEM {} vanished: {}", boss.boss().name(), boss.main().getRemovalReason());
						startBoss(level);
						return;
					}
					if (server.getTickCount() % 3 == 0) {
						BossFight.show(fighters, boss);
					}
				}
			}
			return;
		}
		Altar.tick(level);
		encounters.values().forEach(Encounter::tick);
		if (server.getTickCount() % 5 == 0) {
			for (ServerPlayer player : fighters) {
				Encounter.show(player, encounterOf(player), ahead(player));
			}
			Secrets.hint(level, layout, fighters);
		}
		for (ServerPlayer player : fighters) {
			int id = Rooms.roomAt(layout, player.position());
			if (id >= 0 && states[id] <= SEEN && !player.isSpectator() && Rooms.isInside(player.position())) {
				enter(level, layout.rooms.get(id), fighters);
			}
		}
		for (Layout.Room room : layout.rooms) {
			if (room.kind.hasMobs() && (states[room.id] == FIGHTING || states[room.id] == SEEN)
					&& mobs.stream().noneMatch(mob -> mob.isAlive() && homes.getOrDefault(mob, -1) == room.id)
					&& (!encounters.containsKey(room.id) || states[room.id] == FIGHTING && encounters.get(room.id).isSpent())) {
				fighters.forEach(p -> {
					p.sendOverlayMessage(Component.literal("Room cleared"));
					Evolution.settle(Hero.of(p));
					Hero.of(p).gainXp(10 + 5 * floor * room.cells.size());
					if (isUp(p) && Gear.has(p, Trait.SECOND_BREATH)) {
						Hero.of(p).receive(p.getMaxHealth() * 0.1F, Hero.of(p));
						Hero.of(p).gainMana(Hero.of(p).stats().get(Stat.MANA) * 0.1F);
					}
				});
				clear(level, room);
				if (room.event == null && (room.kind == Layout.Kind.LAIR || fightsWon() % REWARD_EVERY == 0)) {
					reward(level, Rooms.center(room).add(3, 0, 3), false);
				}
			}
		}
		portal(level);
	}

	/** What's behind a door this player is standing at, so nobody walks into it without knowing. */
	private static String ahead(ServerPlayer player) {
		int here = roomOf(player);
		for (Layout.Door door : layout.doors) {
			if (!door.touches(here) || !open.contains(door) || Rooms.doorway(door).distanceTo(player.position()) > 5) {
				continue;
			}
			Layout.Room next = layout.rooms.get(door.other(here));
			if (states[next.id] != SEEN) {
				continue;
			}
			List<String> news = new ArrayList<>(next.modifiers.stream().map(modifier -> modifier.label).toList());
			if (next.event != null) {
				news.add(RoomEvent.byId(next.event).name());
			}
			if (next.kind == Layout.Kind.LAIR) {
				news.add("Miniboss");
			}
			if (!news.isEmpty()) {
				return String.join(", ", news);
			}
		}
		return "";
	}

	/** The run is over and nobody won. Everyone's back in town with the results on screen. */
	private static void lose(MinecraftServer server, List<ServerPlayer> fighters, String why) {
		Run.Results results = Run.now().finish(false, fighters);
		fighters.forEach(player -> title(player, why));
		fighters.forEach(Downed::stand);
		finish(server);
		fighters.forEach(player -> Run.show(player, results));
	}

	/** Once everyone still standing is in the portal, the boss fight starts somewhere else. */
	private static void portal(ServerLevel level) {
		if (states[layout.boss.id] == HIDDEN) {
			return;
		}
		Vec3 at = Rooms.center(layout.boss);
		if (level.getServer().getTickCount() % 20 == 0) {
			Net.mark(level, Area.circle(at.x, at.z, Rooms.PORTAL_RADIUS), at.y, 21, 0x9B5CFF, false);
		}
		level.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 1, at.z, 6, 1.4, 0.8, 1.4, 0.4);
		List<ServerPlayer> alive = alive(level.getServer());
		if (alive.isEmpty() || !alive.stream().allMatch(Dungeon::inPortal)) {
			portal = 0;
			return;
		}
		if (portal == 0) {
			level.playSound(null, BlockPos.containing(at), SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.7F, 1.4F);
		}
		if (++portal >= PORTAL_TICKS) {
			startBoss(level);
		}
	}

	/** For testing: puts an event, a modifier, an altar, a peddler or a trap where this player is. Returns false if there's no such thing. */
	public static boolean force(ServerPlayer player, String what) {
		int id = roomOf(player);
		if (phase != Phase.FIGHT || id < 0) {
			return false;
		}
		ServerLevel level = player.level();
		Layout.Room room = layout.rooms.get(id);
		BlockPos front = BlockPos.containing(player.position().add(Hero.of(player).ahead().scale(3)));
		switch (what) {
			case "altar" -> Altar.place(level, front);
			case "peddler" -> Npc.PEDDLER.appear(level, Vec3.atBottomCenterOf(front), player.getYRot() + 180);
			case "trap" -> level.setBlock(front.below(), ModItems.SPIKE_TRAP.defaultBlockState(), 2);
			case "secret" -> {
				Secret next = layout.secrets.stream().filter(secret -> !Secrets.isFound(secret)).findFirst().orElse(null);
				if (next == null) {
					return false;
				}
				Secrets.open(level, next);
				Vec3 at = Secrets.center(next);
				player.teleportTo(at.x, at.y, at.z);
			}
			default -> {
				RoomEvent.Kind kind = RoomEvent.byId(what);
				RoomModifier modifier = java.util.Arrays.stream(RoomModifier.values()).filter(one -> one.name().equalsIgnoreCase(what)).findFirst().orElse(null);
				if (kind == null && modifier == null) {
					return false;
				}
				room.event = kind == null ? null : what;
				room.modifiers = modifier == null ? List.of() : List.of(modifier);
				states[id] = kind != null && kind.optional() ? DONE : FIGHTING;
				Encounter encounter = new Encounter(level, room, room.modifiers);
				encounters.put(id, encounter);
				if (modifier != null) {
					for (int i = 0; i < 5; i++) {
						send(level, room, null, false, false);
					}
				}
				encounter.enter();
			}
		}
		return true;
	}

	// ---- Where the boss is. Floors 8, 9 and 10 have a room of their own, see Ballroom, Library and Hall ----

	private static int arenaSlices() {
		return Rooms.ARENA_SLICES + (floor == Layout.FLOORS ? Hall.SLICES : floor == Ballroom.FLOOR ? Ballroom.SLICES : floor == Library.FLOOR ? Library.SLICES : 0);
	}

	/** The middle of where the boss of this floor is fought. */
	public static Vec3 middle() {
		return floor == Layout.FLOORS ? Hall.MIDDLE : floor == Ballroom.FLOOR ? Ballroom.MIDDLE : floor == Library.FLOOR ? Library.now().middle : Rooms.ARENA;
	}

	static Vec3 arenaSpawn() {
		return floor == Layout.FLOORS ? Hall.SPAWN : floor == Ballroom.FLOOR ? Ballroom.SPAWN : floor == Library.FLOOR ? Library.spawn() : Rooms.ARENA_SPAWN;
	}

	/** Where the way out opens. */
	public static Vec3 exit() {
		return floor == Layout.FLOORS ? Hall.EXIT : floor == Ballroom.FLOOR ? Ballroom.EXIT : floor == Library.FLOOR ? Library.ROOM.at(0, 0, 29) : Rooms.EXIT;
	}

	/** Puts someone somewhere, looking toward the throne. */
	static void place(ServerPlayer player, ServerLevel level, Vec3 at) {
		send(player, level, at, arenaYaw());
		Hero.of(player).noFallFor(40);
	}

	/** Which way you look when you come in. */
	private static float arenaYaw() {
		return floor == Library.FLOOR ? 180 : 0;
	}

	/** Nobody survived this. */
	static void wipe(ServerLevel level, String why) {
		lose(level.getServer(), here(level.getServer(), true), why);
	}

	/** For testing: straight to the arena. */
	public static boolean skipToBoss(MinecraftServer server) {
		if (phase != Phase.FIGHT || atBoss) {
			return false;
		}
		startBoss(server.getLevel(LEVEL));
		return true;
	}

	private static void startBoss(ServerLevel level) {
		List<ServerPlayer> fighters = here(level.getServer(), true);
		mobs.forEach(Entity::discard);
		mobs.clear();
		homes.clear();
		atBoss = true;
		states[layout.boss.id] = FIGHTING;
		fighters.stream().filter(Downed::is).forEach(p -> { // the portal is a second chance
			Downed.stand(p);
			p.setHealth(p.getMaxHealth() * 0.4F);
		});
		int i = 0;
		for (ServerPlayer player : fighters) {
			send(player, level, arenaSpawn().add((i++ - (fighters.size() - 1) / 2.0) * 2, 0, 0), arenaYaw());
			Hero.of(player).noFallFor(40);
		}
		encounters.values().forEach(Encounter::mend);
		encounters.clear();
		fighters.forEach(player -> Encounter.show(player, null, ""));
		Bosses.Boss which = Bosses.forFloor(floor);
		Library.go(Library.ROOM);
		boss = which.fight().get();
		boss.begin(which, level, floor, fighters.size());
		boss.bodies().forEach(body -> homes.put(body, layout.boss.id));
		Runnable begins = () -> {
			if (boss != null) {
				boss.wake();
				if (boss.intro() == null) {
					level.playSound(null, boss.main().blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2, 0.6F);
				}
			}
		};
		if (boss.intro() != null) {
			if (boss.mustWatch()) {
				Cutscenes.playAll("intro_" + which.id(), fighters, middle(), 0, begins);
			} else {
				Cutscenes.play("intro_" + which.id(), fighters, middle(), 0, begins);
			}
			Cutscenes.during(boss.intro());
		} else {
			Cutscenes.play("intro_" + which.id(), fighters, middle(), 0, begins);
		}
	}

	private static void enter(ServerLevel level, Layout.Room room, List<ServerPlayer> fighters) {
		states[room.id] = FIGHTING;
		Run.now().facts.rooms++;
		Encounter encounter = encounters.computeIfAbsent(room.id, id -> new Encounter(level, room, room.modifiers));
		switch (room.kind) {
			case TREASURE -> {
				Run.now().facts.treasures++;
				for (ServerPlayer player : fighters) { // everyone's pile is their own
					riches(level, Rooms.center(room).add(0, 3, 0), player, 30 + floor * 20 + level.getRandom().nextInt(30));
					player.sendOverlayMessage(Component.literal("Treasure room"));
				}
				clear(level, room);
			}
			case SHRINE -> {
				if (encounter.event == null) {
					fighters.forEach(p -> p.sendOverlayMessage(Component.literal("A shrine for your class")));
					reward(level, Rooms.center(room), true);
				}
				clear(level, room);
			}
			default -> {
			}
		}
		encounter.enter();
	}

	/** One way a room can put an enemy together. Listing one twice makes it more common. */
	private record Part(EntityType<? extends Mob> body, Archetype type, net.minecraft.world.item.Item weapon, boolean small, int firstFloor, Beasts.Kind beast) {
		Part(EntityType<? extends Mob> body, Archetype type, net.minecraft.world.item.Item weapon) {
			this(body, type, weapon, false, 1, null);
		}

		Part(EntityType<? extends Mob> body, Archetype type, net.minecraft.world.item.Item weapon, boolean small, int firstFloor) {
			this(body, type, weapon, small, firstFloor, null);
		}

		Part(Beasts.Kind beast) {
			this(beast, 1);
		}

		Part(Beasts.Kind beast, int firstFloor) {
			this(Beast.TYPE, beast.type, null, false, firstFloor, beast);
		}
	}

	/** Who lives where. Every room has someone up front, and most have someone behind them. */
	private static List<Part> roster(Layout.Kind kind) {
		return switch (kind) {
			case BONES -> List.of(new Part(Beasts.MOSSBOUND), new Part(Beasts.OSSUARY_GUARD), new Part(Beasts.GRAVE_ARCHER), new Part(Beasts.GRAVE_ARCHER), new Part(Beasts.BRIARBOUND), new Part(Beasts.MOSSBOUND),
					new Part(Beasts.MOURNER, 2), new Part(Beasts.VIGIL, 3));
			case NEST -> List.of(new Part(Beasts.THORNCRAWLER), new Part(Beasts.BRIARHOUND), new Part(Beasts.SPORELING), new Part(Beasts.SPORELING), new Part(Beasts.CRYPTWEAVER), new Part(Beasts.ROTGRUB), new Part(Beasts.BRIARHOUND));
			case BARRACKS -> List.of(new Part(Beasts.OSSUARY_GUARD), new Part(Beasts.RELICBEARER), new Part(Beasts.GRAVEHOOK), new Part(Beasts.GRAVE_ARCHER), new Part(Beasts.BRIARBOUND), new Part(Beasts.MOURNER), new Part(Beasts.PALLWALKER, 3),
					new Part(Beasts.VIGIL, 4));
			case EMBER -> plain(kind); // the one place roots don't go
			default -> List.of(new Part(Beasts.MOSSBOUND), new Part(Beasts.SPORELING), new Part(Beasts.SPORELING), new Part(Beasts.GRAVEBLOOM), new Part(Beasts.ROTGRUB), new Part(Beasts.BRIARHOUND), new Part(Beasts.GRAVEHOOK, 2),
					new Part(Beasts.GNARLEROT, 2), new Part(Beasts.MOURNER, 2));
		};
	}

	/** The game's own mobs with our ways of fighting. Ember rooms still use them, and anything that asks for an archetype. */
	private static List<Part> plain(Layout.Kind kind) {
		return switch (kind) {
			case BONES -> List.of(new Part(EntityTypes.HUSK, Archetype.BRUISER, null), new Part(EntityTypes.SKELETON, Archetype.RANGER, Items.BOW),
					new Part(EntityTypes.STRAY, Archetype.RANGER, Items.BOW), new Part(EntityTypes.SKELETON, Archetype.ASSASSIN, Items.IRON_SWORD),
					new Part(EntityTypes.WITCH, Archetype.SUPPORT, null, false, 2));
			case NEST -> List.of(new Part(EntityTypes.SPIDER, Archetype.SWARM, null), new Part(EntityTypes.SPIDER, Archetype.SWARM, null), new Part(EntityTypes.SILVERFISH, Archetype.SWARM, null),
					new Part(EntityTypes.CAVE_SPIDER, Archetype.ASSASSIN, null), new Part(EntityTypes.WITCH, Archetype.CASTER, null, false, 2));
			case BARRACKS -> List.of(new Part(EntityTypes.VINDICATOR, Archetype.BRUISER, Items.IRON_AXE), new Part(EntityTypes.PILLAGER, Archetype.RANGER, Items.CROSSBOW),
					new Part(EntityTypes.VINDICATOR, Archetype.ASSASSIN, Items.GOLDEN_SWORD), new Part(EntityTypes.WITCH, Archetype.SUPPORT, null), new Part(EntityTypes.EVOKER, Archetype.CASTER, null, false, 3));
			case EMBER -> List.of(new Part(EntityTypes.WITHER_SKELETON, Archetype.BRUISER, Items.STONE_SWORD), new Part(EntityTypes.BLAZE, Archetype.CASTER, null),
					new Part(EntityTypes.WITHER_SKELETON, Archetype.ASSASSIN, Items.GOLDEN_SWORD), new Part(EntityTypes.SKELETON, Archetype.RANGER, Items.BOW), new Part(EntityTypes.WITCH, Archetype.SUPPORT, null));
			default -> List.of(new Part(EntityTypes.ZOMBIE, Archetype.BRUISER, null), new Part(EntityTypes.ZOMBIE, Archetype.SWARM, null, true, 1), new Part(EntityTypes.ZOMBIE, Archetype.SWARM, null, true, 1),
					new Part(EntityTypes.SKELETON, Archetype.RANGER, Items.BOW), new Part(EntityTypes.EVOKER, Archetype.CASTER, null, false, 2), new Part(EntityTypes.WITCH, Archetype.SUPPORT, null, false, 2));
		};
	}

	/** Fills a room as soon as the way to it opens: enemies, and sometimes something to break or open. */
	private static void populate(ServerLevel level, Layout.Room room, List<ServerPlayer> fighters) {
		RandomSource random = level.getRandom();
		List<Vec3> avoid = new ArrayList<>(layout.doors.stream().filter(door -> door.touches(room.id)).map(Rooms::doorway).toList());
		Encounter encounter = new Encounter(level, room, room.modifiers);
		encounters.put(room.id, encounter);
		furnish(level, room, avoid, random);
		if (room.event != null) {
			return; // it brings its own
		}
		if (room.kind == Layout.Kind.LAIR) {
			miniboss(level, room, Rooms.center(room), fighters.size());
			return;
		}
		List<Part> roster = roster(room.kind).stream().filter(part -> part.firstFloor <= floor).toList();
		int count = room.cells.size() * 3 + 1 + floor / 2 + (fighters.size() - 1) * 2, healers = 0, casters = 0;
		for (int i = 0; i < count; i++) {
			Part part = i == 0 ? roster.getFirst() : roster.get(random.nextInt(roster.size()));
			// A few of these go a long way.
			if (part.type.role == Archetype.Role.HELP && healers++ >= 1 + floor / 5 || (part.type == Archetype.CASTER || part.beast == Beasts.GRAVEBLOOM) && casters++ >= 2) {
				part = roster.getFirst();
			}
			boolean sure = i == 1 && encounter.is(RoomModifier.EMPOWERED);
			List<Modifier> modifiers = sure || random.nextFloat() < Modifier.eliteChance(floor) + (Run.made("cursed_fortune") ? Config.get().altars.elites : 0) ? Modifier.pick(1 + random.nextInt(Modifier.most(floor)), random) : List.of();
			foe(level, part, Rooms.spot(level, room, avoid, random), Formulas.mobLevel(floor, random.nextFloat()), room.id, modifiers, party(fighters.size()));
		}
		if (random.nextFloat() < STRAY_MINIBOSS && floor > 1) {
			miniboss(level, room, Rooms.spot(level, room, avoid, random), fighters.size());
		}
	}

	/** Chests and crates, on free spots by the pillars and walls. */
	private static void furnish(ServerLevel level, Layout.Room room, List<Vec3> avoid, RandomSource random) {
		avoid = new ArrayList<>(avoid);
		avoid.addAll(Secrets.keepClear(layout, room));
		avoid.add(Rooms.nook(room, false));
		avoid.add(Rooms.nook(room, true));
		if (room.kind == Layout.Kind.TREASURE || room.kind == Layout.Kind.LAIR || room.modifiers.contains(RoomModifier.TREASURE_CURSE) || random.nextFloat() < CHEST_CHANCE) {
			Crates.placeChest(level, BlockPos.containing(Rooms.spot(level, room, avoid, random)));
		}
		if (random.nextFloat() < CRATE_CHANCE) {
			BlockPos first = BlockPos.containing(Rooms.spot(level, room, avoid, random));
			int many = 1 + random.nextInt(3);
			for (int i = 0; i < many; i++) { // in a little pile
				BlockPos at = first.offset(i % 2, 0, i / 2);
				if (level.getBlockState(at).isAir() && !level.getBlockState(at.below()).isAir()) {
					Crates.placeCrate(level, at);
				}
			}
		}
	}

	private static Foe foe(ServerLevel level, Part part, Vec3 at, int strength, int home, List<Modifier> modifiers, float health) {
		return foe(level, part, null, at, strength, home, modifiers, health);
	}

	/** One of these monsters, for testing. look can be null for a random one. */
	public static Foe spawnBeast(ServerLevel level, Beasts.Kind kind, String look, Vec3 at, int strength, int home, List<Modifier> modifiers) {
		return foe(level, new Part(kind), look, at, strength, home, modifiers, 1);
	}

	/** Called or brought back by another one. It's worth nothing, so nobody can farm them. */
	static Foe raise(ServerLevel level, Beasts.Kind kind, String look, Vec3 at, int strength, int home, float health) {
		Foe foe = foe(level, new Part(kind), look, at, strength, home, List.of(), health);
		summoned.add(foe.mob);
		if (Run.now() != null) {
			Run.now().facts.killsMost--;
		}
		foe.wake();
		return foe;
	}

	private static Foe foe(ServerLevel level, Part part, String look, Vec3 at, int strength, int home, List<Modifier> modifiers, float health) {
		Mob mob = spawn(level, part.body, at, part.weapon == null ? ItemStack.EMPTY : new ItemStack(part.weapon));
		if (mob instanceof Beast beast) {
			beast.become(look != null ? look : part.beast.looks.get(level.getRandom().nextInt(part.beast.looks.size())));
		}
		mob.setBaby(part.small);
		homes.put(mob, home);
		if (Run.now() != null) {
			strength += Run.made("the_collector") ? Config.get().altars.foeLevels : 0;
			health *= Run.made("guardians_burden") ? Config.get().altars.foeHealth : 1;
			Run.now().facts.killsMost++;
			Run.now().facts.elitesMost += modifiers.isEmpty() ? 0 : 1;
		}
		Foe foe = Foe.give(mob, part.type, strength, floor, home, modifiers, health);
		Encounter encounter = encounters.get(home);
		if (encounter != null) {
			Config.RoomModifiers config = Config.get().roomModifiers;
			boolean moon = encounter.is(RoomModifier.BLOOD_MOON), greed = encounter.is(RoomModifier.TREASURE_CURSE), hunt = encounter.is(RoomModifier.PREDATORS);
			if (moon || greed || hunt) {
				foe.change(moon ? config.bloodMoonHealth : 1, moon ? config.bloodMoonDamage : greed ? config.treasureDamage : 1, hunt ? config.predatorSpeed : 1);
			}
			foe.roomFrenzy = encounter.is(RoomModifier.FRENZY);
			foe.hunts = hunt;
		}
		return foe;
	}

	/** Any archetype in a fitting body, for testing and for bosses that call for help. */
	public static Foe spawnFoe(ServerLevel level, Archetype type, Vec3 at, int strength, int home, List<Modifier> modifiers) {
		Part part = java.util.Arrays.stream(Layout.Kind.values()).filter(Layout.Kind::hasMobs).flatMap(kind -> plain(kind).stream()).filter(option -> option.type == type).findFirst().get();
		return foe(level, part, at, strength, home, modifiers, 1);
	}

	private static final List<Beasts.Kind> MINIBOSSES = List.of(Beasts.MARROWBLOOM, Beasts.DREADRINGER, Beasts.CHOIR, Beasts.HEADSMAN, Beasts.PROCESSION, Beasts.PALLBEARER, Beasts.GATEKEEPER);

	/** Weaker than a boss, and a fight of its own. */
	public static Mob miniboss(ServerLevel level, Layout.Room room, Vec3 at, int players) {
		return miniboss(level, room, at, players, MINIBOSSES.get(level.getRandom().nextInt(MINIBOSSES.size())));
	}

	public static Mob miniboss(ServerLevel level, Layout.Room room, Vec3 at, int players, Beasts.Kind kind) {
		RandomSource random = level.getRandom();
		int strength = Formulas.mobLevel(floor, 1) + 2;
		Beast mob = ((Beast) spawn(level, Beast.TYPE, at, ItemStack.EMPTY)).become(kind.looks.get(random.nextInt(kind.looks.size())));
		homes.put(mob, room.id);
		if (Run.now() != null) {
			Run.now().facts.killsMost++;
			Run.now().facts.minisMost++;
		}
		Brain.give(mob).steady();
		List<Modifier> modifiers = Modifier.pick(Math.min(2, Modifier.most(floor)), random);
		Foe foe = Foe.give(mob, kind.type, strength, floor, room.id, modifiers, 6.6F * party(players));
		foe.name(kind.label);
		mob.setCustomNameVisible(true);
		ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), mob.getCustomName(), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS);
		minis.put(mob, bar);
		return mob;
	}

	public static boolean isMini(Mob mob) {
		return minis.containsKey(mob);
	}

	/** More mobs in the middle of a boss fight. */
	static void reinforce(ServerLevel level, Vec3 at) {
		if (layout != null) {
			Foe foe = spawnFoe(level, Archetype.SWARM, at, Formulas.mobLevel(floor, level.getRandom().nextFloat()), layout.boss.id, List.of());
			foe.wake();
			summoned.add(foe.mob);
			if (Run.now() != null) {
				Run.now().facts.killsMost--;
			}
		}
	}

	static float party(int players) {
		return 1 + (players - 1) * HEALTH_PER_PLAYER;
	}

	// ---- What enemies ask about where they are ----

	/** Someone has walked into this room, or it isn't a room at all. */
	static boolean isEntered(int room) {
		return layout == null || room < 0 || room >= states.length || states[room] != SEEN;
	}

	static boolean sameRoom(Vec3 from, Vec3 to) {
		return layout == null || atBoss || Rooms.roomAt(layout, from) == Rooms.roomAt(layout, to);
	}

	/** Whether this is less than so many blocks from an opening between two rooms. */
	static boolean nearDoorway(Vec3 at, double blocks) {
		return layout != null && !atBoss && layout.doors.stream().anyMatch(door -> {
			Vec3 to = at.subtract(Rooms.doorway(door));
			double through = Math.abs(door.alongX() ? to.x : to.z), across = Math.abs(door.alongX() ? to.z : to.x);
			return through < blocks + 1 && across < blocks + 2;
		});
	}

	/** In the same room as this enemy's home, or right outside. */
	static boolean canReach(int home, ServerPlayer player) {
		if (layout == null || atBoss || home < 0) {
			return true;
		}
		int at = Rooms.roomAt(layout, player.position());
		return at == home || layout.doors.stream().anyMatch(door -> open.contains(door) && door.touches(home) && door.touches(at));
	}

	/** Somewhere open to put an enemy that can't get out of where it is. */
	static Vec3 openSpot(int home, ServerPlayer near) {
		if (near == null) {
			return null;
		}
		if (layout == null || atBoss || home < 0 || home >= layout.rooms.size()) {
			return near.position().add(near.getLookAngle().multiply(4, 0, 4));
		}
		return Rooms.spot(near.level(), layout.rooms.get(home), List.of(near.position()), near.getRandom());
	}

	/** Marks a room done, opens its doors, and puts what's behind them on the map. */
	private static void clear(ServerLevel level, Layout.Room room) {
		states[room.id] = DONE;
		for (Layout.Door door : layout.doors) {
			if (door.touches(room.id)) {
				int next = door.other(room.id);
				Layout.Room after = layout.rooms.get(next);
				if (states[next] == HIDDEN && !door.boss()) {
					states[next] = SEEN;
					if (after.kind.hasMobs()) {
						populate(level, after, here(level.getServer(), true));
					} else {
						if (after.kind == Layout.Kind.TREASURE) {
							furnish(level, after, List.of(), level.getRandom());
						}
						encounters.put(next, new Encounter(level, after, after.modifiers));
					}
				}
			}
		}
		boolean bossReady = fightsWon() >= layout.needed;
		for (Layout.Door door : layout.doors) {
			boolean reached = states[door.from()] == DONE || states[door.to()] == DONE;
			if (!reached || door.boss() && !bossReady || !open.add(door)) {
				continue;
			}
			Rooms.open(level, door);
			Vec3 at = Rooms.doorway(door);
			level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 2, at.z, 30, 1, 1.5, 1, 0.03);
			level.playSound(null, BlockPos.containing(at), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 2, 0.6F);
			if (door.boss()) {
				states[layout.boss.id] = Math.max(SEEN, states[layout.boss.id]);
				here(level.getServer(), true).forEach(p -> title(p, "Boss door open"));
			}
		}
	}

	private static void win(ServerLevel level, List<ServerPlayer> fighters) {
		states[layout.boss.id] = DONE;
		phase = Phase.CLEARED;
		timer = Config.get().run.secondsAfterBoss * 20;
		mobs.forEach(Entity::discard);
		mobs.clear();
		revive(level, fighters, boss == null && floor == Layout.FLOORS ? middle().add(0, 0, -6) : middle());
		BossFight.show(fighters, null);
		Rooms.buildExit(level, exit());
		level.playSound(null, BlockPos.containing(exit()), SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.8F, 1.6F);
		Run.now().finish(true, fighters);
		leaving.clear();
		// Whoever happens to stand where it opens has to step out first, or they'd miss the loot and the results.
		fighters.stream().filter(Dungeon::inExit).forEach(player -> leaving.put(player.getUUID(), Integer.MIN_VALUE / 2));
		for (ServerPlayer player : fighters) {
			boolean fresh = Hero.unlock(player, Math.min(Layout.FLOORS, floor + 1));
			title(player, fresh ? "Floor " + (floor + 1) + " unlocked" : "Dungeon cleared");
		}
	}

	static Mob spawn(ServerLevel level, EntityType<? extends Mob> type, Vec3 at, ItemStack weapon) {
		Mob mob = type.create(level, EntitySpawnReason.TRIGGERED);
		mob.snapTo(at.x, at.y, at.z, 0, 0);
		if (!weapon.isEmpty()) {
			mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
			mob.setDropChance(EquipmentSlot.MAINHAND, 0);
		}
		mob.setPersistenceRequired();
		mob.skipDropExperience();
		level.addFreshEntity(mob);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.5, at.z, 20, 0.3, 0.6, 0.3, 0.03);
		mobs.add(mob);
		return mob;
	}

	static void set(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
		if (mob.getAttribute(attribute) != null) {
			mob.getAttribute(attribute).setBaseValue(value);
		}
	}

	/** Loot is rolled for each player, and only they can pick theirs up. */
	public static void mobDied(LivingEntity entity) {
		if (!(entity instanceof Mob mob) || !homes.containsKey(mob) || !(mob.level() instanceof ServerLevel level) || layout == null || Run.now() == null) {
			return;
		}
		RandomSource random = level.getRandom();
		boolean isBoss = boss != null && boss.isLast(mob), mini = minis.containsKey(mob);
		if (summoned.contains(mob) || boss != null && !isBoss && boss.bodies().contains(mob)) {
			return;
		}
		Foe foe = Foe.of(mob);
		boolean elite = foe != null && !foe.modifiers.isEmpty();
		// Tougher mobs carry more. A plain one on floor 1 has 28 health.
		Encounter encounter = encounters.get(homes.get(mob));
		boolean moon = encounter != null && encounter.is(RoomModifier.BLOOD_MOON), greed = encounter != null && encounter.is(RoomModifier.TREASURE_CURSE);
		float better = moon ? Config.get().roomModifiers.bloodMoonLuck : greed ? Config.get().roomModifiers.treasureLuck : 1;
		Run.now().facts.kills++;
		Run.now().facts.elites += elite ? 1 : 0;
		Run.now().facts.minis += mini ? 1 : 0;
		int worth = Math.round(mob.getMaxHealth() / 28 * (2 + floor) * (greed ? Config.get().roomModifiers.treasureCoins : 1));
		List<ServerPlayer> fighters = here(level.getServer(), true);
		for (ServerPlayer player : fighters) {
			Hero hero = Hero.of(player);
			hero.gainXp(isBoss ? 40 * floor : mini ? 15 * floor : elite ? 6 + 2 * floor : 2 + floor);
			riches(level, mob.position().add(0, 0.8, 0), player, isBoss ? 200 * floor + random.nextInt(150) : Math.max(1, worth + random.nextInt(worth + 1)));
			float lucky = Formulas.luck(hero.stats()) * better * (isBoss && Run.made("blood_offering") ? Config.get().altars.bossLuck : 1);
			String source = isBoss ? boss.boss().id() : mini ? minis.get(mob).getName().getString().replaceAll("^Lv \\d+ ", "") : elite ? "elite" : "";
			for (ItemStack unique : Drops.roll(Drops.pool(source).isEmpty() ? miniName(source) : source, floor, lucky, hero.heroClass(), random)) {
				item(level, mob.position().add(0, 0.8, 0), player, unique);
				Net.tell(player, "notice", unique.getHoverName().getString() + "|A unique drop!|" + Gear.rarity(unique).color);
			}
			if (isBoss) {
				Run.now().tally(player).bosses++;
				Collections.beaten(hero, boss.boss().id());
				Evolution.add(hero, "bosses");
			}
			if (isBoss) { // always a weapon, and something else
				item(level, mob.position().add(0, 0.8, 0), player, Loot.weapon(random, floor, lucky, hero.heroClass(), Rarity.UNCOMMON));
				item(level, mob.position().add(0, 0.8, 0), player, Loot.roll(random, floor, lucky, hero.heroClass(), Rarity.UNCOMMON));
			} else if (mini || random.nextFloat() < (elite ? ELITE_LOOT : MOB_LOOT) * lucky) {
				item(level, mob.position().add(0, 0.8, 0), player, Loot.roll(random, floor, lucky, hero.heroClass(), mini ? Rarity.UNCOMMON : Rarity.COMMON));
			}
		}
		float luck = (float) fighters.stream().mapToDouble(p -> Formulas.luck(Hero.of(p).stats())).max().orElse(1);
		if (!isBoss && random.nextFloat() < SHARD_CHANCE * luck) {
			shard(level, mob.position().add(0, 0.8, 0));
		}
		if (isBoss) {
			boss = null;
			mobs.stream().filter(other -> other != mob).forEach(Entity::discard);
			mobs.clear();
		}
	}

	/** A miniboss's name without its level and modifiers. */
	private static String miniName(String full) {
		return full.endsWith("Fallen Knight") ? "Fallen Knight" : full.endsWith("Gate Breaker") ? "Gate Breaker" : "";
	}

	/** For testing. */
	public static void drop(ServerLevel level, Vec3 at, ServerPlayer owner, ItemStack stack) {
		item(level, at, owner, stack);
	}

	static void item(ServerLevel level, Vec3 at, ServerPlayer owner, ItemStack stack) {
		ItemEntity thing = toss(level, at, stack, owner.getUUID());
		if (Gear.rarity(stack).ordinal() >= Rarity.RARE.ordinal()) {
			thing.setGlowingTag(true);
		}
		drops.add(new Drop(thing, owner.getUUID(), 0, null));
	}

	/** What pops out of a chest or crate: everyone gets their own coins, and their own chance at an item. */
	static void treasure(ServerLevel level, Vec3 at, int coins, float itemChance, Rarity least) {
		RandomSource random = level.getRandom();
		for (ServerPlayer player : here(level.getServer(), true)) {
			Hero hero = Hero.of(player);
			float luck = Formulas.luck(hero.stats());
			riches(level, at, player, Math.round(coins * (0.7F + random.nextFloat() * 0.6F) * (1 + (floor - 1) * 0.3F)));
			if (random.nextFloat() < itemChance * luck) {
				item(level, at, player, Loot.roll(random, floor, luck, hero.heroClass(), least));
			}
		}
	}

	private static void riches(ServerLevel level, Vec3 at, ServerPlayer owner, int amount) {
		for (Riches.Piece piece : Riches.split(amount, level.getRandom())) {
			drops.add(new Drop(toss(level, at, new ItemStack(piece.item()), owner.getUUID()), owner.getUUID(), piece.worth(), null));
		}
	}

	/** A small upgrade for everyone, for whoever walks over it. */
	public static void shard(ServerLevel level, Vec3 at) {
		int which = level.getRandom().nextInt(Boon.SHARDS.size());
		ItemStack look = new ItemStack(List.of(ModItems.HEALTH_SHARD, ModItems.ARMOR_SHARD, ModItems.MANA_SHARD).get(which));
		ItemEntity item = toss(level, at, look, null);
		item.setGlowingTag(true);
		drops.add(new Drop(item, null, 0, Boon.SHARDS.get(which)));
	}

	public static void reward(ServerLevel level, Vec3 at, boolean ownOnly) {
		ItemEntity orb = new ItemEntity(level, at.x, at.y + 0.6, at.z, new ItemStack(ModItems.REWARD_ORB));
		orb.setNeverPickUp();
		orb.setUnlimitedLifetime();
		orb.setNoGravity(true);
		orb.setDeltaMovement(Vec3.ZERO);
		orb.setGlowingTag(true);
		level.addFreshEntity(orb);
		rewards.add(new Reward(orb, ownOnly, new HashSet<>(), new HashMap<>()));
		level.playSound(null, BlockPos.containing(at), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 1.6F);
	}

	// Our floor items never go in a pocket by themselves. tidy decides what happens when you reach one.
	private static ItemEntity toss(ServerLevel level, Vec3 at, ItemStack stack, UUID owner) {
		ItemEntity item = new FloorItem(level, at, stack, owner);
		item.setNeverPickUp();
		item.setUnlimitedLifetime();
		RandomSource random = level.getRandom();
		item.setDeltaMovement(random.nextGaussian() * 0.14, 0.32 + random.nextDouble() * 0.15, random.nextGaussian() * 0.14);
		level.addFreshEntity(item);
		return item;
	}

	private static void tidy(ServerLevel level) {
		drops.removeIf(drop -> drop.item.isRemoved());
		List<ServerPlayer> alive = alive(level.getServer());
		for (Drop drop : List.copyOf(drops)) {
			ServerPlayer taker = alive.stream().filter(p -> drop.owner == null || p.getUUID().equals(drop.owner))
					.min(java.util.Comparator.comparingDouble(drop.item::distanceTo)).orElse(null);
			if (taker == null || drop.item.tickCount < 16) {
				continue;
			}
			boolean loot = drop.coins == 0 && drop.shard == null, unwanted = loot && Hero.of(taker).rules().leaves(drop.item.getItem());
			if (loot && !unwanted && taker.getInventory().getFreeSlot() < 0) {
				continue; // no room, so it stays where it is instead of circling them
			}
			double far = drop.item.position().distanceTo(taker.position().add(0, 0.6, 0));
			if (far < 1.4) {
				collect(level, drop, taker);
			} else if (far < (Gear.has(taker, Trait.LODESTONE) ? 18 : 6) || drop.coins > 0 && mobs.isEmpty() && far < 30) { // it flies to you when you get close
				drop.item.setDeltaMovement(taker.position().add(0, 0.6, 0).subtract(drop.item.position()).normalize().scale(0.5));
				drop.item.needsSync = true;
			}
		}
		for (Reward reward : rewards) {
			Vec3 at = reward.orb.position();
			if (reward.orb.tickCount % 4 == 0) {
				level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 0.4, at.z, 2, 0.25, 0.5, 0.25, 0.02);
			}
			for (ServerPlayer player : alive) {
				if (player.position().distanceTo(at) < 1.8 && reward.taken.add(player.getUUID())) {
					Hero hero = Hero.of(player);
					// The first one there decides what it is for everyone. A shrine gives each class its own, the same for all of that class.
					List<Hero> all = here(level.getServer(), true).stream().map(Hero::of).toList();
					hero.offer(reward.offers.computeIfAbsent(reward.ownOnly ? hero.heroClass().id() : "", key -> reward.ownOnly || all.size() < 2
							? Boon.offer(hero, reward.ownOnly, level.getRandom()) : Boon.shared(all, level.getRandom())));
					hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.2F);
				}
			}
			if (party.stream().allMatch(reward.taken::contains)) {
				reward.orb.discard();
			}
		}
		rewards.removeIf(reward -> reward.orb.isRemoved());
	}

	private static void collect(ServerLevel level, Drop drop, ServerPlayer player) {
		if (drop.coins > 0) {
			Hero.addCoins(player, drop.coins);
		} else if (drop.shard != null) {
			for (ServerPlayer everyone : here(level.getServer(), true)) {
				Hero.of(everyone).addBoon(drop.shard);
				String gives = String.join(", ", drop.shard.stats().values().entrySet().stream().map(e -> e.getKey().showChange(e.getValue()) + " " + e.getKey().label).toList());
				everyone.sendOverlayMessage(Component.literal(drop.shard.name() + ": " + gives + " for everyone"));
				Hero.of(everyone).sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.7F, 1.6F);
			}
		} else if (Hero.of(player).rules().leaves(drop.item.getItem())) { // their filter says no
			level.sendParticles(player, ParticleTypes.POOF, false, false, drop.item.getX(), drop.item.getY() + 0.2, drop.item.getZ(), 6, 0.1, 0.1, 0.1, 0.02);
			Hero.of(player).sound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.25F, 1.8F);
		} else if (!pocket(player, drop.item.getItem())) {
			return; // full pockets, so it waits
		} else {
			level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1);
		}
		drop.item.discard();
	}

	/** Puts loot away and says what it was. */
	private static boolean pocket(ServerPlayer player, ItemStack stack) {
		ItemStack copy = stack.copy();
		if (Gear.isGear(stack)) {
			stack.set(Gear.FOUND, ++Hero.of(player).progress.found);
		}
		if (!player.getInventory().add(stack)) {
			return false;
		}
		if (Gear.isGear(copy)) {
			Net.tell(player, "loot", Gear.name(copy).getString() + "|" + Gear.rarity(copy).color + "|" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getId(copy.getItem()));
		}
		return true;
	}

	/** Our mobs drop our loot and nothing else. */
	public static boolean isOurs(Entity entity) {
		return entity instanceof Mob mob && homes.containsKey(mob);
	}

	/** In a run nobody just dies: with a teammate still up you go down first. Returns true if this handled it. */
	public static boolean knockedOut(ServerPlayer player) {
		if (!inParty(player) || !isHere(player)) {
			return false;
		}
		if (phase != Phase.FIGHT) {
			player.setHealth(player.getMaxHealth());
			return true;
		}
		boolean help = here(player.level().getServer(), true).stream().anyMatch(p -> p != player && isUp(p));
		if (help && !Downed.is(player)) {
			Downed.fall(player);
			title(player, "Down");
			here(player.level().getServer(), true).stream().filter(p -> p != player)
					.forEach(p -> p.sendOverlayMessage(Component.literal(player.getName().getString() + " is down! Hold left click on them")));
		} else {
			player.setHealth(player.getMaxHealth());
			out(player);
		}
		return true;
	}

	/** Out for the rest of the run, watching a teammate. */
	private static void out(ServerPlayer player) {
		Downed.stand(player);
		player.setHealth(player.getMaxHealth());
		down.add(player.getUUID());
		Run.died(player);
		player.setGameMode(GameType.SPECTATOR);
		alive(player.level().getServer()).stream().min(java.util.Comparator.comparingDouble(player::distanceTo)).ifPresent(player::setCamera);
		title(player, "Out");
	}

	/** After the boss, everyone's back for the loot. */
	private static void revive(ServerLevel level, List<ServerPlayer> fighters, Vec3 at) {
		for (ServerPlayer player : fighters) {
			Downed.stand(player);
			if (down.remove(player.getUUID())) {
				player.setCamera(player);
				player.setGameMode(GameType.ADVENTURE);
				player.setHealth(player.getMaxHealth() / 2);
				send(player, level, at, 0);
			}
		}
	}

	/** Anything of theirs they didn't reach still comes home with them. */
	private static void bringHome(ServerPlayer owner) {
		for (Drop drop : List.copyOf(drops)) {
			if (!owner.getUUID().equals(drop.owner) || drop.item.isRemoved()) {
				continue;
			}
			ItemStack stack = drop.item.getItem().copy();
			drop.item.discard();
			if (drop.coins > 0) {
				Hero.addCoins(owner, drop.coins);
			} else if (!Hero.of(owner).rules().leaves(stack) && !pocket(owner, stack)) {
				// Full pockets: it's waiting where you appear in town.
				ItemEntity waiting = new FloorItem(owner.level(), Places.TOWN_SPAWN, stack, owner.getUUID());
				waiting.setTarget(owner.getUUID());
				owner.level().addFreshEntity(waiting);
			}
		}
	}

	private static void finish(MinecraftServer server) {
		here(server, true).forEach(Dungeon::bringHome);
		rewards.forEach(reward -> reward.orb.discard());
		Cutscenes.stop();
		List<ServerPlayer> fighters = here(server, true);
		mobs.forEach(Entity::discard);
		for (ServerPlayer player : fighters) {
			toTown(player);
			player.setHealth(player.getMaxHealth());
		}
		reset();
	}

	private static void title(ServerPlayer player, String text) {
		Net.tell(player, "title", text);
	}
}
