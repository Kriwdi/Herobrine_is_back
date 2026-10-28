package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.HolyArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

public class HolyArrowRenderer extends ArrowRenderer<HolyArrowEntity, ArrowRenderState> {
	private static final Identifier TEXTURE = HerobrineMod.id("textures/entity/projectiles/holy_arrow.png");

	public HolyArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected Identifier getTextureLocation(ArrowRenderState state) {
		return TEXTURE;
	}

	@Override
	public ArrowRenderState createRenderState() {
		return new ArrowRenderState();
	}
}
