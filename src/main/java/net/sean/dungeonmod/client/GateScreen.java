package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.sean.dungeonmod.Layout;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Net.Field;
import net.sean.dungeonmod.Slot;

/** Pick a floor and ready up. The floor is shared by everyone in town. */
public class GateScreen extends Screen {
	private static final int WIDTH = 200;
	private static final int HALF = (WIDTH - 4) / 2;
	private final List<Button> floors = new ArrayList<>();
	private Button ready, change;

	public GateScreen() {
		super(Component.literal("Dungeon gate"));
	}

	@Override
	protected void init() {
		floors.clear();
		int left = (width - WIDTH) / 2, top = height / 2 - 90;
		for (int i = 1; i <= Layout.FLOORS; i++) {
			int floor = i;
			floors.add(addRenderableWidget(Button.builder(Component.empty(), button -> ClientPlayNetworking.send(new Net.Act("floor", Integer.toString(floor))))
					.bounds(left + (i - 1) % 2 * (HALF + 4), top + 18 + (i - 1) / 2 * 22, HALF, 20).build()));
		}
		ready = addRenderableWidget(Button.builder(Component.empty(), button -> ready()).bounds(left, top + 26 + (Layout.FLOORS + 1) / 2 * 22, WIDTH, 20).build());
		change = addRenderableWidget(Button.builder(Component.empty(), button -> minecraft.gui.setScreen(new ClassScreen(this))).bounds(left, top + 50 + (Layout.FLOORS + 1) / 2 * 22, WIDTH, 20).build());
		tick();
	}

	private void ready() {
		ClientPlayNetworking.send(new Net.Press(Slot.READY.ordinal()));
		onClose();
	}

	@Override
	public void tick() {
		int phase = ClientState.get(Field.PHASE);
		if (phase != 1 && phase != 2) {
			onClose(); // the run started without you, or you left town
			return;
		}
		int picked = ClientState.get(Field.FLOOR), unlocked = ClientState.get(Field.UNLOCKED);
		for (int i = 0; i < floors.size(); i++) {
			int floor = i + 1;
			boolean open = floor <= unlocked;
			floors.get(i).active = open && floor != picked;
			floors.get(i).setMessage(Component.literal(floor == picked ? "> Floor " + floor + " <"
					: open ? "Floor " + floor : "Floor " + floor + " (beat " + i + ")"));
		}
		change.setMessage(Component.literal("Class: " + ClientState.progress.heroClass().label + ", level " + ClientState.get(Field.LEVEL)));
		ready.setMessage(Component.literal((ClientState.get(Field.READY) == 1 ? "Not ready" : "Ready up")
				+ " (" + ClientState.get(Field.READY_COUNT) + " of " + ClientState.get(Field.PLAYERS) + ")"));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (DungeonModClient.KEYS.get(Slot.READY).matches(event)) { // press it twice to go
			ready();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.text(font, title, (width - font.width(title)) / 2, height / 2 - 90, 0xFFFFFFFF, true);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
