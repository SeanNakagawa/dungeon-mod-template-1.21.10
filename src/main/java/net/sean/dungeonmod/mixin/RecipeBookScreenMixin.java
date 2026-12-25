package net.sean.dungeonmod.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.sean.dungeonmod.client.EquipmentPanel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The equipment panel is part of the inventory, so clicking it isn't clicking outside.
@Mixin(AbstractRecipeBookScreen.class)
public class RecipeBookScreenMixin {
	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void dungeon$panel(double mouseX, double mouseY, int left, int top, CallbackInfoReturnable<Boolean> info) {
		if ((Object) this instanceof InventoryScreen && EquipmentPanel.covers(mouseX, mouseY, left, top)) {
			info.setReturnValue(false);
		}
	}
}
