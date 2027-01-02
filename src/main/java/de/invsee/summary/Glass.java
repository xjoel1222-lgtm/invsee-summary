package de.invsee.summary;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Zeichnet Glasflächen, Schalter und Icons der Menüs. */
public final class Glass {
	// Alle Menüfarben. applyTheme füllt sie aus der Palette.
	public static int TEXT, SILVER, MUTED, LINE, ACCENT, ACCENT_LIGHT;
	public static int BACKGROUND, MENU, SIDEBAR, BUTTON, HOVER, BORDER, SELECT, ON_SELECT, KNOB;

	/** Namen der Icon-Bilder in textures/icons. */
	public static final String HOME = "home", SWORD = "combat", EYE = "visuals", PERSON = "player", GEAR = "config",
			CROSS = "close", CHEVRON = "down", LENS = "search", RESET = "reset", NEXT = "next";

	private static final Map<String, Identifier> ICONS = new HashMap<>();

	private Glass() {}

	/** Übernimmt die aktuellen Farben; wird vor jedem Zeichnen aufgerufen. */
	public static void applyTheme() {
		int[] colors = Palette.current();
		int text = colors[Palette.Role.TEXT.ordinal()];
		int menu = colors[Palette.Role.MENU.ordinal()];
		int accent = colors[Palette.Role.ACCENT.ordinal()];
		int select = colors[Palette.Role.SELECT.ordinal()];
		TEXT = 0xFF000000 | text;
		SILVER = 0xFF000000 | Palette.mix(text, menu, 0.10f);
		MUTED = 0xFF000000 | Palette.mix(text, menu, 0.35f);
		ACCENT = 0xFF000000 | accent;
		ACCENT_LIGHT = 0xFF000000 | Palette.mix(accent, 0xFFFFFF, 0.30f);
		BACKGROUND = 0xFF000000 | colors[Palette.Role.BACKGROUND.ordinal()];
		MENU = 0xFF000000 | menu;
		SIDEBAR = 0xFF000000 | colors[Palette.Role.SIDEBAR.ordinal()];
		BUTTON = 0xFF000000 | colors[Palette.Role.BUTTON.ordinal()];
		HOVER = 0xFF000000 | colors[Palette.Role.HOVER.ordinal()];
		BORDER = 0xFF000000 | colors[Palette.Role.BORDER.ordinal()];
		LINE = alpha(BORDER, 0xA0);
		SELECT = 0xFF000000 | select;
		ON_SELECT = readableOn(select, text);
		KNOB = readableOn(accent, 0xF5F0FF);
	}

	/** Auf sehr hellen Flächen dunkel schreiben. */
	private static int readableOn(int background, int light) {
		int luma = ((background >> 16 & 0xFF) * 3 + (background >> 8 & 0xFF) * 6 + (background & 0xFF)) / 10;
		return 0xFF000000 | (luma > 190 ? 0x20242C : light);
	}

	/** Farbe mit eigener Durchsichtigkeit (0 bis 255). */
	public static int alpha(int color, int alpha) {
		return (alpha << 24) | (color & 0xFFFFFF);
	}

	/** Abdunkeln hinter dem Menü in der Hintergrundfarbe. */
	public static void backdrop(DrawContext context, int width, int height) {
		int strength = Math.max(0, Math.min(100, Settings.getInt("menuDim", 35)));
		context.fill(0, 0, width, height, alpha(BACKGROUND, strength * 255 / 100));
		MenuFx.sky(context, width, height);
	}

	public static boolean square() {
		return Settings.getBool("menuSquare", true);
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
		int r = square() ? 0 : Math.min(radius, Math.min(width, height) / 2);
		for (int row = 0; row < r; row++) {
			int in = inset(row, height, r);
			context.fill(x + in, y + row, x + width - in, y + row + 1, color);
			context.fill(x + in, y + height - 1 - row, x + width - in, y + height - row, color);
		}
		context.fill(x, y + r, x + width, y + height - r, color);
	}

