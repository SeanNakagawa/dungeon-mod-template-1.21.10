package net.sean.dungeonmod.client;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.sean.dungeonmod.Move;
import org.jetbrains.annotations.NotNull;

/**
 * Poses the normal Minecraft player during a move. Nothing about the model changes: same blocks, no extra joints.
 * Angles are in degrees. For limbs: x minus lifts forward, y turns, z swings out to the side.
 */
public class CombatAnimation implements IAnimation {
	private static final int HEAD = 0, TORSO = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5, BODY = 6;
	private static final int PARTS = 7;
	private static final float BLEND_IN = 1.5F, BLEND_OUT = 3;

	/** Parts a clip never mentions keep doing what the game wants, like legs that keep running. */
	private static final class Clip {
		private float[] times = new float[0];
		private float[][] poses = new float[0][];

		/** groups of four: part, x, y, z */
		Clip at(float tick, float... groups) {
			float[] pose = new float[PARTS * 3];
			Arrays.fill(pose, Float.NaN);
			for (int i = 0; i < groups.length; i += 4) {
				System.arraycopy(groups, i + 1, pose, (int) groups[i] * 3, 3);
			}
			times = Arrays.copyOf(times, times.length + 1);
			poses = Arrays.copyOf(poses, poses.length + 1);
			times[times.length - 1] = tick;
			poses[poses.length - 1] = pose;
			return this;
		}

		/** Returns false if this clip leaves the part alone. */
		boolean sample(int part, float time, float[] out) {
			int before = -1, after = -1;
			for (int i = 0; i < times.length; i++) {
				if (Float.isNaN(poses[i][part * 3])) {
					continue;
				}
				if (times[i] <= time) {
					before = i;
				} else if (after < 0) {
					after = i;
				}
			}
			if (before < 0 && after < 0) {
				return false;
			}
			if (before < 0) {
				before = after;
			}
			if (after < 0) {
				after = before;
			}
			float t = before == after ? 0 : (time - times[before]) / (times[after] - times[before]);
			if (part != BODY) {
				t = t * t * (3 - 2 * t);
			}
			for (int a = 0; a < 3; a++) {
				float from = poses[before][part * 3 + a];
				out[a] = from + (poses[after][part * 3 + a] - from) * t;
			}
			return true;
		}
	}

	private static final Map<Move, Clip> CLIPS = new EnumMap<>(Move.class);

