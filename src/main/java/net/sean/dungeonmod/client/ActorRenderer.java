package net.sean.dungeonmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.sean.dungeonmod.Actor;

/** Draws someone who's only there to be looked at, the same way as everyone else. */
final class ActorRenderer extends EntityRenderer<Actor, BeastRenderer.State> {
	private static final java.util.Set<String> BIG = java.util.Set.of("library_0", "library_1", "library_2", "library_chalk", "library_floats", "void_floats", "yard_bench_alive", "yard_bench_dead", "yard_far_alive", "yard_far_dead", "tree_alive", "tree_dead", "tree_void", "void_near", "void_far", "scene_floats",
			"spillar", "ballroom", "ballroom_clock", "great_mirror", "cloth_great", "cloth_side", "loose", "locks");

	ActorRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public BeastRenderer.State createRenderState() {
		return new BeastRenderer.State();
	}

	@Override
	protected AABB getBoundingBoxForCulling(Actor actor, float partial) {
		return actor.getBoundingBox().inflate(actor.move().startsWith("story") || BIG.contains(actor.look()) ? 64 : 16);
	}

	@Override
	public void extractRenderState(Actor actor, BeastRenderer.State state, float partial) {
		super.extractRenderState(actor, state, partial);
		state.look = actor.look();
		state.move = actor.move();
		state.stance = "idle";
		state.yaw = net.minecraft.util.Mth.rotLerp(partial, actor.yRotO, actor.getYRot());
		state.size = actor.size();
		state.age = (actor.tickCount + partial) / 20;
		state.seconds = actor.seconds(partial);
		state.since = 99; // no easing in: it was somewhere else before
		state.whole = true;
	}

	@Override
	public void submit(BeastRenderer.State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poses, collector, camera);
		float warp = Rites.warp(1);
		if (warp > 0 && (state.look.startsWith("library_") || state.look.startsWith("yard_") || state.look.startsWith("tree_"))) { // the furniture leans over you, the floor and the warnings on it don't
			float time = net.minecraft.util.Util.getMillis() % 100000 / 1000F;
			poses.pushPose();
			poses.last().pose().mul(new org.joml.Matrix4f().m10(warp * 0.14F * (float) Math.sin(time * 1.1)).m12(warp * 0.1F * (float) Math.cos(time * 0.8)));
			BeastRenderer.draw(state, poses, collector);
			poses.popPose();
			return;
		}
		BeastRenderer.draw(state, poses, collector);
	}
}
