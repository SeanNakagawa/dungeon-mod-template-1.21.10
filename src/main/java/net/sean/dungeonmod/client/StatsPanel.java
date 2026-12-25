package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.mixin.ContainerScreenAccessor;
import net.sean.dungeonmod.mixin.SlotAccessor;

/**
 * Stats in the inventory. Five picked ones sit where the crafting grid was, and a button folds out all of them,
 * where clicking one pins or unpins it.
 */
public final class StatsPanel {
	// Inside the inventory picture: the part that held the crafting grid.
	private static final int GRID_X = 95, GRID_Y = 6, GRID_WIDE = 76, GRID_HIGH = 73;
	private static final int INVENTORY = 176, WIDEST = 142, HIGH = 166, ROW = 11, TOP = 58;
	private static final int INK = 0xFF404040, PAPER = 0xFFC6C6C6;

	private static boolean open;
	private static int scroll;
	private static int wide = WIDEST; // narrower when the window is small

	private StatsPanel() {
	}

	static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof InventoryScreen inventory)) {
				return;
			}
			// The grid is gone, so its slots move out of reach and the recipe book has nothing to do.
			for (int i = 0; i <= 4; i++) {
				((SlotAccessor) inventory.getMenu().getSlot(i)).dungeon$setX(-9999);
			}
			Screens.getWidgets(screen).removeIf(widget -> widget instanceof ImageButton);
			ScreenMouseEvents.allowMouseClick(screen).register((shown, event) -> !click(client, inventory, event.x(), event.y()));
			ScreenMouseEvents.allowMouseScroll(screen).register((shown, mouseX, mouseY, sideways, amount) -> {
				if (!open || mouseX < panelX(inventory) || mouseX > panelX(inventory) + wide) {
					return true;
				}
				scroll = Math.max(0, Math.min(rows().size() * ROW - (HIGH - TOP - 8), scroll - (int) (amount * ROW * 2)));
				return false;
			});
		});
	}

	static void close() {
		open = false;
	}

	/** Drawn with the inventory's own background, so items and tooltips end up on top. */
	public static void background(InventoryScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Minecraft client = Minecraft.getInstance();
		pinned(client, screen, graphics, mouseX, mouseY);
		if (open) {
			full(client, screen, graphics, mouseX, mouseY);
		}
	}

	private static int left(InventoryScreen screen) {
		return ((ContainerScreenAccessor) screen).dungeon$left();
	}

	private static int top(InventoryScreen screen) {
		return ((ContainerScreenAccessor) screen).dungeon$top();
	}

	private static int panelX(InventoryScreen screen) {
		return left(screen) + INVENTORY + 3;
	}

	/** Stats with a little gap between groups, shown as null. */
	private static List<Stat> rows() {
		List<Stat> rows = new ArrayList<>();
		Stat.Group group = null;
		for (Stat stat : Stat.values()) {
			if (group != null && stat.group != group) {
				rows.add(null);
			}
			group = stat.group;
			rows.add(stat);
		}
		return rows;
	}

	private static void pinned(Minecraft client, InventoryScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = client.font;
		int x = left(screen) + GRID_X, y = top(screen) + GRID_Y;
		graphics.fill(x, y, x + GRID_WIDE + 2, y + GRID_HIGH, PAPER);
		for (int i = 0; i < ClientState.pins.size(); i++) {
			Stat stat = ClientState.pins.get(i);
			int line = y + 2 + i * 11;
			String value = stat.show(round(ClientState.stat(stat)));
			graphics.text(font, stat.brief, x + 2, line, INK, false);
			graphics.text(font, value, x + GRID_WIDE - font.width(value), line, color(stat), false);
			if (mouseX >= x && mouseX < x + GRID_WIDE && mouseY >= line - 1 && mouseY < line + 10) {
				tooltip(graphics, font, stat, mouseX, mouseY, false);
			}
		}
		int by = y + 59;
		boolean over = overButton(screen, mouseX, mouseY);
		graphics.fill(x, by, x + GRID_WIDE, by + 13, 0xFF000000);
		graphics.fill(x + 1, by + 1, x + GRID_WIDE - 1, by + 12, over ? 0xFF7E88BF : 0xFF6F6F6F);
		graphics.fill(x + 1, by + 1, x + GRID_WIDE - 1, by + 2, over ? 0xFFB8C0E8 : 0xFFA8A8A8);
		String label = open ? "Hide stats" : "All stats";
		graphics.text(font, label, x + (GRID_WIDE - font.width(label)) / 2, by + 3, 0xFFFFFFFF, true);
	}

	private static boolean overButton(InventoryScreen screen, double mouseX, double mouseY) {
		int x = left(screen) + GRID_X, y = top(screen) + GRID_Y + 59;
		return mouseX >= x && mouseX < x + GRID_WIDE && mouseY >= y && mouseY < y + 13;
	}

	private static void full(Minecraft client, InventoryScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = client.font;
		int x = panelX(screen), y = top(screen);
		wide = Math.max(100, Math.min(WIDEST, graphics.guiWidth() - x - 2));
		// The same grey, bevelled look as the inventory.
		graphics.fill(x + 1, y, x + wide - 1, y + HIGH, 0xFF000000);
		graphics.fill(x, y + 1, x + wide, y + HIGH - 1, 0xFF000000);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + HIGH - 1, 0xFFFFFFFF);
		graphics.fill(x + 3, y + 3, x + wide - 1, y + HIGH - 1, 0xFF555555);
		graphics.fill(x + 3, y + 3, x + wide - 3, y + HIGH - 3, PAPER);
		int level = ClientState.get(Field.LEVEL);
		String title = ClientState.progress.heroClass().label + ", level " + level;
		graphics.text(font, title, x + 8, y + 7, INK, false);

		graphics.fill(x + 7, y + 19, x + wide - 7, y + 37, 0xFF373737);
		graphics.fill(x + 8, y + 20, x + wide - 7, y + 37, 0xFFFFFFFF);
		graphics.fill(x + 8, y + 20, x + wide - 8, y + 36, 0xFF2B2333);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/item/coin.png"), x + 9, y + 20, 0, 0, 16, 16, 16, 16);
		String coins = String.format(java.util.Locale.ROOT, "%,d", ClientState.get(Field.COINS));
		graphics.text(font, "Coins", x + 28, y + 24, 0xFFFFD35C, true);
		graphics.text(font, coins, x + wide - 12 - font.width(coins), y + 24, 0xFFFFFFFF, true);

		int half = x + (wide - 8) / 2 + 4;
		SmithScreen.money(graphics, "essence", ClientState.get(Field.ESSENCE), 0xFFD8FFF0, half, y + 37);
		SmithScreen.money(graphics, "aether", ClientState.get(Field.AETHER), 0xFFE9DEFF, x + wide - 10, y + 37);

		List<Stat> rows = rows();
		int listTop = y + TOP, listEnd = y + HIGH - 6;
		graphics.enableScissor(x + 4, listTop, x + wide - 4, listEnd);
		Stat over = null;
		for (int i = 0; i < rows.size(); i++) {
			Stat stat = rows.get(i);
			int line = listTop + 2 + i * ROW - scroll;
			if (stat == null || line < listTop - ROW || line > listEnd) {
				continue;
			}
			boolean here = mouseX >= x + 5 && mouseX < x + wide - 9 && mouseY >= Math.max(listTop, line - 1) && mouseY < Math.min(listEnd, line + ROW - 1);
			if (here) {
				graphics.fill(x + 5, line - 1, x + wide - 9, line + ROW - 2, 0x40FFFFFF);
				over = stat;
			}
			// A filled square is pinned to the short list.
			graphics.fill(x + 7, line + 1, x + 12, line + 6, 0xFF555555);
			graphics.fill(x + 8, line + 2, x + 11, line + 5, ClientState.pins.contains(stat) ? 0xFFFFC83D : PAPER);
			String value = stat.show(round(ClientState.stat(stat)));
			String name = font.width(stat.label) > wide - 40 - font.width(value) ? stat.brief : stat.label;
			graphics.text(font, name, x + 16, line, INK, false);
			graphics.text(font, value, x + wide - 12 - font.width(value), line, color(stat), false);
		}
		graphics.disableScissor();
		int all = rows.size() * ROW, shown = listEnd - listTop;
		int knob = Math.max(12, shown * shown / all), knobY = listTop + (shown - knob) * scroll / Math.max(1, all - shown + 2);
		graphics.fill(x + wide - 7, listTop, x + wide - 5, listEnd, 0xFF8B8B8B);
		graphics.fill(x + wide - 7, knobY, x + wide - 5, Math.min(listEnd, knobY + knob), INK);
		if (over != null) {
			tooltip(graphics, font, over, mouseX, mouseY, true);
		}
	}

	/** Green when something other than the starting amount is adding to it, red when it's below. */
	private static int color(Stat stat) {
		float value = ClientState.stat(stat);
		return value > stat.base + 0.01 ? 0xFF1F7A2E : value < stat.base - 0.01 ? 0xFFA02020 : INK;
	}

	private static float round(float value) {
		return Math.round(value * 10) / 10F;
	}

	private static void tooltip(GuiGraphicsExtractor graphics, Font font, Stat stat, int mouseX, int mouseY, boolean canPin) {
		List<Component> lines = new ArrayList<>();
		lines.add(Component.literal(stat.label + ": " + stat.show(round(ClientState.stat(stat)))).withStyle(ChatFormatting.YELLOW));
		font.getSplitter().splitLines(stat.description, 190, net.minecraft.network.chat.Style.EMPTY)
				.forEach(line -> lines.add(Component.literal(line.getString()).withStyle(ChatFormatting.GRAY)));
		ClientState.sheet.parts.forEach((name, part) -> {
			Float amount = part.get(stat.id());
			if (amount != null) {
				lines.add(Component.literal("  " + name + " ").withStyle(ChatFormatting.DARK_GRAY)
						.append(Component.literal(stat.showChange(round(amount))).withStyle(amount >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED)));
			}
		});
		if (stat.role != Stat.Role.ANY && !ClientState.progress.heroClass().roles.contains(stat.role)) {
			lines.add(Component.literal("Half for your class").withStyle(ChatFormatting.RED));
		}
		if (canPin) {
			lines.add(Component.literal(ClientState.pins.contains(stat) ? "Click to unpin" : "Click to pin").withStyle(ChatFormatting.AQUA));
		}
		graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
	}

	/** Returns true if the click was ours. */
	private static boolean click(Minecraft client, InventoryScreen screen, double mouseX, double mouseY) {
		if (overButton(screen, mouseX, mouseY)) {
			open = !open;
			LootFilter.close(); // they share a spot
			scroll = 0;
			tap(client);
			return true;
		}
		int x = panelX(screen), y = top(screen);
		if (!open || mouseX < x || mouseX > x + wide || mouseY < y || mouseY > y + HIGH) {
			return false;
		}
		int row = (int) Math.floor((mouseY - (y + TOP + 1) + scroll) / ROW);
		if (mouseY >= y + TOP && row >= 0 && row < rows().size() && rows().get(row) != null) {
			ClientState.togglePin(rows().get(row));
			tap(client);
		}
		return true; // or it would count as throwing out what you're holding
	}

	static void tap(Minecraft client) {
		client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
	}
}
