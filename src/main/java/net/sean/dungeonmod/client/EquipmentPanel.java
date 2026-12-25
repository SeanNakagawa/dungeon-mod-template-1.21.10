package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.mixin.ContainerScreenAccessor;

/** The panel of equipment slots left of the inventory, and the second tooltip that shows what you already have on. */
public final class EquipmentPanel {
	private EquipmentPanel() {
	}

	static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof AbstractContainerScreen<?> container) {
				ScreenEvents.afterExtract(screen).register((shown, graphics, mouseX, mouseY, delta) -> compare(client, container, graphics, mouseX, mouseY));
			}
		});
	}

	/** Drawn with the inventory's own background, so items end up on top. */
	public static void background(GuiGraphicsExtractor graphics, int left, int top) {
		int x = left + Equipment.PANEL_X, y = top + 4, wide = Equipment.PANEL_WIDE, high = Equipment.PANEL_HIGH;
		graphics.fill(x + 1, y, x + wide - 1, y + high, 0xFF000000);
		graphics.fill(x, y + 1, x + wide, y + high - 1, 0xFF000000);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + high - 1, 0xFFFFFFFF);
		graphics.fill(x + 3, y + 3, x + wide - 1, y + high - 1, 0xFF555555);
		graphics.fill(x + 3, y + 3, x + wide - 3, y + high - 3, 0xFFC6C6C6);
		for (Slot slot : Minecraft.getInstance().player.inventoryMenu.slots) {
			if (slot instanceof Equipment.EquipmentSlot ours) {
				int sx = left + slot.x, sy = top + slot.y;
				graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
				graphics.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
				graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
				if (!slot.hasItem()) {
					graphics.blit(RenderPipelines.GUI_TEXTURED, DungeonMod.id("textures/gui/slot_" + ours.kind().kind + ".png"), sx, sy, 0, 0, 16, 16, 16, 16, 0xFF6A6A6A);
				}
			}
		}
	}

	/** Whether a click there is on the panel, so it doesn't count as throwing something out. */
	public static boolean covers(double mouseX, double mouseY, int left, int top) {
		int x = left + Equipment.PANEL_X, y = top + 4;
		return mouseX >= x && mouseX < x + Equipment.PANEL_WIDE && mouseY >= y && mouseY < y + Equipment.PANEL_HIGH;
	}

	private static void compare(Minecraft client, AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Slot slot = ((ContainerScreenAccessor) screen).dungeon$hovered();
		if (client.player == null || slot == null) {
			return;
		}
		if (!slot.hasItem()) {
			if (slot instanceof Equipment.EquipmentSlot ours && slot.isActive() && screen.getMenu().getCarried().isEmpty()) {
				graphics.setComponentTooltipForNextFrame(client.font, List.of(Component.literal(ours.kind().label)), mouseX, mouseY);
			}
			return;
		}
		ItemStack worn = Equipment.wornInstead(client.player, slot.getItem());
		if (worn.isEmpty() || !Gear.isGear(worn)) {
			return;
		}
		Font font = client.font;
		List<Component> lines = new ArrayList<>();
		lines.add(Component.literal("Wearing now").withStyle(style -> style.withColor(0xC3B2D1)));
		lines.add(Gear.name(worn));
		lines.addAll(Gear.describe(worn, ItemStack.EMPTY));
		lines.add(Gear.bottom(worn));
		int wide = lines.stream().mapToInt(font::width).max().orElse(0), high = lines.size() * 10 + 2;
		int other = Screen.getTooltipFromItem(client, slot.getItem()).stream().mapToInt(font::width).max().orElse(0);
		// On the other side of the cursor from the normal tooltip.
		boolean flipped = mouseX + 12 + other + 4 > graphics.guiWidth();
		int x = flipped ? mouseX - 24 - other - wide - 8 : mouseX - 18 - wide;
		if (x < 5) {
			x = flipped ? Math.min(mouseX + 14, graphics.guiWidth() - wide - 5) : mouseX + 12 + other + 14;
		}
		int y = Math.max(5, Math.min(mouseY - 12, graphics.guiHeight() - high - 5));
		graphics.nextStratum();
		graphics.fill(x - 4, y - 4, x + wide + 4, y + high + 2, 0xFF5A4A66);
		graphics.fill(x - 3, y - 3, x + wide + 3, y + high + 1, 0xFF140B1C);
		for (int i = 0; i < lines.size(); i++) {
			graphics.text(font, lines.get(i), x, y + i * 10 + (i > 1 ? 2 : 0), 0xFFFFFFFF, true);
		}
	}
}
