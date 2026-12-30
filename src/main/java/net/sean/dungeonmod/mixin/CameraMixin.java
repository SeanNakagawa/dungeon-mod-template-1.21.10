package net.sean.dungeonmod.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.client.CutscenePlayer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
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
	private float xRot, yRot;

	@Shadow
	@Final
	private Quaternionf rotation;

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	/** Where the camera stands behind you. A raised longsword takes it a little further out, and hanging in the air higher up, as far as there's room. */
	private Vec3 back(float partial) {
		float high = net.sean.dungeonmod.client.GuardView.high(partial);
		boolean blocking = entity instanceof net.minecraft.world.entity.player.Player player && net.sean.dungeonmod.Arms.isBlocking(player);
		if (!blocking && high <= 0) {
			return position;
		}
		Vec3 eye = entity.getEyePosition(partial), far = eye.add(position.subtract(eye).scale(blocking ? 1.35 : 1 + 0.2 * high)).add(0, 2.8 * high, 0);
		var wall = entity.level().clip(new net.minecraft.world.level.ClipContext(position, far, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
		return wall.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? far : wall.getLocation().lerp(position, 0.2);
	}

	@Inject(method = "alignWithEntity", at = @At("RETURN"))
	private void dungeon$cutscene(float partial, CallbackInfo info) {
		CutscenePlayer.View view = CutscenePlayer.view(partial);
		if (view != null) {
			setRotation(view.yaw(), view.pitch());
			setPosition(view.position());
		} else if (entity == net.minecraft.client.Minecraft.getInstance().player && net.sean.dungeonmod.client.Calm.isOn()) {
			// Dashing all over the place: the camera keeps to one spot, and doesn't jump with every step.
			setPosition(net.sean.dungeonmod.client.Calm.camera(entity, yRot, xRot, partial));
			detached = net.sean.dungeonmod.client.Calm.away(partial) > 0.9F;
		} else if (detached && entity == net.minecraft.client.Minecraft.getInstance().player && net.sean.dungeonmod.client.GuardView.away(partial) < 1) {
			// On the way back behind your shoulder, or in again.
			float away = net.sean.dungeonmod.client.GuardView.away(partial);
			setPosition(entity.getEyePosition(partial).lerp(back(partial), away));
			detached = away > 0.28F;
		} else if (detached && entity instanceof net.minecraft.world.entity.player.Player player && (net.sean.dungeonmod.Arms.isBlocking(player) || player == net.minecraft.client.Minecraft.getInstance().player && net.sean.dungeonmod.client.GuardView.high(partial) > 0) && net.sean.dungeonmod.client.GuardView.isOn()) {
			setPosition(back(partial));
		} else if (detached && entity != null && position.distanceTo(entity.getEyePosition(partial)) < 0.9) {
			detached = false; // back against a wall: without this you'd be looking at the inside of your own head
		}
		float recoil = view == null && entity == net.minecraft.client.Minecraft.getInstance().player ? net.sean.dungeonmod.client.Sights.recoil(partial) : 0;
		if (recoil > 0) { // only the picture
			setRotation(yRot, Math.max(-90, xRot - recoil));
		}
		float tilt = view == null ? net.sean.dungeonmod.client.Rites.tilt(partial) : 0;
		if (tilt != 0) { // the room bends, but you still aim where you look
			rotation.rotateZ(tilt);
		}
	}
}
