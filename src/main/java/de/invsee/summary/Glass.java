package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;

/** Zeichnet die weißen Glasflächen, Rahmen und kleinen Icons der Menüs. */
public final class Glass {
	public static final int TEXT = 0xFFFFFFFF;
	public static final int SILVER = 0xFFD2D7DF;
	public static final int MUTED = 0xFFAEB4BE;
	public static final int LINE = 0x30FFFFFF;
	public static final int BORDER = 0x70FFFFFF;

	private static final int[] CORNER = {4, 2, 1, 1};

	public static final String[] HOME = {
			"....#....", "...###...", "..##.##..", ".##...##.", "##.....##",
			".#.....#.", ".#..#..#.", ".#..#..#.", ".#######."};
	public static final String[] SWORD = {
			"......###", ".....####", "....###..", "#..###...", "##.##....",
			".###.....", "..##.....", ".##.##...", "##......."};
	public static final String[] EYE = {
			".........", "..#####..", ".##...##.", "##..#..##", "#..###..#",
			"##..#..##", ".##...##.", "..#####..", "........."};
	public static final String[] PERSON = {
			"...###...", "...###...", "...###...", ".........", ".#######.",
			"#########", "##.###.##", "...#.#...", "..##.##.."};
	public static final String[] GEAR = {
			"...###...", ".#.###.#.", ".#######.", "###...###", "###...###",
			"###...###", ".#######.", ".#.###.#.", "...###..."};
	public static final String[] CROSS = {
			"##...##", ".##.##.", "..###..", "...#...", "..###..", ".##.##.", "##...##"};

	private Glass() {}

	private static int inset(int row, int height) {
		int edge = Math.min(row, height - 1 - row);
		return edge < CORNER.length ? CORNER[edge] : 0;
	}

	/** Gefüllte, abgerundete Fläche. */
	public static void fill(DrawContext context, int x, int y, int width, int height, int color) {
		for (int row = 0; row < height; row++) {
			int in = inset(row, height);
			context.fill(x + in, y + row, x + width - in, y + row + 1, color);
		}
	}

	/** Dünner, abgerundeter Rahmen (nur der Rand, damit sich nichts überlagert). */
	public static void outline(DrawContext context, int x, int y, int width, int height, int color) {
		for (int row = 0; row < height; row++) {
			int in = inset(row, height);
			if (row == 0 || row == height - 1) {
				context.fill(x + in, y + row, x + width - in, y + row + 1, color);
				continue;
			}
			int before = Math.min(inset(row - 1, height), inset(row + 1, height));
			int outer = Math.max(inset(row - 1, height), inset(row + 1, height));
			int end = Math.max(in + 1, row == 1 || row == height - 2 ? outer : before);
			context.fill(x + in, y + row, x + end, y + row + 1, color);
			context.fill(x + width - end, y + row, x + width - in, y + row + 1, color);
		}
	}

	/** Großes schwebendes Fenster mit weichem Schatten und Lichtreflex. */
	public static void window(DrawContext context, int x, int y, int width, int height) {
		outline(context, x - 1, y, width + 2, height + 2, 0x30000000);
		outline(context, x - 2, y, width + 4, height + 4, 0x1C000000);
		outline(context, x - 3, y, width + 6, height + 6, 0x0C000000);
		fill(context, x, y, width, height, 0x30101318); // leicht abdunkeln, damit Schrift lesbar bleibt
		fill(context, x, y, width, height, 0x26FFFFFF); // weißes Milchglas, ca. 15 %
		fill(context, x, y, width, Math.min(26, height), 0x0CFFFFFF);
		outline(context, x, y, width, height, BORDER);
		context.fill(x + 8, y + 1, x + width / 2, y + 2, 0x50FFFFFF);
	}

	/** Kleinere Glasfläche innerhalb eines Fensters; glow 0..1 hellt beim Drüberfahren auf. */
	public static void pane(DrawContext context, int x, int y, int width, int height, float glow, boolean selected) {
		int alpha = (selected ? 0x48 : 0x14) + Math.round(glow * 0x1C);
		fill(context, x, y, width, height, (alpha << 24) | 0xFFFFFF);
		int border = (selected ? 0x98 : 0x38) + Math.round(glow * 0x30);
		outline(context, x, y, width, height, (border << 24) | 0xFFFFFF);
	}

	/** Schalter: weiß = an, durchsichtig grau = aus. position läuft von 0 bis 1. */
	public static void toggle(DrawContext context, int x, int y, float position) {
		boolean on = position > 0.5f;
		fill(context, x, y, 24, 12, on ? 0xF0FFFFFF : 0x50808890);
		outline(context, x, y, 24, 12, on ? 0xFFFFFFFF : 0x60FFFFFF);
		int knob = x + 2 + Math.round(position * 12);
		fill(context, knob, y + 2, 8, 8, on ? 0xFF6A707A : 0xFFD8DCE2);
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
