package net.sean.dungeonmod.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.sean.dungeonmod.client.Turned;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements Turned {
	@Unique
	private Quaternionf dungeon$turned;
	@Unique
	private float dungeon$raised;

	@Override
	public Quaternionf dungeon$turned() {
		return dungeon$turned;
	}

	@Override
	public float dungeon$raised() {
		return dungeon$raised;
	}

	@Override
	public void dungeon$turn(Quaternionf turned, float raised) {
		dungeon$turned = turned;
		dungeon$raised = raised;
	}
}
