package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Ein- und ausschaltbare Funktionen, gespeichert in config/invseesummary_features.txt. */
public enum Feature {
	BLAST_RED("Blast Protection rot färben", false),
	SHOW_PANEL("Item-Anzeige", true),
	OWN_INVENTORY("Anzeige im eigenen Inventar", true),
	HIDE_ZERO("Items mit 0x ausblenden", false),
	STACKS("Anzahl in Stacks (2s+10)", false);

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_features.txt");
	private static boolean loaded = false;

	public final String label;
	private boolean enabled;

	Feature(String label, boolean enabled) {
		this.label = label;
		this.enabled = enabled;
	}

	public boolean on() {
		load();
		return enabled;
	}

	public void toggle() {
		load();
		enabled = !enabled;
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
