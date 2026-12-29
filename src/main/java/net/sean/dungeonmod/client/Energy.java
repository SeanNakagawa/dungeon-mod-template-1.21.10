package net.sean.dungeonmod.client;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sean.dungeonmod.Vanguard;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The force a Vanguard has stored, on their arms: first only a glow around the hands, then gauntlets and shoulder pads that take shape
 * with holes in them, and with a full charge almost solid, wavering energy. Nothing is worn, and with no charge nothing is there.
 */
public final class Energy {
	/** One box of it on the right arm, in the model's pixels from the shoulder with y down. The left arm has the mirror image. */
	private record Part(float x, float y, float z, float w, float h, float d, float flare, float tip, boolean flame, boolean pad, float late) {
	}

	private static final Part[] PARTS = {
			new Part(-1, 8.7F, 0, 5.7F, 4.4F, 5.7F, 0, 0, false, false, -0.12F), // hand
			new Part(-1, 4.6F, 0, 5.2F, 5.6F, 5.2F, 0.34F, 0, false, false, 0), // forearm
			new Part(-1, 0.9F, 0, 6.6F, 5, 6.6F, 0.25F, 0, true, false, 0.05F), // what burns off its edge
			new Part(-1.9F, -1.7F, 0, 6.2F, 2.6F, 6.6F, 0, 2.6F, false, true, 0.03F), // shoulder
			new Part(-2.2F, -3.9F, 0, 5, 2, 5.4F, 0, 2.6F, false, true, 0.08F),
			new Part(-2.3F, -5.4F, 0, 5.6F, 6, 5.8F, 0, 2, true, true, 0.08F)};

	private static final class Shown {
		private float before, now;
		private final Vec3[] hands = new Vec3[2];
		private long handsAt, layered;
	}

	private static final Map<Integer, Shown> ALL = new HashMap<>();
	private static Vec3 camera = Vec3.ZERO;

	private Energy() {
	}

	static void clear() {
		ALL.clear();
	}

	/** For testing: how charged someone's arms look, from 0 to 1. */
	public static float shown(Player player) {
		Shown shown = ALL.get(player.getId());
		return shown == null ? 0 : shown.now;
	}

	static void tick(Minecraft client) {
		ALL.keySet().removeIf(id -> client.level.getEntity(id) == null);
		long time = System.currentTimeMillis();
		for (AbstractClientPlayer player : client.level.players()) {
			float to = Vanguard.energy(player) / 100F;
			Shown shown = ALL.get(player.getId());
			if (shown == null) {
				if (to <= 0) {
					continue;
				}
				shown = new Shown();
				ALL.put(player.getId(), shown);
			}
			shown.before = shown.now;
			shown.now += Math.max(-0.2F, Math.min(0.07F, to - shown.now)); // builds up, and leaves within a quarter of a second
			if (shown.now <= 0 && shown.before <= 0) {
				ALL.remove(player.getId());
				continue;
			}
			if (time - shown.handsAt < 200 && shown.now > 0.01F) {
				for (Vec3 hand : shown.hands) {
					if (hand != null && player.getRandom().nextFloat() < 0.25F + 0.6F * shown.now) {
						Force.ember(hand);
					}
				}
			}
		}
	}

