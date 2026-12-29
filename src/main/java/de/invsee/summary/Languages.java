package de.invsee.summary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Sprachen der Mod. Übersetzungen liegen in assets/invseesummary/ui/. */
public final class Languages {
	public record Language(String code, String name, String english) {}

	public static final List<Language> ALL = List.of(
			new Language("de", "Deutsch", "German"), new Language("en", "English", "English"),
			new Language("fr", "Français", "French"),
			new Language("es", "Español", "Spanish"),
			new Language("it", "Italiano", "Italian"),
			new Language("pt", "Português", "Portuguese"),
			new Language("nl", "Nederlands", "Dutch"),
			new Language("pl", "Polski", "Polish"),
			new Language("tr", "Türkçe", "Turkish"),
			new Language("ru", "Русский", "Russian"),
			new Language("uk", "Українська", "Ukrainian"),
			new Language("sv", "Svenska", "Swedish"),
			new Language("da", "Dansk", "Danish"),
			new Language("no", "Norsk", "Norwegian"),
			new Language("fi", "Suomi", "Finnish"),
			new Language("cs", "Čeština", "Czech"),
			new Language("ro", "Română", "Romanian"),
			new Language("hu", "Magyar", "Hungarian"),
			new Language("el", "Ελληνικά", "Greek"),
			new Language("ja", "日本語", "Japanese"),
			new Language("zh", "中文", "Chinese"),
			new Language("ko", "한국어", "Korean"));

	private static final Map<String, String> TABLE = new HashMap<>();
	private static String loaded = "";

	private Languages() {}

	public static Language current() {
		String code = Settings.getString("language", "de");
		for (Language language : ALL) {
			if (language.code().equals(code)) return language;
		}
		return ALL.get(0);
	}

	public static String translate(String german, String english) {
		String code = current().code();
		if (code.equals("de")) return german;
		if (code.equals("en")) return english;
		if (!code.equals(loaded)) load(code);
		return TABLE.getOrDefault(english, english);
	}

	private static List<String> lines(String name) throws IOException {
		InputStream stream = Languages.class.getResourceAsStream("/assets/invseesummary/ui/" + name + ".txt");
		if (stream == null) throw new IOException("fehlt: " + name);
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			return reader.lines().toList();
		}
	}

	private static void load(String code) {
		loaded = code;
		TABLE.clear();
		try {
			List<String> keys = lines("keys");
			List<String> values = lines(code);
			for (int i = 0; i < Math.min(keys.size(), values.size()); i++) TABLE.put(keys.get(i), values.get(i));
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Sprache konnte nicht geladen werden: " + e);
		}
	}
}
