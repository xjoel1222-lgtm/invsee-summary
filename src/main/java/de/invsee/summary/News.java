package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "4";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Updates direkt in der Mod: Sobald es eine neue Version gibt, siehst du sie im Menü. Mit einem Klick lädst du sie herunter, und nach einem Neustart ist sie aktiv.",
						"Updates inside the mod: When a new version is out, you see it in the menu. One click downloads it, and after a restart it is active."),
				Settings.s("Größeres Neuigkeiten-Fenster: Hier steht jetzt genauer, was jede neue Funktion macht. Mit dem Mausrad kannst du scrollen.",
						"Bigger news window: It now explains in more detail what each new feature does. Use the mouse wheel to scroll."),
				Settings.s("Farbwähler: Überall, wo du Farben einstellst, kannst du sie im Farbfeld anklicken oder als RGB- oder HEX-Wert eingeben.",
						"Color picker: Wherever you set colors, you can click them in a color field or type them as RGB or HEX values."),
				Settings.s("Trefferfarbe: Du kannst jetzt wählen, ob auch die Rüstung in deiner Farbe aufblinkt, wenn jemand getroffen wird.",
						"Hit color: You can now choose whether armor also flashes in your color when someone is hit."),
				Settings.s("Auto Sprint: Wenn du ihn unter Player einschaltest, sprintest du automatisch, sobald du vorwärts läufst.",
						"Auto sprint: If you turn it on under Player, you sprint automatically as soon as you walk forward."),
				Settings.s("Tutorial: Es erklärt dir die wichtigsten Bereiche der Mod, und du kannst es jederzeit über den ?-Knopf öffnen.",
						"Tutorial: It explains the most important parts of the mod, and you can reopen it with the ? button."),
				Settings.s("Erklärungen: Fährst du mit der Maus über eine Option, siehst du, was sie bewirkt.",
						"Explanations: Hover over an option to see what it does."),
				Settings.s("Menü-Designs: Es gibt neue Designs, dafür wurden einige alte entfernt.",
						"Menu designs: There are new designs, and some old ones were removed."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
