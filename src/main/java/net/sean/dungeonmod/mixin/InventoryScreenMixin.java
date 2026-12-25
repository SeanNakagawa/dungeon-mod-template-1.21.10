package net.sean.dungeonmod.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.sean.dungeonmod.client.EquipmentPanel;
import net.sean.dungeonmod.client.LootFilter;
import net.sean.dungeonmod.client.StatsPanel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {
	/** The word Crafting, where the stats are now. */
	@Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
	private void dungeon$noCrafting(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo info) {
		info.cancel();
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void dungeon$panel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
		ContainerScreenAccessor screen = (ContainerScreenAccessor) this;
		EquipmentPanel.background(graphics, screen.dungeon$left(), screen.dungeon$top());
		StatsPanel.background((InventoryScreen) (Object) this, graphics, mouseX, mouseY);
		LootFilter.background((InventoryScreen) (Object) this, graphics, mouseX, mouseY);
	}
}
