package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Layout;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Rooms;
import net.sean.dungeonmod.Slot;

/** Health and mana bars where the hearts and hunger were, abilities beside the hotbar, and the run's status up top. */
public final class Hud {
	private static final int EDGE = 0xFF120B19, INK = 0xFFFFFFFF, DIM = 0xFFC3B2D1;
	static final int HEALTH_SHOWN = 5; // one point of game health reads as this many
	private static final HudElement NOTHING = (graphics, delta) -> {
	};

	private static final int CELL = 13; // one dungeon cell on the map, in pixels

	private static int earned;
	private static long earnedAt;

	private Hud() {
	}

	/** Coins just came in. Several quick ones add up into one number. */
	static void earned(int coins) {
		long now = net.minecraft.util.Util.getMillis();
		earned = now - earnedAt < 1500 ? earned + coins : coins;
		earnedAt = now;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 0.25F, 1.5F);
		}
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
				DungeonModClient.stat(Field.RAGE) > 0 ? 0xFFFF7A1A : 0xFFE8402C, health + " / " + most);
		if (!fighting) {
			return;
		}
		int mana = DungeonModClient.stat(Field.MANA);
		bar(graphics, client.font, middle + 19, y, 72, mana / 100F, 0xFF2F8FE8, Integer.toString(mana));

		int x = middle + 98 + (player.getOffhandItem().isEmpty() ? 0 : 2);
		ability(graphics, client.font, x, bottom - 21, "charge", Slot.SECONDARY, Field.COOL_1, Field.FULL_1, true);
		ability(graphics, client.font, x + 21, bottom - 21, "cyclone", Slot.ABILITY_1, Field.COOL_2, Field.FULL_2, mana >= 40);
		ability(graphics, client.font, x + 42, bottom - 21, "rage", Slot.ABILITY_2, Field.COOL_3, Field.FULL_3, true);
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

	private static void ability(GuiGraphicsExtractor graphics, Font font, int x, int y, String icon, Slot slot, Field cool, Field full, boolean affordable) {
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
		int charge = DungeonModClient.stat(Field.ULTIMATE);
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
		int phase = DungeonModClient.stat(Field.PHASE), mine = DungeonModClient.stat(Field.READY);
		if (phase == 0) {
			return;
		}
		String key = DungeonModClient.KEYS.get(Slot.READY).getTranslatedKeyMessage().getString();
		int seconds = DungeonModClient.stat(Field.SECONDS);
		String top, under = "";
		if (phase == 2) {
			top = "Entering in " + seconds;
			under = "Press " + key + " to cancel";
		} else if (phase == 1) {
			top = "Floor " + DungeonModClient.stat(Field.FLOOR) + ": " + DungeonModClient.stat(Field.READY_COUNT) + " of " + DungeonModClient.stat(Field.PLAYERS) + " ready";
			under = mine == 1 ? "Waiting for the others" : "Press " + key + " at any time to go in";
		} else if (mine != 2) {
			top = "Dungeon in progress";
			under = "You can join the next run";
		} else if (phase == 4) {
			top = "Grab your loot";
			under = "Back to town in " + seconds;
		} else {
			int won = DungeonModClient.stat(Field.CLEARED), needed = DungeonModClient.stat(Field.NEEDED), boss = DungeonModClient.stat(Field.BOSS);
			top = "Floor " + DungeonModClient.stat(Field.FLOOR);
			under = boss == 2 ? "Beat the boss" : won < needed ? "Clear " + (needed - won) + " more " + (needed - won == 1 ? "room" : "rooms") + " to open the boss door"
					: boss == 0 ? "Find the boss door" : "The boss door is open";
		}
		int y = phase == 3 && DungeonModClient.stat(Field.BOSS) == 2 ? 24 : 6; // under the boss bar
		int width = Math.max(font.width(top), font.width(under)) + 12;
		graphics.fill(middle - width / 2, y, middle + width / 2, y + (under.isEmpty() ? 14 : 25), 0xB0120B19);
		graphics.text(font, top, middle - font.width(top) / 2, y + 3, INK, true);
		graphics.text(font, under, middle - font.width(under) / 2, y + 14, DIM, true);
		String coins = String.format(java.util.Locale.ROOT, "%,d", DungeonModClient.stat(Field.COINS));
		int right = graphics.guiWidth() - 6;
		graphics.text(font, coins, right - font.width(coins), 8, 0xFFFFD35C, true);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/item/coin.png"), right - font.width(coins) - 18, 4, 0, 0, 16, 16, 16, 16);
		if (net.minecraft.util.Util.getMillis() - earnedAt < 1500) {
			String plus = "+" + earned;
			graphics.text(font, plus, right - font.width(coins) - 24 - font.width(plus), 8, INK, true);
		}
		map(graphics, font);
	}

	/** Rooms you've found, top left. Grey ones are still waiting, bright ones are cleared, and a red bar is a shut door. */
	private static void map(GuiGraphicsExtractor graphics, Font font) {
		java.util.List<Integer> chart = DungeonModClient.chart;
		if (chart.size() < 2) {
			return;
		}
		int wide = chart.get(0), deep = chart.get(1), left = 8, top = 8;
		graphics.fill(left - 4, top - 4, left + wide * CELL + 4, top + deep * CELL + 4, 0xB0120B19);
		for (int z = 0; z < deep; z++) {
			for (int x = 0; x < wide; x++) {
				int at = 2 + (z * wide + x) * 3, room = chart.get(at), state = chart.get(at + 1);
				if (room == 0) {
					continue;
				}
				int color = color(Layout.Kind.values()[chart.get(at + 2)]);
				if (state == 1) {
					color = Layout.Kind.values()[chart.get(at + 2)] == Layout.Kind.BOSS ? 0xFF6E1F2B : 0xFF5C5566;
				} else if (state == 2 && net.minecraft.util.Util.getMillis() / 300 % 2 == 0) {
					color = INK;
				}
				// Cells of the same room run together.
				int x0 = left + x * CELL + 1, z0 = top + z * CELL + 1;
				boolean east = x + 1 < wide && chart.get(at + 3) == room, south = z + 1 < deep && chart.get(at + wide * 3) == room;
				graphics.fill(x0, z0, x0 + CELL - (east ? 0 : 2), z0 + CELL - (south ? 0 : 2), color);
			}
		}
		for (int i = 2 + wide * deep * 3; i + 3 < chart.size(); i += 4) {
			int x = left + chart.get(i) * CELL, z = top + chart.get(i + 1) * CELL;
			int color = chart.get(i + 3) == 1 ? 0xFFFF3B30 : 0xFFD9CDE6;
			if (chart.get(i + 2) == 1) {
				graphics.fill(x + CELL - 1, z + 4, x + CELL + 1, z + 9, color);
			} else {
				graphics.fill(x + 4, z + CELL - 1, x + 9, z + CELL + 1, color);
			}
		}
		Minecraft client = Minecraft.getInstance();
		for (AbstractClientPlayer other : client.level.players()) {
			double x = (other.getX() - Rooms.ORIGIN_X) / Rooms.CELL, z = (other.getZ() - Rooms.ORIGIN_Z) / Rooms.CELL;
			if (x < 0 || z < 0 || x >= wide || z >= deep || other.isSpectator()) {
				continue;
			}
			int px = left + (int) (x * CELL), pz = top + (int) (z * CELL);
			graphics.fill(px - 2, pz - 2, px + 2, pz + 2, 0xFF000000);
			graphics.fill(px - 1, pz - 1, px + 1, pz + 1, other == client.player ? 0xFF5FE0D6 : 0xFFFFD35C);
		}
	}

	private static int color(Layout.Kind kind) {
		return switch (kind) {
			case START -> 0xFF4FAE5B;
			case BOSS -> 0xFFC2303A;
			case TREASURE -> 0xFFE8B33C;
			case CRYPT -> 0xFF7E6BB0;
			case BONES -> 0xFFB9AD93;
			case NEST -> 0xFF6E8F4E;
			case BARRACKS -> 0xFFA5774A;
			case EMBER -> 0xFFD0632F;
		};
	}
}
