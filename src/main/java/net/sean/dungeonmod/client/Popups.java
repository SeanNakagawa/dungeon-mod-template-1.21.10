package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Combat;
import net.sean.dungeonmod.Net;

/** Things that pop up and fade: damage numbers, the gold coin counter, and level ups. */
public final class Popups {
	private static final int GOLD = 0xFFD23F, MOST_EACH = 4, COIN_TIME = 2200, BANNER_TIME = 3000;

	/** By Combat's icon numbers. */
	private static final String[] ICONS = {"", "drop", "flame", "frost", "shield", "leaf", "zap", "skull"};

	/** Whether big words are on screen right now. */
	static boolean isTalking() {
		return !BANNERS.isEmpty();
	}

	private static final class Pop {
		final Net.Number number;
		int amount;
		long from = Util.getMillis();
		final double side = Math.random() - 0.5;

		Pop(Net.Number number) {
			this.number = number;
			amount = number.amount();
		}
	}

	private static final List<Pop> NUMBERS = new ArrayList<>();
	private static int coins, chain;
	private static long coinsAt;
	/** Big words in the middle. They take turns instead of covering each other. */
	private record Banner(String text, String under, int color) {
	}

	private static final java.util.ArrayDeque<Banner> BANNERS = new java.util.ArrayDeque<>();
	private static long bannerAt;

	private Popups() {
	}

