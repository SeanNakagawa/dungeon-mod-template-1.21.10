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
	private static float guard = 100, meter;
	private static int stage;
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
		int hammer = ClientState.get(Field.HAMMER), lance = ClientState.get(Field.LANCE), hooks = ClientState.get(Field.HOOKS);
		if (hammer > 0) {
			stages(graphics, middle, y, hammer - 1, now);
			return;
		}
		if (lance > 0) {
			lance(graphics, font, middle, y, lance - 1, ClientState.get(Field.LANCE_LEFT));
			return;
		}
		if (hooks > 0) {
			meter += ((hooks - 1) / 10F - meter) * step;
			hooks(graphics, font, middle, y, now);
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

	/** The hammer's four stages, each wider and hotter than the one below. */
	private static void stages(GuiGraphicsExtractor graphics, int middle, int y, int stages, long now) {
		if (stages > stage) {
			gained = now;
		}
		stage = stages;
		int[] colors = {0xFFB3222A, 0xFFE5262B, 0xFFFF6A2B, 0xFFFFB03A};
		boolean full = stages >= 4;
		float pop = Math.max(0, 1 - (now - gained) / 160F), scale = full ? 1.1F + (float) Math.sin(now / 140.0) * 0.03F : 1 + pop * 0.08F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(middle, y);
		graphics.pose().scale(scale, scale);
		if (full) {
			graphics.fill(-19, -3, 19, 21, 26 + (int) (12 * Math.sin(now / 140.0)) << 24 | 0xFF8A28);
		}
		for (int i = 0; i < 4; i++) {
			int half = 5 + i * 3, top = (3 - i) * 5;
			graphics.fill(-half - 1, top - 1, half + 1, top + 4, EDGE);
			graphics.fill(-half, top, half, top + 3, stages > i ? colors[i] : EMPTY);
		}
		graphics.pose().popMatrix();
	}

	/** Five places on the spear, how much of the charge is left, and what the buttons do now. */
	private static void lance(GuiGraphicsExtractor graphics, Font font, int middle, int y, int caught, int left) {
		int most = Math.max(1, Config.get().weapons.lanceMost), start = middle - (most * 11 - 1) / 2;
		for (int i = 0; i < most; i++) {
			int x = start + i * 11;
			graphics.fill(x - 1, y, x + 11, y + 6, EDGE);
			graphics.fill(x, y + 1, x + 10, y + 5, caught > i ? caught >= 4 ? 0xFFFFB03A : 0xFFE9D3A8 : EMPTY);
		}
		graphics.fill(middle - 28, y + 8, middle + 28, y + 11, EDGE);
		graphics.fill(middle - 27, y + 9, middle - 27 + 54 * left / 100, y + 10, left < 25 ? 0xFFE5262B : 0xFFFFFFFF);
		String attack = key(net.sean.dungeonmod.Slot.PRIMARY) + (caught == 0 ? " Stop" : caught < 4 ? " Reversal" : " Vault");
		Ui.small(graphics, font, attack, middle, y + 14, 0.75F, caught >= 4 ? 0xFFFFD08A : 0xFFFFFFFF);
		Ui.small(graphics, font, "Let go " + (caught == 0 ? "Thrust" : "Release"), middle, y + 22, 0.75F, 0xFFC9C4BC);
	}

	private static String key(net.sean.dungeonmod.Slot slot) {
		String name = DungeonModClient.KEYS.get(slot).getTranslatedKeyMessage().getString();
		return name.equals("Left Button") ? "LMB" : name.equals("Right Button") ? "RMB" : name;
	}

	/** Like Guard Integrity, with a mark for what each move costs. While right click is down it says which ones there's enough for. */
	private static void hooks(GuiGraphicsExtractor graphics, Font font, int middle, int y, long now) {
		Config.Weapons c = Config.get().weapons;
		float[] costs = {c.hookGuardCost, c.hookLinkCost, c.hookSlingCost, c.hookSlamCost};
		int left = middle - 30, color = meter < costs[0] ? 0xFF9A4A44 : meter < costs[3] ? 0xFFE5262B : 0xFFFF7A4D;
		if (meter >= costs[3]) {
			graphics.fill(left - 3, y - 2, left + 63, y + 8, 28 + (int) (12 * Math.sin(now / 140.0)) << 24 | 0xFF5A32);
		}
		graphics.fill(left - 1, y, left + 61, y + 6, EDGE);
		graphics.fill(left, y + 1, left + 60, y + 5, EMPTY);
		graphics.fill(left, y + 1, left + Math.round(meter * 0.6F), y + 5, color);
		for (float cost : costs) {
			int at = left + Math.round(cost * 0.6F);
			graphics.fill(at, y - 1, at + 1, y + 7, meter >= cost ? 0xFFFFFFFF : 0x90FFFFFF);
		}
		if (ClientState.get(Field.HOOKED) == 0) {
			Ui.small(graphics, font, Math.round(meter) + "%", middle, y + 8, 0.75F, 0xFFFFFFFF);
			return;
		}
		String[] what = {"Let go  Guard", key(net.sean.dungeonmod.Slot.PRIMARY) + "  Link", key(net.sean.dungeonmod.Slot.ABILITY_1) + "  Grapple", key(net.sean.dungeonmod.Slot.ABILITY_2) + "  Throw"};
		for (int i = 0; i < 4; i++) {
			Ui.small(graphics, font, what[i], middle, y + 9 + i * 8, 0.75F, meter >= costs[i] ? 0xFFFFFFFF : 0xFF8A8580);
		}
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
