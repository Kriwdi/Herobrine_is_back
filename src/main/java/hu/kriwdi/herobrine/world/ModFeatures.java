package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.world.feature.ChamberFeature;
import hu.kriwdi.herobrine.world.feature.CrossFeature;
import hu.kriwdi.herobrine.world.feature.NetherAltarFeature;
import hu.kriwdi.herobrine.world.feature.NetherTowerFeature;
import hu.kriwdi.herobrine.world.feature.SacrificeCircleFeature;
import hu.kriwdi.herobrine.world.feature.ShrineFeature;
import hu.kriwdi.herobrine.world.feature.VillageFeature;
import hu.kriwdi.herobrine.world.feature.WatchtowerFeature;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A Herobrine struktúrák regisztrálása. A gyakoriságot a
 * data/herobrine/worldgen/placed_feature fájlok adják.
 */
public final class ModFeatures {
	/** Név -> feature, a /herobrine epit parancshoz is. */
	public static final Map<String, HeroFeature> ALL = new LinkedHashMap<>();

	public static void init() {
		overworld("shrine", new ShrineFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("cross", new CrossFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("watchtower", new WatchtowerFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("village", new VillageFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("chamber", new ChamberFeature(), GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
		overworld("graveyard", new hu.kriwdi.herobrine.world.feature.GraveyardFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("obelisk", new hu.kriwdi.herobrine.world.feature.ObeliskFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("haunted_mine", new hu.kriwdi.herobrine.world.feature.HauntedMineFeature(), GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
		overworld("temple", new hu.kriwdi.herobrine.world.feature.TempleFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		nether("soul_prison", new hu.kriwdi.herobrine.world.feature.SoulPrisonFeature());
		nether("nether_tower", new NetherTowerFeature());
		nether("nether_altar", new NetherAltarFeature());
		nether("sacrifice_circle", new SacrificeCircleFeature());
		nether("skull", new hu.kriwdi.herobrine.world.feature.SkullFeature());
		overworld("camp", new hu.kriwdi.herobrine.world.feature.CampFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		overworld("white_forest", new hu.kriwdi.herobrine.world.feature.WhiteForestFeature(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION);
		overworld("well", new hu.kriwdi.herobrine.world.feature.WellFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		ocean("sunken_shrine", new hu.kriwdi.herobrine.world.feature.SunkenShrineFeature());
		end("null_monolith", new hu.kriwdi.herobrine.world.feature.end.NullMonolithFeature());
		end("broken_chunk", new hu.kriwdi.herobrine.world.feature.end.BrokenChunkFeature());
		end("void_temple", new hu.kriwdi.herobrine.world.feature.end.VoidTempleFeature());
		// A biomok talaja és növényzete (a biom JSON-ok hivatkoznak rájuk)
		register("white_forest_ground", new hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain.WhiteGround());
		register("white_forest_trees", new hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain.WhiteTrees());
		register("ash_wastes_ground", new hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain.AshGround());
		register("null_wastes_ground", new hu.kriwdi.herobrine.world.feature.biome.BiomeTerrain.NullGround());
		overworld("twisted_village", new hu.kriwdi.herobrine.world.feature.TwistedVillageFeature(), GenerationStep.Decoration.SURFACE_STRUCTURES);
		// A Sötétség
		end("ancient_gate", new hu.kriwdi.herobrine.world.feature.darkness.GateFeatures.AncientGate());
		register("exit_gate", new hu.kriwdi.herobrine.world.feature.darkness.GateFeatures.ExitGate());
		register("ashen_plain_decor", new hu.kriwdi.herobrine.world.feature.darkness.DarknessTerrain.AshenPlain());
		register("shadow_forest_decor", new hu.kriwdi.herobrine.world.feature.darkness.DarknessTerrain.ShadowForest());
		register("field_of_eyes_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.FieldOfEyes());
		register("glass_spikes_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.GlassSpikes());
		register("heartbeat_swamp_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.HeartbeatSwamp());
		register("ruin_city_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.RuinCity());
		register("bone_desert_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.BoneDesert());
		register("black_ocean_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.BlackOcean());
		register("silence_zone_decor", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.SilenceZone());
		register("darkness_ores", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.Ores(0.12F));
		register("darkness_ores_rich", new hu.kriwdi.herobrine.world.feature.darkness.BiomeDecor.Ores(0.9F));
		// Ércek
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, placed("shadowite_ore"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.SOUL_SAND_VALLEY), GenerationStep.Decoration.UNDERGROUND_ORES, placed("soul_crystal_ore"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.END_HIGHLANDS,
				net.minecraft.world.level.biome.Biomes.END_MIDLANDS, net.minecraft.world.level.biome.Biomes.SMALL_END_ISLANDS,
				net.minecraft.world.level.biome.Biomes.END_BARRENS), GenerationStep.Decoration.UNDERGROUND_ORES, placed("null_shard_ore"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.END_HIGHLANDS,
				net.minecraft.world.level.biome.Biomes.END_MIDLANDS, net.minecraft.world.level.biome.Biomes.SMALL_END_ISLANDS,
				net.minecraft.world.level.biome.Biomes.END_BARRENS, HerobrineBiomes.NULL_WASTES), GenerationStep.Decoration.UNDERGROUND_ORES, placed("nullite_ore"));
	}

	private static void overworld(String name, HeroFeature feature, GenerationStep.Decoration step) {
		register(name, feature);
		if (HeroStructures.MODES.containsKey(name)) return;
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), step, placed(name));
	}

	/** Csak a külső End-szigeteken (a fő sziget kimarad). */
	private static void end(String name, HeroFeature feature) {
		register(name, feature);
		if (HeroStructures.MODES.containsKey(name)) return;
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(net.minecraft.world.level.biome.Biomes.END_HIGHLANDS,
				net.minecraft.world.level.biome.Biomes.END_MIDLANDS, net.minecraft.world.level.biome.Biomes.SMALL_END_ISLANDS,
				net.minecraft.world.level.biome.Biomes.END_BARRENS), GenerationStep.Decoration.SURFACE_STRUCTURES, placed(name));
	}

	/** Csak óceán biomokban, a tengerfenéken. */
	private static void ocean(String name, HeroFeature feature) {
		register(name, feature);
		if (HeroStructures.MODES.containsKey(name)) return;
		BiomeModifications.addFeature(BiomeSelectors.tag(net.minecraft.tags.BiomeTags.IS_OCEAN), GenerationStep.Decoration.SURFACE_STRUCTURES, placed(name));
	}

	private static void nether(String name, HeroFeature feature) {
		register(name, feature);
		if (HeroStructures.MODES.containsKey(name)) return;
		BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(), GenerationStep.Decoration.SURFACE_STRUCTURES, placed(name));
	}

	private static void register(String name, HeroFeature feature) {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, HerobrineMod.id(name), feature.codec());
		ALL.put(name, feature);
	}

	private static ResourceKey<net.minecraft.world.level.levelgen.placement.PlacedFeature> placed(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, HerobrineMod.id(name));
	}

	private ModFeatures() {
	}
}