	static void register() {
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer<?> avatar) {
				registrationHelper.register(new Layer(avatar));
			}
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			camera = context.levelState().cameraRenderState.pos;
			Minecraft client = Minecraft.getInstance();
			if (client.player == null || !client.options.getCameraType().isFirstPerson() || !ALL.containsKey(client.player.getId())) {
				return;
			}
			Shown shown = ALL.get(client.player.getId());
			if (System.currentTimeMillis() - shown.layered < 100) {
				return; // the arms you see through your own eyes are the model's, and those already have it
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true), charge = shown.before + (shown.now - shown.before) * partial;
			PoseStack poses = context.poseStack();
			Vec3 look = client.player.getViewVector(partial), eye = client.player.getEyePosition(partial).subtract(camera);
			double yaw = Math.toRadians(client.player.getViewYRot(partial));
			Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw)), up = right.cross(look);
			if (WeaponMotion.weapon(client.player) != null && WeaponMotion.of(client.player) != null) { // the arms are really there, so it goes along with them
				float[][] now = WeaponMotion.of(client.player).at(partial, true);
				for (boolean left : new boolean[] {false, true}) {
					float[] arm = now[left ? Poses.LEFT_ARM : Poses.RIGHT_ARM];
					Vector3f zero = spot(client.player, arm, 0, 0, 0, partial), x = spot(client.player, arm, -0.75F, 0, 0, partial).sub(zero), y = spot(client.player, arm, 0, -1, 0, partial).sub(zero), z = spot(client.player, arm, 0, 0, 0.75F, partial).sub(zero);
					Matrix4f place = new Matrix4f(new Matrix3f(x, y, z)).setTranslation(zero);
					context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> arm(pose, buffer, place, charge, left, false));
				}
				return;
			}
			for (int side : new int[] {1, -1}) {
				// Low in both corners, the arm pointing in from outside.
				Vec3 hand = eye.add(look.scale(0.62)).add(right.scale(0.4 * side)).add(up.scale(-0.36)), elbow = eye.add(look.scale(0.18)).add(right.scale(0.56 * side)).add(up.scale(-0.6));
				Vector3f down = hand.subtract(elbow).toVector3f().normalize(), across = right.toVector3f().mul(-side);
				across.sub(new Vector3f(down).mul(across.dot(down))).normalize();
				Vector3f deep = new Vector3f(across).cross(down);
				Matrix4f place = new Matrix4f().translate((float) hand.x, (float) hand.y, (float) hand.z).mul(new Matrix4f(new Matrix3f(across, down, deep))).scale(0.44F).translate(1 / 16F, -8.7F / 16, 0);
				context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(), (pose, buffer) -> arm(pose, buffer, place, charge, false, false));
			}
		});
	}

	/** A spot on an arm of a WeaponMotion pose, compared to the camera. */
	private static Vector3f spot(Player player, float[] arm, float x, float y, float z, float partial) {
		return WeaponMotion.world(player, Poses.turn(arm).transform(new Vector3f(x, y, z)).add(arm[0], arm[1], arm[2]), partial, true).subtract(camera).toVector3f();
	}

	/** On the model, so it goes wherever the arms go. */
	private static final class Layer extends RenderLayer<AvatarRenderState, PlayerModel> {
		Layer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
			Shown shown = ALL.get(state.id);
			Minecraft client = Minecraft.getInstance();
			if (shown == null || state.isInvisible || client.player == null) {
				return;
			}
			boolean own = state.id == client.player.getId(), eyes = own && client.options.getCameraType().isFirstPerson();
			if (own && client.gui.screen() != null && eyes) {
				return; // that's the small one in the inventory
			}
			if (eyes) {
				shown.layered = System.currentTimeMillis();
			}
			float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true), charge = shown.before + (shown.now - shown.before) * partial;
			for (int i = 0; i < 2; i++) {
				boolean left = i == 1;
				poses.pushPose();
				(left ? getParentModel().leftArm : getParentModel().rightArm).translateAndRotate(poses);
				Vector3f hand = poses.last().pose().transformPosition(new Vector3f(left ? 1 / 16F : -1 / 16F, 9 / 16F, 0));
				shown.hands[i] = camera.add(hand.x, hand.y, hand.z);
				Matrix4f place = new Matrix4f(poses.last().pose()); // worked out here, and drawn as it is
				collector.submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (pose, buffer) -> arm(pose, buffer, place, charge, left, !eyes));
				poses.popPose();
			}
			shown.handsAt = eyes ? 0 : System.currentTimeMillis();
		}
	}

	// ---- Drawing ----

	private static float ease(float t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	private static float step(float from, float to, float at) {
		return ease((at - from) / (to - from));
	}

	private static float hash(int x, int y, int z) {
		int n = x * 374761393 + y * 668265263 + z * 1274126177;
		n = (n ^ n >>> 13) * 1103515245;
		return ((n ^ n >>> 16) & 0xFFFF) / 65535F;
	}

	private static float mix(float a, float b, float t) {
		return a + (b - a) * t;
	}

	private static float noise(float x, float y, float z) {
		int i = (int) Math.floor(x), j = (int) Math.floor(y), k = (int) Math.floor(z);
		float a = x - i, b = y - j, c = z - k;
		a = a * a * (3 - 2 * a);
		b = b * b * (3 - 2 * b);
		c = c * c * (3 - 2 * c);
		return mix(mix(mix(hash(i, j, k), hash(i + 1, j, k), a), mix(hash(i, j + 1, k), hash(i + 1, j + 1, k), a), b),
				mix(mix(hash(i, j, k + 1), hash(i + 1, j, k + 1), a), mix(hash(i, j + 1, k + 1), hash(i + 1, j + 1, k + 1), a), b), c);
	}

	private static void arm(PoseStack.Pose pose, VertexConsumer buffer, Matrix4f place, float charge, boolean left, boolean pads) {
		if (charge < 0.015F) {
			return;
		}
		float time = (float) (Force.seconds() % 1000), glow = ease(charge / 0.3F);
		// The first of it: soft light around the hand, which never leaves.
		for (int i = 0; i < 3; i++) {
			float more = 0.7F + i * 0.9F + 0.25F * (float) Math.sin(time * 5 + i * 1.7F);
			box(pose, buffer, place, new Part(-1, 8.9F, 0, 4.4F + more * 2, 3.6F + more * 2, 4.4F + more * 2, 0, 0, false, false, 0), left, time, i * 3.1F, 0, 0, 0.005F, (0.17F - 0.045F * i) * glow);
		}
		for (int i = 0; i < PARTS.length; i++) {
			Part part = PARTS[i];
			if (part.pad && !pads) {
				continue;
			}
			float from = 0.24F + part.late, form = ease((charge - from) / (0.72F + part.late * 0.8F - from));
			if (form > 0.01F) {
				box(pose, buffer, place, part, left, time, i * 7.3F + (left ? 40 : 0), form, step(0.72F, 1, charge), (0.012F + 0.006F * charge) * (part.flame ? 1.8F : 1), 0);
			}
		}
	}

	/** One box, made of small squares that each have a color and see-throughness of their own. With an aura it's only a soft light. */
	private static void box(PoseStack.Pose pose, VertexConsumer buffer, Matrix4f place, Part part, boolean left, float time, float seed, float form, float solid, float wave, float aura) {
		float w = part.w / 2, h = part.h / 2, d = part.d / 2;
		int nx = Math.round(part.w), ny = Math.max(2, Math.round(part.h)), nz = Math.round(part.d);
		if (!part.flame) {
			side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {-w, -h, -d}, new float[] {2 * w, 0, 0}, new float[] {0, 0, 2 * d}, nx, nz);
			side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {-w, h, -d}, new float[] {0, 0, 2 * d}, new float[] {2 * w, 0, 0}, nz, nx);
		}
		side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {-w, -h, -d}, new float[] {0, 2 * h, 0}, new float[] {2 * w, 0, 0}, ny, nx);
		side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {-w, -h, d}, new float[] {2 * w, 0, 0}, new float[] {0, 2 * h, 0}, nx, ny);
		side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {-w, -h, -d}, new float[] {0, 0, 2 * d}, new float[] {0, 2 * h, 0}, nz, ny);
		side(pose, buffer, place, part, left, time, seed, form, solid, wave, aura, new float[] {w, -h, -d}, new float[] {0, 2 * h, 0}, new float[] {0, 0, 2 * d}, ny, nz);
	}

	/** The corners go around so that along cross up points out. */
	private static void side(PoseStack.Pose pose, VertexConsumer buffer, Matrix4f place, Part part, boolean left, float time, float seed, float form, float solid, float wave, float aura,
			float[] corner, float[] along, float[] up, int many, int high) {
		Vector3f[] row = new Vector3f[many + 1], next = new Vector3f[many + 1];
		for (int j = 0; j <= high; j++) {
			for (int i = 0; i <= many; i++) {
				float a = i / (float) many, b = j / (float) high;
				next[i] = place.transformPosition(bend(part, corner[0] + along[0] * a + up[0] * b, corner[1] + along[1] * a + up[1] * b, corner[2] + along[2] * a + up[2] * b, left, time, wave));
			}
			if (j > 0) {
				for (int i = 0; i < many; i++) {
					Vector3f p = row[i], q = row[i + 1], r = next[i + 1], s = next[i];
					Vector3f out = new Vector3f(q).sub(p).cross(new Vector3f(s).sub(p));
					if (out.dot(p) * (left ? -1 : 1) >= 0) { // the camera is at 0, 0, 0. Turned the other way around on the left arm
						continue;
					}
					float a = (i + 0.5F) / many, b = (j - 0.5F) / high;
					int color = aura > 0 ? (int) (aura * 255) << 24 | 0xFF7A1E : color(part, corner[0] + along[0] * a + up[0] * b, corner[1] + along[1] * a + up[1] * b, corner[2] + along[2] * a + up[2] * b, time, seed, form, solid);
					if (color >>> 24 < 4) {
						continue;
					}
					for (Vector3f v : new Vector3f[] {p, q, r, s}) {
						buffer.addVertex(pose, v.x, v.y, v.z).setColor(color);
					}
				}
			}
			Vector3f[] swap = row;
			row = next;
			next = swap;
		}
	}

	/** Wider toward the shoulder, tipped up on the outside, and never quite still. */
	private static Vector3f bend(Part part, float x, float y, float z, boolean left, float time, float wave) {
		float k = 0.5F - y / part.h, wide = 1 + part.flare * k * k, bx = x * wide, bz = z * wide, by = y;
		if (part.tip > 0) {
			float out = 0.5F - x / part.w;
			by -= out * out * part.tip;
		}
		float far = Math.max(0.01F, (float) Math.sqrt(bx * bx + by * by + bz * bz));
		float off = (float) (Math.sin(-y * 1.15 - time * 7.5 + x * 0.8) + 0.6 * Math.sin(-y * 2.3 - time * 11 + z * 1.3)) * wave * 16 / far;
		float px = part.x + bx * (1 + off);
		return new Vector3f((left ? -px : px) / 16, (part.y + by * (1 + off)) / 16, (part.z + bz * (1 + off)) / 16);
	}

	private static int color(Part part, float x, float y, float z, float time, float seed, float form, float solid) {
		float up = -y, n = 0.62F * noise(x * 0.42F + seed, up * 0.3F - time * 2.6F, z * 0.42F) + 0.38F * noise(x * 0.9F + seed, up * 0.7F - time * 4.4F, z * 0.9F + time * 0.7F);
		float hole = step(1.02F - form * 1.02F - 0.04F, 1.22F - form * 1.02F, n + solid * 0.35F), alpha;
		if (part.flame) {
			float high = up / part.h + 0.5F;
			alpha = hole * step(high - 0.12F, high + 0.12F, n * 1.15F - 0.04F) * 0.5F * form;
		} else {
			alpha = hole * mix(0.42F * form, 0.9F, solid);
		}
		float bright = Math.max(0, Math.min(1, n * 1.25F - 0.12F + 0.1F * solid)), warm = step(0.2F, 0.55F, bright), hot = step(0.62F, 0.86F, bright) * (0.45F + 0.55F * solid);
		float r = mix(mix(0.80F, 1, warm), 1, hot), g = mix(mix(0.24F, 0.50F, warm), 0.80F, hot), b = mix(mix(0.03F, 0.10F, warm), 0.42F, hot);
		float shade = 0.9F + 0.14F * Math.max(-0.5F, Math.min(1, up / part.h));
		return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | (int) (Math.min(1, r * shade) * 255) << 16 | (int) (Math.min(1, g * shade) * 255) << 8 | (int) (Math.min(1, b * shade) * 255);
	}
}
