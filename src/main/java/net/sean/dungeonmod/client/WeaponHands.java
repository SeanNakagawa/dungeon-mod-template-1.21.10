package net.sean.dungeonmod.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Motion;
import net.sean.dungeonmod.WeaponType;

/** What's drawn in each hand while a 3D weapon is out. These are always held in the right one, whichever hand someone prefers. */
public final class WeaponHands {
	private static ItemStack second, sidearm;

	private WeaponHands() {
	}

	/** null when it's up to the game. */
	public static ItemStack shown(Player player, HumanoidArm arm) {
		WeaponType type = WeaponMotion.weapon(player);
		if (type == null) {
			return null;
		}
		if (arm == HumanoidArm.RIGHT) {
			return player.getMainHandItem();
		}
		if (type == WeaponType.HOOKS) {
			if (second == null) {
				second = look("hook_sword_left");
			}
			return second;
		}
		WeaponMotion motion = WeaponMotion.of(player);
		if (motion != null && motion.playing() == Motion.SPEAR_REVERSAL && motion.part(0) > 0.27F && motion.part(0) < 0.93F) { // the blade that cuts them away
			if (sidearm == null) {
				sidearm = look("spear_sidearm");
			}
			return sidearm;
		}
		return ItemStack.EMPTY;
	}

	private static ItemStack look(String model) {
		ItemStack stack = new ItemStack(ModItems.HOOK_SWORDS);
		stack.set(DataComponents.ITEM_MODEL, DungeonMod.id(model));
		return stack;
	}
}
