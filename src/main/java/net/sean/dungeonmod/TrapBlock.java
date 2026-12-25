package net.sean.dungeonmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;

/**
 * A floor block that hurts whoever walks over it: a click, then it goes off, then it needs a moment. Put it flush with the
 * floor. It works anywhere, so rooms you build can use it too. To add another kind of trap: a value in Kind, and a block for it.
 */
public class TrapBlock extends Block {
	/** 0 is waiting, 1 is about to go off, 2 is out and 3 is resting. */
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

	public enum Kind { SPIKES, FLAMES }

	private final Kind kind;

	public TrapBlock(Kind kind, Properties properties) {
		super(properties);
		this.kind = kind;
		registerDefaultState(defaultBlockState().setValue(STAGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (level instanceof ServerLevel server && entity instanceof ServerPlayer player && !player.isSpectator() && state.getValue(STAGE) == 0) {
			level.setBlock(pos, state.setValue(STAGE, 1), 2);
			level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.8F, 1.4F);
			server.scheduleTick(pos, this, Config.get().traps.warnTicks);
		}
		super.stepOn(level, pos, state, entity);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Config.Traps config = Config.get().traps;
		switch (state.getValue(STAGE)) {
			case 1 -> {
				level.setBlock(pos, state.setValue(STAGE, 2), 2);
				strike(level, pos, config);
				level.scheduleTick(pos, this, config.outTicks);
			}
			case 2 -> {
				level.setBlock(pos, state.setValue(STAGE, 3), 2);
				level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.5F, 1.5F);
				level.scheduleTick(pos, this, config.restTicks);
			}
			default -> level.setBlock(pos, state.setValue(STAGE, 0), 2);
		}
	}

	private void strike(ServerLevel level, BlockPos pos, Config.Traps config) {
		boolean spikes = kind == Kind.SPIKES;
		level.playSound(null, pos, spikes ? SoundEvents.TRIDENT_HIT : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1, spikes ? 1.3F : 0.8F);
		if (!spikes) {
			level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 30, 0.2, 0.6, 0.2, 0.05);
		}
		for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos.above()).inflate(0.15, 0, 0.15).expandTowards(0, spikes ? 0.3 : 1.2, 0))) {
			if (Combat.trap(player, spikes ? config.spikePercent : config.ventPercent) && !spikes) {
				Status.put(player, Status.BURN, 60, 1, player.getMaxHealth() * Formulas.SHOWN * 0.01F, null);
			}
		}
	}
}
