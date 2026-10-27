package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Herobrine valódi alakja: játékosméret, világító szem, saját animációk.
 */
public class HerobrineBossRenderer extends HeroHumanoidRenderer<HerobrineBossEntity> {
	public HerobrineBossRenderer(EntityRendererProvider.Context context) {
		super(context, new BossModel(context.bakeLayer(ModelLayers.PLAYER)), HerobrineRenderer.STEVE, 0.5F, true);
	}

	@Override
	public void extractRenderState(HerobrineBossEntity entity, HeroRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.anim = entity.getAnim();
	}
}
