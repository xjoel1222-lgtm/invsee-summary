package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Zentrale Verwaltung aller Menüfarben (RGB ohne Deckkraft).
 * Eigene Themes stehen in config/invseesummary_themes.properties.
 */
public final class Palette {
	public enum Role {
		ACCENT("Hauptfarbe", "Accent color"), BACKGROUND("Hintergrund", "Background"),
		MENU("Menü-Hintergrund", "Menu background"), SIDEBAR("Sidebar", "Sidebar"), BUTTON("Buttons", "Buttons"),
		HOVER("Hover", "Hover"), TEXT("Text", "Text"), BORDER("Rahmen", "Border"), SELECT("Auswahl", "Selection");

		private final String de, en;

		Role(String de, String en) {
			this.de = de;
			this.en = en;
		}

		public String label() {
			return Settings.s(de, en);
		}
	}

	private static final String PREFIX = "INVSEE1";
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_themes.properties");
	private static final Map<String, int[]> SAVED = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	private static boolean loaded = false;
	/** Welcher Menü-Style zu einem eigenen Theme gehört. */
	private static final Map<String, String> STYLES = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	/** Geänderte, noch nicht gespeicherte Farben (sonst null). */
	private static int[] draft;

	private Palette() {}

	/** Die Farben eines vorgefertigten Designs. */
	public static int[] preset(Theme theme) {
		int menu = theme.window & 0xFFFFFF;
		int[] c = new int[Role.values().length];
		c[Role.ACCENT.ordinal()] = theme.accent;
		c[Role.BACKGROUND.ordinal()] = 0x000000;
		c[Role.MENU.ordinal()] = menu;
		c[Role.SIDEBAR.ordinal()] = mix(menu, 0x000000, 0.15f);
		c[Role.BUTTON.ordinal()] = mix(menu, 0xFFFFFF, 0.08f);
		c[Role.HOVER.ordinal()] = mix(menu, 0xFFFFFF, 0.17f);
		c[Role.TEXT.ordinal()] = 0xFFFFFF;
		c[Role.BORDER.ordinal()] = mix(menu, 0xFFFFFF, 0.20f);
		c[Role.SELECT.ordinal()] = theme.accent;
		return c;
	}

	/** Die gerade sichtbaren Farben. */
	private static int[] colors() {
		if (draft != null) return draft;
		int[] own = saved(active());
		if (own != null) return own;
		Design style = MenuStyle.current();
		return style != null ? MenuStyle.colors(style) : preset(Theme.current());
	}

	/** Alle sichtbaren Farben auf einmal, in der Reihenfolge von Role. */
	public static int[] current() {
		return colors().clone();
	}

	public static int get(Role role) {
		return colors()[role.ordinal()];
	}

	/** Deckkraft des Fensters: vorgefertigte Designs bringen ihre eigene mit. */
	public static int windowAlpha() {
		return draft != null || saved(active()) != null || MenuStyle.current() != null ? 0xF2 : Theme.current().window >>> 24;
	}

	/** Ändert eine Farbe sofort, ohne sie schon zu speichern. */
	public static void set(Role role, int rgb) {
		if (draft == null) draft = colors().clone();
		draft[role.ordinal()] = rgb & 0xFFFFFF;
	}

	/** Zurück zu den Standardfarben (Violett). */
	public static void reset() {
		draft = preset(Theme.VIOLETT);
		Settings.setString("menuStyle", "");
	}

	public static void discard() {
		draft = null;
	}

	public static boolean unsaved() {
		return draft != null;
	}

	/** Name des gewählten eigenen Themes, leer bei vorgefertigten. */
	public static String active() {
		return Settings.getString("customTheme", "");
	}

	public static List<String> names() {
		load();
		return new ArrayList<>(SAVED.keySet());
	}

	public static int[] saved(String name) {
		load();
		return SAVED.get(name);
	}

	/** Speichert die sichtbaren Farben unter dem Namen und wählt das Theme. */
	public static String save(String name) {
		load();
		String clean = clean(name);
		if (clean.isEmpty()) clean = freeName("Theme");
		SAVED.put(clean, colors().clone());
		STYLES.put(clean, Settings.getString("menuStyle", ""));
		write();
		select(clean);
		return clean;
	}

