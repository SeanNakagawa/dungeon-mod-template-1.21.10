package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Progress;
import net.sean.dungeonmod.School;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;
import net.sean.dungeonmod.Stat;

/**
 * Everything your class can cast, and what each button does right now. Pick a button on the left or a tab on top, then click a card
 * to put it there. Cards you haven't learned yet say how to.
 */
public class AbilityScreen extends Screen {
	private static final List<Slot> TABS = List.of(Slot.SECONDARY, Slot.ABILITY_1, Slot.ABILITY_2, Slot.ULTIMATE);
	private static final int LEFT = 118, TOP = 46, GAP = 5, FILTER = 15;
	private static final float SMALL = 0.75F;
	private static Slot tab = Slot.ABILITY_1; // stays where you left it
	private static School school;

	private record Card(Ability ability, SkillTree.Node node, boolean known) {
	}

	private double scroll;
	private String flashed = "";
	private long flashedAt;

	public AbilityScreen() {
		super(Component.literal("Abilities"));
	}

	public AbilityScreen(Slot slot) {
		this();
		tab = slot;
	}

	private static HeroClass hero() {
		return ClientState.progress.heroClass();
	}

	private static Progress.Track track() {
		return ClientState.progress.track();
	}

	/** Learned ones first, then by the level they need. */
	private List<Card> cards() {
		if (tab == Slot.SECONDARY) {
			Ability own = minecraft.player == null || !Gear.isFighting(minecraft.player) ? null : Abilities.secondary(Gear.held(minecraft.player));
			return own == null ? List.of() : List.of(new Card(own, null, true));
		}
		List<Card> all = new ArrayList<>();
		for (String id : SkillTree.options(hero(), track(), tab)) {
			all.add(new Card(Abilities.get(id), null, true));
		}
		SkillTree.of(hero()).stream().filter(node -> node.isAbility() && track().rank(node) == 0 && Abilities.get(node.ability()).ultimate() == (tab == Slot.ULTIMATE))
				.sorted(java.util.Comparator.comparingInt(SkillTree.Node::level)).forEach(node -> all.add(new Card(Abilities.get(node.ability()), node, false)));
		if (school != null) {
			all.removeIf(card -> Abilities.school(card.ability.id()) != school);
		}
		return all;
	}

	/** The schools there's anything to show for, and none for a class without magic. */
	private List<School> schools() {
		List<School> here = new ArrayList<>();
		if (tab == Slot.SECONDARY) {
			return here;
		}
		for (School one : School.values()) {
			if (SkillTree.of(hero()).stream().anyMatch(node -> node.isAbility() && Abilities.school(node.ability()) == one && Abilities.get(node.ability()).ultimate() == (tab == Slot.ULTIMATE))) {
				here.add(one);
			}
		}
		return here;
	}

	private int columns() {
		return Math.max(1, Math.min(4, (width - LEFT - 14) / 118));
	}

	private int cardWide() {
		return (width - LEFT - 12 - GAP * (columns() - 1)) / columns();
	}

	private int gridTop() {
		return TOP + (schools().isEmpty() ? 0 : FILTER + 4);
	}

	private List<String> words(Ability ability) {
		return Ui.wrap(font, ability.description(), (int) ((cardWide() - 12) / SMALL));
	}

	/** Every card in a tab is as tall as the one with the most to say, so nothing gets cut off. */
	private int cardHigh(List<Card> cards) {
		int most = cards.stream().mapToInt(card -> words(card.ability).size()).max().orElse(3);
		return 26 + Math.max(3, most) * 7 + 12;
	}

	private int most(List<Card> cards) {
		int rows = (cards.size() + columns() - 1) / columns();
		return Math.max(0, rows * (cardHigh(cards) + GAP) - (height - gridTop() - 8));
	}

	private int[] spot(List<Card> cards, int i) {
		return new int[] {LEFT + i % columns() * (cardWide() + GAP), gridTop() + i / columns() * (cardHigh(cards) + GAP) - (int) scroll};
	}

