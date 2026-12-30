package net.sean.dungeonmod.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.sean.dungeonmod.Arms;

/** Steps back behind your shoulder while you block with a longsword or do something with your whole body, and back into first person after. Only if you were in first person, and only if you want it. */
public final class GuardView {
	private static final float STEP = 0.17F;
	private static boolean active;
	private static float before, now, highBefore, high;

	private GuardView() {
	}

	/** Whether we put the camera behind them. */
	public static boolean isOn() {
		return active;
	}

	static void stop() {
		active = false;
		before = now = 0;
	}

	/** How far up over them the camera is while they hang in the air, from 0 to 1, so their body isn't in front of where they'll land. */
	public static float high(float partial) {
		float t = highBefore + (high - highBefore) * partial;
		return t * t * (3 - 2 * t);
	}

	static void tick(Minecraft client) {
		highBefore = high;
		high = Math.max(0, Math.min(1, high + (client.player != null && Arms.action(client.player) == Arms.HOVERING ? 0.14F : -0.14F)));
		boolean blocking = client.player != null && (Arms.isBlocking(client.player) || wide(Arms.action(client.player))) && LootFilter.blockView() && !CutscenePlayer.isPlaying();
		if (!active && blocking && client.options.getCameraType().isFirstPerson()) {
			active = true;
			now = 0;
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		if (!active) {
			return;
		}
		if (client.options.getCameraType() != CameraType.THIRD_PERSON_BACK) { // they pressed F5 themselves
			stop();
			return;
		}
		before = now;
		now = Math.max(0, Math.min(1, now + (blocking ? STEP : -STEP)));
		if (!blocking && before <= 0) {
			stop();
			client.options.setCameraType(CameraType.FIRST_PERSON);
		}
	}

	/** Moves that turn the whole body around, or that you have to see from outside. */
	private static boolean wide(int action) {
		return action == Arms.CHARGING || action == Arms.FINISHING || action == Arms.TURNING || action == Arms.THROWING || action == Arms.STORMING || action == Arms.BRACING || action == Arms.BULLDOZING || action == Arms.KNEELING || action == Arms.HOVERING || action == Arms.COUNTERING;
	}

	/** How far back the camera is, from 0 at your eyes to 1. */
	public static float away(float partial) {
		if (!active) {
			return 1;
		}
		float t = before + (now - before) * partial;
		return t * t * (3 - 2 * t);
	}
}
