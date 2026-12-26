package net.sean.dungeonmod.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Config;
import net.sean.dungeonmod.Net.Field;

/** The small meters right under the crosshair: Momentum, anything you charge up, Guard Integrity, and the time left to dash back. */
final class Meters {
	private static final int EDGE = 0xB80C0A0A, EMPTY = 0x42E4E0D8;
	private static final int[] WIDE = {8, 12, 16, 20, 24}; // Momentum's bars, bottom to top
	private static int momentum;
	private static long gained;
	private static float guard = 100;
	private static long last;

	private Meters() {
	}

	static void draw(GuiGraphicsExtractor graphics, Font font, int middle) {
		int y = graphics.guiHeight() / 2 + 10;
		long now = Util.getMillis();
		float step = Math.min(1, (now - last) / 90F);
		last = now;
		int held = ClientState.get(Field.GUARD);
		if (held > 0) {
			guard += (held - 1 - guard) * step;
			guard(graphics, font, middle, y);
			return;
		}
		int draw = ClientState.get(Field.DRAW);
		if (draw > 0) {
			charge(graphics, middle, y, draw, now);
			return;
		}
		if (DungeonModClient.holdsShortsword()) {
			momentum(graphics, middle, y, now);
		}
		int back = ClientState.get(Field.RETURN);
		if (back > 0) {
			graphics.fill(middle - 21, y, middle + 21, y + 5, EDGE);
			graphics.fill(middle - 20 * back / 100, y + 1, middle + 20 * back / 100, y + 4, 0xFFB28CF0);
			Ui.small(graphics, font, "Return", middle, y + 6, 0.75F, 0xFFD9C6FF);
		}
	}

	/** Five bars of two stacks each. The left half is the first stack and the right half the second, like two swords taking turns. */
	private static void momentum(GuiGraphicsExtractor graphics, int middle, int y, long now) {
		int stacks = ClientState.get(Field.MOMENTUM);
		if (stacks > momentum) {
			gained = now;
		}
		momentum = stacks;
		boolean full = stacks >= 10;
		float pop = Math.max(0, 1 - (now - gained) / 160F), scale = full ? 1.14F + (float) Math.sin(now / 140.0) * 0.03F : 1 + pop * 0.06F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(middle, y);
		graphics.pose().scale(scale, scale);
		if (full) { // a soft red glow behind it
			int glow = 26 + (int) (12 * Math.sin(now / 140.0));
			for (int i = 0; i < WIDE.length; i++) {
				int top = (4 - i) * 4;
				graphics.fill(-WIDE[i] / 2 - 4, top - 3, WIDE[i] / 2 + 4, top + 5, glow << 24 | 0xFF3228);
			}
		}
		for (int i = 0; i < WIDE.length; i++) {
			int half = WIDE[i] / 2, top = (4 - i) * 4, on = full ? 0xFFFF5A4D : 0xFFE5262B;
			graphics.fill(-half - 1, top - 1, half + 1, top + 3, EDGE);
			graphics.fill(-half, top, 0, top + 2, stacks > i * 2 ? on : EMPTY);
			graphics.fill(1, top, half, top + 2, stacks > i * 2 + 1 ? on : EMPTY);
		}
		graphics.pose().popMatrix();
	}

	/** The same for bows, flails and whatever else gets held down. White once it's full. */
	private static void charge(GuiGraphicsExtractor graphics, int middle, int y, int part, long now) {
		boolean full = part >= 100;
		int grow = full && now / 90 % 2 == 0 ? 1 : 0;
		if (full) {
			graphics.fill(middle - 24, y - 2, middle + 24, y + 7, 0x50FFEEBE);
		}
		graphics.fill(middle - 21 - grow, y - grow, middle + 21 + grow, y + 5 + grow, EDGE);
		graphics.fill(middle - 20, y + 1, middle + 20, y + 4, EMPTY);
		graphics.fill(middle - 20, y + 1, middle - 20 + 40 * Math.min(100, part) / 100, y + 4, full ? 0xFFFFFFFF : 0xFFF3EAD2);
	}

	/** Bright: a counter is ready. Dull: you can block. Red: too low to raise it. The two marks are where that changes. */
	private static void guard(GuiGraphicsExtractor graphics, Font font, int middle, int y) {
		Config.Weapons config = Config.get().weapons;
		int color = guard < config.guardStart ? 0xFFD8433C : guard < config.counterCost ? 0xFF8B98A5 : 0xFFCFE3F2, left = middle - 25;
		graphics.fill(left - 1, y, left + 51, y + 6, EDGE);
		graphics.fill(left, y + 1, left + 50, y + 5, EMPTY);
		graphics.fill(left, y + 1, left + Math.round(guard / 2), y + 5, color);
		for (float mark : new float[] {config.guardStart, config.counterCost}) {
			int at = left + Math.round(mark / 2);
			graphics.fill(at, y - 1, at + 1, y + 7, 0xFFFFFFFF);
		}
		Ui.small(graphics, font, Math.round(guard) + "%", middle, y + 7, 0.75F, 0xFFFFFFFF);
	}
}
