package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;

/** A Sápadt kereskedő: sápadt arc, fehér szemek, hamuszürke köpeny. */
public class PaleTraderRenderer extends WanderingTraderRenderer {
	private static final ResourceLocation TEXTURE = HerobrineMod.id("textures/entity/pale_trader.png");

	public PaleTraderRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(WanderingTrader trader) {
		return TEXTURE;
	}
}
