package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

import java.util.Iterator;
import java.util.Map;

/**
 * Fehér szem a mob saját fején: megkeresi a modell fej-részét, és annak elülső lapjára rajzol
 * két világító téglalapot. Így a szem a fejjel együtt mozog, és vanilla meg modolt mobokon is a helyén van.
 */
public class WhiteEyesLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/misc/white.png"));

	public WhiteEyesLayer(RenderLayerParent<T, M> parent) {
		super(parent);
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount,
					   float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		if (!WhiteEyesRenderer.hasWhiteEyes(entity) || entity.isInvisible()) {
			return;
		}
		ModelPart head = findHead(this.getParentModel());
		if (head == null) {
			return; // nincs fej: a világ-térbeli tartalék rajzolja
		}
		ModelPart.Cube cube = null;
		poseStack.pushPose();
		head.translateAndRotate(poseStack);
		ModelPart withCube = head;
		if (head.cubes.isEmpty()) {
			// a fej csak egy tároló: az első kockás gyerek az igazi fej
			withCube = firstWithCubes(head, 3);
			if (withCube == null) {
				poseStack.popPose();
				return;
			}
			withCube.translateAndRotate(poseStack);
		}
		cube = withCube.cubes.get(0);

		float w = cube.maxX - cube.minX;
		float h = cube.maxY - cube.minY;
		boolean humanoid = this.getParentModel() instanceof HumanoidModel<?>;
		float eyeY = cube.minY + h * (humanoid ? 0.5F : 0.38F);
		float centerX = (cube.minX + cube.maxX) / 2F;
		float offset = w * (humanoid ? 0.19F : 0.24F);
		float eyeW = Math.max(1.0F, w * 0.16F);
		float eyeH = Math.max(0.8F, h * 0.11F);
		float z = cube.minZ - 0.05F;

		VertexConsumer consumer = buffer.getBuffer(EYES);
		PoseStack.Pose pose = poseStack.last();
		quad(consumer, pose, (centerX - offset) / 16F, eyeY / 16F, z / 16F, eyeW / 16F, eyeH / 16F);
		quad(consumer, pose, (centerX + offset) / 16F, eyeY / 16F, z / 16F, eyeW / 16F, eyeH / 16F);
		poseStack.popPose();
		WhiteEyesRenderer.markRendered(entity);
	}

	/** A fej-rész megkeresése a modell típusa szerint. */
	private static ModelPart findHead(EntityModel<?> model) {
		try {
			if (model instanceof HeadedModel headed) {
				return headed.getHead();
			}
			if (model instanceof AgeableListModel<?> ageable) {
				Iterator<ModelPart> parts = ageable.headParts().iterator();
				if (parts.hasNext()) return parts.next();
			}
			if (model instanceof HierarchicalModel<?> hierarchical) {
				return findNamed(hierarchical.root(), "head", 4);
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	private static ModelPart findNamed(ModelPart part, String name, int depth) {
		if (depth < 0) return null;
		for (Map.Entry<String, ModelPart> entry : part.children.entrySet()) {
			if (entry.getKey().equals(name)) return entry.getValue();
		}
		for (ModelPart child : part.children.values()) {
			ModelPart found = findNamed(child, name, depth - 1);
			if (found != null) return found;
		}
		return null;
	}

	private static ModelPart firstWithCubes(ModelPart part, int depth) {
		if (depth < 0) return null;
		for (ModelPart child : part.children.values()) {
			if (!child.cubes.isEmpty()) return child;
		}
		for (ModelPart child : part.children.values()) {
			ModelPart found = firstWithCubes(child, depth - 1);
			if (found != null) return found;
		}
		return null;
	}

	private static void quad(VertexConsumer consumer, PoseStack.Pose pose, float cx, float cy, float z, float w, float h) {
		Matrix4f m = pose.pose();
		float x0 = cx - w / 2F, x1 = cx + w / 2F, y0 = cy - h / 2F, y1 = cy + h / 2F;
		vertex(consumer, pose, m, x0, y0, z, 0, 0);
		vertex(consumer, pose, m, x0, y1, z, 0, 1);
		vertex(consumer, pose, m, x1, y1, z, 1, 1);
		vertex(consumer, pose, m, x1, y0, z, 1, 0);
		vertex(consumer, pose, m, x1, y0, z, 1, 0);
		vertex(consumer, pose, m, x1, y1, z, 1, 1);
		vertex(consumer, pose, m, x0, y1, z, 0, 1);
		vertex(consumer, pose, m, x0, y0, z, 0, 0);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f m, float x, float y, float z, float u, float v) {
		consumer.addVertex(m, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightTexture.FULL_BRIGHT)
				.setNormal(pose, 0F, 0F, -1F);
	}
}
