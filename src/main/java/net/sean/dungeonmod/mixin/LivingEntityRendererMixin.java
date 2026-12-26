package net.sean.dungeonmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.sean.dungeonmod.client.Carried;
import net.sean.dungeonmod.client.Turned;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void dungeon$look(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo info) {
		((Turned) state).dungeon$turn(entity instanceof Player ? null : Carried.turned(entity, state.bodyRot, partial), Carried.raised(entity));
	}

	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("HEAD"))
	private void dungeon$turn(LivingEntityRenderState state, PoseStack poses, float body, float scale, CallbackInfo info) {
		Turned turned = (Turned) state;
		if (turned.dungeon$turned() != null) {
			poses.translate(0, turned.dungeon$raised(), 0);
			poses.rotate(turned.dungeon$turned());
		}
	}
}
