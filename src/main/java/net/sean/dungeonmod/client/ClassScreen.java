package net.sean.dungeonmod.client;

import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.sean.dungeonmod.Formulas;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Stat;

/** Pick a class. Each one keeps its own level and skills. */
public class ClassScreen extends Screen {
	private static final int WIDE = 118, HIGH = 150, GAP = 8;
	private final Screen before;

	public ClassScreen(Screen before) {
		super(Component.literal("Choose your class"));
		this.before = before;
	}

	private int left(int i) {
		int all = HeroClass.values().length;
		return width / 2 - (all * WIDE + (all - 1) * GAP) / 2 + i * (WIDE + GAP);
	}

	private int top() {
		return height / 2 - HIGH / 2 + 8;
	}

	private int at(double mouseX, double mouseY) {
		for (int i = 0; i < HeroClass.values().length; i++) {
			if (mouseX >= left(i) && mouseX < left(i) + WIDE && mouseY >= top() && mouseY < top() + HIGH) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		Popups.big(graphics, font, title.getString(), width / 2F, top() - 18, 1.5F, 0xFFFFFF, 1);
		int over = at(mouseX, mouseY);
		for (int i = 0; i < HeroClass.values().length; i++) {
			HeroClass hero = HeroClass.values()[i];
			boolean mine = ClientState.progress.heroClass() == hero;
			int x = left(i), y = top() - (over == i ? 3 : 0);
			graphics.fill(x, y, x + WIDE, y + HIGH, mine ? 0xFFFFD35C : over == i ? 0xFFFFFFFF : 0xFF4B3760);
			graphics.fill(x + 2, y + 2, x + WIDE - 2, y + HIGH - 2, 0xFF1D1426);
			graphics.fill(x + 2, y + 2, x + WIDE - 2, y + 30, 0xFF000000 | SkillScreen.mix(0x1D1426, hero.color, 0.55F));
			graphics.text(font, hero.label, x + 8, y + 7, 0xFFFFFFFF, true);
			graphics.text(font, "Level " + Formulas.level(ClientState.progress.track(hero).xp), x + 8, y + 18, 0xFFE0D6EA, true);
			int line = y + 36;
			for (var words : font.split(Component.literal(hero.description), WIDE - 16)) {
				graphics.text(font, words, x + 8, line, 0xFFC3B2D1, false);
				line += 10;
			}
			line += 4;
			for (Map.Entry<Stat, Float> stat : hero.base.values().entrySet()) {
				graphics.text(font, stat.getKey().showChange(stat.getValue()) + " " + stat.getKey().brief, x + 8, line, stat.getValue() >= 0 ? 0xFF7BE07A : 0xFFF08070, false);
				line += 10;
			}
			String state = mine ? "Playing now" : "Click to play";
			graphics.text(font, state, x + (WIDE - font.width(state)) / 2, y + HIGH - 14, mine ? 0xFFFFD35C : 0xFFFFFFFF, true);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		int picked = at(event.x(), event.y());
		if (picked < 0) {
			return super.mouseClicked(event, twice);
		}
		ClientPlayNetworking.send(new Net.Act("class", HeroClass.values()[picked].id()));
		StatsPanel.tap(minecraft);
		onClose();
		return true;
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(before);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
