package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Net.Stat;
import net.sean.dungeonmod.mixin.ContainerScreenAccessor;

/** Your stats, on the right of the inventory. New ones like magic power and luck go in as another row. */
public final class StatsPanel {
	private static final int INVENTORY_WIDTH = 176, WIDTH = 112, ROW = 13;

	private StatsPanel() {
	}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof InventoryScreen inventory) {
				ScreenEvents.afterExtract(screen).register((shown, graphics, mouseX, mouseY, delta) -> draw(client, inventory, graphics));
			}
		});
	}

	private static void draw(Minecraft client, InventoryScreen screen, GuiGraphicsExtractor graphics) {
		LocalPlayer player = client.player;
		int x = ((ContainerScreenAccessor) screen).dungeon$left() + INVENTORY_WIDTH + 4, y = ((ContainerScreenAccessor) screen).dungeon$top();
		if (player == null || x + WIDTH > graphics.guiWidth()) {
			return; // no room next to an open recipe book
		}
		String[][] rows = {
				{"Health", Integer.toString(Math.round(player.getMaxHealth() * Hud.HEALTH_SHOWN))},
				{"Mana", "100"},
				{"Armor", Integer.toString(player.getArmorValue())},
				{"Damage", String.format(java.util.Locale.ROOT, "%.1f", player.getAttributeValue(Attributes.ATTACK_DAMAGE))},
		};
		Font font = client.font;
		int height = 48 + rows.length * ROW;
		// The same grey, bevelled look as the inventory.
		graphics.fill(x + 1, y, x + WIDTH - 1, y + height, 0xFF000000);
		graphics.fill(x, y + 1, x + WIDTH, y + height - 1, 0xFF000000);
		graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + height - 1, 0xFFFFFFFF);
		graphics.fill(x + 3, y + 3, x + WIDTH - 1, y + height - 1, 0xFF555555);
		graphics.fill(x + 3, y + 3, x + WIDTH - 3, y + height - 3, 0xFFC6C6C6);
		graphics.text(font, "Stats", x + 8, y + 7, 0xFF404040, false);

		// Coins get their own slot
		graphics.fill(x + 7, y + 19, x + WIDTH - 7, y + 37, 0xFF373737);
		graphics.fill(x + 8, y + 20, x + WIDTH - 7, y + 37, 0xFFFFFFFF);
		graphics.fill(x + 8, y + 20, x + WIDTH - 8, y + 36, 0xFF2B2333);
		graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/item/coin.png"), x + 9, y + 20, 0, 0, 16, 16, 16, 16);
		String coins = String.format(java.util.Locale.ROOT, "%,d", DungeonModClient.stat(Stat.COINS));
		graphics.text(font, "Coins", x + 28, y + 24, 0xFFFFD35C, true);
		graphics.text(font, coins, x + WIDTH - 12 - font.width(coins), y + 24, 0xFFFFFFFF, true);

		for (int i = 0; i < rows.length; i++) {
			int line = y + 42 + i * ROW;
			graphics.text(font, rows[i][0], x + 8, line, 0xFF404040, false);
			graphics.text(font, rows[i][1], x + WIDTH - 10 - font.width(rows[i][1]), line, 0xFF404040, false);
		}
	}
}
