package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Rarity;

/** The look every screen shares: dark panels, round icons with their rarity around them, small buttons and wrapped text. */
final class Ui {
	static final int EDGE = 0xFF120B19, PANEL = 0xFF221829, ROW = 0xFF1A1120, LIT = 0xFF3A2C48, INK = 0xFFFFFFFF, DIM = 0xFFC3B2D1, FAINT = 0xFF7D6F8A, GOLD = 0xFFFFD35C, GREEN = 0xFF7BE07A, RED = 0xFFFF8A8A;

	private Ui() {
	}

	static boolean over(double mouseX, double mouseY, int x, int y, int wide, int high) {
		return mouseX >= x && mouseX < x + wide && mouseY >= y && mouseY < y + high;
	}

	static void panel(GuiGraphicsExtractor graphics, int x, int y, int wide, int high, int accent) {
		graphics.fill(x - 1, y - 1, x + wide + 1, y + high + 1, 0xFF4B3760);
		graphics.fill(x, y, x + wide, y + high, EDGE);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + high - 1, PANEL);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + 3, 0xFF000000 | accent);
	}

	/** Returns whether the mouse is on it. */
	static boolean button(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int wide, int high, boolean on, boolean usable, int mouseX, int mouseY) {
		boolean here = usable && over(mouseX, mouseY, x, y, wide, high);
		graphics.fill(x, y, x + wide, y + high, EDGE);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + high - 1, on ? 0xFF6A4E9A : here ? LIT : ROW);
		if (here || on) {
			graphics.fill(x + 1, y + high - 2, x + wide - 1, y + high - 1, on ? GOLD : 0xFF8F7AB0);
		}
		small(graphics, font, text, x + wide / 2F, y + high / 2F - 3, wide - 6 < font.width(text) ? (wide - 6F) / font.width(text) : 1, usable ? INK : FAINT);
		return here;
	}

	/** Centered text at any size. */
	static void small(GuiGraphicsExtractor graphics, Font font, String text, float middle, float y, float scale, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(middle, y + 4 - 4 * scale);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, -font.width(text) / 2, 0, color, false);
		graphics.pose().popMatrix();
	}

	/** Text from the left at any size. */
	static void tiny(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, float scale, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, false);
		graphics.pose().popMatrix();
	}

	private static void round(GuiGraphicsExtractor graphics, String picture, float x, float y, float size, int color) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(size / 32, size / 32);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/gui/" + picture + ".png"), 0, 0, 0, 0, 32, 32, 32, 32, color);
		graphics.pose().popMatrix();
	}

	/** A round icon, size across. strong is for ones you have, and the rest are dark. */
	static void circle(GuiGraphicsExtractor graphics, float x, float y, float size, String icon, int color, boolean strong, boolean lit) {
		int rgb = color & 0xFFFFFF;
		if (lit) {
			round(graphics, "disc", x - 2, y - 2, size + 4, 0x90FFFFFF);
		}
		round(graphics, "disc", x, y, size, 0xFF000000 | SkillScreen.mix(rgb, 0x0E0814, strong ? 0.55F : 0.85F));
		round(graphics, "ring", x, y, size, strong ? 0xFF000000 | rgb : 0xFF4A4052);
		if (icon != null) {
			float scale = size / 26;
			graphics.pose().pushMatrix();
			graphics.pose().translate(x + size / 2 - 8 * scale, y + size / 2 - 8 * scale);
			graphics.pose().scale(scale, scale);
			Hud.icon(graphics, icon, 0, 0, strong ? 0xFF000000 | SkillScreen.mix(rgb, 0xFFFFFF, 0.65F) : 0xFF6A6072);
			graphics.pose().popMatrix();
		}
	}

	/** Lines that fit. */
	static List<String> wrap(Font font, String text, int wide) {
		return font.getSplitter().splitLines(text, wide, Style.EMPTY).stream().map(line -> line.getString()).toList();
	}

	/** A tooltip: a colored name, what it is, what it does, and what a click does. */
	static List<Component> tip(Font font, String name, Rarity rarity, String kind, List<String> lines, String state, String action) {
		List<Component> tip = new ArrayList<>();
		tip.add(Component.literal(name).withStyle(style -> style.withColor(rarity.color)));
		tip.add(Component.literal(rarity.label + (kind.isEmpty() ? "" : ", " + kind)).withStyle(ChatFormatting.DARK_GRAY));
		for (String line : lines) {
			boolean stat = line.startsWith("+") || line.startsWith("-");
			wrap(font, line, 190).forEach(part -> tip.add(Component.literal(part).withStyle(!stat ? ChatFormatting.GRAY : line.startsWith("+") ? ChatFormatting.GREEN : ChatFormatting.RED)));
		}
		if (!state.isEmpty()) {
			tip.add(Component.literal(state).withStyle(ChatFormatting.YELLOW));
		}
		if (!action.isEmpty()) {
			tip.add(Component.literal(action).withStyle(ChatFormatting.AQUA));
		}
		return tip;
	}

	static Minecraft game() {
		return Minecraft.getInstance();
	}

	/** 1:05 */
	static String clock(int seconds) {
		return seconds / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60);
	}

	static String number(double amount) {
		return String.format(java.util.Locale.ROOT, "%,d", Math.round(amount));
	}
}
