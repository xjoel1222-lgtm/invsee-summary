package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

/** Alle weiteren Einstellungen, gespeichert in config/invseesummary_settings.properties. */
public final class Settings {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_settings.properties");
	private static final Properties VALUES = new Properties();
	private static boolean loaded = false;

	/** Textfarben; 0 = Farbe des Designs. */
	public static final int[] TEXT_COLORS = {0, 0xFFFFFFFF, 0xFF202020, 0xFFFFD040, 0xFF60E8FF, 0xFF80FF70, 0xFFFF6060, 0xFFFF80D0};
	private static final String[] COLORS_DE = {"Design", "Weiß", "Schwarz", "Gold", "Türkis", "Grün", "Rot", "Pink"};
	private static final String[] COLORS_EN = {"Design", "White", "Black", "Gold", "Aqua", "Green", "Red", "Pink"};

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

	private static void save() {
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			values().store(writer, "Invsee Summary");
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Einstellungen konnten nicht gespeichert werden: " + e);
		}
	}

	public static void reset() {
		values().clear();
		save();
	}

	public static int getInt(String key, int fallback) {
		try {
			return Integer.parseInt(values().getProperty(key, ""));
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	public static void setInt(String key, int value) {
		values().setProperty(key, Integer.toString(value));
		save();
	}

	public static boolean getBool(String key, boolean fallback) {
		String value = values().getProperty(key);
		return value == null ? fallback : value.equals("true");
	}

	public static void setBool(String key, boolean value) {
		values().setProperty(key, Boolean.toString(value));
		save();
	}

	public static Set<String> getSet(String key) {
		Set<String> set = new LinkedHashSet<>(Arrays.asList(values().getProperty(key, "").split(",")));
		set.remove("");
		return set;
	}

	/** Fügt den Eintrag hinzu oder entfernt ihn. */
	public static void toggleInSet(String key, String entry) {
		Set<String> set = getSet(key);
		if (!set.remove(entry)) set.add(entry);
		values().setProperty(key, String.join(",", set));
		save();
	}

	public static void clear(String key) {
		values().remove(key);
		save();
	}

	// ---- Sprache ----

	public static boolean english() {
		return getBool("english", false);
	}

	public static String s(String de, String en) {
		return english() ? en : de;
	}

	public static Text t(String de, String en) {
		return Text.literal(s(de, en));
	}

	public static String textColorName() {
		int i = Math.floorMod(getInt("textColor", 0), TEXT_COLORS.length);
		return english() ? COLORS_EN[i] : COLORS_DE[i];
	}

	public static int textColor() {
		return TEXT_COLORS[Math.floorMod(getInt("textColor", 0), TEXT_COLORS.length)];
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
