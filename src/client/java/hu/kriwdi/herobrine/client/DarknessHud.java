package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.network.DarknessSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

/**
 * A Sötétség-mérő: vékony sáv a gyorsgomb-sor fölött, és egyre sötétebb képernyőszél.
 */
public final class DarknessHud {
	private static int value = -1;
	private static int slow = 70;
	private static int damage = 150;
	private static boolean lit;
	private static float shown;

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(DarknessSyncPayload.TYPE, (payload, context) -> {
			value = payload.value();
			slow = Math.max(1, payload.slow());
			damage = Math.max(slow + 1, payload.damage());
			lit = payload.lit();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> value = -1);
		HudElementRegistry.addLast(hu.kriwdi.herobrine.HerobrineMod.id("darkness_meter"), (graphics, delta) -> render(graphics));
	}

	/** A Sötétségben van-e (a zenéhez/effektekhez). */
	public static boolean inDarkness() {
		return value >= 0;
	}

	private static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (value < 0 || mc.player == null || mc.getDebugOverlay().showDebugScreen()) {
			shown = 0F;
			return;
		}
		shown += (value - shown) * 0.08F;
		int w = graphics.guiWidth(), h = graphics.guiHeight();
		float fill = Mth.clamp(shown / damage, 0F, 1F);
		// Sötét perem: a mérővel együtt nő
		int alpha = (int) (fill * fill * 200);
		if (alpha > 2) {
			int edge = (int) (h * (0.18F + 0.25F * fill));
			graphics.fillGradient(0, 0, w, edge, alpha << 24, 0);
			graphics.fillGradient(0, h - edge, w, h, 0, alpha << 24);
			int bands = 8, band = Math.max(1, (int) (w * (0.1F + 0.15F * fill)) / bands);
			for (int i = 0; i < bands; i++) {
				int a = alpha * (bands - i) / bands / 2;
				graphics.fill(i * band, 0, (i + 1) * band, h, a << 24);
				graphics.fill(w - (i + 1) * band, 0, w - i * band, h, a << 24);
			}
		}
		if (value <= 0 && shown < 0.5F) return;
		int width = 100;
		int x = w / 2 - width / 2;
		int y = h - 62;
		graphics.fill(x - 1, y - 1, x + width + 1, y + 4, 0xC0000000);
		int filled = Math.round(width * fill);
		int color = value >= damage ? 0xFF7A0A2A : value >= slow ? 0xFF5A2A8A : 0xFF3A3A5A;
		if (lit && value > 0) color = 0xFF4A8A9A;
		graphics.fill(x, y, x + filled, y + 3, color);
		int mark = x + width * slow / damage;
		graphics.fill(mark, y - 1, mark + 1, y + 4, 0xA0FFFFFF);
		if (value >= damage && (System.currentTimeMillis() / 400) % 2 == 0) {
			graphics.fill(x - 1, y - 1, x + width + 1, y, 0xFFB01040);
		}
	}

	private DarknessHud() {
	}
}
