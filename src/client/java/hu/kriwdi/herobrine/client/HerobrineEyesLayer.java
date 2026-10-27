package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;

/**
 * Teljes fényerővel világító fehér szemek (mint a pók szeme).
 */
public class HerobrineEyesLayer extends EyesLayer<HerobrineEntity, PlayerModel<HerobrineEntity>> {
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/entity/herobrine_eyes.png"));

	public HerobrineEyesLayer(RenderLayerParent<HerobrineEntity, PlayerModel<HerobrineEntity>> parent) {
		super(parent);
	}

	@Override
	public RenderType renderType() {
		return EYES;
	}
}
