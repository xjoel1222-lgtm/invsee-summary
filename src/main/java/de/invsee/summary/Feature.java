package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Ein- und ausschaltbare Funktionen, gespeichert in config/invseesummary_features.txt. */
public enum Feature {
	BLAST_RED("Blast-Rüstung rot", "Red Blast armor", false,
			"Getragene Rüstung mit Blast Protection wird rot.", "Worn armor with Blast Protection turns red."),
	TURTLE_BLUE("Turtle-Gegner blau", "Blue turtle enemies", true,
			"Gegner mit Turtle Master werden blau.", "Enemies with Turtle Master turn blue."),
	GAPPLE_GOLD("Gapple-Gegner gold", "Gold gapple enemies", true,
			"Gegner leuchten gold, solange Absorptionsherzen vorhanden sind.",
			"Enemies glow gold while absorption hearts remain."),
	SHOW_ENEMY_HEALTH("Herzen im InvSee", "Hearts in InvSee", false,
			"Lebens- und Absorptionsherzen im InvSee-Fenster anzeigen.",
			"Show health and absorption hearts in the InvSee window."),
	SHOW_PANEL("Item-Anzeige", "Item display", true,
			"Die Item-Kästchen ein- oder ausschalten.", "Turn the item boxes on or off."),
	OWN_INVENTORY("Auch im Inventar", "In inventory too", true,
			"Kästchen auch in deinem Inventar zeigen.", "Also show boxes in your inventory."),
	HIDE_ZERO("Fehlende verstecken", "Hide missing", false,
			"Items, die nicht vorhanden sind, verstecken.", "Hide items that are not there."),
	STACKS("Anzahl in Stacks", "Count in stacks", false,
			"2s+10 heißt: 2 volle Stacks und 10 einzelne (statt 138x).", "2s+10 means 2 full stacks plus 10 (instead of 138x)."),
	QUICK_INVSEE("Quick InvSee", "Quick InvSee", true,
			"Per Taste das Inventar eines Spielers öffnen.", "Open a player's inventory with a key.");

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_features.txt");
	private static boolean loaded = false;

	private final String de, en, helpDe, helpEn;
	private final boolean fallback;
	private boolean enabled;

	Feature(String de, String en, boolean enabled, String helpDe, String helpEn) {
		this.de = de;
		this.en = en;
		this.enabled = enabled;
		this.fallback = enabled;
		this.helpDe = helpDe;
		this.helpEn = helpEn;
	}

	public String label() {
		return Settings.s(de, en);
	}

	public Text help() {
		return Settings.t(helpDe, helpEn);
	}

	public static void reset() {
		loaded = true;
		for (Feature f : values()) f.enabled = f.fallback;
		try {
			Files.deleteIfExists(FILE);
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Funktionen konnten nicht zurückgesetzt werden: " + e);
		}
	}

	public boolean changed() {
		return on() != fallback;
	}

	public boolean on() {
		load();
		return enabled;
	}

	public void toggle() {
		load();
		enabled = !enabled;
		if (this == SHOW_PANEL || this == OWN_INVENTORY || this == HIDE_ZERO || this == STACKS) Preview.changed();
		// Eine Zeile pro Funktion: NAME=true/false
		List<String> lines = new ArrayList<>();
		for (Feature f : values()) lines.add(f.name() + "=" + f.enabled);
		try {
			Files.write(FILE, lines);
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Funktionen konnten nicht gespeichert werden: " + e);
		}
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		try {
			if (!Files.exists(FILE)) return;
			for (String line : Files.readAllLines(FILE)) {
				for (Feature f : values()) {
					if (line.startsWith(f.name() + "=")) f.enabled = line.endsWith("=true");
				}
			}
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Funktionen konnten nicht gelesen werden: " + e);
		}
	}
}
