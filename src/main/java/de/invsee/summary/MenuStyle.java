package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

/**
 * Menü-Styles: dieselben Namen, Farben und Motive wie die Item-Designs,
 * aber groß für den Menühintergrund gezeichnet.
 */
public final class MenuStyle {
	private MenuStyle() {}

	/** Der gewählte Style, null = schlicht. */
	public static Design current() {
		String name = Settings.getString("menuStyle", "");
		if (name.isEmpty()) return null;
		for (Design design : Design.values()) {
			if (design.name().equals(name)) return design;
		}
		return null;
	}

	/** Menüfarben eines Styles, abgedunkelt, damit weiße Schrift lesbar bleibt. */
	public static int[] colors(Design design) {
		int[] c = Palette.preset(Theme.VIOLETT);
		int accent = design.accent();
		if (design == Design.REGENBOGEN) accent = c[Palette.Role.ACCENT.ordinal()];
		else if (luma(accent) > 215) accent = design.top(); // fast weiß wäre als Akzent unsichtbar
		if (luma(accent) < 70) accent = Palette.mix(accent, 0xFFFFFF, 0.35f);

		boolean rainbow = design == Design.REGENBOGEN;
		int menu = rainbow ? 0x17162A : darken(design.top());
		int side = rainbow ? 0x0C0B14 : darken(design.bottom());
		c[Palette.Role.ACCENT.ordinal()] = accent;
		c[Palette.Role.SELECT.ordinal()] = accent;
		c[Palette.Role.MENU.ordinal()] = menu;
		c[Palette.Role.SIDEBAR.ordinal()] = side;
		c[Palette.Role.BUTTON.ordinal()] = Palette.mix(menu, 0xFFFFFF, 0.09f);
		c[Palette.Role.HOVER.ordinal()] = Palette.mix(menu, 0xFFFFFF, 0.18f);
		c[Palette.Role.BORDER.ordinal()] = Palette.mix(menu, accent, 0.40f);
		return c;
	}

	private static int darken(int color) {
		int result = Palette.mix(color & 0xFFFFFF, 0x000000, 0.55f);
		while (luma(result) > 60) result = Palette.mix(result, 0x000000, 0.15f);
		return result;
	}

	private static int luma(int rgb) {
		return ((rgb >> 16 & 0xFF) * 3 + (rgb >> 8 & 0xFF) * 6 + (rgb & 0xFF)) / 10;
	}

	// ---- Motive ----

	// Zeichenfläche, damit nichts über den Rand ragt
	private static int minX, minY, maxX, maxY;
	/** Deckkraft des Motivs in Prozent. */
	static int strength = 100;

	private static void dot(DrawContext context, int x, int y, int w, int h, int color) {
		int x1 = Math.max(x, minX), y1 = Math.max(y, minY);
		int x2 = Math.min(x + w, maxX), y2 = Math.min(y + h, maxY);
		if (x1 >= x2 || y1 >= y2) return;
		int a = Math.min(255, (color >>> 24) * strength / 100);
		if (a > 0) context.fill(x1, y1, x2, y2, (a << 24) | (color & 0xFFFFFF));
	}

	private static int wave(double v, int size) {
		return (int) Math.round(Math.sin(v) * size);
	}

