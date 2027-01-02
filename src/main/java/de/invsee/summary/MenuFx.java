package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Effekte im Menü: schwebende Funken, Lichtlauf um das Fenster, Wellen beim Klicken. */
public final class MenuFx {
	private record Ripple(int x, int y, long start) {}

	private static final List<Ripple> RIPPLES = new ArrayList<>();
	private static final long RIPPLE_MILLIS = 350;
	private static final long SPARK_MILLIS = 550;
	/** Ein Funke, der von einem Klick wegfliegt. */
	private record Spark(int x, int y, double vx, double vy, long start) {}
	private static final List<Spark> SPARKS = new ArrayList<>();

	private MenuFx() {}

	/** Stärke in Prozent, 0 = aus. */
	public static int strength() {
		return TileScreen.animations() && !Settings.lowPower() ? Settings.getInt("menuFx", 100) : 0;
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

		// Ein schräger Glanz zieht alle paar Sekunden über das Fenster
		long sweep = time % 5200;
		if (sweep < 1400) {
			int front = (int) (sweep * (w + h) / 1400);
			for (int row = 0; row < h; row += 2) {
				int sx = front - row;
				for (int band = 0; band < 5; band++) {
					int from = Math.max(1, sx - band * 5), to = Math.min(w - 1, sx - band * 5 + 5);
					if (from < to) context.fill(x + from, y + row, x + to, y + row + 2, color(accent, (20 - band * 4) * Math.min(100, strength) / 100));
				}
			}
		}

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

		// Ein zweiter, schwächerer Lichtpunkt läuft in die andere Richtung
		int loop = 2 * w + 2 * h;
		int back = loop - 1 - (int) (time / 9 % loop);
		for (int i = 0; i < 60; i += 2) {
			int p = Math.floorMod(back + i, loop);
			int alpha = (150 - i * 5 / 2) * Math.min(100, strength) / 100;
			if (p < w) context.fill(x + p, y + h - 1, x + p + 2, y + h, color(0xFFFFFF, alpha));
			else if (p < w + h) context.fill(x, y + p - w, x + 1, y + p - w + 2, color(0xFFFFFF, alpha));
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
		if (strength() <= 0) return;
		RIPPLES.add(new Ripple(x, y, System.currentTimeMillis()));
		burst(x, y, 6, 22);
	}

	/** Funken fliegen in alle Richtungen, z. B. beim Anschalten. */
	public static void burst(int x, int y, int count, double speed) {
		if (strength() <= 0) return;
		long now = System.currentTimeMillis();
		for (int i = 0; i < count * strength() / 100; i++) {
			double angle = Math.random() * Math.PI * 2;
			double v = speed * (0.4 + Math.random() * 0.8);
			SPARKS.add(new Spark(x, y, Math.cos(angle) * v, Math.sin(angle) * v - speed * 0.4, now));
		}
	}

	private static int lastX, lastY;

	/** Die Maus zieht eine Funkenspur hinter sich her. */
	public static void trail(int x, int y) {
		int moved = Math.abs(x - lastX) + Math.abs(y - lastY);
		lastX = x;
		lastY = y;
		if (strength() > 0 && moved > 2 && SPARKS.size() < 160) burst(x, y, moved > 14 ? 3 : 1, 9);
	}

	/** Sterne, die hinter dem Menü langsam treiben. */
	public static void sky(DrawContext context, int width, int height) {
		int strength = strength();
		if (strength <= 0 || width < 20 || height < 20) return;
		long time = System.currentTimeMillis();
		for (int i = 0; i < 60 * strength / 100; i++) {
			int px = (int) ((i * 131L + time / (60 + i % 5 * 25)) % width);
			int py = (int) ((i * 89L) % height) + (int) Math.round(Math.sin(time / 1300.0 + i) * 6);
			int alpha = (int) (45 + 70 * (0.5 + 0.5 * Math.sin(time / 500.0 + i * 2.3)));
			int size = i % 9 == 0 ? 2 : 1;
			context.fill(px, py, px + size, py + size, color(Glass.ACCENT_LIGHT, alpha));
		}
		// Ab und zu zieht eine Sternschnuppe vorbei
		for (int star = 0; star < 2; star++) {
			long cycle = time + star * 1900L;
			float age = (cycle % 3800) / 700f;
			if (age >= 1) continue;
			long number = cycle / 3800;
			int fromX = (int) Math.floorMod(number * 211 + star * 97, (long) width);
			int fromY = (int) Math.floorMod(number * 67 + star * 41, (long) Math.max(1, height / 2));
			for (int i = 0; i < 18; i++) {
				int px = fromX + (int) (age * 160) - i * 3;
				int py = fromY + (int) (age * 80) - i * 3 / 2;
				context.fill(px, py, px + 2, py + 1, color(0xFFFFFF, (int) ((200 - i * 11) * (1 - age))));
			}
		}
	}

	/** Ein Glanzstreifen läuft einmal über den Knopf; progress 0..1. */
	public static void shine(DrawContext context, int x, int y, int w, int h, float progress) {
		if (strength() <= 0 || progress <= 0 || progress >= 1) return;
		int front = (int) (progress * (w + h + 12));
		for (int row = 1; row < h - 1; row++) {
			int from = Math.max(1, front - row - 8), to = Math.min(w - 1, front - row);
			if (from < to) context.fill(x + from, y + row, x + to, y + row + 1, 0x30FFFFFF);
		}
	}

	/** Wellen zuletzt zeichnen, sie liegen über allem. */
	public static void ripples(DrawContext context) {
		long time = System.currentTimeMillis();
		SPARKS.removeIf(s -> time - s.start() > SPARK_MILLIS);
		for (Spark s : SPARKS) {
			double t = (time - s.start()) / 1000.0;
			int px = s.x() + (int) Math.round(s.vx() * t * 2);
			int py = s.y() + (int) Math.round(s.vy() * t * 2 + 60 * t * t); // Schwerkraft
			int alpha = (int) (255 * (1 - (time - s.start()) / (double) SPARK_MILLIS));
			context.fill(px, py, px + 2, py + 2, color(Glass.ACCENT_LIGHT, alpha));
		}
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
