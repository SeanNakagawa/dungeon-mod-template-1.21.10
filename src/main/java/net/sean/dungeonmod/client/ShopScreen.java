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

/** What a merchant sells: round icons with prices, sorted into tabs. Things you own and things you can't have yet are clearly marked. */
public class ShopScreen extends Screen {
	private static final int WIDE = 372, HIGH = 214;
	private Merchant.Stock stock;
	private int tab;
	private final IconGrid grid = new IconGrid();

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

	private List<IconGrid.Entry> entries() {
		List<IconGrid.Entry> entries = new ArrayList<>();
		int coins = ClientState.get(Field.COINS), floor = Math.max(1, ClientState.get(Field.DEEPEST));
		stock.upgrades.entrySet().stream().sorted(java.util.Comparator.comparing(entry -> Upgrade.byId(entry.getKey()).rarity())).forEach(entry -> {
			Upgrade upgrade = Upgrade.byId(entry.getKey());
			if (tab > 0 && upgrade.kind().ordinal() != tab - 1) {
				return;
			}
			boolean owned = ClientState.progress.owned.contains(upgrade.id()), locked = upgrade.locked(ClientState.progress, floor) != null;
			entries.add(new IconGrid.Entry(upgrade.id(), upgrade.name(), upgrade.icon(), upgrade.rarity(), !locked, owned ? 1 : locked ? 2 : 0,
					owned ? "Unlocked" : Ui.number(entry.getValue()), owned ? Ui.GREEN : coins >= entry.getValue() ? Ui.GOLD : Ui.RED));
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
		List<String> tabs = tabs();
		if (tabs.size() > 1) {
			for (int i = 0; i < tabs.size(); i++) {
				Ui.button(graphics, font, tabs.get(i), x + 7 + i * 60, y + 23, 57, 14, tab == i, true, mouseX, mouseY);
			}
		} else {
			Ui.tiny(graphics, font, stock.run.isEmpty() ? "Yours forever once you buy them. Equip them in town." : "Gold prices are yours forever. Blue ones only last for this dungeon.", x + 9, y + 25, 0.85F, Ui.DIM);
		}
		List<IconGrid.Entry> entries = entries();
		grid.place(x + 7, y + 42, WIDE - 14, HIGH - 62);
		grid.draw(graphics, font, entries, mouseX, mouseY);
		int slots = Upgrade.slots(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST)));
		Ui.tiny(graphics, font, "Equipped: " + Upgrade.equipped(ClientState.progress, Math.max(1, ClientState.get(Field.DEEPEST))).size() + " of " + slots + ". Buying one doesn't equip it. Press "
				+ DungeonModClient.CHARACTER.getTranslatedKeyMessage().getString() + " for that.", x + 9, y + HIGH - 13, 0.8F, Ui.DIM);
		IconGrid.Entry entry = grid.at(entries, mouseX, mouseY);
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
			if (Ui.over(event.x(), event.y(), left() + 7 + i * 60, top() + 23, 57, 14)) {
				tab = i;
				StatsPanel.tap(minecraft);
				return true;
			}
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
		return grid.scroll(mouseX, mouseY, amount, entries().size()) || super.mouseScrolled(mouseX, mouseY, sideways, amount);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