	/** Where a card is on the open screen, for tests. */
	public static int[] whereIs(String id) {
		AbilityScreen screen = (AbilityScreen) net.minecraft.client.Minecraft.getInstance().gui.screen();
		List<Card> cards = screen.cards();
		for (int i = 0; i < cards.size(); i++) {
			if (cards.get(i).ability.id().equals(id)) {
				int[] at = screen.spot(cards, i);
				return new int[] {at[0] + 20, at[1] + 12};
			}
		}
		return null;
	}

	private Card at(List<Card> cards, double mouseX, double mouseY) {
		if (mouseY < gridTop() || mouseY > height - 6) {
			return null;
		}
		for (int i = 0; i < cards.size(); i++) {
			int[] at = spot(cards, i);
			if (Ui.over(mouseX, mouseY, at[0], at[1], cardWide(), cardHigh(cards))) {
				return cards.get(i);
			}
		}
		return null;
	}

	private static Ability in(Slot slot) {
		var player = net.minecraft.client.Minecraft.getInstance().player;
		return slot == Slot.SECONDARY ? player == null || !Gear.isFighting(player) ? null : Abilities.secondary(Gear.held(player)) : Abilities.get(track().picked(hero(), slot));
	}

	private static String label(Slot slot) {
		return switch (slot) {
			case SECONDARY -> "Weapon";
			case ABILITY_1 -> "Ability 1";
			case ABILITY_2 -> "Ability 2";
			default -> "Ultimate";
		};
	}