	static {
		CLIPS.put(Move.SLASH_RIGHT, new Clip()
				.at(0, TORSO, 0, 25, 0, RIGHT_ARM, -95, 60, 0, LEFT_ARM, 20, 0, -15)
				.at(2, TORSO, 0, 35, 0, RIGHT_ARM, -100, 85, 0, LEFT_ARM, 25, 0, -15)
				.at(4.5F, TORSO, 5, -35, 0, RIGHT_ARM, -80, -55, 0, LEFT_ARM, 40, 0, -20)
				.at(9, TORSO, 0, -20, 0, RIGHT_ARM, -60, -50, 0, LEFT_ARM, 20, 0, -15));
		CLIPS.put(Move.SLASH_LEFT, new Clip()
				.at(0, TORSO, 0, -25, 0, LEFT_ARM, -95, -60, 0, RIGHT_ARM, 20, 0, 15)
				.at(2, TORSO, 0, -35, 0, LEFT_ARM, -100, -85, 0, RIGHT_ARM, 25, 0, 15)
				.at(4.5F, TORSO, 5, 35, 0, LEFT_ARM, -80, 55, 0, RIGHT_ARM, 40, 0, 20)
				.at(9, TORSO, 0, 20, 0, LEFT_ARM, -60, 50, 0, RIGHT_ARM, 20, 0, 15));
		CLIPS.put(Move.SLAM, new Clip()
				.at(0, BODY, 0, 0, 0, RIGHT_ARM, 0, 0, 80, LEFT_ARM, 0, 0, -80, RIGHT_LEG, 20, 0, 4, LEFT_LEG, -20, 0, -4, TORSO, 0, 0, 0)
				.at(4, RIGHT_ARM, -185, 0, 10, LEFT_ARM, -185, 0, -10, TORSO, -10, 0, 0, RIGHT_LEG, 25, 0, 4, LEFT_LEG, 5, 0, -4)
				.at(6, BODY, 0, 360, 0)
				.at(7.5F, RIGHT_ARM, -45, 0, -5, LEFT_ARM, -45, 0, 5, TORSO, 25, 0, 0, RIGHT_LEG, 35, 0, 4, LEFT_LEG, -45, 0, -4)
				.at(14, RIGHT_ARM, -40, 0, -5, LEFT_ARM, -40, 0, 5, TORSO, 20, 0, 0, RIGHT_LEG, 30, 0, 4, LEFT_LEG, -40, 0, -4));
		CLIPS.put(Move.CHARGE, new Clip()
				.at(0, TORSO, 15, 30, 0, RIGHT_ARM, 45, 0, 25, LEFT_ARM, -70, 40, 0)
				.at(2, TORSO, 25, 50, 0, RIGHT_ARM, 60, 0, 30, LEFT_ARM, -80, 60, 0)
				.at(10, TORSO, 20, 40, 0, RIGHT_ARM, 50, 0, 25, LEFT_ARM, -75, 55, 0));
		CLIPS.put(Move.CYCLONE, new Clip()
				.at(0, BODY, 0, 0, 0, RIGHT_ARM, 0, 0, 90, LEFT_ARM, 0, 0, -90)
				.at(38, BODY, 0, 360 * 6, 0, RIGHT_ARM, 0, 0, 90, LEFT_ARM, 0, 0, -90));
		CLIPS.put(Move.RAGE, new Clip()
				.at(0, TORSO, 15, 0, 0, HEAD, 25, 0, 0, RIGHT_ARM, -50, -30, 0, LEFT_ARM, -50, 30, 0)
				.at(6, TORSO, 25, 0, 0, HEAD, 35, 0, 0, RIGHT_ARM, -70, -45, 0, LEFT_ARM, -70, 45, 0, RIGHT_LEG, 0, 0, 5, LEFT_LEG, 0, 0, -5)
				.at(8, TORSO, -12, 0, 0, HEAD, -35, 0, 0, RIGHT_ARM, 15, 0, 75, LEFT_ARM, 15, 0, -75, RIGHT_LEG, 0, 0, 14, LEFT_LEG, 0, 0, -14)
				.at(16, TORSO, -10, 0, 0, HEAD, -30, 0, 0, RIGHT_ARM, 15, 0, 65, LEFT_ARM, 15, 0, -65, RIGHT_LEG, 0, 0, 12, LEFT_LEG, 0, 0, -12));
		CLIPS.put(Move.LEAP, new Clip()
				.at(0, BODY, 0, 0, 0, RIGHT_ARM, 40, 0, 10, LEFT_ARM, 40, 0, -10, RIGHT_LEG, -30, 0, 0, LEFT_LEG, 20, 0, 0)
				.at(3, BODY, 0, 0, 0, RIGHT_ARM, -170, 0, 10, LEFT_ARM, -170, 0, -10, RIGHT_LEG, 10, 0, 0, LEFT_LEG, 25, 0, 0)
				.at(8, RIGHT_ARM, -120, 0, 0, LEFT_ARM, -120, 0, 0, RIGHT_LEG, -80, 0, 5, LEFT_LEG, -80, 0, -5)
				.at(15, BODY, 360, 0, 0, RIGHT_ARM, -190, 0, 10, LEFT_ARM, -190, 0, -10, RIGHT_LEG, 30, 0, 5, LEFT_LEG, 10, 0, -5));
		CLIPS.put(Move.CAST, new Clip()
				.at(0, RIGHT_ARM, -60, 20, 10, LEFT_ARM, 10, 0, -10, TORSO, 0, 15, 0)
				.at(2, RIGHT_ARM, -70, 30, 15, TORSO, 0, 22, 0)
				.at(4, RIGHT_ARM, -100, -10, 0, LEFT_ARM, 25, 0, -15, TORSO, 5, -18, 0)
				.at(9, RIGHT_ARM, -85, -5, 0, LEFT_ARM, 15, 0, -10, TORSO, 0, -8, 0));
		CLIPS.put(Move.CAST_LONG, new Clip()
				.at(0, RIGHT_ARM, -60, 0, 0, LEFT_ARM, -60, 0, 0)
				.at(4, RIGHT_ARM, -95, -15, 0, LEFT_ARM, -95, 15, 0, TORSO, 5, 0, 0)
				.at(52, RIGHT_ARM, -92, -15, 0, LEFT_ARM, -92, 15, 0, TORSO, 5, 0, 0));
		CLIPS.put(Move.SHOOT, new Clip()
				.at(0, RIGHT_ARM, -90, -8, 0, LEFT_ARM, -90, 25, 0)
				.at(3, RIGHT_ARM, -92, -8, 0, LEFT_ARM, -70, 55, 0, TORSO, 0, -12, 0)
				.at(4, RIGHT_ARM, -98, -8, 0, LEFT_ARM, -50, 75, 0, TORSO, 0, -16, 0)
				.at(9, RIGHT_ARM, -88, -8, 0, LEFT_ARM, -60, 50, 0, TORSO, 0, -8, 0));
		CLIPS.put(Move.LAND, new Clip()
				.at(0, RIGHT_ARM, -60, 0, -5, LEFT_ARM, -60, 0, 5, TORSO, 25, 0, 0, RIGHT_LEG, 40, 0, 6, LEFT_LEG, -55, 0, -6)
				.at(14, RIGHT_ARM, -45, 0, -5, LEFT_ARM, -45, 0, 5, TORSO, 20, 0, 0, RIGHT_LEG, 35, 0, 6, LEFT_LEG, -50, 0, -6));
	}

