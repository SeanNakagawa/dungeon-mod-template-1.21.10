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
		if ((Object) this instanceof LocalPlayer && Sights.zoom(1) > 1.001F) {
			info.setReturnValue(info.getReturnValue() / Sights.zoom(1));
		}
	}
}
