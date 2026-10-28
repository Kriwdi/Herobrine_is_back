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
		EntityRendererRegistry.register(ModEntities.HOLY_ARROW, HolyArrowRenderer::new);
		EntityRendererRegistry.register(ModEntities.HEROBRINE_BOSS, HerobrineBossRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WARD_TORCH, RenderType.cutout());
		register(ModEntities.SHADE, new MinionRenderer.Style("shade", 0.6F, 0.6F, true, true, false));
		register(ModEntities.CRAWLER, new MinionRenderer.Style("crawler", 1.0F, 1.0F, false, true, true));
		register(ModEntities.HAUNTED_MINER, new MinionRenderer.Style("haunted_miner", 1.0F, 1.0F, true, true, false));
		register(ModEntities.KNIGHT, new MinionRenderer.Style("knight", 1.15F, 1.15F, false, true, false));
		register(ModEntities.EXECUTIONER, new MinionRenderer.Style("executioner", 1.8F, 1.8F, false, true, false));
		register(ModEntities.STALKER, new MinionRenderer.Style("stalker", 0.85F, 1.38F, false, true, false));
		register(ModEntities.LOST_SOUL, new MinionRenderer.Style("lost_soul", 0.72F, 0.72F, true, false, false));
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.CINDER_WRAITH, hu.kriwdi.herobrine.client.rig.Rig.CINDER_WRAITH);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ASH_CRAWLER, hu.kriwdi.herobrine.client.rig.Rig.ASH_CRAWLER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BONE_RIDER, hu.kriwdi.herobrine.client.rig.Rig.BONE_RIDER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BASALT_GOLEM, hu.kriwdi.herobrine.client.rig.Rig.BASALT_GOLEM);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.NULL, hu.kriwdi.herobrine.client.rig.Rig.NULL);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.NULL_BOSS, hu.kriwdi.herobrine.client.rig.Rig.NULL_BOSS);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.GLITCH, hu.kriwdi.herobrine.client.rig.Rig.GLITCH);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.VOID_WALKER, hu.kriwdi.herobrine.client.rig.Rig.VOID_WALKER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.FRAGMENT, hu.kriwdi.herobrine.client.rig.Rig.FRAGMENT);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.NULL_SENTINEL, hu.kriwdi.herobrine.client.rig.Rig.NULL_SENTINEL);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SHADOW_CROW, hu.kriwdi.herobrine.client.rig.Rig.SHADOW_CROW);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SOUL_COMPANION, hu.kriwdi.herobrine.client.rig.Rig.SOUL_COMPANION);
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
