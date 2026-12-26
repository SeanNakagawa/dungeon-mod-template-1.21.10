package net.sean.dungeonmod.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Config;
import net.sean.dungeonmod.Heads;
import net.sean.dungeonmod.Shots;

/**
 * Everything about aiming that only you see, the same for every weapon that can: zoom, what's drawn over the screen, a slower mouse,
 * the jolt of a shot, marks when you hit something, and weak points. A jolt only moves the picture. Where you aim never changes by itself.
 */
public final class Sights {
	private record Mark(int tier, boolean kill, long from) {
	}

	private static float before, now; // how far into it, from 0 to 1
	private static int kind; // which one, and still that one on the way out
	private static float kickBefore, kick, rise;
	private static CameraType camera; // what to go back to
	private static Mark mark;
	private static int killRow;
	private static long killAt;

	private Sights() {
	}

	static void stop() {
		before = now = kickBefore = kick = rise = 0;
		kind = Shots.HIP;
		camera = null;
		mark = null;
	}

	static void tick(Minecraft client) {
		LocalPlayer player = client.player;
		int aiming = player == null ? Shots.HIP : Shots.aiming(player);
		boolean on = aiming != Shots.HIP && !CutscenePlayer.isPlaying();
		if (on) {
			kind = aiming;
			if (camera == null) {
				camera = client.options.getCameraType();
			}
			if (!client.options.getCameraType().isFirstPerson()) {
				client.options.setCameraType(CameraType.FIRST_PERSON);
			}
		} else if (camera != null) {
			client.options.setCameraType(camera);
			camera = null;
		}
		before = now;
		now = Math.max(0, Math.min(1, now + (on ? 0.25F : -0.34F)));
		kickBefore = kick;
		kick += (rise - kick) * 0.75F; // up fast, and all the way back down
		rise *= 0.55F;
		if (rise < 0.01F) {
			rise = 0;
		}
		if (kick < 0.01F && rise == 0) {
			kick = 0;
		}
	}

	private static float amount(float partial) {
		float t = before + (now - before) * partial;
		return t * t * (3 - 2 * t);
	}

	static void kick(float degrees) {
		rise = Math.min(8, rise + degrees);
	}

	/** How far the picture jumps up, in degrees. */
	public static float recoil(float partial) {
		return kickBefore + (kick - kickBefore) * partial;
	}

	/** How many times closer everything looks. */
	public static float zoom(float partial) {
		Config.Marksman c = Config.get().marksman;
		float full = kind == Shots.FOCUS ? c.focusZoom : kind == Shots.SCOPE ? c.scopeZoom : kind == Shots.SIGHTS ? c.sightsZoom : 1;
		return 1 + (full - 1) * amount(partial);
	}

	/** What the mouse is multiplied by. */
	public static double sensitivity() {
		Config.Marksman c = Config.get().marksman;
		double full = kind == Shots.SCOPE ? c.scopeSensitivity : kind == Shots.SIGHTS || kind == Shots.FOCUS ? c.sightsSensitivity : 100;
		return 1 + (full / 100 - 1) * now;
	}

	/** Their eye is right behind the scope, so there's no rifle to see. */
	static boolean isThrough(Player player) {
		return player == Minecraft.getInstance().player && kind == Shots.SCOPE && now > 0.8F;
	}

	/** The game's own crosshair would be in the way. */
	static boolean hidesCrosshair() {
		return kind == Shots.SCOPE && now > 0.5F || kind == Shots.SIGHTS && now > 0.6F;
	}

	// ---- Hits ----

