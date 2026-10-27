package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Fehér szem a mob saját fején: megkeresi a modell fej-részét, és annak elülső lapjára rajzol
 * két világító téglalapot. Így a szem a fejjel együtt mozog, és vanilla meg modolt mobokon is a helyén van.
 */
public class WhiteEyesLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
	public WhiteEyesLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		if (state.isInvisible || !WhiteEyesRenderer.hasWhiteEyes(state)) {
			return;
		}
		M model = this.getParentModel();
		ModelPart head = findHead(model);
		if (head == null) {
			WhiteEyesRenderer.markHeadless(state.entityType);
			return; // nincs fej: a világ-térbeli tartalék rajzolja
		}
		ModelPart withCube = head.cubes.isEmpty() ? firstWithCubes(head) : head;
		if (withCube == null) {
			WhiteEyesRenderer.markHeadless(state.entityType);
			return;
		}
		WhiteEyesRenderer.markHeaded(state.entityType);

		poseStack.pushPose();
		head.translateAndRotate(poseStack);
		if (withCube != head) {
			withCube.translateAndRotate(poseStack);
		}
		ModelPart.Cube cube = withCube.cubes.get(0);
		float w = cube.maxX - cube.minX;
		float h = cube.maxY - cube.minY;
		boolean humanoid = model instanceof HumanoidModel<?>;
		float eyeY = cube.minY + h * (humanoid ? 0.5F : 0.38F);
		float centerX = (cube.minX + cube.maxX) / 2F;
		float offset = w * (humanoid ? 0.19F : 0.24F);
		float eyeW = Math.max(1.0F, w * 0.16F);
		float eyeH = Math.max(0.8F, h * 0.11F);
		float z = cube.minZ - 0.05F;

		collector.submitCustomGeometry(poseStack, WhiteEyesRenderer.EYES, (pose, consumer) -> {
			WhiteEyesRenderer.quad(consumer, pose, (centerX - offset) / 16F, eyeY / 16F, z / 16F, eyeW / 16F, eyeH / 16F, -1F);
			WhiteEyesRenderer.quad(consumer, pose, (centerX + offset) / 16F, eyeY / 16F, z / 16F, eyeW / 16F, eyeH / 16F, -1F);
		});
		poseStack.popPose();
	}

	/** A fej-rész megkeresése a modell típusa szerint. */
	private static ModelPart findHead(EntityModel<?> model) {
		try {
			if (model instanceof HeadedModel headed) {
				return headed.getHead();
			}
			return model.root().createPartLookup().apply("head");
		} catch (Exception ignored) {
			return null;
		}
	}

	private static ModelPart firstWithCubes(ModelPart part) {
		for (ModelPart child : part.getAllParts()) {
			if (!child.cubes.isEmpty()) return child;
		}
		return null;
	}
}
