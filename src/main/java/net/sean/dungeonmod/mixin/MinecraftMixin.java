package net.sean.dungeonmod.mixin;

import net.minecraft.client.Minecraft;
import net.sean.dungeonmod.client.DungeonModClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// With a class weapon out, clicks are your primary and secondary, not mining and placing. Chests and the blacksmith still work.
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void dungeon$attack(CallbackInfoReturnable<Boolean> info) {
		if (DungeonModClient.fighting()) {
			info.setReturnValue(false);
		}
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void dungeon$use(CallbackInfo info) {
		if (DungeonModClient.fighting() && !DungeonModClient.canClick()) {
			info.cancel();
		}
	}

	@ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
	private boolean dungeon$mine(boolean mining) {
		return mining && !DungeonModClient.fighting();
	}
}
