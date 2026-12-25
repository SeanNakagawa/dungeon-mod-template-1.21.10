package net.sean.dungeonmod;

import java.util.Map;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ChiselItem extends Item {
	private static final Map<Block, Block> CHISEL_MAP = Map.of(
			Blocks.STONE, Blocks.STONE_BRICKS,
			Blocks.END_STONE, Blocks.END_STONE_BRICKS,
			Blocks.OAK_LOG, Blocks.OAK_PLANKS);

	public ChiselItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		Block result = CHISEL_MAP.get(level.getBlockState(context.getClickedPos()).getBlock());
		if (result != null && !level.isClientSide()) {
			level.setBlock(context.getClickedPos(), result.defaultBlockState(), 3);
			level.playSound(null, context.getClickedPos(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1, 1);
		}
		return InteractionResult.SUCCESS;
	}
}
