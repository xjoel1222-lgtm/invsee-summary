package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Aussehen der Kästchen. Die Wahl steht in config/invseesummary_design.txt. */
public enum Design {
	//        Name        oben        unten       Akzent    Schrift   Effekt
	KRISTALL("Kristall", 0xD0A8E8FF, 0xD0705CC8, 0xE0FFFF, 0xFFFFFFFF, Effect.FACETS),
	DIAMANT("Diamant", 0xE02FBFC4, 0xE00B4F6C, 0x8FFFF4, 0xFFFFFFFF, Effect.SPARKLE),
	SCHWARZ("Schwarz", 0xF0181818, 0xF0000000, 0x6A6A6A, 0xFFFFFFFF, Effect.SHINE),
	NETHERIT("Netherit", 0xF04A4044, 0xF01C181A, 0xC09A80, 0xFFF0DCCF, Effect.SHINE),
	SMARAGD("Smaragd", 0xE01FAF5C, 0xE0064A2C, 0xB0FFD0, 0xFFFFFFFF, Effect.FACETS),
	AMETHYST("Amethyst", 0xE09A62D8, 0xE0301250, 0xF0C8FF, 0xFFFFFFFF, Effect.SPARKLE),
	RUBIN("Rubin", 0xE0D02048, 0xE0500418, 0xFFB0C0, 0xFFFFFFFF, Effect.FACETS),
	ENDER("Ender", 0xF0143C3A, 0xF0080814, 0xC060FF, 0xFFE8D0FF, Effect.STARS),
	GALAXIE("Galaxie", 0xF0281858, 0xF0060818, 0x80A0FF, 0xFFFFFFFF, Effect.STARS),
	LAVA("Lava", 0xE8FF8A18, 0xE8801000, 0xFFE060, 0xFFFFFFFF, Effect.GLOW),
	EIS("Eis", 0xD8F0FCFF, 0xD890C8F0, 0xFFFFFF, 0xFF123A60, Effect.SPARKLE),
	SAKURA("Sakura", 0xE8FFC0D8, 0xE8E06898, 0xFFFFFF, 0xFF501030, Effect.STARS),
	NEON("Neon", 0xE8080810, 0xE8080810, 0x20F0FF, 0xFF60F8FF, Effect.GLOW),
	TOXIC("Toxic", 0xE8101808, 0xE8183008, 0x80FF20, 0xFFC0FF80, Effect.GLOW),
	SUNSET("Sunset", 0xE8FF7A59, 0xE85A2A82, 0xFFD080, 0xFFFFFFFF, Effect.SHINE),
	GLAS("Frost", 0x50FFFFFF, 0x18FFFFFF, 0xFFFFFF, 0xFFFFFFFF, Effect.SHINE);

	private enum Effect { SHINE, SPARKLE, STARS, FACETS, GLOW }

	public static final int BOX_HEIGHT = 22;
	private static final int[] INSET = {4, 2, 1, 1};

	public final String label;
	private final int top, bottom, accent, text;
	private final Effect effect;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_design.txt");
	private static Design current;

	Design(String label, int top, int bottom, int accent, int text, Effect effect) {
		this.label = label;
		this.top = top;
		this.bottom = bottom;
		this.accent = accent;
		this.text = text;
		this.effect = effect;
	}

	/** Zeichnet ein Item-Kästchen mit Anzahl (oder in der Vorschau mit Namen). */
	public void draw(DrawContext context, TextRenderer font, ItemStack icon, String value, boolean empty,
			int x, int y, int width) {
		if (effect == Effect.GLOW) {
			roundedRect(context, x - 2, y - 2, width + 4, BOX_HEIGHT + 4, alpha(0x30), alpha(0x30));
			roundedRect(context, x - 1, y - 1, width + 2, BOX_HEIGHT + 2, alpha(0x70), alpha(0x70));
		}
		roundedRect(context, x, y, width, BOX_HEIGHT, top, bottom);
		decorate(context, x, y, width);
		// Helle Fläche hinter dem Item
		roundedRect(context, x + 3, y + 2, 20, 18, alpha(0x38), alpha(0x18));
		context.drawItem(icon, x + 5, y + 3);
		boolean dark = (text & 0xFF0000) < 0x800000 && (text & 0x00FF00) < 0x8000;
		context.drawText(font, value, x + 28, y + 7, empty ? 0xFFA0A0A0 : text, !dark);
	}

