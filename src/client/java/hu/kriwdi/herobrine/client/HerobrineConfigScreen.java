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

	/** Egy cella a rácsban: a pozíció és szélesség alapján létrehozza a widgetet. */
	private interface Cell {
		void place(int x, int y, int w);
	}

	private final java.util.List<Cell> cells = new java.util.ArrayList<>();

	@Override
	protected void init() {
		HerobrineConfig c = HerobrineConfig.get();
		cells.clear();
		int titleWidth = this.font.width(this.title);
		this.addRenderableWidget(new StringWidget((this.width - titleWidth) / 2, 10, titleWidth, 12, this.title, this.font));

		toggle("naturalHaunting", c.naturalHaunting, v -> c.naturalHaunting = v);
		toggle("worldChanges", c.worldChanges, v -> c.worldChanges = v);
		toggle("jumpscares", c.jumpscares, v -> c.jumpscares = v);
		toggle("corruption", c.corruption, v -> c.corruption = v);
		toggle("hauntMusic", c.hauntMusic, v -> c.hauntMusic = v);
		toggle("screenEffects", c.screenEffects, v -> c.screenEffects = v);
		toggle("fluctuation", c.fluctuation, v -> c.fluctuation = v);
		cells.add((x, y, w) -> this.addRenderableWidget(ClientCompat.<String>cycleBuilder(mode -> Component.translatable(K + "hudMode." + mode), c.hudMode)
				.withValues("always", "journal", "off")
				.create(x, y, w, 20, Component.translatable(K + "hudMode"), (button, value) -> c.hudMode = value)));
		slider("appearanceMultiplier", c.appearanceMultiplier, 0, 3, v -> c.appearanceMultiplier = (float) v);
		slider("oddityMultiplier", c.oddityMultiplier, 0, 3, v -> c.oddityMultiplier = (float) v);
		slider("dailyGrowth", c.dailyGrowth, 0, 10, v -> c.dailyGrowth = (float) v);
		slider("structureFrequency", c.structureFrequency, 0, 1, v -> c.structureFrequency = (float) v);
		slider("netherMultiplier", c.netherMultiplier, 1, 3, v -> c.netherMultiplier = (float) v);
		slider("screenEffectStrength", c.screenEffectStrength, 0, 1, v -> c.screenEffectStrength = (float) v);
		toggle("whiteForestBiome", c.whiteForestBiome, v -> c.whiteForestBiome = v);
		toggle("bloodMoon", c.bloodMoon, v -> c.bloodMoon = v);
		cells.add((x, y, w) -> this.addRenderableWidget(ClientCompat.<String>cycleBuilder(mode -> Component.translatable(K + "difficultyPreset." + mode), c.difficultyPreset)
				.withValues("quiet", "easy", "normal", "nightmare")
				.create(x, y, w, 20, Component.translatable(K + "difficultyPreset"), (button, value) -> c.difficultyPreset = value)));
		cells.add((x, y, w) -> this.addRenderableWidget(ClientCompat.<String>cycleBuilder(mode -> Component.translatable(K + "lightning." + mode), c.lightning)
				.withValues("on", "harmless", "off")
				.create(x, y, w, 20, Component.translatable(K + "lightning"), (button, value) -> c.lightning = value)));
		toggle("allowPlayerOptOut", c.allowPlayerOptOut, v -> c.allowPlayerOptOut = v);
		toggle("omens", c.omens, v -> c.omens = v);
		toggle("paleTrader", c.paleTrader, v -> c.paleTrader = v);
		toggle("dreams", c.dreams, v -> c.dreams = v);
		toggle("disguise", c.disguise, v -> c.disguise = v);
		toggle("sharedHaunt", c.sharedHaunt, v -> c.sharedHaunt = v);
		toggle("hauntLog", c.hauntLog, v -> c.hauntLog = v);
		toggle("streamerMode", c.streamerMode, v -> c.streamerMode = v);

		// Rács: annyi oszlop, hogy kis ablakban is kiférjen a "Kész" gomb fölé.
		int top = 30, row = 22, available = this.height - top - 36;
		int cols = 2;
		while (cols < 4 && (cells.size() + cols - 1) / cols * row > available) cols++;
		int w = Math.min(150, (this.width - 20) / cols - 6);
		int total = cols * w + (cols - 1) * 8;
		int x0 = (this.width - total) / 2;
		for (int i = 0; i < cells.size(); i++) {
			cells.get(i).place(x0 + (i % cols) * (w + 8), top + (i / cols) * row, w);
		}

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
	}

	private void toggle(String key, boolean value, Consumer<Boolean> setter) {
		cells.add((x, y, w) -> this.addRenderableWidget(CycleButton.onOffBuilder(value)
				.create(x, y, w, 20, Component.translatable(K + key), (button, v) -> setter.accept(v))));
	}

	private void slider(String key, double value, double min, double max, DoubleConsumer setter) {
		cells.add((x, y, w) -> this.addRenderableWidget(new Slider(x, y, w, key, value, min, max, setter)));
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
