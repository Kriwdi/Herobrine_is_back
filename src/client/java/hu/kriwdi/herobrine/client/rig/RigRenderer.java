package hu.kriwdi.herobrine.client.rig;

import com.mojang.blaze3d.vertex.PoseStack;
import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.HashSet;
import java.util.Set;

/** Saját modellű mobok renderere (1.21.1): a geometria és az animáció a közös Rig-ben van. */
public class RigRenderer<T extends Mob> extends MobRenderer<T, RigRenderer.Model<T>> {
	private static final Set<ModelLayerLocation> LAYERS = new HashSet<>();

	public static class Model<T extends Mob> extends HierarchicalModel<T> implements ArmedModel {
		private final ModelPart root;
		private final Rig rig;
		private final RigParts parts;
		private final RigPose pose = new RigPose();

		Model(ModelPart root, Rig rig) {
			super(rig.translucent ? RenderType::entityTranslucent : RenderType::entityCutoutNoCull);
			this.root = root;
			this.rig = rig;
			this.parts = new RigParts(root);
		}

		@Override
		public ModelPart root() {
			return root;
		}

		@Override
		public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
			pose.fill(entity, entity.getAttackAnim(partialTick));
		}

		@Override
		public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			this.root().getAllParts().forEach(ModelPart::resetPose);
			pose.age = ageInTicks;
			pose.walkPos = limbSwing;
			pose.walkSpeed = limbSwingAmount;
			pose.headYaw = netHeadYaw;
			pose.headPitch = headPitch;
			rig.animate(parts, pose);
		}

		@Override
		public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
			if (rig.isArmed()) rig.translateToHand(root, parts, arm == HumanoidArm.RIGHT, poseStack);
		}
	}

	private final Rig rig;
	private final ResourceLocation texture;

	public RigRenderer(EntityRendererProvider.Context context, Rig rig) {
		super(context, new Model<>(context.bakeLayer(rig.layer), rig), rig.shadow);
		this.rig = rig;
		this.texture = HerobrineMod.id("textures/entity/rig/" + rig.mesh + ".png");
		if (rig.isArmed()) this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
		if (rig.glow) {
			RenderType glowType = RenderType.eyes(HerobrineMod.id("textures/entity/rig/" + rig.mesh + "_glow.png"));
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return glowType;
				}
			});
		}
	}

	public static <T extends Mob> void register(EntityType<T> type, Rig rig) {
		if (LAYERS.add(rig.layer)) EntityModelLayerRegistry.registerModelLayer(rig.layer, rig.definition::get);
		EntityRendererRegistry.register(type, context -> new RigRenderer<>(context, rig));
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return texture;
	}

	@Override
	protected void scale(T entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(rig.scale, rig.scale, rig.scale);
	}
}
