package hu.kriwdi.herobrine.world;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.fabricmc.fabric.api.biome.v1.NetherBiomes;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/**
 * A mod biomjai (mind megtalálható /locate biome paranccsal):
 * - Fehér erdő (overworld): a sötét erdők egy részének helyén (mixin a vanilla biom-építőbe, más modokkal is megfér).
 * - Hamupuszta (Nether): szürke hamutalaj, csontfák, hamueső.
 * - Null-puszta (End, külső szigetek): sötét, "hibás" talaj, glitch-oszlopok.
 * - Elhagyott mezők és Csend-mocsár (overworld, a síkságok és mocsarak egy része helyén).
 * - Áldozati mezők, Obszidián katedrálisvölgy, Lelkek erdeje (Nether).
 * - Üres pusztaság, Leégett End-erdő (End, külső szigetek).
 */
public final class HerobrineBiomes {
	public static final ResourceKey<Biome> WHITE_FOREST = key("white_forest");
	public static final ResourceKey<Biome> ASH_WASTES = key("ash_wastes");
	public static final ResourceKey<Biome> NULL_WASTES = key("null_wastes");
	public static final ResourceKey<Biome> ABANDONED_FIELDS = key("abandoned_fields");
	public static final ResourceKey<Biome> SILENCE_SWAMP = key("silence_swamp");
	public static final ResourceKey<Biome> SACRIFICIAL_FIELDS = key("sacrificial_fields");
	public static final ResourceKey<Biome> CATHEDRAL_VALLEY = key("obsidian_cathedral_valley");
	public static final ResourceKey<Biome> SOUL_FOREST = key("forest_of_souls");
	public static final ResourceKey<Biome> EMPTY_WASTELAND = key("empty_wasteland");
	public static final ResourceKey<Biome> BURNT_END_FOREST = key("burnt_end_forest");

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, HerobrineMod.id(name));
	}

	public static void init() {
		NetherBiomes.addNetherBiome(ASH_WASTES, Climate.parameters(0.3F, -0.45F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12F));
		TheEndBiomes.addHighlandsBiome(NULL_WASTES, 0.35);
		TheEndBiomes.addMidlandsBiome(NULL_WASTES, NULL_WASTES, 1.0);
		TheEndBiomes.addBarrensBiome(NULL_WASTES, NULL_WASTES, 1.0);
		NetherBiomes.addNetherBiome(SACRIFICIAL_FIELDS, Climate.parameters(0.55F, -0.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
		NetherBiomes.addNetherBiome(CATHEDRAL_VALLEY, Climate.parameters(-0.35F, 0.35F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
		NetherBiomes.addNetherBiome(SOUL_FOREST, Climate.parameters(-0.2F, -0.65F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08F));
		TheEndBiomes.addHighlandsBiome(EMPTY_WASTELAND, 0.25);
		TheEndBiomes.addMidlandsBiome(EMPTY_WASTELAND, EMPTY_WASTELAND, 1.0);
		TheEndBiomes.addBarrensBiome(EMPTY_WASTELAND, EMPTY_WASTELAND, 1.0);
		TheEndBiomes.addHighlandsBiome(BURNT_END_FOREST, 0.25);
		TheEndBiomes.addMidlandsBiome(BURNT_END_FOREST, BURNT_END_FOREST, 1.0);
		TheEndBiomes.addBarrensBiome(BURNT_END_FOREST, BURNT_END_FOREST, 1.0);
	}

	/** A Fehér erdő a sötét erdők kb. negyedét váltja fel (a beállításokban kikapcsolható). */
	public static boolean whiteForestEnabled() {
		return HerobrineConfig.get().whiteForestBiome;
	}

	private HerobrineBiomes() {
	}
}
