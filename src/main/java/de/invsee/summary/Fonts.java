package de.invsee.summary;

import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Wählbare Schriftarten. */
public enum Fonts {
	MINECRAFT("Minecraft", "minecraft", "default"),
	UNIFORM("Uniform", "minecraft", "uniform"),
	ENCHANT("Enchant", "minecraft", "alt"),
	ILLAGER("Illager", "minecraft", "illageralt"),
	PIXEL("Pixel", "invseesummary", "pixel"),
	TERMINAL("Terminal", "invseesummary", "terminal"),
	COMIC("Comic", "invseesummary", "comic"),
	PACIFICO("Pacifico", "invseesummary", "pacifico"),
	LOBSTER("Lobster", "invseesummary", "lobster"),
	BANGERS("Bangers", "invseesummary", "bangers"),
	ORBITRON("Orbitron", "invseesummary", "orbitron"),
	MARKER("Marker", "invseesummary", "marker"),
	CREEPSTER("Creepy", "invseesummary", "creepster"),
	// neu hinten angehängt, damit gespeicherte Auswahlen gleich bleiben
	MODERN("Modern", "invseesummary", "inter");

	public final String label;
	private final String namespace, path;

	Fonts(String label, String namespace, String path) {
		this.label = label;
		this.namespace = namespace;
		this.path = path;
	}

	/** Stil mit dieser Schrift sowie den gewählten Extras fett/kursiv. */
	public Style style() {
		return Style.EMPTY
				.withFont(new StyleSpriteSource.Font(Identifier.of(namespace, path)))
				.withBold(Settings.getBool("bold", false))
				.withItalic(Settings.getBool("italic", false));
	}

	/** Überschrift: bei der modernen Schrift ein echter halbfetter Schnitt. */
	public static Text heading(String text) {
		if (current() != MODERN) return Settings.lit("§l" + text);
		return Text.literal(text).setStyle(Style.EMPTY
				.withFont(new StyleSpriteSource.Font(Identifier.of("invseesummary", "inter_bold"))));
	}

	public static Fonts current() {
		int i = Settings.getInt("font", MODERN.ordinal());
		return i >= 0 && i < values().length ? values()[i] : MODERN;
	}
}
