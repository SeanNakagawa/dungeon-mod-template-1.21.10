package net.sean.dungeonmod.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Util;
import net.sean.dungeonmod.DungeonMod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** One of our own models: boxes on bones, from assets/dungeon-mod/sculpts. The game's own model format can't tilt single boxes or paint each side on its own, and ours can. */
public final class Sculpt {
	/** Twelve numbers for the corners, eight for the texture, three for the way it faces. */
	private static final int SIZE = 23;

	private record Bone(String name, int parent, Vector3f pivot, Vector3f turn, float[] sides, float[] glowing) {
	}

	/** How far a bone is turned from how it was sculpted, in radians. */
	public record Pose(Map<String, Vector3f> turns) {
		static final Pose REST = new Pose(Map.of());
	}

	/** A smooth picture on the front of a head. Small, square, and only drawn while its bone isn't shrunk to nothing. */
	private record Face(int bone, Identifier near, Identifier far, float[] sides) {
	}

	/** What two extra bones say about the whole model: how much of it is gone, how black it is, how much it shines, how far its dark copies are off it, and how see-through it is. */
	private record State(float gone, float black, float glow, float split, float amp, float fade) {
		static final State WHOLE = new State(0, 0, 0, 0, 1, 0);

		boolean isPlain() {
			return gone < 0.004F && black < 0.004F && glow < 0.004F && fade < 0.004F;
		}
	}

	private final Identifier texture, glow;
	private final List<Face> faces = new ArrayList<>();
	private final int fx, fx2;
	private final List<Bone> bones = new ArrayList<>();

	private Sculpt(String name, JsonObject from) {
		texture = DungeonMod.id("textures/entity/" + name + ".png");
		glow = from.has("glows") ? DungeonMod.id("textures/entity/" + name + "_glow.png") : null;
		float wide = from.getAsJsonArray("size").get(0).getAsFloat(), high = from.getAsJsonArray("size").get(1).getAsFloat();
		boolean wound = from.has("wound");
		Map<String, Integer> numbers = new HashMap<>();
		Map<String, List<float[]>> sides = new HashMap<>(), glowing = new HashMap<>();
		for (JsonElement element : from.getAsJsonArray("cubes")) {
			JsonObject cube = element.getAsJsonObject();
			(cube.has("glow") ? glowing : sides).computeIfAbsent(cube.get("bone").getAsString(), key -> new ArrayList<>()).addAll(sides(cube, wide, high, wound));
		}
		for (JsonElement element : from.getAsJsonArray("bones")) {
			JsonObject bone = element.getAsJsonObject();
			String called = bone.get("name").getAsString();
			numbers.put(called, bones.size());
			bones.add(new Bone(called, bone.get("parent").isJsonNull() ? -1 : numbers.get(bone.get("parent").getAsString()), vector(bone.getAsJsonArray("pivot")).div(16),
					vector(bone.getAsJsonArray("rot")).mul((float) Math.PI / 180), flat(sides.get(called)), flat(glowing.get(called))));
		}
		fx = find("fx");
		fx2 = find("fx2");
		if (from.has("faces")) {
			for (JsonElement element : from.getAsJsonArray("faces")) {
				JsonObject face = element.getAsJsonObject();
				String called = "textures/entity/face/" + face.get("tex").getAsString();
				Vector3f middle = vector(face.getAsJsonArray("c")).div(16);
				float half = face.get("size").getAsFloat() / 32;
				float[] quad = new float[SIZE];
				for (int i = 0; i < 4; i++) {
					float a = i == 1 || i == 2 ? 1 : 0, h = i >= 2 ? 1 : 0;
					quad[i * 3] = middle.x + half * (1 - 2 * a);
					quad[i * 3 + 1] = middle.y + half * (1 - 2 * h);
					quad[i * 3 + 2] = middle.z;
					quad[12 + i * 2] = a;
					quad[13 + i * 2] = h;
				}
				quad[22] = -1;
				wind(quad);
				faces.add(new Face(find(face.get("bone").getAsString()), DungeonMod.id(called + ".png"), DungeonMod.id(called + "_far.png"), quad));
			}
		}
	}

