package net.sean.dungeonmod.client;

import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Sacrifice;

/**
 * Two cards on a Runic Altar. They lift when you point at them, one of them turns over the whole table when you pick it, and
 * nothing happens until you say so a second time. Closing the screen is the same as declining.
 */
public class AltarScreen extends Screen {
	private static final int WIDE = 112, HIGH = 158, GAP = 34, SLAM = 260, AFTER = 1300;
	private final List<Sacrifice> cards;
	private final long opened = Util.getMillis();
	private final float[] lift = {0, 0};
	private int picked = -1;
	private long slammed;
	private long last = Util.getMillis();

	public AltarScreen(List<Sacrifice> cards) {
		super(Component.literal("Runic Altar"));
		this.cards = cards;
	}

	private float x(int i) {
		return picked >= 0 ? width / 2F : width / 2F + (cards.size() == 1 ? 0 : (i * 2 - 1) * (WIDE + GAP) / 2F);
	}

	private float y() {
		return height / 2F + 4;
	}

	private int at(double mouseX, double mouseY) {
		for (int i = 0; i < cards.size(); i++) {
			if (Math.abs(mouseX - x(i)) < WIDE / 2F && Math.abs(mouseY - y()) < HIGH / 2F) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		long now = Util.getMillis();
		float step = Math.min(1, (now - last) / 110F);
		last = now;
		float shake = slammed > 0 && now - slammed > SLAM ? Math.max(0, 1 - (now - slammed - SLAM) / 350F) * 5 : 0;
		graphics.pose().pushMatrix();
		graphics.pose().translate((float) Math.sin(now * 0.09) * shake, (float) Math.cos(now * 0.11) * shake);
		// The stone, with runes that turn slowly around it.
		for (int i = 0; i < 12; i++) {
			double turn = now / 4200.0 + i * Math.PI / 6, far = 128 + Math.sin(now / 700.0 + i) * 4;
			Hud.icon(graphics, i % 3 == 0 ? "eye" : "rune", (int) (width / 2F + Math.cos(turn) * far * 1.35 - 8), (int) (y() + Math.sin(turn) * far * 0.72 - 8), picked >= 0 ? 0x60000000 | cards.get(picked).color() : 0x409B7BFF);
		}
		int over = picked >= 0 || now - opened < 300 ? -1 : at(mouseX, mouseY);
		for (int i = 0; i < cards.size(); i++) {
			if (picked >= 0 && picked != i) {
				continue;
			}
			lift[i] += ((over == i || picked == i ? 1 : 0) - lift[i]) * step;
			card(graphics, cards.get(i), i, now, mouseX, mouseY);
		}
		graphics.pose().popMatrix();

		if (slammed > 0) {
			ring(graphics, now);
			if (now - slammed > SLAM + AFTER) {
				onClose();
			}
			return;
		}
		Popups.big(graphics, font, picked < 0 ? "The altar offers" : "Are you sure?", width / 2F, y() - HIGH / 2F - 26, 1.4F, 0xFFFFFF, 1);
		if (picked < 0) {
			Popups.big(graphics, font, "It counts for everyone, until this dungeon ends", width / 2F, y() - HIGH / 2F - 14, 0.8F, 0xC3B2D1, 1);
			Ui.button(graphics, font, "Walk away", width / 2 - 40, (int) (y() + HIGH / 2F + 10), 80, 16, false, true, mouseX, mouseY);
		} else {
			Ui.button(graphics, font, "Make the sacrifice", width / 2 - 104, (int) (y() + HIGH / 2F + 10), 100, 16, true, true, mouseX, mouseY);
			Ui.button(graphics, font, "Not this one", width / 2 + 4, (int) (y() + HIGH / 2F + 10), 100, 16, false, true, mouseX, mouseY);
		}
	}

	private void card(GuiGraphicsExtractor graphics, Sacrifice card, int i, long now, int mouseX, int mouseY) {
		float in = Math.min(1, (now - opened - i * 120) / 320F), up = lift[i];
		if (in <= 0) {
			return;
		}
		float drop = 1 - (1 - in) * (1 - in), x = x(i), y = y() + 60 * (1 - drop) - up * 4 + (float) Math.sin(now / 520.0 + i * 2) * (1 + up * 1.6F);
		float tilt = up * (float) Math.max(-1, Math.min(1, (mouseX - x) / (WIDE / 2F))) * 0.035F + (float) Math.sin(now / 900.0 + i * 1.7) * 0.012F, scale = 0.9F + 0.1F * drop + up * 0.03F;
		if (slammed > 0) { // up, and then down hard
			float t = Math.min(1, (now - slammed) / (float) SLAM);
			scale = t < 1 ? 1.05F + (float) Math.sin(t * Math.PI) * 0.45F : 0.92F;
			y = y() - (t < 1 ? (float) Math.sin(t * Math.PI) * 30 : 0) + 10 * t;
			tilt = (1 - t) * 0.08F;
		}
		face(graphics, font, card, x, y, scale, tilt, up, now);
	}

	private record Reveal(Sacrifice card, String by) {
	}

	private static final java.util.ArrayDeque<Reveal> REVEALS = new java.util.ArrayDeque<>();
	private static final int SHOWN = 3400;
	private static long revealed;

	/** Someone else played this card. It lands in the middle of everyone's screen for a moment, whatever they're doing. */
	static void reveal(Sacrifice card, String by) {
		if (REVEALS.isEmpty()) {
			revealed = Util.getMillis();
			Ui.game().player.playSound(SoundEvents.MACE_SMASH_GROUND, 0.7F, 0.8F);
		}
		REVEALS.add(new Reveal(card, by));
	}

	public static boolean isRevealing() {
		return !REVEALS.isEmpty();
	}

	static void drawReveal(GuiGraphicsExtractor graphics, Font font) {
		long now = Util.getMillis();
		if (!REVEALS.isEmpty() && now - revealed > SHOWN) {
			REVEALS.removeFirst();
			revealed = now;
		}
		if (REVEALS.isEmpty()) {
			return;
		}
		Reveal one = REVEALS.getFirst();
		float age = now - revealed, in = Math.min(1, age / 220), out = Math.max(0, Math.min(1, (age - SHOWN + 300) / 300));
		float scale = Math.min(0.95F, (graphics.guiHeight() - 92) / (float) HIGH) * (1 + 0.5F * (1 - in) * (1 - in)), x = graphics.guiWidth() / 2F, y = graphics.guiHeight() / 2F - 14 - out * graphics.guiHeight();
		if (age < 260) {
			graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (int) (90 * (1 - age / 260)) << 24 | one.card.color());
		}
		Popups.big(graphics, font, one.by + " made a sacrifice", x, y - HIGH / 2F * scale - 14, 1.1F, 0xFFFFFF, 1 - out);
		face(graphics, font, one.card, x, y, scale, (1 - in) * 0.12F, 1, now);
	}

