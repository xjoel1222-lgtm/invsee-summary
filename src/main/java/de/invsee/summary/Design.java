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
	KRISTALL("Kristall", "Crystal", 0xD0A8E8FF, 0xD0705CC8, 0xE0FFFF, 0xFFFFFFFF, Effect.FACETS),
	DIAMANT("Diamant", "Diamond", 0xE02FBFC4, 0xE00B4F6C, 0x8FFFF4, 0xFFFFFFFF, Effect.SPARKLE),
	SCHWARZ("Schwarz", "Black", 0xF0181818, 0xF0000000, 0x6A6A6A, 0xFFFFFFFF, Effect.SHINE),
	NETHERIT("Netherit", "Netherite", 0xF04A4044, 0xF01C181A, 0xC09A80, 0xFFF0DCCF, Effect.SHINE),
	SMARAGD("Smaragd", "Emerald", 0xE01FAF5C, 0xE0064A2C, 0xB0FFD0, 0xFFFFFFFF, Effect.FACETS),
	AMETHYST("Amethyst", "Amethyst", 0xE09A62D8, 0xE0301250, 0xF0C8FF, 0xFFFFFFFF, Effect.SPARKLE),
	RUBIN("Rubin", "Ruby", 0xE0D02048, 0xE0500418, 0xFFB0C0, 0xFFFFFFFF, Effect.FACETS),
	ENDER("Ender", "Ender", 0xF0143C3A, 0xF0080814, 0xC060FF, 0xFFE8D0FF, Effect.STARS),
	GALAXIE("Galaxie", "Galaxy", 0xF0281858, 0xF0060818, 0x80A0FF, 0xFFFFFFFF, Effect.STARS),
	LAVA("Lava", "Lava", 0xE8FF8A18, 0xE8801000, 0xFFE060, 0xFFFFFFFF, Effect.GLOW),
	EIS("Eis", "Ice", 0xD8F0FCFF, 0xD890C8F0, 0xFFFFFF, 0xFF123A60, Effect.SPARKLE),
	SAKURA("Sakura", "Sakura", 0xE8FFC0D8, 0xE8E06898, 0xFFFFFF, 0xFF501030, Effect.STARS),
	NEON("Neon", "Neon", 0xE8080810, 0xE8080810, 0x20F0FF, 0xFF60F8FF, Effect.GLOW),
	TOXIC("Toxic", "Toxic", 0xE8101808, 0xE8183008, 0x80FF20, 0xFFC0FF80, Effect.GLOW),
	SUNSET("Sunset", "Sunset", 0xE8FF7A59, 0xE85A2A82, 0xFFD080, 0xFFFFFFFF, Effect.SHINE),
	GLAS("Frost", "Frost", 0x50FFFFFF, 0x18FFFFFF, 0xFFFFFF, 0xFFFFFFFF, Effect.SHINE),
	WEIHNACHT("Xmas", "Xmas", 0xF0B01828, 0xF00E5028, 0xFFFFFF, 0xFFFFFFFF, Effect.SNOW),
	HALLOWEEN("Grusel", "Spooky", 0xF0E06808, 0xF0280838, 0xFFA020, 0xFFFFE0B0, Effect.BATS),
	REGENBOGEN("Bunt", "Rainbow", 0, 0, 0xFFFFFF, 0xFFFFFFFF, Effect.RAINBOW),
	EIGENES("Eigenes", "Custom", 0, 0, 0, 0xFFFFFFFF, Effect.SHINE);

	private enum Effect { SHINE, SPARKLE, STARS, FACETS, GLOW, SNOW, BATS, RAINBOW }

	public static final int BOX_HEIGHT = 22;
	private static final int[] ROUND = {4, 2, 1, 1};
	private static final int[] SQUARE = {};

	/** Für die Einblend-Animation: 0 = unsichtbar, 1 = ganz sichtbar. */
	public static float fade = 1f;

	private final String de, en;
	private final int top, bottom, accent, text;
	private final Effect effect;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_design.txt");
	private static Design current;

	Design(String de, String en, int top, int bottom, int accent, int text, Effect effect) {
		this.de = de;
		this.en = en;
		this.top = top;
		this.bottom = bottom;
		this.accent = accent;
		this.text = text;
		this.effect = effect;
	}

	public String label() {
		return Settings.s(de, en);
	}

	public boolean favorite() {
		return Settings.getSet("favoriteDesigns").contains(name());
	}

	/** Zeichnet ein Item-Kästchen mit Anzahl (oder in der Vorschau mit Namen). */
	public void draw(DrawContext context, TextRenderer font, ItemStack icon, String value, boolean empty,
			int x, int y, int width) {
		long time = System.currentTimeMillis();
		int first = top;
		int second = bottom;
		if (effect == Effect.RAINBOW) {
			float hue = (time % 6000) / 6000f;
			first = 0xE0000000 | hue(hue);
			second = 0xE0000000 | hue(hue + 0.25f);
		} else if (this == EIGENES) {
			first = 0xE8000000 | Settings.getInt("customTop", 0x3060C0);
			second = 0xE8000000 | Settings.getInt("customBottom", 0x101830);
		}

		if (effect == Effect.GLOW) {
			box(context, x - 2, y - 2, width + 4, BOX_HEIGHT + 4, visible(alpha(0x30)), visible(alpha(0x30)));
			box(context, x - 1, y - 1, width + 2, BOX_HEIGHT + 2, visible(alpha(0x70)), visible(alpha(0x70)));
		}
		box(context, x, y, width, BOX_HEIGHT, visible(first), visible(second));
		decorate(context, x, y, width, time);
		box(context, x + 3, y + 2, 20, 18, visible(alpha(0x38)), visible(alpha(0x18)));
		context.drawItem(icon, x + 5, y + 3);

		int color = Settings.textColor() != 0 ? Settings.textColor() : text;
		boolean dark = ((color >> 16) & 0xFF) < 0x80 && ((color >> 8) & 0xFF) < 0x80;
		context.drawText(font, value, x + 28, y + 7, empty ? 0xFFA0A0A0 : color, !dark);
	}

	/** Wendet Deckkraft und Einblenden auf eine Farbe an. */
	private static int visible(int color) {
		int a = Math.round((color >>> 24) * (Settings.opacity() / 100f) * fade);
		return (a << 24) | (color & 0xFFFFFF);
	}

	private int accentColor() {
		return this == EIGENES ? Settings.getInt("customAccent", 0x80C0FF) : accent;
	}

	private int alpha(int a) {
		return (a << 24) | accentColor();
	}

	private void dot(DrawContext context, int x, int y, int w, int h, int color) {
		context.fill(x, y, x + w, y + h, visible(color));
	}

	private void decorate(DrawContext context, int x, int y, int width, long time) {
		dot(context, x + 5, y + 1, width - 10, 1, alpha(0x60));
		int room = Math.max(1, width - 32);
		switch (effect) {
			case SHINE, SPARKLE, FACETS, RAINBOW -> {
				int pos = (int) (time / 18 % (width * 3L));
				for (int row = 3; row < BOX_HEIGHT - 3; row++) {
					int sx = pos - row / 2;
					if (sx >= 2 && sx < width - 6) dot(context, x + sx, y + row, 4, 1, 0x38FFFFFF);
				}
				if (effect == Effect.FACETS) {
					for (int row = 2; row < BOX_HEIGHT - 2; row++) {
						int fx = x + width - 30 + row / 2;
						dot(context, fx, y + row, 9, 1, alpha(0x28));
						dot(context, fx + 13, y + row, x + width - 2 - (fx + 13), 1, alpha(0x18));
					}
				}
				if (effect == Effect.SPARKLE) {
					sparkle(context, x + width - 9, y + 6, time);
					sparkle(context, x + width - 19, y + 15, time + 600);
				}
			}
			case STARS -> {
				for (int i = 0; i < 7; i++) {
					int a = 0x40 + (int) (0x80 * Math.abs(Math.sin(time / 500.0 + i * 1.7)));
					dot(context, x + 27 + (i * 37) % room, y + 3 + (i * 11) % 16, 1, 1, alpha(a));
				}
			}
			case SNOW -> {
				for (int i = 0; i < 9; i++) {
					int sy = (int) ((time / (90 + i * 13) + i * 7) % (BOX_HEIGHT - 4));
					dot(context, x + 26 + (i * 23) % room, y + 2 + sy, i % 3 == 0 ? 2 : 1, i % 3 == 0 ? 2 : 1, 0xD0FFFFFF);
				}
				dot(context, x + 4, y, width - 8, 2, 0xF0FFFFFF);
			}
			case BATS -> {
				for (int i = 0; i < 2; i++) {
					int bx = x + 28 + (int) ((time / (40 + i * 25) + i * 31) % room);
					int by = y + 3 + i * 11 + (int) Math.round(Math.sin(time / 200.0 + i * 3));
					int wing = (time / 160 + i) % 2 == 0 ? 0 : 1;
					dot(context, bx, by + 1, 2, 2, 0xF0100010);
					dot(context, bx - 3, by + wing, 3, 1, 0xF0100010);
					dot(context, bx + 2, by + wing, 3, 1, 0xF0100010);
				}
			}
			case GLOW -> dot(context, x + 5, y + BOX_HEIGHT - 2, width - 10, 1, alpha(0xC0));
		}
	}

	private void sparkle(DrawContext context, int cx, int cy, long time) {
		int a = (int) (0xE0 * Math.abs(Math.sin(time / 450.0)));
		if (a < 0x10) return;
		dot(context, cx, cy - 2, 1, 5, alpha(a));
		dot(context, cx - 2, cy, 5, 1, alpha(a));
	}

	/** Regenbogenfarbe zu einem Farbton zwischen 0 und 1. */
	private static int hue(float h) {
		int rgb = 0;
		for (int i = 0; i < 3; i++) {
			float k = (h * 6 + new float[]{5, 3, 1}[i]) % 6;
			float v = 1 - 0.75f * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			rgb = (rgb << 8) | Math.round(v * 220);
		}
		return rgb;
	}

	/** Kästchen mit der gewählten Eckenform. */
	private static void box(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
		fillShape(context, x, y, width, height, top, bottom, Settings.getBool("square", false) ? SQUARE : ROUND);
	}

	/** Rechteck mit runden Ecken und Farbverlauf (für die Menüs). */
	public static void roundedRect(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
		fillShape(context, x, y, width, height, top, bottom, ROUND);
	}

	private static void fillShape(DrawContext context, int x, int y, int width, int height, int top, int bottom,
			int[] insets) {
		for (int row = 0; row < height; row++) {
			int edge = Math.min(row, height - 1 - row);
			int inset = edge < insets.length ? insets[edge] : 0;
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
