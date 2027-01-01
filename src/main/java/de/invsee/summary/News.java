package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "14";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Erklärungen: Unten links im Menü gibt es einen neuen Knopf. Dort findest du zu jedem Thema, zum Beispiel Freecam oder Quick InvSee, ausführliche Infos.",
						"Guide: A new button at the bottom left with detailed info on every topic."),
				Settings.s("Durchsicht im Block: Pearlst du in einen Block, siehst du durch die Wände. Auf Servern nur mit \"Hier erlaubt\" und nur, wenn die Regeln es zulassen.",
						"See through blocks: Pearl into a block and see through walls. On servers it needs \"Allowed here\" and the rules must permit it."),
				Settings.s("Doppelte Tasten: Ist eine Taste schon anders belegt, steht im Menü ein rotes Ausrufezeichen davor.",
						"Duplicate keys: A red exclamation mark shows when a key is already used."),
				Settings.s("Taste löschen: Drück beim Einstellen Entf oder die Rücktaste, dann ist die Taste nicht mehr belegt.",
						"Clear a key: Press Delete or Backspace while setting it."),
				Settings.s("Freecam-Schutz: Die Kamera springt jetzt auch zurück, wenn ein Treffer nur Absorptionsherzen kostet, und du bekommst eine Meldung.",
						"Freecam safety: The camera now returns even if a hit only costs absorption hearts, and you get a message."),
				Settings.s("Rüstungs-Warnung: Sie nennt jetzt den richtigen Namen, zum Beispiel Elytra statt Brustplatte.",
						"Armor warning: It now shows the real item name, for example Elytra."),
				Settings.s("Übersichtlicher Player-Bereich: Oben gibt es jetzt die Reiter Quick InvSee, Mates, Freecam und Extras.",
						"Clearer Player page: There are now tabs for Quick InvSee, Mates, Freecam and Extras."),
				Settings.s("Verständliches Quick InvSee: Unter der Überschrift steht in einem Satz, was deine Taste gerade tut, und die Optionen haben klarere Namen.",
						"Easier Quick InvSee: A sentence below the heading says what your key does right now, and the options have clearer names."),
				Settings.s("Design pro Item: Unter Main gibst du jedem gezählten Item sein eigenes Kästchen-Design. Dort änderst du auch das Design für alle.",
						"Design per item: Give each counted item its own box design under Main, or change the design for all."),
				Settings.s("Nur noch bewegte Designs: Designs, die fast stillstanden, wurden entfernt, und die Vorschaubilder bewegen sich jetzt alle.",
						"Animated designs only: Nearly still designs were removed, and all previews now move."),
				Settings.s("Mehr Effekte im Menü: Funken, ein Lichtlauf um das Fenster, Leuchten an Knöpfen, Wellen beim Klicken und hereingleitende Karten. Unter Theme stellst du die Stärke ein.",
						"More menu effects: sparks, a running light, glowing buttons, click ripples and sliding cards. Set the strength under Theme."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
