package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class HerobrineClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.HEROBRINE, HerobrineRenderer::new);
		EntityRendererRegistry.register(ModEntities.CULTIST, CultistRenderer::new);
		EntityRendererRegistry.register(ModEntities.HOLY_WATER, ThrownItemRenderer::new);
		EntityRendererRegistry.register(ModEntities.HEROBRINE_BOSS, HerobrineBossRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WARD_TORCH, RenderType.cutout());
		WhiteEyesRenderer.init();
	}
}
