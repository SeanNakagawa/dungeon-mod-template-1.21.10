package net.sean.dungeonmod.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
	@Accessor("leftPos")
	int dungeon$left();

	@Accessor("hoveredSlot")
	net.minecraft.world.inventory.Slot dungeon$hovered();

	@Accessor("topPos")
	int dungeon$top();
}