	private Move move;
	private int tick;
	private float shown;
	private final float[] pose = new float[3];

	public void play(Move next) {
		move = next;
		tick = 0;
	}

	public void tick() {
		if (move != null && ++tick >= move.ticks) {
			move = null;
		}
	}

	@Override
	public boolean isActive() {
		return move != null;
	}

	@Override
	public void setupAnim(AnimationData state) {
		shown = tick + state.getPartialTick();
	}

	@Override
	public void get3DTransform(@NotNull PlayerAnimBone bone) {
		Move now = move;
		int part = switch (bone.getName()) {
			case "head" -> HEAD;
			case "torso" -> TORSO;
			case "right_arm" -> RIGHT_ARM;
			case "left_arm" -> LEFT_ARM;
			case "right_leg" -> RIGHT_LEG;
			case "left_leg" -> LEFT_LEG;
			case "body" -> BODY;
			default -> -1;
		};
		if (now == null || part < 0) {
			return;
		}
		Clip clip = CLIPS.get(now);
		if (!clip.sample(part, shown, pose)) {
			return;
		}
		// The whole body turning is never blended, or a full spin would unwind.
		float weight = part == BODY ? 1 : Math.min(1, Math.min((shown + 0.5F) / BLEND_IN, (now.ticks - shown) / BLEND_OUT));
		weight = Math.max(0, weight);
		bone.rotation.lerp(new org.joml.Vector3f((float) Math.toRadians(pose[0]), (float) Math.toRadians(pose[1]), (float) Math.toRadians(pose[2])), weight);
		if (part == RIGHT_ARM || part == LEFT_ARM) {
			// Shoulders follow a turned chest.
			if (clip.sample(TORSO, shown, pose)) {
				float turn = (float) Math.sin(Math.toRadians(pose[1])) * 5 * weight;
				bone.position.set(0, 0, part == RIGHT_ARM ? turn : -turn);
			}
		}
	}
}
