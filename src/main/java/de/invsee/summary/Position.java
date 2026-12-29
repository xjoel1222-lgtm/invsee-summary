package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Eigene Position der Kästchen, relativ zur linken oberen Ecke des Inventars. */
public final class Position {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_position.txt");

	/** false = automatisch links neben dem Inventar */
	public static boolean custom = false;
	public static int dx, dy;
	private static boolean loaded = false;

	private Position() {}

	public static void load() {
		if (loaded) return;
		loaded = true;
		try {
			if (!Files.exists(FILE)) return;
			String[] parts = Files.readString(FILE).trim().split(",");
			if (parts.length != 2) return;
			dx = Integer.parseInt(parts[0]);
			dy = Integer.parseInt(parts[1]);
			custom = true;
		} catch (IOException | NumberFormatException e) {
			System.err.println("[Invsee Summary] Position konnte nicht gelesen werden: " + e);
		}
	}

	public static void set(int newDx, int newDy) {
		Preview.changed();
		dx = newDx;
		dy = newDy;
		custom = true;
		try {
			Files.writeString(FILE, dx + "," + dy);
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Position konnte nicht gespeichert werden: " + e);
		}
	}

	public static void reset() {
		Preview.changed();
		custom = false;
		try {
			Files.deleteIfExists(FILE);
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Position konnte nicht zurückgesetzt werden: " + e);
		}
	}
}
