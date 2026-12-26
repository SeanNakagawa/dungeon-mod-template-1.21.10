package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The events themselves. Each one is short on purpose, so it's easy to see what to copy for a new one. */
final class RoomEvents {
	private RoomEvents() {
	}

	/** Waves, each bigger than the last. The next one comes when the last is dead or its time is up. */
	static final class Survival extends RoomEvent {
		private int wave, next;
		private final int waves = config.survivalWaves + (Dungeon.floor() >= 6 ? 1 : 0);

		Survival(Encounter in) {
			super("survival", in);
		}

		@Override
		protected void start() {
			next = 30;
		}

		@Override
		protected void tick() {
			if (wave < waves && (--next <= 0 || wave > 0 && alive() == 0 && next > 30)) {
				if (next > 0) {
					next = 30; // a breath before the next one
					return;
				}
				wave++;
				next = config.survivalSeconds * 20;
				int count = Math.round((2 + wave * 1.5F) * hard());
				for (int i = 0; i < count; i++) {
					Dungeon.send(in.level, in.room, null, wave == waves && i == 0, false);
				}
				in.level.playSound(null, BlockPos.containing(middle()), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 3, 0.8F + wave * 0.15F);
			}
			if (wave == waves && alive() == 0) {
				double fast = waves * config.survivalSeconds * 20.0;
				end(true, 0.6 + 0.4 * Math.max(0, 1 - ticks / fast));
			}
		}

		@Override
		String goal() {
			return wave == 0 ? "Get ready" : "Wave " + wave + " of " + waves + ", " + alive() + " left";
		}

		@Override
		int part() {
			return wave * 100 / waves;
		}
	}

	/** A stone in the middle that enemies go for. The prize depends on how much of it is left. */
	static final class Defend extends RoomEvent {
		private float health = 100;

		Defend(Encounter in) {
			super("defend", in);
		}

		private void stone(boolean there) {
			BlockPos at = BlockPos.containing(middle());
			Block[] blocks = {Blocks.CHISELED_STONE_BRICKS, Blocks.MOSS_BLOCK, Blocks.SEA_LANTERN};
			for (int h = 0; h < 3; h++) {
				in.level.setBlock(at.above(h), there ? blocks[h].defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
			}
		}

		@Override
		protected void start() {
			stone(true);
		}

		@Override
		protected void tick() {
			if (ticks % 90 == 20 && ticks < config.defendSeconds * 20 - 80) {
				for (int i = 0; i < Math.round(2 * hard()); i++) {
					Foe foe = Dungeon.send(in.level, in.room, i % 3 == 2 ? Archetype.RANGER : null, false, true);
					foe.siege = middle();
				}
			}
			if (ticks % 20 == 0) {
				int near = 0;
				for (Mob mob : Dungeon.mobsOf(in.room.id)) {
					if (mob.position().distanceTo(middle()) < 3.4) {
						near++;
						mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
					}
				}
				if (near > 0) {
					health -= Math.min(12, near * 2.5F);
					in.level.playSound(null, BlockPos.containing(middle()), SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.5F, 0.6F);
					in.level.sendParticles(ParticleTypes.CRIT, middle().x, middle().y + 1.5, middle().z, 10, 0.6, 0.8, 0.6, 0.1);
				}
			}
			if (health <= 0) {
				in.level.playSound(null, BlockPos.containing(middle()), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 3, 0.5F);
				stone(false);
				Dungeon.dismiss(in.room.id);
				end(false, 0);
			} else if (ticks >= config.defendSeconds * 20) {
				stone(false);
				Dungeon.dismiss(in.room.id);
				end(true, 0.4 + 0.6 * health / 100);
			}
		}

		@Override
		String goal() {
			return "Hold on for " + Math.max(0, config.defendSeconds - ticks / 20) + "s, " + Math.max(0, Math.round(health)) + "% left";
		}

		@Override
		int part() {
			return Math.max(0, Math.round(health));
		}
	}

	/** Portals with health of their own. One of them is armored. */
	static final class Portals extends RoomEvent {
		private final List<Mob> portals = new ArrayList<>();
		private final java.util.Map<Mob, Vec3> spots = new java.util.HashMap<>();

