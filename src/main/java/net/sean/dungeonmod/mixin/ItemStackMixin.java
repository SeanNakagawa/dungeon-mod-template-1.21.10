package net.sean.dungeonmod.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Nothing ever wears out: every tool, weapon and piece of armor, ours and the game's.
@Mixin(ItemStack.class)
public class ItemStackMixin {
	@Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
	private void dungeon$unbreakable(CallbackInfoReturnable<Boolean> info) {
		info.setReturnValue(false);
	}

	// Reforging takes the place of enchanting for our items.
	@Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
	private void dungeon$reforgeInstead(CallbackInfoReturnable<Boolean> info) {
		if (((ItemStack) (Object) this).has(net.sean.dungeonmod.Gear.RARITY)) {
			info.setReturnValue(false);
		}
	}
}
