package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Abilities;
import net.sean.dungeonmod.Ability;
import net.sean.dungeonmod.HeroClass;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Progress;
import net.sean.dungeonmod.SkillTree;
import net.sean.dungeonmod.Slot;

/** The skill tree. Drag to move around, scroll to zoom, click to learn, and click a learned ability to put it in its slot. */
public class SkillScreen extends Screen {
	private static final int ACROSS = 52, DOWN = 42, NODE = 13;
	private static double panX, panY, zoom = 1; // stays where you left it
	private static HeroClass fitted;

	private final Map<String, Long> learned = new HashMap<>(); // for the burst when you buy one
	private double pressX, pressY;
	private boolean dragged;
	private Button reset, abilities;

	public SkillScreen() {
		super(Component.literal("Skill tree"));
	}

	/** Zooms so the whole tree is in view. */
	private void fit() {
		List<SkillTree.Node> nodes = SkillTree.of(hero());
		int left = nodes.stream().mapToInt(SkillTree.Node::x).min().orElse(0), right = nodes.stream().mapToInt(SkillTree.Node::x).max().orElse(0);
		int top = nodes.stream().mapToInt(SkillTree.Node::y).min().orElse(0), bottom = nodes.stream().mapToInt(SkillTree.Node::y).max().orElse(0);
		double wide = (right - left) * ACROSS + NODE * 4, high = (bottom - top) * DOWN + NODE * 4;
		zoom = Math.max(0.3, Math.min(1.3, Math.min((width - 20) / wide, (height - 78) / high)));
		panX = -(left + right) / 2.0 * ACROSS * zoom;
		panY = -3 - (top + bottom) / 2.0 * DOWN * zoom; // between the header and the buttons
		fitted = hero();
	}

	@Override
	protected void init() {
		if (fitted != hero()) {
			fit();
		}
		reset = addRenderableWidget(Button.builder(Component.literal("Reset skills"), button -> act("reset", "")).bounds(width - 84, height - 30, 76, 20).build());
		abilities = addRenderableWidget(Button.builder(Component.literal("Abilities"), button -> minecraft.gui.setScreen(new AbilityScreen())).bounds(width - 164, height - 30, 76, 20).build());
		tick();
	}

	@Override
	public void tick() {
		boolean running = ClientState.get(Field.READY) == 2;
		reset.active = !running && !track().nodes.isEmpty();
	}

	private static void act(String what, String which) {
		ClientPlayNetworking.send(new Net.Act(what, which));
	}

	private static HeroClass hero() {
		return ClientState.progress.heroClass();
	}

	private static Progress.Track track() {
		return ClientState.progress.track();
	}

	private double x(SkillTree.Node node) {
		return width / 2.0 + panX + node.x() * ACROSS * zoom;
	}

	private double y(SkillTree.Node node) {
		return height / 2.0 + panY + node.y() * DOWN * zoom;
	}

	/** Where a node is on the open screen, for tests. */
	public static double[] whereIs(String id) {
		SkillScreen screen = (SkillScreen) net.minecraft.client.Minecraft.getInstance().gui.screen();
		SkillTree.Node node = SkillTree.find(hero(), id);
		return new double[] {screen.x(node), screen.y(node)};
	}