		Portals(Encounter in) {
			super("portals", in);
		}

		@Override
		protected void start() {
			for (int i = 0; i < config.portals; i++) {
				Mob portal = Dungeon.portal(in.level, in.room, i == 0);
				portals.add(portal);
				spots.put(portal, portal.position());
			}
		}

		@Override
		protected void tick() {
			for (Mob portal : List.copyOf(portals)) {
				if (!portal.isAlive()) {
					portals.remove(portal);
					in.level.sendParticles(ParticleTypes.EXPLOSION, portal.getX(), portal.getY() + 0.5, portal.getZ(), 6, 0.6, 0.6, 0.6, 0);
					in.level.playSound(null, portal.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 1, 2);
					continue;
				}
				if (portal.position().distanceTo(spots.get(portal)) > 0.2) { // whatever happens, they stay in the room
					Vec3 spot = spots.get(portal);
					portal.setPos(spot.x, spot.y, spot.z);
				}
				if (ticks % 3 == 0) {
					double turn = ticks * 0.25;
					in.level.sendParticles(ParticleTypes.WITCH, portal.getX() + Math.cos(turn) * 1.2, portal.getY() + 0.9 + Math.sin(turn * 0.7) * 0.7, portal.getZ() + Math.sin(turn) * 1.2, 2, 0.05, 0.05, 0.05, 0);
				}
				in.level.sendParticles(ParticleTypes.PORTAL, portal.getX(), portal.getY() + 0.8, portal.getZ(), 4, 0.4, 0.6, 0.4, 0.3);
				if ((ticks + portal.getId() * 13) % 110 == 40 && alive() < 4 * portals.size() + 3) {
					Foe foe = Dungeon.send(in.level, in.room, null, false, true);
					foe.mob.snapTo(portal.getX(), portal.getY(), portal.getZ(), 0, 0);
				}
			}
			if (portals.isEmpty() && alive() == 0) {
				end(true, 0.55 + 0.45 * Math.max(0, 1 - ticks / 1400.0));
			}
		}

		@Override
		String goal() {
			return portals.isEmpty() ? "Finish off the rest" : portals.size() + (portals.size() == 1 ? " portal left" : " portals left");
		}

		@Override
		int part() {
			return 100 - portals.size() * 100 / Math.max(1, config.portals);
		}
	}

	/** So many kills in so much time. */
	static final class Timed extends RoomEvent {
		private int wanted, sent;

		Timed(Encounter in) {
			super("timed", in);
		}

		private int done() {
			return sent - alive();
		}

		@Override
		protected void start() {
			wanted = Math.round(9 * hard());
		}

		@Override
		protected void tick() {
			while (sent < wanted && alive() < 6 && ticks % 6 == 0) {
				Dungeon.send(in.level, in.room, null, false, false);
				sent++;
				if (alive() >= 6 || ticks > 40) {
					break;
				}
			}
			int limit = config.timedSeconds * 20;
			if (sent >= wanted && alive() == 0) {
				end(true, 0.5 + 0.5 * Math.max(0, 1 - ticks / (limit * 0.9)) + 0.1);
			} else if (ticks >= limit) {
				Dungeon.dismiss(in.room.id);
				end(false, 0);
			}
		}

		@Override
		String goal() {
			return done() + " of " + wanted + ", " + Math.max(0, config.timedSeconds - ticks / 20) + "s left";
		}

		@Override
		int part() {
			return wanted == 0 ? 0 : done() * 100 / wanted;
		}
	}

	/** A few strong ones. */
	static final class Elites extends RoomEvent {
		Elites(Encounter in) {
			super("elites", in);
		}

		@Override
		protected void start() {
			for (int i = 0; i < Math.max(2, Math.round(2 * hard())); i++) {
				Dungeon.send(in.level, in.room, i == 0 ? Archetype.BRUISER : null, true, false);
			}
			Dungeon.send(in.level, in.room, Archetype.SUPPORT, false, false);
		}

		@Override
		protected void tick() {
			if (alive() == 0) {
				end(true, 0.9);
			}
		}

		@Override
		String goal() {
			return alive() + " left";
		}
	}

