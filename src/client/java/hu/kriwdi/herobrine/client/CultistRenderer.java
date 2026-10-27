package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.CultistEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class CultistRenderer extends HumanoidMobRenderer<CultistEntity, PlayerModel<CultistEntity>> {
	private static final ResourceLocation TEXTURE = HerobrineMod.id("textures/entity/cultist.png");
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/entity/herobrine_eyes.png"));

	public CultistRenderer(EntityRendererProvider.Context context) {
		super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
		this.addLayer(new Eyes(this));
	}

	@Override
	public ResourceLocation getTextureLocation(CultistEntity entity) {
		return TEXTURE;
	}

	private static final class Eyes extends EyesLayer<CultistEntity, PlayerModel<CultistEntity>> {
		Eyes(RenderLayerParent<CultistEntity, PlayerModel<CultistEntity>> parent) {
			super(parent);
		}

		@Override
		public RenderType renderType() {
			return EYES;
		}
	}
}
