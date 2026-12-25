package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.Bosses;
import net.sean.dungeonmod.Collections;
import net.sean.dungeonmod.Config;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Progress;
import net.sean.dungeonmod.Rarity;
import net.sean.dungeonmod.Sacrifice;
import net.sean.dungeonmod.Upgrade;

/**
 * Everything about your build that isn't gear or skills: the upgrades you own and which ones are on, which rewards can come up
 * in a run, how often you beat each boss, and what this run has given you. Looking is always fine. Changing things is for town.
 */
public class CharacterScreen extends Screen {
	static final int WIDE = 396, HIGH = 222;

	private enum Tab {
		UPGRADES("Unlocked Upgrades"), REWARDS("Reward Pool"), BOSSES("Boss Collections"), RUN("This Run");

		final String label;

		Tab(String label) {
			this.label = label;
		}
	}

	private static Tab tab = Tab.UPGRADES;
	// Filters are remembered while the game is open.
	private static int kind, rarity, status, hero, sort;
	private static final String[] STATUS = {"Unlocked", "Equipped", "Not equipped", "Locked", "All"}, SORT = {"Rarity", "Type", "Newest"};

	private final IconGrid grid = new IconGrid();
	/** The upgrade that needs a slot while all of them are full. */
	private String replacing;

	public CharacterScreen(String which) {
		super(Component.literal("Character"));
		switch (which) {
			case "upgrades" -> tab = Tab.UPGRADES;
			case "rewards" -> tab = Tab.REWARDS;
			case "bosses" -> tab = Tab.BOSSES;
			case "run" -> tab = Tab.RUN;
			default -> {
			}
		}
	}

	private static Progress mine() {
		return ClientState.progress;
	}

	private static int floor() {
		return Math.max(1, ClientState.get(Field.DEEPEST));
	}

	/** Not in the middle of a run. */
	private static boolean canChange() {
		return ClientState.get(Field.READY) != 2;
	}

	private int left() {
		return (width - WIDE) / 2;
	}

	private int top() {
		return Math.max(2, (height - HIGH) / 2);
	}

	// ---- What's in each grid ----

	private List<IconGrid.Entry> upgrades() {
		List<Upgrade> equipped = Upgrade.equipped(mine(), floor());
		List<Upgrade> shown = new ArrayList<>(Upgrade.ALL.stream().filter(upgrade -> {
			boolean owned = mine().owned.contains(upgrade.id()), on = equipped.contains(upgrade);
			boolean fits = switch (status) {
				case 0 -> owned;
				case 1 -> on;
				case 2 -> owned && !on;
				case 3 -> !owned;
				default -> true;
			};
			return fits && (kind == 0 || upgrade.kind().ordinal() == kind - 1) && (rarity == 0 || upgrade.rarity().ordinal() == rarity - 1)
					&& (hero == 0 || (hero == HeroClass.values().length + 1 ? upgrade.hero() == null : upgrade.hero() == HeroClass.values()[hero - 1]));
		}).toList());
		shown.sort(switch (sort) {
			case 1 -> Comparator.comparing(Upgrade::kind).thenComparing(Upgrade::rarity);
			case 2 -> Comparator.comparingInt(upgrade -> -mine().owned.indexOf(upgrade.id()));
			default -> Comparator.comparing(Upgrade::rarity).thenComparing(Upgrade::kind);
		});
		return shown.stream().map(upgrade -> {
			boolean owned = mine().owned.contains(upgrade.id());
			return new IconGrid.Entry(upgrade.id(), upgrade.name(), upgrade.icon(), upgrade.rarity(), owned, equipped.contains(upgrade) ? 1 : owned ? 0 : 2, "", 0);
		}).toList();
	}

	private List<IconGrid.Entry> rewards() {
		List<Boon> pool = Boon.pool(mine(), floor());
		return Boon.all(mine().heroClass()).stream().sorted(Comparator.comparingInt((Boon boon) -> boon.locked(mine(), floor()) == null ? 0 : 1).thenComparing(boon -> boon.hero() == null ? 1 : 0)
				.thenComparing(Boon::rarity)).map(boon -> new IconGrid.Entry(boon.id(), boon.name(), boon.icon(), boon.rarity(), boon.locked(mine(), floor()) == null && pool.contains(boon),
						boon.locked(mine(), floor()) != null ? 2 : pool.contains(boon) ? 1 : 0, "", 0)).toList();
	}

