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
	private static final java.util.Set<String> BIG = java.util.Set.of("spillar", "ballroom", "ballroom_clock", "great_mirror", "cloth_great", "cloth_side", "loose", "locks");

	ActorRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public BeastRenderer.State createRenderState() {
		return new BeastRenderer.State();
	}

	@Override
	protected AABB getBoundingBoxForCulling(Actor actor, float partial) {
		return actor.getBoundingBox().inflate(actor.move().startsWith("story") || BIG.contains(actor.look()) ? 48 : 16);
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
		BeastRenderer.draw(state, poses, collector);
	}
}
