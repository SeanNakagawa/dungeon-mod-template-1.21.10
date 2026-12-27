package net.sean.dungeonmod.client;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.sean.dungeonmod.Dummy;
import org.joml.Vector3f;

/** Draws the training dummies, and rocks them when they're hit. */
final class DummyRenderer extends EntityRenderer<Dummy, DummyRenderer.State> {
	static final class State extends EntityRenderState {
		private String look;
		private float yaw, flash;
		private float[] lean;
	}

	private final Map<String, Sculpt> looks = new HashMap<>();

	DummyRenderer(EntityRendererProvider.Context context) {
		super(context);
		shadowRadius = 0.5F;
		for (String look : Dummy.LOOKS) {
			looks.put(look, Sculpt.load(context.getResourceManager(), look));
		}
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Dummy dummy, State state, float partial) {
		super.extractRenderState(dummy, state, partial);
		state.look = dummy.look();
		state.yaw = dummy.getYRot();
		state.lean = dummy.lean(partial);
		state.flash = dummy.hurtTime > 6 ? 0.35F : 0;
	}

	@Override
	public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, poses, collector, camera);
		poses.pushPose();
		poses.mulPose(Axis.YP.rotationDegrees(180 - state.yaw));
		// Its front is -z, so leaning forward is a turn below zero.
		float[] lean = state.lean;
		Sculpt.Pose pose = new Sculpt.Pose(Map.of("body", new Vector3f(-lean[0], 0, -lean[1]), "head", new Vector3f(-lean[2] * 1.4F, 0, -lean[3] * 1.4F)));
		looks.get(state.look).submit(poses, collector, pose, state.lightCoords, OverlayTexture.pack(OverlayTexture.u(state.flash), OverlayTexture.v(false)));
		poses.popPose();
	}
}
