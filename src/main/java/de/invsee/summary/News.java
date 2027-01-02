package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "18";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Der Knopf \"Cosmetics\" sitzt jetzt links direkt unter \"Spieler\".",
						"Cosmetics button is now below Player."),
				Settings.s("Neues Cosmetics-Menü: links deine echte Figur zum Drehen, rechts die Auswahl als Kacheln.",
						"New cosmetics menu with your real character and cards."),
				Settings.s("Es gibt nur noch den Bambus-Stab, jetzt ohne Blätter. Die anderen Cosmetics sind raus.",
						"Only the bamboo stick is left, without leaves."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