	public static void select(String name) {
		load();
		draft = null;
		Settings.setString("menuStyle", STYLES.getOrDefault(name, ""));
		Settings.setString("customTheme", name);
	}

	public static void select(Theme theme) {
		draft = null;
		Settings.setString("customTheme", "");
		Settings.setString("menuStyle", "");
		Settings.setInt("theme", theme.ordinal());
	}

	public static void select(Design style) {
		draft = null;
		Settings.setString("customTheme", "");
		Settings.setString("menuStyle", style.name());
	}

	public static void delete(String name) {
		load();
		SAVED.remove(name);
		STYLES.remove(name);
		write();
		if (name.equalsIgnoreCase(active())) Settings.setString("customTheme", "");
	}

	/** Text zum Weitergeben, z. B. über die Zwischenablage. */
	public static String export(String name) {
		StringBuilder text = new StringBuilder(PREFIX).append(';').append(clean(name)).append(';');
		int[] c = colors();
		for (int i = 0; i < c.length; i++) text.append(i == 0 ? "" : ",").append(hex(c[i]));
		return text.toString();
	}

	/** Liest einen exportierten Text, speichert ihn und gibt den Namen zurück (null = ungültig). */
	public static String importText(String text) {
		if (text == null) return null;
		String[] parts = text.trim().split(";");
		if (parts.length != 3 || !parts[0].equals(PREFIX)) return null;
		int[] c = parse(parts[2]);
		if (c == null) return null;
		load();
		String name = clean(parts[1]);
		if (name.isEmpty()) name = "Theme";
		if (SAVED.containsKey(name)) name = freeName(name);
		SAVED.put(name, c);
		write();
		select(name);
		return name;
	}

	public static String hex(int rgb) {
		return String.format(Locale.ROOT, "%06X", rgb & 0xFFFFFF);
	}

	/** "#9147FF" oder "9147FF"; null, wenn es kein Farbcode ist. */
	public static Integer parseHex(String text) {
		String value = text.trim();
		if (value.startsWith("#")) value = value.substring(1);
		return value.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(value, 16) : null;
	}

	public static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift < 24; shift += 8) {
			int from = (a >> shift) & 0xFF;
			int to = (b >> shift) & 0xFF;
			result |= Math.round(from + (to - from) * t) << shift;
		}
		return result;
	}

	private static int[] parse(String list) {
		String[] values = list.split(",");
		if (values.length != Role.values().length) return null;
		int[] c = new int[values.length];
		for (int i = 0; i < values.length; i++) {
			Integer rgb = parseHex(values[i]);
			if (rgb == null) return null;
			c[i] = rgb;
		}
		return c;
	}

	private static String clean(String name) {
		String value = name.replace(";", "").trim();
		return value.length() > 24 ? value.substring(0, 24).trim() : value;
	}

	private static String freeName(String base) {
		int number = 1;
		while (SAVED.containsKey(base + " " + number)) number++;
		return base + " " + number;
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		if (!Files.exists(FILE)) return;
		Properties file = new Properties();
		try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
			file.load(reader);
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("[Invsee Summary] Themes konnten nicht gelesen werden: " + e);
			return;
		}
		for (String name : file.stringPropertyNames()) {
			// Farben, danach optional |STYLE
			String[] parts = file.getProperty(name).split("[|]", 2);
			int[] c = parse(parts[0]);
			if (c == null) continue;
			SAVED.put(name, c);
			if (parts.length == 2) STYLES.put(name, parts[1]);
		}
	}

	private static void write() {
		Properties file = new Properties();
		SAVED.forEach((name, c) -> {
			List<String> values = new ArrayList<>();
			for (int rgb : c) values.add(hex(rgb));
			String style = STYLES.getOrDefault(name, "");
			file.setProperty(name, String.join(",", values) + (style.isEmpty() ? "" : "|" + style));
		});
		try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
			file.store(writer, "Invsee Summary Themes");
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Themes konnten nicht gespeichert werden: " + e);
		}
	}
}
