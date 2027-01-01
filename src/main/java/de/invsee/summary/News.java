package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "16";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Menü-Taste schließt: Drückst du sie bei offenem Menü nochmal, geht es wieder zu.",
						"The menu key now also closes the menu."),
				Settings.s("Fix Intro: Der Rahmen am Ende passt jetzt auch, wenn du die Menü-Größe geändert hast.",
						"Intro frame now matches your menu size."),
				Settings.s("Fix Item-Zähler: Er verschwindet, solange F3 offen ist.",
						"The item counter hides while F3 is open."),
				Settings.s("Noch mehr Effekte: Das Intro hat jetzt Energiekern, Lichtstreifen, Blitze und Wackeln und zeichnet am Ende den Menürahmen. Dazu Funkenspur an der Maus, Sternschnuppen, aufklappende Listen und Glanz auf jeder Zeile.",
						"More effects: bigger intro, mouse trail, shooting stars, unfolding lists."),
				Settings.s("Kürzeres Intro: Beim ersten Öffnen siehst du nur noch die Effekte ohne Schriftzug, dann geht das Menü direkt auf.",
						"Shorter intro: only the effects, without the title, then the menu opens."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