	static Sculpt load(ResourceManager files, String name) {
		try (Reader reader = new InputStreamReader(files.open(DungeonMod.id("sculpts/" + name + ".json")), StandardCharsets.UTF_8)) {
			return new Sculpt(name, JsonParser.parseReader(reader).getAsJsonObject());
		} catch (IOException problem) {
			throw new UncheckedIOException("No sculpt called " + name, problem);
		}
	}

	private static Vector3f vector(JsonArray numbers) {
		return new Vector3f(numbers.get(0).getAsFloat(), numbers.get(1).getAsFloat(), numbers.get(2).getAsFloat());
	}

	private static float[] flat(List<float[]> sides) {
		float[] all = new float[sides == null ? 0 : sides.size() * SIZE];
		for (int i = 0; i < all.length; i++) {
			all[i] = sides.get(i / SIZE)[i % SIZE];
		}
		return all;
	}

	// Which way each side faces, and which axes its picture runs along, seen from outside.
	private record Side(int out, int sign, int across, int up, int way) {
	}

	private static final Map<String, Side> SIDES = Map.of("north", new Side(2, -1, 0, 1, -1), "south", new Side(2, 1, 0, 1, 1), "east", new Side(0, 1, 2, 1, -1), "west", new Side(0, -1, 2, 1, 1),
			"up", new Side(1, 1, 0, 2, 1), "down", new Side(1, -1, 0, 2, 1));

	private static List<float[]> sides(JsonObject cube, float wide, float high, boolean wound) {
		Vector3f from = vector(cube.getAsJsonArray("a")), to = vector(cube.getAsJsonArray("b")), around = cube.has("o") ? vector(cube.getAsJsonArray("o")) : new Vector3f();
		Matrix4f turn = new Matrix4f();
		if (cube.has("rot")) {
			Vector3f by = vector(cube.getAsJsonArray("rot")).mul((float) Math.PI / 180);
			turn.translate(around).rotateZ(by.z).rotateY(by.y).rotateX(by.x).translate(-around.x, -around.y, -around.z);
		}
		List<float[]> all = new ArrayList<>();
		for (Map.Entry<String, JsonElement> face : cube.getAsJsonObject("uv").entrySet()) {
			Side side = SIDES.get(face.getKey());
			JsonArray uv = face.getValue().getAsJsonArray();
			float[] quad = new float[SIZE];
			for (int i = 0; i < 4; i++) {
				float a = i == 1 || i == 2 ? 1 : 0, h = i >= 2 ? 1 : 0, along = side.way > 0 ? a : 1 - a, down = face.getKey().equals("up") ? h : 1 - h;
				Vector3f corner = new Vector3f();
				corner.setComponent(side.out, side.sign > 0 ? to.get(side.out) : from.get(side.out));
				corner.setComponent(side.across, from.get(side.across) + (to.get(side.across) - from.get(side.across)) * along);
				corner.setComponent(side.up, from.get(side.up) + (to.get(side.up) - from.get(side.up)) * down);
				turn.transformPosition(corner).div(16);
				quad[i * 3] = corner.x;
				quad[i * 3 + 1] = corner.y;
				quad[i * 3 + 2] = corner.z;
				quad[12 + i * 2] = uv.get(a > 0 ? 2 : 0).getAsFloat() / wide;
				quad[13 + i * 2] = uv.get(h > 0 ? 3 : 1).getAsFloat() / high;
			}
			Vector3f out = new Vector3f().setComponent(side.out, side.sign);
			turn.transformDirection(out).normalize();
			quad[20] = out.x;
			quad[21] = out.y;
			quad[22] = out.z;
			if (wound) {
				wind(quad);
			}
			all.add(quad);
		}
		return all;
	}

	/** The game lights a side by which way round its corners go. The older models have them the wrong way round, so their tops are dark, and they were picked like that. */
	private static void wind(float[] quad) {
		Vector3f a = new Vector3f(quad[0], quad[1], quad[2]), b = new Vector3f(quad[3], quad[4], quad[5]).sub(a), c = new Vector3f(quad[6], quad[7], quad[8]).sub(a);
		if (b.cross(c).dot(quad[20], quad[21], quad[22]) < 0) {
			swap(quad, 0, 3, 3);
			swap(quad, 6, 9, 3);
			swap(quad, 12, 14, 2);
			swap(quad, 16, 18, 2);
		}
	}

	private static void swap(float[] all, int one, int two, int many) {
		for (int i = 0; i < many; i++) {
			float keep = all[one + i];
			all[one + i] = all[two + i];
			all[two + i] = keep;
		}
	}

