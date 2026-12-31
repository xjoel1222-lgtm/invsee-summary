package de.invsee.summary;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Läuft nach dem Beenden des Spiels als eigenes kleines Programm und tauscht die Jar aus.
 * Darf deshalb nichts aus Minecraft oder Fabric benutzen.
 */
public final class UpdateSwapper {
	private UpdateSwapper() {}

	/** args: alte Jar, heruntergeladene Datei, neuer Name der Jar */
	public static void main(String[] args) throws Exception {
		Path old = Path.of(args[0]);
		Path loaded = Path.of(args[1]);
		Path target = Path.of(args[2]);
		// Windows gibt die alte Datei erst frei, wenn das Spiel ganz beendet ist
		for (int i = 0; i < 120; i++) {
			try {
				Files.deleteIfExists(old);
				Files.move(loaded, target, StandardCopyOption.REPLACE_EXISTING);
				return;
			} catch (java.io.IOException e) {
				Thread.sleep(500);
			}
		}
		// Hat es nicht geklappt, bleibt die alte Jar; die neue endet nicht auf .jar und wird nicht geladen
	}
}
