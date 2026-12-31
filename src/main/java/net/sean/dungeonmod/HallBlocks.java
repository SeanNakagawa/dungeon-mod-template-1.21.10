package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Blocks for building. The throne room and the ballroom use them beside the game's own, and they have a tab of their own in the creative menu. */
public final class HallBlocks {
	private static final List<Item> ITEMS = new ArrayList<>();

	public static final Block PILLAR = block("hall_pillar", RotatedPillarBlock::new, stone()), PILLAR_BAND = block("hall_pillar_band", RotatedPillarBlock::new, stone()),
			PILLAR_BASE = block("hall_pillar_base", Block::new, stone()), PILLAR_CAPITAL = block("hall_pillar_capital", Block::new, stone());
	public static final Block VAULT = block("vault_stone", Block::new, stone()), VAULT_STAIRS = block("vault_stone_stairs", p -> new StairBlock(VAULT.defaultBlockState(), p), stone()),
			VAULT_SLAB = block("vault_stone_slab", SlabBlock::new, stone());
	public static final Block RIB = block("vault_rib", Block::new, stone()), RIB_STAIRS = block("vault_rib_stairs", p -> new StairBlock(RIB.defaultBlockState(), p), stone());
	public static final Block SLATE = block("hall_slate", Block::new, stone()), SLATE_STAIRS = block("hall_slate_stairs", p -> new StairBlock(SLATE.defaultBlockState(), p), stone()),
			SLATE_SLAB = block("hall_slate_slab", SlabBlock::new, stone());
	public static final Block INLAY = block("royal_inlay", Block::new, stone()), RELIEF = block("royal_relief", Block::new, stone()), TRIM = block("royal_trim", Block::new, stone());
	public static final Block CARPET = block("royal_carpet", Carpet::new, cloth()), CARPET_EDGE = block("royal_carpet_edge", CarpetEdge::new, cloth());
	/** The ballroom's: everything that's whole, and the old catacomb above it. */
	public static final Block BALLROOM_FLOOR = block("ballroom_floor", Block::new, stone()), BALLROOM_FLOOR_DARK = block("ballroom_floor_dark", Block::new, stone()),
			BALLROOM_PANEL = block("ballroom_panel", Block::new, stone()), BALLROOM_DAMASK = block("ballroom_damask", Block::new, stone()), BALLROOM_TRIM = block("ballroom_trim", Block::new, stone()),
			BALLROOM_MARBLE = block("ballroom_marble", Block::new, stone()), BALLROOM_MARBLE_SLAB = block("ballroom_marble_slab", SlabBlock::new, stone()),
			BALLROOM_PILLAR = block("ballroom_pillar", RotatedPillarBlock::new, stone()), BALLROOM_IVORY = block("ballroom_ivory", Block::new, stone()),
			BALLROOM_PLASTER = block("ballroom_plaster", Block::new, stone()), BALLROOM_CARPET = block("ballroom_carpet", Block::new, stone());
	public static final Block OLD_VAULT = block("old_vault_bricks", Block::new, stone()), OLD_VAULT_DARK = block("old_vault_bricks_dark", Block::new, stone()),
			OLD_VAULT_SLAB = block("old_vault_slab", SlabBlock::new, stone());
	public static final Block BANNER = block("royal_banner", Banner::new, cloth().noCollision());
	public static final Block BRAZIER = block("royal_brazier", Brazier::new, stone().lightLevel(state -> 15).noOcclusion());

	private HallBlocks() {
	}

	private static BlockBehaviour.Properties stone() {
		return BlockBehaviour.Properties.of().strength(1.8F, 6).sound(SoundType.STONE);
	}

	private static BlockBehaviour.Properties cloth() {
		return BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.WOOL).noOcclusion();
	}

	static Block block(String name, Function<BlockBehaviour.Properties, Block> maker, BlockBehaviour.Properties properties) {
		Identifier id = DungeonMod.id(name);
		Block block = Registry.register(BuiltInRegistries.BLOCK, id, maker.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
		ITEMS.add(Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id)))));
		return block;
	}

	public static List<Item> items() {
		return ITEMS;
	}

	public static void register() {
		Decor.register();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DungeonMod.id("blocks"), FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.dungeon-mod.blocks"))
				.icon(() -> new ItemStack(INLAY)).displayItems((context, output) -> {
					ITEMS.forEach(output::accept);
					output.accept(ModItems.SPIKE_TRAP);
					output.accept(ModItems.FLAME_VENT);
				}).build());
	}

	/** Lies flat. */
	private static class Carpet extends Block {
		private static final VoxelShape FLAT = Block.box(0, 0, 0, 16, 1, 16);

		Carpet(Properties properties) {
			super(properties);
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return FLAT;
		}
	}

	/** The golden side of a runner. The gold is on your right when you put it down, so walk along the carpet and look ahead. */
	private static final class CarpetEdge extends Carpet {
		CarpetEdge(Properties properties) {
			super(properties);
			registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(BlockStateProperties.HORIZONTAL_FACING);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getClockWise());
		}
	}

	/** Cloth on a wall. Put them under each other: the first has the rod, the last one the tip, and the ones between the crown. */
	static final class Banner extends Block {
		static final IntegerProperty PART = IntegerProperty.create("part", 0, 2);

		Banner(Properties properties) {
			super(properties);
			registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(PART, 0));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
			builder.add(BlockStateProperties.HORIZONTAL_FACING, PART);
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			BlockState above = context.getLevel().getBlockState(context.getClickedPos().above());
			boolean more = above.is(this);
			return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, more ? above.getValue(BlockStateProperties.HORIZONTAL_FACING) : context.getHorizontalDirection().getOpposite()).setValue(PART, more ? 2 : 0);
		}

		@Override
		protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
			super.onPlace(state, level, pos, old, moved);
			BlockState above = level.getBlockState(pos.above());
			if (!level.isClientSide() && above.is(this) && above.getValue(PART) == 2) {
				level.setBlock(pos.above(), above.setValue(PART, 1), 2);
			}
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
				case SOUTH -> Block.box(0, 0, 0, 16, 16, 1);
				case EAST -> Block.box(0, 0, 0, 1, 16, 16);
				case WEST -> Block.box(15, 0, 0, 16, 16, 16);
				default -> Block.box(0, 0, 15, 16, 16, 16);
			};
		}
	}

	/** A fire in a golden bowl. It never goes out. */
	private static final class Brazier extends Block {
		private static final VoxelShape BOWL = Block.box(2, 0, 2, 14, 14, 14);

		Brazier(Properties properties) {
			super(properties);
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return BOWL;
		}

		@Override
		public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
			if (random.nextInt(3) == 0) {
				level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 1.02, pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0, 0.02, 0);
			}
		}
	}
}
