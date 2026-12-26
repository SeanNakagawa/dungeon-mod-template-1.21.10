package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Down but not out. With a teammate still up, a player who runs out of health crawls for 30 seconds. A teammate who holds
 * left click on them for 4.5 seconds gets them back up. Otherwise they're out, and watch the rest of the run.
 */
public final class Downed {
	public static final int TICKS = 30 * 20, REVIVE_TICKS = 90;
	private static final double REACH = 3.2;
	private static final int GRACE = 5; // ticks without a click before a revive starts over

	/** Every player's game knows who's down, since it changes how they lie and move. */
	private static final AttachmentType<Boolean> DOWN = AttachmentRegistry.create(DungeonMod.id("down"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	private static final class State {
		int left = TICKS, progress, lastClick = -99;
		ServerPlayer helper;
	}

	private static final Map<UUID, State> ALL = new HashMap<>();
	private static int now;

	private Downed() {
	}

	public static void register() {
		// Loads the class, which registers the attachment.
	}

	public static boolean is(Player player) {
		return player.getAttachedOrElse(DOWN, false);
	}

	static void fall(ServerPlayer player) {
		ALL.put(player.getUUID(), new State());
		Run.fell(player);
		player.setAttached(DOWN, true);
		player.setHealth(player.getMaxHealth() * 0.3F);
		Hero hero = Hero.of(player);
		hero.fall();
		hero.sound(SoundEvents.WARDEN_HEARTBEAT, 2, 0.7F);
	}

	/** Seconds until they're out, or 0. */
	static int left(ServerPlayer player) {
		State state = ALL.get(player.getUUID());
		return state == null ? 0 : Math.max(1, (state.left + 19) / 20);
	}

	/** How far along getting up they are, in percent. */
	static int revive(ServerPlayer player) {
		State state = ALL.get(player.getUUID());
		return state == null ? 0 : state.progress * 100 / REVIVE_TICKS;
	}

	static void stand(ServerPlayer player) {
		ALL.remove(player.getUUID());
		if (is(player)) {
			player.removeAttached(DOWN);
		}
	}

	public static void clearAll() {
		ALL.clear();
	}

	/** Someone's holding left click. Returns true if it's on a teammate who needs it. */
	static boolean help(ServerPlayer player) {
		for (ServerPlayer other : player.level().players()) {
			State state = ALL.get(other.getUUID());
			if (state == null || other == player || other.distanceTo(player) > REACH) {
				continue;
			}
			Vec3 to = other.position().add(0, 0.4, 0).subtract(player.getEyePosition());
			// Roughly looking at them, or standing right over them.
			if (player.getLookAngle().dot(to.normalize()) > 0.55 || Math.hypot(to.x, to.z) < 1.3) {
				state.lastClick = now;
				state.helper = player;
				return true;
			}
		}
		return false;
	}

	/** Returns everyone whose time ran out. */
	static List<ServerPlayer> tick(List<ServerPlayer> fighters) {
		now++;
		List<ServerPlayer> out = new ArrayList<>();
		for (ServerPlayer player : fighters) {
			State state = ALL.get(player.getUUID());
			if (state == null) {
				continue;
			}
			boolean helped = now - state.lastClick <= GRACE && state.helper != null && !is(state.helper) && state.helper.distanceTo(player) < REACH + 1;
			if (helped) {
				state.progress++;
				if (state.progress % 6 == 0) {
					player.level().sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 0.6, player.getZ(), 1, 0.3, 0.1, 0.3, 0);
					Hero.of(player).sound(SoundEvents.NOTE_BLOCK_HARP.value(), 0.5F, 0.7F + state.progress / (float) REVIVE_TICKS);
				}
				if (state.progress >= REVIVE_TICKS) {
					Run.revived(state.helper);
					stand(player);
					player.setHealth(player.getMaxHealth() * 0.4F);
					Hero.of(player).safeFor(40);
					Hero.of(player).sound(SoundEvents.PLAYER_LEVELUP, 0.8F, 1.4F);
					Spell.ripple(player.level(), player.position(), 2.5, 0x7BE07A);
				}
				continue; // the clock waits while someone's helping
			}
			state.progress = 0;
			if (state.left % 20 == 0) {
				player.level().sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 0.4, player.getZ(), 2, 0.3, 0.1, 0.3, 0.05);
			}
			if (--state.left <= 0) {
				out.add(player);
			}
		}
		return out;
	}

	/** DOWN is seconds left, and REVIVE is how far along the revive is, for both players in it. */
	static void fillStatus(ServerPlayer player, Integer[] values) {
		State mine = ALL.get(player.getUUID());
		if (mine != null) {
			values[Net.Field.DOWN.ordinal()] = Math.max(1, (mine.left + 19) / 20);
			values[Net.Field.REVIVE.ordinal()] = mine.progress * 100 / REVIVE_TICKS;
			return;
		}
		for (State state : ALL.values()) {
			if (state.helper == player && now - state.lastClick <= GRACE) {
				values[Net.Field.REVIVE.ordinal()] = Math.max(1, state.progress * 100 / REVIVE_TICKS);
			}
		}
	}
}
