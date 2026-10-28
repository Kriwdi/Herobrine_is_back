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
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.CULTIST, hu.kriwdi.herobrine.client.rig.Rig.CULTIST);
		EntityRendererRegistry.register(ModEntities.HOLY_WATER, ThrownItemRenderer::new);
		EntityRendererRegistry.register(ModEntities.HOLY_ARROW, HolyArrowRenderer::new);
		EntityRendererRegistry.register(ModEntities.HEROBRINE_BOSS, HerobrineBossRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WARD_TORCH, RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), hu.kriwdi.herobrine.darkness.DarkBlocks.GLOWCAP, hu.kriwdi.herobrine.darkness.DarkBlocks.EYE_STALK,
				hu.kriwdi.herobrine.darkness.DarkBlocks.CRYSTAL_LANTERN, hu.kriwdi.herobrine.darkness.DarkBlocks.ANCIENT_LANTERN,
				hu.kriwdi.herobrine.darkness.DarkBlocks.ASHCOAL_TORCH, hu.kriwdi.herobrine.darkness.DarkBlocks.ASHCOAL_WALL_TORCH);
		BlockRenderLayerMap.INSTANCE.putBlock(hu.kriwdi.herobrine.darkness.DarkBlocks.NIGHT_GLASS, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_DOOR, hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_TRAPDOOR,
				hu.kriwdi.herobrine.world.BiomeBlocks.WITHERED_WHEAT, hu.kriwdi.herobrine.world.BiomeBlocks.DEAD_REEDS, hu.kriwdi.herobrine.world.BiomeBlocks.SOUL_SPROUTS);
		BlockRenderLayerMap.INSTANCE.putBlock(hu.kriwdi.herobrine.world.BiomeBlocks.WHITE_LEAVES, RenderType.cutoutMipped());
		BlockRenderLayerMap.INSTANCE.putBlock(hu.kriwdi.herobrine.world.BiomeBlocks.VOID_GLASS, RenderType.translucent());
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SHADE, hu.kriwdi.herobrine.client.rig.Rig.SHADE);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.CRAWLER, hu.kriwdi.herobrine.client.rig.Rig.CRAWLER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.HAUNTED_MINER, hu.kriwdi.herobrine.client.rig.Rig.HAUNTED_MINER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.KNIGHT, hu.kriwdi.herobrine.client.rig.Rig.KNIGHT);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.EXECUTIONER, hu.kriwdi.herobrine.client.rig.Rig.EXECUTIONER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.STALKER, hu.kriwdi.herobrine.client.rig.Rig.STALKER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LOST_SOUL, hu.kriwdi.herobrine.client.rig.Rig.LOST_SOUL);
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
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SOUL_OWL, hu.kriwdi.herobrine.client.rig.Rig.SOUL_OWL);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ASH_SHEPHERD, hu.kriwdi.herobrine.client.rig.Rig.ASH_SHEPHERD);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.THOUSAND_EYED, hu.kriwdi.herobrine.client.rig.Rig.THOUSAND_EYED);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.GLASS_COLOSSUS, hu.kriwdi.herobrine.client.rig.Rig.GLASS_COLOSSUS);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BEATING_HEART, hu.kriwdi.herobrine.client.rig.Rig.BEATING_HEART);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LAST_KING, hu.kriwdi.herobrine.client.rig.Rig.LAST_KING);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BONE_WORM, hu.kriwdi.herobrine.client.rig.Rig.BONE_WORM);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ABYSSAL, hu.kriwdi.herobrine.client.rig.Rig.ABYSSAL);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SILENT_ONE, hu.kriwdi.herobrine.client.rig.Rig.SILENT_ONE);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.THE_DARKNESS, hu.kriwdi.herobrine.client.rig.Rig.THE_DARKNESS);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LIGHT_MOTH, hu.kriwdi.herobrine.client.rig.Rig.LIGHT_MOTH);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LANTERN_FISH, hu.kriwdi.herobrine.client.rig.Rig.LANTERN_FISH);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SHADOW_WOLF, hu.kriwdi.herobrine.client.rig.Rig.SHADOW_WOLF);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.WATCHING_EYE, hu.kriwdi.herobrine.client.rig.Rig.WATCHING_EYE);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ASH_WANDERER, hu.kriwdi.herobrine.client.rig.Rig.ASH_WANDERER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.GLASS_SPIDER, hu.kriwdi.herobrine.client.rig.Rig.GLASS_SPIDER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.HEART_LEECH, hu.kriwdi.herobrine.client.rig.Rig.HEART_LEECH);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.GHOST_CITIZEN, hu.kriwdi.herobrine.client.rig.Rig.GHOST_CITIZEN);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BONE_SCORPION, hu.kriwdi.herobrine.client.rig.Rig.BONE_SCORPION);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ABYSS_EEL, hu.kriwdi.herobrine.client.rig.Rig.ABYSS_EEL);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.MUTE, hu.kriwdi.herobrine.client.rig.Rig.MUTE);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.BARKGUARD, hu.kriwdi.herobrine.client.rig.Rig.BARKGUARD);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SPIKED_FLOATER, hu.kriwdi.herobrine.client.rig.Rig.SPIKED_FLOATER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LIGHT_EATER, hu.kriwdi.herobrine.client.rig.Rig.LIGHT_EATER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.LIGHT_HUNTER, hu.kriwdi.herobrine.client.rig.Rig.LIGHT_HUNTER);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.ECHO, hu.kriwdi.herobrine.client.rig.Rig.ECHO);
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.NIGHT_STRIDER, hu.kriwdi.herobrine.client.rig.Rig.NIGHT_STRIDER);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(ModEntities.PALE_TRADER, PaleTraderRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(ModEntities.TWISTED_VILLAGER, ctx -> new PaleTraderRenderer(ctx, "twisted_villager"));
		hu.kriwdi.herobrine.client.rig.RigRenderer.register(ModEntities.SOUL_COMPANION, hu.kriwdi.herobrine.client.rig.Rig.SOUL_COMPANION);
		WhiteEyesRenderer.init();
		HauntMusic.init();
		DarknessMusic.init();
		NulliteTooltips.init();
		HauntHud.init();
		DarknessHud.init();
		// Az álomvilág: fehér köd, ég nélkül
		net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry.registerDimensionEffects(hu.kriwdi.herobrine.HerobrineMod.id("dream"),
				new net.minecraft.client.renderer.DimensionSpecialEffects(Float.NaN, false, net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NONE, true, false) {
					@Override
					public net.minecraft.world.phys.Vec3 getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3 color, float brightness) {
						return color;
					}

					@Override
					public boolean isFoggyAt(int x, int y) {
						return true;
					}
				});
		// A Sötétség: nincs ég, sűrű köd
		net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry.registerDimensionEffects(hu.kriwdi.herobrine.HerobrineMod.id("the_darkness"),
				new net.minecraft.client.renderer.DimensionSpecialEffects(Float.NaN, false, net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NONE, false, false) {
					@Override
					public net.minecraft.world.phys.Vec3 getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3 color, float brightness) {
						return color.scale(0.15);
					}

					@Override
					public boolean isFoggyAt(int x, int y) {
						return true;
					}
				});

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
