package net.sean.dungeonmod.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.sean.dungeonmod.client.DungeonModClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Q is the ultimate, so it can't also throw your weapon on the floor.
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	@Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
	private void dungeon$drop(boolean all, CallbackInfoReturnable<Boolean> info) {
		if (DungeonModClient.fighting()) {
			info.setReturnValue(false);
		}
	}
}
