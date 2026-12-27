package net.sean.dungeonmod.client;

import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Downed;
import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Gear;
import net.sean.dungeonmod.Motion;
import net.sean.dungeonmod.WeaponType;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Poses the player and the weapon together, for the weapons modeled in 3D: how they stand with it, and every Motion on top of that.
 * The same blocks as always, no extra joints. The first person view shows the same arms and weapon.
 */
public final class WeaponMotion implements IAnimation {
	static final Identifier LAYER = DungeonMod.id("weapon");
	/** The game draws players at 15/16 of a block for every 16 pixels. */
	static final float SHRINK = 0.9375F;
	private static final float EYES = 1.62F / SHRINK;
	private static final FirstPersonConfiguration SHOW = new FirstPersonConfiguration(true, true, true, true), HIDE = new FirstPersonConfiguration(false, false, false, false);
	private static final float[][] INITIAL = {{0, 0, 0}, {0, 0, 0}, {-5, 2, 0}, {5, 2, 0}, {-1.9F, 12, 0}, {1.9F, 12, 0}};
	/** What the game does to every item before it's drawn in a hand. */
	private static final Quaternionf IN_HAND = new Quaternionf().rotationX((float) -Math.PI / 2).rotateY((float) Math.PI);

	private final Object owner;
	private Motion playing;
	private float time, length = 1; // in ticks
	private boolean up; // the hammer stopped in front of them after the first swing
	private float[][] from = Poses.blank(), fromEyes = Poses.blank();
	private float age, fade; // ticks since this began, and how long it takes to get there from the last pose
	private int idle; // for poses that breathe
	private WeaponType last;
	private boolean busy; // the other animations have the body right now

	private float aimBefore, aimNow; // from 0 to 1

	private float[][] now = Poses.blank();
	private float partial;
	private boolean eyes;

	WeaponMotion(Object owner) {
		this.owner = owner;
	}

	static WeaponMotion of(Player player) {
		return player instanceof AbstractClientPlayer client && PlayerAnimationAccess.getPlayerAnimationLayer(client, LAYER) instanceof WeaponMotion motion ? motion : null;
	}

	private Player player() {
		return owner instanceof Player player ? player : null;
	}

	/** The weapon in their hand, if it's one of these. */
	static WeaponType weapon(Player player) {
		WeaponType type = Gear.isFighting(player) ? Gear.held(player).type() : null;
		return type != null && (type == WeaponType.HAMMER || type == WeaponType.SPEAR || type == WeaponType.HOOKS || Aimed.is(type)) ? type : null;
	}

	private Motion stance(WeaponType type) {
		return type == WeaponType.HAMMER ? up ? Motion.HAMMER_HELD : Motion.HAMMER_DRAG : type == WeaponType.SPEAR ? Motion.SPEAR_POINT : Motion.HOOK_STANCE;
	}

	// ---- What to play ----

	void play(Motion motion, float ticks, float start) {
		begin(motion.ordinal() >= Motion.LONGBOW_DRAW.ordinal() ? motion.lasts() ? 3 : 1 : motion == Motion.HOOK_ORBIT || motion.lasts() ? 2.5F : 2);
		playing = motion;
		length = Math.max(1, ticks);
		time = start;
		if (motion.name().startsWith("HAMMER")) {
			up = motion == Motion.HAMMER_LEFT;
		}
	}

	void stop() {
		if (playing != null) {
			begin(4);
			playing = null;
		}
	}

	private void begin(float fade) {
		float[][] a = Poses.blank(), b = Poses.blank();
		pose(0, false, a);
		pose(0, true, b);
		from = a;
		fromEyes = b;
		age = 0;
		this.fade = fade;
	}

	/** How far up the sights are. */
	float aim(float partial) {
		float t = aimBefore + (aimNow - aimBefore) * partial;
		return t * t * (3 - 2 * t);
	}

	float ticks() {
		return time;
	}

	Motion playing() {
		return playing;
	}