	static void number(Net.Number number) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null && number.on() == client.player.getId() && client.options.getCameraType().isFirstPerson()) {
			return; // you can't see yourself, so there's nothing to put it next to
		}
		// Hits that land together count as one, and nobody has more than a few numbers at a time. Fast weapons stay readable.
		long now = Util.getMillis();
		List<Pop> same = NUMBERS.stream().filter(pop -> pop.number.on() == number.on()).toList();
		for (Pop pop : same) {
			if (pop.number.style() == number.style() && pop.number.icon() == number.icon() && now - pop.from < (number.style() == Combat.OVER_TIME ? 260 : 45)) {
				pop.amount += number.amount();
				return;
			}
		}
		if (same.size() >= MOST_EACH) {
			NUMBERS.remove(same.getFirst());
		}
		if (NUMBERS.size() > 40) {
			NUMBERS.removeFirst();
		}
		NUMBERS.add(new Pop(number));
	}

	/** Pickups close together add up, and each one rings a little higher. */
	static void coins(int amount) {
		long now = Util.getMillis();
		boolean together = now - coinsAt < 1400;
		coins = together ? coins + amount : amount;
		chain = together ? Math.min(chain + 1, 14) : 0;
		coinsAt = now;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.35F, 0.9F + chain * 0.07F);
			player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F, 1.1F + chain * 0.06F);
			if (amount >= 25) {
				player.playSound(SoundEvents.PLAYER_LEVELUP, 0.25F, 1.7F);
			}
		}
	}

	static void banner(String text, String under, int color) {
		if (BANNERS.isEmpty()) {
			bannerAt = Util.getMillis();
		} else if (BANNERS.size() > 3) {
			return;
		}
		BANNERS.add(new Banner(text, under, color));
	}

	static void draw(GuiGraphicsExtractor graphics, Font font) {
		long now = Util.getMillis();
		numbers(graphics, font, now);
		int middle = graphics.guiWidth() / 2;
		if (now - coinsAt < COIN_TIME && coins > 0) {
			float age = now - coinsAt;
			float pop = 1 + 0.35F * Math.max(0, 1 - age / 160);
			String text = "+" + String.format(java.util.Locale.ROOT, "%,d", coins) + (coins == 1 ? " coin" : " coins");
			big(graphics, font, text, middle, graphics.guiHeight() - 84 - Math.min(4, age / 40), 1.7F * pop, GOLD, fade(age, COIN_TIME));
		}
		int bannerTime = BANNERS.size() > 1 ? 1500 : BANNER_TIME;
		if (!BANNERS.isEmpty() && now - bannerAt >= bannerTime) {
			BANNERS.removeFirst();
			bannerAt = now;
			bannerTime = BANNERS.size() > 1 ? 1500 : BANNER_TIME;
		}
		if (!BANNERS.isEmpty()) {
			Banner banner = BANNERS.getFirst();
			float age = now - bannerAt;
			float alpha = fade(age, bannerTime);
			float y = Math.max(graphics.guiHeight() * 0.27F, Hud.below + 16); // never over what's at the top
			big(graphics, font, banner.text, middle, y, 2.2F + 0.8F * Math.max(0, 1 - age / 200), banner.color, alpha);
			big(graphics, font, banner.under, middle, y + 24, 1, 0xFFFFFF, alpha);
		}
	}

	private static float fade(float age, float time) {
		return Math.min(1, (time - age) / 400);
	}

	private static void numbers(GuiGraphicsExtractor graphics, Font font, long now) {
		NUMBERS.removeIf(pop -> now - pop.from > 850);
		Minecraft client = Minecraft.getInstance();
		for (Pop pop : NUMBERS) {
			Net.Number number = pop.number;
			float age = (now - pop.from) / 850F;
			double rise = 1.1 * (1 - (1 - age) * (1 - age));
			Vec3 screen = client.gameRenderer.projectPointToScreen(new Vec3(number.x(), number.y() + rise, number.z()));
			if (screen.z > 1 || Math.abs(screen.x) > 1.2 || Math.abs(screen.y) > 1.2) {
				continue; // behind the camera or off screen
			}
			double far = client.gameRenderer.mainCamera().position().distanceTo(new Vec3(number.x(), number.y(), number.z()));
			boolean crit = number.style() == Combat.CRIT || number.style() == Combat.HEAD || number.style() == Combat.ENHANCED;
			float size = (float) Math.max(0.6, Math.min(1.25, 7 / Math.max(3, far))) * (number.style() == Combat.ENHANCED ? 1.9F : number.style() == Combat.HEAD ? 1.55F : crit ? 1.4F : number.style() == Combat.OVER_TIME ? 0.8F : 1);
			size *= 1 + 0.35F * Math.max(0, 1 - age * 7);
			String text = switch (number.style()) {
				case Combat.IMMUNE -> "Immune";
				case Combat.HEAL -> "+" + pop.amount;
				case Combat.CRIT, Combat.HEAD -> pop.amount + "!";
				case Combat.ENHANCED -> pop.amount + "!!";
				default -> Integer.toString(pop.amount);
			};
			float x = (float) ((screen.x + 1) / 2 * graphics.guiWidth() + pop.side * 26 * (0.4 + age));
			float y = (float) ((1 - screen.y) / 2 * graphics.guiHeight());
			float alpha = Math.min(1, (1 - age) * 3);
			big(graphics, font, text, x, y, size, number.color(), alpha);
			String icon = ICONS[Math.max(0, Math.min(ICONS.length - 1, number.icon()))];
			if (!icon.isEmpty()) {
				graphics.pose().pushMatrix();
				graphics.pose().translate(x - font.width(text) * size / 2 - 6 * size, y - 0.5F * size);
				graphics.pose().scale(size * 0.55F, size * 0.55F);
				Hud.icon(graphics, icon, -8, -8, (int) (alpha * 255) << 24 | number.color());
				graphics.pose().popMatrix();
			}
		}
	}

	/** Centered text at any size, with a dark edge so it reads on anything. */
	static void big(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, float scale, int rgb, float alpha) {
		int a = (int) (Math.max(0, Math.min(1, alpha)) * 255);
		if (a < 8 || text.isEmpty()) {
			return;
		}
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		int left = -font.width(text) / 2, top = -4, edge = a * 3 / 4 << 24;
		graphics.text(font, text, left - 1, top, edge, false);
		graphics.text(font, text, left + 1, top, edge, false);
		graphics.text(font, text, left, top - 1, edge, false);
		graphics.text(font, text, left, top + 1, edge, false);
		graphics.text(font, text, left, top, a << 24 | rgb & 0xFFFFFF, false);
		graphics.pose().popMatrix();
	}
}
