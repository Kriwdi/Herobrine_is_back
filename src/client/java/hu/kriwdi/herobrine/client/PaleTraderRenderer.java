package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;

/** A Sápadt kereskedő: sápadt arc, fehér szemek, hamuszürke köpeny. */
public class PaleTraderRenderer extends WanderingTraderRenderer {
	private final ResourceLocation texture;

	public PaleTraderRenderer(EntityRendererProvider.Context context) {
		this(context, "pale_trader");
	}

	public PaleTraderRenderer(EntityRendererProvider.Context context, String texture) {
		super(context);
		this.texture = HerobrineMod.id("textures/entity/" + texture + ".png");
	}

	@Override
	public ResourceLocation getTextureLocation(WanderingTrader trader) {
		return texture;
	}
}
