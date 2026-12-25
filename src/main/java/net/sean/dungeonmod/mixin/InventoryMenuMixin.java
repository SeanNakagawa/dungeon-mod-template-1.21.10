package net.sean.dungeonmod.mixin;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.EquipSlot;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Gear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Adds the equipment slots to everyone's own inventory, so moving items in and out works like any other slot.
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu implements Equipment.Holder {
	@Unique
	private SimpleContainer dungeon$equipment;

	protected InventoryMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void dungeon$add(Inventory inventory, boolean active, Player owner, CallbackInfo info) {
		dungeon$equipment = new SimpleContainer(EquipSlot.values().length);
		for (EquipSlot slot : EquipSlot.values()) {
			addSlot(new Equipment.EquipmentSlot(dungeon$equipment, slot, owner));
		}
	}

	@Override
	public SimpleContainer dungeon$equipment() {
		return dungeon$equipment;
	}

	// Shift click puts equipment on, and takes it off.
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void dungeon$quickMove(Player player, int index, CallbackInfoReturnable<ItemStack> info) {
		Slot slot = slots.get(index);
		boolean on = index >= Equipment.FIRST;
		if (!slot.hasItem() || !on && !slot.getItem().has(Gear.EQUIP) || player.isCreative()) {
			return;
		}
		ItemStack stack = slot.getItem(), before = stack.copy();
		boolean moved = on ? moveItemStackTo(stack, InventoryMenu.INV_SLOT_START, InventoryMenu.USE_ROW_SLOT_END, false)
				: moveItemStackTo(stack, Equipment.FIRST, Equipment.FIRST + EquipSlot.values().length, false);
		if (!moved) {
			if (on) {
				info.setReturnValue(ItemStack.EMPTY);
			}
			return; // every spot is taken, so it moves like anything else
		}
		slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack, before);
		info.setReturnValue(ItemStack.EMPTY);
	}
}
