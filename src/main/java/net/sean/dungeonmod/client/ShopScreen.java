package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Merchant;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Upgrade;

/** Trading with a merchant. What you already have unlocked is on the left, and what he's selling is on the right with prices. */
public class ShopScreen extends Screen {
	private static final int WIDE = 376, HIGH = 214, MINE = 144; // three across on the left, four on the right
	private static final int TAB = 37;
	private Merchant.Stock stock;
	private int tab;
	private final IconGrid grid = new IconGrid(), mine = new IconGrid();

	public ShopScreen(String text) {
		super(Component.literal("Shop"));
		stock(text);
	}

	/** After buying something, the same screen gets what's left. */
	void stock(String text) {
		stock = new Gson().fromJson(text, Merchant.Stock.class);
	}

	private int left() {
		return (width - WIDE) / 2;
	}

	private int top() {
		return Math.max(2, (height - HIGH) / 2);
	}

	private List<String> tabs() {
		List<String> tabs = new ArrayList<>(List.of("All"));
		if (stock.upgrades.size() > 10) {
			for (Upgrade.Kind kind : Upgrade.Kind.values()) {
				tabs.add(kind.label);
			}
		}
		return tabs;
	}

	/** Everything this player owns for good, the equipped ones first. */
	private List<IconGrid.Entry> unlocked() {
		List<Upgrade> on = Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST)));
		return Upgrade.ALL.stream().filter(upgrade -> ClientState.progress.owned.contains(upgrade.id()))
				.sorted(java.util.Comparator.<Upgrade>comparingInt(upgrade -> on.contains(upgrade) ? 0 : 1).thenComparing(upgrade -> -upgrade.rarity().ordinal()))
				.map(upgrade -> new IconGrid.Entry(upgrade.id(), upgrade.name(), upgrade.icon(), upgrade.rarity(), true, on.contains(upgrade) ? 1 : 0, on.contains(upgrade) ? "Equipped" : "", Ui.GREEN)).toList();
	}

	/** What's for sale that they don't have yet. */
	private List<IconGrid.Entry> entries() {
		List<IconGrid.Entry> entries = new ArrayList<>();
		int coins = ClientState.get(Field.COINS), floor = Math.max(1, ClientState.get(Field.DEEPEST));
		stock.upgrades.entrySet().stream().sorted(java.util.Comparator.comparing(entry -> Upgrade.byId(entry.getKey()).rarity())).forEach(entry -> {
			Upgrade upgrade = Upgrade.byId(entry.getKey());
			if (tab > 0 && upgrade.kind().ordinal() != tab - 1) {
				return;
			}
			if (ClientState.progress.owned.contains(upgrade.id())) {
				return; // it's on the left now
			}
			boolean locked = upgrade.locked(ClientState.progress, floor) != null;
			entries.add(new IconGrid.Entry(upgrade.id(), upgrade.name(), upgrade.icon(), upgrade.rarity(), !locked, locked ? 2 : 0,
					Ui.number(entry.getValue()), coins >= entry.getValue() ? Ui.GOLD : Ui.RED));
		});
		stock.run.forEach((id, price) -> {
			Boon boon = Boon.byId(id);
			entries.add(new IconGrid.Entry("run:" + id, boon.name(), boon.icon(), boon.rarity(), true, 0, Ui.number(price), coins >= price ? 0xFF8CD9FF : Ui.RED));
		});
		return entries;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = left(), y = top();
		Ui.panel(graphics, x, y, WIDE, HIGH, 0xE8B33C);
		graphics.text(font, stock.title, x + 9, y + 9, Ui.INK, true);
		String coins = Ui.number(ClientState.get(Field.COINS));
		graphics.text(font, coins, x + WIDE - 9 - font.width(coins), y + 9, Ui.GOLD, true);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/item/coin.png"), x + WIDE - 27 - font.width(coins), y + 5, 0, 0, 16, 16, 16, 16);
		int split = x + MINE + 8;
		List<IconGrid.Entry> unlocked = unlocked(), entries = entries();
		graphics.fill(x + 6, y + 23, x + MINE + 4, y + HIGH - 17, Ui.ROW);
		graphics.fill(split - 2, y + 23, split - 1, y + HIGH - 17, 0xFF4B3760);
		graphics.text(font, "Your upgrades", x + 10, y + 27, Ui.GREEN, false);
		String many = Integer.toString(unlocked.size());
		graphics.text(font, many, x + MINE - font.width(many), y + 27, Ui.DIM, false);
		List<String> tabs = tabs();
		if (tabs.size() > 1) {
			for (int i = 0; i < tabs.size(); i++) {
				Ui.button(graphics, font, tabs.get(i), split + 2 + i * TAB, y + 24, TAB - 2, 13, tab == i, true, mouseX, mouseY);
			}
		} else {
			graphics.text(font, "For sale", split + 4, y + 27, Ui.GOLD, false);
			Ui.tiny(graphics, font, stock.run.isEmpty() ? "Yours forever" : "Gold is forever, blue is for this dungeon", split + 52, y + 28, 0.75F, Ui.DIM);
		}
		mine.place(x + 7, y + 41, MINE - 3, HIGH - 61);
		mine.draw(graphics, font, unlocked, mouseX, mouseY);
		if (unlocked.isEmpty()) {
			Ui.small(graphics, font, "Nothing yet", x + MINE / 2F + 4, y + 90, 0.85F, Ui.FAINT);
		}
		grid.place(split + 2, y + 41, WIDE - MINE - 16, HIGH - 61);
		grid.draw(graphics, font, entries, mouseX, mouseY);
		if (entries.isEmpty()) {
			Ui.small(graphics, font, "Sold out", split + (WIDE - MINE) / 2F - 8, y + 90, 0.85F, Ui.FAINT);
		}
		int slots = Upgrade.slots(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST)));
		Ui.tiny(graphics, font, "Equipped: " + Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST))).size() + " of " + slots + ". Buying one doesn't equip it. Press "
				+ DungeonModClient.CHARACTER.getTranslatedKeyMessage().getString() + " for that.", x + 9, y + HIGH - 13, 0.8F, Ui.DIM);
		IconGrid.Entry entry = grid.at(entries, mouseX, mouseY), own = mine.at(unlocked, mouseX, mouseY);
		if (own != null) {
			graphics.setComponentTooltipForNextFrame(font, CharacterScreen.tip(Upgrade.byId(own.id()), Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST))), -1), mouseX, mouseY);
			return;
		}
		if (entry == null) {
			return;
		}
		if (entry.id().startsWith("run:")) {
			int price = stock.run.get(entry.id().substring(4));
			graphics.setComponentTooltipForNextFrame(font, CharacterScreen.tip(Boon.byId(entry.id().substring(4)), Ui.number(price) + " coins, for this dungeon only",
					ClientState.get(Field.COINS) < price ? "Not enough coins" : "Click to buy"), mouseX, mouseY);
		} else {
			graphics.setComponentTooltipForNextFrame(font, CharacterScreen.tip(Upgrade.byId(entry.id()), Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST))), stock.upgrades.get(entry.id())), mouseX, mouseY);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		List<String> tabs = tabs();
		for (int i = 0; i < tabs.size() && tabs.size() > 1; i++) {
			if (Ui.over(event.x(), event.y(), left() + MINE + 10 + i * TAB, top() + 24, TAB - 2, 13)) {
				tab = i;
				StatsPanel.tap(minecraft);
				return true;
			}
		}
		IconGrid.Entry own = mine.at(unlocked(), event.x(), event.y());
		if (own != null) { // in and out of a slot, the server says no outside of town
			boolean on = Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST))).stream().anyMatch(upgrade -> upgrade.id().equals(own.id()));
			ClientPlayNetworking.send(new Net.Act(on ? "unequip" : "upgrade", own.id()));
			StatsPanel.tap(minecraft);
			return true;
		}
		IconGrid.Entry entry = grid.at(entries(), event.x(), event.y());
		if (entry != null) {
			boolean run = entry.id().startsWith("run:");
			if (run || !ClientState.progress.owned.contains(entry.id())) {
				ClientPlayNetworking.send(new Net.Act("buy", stock.npc + ":" + (run ? entry.id() : "up:" + entry.id())));
				StatsPanel.tap(minecraft);
			}
			return true;
		}
		return super.mouseClicked(event, twice);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
		return grid.scroll(mouseX, mouseY, amount, entries().size()) || mine.scroll(mouseX, mouseY, amount, unlocked().size()) || super.mouseScrolled(mouseX, mouseY, sideways, amount);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
