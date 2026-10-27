package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Herobrine valódi alakja: játékosméret, világító szem.
 */
public class HerobrineBossRenderer extends HeroHumanoidRenderer<HerobrineBossEntity> {
	public HerobrineBossRenderer(EntityRendererProvider.Context context) {
		super(context, HerobrineRenderer.STEVE, 0.5F, true);
	}
}