	/** One card, centered on x and y. up is how lifted it looks, from 0 to 1. */
	private static void face(GuiGraphicsExtractor graphics, Font font, Sacrifice card, float x, float y, float scale, float tilt, float up, long now) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().rotate(tilt);
		graphics.pose().scale(scale, scale);
		int left = -WIDE / 2, top = -HIGH / 2, color = 0xFF000000 | card.color();
		graphics.fill(left + 4 + (int) (up * 3), top + 6 + (int) (up * 5), left + WIDE + 4 + (int) (up * 3), top + HIGH + 6 + (int) (up * 5), 0x60000000); // its shadow
		graphics.fill(left, top, left + WIDE, top + HIGH, 0xFFC9A45A);
		graphics.fill(left + 2, top + 2, left + WIDE - 2, top + HIGH - 2, 0xFF140C1C);
		graphics.outline(left + 4, top + 4, WIDE - 8, HIGH - 8, 0xFF8A6A34);
		// The picture: a sun with its sign in the middle.
		graphics.fillGradient(left + 8, top + 8, left + WIDE - 8, top + 74, 0xFF000000 | SkillScreen.mix(card.color(), 0x0E0814, 0.45F), 0xFF1A1026);
		for (int ray = 0; ray < 12; ray++) {
			double turn = ray * Math.PI / 6 + now / 6000.0;
			for (int far = 22; far < 32; far += 3) {
				int px = (int) (Math.cos(turn) * far), py = top + 41 + (int) (Math.sin(turn) * far);
				graphics.fill(px, py, px + 2, py + 2, 0x90000000 | card.color());
			}
		}
		Ui.circle(graphics, -19, top + 22, 38, card.icon(), card.color(), true, up > 0.6F);
		Ui.small(graphics, font, card.name(), 0, top + 80, Math.min(1.1F, (WIDE - 14F) / font.width(card.name())), color);
		Ui.small(graphics, font, card.rarity().label, 0, top + 90, 0.65F, 0xFF000000 | card.rarity().color);
		int line = top + 101;
		for (String part : Ui.wrap(font, card.gain(), 118)) {
			Ui.small(graphics, font, part, 0, line, 0.82F, Ui.GREEN);
			line += 9;
		}
		graphics.fill(-16, line + 2, 16, line + 3, 0xFF8A6A34);
		line += 7;
		for (String part : Ui.wrap(font, card.cost(), 118)) {
			Ui.small(graphics, font, part, 0, line, 0.82F, Ui.RED);
			line += 9;
		}
		graphics.pose().popMatrix();
	}

	/** Light going out from the table after it lands. */
	private void ring(GuiGraphicsExtractor graphics, long now) {
		float age = (now - slammed - SLAM) / (float) AFTER;
		if (age < 0) {
			return;
		}
		int rgb = cards.get(picked).color();
		if (age < 0.12F) {
			graphics.fill(0, 0, width, height, (int) ((0.12F - age) / 0.12F * 150) << 24 | 0xFFFFFF);
		}
		for (int arm = 0; arm < 5; arm++) {
			for (int i = 0; i < 26; i++) {
				double part = i / 26.0, turn = arm * 1.2566 + part * 4 + age * 5, far = age * 260 * part + 40;
				int alpha = (int) (Math.max(0, 1 - age) * (1 - part * 0.6) * 220);
				int px = (int) (width / 2F + Math.cos(turn) * far), py = (int) (y() + Math.sin(turn) * far * 0.7);
				int size = i % 4 == 0 ? 3 : 2;
				graphics.fill(px, py, px + size, py + size, alpha << 24 | (i % 3 == 0 ? 0xFFFFFF : rgb));
			}
		}
		Popups.big(graphics, font, cards.get(picked).name(), width / 2F, y() + HIGH / 2F + 18, 1.8F, rgb, Math.min(1, (1 - age) * 3));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		if (slammed > 0 || Util.getMillis() - opened < 300) {
			return true;
		}
		int below = (int) (y() + HIGH / 2F + 10);
		if (picked < 0) {
			int card = at(event.x(), event.y());
			if (card >= 0) {
				picked = card;
				minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 1, 0.8F);
			} else if (Ui.over(event.x(), event.y(), width / 2 - 40, below, 80, 16)) {
				onClose();
			}
			return true;
		}
		if (Ui.over(event.x(), event.y(), width / 2 - 104, below, 100, 16)) {
			slammed = Util.getMillis();
			minecraft.player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.5F);
			ClientPlayNetworking.send(new Net.Act("altar", cards.get(picked).id()));
		} else if (Ui.over(event.x(), event.y(), width / 2 + 4, below, 100, 16)) {
			picked = -1;
			StatsPanel.tap(minecraft);
		}
		return true;
	}

	/** The card is down, so it's only playing out now. */
	boolean isDecided() {
		return slammed > 0;
	}

	/** Called when the altar gives up on us, too. */
	@Override
	public void onClose() {
		if (slammed == 0) {
			ClientPlayNetworking.send(new Net.Act("altar", ""));
		}
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
