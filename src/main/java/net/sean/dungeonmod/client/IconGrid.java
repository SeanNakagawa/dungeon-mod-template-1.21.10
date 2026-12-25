package net.sean.dungeonmod.client;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.sean.dungeonmod.Rarity;

/** Rows of round icons you can scroll, with a name under each one and sometimes a price. The shop and the collections share it. */
final class IconGrid {
	static final int CELL = 46, HIGH = 41, SIZE = 26;

	/** mark is a little sign in the corner: 1 for equipped or picked, 2 for a lock, 0 for nothing. */
	record Entry(String id, String name, String icon, Rarity rarity, boolean strong, int mark, String under, int underColor) {
	}

	private int x, y, wide, high, scroll;

	void place(int x, int y, int wide, int high) {
		this.x = x;
		this.y = y;
		this.wide = wide;
		this.high = high;
	}

	private int across() {
		return Math.max(1, wide / CELL);
	}

	private int most(int count) {
		return Math.max(0, (count + across() - 1) / across() * HIGH - high + 2);
	}

	boolean scroll(double mouseX, double mouseY, double amount, int count) {
		if (!Ui.over(mouseX, mouseY, x, y, wide, high)) {
			return false;
		}
		scroll = Math.max(0, Math.min(most(count), scroll - (int) (amount * HIGH / 2)));
		return true;
	}

	/** The one under the mouse, or null. */
	Entry at(List<Entry> entries, double mouseX, double mouseY) {
		if (!Ui.over(mouseX, mouseY, x, y, across() * CELL, high)) {
			return null;
		}
		int i = (int) (mouseX - x) / CELL + (int) (mouseY - y + scroll) / HIGH * across();
		return i < entries.size() ? entries.get(i) : null;
	}

	void draw(GuiGraphicsExtractor graphics, Font font, List<Entry> entries, int mouseX, int mouseY) {
		scroll = Math.min(scroll, most(entries.size()));
		Entry over = at(entries, mouseX, mouseY);
		graphics.enableScissor(x, y, x + wide, y + high);
		for (int i = 0; i < entries.size(); i++) {
			Entry entry = entries.get(i);
			int cx = x + i % across() * CELL + CELL / 2, cy = y + i / across() * HIGH - scroll + 2;
			if (cy < y - HIGH || cy > y + high) {
				continue;
			}
			float size = SIZE + (over == entry ? 3 : 0);
			Ui.circle(graphics, cx - size / 2, cy + SIZE / 2F - size / 2, size, entry.icon, entry.rarity.color, entry.strong, over == entry);
			if (entry.mark == 1) {
				graphics.fill(cx + 6, cy + 16, cx + 15, cy + 25, Ui.EDGE);
				graphics.fill(cx + 7, cy + 17, cx + 14, cy + 24, Ui.GREEN);
				graphics.fill(cx + 8, cy + 20, cx + 10, cy + 22, Ui.EDGE);
				graphics.fill(cx + 10, cy + 18, cx + 12, cy + 22, Ui.EDGE);
			} else if (entry.mark == 2) {
				Hud.icon(graphics, "lock", cx + 2, cy + 13, 0xFFB9AEC6);
			}
			float scale = Math.min(0.6F, (CELL - 3F) / font.width(entry.name));
			Ui.small(graphics, font, entry.name, cx, cy + SIZE - 1, scale, entry.strong ? Ui.INK : Ui.FAINT);
			if (!entry.under.isEmpty()) {
				Ui.small(graphics, font, entry.under, cx, cy + SIZE + 5, 0.6F, entry.underColor);
			}
		}
		graphics.disableScissor();
		if (most(entries.size()) > 0) {
			int knob = Math.max(10, high * high / (most(entries.size()) + high)), at = y + (high - knob) * scroll / most(entries.size());
			graphics.fill(x + wide - 3, y, x + wide - 1, y + high, Ui.ROW);
			graphics.fill(x + wide - 3, at, x + wide - 1, at + knob, 0xFF8F7AB0);
		}
	}
}
