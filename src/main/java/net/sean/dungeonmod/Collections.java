package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/** What beating the same boss again and again is worth. Everyone counts and claims by themselves. */
public final class Collections {
	/** One prize. Any of these can be left out. */
	public record Prize(int essence, int aether, int coins, String upgrade, String title, net.minecraft.world.item.Item unique) {
		public String text() {
			List<String> parts = new ArrayList<>();
			if (upgrade != null) {
				parts.add("Upgrade: " + Upgrade.byId(upgrade).name());
			}
			if (unique != null) {
				parts.add(new ItemStack(unique).getHoverName().getString());
			}
			if (title != null) {
				parts.add("Title: " + title);
			}
			if (coins > 0) {
				parts.add(coins + " coins");
			}
			if (essence > 0) {
				parts.add(essence + " Essence");
			}
			if (aether > 0) {
				parts.add(aether + " Aether");
			}
			return String.join(", ", parts);
		}
	}

	private Collections() {
	}

	/** One prize for each number in Config's list of kills. The permanent upgrade comes early, so nobody has to grind for it. */
	private static List<Prize> prizes(int floor, String upgrade, String title, net.minecraft.world.item.Item unique) {
		return List.of(new Prize(10 * floor, 0, 150 * floor, null, null, null), new Prize(0, 3 * floor, 0, upgrade, null, null), new Prize(40 * floor, 6 * floor, 600 * floor, null, null, null),
				new Prize(0, 0, 0, null, null, unique), new Prize(150 * floor, 30 * floor, 0, null, title, null));
	}

	private static final Map<String, List<Prize>> ALL = Map.ofEntries(
			Map.entry("hollow_stag", prizes(1, null, "Antlerbreaker", ModItems.HEARTWOOD_LOCKET)),
			Map.entry("reliquary", prizes(2, null, "Tomb Raider", ModItems.MORTAR)),
			Map.entry("aurelia", prizes(4, null, "Last Suitor", ModItems.HOURGLASS)),
			Map.entry("hanged_seraph", prizes(3, null, "Stringcutter", ModItems.WIDOWS_CHAIN)),
			Map.entry("throne_knight", prizes(6, null, "Kingbreaker", ModItems.SINGULARITY)),
			Map.entry("unburied", prizes(1, "unburied_will", "The Gravedigger", ModItems.UNBURIED_GREATSWORD)),
			Map.entry("old_root", prizes(2, "old_growth", "Rootcutter", ModItems.HEARTWOOD_LOCKET)),
			Map.entry("widow", prizes(3, "unchained", "Chainbearer", ModItems.WIDOWS_CHAIN)),
			Map.entry("twins", prizes(4, "two_as_one", "Third Brother", ModItems.TWIN_BAND)),
			Map.entry("magister", prizes(5, "last_lesson", "Last Student", ModItems.SINGULARITY)));

	public static List<Prize> of(String boss) {
		return ALL.getOrDefault(boss, List.of());
	}

	public static boolean isClaimed(Progress progress, String boss, int which) {
		return progress.claimed.getOrDefault(boss, List.of()).contains(which);
	}

	public static boolean isReached(Progress progress, String boss, int which) {
		int[] kills = Config.get().collections.kills;
		return which >= 0 && which < kills.length && progress.bosses.getOrDefault(boss, 0) >= kills[which];
	}

	static void beaten(Hero hero, String boss) {
		int now = hero.progress.bosses.merge(boss, 1, Integer::sum);
		for (int kills : Config.get().collections.kills) {
			if (kills == now && !of(boss).isEmpty()) {
				Net.tell(hero.player, "notice", "Collection reward|" + Bosses.byId(boss).name() + " beaten " + now + (now == 1 ? " time" : " times") + ". Claim it in the character menu|" + 0xFFD35C);
			}
		}
		hero.save();
	}

	/** which is the boss, then the milestone's place in the list: widow:1 */
	static void claim(Hero hero, String which) {
		String[] parts = which.split(":");
		if (parts.length != 2 || !parts[1].matches("\\d")) {
			return;
		}
		int at = Integer.parseInt(parts[1]);
		List<Prize> prizes = of(parts[0]);
		if (at >= prizes.size() || !isReached(hero.progress, parts[0], at) || isClaimed(hero.progress, parts[0], at) || Dungeon.isFighting(hero.player)) {
			return;
		}
		hero.progress.claimed.computeIfAbsent(parts[0], key -> new ArrayList<>()).add(at);
		Prize prize = prizes.get(at);
		hero.progress.essence += prize.essence;
		hero.progress.aether += prize.aether;
		Hero.addCoins(hero.player, prize.coins);
		if (prize.upgrade != null) {
			hero.progress.own(prize.upgrade);
		}
		if (prize.title != null && !hero.progress.titles.contains(prize.title)) {
			hero.progress.titles.add(prize.title);
		}
		if (prize.unique != null) {
			hero.take(Loot.unique(prize.unique, Bosses.byId(parts[0]).floor(), hero.player.getRandom()));
		}
		hero.save();
		hero.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.6F, 1.2F);
		Net.tell(hero.player, "notice", "Claimed|" + prize.text() + "|" + 0xFFD35C);
	}
}
