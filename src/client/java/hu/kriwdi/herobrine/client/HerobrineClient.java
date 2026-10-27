package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class HerobrineClient implements ClientModInitializer {
	private static <T extends net.minecraft.world.entity.Mob> void register(net.minecraft.world.entity.EntityType<T> type, MinionRenderer.Style style) {
		EntityRendererRegistry.register(type, context -> new MinionRenderer<>(context, style));
	}

	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.HEROBRINE, HerobrineRenderer::new);
		EntityRendererRegistry.register(ModEntities.CULTIST, CultistRenderer::new);
		EntityRendererRegistry.register(ModEntities.HOLY_WATER, ThrownItemRenderer::new);
		EntityRendererRegistry.register(ModEntities.HEROBRINE_BOSS, HerobrineBossRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WARD_TORCH, RenderType.cutout());
		register(ModEntities.SHADE, new MinionRenderer.Style("shade", 0.6F, 0.6F, true, true, false));
		register(ModEntities.CRAWLER, new MinionRenderer.Style("crawler", 1.0F, 1.0F, false, true, true));
		register(ModEntities.HAUNTED_MINER, new MinionRenderer.Style("haunted_miner", 1.0F, 1.0F, true, true, false));
		register(ModEntities.KNIGHT, new MinionRenderer.Style("knight", 1.15F, 1.15F, false, true, false));
		register(ModEntities.EXECUTIONER, new MinionRenderer.Style("executioner", 1.8F, 1.8F, false, true, false));
		register(ModEntities.STALKER, new MinionRenderer.Style("stalker", 0.85F, 1.38F, false, true, false));
		register(ModEntities.LOST_SOUL, new MinionRenderer.Style("lost_soul", 0.72F, 0.72F, true, false, false));
		register(ModEntities.CINDER_WRAITH, new MinionRenderer.Style("cinder_wraith", 1.0F, 1.0F, false, true, false));
		register(ModEntities.ASH_CRAWLER, new MinionRenderer.Style("ash_crawler", 1.0F, 1.0F, false, true, true));
		register(ModEntities.BONE_RIDER, new MinionRenderer.Style("bone_rider", 1.0F, 1.0F, false, true, false));
		register(ModEntities.BASALT_GOLEM, new MinionRenderer.Style("basalt_golem", 1.6F, 1.6F, false, true, false));
		register(ModEntities.NULL, new MinionRenderer.Style("null", 1.0F, 1.0F, false, false, false));
		register(ModEntities.NULL_BOSS, new MinionRenderer.Style("null", 1.25F, 1.0F, false, false, false));
		register(ModEntities.GLITCH, new MinionRenderer.Style("glitch", 0.55F, 0.55F, false, true, false));
		register(ModEntities.VOID_WALKER, new MinionRenderer.Style("void_walker", 0.85F, 1.45F, false, false, false));
		register(ModEntities.FRAGMENT, new MinionRenderer.Style("fragment", 0.7F, 0.7F, true, true, false));
		register(ModEntities.NULL_SENTINEL, new MinionRenderer.Style("null_sentinel", 1.5F, 1.5F, false, true, false));
		WhiteEyesRenderer.init();
		HauntMusic.init();
		HauntHud.init();

		// Nyelv kikényszerítése: két beépített resource pack (Beállítások → Resource packok).
		net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(hu.kriwdi.herobrine.HerobrineMod.MOD_ID).ifPresent(container -> {
			net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(
					hu.kriwdi.herobrine.HerobrineMod.id("force_hungarian"), container,
					net.minecraft.network.chat.Component.literal("Herobrine – Magyar"),
					net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL);
			net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(
					hu.kriwdi.herobrine.HerobrineMod.id("force_english"), container,
					net.minecraft.network.chat.Component.literal("Herobrine – English"),
					net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL);
		});
	}
}
