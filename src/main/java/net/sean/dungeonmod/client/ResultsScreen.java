package net.sean.dungeonmod.client;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Run;
import net.sean.dungeonmod.Score;
import net.sean.dungeonmod.Tally;

/** How the run went: the rank, what it was made of, what it paid, and what everyone did. */
public class ResultsScreen extends Screen {
	private static final int WIDE = 396, HIGH = 224;
	private static final String[] COLUMNS = {"Kills", "Elites", "Damage", "Healed", "Self", "Downs", "Deaths", "Revives"};
	private final Run.Results results;
	private final long opened = Util.getMillis();
	private boolean stamped;

	public ResultsScreen(Run.Results results) {
		super(Component.literal("Results"));
		this.results = results;
	}

	private int left() {
		return (width - WIDE) / 2;
	}

	private int top() {
		return Math.max(2, (height - HIGH) / 2);
	}

	/** 0 to 1, starting this many milliseconds in. */
	private float since(int start, int time) {
		return Math.max(0, Math.min(1, (Util.getMillis() - opened - start) / (float) time));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = left(), y = top();
		Score.Rank rank = Score.Rank.valueOf(results.rank);
		Ui.panel(graphics, x, y, WIDE, HIGH, rank.color);
		graphics.text(font, results.won ? "Dungeon cleared" : "Dungeon failed", x + 10, y + 9, results.won ? Ui.INK : Ui.RED, true);
		String where = "Floor " + results.floor + "   " + Ui.clock(results.seconds);
		graphics.text(font, where, x + WIDE - 10 - font.width(where), y + 9, Ui.DIM, true);

		// The rank comes down like a stamp.
		float land = since(900, 220);
		graphics.fill(x + 8, y + 24, x + 92, y + 118, Ui.ROW);
		if (land > 0) {
			if (!stamped && land >= 1) {
				stamped = true;
				minecraft.player.playSound(SoundEvents.ANVIL_LAND, 0.35F, 1.4F);
				if (rank.ordinal() <= 1) {
					minecraft.player.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.6F, 1.2F);
				}
			}
			Popups.big(graphics, font, results.rank, x + 50, y + 62, 6 + (1 - land) * 7, rank.color, land);
		}
		Ui.small(graphics, font, "Score " + Math.round(results.score * since(300, 700)), x + 50, y + 102, 1, Ui.INK);

		// Each part of it.
		for (int i = 0; i < results.parts.size(); i++) {
			Score.Part part = results.parts.get(i);
			int row = y + 25 + i * 16;
			float grown = since(200 + i * 90, 450) * part.points() / Math.max(0.01F, part.most());
			graphics.text(font, part.name(), x + 100, row + 2, Ui.DIM, false);
			graphics.fill(x + 164, row + 2, x + 252, row + 10, Ui.EDGE);
			graphics.fill(x + 165, row + 3, x + 165 + Math.round(86 * grown), row + 9, part.points() >= part.most() * 0.85F ? 0xFF7BE07A : part.points() >= part.most() * 0.5F ? 0xFFFFD35C : 0xFFE8804C);
		}
		// What it paid.
		int side = x + 262;
		graphics.fill(side, y + 24, x + WIDE - 8, y + 118, Ui.ROW);
		float paid = since(1200, 600);
		line(graphics, side, y + 29, "Dungeon XP", "+" + Math.round(results.xp * paid), 0xFFB8E08A);
		line(graphics, side, y + 40, "Essence", "+" + Math.round(results.essence * paid), 0xFF8CF0C8);
		line(graphics, side, y + 51, "Aether", "+" + Math.round(results.aether * paid), 0xFFB79CFF);
		line(graphics, side, y + 64, "Secrets", results.facts.secrets + " of " + results.facts.secretsMost, Ui.INK);
		line(graphics, side, y + 75, "Events", results.facts.events + " of " + results.facts.eventsMost, Ui.INK);
		line(graphics, side, y + 86, "Rooms", results.facts.rooms + " of " + results.facts.roomsMost, Ui.INK);
		line(graphics, side, y + 97, "Minibosses", results.party.minis + "", Ui.INK);
		line(graphics, side, y + 108, "Bosses", results.won ? "1" : "0", Ui.INK);

		// Everyone's own numbers, and the party's.
		int table = y + 124;
		graphics.fill(x + 8, table, x + WIDE - 8, y + HIGH - 26, Ui.ROW);
		for (int c = 0; c < COLUMNS.length; c++) {
			Ui.small(graphics, font, COLUMNS[c], column(c), table + 3, 0.75F, Ui.DIM);
		}
		List<Tally> players = results.players;
		int rows = Math.min(4, players.size());
		for (int i = 0; i < rows; i++) {
			row(graphics, players.get(i), table + 14 + i * 12, HeroClass.byId(players.get(i).hero).color, players.get(i).name);
		}
		if (players.size() > 1) {
			graphics.fill(x + 12, table + 13 + rows * 12, x + WIDE - 12, table + 14 + rows * 12, 0xFF4B3760);
			row(graphics, results.party, table + 16 + rows * 12, 0xFFD35C, "Party");
		}
		if (!results.sacrifices.isEmpty()) {
			Ui.tiny(graphics, font, "Sacrificed: " + String.join(", ", results.sacrifices), x + 10, y + HIGH - 14, 0.75F, 0xFFE8C87A);
		}
		Ui.button(graphics, font, "Close", x + WIDE - 78, y + HIGH - 21, 70, 15, false, true, mouseX, mouseY);
	}

	private void line(GuiGraphicsExtractor graphics, int x, int y, String label, String value, int color) {
		Ui.tiny(graphics, font, label, x + 5, y, 0.9F, Ui.DIM);
		graphics.text(font, value, x + 121 - font.width(value), y, color, false);
	}

	private int column(int c) {
		return left() + 118 + c * 36;
	}

	private void row(GuiGraphicsExtractor graphics, Tally tally, int y, int color, String name) {
		graphics.fill(left() + 12, y + 1, left() + 14, y + 8, 0xFF000000 | color);
		graphics.text(font, font.plainSubstrByWidth(name, 78), left() + 18, y, Ui.INK, false);
		Object[] values = {tally.kills, tally.elites, Ui.number(tally.damage), Ui.number(tally.healed), Ui.number(tally.healedSelf), tally.downs, tally.deaths, tally.revives};
		for (int c = 0; c < values.length; c++) {
			Ui.small(graphics, font, String.valueOf(values[c]), column(c), y, 0.9F, Ui.INK);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		if (Ui.over(event.x(), event.y(), left() + WIDE - 78, top() + HIGH - 21, 70, 15)) {
			onClose();
			return true;
		}
		return super.mouseClicked(event, twice);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
