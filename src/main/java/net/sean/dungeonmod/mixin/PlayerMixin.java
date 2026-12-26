package net.sean.dungeonmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Downed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
	// Defense, shields and statuses get their say before the game works out the rest of a hit.
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float dungeon$soften(float amount, ServerLevel level, DamageSource source) {
		return (Object) this instanceof ServerPlayer player ? Combat.incoming(player, source, amount) : amount;
	}

	// Someone who's down lies flat, like crawling, and someone behind a longsword crouches.
	@Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
	private void dungeon$lie(CallbackInfo info) {
		Player player = (Player) (Object) this;
		if (Downed.is(player)) {
			player.setPose(Pose.SWIMMING);
			info.cancel();
		} else if (net.sean.dungeonmod.Arms.isBlocking(player)) {
			player.setPose(Pose.CROUCHING);
			info.cancel();
		}
	}
}
