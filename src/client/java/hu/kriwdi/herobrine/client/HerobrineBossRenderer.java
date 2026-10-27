package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Herobrine valódi alakja: másfélszeres méret, világító szem.
 */
public class HerobrineBossRenderer extends HumanoidMobRenderer<HerobrineBossEntity, PlayerModel<HerobrineBossEntity>> {
	private static final ResourceLocation STEVE = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/entity/herobrine_eyes.png"));

	public HerobrineBossRenderer(EntityRendererProvider.Context context) {
		super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.75F);
		this.addLayer(new Eyes(this));
	}

	@Override
	public ResourceLocation getTextureLocation(HerobrineBossEntity entity) {
		return STEVE;
	}

	@Override
	protected void scale(HerobrineBossEntity entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(1.5F, 1.5F, 1.5F);
	}

	private static final class Eyes extends EyesLayer<HerobrineBossEntity, PlayerModel<HerobrineBossEntity>> {
		Eyes(RenderLayerParent<HerobrineBossEntity, PlayerModel<HerobrineBossEntity>> parent) {
			super(parent);
		}

		@Override
		public RenderType renderType() {
			return EYES;
		}
	}
}