	private int alpha(int a) {
		return (a << 24) | accent;
	}

	private void decorate(DrawContext context, int x, int y, int width) {
		long time = System.currentTimeMillis();
		// feiner Lichtschein oben
		context.fill(x + 5, y + 1, x + width - 5, y + 2, alpha(0x60));
		switch (effect) {
			case SHINE, SPARKLE, FACETS -> {
				// Glanzstreifen, der langsam über das Kästchen wandert
				int pos = (int) (time / 18 % (width * 3L));
				for (int row = 3; row < BOX_HEIGHT - 3; row++) {
					int sx = pos - row / 2;
					if (sx >= 2 && sx < width - 6) context.fill(x + sx, y + row, x + sx + 4, y + row + 1, 0x38FFFFFF);
				}
				if (effect == Effect.FACETS) {
					// schräge Kristallflächen
					for (int row = 2; row < BOX_HEIGHT - 2; row++) {
						int fx = x + width - 30 + row / 2;
						context.fill(fx, y + row, fx + 9, y + row + 1, alpha(0x28));
						context.fill(fx + 13, y + row, x + width - 2, y + row + 1, alpha(0x18));
					}
				}
				if (effect == Effect.SPARKLE) {
					sparkle(context, x + width - 9, y + 6, time);
					sparkle(context, x + width - 19, y + 15, time + 600);
				}
			}
			case STARS -> {
				for (int i = 0; i < 7; i++) {
					int sx = x + 27 + (i * 37) % Math.max(1, width - 32);
					int sy = y + 3 + (i * 11) % 16;
					int a = 0x40 + (int) (0x80 * Math.abs(Math.sin(time / 500.0 + i * 1.7)));
					context.fill(sx, sy, sx + 1, sy + 1, alpha(a));
				}
			}
			case GLOW -> context.fill(x + 5, y + BOX_HEIGHT - 2, x + width - 5, y + BOX_HEIGHT - 1, alpha(0xC0));
		}
	}

	private void sparkle(DrawContext context, int cx, int cy, long time) {
		int a = (int) (0xE0 * Math.abs(Math.sin(time / 450.0)));
		if (a < 0x10) return;
		context.fill(cx, cy - 2, cx + 1, cy + 3, alpha(a));
		context.fill(cx - 2, cy, cx + 3, cy + 1, alpha(a));
	}

	/** Rechteck mit runden Ecken und Farbverlauf von oben nach unten. */
	public static void roundedRect(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
		for (int row = 0; row < height; row++) {
			int edge = Math.min(row, height - 1 - row);
			int inset = edge < INSET.length ? INSET[edge] : 0;
			context.fill(x + inset, y + row, x + width - inset, y + row + 1,
					mix(top, bottom, row / (float) Math.max(1, height - 1)));
		}
	}

	private static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int from = (a >>> shift) & 0xFF;
			int to = (b >>> shift) & 0xFF;
			result |= Math.round(from + (to - from) * t) << shift;
		}
		return result;
	}

	public static Design current() {
		if (current == null) {
			current = KRISTALL;
			try {
				if (Files.exists(FILE)) current = valueOf(Files.readString(FILE).trim());
			} catch (IOException | IllegalArgumentException e) {
				System.err.println("[Invsee Summary] Design konnte nicht gelesen werden: " + e);
			}
		}
		return current;
	}

	public static void select(Design design) {
		current = design;
		try {
			Files.writeString(FILE, design.name());
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Design konnte nicht gespeichert werden: " + e);
		}
	}
}