	private SkillTree.Node at(double mouseX, double mouseY) {
		if (mouseY < 34 || mouseY > height - 40 && mouseX < 170) {
			return null; // under the header or the slots
		}
		return SkillTree.of(hero()).stream().filter(node -> Math.abs(mouseX - x(node)) <= NODE * zoom && Math.abs(mouseY - y(node)) <= NODE * zoom).findFirst().orElse(null);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int tint = hero().color;
		graphics.fillGradient(0, 0, width, height, 0xFF140D1C, 0xFF000000 | mix(0x140D1C, tint, 0.16F));
		// A quiet grid that drifts slower than the tree.
		int gap = 26, ox = Math.floorMod((int) (panX * 0.5), gap), oy = Math.floorMod((int) (panY * 0.5), gap);
		for (int x = ox - gap; x < width; x += gap) {
			for (int y = oy - gap; y < height; y += gap) {
				graphics.fill(x, y, x + 1, y + 1, 0x38FFFFFF);
			}
		}
		for (SkillTree.Node node : SkillTree.of(hero())) {
			for (String need : node.needs()) {
				SkillTree.Node from = SkillTree.find(hero(), need);
				if (from != null) {
					link(graphics, from, node, tint);
				}
			}
		}
		SkillTree.Node over = at(mouseX, mouseY);
		for (SkillTree.Node node : SkillTree.of(hero())) {
			node(graphics, node, node == over, tint);
		}
		header(graphics, tint);
		slots(graphics, mouseX, mouseY);
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		if (over != null) {
			graphics.setComponentTooltipForNextFrame(font, describe(over), mouseX, mouseY);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		// Drawn above, in extractRenderState.
	}

	private void link(GuiGraphicsExtractor graphics, SkillTree.Node from, SkillTree.Node to, int tint) {
		boolean lit = track().rank(from) > 0, done = lit && track().rank(to) > 0;
		int color = done ? 0xFF000000 | mix(tint, 0xFFFFFF, 0.35F) : lit ? 0xFF000000 | mix(tint, 0x140D1C, 0.35F) : 0xFF3A2F49;
		int x1 = (int) x(from), y1 = (int) y(from), x2 = (int) x(to), y2 = (int) y(to), half = done ? 2 : 1;
		// Straight along, then up or down.
		graphics.fill(Math.min(x1, x2) - half, y1 - half, Math.max(x1, x2) + half, y1 + half, color);
		graphics.fill(x2 - half, Math.min(y1, y2) - half, x2 + half, Math.max(y1, y2) + half, color);
		if (lit && !done && SkillTree.problem(hero(), track(), to) == null) { // a spark runs toward what you can buy
			double t = Util.getMillis() % 1400 / 1400.0, along = Math.abs(x2 - x1), up = Math.abs(y2 - y1), far = t * (along + up);
			int sx = (int) (far < along ? x1 + Math.signum(x2 - x1) * far : x2), sy = (int) (far < along ? y1 : y1 + Math.signum(y2 - y1) * (far - along));
			graphics.fill(sx - 2, sy - 2, sx + 2, sy + 2, 0xFFFFFFFF);
		}
	}

	private void node(GuiGraphicsExtractor graphics, SkillTree.Node node, boolean over, int tint) {
		int rank = track().rank(node);
		String problem = SkillTree.problem(hero(), track(), node);
		boolean can = problem == null, full = rank >= node.ranks();
		boolean equipped = node.isAbility() && rank > 0 && inUse(node.ability());
		int edge = full ? 0xFFFFD35C : rank > 0 ? 0xFF000000 | mix(tint, 0xFFFFFF, 0.4F) : can ? 0xFFFFFFFF : 0xFF55486A;
		graphics.pose().pushMatrix();
		graphics.pose().translate((float) x(node), (float) y(node));
		float pulse = can && rank == 0 ? 1 + 0.04F * (float) Math.sin(Util.getMillis() / 180.0) : 1;
		float scale = (float) zoom * (over ? 1.12F : 1) * pulse;
		graphics.pose().scale(scale, scale);
		Long when = learned.get(node.id());
		if (when != null && Util.getMillis() - when < 500) { // the burst
			float t = (Util.getMillis() - when) / 500F;
			int out = (int) (NODE + 20 * t);
			int color = (int) (255 * (1 - t)) << 24 | 0xFFD35C;
			graphics.outline(-out, -out, out * 2, out * 2, color);
			graphics.outline(-out - 1, -out - 1, out * 2 + 2, out * 2 + 2, color);
		}
		if (node.isAbility() || node.kind() != SkillTree.Kind.NORMAL) { // abilities stand out as diamonds behind the square
			graphics.pose().pushMatrix();
			graphics.pose().rotate((float) Math.PI / 4);
			graphics.fill(-13, -13, 13, 13, edge);
			graphics.fill(-11, -11, 11, 11, 0xFF2A1E38);
			graphics.pose().popMatrix();
		}
		graphics.fill(-NODE, -NODE, NODE, NODE, edge);
		graphics.fill(-NODE + 2, -NODE + 2, NODE - 2, NODE - 2, rank > 0 ? 0xFF000000 | mix(0x1D1426, tint, 0.45F) : 0xFF1D1426);
		int shade = rank > 0 || can ? 0xFFFFFFFF : 0xFF6A6072;
		Hud.icon(graphics, node.icon(), -8, -8, node.isAbility() && (rank > 0 || can) ? 0xFF000000 | Abilities.get(node.ability()).color() : shade);
		if (node.ranks() > 1) {
			String text = rank + "/" + node.ranks();
			graphics.fill(-font.width(text) / 2 - 2, NODE - 4, font.width(text) / 2 + 2, NODE + 6, 0xFF120B19);
			graphics.text(font, text, -font.width(text) / 2, NODE - 3, full ? 0xFFFFD35C : 0xFFFFFFFF, false);
		} else if (node.isPassive() && rank > 0) {
			boolean off = track().off.contains(node.id());
			String text = off ? "Off" : "On";
			graphics.fill(-font.width(text) / 2 - 2, NODE - 4, font.width(text) / 2 + 2, NODE + 6, off ? 0xFF55486A : 0xFF1F7A2E);
			graphics.text(font, text, -font.width(text) / 2, NODE - 3, 0xFFFFFFFF, false);
		} else if (equipped) {
			graphics.fill(-font.width("On") / 2 - 2, NODE - 4, font.width("On") / 2 + 2, NODE + 6, 0xFF1F7A2E);
			graphics.text(font, "On", -font.width("On") / 2, NODE - 3, 0xFFFFFFFF, false);
		}
		graphics.pose().popMatrix();
	}

	private void header(GuiGraphicsExtractor graphics, int tint) {
		graphics.fill(0, 0, width, 32, 0xE0120B19);
		graphics.fill(0, 32, width, 33, 0xFF000000 | tint);
		Popups.big(graphics, font, hero().label, 12 + font.width(hero().label) * 0.75F, 12, 1.5F, mix(tint, 0xFFFFFF, 0.4F), 1);
		int level = ClientState.get(Field.LEVEL), xp = ClientState.get(Field.XP), next = Math.max(1, ClientState.get(Field.XP_NEXT));
		int barX = width / 2 - 75;
		graphics.text(font, "Level " + level, barX, 6, 0xFFFFFFFF, true);
		String left = xp + " / " + next + " XP";
		graphics.text(font, left, barX + 150 - font.width(left), 6, 0xFFC3B2D1, true);
		graphics.fill(barX, 18, barX + 150, 24, 0xFF000000);
		graphics.fill(barX + 1, 19, barX + 1 + 148 * xp / next, 23, 0xFF000000 | tint);
		int points = ClientState.get(Field.POINTS);
		String text = points + (points == 1 ? " skill point" : " skill points");
		graphics.text(font, text, width - font.width(text) - 10, 12, points > 0 ? 0xFFFFD35C : 0xFF8A7D99, true);
	}

	/** What each button does now. Clicking one swaps to the next ability you've learned for it. */
	private void slots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		for (int i = 0; i < HeroClass.CHOICES.size(); i++) {
			Slot slot = HeroClass.CHOICES.get(i);
			Ability ability = Abilities.get(track().picked(hero(), slot));
			int x = 10 + i * 52, y = height - 34;
			boolean over = overSlot(i, mouseX, mouseY), more = true;
			graphics.fill(x, y, x + 46, y + 28, over && more ? 0xFFFFFFFF : 0xFF4B3760);
			graphics.fill(x + 1, y + 1, x + 45, y + 27, 0xFF1D1426);
			Hud.icon(graphics, ability.icon(), x + 5, y + 6, 0xFF000000 | ability.color());
			String key = Hud.key(slot);
			graphics.text(font, key, x + 34 - font.width(key) / 2, y + 10, 0xFFC3B2D1, true);
			if (over) {
				List<Component> lines = describe(ability);
				lines.add(Component.literal("Click to change it").withStyle(ChatFormatting.AQUA));
				graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
			}
		}
	}

