package net.sean.dungeonmod.client;

import net.minecraft.world.entity.player.Player;
import net.sean.dungeonmod.Motion;
import net.sean.dungeonmod.Shots;
import net.sean.dungeonmod.WeaponType;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How the marksman's weapons are held, aimed, loaded and fired. Nothing here is recorded: it says where the weapon is and where both
 * hands should be on it, and the arms follow. In blocks from between their feet: x to their right, y up, z behind them.
 */
final class Aimed {
	private static final float EYE = 1.728F, ARM = 0.5635F;

	/** One moment: the weapon, its direction, both hands, and how the body goes along with it. */
	private static final class Rig {
		final Vector3f at = new Vector3f(), way = new Vector3f(0, 0, -1), right = new Vector3f(), left = new Vector3f();
		final Vector3f at2 = new Vector3f(), way2 = new Vector3f(0, 0, -1); // the one in the left hand
		float roll, turn, lean, pitch = 1; // degrees; pitch is how much it follows where they look

		Rig mix(Rig to, float t) {
			at.lerp(to.at, t);
			way.lerp(to.way, t);
			right.lerp(to.right, t);
			left.lerp(to.left, t);
			at2.lerp(to.at2, t);
			way2.lerp(to.way2, t);
			roll += (to.roll - roll) * t;
			turn += (to.turn - turn) * t;
			lean += (to.lean - lean) * t;
			pitch += (to.pitch - pitch) * t;
			return this;
		}

		/** Up as seen by the weapon. */
		Vector3f up(Vector3f forward) {
			Vector3f way = new Vector3f(forward).normalize(), up = new Vector3f(0, 1, 0).sub(new Vector3f(way).mul(way.y)).normalize();
			return new Quaternionf().rotationAxis((float) Math.toRadians(roll), way).transform(up);
		}

		/** A spot on the weapon: this far up, forward and to its left. */
		Vector3f on(float up, float ahead, float side) {
			Vector3f y = new Vector3f(way).normalize(), x = up(way), z = new Vector3f(x).cross(y);
			return x.mul(up).add(y.mul(ahead)).add(z.mul(side)).add(at);
		}

		void kick(float back, float raise) {
			at.add(new Vector3f(way).normalize().mul(-back));
			way.normalize().add(0, (float) Math.tan(Math.toRadians(raise)), 0);
		}
	}

	private Aimed() {
	}

	static boolean is(WeaponType type) {
		return switch (type) {
			case LONGBOW, SHORTBOW, CROSSBOW, REPEATER, HANDBOWS, BALLISTA, PISTOL, RIFLE, KNIFE, CHAKRAM, BELLOWS, MORTAR, CHAIN -> true;
			default -> false;
		};
	}

	private static float smooth(float from, float to, float t) {
		float k = Math.max(0, Math.min(1, (t - from) / (to - from)));
		return k * k * (3 - 2 * k);
	}

	/** Up to 1 at the middle and back. */
	private static float hump(float from, float to, float t) {
		return t <= from || t >= to ? 0 : (float) Math.sin((t - from) / (to - from) * Math.PI);
	}

	/** The jolt of a shot, gone by the end. */
	private static float jolt(float part) {
		return part >= 1 ? 0 : (float) Math.exp(-part * 6) * (1 - part);
	}

	/** How far the string of a bow is pulled, from 0 to 1. */
	static float pull(Motion motion, float part) {
		return motion == null ? 0 : switch (motion) {
			case LONGBOW_DRAW -> 1 - (1 - part) * (1 - part);
			case SHORTBOW_SHOT -> smooth(0.45F, 0.95F, part);
			case SHORTBOW_VOLLEY -> part < 0.38F ? smooth(0, 0.3F, part) : 0;
			default -> 0;
		};
	}

