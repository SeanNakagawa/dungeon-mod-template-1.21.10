package net.sean.dungeonmod.client;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import net.sean.dungeonmod.Beasts;
import net.sean.dungeonmod.DungeonMod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** How a monster looks and moves: its models, and where every bone of them is in every frame of everything it does. From assets/dungeon-mod/beasts. */
final class Moves {
	/** Ten numbers for one bone: where, how it's turned, and how big. */
	private record Track(short[] place, short[] turn, short[] size) {
	}

	record Move(float length, boolean loops, int frames, Track[][] parts) {
		private static final float[] ENOUGH = {64 * 16, 32767, 4096};

		/** Puts one bone's ten numbers for this moment in out. */
		void at(float seconds, int part, int bone, float[] out) {
			float frame = loops ? seconds / length % 1 * frames : Math.min(frames - 1, seconds * (frames - 1) / length);
			int one = (int) frame, two = loops ? (one + 1) % frames : Math.min(frames - 1, one + 1);
			float between = frame - one;
			Track track = parts[part][bone];
			read(track.place, 3, one, two, between, 0, out, ENOUGH[0]);
			read(track.turn, 4, one, two, between, 3, out, ENOUGH[1]);
			read(track.size, 3, one, two, between, 7, out, ENOUGH[2]);
		}

		private static void read(short[] from, int wide, int one, int two, float between, int to, float[] out, float whole) {
			boolean still = from.length == wide;
			for (int i = 0; i < wide; i++) {
				float a = from[still ? i : one * wide + i], b = from[still ? i : two * wide + i];
				out[to + i] = (a + (b - a) * between) / whole;
			}
		}
	}

	private static final Map<String, CompletableFuture<Moves>> ALL = new ConcurrentHashMap<>();
	private static final Map<String, Sculpt> SCULPTS = new ConcurrentHashMap<>();

	final Sculpt[] models;
	private final Map<String, Move> moves = new HashMap<>();

	private Moves(ResourceManager files, String look) {
		try (DataInputStream in = new DataInputStream(new BufferedInputStream(files.open(DungeonMod.id("beasts/" + look + ".bin")), 1 << 16))) {
			models = new Sculpt[in.readUnsignedByte()];
			for (int i = 0; i < models.length; i++) {
				models[i] = SCULPTS.computeIfAbsent(in.readUTF(), name -> Sculpt.load(files, name));
			}
			int many = in.readUnsignedShort();
			for (int i = 0; i < many; i++) {
				String name = in.readUTF();
				float length = in.readFloat();
				boolean loops = in.readUnsignedByte() > 0;
				int frames = in.readUnsignedShort();
				Track[][] parts = new Track[models.length][];
				for (int part = 0; part < parts.length; part++) {
					parts[part] = new Track[models[part].size()];
					for (int bone = 0; bone < parts[part].length; bone++) {
						int changes = in.readUnsignedByte();
						parts[part][bone] = new Track(shorts(in, (changes & 1) > 0 ? frames * 3 : 3), shorts(in, (changes & 2) > 0 ? frames * 4 : 4), shorts(in, (changes & 4) > 0 ? frames * 3 : 3));
					}
				}
				moves.put(name, new Move(length, loops, frames, parts));
			}
		} catch (IOException problem) {
			throw new UncheckedIOException("No moves for " + look, problem);
		}
	}

	private static short[] shorts(DataInputStream in, int many) throws IOException {
		short[] all = new short[many];
		for (int i = 0; i < many; i++) {
			all[i] = in.readShort();
		}
		return all;
	}

	/** Reads all of them in the background, so nothing stutters when you meet one. */
	static void prepare(ResourceManager files) {
		ALL.clear();
		SCULPTS.clear();
		for (String look : Beasts.looks()) {
			ALL.put(look, CompletableFuture.supplyAsync(() -> new Moves(files, look), Util.backgroundExecutor()));
		}
	}

	static Moves of(String look) {
		return ALL.get(look).join();
	}

