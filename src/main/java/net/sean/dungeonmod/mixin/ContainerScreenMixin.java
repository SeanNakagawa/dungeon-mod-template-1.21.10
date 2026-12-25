package net.sean.dungeonmod.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.sean.dungeonmod.client.LootFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The loot filter darkens and marks slots right after they're drawn, before any tooltip.
@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
	@Inject(method = "extractSlots", at = @At("TAIL"))
	private void dungeon$filter(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo info) {
		if ((Object) this instanceof InventoryScreen screen) {
			LootFilter.slots(screen, graphics);
		}
	}
}
