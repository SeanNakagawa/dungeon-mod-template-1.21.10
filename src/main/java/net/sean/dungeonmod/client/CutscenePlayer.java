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
	private static boolean voted, whole; // nobody skips this one
	private static CameraType before;
	private static long ended;
	private static int held; // how long they've been holding the key that skips a free one
	private static boolean follows; // right after another one, so the bars are already there

	/** Where the camera is and which way it points. */
	public record View(Vec3 position, float yaw, float pitch) {
	}

	private CutscenePlayer() {
	}

	public static boolean isPlaying() {
		return playing != null;
	}

	/** Whether this one has taken the camera, and with it everything on the screen. */
	public static boolean holdsCamera() {
		return playing != null && !playing.free;
	}

	/** text is "id x y z yaw", or empty to stop. */
	static void start(String text) {
		boolean running = playing != null || net.minecraft.util.Util.getMillis() - ended < 150;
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
		follows = running;
		votes = "";
		voted = false;
		whole = parts.length > 5;
		held = 0;
		before = client.options.getCameraType();
		if (playing.free) {
			return;
		}
		client.options.setCameraType(CameraType.THIRD_PERSON_BACK); // so you can see yourself in it
		client.gui.setScreen(null);
	}

	static void stop() {
		if (playing != null) {
			if (!playing.free) {
				Minecraft.getInstance().options.setCameraType(before);
			}
			playing = null;
			ended = net.minecraft.util.Util.getMillis();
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
		if (playing.free) { // they can still walk and jump, so skipping takes something they wouldn't do by accident
			held = client.options.keyShift.isDown() ? held + 1 : 0;
			if (held >= 30 && !voted && !whole) {
				voted = true;
				ClientPlayNetworking.send(new Net.Act("skip", ""));
			}
			for (KeyMapping key : new KeyMapping[] {client.options.keyAttack, client.options.keyUse}) {
				key.setDown(false);
				while (key.consumeClick()) {
					continue;
				}
			}
			return;
		}
		if (client.options.keyJump.isDown() && !voted && !whole) { // your own vote, whoever else already pressed it
			voted = true;
			ClientPlayNetworking.send(new Net.Act("skip", ""));
		}
		KeyMapping.releaseAll();
	}

	public static View view(float partial) {
		if (!holdsCamera()) {
			return null;
		}
		float now = Math.min(playing.ticks - 0.01F, tick + partial);
		if (playing.view != null) {
			return film(now);
		}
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

	/** What the picture's width is multiplied by, so it's framed the way it was made whatever someone's settings are. */
	public static float lens() {
		if (playing == null || playing.view == null) {
			return 0;
		}
		float[] now = playing.view[Math.min(playing.view.length - 1, tick / 2)];
		double high = Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(now[7]) / 2) / 0.8)); // the bars take some of it
		return (float) (high / Minecraft.getInstance().options.fov().get());
	}

	private static View film(float now) {
		float[][] view = playing.view;
		int one = Math.min(view.length - 1, (int) (now / 2)), two = Math.min(view.length - 1, one + 1);
		float between = now / 2 - one;
		double jump = Math.hypot(Math.hypot(view[two][0] - view[one][0], view[two][1] - view[one][1]), view[two][2] - view[one][2]), turn = Math.hypot(Math.hypot(view[two][3] - view[one][3], view[two][4] - view[one][4]), view[two][5] - view[one][5]);
		if (jump > 1.2 || turn > 3) {
			between = 0; // a cut
		}
		double[] at = new double[6];
		for (int i = 0; i < 6; i++) {
			at[i] = view[one][i] + (view[two][i] - view[one][i]) * between;
		}
		double shake = view[one][6] + (view[two][6] - view[one][6]) * between, a = Math.sin(now * 3.6) * shake, b = Math.sin(now * 2.9 + 1) * shake;
		Vec3 from = place(new double[] {at[0] + a, at[1] + b, at[2]}), look = place(new double[] {at[3] + a * 0.5, at[4] + b * 0.5, at[5]}).subtract(from);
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
		int bar = playing.free ? high / 10 : Math.round(high * 0.12F * (follows ? 1 : Math.min(1, now / 8)));
		if (playing.memory) { // a little faded, like an old picture
			graphics.fill(0, 0, wide, high, 0x38C89A50);
		}
		if (!playing.free) {
			graphics.fill(0, 0, wide, bar, 0xFF000000);
			graphics.fill(0, high - bar, wide, high, 0xFF000000);
		}
		for (Cutscene.Text text : playing.texts) {
			float age = now - text.start();
			if (age < 0 || age > text.ticks()) {
				continue;
			}
			float alpha = Math.min(1, Math.min(age / 6, (text.ticks() - age) / 6));
			Popups.big(graphics, font, text.title(), wide / 2F, high * 0.7F, 3, 0xFFFFFF, alpha);
			Popups.big(graphics, font, text.subtitle(), wide / 2F, high * 0.7F + 24, 1.2F, 0xC3B2D1, alpha);
		}
		for (Cutscene.Line line : playing.lines) {
			float age = now - line.start();
			if (age >= 0 && age < line.ticks()) {
				int long_ = font.width(line.text());
				graphics.fill((wide - long_) / 2 - 6, high - bar - 22, (wide + long_) / 2 + 6, high - bar - 7, 0xB40C0E0A);
				graphics.text(font, line.text(), (wide - long_) / 2, high - bar - 18, 0xFFF0EAD6, false);
			}
		}
		if (!playing.free && !playing.fades.isEmpty() && playing.fades.getFirst().in() && now < playing.fades.getFirst().start()) {
			graphics.fill(0, 0, wide, high, 0xFF000000); // still dark while the place loads
		}
		for (Cutscene.Fade fade : playing.fades) {
			float part = (now - fade.start()) / fade.ticks();
			if (part >= 0 && part <= 1) {
				graphics.fill(0, 0, wide, high, (int) ((fade.in() ? 1 - part : part) * 255) << 24);
			}
		}
		if (whole) {
			return;
		}
		String skip = (voted ? "Waiting for the others" : (playing.free ? "Hold " : "Press ") + (playing.free ? Minecraft.getInstance().options.keyShift : Minecraft.getInstance().options.keyJump).getTranslatedKeyMessage().getString() + " to skip") + (votes.isEmpty() ? "" : ", " + votes + " ready");
		graphics.text(font, skip, wide - font.width(skip) - 10, high - Math.max(12, bar / 2 + 4), 0xFFC3B2D1, true);
	}
}
