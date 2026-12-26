package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Cutscene;
import net.sean.dungeonmod.Net;

/** Runs a cutscene on this screen: moves the camera, holds the controls, and draws bars, titles and fades. */
public final class CutscenePlayer {
	private static Cutscene playing;
	private static Vec3 at = Vec3.ZERO;
	private static double yaw;
	private static int tick;
	private static String votes = "";
	private static boolean voted;
	private static CameraType before;

	/** Where the camera is and which way it points. */
	public record View(Vec3 position, float yaw, float pitch) {
	}

	private CutscenePlayer() {
	}

	public static boolean isPlaying() {
		return playing != null;
	}

	/** text is "id x y z yaw", or empty to stop. */
	static void start(String text) {
		stop();
		String[] parts = text.split(" ");
		if (parts.length < 5 || Cutscene.get(parts[0]) == null) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		playing = Cutscene.get(parts[0]);
		at = new Vec3(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
		yaw = Math.toRadians(Double.parseDouble(parts[4]));
		tick = 0;
		votes = "";
		voted = false;
		before = client.options.getCameraType();
		client.options.setCameraType(CameraType.THIRD_PERSON_BACK); // so you can see yourself in it
		client.gui.setScreen(null);
	}

	static void stop() {
		if (playing != null) {
			Minecraft.getInstance().options.setCameraType(before);
			playing = null;
		}
	}

	static void votes(String text) {
		votes = text;
	}

	/** Before the game reads its keys. */
	static void tick(Minecraft client) {
		if (playing == null) {
			return;
		}
		if (++tick > playing.ticks + 20) { // the server went quiet
			stop();
			return;
		}
		if (client.options.keyJump.isDown() && !voted) { // your own vote, whoever else already pressed it
			voted = true;
			ClientPlayNetworking.send(new Net.Act("skip", ""));
		}
		KeyMapping.releaseAll();
	}

	public static View view(float partial) {
		if (playing == null) {
			return null;
		}
		float now = Math.min(playing.ticks - 0.01F, tick + partial);
		Cutscene.Shot shot = playing.shots.getLast();
		for (Cutscene.Shot next : playing.shots) {
			if (now >= next.start() && now < next.start() + next.ticks()) {
				shot = next;
			}
		}
		double t = Math.max(0, Math.min(1, (now - shot.start()) / shot.ticks()));
		t = t * t * (3 - 2 * t);
		Vec3 from = place(shot.from()).lerp(place(shot.to()), t), look = place(shot.lookFrom()).lerp(place(shot.lookTo()), t).subtract(from);
		return new View(from, (float) Math.toDegrees(Math.atan2(-look.x, look.z)), (float) -Math.toDegrees(Math.atan2(look.y, Math.hypot(look.x, look.z))));
	}

	private static Vec3 place(double[] spot) {
		return at.add(Math.cos(yaw) * spot[0] - Math.sin(yaw) * spot[2], spot[1], Math.sin(yaw) * spot[0] + Math.cos(yaw) * spot[2]);
	}

	static void draw(GuiGraphicsExtractor graphics, Font font, float partial) {
		if (playing == null) {
			return;
		}
		float now = tick + partial;
		int wide = graphics.guiWidth(), high = graphics.guiHeight();
		int bar = Math.round(high * 0.12F * Math.min(1, now / 8));
		graphics.fill(0, 0, wide, bar, 0xFF000000);
		graphics.fill(0, high - bar, wide, high, 0xFF000000);
		for (Cutscene.Text text : playing.texts) {
			float age = now - text.start();
			if (age < 0 || age > text.ticks()) {
				continue;
			}
			float alpha = Math.min(1, Math.min(age / 6, (text.ticks() - age) / 6));
			Popups.big(graphics, font, text.title(), wide / 2F, high * 0.7F, 3, 0xFFFFFF, alpha);
			Popups.big(graphics, font, text.subtitle(), wide / 2F, high * 0.7F + 24, 1.2F, 0xC3B2D1, alpha);
		}
		if (!playing.fades.isEmpty() && playing.fades.getFirst().in() && now < playing.fades.getFirst().start()) {
			graphics.fill(0, 0, wide, high, 0xFF000000); // still dark while the place loads
		}
		for (Cutscene.Fade fade : playing.fades) {
			float part = (now - fade.start()) / fade.ticks();
			if (part >= 0 && part <= 1) {
				graphics.fill(0, 0, wide, high, (int) ((fade.in() ? 1 - part : part) * 255) << 24);
			}
		}
		String skip = (voted ? "Waiting for the others" : "Press " + Minecraft.getInstance().options.keyJump.getTranslatedKeyMessage().getString() + " to skip") + (votes.isEmpty() ? "" : ", " + votes + " ready");
		graphics.text(font, skip, wide - font.width(skip) - 10, high - Math.max(12, bar / 2 + 4), 0xFFC3B2D1, true);
	}
}
