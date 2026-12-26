package net.sean.dungeonmod.client;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

import net.sean.dungeonmod.DungeonMod;
import net.sean.dungeonmod.Motion;
import org.joml.Quaternionf;

/**
 * The recorded poses in assets/dungeon-mod/poses/weapons.bin. Every slot is a place and a rotation, seven numbers, in blocks from
 * between their feet: x to their right, y up and z behind them. The model is a block for every 16 pixels, before the game shrinks it a little.
 */
final class Poses {
	static final int TORSO = 0, HEAD = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5, RIGHT_ITEM = 6, LEFT_ITEM = 7, HELD = 8, SLOTS = 9;

	/** One motion. legs: the legs have a pose of their own. head: so does the head, otherwise it looks where the player looks. */
	static final class Clip {
		boolean legs, head;
		float[][][] frames, first; // by frame, then slot; first is what your own eyes see, where that's different
		boolean holds;

		/** part goes from 0 to 1. */
		void sample(float part, boolean eyes, float[][] out) {
			float at = Math.max(0, Math.min(1, part)) * (frames.length - 1);
			int i = Math.min(frames.length - 1, (int) at), j = Math.min(frames.length - 1, i + 1);
			for (int slot = 0; slot < SLOTS; slot++) {
				float[][][] from = eyes && first != null && first[0][slot] != null ? first : frames;
				if (from[i][slot] != null) {
					mix(from[i][slot], from[j][slot], at - i, out[slot]);
				}
			}
		}
	}

	private static Map<Motion, Clip> clips;

	private Poses() {
	}

	static Clip get(Motion motion) {
		if (clips == null) {
			clips = load();
		}
		return clips.get(motion);
	}

	private static Map<Motion, Clip> load() {
		Map<Motion, Clip> all = new EnumMap<>(Motion.class);
		try (InputStream file = Poses.class.getResourceAsStream("/assets/dungeon-mod/poses/weapons.bin"); DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(file))) {
			int count = in.readUnsignedShort();
			for (int c = 0; c < count; c++) {
				Motion motion = Motion.valueOf(in.readUTF());
				in.readUnsignedShort(); // how long it is, which Motion knows
				int flags = in.readUnsignedByte(), frames = in.readUnsignedShort();
				Clip clip = new Clip();
				clip.legs = (flags & 1) != 0;
				clip.head = (flags & 2) != 0;
				clip.holds = (flags & 8) != 0;
				clip.frames = new float[frames][SLOTS][];
				clip.first = (flags & 4) != 0 ? new float[frames][SLOTS][] : null;
				for (int f = 0; f < frames; f++) {
					for (int slot = 0; slot < HELD; slot++) {
						clip.frames[f][slot] = read(in);
					}
					if (clip.first != null) {
						for (int slot : new int[] {RIGHT_ARM, LEFT_ARM, RIGHT_ITEM, LEFT_ITEM}) {
							clip.first[f][slot] = read(in);
						}
					}
					if (clip.holds) {
						clip.frames[f][HELD] = read(in);
					}
				}
				all.put(motion, clip);
			}
		} catch (IOException | RuntimeException problem) {
			DungeonMod.LOGGER.error("Couldn't read the weapon poses", problem);
		}
		return all;
	}

	private static float[] read(DataInputStream in) throws IOException {
		float[] seven = new float[7];
		for (int i = 0; i < 7; i++) {
			seven[i] = in.readShort() / (i < 3 ? 4096F : 32767F);
		}
		return seven;
	}

	/** Partway between two, turning the short way. out can be one of them. */
	static void mix(float[] a, float[] b, float t, float[] out) {
		float same = a[3] * b[3] + a[4] * b[4] + a[5] * b[5] + a[6] * b[6] < 0 ? -1 : 1, length = 0;
		for (int i = 0; i < 7; i++) {
			out[i] = a[i] + ((i < 3 ? 1 : same) * b[i] - a[i]) * t;
			length += i < 3 ? 0 : out[i] * out[i];
		}
		length = (float) Math.sqrt(length);
		for (int i = 3; i < 7; i++) {
			out[i] /= Math.max(1.0E-6F, length);
		}
	}

	static Quaternionf turn(float[] pose) {
		return new Quaternionf(pose[3], pose[4], pose[5], pose[6]);
	}

	static float[][] blank() {
		float[][] all = new float[SLOTS][7];
		for (float[] one : all) {
			one[6] = 1;
		}
		return all;
	}
}
