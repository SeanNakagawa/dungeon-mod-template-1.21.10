package net.sean.dungeonmod.mixin;

import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.client.WeaponHands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	// The second hook sword is only ever drawn: it isn't an item, and the off hand still has whatever it had.
	@Inject(method = "getItemHeldByArm", at = @At("HEAD"), cancellable = true)
	private void dungeon$hands(HumanoidArm arm, CallbackInfoReturnable<ItemStack> info) {
		if ((Object) this instanceof Player player && player.level().isClientSide()) {
			ItemStack shown = WeaponHands.shown(player, arm);
			if (shown != null) {
				info.setReturnValue(shown);
			}
		}
	}
}
