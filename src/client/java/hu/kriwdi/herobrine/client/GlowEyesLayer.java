package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Teljes fényerővel világító fehér szemek (mint a pók szeme).
 */
public class GlowEyesLayer<S extends HeroRenderState, M extends HumanoidModel<S>> extends EyesLayer<S, M> {
	private static final RenderType EYES = RenderTypes.eyes(HerobrineMod.id("textures/entity/herobrine_eyes.png"));

	public GlowEyesLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	public RenderType renderType() {
		return EYES;
	}
}