	/** How far through it they are, from 0 to 1. */
	float part(float partial) {
		return Math.min(1, (time + partial) / length);
	}

	/** Every tick, for everyone nearby. */
	void tick(boolean busy) {
		Player player = player();
		this.busy = busy;
		if (player == null) {
			return;
		}
		WeaponType type = weapon(player);
		if (type != last) { // something else came out
			last = type;
			playing = null;
			up = false;
			fade = 0;
		}
		aimBefore = aimNow;
		aimNow = Math.max(0, Math.min(1, aimNow + (type != null && net.sean.dungeonmod.Shots.aiming(player) != 0 ? 0.25F : -0.25F)));
		if (type == null) {
			return;
		}
		idle++;
		age++;
		if (playing == null) {
			return;
		}
		time++;
		if (time >= length && !playing.lasts()) {
			if (playing == Motion.HOOK_ORBIT || playing == Motion.HOOK_ORBIT_ON) { // around again
				time -= length;
				length = Motion.HOOK_ORBIT_ON.ticks;
				playing = Motion.HOOK_ORBIT_ON;
			} else {
				time = length;
				Motion done = playing;
				begin(4);
				playing = null;
				if (done == Motion.HAMMER_LEFT || done == Motion.HAMMER_RIGHT || done == Motion.HAMMER_RETURN) {
					fade = 1; // it ends right where the stance begins
				}
			}
		}
	}

	private void pose(float partial, boolean eyes, float[][] out) {
		Player player = player();
		WeaponType type = player == null ? null : weapon(player);
		if (type == null) {
			return;
		}
		if (Aimed.is(type)) {
			Aimed.pose(player, type, playing, playing == null ? 0 : part(partial), idle + partial, aim(partial), -player.getViewXRot(partial), eyes, out);
			blend(partial, eyes, out);
			return;
		}
		Motion motion = playing == null ? stance(type) : playing;
		Poses.Clip clip = Poses.get(motion);
		if (clip == null) {
			return;
		}
		float part = playing == null ? (idle + partial) % motion.ticks / motion.ticks : playing == Motion.HOOK_ORBIT_ON ? (time + partial) / length % 1 : part(partial);
		clip.sample(part, eyes, out);
		if (motion == Motion.SPEAR_JAB && !eyes) { // up or down, wherever they're aiming
			tilt(out, (float) Math.toRadians(-player.getViewXRot(partial)) * (float) Math.sin(Math.min(1, part * 1.6F) * Math.PI));
		}
		blend(partial, eyes, out);
		Swings.Sash sash = Swings.sash(player);
		if (sash != null) {
			fling(player, sash, partial, eyes, out);
		}
	}

	/** From whatever they did last. */
	private void blend(float partial, boolean eyes, float[][] out) {
		float k = fade <= 0 ? 1 : Math.min(1, (age + partial) / fade);
		if (k < 1) {
			k = k * k * (3 - 2 * k);
			float[][] before = eyes ? fromEyes : from;
			for (int slot = 0; slot < Poses.HELD; slot++) {
				Poses.mix(before[slot], out[slot], k, out[slot]);
			}
		}
	}

	private static void tilt(float[][] out, float angle) {
		Quaternionf turn = new Quaternionf().rotationX(angle);
		for (int slot : new int[] {Poses.RIGHT_ARM, Poses.LEFT_ARM, Poses.RIGHT_ITEM, Poses.LEFT_ITEM}) {
			Vector3f at = turn.transform(new Vector3f(out[slot][0], out[slot][1] - 1.35F, out[slot][2]));
			Quaternionf q = new Quaternionf(turn).mul(Poses.turn(out[slot]));
			set(out[slot], at.add(0, 1.35F, 0), q);
		}
	}

	private static void set(float[] pose, Vector3f at, Quaternionf q) {
		pose[0] = at.x;
		pose[1] = at.y;
		pose[2] = at.z;
		pose[3] = q.x;
		pose[4] = q.y;
		pose[5] = q.z;
		pose[6] = q.w;
	}