	int size() {
		return bones.size();
	}

	int parent(int bone) {
		return bones.get(bone).parent;
	}

	List<String> names() {
		return bones.stream().map(Bone::name).toList();
	}

	int find(String name) {
		for (int i = 0; i < bones.size(); i++) {
			if (bones.get(i).name.equals(name)) {
				return i;
			}
		}
		return -1;
	}

	/** Draws it with every joint where these say. */
	void submit(PoseStack poses, SubmitNodeCollector collector, Matrix4f[] joints, int light, int overlay) {
		Matrix4f[] places = new Matrix4f[joints.length];
		for (int i = 0; i < places.length; i++) {
			Vector3f pivot = bones.get(i).pivot;
			places[i] = new Matrix4f(joints[i]).translate(-pivot.x, -pivot.y, -pivot.z);
		}
		State state = fx < 0 ? State.WHOLE : new State(joints[fx].m30(), joints[fx].m31(), joints[fx].m32(), fx2 < 0 ? 0 : joints[fx2].m30(), fx2 < 0 ? 1 : joints[fx2].m31(), fx2 < 0 ? 0 : joints[fx2].m32());
		if (state.gone >= 0.995F || state.fade >= 0.995F) {
			return;
		}
		if (state.split > 0.02F) {
			copies(poses, collector, places, state, light);
		}
		if (state.isPlain()) {
			draw(poses, collector, places, light, overlay);
		} else {
			strange(poses, collector, places, state, light, overlay);
		}
		faces(poses, collector, places, state, light, overlay);
	}

	/** Draws it standing at the pose stack's origin, looking toward -z. */
	void submit(PoseStack poses, SubmitNodeCollector collector, Pose pose, int light, int overlay) {
		Matrix4f[] places = new Matrix4f[bones.size()];
		for (int i = 0; i < places.length; i++) {
			Bone bone = bones.get(i);
			Vector3f more = pose.turns.getOrDefault(bone.name, new Vector3f());
			places[i] = (bone.parent < 0 ? new Matrix4f() : new Matrix4f(places[bone.parent])).translate(bone.pivot).rotateZ(bone.turn.z + more.z).rotateY(bone.turn.y + more.y).rotateX(bone.turn.x + more.x)
					.translate(-bone.pivot.x, -bone.pivot.y, -bone.pivot.z);
		}
		draw(poses, collector, places, light, overlay);
	}

	private void draw(PoseStack poses, SubmitNodeCollector collector, Matrix4f[] places, int light, int overlay) {
		collector.submitCustomGeometry(poses, RenderTypes.entityCutout(texture), (last, buffer) -> {
			for (int i = 0; i < places.length; i++) {
				emit(last, buffer, places[i], bones.get(i).sides, -1, light, overlay, false);
			}
		});
		if (glow != null) {
			collector.submitCustomGeometry(poses, RenderTypes.entityCutout(glow), (last, buffer) -> {
				for (int i = 0; i < places.length; i++) {
					emit(last, buffer, places[i], bones.get(i).glowing, -1, LightCoordsUtil.FULL_BRIGHT, overlay, true);
				}
			});
		}
	}

	private static void emit(PoseStack.Pose last, VertexConsumer buffer, Matrix4f place, float[] sides, int color, int light, int overlay, boolean glows) {
		if (sides.length == 0 || isNothing(place)) {
			return; // shrunk to nothing
		}
		Vector3f corner = new Vector3f(), out = new Vector3f();
		for (int at = 0; at < sides.length; at += SIZE) {
			place.transformDirection(out.set(sides[at + 20], sides[at + 21], sides[at + 22])).normalize();
			for (int i = 0; i < 4; i++) {
				place.transformPosition(corner.set(sides[at + i * 3], sides[at + i * 3 + 1], sides[at + i * 3 + 2]));
				buffer.addVertex(last, corner.x, corner.y, corner.z).setColor(color).setUv(sides[at + 12 + i * 2], sides[at + 13 + i * 2]).setOverlay(overlay).setLight(light)
						.setNormal(last, glows ? 0 : out.x, glows ? 1 : out.y, glows ? 0 : out.z);
			}
		}
	}

	// ---- Whoever can't hold themselves together ----