	/** Zeichnet das bewegte Motiv in die Fläche. Die Menge wächst mit der Größe, bleibt aber begrenzt. */
	public static void motif(DrawContext context, Design design, int x, int y, int w, int h, int accent, long time) {
		minX = x + 3;
		minY = y + 3;
		maxX = x + w - 3;
		maxY = y + h - 3;
		if (maxX <= minX || maxY <= minY) return;
		int count = Math.max(6, Math.min(48, w * h / 2000));
		int rgb = accent & 0xFFFFFF;
		int soft = 0x38000000 | rgb;
		int mid = 0x60000000 | rgb;
		int strong = 0xA0000000 | rgb;

		switch (design.effect()) {
			case "STARS", "SPARKLE", "FACETS" -> {
				for (int i = 0; i < count; i++) {
					int px = x + (i * 97 + 13) % w;
					int py = y + (i * 57 + 29) % h;
					int a = 0x20 + (int) (0x90 * Math.abs(Math.sin(time / 600.0 + i * 1.7)));
					dot(context, px, py, 1, 1, (a << 24) | rgb);
					if (i % 4 == 0) {
						dot(context, px - 2, py, 5, 1, (a / 2 << 24) | rgb);
						dot(context, px, py - 2, 1, 5, (a / 2 << 24) | rgb);
					}
				}
			}
			case "SNOW" -> {
				for (int i = 0; i < count; i++) {
					int py = y + (int) ((time / (40 + i % 7 * 9) + i * 41) % h);
					int px = x + (i * 61) % w + wave(time / 700.0 + i, 5);
					int size = i % 5 == 0 ? 2 : 1;
					dot(context, px, py, size, size, 0x90FFFFFF);
				}
			}
			case "BUBBLES", "HEARTS", "EMBERS" -> {
				boolean hearts = design.effect().equals("HEARTS");
				boolean embers = design.effect().equals("EMBERS");
				for (int i = 0; i < count / 2 + 4; i++) {
					int rise = (int) ((time / (30 + i % 6 * 8) + i * 53) % (h + 10));
					int px = x + (i * 83) % w + wave(time / 500.0 + i, 4);
					int py = y + h - rise;
					if (hearts) {
						dot(context, px, py, 2, 2, mid);
						dot(context, px + 3, py, 2, 2, mid);
						dot(context, px, py + 1, 5, 2, mid);
						dot(context, px + 1, py + 3, 3, 1, mid);
						dot(context, px + 2, py + 4, 1, 1, mid);
					} else if (embers) {
						dot(context, px, py, 1 + i % 2, 1 + i % 2, strong);
					} else {
						int r = 3 + i % 4;
						dot(context, px, py, r, 1, mid);
						dot(context, px, py + r + 1, r, 1, mid);
						dot(context, px - 1, py + 1, 1, r, mid);
						dot(context, px + r, py + 1, 1, r, mid);
					}
				}
			}
			case "LEAVES", "PETALS" -> {
				for (int i = 0; i < count / 2 + 4; i++) {
					int py = y + (int) ((time / (45 + i % 5 * 11) + i * 37) % (h + 6)) - 3;
					int px = x + (i * 71) % w + wave(time / 600.0 + i, 9);
					dot(context, px, py, 4, 2, mid);
					dot(context, px + 1, py + 2, 3, 1, soft);
				}
			}
			case "WAVES" -> {
				for (int i = 0; i < w; i += 2) {
					int first = h * 3 / 4 + wave(time / 500.0 + i * 0.05, 7);
					int second = h * 5 / 6 + wave(time / 350.0 + i * 0.07 + 2, 6);
					dot(context, x + i, y + first, 2, h, 0x20000000 | rgb);
					dot(context, x + i, y + first, 2, 1, strong);
					dot(context, x + i, y + second, 2, h, soft);
				}
			}
			case "FLAMES" -> {
				for (int i = 0; i < w; i += 3) {
					int tall = 22 + wave(time / 170.0 + i * 0.21, 9) + wave(time / 290.0 + i * 0.09, 7);
					dot(context, x + i, y + h - tall, 3, tall, soft);
					dot(context, x + i, y + h - tall / 2, 3, tall, mid);
				}
			}
			case "AURORA" -> {
				for (int i = 0; i < w; i += 3) {
					int first = h / 6 + wave(time / 900.0 + i * 0.025, h / 10);
					dot(context, x + i, y + first, 3, h / 5, 0x20000000 | rgb);
					dot(context, x + i, y + first, 3, 1, mid);
					dot(context, x + i, y + h / 2 + wave(time / 700.0 + i * 0.033 + 3, h / 12), 3, h / 6, 0x189060FF);
				}
			}
			case "MATRIX" -> {
				for (int column = 0; column * 11 < w; column++) {
					int head = (int) ((time / (25 + column * 37 % 40) + column * 131) % (h + 60));
					for (int i = 0; i < 8; i++) {
						dot(context, x + 5 + column * 11, y + head - i * 6, 2, 4, ((0x90 - i * 0x10) << 24) | rgb);
					}
				}
			}
			case "LIGHTNING" -> {
				for (int i = 0; i < count; i++) { // Regen
					int py = y + (int) ((time / 6 + i * 67) % h);
					dot(context, x + (i * 89) % w, py, 1, 6, 0x50A0C0FF);
				}
				long cycle = time % 2600;
				if (cycle < 180) {
					int bolt = x + w / 4 + (int) (time / 2600 % 3) * w / 4;
					for (int row = 0; row < h / 2; row += 5) {
						dot(context, bolt + (row / 5 % 2) * 4 - row / 6, y + row, 2, 6, strong);
					}
				}
			}
			case "SCAN" -> {
				for (int i = 0; i < w; i += 20) dot(context, x + i, y + h / 2, 1, h, soft);
				for (int row = h / 2; row < h; row += 11) dot(context, x, y + row + (int) (time / 80 % 11), w, 1, soft);
				dot(context, x, y + (int) (time / 18 % h), w, 1, mid);
			}
			case "STRIPES" -> {
				int shift = (int) (time / 60 % 36);
				for (int i = -h; i < w; i += 36) {
					for (int row = 0; row < h; row += 3) dot(context, x + i + shift + (h - row) / 2, y + row, 9, 3, 0x18000000 | rgb);
				}
			}
			case "PIXELS" -> {
				for (int i = 0; i < count; i++) {
					int size = 5 + i % 3 * 3;
					int a = (int) (0x40 * Math.abs(Math.sin(time / 900.0 + i * 2.3)));
					dot(context, x + (i * 103) % w / 6 * 6, y + (i * 67) % h / 6 * 6, size, size, (a << 24) | rgb);
				}
			}
			case "COMET" -> {
				for (int i = 0; i < count; i++) dot(context, x + (i * 97) % w, y + (i * 53) % h, 1, 1, mid);
				for (int comet = 0; comet < 3; comet++) {
					int pos = (int) ((time / (7 + comet * 3) + comet * 400) % (w + 200));
					for (int i = 0; i < 16; i++) {
						dot(context, x + pos - i * 3, y + h / 5 + comet * h / 4 + pos / 6 - i / 2, 3, 1,
								((0xC0 - i * 12) << 24) | rgb);
					}
				}
			}
			case "BATS" -> {
				for (int i = 0; i < 7; i++) {
					int px = x + (int) ((time / (18 + i * 5) + i * 131) % (w + 20)) - 10;
					int py = y + 12 + (i * 47) % Math.max(1, h - 24) + wave(time / 260.0 + i * 3, 4);
					int wing = (int) ((time / 140 + i) % 2) * 2;
					dot(context, px, py + 1, 3, 3, mid);
					dot(context, px - 5, py + wing, 5, 1, mid);
					dot(context, px + 3, py + wing, 5, 1, mid);
				}
			}
			case "CIRCUIT" -> {
				for (int i = 0; i < 7; i++) {
					int ly = y + 10 + i * h / 7;
					int bend = x + w / 4 + (i * 83) % Math.max(1, w / 2);
					dot(context, x, ly, bend - x, 1, soft);
					dot(context, bend, ly, 1, 9, soft);
					dot(context, bend, ly + 8, x + w - bend, 1, soft);
					int p = (int) ((time / 10 + i * 97) % w);
					dot(context, x + p, x + p < bend ? ly : ly + 8, 6, 1, strong);
				}
			}
			case "RUNNER" -> {
				int round = 2 * (w - 16) + 2 * (h - 16);
				int head = (int) (time / 6 % round);
				for (int i = 0; i < 90; i++) {
					int p = Math.floorMod(head - i * 2, round);
					int color = ((0xF0 - i * 2) << 24) | rgb;
					int top = w - 16, side = h - 16;
					if (p < top) dot(context, x + 8 + p, y + 3, 2, 1, color);
					else if (p < top + side) dot(context, x + w - 4, y + 8 + p - top, 1, 2, color);
					else if (p < 2 * top + side) dot(context, x + w - 8 - (p - top - side), y + h - 4, 2, 1, color);
					else dot(context, x + 3, y + h - 8 - (p - 2 * top - side), 1, 2, color);
				}
			}
			case "FIREWORK" -> {
				for (int b = 0; b < 4; b++) {
					long run = time + b * 550L;
					float t = (run % 2200) / 2200f;
					int cx = x + (int) ((run / 2200 * 83 + b * w / 4 + 20) % w);
					int cy = y + h / 5 + b * h / 9;
					int color = rainbow((run / 2200 * 0.27f + b * 0.25f) % 1f);
					if (t < 0.25f) {
						dot(context, cx, y + h - (int) ((y + h - cy) * t * 4), 1, 6, 0x90FFE0A0);
						continue;
					}
					float r = (t - 0.25f) / 0.75f;
					int a = (int) (0xB0 * (1 - r));
					for (int i = 0; i < 20; i++) {
						double angle = i * Math.PI / 10;
						dot(context, cx + (int) (Math.cos(angle) * r * h / 4),
								cy + (int) (Math.sin(angle) * r * h / 4 + r * r * 12), 2, 2, a << 24 | color);
					}
				}
			}
			case "CONFETTI" -> {
				for (int i = 0; i < count + 10; i++) {
					int py = y + (int) ((time / (30 + i % 5 * 9) + i * 43) % h);
					int px = x + (i * 67) % w + wave(time / 300.0 + i, 7);
					dot(context, px, py, (time / 160 + i) % 2 == 0 ? 4 : 2, 3, 0x90000000 | rainbow(i * 0.17f % 1f));
				}
			}
			case "FISH" -> {
				for (int i = 0; i < 6; i++) {
					boolean left = i % 2 == 1;
					int swim = (int) ((time / (22 + i * 6) + i * 131) % (w + 40)) - 20;
					int px = x + (left ? w - swim : swim);
					int py = y + 14 + (i * 53) % Math.max(1, h - 28) + wave(time / 400.0 + i * 2, 4);
					dot(context, px, py, 12, 6, mid);
					dot(context, px + 2, py - 2, 7, 10, soft);
					dot(context, left ? px + 12 : px - 4, py - 2, 4, 10, mid);
					dot(context, left ? px + 2 : px + 9, py + 1, 1, 1, 0xC0FFFFFF);
				}
				for (int i = 0; i < count / 2; i++) {
					int rise = (int) ((time / (35 + i % 6 * 7) + i * 53) % h);
					dot(context, x + (i * 89) % w, y + h - rise, 2, 2, 0x60C0F0FF);
				}
			}
			case "FIREFLY" -> {
				for (int i = 0; i < count; i++) {
					int px = x + (i * 97) % w + wave(time / 900.0 + i, 14);
					int py = y + (i * 57) % h + wave(time / 700.0 + i * 2, 11);
					double glow = Math.abs(Math.sin(time / 600.0 + i * 1.3));
					dot(context, px - 2, py - 2, 6, 6, (int) (0x30 * glow) << 24 | rgb);
					dot(context, px, py, 2, 2, (int) (0xD0 * glow) << 24 | rgb);
				}
			}
			case "VORTEX" -> {
				int cx = x + w * 2 / 3, cy = y + h / 2;
				for (int arm = 0; arm < 4; arm++) {
					for (int i = 4; i < 34; i++) {
						double angle = arm * Math.PI / 2 + i * 0.17 - time / 800.0;
						double radius = i * h / 60.0;
						dot(context, cx + (int) (Math.cos(angle) * radius * 1.5), cy + (int) (Math.sin(angle) * radius),
								3, 2, (0xA0 - i * 4) << 24 | rgb);
					}
				}
				dot(context, cx - 4, cy - 3, 9, 7, 0xC0000000);
			}
			case "METEOR" -> {
				for (int i = 0; i < 10; i++) {
					int fall = (int) ((time / (6 + i % 5 * 2) + i * 97) % (h + 120));
					int px = x + (i * 113) % w + h / 2 - fall;
					int py = y + fall - 40;
					for (int k = 1; k < 14; k++) dot(context, px + k * 2, py - k * 2, 2, 2, (0xA0 - k * 11) << 24 | rgb);
					dot(context, px, py, 3, 3, 0xC0FFF0C0);
				}
			}
			case "EQUALIZER" -> {
				for (int i = 0; i * 8 < w; i++) {
					int tall = 6 + (int) ((Math.abs(Math.sin(time / 300.0 + i * 0.7)) * 0.6
							+ Math.abs(Math.sin(time / 170.0 + i * 1.9)) * 0.4) * h / 3);
					dot(context, x + i * 8, y + h - tall, 6, tall, soft);
					dot(context, x + i * 8, y + h - tall, 6, 2, strong);
				}
			}
			case "HEARTBEAT" -> {
				int head = (int) (time / 5 % w);
				int before = 0;
				for (int i = 0; i < w; i++) {
					int offset = Design.beat(i % 40) * 3;
					int a = 0xB0 - Math.floorMod(head - i, w);
					if (a > 0x10) {
						dot(context, x + i, y + h * 3 / 4 + Math.min(offset, before), 1, Math.abs(offset - before) + 2,
								a << 24 | rgb);
					}
					before = offset;
				}
			}
			case "HELIX" -> {
				for (int i = 0; i < w; i += 5) {
					double angle = i * 0.06 - time / 500.0;
					int swing = (int) (Math.sin(angle) * h / 7);
					int middle = y + h * 3 / 4;
					if (i % 20 == 0) dot(context, x + i, middle - Math.abs(swing), 1, Math.abs(swing) * 2, soft);
					dot(context, x + i, middle + swing, 3, 3, Math.cos(angle) > 0 ? strong : soft);
					dot(context, x + i, middle - swing, 3, 3, Math.cos(angle) > 0 ? 0x30FFFFFF : 0x80FFFFFF);
				}
			}
			case "PULSE" -> {
				for (int ring = 0; ring < 3; ring++) {
					int grow = (int) ((time / 14 + ring * w / 3) % w);
					int color = (Math.max(0, 0x70 - grow * 0x70 / w) << 24) | rgb;
					int rw = grow, rh = grow * h / w;
					int left = x + (w - rw) / 2, top = y + (h - rh) / 2;
					dot(context, left, top, rw, 1, color);
					dot(context, left, top + rh, rw, 1, color);
					dot(context, left, top, 1, rh, color);
					dot(context, left + rw, top, 1, rh, color);
				}
			}
			case "RAINBOW" -> {
				for (int i = 0; i < w; i += 4) {
					int color = rainbow((i / (float) w + time / 4000f) % 1f);
					dot(context, x + i, y + h - 6, 4, 3, 0xD0000000 | color);
					dot(context, x + i, y + 3, 4, 2, 0x90000000 | color);
				}
			}
			default -> { // SHINE: ein Lichtstreifen wandert durch das Menü
				int pos = (int) (time / 6 % (w * 2 + h));
				for (int row = 0; row < h; row += 2) {
					dot(context, x + pos - row / 2, y + row, 14, 2, 0x12FFFFFF);
					dot(context, x + pos - row / 2 + 20, y + row, 4, 2, 0x0CFFFFFF);
				}
			}
		}
	}

	private static int rainbow(float hue) {
		int rgb = 0;
		for (int n : new int[]{5, 3, 1}) {
			float k = (n + hue * 6) % 6;
			float part = 1 - 0.75f * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			rgb = (rgb << 8) | Math.round(part * 230);
		}
		return rgb;
	}
}