	private List<IconGrid.Entry> run() {
		List<IconGrid.Entry> entries = new ArrayList<>();
		for (Sacrifice card : ClientState.sacrifices) {
			entries.add(new IconGrid.Entry("card:" + card.id(), card.name(), card.icon(), card.rarity(), true, 0, "Altar", 0xFFE8C87A));
		}
		List<String> seen = new ArrayList<>();
		for (Boon boon : ClientState.boons) {
			if (!seen.contains(boon.id())) {
				seen.add(boon.id());
				long many = ClientState.boons.stream().filter(boon::equals).count();
				entries.add(new IconGrid.Entry(boon.id(), boon.name(), boon.icon(), boon.rarity(), true, 0, many > 1 ? "x" + many : "", Ui.GOLD));
			}
		}
		return entries;
	}

	private List<IconGrid.Entry> entries() {
		return switch (tab) {
			case UPGRADES -> upgrades();
			case REWARDS -> rewards();
			case RUN -> run();
			case BOSSES -> List.of();
		};
	}

	// ---- Drawing ----

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = left(), y = top();
		Ui.panel(graphics, x, y, WIDE, HIGH, mine().heroClass().color);
		for (Tab one : Tab.values()) {
			Ui.button(graphics, font, one.label, x + 6 + one.ordinal() * 97, y + 7, 94, 16, tab == one, true, mouseX, mouseY);
		}
		switch (tab) {
			case UPGRADES -> upgradesTab(graphics, x, y, mouseX, mouseY);
			case REWARDS -> rewardsTab(graphics, x, y, mouseX, mouseY);
			case BOSSES -> bossesTab(graphics, x, y, mouseX, mouseY);
			case RUN -> runTab(graphics, x, y, mouseX, mouseY);
		}
	}

	private String filter(int which) {
		return switch (which) {
			case 0 -> "Type: " + (kind == 0 ? "All" : Upgrade.Kind.values()[kind - 1].label);
			case 1 -> "Rarity: " + (rarity == 0 ? "All" : Rarity.values()[rarity - 1].label);
			case 2 -> "Show: " + STATUS[status];
			case 3 -> "Class: " + (hero == 0 ? "All" : hero > HeroClass.values().length ? "Universal" : HeroClass.values()[hero - 1].label);
			default -> "Sort: " + SORT[sort];
		};
	}

	private int[] slot(int i) {
		return new int[] {left() + 9 + i % 3 * 31, top() + 62 + i / 3 * 32};
	}

	private void upgradesTab(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		for (int i = 0; i < 5; i++) {
			Ui.button(graphics, font, filter(i), x + 6 + i * 77, y + 27, 75, 14, false, true, mouseX, mouseY);
		}
		// What's on, on the left.
		List<Upgrade> equipped = Upgrade.equipped(mine(), floor());
		int slots = Upgrade.slots(mine(), floor());
		graphics.fill(x + 5, y + 45, x + 104, y + HIGH - 5, Ui.ROW);
		Ui.small(graphics, font, equipped.size() + " / " + slots + " equipped", x + 54, y + 50, 0.9F, equipped.size() >= slots ? Ui.GOLD : Ui.INK);
		Upgrade over = null;
		for (int i = 0; i < 9; i++) {
			int[] at = slot(i);
			boolean open = i < slots;
			Upgrade in = i < equipped.size() ? equipped.get(i) : null;
			boolean here = Ui.over(mouseX, mouseY, at[0], at[1], 28, 28);
			if (in != null) {
				Ui.circle(graphics, at[0], at[1], 28, in.icon(), in.rarity().color, true, here || replacing != null);
				over = here ? in : over;
			} else {
				Ui.circle(graphics, at[0], at[1], 28, open ? null : "lock", 0x5A4A66, false, false);
			}
		}
		String next = !canChange() ? "You can change these in town" : replacing != null ? "All slots are full. Pick which one to take out for " + Upgrade.byId(replacing).name() + ", or press Esc" : Upgrade.nextSlot(mine(), floor());
		if (next != null) {
			int line = y + 162;
			for (String part : Ui.wrap(font, next, 120)) {
				Ui.small(graphics, font, part, x + 54, line, 0.75F, replacing != null ? Ui.GOLD : Ui.DIM);
				line += 8;
			}
		}
		List<IconGrid.Entry> entries = upgrades();
		grid.place(x + 109, y + 46, WIDE - 114, HIGH - 52);
		grid.draw(graphics, font, entries, mouseX, mouseY);
		if (entries.isEmpty()) {
			Ui.small(graphics, font, mine().owned.isEmpty() ? "Buy some from the Upgrade Merchant in town" : "Nothing fits these filters", x + 250, y + 100, 0.9F, Ui.DIM);
		}
		IconGrid.Entry entry = grid.at(entries, mouseX, mouseY);
		over = entry == null ? over : Upgrade.byId(entry.id());
		if (over != null) {
			graphics.setComponentTooltipForNextFrame(font, tip(over, equipped, -1), mouseX, mouseY);
		}
	}

	/** Everything there is to say about an upgrade. price is what it costs here, or -1 outside a shop. */
	static List<Component> tip(Upgrade upgrade, List<Upgrade> equipped, int price) {
		boolean owned = mine().owned.contains(upgrade.id()), on = equipped.contains(upgrade);
		String locked = upgrade.locked(mine(), floor());
		String kind = upgrade.kind().label + (upgrade.school() == null ? "" : ", " + upgrade.school().label) + (upgrade.hero() == null ? "" : ", " + upgrade.hero().label + " only");
		List<String> lines = new ArrayList<>(upgrade.lines());
		if (upgrade.clash() != null) {
			Upgrade.ALL.stream().filter(other -> other != upgrade && upgrade.clash().equals(other.clash())).forEach(other -> lines.add("Can't be used with " + other.name() + "."));
		}
		String state = on ? "Equipped" : owned ? "Unlocked" : price >= 0 ? Ui.number(price) + " coins" : upgrade.source();
		String action = price >= 0 ? owned ? "You already have this" : locked != null ? locked : ClientState.get(Field.COINS) < price ? "Not enough coins" : "Click to buy it for good"
				: !owned ? locked == null ? "" : locked : !canChange() ? "" : on ? "Click to take it out" : "Click to equip";
		return Ui.tip(Ui.game().font, upgrade.name(), upgrade.rarity(), kind, lines, state, action);
	}

	static List<Component> tip(Boon boon, String state, String action) {
		List<String> lines = new ArrayList<>(boon.lines());
		if (!boon.partners().isEmpty()) {
			lines.add("Works with " + String.join(" and ", boon.partners()) + ".");
		}
		return Ui.tip(Ui.game().font, boon.name(), boon.rarity(), boon.hero() == null ? "" : boon.hero().label, lines, state, action);
	}

	private void rewardsTab(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		List<Boon> pool = Boon.pool(mine(), floor());
		Ui.tiny(graphics, font, "These can come up when you pick 1 of 3 in a dungeon.", x + 8, y + 29, 0.85F, Ui.DIM);
		String count = pool.size() + " of " + Config.get().rewards.pool + " picked";
		graphics.text(font, count, x + WIDE - 8 - font.width(count), y + 28, pool.size() >= Config.get().rewards.pool ? Ui.GOLD : Ui.INK, false);
		List<IconGrid.Entry> entries = rewards();
		grid.place(x + 6, y + 42, WIDE - 12, HIGH - 48);
		grid.draw(graphics, font, entries, mouseX, mouseY);
		IconGrid.Entry entry = grid.at(entries, mouseX, mouseY);
		if (entry != null) {
			Boon boon = Boon.byId(entry.id());
			String locked = boon.locked(mine(), floor());
			boolean in = pool.contains(boon);
			graphics.setComponentTooltipForNextFrame(font, tip(boon, locked != null ? locked : in ? "In your pool" : "Left out", locked != null ? "" : !canChange() ? "You can change this in town"
					: in ? pool.size() <= Config.get().rewards.least ? "You need at least " + Config.get().rewards.least : "Click to leave it out" : pool.size() >= Config.get().rewards.pool ? "Take another one out first" : "Click to put it in"), mouseX, mouseY);
		}
	}

	private int bossRow(int i) {
		return top() + 29 + i * 31;
	}

	private void bossesTab(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		int[] kills = Config.get().collections.kills;
		for (int i = 0; i < Bosses.ALL.size(); i++) {
			Bosses.Boss boss = Bosses.ALL.get(i);
			int row = bossRow(i), beaten = mine().bosses.getOrDefault(boss.id(), 0);
			boolean known = beaten > 0 || floor() >= boss.floor();
			graphics.fill(x + 6, row, x + WIDE - 6, row + 29, Ui.ROW);
			graphics.fill(x + 6, row, x + 9, row + 29, known ? 0xFF000000 | boss.color() : 0xFF3A3042);
			graphics.text(font, known ? boss.name() : "???", x + 15, row + 5, known ? Ui.INK : Ui.FAINT, false);
			int next = java.util.Arrays.stream(kills).filter(need -> need > beaten).findFirst().orElse(0);
			Ui.tiny(graphics, font, "Floor " + boss.floor() + ".  Beaten " + beaten + (beaten == 1 ? " time" : " times") + (next > 0 ? ", next reward at " + next : ""), x + 15, row + 17, 0.75F, Ui.DIM);
			for (int m = 0; m < Math.min(kills.length, Collections.of(boss.id()).size()); m++) {
				int cx = x + 210 + m * 36;
				boolean claimed = Collections.isClaimed(mine(), boss.id(), m), ready = !claimed && Collections.isReached(mine(), boss.id(), m), here = Ui.over(mouseX, mouseY, cx, row + 2, 25, 25);
				float pulse = ready ? 1 + (float) Math.sin(net.minecraft.util.Util.getMillis() / 200.0) : 0;
				Ui.circle(graphics, cx - pulse / 2, row + 2 - pulse / 2, 25 + pulse, null, ready ? 0xFFD35C : claimed ? 0x7BE07A : 0x6A6072, ready || claimed, here);
				Ui.small(graphics, font, claimed ? "Got it" : Integer.toString(kills[m]), cx + 12.5F, row + 11, claimed ? 0.6F : 1, ready || claimed ? Ui.INK : Ui.FAINT);
				if (here) {
					List<Component> lines = new ArrayList<>();
					lines.add(Component.literal("Beat " + boss.name() + " " + kills[m] + (kills[m] == 1 ? " time" : " times")).withStyle(net.minecraft.ChatFormatting.WHITE));
					Ui.wrap(font, Collections.of(boss.id()).get(m).text(), 190).forEach(line -> lines.add(Component.literal(line).withStyle(net.minecraft.ChatFormatting.GOLD)));
					lines.add(Component.literal(claimed ? "Claimed" : ready ? canChange() ? "Click to claim" : "Claim it in town" : beaten + " of " + kills[m]).withStyle(ready ? net.minecraft.ChatFormatting.AQUA : net.minecraft.ChatFormatting.GRAY));
					graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
				}
			}
		}
		if (!mine().titles.isEmpty()) {
			Ui.tiny(graphics, font, "Titles: " + String.join(", ", mine().titles), x + 8, y + HIGH - 8, 0.6F, Ui.GOLD);
		}
	}

	private void runTab(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		List<IconGrid.Entry> entries = run();
		boolean in = ClientState.get(Field.READY) == 2;
		Ui.tiny(graphics, font, in ? "Gone when you leave this dungeon. Your permanent upgrades are separate." : "Upgrades you find in a dungeon show up here while you're in it.", x + 8, y + 29, 0.85F, Ui.DIM);
		grid.place(x + 6, y + 42, WIDE - 12, HIGH - 92);
		grid.draw(graphics, font, entries, mouseX, mouseY);
		// Ones that work together, spelled out.
		List<String> pairs = new ArrayList<>();
		ClientState.boons.stream().filter(boon -> boon.tag() != null).map(Boon::tag).distinct().forEach(tag -> {
			List<String> names = ClientState.boons.stream().filter(boon -> tag.equals(boon.tag())).map(Boon::name).distinct().toList();
			if (names.size() > 1) {
				pairs.add(tag + ": " + String.join(" + ", names));
			}
		});
		graphics.fill(x + 6, y + HIGH - 46, x + WIDE - 6, y + HIGH - 6, Ui.ROW);
		Ui.tiny(graphics, font, "Working together", x + 11, y + HIGH - 42, 0.85F, Ui.GOLD);
		for (int i = 0; i < Math.max(1, Math.min(3, pairs.size())); i++) {
			Ui.tiny(graphics, font, pairs.isEmpty() ? "Nothing yet. Upgrades say which others they go with." : pairs.get(i), x + 11, y + HIGH - 32 + i * 9, 0.8F, Ui.DIM);
		}
		IconGrid.Entry entry = grid.at(entries, mouseX, mouseY);
		if (entry == null) {
			return;
		}
		if (entry.id().startsWith("card:")) {
			Sacrifice card = Sacrifice.byId(entry.id().substring(5));
			graphics.setComponentTooltipForNextFrame(font, Ui.tip(font, card.name(), card.rarity(), "Runic Altar", List.of("+ " + card.gain(), "- " + card.cost()), "Until this dungeon ends", ""), mouseX, mouseY);
		} else {
			graphics.setComponentTooltipForNextFrame(font, tip(Boon.byId(entry.id()), "Until this dungeon ends", ""), mouseX, mouseY);
		}
	}

	// ---- Clicking ----

	private static void send(String what, String which) {
		ClientPlayNetworking.send(new Net.Act(what, which));
		StatsPanel.tap(Ui.game());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		double mx = event.x(), my = event.y();
		int x = left(), y = top();
		for (Tab one : Tab.values()) {
			if (Ui.over(mx, my, x + 6 + one.ordinal() * 97, y + 7, 94, 16)) {
				tab = one;
				replacing = null;
				StatsPanel.tap(minecraft);
				return true;
			}
		}
		if (tab == Tab.UPGRADES) {
			for (int i = 0; i < 5; i++) {
				if (Ui.over(mx, my, x + 6 + i * 77, y + 27, 75, 14)) {
					cycle(i, event.button() == 1 ? -1 : 1);
					StatsPanel.tap(minecraft);
					return true;
				}
			}
			List<Upgrade> equipped = Upgrade.equipped(mine(), floor());
			for (int i = 0; i < equipped.size(); i++) {
				int[] at = slot(i);
				if (Ui.over(mx, my, at[0], at[1], 28, 28) && canChange()) {
					if (replacing != null) {
						send("upgrade", replacing + ":" + equipped.get(i).id());
						replacing = null;
					} else {
						send("unequip", equipped.get(i).id());
					}
					return true;
				}
			}
		}
		if (tab == Tab.BOSSES) {
			for (int i = 0; i < Bosses.ALL.size(); i++) {
				for (int m = 0; m < Collections.of(Bosses.ALL.get(i).id()).size(); m++) {
					if (Ui.over(mx, my, x + 210 + m * 36, bossRow(i) + 2, 25, 25) && Collections.isReached(mine(), Bosses.ALL.get(i).id(), m) && canChange()) {
						send("claim", Bosses.ALL.get(i).id() + ":" + m);
						return true;
					}
				}
			}
			return true;
		}
		IconGrid.Entry entry = grid.at(entries(), mx, my);
		if (entry == null || !canChange()) {
			return super.mouseClicked(event, twice);
		}
		if (tab == Tab.REWARDS) {
			send("pool", entry.id());
		} else if (tab == Tab.UPGRADES && mine().owned.contains(entry.id())) {
			List<Upgrade> equipped = Upgrade.equipped(mine(), floor());
			Upgrade upgrade = Upgrade.byId(entry.id()), clash = upgrade.clashing(equipped);
			if (equipped.contains(upgrade)) {
				send("unequip", entry.id());
			} else if (clash != null) { // they can't both be on, so one takes the other's place
				send("upgrade", entry.id() + ":" + clash.id());
			} else if (equipped.size() < Upgrade.slots(mine(), floor())) {
				send("upgrade", entry.id());
			} else {
				replacing = entry.id();
			}
		}
		return true;
	}

	private static void cycle(int which, int by) {
		switch (which) {
			case 0 -> kind = Math.floorMod(kind + by, Upgrade.Kind.values().length + 1);
			case 1 -> rarity = Math.floorMod(rarity + by, Rarity.values().length + 1);
			case 2 -> status = Math.floorMod(status + by, STATUS.length);
			case 3 -> hero = Math.floorMod(hero + by, HeroClass.values().length + 2);
			default -> sort = Math.floorMod(sort + by, SORT.length);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
		return grid.scroll(mouseX, mouseY, amount, entries().size()) || super.mouseScrolled(mouseX, mouseY, sideways, amount);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (replacing != null && event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE) {
			replacing = null;
			return true;
		}
		if (DungeonModClient.CHARACTER.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
