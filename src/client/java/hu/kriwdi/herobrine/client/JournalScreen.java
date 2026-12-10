package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Az illusztrált Herobrine-napló: kétoldalas könyv. Bal oldalon a szöveg, jobb oldalon az ábra:
 * a lény élő modellje (az egeret követi), a helyek kézzel rajzolt térképvázlata, szakadt lapok, rúnakör…
 * Minden rajz kódból készül, így nincs szükség külön képfájlokra.
 */
public class JournalScreen extends Screen {
	private static final int W = 300, H = 196;
	private static final int PAPER = 0xFFE9DDBE, PAPER_DARK = 0xFFD8C8A0, INK = 0xFF2A1E14, LEATHER = 0xFF3A2416, LEATHER_DARK = 0xFF24150C;
	private final List<Component> pages;
	private final List<String> art;
	private int page;
	private final Map<String, LivingEntity> models = new HashMap<>();

	public JournalScreen(List<Component> pages, List<String> art) {
		super(Component.translatable("item.herobrine.journal"));
		this.pages = pages;
		this.art = art;
	}

	@Override
	protected void init() {
		int x = (this.width - W) / 2, y = (this.height - H) / 2;
		this.addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(x + 6, y + H + 4, 20, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(x + W - 26, y + H + 4, 20, 20).build());
	}

