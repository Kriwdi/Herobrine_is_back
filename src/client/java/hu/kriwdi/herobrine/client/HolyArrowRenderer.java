package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.HolyArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HolyArrowRenderer extends ArrowRenderer<HolyArrowEntity> {
	private static final ResourceLocation TEXTURE = HerobrineMod.id("textures/entity/projectiles/holy_arrow.png");

	public HolyArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(HolyArrowEntity entity) {
		return TEXTURE;
	}
}