	/** Which of its models shows, for weapons with parts that move. */
	static String stage(Player player, WeaponType type, WeaponMotion motion, float aim) {
		Motion playing = motion == null ? null : motion.playing();
		float part = motion == null ? 0 : motion.part(0);
		return switch (type) {
			case LONGBOW, SHORTBOW -> {
				float pull = pull(playing, part);
				yield pull > 0.72F ? "_3" : pull > 0.38F ? "_2" : pull > 0.08F ? "_1" : "_0";
			}
			case CROSSBOW, BALLISTA -> {
				boolean cranking = playing == Motion.CROSSBOW_CRANK || playing == Motion.BALLISTA_CRANK;
				yield cranking ? part >= 0.97F ? type == WeaponType.CROSSBOW && Shots.loaded(player) == 1 ? "_3" : "_2" : part > 0.45F ? "_1" : "_0" : "_0";
			}
			case REPEATER -> playing == Motion.REPEATER_VENT && part < 0.85F || playing == Motion.REPEATER_FIRE && part < 0.5F ? "_1" : "_0";
			case HANDBOWS -> "_0";
			case RIFLE -> playing == Motion.RIFLE_FIRE && part > 0.42F && part < 0.74F ? "_1" : aim > 0.4F ? "_2" : "_0";
			case PISTOL -> playing == Motion.PISTOL_FIRE && part < 0.62F ? "_1" : "_0";
			case BELLOWS -> playing == Motion.BELLOWS_BLAST && part < 0.7F || playing == Motion.BELLOWS_SPRAY && (int) (motion.ticks() / 4) % 2 == 0 ? "_1" : "_0";
			case MORTAR -> playing == Motion.MORTAR_FIRE && part > 0.32F && part < 0.78F ? "_1" : "_0";
			default -> "_0";
		};
	}

	/** Which side of the hand crossbows has just fired. */
	static boolean isFired(Motion playing, float part, boolean left) {
		return playing == Motion.HANDBOWS_FAN ? part < 0.8F : playing == (left ? Motion.HANDBOWS_LEFT : Motion.HANDBOWS_RIGHT) && part < 0.75F;
	}

	/** Whether the thing they throw is in their hand. */
	static boolean isInHand(Player player, WeaponType type, Motion playing, float part) {
		return type == WeaponType.CHAKRAM ? !Shots.isEmptyHanded(player) : type != WeaponType.KNIFE || hasKnife(playing, part, false);
	}

	/** Whether that hand has a knife right now: gone the moment it's thrown, and drawn again while the other hand throws. */
	static boolean hasKnife(Motion playing, float part, boolean left) {
		return playing == Motion.KNIFE_REND ? part > 0.72F : playing == (left ? Motion.KNIFE_LEFT : Motion.KNIFE_THROW) ? part < 0.14F : playing != (left ? Motion.KNIFE_THROW : Motion.KNIFE_LEFT) || part > 0.3F;
	}

	/** Fills in every slot. clock counts up while nothing happens, aim goes from 0 to 1, pitch is where they look in degrees, up is above. */
	static void pose(Player player, WeaponType type, Motion motion, float part, float clock, float aim, float pitch, boolean eyes, float[][] out) {
		Rig rig = switch (type) {
			case LONGBOW, SHORTBOW -> bow(type, motion, part, aim, eyes);
			case CROSSBOW, REPEATER -> crossbow(type, motion, part, clock, eyes);
			case HANDBOWS -> pair(motion, part, eyes);
			case BALLISTA -> ballista(motion, part, clock, eyes);
			case RIFLE -> rifle(motion, part, aim, eyes);
			case PISTOL -> pistol(motion, part, aim, eyes);
			case KNIFE -> knives(motion, part, eyes);
			case CHAKRAM -> thrown(player, type, motion, part, eyes);
			case CHAIN -> flail(motion, part, clock);
			case BELLOWS -> bellows(motion, part, clock, eyes);
			default -> mortar(motion, part, eyes);
		};
		float breath = (float) Math.sin(clock * 0.09F) * (eyes ? 0.004F : 0.008F) * (1 - aim * 0.7F);
		for (Vector3f spot : new Vector3f[] {rig.at, rig.right, rig.left, rig.at2}) {
			spot.y += breath;
		}
		if (!eyes) { // up or down, wherever they're looking
			Quaternionf turn = new Quaternionf().rotationX((float) Math.toRadians(Math.max(-70, Math.min(70, pitch)) * rig.pitch));
			for (Vector3f spot : new Vector3f[] {rig.at, rig.right, rig.left, rig.at2}) {
				turn.transform(spot.sub(0, 1.4F, 0)).add(0, 1.4F, 0);
			}
			turn.transform(rig.way);
			turn.transform(rig.way2);
		}
		Quaternionf body = new Quaternionf().rotationY((float) Math.toRadians(rig.turn)).rotateX((float) Math.toRadians(-rig.lean));
		put(out[Poses.TORSO], new Vector3f(0, 1.5F, 0), body);
		put(out[Poses.HEAD], new Vector3f(0, 1.5F, 0), new Quaternionf());
		put(out[Poses.RIGHT_LEG], new Vector3f(0.11875F, 0.75F, 0), new Quaternionf());
		put(out[Poses.LEFT_LEG], new Vector3f(-0.11875F, 0.75F, 0), new Quaternionf());
		arm(out[Poses.RIGHT_ARM], body.transform(new Vector3f(0.3125F, -0.125F, 0)).add(0, 1.5F, 0), rig.right, 1, eyes);
		arm(out[Poses.LEFT_ARM], body.transform(new Vector3f(-0.3125F, -0.125F, 0)).add(0, 1.5F, 0), rig.left, -1, eyes);
		weapon(out[Poses.RIGHT_ITEM], rig.at, rig.way, rig.up(rig.way));
		weapon(out[Poses.LEFT_ITEM], rig.at2, rig.way2, rig.up(rig.way2));
	}

