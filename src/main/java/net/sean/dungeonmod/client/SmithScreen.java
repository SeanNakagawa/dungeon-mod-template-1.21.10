package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.EquipSlot;
import net.sean.dungeonmod.Equipment;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Evolution;
import net.sean.dungeonmod.Reforge;
import net.sean.dungeonmod.Smith;

/** The blacksmith: pick something on the left, then break it down or reforge it on the right. */
public class SmithScreen extends Screen {
	private static final int WIDE = 336, HIGH = 208, CELL = 20, ACROSS = 6, LIST = 14;
	private boolean reforging, evolving;
	private int picked = -1;

	private record Entry(int slot, ItemStack stack, boolean worn) {
	}

	/** what is salvage or reforge. */
	public SmithScreen(String what) {
		super(Component.literal("Blacksmith"));
		reforging = what.equals("reforge");
		evolving = what.equals("evolve");
	}

	private int left() {
		return (width - WIDE) / 2;
	}

	private int top() {
		return Math.max(4, (height - HIGH) / 2);
	}

	private int details() {
		return left() + 12 + ACROSS * CELL + 14;
	}

	/** Everything you own that he can work on. Things you have on come last. */
	private List<Entry> entries() {
		List<Entry> entries = new ArrayList<>(), worn = new ArrayList<>();
		var inventory = minecraft.player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (Gear.isGear(inventory.getItem(i)) && (!evolving || Evolution.of(inventory.getItem(i)) != null)) {
				(i < 36 ? entries : worn).add(new Entry(i, inventory.getItem(i), i >= 36));
			}
		}
		for (EquipSlot slot : EquipSlot.values()) {
			ItemStack stack = Equipment.of(minecraft.player).getItem(slot.ordinal());
			if (Gear.isGear(stack) && !evolving) {
				worn.add(new Entry(Smith.EQUIPMENT_SLOTS + slot.ordinal(), stack, true));
			}
		}
		entries.addAll(worn);
		return entries;
	}

	private Entry chosen() {
		return entries().stream().filter(entry -> entry.slot == picked).findFirst().orElse(null);
	}

	private static boolean over(double mouseX, double mouseY, int x, int y, int wide, int high) {
		return mouseX >= x && mouseX < x + wide && mouseY >= y && mouseY < y + high;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = left(), y = top();
		graphics.fill(x, y, x + WIDE, y + HIGH, 0xFF120B19);
		graphics.fill(x + 1, y + 1, x + WIDE - 1, y + HIGH - 1, 0xFF2A2030);
		graphics.fill(x + 1, y + 24, x + WIDE - 1, y + 25, 0xFFB8743C);
		tab(graphics, "Salvage", x + 8, y + 5, !reforging && !evolving, mouseX, mouseY);
		tab(graphics, "Reforge", x + 72, y + 5, reforging, mouseX, mouseY);
		tab(graphics, "Evolve", x + 136, y + 5, evolving, mouseX, mouseY);
		int right = x + WIDE - 8;
		right = money(graphics, "aether", ClientState.get(Field.AETHER), 0xFFB79CFF, right, y + 4) - 8;
		money(graphics, "essence", ClientState.get(Field.ESSENCE), 0xFF8CF0C8, right, y + 4);

		List<Entry> entries = entries();
		ItemStack hovered = ItemStack.EMPTY;
		for (int i = 0; i < Math.min(entries.size(), ACROSS * 8); i++) {
			Entry entry = entries.get(i);
			int ix = x + 12 + i % ACROSS * CELL, iy = y + 34 + i / ACROSS * CELL;
			boolean here = over(mouseX, mouseY, ix, iy, 18, 18);
			graphics.fill(ix, iy, ix + 18, iy + 18, entry.slot == picked ? 0xFFFFD35C : 0xFF000000 | SkillScreen.mix(Gear.rarity(entry.stack).color, 0x000000, 0.45F));
			graphics.fill(ix + 1, iy + 1, ix + 17, iy + 17, here ? 0xFF5A4A66 : 0xFF1C1424);
			graphics.item(entry.stack, ix + 1, iy + 1);
			if (Gear.isLocked(entry.stack)) {
				graphics.fill(ix + 1, iy + 13, ix + 5, iy + 17, 0xFFFFD35C);
			}
			if (entry.worn) {
				graphics.fill(ix + 13, iy + 13, ix + 17, iy + 17, 0xFF7BE07A);
			}
			if (here) {
				hovered = entry.stack;
			}
		}
		if (entries.isEmpty()) {
			graphics.text(font, evolving ? "Nothing here evolves" : "Nothing to work on yet", x + 12, y + 40, 0xFFC3B2D1, false);
		}

		Entry entry = chosen();
		int dx = details(), wide = x + WIDE - 10 - dx;
		if (entry == null) {
			graphics.text(font, evolving ? "Pick a weapon to evolve" : reforging ? "Pick something to reforge" : "Pick something to salvage", dx, y + 40, 0xFFC3B2D1, false);
		} else {
			graphics.text(font, fit(Gear.name(entry.stack).getString(), wide), dx, y + 34, 0xFF000000 | Gear.rarity(entry.stack).color, true);
			graphics.text(font, Gear.bottom(entry.stack).getString(), dx, y + 46, 0xFFC3B2D1, false);
			boolean aether = Reforge.usesAether(entry.stack);
			if (evolving) {
				evolution(graphics, entry, dx, y + 58, wide, mouseX, mouseY);
			} else if (reforging) {
				reforges(graphics, entry, dx, y + 60, wide, aether, mouseX, mouseY);
			} else {
				String gives = "+" + Reforge.salvage(entry.stack) + (aether ? " Aether" : " Essence");
				graphics.text(font, "You get", dx, y + 66, 0xFFC3B2D1, false);
				graphics.text(font, gives, dx + 44, y + 66, aether ? 0xFFB79CFF : 0xFF8CF0C8, true);
				if (entry.worn) {
					graphics.text(font, "You're wearing this", dx, y + 80, 0xFFFF8A8A, false);
				}
				boolean locked = Gear.isLocked(entry.stack), here = !locked && over(mouseX, mouseY, dx, y + 96, 110, 18);
				graphics.fill(dx, y + 96, dx + 110, y + 114, 0xFF120B19);
				graphics.fill(dx + 1, y + 97, dx + 109, y + 113, locked ? 0xFF3A3042 : here ? 0xFFD0603C : 0xFF8E3F2A);
				String does = locked ? "Locked" : "Break it down";
				graphics.text(font, does, dx + 55 - font.width(does) / 2, y + 101, 0xFFFFFFFF, true);
			}
		}
		if (!hovered.isEmpty()) {
			graphics.setComponentTooltipForNextFrame(font, getTooltipFromItem(minecraft, hovered), mouseX, mouseY);
		}
	}

	private static final int PATH_HIGH = 52;

	/** What's still to do, and the two ways it can go as cards. */
	private void evolution(GuiGraphicsExtractor graphics, Entry entry, int x, int y, int wide, int mouseX, int mouseY) {
		Evolution evolution = Evolution.of(entry.stack);
		Evolution.Path taken = Evolution.taken(entry.stack);
		boolean ready = evolution.isReady(entry.stack);
		if (taken == null) {
			int[] line = {y};
			Evolution.COUNTS.forEach((count, label) -> {
				if (evolution.needs().containsKey(count)) {
					int done = Evolution.done(entry.stack, count), need = evolution.need(count);
					Ui.tiny(graphics, font, label, x, line[0], 0.75F, 0xFFC3B2D1);
					graphics.fill(x + 66, line[0], x + wide - 48, line[0] + 6, 0xFF120B19);
					graphics.fill(x + 67, line[0] + 1, x + 67 + (wide - 116) * Math.min(done, need) / need, line[0] + 5, done >= need ? 0xFF7BE07A : 0xFFB06CFF);
					Ui.tiny(graphics, font, Ui.number(done) + "/" + Ui.number(need), x + wide - 45, line[0], 0.65F, 0xFFFFFFFF);
					line[0] += 9;
				}
			});
		}
		for (int i = 0; i < evolution.paths().size(); i++) {
			Evolution.Path path = evolution.paths().get(i);
			int top = pathTop(i), color = path == taken ? 0xFF7BE07A : ready ? 0xFFFFD35C : 0xFF4B3760;
			boolean here = ready && over(mouseX, mouseY, x, top, wide, PATH_HIGH - 3);
			graphics.fill(x, top, x + wide, top + PATH_HIGH - 3, color);
			graphics.fill(x + 1, top + 1, x + wide - 1, top + PATH_HIGH - 4, here ? 0xFF3A2C48 : 0xFF1C1424);
			Ui.circle(graphics, x + 5, top + 6, 26, path.icon(), 0xB06CFF, ready || path == taken, here);
			graphics.text(font, path.name(), x + 36, top + 5, 0xFFFFFFFF, true);
			int line = top + 16;
			for (String text : path.lines()) {
				for (String part : Ui.wrap(font, text, (int) ((wide - 42) / 0.72F))) {
					Ui.tiny(graphics, font, part, x + 36, line, 0.72F, text.startsWith("+") ? 0xFF8CD98A : 0xFFC3B2D1);
					line += 8;
				}
			}
			if (path == taken || ready) {
				Ui.small(graphics, font, path == taken ? "Chosen" : "Pick", x + 18, top + 36, 0.7F, color);
			}
		}
	}

	private int pathTop(int i) {
		return top() + 92 + i * PATH_HIGH;
	}

	private void reforges(GuiGraphicsExtractor graphics, Entry entry, int x, int y, int wide, boolean aether, int mouseX, int mouseY) {
		int cost = Reforge.cost(entry.stack), have = ClientState.get(aether ? Field.AETHER : Field.ESSENCE);
		graphics.text(font, "Costs " + cost + (aether ? " Aether" : " Essence"), x, y, have >= cost ? 0xFF8CF0C8 : 0xFFFF8A8A, false);
		Reforge now = Gear.reforge(entry.stack);
		List<Reforge> options = Reforge.optionsFor(entry.stack);
		for (int i = 0; i < options.size(); i++) {
			Reforge option = options.get(i);
			int line = y + 13 + i * LIST;
			boolean here = over(mouseX, mouseY, x, line, wide, LIST - 1), can = have >= cost && option != now;
			graphics.fill(x, line, x + wide, line + LIST - 1, option == now ? 0xFF3E5A3A : here && can ? 0xFF6A5478 : 0xFF1C1424);
			graphics.text(font, option.name(), x + 4, line + 3, can || option == now ? 0xFFFFFFFF : 0xFF8A7E94, false);
			String gives = String.join(" ", option.statsFor(Gear.rarity(entry.stack)).values().entrySet().stream().map(e -> e.getKey().showChange(e.getValue()) + " " + e.getKey().brief).toList());
			int nameWide = 58;
			graphics.text(font, fit(gives, wide - nameWide - 4), x + nameWide, line + 3, 0xFF8CD98A, false);
		}
	}

	private String fit(String text, int wide) {
		return font.width(text) <= wide ? text : font.plainSubstrByWidth(text, wide - 8) + "..";
	}

	private void tab(GuiGraphicsExtractor graphics, String label, int x, int y, boolean on, int mouseX, int mouseY) {
		graphics.fill(x, y, x + 60, y + 16, on ? 0xFFB8743C : over(mouseX, mouseY, x, y, 60, 16) ? 0xFF5A4A66 : 0xFF1C1424);
		graphics.text(font, label, x + 30 - font.width(label) / 2, y + 4, 0xFFFFFFFF, true);
	}

	/** Returns where it starts, so the next one can go left of it. */
	static int money(GuiGraphicsExtractor graphics, String icon, int amount, int color, int right, int y) {
		var font = net.minecraft.client.Minecraft.getInstance().font;
		String text = String.format(java.util.Locale.ROOT, "%,d", amount);
		int x = right - font.width(text);
		graphics.text(font, text, x, y + 4, color, true);
		Identifier picture = DungeonMod.id("textures/item/" + icon + ".png");
		graphics.blit(RenderPipelines.GUI_TEXTURED, picture, x - 18, y, 0, 0, 16, 16, 16, 16);
		return x - 18;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		int x = left(), y = top();
		double mx = event.x(), my = event.y();
		if (over(mx, my, x + 8, y + 5, 188, 16)) {
			evolving = mx >= x + 134;
			reforging = !evolving && mx >= x + 70;
			picked = -1;
			StatsPanel.tap(minecraft);
			return true;
		}
		List<Entry> entries = entries();
		for (int i = 0; i < Math.min(entries.size(), ACROSS * 8); i++) {
			if (over(mx, my, x + 12 + i % ACROSS * CELL, y + 34 + i / ACROSS * CELL, 18, 18)) {
				picked = entries.get(i).slot;
				StatsPanel.tap(minecraft);
				return true;
			}
		}
		Entry entry = chosen();
		if (entry == null) {
			return super.mouseClicked(event, twice);
		}
		int dx = details(), wide = x + WIDE - 10 - dx;
		if (evolving) {
			Evolution evolution = Evolution.of(entry.stack);
			for (int i = 0; evolution != null && evolution.isReady(entry.stack) && i < evolution.paths().size(); i++) {
				if (over(mx, my, dx, pathTop(i), wide, PATH_HIGH - 3)) {
					ClientPlayNetworking.send(new Net.Act("evolve", entry.slot + ":" + evolution.paths().get(i).id()));
				}
			}
			return true;
		}
		if (!reforging) {
			if (over(mx, my, dx, y + 96, 110, 18)) {
				ClientPlayNetworking.send(new Net.Act("salvage", Integer.toString(entry.slot)));
				picked = -1;
			}
			return true;
		}
		List<Reforge> options = Reforge.optionsFor(entry.stack);
		for (int i = 0; i < options.size(); i++) {
			if (over(mx, my, dx, y + 73 + i * LIST, wide, LIST - 1)) {
				ClientPlayNetworking.send(new Net.Act("reforge", entry.slot + ":" + options.get(i).id()));
				return true;
			}
		}
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