	/** Both swords are out on the sash, one hooked to the other, on their way to the wall or in it. */
	private void fling(Player player, Swings.Sash sash, float partial, boolean eyes, float[][] out) {
		Vector3f hand = hand(out, Poses.RIGHT_ARM), to = local(player, sash.at(), partial, eyes).sub(hand);
		float far = to.length() * sash.out(partial);
		if (far < 0.4F) {
			return;
		}
		Vector3f way = to.normalize(), up = new Vector3f(0, 1, 0).sub(new Vector3f(way).mul(way.y));
		if (up.lengthSquared() < 0.001F) {
			up.set(1, 0, 0);
		}
		up.normalize();
		float each = Math.min(1.22F, far / 2);
		Quaternionf turned = new Quaternionf().setFromUnnormalized(new org.joml.Matrix3f(up, way, new Vector3f(up).cross(way)));
		Vector3f down = new Vector3f(up).negate();
		set(out[Poses.RIGHT_ITEM], new Vector3f(way).mul(far - each).add(hand), turned);
		set(out[Poses.LEFT_ITEM], new Vector3f(way).mul(far - 2 * each).add(hand), new Quaternionf().setFromUnnormalized(new org.joml.Matrix3f(down, way, new Vector3f(down).cross(way))));
	}

	/** Where the hand is, at the end of that arm. */
	static Vector3f hand(float[][] pose, int arm) {
		return Poses.turn(pose[arm]).transform(new Vector3f(arm == Poses.RIGHT_ARM ? 0.0625F : -0.0625F, -0.56F, 0)).add(pose[arm][0], pose[arm][1], pose[arm][2]);
	}

	/** The pose at this moment. Always a new one, so it can be kept. */
	float[][] at(float partial, boolean eyes) {
		float[][] out = Poses.blank();
		pose(partial, eyes, out);
		return out;
	}

	// ---- Between the pose and the world ----

	static Vec3 world(Player player, Vector3f spot, float partial, boolean eyes) {
		Vector3f v = new Vector3f(spot);
		if (eyes) {
			v.sub(0, EYES, 0).rotateX((float) Math.toRadians(-player.getViewXRot(partial))).add(0, EYES, 0);
		}
		v.mul(SHRINK);
		double yaw = Math.toRadians(facing(player, partial, eyes)), sin = Math.sin(yaw), cos = Math.cos(yaw);
		return player.getPosition(partial).add(-cos * v.x + sin * v.z, v.y, -sin * v.x - cos * v.z);
	}

	static Vector3f local(Player player, Vec3 spot, float partial, boolean eyes) {
		Vec3 to = spot.subtract(player.getPosition(partial));
		double yaw = Math.toRadians(facing(player, partial, eyes)), sin = Math.sin(yaw), cos = Math.cos(yaw);
		Vector3f v = new Vector3f((float) (-cos * to.x - sin * to.z), (float) to.y, (float) (sin * to.x - cos * to.z)).div(SHRINK);
		if (eyes) {
			v.sub(0, EYES, 0).rotateX((float) Math.toRadians(player.getViewXRot(partial))).add(0, EYES, 0);
		}
		return v;
	}

	static float facing(Player player, float partial, boolean eyes) {
		return eyes ? player.getViewYRot(partial) : Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
	}

	// ---- For the animation library ----

	@Override
	public boolean isActive() {
		Player player = player();
		return player != null && weapon(player) != null && !Downed.is(player) && !player.isPassenger() && (player.getPose() == Pose.STANDING || player.getPose() == Pose.CROUCHING);
	}

	@Override
	public void setupAnim(AnimationData state) {
		partial = state.getPartialTick();
		eyes = state.isFirstPersonPass();
		now = at(partial, eyes);
	}