	private static void put(float[] pose, Vector3f at, Quaternionf q) {
		pose[0] = at.x;
		pose[1] = at.y;
		pose[2] = at.z;
		pose[3] = q.x;
		pose[4] = q.y;
		pose[5] = q.z;
		pose[6] = q.w;
	}

	/** Turns the arm so its hand is right there. There's no elbow, so the shoulder gives a little when that's too close or too far. */
	private static void arm(float[] pose, Vector3f shoulder, Vector3f hand, int side, boolean eyes) {
		Vector3f way = new Vector3f(hand).sub(shoulder);
		float far = way.length(), give = eyes ? 0.7F : 0.24F;
		way.normalize();
		shoulder.add(new Vector3f(way).mul(Math.max(-give, Math.min(give, far - ARM))));
		put(pose, shoulder, new Quaternionf().rotationTo(new Vector3f(0.0625F * side, -0.56F, 0).normalize(), way));
	}

	/** Models point along their own y, with up on their x. */
	private static void weapon(float[] pose, Vector3f at, Vector3f way, Vector3f up) {
		Vector3f y = new Vector3f(way).normalize(), x = new Vector3f(up).normalize();
		put(pose, at, new Quaternionf().setFromUnnormalized(new Matrix3f(x, y, new Vector3f(x).cross(y))));
	}

	// ---- Each kind ----

	private static Rig bow(WeaponType type, Motion motion, float part, float aim, boolean eyes) {
		boolean big = type == WeaponType.LONGBOW;
		Rig rest = new Rig(), up = new Rig();
		if (eyes) {
			rest.at.set(-0.32F, 1.28F, -0.85F);
			rest.way.set(0.15F, 0.1F, -1);
			rest.roll = 32;
			rest.right.set(0.36F, 1.2F, -0.42F);
			up.at.set(-0.17F, 1.5F, -1.14F);
			up.way.set(0.03F, 0.02F, -1);
			up.roll = 14 - 8 * aim;
		} else {
			rest.at.set(-0.34F, 1.02F, -0.4F);
			rest.way.set(0.25F, -0.45F, -0.8F);
			rest.roll = 25;
			rest.right.set(0.4F, 0.88F, -0.12F);
			rest.turn = -12;
			rest.pitch = 0.3F;
			up.at.set(-0.03F, 1.47F, -0.74F);
			up.roll = 8;
			up.turn = -42;
		}
		rest.left.set(rest.at);
		float raised = motion == null ? aim : switch (motion) {
			case LONGBOW_DRAW -> 1;
			case LONGBOW_LOOSE -> 1;
			case SHORTBOW_SHOT -> 1;
			default -> 1;
		};
		if (motion == Motion.SHORTBOW_VOLLEY) { // held flat, so the arrows spread sideways
			up.roll = 72;
		}
		float pull = pull(motion, part), brace = 0.17F, far = brace + pull * (big ? 0.5F : 0.4F);
		Vector3f string = up.on(0, -far, 0);
		up.left.set(up.at);
		up.right.set(string);
		if (motion == Motion.LONGBOW_LOOSE || motion == Motion.SHORTBOW_SHOT || motion == Motion.SHORTBOW_VOLLEY) {
			float open = motion == Motion.LONGBOW_LOOSE ? 1 - smooth(0.5F, 1, part) : motion == Motion.SHORTBOW_SHOT ? hump(0, 0.5F, part + 0.08F) : hump(0.36F, 1, part);
			Vector3f after = eyes ? new Vector3f(0.34F, 1.5F, -0.12F) : new Vector3f(0.34F, 1.52F, 0.18F); // the hand flies back off the string
			up.right.lerp(after, open);
			float hit = motion == Motion.SHORTBOW_VOLLEY ? part < 0.36F ? 0 : jolt((part - 0.36F) / 0.64F) : jolt(part);
			up.at.z -= 0.05F * hit;
			up.left.z -= 0.05F * hit;
			up.roll += 10 * hit;
		}
		return rest.mix(up, raised);
	}

