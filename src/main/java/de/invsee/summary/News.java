package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "10";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Mates wählen: Unter Player siehst du alle Spieler auf dem Server und klickst deine Mates an. Quick InvSee überspringt sie dann.",
						"Choose mates: Under Player, click your mates in the list of online players. Quick InvSee then skips them."),
				Settings.s("Doch ein Mate geöffnet? Drück im InvSee die Mate-Taste, dann merkt sich die Mod den Spieler und zeigt sofort den nächsten.",
						"Opened a mate anyway? Press the mate key inside InvSee to remember them and jump to the next player."),
				Settings.s("Bessere Erkennung: Die Namensfarbe wird jetzt in der Spielerliste und über dem Kopf geprüft.",
						"Better detection: Name color is now checked in the player list and above the head."),
				Settings.s("Freecam: Lege unter Player eine Taste fest, dann fliegt nur die Kamera, während deine Figur stehen bleibt. Bei Schaden springt sie sofort zurück.",
						"Freecam: Set a key under Player to fly the camera while your player stays put. Damage brings it back at once."),
				Settings.s("Nur mit Erlaubnis: Auf jedem Server ist die Freecam gesperrt, bis du dort \"Hier erlaubt\" einschaltest. Mach das nur, wenn die Server-Regeln es erlauben, sonst droht ein Bann.",
						"Permission needed: Freecam is locked on every server until you turn on \"Allowed here\". Only do that if the rules allow it."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
