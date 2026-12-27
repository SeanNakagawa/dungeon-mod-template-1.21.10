package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Unique items, by who drops them. Each player rolls for each one by themselves. To add one, add a line. */
public final class Drops {
	public record Entry(Item item, double chance) {
	}

	/** Bosses by their id, minibosses by name, and "elite" and "secret". */
	private static final Map<String, List<Entry>> POOLS = Map.ofEntries(
			Map.entry("gate_warden", List.of(new Entry(ModItems.WARDENS_OATH, 0.08), new Entry(ModItems.BELLOWS, 0.05), new Entry(ModItems.MORTAR, 0.05))),
			Map.entry("unburied", List.of(new Entry(ModItems.UNBURIED_GREATSWORD, 0.12), new Entry(ModItems.HOOK_SWORDS, 0.03), new Entry(ModItems.CRIMSON_CHALICE, 0.05))),
			Map.entry("old_root", List.of(new Entry(ModItems.HEARTWOOD_LOCKET, 0.12), new Entry(ModItems.BELLOWS, 0.06), new Entry(ModItems.STARFALL_CODEX, 0.05))),
			Map.entry("widow", List.of(new Entry(ModItems.WIDOWS_CHAIN, 0.12), new Entry(ModItems.MORTAR, 0.06), new Entry(ModItems.RAZOR_WHIP, 0.03), new Entry(ModItems.RIFTBLADE, 0.05))),
			Map.entry("twins", List.of(new Entry(ModItems.TWIN_BAND, 0.12), new Entry(ModItems.HOURGLASS, 0.06), new Entry(ModItems.HOOK_SWORDS, 0.1))),
			Map.entry("magister", List.of(new Entry(ModItems.MAGISTERS_EYE, 0.12), new Entry(ModItems.SINGULARITY, 0.08), new Entry(ModItems.HOURGLASS, 0.05), new Entry(ModItems.RIFTBLADE, 0.05), new Entry(ModItems.STARFALL_CODEX, 0.05))),
			Map.entry("hollow_stag", List.of(new Entry(ModItems.WARDENS_OATH, 0.06), new Entry(ModItems.HEARTWOOD_LOCKET, 0.06), new Entry(ModItems.BELLOWS, 0.04))),
			Map.entry("reliquary", List.of(new Entry(ModItems.MORTAR, 0.08), new Entry(ModItems.TWIN_BAND, 0.06), new Entry(ModItems.WIDOWS_CHAIN, 0.05))),
			Map.entry("aurelia", List.of(new Entry(ModItems.HOURGLASS, 0.12), new Entry(ModItems.MAGISTERS_EYE, 0.06), new Entry(ModItems.SINGULARITY, 0.04))),
			Map.entry("hanged_seraph", List.of(new Entry(ModItems.WIDOWS_CHAIN, 0.08), new Entry(ModItems.HEARTWOOD_LOCKET, 0.08), new Entry(ModItems.STARFALL_CODEX, 0.06))),
			Map.entry("throne_knight", List.of(new Entry(ModItems.UNBURIED_GREATSWORD, 0.15), new Entry(ModItems.MAGISTERS_EYE, 0.15), new Entry(ModItems.SINGULARITY, 0.12), new Entry(ModItems.HOURGLASS, 0.1))),
			Map.entry("Headsman", List.of(new Entry(ModItems.GATEBREAKER, 0.06))),
			Map.entry("Lantern Procession", List.of(new Entry(ModItems.BELLOWS, 0.05))),
			Map.entry("Pallbearer", List.of(new Entry(ModItems.HEARTWOOD_LOCKET, 0.05))),
			Map.entry("Gatekeeper", List.of(new Entry(ModItems.WIDOWS_CHAIN, 0.05))),
			Map.entry("Marrowbloom", List.of(new Entry(ModItems.BROKEN_CREST, 0.06))),
			Map.entry("Mycelial Choir", List.of(new Entry(ModItems.HEARTWOOD_LOCKET, 0.05))),
			Map.entry("Dreadringer", List.of(new Entry(ModItems.GATEBREAKER, 0.06))),
			Map.entry("elite", List.of(new Entry(ModItems.BROKEN_CREST, 0.002), new Entry(ModItems.WARDENS_OATH, 0.001))),
			Map.entry("secret", List.of(new Entry(ModItems.HEARTWOOD_LOCKET, 1), new Entry(ModItems.BROKEN_CREST, 1), new Entry(ModItems.WARDENS_OATH, 1), new Entry(ModItems.CRIMSON_CHALICE, 0.5), new Entry(ModItems.BELLOWS, 0.4), new Entry(ModItems.MORTAR, 0.4))));

	private Drops() {
	}

	public static List<Entry> pool(String source) {
		return POOLS.getOrDefault(source, List.of());
	}

	/** Every unique this player gets this time, usually none. */
	public static List<ItemStack> roll(String source, int floor, float luck, HeroClass hero, RandomSource random) {
		List<ItemStack> won = new ArrayList<>();
		for (Entry entry : pool(source)) {
			if (random.nextFloat() < Math.min(0.5, entry.chance * luck)) {
				won.add(Loot.unique(entry.item, floor, random));
			}
		}
		return won;
	}

	/** Exactly one, with the chances as weights. */
	public static ItemStack one(String source, int floor, RandomSource random) {
		double left = random.nextDouble() * pool(source).stream().mapToDouble(Entry::chance).sum();
		for (Entry entry : pool(source)) {
			left -= entry.chance;
			if (left <= 0) {
				return Loot.unique(entry.item, floor, random);
			}
		}
		return ItemStack.EMPTY;
	}
}