	/** Dünner, abgerundeter Rahmen (nur der Rand, damit sich nichts überlagert). */
	public static void outline(DrawContext context, int x, int y, int width, int height, int radius, int color) {
		int r = square() ? 1 : Math.max(1, Math.min(radius, Math.min(width, height) / 2));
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

	/** Schwebendes Fenster mit feinem Rand. */
	public static void window(DrawContext context, int x, int y, int width, int height) {
		outline(context, x - 1, y - 1, width + 2, height + 2, 11, 0x30000000); // Schatten
		outline(context, x - 2, y - 2, width + 4, height + 4, 12, 0x1A000000);
		int opacity = Math.max(30, Math.min(100, Settings.getInt("menuOpacity", 100)));
		int a = Palette.windowAlpha() * opacity / 100;
		Design style = MenuStyle.current();
		if (style == null) {
			fill(context, x, y, width, height, 10, alpha(MENU, a));
		} else {
			// Verlauf von oben nach unten, darüber das Motiv
			fill(context, x, y, width, height, 10, alpha(SIDEBAR, a));
			fill(context, x, y, width, 20, 10, alpha(MENU, a));
			context.fillGradient(x, y + 10, x + width, y + height - 10, alpha(MENU, a), alpha(SIDEBAR, a));
			if (width > 120 && height > 60) {
				long time = Settings.getBool("menuAnimate", true) && !Settings.lowPower() ? System.currentTimeMillis() : 1200;
				MenuStyle.strength = Settings.getInt("motifStrength", 100);
				MenuStyle.motif(context, style, x, y, width, height, ACCENT, time);
				MenuStyle.strength = 100;
			}
		}
		outline(context, x, y, width, height, 10, alpha(BORDER, 0xE0));
		if (Settings.getBool("accentFrame", true)) {
			// Farbige Leiste oben und weiches Leuchten rund ums Fenster
			context.fillGradient(x + 1, y + 1, x + width - 1, y + 3, ACCENT_LIGHT, ACCENT);
			outline(context, x - 1, y - 1, width + 2, height + 2, 11, alpha(ACCENT, 0x70));
			outline(context, x - 2, y - 2, width + 4, height + 4, 12, alpha(ACCENT, 0x30));
		}
	}

	/** Karte oder Button; glow 0..1 blendet beim Drüberfahren zur Hover-Farbe. */
	public static void pane(DrawContext context, int x, int y, int width, int height, float glow, boolean selected) {
		fill(context, x, y, width, height, 6, alpha(Palette.mix(BUTTON, HOVER, glow), MenuStyle.current() == null ? 0xD0 : 0xA8));
		if (selected) fill(context, x, y, width, height, 6, alpha(SELECT, 0x60));
		outline(context, x, y, width, height, 6, selected ? alpha(SELECT, 0xE0) : alpha(BORDER, 0xC0));
	}

	/** Schalter: Akzentfarbe = an. position läuft von 0 bis 1. */
	public static void toggle(DrawContext context, int x, int y, float position) {
		boolean on = position > 0.5f;
		// Farbe blendet über, der Knopf zieht sich beim Gleiten in die Länge
		int track = 0xFF000000 | Palette.mix(BORDER & 0xFFFFFF, ACCENT & 0xFFFFFF, position);
		if (on && MenuFx.strength() > 0) outline(context, x - 1, y - 1, 26, 14, 7, alpha(ACCENT_LIGHT, Math.round(position * 80)));
		fill(context, x, y, 24, 12, 6, track);
		int stretch = Math.round((1 - Math.abs(2 * position - 1)) * 5);
		int knob = x + 1 + Math.round(position * (12 - stretch));
		fill(context, knob, y + 1, 10 + stretch, 10, 5, on ? KNOB : SILVER);
	}

	/** Glattes Linien-Icon, 9x9 Spielpixel. */
	public static void icon(DrawContext context, int x, int y, String name, int color) {
		Identifier id = ICONS.computeIfAbsent(name,
				n -> Identifier.of("invseesummary", "textures/icons/" + n + ".png"));
		context.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, 9, 9, 36, 36, 36, 36, color);
	}
}
