package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The fight in one room: its modifiers, its event if it has one, and what both of them do over time. */
public final class Encounter {
	private static final Gson GSON = new Gson();

	/** What the players in the room see about it. */
	public static final class Shown {
		public String event = "", goal = "", icon = "";
		public int color, part = -1;
		public List<String> modifiers = new ArrayList<>();
		/** A room next door that has something going on, for the warning at its door. */
		public String ahead = "";
	}

	final ServerLevel level;
	final Layout.Room room;
	final List<RoomModifier> modifiers;
	/** Null for an ordinary room. */
	RoomEvent event;
	private int ticks, waves, nextWave;
	private boolean started;
	private final Map<BlockPos, BlockState> hole = new HashMap<>();
	private int collapse;
	private BlockPos cracking;
	private final Map<UUID, Integer> cursedAt = new HashMap<>();

	Encounter(ServerLevel level, Layout.Room room, List<RoomModifier> modifiers) {
		this.level = level;
		this.room = room;
		this.modifiers = modifiers;
		RoomEvent.Kind kind = RoomEvent.byId(room.event);
		event = kind == null ? null : kind.make().apply(this);
	}

	boolean is(RoomModifier modifier) {
		return modifiers.contains(modifier);
	}

	/** People are in it and it isn't over yet. */
	boolean isFighting() {
		return Dungeon.state(room.id) == Dungeon.FIGHTING || event != null && event.running;
	}

	/** Nothing more is coming. */
	boolean isSpent() {
		return waves <= 0 && (event == null || event.kind.optional() || event.over);
	}

	List<ServerPlayer> inside() {
		return Dungeon.fighters(level).stream().filter(player -> Dungeon.isUp(player) && Dungeon.roomOf(player) == room.id).toList();
	}

	/** Someone walked in for the first time. */
	void enter() {
		started = true;
		waves = is(RoomModifier.REINFORCEMENTS) && event == null ? Config.get().roomModifiers.reinforcementWaves : 0;
		nextWave = Config.get().roomModifiers.reinforcementSeconds * 20;
		collapse = (int) (Config.get().roomModifiers.collapseSeconds * 20);
		for (ServerPlayer player : Dungeon.fighters(level)) {
			for (RoomModifier modifier : modifiers) {
				Net.tell(player, "notice", modifier.label + "|" + modifier.description + "|" + modifier.color);
			}
			if (event != null) {
				Net.tell(player, "notice", event.kind.name() + "|" + event.kind.description() + "|" + event.kind.color());
			}
		}
		if (event != null && !event.kind.optional()) {
			event.begin();
		}
		if (is(RoomModifier.EMPOWERED)) {
			Dungeon.mobsOf(room.id).forEach(mob -> Foe.of(mob).empower((int) (Config.get().roomModifiers.empowerSeconds * 20)));
		}
	}

	void tick() {
		if (!started) {
			return;
		}
		ticks++;
		if (event != null && event.running) {
			event.step();
		}
		if (!isFighting()) {
			mend();
			return;
		}
		if (waves > 0 && --nextWave <= 0) {
			waves--;
			nextWave = Config.get().roomModifiers.reinforcementSeconds * 20;
			for (int i = 0; i < 2 + room.cells.size() + Dungeon.fighters(level).size() / 2; i++) {
				Dungeon.send(level, room, null, false, true);
			}
			inside().forEach(player -> Hero.of(player).sound(SoundEvents.RAID_HORN.value(), 2, 1.2F));
		}
		if (is(RoomModifier.CURSED_GROUND)) {
			int most = (int) (Config.get().roomModifiers.cursedStandSeconds * 20);
			for (ServerPlayer player : inside()) {
				if (Hero.of(player).still() > most && ticks - cursedAt.getOrDefault(player.getUUID(), -99) > 30) {
					cursedAt.put(player.getUUID(), ticks);
					Status.put(player, Status.CURSED, 80, 1, 0, null);
					Status.put(player, Status.SLOW, 30, 1, 0, null);
					Combat.trap(player, 3);
					level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.2, player.getZ(), 12, 0.4, 0.1, 0.4, 0.05);
				}
			}
		}
		if (is(RoomModifier.FRAGILE_REALITY)) {
			crumble();
		}
	}

	// ---- Fragile Reality ----

	/** A patch near someone cracks, falls a second and a half later, and is back before the next one. */
	private void crumble() {
		collapse--;
		if (collapse == 30) {
			List<ServerPlayer> inside = inside();
			if (inside.isEmpty()) {
				collapse = 60;
				return;
			}
			Vec3 near = inside.get(level.getRandom().nextInt(inside.size())).position();
			cracking = BlockPos.containing(near.x, Places.FLOOR - 1, near.z);
			Net.mark(level, Area.circle(cracking.getX() + 0.5, cracking.getZ() + 0.5, 2.6), Places.FLOOR, 30, Net.HARM, true);
			level.playSound(null, cracking, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 2, 0.6F);
		} else if (collapse == 0 && cracking != null) {
			for (BlockPos pos : BlockPos.betweenClosed(cracking.offset(-3, -1, -3), cracking.offset(3, 0, 3))) {
				boolean near = Math.hypot(pos.getX() - cracking.getX(), pos.getZ() - cracking.getZ()) < 2.7;
				// Only open floor of this room, so pillars, doors and furniture keep standing.
				if (near && Rooms.roomAt(Dungeon.layout(), Vec3.atCenterOf(pos)) == room.id && Rooms.isInside(Vec3.atCenterOf(pos))
						&& level.getBlockState(new BlockPos(pos.getX(), Places.FLOOR, pos.getZ())).isAir()) {
					BlockPos at = pos.immutable();
					hole.put(at, level.getBlockState(at));
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(at)), at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 4, 0.3, 0.1, 0.3, 0.05);
				}
			}
			hole.keySet().forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16));
			level.playSound(null, cracking, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.8F, 0.6F);
		} else if (collapse == -50) {
			mend();
			collapse = (int) (Config.get().roomModifiers.collapseSeconds * 20);
		}
	}

	/** Puts the floor back. */
	void mend() {
		hole.forEach((pos, state) -> level.setBlock(pos, state, 2 | 16));
		hole.clear();
	}

	// ---- On screen ----

	/** Tells this player about the room they're in, when something about it changed. */
	static void show(ServerPlayer player, Encounter encounter, String ahead) {
		Shown shown = new Shown();
		shown.ahead = ahead;
		if (encounter != null && encounter.started && encounter.isFighting()) {
			encounter.modifiers.forEach(modifier -> shown.modifiers.add(modifier.name()));
			if (encounter.event != null && encounter.event.running) {
				RoomEvent event = encounter.event;
				shown.event = event.kind.name();
				shown.icon = event.kind.icon();
				shown.color = event.kind.color();
				shown.goal = event.goal();
				shown.part = event.part();
			}
		}
		Hero hero = Hero.of(player);
		String text = GSON.toJson(shown);
		if (!text.equals(hero.sentRoom)) {
			hero.sentRoom = text;
			Net.tell(player, "room", text);
		}
	}
}
