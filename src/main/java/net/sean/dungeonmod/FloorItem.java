package net.sean.dungeonmod;

import java.util.UUID;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Something on the floor that belongs to one player. Nobody else's game even hears about it, unless it's Legendary or better. */
public class FloorItem extends ItemEntity {
	private final UUID owner;

	/** Without an owner it's for everyone. */
	public FloorItem(ServerLevel level, Vec3 at, ItemStack stack, UUID owner) {
		super(level, at.x, at.y, at.z, stack);
		this.owner = owner;
	}

	@Override
	public boolean broadcastToPlayer(ServerPlayer player) {
		return owner == null || owner.equals(player.getUUID()) || Gear.isGear(getItem()) && Gear.rarity(getItem()).ordinal() >= Rarity.LEGENDARY.ordinal();
	}
}