	private static Rig crossbow(WeaponType type, Motion motion, float part, float clock, boolean eyes) {
		Rig rig = new Rig();
		boolean quick = type == WeaponType.REPEATER;
		if (eyes) {
			rig.at.set(0.25F, quick ? 1.33F : 1.41F, quick ? -0.74F : -0.58F);
			rig.way.set(-0.07F, 0.05F, -1);
		} else {
			rig.at.set(0.17F, 1.24F, -0.34F);
			rig.way.set(-0.08F, 0.02F, -1);
			rig.turn = -18;
		}
		float hold = 0.42F;
		if (motion == null) {
			hands(rig, hold);
			return rig;
		}
		switch (motion) {
			case CROSSBOW_CRANK -> {
				boolean set = part >= 0.97F;
				if (set) {
					hands(rig, hold);
				} else {
					rig.at.y -= 0.05F;
					rig.way.y -= 0.1F;
					rig.roll = 10 + 3 * (float) Math.sin(clock * 1.3F);
					hands(rig, hold);
					rig.right.set(rig.on(-0.02F + 0.08F * (float) Math.sin(clock * 1.3F), 0.04F + 0.08F * (float) Math.cos(clock * 1.3F), -0.13F));
				}
			}
			case CROSSBOW_FIRE -> {
				rig.kick(0.16F * jolt(part), 11 * jolt(part));
				hands(rig, hold);
			}
			case CROSSBOW_LOAD -> {
				rig.roll = 18 * hump(0, 1, part);
				hands(rig, hold);
				rig.left.lerp(part < 0.45F ? new Vector3f(-0.3F, 0.9F, 0) : rig.on(0.1F, 0.25F, 0), part < 0.45F ? smooth(0, 0.35F, part) : 1 - smooth(0.75F, 1, part));
			}
			case REPEATER_FIRE -> {
				rig.kick(0.07F * jolt(part), 4 * jolt(part));
				rig.roll = 4 * jolt(part);
				hands(rig, hold);
			}
			case REPEATER_VENT -> { // tipped up until it stops smoking
				float up = smooth(0, 0.18F, part) - smooth(0.78F, 1, part);
				rig.kick(0.04F * up, 34 * up);
				rig.roll = 26 * up;
				hands(rig, hold);
				rig.right.set(rig.on(0.02F, 0.02F + 0.12F * hump(0.35F, 0.75F, part), -0.1F * up));
			}
			default -> hands(rig, hold);
		}
		if (quick && motion == Motion.REPEATER_FIRE) {
			rig.right.set(rig.on(-0.05F + 0.08F * hump(0, 0.9F, part), -0.02F + 0.07F * hump(0, 0.9F, part), 0));
		}
		return rig;
	}

	/** Right hand on the grip, left hand under the front. */
	private static void hands(Rig rig, float ahead) {
		rig.right.set(rig.on(-0.05F, 0, 0));
		rig.left.set(rig.on(-0.06F, ahead, 0.02F));
	}

	private static Rig pair(Motion motion, float part, boolean eyes) {
		Rig rig = new Rig();
		float x = eyes ? 0.31F : 0.27F, y = eyes ? 1.42F : 1.32F, z = eyes ? -0.72F : -0.52F;
		rig.at.set(x, y, z);
		rig.at2.set(-x, y, z);
		rig.way.set(-0.08F, 0.03F, -1);
		rig.way2.set(0.08F, 0.03F, -1);
		if (motion == Motion.HANDBOWS_RIGHT || motion == Motion.HANDBOWS_LEFT) {
			boolean left = motion == Motion.HANDBOWS_LEFT;
			Vector3f at = left ? rig.at2 : rig.at, way = left ? rig.way2 : rig.way, other = left ? rig.at : rig.at2;
			float hit = jolt(part);
			at.add(0, 0.05F * hit, 0.13F * hit);
			way.y += 0.38F * hit;
			other.z -= 0.05F * hump(0, 1, part); // that one is already on its way
			rig.turn = (left ? -7 : 7) * hit;
		} else if (motion == Motion.HANDBOWS_PULL) { // across the chest in an X, and back over the shoulders
			crossed(rig, smooth(0, 0.85F, part), eyes, (float) Math.sin(part * 90) * 0.006F * part);
		} else if (motion == Motion.HANDBOWS_FAN) { // flung wide in one go
			float fling = smooth(0, 0.16F, part), home = smooth(0.62F, 1, part), hit = jolt(part);
			Rig wide = new Rig();
			wide.at.set(eyes ? 0.56F : 0.62F, y + 0.04F + 0.05F * hit, z + 0.1F * hit);
			wide.at2.set(eyes ? -0.56F : -0.62F, y + 0.04F + 0.05F * hit, z + 0.1F * hit);
			wide.way.set(0.42F, 0.06F + 0.25F * hit, -0.85F);
			wide.way2.set(-0.42F, 0.06F + 0.25F * hit, -0.85F);
			wide.lean = 12;
			Rig rest = new Rig().mix(rig, 1);
			crossed(rig, 1, eyes, 0);
			rig.mix(wide, fling).mix(rest, home);
		}
		rig.right.set(rig.at).add(0, -0.04F, 0);
		rig.left.set(rig.at2).add(0, -0.04F, 0);
		return rig;
	}

