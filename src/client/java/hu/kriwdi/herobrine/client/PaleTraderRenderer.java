package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;

/** A Sápadt kereskedő: sápadt arc, fehér szemek, hamuszürke köpeny. */
public class PaleTraderRenderer extends WanderingTraderRenderer {
	private static final Identifier TEXTURE = HerobrineMod.id("textures/entity/pale_trader.png");

	public PaleTraderRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public Identifier getTextureLocation(VillagerRenderState state) {
		return TEXTURE;
	}
}
