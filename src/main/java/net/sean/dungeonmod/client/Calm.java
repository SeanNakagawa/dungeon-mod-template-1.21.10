package net.sean.dungeonmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Keeps the camera on one spot while they dash all around it. It glides there and back, never jumps, and you can still look around. */
public final class Calm {
	private static final double NORMAL = 4;
	private static Vec3 target, before = Vec3.ZERO, now = Vec3.ZERO;
	private static double far = NORMAL, farBefore = NORMAL, farGoal = NORMAL;
	private static boolean on;
	private static int leaving;

	private Calm() {
	}

	static void set(Minecraft client, String text) {
		if (client.player == null) {
			return;
		}
		if (text.isEmpty()) {
			if (target != null) {
				target = null;
				farGoal = NORMAL;
				leaving = 0;
			}
			return;
		}
		String[] parts = text.split(" ");
		target = new Vec3(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
		farGoal = Double.parseDouble(parts[3]);
		if (!on) {
			before = now = client.player.getEyePosition();
			far = farBefore = NORMAL;
			on = true;
		}
	}

	static void stop() {
		on = false;
		target = null;
	}

	static void tick(Minecraft client) {
		if (!on || client.player == null) {
			return;
		}
		before = now;
		farBefore = far;
		far += (farGoal - far) * 0.2;
		if (target != null) {
			now = now.lerp(target, 0.35);
			return;
		}
		leaving++;
		now = now.lerp(client.player.getEyePosition(), Math.min(1, 0.25 + leaving * 0.08));
		if (leaving > 9) {
			stop();
		}
	}

	public static boolean isOn() {
		return on && !Minecraft.getInstance().options.getCameraType().isFirstPerson();
	}

	/** How far behind the spot it is right now. */
	public static float away(float partial) {
		return (float) (farBefore + (far - farBefore) * partial) * GuardView.away(partial);
	}

	public static Vec3 camera(Entity entity, float yaw, float pitch, float partial) {
		Vec3 pivot = before.lerp(now, partial);
		if (target == null) { // the last bit of the way is on the player exactly
			pivot = pivot.lerp(entity.getEyePosition(partial), Math.min(1, (leaving + partial) / 9));
		}
		double y = Math.toRadians(yaw), x = Math.toRadians(pitch);
		Vec3 back = new Vec3(Math.sin(y) * Math.cos(x), Math.sin(x), -Math.cos(y) * Math.cos(x)).scale(away(partial));
		HitResult wall = entity.level().clip(new ClipContext(pivot, pivot.add(back), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
		return wall.getType() == HitResult.Type.MISS ? pivot.add(back) : wall.getLocation().lerp(pivot, 0.06);
	}
}
