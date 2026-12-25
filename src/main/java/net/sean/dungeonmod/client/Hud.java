package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.ModItems;
import net.sean.dungeonmod.Net.Stat;
import net.sean.dungeonmod.Slot;

/** Health and mana bars where the hearts and hunger were, abilities beside the hotbar, and the run's status up top. */
public final class Hud {
	private static final int EDGE = 0xFF120B19, INK = 0xFFFFFFFF, DIM = 0xFFC3B2D1;
	private static final int HEALTH_SHOWN = 5; // one point of game health reads as this many
	private static final HudElement NOTHING = (graphics, delta) -> {
	};

	private Hud() {
	}

	public static void register() {
		for (Identifier hidden : new Identifier[] {VanillaHudElements.HEALTH_BAR, VanillaHudElements.ARMOR_BAR, VanillaHudElements.FOOD_BAR}) {
			HudElementRegistry.replaceElement(hidden, vanilla -> NOTHING);
		}
		// The level number sits right where our bars are.
		HudElementRegistry.replaceElement(VanillaHudElements.EXPERIENCE_LEVEL, vanilla -> (graphics, delta) -> {
			if (!DungeonModClient.fighting()) {
				vanilla.extractRenderState(graphics, delta);
			}
		});
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, DungeonMod.id("bars"), Hud::draw);
	}

	private static void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}
		int middle = graphics.guiWidth() / 2, bottom = graphics.guiHeight();
		status(graphics, client.font, middle);
		if (player.isSpectator() || player.isCreative() && !DungeonModClient.fighting()) {
			return;
		}
		int y = bottom - 41;
		boolean fighting = DungeonModClient.fighting();
		int health = Math.round(player.getHealth() * HEALTH_SHOWN), most = Math.round(player.getMaxHealth() * HEALTH_SHOWN);
		bar(graphics, client.font, middle - 91, y, fighting ? 106 : 182, player.getHealth() / player.getMaxHealth(),
				DungeonModClient.stat(Stat.RAGE) > 0 ? 0xFFFF7A1A : 0xFFE8402C, health + " / " + most);
		if (!fighting) {
			return;
		}
		int mana = DungeonModClient.stat(Stat.MANA);
		bar(graphics, client.font, middle + 19, y, 72, mana / 100F, 0xFF2F8FE8, Integer.toString(mana));

		int x = middle + 98 + (player.getOffhandItem().isEmpty() ? 0 : 2);
		ability(graphics, client.font, x, bottom - 21, "charge", Slot.SECONDARY, Stat.COOL_1, Stat.FULL_1, true);
		ability(graphics, client.font, x + 21, bottom - 21, "cyclone", Slot.ABILITY_1, Stat.COOL_2, Stat.FULL_2, mana >= 40);
		ability(graphics, client.font, x + 42, bottom - 21, "rage", Slot.ABILITY_2, Stat.COOL_3, Stat.FULL_3, true);
		ultimate(graphics, client.font, x + 66, bottom - 27);
	}

	private static void bar(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, float full, int color, String label) {
		graphics.fill(x, y, x + width, y + 10, EDGE);
		int fill = Math.round((width - 2) * Math.max(0, Math.min(1, full)));
		graphics.fill(x + 1, y + 1, x + 1 + fill, y + 9, color);
		graphics.fill(x + 1, y + 1, x + 1 + fill, y + 3, 0x50FFFFFF);
		graphics.fill(x + 1, y + 7, x + 1 + fill, y + 9, 0x40000000);
		graphics.text(font, label, x + (width - font.width(label)) / 2, y + 1, INK, true);
	}

	private static void ability(GuiGraphicsExtractor graphics, Font font, int x, int y, String icon, Slot slot, Stat cool, Stat full, boolean affordable) {
		graphics.fill(x, y, x + 20, y + 20, EDGE);
		icon(graphics, icon, x + 2, y + 2);
		int left = DungeonModClient.stat(cool);
		if (left > 0) {
			graphics.fill(x + 1, y + 19 - Math.round(18F * left / Math.max(1, DungeonModClient.stat(full))), x + 19, y + 19, 0xC0120B19);
			String seconds = Integer.toString((left + 19) / 20);
			graphics.text(font, seconds, x + 10 - font.width(seconds) / 2, y + 6, INK, true);
		} else if (!affordable) {
			graphics.fill(x + 1, y + 1, x + 19, y + 19, 0xA0120B19);
		}
		label(graphics, font, slot, x + 10, y - 9);
	}

	private static void ultimate(GuiGraphicsExtractor graphics, Font font, int x, int y) {
		int charge = DungeonModClient.stat(Stat.ULTIMATE);
		boolean ready = charge >= 100;
		graphics.fill(x, y, x + 26, y + 26, ready ? 0xFFFFD35C : EDGE);
		graphics.fill(x + 2, y + 2, x + 24, y + 24, EDGE);
		graphics.fill(x + 2, y + 24 - Math.round(22 * charge / 100F), x + 24, y + 24, ready ? 0xFFB8321F : 0xFF5A2A50);
		icon(graphics, "worldbreaker", x + 5, y + 5);
		if (!ready) {
			graphics.fill(x + 2, y + 2, x + 24, y + 24, 0x90120B19);
			String text = charge + "%";
			graphics.text(font, text, x + 13 - font.width(text) / 2, y + 9, INK, true);
		}
		label(graphics, font, Slot.ULTIMATE, x + 13, y - 9);
	}

	// Shows whatever the button is bound to, shortened to fit.
	private static void label(GuiGraphicsExtractor graphics, Font font, Slot slot, int middle, int y) {
		String key = DungeonModClient.KEYS.get(slot).getTranslatedKeyMessage().getString();
		key = switch (key) {
			case "Left Button" -> "LMB";
			case "Right Button" -> "RMB";
			default -> key.length() > 4 ? key.substring(0, 4) : key;
		};
		graphics.text(font, key, middle - font.width(key) / 2, y, DIM, true);
	}

	private static void icon(GuiGraphicsExtractor graphics, String name, int x, int y) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/gui/" + name + ".png"), x, y, 0, 0, 16, 16, 16, 16);
	}

	private static void status(GuiGraphicsExtractor graphics, Font font, int middle) {
		int phase = DungeonModClient.stat(Stat.PHASE), mine = DungeonModClient.stat(Stat.READY);
		if (phase == 0) {
			return;
		}
		String key = DungeonModClient.KEYS.get(Slot.READY).getTranslatedKeyMessage().getString();
		int seconds = DungeonModClient.stat(Stat.SECONDS);
		String top, under = "";
		if (phase == 2) {
			top = "Entering in " + seconds;
			under = "Press " + key + " to cancel";
		} else if (phase == 1) {
			top = DungeonModClient.stat(Stat.READY_COUNT) + " of " + DungeonModClient.stat(Stat.PLAYERS) + " ready";
			under = mine == 1 ? "Waiting for the others" : "Press " + key + " to ready up";
		} else if (mine != 2) {
			top = "Dungeon in progress";
			under = "You can join the next run";
		} else if (phase == 4) {
			top = "Grab your loot";
			under = "Back to town in " + seconds;
		} else {
			top = "Room " + Math.max(1, DungeonModClient.stat(Stat.ROOM)) + " of 3";
		}
		int y = phase == 3 && DungeonModClient.stat(Stat.ROOM) == 3 ? 24 : 6; // under the boss bar
		int width = Math.max(font.width(top), font.width(under)) + 12;
		graphics.fill(middle - width / 2, y, middle + width / 2, y + (under.isEmpty() ? 14 : 25), 0xB0120B19);
		graphics.text(font, top, middle - font.width(top) / 2, y + 3, INK, true);
		graphics.text(font, under, middle - font.width(under) / 2, y + 14, DIM, true);
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			String coins = player.getInventory().countItem(ModItems.COIN) + " coins";
			graphics.text(font, coins, graphics.guiWidth() - font.width(coins) - 6, 6, 0xFFFFD35C, true);
		}
	}
}
