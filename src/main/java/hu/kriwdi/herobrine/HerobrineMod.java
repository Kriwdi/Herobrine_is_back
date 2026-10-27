package hu.kriwdi.herobrine;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.command.HerobrineCommand;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Altar;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.haunt.Scheduler;
import hu.kriwdi.herobrine.world.ModFeatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HerobrineMod implements ModInitializer {
	public static final String MOD_ID = "herobrine_visszateres";
	public static final Logger LOGGER = LoggerFactory.getLogger("Herobrine");

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		HerobrineConfig.load();
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModFeatures.init();
		Corruption.init();

		UseBlockCallback.EVENT.register(Altar::onUseBlock);
		ServerTickEvents.END_SERVER_TICK.register(HauntDirector::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Scheduler.clear();
			HauntDirector.reset();
			Corruption.reset();
			hu.kriwdi.herobrine.entity.HerobrineBossEntity.reset();
		});
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				HerobrineCommand.register(dispatcher));

		LOGGER.info("Herobrine visszatért.");
	}
}
