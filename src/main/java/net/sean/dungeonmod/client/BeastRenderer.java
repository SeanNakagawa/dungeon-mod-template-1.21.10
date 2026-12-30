package net.sean.dungeonmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.sean.dungeonmod.Beast;
import net.sean.dungeonmod.DungeonMod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Draws everything that lives in the Overgrown Catacombs. */
final class BeastRenderer extends EntityRenderer<Beast, BeastRenderer.State> {
	private static final Identifier STRAND = DungeonMod.id("textures/entity/strand.png");

	static final class State extends EntityRenderState {
		String look = "", move = "", stance = "idle";
		float yaw, size, age, step, going, seconds, since;
		boolean hurt, whole;
		String[] aura;
		float auraSeconds;
	}

	BeastRenderer(EntityRendererProvider.Context context) {
		super(context);
		shadowRadius = 0.6F;
		Moves.prepare(context.getResourceManager());
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	protected AABB getBoundingBoxForCulling(Beast beast, float partial) {
		return beast.drawn();
	}

	@Override
	public void extractRenderState(Beast beast, State state, float partial) {
		super.extractRenderState(beast, state, partial);
		state.look = beast.look();
		state.move = beast.move();
		state.yaw = Mth.rotLerp(partial, beast.yBodyRotO, beast.yBodyRot);
		state.size = beast.getScale() * beast.kind().size;
		state.age = (beast.tickCount + partial) / 20 + beast.getId() % 97 * 0.37F; // so a group doesn't breathe in step
		state.step = beast.step(partial);
		state.going = beast.going(partial);
		state.seconds = beast.seconds(partial);
		state.since = beast.ticksSince(partial);
		state.hurt = beast.hurtTime > 0 && !beast.kind().label.isEmpty();
		state.stance = beast.stance();
		state.whole = false;
		state.aura = beast.aura();
		state.auraSeconds = beast.auraSeconds(partial);
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poses, collector, camera);
		draw(state, poses, collector);
		if (state.aura != null && !state.move.equals("hidden")) {
			Moves moves = Moves.of(state.aura[0]);
			Matrix4f[][] pose = moves.pose("idle", 0, 0, 0, state.aura[1], state.auraSeconds, 1);
			poses.pushPose();
			poses.rotate(Axis.YP.rotationDegrees(180 - Float.parseFloat(state.aura[2])));
			poses.scale(Float.parseFloat(state.aura[3]), 1 + (Float.parseFloat(state.aura[3]) - 1) * 0.4F, Float.parseFloat(state.aura[3]));
			for (int i = 0; i < pose.length; i++) {
				moves.models[i].submit(poses, collector, pose[i], LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
			}
			poses.popPose();
		}
	}

	static void draw(State state, PoseStack poses, SubmitNodeCollector collector) {
		if (state.move.equals("hidden")) {
			return;
		}
		Moves moves = Moves.of(state.look);
		Moves.Move move = moves.get(state.move);
		// In within three ticks, and out over the last four of the move, unless it stays like that.
		float strength = move == null ? 0 : Math.min(1, state.since / 3);
		if (state.whole) {
			strength = move == null ? 0 : 1;
		} else if (move != null && !move.loops() && !state.move.startsWith("death") && !state.move.equals("burst") && !state.move.equals("collapse") && !state.move.equals("off") && !state.move.equals("cut") && !state.move.equals("vanish")) {
			strength = Math.min(strength, Mth.clamp((move.length() - state.seconds) * 5, 0, 1));
		}
		Matrix4f[][] pose = moves.pose(state.stance, state.age, state.step, state.going, state.move, state.seconds, strength);
		poses.pushPose();
		poses.rotate(Axis.YP.rotationDegrees(180 - state.yaw));
		poses.scale(state.size, state.size, state.size);
		int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(state.hurt));
		for (int i = 0; i < pose.length; i++) {
			moves.models[i].submit(poses, collector, pose[i], state.lightCoords, overlay);
		}
		if (state.look.startsWith("choir")) {
			web(moves, pose, state, poses, collector);
		} else if (state.look.startsWith("seraph_") && !state.look.equals("seraph_rest")) {
			strings(moves, pose, state, poses, collector);
		} else if (state.look.startsWith("gravehook") && state.move.equals("hook")) {
			Vector3f arm = moves.joint(pose, "arm_2"), hook = moves.joint(pose, "hook");
			arm = arm == null ? moves.joint(pose, "arm_0") : arm;
			if (arm.distance(hook) > 1.7F) { // the root that lets it fly
				strand(poses, collector, new Vector3f(arm), new Vector3f(hook), 0.1F, 0.3F, 0.5F, state);
			}
		}
		poses.popPose();
	}

	private static final String[] PIECES = {"leg_r", "leg_l", "arm_r", "fore_l", "head"};
	private static final float[] BREAKS = {0.52F, 0.52F, 0.42F, 0.32F, 0.36F};