	/** k is how far across they are. The right one goes over the left. */
	private static void crossed(Rig rig, float k, boolean eyes, float shake) {
		Rig x = new Rig();
		x.at.set(eyes ? -0.17F : -0.2F, (eyes ? 1.56F : 1.5F) + shake, eyes ? -0.6F : -0.36F);
		x.at2.set(eyes ? 0.17F : 0.2F, (eyes ? 1.44F : 1.38F) - shake, eyes ? -0.68F : -0.44F);
		x.way.set(-0.5F, 0.5F, -0.72F);
		x.way2.set(0.5F, 0.5F, -0.72F);
		x.lean = -9;
		rig.mix(x, k);
	}

	private static Rig ballista(Motion motion, float part, float clock, boolean eyes) {
		Rig rig = new Rig();
		if (eyes) {
			rig.at.set(0.36F, 1.2F, -0.72F);
			rig.way.set(-0.1F, 0.12F, -1);
		} else {
			rig.at.set(0.27F, 1.0F, -0.22F);
			rig.way.set(-0.05F, 0.03F, -1);
			rig.turn = -24;
			rig.lean = -3;
		}
		if (motion == Motion.BALLISTA_FIRE) {
			float hit = jolt(part * 0.8F);
			rig.kick(0.34F * hit, 15 * hit);
			rig.lean = eyes ? 0 : -16 * hit;
		}
		rig.right.set(rig.on(-0.04F, 0, 0));
		rig.left.set(eyes ? rig.on(-0.1F, 0.5F, 0.03F) : rig.on(0.17F, 0.42F, 0)); // over the top, like carrying a case. You'd only see your own sleeve
		if (motion == Motion.BALLISTA_CRANK && part < 0.97F) {
			float a = clock * 0.75F;
			rig.right.set(rig.on(0.02F + 0.12F * (float) Math.sin(a), 0.02F + 0.12F * (float) Math.cos(a), -0.17F));
			rig.lean += eyes ? 0 : 5 * (float) Math.sin(a);
			rig.roll = 2.5F * (float) Math.sin(a);
		}
		return rig;
	}

	private static Rig rifle(Motion motion, float part, float aim, boolean eyes) {
		Rig rig = new Rig(), up = new Rig();
		if (eyes) {
			rig.at.set(0.24F, 1.43F, -0.42F);
			rig.way.set(-0.06F, 0.04F, -1);
			up.at.set(0, EYE - 0.205F, -0.34F);
		} else {
			rig.at.set(0.17F, 1.27F, -0.3F);
			rig.way.set(-0.05F, 0.02F, -1);
			rig.turn = -26;
			up.at.set(0.08F, 1.42F, -0.3F);
			up.turn = -34;
			up.lean = 4;
		}
		rig.mix(up, aim);
		if (motion == Motion.RIFLE_FIRE) {
			float hit = jolt(part), work = smooth(0.3F, 0.42F, part) - smooth(0.76F, 0.9F, part);
			rig.kick(0.15F * hit, 9 * hit + 5 * work * (1 - aim));
			rig.roll = -14 * work * (1 - aim * 0.7F);
			hands(rig, 0.48F);
			Vector3f bolt = rig.on(0.07F, 0.1F - 0.15F * hump(0.4F, 0.78F, part), -0.09F); // back, and forward again
			rig.right.lerp(bolt, work);
			return rig;
		}
		hands(rig, 0.48F);
		return rig;
	}

