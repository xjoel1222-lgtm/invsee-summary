package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "3";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Updates kommen direkt in der Mod", "Updates arrive right inside the mod"),
				Settings.s("Farbwähler: überall, wo du Farben einstellst", "Color picker wherever you set colors"),
				Settings.s("Trefferfarbe: Rüstung mit einfärben (an/aus)", "Hit color: tint armor too (on/off)"),
				Settings.s("Auto Sprint unter Player", "Auto sprint under Player"),
				Settings.s("Tutorial, jederzeit über den ?-Knopf", "Tutorial, reopen with the ? button"),
				Settings.s("Erklärung, wenn du über eine Option fährst", "Explanation when you hover an option"),
				Settings.s("Neue Menü-Designs, ein paar alte entfernt", "New menu designs, some old ones removed"),
				Settings.s("Markierte Mates werden nicht mehr eingefärbt", "Marked mates are no longer tinted"),
				Settings.s("NEU-Schild ist jetzt gelb", "The NEW badge is yellow now"));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
