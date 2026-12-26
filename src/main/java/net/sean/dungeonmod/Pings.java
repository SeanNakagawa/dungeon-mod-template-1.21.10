package net.sean.dungeonmod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** One mark for each player that everyone sees through walls. On an enemy it follows it for as long as whoever made it can see it. */
public final class Pings {
	private static final class Ping {
		Vec3 at;
		LivingEntity on;
		int until, hidden;
	}

	private static final Map<UUID, Ping> ALL = new HashMap<>();
	private static final Map<UUID, Integer> LAST = new HashMap<>();
	private static final int BLINK = 6; // ticks out of sight that don't count yet, so a pillar in between doesn't end it
	private static int now;

	private Pings() {
	}

	static void clearAll() {
		ALL.clear();
		LAST.clear();
	}

	/** Where this player's ping is, or null. */
	public static Vec3 where(ServerPlayer player) {
		Ping ping = ALL.get(player.getUUID());
		return ping == null ? null : ping.at;
	}

	public static int count() {
		return ALL.size();
	}

	static void make(ServerPlayer player) {
		if (!Dungeon.isHere(player) || !player.isAlive() || player.isSpectator() || now - LAST.getOrDefault(player.getUUID(), -9999) < Config.get().pings.rest * 20) {
			return;
		}
		LAST.put(player.getUUID(), now);
		double range = Config.get().pings.range;
		Ping ping = new Ping();
		ping.until = now + Config.get().pings.seconds * 20;
		ping.on = Aim.find(player, range, Spell::isTarget, 0.02);
		if (ping.on == null) {
			Vec3 eye = player.getEyePosition();
			BlockHitResult hit = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if (hit.getType() == HitResult.Type.MISS) {
				return;
			}
			ping.at = hit.getLocation();
		} else {
			ping.at = ping.on.position();
		}
		ALL.put(player.getUUID(), ping); // the one before it is gone
		tell(player.level(), player.getUUID(), player.getName().getString(), ping);
		for (ServerPlayer other : player.level().players()) {
			Hero.of(other).sound(SoundEvents.NOTE_BLOCK_BELL.value(), other == player ? 0.8F : 0.6F, ping.on == null ? 1.4F : 0.9F);
		}
	}

	/** who, name, place, entity or -1, ticks left. An empty name takes it away. */
	private static void tell(ServerLevel level, UUID who, String name, Ping ping) {
		String text = ping == null ? who + "||0|0|0|-1|0"
				: who + "|" + name + "|" + ping.at.x + "|" + ping.at.y + "|" + ping.at.z + "|" + (ping.on == null ? -1 : ping.on.getId()) + "|" + (ping.until - now);
		level.players().forEach(player -> Net.tell(player, "ping", text));
	}

	static void remove(ServerLevel level, UUID who) {
		if (ALL.remove(who) != null) {
			tell(level, who, "", null);
		}
	}

	static void tick(ServerLevel level) {
		now++;
		for (UUID who : List.copyOf(ALL.keySet())) {
			Ping ping = ALL.get(who);
			ServerPlayer player = level.getServer().getPlayerList().getPlayer(who);
			boolean gone = player == null || !player.isAlive() || player.level() != level || now >= ping.until;
			if (!gone && ping.on != null) {
				ping.hidden = Aim.sees(player, ping.on) ? 0 : ping.hidden + 1;
				gone = !ping.on.isAlive() || ping.on.isRemoved() || ping.hidden > BLINK;
			}
			if (gone) {
				remove(level, who);
			}
		}
	}
}
