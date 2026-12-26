package net.sean.dungeonmod.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.LootRules;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Rarity;
import net.sean.dungeonmod.Smith;
import net.sean.dungeonmod.Stat;
import net.sean.dungeonmod.mixin.ContainerScreenAccessor;

/**
 * Finds things in a full backpack. Whatever doesn't fit the filter goes dark, and new loot that doesn't fit is
 * destroyed when you walk over it, unless you switch that off. What's already in your backpack is safe.
 * Sorting does move things, but only when you press a sort button, and never what you locked. Choices are kept between sessions.
 */
public final class LootFilter {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dungeon-mod-filter.json");
	private static final String[] SORT = {"rarity", "level", "power", "newest"}, SORT_LABEL = {"Rarity", "Level", "Power", "Newest"};
	private static final int WIDE = 116, HIGH = 194, ROWS = 8;
	private static LootRules choices = new LootRules();
	private static boolean open;

	private LootFilter() {
	}

	static void close() {
		open = false;
	}

	static void register() {
		try {
			if (Files.exists(FILE)) {
				LootRules saved = new Gson().fromJson(Files.readString(FILE), LootRules.class);
				choices = saved == null || !saved.isValid() ? choices : saved;
			}
		} catch (IOException | JsonParseException problem) {
			DungeonMod.LOGGER.warn("Couldn't read the loot filter", problem);
		}
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof InventoryScreen inventory) {
				ScreenMouseEvents.allowMouseClick(screen).register((shown, event) -> !click(client, inventory, event.x(), event.y(), event.button(), (event.modifiers() & 4) != 0));
			}
		});
	}

	/** Tells the server, which is the one that decides what you leave on the floor. */
	static void send() {
		if (ClientPlayNetworking.canSend(Net.Act.TYPE)) {
			ClientPlayNetworking.send(new Net.Act("filter", new Gson().toJson(choices)));
		}
	}

	static boolean blockView() {
		return choices.blockView;
	}

	/** Back to showing everything and destroying nothing. Your camera choice isn't part of it. */
	public static void reset() {
		boolean view = choices.blockView;
		choices = new LootRules();
		choices.blockView = view;
		save();
	}

	private static void save() {
		send();
		try {
			Files.writeString(FILE, new Gson().toJson(choices));
		} catch (IOException problem) {
			DungeonMod.LOGGER.warn("Couldn't save the loot filter", problem);
		}
	}

	private static int left(InventoryScreen screen) {
		return ((ContainerScreenAccessor) screen).dungeon$left();
	}

	private static int top(InventoryScreen screen) {
		return ((ContainerScreenAccessor) screen).dungeon$top();
	}

	private static List<Stat> stats() {
		return List.of(Stat.values());
	}

	/** Better than what you have on or in your hand, going by a rough score. */
	static boolean isUpgrade(Minecraft client, ItemStack stack) {
		if (!Gear.isGear(stack) || stack == client.player.getMainHandItem()) {
			return false;
		}
		HeroClass hero = ClientState.progress.heroClass();
		ItemStack worn;
		if (stack.has(Gear.WEAPON)) {
			worn = stack.has(Gear.ORB) ? client.player.getOffhandItem() : client.player.getMainHandItem();
			if (!worn.has(Gear.WEAPON) || !stack.get(Gear.WEAPON).fits(hero)) {
				return false;
			}
		} else {
			worn = Equipment.wornInstead(client.player, stack);
		}
		return Gear.score(stack, hero) > (worn.isEmpty() ? 0 : Gear.score(worn, hero)) * 1.05F;
	}

	/** The number the server knows this slot by, or -1. */
	private static int number(Slot slot) {
		return slot instanceof Equipment.EquipmentSlot ? Smith.EQUIPMENT_SLOTS + slot.getContainerSlot() : slot.container instanceof Inventory ? slot.getContainerSlot() : -1;
	}

	/** Over the items and under the tooltips. The game has already moved everything to the inventory's corner. */
	public static void slots(InventoryScreen screen, GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		boolean on = choices.isOn();
		for (Slot slot : screen.getMenu().slots) {
			if (!slot.hasItem() || !slot.isActive() || slot.x < -900 || number(slot) < 0) {
				continue;
			}
			int sx = slot.x, sy = slot.y;
			boolean worn = slot instanceof Equipment.EquipmentSlot || number(slot) >= 36;
			if (on && !worn && !choices.fits(slot.getItem())) {
				graphics.fill(sx, sy, sx + 16, sy + 16, 0xC8302838);
			} else if (choices.upgrades && !worn && isUpgrade(client, slot.getItem())) {
				graphics.outline(sx - 1, sy - 1, 18, 18, 0xFF5BE05A);
				for (int i = 0; i < 3; i++) { // a little arrow up
					graphics.fill(sx + 13 - i, sy + 1 + i, sx + 14 + i, sy + 2 + i, 0xFF5BE05A);
				}
			}
			if (Gear.isLocked(slot.getItem())) {
				graphics.pose().pushMatrix();
				graphics.pose().translate(sx - 1, sy + 8);
				graphics.pose().scale(0.55F, 0.55F);
				Hud.icon(graphics, "lock", 0, 0, 0xFFFFD35C);
				graphics.pose().popMatrix();
			}
		}
	}

	public static void background(InventoryScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Font font = Minecraft.getInstance().font;
		boolean on = choices.isOn();
		Ui.button(graphics, font, "Filter", buttonX(screen), buttonY(screen), 44, 13, open || on, true, mouseX, mouseY);
		Ui.button(graphics, font, "Character", buttonX(screen), buttonY(screen) + 15, 44, 13, false, true, mouseX, mouseY);
		if (Ui.button(graphics, font, choices.blockView ? "Block: 3rd" : "Block: 1st", buttonX(screen), buttonY(screen) + 30, 44, 13, false, true, mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(font, Component.literal("Where the camera goes while you block with a longsword"), mouseX, mouseY);
		}
		if (open) {
			panel(screen, graphics, font, mouseX, mouseY);
		}
	}

	private static int buttonX(InventoryScreen screen) {
		return left(screen) + Equipment.PANEL_X;
	}

	private static int buttonY(InventoryScreen screen) {
		return top(screen) + 98;
	}

	private static int panelX(InventoryScreen screen) {
		return left(screen) + 179;
	}

	private static String row(int which) {
		return switch (which) {
			case 0 -> "Show: " + LootRules.CATEGORY[choices.category];
			case 1 -> "Class: " + (choices.hero == 0 ? "All" : choices.hero > HeroClass.values().length ? "Universal" : HeroClass.values()[choices.hero - 1].label);
			case 2 -> "Stat: " + (choices.stat == 0 ? "Any" : stats().get(choices.stat - 1).brief);
			case 3 -> "Set pieces only";
			case 4 -> "Uniques only";
			case 5 -> "Special effects only";
			case 6 -> "Point out upgrades";
			default -> "Destroy the rest: " + (choices.discard ? "On" : "Off");
		};
	}

	private static boolean lit(int which) {
		return switch (which) {
			case 0 -> choices.category > 0;
			case 1 -> choices.hero > 0;
			case 2 -> choices.stat > 0;
			case 3 -> choices.sets;
			case 4 -> choices.uniques;
			case 5 -> choices.special;
			case 6 -> choices.upgrades;
			default -> choices.discard;
		};
	}

	private static void panel(InventoryScreen screen, GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		int x = panelX(screen), y = top(screen);
		Ui.panel(graphics, x, y, WIDE, HIGH, 0x8F7AB0);
		for (int i = 0; i < Rarity.values().length; i++) {
			int cx = x + 6 + i * 18;
			boolean on = choices.rarities[i], here = Ui.over(mouseX, mouseY, cx, y + 7, 15, 13);
			graphics.fill(cx, y + 7, cx + 15, y + 20, on ? 0xFFFFFFFF : 0xFF3A3042);
			graphics.fill(cx + 1, y + 8, cx + 14, y + 19, on ? 0xFF000000 | Rarity.values()[i].color : 0xFF1A1120);
			if (here) {
				graphics.setTooltipForNextFrame(font, Component.literal(Rarity.values()[i].label), mouseX, mouseY);
			}
		}
		for (int i = 0; i < ROWS; i++) {
			if (Ui.button(graphics, font, row(i), x + 5, y + 24 + i * 14, WIDE - 10, 13, lit(i), true, mouseX, mouseY) && i == ROWS - 1) {
				graphics.setComponentTooltipForNextFrame(font, List.of(Component.literal("Dungeon loot your filter hides is destroyed"), Component.literal("when you walk over it. Never Legendaries,"), Component.literal("Mythics or uniques.")), mouseX, mouseY);
			}
		}
		Ui.tiny(graphics, font, "Sort the backpack by", x + 6, y + 139, 0.8F, Ui.DIM);
		for (int i = 0; i < SORT.length; i++) {
			Ui.button(graphics, font, SORT_LABEL[i], x + 5 + i * 27, y + 147, 26, 13, false, true, mouseX, mouseY);
		}
		Ui.button(graphics, font, "Reset filter", x + 5, y + 164, WIDE - 10, 14, false, true, mouseX, mouseY);
		Ui.tiny(graphics, font, "Alt + click an item to lock it", x + 6, y + 184, 0.72F, Ui.DIM);
	}

	/** Returns true if the click was ours. */
	private static boolean click(Minecraft client, InventoryScreen screen, double mx, double my, int button, boolean alt) {
		if (alt) {
			Slot slot = ((ContainerScreenAccessor) screen).dungeon$hovered();
			if (slot != null && Gear.isGear(slot.getItem()) && number(slot) >= 0) {
				ClientPlayNetworking.send(new Net.Act("lock", Integer.toString(number(slot))));
				StatsPanel.tap(client);
				return true;
			}
		}
		if (Ui.over(mx, my, buttonX(screen), buttonY(screen), 44, 13)) {
			open = !open;
			StatsPanel.close();
			StatsPanel.tap(client);
			return true;
		}
		if (Ui.over(mx, my, buttonX(screen), buttonY(screen) + 15, 44, 13)) {
			StatsPanel.tap(client);
			client.player.closeContainer();
			client.gui.setScreen(new CharacterScreen(""));
			return true;
		}
		if (Ui.over(mx, my, buttonX(screen), buttonY(screen) + 30, 44, 13)) {
			choices.blockView = !choices.blockView;
			StatsPanel.tap(client);
			save();
			return true;
		}
		int x = panelX(screen), y = top(screen), by = button == 1 ? -1 : 1;
		if (!open || !Ui.over(mx, my, x, y, WIDE, HIGH)) {
			return false;
		}
		for (int i = 0; i < Rarity.values().length; i++) {
			if (Ui.over(mx, my, x + 6 + i * 18, y + 7, 15, 13)) {
				choices.rarities[i] = !choices.rarities[i];
			}
		}
		for (int i = 0; i < ROWS; i++) {
			if (Ui.over(mx, my, x + 5, y + 24 + i * 14, WIDE - 10, 13)) {
				switch (i) {
					case 0 -> choices.category = Math.floorMod(choices.category + by, LootRules.CATEGORY.length);
					case 1 -> choices.hero = Math.floorMod(choices.hero + by, HeroClass.values().length + 2);
					case 2 -> choices.stat = Math.floorMod(choices.stat + by, stats().size() + 1);
					case 3 -> choices.sets = !choices.sets;
					case 4 -> choices.uniques = !choices.uniques;
					case 5 -> choices.special = !choices.special;
					case 6 -> choices.upgrades = !choices.upgrades;
					default -> choices.discard = !choices.discard;
				}
			}
		}
		if (Ui.over(mx, my, x + 5, y + 164, WIDE - 10, 14)) {
			reset();
		}
		for (int i = 0; i < SORT.length; i++) {
			if (Ui.over(mx, my, x + 5 + i * 27, y + 147, 26, 13)) {
				ClientPlayNetworking.send(new Net.Act("sort", SORT[i]));
			}
		}
		StatsPanel.tap(client);
		save();
		return true;
	}
}
