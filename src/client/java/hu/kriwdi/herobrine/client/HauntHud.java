package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.network.HauntSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Kísértés-mérő a képernyő sarkában: Herobrine haragja 0-100, a fázis neve és színe.
 * Configban állítható (hudMode): "always" = mindig, "journal" = ha nálad van a napló, "off" = soha.
 */
public final class HauntHud {
	private static boolean received;
	private static float level;
	private static float shown;
	private static int phase;
	private static boolean angry;
	private static boolean appeased;
	private static int flags;
	/** A legutóbbi szerver-frissítés ideje (ms): a némítás csak friss adattal él. */
	private static long lastSync;
	/** A fehér köd látható erőssége (0-1), lassan követi a szerver jelzését. */
	private static float fogAmount;

	public static int flags() {
		return flags;
	}
	/** Trend: +1 nő, -1 csökken, 0 áll. A legutóbbi változás óta eltelt idő (ms). */
	private static int trend;
	/** Bámulás-mérő (szerverről), és a simított kirajzolt érték. */
	private static float stareTarget, stareShown;
	/** Kísértés-napló: az utolsó néhány ok, ami a mérőt mozgatta. */
	private static final java.util.ArrayDeque<LogLine> LOG = new java.util.ArrayDeque<>();

	private record LogLine(float delta, String key, long time) {
	}
	private static long trendTime;

	/** A zenéhez: van-e adat, a fázis, kiengesztelt-e, csend van-e. */
	public static boolean hasData() {
		return received;
	}

	public static float levelValue() {
		return level;
	}

	public static int phaseIndex() {
		return phase;
	}

	public static boolean quiet() {
		return appeased || (flags & 1) != 0;
	}

	/** Néma éjszaka (és a Hallgatag közelsége): a kliens elnémítja a hangokat – de csak friss, 3 mp-nél újabb szerveradattal. */
	public static boolean silentNight() {
		return received && (flags & 128) != 0 && System.currentTimeMillis() - lastSync < 3000L;
	}

	/** Fehér köd: a távoli hangokat elnyeli. */
	public static boolean fogged() {
		return received && (flags & 64) != 0 && System.currentTimeMillis() - lastSync < 3000L;
	}

	/** Vérhold van (overworld): a Hold vörös. */
	public static boolean bloodMoon() {
		return received && (flags & 32) != 0;
	}

	/** Null-harc: a gyorssáv kb. 14 másodpercenként egy pillanatra tükrözve jelenik meg. */
	public static boolean mirrorHud() {
		if (!received || (flags & 65536) == 0) return false;
		long t = System.currentTimeMillis() % 14000L;
		return t < 1400L;
	}

	/** Rossz napfelkelte: nyugaton kel a Nap. */
	public static boolean wrongSun() {
		return received && (flags & 524288) != 0;
	}

