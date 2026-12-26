package net.sean.dungeonmod.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.client.CutscenePlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// During a cutscene the camera goes where the cutscene says.
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	private Vec3 position;

	@Shadow
	private Entity entity;

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Inject(method = "alignWithEntity", at = @At("RETURN"))
	private void dungeon$cutscene(float partial, CallbackInfo info) {
		CutscenePlayer.View view = CutscenePlayer.view(partial);
		if (view != null) {
			setRotation(view.yaw(), view.pitch());
			setPosition(view.position());
		} else if (detached && entity == net.minecraft.client.Minecraft.getInstance().player && net.sean.dungeonmod.client.GuardView.away(partial) < 1) {
			// On the way back behind your shoulder, or in again.
			float away = net.sean.dungeonmod.client.GuardView.away(partial);
			setPosition(entity.getEyePosition(partial).lerp(position, away));
			detached = away > 0.28F;
		} else if (detached && entity != null && position.distanceTo(entity.getEyePosition(partial)) < 0.9) {
			detached = false; // back against a wall: without this you'd be looking at the inside of your own head
		}
	}
}
