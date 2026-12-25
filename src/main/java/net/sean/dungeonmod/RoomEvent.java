package net.sean.dungeonmod;

import java.util.List;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Something other than a plain fight in a room. Layout decides where they go, Encounter runs them, and RoomEvents has the ones
 * there are. To add one: extend this, and add a line to KINDS.
 *
 * Losing one never blocks the way. It only means no prize.
 */
public abstract class RoomEvent {
	/**
	 * weight is how often it comes up next to the others, and firstFloor where it starts to. Optional ones wait in a room that's
	 * already safe until someone starts them. where is which rooms it fits, or null for any fight.
	 */
	public record Kind(String id, String name, String icon, int color, int firstFloor, double weight, boolean optional, Layout.Kind where, String description,
			Function<Encounter, RoomEvent> make) {
	}

	public static final List<Kind> KINDS = List.of(
			new Kind("survival", "Survival", "rage", 0xFF7A2A, 1, 1, false, null, "Live through every wave.", RoomEvents.Survival::new),
			new Kind("defend", "Protect the Heartstone", "heart", 0x7BE07A, 2, 1, false, null, "Don't let them break it.", RoomEvents.Defend::new),
			new Kind("portals", "Destroy the Portals", "zone", 0xB06CFF, 2, 1, false, null, "Enemies keep coming until every portal is gone.", RoomEvents.Portals::new),
			new Kind("timed", "Race the Clock", "clock", 0xFFD35C, 1, 1, false, null, "Defeat enough of them before time runs out.", RoomEvents.Timed::new),
			new Kind("elites", "Elite Encounter", "star", 0xFFB43C, 3, 0.7, false, null, "Few of them, and all of them strong.", RoomEvents.Elites::new),
			new Kind("rivals", "Old Rivals", "skull", 0xE8402C, 4, 0.07, false, null, "Two minibosses, and neither is leaving.", RoomEvents.Rivals::new),
			new Kind("treasure", "Sealed Treasure", "clover", 0xFFD23F, 1, 1, true, Layout.Kind.TREASURE, "Break the seal and beat its guardians for the best chest.", RoomEvents.Treasure::new),
			new Kind("shrine", "Trial of the Shrine", "rune", 0x9B7BFF, 1, 1, true, Layout.Kind.SHRINE, "Stay in the circle for two upgrades instead of one.", RoomEvents.Trial::new));

	public static Kind byId(String id) {
		return KINDS.stream().filter(kind -> kind.id.equals(id)).findFirst().orElse(null);
	}

	final Kind kind;
	protected final Encounter in;
	protected final Config.Events config = Config.get().events;
	/** Going on right now, finished, and finished well. */
	boolean running, over, won;
	protected int ticks;
	private int downsBefore;

	protected RoomEvent(String id, Encounter in) {
		kind = byId(id);
		this.in = in;
	}

	/** Everything it needs in the room, right after someone came in or started it. */
	protected abstract void start();

	/** Every tick while it's going. Call end when it's decided. */
	protected abstract void tick();

	/** What to do, in a few words, with how far along it is. */
	abstract String goal();

	/** 0 to 100 for a bar, or -1 for none. */
	int part() {
		return -1;
	}

	/** Something in the room was right clicked. Returns whether it was for this event. */
	boolean click(ServerPlayer player, BlockPos pos) {
		return false;
	}

	final void begin() {
		if (running || over) {
			return;
		}
		running = true;
		downsBefore = Run.now().facts.downs;
		in.level.playSound(null, BlockPos.containing(middle()), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2, 0.7F);
		start();
	}

	final void step() {
		ticks++;
		tick();
	}

	/** score is 0 to 1 and decides the prize. */
	protected final void end(boolean won, double score) {
		if (over) {
			return;
		}
		running = false;
		over = true;
		this.won = won;
		if (won) {
			Run.now().facts.events++;
			boolean flawless = Run.now().facts.downs == downsBefore;
			Dungeon.prize(in.level, in.room, Math.min(1, score + (flawless ? 0.15 : 0)));
			in.level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, middle().x, middle().y + 1, middle().z, 40, 1, 1, 1, 0.3);
			Dungeon.fighters(in.level).forEach(player -> Net.tell(player, "notice", kind.name + " complete|" + (score >= 0.95 ? "Perfect" : flawless ? "Nobody went down" : "Your prize is in the room") + "|" + kind.color));
		} else {
			Dungeon.fighters(in.level).forEach(player -> Net.tell(player, "notice", kind.name + " failed|You can still go on|" + 0xA89CB4));
		}
	}

	protected final Vec3 middle() {
		return Rooms.center(in.room);
	}

	/** How much harder it is this deep, and with this many players. */
	protected final float hard() {
		return (1 + (Dungeon.floor() - 1) * config.harderPerFloor) * (1 + (Dungeon.fighters(in.level).size() - 1) * 0.35F);
	}

	protected final int alive() {
		return Dungeon.mobsOf(in.room.id).size();
	}
}
