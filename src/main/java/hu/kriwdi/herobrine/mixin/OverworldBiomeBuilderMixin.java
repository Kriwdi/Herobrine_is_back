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

/** A Fehér erdő a sötét erdők "furcsább" (negatív weirdness) részein jelenik meg. */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void herobrine$whiteForest(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
			Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
			ResourceKey<Biome> biome, CallbackInfo ci) {
		if (biome == Biomes.DARK_FOREST && weirdness.max() <= Climate.quantizeCoord(-0.4F) && HerobrineBiomes.whiteForestEnabled()) {
			biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), HerobrineBiomes.WHITE_FOREST));
			biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), HerobrineBiomes.WHITE_FOREST));
			ci.cancel();
		}
	}
}
