package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The fights. Phases, how long windows stay open and how often things happen are the numbers at the top of each one. */
final class BossFights {
	private static final Vec3 MIDDLE = Rooms.ARENA;

	private BossFights() {
	}

	private static void spark(BossFight fight, Vec3 at, int color, int count, double wide) {
		fight.level.sendParticles(new DustParticleOptions(color, 1.8F), at.x, at.y, at.z, count, wide, wide, wide, 0);
	}

	/** Floors without a boss of their own: a bit of every attack there is. */
	static final class Warden extends BossFight {
		@Override
		protected void start() {
			Mob mob = body(EntityTypes.HUSK, MIDDLE, 1, 2.4, 0.27, ItemStack.EMPTY);
			int purple = 0xB06CFF;
			Brain.of(mob).phase(1, Attacks.slam(24, 5, 40), Attacks.charge(22, 3.2, 14, 35), Attacks.swipe(16, 110, 7, 30))
					.phase(0.5, Attacks.slam(18, 5.5, 40).weight(0.7), Attacks.charge(16, 3.2, 16, 35), Attacks.shockwave(22, 3, 3.5, 35),
							Attacks.barrage(4, 14, 2.6, 30, purple), Attacks.volley(18, 12, 360, 3, 20, purple), Attacks.summon(3))
					.onPhase(phase -> say("Enraged", "More of everything"));
		}

		@Override
		protected void tick() {
			chase(main(), 2.5);
		}
	}

	/** Floor 2. Only a sword, and a lot of it. After his big combo he's winded, and that's when to hit him. */
	static final class Unburied extends BossFight {
		private static final int WINDED = 50;
		private int winded;