	private static Rig pistol(Motion motion, float part, float aim, boolean eyes) {
		Rig rig = new Rig(), up = new Rig();
		if (eyes) {
			rig.at.set(0.27F, 1.44F, -0.72F);
			rig.way.set(-0.07F, 0.04F, -1);
			rig.left.set(-0.5F, 1, -0.2F);
			up.at.set(0, EYE - 0.105F, -1.02F); // the tip of the front post is right on the crosshair
		} else {
			rig.at.set(0.22F, 1.36F, -0.55F);
			rig.way.set(-0.05F, 0, -1);
			rig.left.set(-0.4F, 0.86F, 0.02F);
			rig.turn = 12;
			up.at.set(0.04F, 1.48F, -0.62F);
		}
		up.left.set(up.at).add(-0.04F, -0.09F, 0.02F);
		rig.mix(up, aim);
		if (motion == Motion.PISTOL_FIRE) {
			float hit = jolt(part);
			rig.kick(0.09F * hit, 26 * hit * (1 - aim * 0.45F));
			rig.at.y += 0.05F * hit;
		}
		rig.right.set(rig.on(-0.05F, -0.01F, 0));
		return rig;
	}

	/**
	 * A knife in each hand. One throws while the other reaches back for the next one, so with the button held down they never stop:
	 * from behind the ear, over and across the body, down to the belt, and up again with a flick.
	 */
	private static Rig knives(Motion motion, float part, boolean eyes) {
		Rig rig = new Rig();
		rig.right.set(eyes ? 0.34F : 0.34F, eyes ? 1.36F : 1.12F, eyes ? -0.64F : -0.42F);
		rig.left.set(eyes ? -0.36F : -0.34F, eyes ? 1.3F : 1.06F, eyes ? -0.6F : -0.36F);
		rig.way.set(-0.25F, 0.5F, -0.8F);
		rig.way2.set(0.25F, 0.45F, -0.8F);
		rig.pitch = eyes ? 1 : 0.6F;
		if (motion == Motion.KNIFE_THROW || motion == Motion.KNIFE_LEFT) {
			int side = motion == Motion.KNIFE_THROW ? 1 : -1;
			Vector3f cocked = eyes ? new Vector3f(0.5F, 1.8F, -0.5F) : new Vector3f(0.44F, 1.74F, 0.06F), out = eyes ? new Vector3f(0.13F, 1.62F, -1.02F) : new Vector3f(0.12F, 1.5F, -0.82F),
					across = eyes ? new Vector3f(-0.1F, 1.3F, -0.78F) : new Vector3f(-0.12F, 1.12F, -0.56F), belt = eyes ? new Vector3f(0.46F, 1.02F, -0.42F) : new Vector3f(0.36F, 0.84F, 0.02F);
			Vector3f thrower = new Vector3f(cocked).lerp(out, smooth(0, 0.17F, part)).lerp(across, smooth(0.17F, 0.42F, part)).lerp(belt, smooth(0.45F, 0.95F, part));
			Vector3f drawer = new Vector3f(belt).lerp(new Vector3f(rig.right).add(0.06F, 0.05F, 0), smooth(0.12F, 0.5F, part)).lerp(cocked, smooth(0.5F, 1, part));
			Vector3f gone = new Vector3f(0.1F, 0.7F, 0.65F).lerp(new Vector3f(-0.05F, 0.05F, -1), smooth(0, 0.15F, part));
			double flick = Math.PI * 2 * smooth(0.3F, 0.75F, part) + 0.6; // the new one spins once around the finger
			Vector3f fresh = new Vector3f(0.1F, (float) Math.sin(flick), (float) -Math.cos(flick)).lerp(new Vector3f(0.1F, 0.7F, 0.65F), smooth(0.72F, 1, part));
			mirror(thrower, side);
			mirror(gone, side);
			mirror(drawer, -side);
			mirror(fresh, -side);
			rig.right.set(side > 0 ? thrower : drawer);
			rig.left.set(side > 0 ? drawer : thrower);
			rig.way.set(side > 0 ? gone : fresh);
			rig.way2.set(side > 0 ? fresh : gone);
			float over = smooth(0, 0.22F, part), settle = smooth(0.4F, 1, part);
			rig.turn = side * (-24 + 52 * over - 4 * settle); // the shoulder goes with it, and winds up for the other one
			rig.lean = -4 + 13 * over - 9 * settle;
			rig.pitch = 1;
		} else if (motion == Motion.KNIFE_REND) { // both hands out, closed, and torn back
			float reach = smooth(0, 0.2F, part) * (1 - smooth(0.24F, 0.4F, part)), tear = smooth(0.24F, 0.4F, part) * (1 - smooth(0.72F, 1, part));
			rig.right.lerp(new Vector3f(0.2F, 1.54F, -0.92F), reach).lerp(new Vector3f(0.56F, 1.46F, 0.02F), tear);
			rig.left.lerp(new Vector3f(-0.2F, 1.54F, -0.92F), reach).lerp(new Vector3f(-0.56F, 1.46F, 0.02F), tear);
			rig.lean = 10 * reach - 13 * tear;
			rig.pitch = 1;
		}
		rig.at.set(rig.right);
		rig.at2.set(rig.left);
		return rig;
	}

