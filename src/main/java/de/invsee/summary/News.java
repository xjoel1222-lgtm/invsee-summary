package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "15";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Intro: Öffnest du das Menü nach dem Spielstart zum ersten Mal, wirbeln Funken zusammen, ein Blitz zündet und der Schriftzug fliegt herein. Ein Klick überspringt es. Auch Kategorien und Reiter fliegen jetzt herein.",
						"Intro animation on first open, plus animated categories and tabs."),
				Settings.s("Item-Zähler im Spiel: Deine gezählten Items, zum Beispiel Totems, siehst du jetzt dauerhaft am Bildschirmrand. Einschalten unter Items, Zählen, \"Im Spiel anzeigen\".",
						"In-game item counter: turn it on under Items, Counting, Show in game."),
				Settings.s("Viel mehr Animationen: Fenster federn beim Öffnen, Sterne ziehen im Hintergrund, Glanz läuft über Knöpfe, Klicks sprühen Funken, und die Item-Kästchen fliegen nacheinander herein und hüpfen, wenn sich die Anzahl ändert.",
						"Many more animations in the menu and on the item boxes."),
				Settings.s("Aufgeräumtes Menü: Die Kategorien heißen jetzt Items, Kampf, Anzeige, Spieler, Einstellungen und Menü-Look, und jede Karte hat eine Überschrift.",
						"Cleaner menu: clearer categories and a heading on every card."),
				Settings.s("Alles zu den Item-Kästchen an einem Ort: Design, Größe, Platz, Farbe und Schrift findest du unter Items im Reiter Kästchen.",
						"All item box settings are in one place under Items, Boxes."),
				Settings.s("Alle Tasten auf einer Seite: Unter Einstellungen im Reiter Tasten siehst und änderst du jede Belegung.",
						"All keys are on one page under Settings, Keys."),
				Settings.s("Bessere Suche: Sie findet jetzt auch Wörter aus den Erklärungen und zeigt, wo die Option liegt.",
						"Better search: it also matches descriptions and shows where an option is."),
				Settings.s("Neue Design-Menüs: Links wählst du eine Gruppe, rechts siehst du eine große Vorschau, und die Karten fliegen beim Öffnen herein.",
						"New design menus: groups on the left, a large preview on the right, and animated cards."),
				Settings.s("Design pro Item und Theme-Seite: Auch dort fliegen die Karten jetzt herein und heben sich unter der Maus an.",
						"Design per item and theme page: Cards fly in and lift under the mouse."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
