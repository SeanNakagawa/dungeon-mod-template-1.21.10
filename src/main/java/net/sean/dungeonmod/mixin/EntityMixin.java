package net.sean.dungeonmod.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.sean.dungeonmod.client.Ride;
import net.sean.dungeonmod.client.Sights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
	// Slower through a scope, so small corrections stay small.
	@ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double dungeon$slowX(double x) {
		return (Object) this instanceof LocalPlayer ? x * Sights.sensitivity() : x;
	}

	@ModifyVariable(method = "turn", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double dungeon$slowY(double y) {
		return (Object) this instanceof LocalPlayer ? y * Sights.sensitivity() : y;
	}

	// The mouse, too: a charge only turns as fast as the spear lets it.
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void dungeon$fixed(double x, double y, CallbackInfo info) {
		if ((Object) this instanceof LocalPlayer && Ride.holdsHead()) {
			info.cancel();
		}
	}
}