	Move get(String name) {
		return moves.get(name);
	}

	/**
	 * Where every bone is: standing and walking mixed by going, and its move on top by strength.
	 * Each matrix is for things measured from that bone's own joint.
	 */
	Matrix4f[][] pose(String stance, float idle, float step, float going, String move, float seconds, float strength) {
		Move stand = moves.getOrDefault(stance, moves.get("idle")), walk = moves.get("walk"), act = move.isEmpty() ? null : moves.get(move);
		if (walk == null || !walk.loops) {
			going = 0; // whoever can't walk
		}
		Matrix4f[][] all = new Matrix4f[models.length][];
		float[] one = new float[10], two = new float[10];
		for (int part = 0; part < all.length; part++) {
			Sculpt model = models[part];
			all[part] = new Matrix4f[model.size()];
			for (int bone = 0; bone < all[part].length; bone++) {
				if (act != null && strength >= 1) {
					act.at(seconds, part, bone, one);
				} else {
					if (going < 0.999F) {
						stand.at(idle, part, bone, one);
						if (going > 0.001F) {
							walk.at(step, part, bone, two);
							mix(one, two, going);
						}
					} else {
						walk.at(step, part, bone, one);
					}
					if (act != null && strength > 0) {
						act.at(seconds, part, bone, two);
						mix(one, two, strength);
					}
				}
				int parent = model.parent(bone);
				Matrix4f place = parent < 0 ? new Matrix4f() : new Matrix4f(all[part][parent]);
				all[part][bone] = place.translate(one[0], one[1], one[2]).rotate(new Quaternionf(one[3], one[4], one[5], one[6]).normalize()).scale(one[7], one[8], one[9]);
			}
		}
		return all;
	}

	private static void mix(float[] one, float[] two, float part) {
		float same = one[3] * two[3] + one[4] * two[4] + one[5] * two[5] + one[6] * two[6] < 0 ? -1 : 1;
		for (int i = 0; i < 10; i++) {
			float other = i >= 3 && i < 7 ? two[i] * same : two[i];
			one[i] += (other - one[i]) * part;
		}
	}

	private List<String[]> strings;

	/** The Seraph's strings: the bone each one holds, the piece it's part of, and the bone it comes from. */
	List<String[]> strings() {
		if (strings == null) {
			List<String[]> found = new ArrayList<>();
			for (String name : models[0].names()) {
				Matcher match = STRING.matcher(name);
				if (match.matches()) {
					found.add(new String[] {name, match.group(2), "t" + match.group(1)});
				}
			}
			strings = found;
		}
		return strings;
	}

	private static final Pattern STRING = Pattern.compile("s(\\d+)_(.+)");

	private final Map<String, int[]> found = new HashMap<>();

	private int[] find(String bone) {
		return found.computeIfAbsent(bone, name -> {
			for (int part = 0; part < models.length; part++) {
				int at = models[part].find(name);
				if (at >= 0) {
					return new int[] {part, at};
				}
			}
			return new int[] {-1, -1};
		});
	}

	/** Something this far from that bone's joint. */
	Vector3f point(Matrix4f[][] pose, String bone, float x, float y, float z) {
		int[] at = find(bone);
		return at[0] < 0 ? new Vector3f() : pose[at[0]][at[1]].transformPosition(new Vector3f(x, y, z));
	}

	/** How big that bone is right now. 0 when it's gone. */
	float scale(Matrix4f[][] pose, String bone) {
		int[] at = find(bone);
		return at[0] < 0 ? 0 : pose[at[0]][at[1]].getScale(new Vector3f()).x;
	}

	/** The joint of that bone in one of the models, or null if none has it. */
	Vector3f joint(Matrix4f[][] pose, String bone) {
		for (int part = 0; part < models.length; part++) {
			int at = models[part].find(bone);
			if (at >= 0) {
				return pose[part][at].getTranslation(new Vector3f());
			}
		}
		return null;
	}
}
