package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Farben der Kästchen. Die Wahl steht in config/invseesummary_design.txt. */
public enum Design {
	LILA("Lila", 0xE0181020, 0xFFA050E0, 0xFFFFFFFF),
	DUNKEL("Dunkel", 0xE0101010, 0xFF505050, 0xFFFFFFFF),
	HELL("Hell", 0xF0E8E8E8, 0xFF8A8A8A, 0xFF202020),
	GOLD("Gold", 0xE0241C08, 0xFFFFC030, 0xFFFFE080),
	ROT("Rot", 0xE0200A0A, 0xFFE04040, 0xFFFFFFFF),
	BLAU("Blau", 0xE008142A, 0xFF40A0FF, 0xFFFFFFFF),
	GLAS("Glas", 0x38FFFFFF, 0x70FFFFFF, 0xFFFFFFFF),
	KLAR("Klar", 0x40000000, 0x30FFFFFF, 0xFFFFFFFF),
	OHNE("Ohne", 0, 0, 0xFFFFFFFF);

	public final String label;
	public final int background, border, text;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_design.txt");
	private static Design current;

	Design(String label, int background, int border, int text) {
		this.label = label;
		this.background = background;
		this.border = border;
		this.text = text;
	}

	public static Design current() {
		if (current == null) {
			current = LILA;
			try {
				if (Files.exists(FILE)) current = valueOf(Files.readString(FILE).trim());
			} catch (IOException | IllegalArgumentException e) {
				System.err.println("[Invsee Summary] Design konnte nicht gelesen werden: " + e);
			}
		}
		return current;
	}

	public static void next() {
		current = values()[(current().ordinal() + 1) % values().length];
		try {
			Files.writeString(FILE, current.name());
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Design konnte nicht gespeichert werden: " + e);
		}
	}
}
