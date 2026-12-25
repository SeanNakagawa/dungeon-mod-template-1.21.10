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
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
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

	private static final int COUNTDOWN_TICKS = 60, LOOT_TICKS = 240;
	private static final float HEALTH_PER_FLOOR = 0.35F, DAMAGE_PER_FLOOR = 0.25F, HEALTH_PER_PLAYER = 0.4F;
	private static final int SLAM_EVERY = 110, SLAM_WARNING = 26;
	private static final double SLAM_RADIUS = 5;
	private static final float SLAM_DAMAGE = 9;

	private static Phase phase = Phase.LOBBY;
	private static int timer, slam, built;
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
	private static Mob boss;
	private static Vec3 slamSpot = Vec3.ZERO;
	private static ServerBossEvent bossBar;

	/** Loot on the floor and whose it is. */
	private record Drop(ItemEntity item, UUID owner) {
	}

	private Dungeon() {
	}

	public static void reset() {
		phase = Phase.LOBBY;
		timer = slam = built = 0;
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
		bossBar = null;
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
		party.remove(player.getUUID());
		down.remove(player.getUUID());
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
		party.remove(player.getUUID());
		ready.remove(player.getUUID());
		if (player.gameMode() != GameType.CREATIVE) {
			player.setGameMode(GameType.SURVIVAL);
		}
		player.setRespawnPosition(null, false);
		send(player, level, Vec3.atBottomCenterOf(top), 0);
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
		values[Net.Stat.PHASE.ordinal()] = here ? 1 + phase.ordinal() : 0;
		if (!here) {
			return;
		}
		List<ServerPlayer> town = here(player.level().getServer(), false);
		values[Net.Stat.READY.ordinal()] = inParty(player) ? 2 : ready.contains(player.getUUID()) ? 1 : 0;
		values[Net.Stat.PLAYERS.ordinal()] = town.size();
		values[Net.Stat.READY_COUNT.ordinal()] = (int) town.stream().filter(p -> ready.contains(p.getUUID())).count();
		values[Net.Stat.SECONDS.ordinal()] = (timer + 19) / 20;
		values[Net.Stat.FLOOR.ordinal()] = floor;
		values[Net.Stat.UNLOCKED.ordinal()] = unlocked(player.level().getServer());
		if (layout != null) {
			values[Net.Stat.CLEARED.ordinal()] = fightsWon();
			values[Net.Stat.NEEDED.ordinal()] = layout.needed;
			values[Net.Stat.BOSS.ordinal()] = states[layout.boss.id];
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

	private static Vec3 spawn() {
		return Rooms.center(layout.start).add(0, 0, -5);
	}

	private static int fightsWon() {
		return (int) layout.rooms.stream().filter(room -> room.kind.hasMobs() && states[room.id] == DONE).count();
	}

	/** The map for this player, in the order Net.Chart describes. */
	public static List<Integer> chart(ServerPlayer player) {
		if (layout == null || !inParty(player) || !isHere(player)) {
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
					send(player, level, spawn(), 0);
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
				if (--timer <= 0) {
					finish(server);
				}
			}
		}
	}

	private static void lobby(MinecraftServer server, ServerLevel level) {
		List<ServerPlayer> town = here(server, false);
		boolean all = !town.isEmpty() && town.stream().allMatch(p -> ready.contains(p.getUUID()));
		if (!all) {
			phase = Phase.LOBBY;
			timer = 0;
			layout = null;
			return;
		}
		if (phase == Phase.LOBBY) {
			phase = Phase.COUNTDOWN;
			timer = COUNTDOWN_TICKS;
			layout = new Layout(floor, level.getRandom().nextLong());
			states = new int[layout.rooms.size()];
			built = 0;
		}
		// The dungeon goes up a cell at a time during the countdown.
		int cells = Layout.MAX_WIDTH * Layout.MAX_DEPTH;
		if (built < cells) {
			Rooms.buildCell(level, layout, built % Layout.MAX_WIDTH, built / Layout.MAX_WIDTH);
			built++;
		}
		if (timer % 20 == 0) {
			town.forEach(p -> level.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.7F, 1));
		}
		timer = Math.max(built < cells ? 1 : 0, timer - 1);
		if (timer > 0) {
			return;
		}
		for (Mob old : level.getEntitiesOfClass(Mob.class, Rooms.bounds())) {
			old.discard();
		}
		for (ItemEntity old : level.getEntitiesOfClass(ItemEntity.class, Rooms.bounds())) {
			old.discard();
		}
		ready.clear();
		down.clear();
		mobs.clear();
		homes.clear();
		drops.clear();
		open.clear();
		int i = 0;
		for (ServerPlayer player : town) {
			party.add(player.getUUID());
			Hero.of(player).refill(player);
			send(player, level, spawn().add((i++ - (town.size() - 1) / 2.0) * 1.5, 0, 0), 0);
			title(player, "Floor " + floor);
		}
		phase = Phase.FIGHT;
		clear(level, layout.start);
	}

	private static void fight(MinecraftServer server, ServerLevel level) {
		tidy(level);
		List<ServerPlayer> fighters = here(server, true);
		if (fighters.stream().allMatch(p -> down.contains(p.getUUID()))) {
			fighters.forEach(p -> title(p, "Party down"));
			finish(server);
			return;
		}
		mobs.removeIf(mob -> !mob.isAlive() || mob.isRemoved());
		if (boss != null && boss.isAlive()) {
			bossTick(level, fighters);
		}
		for (Mob mob : mobs) {
			if (mob.getY() < 40) {
				mob.discard();
			} else if (mob.getTarget() == null || !mob.getTarget().isAlive() || mob.getTarget().isSpectator()) {
				fighters.stream().filter(p -> !p.isSpectator() && p.distanceTo(mob) < 40)
						.min(java.util.Comparator.comparingDouble(mob::distanceTo)).ifPresent(mob::setTarget);
			}
		}
		// Walking into a room wakes it up.
		for (ServerPlayer player : fighters) {
			int id = Rooms.roomAt(layout, player.position());
			if (id >= 0 && states[id] <= SEEN && !player.isSpectator() && Rooms.isInside(player.position())) {
				enter(level, layout.rooms.get(id), player, fighters);
			}
		}
		for (Layout.Room room : layout.rooms) {
			if (states[room.id] == FIGHTING && mobs.stream().noneMatch(mob -> mob.isAlive() && homes.getOrDefault(mob, -1) == room.id)) {
				if (room == layout.boss) {
					win(level, fighters);
					return;
				}
				fighters.forEach(p -> p.sendOverlayMessage(Component.literal("Room cleared")));
				clear(level, room);
				revive(level, fighters, room);
			}
		}
	}

	private static void enter(ServerLevel level, Layout.Room room, ServerPlayer first, List<ServerPlayer> fighters) {
		states[room.id] = FIGHTING;
		RandomSource random = level.getRandom();
		if (room.kind == Layout.Kind.TREASURE) {
			for (ServerPlayer player : fighters) { // everyone's roll is their own
				Hero.addCoins(player, 20 + floor * 10 + random.nextInt(20));
				player.sendOverlayMessage(Component.literal("Treasure room"));
			}
			clear(level, room);
			return;
		}
		if (room.kind == Layout.Kind.BOSS) {
			for (ServerPlayer player : fighters) { // nobody misses the boss
				if (player != first && !player.isSpectator() && Rooms.roomAt(layout, player.position()) != room.id) {
					send(player, level, first.position(), first.getYRot());
				}
			}
			spawnBoss(level, room, fighters);
			return;
		}
		int count = room.cells.size() * 3 + 1 + floor / 2 + (fighters.size() - 1) * 2;
		List<Vec3> avoid = fighters.stream().map(ServerPlayer::position).toList();
		EntityType<? extends Mob>[] kinds = mobsOf(room.kind);
		for (int i = 0; i < count; i++) {
			EntityType<? extends Mob> type = kinds[random.nextInt(kinds.length)];
			Mob mob = spawn(level, type, Rooms.spot(level, room, avoid, random), health(type) * toughness(fighters.size()), 3 * damageScale());
			homes.put(mob, room.id);
		}
	}

	/** Which mobs live in which rooms. Listing one twice makes it more common. */
	@SuppressWarnings("unchecked")
	private static EntityType<? extends Mob>[] mobsOf(Layout.Kind kind) {
		return (EntityType<? extends Mob>[]) switch (kind) {
			case BONES -> new EntityType<?>[] {EntityTypes.SKELETON, EntityTypes.SKELETON, EntityTypes.STRAY, EntityTypes.ZOMBIE};
			case NEST -> new EntityType<?>[] {EntityTypes.SPIDER, EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER};
			case BARRACKS -> new EntityType<?>[] {EntityTypes.VINDICATOR, EntityTypes.PILLAGER};
			case EMBER -> new EntityType<?>[] {EntityTypes.WITHER_SKELETON, EntityTypes.WITHER_SKELETON, EntityTypes.BLAZE};
			default -> new EntityType<?>[] {EntityTypes.ZOMBIE, EntityTypes.ZOMBIE, EntityTypes.ZOMBIE, EntityTypes.SKELETON};
		};
	}

	private static float health(EntityType<?> type) {
		return type == EntityTypes.SKELETON || type == EntityTypes.STRAY || type == EntityTypes.CAVE_SPIDER || type == EntityTypes.PILLAGER ? 20 : 28;
	}

	private static ItemStack weapon(EntityType<?> type) {
		if (type == EntityTypes.SKELETON || type == EntityTypes.STRAY) {
			return new ItemStack(Items.BOW);
		}
		return type == EntityTypes.PILLAGER ? new ItemStack(Items.CROSSBOW) : type == EntityTypes.VINDICATOR ? new ItemStack(Items.IRON_AXE)
				: type == EntityTypes.WITHER_SKELETON ? new ItemStack(Items.STONE_SWORD) : ItemStack.EMPTY;
	}

	private static float toughness(int players) {
		return (1 + (floor - 1) * HEALTH_PER_FLOOR) * (1 + (players - 1) * HEALTH_PER_PLAYER);
	}

	private static float damageScale() {
		return 1 + (floor - 1) * DAMAGE_PER_FLOOR;
	}

	/** Marks a room done, opens its doors, and puts what's behind them on the map. */
	private static void clear(ServerLevel level, Layout.Room room) {
		states[room.id] = DONE;
		for (Layout.Door door : layout.doors) {
			if (door.touches(room.id)) {
				int next = door.other(room.id);
				states[next] = Math.max(states[next], SEEN);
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
				here(level.getServer(), true).forEach(p -> title(p, "The boss door opens"));
			}
		}
	}

	private static void win(ServerLevel level, List<ServerPlayer> fighters) {
		states[layout.boss.id] = DONE;
		phase = Phase.CLEARED;
		timer = LOOT_TICKS;
		mobs.forEach(Entity::discard);
		mobs.clear();
		revive(level, fighters, layout.boss);
		for (ServerPlayer player : fighters) {
			boolean fresh = Hero.unlock(player, Math.min(Layout.FLOORS, floor + 1));
			title(player, fresh ? "Floor " + (floor + 1) + " unlocked" : "Dungeon cleared");
		}
	}

	private static void spawnBoss(ServerLevel level, Layout.Room room, List<ServerPlayer> fighters) {
		boss = spawn(level, EntityTypes.HUSK, Rooms.center(room), 420 * toughness(fighters.size()), 6 * damageScale());
		homes.put(boss, room.id);
		set(boss, Attributes.SCALE, 2.4);
		set(boss, Attributes.KNOCKBACK_RESISTANCE, 1);
		set(boss, Attributes.MOVEMENT_SPEED, 0.27);
		boss.setCustomName(Component.literal("Gate Warden"));
		bossBar = new ServerBossEvent(UUID.randomUUID(), boss.getCustomName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
		fighters.forEach(bossBar::addPlayer);
		slam = SLAM_EVERY / 2;
		fighters.forEach(p -> title(p, "The Gate Warden"));
		level.playSound(null, boss.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2, 0.6F);
	}

	/** Marks a circle on the floor, then slams it. */
	private static void bossTick(ServerLevel level, List<ServerPlayer> fighters) {
		bossBar.setProgress(Math.max(0, boss.getHealth() / boss.getMaxHealth()));
		slam--;
		if (slam == SLAM_WARNING) {
			LivingEntity target = boss.getTarget();
			slamSpot = target != null && target.distanceTo(boss) < 7 ? target.position() : boss.position();
			level.playSound(null, boss.blockPosition(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.5F, 0.6F);
		}
		if (slam <= SLAM_WARNING && slam > 0) {
			boss.getNavigation().stop();
			if (slam % 2 == 0) {
				double inner = SLAM_RADIUS * (1 - (double) slam / SLAM_WARNING);
				for (int i = 0; i < 36; i++) {
					double a = Math.PI * 2 * i / 36;
					level.sendParticles(ParticleTypes.FLAME, slamSpot.x + Math.cos(a) * SLAM_RADIUS, Places.FLOOR + 0.15, slamSpot.z + Math.sin(a) * SLAM_RADIUS, 1, 0, 0, 0, 0);
					if (i % 2 == 0) {
						level.sendParticles(ParticleTypes.SMALL_FLAME, slamSpot.x + Math.cos(a) * inner, Places.FLOOR + 0.15, slamSpot.z + Math.sin(a) * inner, 1, 0, 0, 0, 0);
					}
				}
			}
		}
		if (slam <= 0) {
			// Faster once it's below half health.
			slam = boss.getHealth() < boss.getMaxHealth() / 2 ? SLAM_EVERY * 2 / 3 : SLAM_EVERY;
			level.sendParticles(ParticleTypes.EXPLOSION, slamSpot.x, Places.FLOOR + 0.5, slamSpot.z, 14, 2.5, 0.2, 2.5, 0);
			level.playSound(null, BlockPos.containing(slamSpot), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 2, 0.7F);
			for (ServerPlayer player : fighters) {
				if (!player.isSpectator() && Math.hypot(player.getX() - slamSpot.x, player.getZ() - slamSpot.z) < SLAM_RADIUS
						&& player.getY() < Places.FLOOR + 1.2) {
					player.hurtServer(level, level.damageSources().mobAttack(boss), SLAM_DAMAGE * damageScale());
				}
			}
		}
	}

	private static Mob spawn(ServerLevel level, EntityType<? extends Mob> type, Vec3 at, float health, double damage) {
		Mob mob = type.create(level, EntitySpawnReason.TRIGGERED);
		mob.snapTo(at.x, at.y, at.z, 0, 0);
		set(mob, Attributes.MAX_HEALTH, health);
		set(mob, Attributes.ATTACK_DAMAGE, damage);
		set(mob, Attributes.FOLLOW_RANGE, 48);
		mob.setHealth(health);
		if (!weapon(type).isEmpty()) {
			mob.setItemSlot(EquipmentSlot.MAINHAND, weapon(type));
			mob.setDropChance(EquipmentSlot.MAINHAND, 0);
		}
		mob.setPersistenceRequired();
		mob.skipDropExperience();
		level.addFreshEntity(mob);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.5, at.z, 20, 0.3, 0.6, 0.3, 0.03);
		mobs.add(mob);
		return mob;
	}

	private static void set(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
		if (mob.getAttribute(attribute) != null) {
			mob.getAttribute(attribute).setBaseValue(value);
		}
	}

	/** Loot is rolled for each player, and only they can pick theirs up. */
	public static void mobDied(LivingEntity entity) {
		if (!(entity instanceof Mob mob) || !homes.containsKey(mob) || !(mob.level() instanceof ServerLevel level)) {
			return;
		}
		for (ServerPlayer player : here(level.getServer(), true)) {
			RandomSource random = level.getRandom();
			boolean isBoss = mob == boss;
			Hero.addCoins(player, isBoss ? 25 * floor + random.nextInt(20) : floor + random.nextInt(3 + floor));
			if (isBoss) {
				drop(level, mob, player, ModItems.rollLoot(random, floor));
			}
		}
		if (mob == boss) {
			bossBar.removeAllPlayers();
			boss = null;
		}
	}

	private static void drop(ServerLevel level, Mob from, ServerPlayer owner, ItemStack stack) {
		ItemEntity item = new ItemEntity(level, from.getX(), from.getY() + 0.8, from.getZ(), stack);
		item.setTarget(owner.getUUID());
		RandomSource random = level.getRandom();
		item.setDeltaMovement(random.nextGaussian() * 0.12, 0.35, random.nextGaussian() * 0.12);
		level.addFreshEntity(item);
		drops.add(new Drop(item, owner.getUUID()));
	}

	private static void tidy(ServerLevel level) {
		// Your own loot flies to you when you get close.
		drops.removeIf(drop -> drop.item.isRemoved());
		for (Drop drop : drops) {
			ServerPlayer owner = level.getServer().getPlayerList().getPlayer(drop.owner);
			if (owner != null && !owner.isSpectator() && drop.item.tickCount > 15 && drop.item.distanceTo(owner) < 7) {
				drop.item.setDeltaMovement(owner.position().add(0, 0.6, 0).subtract(drop.item.position()).normalize().scale(0.45));
				drop.item.needsSync = true;
			}
		}
	}

	/** Our mobs drop our loot and nothing else. */
	public static boolean isOurs(Entity entity) {
		return entity instanceof Mob mob && homes.containsKey(mob);
	}

	/** In a run nobody dies: you watch until the next room is cleared. Returns true if this handled it. */
	public static boolean knockedOut(ServerPlayer player) {
		if (!inParty(player) || !isHere(player)) {
			return false;
		}
		player.setHealth(player.getMaxHealth());
		if (phase == Phase.FIGHT) {
			down.add(player.getUUID());
			player.setGameMode(GameType.SPECTATOR);
			title(player, "Down");
		}
		return true;
	}

	private static void revive(ServerLevel level, List<ServerPlayer> fighters, Layout.Room room) {
		for (ServerPlayer player : fighters) {
			if (down.remove(player.getUUID())) {
				player.setGameMode(GameType.ADVENTURE);
				player.setHealth(player.getMaxHealth() / 2);
				send(player, level, Rooms.center(room).add(0, 0, 3), 0);
			}
		}
	}

	private static void finish(MinecraftServer server) {
		for (Drop drop : drops) { // anything you didn't reach still comes home with you
			ServerPlayer owner = server.getPlayerList().getPlayer(drop.owner);
			if (owner != null && !drop.item.isRemoved()) {
				ItemStack stack = drop.item.getItem().copy();
				if (!owner.getInventory().add(stack)) {
					// Full pockets: it's waiting where you appear in town.
					ItemEntity waiting = new ItemEntity(owner.level(), Places.TOWN_SPAWN.x, Places.TOWN_SPAWN.y, Places.TOWN_SPAWN.z, stack);
					waiting.setTarget(owner.getUUID());
					owner.level().addFreshEntity(waiting);
				}
				drop.item.discard();
			}
		}
		List<ServerPlayer> fighters = here(server, true);
		mobs.forEach(Entity::discard);
		if (bossBar != null) {
			bossBar.removeAllPlayers();
		}
		reset();
		for (ServerPlayer player : fighters) {
			toTown(player);
			player.setHealth(player.getMaxHealth());
		}
	}

	private static void title(ServerPlayer player, String text) {
		player.connection.send(new ClientboundSetTitlesAnimationPacket(4, 22, 10));
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(text)));
	}
}