	private static boolean inUse(String ability) {
		return HeroClass.CHOICES.stream().anyMatch(slot -> track().picked(hero(), slot).equals(ability));
	}

	private boolean overSlot(int i, double mouseX, double mouseY) {
		int x = 10 + i * 52, y = height - 34;
		return mouseX >= x && mouseX < x + 46 && mouseY >= y && mouseY < y + 28;
	}

	private List<Component> describe(SkillTree.Node node) {
		int rank = track().rank(node);
		List<Component> lines = new ArrayList<>();
		if (node.isAbility()) {
			lines.addAll(describe(Abilities.get(node.ability())));
			lines.add(Component.literal("Goes on " + Hud.key(node.slot())).withStyle(ChatFormatting.GRAY));
		} else {
			lines.add(Component.literal(node.name()).withStyle(ChatFormatting.YELLOW));
			font.getSplitter().splitLines(node.about(), 200, net.minecraft.network.chat.Style.EMPTY)
					.forEach(line -> lines.add(Component.literal(line.getString()).withStyle(ChatFormatting.GRAY)));
			node.perRank().values().forEach((stat, amount) -> {
				String now = rank > 0 ? stat.showChange(amount * rank) + " " + stat.label : stat.showChange(amount) + " " + stat.label + " each";
				String next = rank > 0 && rank < node.ranks() ? "  next " + stat.showChange(amount * (rank + 1)) : "";
				lines.add(Component.literal(now).withStyle(amount >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED).append(Component.literal(next).withStyle(ChatFormatting.DARK_GREEN)));
			});
		}
		String problem = SkillTree.problem(hero(), track(), node);
		if (node.isAbility() && rank > 0) {
			boolean on = inUse(node.ability());
			lines.add(Component.literal(on ? "In use" : "Click to use").withStyle(ChatFormatting.AQUA));
		} else if (node.isPassive() && rank > 0) {
			lines.add(Component.literal(track().off.contains(node.id()) ? "Click to switch it on" : "Click to switch it off").withStyle(ChatFormatting.AQUA));
		} else if (problem == null) {
			lines.add(Component.literal("Click to learn, 1 point").withStyle(ChatFormatting.AQUA));
		} else {
			lines.add(Component.literal(problem).withStyle(rank >= node.ranks() ? ChatFormatting.GOLD : ChatFormatting.RED));
		}
		return lines;
	}

