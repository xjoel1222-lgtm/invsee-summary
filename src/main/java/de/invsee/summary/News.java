package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "19";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Das Intro ist komplett raus, auch der Intro-Knopf unten rechts.",
						"The intro and its button are gone."),
				Settings.s("NEU: Leistungs-Modus, von Haus aus an. Er spart FPS: keine Funken, kein Weichzeichnen, und die Muster stehen still.",
						"NEW: performance mode, on by default: no sparks, no blur, still patterns."),
				Settings.s("Wenn du alle Effekte zurückhaben willst: Menü-Look, dann Effekte, dann Leistungs-Modus ausschalten.",
						"To get all effects back, turn performance mode off under effects."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
