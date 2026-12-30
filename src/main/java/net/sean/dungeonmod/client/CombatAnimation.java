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
		CLIPS.put(Move.BACKHAND, new Clip()
				.at(0, TORSO, 5, -30, 0, RIGHT_ARM, -80, -60, 0, LEFT_ARM, 25, 0, -15)
				.at(2, TORSO, 5, -38, 0, RIGHT_ARM, -85, -70, 0)
				.at(4.5F, TORSO, 0, 30, 0, RIGHT_ARM, -90, 75, 0, LEFT_ARM, 30, 0, -25)
				.at(9, TORSO, 0, 18, 0, RIGHT_ARM, -70, 60, 0, LEFT_ARM, 15, 0, -15));
		// Two hands on one long weapon.
		CLIPS.put(Move.CLEAVE_RIGHT, new Clip()
				.at(0, TORSO, 0, 30, 0, RIGHT_ARM, -80, 50, 0, LEFT_ARM, -75, 70, 0)
				.at(4, TORSO, -5, 55, 0, RIGHT_ARM, -105, 80, 0, LEFT_ARM, -95, 95, 0)
				.at(7.5F, TORSO, 12, -50, 0, RIGHT_ARM, -75, -45, 0, LEFT_ARM, -70, -20, 0, RIGHT_LEG, -20, 0, 4, LEFT_LEG, 20, 0, -4)
				.at(14, TORSO, 6, -30, 0, RIGHT_ARM, -60, -35, 0, LEFT_ARM, -60, -10, 0));
		CLIPS.put(Move.CLEAVE_LEFT, new Clip()
				.at(0, TORSO, 5, -30, 0, RIGHT_ARM, -75, -50, 0, LEFT_ARM, -80, -30, 0)
				.at(4, TORSO, 0, -55, 0, RIGHT_ARM, -95, -85, 0, LEFT_ARM, -105, -60, 0)
				.at(7.5F, TORSO, 12, 50, 0, RIGHT_ARM, -70, 30, 0, LEFT_ARM, -75, 55, 0, LEFT_LEG, -20, 0, -4, RIGHT_LEG, 20, 0, 4)
				.at(14, TORSO, 6, 30, 0, RIGHT_ARM, -60, 15, 0, LEFT_ARM, -60, 40, 0));
		CLIPS.put(Move.OVERHEAD, new Clip()
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -90, -15, 0, LEFT_ARM, -90, 15, 0)
				.at(6, TORSO, -18, 0, 0, RIGHT_ARM, -200, -10, 0, LEFT_ARM, -200, 10, 0, RIGHT_LEG, -15, 0, 4, LEFT_LEG, 20, 0, -4)
				.at(9, TORSO, 32, 0, 0, RIGHT_ARM, -40, -12, 0, LEFT_ARM, -40, 12, 0, RIGHT_LEG, -30, 0, 5, LEFT_LEG, 35, 0, -5)
				.at(20, TORSO, 22, 0, 0, RIGHT_ARM, -45, -12, 0, LEFT_ARM, -45, 12, 0, RIGHT_LEG, -20, 0, 5, LEFT_LEG, 25, 0, -5));
		CLIPS.put(Move.THRUST, new Clip()
				.at(0, TORSO, 0, 35, 0, RIGHT_ARM, -45, 25, 0, LEFT_ARM, -80, 45, 0)
				.at(2, TORSO, 0, 48, 0, RIGHT_ARM, -30, 35, 0, LEFT_ARM, -80, 60, 0)
				.at(4, TORSO, 10, -22, 0, RIGHT_ARM, -92, -20, 0, LEFT_ARM, -75, 5, 0, LEFT_LEG, -30, 0, -3, RIGHT_LEG, 30, 0, 3)
				.at(10, TORSO, 5, 0, 0, RIGHT_ARM, -70, 0, 0, LEFT_ARM, -70, 20, 0));
		CLIPS.put(Move.STAB_RIGHT, new Clip()
				.at(0, TORSO, 5, 20, 0, RIGHT_ARM, -55, 15, 0)
				.at(1.5F, TORSO, 10, -25, 0, RIGHT_ARM, -95, -15, 0, LEFT_ARM, 15, 0, -15)
				.at(5, TORSO, 5, -10, 0, RIGHT_ARM, -80, -8, 0));
		CLIPS.put(Move.STAB_LEFT, new Clip()
				.at(0, TORSO, 5, -20, 0, LEFT_ARM, -55, -15, 0)
				.at(1.5F, TORSO, 10, 25, 0, LEFT_ARM, -95, 15, 0, RIGHT_ARM, 15, 0, 15)
				.at(5, TORSO, 5, 10, 0, LEFT_ARM, -80, 8, 0));
		CLIPS.put(Move.WHIP, new Clip()
				.at(0, TORSO, 0, 25, 0, RIGHT_ARM, -140, 40, 20, LEFT_ARM, -30, 0, -20)
				.at(3, TORSO, -10, 40, 0, RIGHT_ARM, -190, 40, 25, LEFT_ARM, -40, 0, -25)
				.at(6, TORSO, 15, -25, 0, RIGHT_ARM, -80, -10, 0, LEFT_ARM, 20, 0, -20)
				.at(14, TORSO, 5, -10, 0, RIGHT_ARM, -70, -5, 0, LEFT_ARM, 10, 0, -15));
		CLIPS.put(Move.DRAW, new Clip()
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -88, -5, 0, LEFT_ARM, -88, 30, 0)
				.at(18, TORSO, 0, -28, 0, RIGHT_ARM, -92, -18, 0, LEFT_ARM, -92, 58, 0)
				.at(400, TORSO, 0, -28, 0, RIGHT_ARM, -92, -18, 0, LEFT_ARM, -92, 58, 0));
		CLIPS.put(Move.READ, new Clip()
				.at(0, RIGHT_ARM, -45, -20, 0, LEFT_ARM, -60, 25, 0, HEAD, 10, 0, 0)
				.at(6, RIGHT_ARM, -65, -25, 0, LEFT_ARM, -110, 10, 0, HEAD, 20, 0, 0)
				.at(24, RIGHT_ARM, -65, -25, 0, LEFT_ARM, -165, 0, -10, HEAD, -5, 0, 0)
				.at(28, RIGHT_ARM, -75, -20, 0, LEFT_ARM, -70, 10, 0, TORSO, 15, 0, 0)
				.at(32, RIGHT_ARM, -60, -20, 0, LEFT_ARM, -60, 10, 0, TORSO, 5, 0, 0));
		CLIPS.put(Move.GUN, new Clip()
				.at(0, RIGHT_ARM, -92, -4, 0, LEFT_ARM, -86, 32, 0)
				.at(1.5F, RIGHT_ARM, -112, -4, 0, LEFT_ARM, -100, 32, 0, TORSO, -5, 0, 0)
				.at(6, RIGHT_ARM, -92, -4, 0, LEFT_ARM, -86, 32, 0, TORSO, 0, 0, 0));
		CLIPS.put(Move.GUN_HEAVY, new Clip()
				.at(0, RIGHT_ARM, -90, -8, 0, LEFT_ARM, -85, 36, 0, TORSO, 5, 0, 0)
				.at(2, RIGHT_ARM, -135, -8, 0, LEFT_ARM, -120, 36, 0, TORSO, -18, 0, 0, RIGHT_LEG, 20, 0, 3)
				.at(16, RIGHT_ARM, -88, -8, 0, LEFT_ARM, -84, 36, 0, TORSO, 0, 0, 0));
		CLIPS.put(Move.RELOAD, new Clip()
				.at(0, RIGHT_ARM, -70, -15, 0, LEFT_ARM, -75, 30, 0)
				.at(5, RIGHT_ARM, -45, -20, 0, LEFT_ARM, -60, 40, 0, HEAD, 20, 0, 0, TORSO, 8, 0, 0)
				.at(12, RIGHT_ARM, -45, -20, 0, LEFT_ARM, -15, 35, 0, HEAD, 20, 0, 0, TORSO, 8, 0, 0)
				.at(18, RIGHT_ARM, -85, -8, 0, LEFT_ARM, -80, 30, 0, HEAD, 0, 0, 0, TORSO, 0, 0, 0));
		CLIPS.put(Move.THROW, new Clip()
				.at(0, TORSO, -5, 25, 0, RIGHT_ARM, -165, 20, 10, LEFT_ARM, -40, 0, -10)
				.at(2, TORSO, 12, -28, 0, RIGHT_ARM, -75, -20, 0, LEFT_ARM, 25, 0, -15)
				.at(8, TORSO, 5, -12, 0, RIGHT_ARM, -45, -10, 0, LEFT_ARM, 10, 0, -10));
		CLIPS.put(Move.PULL, new Clip()
				.at(0, TORSO, 12, -20, 0, RIGHT_ARM, -92, -10, 0, LEFT_ARM, -92, 10, 0)
				.at(5, TORSO, -14, 15, 0, RIGHT_ARM, -40, 25, 20, LEFT_ARM, -60, 10, 0, RIGHT_LEG, 22, 0, 4, LEFT_LEG, -22, 0, -4)
				.at(14, TORSO, -10, 12, 0, RIGHT_ARM, -30, 25, 25, LEFT_ARM, -50, 10, 0, RIGHT_LEG, 20, 0, 4, LEFT_LEG, -20, 0, -4));
		CLIPS.put(Move.OFF_HAND_GUN, new Clip()
				.at(0, TORSO, -8, 10, 0, RIGHT_ARM, -30, 25, 25, LEFT_ARM, 20, 0, -20)
				.at(4, TORSO, 0, 25, 0, RIGHT_ARM, -30, 25, 25, LEFT_ARM, -94, -4, 0)
				.at(8, TORSO, 0, 25, 0, RIGHT_ARM, -30, 25, 25, LEFT_ARM, -94, -4, 0)
				.at(10, TORSO, -20, 15, 0, RIGHT_ARM, -20, 25, 35, LEFT_ARM, -140, -4, 0)
				.at(14, TORSO, -8, 10, 0, RIGHT_ARM, -20, 15, 25, LEFT_ARM, -80, -4, 0));
		CLIPS.put(Move.LUNGE, new Clip()
				.at(0, TORSO, 0, 30, 0, RIGHT_ARM, -30, 25, 10, LEFT_ARM, -55, -10, -10)
				.at(1.5F, TORSO, -3, 42, 0, RIGHT_ARM, 5, 30, 12)
				.at(3, TORSO, 14, -38, 0, RIGHT_ARM, -92, -14, 0, LEFT_ARM, 35, 0, -20, LEFT_LEG, -28, 0, -3, RIGHT_LEG, 28, 0, 3)
				.at(8, TORSO, 6, -18, 0, RIGHT_ARM, -78, -10, 0, LEFT_ARM, 10, 0, -12));
		CLIPS.put(Move.CUT_RIGHT, new Clip()
				.at(0, TORSO, 5, 25, 0, RIGHT_ARM, -110, 55, 0)
				.at(2, TORSO, 10, -28, 0, RIGHT_ARM, -72, -50, 0, LEFT_ARM, -20, -35, 0)
				.at(5, TORSO, 6, -18, 0, RIGHT_ARM, -60, -45, 0));
		CLIPS.put(Move.CUT_LEFT, new Clip()
				.at(0, TORSO, 5, -25, 0, LEFT_ARM, -110, -55, 0)
				.at(2, TORSO, 10, 28, 0, LEFT_ARM, -72, 50, 0, RIGHT_ARM, -20, 35, 0)
				.at(5, TORSO, 6, 18, 0, LEFT_ARM, -60, 45, 0));
		// Both blades up and out, then through each other.
		CLIPS.put(Move.CROSS, new Clip()
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -110, 45, 10, LEFT_ARM, -110, -45, -10)
				.at(3, TORSO, -14, 0, 0, RIGHT_ARM, -165, 55, 25, LEFT_ARM, -165, -55, -25, RIGHT_LEG, -12, 0, 4, LEFT_LEG, 16, 0, -4)
				.at(5, TORSO, 20, 0, 0, RIGHT_ARM, -62, -48, 0, LEFT_ARM, -62, 48, 0, RIGHT_LEG, -30, 0, 4, LEFT_LEG, 30, 0, -4)
				.at(9, TORSO, 22, 0, 0, RIGHT_ARM, -48, -55, 0, LEFT_ARM, -48, 55, 0, RIGHT_LEG, -28, 0, 4, LEFT_LEG, 28, 0, -4)
				.at(13, TORSO, 8, 0, 0, RIGHT_ARM, -40, -25, 0, LEFT_ARM, -40, 25, 0));
		CLIPS.put(Move.DASH, new Clip()
				.at(0, TORSO, 38, 0, 0, HEAD, -20, 0, 0, RIGHT_ARM, 55, 0, 22, LEFT_ARM, 55, 0, -22, RIGHT_LEG, -45, 0, 3, LEFT_LEG, 50, 0, -3)
				.at(6, TORSO, 28, 0, 0, HEAD, -14, 0, 0, RIGHT_ARM, 45, 0, 20, LEFT_ARM, 45, 0, -20, RIGHT_LEG, -35, 0, 3, LEFT_LEG, 40, 0, -3));
		CLIPS.put(Move.LASH_RIGHT, new Clip()
				.at(0, TORSO, 0, 35, 0, RIGHT_ARM, -130, 55, 20, LEFT_ARM, -40, 20, -10)
				.at(1.5F, TORSO, -8, 50, 0, RIGHT_ARM, -165, 65, 25, LEFT_ARM, -55, 35, -10)
				.at(3.5F, TORSO, 14, -30, 0, RIGHT_ARM, -88, -18, 0, LEFT_ARM, -30, 0, -20, LEFT_LEG, -22, 0, -3, RIGHT_LEG, 22, 0, 3)
				.at(10, TORSO, 6, -14, 0, RIGHT_ARM, -80, -10, 0, LEFT_ARM, -20, 0, -15));
		CLIPS.put(Move.LASH_LEFT, new Clip()
				.at(0, TORSO, 0, -35, 0, RIGHT_ARM, -115, -60, 0, LEFT_ARM, -60, -10, -10)
				.at(1.5F, TORSO, -8, -50, 0, RIGHT_ARM, -140, -80, 0, LEFT_ARM, -75, -20, -10)
				.at(3.5F, TORSO, 14, 25, 0, RIGHT_ARM, -88, 22, 0, LEFT_ARM, -25, 0, -20, RIGHT_LEG, -22, 0, 3, LEFT_LEG, 22, 0, -3)
				.at(10, TORSO, 6, 10, 0, RIGHT_ARM, -80, 12, 0, LEFT_ARM, -20, 0, -15));
		CLIPS.put(Move.SPIN, new Clip()
				.at(0, RIGHT_ARM, -120, 0, 5, LEFT_ARM, -60, 0, -20)
				.at(4, TORSO, -8, 0, 0, RIGHT_ARM, -178, 0, 6, LEFT_ARM, -150, 25, -8, RIGHT_LEG, 8, 0, 9, LEFT_LEG, -10, 0, -9)
				.at(400, TORSO, -8, 0, 0, RIGHT_ARM, -178, 0, 6, LEFT_ARM, -150, 25, -8, RIGHT_LEG, 8, 0, 9, LEFT_LEG, -10, 0, -9));
		CLIPS.put(Move.SWEEP_RIGHT, new Clip()
				.at(0, TORSO, 0, 55, 0, RIGHT_ARM, -150, 80, 10, LEFT_ARM, -95, 90, 0)
				.at(7, TORSO, 14, -50, 0, RIGHT_ARM, -82, -60, 0, LEFT_ARM, -75, -25, 0, LEFT_LEG, -25, 0, -5, RIGHT_LEG, 25, 0, 5)
				.at(15, TORSO, 8, -30, 0, RIGHT_ARM, -70, -40, 0, LEFT_ARM, -60, -10, 0));
		CLIPS.put(Move.SWEEP_LEFT, new Clip()
				.at(0, TORSO, 0, -55, 0, RIGHT_ARM, -110, -90, 0, LEFT_ARM, -130, -70, 0)
				.at(7, TORSO, 14, 50, 0, RIGHT_ARM, -78, 45, 0, LEFT_ARM, -78, 65, 0, RIGHT_LEG, -25, 0, 5, LEFT_LEG, 25, 0, -5)
				.at(15, TORSO, 8, 30, 0, RIGHT_ARM, -65, 25, 0, LEFT_ARM, -65, 45, 0));
		// The sword held across the body. The crouch itself is the game's own.
		CLIPS.put(Move.GUARD, new Clip()
				.at(0, TORSO, 10, 0, 0, RIGHT_ARM, -60, -15, 20, LEFT_ARM, -50, 15, 0)
				.at(3, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0)
				.at(400, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0));
		CLIPS.put(Move.COUNTER_RIGHT, new Clip()
				.at(0, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0, TORSO, 10, 0, 0)
				.at(3, TORSO, 12, 58, 0, RIGHT_ARM, -85, 78, 0, LEFT_ARM, -80, 95, 0)
				.at(6, TORSO, 22, -55, 0, RIGHT_ARM, -78, -55, 0, LEFT_ARM, -74, -20, 0)
				.at(9, TORSO, 18, -48, 0, RIGHT_ARM, -72, -50, 0, LEFT_ARM, -70, -15, 0)
				.at(13, TORSO, 10, 0, 0, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0));
		CLIPS.put(Move.COUNTER_LEFT, new Clip()
				.at(0, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0, TORSO, 10, 0, 0)
				.at(3, TORSO, 12, -58, 0, RIGHT_ARM, -85, -90, 0, LEFT_ARM, -90, -65, 0)
				.at(6, TORSO, 22, 55, 0, RIGHT_ARM, -74, 40, 0, LEFT_ARM, -78, 65, 0)
				.at(9, TORSO, 18, 48, 0, RIGHT_ARM, -70, 35, 0, LEFT_ARM, -72, 60, 0)
				.at(13, TORSO, 10, 0, 0, RIGHT_ARM, -80, -22, 62, LEFT_ARM, -92, 12, 0));
		// Up and over their shoulder, then the whole body leans back and twists away with it.
		CLIPS.put(Move.HAUL, new Clip()
				.at(0, TORSO, 0, 20, 0, RIGHT_ARM, -110, 30, 10, LEFT_ARM, 10, 0, -15)
				.at(2.5F, TORSO, -8, 38, 0, RIGHT_ARM, -165, 35, 20, LEFT_ARM, -25, 0, -20, RIGHT_LEG, 15, 0, 4, LEFT_LEG, -15, 0, -4)
				.at(5, TORSO, 24, -30, 0, RIGHT_ARM, -92, -18, 0, LEFT_ARM, 35, 0, -22, RIGHT_LEG, 32, 0, 4, LEFT_LEG, -35, 0, -4)
				.at(6.5F, TORSO, 20, -24, 0, RIGHT_ARM, -84, -14, 0, LEFT_ARM, 30, 0, -22, RIGHT_LEG, 30, 0, 4, LEFT_LEG, -32, 0, -4)
				.at(11, TORSO, -18, 42, 0, RIGHT_ARM, -32, 40, 28, LEFT_ARM, -45, 10, -10, RIGHT_LEG, -24, 0, 5, LEFT_LEG, 24, 0, -5)
				.at(18, TORSO, -6, 20, 0, RIGHT_ARM, -30, 25, 20, LEFT_ARM, -20, 0, -12, RIGHT_LEG, -12, 0, 4, LEFT_LEG, 12, 0, -4));
		CLIPS.put(Move.HAUL_BOTH, new Clip()
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -110, 20, 10, LEFT_ARM, -110, -20, -10)
				.at(2.5F, TORSO, -12, 0, 0, RIGHT_ARM, -165, 25, 20, LEFT_ARM, -165, -25, -20, RIGHT_LEG, 15, 0, 4, LEFT_LEG, -15, 0, -4)
				.at(5, TORSO, 26, 0, 0, RIGHT_ARM, -90, -6, 0, LEFT_ARM, -90, 6, 0, RIGHT_LEG, 32, 0, 4, LEFT_LEG, -35, 0, -4)
				.at(6.5F, TORSO, 22, 0, 0, RIGHT_ARM, -82, -4, 0, LEFT_ARM, -82, 4, 0, RIGHT_LEG, 30, 0, 4, LEFT_LEG, -32, 0, -4)
				.at(11, TORSO, -20, 0, 0, RIGHT_ARM, -28, 30, 28, LEFT_ARM, -28, -30, -28, RIGHT_LEG, -24, 0, 5, LEFT_LEG, 24, 0, -5)
				.at(18, TORSO, -6, 0, 0, RIGHT_ARM, -28, 18, 18, LEFT_ARM, -28, -18, -18, RIGHT_LEG, -12, 0, 4, LEFT_LEG, 12, 0, -4));
		CLIPS.put(Move.VAULTING, new Clip()
				.at(0, TORSO, 14, 0, 0, RIGHT_ARM, 30, 0, 14, LEFT_ARM, 30, 0, -14, RIGHT_LEG, -30, 0, 3, LEFT_LEG, 30, 0, -3)
				.at(3, TORSO, -10, 0, 0, RIGHT_ARM, -150, 0, 14, LEFT_ARM, -150, 0, -14, RIGHT_LEG, -70, 0, 4, LEFT_LEG, 26, 0, -4, HEAD, 10, 0, 0)
				.at(8, TORSO, -16, 0, 0, RIGHT_ARM, -178, 0, 10, LEFT_ARM, -178, 0, -10, RIGHT_LEG, -84, 0, 4, LEFT_LEG, 16, 0, -4, HEAD, 16, 0, 0)
				.at(60, TORSO, -16, 0, 0, RIGHT_ARM, -178, 0, 10, LEFT_ARM, -178, 0, -10, RIGHT_LEG, -84, 0, 4, LEFT_LEG, 16, 0, -4, HEAD, 16, 0, 0));
		CLIPS.put(Move.POUND, new Clip()
				.at(0, TORSO, -14, 0, 0, RIGHT_ARM, -178, 0, 10, LEFT_ARM, -178, 0, -10, RIGHT_LEG, -80, 0, 4, LEFT_LEG, 20, 0, -4, HEAD, 14, 0, 0)
				.at(2.5F, TORSO, 38, 0, 0, RIGHT_ARM, -42, -8, 0, LEFT_ARM, -42, 8, 0, RIGHT_LEG, -58, 0, 8, LEFT_LEG, 44, 0, -6, HEAD, 22, 0, 0)
				.at(10, TORSO, 28, 0, 0, RIGHT_ARM, -36, -6, 0, LEFT_ARM, -36, 6, 0, RIGHT_LEG, -45, 0, 7, LEFT_LEG, 34, 0, -5, HEAD, 14, 0, 0));
		CLIPS.put(Move.STOMP, new Clip()
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -20, 0, 20, LEFT_ARM, -20, 0, -20, RIGHT_LEG, -10, 0, 2, LEFT_LEG, 0, 0, -2)
				.at(4, TORSO, -8, 0, 0, RIGHT_ARM, 28, 0, 42, LEFT_ARM, 28, 0, -42, RIGHT_LEG, -96, 0, 6, LEFT_LEG, 6, 0, -4)
				.at(6, TORSO, -8, 0, 0, RIGHT_ARM, 32, 0, 46, LEFT_ARM, 32, 0, -46, RIGHT_LEG, -100, 0, 6, LEFT_LEG, 6, 0, -4)
				.at(7.5F, TORSO, 20, 0, 0, RIGHT_ARM, -20, 0, 34, LEFT_ARM, -20, 0, -34, RIGHT_LEG, -14, 0, 14, LEFT_LEG, 10, 0, -14)
				.at(15, TORSO, 12, 0, 0, RIGHT_ARM, -14, 0, 24, LEFT_ARM, -14, 0, -24, RIGHT_LEG, -8, 0, 10, LEFT_LEG, 6, 0, -10));
		CLIPS.put(Move.BRACE, new Clip()
				.at(0, TORSO, 6, 0, 0, RIGHT_ARM, -70, -20, 0, LEFT_ARM, -70, 20, 0)
				.at(3, TORSO, 12, 0, 0, RIGHT_ARM, -112, -36, 0, LEFT_ARM, -104, 36, 0)
				.at(400, TORSO, 12, 0, 0, RIGHT_ARM, -112, -36, 0, LEFT_ARM, -104, 36, 0));
		CLIPS.put(Move.BULLDOZE, new Clip()
				.at(0, TORSO, 14, 0, 0, RIGHT_ARM, -60, -30, 0, LEFT_ARM, -60, 30, 0)
				.at(4, TORSO, 32, 34, 0, HEAD, -6, 0, 0, RIGHT_ARM, -78, -46, 0, LEFT_ARM, -88, 42, 0)
				.at(400, TORSO, 32, 34, 0, HEAD, -6, 0, 0, RIGHT_ARM, -78, -46, 0, LEFT_ARM, -88, 42, 0));
		CLIPS.put(Move.RAM, new Clip()
				.at(0, TORSO, 28, 30, 0, RIGHT_ARM, -78, -46, 0, LEFT_ARM, -88, 42, 0, RIGHT_LEG, -30, 0, 4, LEFT_LEG, 30, 0, -4)
				.at(2, TORSO, -12, 0, 0, RIGHT_ARM, -172, 0, 12, LEFT_ARM, -172, 0, -12, RIGHT_LEG, -40, 0, 4, LEFT_LEG, 26, 0, -4)
				.at(3.6F, TORSO, 38, 0, 0, RIGHT_ARM, -42, -8, 0, LEFT_ARM, -42, 8, 0, RIGHT_LEG, -58, 0, 8, LEFT_LEG, 44, 0, -6, HEAD, 20, 0, 0)
				.at(13, TORSO, 26, 0, 0, RIGHT_ARM, -36, -6, 0, LEFT_ARM, -36, 6, 0, RIGHT_LEG, -42, 0, 7, LEFT_LEG, 32, 0, -5, HEAD, 12, 0, 0));
		CLIPS.put(Move.KNEEL, new Clip()
				.at(0, TORSO, 12, 0, 0, RIGHT_ARM, -40, 0, 8, LEFT_ARM, -40, 0, -8, RIGHT_LEG, -30, 0, 4, LEFT_LEG, 30, 0, -4)
				.at(5, TORSO, 30, 0, 0, HEAD, 18, 0, 0, RIGHT_ARM, -34, -14, 0, LEFT_ARM, -34, 14, 0, RIGHT_LEG, -84, 0, 8, LEFT_LEG, 62, 0, -6)
				.at(400, TORSO, 30, 0, 0, HEAD, 18, 0, 0, RIGHT_ARM, -34, -14, 0, LEFT_ARM, -34, 14, 0, RIGHT_LEG, -84, 0, 8, LEFT_LEG, 62, 0, -6));
		CLIPS.put(Move.BURST, new Clip()
				.at(0, TORSO, 32, 0, 0, HEAD, 20, 0, 0, RIGHT_ARM, -46, -34, 0, LEFT_ARM, -46, 34, 0, RIGHT_LEG, -84, 0, 8, LEFT_LEG, 62, 0, -6)
				.at(4, TORSO, 38, 0, 0, HEAD, 26, 0, 0, RIGHT_ARM, -60, -50, 0, LEFT_ARM, -60, 50, 0, RIGHT_LEG, -80, 0, 8, LEFT_LEG, 58, 0, -6)
				.at(6, TORSO, -18, 0, 0, HEAD, -26, 0, 0, RIGHT_ARM, 10, 0, 96, LEFT_ARM, 10, 0, -96, RIGHT_LEG, -14, 0, 16, LEFT_LEG, 14, 0, -16)
				.at(18, TORSO, -8, 0, 0, HEAD, -12, 0, 0, RIGHT_ARM, 8, 0, 64, LEFT_ARM, 8, 0, -64, RIGHT_LEG, -8, 0, 10, LEFT_LEG, 8, 0, -10));
		CLIPS.put(Move.SOAR, new Clip() // off both feet
				.at(0, TORSO, 24, 0, 0, RIGHT_ARM, 40, 0, 12, LEFT_ARM, 40, 0, -12, RIGHT_LEG, 20, 0, 3, LEFT_LEG, 20, 0, -3)
				.at(2.5F, TORSO, -8, 0, 0, HEAD, 4, 0, 0, RIGHT_ARM, -150, 0, 16, LEFT_ARM, -150, 0, -16, RIGHT_LEG, 14, 0, 3, LEFT_LEG, 14, 0, -3)
				.at(9, TORSO, -14, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -186, -10, 0, LEFT_ARM, -186, 10, 0, RIGHT_LEG, -52, 0, 6, LEFT_LEG, -52, 0, -6)
				.at(60, TORSO, -14, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -186, -10, 0, LEFT_ARM, -186, 10, 0, RIGHT_LEG, -52, 0, 6, LEFT_LEG, -52, 0, -6));
		CLIPS.put(Move.SMASH, new Clip() // and both fists together
				.at(0, TORSO, -18, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -186, -10, 0, LEFT_ARM, -186, 10, 0, RIGHT_LEG, -52, 0, 6, LEFT_LEG, -52, 0, -6)
				.at(3.2F, TORSO, 40, 0, 0, HEAD, 8, 0, 0, RIGHT_ARM, -48, -26, 0, LEFT_ARM, -48, 26, 0, RIGHT_LEG, -46, 0, 14, LEFT_LEG, 30, 0, -14)
				.at(13, TORSO, 28, 0, 0, HEAD, 6, 0, 0, RIGHT_ARM, -40, -22, 0, LEFT_ARM, -40, 22, 0, RIGHT_LEG, -36, 0, 12, LEFT_LEG, 22, 0, -12));
		CLIPS.put(Move.HANG, new Clip()
				.at(0, TORSO, -8, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -150, 0, 10, LEFT_ARM, -60, 0, -30, RIGHT_LEG, -48, 0, 6, LEFT_LEG, -30, 0, -6)
				.at(6, TORSO, 10, -22, 0, HEAD, 20, 0, 0, RIGHT_ARM, -196, 0, 18, LEFT_ARM, -48, 0, -46, RIGHT_LEG, -64, 0, 8, LEFT_LEG, 12, 0, -6)
				.at(400, TORSO, 10, -22, 0, HEAD, 20, 0, 0, RIGHT_ARM, -196, 0, 18, LEFT_ARM, -48, 0, -46, RIGHT_LEG, -64, 0, 8, LEFT_LEG, 12, 0, -6));
		CLIPS.put(Move.DIVE, new Clip()
				.at(0, TORSO, 10, -22, 0, HEAD, 20, 0, 0, RIGHT_ARM, -196, 0, 18, LEFT_ARM, -48, 0, -46, RIGHT_LEG, -64, 0, 8, LEFT_LEG, 12, 0, -6)
				.at(3, TORSO, 34, 26, 0, HEAD, -10, 0, 0, RIGHT_ARM, -120, -10, 0, LEFT_ARM, 50, 0, -40, RIGHT_LEG, -40, 0, 6, LEFT_LEG, 40, 0, -6)
				.at(40, TORSO, 34, 26, 0, HEAD, -10, 0, 0, RIGHT_ARM, -120, -10, 0, LEFT_ARM, 50, 0, -40, RIGHT_LEG, -40, 0, 6, LEFT_LEG, 40, 0, -6));
		CLIPS.put(Move.CRASH, new Clip() // one fist and one knee in the floor, the other arm thrown back
				.at(0, TORSO, 44, 24, 0, HEAD, -4, 0, 0, RIGHT_ARM, -76, -6, 0, LEFT_ARM, 60, 0, -50, RIGHT_LEG, 62, 0, 6, LEFT_LEG, -84, 0, -8)
				.at(2, TORSO, 48, 24, 0, HEAD, 18, 0, 0, RIGHT_ARM, -62, -6, 0, LEFT_ARM, 74, 0, -58, RIGHT_LEG, 62, 0, 6, LEFT_LEG, -84, 0, -8)
				.at(11, TORSO, 44, 22, 0, HEAD, -16, 0, 0, RIGHT_ARM, -60, -6, 0, LEFT_ARM, 62, 0, -50, RIGHT_LEG, 62, 0, 6, LEFT_LEG, -84, 0, -8)
				.at(24, TORSO, 8, 0, 0, HEAD, 0, 0, 0, RIGHT_ARM, -14, 0, 6, LEFT_ARM, 10, 0, -10, RIGHT_LEG, 10, 0, 3, LEFT_LEG, -14, 0, -3));
		CLIPS.put(Move.FLICK, new Clip()
				.at(0, TORSO, 0, 20, 0, RIGHT_ARM, -70, 24, 0, LEFT_ARM, -30, 0, -16)
				.at(2, TORSO, 2, -26, 0, RIGHT_ARM, -128, -54, 0, LEFT_ARM, 16, 0, -30)
				.at(7, TORSO, 0, -14, 0, RIGHT_ARM, -96, -40, 0, LEFT_ARM, 8, 0, -18));
		CLIPS.put(Move.CROSSED, new Clip() // both arms across, so two weapons make an X
				.at(0, TORSO, 4, 0, 0, RIGHT_ARM, -60, -20, 0, LEFT_ARM, -60, 20, 0)
				.at(4, TORSO, 14, 0, 0, HEAD, -4, 0, 0, RIGHT_ARM, -88, -48, 12, LEFT_ARM, -84, 48, -12)
				.at(400, TORSO, 14, 0, 0, HEAD, -4, 0, 0, RIGHT_ARM, -88, -48, 12, LEFT_ARM, -84, 48, -12));
		CLIPS.put(Move.KICK, new Clip() // flat and heavy, and the guard stays up
				.at(0, TORSO, 14, 0, 0, RIGHT_ARM, -88, -48, 12, LEFT_ARM, -84, 48, -12, RIGHT_LEG, -40, 0, 4, LEFT_LEG, 6, 0, -4)
				.at(2.4F, TORSO, -20, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -84, -46, 12, LEFT_ARM, -80, 46, -12, RIGHT_LEG, -98, 0, 2, LEFT_LEG, 16, 0, -6)
				.at(5, TORSO, -16, 0, 0, HEAD, 10, 0, 0, RIGHT_ARM, -84, -46, 12, LEFT_ARM, -80, 46, -12, RIGHT_LEG, -92, 0, 2, LEFT_LEG, 14, 0, -6)
				.at(10, TORSO, 12, 0, 0, RIGHT_ARM, -88, -48, 12, LEFT_ARM, -84, 48, -12, RIGHT_LEG, -10, 0, 3, LEFT_LEG, 4, 0, -3));
		CLIPS.put(Move.WARD, new Clip() // set low, both hands out in front
				.at(0, TORSO, 6, 0, 0, RIGHT_ARM, -50, 0, 14, LEFT_ARM, -50, 0, -14)
				.at(5, TORSO, 16, 0, 0, HEAD, -8, 0, 0, RIGHT_ARM, -96, 14, 10, LEFT_ARM, -96, -14, -10)
				.at(400, TORSO, 16, 0, 0, HEAD, -8, 0, 0, RIGHT_ARM, -96, 14, 10, LEFT_ARM, -96, -14, -10));
		CLIPS.put(Move.HARDEN, new Clip()
				.at(0, TORSO, 14, 0, 0, RIGHT_ARM, -50, -40, 0, LEFT_ARM, -50, 40, 0)
				.at(3, TORSO, 22, 0, 0, HEAD, 14, 0, 0, RIGHT_ARM, -70, -56, 0, LEFT_ARM, -70, 56, 0)
				.at(6, TORSO, -8, 0, 0, HEAD, -8, 0, 0, RIGHT_ARM, 0, 0, 34, LEFT_ARM, 0, 0, -34)
				.at(9, TORSO, 0, 0, 0, RIGHT_ARM, 0, 0, 14, LEFT_ARM, 0, 0, -14));
		CLIPS.put(Move.RAISE, new Clip()
				.at(0, TORSO, 12, 0, 0, RIGHT_ARM, -30, 0, 8, LEFT_ARM, -30, 0, -8)
				.at(4, TORSO, -4, 0, 0, RIGHT_ARM, -112, 10, 16, LEFT_ARM, -112, -10, -16)
				.at(11, TORSO, 0, 0, 0, RIGHT_ARM, -92, 6, 12, LEFT_ARM, -92, -6, -12));
		CLIPS.put(Move.SHOUT, new Clip() // a fist on the chest, then the shout
				.at(0, TORSO, 8, 14, 0, RIGHT_ARM, -40, -30, 0, LEFT_ARM, 0, 0, -10)
				.at(3, TORSO, 14, 12, 0, HEAD, 16, 0, 0, RIGHT_ARM, -72, -66, 0, LEFT_ARM, 10, 0, -14)
				.at(6, TORSO, -14, 0, 0, HEAD, -26, 0, 0, RIGHT_ARM, -72, -64, 0, LEFT_ARM, 16, 0, -52, RIGHT_LEG, -4, 0, 10, LEFT_LEG, 4, 0, -10)
				.at(16, TORSO, -8, 0, 0, HEAD, -16, 0, 0, RIGHT_ARM, -66, -58, 0, LEFT_ARM, 10, 0, -34, RIGHT_LEG, 0, 0, 8, LEFT_LEG, 0, 0, -8));
		CLIPS.put(Move.PLANT, new Clip() // up, and straight down into the floor
				.at(0, TORSO, 0, 0, 0, RIGHT_ARM, -120, 0, 4, LEFT_ARM, -100, 14, 0)
				.at(2, TORSO, -10, 0, 0, RIGHT_ARM, -172, 0, 6, LEFT_ARM, -160, 14, 0)
				.at(4, TORSO, 26, 0, 0, HEAD, 10, 0, 0, RIGHT_ARM, -52, -12, 0, LEFT_ARM, -48, 24, 0, RIGHT_LEG, -30, 0, 8, LEFT_LEG, 20, 0, -8)
				.at(14, TORSO, 16, 0, 0, RIGHT_ARM, -44, -10, 0, LEFT_ARM, -38, 20, 0, RIGHT_LEG, -20, 0, 6, LEFT_LEG, 14, 0, -6));
		CLIPS.put(Move.LAND, new Clip()
				.at(0, RIGHT_ARM, -60, 0, -5, LEFT_ARM, -60, 0, 5, TORSO, 25, 0, 0, RIGHT_LEG, 40, 0, 6, LEFT_LEG, -55, 0, -6)
				.at(14, RIGHT_ARM, -45, 0, -5, LEFT_ARM, -45, 0, 5, TORSO, 20, 0, 0, RIGHT_LEG, 35, 0, 6, LEFT_LEG, -50, 0, -6));
	}

	private final net.minecraft.world.entity.player.Player player;
	private boolean own; // through the eyes of someone with a flail, whose arms are up to WeaponMotion
	private Move move;

	CombatAnimation(net.minecraft.world.entity.player.Player player) {
		this.player = player;
	}
	private int tick;
	private float shown;
	private final float[] pose = new float[3];

	public void play(Move next) {
		move = next;
		tick = 0;
	}

	public void stop() {
		move = null;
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
		own = state.isFirstPersonPass() && player != null && WeaponMotion.weapon(player) == net.sean.dungeonmod.WeaponType.CHAIN;
	}

	/** How far the whole body goes down, in pixels, for moves on one knee. */
	private static float low(Move move, float time) {
		return switch (move) {
			case KNEEL -> 6 * Math.min(1, time / 5);
			case BURST -> 6 * Math.max(0, 1 - Math.max(0, time - 4) / 2);
			case POUND -> time < 1 ? 0 : 3.5F * Math.min(1, (time - 1) / 1.5F) * Math.min(1, Math.max(0, 10 - time) / 3);
			case RAM -> time < 2 ? 0 : 3.5F * Math.min(1, (time - 2) / 1.5F) * Math.min(1, Math.max(0, 13 - time) / 3);
			case SMASH -> time < 2 ? 0 : 3.5F * Math.min(1, (time - 2) / 1.5F) * Math.min(1, Math.max(0, 13 - time) / 3);
			case CRASH -> 6 * Math.min(1, Math.max(0, 24 - time) / 6);
			default -> 0;
		};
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
		if (now == null || part < 0 || own) {
			return;
		}
		Clip clip = CLIPS.get(now);
		if (part == BODY) {
			bone.position.y -= low(now, shown);
		}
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
