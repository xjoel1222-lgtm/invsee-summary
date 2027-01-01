package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Effekte im Menü: schwebende Funken, Lichtlauf um das Fenster, Wellen beim Klicken. */
public final class MenuFx {
	private record Ripple(int x, int y, long start) {}

	private static final List<Ripple> RIPPLES = new ArrayList<>();
	private static final long RIPPLE_MILLIS = 350;

	private MenuFx() {}

	/** Stärke in Prozent, 0 = aus. */
	public static int strength() {
		return TileScreen.animations() ? Settings.getInt("menuFx", 100) : 0;
	}

	private static int color(int rgb, int alpha) {
		return Math.max(0, Math.min(255, alpha)) << 24 | (rgb & 0xFFFFFF);
	}

	/** Direkt nach dem Fensterhintergrund, damit alles andere darüber liegt. */
	public static void window(DrawContext context, int x, int y, int w, int h) {
		int strength = strength();
		if (strength <= 0 || w < 20 || h < 20) return;
		long time = System.currentTimeMillis();
		int accent = Glass.ACCENT_LIGHT;

		// Funken steigen langsam auf und glimmen
		int count = 28 * strength / 100;
		for (int i = 0; i < count; i++) {
			int rise = (int) ((time / (45 + i % 7 * 12) + i * 53L) % (h - 8));
			int px = x + 4 + (int) ((i * 97L) % (w - 10)) + (int) Math.round(Math.sin(time / 900.0 + i) * 3);
			int py = y + h - 5 - rise;
			double twinkle = 0.5 + 0.5 * Math.sin(time / 350.0 + i * 1.7);
			int alpha = (int) ((40 + 90 * twinkle) * (1 - rise / (double) h));
			int size = i % 5 == 0 ? 2 : 1;
			context.fill(px, py, px + size, py + size, color(accent, alpha));
		}

		// Ein Lichtpunkt mit Schweif läuft um den Rand
		int round = 2 * w + 2 * h;
		int head = (int) (time / 6 % round);
		for (int i = 0; i < 90; i += 2) {
			int p = Math.floorMod(head - i, round);
			int alpha = (230 - i * 5 / 2) * Math.min(100, strength) / 100;
			if (p < w) context.fill(x + p, y, x + p + 2, y + 1, color(accent, alpha));
			else if (p < w + h) context.fill(x + w - 1, y + p - w, x + w, y + p - w + 2, color(accent, alpha));
			else if (p < 2 * w + h) context.fill(x + w - (p - w - h) - 2, y + h - 1, x + w - (p - w - h), y + h, color(accent, alpha));
			else context.fill(x, y + h - (p - 2 * w - h) - 2, x + 1, y + h - (p - 2 * w - h), color(accent, alpha));
		}
	}

	/** Leuchten um den Knopf unter der Maus, pulsierend. */
	public static void glow(DrawContext context, int x, int y, int w, int h, float amount) {
		if (strength() <= 0 || amount <= 0) return;
		double pulse = 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 220.0);
		int c = color(Glass.ACCENT_LIGHT, (int) (150 * amount * pulse));
		context.fill(x, y - 1, x + w, y, c);
		context.fill(x, y + h, x + w, y + h + 1, c);
		context.fill(x - 1, y, x, y + h, c);
		context.fill(x + w, y, x + w + 1, y + h, c);
	}

	public static void click(int x, int y) {
		if (strength() > 0) RIPPLES.add(new Ripple(x, y, System.currentTimeMillis()));
	}

	/** Wellen zuletzt zeichnen, sie liegen über allem. */
	public static void ripples(DrawContext context) {
		long time = System.currentTimeMillis();
		RIPPLES.removeIf(r -> time - r.start() > RIPPLE_MILLIS);
		for (Ripple r : RIPPLES) {
			float age = (time - r.start()) / (float) RIPPLE_MILLIS;
			int radius = 3 + Math.round(age * 16);
			int c = color(Glass.ACCENT_LIGHT, Math.round((1 - age) * 220));
			for (int i = 0; i < 28; i++) {
				double angle = i * Math.PI * 2 / 28;
				int px = r.x() + (int) Math.round(Math.cos(angle) * radius);
				int py = r.y() + (int) Math.round(Math.sin(angle) * radius);
				context.fill(px, py, px + 1, py + 1, c);
			}
		}
	}
}