	public static boolean hunted() {
		return (flags & 2) != 0;
	}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(HauntSyncPayload.TYPE, (payload, context) -> {
			float delta = payload.level() - level;
			if (received && Math.abs(delta) > 0.0001F) {
				trend = delta > 0 ? 1 : -1;
				trendTime = System.currentTimeMillis();
			}
			received = true;
			level = payload.level();
			phase = payload.phase();
			angry = payload.angry();
			appeased = payload.appeased();
			flags = payload.flags();
			lastSync = System.currentTimeMillis();
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.herobrine.network.HauntLogPayload.TYPE, (payload, context) -> {
			if (!HerobrineConfig.get().hauntLog) return;
			LOG.addFirst(new LogLine(payload.delta(), payload.key(), System.currentTimeMillis()));
			while (LOG.size() > 3) LOG.removeLast();
		});
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.herobrine.network.JournalPayload.TYPE,
				(payload, context) -> context.client().gui.setScreen(new JournalScreen(payload.pages(), payload.art())));
		ClientPlayNetworking.registerGlobalReceiver(hu.kriwdi.herobrine.network.StarePayload.TYPE,
				(payload, context) -> stareTarget = payload.amount());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			LOG.clear();
			stareTarget = 0F;
			stareShown = 0F;
			received = false;
			flags = 0;
		});
		HudElementRegistry.addLast(hu.kriwdi.herobrine.HerobrineMod.id("haunt_meter"), (graphics, delta) -> render(graphics));
	}

	/** Halvány, lüktető rúna-keret a 9. gyorssáv-hely körül, ha talizmán van benne. */
	private static void talismanFrame(GuiGraphicsExtractor graphics, Minecraft mc) {
		if (mc.player.isSpectator()
				|| !hu.kriwdi.herobrine.item.Talismans.isTalisman(mc.player.getInventory().getItem(hu.kriwdi.herobrine.item.Talismans.SLOT))) {
			return;
		}
		int x = graphics.guiWidth() / 2 - 91 + hu.kriwdi.herobrine.item.Talismans.SLOT * 20 + 1;
		int y = graphics.guiHeight() - 22 + 1;
		int a = 90 + (int) (50 * Math.sin(System.currentTimeMillis() / 700.0));
		int col = (a << 24) | 0x7FD8FF;
		graphics.fill(x, y - 2, x + 20, y - 1, col);
		graphics.fill(x, y + 21, x + 20, y + 22, col);
		// Rúna-sarkok
		int c = (Math.min(255, a + 60) << 24) | 0xC8F0FF;
		graphics.fill(x - 1, y - 3, x + 2, y, c);
		graphics.fill(x + 18, y - 3, x + 21, y, c);
		graphics.fill(x - 1, y + 20, x + 2, y + 23, c);
		graphics.fill(x + 18, y + 20, x + 21, y + 23, c);
	}

	private static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.getDebugOverlay().showDebugScreen()) {
			return;
		}
		stareVignette(graphics);
		talismanFrame(graphics, mc);
		if (!received) {
			return;
		}
		// Finom képernyő-effektek magas dühnél: sötét (üldözéskor mélyvörös) perem, lassú lüktetés, villogás nélkül.
		if (HerobrineConfig.get().screenEffects && !appeased && (flags & 1) == 0 && (level >= 55F || (flags & 2) != 0)) {
			float cfg = Mth.clamp(HerobrineConfig.get().screenEffectStrength, 0F, 1F);
			float strength = Mth.clamp((level - 55F) / 45F, 0F, 1F) * cfg;
			boolean huntedNow = (flags & 2) != 0;
			if (huntedNow) strength = Math.max(strength, 0.7F * cfg) * (0.85F + 0.15F * (float) Math.sin(System.currentTimeMillis() / 1600.0));
			int alpha = (int) (strength * 120);
			if (alpha > 0) {
				int rgb = huntedNow ? 0x500000 : 0x050008;
				int w = graphics.guiWidth(), h = graphics.guiHeight();
				int edge = (int) (h * 0.22F);
				graphics.fillGradient(0, 0, w, edge, (alpha << 24) | rgb, rgb);
				graphics.fillGradient(0, h - edge, w, h, rgb, (alpha << 24) | rgb);
				int bands = 10, band = Math.max(1, (int) (w * 0.12F) / bands);
				for (int i = 0; i < bands; i++) {
					int a = alpha * (bands - i) / bands / 2;
					graphics.fill(i * band, 0, (i + 1) * band, h, (a << 24) | rgb);
					graphics.fill(w - (i + 1) * band, 0, w - i * band, h, (a << 24) | rgb);
				}
			}
		}
		// Vérhold: vörös perem, lassú lüktetés
		if ((flags & 32) != 0 && HerobrineConfig.get().screenEffects) {
			float pulse = 0.8F + 0.2F * (float) Math.sin(System.currentTimeMillis() / 2000.0);
			int alpha = (int) (90 * pulse * Mth.clamp(HerobrineConfig.get().screenEffectStrength + 0.3F, 0F, 1F));
			int rgb = 0x6A0000;
			int w = graphics.guiWidth(), h = graphics.guiHeight();
			int edge = (int) (h * 0.3F);
			graphics.fillGradient(0, 0, w, edge, (alpha << 24) | rgb, rgb);
			graphics.fillGradient(0, h - edge, w, h, rgb, (alpha << 24) | rgb);
			graphics.fill(0, 0, w, h, ((alpha / 5) << 24) | rgb);
		}
		// Fehér köd: halvány, nem pulzáló tejfehér perem; lassan úszik be és ki (kíméli a szemet).
		fogAmount += (((flags & 64) != 0 ? 1F : 0F) - fogAmount) * 0.02F;
		if (fogAmount > 0.01F && HerobrineConfig.get().screenEffects) {
			float cfg = Mth.clamp(HerobrineConfig.get().screenEffectStrength, 0F, 1F);
			int w = graphics.guiWidth(), h = graphics.guiHeight();
			int rgb = 0xD8D8DC;
			int edgeAlpha = (int) (70 * fogAmount * cfg), veil = (int) (16 * fogAmount * cfg);
			int edge = (int) (h * 0.25F);
			graphics.fillGradient(0, 0, w, edge, (edgeAlpha << 24) | rgb, rgb);
			graphics.fillGradient(0, h - edge, w, h, rgb, (edgeAlpha << 24) | rgb);
			if (veil > 0) graphics.fill(0, 0, w, h, (veil << 24) | rgb);
		}
		// Napfogyatkozás: sötét, vöröses-fekete fátyol
		if ((flags & 256) != 0 && HerobrineConfig.get().screenEffects) {
			int w = graphics.guiWidth(), h = graphics.guiHeight();
			int edge = (int) (h * 0.3F);
			graphics.fillGradient(0, 0, w, edge, 0xA0100004, 0x00100004);
			graphics.fillGradient(0, h - edge, w, h, 0x00100004, 0xA0100004);
		}
		if ((flags & 65536) != 0 && HerobrineConfig.get().screenEffects) glitchOverlay(graphics, mc);
		if ((flags & (131072 | 262144)) != 0) darkOverlay(graphics, mc, (flags & 262144) != 0);
		String mode = HerobrineConfig.get().hudMode;
		if ("off".equals(mode) || ("journal".equals(mode) && !mc.player.getInventory().contains(ModItems.JOURNAL.getDefaultInstance()))) {
			return;
		}
		// Finom animáció a szint változásakor
		shown += (level - shown) * 0.1F;
		if (Math.abs(level - shown) < 0.05F) shown = level;

		Font font = mc.font;
		int x = HerobrineConfig.get().hudX;
		int y = HerobrineConfig.get().hudY;
		int width = 90;

		if ((flags & 32768) != 0) return; // a Sötétségben nincs mérő
		boolean nullMode = (flags & 8192) != 0;
		Phase current = Phase.values()[Mth.clamp(phase, 0, Phase.values().length - 1)];
		int color = appeased ? 0xFFE0B040 : switch (current) {
			case NONE -> 0xFF808080;
			case WATCHING -> 0xFFE8D25A;
			case MISCHIEF -> 0xFFE8913A;
			case HOSTILE -> 0xFFD8402C;
			case HUNT -> 0xFF8E0E12;
		};

		boolean silent = (flags & 1) != 0;
		boolean hunted = (flags & 2) != 0;
		boolean chosen = (flags & 4) != 0;
		if (silent) color = 0xFF9A9A9A;
		if (hunted) color = 0xFFB00000;
		else if (chosen) color = 0xFFC0105A;
		if (nullMode) {
			boolean dormant = (flags & 16384) != 0;
			int tier = Mth.clamp(phase, 1, 4);
			color = dormant ? 0xFF6A6070 : new int[]{0, 0xFF9C6AD8, 0xFFB548C8, 0xFFD02CA0, 0xFFFF1E6E}[tier];
			Component nullTitle = Component.translatable(dormant ? "hud.herobrine.null.dormant" : "hud.herobrine.null." + tier);
			renderNull(graphics, font, x, y, width, color, nullTitle);
			return;
		}
		Component title = silent ? Component.translatable("hud.herobrine.silent")
				: hunted ? Component.translatable("hud.herobrine.hunted")
				: chosen ? Component.translatable("hud.herobrine.chosen")
				: appeased && (flags >> 3 & 3) > 0 ? Component.translatable("hud.herobrine.friend", "I".repeat(flags >> 3 & 3))
				: appeased ? Component.translatable("hud.herobrine.appeased")
				: Component.translatable(current.translationKey());
		graphics.text(font, Component.literal("Herobrine").withStyle(net.minecraft.ChatFormatting.DARK_RED), x, y, 0xFFFFFFFF, true);
		graphics.text(font, title, x, y + 10, color, true);

		int barY = y + 21;
		graphics.fill(x - 1, barY - 1, x + width + 1, barY + 5, 0xC0000000);
		int filled = Math.round(width * Mth.clamp(shown / 100F, 0F, 1F));
		graphics.fill(x, barY, x + filled, barY + 4, color);
		// Fázishatárok jelölése
		for (int mark : new int[]{30, 60, 90}) {
			int mx = x + width * mark / 100;
			graphics.fill(mx, barY, mx + 1, barY + 4, 0x80FFFFFF);
		}
		String number = Math.round(level) + "/100" + (angry && !appeased ? " !" : "");
		graphics.text(font, number, x + width + 4, barY - 2, angry && !appeased ? 0xFFFF5050 : 0xFFDDDDDD, true);
		// Trend nyíl: piros felfelé, ha nő; zöld lefelé, ha csökken
		if (System.currentTimeMillis() - trendTime < 4000 && trend != 0) {
			int arrowX = x + width + 6 + font.width(number);
			graphics.text(font, trend > 0 ? "▲" : "▼", arrowX, barY - 2, trend > 0 ? 0xFFFF4040 : 0xFF50E070, true);
		}
		renderLog(graphics, font, x, barY + 8);
	}

	/** Bámulás: a kép széle lassan, egyenletesen sötétül befelé (villogás nélkül). */
	private static void stareVignette(GuiGraphicsExtractor graphics) {
		stareShown += (stareTarget - stareShown) * 0.05F;
		if (stareShown < 0.01F || !HerobrineConfig.get().screenEffects) return;
		float cfg = Mth.clamp(HerobrineConfig.get().screenEffectStrength, 0F, 1F);
		int w = graphics.guiWidth(), h = graphics.guiHeight();
		int steps = 12;
		float reach = 0.1F + 0.3F * stareShown;
		for (int i = 0; i < steps; i++) {
			float t = 1F - (float) i / steps;
			int a = (int) (stareShown * cfg * 150 * t * t / steps * 2.2F);
			if (a <= 0) continue;
			int col = a << 24;
			int dx = (int) (w * reach * (i + 1) / steps / 2), dy = (int) (h * reach * (i + 1) / steps / 2);
			graphics.fill(0, 0, w, dy, col);
			graphics.fill(0, h - dy, w, h, col);
			graphics.fill(0, dy, dx, h - dy, col);
			graphics.fill(w - dx, dy, w, h - dy, col);
		}
	}

	private static void renderLog(GuiGraphicsExtractor graphics, Font font, int x, int y) {
		long now = System.currentTimeMillis();
		LOG.removeIf(line -> now - line.time() > 6000);
		int row = 0;
		for (LogLine line : LOG) {
			long age = now - line.time();
			float fade = age < 4500 ? 1F : 1F - (age - 4500) / 1500F;
			int alpha = Math.max(8, (int) (fade * 220));
			int rgb = line.delta() > 0 ? 0xE07070 : 0x70E090;
			String amount = (line.delta() > 0 ? "+" : "") + (Math.abs(line.delta()) >= 1F ? String.valueOf(Math.round(line.delta())) : String.format(java.util.Locale.ROOT, "%.1f", line.delta()));
			Component text = Component.literal(amount + " · ").append(Component.translatable("hauntlog.herobrine." + line.key()));
			graphics.text(font, text, x, y + row * 9, (alpha << 24) | rgb, true);
			row++;
		}
	}

	private static void renderNull(GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int color, Component title) {
		graphics.text(font, Component.literal("Null").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE), x, y, 0xFFFFFFFF, true);
		graphics.text(font, title, x, y + 10, color, true);
		int barY = y + 21;
		graphics.fill(x - 1, barY - 1, x + width + 1, barY + 5, 0xC0000000);
		int filled = Math.round(width * Mth.clamp(shown / 100F, 0F, 1F));
		// Glitch: a csík vége néha ugrál
		if (System.currentTimeMillis() / 90 % 23 == 0) filled = Mth.clamp(filled + (int) (System.nanoTime() % 9) - 4, 0, width);
		graphics.fill(x, barY, x + filled, barY + 4, color);
		for (int mark : new int[]{40, 60, 80}) {
			int mx = x + width * mark / 100;
			graphics.fill(mx, barY, mx + 1, barY + 4, 0x80FFFFFF);
		}
		graphics.text(font, Math.round(level) + "/100", x + width + 4, barY - 2, 0xFFE0C8F0, true);
	}

	/** Null-harc: a kép "hibázik" – vízszintes csíkok, színeltolódás, villanások. */
	private static void glitchOverlay(GuiGraphicsExtractor graphics, Minecraft mc) {
		int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
		long t = System.currentTimeMillis();
		java.util.Random r = new java.util.Random(t / 70);
		if (r.nextInt(5) != 0) return;
		float strength = HerobrineConfig.get().screenEffectStrength;
		int bars = 2 + r.nextInt(5);
		for (int i = 0; i < bars; i++) {
			int y = r.nextInt(h), bh = 1 + r.nextInt(6), off = r.nextInt(40) - 20;
			int color = new int[]{0xFF00FF, 0x00FFFF, 0xFFFFFF, 0x000000}[r.nextInt(4)];
			int alpha = (int) (Math.min(1F, strength) * (60 + r.nextInt(80)));
			graphics.fill(Math.max(0, off), y, Math.min(w, w + off), y + bh, (alpha << 24) | color);
		}
		if (r.nextInt(12) == 0) graphics.fill(0, 0, w, h, ((int) (Math.min(1F, strength) * 40) << 24) | 0x200020);
	}

	/** Sötét szélek (vignetta): a felsőbb erő pillantásakor és a kétségbeesés fázisban (ez utóbbiban lüktet). */
	private static void darkOverlay(GuiGraphicsExtractor graphics, Minecraft mc, boolean despair) {
		int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
		float pulse = despair ? 0.75F + 0.25F * Mth.sin(System.currentTimeMillis() / 300F) : 0.8F;
		int bands = 12;
		for (int k = 0; k < bands; k++) {
			float f = 1F - k / (float) bands;
			int alpha = (int) (pulse * 200 * f * f);
			int tw = (int) (w * 0.04F * (k + 1)), th = (int) (h * 0.04F * (k + 1));
			int col = (alpha << 24);
			graphics.fill(0, 0, w, th / bands + 1 + k, col);
			graphics.fill(0, h - th / bands - 1 - k, w, h, col);
			graphics.fill(0, 0, tw / bands + 1 + k, h, col);
			graphics.fill(w - tw / bands - 1 - k, 0, w, h, col);
		}
		if (despair) graphics.fill(0, 0, w, h, ((int) (pulse * 110) << 24));
		else graphics.fill(0, 0, w, h, 0x50000000);
	}

	private HauntHud() {
	}
}