	private static float random(int a, int b) {
		int mix = a * 0x9E3779B1 ^ b * 0x85EBCA77;
		mix = (mix ^ mix >>> 15) * 0x2C1B3C6D;
		mix = (mix ^ mix >>> 12) * 0x297A2D39;
		return (mix >>> 8 & 0xFFFF) / 65536F;
	}

	/** Three dark versions of it that slip off to the sides, seen from wherever you are, and jump about. */
	private void copies(PoseStack poses, SubmitNodeCollector collector, Matrix4f[] places, State state, int light) {
		float time = Util.getMillis() % 1000000 / 1000F, split = Math.min(1.5F, state.split);
		Matrix4f now = new Matrix4f(poses.last().pose());
		Vector3f eye = now.invert().transformPosition(new Vector3f());
		eye.y = 0;
		if (eye.lengthSquared() < 1.0E-4F) {
			eye.z = -1;
		}
		eye.normalize();
		int color = Math.round(255 * 0.62F * Math.min(1, split * 4) * (1 - state.fade)) << 24 | 0x0B0C13;
		for (int i = 0; i < 3; i++) {
			int step = (int) (time * 11 + i * 3);
			float far = split * (0.5F + random(i, 3) * 0.9F) * state.amp, side = ((i - 1) * 0.85F + (random(step, i) - 0.5F) * 0.35F) * far * 1.25F, back = 0.12F + (0.35F + random(step, i + 7) * 0.4F) * far * 0.8F;
			poses.pushPose();
			poses.translate(-eye.z * side - eye.x * back, random(step, i + 20) * 0.16F * split, eye.x * side - eye.z * back);
			poses.scale(1 + 0.1F * split * random(step, i + 40), 1 + 0.22F * split * random(step, i + 50), 1);
			float gone = Math.min(0.98F, state.gone);
			collector.submitCustomGeometry(poses, RenderTypes.entityTranslucent(texture), (last, buffer) -> {
				for (int bone = 0; bone < places.length; bone++) {
					if (gone > 0.004F) {
						crumble(last, buffer, places[bone], bones.get(bone).sides, bone, gone, color, light, OverlayTexture.NO_OVERLAY, 2);
					} else {
						emit(last, buffer, places[bone], bones.get(bone).sides, color, light, OverlayTexture.NO_OVERLAY, false);
					}
				}
			});
			poses.popPose();
		}
	}

	private static int tint(State state) {
		int light = Math.round(255 * (1 - 0.97F * Math.min(1, Math.max(0, state.black))));
		return Math.round(255 * (1 - Math.max(0, state.fade))) << 24 | light << 16 | light << 8 | Math.min(255, light + Math.round(6 * state.black));
	}

	private static int bright(State state, int light) {
		return state.glow > 0.12F ? LightCoordsUtil.FULL_BRIGHT : light;
	}

	private static int white(State state, int overlay) {
		return state.glow > 0.02F ? OverlayTexture.pack(OverlayTexture.u(Math.min(1, state.glow)), OverlayTexture.v(false)) : overlay;
	}

	private void strange(PoseStack poses, SubmitNodeCollector collector, Matrix4f[] places, State state, int light, int overlay) {
		int color = tint(state), lit = bright(state, light), over = white(state, overlay);
		boolean through = state.fade > 0.004F;
		collector.submitCustomGeometry(poses, through ? RenderTypes.entityTranslucent(texture) : RenderTypes.entityCutout(texture), (last, buffer) -> {
			for (int i = 0; i < places.length; i++) {
				if (state.gone > 0.004F) {
					crumble(last, buffer, places[i], bones.get(i).sides, i, state.gone, color, lit, over, 2);
				} else {
					emit(last, buffer, places[i], bones.get(i).sides, color, lit, over, false);
				}
			}
		});
		if (glow != null) {
			collector.submitCustomGeometry(poses, RenderTypes.entityCutout(glow), (last, buffer) -> {
				for (int i = 0; i < places.length; i++) {
					crumble(last, buffer, places[i], bones.get(i).glowing, i + 999, state.gone, -1, LightCoordsUtil.FULL_BRIGHT, overlay, 1);
				}
			});
		}
	}

