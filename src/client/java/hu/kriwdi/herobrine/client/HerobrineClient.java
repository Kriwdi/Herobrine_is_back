package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HerobrineClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.HEROBRINE, HerobrineRenderer::new);
		EntityRendererRegistry.register(ModEntities.CULTIST, CultistRenderer::new);
		WhiteEyesRenderer.init();
	}
}