	@Override
	public void get3DTransform(@NotNull PlayerAnimBone bone) {
		int slot = switch (bone.getName()) {
			case "torso" -> Poses.TORSO;
			case "head" -> Poses.HEAD;
			case "right_arm" -> Poses.RIGHT_ARM;
			case "left_arm" -> Poses.LEFT_ARM;
			case "right_leg" -> Poses.RIGHT_LEG;
			case "left_leg" -> Poses.LEFT_LEG;
			case "right_item" -> Poses.RIGHT_ITEM;
			case "left_item" -> Poses.LEFT_ITEM;
			default -> -1;
		};
		if (slot < 0) {
			return;
		}
		boolean flail = last == WeaponType.CHAIN;
		if (flail && !eyes) {
			return; // from outside it stays with the moves everyone already sees
		}
		if (slot >= Poses.RIGHT_ITEM) {
			item(bone, now[slot], now[slot - 4], slot == Poses.RIGHT_ITEM ? 1 : -1, INITIAL[slot - 4]);
			return;
		}
		if (busy && !flail) {
			return;
		}
		float[] pose = now[slot], initial = INITIAL[slot];
		// The model hangs upside down: x and y are the other way around.
		bone.position.x += -pose[0] * 16 - initial[0];
		bone.position.y -= 24 - pose[1] * 16 - initial[1];
		bone.position.z += pose[2] * 16 - initial[2];
		Quaternionf turned = new Quaternionf(-pose[3], -pose[4], pose[5], pose[6]);
		Poses.Clip clip = last != null && Aimed.is(last) ? null : Poses.get(playing == null ? stance(last == null ? WeaponType.HOOKS : last) : playing);
		float own = 1;
		if (slot == Poses.HEAD) {
			own = clip != null && clip.head ? 1 : 0;
		} else if (slot >= Poses.RIGHT_LEG) {
			own = clip == null || !clip.legs ? 0 : clip.head ? 1 : 1 - Mth.clamp(player().walkAnimation.speed(partial) * 3, 0, 1); // running legs keep running
		}
		if (own < 1) {
			Quaternionf plain = new Quaternionf().rotationZYX(bone.rotation.z, bone.rotation.y, bone.rotation.x);
			turned = plain.slerp(turned, own);
		}
		Vector3f angles = turned.getEulerAnglesZYX(new Vector3f());
		bone.rotation.set(angles.x, angles.y, angles.z);
		if (eyes && (slot == Poses.RIGHT_ARM || slot == Poses.LEFT_ARM)) {
			bone.scale.set(0.7F, 1, 0.7F); // or they'd fill the screen
		}
	}

	/** Items hang off an arm, so this works out what puts one exactly where the pose has it. */
	private static void item(PlayerAnimBone bone, float[] item, float[] arm, int side, float[] initial) {
		Quaternionf back = new Quaternionf(-arm[3], -arm[4], arm[5], arm[6]).invert();
		Vector3f at = back.transform(new Vector3f(-item[0] + arm[0], -item[1] + arm[1], item[2] - arm[2])).sub(IN_HAND.transform(new Vector3f(side / 16F, 2 / 16F, -10 / 16F)));
		bone.position.set(at.x * 16, -at.y * 16, at.z * 16);
		Quaternionf turned = new Quaternionf(IN_HAND).invert().mul(back).mul(new Quaternionf(0, 0, 1, 0)).mul(Poses.turn(item));
		Vector3f angles = turned.getEulerAnglesZYX(new Vector3f());
		bone.rotation.set(-angles.x, -angles.z, -angles.y);
	}

	@Override
	public @NotNull FirstPersonMode getFirstPersonMode() {
		return isActive() && (!busy || last == WeaponType.CHAIN) ? FirstPersonMode.THIRD_PERSON_MODEL : FirstPersonMode.NONE;
	}

	@Override
	public @NotNull FirstPersonConfiguration getFirstPersonConfiguration() {
		return Sights.isThrough(player()) ? HIDE : SHOW;
	}

	@Override
	public boolean isFirstPersonFollowsCamera() {
		return true;
	}
}
