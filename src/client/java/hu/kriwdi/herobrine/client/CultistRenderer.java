package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.CultistEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class CultistRenderer extends HeroHumanoidRenderer<CultistEntity> {
	public CultistRenderer(EntityRendererProvider.Context context) {
		super(context, HerobrineMod.id("textures/entity/cultist.png"), 0.5F, true);
	}
}
