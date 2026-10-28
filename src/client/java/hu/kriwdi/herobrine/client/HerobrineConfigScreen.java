package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.config.HerobrineConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

/**
 * Beállítások játékon belül (a JSON fájl helyett): kapcsolók és csúszkák a legfontosabb értékekhez.
 * Elérhető: Beállítások → "Herobrine…" gomb, a /herobrine_config parancs, és (ha telepítve van) a Mod Menu.
 */
public class HerobrineConfigScreen extends Screen {
	private static final String K = "config.herobrine.";
	private final Screen parent;

	public HerobrineConfigScreen(Screen parent) {
		super(Component.translatable(K + "title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		HerobrineConfig c = HerobrineConfig.get();
		int w = 150;
		int left = this.width / 2 - w - 5, right = this.width / 2 + 5;
		int y = 32, row = 24;
		int titleWidth = this.font.width(this.title);
		this.addRenderableWidget(new StringWidget((this.width - titleWidth) / 2, 10, titleWidth, 12, this.title, this.font));

		toggle(left, y, w, "naturalHaunting", c.naturalHaunting, v -> c.naturalHaunting = v);
		toggle(right, y, w, "worldChanges", c.worldChanges, v -> c.worldChanges = v);
		y += row;
		toggle(left, y, w, "jumpscares", c.jumpscares, v -> c.jumpscares = v);
		toggle(right, y, w, "corruption", c.corruption, v -> c.corruption = v);
		y += row;
		toggle(left, y, w, "hauntMusic", c.hauntMusic, v -> c.hauntMusic = v);
		toggle(right, y, w, "screenEffects", c.screenEffects, v -> c.screenEffects = v);
		y += row;
		toggle(left, y, w, "fluctuation", c.fluctuation, v -> c.fluctuation = v);
		this.addRenderableWidget(ClientCompat.<String>cycleBuilder(mode -> Component.translatable(K + "hudMode." + mode), c.hudMode)
				.withValues("always", "journal", "off")
				.create(right, y, w, 20, Component.translatable(K + "hudMode"), (button, value) -> c.hudMode = value));
		y += row;
		slider(left, y, w, "appearanceMultiplier", c.appearanceMultiplier, 0, 3, v -> c.appearanceMultiplier = (float) v);
		slider(right, y, w, "oddityMultiplier", c.oddityMultiplier, 0, 3, v -> c.oddityMultiplier = (float) v);
		y += row;
		slider(left, y, w, "dailyGrowth", c.dailyGrowth, 0, 10, v -> c.dailyGrowth = (float) v);
		slider(right, y, w, "structureFrequency", c.structureFrequency, 0, 1, v -> c.structureFrequency = (float) v);
		y += row;
		slider(left, y, w, "netherMultiplier", c.netherMultiplier, 1, 3, v -> c.netherMultiplier = (float) v);
		slider(right, y, w, "screenEffectStrength", c.screenEffectStrength, 0, 1, v -> c.screenEffectStrength = (float) v);
		y += row;
		toggle(left, y, w, "whiteForestBiome", c.whiteForestBiome, v -> c.whiteForestBiome = v);
		toggle(right, y, w, "bloodMoon", c.bloodMoon, v -> c.bloodMoon = v);
		y += row;
		this.addRenderableWidget(ClientCompat.<String>cycleBuilder(mode -> Component.translatable(K + "difficultyPreset." + mode), c.difficultyPreset)
				.withValues("easy", "normal", "nightmare")
				.create(left, y, w, 20, Component.translatable(K + "difficultyPreset"), (button, value) -> c.difficultyPreset = value));
		toggle(right, y, w, "allowPlayerOptOut", c.allowPlayerOptOut, v -> c.allowPlayerOptOut = v);
		y += row;
		toggle(left, y, w, "omens", c.omens, v -> c.omens = v);
		toggle(right, y, w, "paleTrader", c.paleTrader, v -> c.paleTrader = v);
		y += row;
		toggle(left, y, w, "dreams", c.dreams, v -> c.dreams = v);
		toggle(right, y, w, "disguise", c.disguise, v -> c.disguise = v);

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
	}

	private void toggle(int x, int y, int w, String key, boolean value, Consumer<Boolean> setter) {
		this.addRenderableWidget(CycleButton.onOffBuilder(value)
				.create(x, y, w, 20, Component.translatable(K + key), (button, v) -> setter.accept(v)));
	}

	private void slider(int x, int y, int w, String key, double value, double min, double max, DoubleConsumer setter) {
		this.addRenderableWidget(new Slider(x, y, w, key, value, min, max, setter));
	}

	@Override
	public void onClose() {
		HerobrineConfig.save();
		if (this.minecraft != null) ClientCompat.setScreen(this.minecraft, parent);
	}

	private static final class Slider extends AbstractSliderButton {
		private final String key;
		private final double min, max;
		private final DoubleConsumer setter;

		Slider(int x, int y, int w, String key, double value, double min, double max, DoubleConsumer setter) {
			super(x, y, w, 20, Component.empty(), Mth.clamp((value - min) / (max - min), 0, 1));
			this.key = key;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private double real() {
			return Math.round((min + (max - min) * this.value) * 20.0) / 20.0;
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.translatable(K + key).append(": " + String.format(java.util.Locale.ROOT, "%.2f", real())));
		}

		@Override
		protected void applyValue() {
			setter.accept(real());
		}
	}
}
