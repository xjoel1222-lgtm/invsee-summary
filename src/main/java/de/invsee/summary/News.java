package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "5";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Kein ungewolltes Öffnen mehr: Wenn du im Rezeptbuch etwas suchst und die Menü-Taste tippst, bleibt das Mod-Menü zu. Auch das Update-Fenster erscheint nicht mehr von selbst, stattdessen siehst du den gelben Update-Knopf.",
						"No more accidental opening: Typing the menu key in the recipe book search no longer opens the mod menu. The update window no longer appears on its own; use the yellow Update button."),
				Settings.s("Quick InvSee durchschalten: Drückst du die Taste im geöffneten InvSee noch einmal, siehst du den nächsten Spieler.",
						"Cycle through players: Press the Quick InvSee key again inside the open InvSee to see the next player."),
				Settings.s("Bessere Blick-Erkennung: Spieler, die direkt vor dir stehen, werden jetzt zuverlässiger erkannt.",
						"Better aiming: Players right in front of you are now detected more reliably."),
				Settings.s("Klare Meldung: Gelten alle Spieler in Reichweite als Mates, sagt dir die Mod das jetzt.",
						"Clear message: If everyone in range counts as a mate, the mod now tells you."),
				Settings.s("Mates leuchten nicht mehr: Die Turtle- und Gapple-Färbung erkennt Mates jetzt genauso wie Quick InvSee, also auch an Namens- und Rüstungsfarbe.",
						"Mates no longer glow: Turtle and gapple coloring now detects mates the same way Quick InvSee does, including name and armor color."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
