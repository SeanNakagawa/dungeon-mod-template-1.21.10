package net.sean.dungeonmod;

import java.util.List;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** What's in the ring, necklace and other extra slots. The slots are part of the normal inventory, see InventoryMenuMixin. */
public final class Equipment {
	/** Where the first slot is in the inventory's list, right after the off hand. */
	public static final int FIRST = 46;
	/** Slots sit in a panel left of the inventory, two across. */
	public static final int PANEL_X = -47, PANEL_WIDE = 44, PANEL_HIGH = 90;

	private static final AttachmentType<List<ItemStack>> SAVED = AttachmentRegistry.create(DungeonMod.id("equipment"),
			builder -> builder.persistent(ItemStack.OPTIONAL_CODEC.listOf()).copyOnDeath());

	/** Every player's inventory has one of these. */
	public interface Holder {
		SimpleContainer dungeon$equipment();
	}

	private Equipment() {
	}

	public static void register() {
		// Loads the class, which registers the saved data.
	}

	public static SimpleContainer of(Player player) {
		return ((Holder) player.inventoryMenu).dungeon$equipment();
	}

	public static void load(ServerPlayer player) {
		List<ItemStack> saved = player.getAttachedOrElse(SAVED, List.of());
		for (int i = 0; i < EquipSlot.values().length; i++) {
			of(player).setItem(i, i < saved.size() ? saved.get(i).copy() : ItemStack.EMPTY);
		}
	}

	/** Copies, so later changes to the items are noticed. */
	public static void save(ServerPlayer player) {
		List<ItemStack> now = of(player).getItems();
		List<ItemStack> saved = player.getAttachedOrElse(SAVED, List.of());
		boolean same = saved.size() == now.size();
		for (int i = 0; same && i < saved.size(); i++) {
			same = ItemStack.matches(saved.get(i), now.get(i));
		}
		if (!same) {
			player.setAttached(SAVED, now.stream().map(ItemStack::copy).toList());
		}
	}

	/** One slot that only takes its own kind of item. */
	public static final class EquipmentSlot extends Slot {
		private final EquipSlot kind;
		private final Player owner;

		public EquipmentSlot(SimpleContainer container, EquipSlot kind, Player owner) {
			super(container, kind.ordinal(), PANEL_X + 5 + kind.ordinal() % 2 * 18, 12 + kind.ordinal() / 2 * 18);
			this.kind = kind;
			this.owner = owner;
		}

		public EquipSlot kind() {
			return kind;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return kind.kind.equals(stack.get(Gear.EQUIP));
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public boolean isActive() {
			return !owner.isCreative(); // the creative menu has its own layout with no room for these
		}
	}

	/** What this player has on in the place this item would go, or empty if it's the same item or doesn't go anywhere. */
	public static ItemStack wornInstead(Player player, ItemStack stack) {
		String kind = stack.get(Gear.EQUIP);
		if (kind != null) {
			ItemStack found = ItemStack.EMPTY;
			for (EquipSlot slot : EquipSlot.values()) {
				if (slot.kind.equals(kind)) {
					ItemStack worn = of(player).getItem(slot.ordinal());
					if (worn == stack || worn.isEmpty()) {
						return ItemStack.EMPTY; // it's on, or there's a free spot for it
					}
					if (found.isEmpty()) {
						found = worn;
					}
				}
			}
			return found;
		}
		var slot = Gear.armorSlot(stack);
		ItemStack worn = slot == null ? ItemStack.EMPTY : player.getItemBySlot(slot);
		return worn == stack ? ItemStack.EMPTY : worn;
	}
}