		@Override
		protected void start() {
			Mob mob = body(EntityTypes.WITHER_SKELETON, MIDDLE, 0.95, 1.9, 0.29, new ItemStack(ModItems.UNBURIED_GREATSWORD));
			mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
			mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.CHAINMAIL_LEGGINGS));
			Brain.of(mob).pause(20)
					.phase(1, Attacks.swipe(18, 120, 6.5, 30).weight(1.5), Attacks.charge(20, 2.6, 14, 34).every(80), Attacks.slam(24, 4.2, 40).every(70), combo(3).every(180))
					.phase(0.5, Attacks.swipe(14, 130, 7, 30), Attacks.charge(15, 2.6, 16, 34).every(50), Attacks.lunge(14, 11, 28).every(60), Attacks.shockwave(20, 2, 3.5, 32).every(120), combo(5).every(150))
					.onPhase(phase -> {
						Brain.of(mob).pause(12);
						say("He's done holding back", "Faster, and longer combos");
					});
		}

		/** Swing after swing, each one with its own warning, and then he has to catch his breath. */
		private Attack combo(int swings) {
			return new Attack("combo", 10, swings * 15, 30).range(0, 10).onActive((brain, tick) -> {
				if (tick % 15 == 0) {
					brain.face();
					Vec3 way = brain.ahead();
					brain.mob.setDeltaMovement(way.x * 0.5, 0, way.z * 0.5);
					brain.mob.needsSync = true;
					brain.aim = Area.cone(brain.mob.getX() + way.x, brain.mob.getZ() + way.z, brain.yaw, 100, 6);
					brain.mark(brain.aim, 12, 0xFF3B30);
				} else if (tick % 15 == 12) {
					brain.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
					brain.hit(brain.aim, 24, 0.4);
					brain.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
				}
				if (tick == swings * 15 - 1) {
					winded = WINDED;
					Status.put(brain.mob, Status.EXPOSED, WINDED, 1, 0, null);
				}
			});
		}

		@Override
		protected void tick() {
			if (winded > 0) {
				winded--;
				main().getNavigation().stop();
				if (winded % 6 == 0) {
					level.sendParticles(ParticleTypes.SPLASH, main().getX(), main().getEyeY(), main().getZ(), 5, 0.4, 0.2, 0.4, 0);
				}
			} else {
				chase(main(), 3);
			}
		}

		@Override
		protected String hint() {
			return winded > 0 ? "He's winded. Hit him now" : "Dodge the combo, then strike";
		}
	}

	/** Floor 4. A tree that can't move and can't be hurt, except when its heart opens. */
	static final class OldRoot extends BossFight {
		private static final int CLOSED = 340, OPEN = 170;
		private int clock = CLOSED;
		private boolean open;

		@Override
		protected void start() {
			Mob mob = body(EntityTypes.CREAKING, MIDDLE, 0.7, 3.1, 0, ItemStack.EMPTY);
			int green = 0x7BE07A;
			Brain.of(mob).seal(true).pause(24)
					.phase(1, Attacks.barrage(4, 16, 2.6, 28, green), roots(3), Attacks.volley(20, 10, 360, 3, 18, green), Attacks.summon(3).every(260))
					.phase(0.5, Attacks.barrage(6, 12, 2.8, 28, green), roots(5), Attacks.volley(16, 14, 360, 4, 18, green), Attacks.shockwave(24, 4, 3.6, 30).every(160), Attacks.summon(4).every(240))
					.onPhase(phase -> say("The roots wake up", "The floor is moving"));
			// A crown up to the ceiling, until there's a real model.
			for (int h = 10; h <= 13; h++) {
				for (int x = -5; x <= 5; x++) {
					for (int z = -5; z <= 5; z++) {
						double far = Math.hypot(x, z);
						BlockPos pos = BlockPos.containing(MIDDLE.x + x, Places.FLOOR + h - 1, MIDDLE.z + z);
						if (far < 1.6) {
							level.setBlock(pos, Blocks.MANGROVE_ROOTS.defaultBlockState(), 2 | 16);
						} else if (h > 10 && far < 5.4 && (x * 7 + z * 13 + h * 5) % 4 != 0) {
							level.setBlock(pos, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.PERSISTENT, true), 2 | 16);
						}
					}
				}
			}
			// Roots around its foot, so it looks like it grew there.
			for (int i = 0; i < 26; i++) {
				double turn = i * 2.4, far = 2 + i % 5;
				BlockPos pos = BlockPos.containing(MIDDLE.add(Math.cos(turn) * far, 0, Math.sin(turn) * far));
				level.setBlock(pos.below(), i % 2 == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState(), 2);
			}
		}

		/** Lines from the trunk toward players, one after another. */
		private static Attack roots(int many) {
			return new Attack("roots", 8, many * 14 + 18, 14).onActive((brain, tick) -> {
				if (tick % 14 != 0 || tick / 14 >= many || brain.players().isEmpty()) {
					return;
				}
				ServerPlayer target = brain.players().get(tick / 14 % brain.players().size());
				float yaw = (float) Math.toDegrees(Math.atan2(-(target.getX() - brain.mob.getX()), target.getZ() - brain.mob.getZ()));
				Area lane = Area.lane(brain.mob.getX(), brain.mob.getZ(), yaw, 2.6, 24);
				brain.mark(lane, 18, 0x7BE07A);
				brain.after(18, () -> {
					brain.hit(lane, 26, 0.2);
					brain.inside(lane).forEach(player -> Status.put(player, Status.ROOT, 20, 1, 0, null));
					double rad = Math.toRadians(yaw);
					for (double far = 2; far < 24; far += 1.2) {
						brain.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), brain.mob.getX() - Math.sin(rad) * far, brain.y() + 0.4, brain.mob.getZ() + Math.cos(rad) * far, 6, 0.5, 0.5, 0.5, 0.05);
					}
					brain.sound(SoundEvents.CREAKING_ATTACK, 2, 0.6F);
				});
			});
		}

		@Override
		protected void tick() {
			Mob mob = main();
			mob.snapTo(MIDDLE.x, mob.getY(), MIDDLE.z, mob.getYRot(), mob.getXRot());
			Brain brain = Brain.of(mob);
			if (--clock <= 0) {
				open = !open;
				clock = open ? OPEN : CLOSED;
				brain.seal(!open).halt(open);
				mob.setGlowingTag(open);
				if (open) {
					say("Its heart is open", "Hurt it while you can");
					level.playSound(null, mob.blockPosition(), SoundEvents.CREAKING_HEART_HURT, SoundSource.HOSTILE, 3, 0.6F);
				} else {
					Spell.ripple(level, MIDDLE, 7, boss.color());
					players().stream().filter(player -> player.distanceTo(mob) < 8).forEach(player -> Hero.of(player).push(Spell.away(MIDDLE, player).scale(1.2).add(0, 0.4, 0)));
				}
			}
			if (open) {
				spark(this, MIDDLE.add(0, 3.5, 0), 0xFFB43C, 6, 0.5);
			}
		}

		@Override
		protected String hint() {
			return open ? "Its heart is open for " + (clock + 19) / 20 + "s" : "Survive. Its heart opens in " + (clock + 19) / 20 + "s";
		}
	}

	/** Floor 6. Nothing touches her until enough of the four chain stones are awake at once. */
	static final class Widow extends BossFight {
		private static final int STAYS = 280, BOUND = 190;
		private final Map<BlockPos, Integer> stones = new HashMap<>(); // ticks left awake, or 0
		private int bound, snuffing = 200;

		private int needed() {
			return Math.min(4, 1 + Math.max(1, players().size()));
		}

		private int awake() {
			return (int) stones.values().stream().filter(left -> left > 0).count();
		}

		@Override
		protected void start() {
			Mob mob = body(EntityTypes.VEX, MIDDLE.add(0, 2, 0), 0.75, 3.2, 0.3, ItemStack.EMPTY);
			int pale = 0x9FE8E0;
			Brain.of(mob).seal(true).pause(30)
					.phase(1, Attacks.volley(20, 5, 50, 3, 20, pale), Attacks.barrage(3, 18, 2.6, 26, pale), Attacks.summon(2).every(280))
					.phase(0.5, Attacks.volley(16, 14, 360, 3, 20, pale), Attacks.barrage(5, 14, 2.8, 26, pale), Attacks.volley(16, 7, 70, 4, 20, pale), Attacks.summon(3).every(260))
					.onPhase(phase -> say("She remembers you", "Her voice is everywhere"));
			for (int i = 0; i < 4; i++) {
				double turn = Math.PI / 4 + i * Math.PI / 2;
				BlockPos pos = BlockPos.containing(MIDDLE.add(Math.cos(turn) * 14, 0, Math.sin(turn) * 14));
				level.setBlock(pos, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2);
				level.setBlock(pos.above(), Blocks.LODESTONE.defaultBlockState(), 2);
				stones.put(pos.above(), 0);
			}
		}

		@Override
		boolean click(ServerPlayer player, BlockPos pos) {
			if (!stones.containsKey(pos)) {
				return false;
			}
			if (bound > 0 || stones.get(pos) > 0) {
				return true;
			}
			stones.put(pos, STAYS);
			light(pos, true);
			if (awake() < needed()) {
				say(awake() + " of " + needed() + " chains", "Light " + (needed() - awake()) + " more before this one goes dark");
			}
			level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 2, 0.6F + awake() * 0.15F);
			level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1, 1.2F);
			if (awake() >= needed()) {
				bind();
			}
			return true;
		}

		/** Lit stones glow, so there's no wondering which ones are left. */
		private void light(BlockPos pos, boolean on) {
			level.setBlock(pos, (on ? Blocks.SEA_LANTERN : Blocks.LODESTONE).defaultBlockState(), 2);
		}

		private void bind() {
			bound = BOUND;
			Mob mob = main();
			mob.setPos(MIDDLE.x, MIDDLE.y + 0.4, MIDDLE.z);
			Brain.of(mob).seal(false).halt(true);
			say("The chains hold her", "She can be hurt now");
			level.playSound(null, mob.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1, 0.6F);
			level.playSound(null, mob.blockPosition(), SoundEvents.VEX_HURT, SoundSource.HOSTILE, 3, 0.4F);
		}

		@Override
		protected void tick() {
			Mob mob = main();
			if (ticks == 20) {
				say("Nothing can hurt her yet", "Right click " + needed() + " of the stones under the gold lights to chain her down");
			}
			for (Map.Entry<BlockPos, Integer> stone : stones.entrySet()) {
				Vec3 at = Vec3.atCenterOf(stone.getKey());
				boolean on = stone.getValue() > 0;
				if (bound <= 0 && ticks % 10 == 0) {
					// A tall light over every stone, gold for the ones that still need a click, and a loose chain to her from each lit one.
					int key = 80000 + stone.getKey().hashCode() % 9999;
					Net.line(level, key, at.add(0, 0.6, 0), at.add(0, 9, 0), on ? 0.1 : 0.2, on ? 0xB09FE8E0 : 0xD0FFD35C, 12);
				}
				if (bound <= 0 && on && ticks % 2 == 0) {
					Net.line(level, 90000 + stone.getKey().hashCode() % 9999, at, at.lerp(mob.getBoundingBox().getCenter(), 0.75), 0.06, 0xA0B9BECC, 3);
				}
				if (ticks % 5 == 0) {
					spark(this, at.add(0, 0.6, 0), on ? boss.color() : 0x5A5A66, on ? 5 : 1, 0.25);
				}
				if (bound > 0 && on && ticks % 4 == 0) {
					Net.line(level, 90000 + stone.getKey().hashCode() % 9999, at, mob.getBoundingBox().getCenter(), 0.12, 0xFFB9BECC, 6);
				}
				if (bound <= 0 && on) {
					stone.setValue(stone.getValue() - 1);
					if (stone.getValue() == 0) {
						light(stone.getKey(), false);
						level.playSound(null, stone.getKey(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 3, 0.8F);
					}
				}
			}
			if (bound > 0) {
				mob.setDeltaMovement(Vec3.ZERO);
				mob.setPos(MIDDLE.x, MIDDLE.y + 0.4, MIDDLE.z);
				if (--bound <= 0) {
					stones.replaceAll((pos, left) -> 0);
					stones.keySet().forEach(pos -> light(pos, false));
					Brain.of(mob).seal(true).halt(false);
					say("The chains break", "Light the stones again: right click " + needed() + " of them");
					level.playSound(null, mob.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 3, 0.7F);
				}
				return;
			}
			// She drifts around the room, slower while she's doing something.
			double turn = ticks * 0.018;
			Vec3 spot = MIDDLE.add(Math.cos(turn) * 7, 2 + Math.sin(ticks * 0.05) * 0.6, Math.sin(turn) * 7);
			Vec3 way = spot.subtract(mob.position()).scale(Brain.of(mob).isAttacking() ? 0.03 : 0.08);
			mob.setPos(mob.position().add(way));
			mob.setDeltaMovement(Vec3.ZERO);
			mob.needsSync = true;
			if (ticks % 6 == 0) {
				Brain.of(mob).face();
				level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 0.5, mob.getZ(), 3, 0.5, 0.8, 0.5, 0.01);
			}
			// And she puts out a stone nobody is standing by.
			if (--snuffing <= 0) {
				snuffing = 220;
				stones.entrySet().stream().filter(stone -> stone.getValue() > 40).findAny().ifPresent(stone -> {
					BlockPos pos = stone.getKey();
					Net.mark(level, Area.circle(pos.getX() + 0.5, pos.getZ() + 0.5, 3), Places.FLOOR, 50, Net.STAND, true);
					say("Guard the stone", "Stand in the gold ring or she puts it out");
					level.playSound(null, pos, SoundEvents.VEX_CHARGE, SoundSource.HOSTILE, 3, 0.5F);
					Brain.of(mob).after(50, () -> {
						boolean kept = players().stream().anyMatch(player -> player.position().distanceTo(Vec3.atBottomCenterOf(pos)) < 4);
						if (!kept && bound <= 0) {
							stones.put(pos, 0);
							light(pos, false);
							level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 3, 0.6F);
						}
					});
				});
			}
		}

		@Override
		protected String hint() {
			return bound > 0 ? "Chained! Hit her now, " + (bound + 19) / 20 + "s left" : awake() == 0 ? "Right click " + needed() + " glowing stones to chain her down"
					: awake() + " of " + needed() + " lit. The next goes dark in " + (stones.values().stream().filter(left -> left > 0).mapToInt(left -> left).min().orElse(0) + 19) / 20 + "s";
		}
	}

	/** Floor 8, a stand-in until there's a design for it: two at once, and one always gets the other back up. */
	static final class Twins extends BossFight {
		private static final int DIGS = 200;
		private final Map<Mob, Integer> buried = new HashMap<>();
		private boolean over;

		@Override
		protected void start() {
			Mob one = body(EntityTypes.HUSK, MIDDLE.add(-4, 0, 0), 0.55, 2, 0.28, new ItemStack(Items.IRON_SHOVEL));
			Mob two = body(EntityTypes.STRAY, MIDDLE.add(4, 0, 0), 0.55, 1.9, 0.25, ItemStack.EMPTY);
			Brain.of(one).phase(1, Attacks.slam(22, 4, 34), Attacks.swipe(16, 120, 6, 28), Attacks.charge(20, 2.6, 13, 30).every(90))
					.phase(0.5, Attacks.slam(16, 4.6, 34), Attacks.swipe(13, 130, 6.5, 28), Attacks.charge(15, 2.6, 15, 30).every(60), Attacks.shockwave(20, 2, 3.4, 28).every(140));
			Brain.of(two).phase(1, Attacks.volley(18, 5, 45, 2, 20, 0xFFB43C), Attacks.barrage(3, 16, 2.4, 24, 0xFFB43C), Attacks.snipe(26, 30, 0xFFB43C))
					.phase(0.5, Attacks.volley(14, 7, 60, 3, 20, 0xFFB43C), Attacks.barrage(4, 13, 2.6, 24, 0xFFB43C), Attacks.snipe(20, 30, 0xFFB43C));
		}

		@Override
		boolean refuseDeath(Mob mob) {
			if (!bodies.contains(mob) || over) {
				return false;
			}
			if (!buried.isEmpty() && !buried.containsKey(mob)) { // the other one is down too, so this is it
				over = true;
				buried.keySet().forEach(other -> other.discard());
				return false;
			}
			mob.setHealth(1);
			buried.put(mob, DIGS);
			Brain.of(mob).seal(true).halt(true);
			mob.setPose(net.minecraft.world.entity.Pose.SLEEPING);
			say("One is down", "Finish the other before he digs him out");
			return true;
		}

		@Override
		protected void tick() {
			for (Mob mob : List.copyOf(bodies)) {
				if (!buried.containsKey(mob)) {
					chase(mob, mob == main() ? 2.5 : 9);
					continue;
				}
				mob.getNavigation().stop();
				int left = buried.merge(mob, -1, Integer::sum);
				if (left % 10 == 0) {
					level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), mob.getX(), mob.getY() + 0.3, mob.getZ(), 12, 0.7, 0.2, 0.7, 0.05);
				}
				if (left <= 0) {
					buried.remove(mob);
					mob.setPose(net.minecraft.world.entity.Pose.STANDING);
					mob.setHealth(mob.getMaxHealth() * 0.4F);
					Brain.of(mob).seal(false).halt(false);
					say("He's back", "Bring them both down together");
				}
			}
		}

		@Override
		boolean isLast(Mob mob) {
			return over && bodies.contains(mob);
		}

		@Override
		protected List<Double> marks() {
			return List.of();
		}

		@Override
		protected String hint() {
			return buried.isEmpty() ? "Bring them down close together" : "The other one digs him out in " + (buried.values().iterator().next() + 19) / 20 + "s";
		}
	}

	/** Floor 10. High up he can't be reached, and everything in the room is his. When he comes down, so can his health. */
	static final class Magister extends BossFight {
		private static final int ABOVE = 460, BELOW = 260;
		private static final Vec3 STAGE = MIDDLE.add(0, 6, 17);
		private boolean down;
		private int clock = ABOVE;
		private final List<Vec3> pools = new ArrayList<>();

		@Override
		protected void start() {
			BlockPos base = BlockPos.containing(STAGE);
			for (int x = -4; x <= 4; x++) {
				for (int z = -3; z <= 3; z++) {
					if (Math.hypot(x, z * 1.3) > 4.6) {
						continue;
					}
					for (int h = 1; h <= 6; h++) {
						boolean top = h == 1;
						level.setBlock(base.offset(x, -h, z), (top ? (x + z) % 2 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.CRYING_OBSIDIAN : Math.abs(x) == 4 || Math.abs(z) == 3 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState(), 2);
					}
				}
			}
			body(EntityTypes.EVOKER, STAGE, 1.05, 1.7, 0.27, ItemStack.EMPTY);
			above();
		}

		private void above() {
			int violet = 0x9B7BFF;
			boolean late = main().getHealth() < main().getMaxHealth() * 0.5F;
			Brain.of(main()).seal(true).pause(late ? 16 : 26).only(1, Attacks.barrage(late ? 6 : 4, 14, 2.8, 28, violet), Attacks.volley(20, late ? 9 : 6, 70, 3, 22, violet), pool(late ? 4 : 2).every(120), Attacks.summon(late ? 4 : 3).every(200));
		}

		private void below() {
			int violet = 0x9B7BFF;
			boolean late = main().getHealth() < main().getMaxHealth() * 0.5F;
			Brain.of(main()).seal(false).pause(late ? 14 : 22).only(1, Attacks.swipe(18, 130, 6, 30), Attacks.shockwave(24, late ? 4 : 3, 3.4, 32), Attacks.slam(22, 5, 36), Attacks.volley(18, 14, 360, late ? 4 : 2, 20, violet));
		}

		/** Leaves something on the floor you don't want to stand in. */
		private Attack pool(int many) {
			return new Attack("pools", 24, 4, 16).onWarn(brain -> {
				pools.clear();
				for (int i = 0; i < many; i++) {
					ServerPlayer near = brain.players().isEmpty() ? null : brain.players().get(i % brain.players().size());
					Vec3 at = near == null ? MIDDLE : near.position().add(brain.mob.getRandom().nextGaussian() * 3 * Math.min(1, i), 0, brain.mob.getRandom().nextGaussian() * 3 * Math.min(1, i));
					pools.add(new Vec3(at.x, Places.FLOOR, at.z));
					Net.mark(level, Area.circle(at.x, at.z, 3), Places.FLOOR, 24, Net.HARM, true);
				}
			}).onStrike(brain -> {
				for (Vec3 pool : List.copyOf(pools)) {
					Area area = Area.circle(pool.x, pool.z, 3);
					Net.mark(level, area, Places.FLOOR, 140, Net.HARM, false);
					for (int pulse = 0; pulse < 14; pulse++) {
						brain.after(pulse * 10, () -> {
							spark(this, pool.add(0, 0.3, 0), 0x5A2A8A, 6, 1);
							for (ServerPlayer player : players()) {
								if (area.contains(player.getX(), player.getZ(), 0.1) && player.getY() < Places.FLOOR + 2) {
									brain.hurt(player, 9, Vec3.ZERO);
									Status.put(player, Status.CURSED, 60, 1, 0, null);
								}
							}
						});
					}
				}
			});
		}

		@Override
		protected void tick() {
			Mob mob = main();
			clock--;
			// Clearing the room brings him down early.
			if (!down && clock < ABOVE - 160 && helpers() == 0 && clock > 30 && !players().isEmpty() && called) {
				clock = 30;
			}
			called |= helpers() > 0;
			if (clock <= 0) {
				down = !down;
				called = false;
				clock = down ? BELOW : ABOVE;
				Vec3 to = down ? MIDDLE : STAGE;
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1, mob.getZ(), 40, 0.5, 1, 0.5, 0.1);
				mob.teleportTo(to.x, to.y, to.z);
				level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1, to.z, 40, 0.5, 1, 0.5, 0.1);
				level.playSound(null, BlockPos.containing(to), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 3, 0.5F);
				if (down) {
					below();
					say("The Magister descends", "He can be hurt down here");
					Spell.ripple(level, MIDDLE, 6, boss.color());
				} else {
					above();
					say("He goes back up", "Deal with his students");
				}
			}
			if (down) {
				chase(mob, 3);
			} else {
				mob.getNavigation().stop();
				mob.snapTo(STAGE.x, STAGE.y, STAGE.z, mob.getYRot(), mob.getXRot());
				if (ticks % 5 == 0) {
					Brain.of(mob).face();
				}
			}
		}

		private boolean called;

		@Override
		protected String hint() {
			return down ? "He's down here for " + (clock + 19) / 20 + "s" : called ? "Beat his students to bring him down" : "Dodge, and wait for him to come down";
		}
	}
}
