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
	LILA("Lila", 0xD0502878, 0xFFFFFFFF),
	DUNKEL("Dunkel", 0xD0101010, 0xFFFFFFFF),
	HELL("Hell", 0xE8F0F0F0, 0xFF202020),
	GOLD("Gold", 0xD0805808, 0xFFFFF0B0),
	ROT("Rot", 0xD0781C1C, 0xFFFFFFFF),
	BLAU("Blau", 0xD0184878, 0xFFFFFFFF),
	GLAS("Glas", 0x38FFFFFF, 0xFFFFFFFF),
	KLAR("Klar", 0x50000000, 0xFFFFFFFF),
	OHNE("Ohne", 0, 0xFFFFFFFF);

	public static final int BOX_HEIGHT = 22;

	public final String label;
	private final int background, text;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_design.txt");
	private static Design current;

	Design(String label, int background, int text) {
		this.label = label;
		this.background = background;
		this.text = text;
	}

	/** Zeichnet ein Item-Kästchen. */
	public void draw(DrawContext context, TextRenderer font, ItemStack icon, long count, int x, int y, int width) {
		if (background != 0) roundedRect(context, x, y, width, BOX_HEIGHT, background);
		context.drawItem(icon, x + 6, y + 3);
		int color = count == 0 ? 0xFF909090 : text;
		// Auf hellem Hintergrund ohne Schatten, sonst wirkt die Schrift unscharf
		context.drawText(font, count + "x", x + 30, y + 7, color, this != HELL);
	}

	/** Rechteck mit runden Ecken. Die Flächen überlappen nicht, damit Transparenz gleichmäßig bleibt. */
	public static void roundedRect(DrawContext context, int x, int y, int width, int height, int color) {
		int[] inset = {4, 2, 1, 1};
		int r = inset.length;
		for (int i = 0; i < r; i++) {
			context.fill(x + inset[i], y + i, x + width - inset[i], y + i + 1, color);
			context.fill(x + inset[i], y + height - 1 - i, x + width - inset[i], y + height - i, color);
		}
		context.fill(x, y + r, x + width, y + height - r, color);
	}

	public static Design current() {
		if (current == null) {
			current = DUNKEL;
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
