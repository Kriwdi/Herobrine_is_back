package hu.kriwdi.herobrine.client;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

/** A beállítás-képernyő elérése: gomb a Beállítások menüben, és a /herobrine_config kliens-parancs. */
public final class ConfigAccess {
	private static boolean openNextTick;

	public static void init() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof OptionsScreen) {
				ClientCompat.widgets(screen).add(Button.builder(Component.translatable("config.herobrine_visszateres.button"),
						button -> ClientCompat.setScreen(client, new HerobrineConfigScreen(screen))).bounds(6, 6, 96, 20).build());
			}
		});
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) ->
				dispatcher.register(ClientCompat.literal("herobrine_config").executes(ctx -> {
					openNextTick = true;
					return 1;
				})));
		// A chat bezárása után nyitjuk meg, különben a chat felülírná
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openNextTick && ClientCompat.currentScreen(client) == null) {
				openNextTick = false;
				ClientCompat.setScreen(client, new HerobrineConfigScreen(null));
			}
		});
	}

	private ConfigAccess() {
	}
}
