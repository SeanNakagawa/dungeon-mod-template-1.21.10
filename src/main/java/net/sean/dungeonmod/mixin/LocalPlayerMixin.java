package net.sean.dungeonmod.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.sean.dungeonmod.client.Ride;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	// While a weapon does the moving, the keys for walking and jumping don't.
	@Inject(method = "applyInput", at = @At("TAIL"))
	private void dungeon$still(CallbackInfo info) {
		if (Ride.holdsFeet()) {
			LocalPlayer player = (LocalPlayer) (Object) this;
			player.xxa = 0;
			player.zza = 0;
			player.setJumping(false);
		}
		if (Ride.takesJump()) {
			((LocalPlayer) (Object) this).setJumping(false);
		}
	}
}
