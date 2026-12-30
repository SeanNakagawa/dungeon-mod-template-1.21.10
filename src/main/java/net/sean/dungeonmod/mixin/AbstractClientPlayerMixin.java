package net.sean.dungeonmod.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.sean.dungeonmod.client.Sights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
	// Aiming zooms in, on top of whatever the game does.
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void dungeon$zoom(boolean first, float scale, CallbackInfoReturnable<Float> info) {
		if ((Object) this instanceof LocalPlayer && net.sean.dungeonmod.client.CutscenePlayer.lens() > 0) {
			info.setReturnValue(net.sean.dungeonmod.client.CutscenePlayer.lens());
		} else if ((Object) this instanceof LocalPlayer player && net.sean.dungeonmod.Gear.held(player).type() == net.sean.dungeonmod.WeaponType.MORTAR) {
			info.setReturnValue(1F); // it slows you down, and that must not look like zooming in
		} else if ((Object) this instanceof LocalPlayer && Sights.zoom(1) > 1.001F) {
			info.setReturnValue(info.getReturnValue() / Sights.zoom(1));
		}
		float warp = (Object) this instanceof LocalPlayer ? net.sean.dungeonmod.client.Rites.warp(1) : 0;
		if (warp > 0) { // distances aren't what they were
			info.setReturnValue(info.getReturnValue() * (1 + warp * 0.13F * (float) Math.sin(net.minecraft.util.Util.getMillis() % 100000 / 770.0)));
		}
	}
}
