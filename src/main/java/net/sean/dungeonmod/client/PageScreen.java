package net.sean.dungeonmod.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** One page of the dungeon's story. */
public class PageScreen extends Screen {
	private final String title, text;

	/** What the server sends: the title, a bar, then the words. */
	public PageScreen(String both) {
		super(Component.literal("Page"));
		String[] parts = both.split("\\|", 2);
		title = parts[0];
		text = parts.length > 1 ? parts[1] : "";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int wide = 190, high = 128, x = (width - wide) / 2, y = (height - high) / 2;
		graphics.fill(x - 2, y - 2, x + wide + 2, y + high + 2, 0xFF5A4326);
		graphics.fill(x, y, x + wide, y + high, 0xFFE6D8B4);
		graphics.fill(x + 6, y + 18, x + wide - 6, y + 19, 0xFFB89A62);
		graphics.text(font, title, x + 8, y + 6, 0xFF6A4A22, false);
		int line = y + 28;
		for (String part : Ui.wrap(font, text, wide - 20)) {
			graphics.text(font, part, x + 10, line, 0xFF3A2A16, false);
			line += 11;
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		onClose();
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