	private void faces(PoseStack poses, SubmitNodeCollector collector, Matrix4f[] places, State state, int light, int overlay) {
		if (faces.isEmpty()) {
			return;
		}
		boolean near = poses.last().pose().transformPosition(new Vector3f()).length() < 9;
		int color = tint(state), lit = bright(state, light), over = white(state, overlay);
		for (Face face : faces) {
			Matrix4f place = places[face.bone];
			if (isNothing(place)) {
				continue;
			}
			Identifier picture = near ? face.near : face.far;
			collector.submitCustomGeometry(poses, state.fade > 0.004F ? RenderTypes.entityTranslucent(picture) : RenderTypes.entityCutout(picture), (last, buffer) -> {
				if (state.gone > 0.004F) {
					crumble(last, buffer, place, face.sides, 555, state.gone, color, lit, over, 1);
				} else {
					emit(last, buffer, place, face.sides, color, lit, over, false);
				}
			});
		}
	}

	/** The same as emit, but in little squares, and some of them are missing. The ones about to go are dark. */
	private static void crumble(PoseStack.Pose last, VertexConsumer buffer, Matrix4f place, float[] sides, int seed, float gone, int color, int light, int overlay, int cell) {
		if (sides.length == 0 || isNothing(place)) {
			return;
		}
		int beat = (int) (Util.getMillis() / 90), dark = color & 0xFF000000 | (color >> 16 & 255) / 7 << 16 | (color >> 8 & 255) / 7 << 8 | (color & 255) / 5;
		Vector3f out = new Vector3f();
		Vector3f[] corners = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
		for (int at = 0; at < sides.length; at += SIZE) {
			place.transformDirection(out.set(sides[at + 20], sides[at + 21], sides[at + 22])).normalize();
			for (int i = 0; i < 4; i++) {
				place.transformPosition(corners[i].set(sides[at + i * 3], sides[at + i * 3 + 1], sides[at + i * 3 + 2]));
			}
			int wide = Math.max(1, Math.round(edge(sides, at, 0, 3) * 16 / cell)), high = Math.max(1, Math.round(edge(sides, at, 3, 6) * 16 / cell));
			for (int y = 0; y < high; y++) {
				int from = 0, was = 0;
				for (int x = 0; x <= wide; x++) {
					int kind = 0; // 0 gone, 1 dark, 2 there
					if (x < wide) {
						float much = random(at + seed * 7919, x * 131 + y) + (random(x + beat, y + at) - 0.5F) * 0.06F;
						kind = much < gone ? 0 : much < gone + 0.07F ? 1 : 2;
					}
					if (kind != was) {
						if (was > 0) {
							piece(last, buffer, sides, at, corners, from / (float) wide, x / (float) wide, y / (float) high, (y + 1) / (float) high, was == 1 ? dark : color, light, overlay, out);
						}
						from = x;
						was = kind;
					}
				}
			}
		}
	}

	private static float edge(float[] sides, int at, int one, int two) {
		float x = sides[at + one] - sides[at + two], y = sides[at + one + 1] - sides[at + two + 1], z = sides[at + one + 2] - sides[at + two + 2];
		return (float) Math.sqrt(x * x + y * y + z * z);
	}

	private static void piece(PoseStack.Pose last, VertexConsumer buffer, float[] sides, int at, Vector3f[] corners, float a0, float a1, float h0, float h1, int color, int light, int overlay, Vector3f out) {
		for (int i = 0; i < 4; i++) {
			float a = i == 1 || i == 2 ? a1 : a0, h = i >= 2 ? h1 : h0;
			// Every side is a flat box side, so its corners can simply be mixed.
			float x = corners[0].x + (corners[1].x - corners[0].x) * a + (corners[3].x - corners[0].x) * h, y = corners[0].y + (corners[1].y - corners[0].y) * a + (corners[3].y - corners[0].y) * h,
					z = corners[0].z + (corners[1].z - corners[0].z) * a + (corners[3].z - corners[0].z) * h;
			buffer.addVertex(last, x, y, z).setColor(color).setUv(sides[at + 12] + (sides[at + 14] - sides[at + 12]) * a, sides[at + 13] + (sides[at + 19] - sides[at + 13]) * h).setOverlay(overlay).setLight(light)
					.setNormal(last, out.x, out.y, out.z);
		}
	}

	private static boolean isNothing(Matrix4f place) {
		return Math.abs(place.m00()) + Math.abs(place.m01()) + Math.abs(place.m02()) < 0.004F;
	}
}
