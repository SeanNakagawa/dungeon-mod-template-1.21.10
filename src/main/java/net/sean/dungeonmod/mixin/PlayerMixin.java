package net.sean.dungeonmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.sean.dungeonmod.Combat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Defense, shields and statuses get their say before the game works out the rest of a hit.
@Mixin(Player.class)
public class PlayerMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float dungeon$soften(float amount, ServerLevel level, DamageSource source) {
		return (Object) this instanceof ServerPlayer player ? Combat.incoming(player, source, amount) : amount;
	}
}