	private void turn(int delta) {
		int next = Mth.clamp(page + delta, 0, Math.max(0, pages.size() - 1));
		if (next != page) {
			page = next;
			if (this.minecraft != null && this.minecraft.player != null) {
				this.minecraft.player.playSound(net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
			}
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();
		if (key == InputConstants.KEY_LEFT || key == InputConstants.KEY_PAGEUP) {
			turn(-1);
			return true;
		}
		if (key == InputConstants.KEY_RIGHT || key == InputConstants.KEY_PAGEDOWN) {
			turn(1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int x = (this.width - W) / 2, y = (this.height - H) / 2;
		// Bőrkötés és két lap
		graphics.fill(x - 6, y - 6, x + W + 6, y + H + 6, LEATHER_DARK);
		graphics.fill(x - 4, y - 4, x + W + 4, y + H + 4, LEATHER);
		graphics.fill(x, y, x + W / 2 - 1, y + H, PAPER);
		graphics.fill(x + W / 2 + 1, y, x + W, y + H, PAPER);
		// Gerinc-árnyék
		for (int i = 0; i < 6; i++) {
			int a = 0x30 - i * 7;
			graphics.fill(x + W / 2 - 1 - i, y, x + W / 2 - i, y + H, (a << 24));
			graphics.fill(x + W / 2 + 1 + i, y, x + W / 2 + 2 + i, y + H, (a << 24));
		}
		graphics.fill(x + W / 2 - 1, y, x + W / 2 + 1, y + H, LEATHER_DARK);
		if (pages.isEmpty()) return;
		page = Mth.clamp(page, 0, pages.size() - 1);
		// Bal oldal: a szöveg
		graphics.textWithWordWrap(this.font, pages.get(page), x + 10, y + 10, W / 2 - 20, INK, false);
		// Jobb oldal: az ábra
		String tag = page < art.size() ? art.get(page) : "";
		int cx = x + W * 3 / 4, cy = y + H / 2;
		drawArt(graphics, tag, x + W / 2 + 8, y + 8, W / 2 - 16, H - 28, cx, cy, mouseX, mouseY);
		// Oldalszám
		graphics.centeredText(this.font, Component.literal((page + 1) + " / " + pages.size()), x + W * 3 / 4, y + H - 14, 0xFF6A5A40);
	}

	private void drawArt(GuiGraphicsExtractor g, String tag, int x0, int y0, int w, int h, int cx, int cy, int mouseX, int mouseY) {
		if (tag.startsWith("mob:")) {
			LivingEntity model = model(tag.substring(4));
			if (model != null) {
				frame(g, x0, y0, w, h);
				float size = Math.max(model.getBbHeight(), model.getBbWidth() * 1.3F);
				int scale = (int) Mth.clamp(70F / Math.max(0.4F, size), 12F, 80F);
				InventoryScreen.extractEntityInInventoryFollowsMouse(g, x0 + 4, y0 + 4, x0 + w - 4, y0 + h - 4, scale, 0.0625F, mouseX, mouseY, model);
				return;
			}
		}
		if (tag.startsWith("place:")) {
			mapSketch(g, x0, y0, w, h, tag.substring(6).hashCode());
			return;
		}
		switch (tag) {
			case "torn" -> torn(g, x0, y0, w, h);
			case "ritual" -> runeCircle(g, cx, cy, Math.min(w, h) / 2 - 8);
			case "soul" -> souls(g, x0, y0, w, h);
			case "chronicle" -> tally(g, x0, y0, w, h);
			default -> {
				if (tag.startsWith("fragment:")) fragment(g, x0, y0, w, h, tag.hashCode());
				else face(g, cx, cy - 6, tag.equals("status") ? 8 : 6, tag.equals("status") ? 0xFF : 0x70);
			}
		}
	}

	private LivingEntity model(String id) {
		if (models.containsKey(id)) return models.get(id);
		LivingEntity result = null;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(HerobrineMod.id(id));
			try {
				Entity entity = type == null ? null : type.create(mc.level, EntitySpawnReason.LOAD);
				if (entity instanceof LivingEntity living) result = living;
			} catch (RuntimeException ignored) {
			}
		}
		models.put(id, result);
		return result;
	}

	private static void frame(GuiGraphicsExtractor g, int x0, int y0, int w, int h) {
		g.fill(x0, y0, x0 + w, y0 + 1, 0x60402A18);
		g.fill(x0, y0 + h - 1, x0 + w, y0 + h, 0x60402A18);
		g.fill(x0, y0, x0 + 1, y0 + h, 0x60402A18);
		g.fill(x0 + w - 1, y0, x0 + w, y0 + h, 0x60402A18);
	}

	/** Kézzel rajzolt térképvázlat: szintvonalak, ösvény és egy vörös X. */
	private static void mapSketch(GuiGraphicsExtractor g, int x0, int y0, int w, int h, int seed) {
		g.fill(x0, y0, x0 + w, y0 + h, PAPER_DARK);
		frame(g, x0, y0, w, h);
		java.util.Random r = new java.util.Random(seed);
		double fx = 0.05 + r.nextDouble() * 0.05, fz = 0.05 + r.nextDouble() * 0.05, ph = r.nextDouble() * 6;
		for (int px = 2; px < w - 2; px += 2) {
			for (int pz = 2; pz < h - 2; pz += 2) {
				double v = Math.sin(px * fx + ph) + Math.cos(pz * fz - ph) + Math.sin((px + pz) * 0.03 + ph * 2);
				double frac = v * 3 - Math.floor(v * 3);
				if (frac < 0.12) g.fill(x0 + px, y0 + pz, x0 + px + 1, y0 + pz + 1, 0x90604020);
			}
		}
		// Ösvény a sarokból a célig
		int tx = x0 + w / 3 + r.nextInt(w / 3), tz = y0 + h / 3 + r.nextInt(h / 3);
		int sx = x0 + 6, sz = y0 + h - 6;
		for (int i = 0; i <= 40; i++) {
			if (i % 3 == 2) continue;
			double t = i / 40.0;
			int px = (int) (sx + (tx - sx) * t + Math.sin(t * 9 + seed) * 5);
			int pz = (int) (sz + (tz - sz) * t + Math.cos(t * 7 + seed) * 4);
			g.fill(px, pz, px + 2, pz + 1, 0xC0402A18);
		}
		for (int d = -4; d <= 4; d++) {
			g.fill(tx + d, tz + d, tx + d + 2, tz + d + 2, 0xFFA01010);
			g.fill(tx + d, tz - d, tx + d + 2, tz - d + 2, 0xFFA01010);
		}
	}

	private static void torn(GuiGraphicsExtractor g, int x0, int y0, int w, int h) {
		for (int y = 0; y < h; y += 3) {
			int edge = (int) (w * 0.35 + Math.sin(y * 0.7) * 6 + Math.cos(y * 1.3) * 4);
			g.fill(x0 + edge, y0 + y, x0 + w, y0 + y + 3, 0xFF2A1A10);
		}
	}

	private static void fragment(GuiGraphicsExtractor g, int x0, int y0, int w, int h, int seed) {
		g.fill(x0 + 6, y0 + 6, x0 + w - 6, y0 + h - 6, 0xFFF2E8CF);
		java.util.Random r = new java.util.Random(seed);
		for (int line = 0; line < 12; line++) {
			int len = 30 + r.nextInt(w - 50);
			g.fill(x0 + 14, y0 + 16 + line * 10, x0 + 14 + len, y0 + 17 + line * 10, 0x803A2A1A);
		}
		// Szakadt felső sarok
		for (int i = 0; i < 18; i++) g.fill(x0 + w - 6 - i, y0 + 6, x0 + w - 6, y0 + 7 + (18 - i) / 2, PAPER);
	}

	private static void runeCircle(GuiGraphicsExtractor g, int cx, int cy, int r) {
		for (int a = 0; a < 360; a += 3) {
			double rad = Math.toRadians(a);
			int px = cx + (int) (Math.cos(rad) * r), py = cy + (int) (Math.sin(rad) * r);
			g.fill(px, py, px + 2, py + 2, 0xFF6A1010);
		}
		for (int k = 0; k < 5; k++) {
			double a1 = Math.toRadians(-90 + k * 144), a2 = Math.toRadians(-90 + (k + 1) * 144);
			int x1 = cx + (int) (Math.cos(a1) * r), y1 = cy + (int) (Math.sin(a1) * r);
			int x2 = cx + (int) (Math.cos(a2) * r), y2 = cy + (int) (Math.sin(a2) * r);
			for (int i = 0; i <= 40; i++) {
				int px = x1 + (x2 - x1) * i / 40, py = y1 + (y2 - y1) * i / 40;
				g.fill(px, py, px + 1, py + 1, 0xC06A1010);
			}
		}
	}

	private static void souls(GuiGraphicsExtractor g, int x0, int y0, int w, int h) {
		long t = System.currentTimeMillis() / 60;
		for (int i = 0; i < 7; i++) {
			int px = x0 + 20 + (i * 37) % (w - 40);
			int py = y0 + h - 20 - (int) ((t + i * 23) % (h - 30));
			g.fill(px, py, px + 4, py + 5, 0xA060C8E0);
			g.fill(px + 1, py - 2, px + 3, py, 0x7060C8E0);
		}
	}

	private static void tally(GuiGraphicsExtractor g, int x0, int y0, int w, int h) {
		for (int i = 0; i < 25; i++) {
			int col = i / 5, row = i % 5;
			int px = x0 + 20 + row * 6 + col * 40 % (w - 40), py = y0 + 30 + (col * 40 / (w - 40)) * 30;
			if (row < 4) g.fill(px, py, px + 1, py + 16, 0xC02A1E14);
			else for (int d = 0; d < 26; d++) g.fill(px - 24 + d, py + 14 - d / 2, px - 23 + d, py + 15 - d / 2, 0xC02A1E14);
		}
	}

	/** Herobrine arca 8x8-as pixelrácson, fehér szemekkel. */
	private static void face(GuiGraphicsExtractor g, int cx, int cy, int px, int alpha) {
		int[][] grid = {
				{2, 2, 2, 2, 2, 2, 2, 2},
				{2, 2, 2, 2, 2, 2, 2, 2},
				{2, 1, 1, 1, 1, 1, 1, 2},
				{1, 1, 1, 1, 1, 1, 1, 1},
				{1, 3, 3, 1, 1, 3, 3, 1},
				{1, 1, 1, 4, 4, 1, 1, 1},
				{1, 1, 4, 1, 1, 4, 1, 1},
				{1, 1, 4, 4, 4, 4, 1, 1}};
		int[] colors = {0, 0xB07A56, 0x3A2614, 0xFFFFFF, 0x6A4430};
		int x0 = cx - px * 4, y0 = cy - px * 4;
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 8; x++) {
				int c = colors[grid[y][x]];
				g.fill(x0 + x * px, y0 + y * px, x0 + (x + 1) * px, y0 + (y + 1) * px, (alpha << 24) | c);
			}
		}
	}
}
