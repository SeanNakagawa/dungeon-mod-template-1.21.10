package net.sean.dungeonmod;

import java.util.EnumMap;
import java.util.Map;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Things to fill the rooms with: bones, plants, graves, deadwood and broken stone. Their models come from the design page and are
 * written from it by export.js, which is with the project files under room-blocks. The front of a model is south, and every one can be turned. The last five move: client/Tendrils draws that.
 */
public final class Decor {
	private static final boolean SOLID = true, SOFT = false;

	// Bones
	public static final Block SCATTERED_BONES = piece("scattered_bones", SoundType.BONE_BLOCK, SOFT, 0, 0, 0, 16, 6, 16);
	public static final Block SKULL_PILE = piece("skull_pile", SoundType.BONE_BLOCK, SOLID, 1, 0, 1, 15, 12, 15);
	public static final Block OSSUARY_STACK = piece("ossuary_stack", SoundType.BONE_BLOCK, SOLID, 0, 0, 0, 16, 16, 16);
	public static final Block OSSUARY_NICHE = piece("ossuary_with_skull_niche", SoundType.BONE_BLOCK, SOLID, 0, 0, 0, 16, 16, 16);
	public static final Block OVERGROWN_BONES = piece("overgrown_bone_heap", SoundType.BONE_BLOCK, SOLID, 1, 0, 1, 15, 8, 15);
	public static final Block VINE_STACK = piece("vine_bound_stack", SoundType.BONE_BLOCK, SOLID, 0, 0, 0, 16, 16, 15);
	public static final Block RIBCAGE = piece("half_buried_ribcage", SoundType.BONE_BLOCK, SOLID, 1, 0, 1, 15, 12, 15);
	// Plants
	public static final Block FERN = piece("cave_fern", SoundType.GRASS, SOFT, 1, 0, 1, 15, 9, 15);
	public static final Block IVY = piece("ivy_clump", SoundType.VINE, SOFT, 1, 0, 1, 15, 7, 15);
	public static final Block FUNGUS = piece("shelf_fungus", SoundType.WOOD, SOFT, 1, 3, 0, 15, 15, 6);
	public static final Block FLOWERS = piece("grave_flowers", SoundType.GRASS, SOFT, 2, 0, 3, 14, 10, 15);
	public static final Block HANGING_IVY = piece("hanging_ivy", SoundType.VINE, SOFT, 0, 2, 0, 16, 16, 14);
	// Graves
	public static final Block SARCOPHAGUS = longPiece("stone_sarcophagus", 13);
	public static final Block OPEN_SARCOPHAGUS = longPiece("opened_sarcophagus", 11);
	public static final Block KNIGHTS_TOMB = longPiece("knights_tomb", 13);
	public static final Block CROSS = piece("leaning_cross", SoundType.STONE, SOLID, 3, 0, 5, 13, 16, 11);
	public static final Block HEADSTONE = piece("broken_headstone", SoundType.STONE, SOLID, 2, 0, 3, 14, 7, 14);
	// Deadwood
	public static final Block LOG = piece("fallen_log", SoundType.WOOD, SOLID, 0, 0, 4, 16, 8, 12);
	public static final Block HOLLOW_LOG = piece("hollow_log", SoundType.WOOD, SOLID, 0, 0, 1, 16, 14, 15);
	public static final Block MOSSY_LOG = piece("mossy_hollow_log", SoundType.WOOD, SOLID, 0, 0, 1, 16, 14, 15);
	public static final Block GNARLED_BRANCH = piece("gnarled_branch", SoundType.WOOD, SOFT, 2, 0, 5, 16, 16, 12);
	public static final Block BRANCHES = piece("broken_branches", SoundType.WOOD, SOFT, 0, 0, 1, 15, 4, 16);
	public static final Block STUMP = piece("dead_stump", SoundType.WOOD, SOLID, 3, 0, 3, 13, 11, 13);
	public static final Block WALL_ROOTS = piece("breaking_roots", SoundType.WOOD, SOFT, 2, 0, 0, 16, 16, 8);
	public static final Block ROOT_TANGLE = piece("root_tangle", SoundType.WOOD, SOLID, 1, 0, 1, 15, 9, 15);
	public static final Block FORKED_BRANCH = piece("forked_branch", SoundType.WOOD, SOFT, 0, 0, 2, 15, 3, 14);
	public static final Block TWIGS = piece("twig_scatter", SoundType.WOOD, SOFT, 1, 0, 1, 14, 2, 15);
	public static final Block SPLINTERED_LIMB = piece("splintered_limb", SoundType.WOOD, SOFT, 1, 0, 1, 15, 6, 14);
	// Broken stone
	public static final Block CHIPPED_BRICKS = piece("chipped_stone_bricks", SoundType.STONE, SOLID, 0, 0, 0, 16, 16, 16);
	public static final Block CRUMBLING_BRICKS = piece("crumbling_stone_bricks", SoundType.STONE, SOLID, 0, 0, 0, 16, 12, 16);
	public static final Block MOSSY_BRICKS = piece("mossy_crumbling_bricks", SoundType.STONE, SOLID, 0, 0, 0, 16, 14, 16);
	public static final Block CRUMBLING_DEEPSLATE = piece("crumbling_deepslate", SoundType.DEEPSLATE_BRICKS, SOLID, 0, 0, 0, 16, 13, 16);
	public static final Block BROKEN_PILLAR = piece("broken_pillar", SoundType.STONE, SOLID, 1, 0, 1, 15, 14, 15);
	public static final Block RUBBLE = piece("rubble_pile", SoundType.STONE, SOLID, 1, 0, 1, 15, 5, 15);
	public static final Block LEDGE = piece("broken_ledge", SoundType.STONE, SOLID, 0, 8, 0, 16, 12, 12);
	public static final Block ARCH_STONE = piece("fallen_arch_stone", SoundType.STONE, SOLID, 1, 0, 2, 15, 8, 14);
	public static final Block PEBBLES = piece("pebble_scatter", SoundType.STONE, SOFT, 1, 0, 1, 14, 2, 15);
	public static final Block STONE_HEAP = piece("small_stone_heap", SoundType.STONE, SOFT, 2, 0, 2, 14, 4, 14);
	public static final Block SPLIT_BRICK = piece("split_brick", SoundType.STONE, SOFT, 2, 0, 4, 15, 3, 14);
	// The ones that move
	public static final Block FEELERS = alive("feelers", SoundType.VINE, SOFT, 0, 2, 2, 16, 16, 14);
	public static final Block STRANGLED_BONES = alive("strangled_bones", SoundType.BONE_BLOCK, SOLID, 1, 0, 1, 15, 8, 15);
	public static final Block CREEPER = alive("restless_creeper", SoundType.VINE, SOFT, 0, 0, 0, 16, 5, 16);
	public static final Block BOUND_PILLAR = HallBlocks.block("bound_pillar", p -> new Bound(p, Block.box(3, 0, 3, 13, 16, 13)), looks(SoundType.STONE, SOLID));
	public static final Block CRADLED_SKULL = alive("cradled_skull", SoundType.BONE_BLOCK, SOLID, 2, 0, 2, 14, 12, 14);

