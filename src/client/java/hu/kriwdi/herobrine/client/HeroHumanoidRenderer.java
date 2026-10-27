package hu.kriwdi.herobrine.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/**
 * Közös alap: emberalakú (játékos) modell, saját textúra, világító fehér szem.
 */
public class HeroHumanoidRenderer<T extends Mob> extends HumanoidMobRenderer<T, HeroRenderState, HumanoidModel<HeroRenderState>> {
	protected final Identifier texture;

	public HeroHumanoidRenderer(EntityRendererProvider.Context context, Identifier texture, float shadow, boolean eyes) {
		this(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), texture, shadow, eyes);
	}

	protected HeroHumanoidRenderer(EntityRendererProvider.Context context, HumanoidModel<HeroRenderState> model, Identifier texture, float shadow, boolean eyes) {
		super(context, model, shadow);
		this.texture = texture;
		if (eyes) {
			this.addLayer(new GlowEyesLayer<>(this));
		}
	}

	@Override
	public HeroRenderState createRenderState() {
		return new HeroRenderState();
	}

	@Override
	public Identifier getTextureLocation(HeroRenderState state) {
		return texture;
	}
}
