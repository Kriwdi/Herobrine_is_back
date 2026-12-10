package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;

/** A Sápadt kereskedő: sápadt arc, fehér szemek, hamuszürke köpeny. */
public class PaleTraderRenderer extends WanderingTraderRenderer {
	private final Identifier texture;
	/** Nappali kinézet (ha van): a torz falusi nappal szinte normálisnak tűnik, éjjel fehér a szeme. */
	private final Identifier dayTexture;

	public PaleTraderRenderer(EntityRendererProvider.Context context) {
		this(context, "pale_trader");
	}

	public PaleTraderRenderer(EntityRendererProvider.Context context, String texture) {
		super(context);
		this.texture = HerobrineMod.id("textures/entity/" + texture + ".png");
		this.dayTexture = texture.equals("twisted_villager") ? HerobrineMod.id("textures/entity/twisted_villager_day.png") : null;
	}

	@Override
	public Identifier getTextureLocation(VillagerRenderState state) {
		var level = net.minecraft.client.Minecraft.getInstance().level;
		if (dayTexture != null && level != null && !hu.kriwdi.herobrine.compat.Compat.isDark(level)) return dayTexture;
		return texture;
	}
}