	/** What moves the Seraph: strings up into the ceiling, and the vines across each break in the stone. The one you can cut is red. */
	private static void strings(Moves moves, Matrix4f[][] pose, State state, PoseStack poses, SubmitNodeCollector collector) {
		int next = state.look.charAt(7) - '0';
		boolean open = state.stance.equals("weak") || state.move.equals("weak");
		collector.submitCustomGeometry(poses, RenderTypes.entityCutout(Growths.TEXTURE), (last, buffer) -> {
			for (int i = 0; i < PIECES.length; i++) {
				if (moves.scale(pose, "j_" + PIECES[i]) < 0.05F || moves.scale(pose, PIECES[i]) < 0.05F) {
					continue;
				}
				boolean red = open && i == next;
				float beat = red ? 0.75F + 0.25F * (float) Math.sin(state.age * 7) : 1;
				int color = red ? 0xFF000000 | (int) (255 * beat) << 16 | (int) (70 * beat) << 8 | (int) (55 * beat) : -1;
				for (int k = 0; k < 9; k++) {
					double turn = k * 2.4 + i, far = BREAKS[i] * (0.4 + 0.6 * (k * 37 % 10) / 10.0), turned = turn + 0.5 + (k * 53 % 10) / 12.0;
					Vector3f a = moves.point(pose, "j_" + PIECES[i], (float) (Math.cos(turn) * far), -0.12F, (float) (Math.sin(turn) * far)),
							b = moves.point(pose, PIECES[i], (float) (Math.cos(turned) * far), 0.12F, (float) (Math.sin(turned) * far));
					Growths.vine(last, buffer, a, b, 0.05F + k % 3 * 0.025F, Math.max(0, 0.1F - a.distance(b) * 0.03F), red ? Growths.BONE : k % 3 == 0 ? Growths.VINE : Growths.ROOT, color, red ? Growths.BRIGHT : state.lightCoords, k % 4 == 1, k + i * 9);
				}
			}
			boolean held = moves.scale(pose, "vines") > 0.05F;
			for (String[] string : moves.strings()) {
				boolean body = string[1].equals("torso");
				if (body ? !held : moves.scale(pose, "j_" + string[1]) < 0.05F || moves.scale(pose, string[1]) < 0.05F) {
					continue;
				}
				Vector3f from = moves.joint(pose, string[0]), to = moves.joint(pose, string[2]);
				to.sub(from).mul(1.32F).add(from); // up into the leaves
				boolean last_ = open && next == 5 && body;
				Growths.vine(last, buffer, from, to, last_ ? 0.075F : 0.045F, 0, last_ ? Growths.BONE : string[0].hashCode() % 2 == 0 ? Growths.VINE : Growths.ROOT, last_ ? 0xFFFF4637 : -1, last_ ? Growths.BRIGHT : state.lightCoords, false, string[0].hashCode());
			}
		});
	}

	/** What holds the Choir together, and what everyone in it pulls on. Thin and pale where it's stretched. */
	private static void web(Moves moves, Matrix4f[][] pose, State state, PoseStack poses, SubmitNodeCollector collector) {
		if (state.move.startsWith("death") && state.seconds > 2.4F) {
			return; // they've torn by then
		}
		java.util.List<Vector3f> ties = new java.util.ArrayList<>();
		for (int i = 0; moves.joint(pose, "tie_" + i) != null; i++) {
			ties.add(moves.joint(pose, "tie_" + i));
		}
		for (int i = 0; i < ties.size(); i++) {
			Vector3f here = ties.get(i);
			strand(poses, collector, new Vector3f(here), new Vector3f(ties.get((i + 1) % ties.size())), 0.05F, 0.22F, 0, state);
			strand(poses, collector, new Vector3f(here), new Vector3f(ties.get((i + 3) % ties.size())), 0.03F, 0.14F, 0, state);
			strand(poses, collector, new Vector3f(here), new Vector3f(here.x * 0.35F, 0.5F, here.z * 0.35F), 0.045F, 0.05F, 0, state);
		}
	}

	/** A thin square rope between two points, hanging through a little. picture is which half of the texture. */
	private static void strand(PoseStack poses, SubmitNodeCollector collector, Vector3f from, Vector3f to, float thick, float sag, float picture, State state) {
		float long_ = from.distance(to), hang = Math.max(0, sag * (1.6F - long_ * 0.5F)) + 0.04F;
		collector.submitCustomGeometry(poses, RenderTypes.entityCutout(STRAND), (last, buffer) -> {
			int pieces = 8;
			Vector3f a = new Vector3f(from), b = new Vector3f();
			for (int i = 1; i <= pieces; i++) {
				float part = i / (float) pieces;
				from.lerp(to, part, b);
				b.y -= (float) Math.sin(part * Math.PI) * hang;
				Vector3f way = new Vector3f(b).sub(a), side = new Vector3f(way).cross(0, 1, 0);
				if (side.lengthSquared() < 1.0E-6F) {
					side.set(1, 0, 0);
				}
				side.normalize(thick * (0.6F + 0.8F * Math.abs(part - 0.5F)));
				Vector3f up = new Vector3f(side).cross(way).normalize(side.length());
				face(last, buffer, a, b, side, up, picture, state.lightCoords);
				face(last, buffer, a, b, up, new Vector3f(side).negate(), picture, state.lightCoords);
				a.set(b);
			}
		});
	}

	/** Both sides of one flat piece, and the one across from it. */
	private static void face(PoseStack.Pose last, VertexConsumer buffer, Vector3f a, Vector3f b, Vector3f wide, Vector3f out, float picture, int light) {
		for (int side = -1; side <= 1; side += 2) {
			float x = out.x * side, y = out.y * side, z = out.z * side;
			Vector3f[] corners = {new Vector3f(a).sub(wide).add(x, y, z), new Vector3f(a).add(wide).add(x, y, z), new Vector3f(b).add(wide).add(x, y, z), new Vector3f(b).sub(wide).add(x, y, z)};
			for (int i = 0; i < 4; i++) {
				int at = side > 0 ? i : 3 - i;
				buffer.addVertex(last, corners[at].x, corners[at].y, corners[at].z).setColor(-1).setUv(picture + (at == 0 || at == 3 ? 0.02F : 0.48F), at < 2 ? 0 : 1).setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light).setNormal(last, x / out.length(), y / out.length(), z / out.length());
			}
		}
	}
}