	/** Holds nothing. It's only there so the client knows where to draw. */
	public static final class Vines extends BlockEntity {
		public Vines(BlockPos pos, BlockState state) {
			super(VINES, pos, state);
		}
	}

	public static final BlockEntityType<Vines> VINES = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DungeonMod.id("vines"),
			FabricBlockEntityTypeBuilder.<Vines>create(Vines::new, FEELERS, STRANGLED_BONES, CREEPER, BOUND_PILLAR, CRADLED_SKULL).build());

	private Decor() {
	}

	/** Loads the class, which registers everything in it. */
	static void register() {
	}

	private static BlockBehaviour.Properties looks(SoundType sound, boolean solid) {
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(solid ? 1.5F : 0.3F).sound(sound).noOcclusion();
		return solid ? properties : properties.noCollision();
	}

	private static Block piece(String name, SoundType sound, boolean solid, int x, int y, int z, int x2, int y2, int z2) {
		return HallBlocks.block(name, p -> new Piece(p, Block.box(x, y, z, x2, y2, z2)), looks(sound, solid));
	}

	private static Block alive(String name, SoundType sound, boolean solid, int x, int y, int z, int x2, int y2, int z2) {
		return HallBlocks.block(name, p -> new Alive(p, Block.box(x, y, z, x2, y2, z2)), looks(sound, solid));
	}

	private static Block longPiece(String name, int high) {
		return HallBlocks.block(name, p -> new Lying(p, Block.box(0, 0, 0, 16, high, 16)), looks(SoundType.STONE, SOLID));
	}

	/** Looks at whoever puts it down, or away from the wall it was put on. */
	private static class Piece extends Block {
		private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

		Piece(Properties properties, VoxelShape south) {
			super(properties);
			Direction way = Direction.SOUTH;
			VoxelShape shape = south;
			for (int i = 0; i < 4; i++) {
				shapes.put(way, shape);
				way = way.getClockWise();
				var box = shape.bounds();
				shape = Shapes.box(1 - box.maxZ, box.minY, box.minX, 1 - box.minZ, box.maxY, box.maxX);
			}
			registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(BlockStateProperties.HORIZONTAL_FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			Direction side = context.getClickedFace();
			return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, side.getAxis().isHorizontal() ? side : context.getHorizontalDirection().getOpposite());
		}

		@Override
		protected BlockState rotate(BlockState state, Rotation turn) {
			return state.setValue(BlockStateProperties.HORIZONTAL_FACING, turn.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
		}

		@Override
		protected BlockState mirror(BlockState state, Mirror mirror) {
			return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return shapes.get(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
		}
	}

	/** Two blocks long, like a bed. The far half is to the right of the near one when you look at its front. */
	private static final class Lying extends Piece {
		static final BooleanProperty FAR = BooleanProperty.create("far");

		Lying(Properties properties, VoxelShape shape) {
			super(properties, shape);
			registerDefaultState(defaultBlockState().setValue(FAR, false));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			super.createBlockStateDefinition(builder);
			builder.add(FAR);
		}

		/** In a mirror the far half ends up on the other side, so the two trade places. */
		@Override
		protected BlockState mirror(BlockState state, Mirror mirror) {
			return mirror == Mirror.NONE ? state : super.mirror(state, mirror).cycle(FAR);
		}

		private static Direction toOther(BlockState state) {
			Direction along = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
			return state.getValue(FAR) ? along.getOpposite() : along;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			BlockState state = super.getStateForPlacement(context);
			BlockPos other = context.getClickedPos().relative(toOther(state));
			return context.getLevel().getBlockState(other).canBeReplaced(context) && context.getLevel().getWorldBorder().isWithinBounds(other) ? state : null;
		}

		@Override
		public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
			super.setPlacedBy(level, pos, state, by, stack);
			if (!level.isClientSide()) {
				level.setBlock(pos.relative(toOther(state)), state.setValue(FAR, true), 3);
			}
		}

		/** In creative nothing should drop, whichever half is broken. */
		@Override
		public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
			BlockPos other = pos.relative(toOther(state));
			if (!level.isClientSide() && player.isCreative() && level.getBlockState(other).is(this)) {
				level.setBlock(other, Blocks.AIR.defaultBlockState(), 35);
			}
			return super.playerWillDestroy(level, pos, state, player);
		}

		@Override
		protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos beside, BlockState now, RandomSource random) {
			boolean whole = side != toOther(state) || now.is(this) && now.getValue(FAR) != state.getValue(FAR) && now.getValue(BlockStateProperties.HORIZONTAL_FACING) == state.getValue(BlockStateProperties.HORIZONTAL_FACING);
			return whole ? super.updateShape(state, level, ticks, pos, side, beside, now, random) : Blocks.AIR.defaultBlockState();
		}
	}

	private static class Alive extends Piece implements EntityBlock {
		Alive(Properties properties, VoxelShape shape) {
			super(properties, shape);
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
			return new Vines(pos, state);
		}
	}

	/** Only the lowest one of a stack has a foot. */
	private static final class Bound extends Alive {
		Bound(Properties properties, VoxelShape shape) {
			super(properties, shape);
			registerDefaultState(defaultBlockState().setValue(BlockStateProperties.BOTTOM, true));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			super.createBlockStateDefinition(builder);
			builder.add(BlockStateProperties.BOTTOM);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			return super.getStateForPlacement(context).setValue(BlockStateProperties.BOTTOM, !context.getLevel().getBlockState(context.getClickedPos().below()).is(this));
		}

		@Override
		protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos beside, BlockState now, RandomSource random) {
			return side == Direction.DOWN ? state.setValue(BlockStateProperties.BOTTOM, !now.is(this)) : super.updateShape(state, level, ticks, pos, side, beside, now, random);
		}
	}
}
