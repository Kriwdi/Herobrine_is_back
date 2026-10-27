package hu.kriwdi.herobrine.client;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** Verziófüggő kliens-hívások (Minecraft 26.x változat). */
public final class ClientCompat {
	public static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
		return net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal(name);
	}

	public static List<AbstractWidget> widgets(Screen screen) {
		return net.fabricmc.fabric.api.client.screen.v1.Screens.getWidgets(screen);
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		mc.gui.setScreen(screen);
	}

	public static Screen currentScreen(Minecraft mc) {
		return mc.gui.screen();
	}

	public static <T> net.minecraft.client.gui.components.CycleButton.Builder<T> cycleBuilder(
			java.util.function.Function<T, net.minecraft.network.chat.Component> stringifier, T initial) {
		return net.minecraft.client.gui.components.CycleButton.builder(stringifier, initial);
	}

	private ClientCompat() {
	}
}
