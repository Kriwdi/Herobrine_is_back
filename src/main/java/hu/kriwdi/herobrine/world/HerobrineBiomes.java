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
 */
public final class HerobrineBiomes {
	public static final ResourceKey<Biome> WHITE_FOREST = key("white_forest");
	public static final ResourceKey<Biome> ASH_WASTES = key("ash_wastes");
	public static final ResourceKey<Biome> NULL_WASTES = key("null_wastes");

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, HerobrineMod.id(name));
	}

	public static void init() {
		NetherBiomes.addNetherBiome(ASH_WASTES, Climate.parameters(0.3F, -0.45F, 0.0F, 0.0F, 0.0F, 0.0F, 0.12F));
		TheEndBiomes.addHighlandsBiome(NULL_WASTES, 0.35);
		TheEndBiomes.addMidlandsBiome(NULL_WASTES, NULL_WASTES, 1.0);
		TheEndBiomes.addBarrensBiome(NULL_WASTES, NULL_WASTES, 1.0);
	}

	/** A Fehér erdő a sötét erdők kb. negyedét váltja fel (a beállításokban kikapcsolható). */
	public static boolean whiteForestEnabled() {
		return HerobrineConfig.get().whiteForestBiome;
	}

	private HerobrineBiomes() {
	}
}
