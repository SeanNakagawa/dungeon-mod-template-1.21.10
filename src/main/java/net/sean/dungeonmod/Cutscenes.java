package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Plays one cutscene at a time for a group. Nobody can be hurt, and it ends early once everyone votes to skip. */
public final class Cutscenes {
	private static final Set<UUID> watching = new HashSet<>(), skipping = new HashSet<>();
	private static int left;
	private static Runnable after;
	private static boolean skipped, must, whole;
	private static java.util.function.IntConsumer during;
	private static int now;

	private Cutscenes() {
	}

	public static boolean isPlaying() {
		return left > 0;
	}

	public static boolean isWatching(ServerPlayer player) {
		return left > 0 && watching.contains(player.getUUID());
	}

	/** The same, but everyone has to see all of it. */
	static void playAll(String id, List<ServerPlayer> players, Vec3 at, float yaw, Runnable next) {
		must = true;
		play(id, players, at, yaw, next);
	}

	/** at is the middle of it and yaw is which way is forward. after runs when it's over, skipped or not. */
	public static void play(String id, List<ServerPlayer> players, Vec3 at, float yaw, Runnable next) {
		Cutscene cutscene = Cutscene.get(id);
		whole = must;
		must = false;
		if (cutscene == null || players.isEmpty()) {
			next.run();
			return;
		}
		stop();
		left = cutscene.ticks;
		skipped = false;
		during = null;
		now = 0;
		after = next;
		for (ServerPlayer player : players) {
			watching.add(player.getUUID());
			Net.tell(player, "cutscene", id + " " + at.x + " " + at.y + " " + at.z + " " + yaw + (whole ? " whole" : ""));
		}
	}

	/** Runs every tick of the one that's playing, with how far it is. For sounds and everything else that belongs to a moment in it. */
	static void during(java.util.function.IntConsumer action) {
		during = action;
	}

	/** Whether the last one ended early, so nobody has to skip five in a row. */
	static boolean wasSkipped() {
		return skipped;
	}

	public static void vote(ServerPlayer player) {
		if (!whole && isWatching(player) && skipping.add(player.getUUID())) {
			tellVotes(player);
		}
	}

	private static void tellVotes(ServerPlayer player) {
		for (ServerPlayer other : player.level().getServer().getPlayerList().getPlayers()) {
			if (watching.contains(other.getUUID())) {
				Net.tell(other, "votes", skipping.size() + " of " + watching.size());
			}
		}
	}

	/** online is everyone still connected, so someone leaving can't hold up the vote. */
	public static void tick(List<ServerPlayer> online) {
		if (left <= 0) {
			return;
		}
		watching.removeIf(id -> online.stream().noneMatch(p -> p.getUUID().equals(id)));
		if (during != null) {
			during.accept(now++);
		}
		boolean everyone = skipping.containsAll(watching) && (!whole || watching.isEmpty());
		if (--left <= 0 || everyone) {
			skipped = everyone && left > 0;
			online.stream().filter(p -> watching.contains(p.getUUID())).forEach(p -> Net.tell(p, "cutscene", ""));
			Runnable next = after;
			stop();
			next.run();
		}
	}

	public static void stop() {
		left = 0;
		after = null;
		during = null;
		watching.clear();
		skipping.clear();
	}
}
