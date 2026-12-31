package net.sean.dungeonmod.test;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Decor;
import net.sean.dungeonmod.Dungeon;
import net.sean.dungeonmod.Rooms;

/** The blocks for filling rooms: that they look right, turn, come in halves, and survive a structure block. */
@SuppressWarnings("UnstableApiUsage")
public class DecorTest extends SystemsTest {
	private static final BlockPos MIDDLE = BlockPos.containing(PIT);
	private static final List<Block> ON_WALLS = List.of(Decor.FUNGUS, Decor.WALL_ROOTS, Decor.LEDGE), HANGING = List.of(Decor.HANGING_IVY, Decor.FEELERS);

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			this.world = world;
			world.getServer().waitFor(server -> !server.getPlayerList().getPlayers().isEmpty() && Dungeon.isHere(player(server)), 400);
			context.waitTicks(80);
			camera(CameraType.FIRST_PERSON);
			context.runOnClient(client -> client.options.fov().set(30));
			server(server -> {
				for (int slice = 0; slice < Rooms.ARENA_SLICES; slice++) {
					Rooms.buildArena(player(server).level(), slice);
				}
				player(server).setGameMode(GameType.CREATIVE);
				player(server).setNoGravity(true);
				player(server).getInventory().clearContent();
				player(server).teleportTo(PIT.x, PIT.y, PIT.z);
			});
			context.waitTicks(60);
			row("bones", Decor.SCATTERED_BONES, Decor.SKULL_PILE, Decor.OSSUARY_STACK, Decor.OSSUARY_NICHE, Decor.OVERGROWN_BONES, Decor.VINE_STACK, Decor.RIBCAGE);
			row("plants", Decor.FERN, Decor.IVY, Decor.FUNGUS, Decor.FLOWERS, Decor.HANGING_IVY);
			row("graves", Decor.SARCOPHAGUS, Decor.OPEN_SARCOPHAGUS, Decor.KNIGHTS_TOMB, Decor.CROSS, Decor.HEADSTONE);
			row("wood-1", Decor.LOG, Decor.HOLLOW_LOG, Decor.MOSSY_LOG, Decor.GNARLED_BRANCH, Decor.BRANCHES, Decor.STUMP);
			row("wood-2", Decor.WALL_ROOTS, Decor.ROOT_TANGLE, Decor.FORKED_BRANCH, Decor.TWIGS, Decor.SPLINTERED_LIMB);
			row("stone-1", Decor.CHIPPED_BRICKS, Decor.CRUMBLING_BRICKS, Decor.MOSSY_BRICKS, Decor.CRUMBLING_DEEPSLATE, Decor.BROKEN_PILLAR, Decor.RUBBLE);
			row("stone-2", Decor.LEDGE, Decor.ARCH_STONE, Decor.PEBBLES, Decor.STONE_HEAP, Decor.SPLIT_BRICK);
			row("vines-a", Decor.FEELERS, Decor.STRANGLED_BONES, Decor.CREEPER);
			step("moving", this::moving);
			row("vines-b", Decor.BOUND_PILLAR, Decor.CRADLED_SKULL);
			step("moving", this::moving);
			step("turned", this::turned);
			step("halves", this::halves);
			step("structure", this::structure);
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(problems.size() + " problems:\n" + String.join("\n", problems));
		}
	}

	private void moving() {
		for (int i = 0; i < 3; i++) {
			context.waitTicks(35);
			shot("d8-moving");
		}
	}

	private static BlockState facing(Block block, Direction way) {
		return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, way);
	}

	private static void clear(ServerLevel level) {
		for (BlockPos pos : BlockPos.betweenClosed(MIDDLE.offset(-10, 0, -10), MIDDLE.offset(10, 4, 10))) {
			level.setBlock(pos, (pos.getY() == MIDDLE.getY() + 4 ? Blocks.LIGHT : Blocks.AIR).defaultBlockState(), 2 | 16);
			if (pos.getY() == MIDDLE.getY()) {
				level.setBlock(pos.below(), Blocks.POLISHED_ANDESITE.defaultBlockState(), 2 | 16);
			}
		}
	}

	private void look(double x, double y, double z, float yaw, float pitch) {
		server(server -> player(server).teleportTo(player(server).level(), PIT.x + x, PIT.y + y, PIT.z + z, java.util.Set.of(), yaw, pitch, false));
		context.waitTicks(4);
		context.getInput().lookAt(yaw, pitch);
		context.waitTicks(8);
	}

	/** Three at a time, side by side with their fronts to the camera, and their items in the hotbar. */
	private void row(String name, Block... blocks) {
		for (int from = 0; from < blocks.length; from += 3) {
			Block[] some = java.util.Arrays.copyOfRange(blocks, from, Math.min(blocks.length, from + 3));
			String shot = "d-" + name + "-" + (from / 3 + 1);
			step(shot, () -> {
				server(server -> {
					ServerLevel level = player(server).level();
					clear(level);
					int x = 1 - some.length, slot = 1;
					for (Block block : some) {
						player(server).getInventory().setItem(slot++, new ItemStack(block));
						BlockPos pos = MIDDLE.offset(x, HANGING.contains(block) ? 1 : 0, 0);
						put(level, pos, facing(block, Direction.SOUTH));
						if (ON_WALLS.contains(block)) {
							level.setBlock(pos.north(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
						} else if (HANGING.contains(block)) {
							level.setBlock(pos.above(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
						}
						x += isLong(block) ? 3 : 2;
					}
				});
				look(0.5, 0.4, 6, 180, 14);
				shot(shot);
			});
		}
	}

	private static boolean isLong(Block block) {
		return block == Decor.SARCOPHAGUS || block == Decor.OPEN_SARCOPHAGUS || block == Decor.KNIGHTS_TOMB;
	}

	private static void put(ServerLevel level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, 2 | 16);
		if (isLong(state.getBlock())) {
			state.getBlock().setPlacedBy(level, pos, state, null, ItemStack.EMPTY);
		}
	}

	private void turned() {
		server(server -> {
			ServerLevel level = player(server).level();
			clear(level);
			int x = -4;
			for (Direction way : new Direction[] {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST}) {
				put(level, MIDDLE.offset(x, 0, 0), facing(Decor.OSSUARY_NICHE, way));
				put(level, MIDDLE.offset(x, 0, 2), facing(Decor.STRANGLED_BONES, way));
				put(level, MIDDLE.offset(x, 0, -3), facing(Decor.KNIGHTS_TOMB, way));
				x += 3;
			}
		});
		look(1, 5, 11, 180, 30);
		shot("d9-turned");
	}

	private void halves() {
		server(server -> {
			ServerLevel level = player(server).level();
			clear(level);
			player(server).teleportTo(PIT.x, PIT.y, PIT.z + 4);
			player(server).setYRot(180);
			use(server, Decor.OPEN_SARCOPHAGUS, MIDDLE);
			check(level.getBlockState(MIDDLE).is(Decor.OPEN_SARCOPHAGUS) && level.getBlockState(MIDDLE.east()).is(Decor.OPEN_SARCOPHAGUS), "a sarcophagus should be two blocks long");
			use(server, Decor.SARCOPHAGUS, MIDDLE.west());
			check(level.getBlockState(MIDDLE.west()).isAir(), "it shouldn't fit where there's only one block free");
			var around = new net.minecraft.world.phys.AABB(MIDDLE).inflate(3);
			level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, around).forEach(item -> {
				System.out.println("Already lying there: " + item.getItem());
				item.discard();
			});
			player(server).gameMode.destroyBlock(MIDDLE.east());
			check(level.getBlockState(MIDDLE).isAir() && level.getBlockState(MIDDLE.east()).isAir(), "breaking one half should take the other");
			var dropped = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, around).stream().map(item -> item.getItem().toString()).toList();
			check(dropped.isEmpty(), "nothing should drop in creative, but " + dropped + " did, in " + player(server).gameMode() + " mode");
			// Outside creative you get one back, whichever half breaks.
			for (BlockPos half : new BlockPos[] {MIDDLE, MIDDLE.east()}) {
				use(server, Decor.OPEN_SARCOPHAGUS, MIDDLE);
				level.destroyBlock(half, true);
				var back = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, around);
				check(back.size() == 1 && back.getFirst().getItem().getCount() == 1, "breaking it should drop exactly one, not " + back.size());
				back.forEach(net.minecraft.world.entity.Entity::discard);
			}
			use(server, Decor.BOUND_PILLAR, MIDDLE);
			use(server, Decor.BOUND_PILLAR, MIDDLE.above());
			check(level.getBlockState(MIDDLE).getValue(BlockStateProperties.BOTTOM) && !level.getBlockState(MIDDLE.above()).getValue(BlockStateProperties.BOTTOM), "only the lowest pillar has a foot");
		});
	}

	/** Puts one down on the floor of this spot, like a player would. */
	private static void use(MinecraftServer server, Block block, BlockPos at) {
		ItemStack stack = new ItemStack(block);
		((BlockItem) stack.getItem()).place(new BlockPlaceContext(player(server), InteractionHand.MAIN_HAND, stack, new BlockHitResult(Vec3.atBottomCenterOf(at), Direction.UP, at.below(), false)));
	}

	/** What a structure block does: save a corner of a room, and put it down somewhere else, turned. */
	private void structure() {
		server(server -> {
			ServerLevel level = player(server).level();
			clear(level);
			BlockPos from = MIDDLE.offset(-6, 0, -2), to = MIDDLE.offset(4, 0, 2);
			put(level, from, facing(Decor.KNIGHTS_TOMB, Direction.SOUTH));
			put(level, from.offset(0, 0, 2), facing(Decor.STRANGLED_BONES, Direction.SOUTH));
			put(level, from.offset(2, 0, 2), facing(Decor.HOLLOW_LOG, Direction.EAST));
			StructureTemplate saved = new StructureTemplate();
			saved.fillFromWorld(level, from, new Vec3i(4, 2, 4), false, List.of(Blocks.STRUCTURE_VOID));
			saved.placeInWorld(level, to, to, new StructurePlaceSettings().setRotation(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), RandomSource.create(1), 2);
			check(level.getBlockState(to).is(Decor.KNIGHTS_TOMB) && level.getBlockState(to.south()).is(Decor.KNIGHTS_TOMB), "both halves should come back from a structure");
			check(level.getBlockState(to).getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.WEST, "a turned structure should turn them too");
			check(level.getBlockEntity(to.west(2)) instanceof Decor.Vines, "the moving vines should come back too");
		});
		look(0, 5, 13, 180, 27);
		shot("d9-structure");
	}
}
