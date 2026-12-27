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
	private static final java.util.Map<String, ItemStack> STAGES = new java.util.HashMap<>();

	private WeaponHands() {
	}

	/** null when it's up to the game. */
	public static ItemStack shown(Player player, HumanoidArm arm) {
		WeaponType type = WeaponMotion.weapon(player);
		if (type == null) {
			return null;
		}
		if (type == WeaponType.CHAIN) { // only for your own eyes. Others see it the way they always did
			net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
			return player != client.player || !client.options.getCameraType().isFirstPerson() ? null : arm == HumanoidArm.LEFT ? ItemStack.EMPTY : stage(player, "_0");
		}
		if (Aimed.is(type)) {
			WeaponMotion motion = WeaponMotion.of(player);
			Motion playing = motion == null ? null : motion.playing();
			float part = motion == null ? 0 : motion.part(0);
			if (arm == HumanoidArm.LEFT) {
				if (type == WeaponType.KNIFE) {
					return Aimed.hasKnife(playing, part, true) ? stage(player, "_0") : ItemStack.EMPTY;
				}
				return type == WeaponType.HANDBOWS ? stage(player, Aimed.isFired(playing, part, true) ? "_1" : "_0") : ItemStack.EMPTY;
			}
			return !Aimed.isInHand(player, type, playing, part) ? ItemStack.EMPTY
					: stage(player, type == WeaponType.HANDBOWS && Aimed.isFired(playing, part, false) ? "_1" : Aimed.stage(player, type, motion, motion == null ? 0 : motion.aim(0)));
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

	/** The model of what they hold with its parts in that position. The pictures in the inventory stay flat. */
	private static ItemStack stage(Player player, String stage) {
		return STAGES.computeIfAbsent(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()).getPath() + "_3d" + stage, name -> look(name));
	}

	private static ItemStack look(String model) {
		ItemStack stack = new ItemStack(ModItems.HOOK_SWORDS);
		stack.set(DataComponents.ITEM_MODEL, DungeonMod.id(model));
		return stack;
	}
}
