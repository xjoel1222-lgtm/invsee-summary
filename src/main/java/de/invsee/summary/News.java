package de.invsee.summary;

import java.util.List;

/** Was ist neu. Bei jedem Update VERSION hochzählen und die Zeilen austauschen. */
public final class News {
	public static final String VERSION = "17";

	private News() {}

	public static List<String> lines() {
		return List.of(
				Settings.s("Neues Intro: Ringe kreisen um den Energiekern, Kacheln setzen das Menü zusammen und dazu gibt es Töne. Den Ton kannst du unter Menü-Look, Effekte ausschalten.",
						"New intro with orbiting rings, assembling tiles and sound."),
				Settings.s("Unten rechts im Menü ist ein neuer Knopf \"Intro\". Damit schaust du es dir jederzeit nochmal an.",
						"New \"Intro\" button at the bottom right."),
				Settings.s("Fix: Esc schließt bei offener Auswahlliste jetzt nur die Liste. Nach dem Intro kommt das Menü wieder mit Animation, und das Mausrad verstellt währenddessen nichts.",
						"Fix: Esc closes an open list first; intro replay animates the menu again."),
				Settings.s("Fix: Die Scroll-Leisten bei Erklärungen, Neuigkeiten, Tutorial und Update kann man jetzt mit der Maus ziehen. Item-Designs und Mates haben auch eine bekommen.",
						"Fix: scroll bars can now be dragged everywhere."),
				Settings.s("Fix: Die Durchsicht im Block greift jetzt auch, wenn deine Sicht nur teilweise im Block steckt, flackert nicht mehr und funktioniert mit der Freecam.",
						"Fix: see-through works when partly inside a block, no flicker, works with freecam."),
				Settings.s("Fix: Beim eigenen Fadenkreuz erscheint die Angriffs-Anzeige nur noch, wenn sie in Minecraft auf \"Fadenkreuz\" steht.",
						"Fix: attack indicator follows the Minecraft setting."),
				Settings.s("Fix: Regler schreiben nicht mehr bei jedem Bild auf die Festplatte, und deine Einstellungen sind bei einem Absturz besser geschützt.",
						"Fix: safer and fewer settings writes."),
				Settings.s("Neu: Du kannst im Menü jetzt auch die mittlere Maustaste und die Seitentasten belegen, zum Beispiel für Quick InvSee.",
						"New: middle and side mouse buttons can be bound in the menu."),
				Settings.s("Fix: Die Liste \"Eigene Themes\" im Farb-Editor hat jetzt auch eine Scroll-Leiste.",
						"Fix: scroll bar for the theme list."),
				Settings.s("Neu bei den Designs: Feuerwerk, Konfetti, Aquarium, Glühwürmchen, Portal, Schwarzes Loch, Meteorregen, Beat, Herzschlag und DNA, alle mit eigener Animation. Dafür sind 13 langweilige Designs raus.",
						"10 new animated designs, 13 boring ones removed."),
				Settings.s("Neu: Unten rechts gibt es den Knopf \"Cosmetics\" mit Heiligenschein, Flügeln, Krone, Aura und Spur in deiner Farbe oder als Regenbogen. Nur du siehst sie, am besten mit F5.",
						"New: cosmetics button with halo, wings, crown, aura and trail."),
				Settings.s("Neu bei den Cosmetics: ein Bambus-Stab als Rückenschmuck.",
						"New cosmetic: bamboo stick on your back."));
	}

	public static boolean seen() {
		return Settings.getString("seenNews", "").equals(VERSION);
	}
}
