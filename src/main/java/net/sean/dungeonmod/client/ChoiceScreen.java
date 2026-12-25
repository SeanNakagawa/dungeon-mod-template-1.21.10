package net.sean.dungeonmod.client;

import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Boon;
import net.sean.dungeonmod.Net;

/** Pick one of three upgrades for the rest of this dungeon. Click one, or press 1, 2 or 3. */
public class ChoiceScreen extends Screen {
	private static final int WIDE = 128, HIGH = 132, GAP = 12;
	private final List<Boon> choices = ClientState.offer;
	private final long opened = Util.getMillis();

	public ChoiceScreen() {
		super(Component.literal("Choose an upgrade"));
	}

	private int left(int i) {
		return width / 2 - (choices.size() * WIDE + (choices.size() - 1) * GAP) / 2 + i * (WIDE + GAP);
	}

	private int top() {
		return height / 2 - HIGH / 2 + 6;
	}

	private int at(double mouseX, double mouseY) {
		for (int i = 0; i < choices.size(); i++) {
			if (mouseX >= left(i) && mouseX < left(i) + WIDE && mouseY >= top() && mouseY < top() + HIGH) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public void tick() {
		if (!ClientState.offer.equals(choices)) {
			onClose();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		Popups.big(graphics, font, title.getString(), width / 2F, top() - 28, 1.7F, 0xFFFFFF, 1);
		Popups.big(graphics, font, "Lasts until you leave this dungeon", width / 2F, top() - 13, 1, 0xC3B2D1, 1);
		int over = at(mouseX, mouseY);
		for (int i = 0; i < choices.size(); i++) {
			Boon boon = choices.get(i);
			// They slide up one after another.
			float t = Math.max(0, Math.min(1, (Util.getMillis() - opened - i * 70) / 220F));
			int x = left(i), y = top() + (int) (40 * (1 - t) * (1 - t)) - (over == i ? 5 : 0), color = 0xFF000000 | boon.rarity().color;
			graphics.fill(x, y, x + WIDE, y + HIGH, color);
			graphics.fill(x + 2, y + 2, x + WIDE - 2, y + HIGH - 2, over == i ? 0xFF2F2140 : 0xFF1D1426);
			graphics.fill(x + WIDE / 2 - 18, y + 10, x + WIDE / 2 + 18, y + 46, 0xFF120B19);
			graphics.outline(x + WIDE / 2 - 18, y + 10, 36, 36, color);
			graphics.pose().pushMatrix();
			graphics.pose().translate(x + WIDE / 2F - 16, y + 12);
			graphics.pose().scale(2, 2);
			Hud.icon(graphics, boon.icon(), 0, 0, 0xFFFFFFFF);
			graphics.pose().popMatrix();
			middle(graphics, boon.name(), x, y + 53, 0xFFFFFFFF);
			middle(graphics, boon.hero() == null ? boon.rarity().label : boon.rarity().label + ", " + boon.hero().label, x, y + 64, color);
			int line = y + 80;
			for (var stat : boon.stats().values().entrySet()) {
				middle(graphics, fit(stat.getKey(), stat.getValue()), x, line, stat.getValue() >= 0 ? 0xFF7BE07A : 0xFFF08070);
				line += 11;
			}
			net.sean.dungeonmod.Perk perk = net.sean.dungeonmod.Perks.get(boon.perk());
			if (perk != null) {
				for (String part : Ui.wrap(font, perk.description, (int) ((WIDE - 12) / 0.75F))) {
					Ui.small(graphics, font, part, x + WIDE / 2F, line - 2, 0.75F, 0xFFD8CCE4);
					line += 8;
				}
			}
			// Which of the ones you already have this builds on.
			java.util.List<String> have = ClientState.boons.stream().map(Boon::name).filter(boon.partners()::contains).distinct().toList();
			if (!have.isEmpty()) {
				for (String part : Ui.wrap(font, "Works with your " + String.join(" and ", have), (int) ((WIDE - 12) / 0.75F))) {
					Ui.small(graphics, font, part, x + WIDE / 2F, line, 0.75F, Ui.GOLD);
					line += 8;
				}
			}
			middle(graphics, Integer.toString(i + 1), x, y + HIGH - 13, 0xFF8A7D99);
		}
	}

	private String fit(net.sean.dungeonmod.Stat stat, float amount) {
		String full = stat.showChange(amount) + " " + stat.label;
		return font.width(full) <= WIDE - 10 ? full : stat.showChange(amount) + " " + stat.brief;
	}

	private void middle(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
		graphics.text(font, text, x + (WIDE - font.width(text)) / 2, y, color, false);
	}

	private void pick(int i) {
		if (i >= 0 && i < choices.size() && Util.getMillis() - opened > 250) { // so a click from fighting doesn't pick one
			ClientPlayNetworking.send(new Net.Act("boon", choices.get(i).id()));
			StatsPanel.tap(minecraft);
			onClose();
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		pick(at(event.x(), event.y()));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		for (int i = 0; i < choices.size(); i++) {
			if (minecraft.options.keyHotbarSlots[i].matches(event)) {
				pick(i);
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
