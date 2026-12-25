package net.sean.dungeonmod;

import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Pieces that do more together. An item says which set it's in with the set component, and wearing enough different pieces
 * turns on each tier. To add a set: a line here, and items made with ModItems.piece.
 */
public record GearSet(String id, String name, int color, List<Tier> tiers) {
	/** What this many pieces give: stats, a perk, or both. */
	public record Tier(int pieces, StatBlock stats, String perk) {
		public String text() {
			return String.join(". ", Upgrade.lines(stats, perk));
		}
	}

	public static final List<GearSet> ALL = List.of(
			new GearSet("bloodsworn", "Bloodsworn", 0xE8402C, List.of(
					new Tier(2, StatBlock.of(Stat.ATTACK_POWER, 8), null),
					new Tier(4, StatBlock.NONE, "blood_drum"))),
			new GearSet("gravekeeper", "Gravekeeper", 0x9FB8A8, List.of(
					new Tier(2, StatBlock.of(Stat.DEFENSE, 20), null),
					new Tier(3, StatBlock.NONE, "grave_vigil"),
					new Tier(4, StatBlock.NONE, "grave_feast"))),
			new GearSet("infernal", "Infernal Regalia", 0xFF7A2A, List.of(
					new Tier(2, StatBlock.of(Stat.FIRE_ARCANA, 15), null),
					new Tier(3, StatBlock.NONE, "cinder_heart"),
					new Tier(4, StatBlock.NONE, "eruption"))),
			new GearSet("verdant", "Verdant Vestments", 0x7BE07A, List.of(
					new Tier(2, StatBlock.of(Stat.NATURE_ARCANA, 12, Stat.MENDING, 10), null),
					new Tier(4, StatBlock.NONE, "verdant_gift"))),
			new GearSet("astral", "Astral Architect", 0xB79CFF, List.of(
					new Tier(2, StatBlock.of(Stat.RUNE_ARCANA, 15), null),
					new Tier(3, StatBlock.of(Stat.THRIFT, 12), null),
					new Tier(4, StatBlock.NONE, "astral_echo"))));

	public static GearSet byId(String id) {
		return ALL.stream().filter(set -> set.id.equals(id)).findFirst().orElse(null);
	}

	public static GearSet of(ItemStack stack) {
		return byId(stack.getOrDefault(Gear.SET, ""));
	}

	/** How many different pieces are on. */
	public int worn(Player player) {
		return (int) Gear.active(player).stream().filter(stack -> of(stack) == this).map(ItemStack::getItem).distinct().count();
	}

	/** How many pieces there are. */
	public int size() {
		return (int) java.util.stream.Stream.concat(ModItems.ARMOR.stream(), ModItems.EQUIPMENT.stream()).filter(item -> of(new ItemStack(item)) == this).count();
	}

	public static List<Tier> active(Player player) {
		return ALL.stream().flatMap(set -> {
			int worn = set.worn(player);
			return set.tiers.stream().filter(tier -> worn >= tier.pieces);
		}).toList();
	}
}
