package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Alle weiteren Einstellungen, gespeichert in config/invseesummary_settings.properties. */
public final class Settings {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_settings.properties");
	private static final Properties VALUES = new Properties();
	private static boolean loaded = false;
	// Listen werden sehr oft abgefragt, deshalb nur einmal zerlegen
	private static final Map<String, Set<String>> SETS = new HashMap<>();

	private static final Map<String, Integer> INTS = new HashMap<>();

	/** Textfarben; 0 = Farbe des Designs. */
	public static final int[] TEXT_COLORS = {0, 0xFFFFFFFF, 0xFF202020, 0xFFFFD040, 0xFF60E8FF, 0xFF80FF70, 0xFFFF6060, 0xFFFF80D0, 1};
	private static final String[] COLORS_DE = {"Design", "Weiß", "Schwarz", "Gold", "Türkis", "Grün", "Rot", "Pink", "Eigene"};
	private static final String[] COLORS_EN = {"Design", "White", "Black", "Gold", "Aqua", "Green", "Red", "Pink", "Custom"};

	private Settings() {}

	private static Properties values() {
		if (!loaded) {
			loaded = true;
			if (Files.exists(FILE)) {
				try (Reader reader = Files.newBufferedReader(FILE)) {
					VALUES.load(reader);
				} catch (IOException | IllegalArgumentException e) {
					System.err.println("[Invsee Summary] Einstellungen konnten nicht gelesen werden: " + e);
				}
			}
		}
		return VALUES;
	}

	/** Nur diese Einstellungen verändern etwas im Inventar. */
	private static final Set<String> VISIBLE = Set.of("textColor", "textRgb", "square", "animate", "opacity", "scale", "font",
			"bold", "italic", "customTop", "customBottom", "customAccent", "lockedItems");

	private static void touched(String key) {
		if (VISIBLE.contains(key)) Preview.changed();
	}

	private static void save() {
		INTS.clear();
		// Erst daneben schreiben, dann ersetzen: bei einem Absturz bleiben die alten Einstellungen erhalten
		Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
		try {
			try (Writer writer = Files.newBufferedWriter(temp)) {
				values().store(writer, "Invsee Summary");
			}
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Einstellungen konnten nicht gespeichert werden: " + e);
		}
	}

	/** Hauptschalter: ist er aus, verändert die Mod nichts am Spiel (nur das Menü geht noch auf). */
	public static boolean active() {
		return getBool("modEnabled", true);
	}

	/** Leistungs-Modus: teure Effekte weglassen (von Haus aus an). */
	public static boolean lowPower() {
		return getBool("lowPower", true);
	}

	public static void reset() {
		values().clear();
		SETS.clear();
		save();
	}

	/** Schreibt nur, wenn sich wirklich etwas ändert (Regler rufen das bei jedem Bild auf). */
	private static void put(String key, String value) {
		if (value.equals(values().getProperty(key))) return;
		touched(key);
		values().setProperty(key, value);
		save();
	}

	public static int getInt(String key, int fallback) {
		Integer cached = INTS.get(key);
		if (cached != null) return cached;
		if (values().getProperty(key) == null) return fallback;
		try {
			int value = Integer.parseInt(values().getProperty(key, ""));
			INTS.put(key, value);
			return value;
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	public static void setInt(String key, int value) {
		put(key, Integer.toString(value));
	}

	public static boolean getBool(String key, boolean fallback) {
		String value = values().getProperty(key);
		return value == null ? fallback : value.equals("true");
	}

	public static void setBool(String key, boolean value) {
		put(key, Boolean.toString(value));
	}

	public static Set<String> getSet(String key) {
		return SETS.computeIfAbsent(key, k -> {
			Set<String> set = new LinkedHashSet<>(Arrays.asList(values().getProperty(k, "").split(",")));
			set.remove("");
			return Collections.unmodifiableSet(set);
		});
	}

	/** Fügt den Eintrag hinzu oder entfernt ihn. */
	public static void toggleInSet(String key, String entry) {
		touched(key);
		Set<String> set = new LinkedHashSet<>(getSet(key));
		if (!set.remove(entry)) set.add(entry);
		values().setProperty(key, String.join(",", set));
		SETS.remove(key);
		save();
	}

	public static void clear(String key) {
		touched(key);
		values().remove(key);
		SETS.remove(key);
		save();
	}

	public static String getString(String key, String fallback) {
		return values().getProperty(key, fallback);
	}

	public static void setString(String key, String value) {
		put(key, value);
	}

	// ---- Sprache und Schrift ----

	public static String s(String de, String en) {
		return Languages.translate(de, en);
	}

	/** Text in der gewählten Schriftart. */
	public static MutableText lit(String text) {
		return Text.literal(text).setStyle(Fonts.current().style());
	}

	public static MutableText t(String de, String en) {
		return lit(s(de, en));
	}

	public static String colorName(int i) {
		return s(COLORS_DE[i], COLORS_EN[i]);
	}

	public static int textColor() {
		int i = Math.floorMod(getInt("textColor", 0), TEXT_COLORS.length);
		// Der letzte Eintrag ist die selbst gewählte Farbe
		return i == TEXT_COLORS.length - 1 ? 0xFF000000 | getInt("textRgb", 0xA070FF) : TEXT_COLORS[i];
	}

	/** Größe der Anzeige in Prozent (50 bis 200). */
	public static int scale() {
		return Math.max(50, Math.min(200, getInt("scale", 100)));
	}

	/** Deckkraft in Prozent (10 bis 100). */
	public static int opacity() {
		return Math.max(10, Math.min(100, getInt("opacity", 100)));
	}
}