	// ---- Drawing ----

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		// Drawn in extractRenderState.
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int tint = hero().color;
		graphics.fillGradient(0, 0, width, height, 0xFF140D1C, 0xFF000000 | SkillScreen.mix(0x140D1C, tint, 0.2F));
		List<Card> cards = cards();
		scroll = Math.max(0, Math.min(most(cards), scroll));
		graphics.enableScissor(LEFT - 2, gridTop() - 1, width, height - 6);
		Card over = at(cards, mouseX, mouseY);
		int high = cardHigh(cards);
		for (int i = 0; i < cards.size(); i++) {
			int[] at = spot(cards, i);
			if (at[1] + high > gridTop() && at[1] < height) {
				card(graphics, cards.get(i), at[0], at[1], cardWide(), high, cards.get(i) == over);
			}
		}
		graphics.disableScissor();
		if (cards.isEmpty()) {
			Ui.small(graphics, font, tab == Slot.SECONDARY ? "Hold a weapon with a right click to see it here" : "Nothing here", LEFT + (width - LEFT) / 2F, gridTop() + 30, 1, Ui.DIM);
		}
		int most = most(cards);
		if (most > 0) {
			int track = height - gridTop() - 8, bar = Math.max(16, track * track / (track + most)), at = gridTop() + (int) ((track - bar) * scroll / most);
			graphics.fill(width - 5, gridTop(), width - 3, gridTop() + track, 0x40FFFFFF);
			graphics.fill(width - 5, at, width - 3, at + bar, 0xFFC3B2D1);
		}
		header(graphics, mouseX, mouseY, tint);
		side(graphics, mouseX, mouseY, tint);
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		if (over != null) {
			graphics.setComponentTooltipForNextFrame(font, tip(over), mouseX, mouseY);
		}
	}

	private void header(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int tint) {
		graphics.fill(0, 0, width, 22, 0xE0120B19);
		graphics.fill(0, 22, width, 23, 0xFF000000 | tint);
		Popups.big(graphics, font, "Abilities", 12 + font.width("Abilities") * 0.7F, 9, 1.4F, SkillScreen.mix(tint, 0xFFFFFF, 0.4F), 1);
		for (int i = 0; i < TABS.size(); i++) {
			Slot slot = TABS.get(i);
			Ui.button(graphics, font, label(slot), LEFT + i * 62, 27, 60, 15, tab == slot, true, mouseX, mouseY);
		}
		Ui.button(graphics, font, "Skill tree", width - 72, 4, 64, 15, false, true, mouseX, mouseY);
		List<School> schools = schools();
		for (int i = 0; i <= schools.size() && !schools.isEmpty(); i++) {
			int x = LEFT + i * 18;
			School one = i == 0 ? null : schools.get(i - 1);
			boolean here = Ui.over(mouseX, mouseY, x, TOP, 16, FILTER);
			graphics.fill(x, TOP, x + 16, TOP + FILTER, school == one ? 0xFF000000 | (one == null ? 0xFFFFFF : one.color) : here ? 0xFF8F7AB0 : 0xFF3A2C48);
			graphics.fill(x + 1, TOP + 1, x + 15, TOP + FILTER - 1, 0xFF1A1120);
			if (one == null) {
				Ui.small(graphics, font, "All", x + 8, TOP + 4, SMALL, Ui.INK);
			} else {
				graphics.pose().pushMatrix();
				graphics.pose().translate(x + 2, TOP + 1.5F);
				graphics.pose().scale(SMALL, SMALL);
				Hud.icon(graphics, one.icon, 0, 0, 0xFF000000 | SkillScreen.mix(one.color, 0xFFFFFF, 0.25F));
				graphics.pose().popMatrix();
			}
			if (here) {
				graphics.setTooltipForNextFrame(font, Component.literal(one == null ? "Everything" : one.label), mouseX, mouseY);
			}
		}
	}

	/** What each button does now, and the numbers that matter for it. */
	private void side(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int tint) {
		int x = 8, y = 28;
		graphics.fill(x, y, LEFT - 8, height - 6, 0xB0120B19);
		graphics.fill(x, y, LEFT - 8, y + 1, 0xFF4B3760);
		Ui.small(graphics, font, "Your buttons", x + 51, y + 6, 1, Ui.DIM);
		for (int i = 0; i < TABS.size(); i++) {
			Slot slot = TABS.get(i);
			Ability ability = in(slot);
			int at = y + 18 + i * 25;
			boolean here = Ui.over(mouseX, mouseY, x + 3, at, 96, 23), on = tab == slot;
			graphics.fill(x + 3, at, x + 99, at + 23, on ? Ui.GOLD : here ? 0xFF8F7AB0 : 0xFF3A2C48);
			graphics.fill(x + 4, at + 1, x + 98, at + 22, on ? 0xFF33264A : 0xFF1D1426);
			if (ability != null) {
				icon(graphics, ability, x + 6, at + 3.5F, true);
			}
			String name = ability == null ? "None" : ability.name();
			float scale = Math.min(SMALL, 72F / Math.max(1, font.width(name)));
			Ui.tiny(graphics, font, name, x + 25, at + 5, scale, ability == null ? Ui.FAINT : Ui.INK);
			Ui.tiny(graphics, font, Hud.key(slot), x + 25, at + 14, SMALL, Ui.DIM);
		}
		Stat[] shown = hero() == HeroClass.MAGE ? new Stat[] {Stat.MAX_HEALTH, Stat.MANA, Stat.ARCANA, Stat.COOLDOWN, Stat.DEFENSE} : new Stat[] {Stat.MAX_HEALTH, Stat.DEFENSE, Stat.CRIT_CHANCE, Stat.CRIT_DAMAGE, Stat.COOLDOWN};
		float[] full = hero() == HeroClass.MAGE ? new float[] {400, 400, 200, 50, 150} : new float[] {400, 150, 100, 200, 50};
		int from = y + 18 + TABS.size() * 25 + 6;
		for (int i = 0; i < shown.length && from + i * 15 + 13 < height - 8; i++) {
			float amount = ClientState.stat(shown[i]);
			int at = from + i * 15;
			Ui.tiny(graphics, font, shown[i].label, x + 5, at, SMALL, Ui.DIM);
			String number = shown[i].show(amount);
			Ui.tiny(graphics, font, number, x + 97 - font.width(number) * SMALL, at, SMALL, Ui.INK);
			graphics.fill(x + 5, at + 8, x + 97, at + 11, 0xFF0B0710);
			graphics.fill(x + 5, at + 8, x + 5 + Math.round(92 * Math.max(0, Math.min(1, amount / full[i]))), at + 11, 0xFF000000 | SkillScreen.mix(tint, 0xFFFFFF, 0.45F));
		}
	}

	private static void icon(GuiGraphicsExtractor graphics, Ability ability, float x, float y, boolean strong) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.fill(-1, -1, 17, 17, strong ? 0xFF000000 | SkillScreen.mix(ability.color(), 0x000000, 0.25F) : 0xFF3A3344);
		graphics.fill(0, 0, 16, 16, 0xFF140D1C);
		Hud.icon(graphics, ability.icon(), 0, 0, strong ? 0xFF000000 | ability.color() : 0xFF5E5668);
		graphics.pose().popMatrix();
	}

	private void card(GuiGraphicsExtractor graphics, Card card, int x, int y, int wide, int high, boolean over) {
		Ability ability = card.ability;
		boolean on = ability == in(tab), other = !on && tab != Slot.SECONDARY && (ability == in(Slot.ABILITY_1) || ability == in(Slot.ABILITY_2));
		float flash = flashed.equals(ability.id()) ? Math.max(0, 1 - (Util.getMillis() - flashedAt) / 400F) : 0;
		int edge = on ? 0xFF7BE07A : over && card.known ? 0xFFFFFFFF : 0xFF4B3760;
		graphics.fill(x, y, x + wide, y + high, edge);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + high - 1, card.known ? 0xFF221829 : 0xFF17101D);
		graphics.fill(x + 1, y + 1, x + wide - 1, y + 22, card.known ? 0xFF000000 | SkillScreen.mix(0x33264A, ability.color(), over ? 0.3F : 0.16F) : 0xFF1F1727);
		if (flash > 0) {
			graphics.fill(x + 1, y + 1, x + wide - 1, y + high - 1, (int) (150 * flash) << 24 | 0xFFFFFF);
		}
		icon(graphics, ability, x + 4, y + 3.5F, card.known);
		float scale = Math.min(1, (wide - 42F) / Math.max(1, font.width(ability.name())));
		Ui.tiny(graphics, font, ability.name(), x + 25, y + 5 + 4 * (1 - scale), scale, card.known ? Ui.INK : 0xFF9A8FA6);
		School school = Abilities.school(ability.id());
		if (school != null) {
			Ui.tiny(graphics, font, school.label, x + 25, y + 14, 0.6F, 0xFF000000 | SkillScreen.mix(school.color, 0xFFFFFF, 0.35F));
		}
		if (on) { // a check, like the picture of every other game's
			graphics.fill(x + wide - 15, y + 6, x + wide - 4, y + 17, 0xFF1F7A2E);
			for (int i = 0; i < 6; i++) {
				int cx = x + wide - 13 + i, cy = i < 2 ? y + 11 + i : y + 14 - i;
				graphics.fill(cx, cy, cx + 2, cy + 2, 0xFFFFFFFF);
			}
		} else if (!card.known) {
			Hud.icon(graphics, "lock", x + wide - 18, y + 3, 0xFF7D6F8A);
		}
		List<String> words = words(ability);
		for (int i = 0; i < words.size(); i++) {
			Ui.tiny(graphics, font, words.get(i), x + 6, y + 26 + i * 7, SMALL, card.known ? 0xFFE3DAEC : 0xFF8A7F96);
		}
		Ui.tiny(graphics, font, cost(ability), x + 6, y + high - 9, SMALL, card.known ? 0xFF8FC4FF : 0xFF5E7086);
		String state = !card.known ? "Level " + card.node.level() : on ? "" : other ? "On " + Hud.key(ability == in(Slot.ABILITY_1) ? Slot.ABILITY_1 : Slot.ABILITY_2) + "" : "";
		Ui.tiny(graphics, font, state, x + wide - 5 - font.width(state) * SMALL, y + high - 9, SMALL, card.known ? Ui.GOLD : 0xFFB08A8A);
	}

	static String cost(Ability ability) {
		if (ability.ultimate()) {
			return "Charges as you fight";
		}
		if (ability.id().equals(net.sean.dungeonmod.Assassin.FLASHSTEP)) {
			return "4 charges, 3s each";
		}
		String wait = ability.cooldown() == 0 ? "No cooldown" : (ability.cooldown() % 20 == 0 ? Integer.toString(ability.cooldown() / 20) : String.format(java.util.Locale.ROOT, "%.1f", ability.cooldown() / 20F)) + "s cooldown";
		return net.sean.dungeonmod.Config.get().abilitiesCostMana && ability.mana() > 0 ? ability.mana() + " mana, " + wait : wait;
	}

	private List<Component> tip(Card card) {
		List<Component> lines = new ArrayList<>();
		lines.add(Component.literal(card.ability.name()).withStyle(style -> style.withColor(card.ability.color())));
		for (String detail : Abilities.details(card.ability.id())) {
			List<String> parts = Ui.wrap(font, detail, 210);
			for (int i = 0; i < parts.size(); i++) {
				lines.add(Component.literal((i == 0 ? "- " : "  ") + parts.get(i)).withStyle(net.minecraft.ChatFormatting.GRAY));
			}
		}
		lines.add(Component.literal(cost(card.ability)).withStyle(net.minecraft.ChatFormatting.BLUE));
		String what;
		if (!card.known) {
			String problem = SkillTree.problem(hero(), track(), card.node);
			what = problem == null ? "Click to learn it, 1 point" : problem + ". It's in the skill tree";
		} else {
			what = tab == Slot.SECONDARY ? "This one comes with your weapon" : card.ability == in(tab) ? "On " + Hud.key(tab) + " now" : "Click to put it on " + Hud.key(tab);
		}
		lines.add(Component.literal(what).withStyle(net.minecraft.ChatFormatting.AQUA));
		return lines;
	}

	// ---- Clicks ----

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		if (super.mouseClicked(event, twice)) {
			return true;
		}
		double x = event.x(), y = event.y();
		if (Ui.over(x, y, width - 72, 4, 64, 15)) {
			StatsPanel.tap(minecraft);
			minecraft.gui.setScreen(new SkillScreen());
			return true;
		}
		for (int i = 0; i < TABS.size(); i++) {
			if (Ui.over(x, y, LEFT + i * 62, 27, 60, 15) || Ui.over(x, y, 11, 46 + i * 25, 96, 23)) {
				tab = TABS.get(i);
				if (school != null && !schools().contains(school)) {
					school = null;
				}
				scroll = 0;
				StatsPanel.tap(minecraft);
				return true;
			}
		}
		List<School> schools = schools();
		for (int i = 0; i <= schools.size() && !schools.isEmpty(); i++) {
			if (Ui.over(x, y, LEFT + i * 18, TOP, 16, FILTER)) {
				school = i == 0 ? null : schools.get(i - 1);
				scroll = 0;
				StatsPanel.tap(minecraft);
				return true;
			}
		}
		Card card = at(cards(), x, y);
		if (card == null || tab == Slot.SECONDARY) {
			return true;
		}
		if (card.known) {
			if (card.ability != in(tab)) {
				ClientPlayNetworking.send(new Net.Act("equip", tab.name() + ":" + card.ability.id()));
				flash(card.ability);
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ARMOR_EQUIP_GOLD, 1.3F));
			}
		} else if (SkillTree.problem(hero(), track(), card.node) == null) {
			ClientPlayNetworking.send(new Net.Act("learn", card.node.id()));
			flash(card.ability);
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.2F));
		} else {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.DISPENSER_FAIL, 1.2F));
		}
		return true;
	}

	private void flash(Ability ability) {
		flashed = ability.id();
		flashedAt = Util.getMillis();
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
		scroll = Math.max(0, Math.min(most(cards()), scroll - amount * 24));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (DungeonModClient.ABILITIES.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
