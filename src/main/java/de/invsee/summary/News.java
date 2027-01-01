package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "8";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Fadenkreuz-Code: Beim Einfügen wird der Code jetzt auch erkannt, wenn Zeichen oder Text drumherum stehen, und das Fadenkreuz wird direkt eingeschaltet.",
						"Crosshair code: Codes are now found even with text around them, and the crosshair turns on right away."),
				Settings.s("Rüstungs-Warnung: Unter Combat stellst du ein, ab wie viel Prozent Haltbarkeit die Mod dich unter dem Fadenkreuz warnt.",
						"Armor warning: Set under Combat at which durability the mod warns you below the crosshair."),
				Settings.s("Wenig-Warnung: Hast du von einem Item weniger als eingestellt, bekommt das Kästchen in deinem Inventar einen roten Strich.",
						"Low warning: Items below your limit get a red line in your own inventory."),
				Settings.s("Jetzt suchen: In den Einstellungen kannst du sofort nach einem Update schauen, ohne neu zu starten.",
						"Check now: Look for an update from the settings without restarting."),
				Settings.s("Drop-Tweaks: Hält die Mod ein gesperrtes Item fest, zeigt sie dir das jetzt an.",
						"Drop tweaks: The mod now tells you when it keeps a locked item."),
				Settings.s("Herzen im InvSee: Bei ähnlichen Namen wird jetzt der richtige Spieler angezeigt.",
						"Hearts in InvSee: The right player is shown even with similar names."),
				Settings.s("Neues Tutorial: Links wählst du ein Kapitel, mit \"Zeig mir\" springst du direkt zur passenden Seite, und mit den Pfeiltasten kannst du blättern.",
						"New tutorial: Pick a chapter on the left, jump to the matching page with \"Show me\", and use the arrow keys to flip pages."),
				Settings.s("Knöpfe mit Namen: Statt ? und ! steht unten links jetzt Tutorial und Neuigkeiten.",
						"Named buttons: Instead of ? and ! it now says Tutorial and What's new."),
				Settings.s("Suche: Findet sie nichts, sagt dir das Menü das jetzt.",
						"Search: The menu now tells you when nothing is found."),
				Settings.s("Verständlichere Namen: Viele Optionen heißen jetzt klarer, zum Beispiel wählst du bei Quick InvSee unter \"Wen öffnen\" zwischen Nächster, Angeschaut, Automatisch und Wenig HP. Lange Erklärungen werden umgebrochen.",
						"Clearer names: Many options are now named more clearly, and long explanations wrap onto several lines."),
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
