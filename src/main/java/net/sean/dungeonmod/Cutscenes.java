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

	private Cutscenes() {
	}

	public static boolean isPlaying() {
		return left > 0;
	}

	public static boolean isWatching(ServerPlayer player) {
		return left > 0 && watching.contains(player.getUUID());
	}

	/** at is the middle of it and yaw is which way is forward. after runs when it's over, skipped or not. */
	public static void play(String id, List<ServerPlayer> players, Vec3 at, float yaw, Runnable next) {
		Cutscene cutscene = Cutscene.get(id);
		if (cutscene == null || players.isEmpty()) {
			next.run();
			return;
		}
		stop();
		left = cutscene.ticks;
		after = next;
		for (ServerPlayer player : players) {
			watching.add(player.getUUID());
			Net.tell(player, "cutscene", id + " " + at.x + " " + at.y + " " + at.z + " " + yaw);
		}
	}

	public static void vote(ServerPlayer player) {
		if (isWatching(player) && skipping.add(player.getUUID())) {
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
		if (--left <= 0 || skipping.containsAll(watching)) {
			online.stream().filter(p -> watching.contains(p.getUUID())).forEach(p -> Net.tell(p, "cutscene", ""));
			Runnable next = after;
			stop();
			next.run();
		}
	}

	public static void stop() {
		left = 0;
		after = null;
		watching.clear();
		skipping.clear();
	}
}
