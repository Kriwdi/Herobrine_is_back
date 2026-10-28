package hu.kriwdi.herobrine.mixin;

import com.mojang.datafixers.util.Pair;
import hu.kriwdi.herobrine.world.HerobrineBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** A Fehér erdő, az Elhagyott mezők és a Csend-mocsár a sötét erdők, síkságok és mocsarak "furcsább" (negatív weirdness) részein jelenik meg. */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void herobrine$whiteForest(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
			Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
			ResourceKey<Biome> biome, CallbackInfo ci) {
		if (!HerobrineBiomes.whiteForestEnabled() || weirdness.max() > Climate.quantizeCoord(-0.4F)) return;
		ResourceKey<Biome> replacement = biome == Biomes.DARK_FOREST ? HerobrineBiomes.WHITE_FOREST
				: biome == Biomes.PLAINS && humidity.max() <= Climate.quantizeCoord(-0.1F) ? HerobrineBiomes.ABANDONED_FIELDS
				: biome == Biomes.SWAMP ? HerobrineBiomes.SILENCE_SWAMP : null;
		if (replacement == null) return;
		biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), replacement));
		biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), replacement));
		ci.cancel();
	}
}
