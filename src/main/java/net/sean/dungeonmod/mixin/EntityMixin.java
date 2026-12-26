package net.sean.dungeonmod.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.sean.dungeonmod.client.Ride;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
	// The mouse, too: a charge only turns as fast as the spear lets it.
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void dungeon$fixed(double x, double y, CallbackInfo info) {
		if ((Object) this instanceof LocalPlayer && Ride.holdsHead()) {
			info.cancel();
		}
	}
}