	/** Very rare: two minibosses at once. */
	static final class Rivals extends RoomEvent {
		Rivals(Encounter in) {
			super("rivals", in);
		}

		@Override
		protected void start() {
			for (int side : new int[] {-4, 4}) {
				Foe.of(Dungeon.miniboss(in.level, in.room, middle().add(side, 0, 0), Dungeon.fighters(in.level).size())).wake();
			}
		}

		@Override
		protected void tick() {
			if (alive() == 0) {
				end(true, 1);
			}
		}

		@Override
		String goal() {
			return alive() + " left";
		}
	}

	/** Optional: touching the sealed chest calls its guardians, and beating them opens it. */
	static final class Treasure extends RoomEvent {
		private BlockPos chest;

		Treasure(Encounter in) {
			super("treasure", in);
			chest = BlockPos.containing(middle().add(0, 0, -5));
			in.level.setBlock(chest, Blocks.ENDER_CHEST.defaultBlockState(), 2);
		}

		@Override
		boolean click(ServerPlayer player, BlockPos pos) {
			if (!pos.equals(chest)) {
				return false;
			}
			if (!running && !over) {
				begin();
			} else if (running) {
				player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Its guardians are still standing"));
			}
			return true;
		}

		@Override
		protected void start() {
			for (int i = 0; i < Math.round(3 * hard()); i++) {
				Dungeon.send(in.level, in.room, null, i == 0, false);
			}
		}

		@Override
		protected void tick() {
			in.level.sendParticles(ParticleTypes.ENCHANT, chest.getX() + 0.5, chest.getY() + 1, chest.getZ() + 0.5, 2, 0.4, 0.4, 0.4, 0.2);
			if (ticks > 20 && alive() == 0) {
				in.level.setBlock(chest, Blocks.AIR.defaultBlockState(), 2);
				Dungeon.treasure(in.level, Vec3.atBottomCenterOf(chest).add(0, 0.6, 0), 90, 1, Rarity.RARE);
				end(true, 0.5);
			}
		}

		@Override
		String goal() {
			return "Beat the guardians, " + alive() + " left";
		}
	}

	/** Optional: hold a circle for a while. Too long outside it and it's over. */
	static final class Trial extends RoomEvent {
		private static final double RADIUS = 6;
		private final BlockPos stone;
		private int outside;

		Trial(Encounter in) {
			super("shrine", in);
			stone = BlockPos.containing(middle());
			in.level.setBlock(stone, Blocks.LODESTONE.defaultBlockState(), 2);
		}

		@Override
		boolean click(ServerPlayer player, BlockPos pos) {
			if (!pos.equals(stone)) {
				return false;
			}
			begin();
			return true;
		}

		@Override
		protected void start() {
		}

		@Override
		protected void tick() {
			if (ticks % 20 == 1) {
				Net.mark(in.level, Area.circle(middle().x, middle().z, RADIUS), middle().y, 21, Net.STAND, false);
			}
			if (ticks % 80 == 30 && ticks < config.shrineSeconds * 20 - 60) {
				for (int i = 0; i < Math.round(2 * hard()); i++) {
					Dungeon.send(in.level, in.room, null, ticks > config.shrineSeconds * 12 && i == 0, true);
				}
			}
			boolean held = in.inside().stream().anyMatch(player -> player.position().distanceTo(middle()) < RADIUS);
			outside = held ? Math.max(0, outside - 1) : outside + 1;
			if (outside > 80) {
				finish(false);
			} else if (ticks >= config.shrineSeconds * 20) {
				finish(true);
			}
		}

		private void finish(boolean won) {
			Dungeon.dismiss(in.room.id);
			in.level.setBlock(stone, Blocks.AIR.defaultBlockState(), 2);
			end(won, 0);
			if (won) {
				Dungeon.reward(in.level, middle().add(-2, 0, 0), true);
				Dungeon.reward(in.level, middle().add(2, 0, 0), true);
			}
		}

		@Override
		String goal() {
			return outside > 0 ? "Get back in the circle" : "Hold the circle, " + Math.max(0, config.shrineSeconds - ticks / 20) + "s";
		}

		@Override
		int part() {
			return Math.min(100, ticks * 5 / Math.max(1, config.shrineSeconds));
		}
	}
}