	private static void mirror(Vector3f spot, int side) {
		spot.x *= side;
	}

	/** The handle only, and only as your own eyes see it. The chain and the head are drawn by Chains and Props. */
	private static Rig flail(Motion motion, float part, float clock) {
		Rig rig = new Rig();
		rig.at.set(0.36F, 1.3F, -0.68F);
		rig.way.set(-0.2F, 0.85F, -0.5F);
		rig.left.set(-0.55F, 0.95F, -0.3F);
		if (motion == Motion.FLAIL_LASH_RIGHT || motion == Motion.FLAIL_LASH_LEFT) {
			int side = motion == Motion.FLAIL_LASH_RIGHT ? 1 : -1;
			float back = 1 - smooth(0.12F, 0.32F, part), home = smooth(0.55F, 1, part);
			Rig whip = new Rig(), wound = new Rig();
			wound.at.set(side > 0 ? 0.62F : -0.3F, 1.66F, -1.02F);
			wound.way.set(0.35F * side, 0.62F, 0.7F);
			whip.at.set(side > 0 ? 0.08F : 0.3F, 1.5F, -1);
			whip.way.set(-0.12F * side, 0.12F, -1);
			whip.at.y -= 0.12F * smooth(0.3F, 0.55F, part);
			Rig rest = new Rig().mix(rig, 1);
			rig.mix(whip, 1).mix(wound, back).mix(rest, home);
			rig.left.set(-0.5F, 1.1F, -0.4F);
		} else if (motion == Motion.FLAIL_SPIN) { // the wrist draws circles, faster and faster
			float up = smooth(0, 0.25F, part);
			double a = clock * 0.75;
			Rig high = new Rig();
			high.at.set(0.44F + (float) Math.cos(a) * 0.07F, 1.62F, -1.12F + (float) Math.sin(a) * 0.07F);
			high.way.set((float) Math.cos(a) * 0.55F, 0.8F, (float) Math.sin(a) * 0.55F);
			rig.mix(high, up);
			rig.left.lerp(new Vector3f(-0.34F, 1.4F, -0.7F), up);
			return hand(rig, false);
		} else if (motion == Motion.FLAIL_SWEEP_RIGHT || motion == Motion.FLAIL_SWEEP_LEFT) { // both hands, all the way across
			int side = motion == Motion.FLAIL_SWEEP_RIGHT ? 1 : -1;
			float over = smooth(0.02F, 0.5F, part), home = smooth(0.68F, 1, part);
			double angle = Math.toRadians((62 - 124 * over) * side);
			Rig sweep = new Rig();
			sweep.at.set((float) Math.sin(angle) * 0.62F, 1.52F - 0.12F * hump(0, 0.6F, part), (float) -Math.cos(angle) * 0.5F - 0.42F);
			sweep.way.set((float) Math.sin(angle), 0.12F, (float) -Math.cos(angle));
			Rig rest = new Rig().mix(rig, 1);
			rig.mix(sweep, 1).mix(rest, home);
			return hand(rig, home < 0.5F);
		}
		return hand(rig, false);
	}

	private static Rig hand(Rig rig, boolean both) {
		rig.right.set(rig.on(-0.01F, 0.02F, 0));
		if (both) {
			rig.left.set(rig.on(-0.01F, -0.12F, 0));
		}
		return rig;
	}

