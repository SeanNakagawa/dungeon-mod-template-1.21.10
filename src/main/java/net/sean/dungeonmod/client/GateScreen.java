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
import net.sean.dungeonmod.Net.Stat;
import net.sean.dungeonmod.Slot;

/** Pick a floor and ready up. The floor is shared by everyone in town. */
public class GateScreen extends Screen {
	private static final int WIDTH = 200;
	private final List<Button> floors = new ArrayList<>();
	private Button ready;

	public GateScreen() {
		super(Component.literal("Dungeon gate"));
	}

	@Override
	protected void init() {
		floors.clear();
		int left = (width - WIDTH) / 2, top = height / 2 - 78;
		for (int i = 1; i <= Layout.FLOORS; i++) {
			int floor = i;
			floors.add(addRenderableWidget(Button.builder(Component.empty(), button -> ClientPlayNetworking.send(new Net.Choose(floor)))
					.bounds(left, top + 18 + (i - 1) * 22, WIDTH, 20).build()));
		}
		ready = addRenderableWidget(Button.builder(Component.empty(), button -> ready()).bounds(left, top + 26 + Layout.FLOORS * 22, WIDTH, 20).build());
		tick();
	}

	private void ready() {
		ClientPlayNetworking.send(new Net.Press(Slot.READY.ordinal()));
		onClose();
	}

	@Override
	public void tick() {
		int phase = DungeonModClient.stat(Stat.PHASE);
		if (phase != 1 && phase != 2) {
			onClose(); // the run started without you, or you left town
			return;
		}
		int picked = DungeonModClient.stat(Stat.FLOOR), unlocked = DungeonModClient.stat(Stat.UNLOCKED);
		for (int i = 0; i < floors.size(); i++) {
			int floor = i + 1;
			boolean open = floor <= unlocked;
			floors.get(i).active = open && floor != picked;
			floors.get(i).setMessage(Component.literal(floor == picked ? "> Floor " + floor + " <"
					: open ? "Floor " + floor : "Floor " + floor + ": beat floor " + i));
		}
		ready.setMessage(Component.literal((DungeonModClient.stat(Stat.READY) == 1 ? "Not ready" : "Ready up")
				+ " (" + DungeonModClient.stat(Stat.READY_COUNT) + " of " + DungeonModClient.stat(Stat.PLAYERS) + ")"));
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
		graphics.text(font, title, (width - font.width(title)) / 2, height / 2 - 78, 0xFFFFFFFF, true);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
