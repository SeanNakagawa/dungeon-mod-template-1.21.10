package net.sean.dungeonmod.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.sean.dungeonmod.Foe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Lets our enemies switch off who the game would have them chase.
@Mixin(Mob.class)
public class MobMixin implements Foe.TargetGoals {
	@Shadow
	@Final
	protected GoalSelector targetSelector;

	@Override
	public GoalSelector dungeon$targets() {
		return targetSelector;
	}
}
