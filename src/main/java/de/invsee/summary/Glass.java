package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

/** Zeichnet Glasflächen, Schalter und Icons der Menüs. */
public final class Glass {
	public static final int TEXT = 0xFFFFFFFF;
	public static final int SILVER = 0xFFE4E2F0;
	public static final int MUTED = 0xFFA9A5C0;
	public static final int LINE = 0x24FFFFFF;
	public static final int ACCENT = 0xFF8B5CF6;
	public static final int ACCENT_LIGHT = 0xFFA78BFA;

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

	/** Einzug einer Zeile, damit die Ecke rund wird. */
	private static int inset(int row, int height, int radius) {
		int edge = Math.min(row, height - 1 - row);
		if (edge >= radius) return 0;
		double distance = radius - edge - 0.5;
		return radius - (int) Math.round(Math.sqrt(radius * radius - distance * distance));
	}

	/** Gefüllte, abgerundete Fläche. */
	public static void fill(DrawContext context, int x, int y, int width, int height, int radius, int color) {
		int r = Math.min(radius, Math.min(width, height) / 2);
		for (int row = 0; row < height; row++) {
			int in = inset(row, height, r);
			context.fill(x + in, y + row, x + width - in, y + row + 1, color);
		}
	}

	/** Dünner, abgerundeter Rahmen (nur der Rand, damit sich nichts überlagert). */
	public static void outline(DrawContext context, int x, int y, int width, int height, int radius, int color) {
		int r = Math.min(radius, Math.min(width, height) / 2);
		for (int row = 0; row < height; row++) {
			int in = inset(row, height, r);
			if (row == 0 || row == height - 1) {
				context.fill(x + in, y + row, x + width - in, y + row + 1, color);
				continue;
			}
			int end = Math.max(in + 1, Math.max(inset(row - 1, height, r), inset(row + 1, height, r)));
			context.fill(x + in, y + row, x + end, y + row + 1, color);
			context.fill(x + width - end, y + row, x + width - in, y + row + 1, color);
		}
	}

	/** Schwebendes Fenster: dunkles Milchglas, heller Rand, lila Schein unten rechts. */
	public static void window(DrawContext context, int x, int y, int width, int height) {
		outline(context, x - 1, y - 1, width + 2, height + 2, 11, 0x30000000);
		outline(context, x - 2, y - 2, width + 4, height + 4, 12, 0x1A000000);
		fill(context, x, y, width, height, 10, 0xA8262438);
		fill(context, x, y, width, height, 10, 0x12FFFFFF);
		outline(context, x, y, width, height, 10, 0x58FFFFFF);
		context.enableScissor(x + width / 2, y + height / 2, x + width + 4, y + height + 4);
		outline(context, x, y, width, height, 10, 0xD08B5CF6);
		outline(context, x - 1, y - 1, width + 2, height + 2, 11, 0x608B5CF6);
		outline(context, x - 2, y - 2, width + 4, height + 4, 12, 0x308B5CF6);
		context.disableScissor();
	}

	/** Karte innerhalb eines Fensters; glow 0..1 hellt beim Drüberfahren auf. */
	public static void pane(DrawContext context, int x, int y, int width, int height, float glow, boolean selected) {
		int alpha = 0x12 + Math.round(glow * 0x14);
		fill(context, x, y, width, height, 6, (alpha << 24) | 0xFFFFFF);
		if (selected) fill(context, x, y, width, height, 6, 0x508B5CF6);
		int border = 0x2A + Math.round(glow * 0x30);
		outline(context, x, y, width, height, 6, selected ? 0xC0A78BFA : (border << 24) | 0xFFFFFF);
	}

	/** Runder Schalter: lila = an, grau = aus. position läuft von 0 bis 1. */
	public static void toggle(DrawContext context, int x, int y, float position) {
		boolean on = position > 0.5f;
		fill(context, x, y, 24, 12, 6, on ? ACCENT : 0x50FFFFFF);
		int knob = x + 1 + Math.round(position * 12);
		fill(context, knob, y + 1, 10, 10, 5, on ? 0xFFEDE9FE : 0xFFD6D3E4);
	}

	public static void icon(DrawContext context, int x, int y, String[] pixels, int color) {
		for (int row = 0; row < pixels.length; row++) {
			for (int column = 0; column < pixels[row].length(); column++) {
				if (pixels[row].charAt(column) == '#') {
					context.fill(x + column, y + row, x + column + 1, y + row + 1, color);
				}
			}
		}
	}
}