	private static Rig thrown(Player player, WeaponType type, Motion motion, float part, boolean eyes) {
		Rig rig = new Rig();
		boolean disc = type == WeaponType.CHAKRAM;
		rig.right.set(eyes ? 0.34F : 0.36F, eyes ? 1.34F : 1.08F, eyes ? -0.62F : -0.4F);
		rig.left.set(eyes ? -0.45F : -0.36F, eyes ? 1.1F : 0.98F, eyes ? -0.45F : -0.3F);
		rig.way.set(disc ? -0.35F : -0.15F, disc ? 0.1F : 0.55F, -0.8F);
		rig.roll = disc ? 78 : 0;
		rig.turn = -8;
		rig.pitch = eyes ? 1 : 0.6F;
		if (motion == Motion.DISC_THROW) {
			// It has already left, so this starts with the arm out and ends with the next one ready.
			float out = 1 - smooth(0.35F, 0.95F, part), over = smooth(0, 0.3F, part);
			Vector3f end = disc ? new Vector3f(0.42F, 1.42F, -0.62F) : new Vector3f(0.02F, 1.34F - 0.22F * over, -0.78F);
			if (disc) {
				end.lerp(new Vector3f(0.62F, 1.4F, -0.2F), over);
			}
			rig.right.lerp(end, out);
			rig.turn = (disc ? -28 + 62 * over : 26 - 10 * over) * out - 8 * (1 - out);
			rig.lean = 9 * out;
			rig.pitch = 1;
		} else if (motion == Motion.DISC_CATCH) {
			rig.right.lerp(new Vector3f(0.24F, 1.52F, -0.7F), 1 - smooth(0.1F, 0.9F, part));
			rig.turn = -14 * (1 - part);
		} else if (disc && Shots.isEmptyHanded(player)) { // hand open, ready to catch it
			rig.right.set(eyes ? 0.38F : 0.38F, eyes ? 1.4F : 1.26F, eyes ? -0.66F : -0.5F);
		}
		rig.at.set(rig.right);
		return rig;
	}

	private static Rig bellows(Motion motion, float part, float clock, boolean eyes) {
		Rig rig = new Rig();
		if (eyes) {
			rig.at.set(0.34F, 1.24F, -0.8F);
			rig.way.set(-0.12F, 0.1F, -1);
		} else {
			rig.at.set(0.22F, 1.06F, -0.3F);
			rig.way.set(-0.05F, 0.04F, -1);
			rig.turn = -16;
		}
		float squeeze = motion == Motion.BELLOWS_SPRAY ? 0.5F + 0.5F * (float) Math.cos(clock * Math.PI / 4) : motion == Motion.BELLOWS_BLAST ? smooth(0.05F, 0.3F, part) - smooth(0.7F, 1, part) : 0;
		if (motion == Motion.BELLOWS_SPRAY) {
			rig.at.add((float) Math.sin(clock * 2.7F) * 0.006F, (float) Math.sin(clock * 3.3F) * 0.006F, 0);
		} else if (motion == Motion.BELLOWS_BLAST) {
			float hit = part < 0.28F ? 0 : jolt((part - 0.28F) / 0.72F), wind = hump(0, 0.3F, part);
			rig.at.z += 0.12F * wind;
			rig.kick(0.2F * hit, 8 * hit);
			rig.lean = eyes ? 0 : 6 * wind - 12 * hit;
		}
		rig.right.set(rig.on(-0.04F, 0, 0));
		rig.left.set(eyes ? rig.on(0.1F - 0.05F * squeeze, 0.05F, 0.18F) : rig.on(0.25F - 0.1F * squeeze, 0.2F, 0.02F)); // on the upper board
		return rig;
	}

	private static Rig mortar(Motion motion, float part, boolean eyes) {
		Rig rig = new Rig();
		if (eyes) {
			rig.at.set(0.32F, 1.28F, -0.6F);
			rig.way.set(-0.08F, 0.12F, -1);
		} else {
			rig.at.set(0.24F, 1.08F, -0.28F);
			rig.way.set(-0.05F, 0.12F, -1);
			rig.turn = -20;
		}
		float ahead = 0.36F;
		if (motion == Motion.MORTAR_FIRE) {
			float hit = jolt(part), open = smooth(0.28F, 0.4F, part) - smooth(0.74F, 0.88F, part);
			rig.kick(0.26F * hit, 20 * hit - 16 * open);
			rig.roll = 12 * open;
			rig.lean = eyes ? 0 : -12 * hit;
			hands(rig, ahead);
			rig.left.lerp(part < 0.5F ? new Vector3f(-0.28F, 0.92F, -0.05F) : rig.on(0.12F, 0.12F, 0), open); // a new one from the belt
			return rig;
		}
		hands(rig, ahead);
		return rig;
	}
}
