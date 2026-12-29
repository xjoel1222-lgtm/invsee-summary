package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

/** Zeichnet Glasflächen, Schalter und Icons der Menüs. */
public final class Glass {
	public static final int TEXT = 0xFFFFFFFF;
	public static final int SILVER = 0xFFE4E2F0;
	public static final int MUTED = 0xFFA9A5C0;
	public static final int LINE = 0x24FFFFFF;
	public static int ACCENT = 0xFF8B5CF6;
	public static int ACCENT_LIGHT = 0xFFA78BFA;

	public static final String[] HOME = {
			"....#....", "...#.#...", "..#...#..", ".#.....#.", "#.......#",
			".#.....#.", ".#..#..#.", ".#..#..#.", ".#######."};
	public static final String[] SWORD = {
			"......###", ".....#..#", "....#..#.", "#..#..#..", "##.#.#...",
			".###.....", "..##.....", ".##.##...", "##......."};
	public static final String[] EYE = {
			".........", "..#####..", ".#.....#.", "#..###..#", "#..###..#",
			"#..###..#", ".#.....#.", "..#####..", "........."};
	public static final String[] PERSON = {
			"...###...", "..#...#..", "..#...#..", "...###...", ".........",
			"..#####..", ".#.....#.", "#.......#", "#.......#"};
	public static final String[] GEAR = {
			"...###...", ".##...##.", ".#.....#.", "#..###..#", "#..#.#..#",
			"#..###..#", ".#.....#.", ".##...##.", "...###..."};
	public static final String[] CROSS = {
			"#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#"};
	public static final String[] CHEVRON = {"#...#", ".#.#.", "..#.."};
	public static final String[] LENS = {
			".###...", "#...#..", "#...#..", "#...#..", ".###...", "....##.", ".....##"};

	private Glass() {}

	/** Übernimmt die Farben des gewählten Menü-Designs. */
	public static void applyTheme() {
		Theme theme = Theme.current();
		ACCENT = 0xFF000000 | theme.accent;
		ACCENT_LIGHT = 0xFF000000 | theme.light;
	}

	/** Akzentfarbe mit eigener Durchsichtigkeit (0 bis 255). */
	public static int accent(int alpha) {
		return (alpha << 24) | (ACCENT & 0xFFFFFF);
	}

	/** Einzug einer Zeile, damit die Ecke rund wird. */
	private static int inset(int row, int height, int radius) {
		int edge = Math.min(row, height - 1 - row);
		if (edge >= radius) return 0;
		double distance = radius - edge - 0.5;
		return radius - (int) Math.round(Math.sqrt(radius * radius - distance * distance));
	}

	/** Gefüllte, abgerundete Fläche. Nur die Ecken werden zeilenweise gezeichnet (spart Leistung). */
	public static void fill(DrawContext context, int x, int y, int width, int height, int radius, int color) {
		int r = Math.min(radius, Math.min(width, height) / 2);
		for (int row = 0; row < r; row++) {
			int in = inset(row, height, r);
			context.fill(x + in, y + row, x + width - in, y + row + 1, color);
			context.fill(x + in, y + height - 1 - row, x + width - in, y + height - row, color);
		}
		context.fill(x, y + r, x + width, y + height - r, color);
	}

	/** Dünner, abgerundeter Rahmen (nur der Rand, damit sich nichts überlagert). */
	public static void outline(DrawContext context, int x, int y, int width, int height, int radius, int color) {
		int r = Math.max(1, Math.min(radius, Math.min(width, height) / 2));
		int first = inset(0, height, r);
		context.fill(x + first, y, x + width - first, y + 1, color);
		context.fill(x + first, y + height - 1, x + width - first, y + height, color);
		for (int row = 1; row < r; row++) {
			int in = inset(row, height, r);
			int end = Math.max(in + 1, inset(row - 1, height, r));
			for (int line : new int[]{y + row, y + height - 1 - row}) {
				context.fill(x + in, line, x + end, line + 1, color);
				context.fill(x + width - end, line, x + width - in, line + 1, color);
			}
		}
		context.fill(x, y + r, x + 1, y + height - r, color);
		context.fill(x + width - 1, y + r, x + width, y + height - r, color);
	}

	/** Schwebendes Fenster: dunkles Milchglas, heller Rand, lila Schein unten rechts. */
	public static void window(DrawContext context, int x, int y, int width, int height) {
		outline(context, x - 1, y - 1, width + 2, height + 2, 11, 0x30000000);
		outline(context, x - 2, y - 2, width + 4, height + 4, 12, 0x1A000000);
		fill(context, x, y, width, height, 10, Theme.current().window);
		fill(context, x, y, width, height, 10, 0x12FFFFFF);
		outline(context, x, y, width, height, 10, 0x58FFFFFF);
		context.enableScissor(x + width / 2, y + height / 2, x + width + 4, y + height + 4);
		outline(context, x, y, width, height, 10, accent(0xD0));
		outline(context, x - 1, y - 1, width + 2, height + 2, 11, accent(0x60));
		outline(context, x - 2, y - 2, width + 4, height + 4, 12, accent(0x30));
		context.disableScissor();
	}

	/** Karte innerhalb eines Fensters; glow 0..1 hellt beim Drüberfahren auf. */
	public static void pane(DrawContext context, int x, int y, int width, int height, float glow, boolean selected) {
		int alpha = 0x12 + Math.round(glow * 0x14);
		fill(context, x, y, width, height, 6, (alpha << 24) | 0xFFFFFF);
		if (selected) fill(context, x, y, width, height, 6, accent(0x50));
		int border = 0x2A + Math.round(glow * 0x30);
		outline(context, x, y, width, height, 6, selected ? (0xC0 << 24) | (ACCENT_LIGHT & 0xFFFFFF) : (border << 24) | 0xFFFFFF);
	}

	/** Runder Schalter: lila = an, grau = aus. position läuft von 0 bis 1. */
	public static void toggle(DrawContext context, int x, int y, float position) {
		boolean on = position > 0.5f;
		fill(context, x, y, 24, 12, 6, on ? ACCENT : 0x50FFFFFF);
		int knob = x + 1 + Math.round(position * 12);
		fill(context, knob, y + 1, 10, 10, 5, on ? Theme.current().knob : 0xFFD6D3E4);
	}

	public static void icon(DrawContext context, int x, int y, String[] pixels, int color) {
		for (int row = 0; row < pixels.length; row++) {
			String line = pixels[row];
			// Nebeneinander liegende Punkte als ein Rechteck zeichnen
			for (int start = line.indexOf('#'); start >= 0; start = line.indexOf('#', start)) {
				int end = start;
				while (end < line.length() && line.charAt(end) == '#') end++;
				context.fill(x + start, y + row, x + end, y + row + 1, color);
				start = end;
			}
		}
	}
}
