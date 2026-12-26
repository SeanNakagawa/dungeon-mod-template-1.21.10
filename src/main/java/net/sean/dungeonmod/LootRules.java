package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.world.item.ItemStack;

/**
 * What someone is looking for. The filter by the inventory is one of these. The player's own game uses it to darken what doesn't
 * fit, and the server uses the same one to decide what they leave behind.
 */
public final class LootRules {
	public static final String[] CATEGORY = {"All", "Weapons", "Armor", "Accessories", "Other"};

	public boolean[] rarities = {true, true, true, true, true, true};
	public int category, hero, stat;
	public boolean sets, uniques, special, upgrades = true;
	/** Whether loot that doesn't fit is destroyed when they walk over it. */
	public boolean discard = true;
	/** Whether the camera steps back while they block with a longsword. Only their own game cares. */
	public boolean blockView = true;

	public boolean isValid() {
		return rarities != null && rarities.length == Rarity.values().length && category >= 0 && category < CATEGORY.length && hero >= 0 && hero <= HeroClass.values().length + 1
				&& stat >= 0 && stat <= Stat.values().length;
	}

	/** Whether anything is being filtered out at all. */
	public boolean isOn() {
		for (boolean on : rarities) {
			if (!on) {
				return true;
			}
		}
		return category + hero + stat > 0 || sets || uniques || special;
	}

	public boolean fits(ItemStack stack) {
		boolean gear = Gear.isGear(stack);
		String kind = !gear ? "Other" : stack.has(Gear.WEAPON) ? "Weapons" : stack.has(Gear.EQUIP) ? "Accessories" : "Armor";
		if (category > 0 && !CATEGORY[category].equals(kind)) {
			return false;
		}
		if (!gear) { // the rest is only about gear
			return category == 4 || !(sets || uniques || special || stat > 0 || hero > 0);
		}
		if (!rarities[Gear.rarity(stack).ordinal()] || sets && GearSet.of(stack) == null || uniques && !Gear.isUnique(stack) || special && Gear.perks(stack).isEmpty()) {
			return false;
		}
		if (stat > 0 && Gear.stats(stack).get(List.of(Stat.values()).get(stat - 1)) <= 0) {
			return false;
		}
		Gear.Weapon weapon = stack.get(Gear.WEAPON);
		return hero == 0 || (hero > HeroClass.values().length ? weapon == null : weapon == null || weapon.fits(HeroClass.values()[hero - 1]));
	}

	/** Gone the moment they reach it. Never a Legendary, a Mythic or a unique, whatever the filter says. */
	public boolean leaves(ItemStack stack) {
		return discard && isOn() && Gear.isGear(stack) && !Gear.isUnique(stack) && Gear.rarity(stack).ordinal() < Rarity.LEGENDARY.ordinal() && !fits(stack);
	}
}
