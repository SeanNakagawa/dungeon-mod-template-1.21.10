package net.sean.dungeonmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The blacksmith in town. He takes gear you don't want for Essence or Aether, and the smithing table in his house reforges with it. */
public final class Smith {
	/** In front of the stone house, by its door. */
	public static final Vec3 SPOT = new Vec3(8.5, Places.FLOOR, 9.5);
	/** Equipment slots come after the player's own when the screen names a slot. */
	public static final int EQUIPMENT_SLOTS = 100;

	private Smith() {
	}

	/** The item in one of the slots his screen names, or nothing. */
	static ItemStack stack(ServerPlayer player, String slot) {
		return slot.matches("\\d{1,3}") ? at(player, Integer.parseInt(slot)) : ItemStack.EMPTY;
	}

	static boolean isOpenFor(Hero hero) {
		return open(hero);
	}

	private static ItemStack at(ServerPlayer player, int slot) {
		if (slot >= EQUIPMENT_SLOTS) {
			int index = slot - EQUIPMENT_SLOTS;
			return index < EquipSlot.values().length ? Equipment.of(player).getItem(index) : ItemStack.EMPTY;
		}
		return slot >= 0 && slot < player.getInventory().getContainerSize() ? player.getInventory().getItem(slot) : ItemStack.EMPTY;
	}

	private static boolean open(Hero hero) {
		return Dungeon.isHere(hero.player) && !Dungeon.isFighting(hero.player) && hero.player.position().distanceTo(SPOT) < 16;
	}

	/** which is the slot. */
	static void salvage(Hero hero, String which) {
		if (!which.matches("\\d{1,3}") || !open(hero)) {
			return;
		}
		int slot = Integer.parseInt(which);
		ItemStack stack = at(hero.player, slot);
		if (!Gear.isGear(stack) || Gear.isLocked(stack)) {
			return;
		}
		int worth = Reforge.salvage(stack);
		if (Reforge.usesAether(stack)) {
			hero.progress.aether += worth;
		} else {
			hero.progress.essence += worth;
		}
		if (slot >= EQUIPMENT_SLOTS) {
			Equipment.of(hero.player).setItem(slot - EQUIPMENT_SLOTS, ItemStack.EMPTY);
		} else {
			hero.player.getInventory().setItem(slot, ItemStack.EMPTY);
		}
		hero.save();
		hero.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 1.2F);
		hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.3F);
	}

	/** which is the slot, then the reforge: 3:swift */
	static void reforge(Hero hero, String which) {
		String[] parts = which.split(":");
		if (parts.length != 2 || !parts[0].matches("\\d{1,3}") || !open(hero)) {
			return;
		}
		ItemStack stack = at(hero.player, Integer.parseInt(parts[0]));
		Reforge reforge = Reforge.byId(parts[1]);
		if (!Gear.isGear(stack) || reforge == null || !Reforge.optionsFor(stack).contains(reforge) || reforge == Gear.reforge(stack)) {
			return;
		}
		int cost = Reforge.cost(stack);
		boolean aether = Reforge.usesAether(stack);
		if ((aether ? hero.progress.aether : hero.progress.essence) < cost) {
			return;
		}
		if (aether) {
			hero.progress.aether -= cost;
		} else {
			hero.progress.essence -= cost;
		}
		stack.set(Gear.REFORGE, reforge.id());
		hero.save();
		hero.sound(SoundEvents.SMITHING_TABLE_USE, 1, 1);
		hero.sound(SoundEvents.ANVIL_USE, 0.4F, 1.5F);
		hero.world().sendParticles(ParticleTypes.ENCHANT, hero.player.getX(), hero.player.getY() + 1.2, hero.player.getZ(), 30, 0.5, 0.5, 0.5, 0.5);
	}
}
