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
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.LightCoordsUtil;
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

	private final Identifier texture, glow;
	private final List<Bone> bones = new ArrayList<>();

	private Sculpt(String name, JsonObject from) {
		texture = DungeonMod.id("textures/entity/" + name + ".png");
		glow = from.has("glows") ? DungeonMod.id("textures/entity/" + name + "_glow.png") : null;
		float wide = from.getAsJsonArray("size").get(0).getAsFloat(), high = from.getAsJsonArray("size").get(1).getAsFloat();
		Map<String, Integer> numbers = new HashMap<>();
		Map<String, List<float[]>> sides = new HashMap<>(), glowing = new HashMap<>();
		for (JsonElement element : from.getAsJsonArray("cubes")) {
			JsonObject cube = element.getAsJsonObject();
			(cube.has("glow") ? glowing : sides).computeIfAbsent(cube.get("bone").getAsString(), key -> new ArrayList<>()).addAll(sides(cube, wide, high));
		}
		for (JsonElement element : from.getAsJsonArray("bones")) {
			JsonObject bone = element.getAsJsonObject();
			String called = bone.get("name").getAsString();
			numbers.put(called, bones.size());
			bones.add(new Bone(called, bone.get("parent").isJsonNull() ? -1 : numbers.get(bone.get("parent").getAsString()), vector(bone.getAsJsonArray("pivot")).div(16),
					vector(bone.getAsJsonArray("rot")).mul((float) Math.PI / 180), flat(sides.get(called)), flat(glowing.get(called))));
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

	private static List<float[]> sides(JsonObject cube, float wide, float high) {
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
			all.add(quad);
		}
		return all;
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
		draw(poses, collector, places, light, overlay);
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
				emit(last, buffer, places[i], bones.get(i).sides, light, overlay, false);
			}
		});
		if (glow != null) {
			collector.submitCustomGeometry(poses, RenderTypes.entityCutout(glow), (last, buffer) -> {
				for (int i = 0; i < places.length; i++) {
					emit(last, buffer, places[i], bones.get(i).glowing, LightCoordsUtil.FULL_BRIGHT, overlay, true);
				}
			});
		}
	}

	private static void emit(PoseStack.Pose last, VertexConsumer buffer, Matrix4f place, float[] sides, int light, int overlay, boolean glows) {
		if (sides.length == 0 || Math.abs(place.m00()) + Math.abs(place.m01()) + Math.abs(place.m02()) < 0.004F) {
			return; // shrunk to nothing
		}
		Vector3f corner = new Vector3f(), out = new Vector3f();
		for (int at = 0; at < sides.length; at += SIZE) {
			place.transformDirection(out.set(sides[at + 20], sides[at + 21], sides[at + 22])).normalize();
			for (int i = 0; i < 4; i++) {
				place.transformPosition(corner.set(sides[at + i * 3], sides[at + i * 3 + 1], sides[at + i * 3 + 2]));
				buffer.addVertex(last, corner.x, corner.y, corner.z).setColor(-1).setUv(sides[at + 12 + i * 2], sides[at + 13 + i * 2]).setOverlay(overlay).setLight(light)
						.setNormal(last, glows ? 0 : out.x, glows ? 1 : out.y, glows ? 0 : out.z);
			}
		}
	}
}