	/** tier: 0 a hit, 1 a crit, 2 a headshot, 3 an enhanced crit. */
	static void hit(String text) {
		String[] parts = text.split(" ");
		int tier = Integer.parseInt(parts[0]);
		boolean kill = parts.length > 1;
		long time = Util.getMillis();
		if (mark == null || time - mark.from > 60 || tier >= mark.tier || kill) { // several at once: the best one shows
			boolean loud = mark == null || time - mark.from > 45 || tier > mark.tier;
			mark = new Mark(mark != null && time - mark.from < 60 ? Math.max(tier, mark.tier) : tier, kill, time);
			LocalPlayer player = Minecraft.getInstance().player;
			if (player != null && loud) {
				switch (tier) {
					case 3 -> {
						player.playSound(SoundEvents.AMETHYST_BLOCK_BREAK, 0.9F, 1.5F);
						player.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 0.8F, 1.5F);
						player.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.5F, 1.8F);
					}
					case 2 -> {
						player.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 0.7F, 1.4F);
						player.playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.7F, 1.7F);
					}
					case 1 -> player.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 0.45F, 1.1F);
					default -> player.playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.4F, 1.2F);
				}
			}
			if (player != null && kill) {
				killRow = time - killAt < 2500 ? killRow + 1 : 0;
				killAt = time;
				player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5F, Math.min(1.9F, 0.8F + killRow * 0.12F));
			}
		}
	}

	// ---- Over the screen ----

	static void draw(GuiGraphicsExtractor graphics, Font font, float partial) {
		float in = amount(partial);
		int wide = graphics.guiWidth(), high = graphics.guiHeight(), x = wide / 2, y = high / 2;
		if (in > 0 && kind == Shots.SCOPE) {
			scope(graphics, x, y, wide, high, Math.max(0, (in - 0.6F) / 0.4F));
		} else if (in > 0 && kind == Shots.FOCUS) {
			focus(graphics, x, y, wide, high, in);
		} else if (in > 0.6F && kind == Shots.SIGHTS) {
			graphics.fill(x, y, x + 1, y + 1, 0xE0FFE9B8);
		}
		marks(graphics, x, y);
	}

	/** Black all around, a brass ring, and fine lines that leave the middle open. */
	private static void scope(GuiGraphicsExtractor graphics, int x, int y, int wide, int high, float in) {
		if (in <= 0) {
			return;
		}
		int alpha = (int) (255 * in), radius = (int) (Math.min(wide, high) * (0.43F + 0.12F * (1 - in)));
		int lift = Math.round(recoil(0) * 5);
		y -= lift / 2;
		for (int row = -y; row < high - y; row++) { // a circle, one row at a time
			int half = Math.abs(row) >= radius ? 0 : (int) Math.sqrt(radius * radius - row * row);
			int black = alpha << 24 | 0x060507;
			if (half == 0) {
				graphics.fill(0, y + row, wide, y + row + 1, black);
				continue;
			}
			graphics.fill(0, y + row, x - half, y + row + 1, black);
			graphics.fill(x + half, y + row, wide, y + row + 1, black);
			int inner = Math.abs(row) >= radius - 5 ? 0 : (int) Math.sqrt((radius - 5.0) * (radius - 5) - row * row), rim = Math.abs(row) >= radius - 2 ? 0 : (int) Math.sqrt((radius - 2.0) * (radius - 2) - row * row);
			int brass = alpha << 24 | (row < 0 ? 0xA9813F : 0x6E5226), shade = alpha * 7 / 10 << 24 | 0x0A0808;
			graphics.fill(x - half, y + row, x - rim, y + row + 1, brass);
			graphics.fill(x + rim, y + row, x + half, y + row + 1, brass);
			graphics.fill(x - rim, y + row, x - inner, y + row + 1, shade);
			graphics.fill(x + inner, y + row, x + rim, y + row + 1, shade);
		}
		int line = (int) (215 * in) << 24 | 0x0B0A0C, red = (int) (240 * in) << 24 | 0xFF4B3A;
		graphics.fill(x - radius + 6, y - 1, x - radius / 3, y + 2, line); // thick outside, fine inside
		graphics.fill(x + radius / 3 + 1, y - 1, x + radius - 5, y + 2, line);
		graphics.fill(x - 1, y + radius / 3 + 1, x + 2, y + radius - 5, line);
		graphics.fill(x - radius / 3, y, x - 4, y + 1, line);
		graphics.fill(x + 5, y, x + radius / 3 + 1, y + 1, line);
		graphics.fill(x, y - radius / 3, x + 1, y - 4, line);
		graphics.fill(x, y + 5, x + 1, y + radius / 3 + 1, line);
		for (int i = 1; i <= 4; i++) { // marks to judge distance with
			int far = radius / 3 * i / 4;
			graphics.fill(x - far, y - 1, x - far + 1, y + 2, line);
			graphics.fill(x + far, y - 1, x + far + 1, y + 2, line);
			graphics.fill(x - (5 - i), y + far, x + 6 - i, y + far + 1, line);
		}
		graphics.fill(x, y, x + 1, y + 1, red);
	}

	/** The corners go dark and four small brackets close in. */
	private static void focus(GuiGraphicsExtractor graphics, int x, int y, int wide, int high, float in) {
		for (int i = 0; i < 9; i++) {
			int edge = (int) (Math.min(wide, high) * 0.026F * (9 - i)), shade = (int) (15 * in) << 24 | 0x07060A;
			graphics.fill(0, 0, wide, edge, shade);
			graphics.fill(0, high - edge, wide, high, shade);
			graphics.fill(0, edge, edge * 2, high - edge, shade);
			graphics.fill(wide - edge * 2, edge, wide, high - edge, shade);
		}
		int gap = 14 + Math.round(26 * (1 - in)), color = (int) (190 * in) << 24 | 0xFFE9B8;
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				int cx = x + sx * gap, cy = y + sy * gap;
				graphics.fill(Math.min(cx, cx - sx * 5), cy, Math.max(cx, cx - sx * 5) + 1, cy + 1, color);
				graphics.fill(cx, Math.min(cy, cy - sy * 5), cx + 1, Math.max(cy, cy - sy * 5) + 1, color);
			}
		}
	}

	private static void marks(GuiGraphicsExtractor graphics, int x, int y) {
		if (mark == null) {
			return;
		}
		float age = (Util.getMillis() - mark.from) / (mark.kill ? 420F : 260F);
		if (age >= 1) {
			mark = null;
			return;
		}
		int color = mark.kill ? 0xFF4B3A : new int[] {0xFFFFFF, 0xFFD23F, 0xFF8A3A, 0xFF5AD2}[mark.tier], alpha = (int) (255 * Math.min(1, (1 - age) * 2));
		int near = 4 + Math.round((mark.tier >= 2 || mark.kill ? 5 : 2) * Math.max(0, 1 - age * 4)), length = 3 + mark.tier + (mark.kill ? 2 : 0);
		for (int i = 0; i < length; i++) { // an X with its middle open
			for (int sx = -1; sx <= 1; sx += 2) {
				for (int sy = -1; sy <= 1; sy += 2) {
					int px = x + sx * (near + i), py = y + sy * (near + i), thick = mark.kill || mark.tier == 3 ? 2 : 1;
					graphics.fill(px, py, px + thick, py + thick, alpha << 24 | color);
				}
			}
		}
		if (mark.tier >= 2) { // a headshot has something above it as well
			graphics.fill(x - 1, y - near - length - 3, x + 2, y - near - length, alpha << 24 | color);
		}
	}

	// ---- In the world ----

	static void register() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.level == null || client.player == null || kind != Shots.FOCUS || now <= 0) {
				return;
			}
			Vec3 camera = context.levelState().cameraRenderState.pos;
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true), in = amount(partial);
			List<Vec3[]> quads = new ArrayList<>();
			for (Mob mob : client.level.getEntitiesOfClass(Mob.class, new AABB(camera, camera).inflate(48), mob -> net.sean.dungeonmod.Spell.isTarget(mob) && client.player.hasLineOfSight(mob))) {
				Vec3 moved = mob.getPosition(partial).subtract(mob.position());
				AABB head = Heads.of(mob).move(moved);
				Vec3 middle = head.getCenter(), to = middle.subtract(camera);
				double half = Math.max(head.getXsize(), head.getYsize()) * (0.62 + 0.8 * (1 - in)), thick = 0.012 + to.length() * 0.0011;
				Vec3 way = to.normalize(), side = way.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(way);
				middle = middle.subtract(way.scale(half + 0.15));
				for (int sx = -1; sx <= 1; sx += 2) {
					for (int sy = -1; sy <= 1; sy += 2) {
						Vec3 corner = middle.add(side.scale(half * sx)).add(up.scale(half * sy)), across = side.scale(-sx * half * 0.5), down = up.scale(-sy * half * 0.5);
						quads.add(new Vec3[] {corner, corner.add(across), corner.add(across).add(up.scale(-sy * thick)), corner.add(up.scale(-sy * thick))});
						quads.add(new Vec3[] {corner, corner.add(down), corner.add(down).add(side.scale(-sx * thick)), corner.add(side.scale(-sx * thick))});
					}
				}
			}
			if (quads.isEmpty()) {
				return;
			}
			int color = (int) (225 * in) << 24 | 0xFFB43A;
			PoseStack poses = context.poseStack();
			poses.pushPose();
			poses.translate(-camera.x, -camera.y, -camera.z);
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> quads.forEach(corners -> {
				for (Vec3 corner : corners) {
					buffer.addVertex(pose, (float) corner.x, (float) corner.y, (float) corner.z).setColor(color);
				}
			}));
			poses.popPose();
		});
	}
}
