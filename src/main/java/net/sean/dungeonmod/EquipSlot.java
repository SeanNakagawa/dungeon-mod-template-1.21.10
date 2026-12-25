package net.sean.dungeonmod;

import java.util.Locale;

/** The extra slots beside your armor. Only that kind of item fits in each. The order is the order on screen. */
public enum EquipSlot {
	HEADWEAR("Headwear", "headwear"), NECKLACE("Necklace", "necklace"), GAUNTLETS("Gauntlets", "gauntlets"), BRACELET("Bracelet", "bracelet"),
	RING_1("Ring", "ring"), RING_2("Ring", "ring"), BELT("Belt", "belt"), LANTERN("Lantern", "lantern");

	public final String label;
	/** What an item has to say it is to go in here. */
	public final String kind;

	EquipSlot(String label, String kind) {
		this.label = label;
		this.kind = kind;
	}

	public static String label(String kind) {
		for (EquipSlot slot : values()) {
			if (slot.kind.equals(kind)) {
				return slot.label;
			}
		}
		return kind.substring(0, 1).toUpperCase(Locale.ROOT) + kind.substring(1);
	}
}
