package net.sean.dungeonmod.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Net;
import net.sean.dungeonmod.Slot;

/** When a weapon moves you instead of your legs: the lance charge, standing still for a finisher, the grapple, the throw and the axe's pull. The server says when, your own game does the moving. */
public final class Ride {
	private enum Mode { NONE, LANCE, HOLD, SLING, FLY, SLAM, PULL, PATH, BULLDOZE, ROOT, HOVER }

	/** Which way the camera looks during the throw, tick by tick, compared to where it started. */
	private static final float[] AROUND = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2.6F, 11.9F, 25.7F, 42, 58.3F, 72.7F, 87.7F, 104.2F, 120.9F, 136.4F, 149.5F, 158.7F, 164.6F, 169.9F, 174.4F, 177.7F, 179.7F, 180};
	private static final double GRAVITY = 0.0325;

	private static Mode mode = Mode.NONE;
	private static boolean jumped, after;
	private static int time, until, stuck;
	private static float yaw, turning, turn, begin;
	private static double speed, fast;
	private static int ramp;
	private static final java.util.List<Vec3> path = new java.util.ArrayList<>();
	private static Vec3 spot = Vec3.ZERO, flight = Vec3.ZERO, last = Vec3.ZERO;

	private Ride() {
	}

	/** Whether the keys for walking and jumping do nothing. */
	public static boolean holdsFeet() {
		return mode != Mode.NONE && mode != Mode.FLY;
	}

	/** Whether the mouse does nothing. */
	public static boolean holdsHead() {
		return mode == Mode.LANCE || mode == Mode.HOLD || mode == Mode.SLAM || mode == Mode.BULLDOZE;
	}

	/** Velocity Vault has its own jump, which the server does. True while it's waiting for one. */
	public static boolean takesJump() {
		net.minecraft.client.KeyMapping key = Minecraft.getInstance().options.keyJump;
		boolean down = key.isDown();
		while (key.consumeClick()) { // nothing else asks for these, and a quick tap can be over before this looks
			down = true;
		}
		boolean on = ClientState.get(Net.Field.STORED) > 0;
		if (on && down && !jumped) {
			ClientPlayNetworking.send(new Net.Act("vault", ""));
		}
		boolean held = down && jumped && !on && after; // still the same press as the one that went off
		after = on || held;
		jumped = down;
		return on || held;
	}

	/** Hanging in the air, free to look for a place to land. */
	public static boolean isHovering() {
		return mode == Mode.HOVER;
	}

	/** Where they went up from. */
	static Vec3 below() {
		return last;
	}

	/** How hard they're turning while they bulldoze, from -1 to 1. */
	static float leaning() {
		return mode == Mode.BULLDOZE && turn > 0 ? turning / turn : 0;
	}

	/** For testing. */
	public static String doing() {
		return mode.name();
	}

	static void stop() {
		mode = Mode.NONE;
	}

	static void start(LocalPlayer player, String text) {
		if (player == null) {
			return;
		}
		String[] parts = text.split(" ");
		time = stuck = 0;
		last = player.position();
		yaw = begin = player.getYRot();
		switch (parts[0]) {
			case "lance" -> {
				mode = Mode.LANCE;
				speed = Double.parseDouble(parts[1]);
				turn = Float.parseFloat(parts[2]);
				turning = 0;
			}
			case "bulldoze" -> { // speed at first, at the end and how long it takes to get there, and the most it turns each tick
				mode = Mode.BULLDOZE;
				speed = Double.parseDouble(parts[1]);
				fast = Double.parseDouble(parts[2]);
				ramp = Math.max(1, Integer.parseInt(parts[3]));
				turn = Float.parseFloat(parts[4]);
				turning = 0;
			}
			case "root" -> { // like hold, but they can look around
				mode = Mode.ROOT;
				until = Integer.parseInt(parts[1]);
				player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
			}
			case "hold" -> {
				mode = Mode.HOLD;
				until = Integer.parseInt(parts[1]);
				player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
			}
			case "slow" -> {
				mode = Mode.NONE;
				player.setDeltaMovement(player.getDeltaMovement().multiply(0.5, 1, 0.5));
			}
			case "sling" -> {
				mode = Mode.SLING;
				spot = new Vec3(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
			}
			case "pull" -> { // an even slide, this far in this many ticks
				mode = Mode.PULL;
				until = Math.max(1, Integer.parseInt(parts[3]));
				flight = new Vec3(Double.parseDouble(parts[1]) / until, 0, Double.parseDouble(parts[2]) / until);
			}
			case "path" -> { // where to be after each tick, one after the other
				mode = Mode.PATH;
				path.clear();
				for (int i = 1; i + 2 < parts.length; i += 3) {
					path.add(new Vec3(Double.parseDouble(parts[i]), Double.parseDouble(parts[i + 1]), Double.parseDouble(parts[i + 2])));
				}
				player.setDeltaMovement(path.isEmpty() ? Vec3.ZERO : path.getFirst().subtract(player.position()));
			}
			case "hover" -> { // where to, how long it takes to get there and how long to stay
				mode = Mode.HOVER;
				spot = new Vec3(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
				ramp = Math.max(1, Integer.parseInt(parts[4]));
				until = Integer.parseInt(parts[5]);
				player.setDeltaMovement(spot.subtract(last).scale(1.7 / ramp));
			}
			case "stop" -> {
				mode = Mode.NONE;
				player.setDeltaMovement(Vec3.ZERO);
			}
			case "slam" -> {
				mode = Mode.SLAM;
				yaw = begin + Mth.wrapDegrees(Float.parseFloat(parts[1]) - begin);
				flight = new Vec3(Double.parseDouble(parts[2]) / 7, 0, Double.parseDouble(parts[3]) / 7);
			}
			default -> {
				if (mode == Mode.LANCE) {
					player.setDeltaMovement(player.getDeltaMovement().multiply(0.3, 1, 0.3));
				}
				mode = Mode.NONE;
			}
		}
	}

	private static void face(LocalPlayer player, float yaw) {
		player.setYRot(yaw);
		player.setYHeadRot(yaw);
		player.yBodyRot = yaw;
	}

	private static Vec3 ahead(float yaw) {
		double a = Math.toRadians(yaw);
		return new Vec3(-Math.sin(a), 0, Math.cos(a));
	}

	private static void unhook(String how) {
		ClientPlayNetworking.send(new Net.Act("unhook", how));
	}

	static void tick(Minecraft client, LocalPlayer player) {
		if (mode == Mode.NONE) {
			return;
		}
		if (!player.isAlive() || player.isSpectator()) {
			mode = Mode.NONE;
			return;
		}
		time++;
		Vec3 moving = player.getDeltaMovement(), at = player.position();
		switch (mode) {
			case LANCE -> {
				float steer = (client.options.keyRight.isDown() ? 1 : 0) - (client.options.keyLeft.isDown() ? 1 : 0);
				turning += (steer * turn - turning) * 0.18F;
				yaw += turning;
				face(player, yaw);
				player.setXRot(player.getXRot() + (12 - player.getXRot()) * 0.15F);
				Vec3 way = ahead(yaw).scale(speed * Math.min(1, 0.3 + time * 0.11));
				player.setDeltaMovement(way.x, Math.min(0, moving.y), way.z);
				if (time > 200) {
					mode = Mode.NONE;
				}
			}
			case BULLDOZE -> {
				float steer = (client.options.keyRight.isDown() ? 1 : 0) - (client.options.keyLeft.isDown() ? 1 : 0);
				turning += (steer * turn - turning) * 0.3F;
				yaw += turning;
				face(player, yaw);
				player.setXRot(player.getXRot() + (10 - player.getXRot()) * 0.15F);
				boolean drop = player.onGround() && net.sean.dungeonmod.Vanguard.isDrop(player, ahead(yaw)); // the server stops them too, but a moment later
				Vec3 way = ahead(yaw).scale(drop ? 0 : speed + (fast - speed) * Math.min(1, time / (double) ramp));
				player.setDeltaMovement(way.x, Math.min(0, moving.y), way.z);
				if (time > 100) {
					mode = Mode.NONE;
				}
			}
			case ROOT -> {
				player.setDeltaMovement(0, Math.min(0, moving.y), 0);
				if (time >= until) {
					mode = Mode.NONE;
				}
			}
			case HOVER -> { // fast at first and slower toward the top
				double t = Math.min(1, (time + 1) / (double) ramp);
				player.setDeltaMovement(last.lerp(spot, 1 - (1 - t) * (1 - t)).subtract(at));
				if (time >= until) {
					mode = Mode.NONE;
				}
			}
			case HOLD -> {
				face(player, begin);
				player.setDeltaMovement(0, Math.min(0, moving.y), 0);
				if (time >= until) {
					mode = Mode.NONE;
				}
			}
			case SLING -> {
				Vec3 to = spot.subtract(at.add(0, 1, 0));
				Vec3 way = to.normalize();
				stuck = time > 4 && at.distanceTo(last) < 0.12 ? stuck + 1 : 0;
				if (!DungeonModClient.KEYS.get(Slot.ABILITY_1).isDown()) {
					if (time <= 4) { // changed their mind
						player.setDeltaMovement(way.scale(0.2));
						mode = Mode.NONE;
						unhook("cancel");
					} else {
						launch(player, way);
					}
				} else if (to.length() < 1.6 || stuck > 2 || time > 60) { // all the way in, with a hop at the end
					player.setDeltaMovement(way.x * 0.22, 0.44, way.z * 0.22);
					mode = Mode.NONE;
					unhook("end");
				} else {
					player.setDeltaMovement(way.scale(Math.min(Math.min(1.05, 0.2 + time * 0.12), to.length() * 0.6)));
				}
				last = at;
			}
			case FLY -> {
				if (time > 2 && (player.onGround() || player.isInWater()) || time > 80) {
					mode = Mode.NONE;
					return;
				}
				boolean blocked = player.horizontalCollision;
				flight = new Vec3(blocked ? flight.x * 0.3 : flight.x, player.verticalCollision && flight.y > 0 ? 0 : flight.y - GRAVITY, blocked ? flight.z * 0.3 : flight.z);
				player.setDeltaMovement(flight);
			}
			case SLAM -> {
				int i = Math.min(time, AROUND.length - 1);
				face(player, time < 7 ? begin + (yaw - begin) * Mth.sin(time / 7F * Mth.PI / 2) : yaw + AROUND[i]);
				Vec3 step = time <= 7 ? flight : Vec3.ZERO;
				player.setDeltaMovement(step.x, Math.min(0, moving.y), step.z);
				if (time >= 47) {
					mode = Mode.NONE;
				}
			}
			case PATH -> {
				if (time >= path.size()) {
					player.setDeltaMovement(moving.multiply(0.1, 0, 0.1));
					mode = Mode.NONE;
				} else {
					player.setDeltaMovement(path.get(time).subtract(at));
				}
			}
			case PULL -> {
				if (time > until) {
					player.setDeltaMovement(0, Math.min(0, moving.y), 0);
					mode = Mode.NONE;
				} else {
					player.setDeltaMovement(flight.x, Math.min(0, moving.y), flight.z);
				}
			}
			default -> {
			}
		}
	}

	/** Off the rope and toward wherever they're looking, but no more than 60 degrees away from it. */
	private static void launch(LocalPlayer player, Vec3 rope) {
		Vec3 look = player.getLookAngle();
		double angle = Math.acos(Mth.clamp(look.dot(rope), -1, 1)), most = Math.toRadians(60);
		if (angle > most) {
			double t = most / angle, sin = Math.sin(angle);
			look = sin < 0.01 ? rope : rope.scale(Math.sin((1 - t) * angle) / sin).add(look.scale(Math.sin(t * angle) / sin)).normalize();
		}
		flight = look.scale(0.76).add(0, 0.16 * (1 - Math.max(0, look.y)), 0);
		player.setDeltaMovement(flight);
		mode = Mode.FLY;
		time = 0;
		unhook("launch");
	}
}