	private List<Component> describe(Ability ability) {
		List<Component> lines = new ArrayList<>();
		lines.add(Component.literal(ability.name()).withStyle(ability.ultimate() ? ChatFormatting.GOLD : ChatFormatting.YELLOW));
		font.getSplitter().splitLines(ability.description(), 200, net.minecraft.network.chat.Style.EMPTY)
				.forEach(line -> lines.add(Component.literal(line.getString()).withStyle(ChatFormatting.GRAY)));
		if (ability.ultimate()) {
			lines.add(Component.literal("Ultimate: charges as you fight").withStyle(ChatFormatting.BLUE));
		} else {
			lines.add(Component.literal(AbilityScreen.cost(ability)).withStyle(ChatFormatting.BLUE));
		}
		return lines;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		if (super.mouseClicked(event, twice)) {
			return true;
		}
		pressX = event.x();
		pressY = event.y();
		dragged = false;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragged || Math.hypot(event.x() - pressX, event.y() - pressY) > 4) {
			dragged = true;
			panX = Math.max(-600, Math.min(600, panX + dx));
			panY = Math.max(-600, Math.min(600, panY + dy));
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (!dragged && event.x() == pressX && event.y() == pressY) {
			press(event.x(), event.y());
		}
		dragged = false;
		return super.mouseReleased(event);
	}

	private void press(double mouseX, double mouseY) {
		for (int i = 0; i < HeroClass.CHOICES.size(); i++) {
			if (overSlot(i, mouseX, mouseY)) {
				StatsPanel.tap(minecraft);
				minecraft.gui.setScreen(new AbilityScreen(HeroClass.CHOICES.get(i)));
				return;
			}
		}
		SkillTree.Node node = at(mouseX, mouseY);
		if (node == null) {
			return;
		}
		if (SkillTree.problem(hero(), track(), node) == null) {
			act("learn", node.id());
			learned.put(node.id(), Util.getMillis());
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(node.isAbility() ? SoundEvents.PLAYER_LEVELUP : SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F));
		} else if (node.isAbility() && track().rank(node) > 0) {
			act("equip", node.ability());
			StatsPanel.tap(minecraft);
		} else if (node.isPassive() && track().rank(node) > 0) {
			act("toggle", node.id());
			StatsPanel.tap(minecraft);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double sideways, double amount) {
		double before = zoom;
		zoom = Math.max(0.3, Math.min(1.8, zoom * (amount > 0 ? 1.12 : 1 / 1.12)));
		// Keeps whatever's under the mouse in place.
		panX = (panX - (mouseX - width / 2.0)) * zoom / before + mouseX - width / 2.0;
		panY = (panY - (mouseY - height / 2.0)) * zoom / before + mouseY - height / 2.0;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (DungeonModClient.SKILLS.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	static int mix(int a, int b, float t) {
		int r = (int) ((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = (int) ((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t), bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return r << 16 | g << 8 | bl;
	}
}
