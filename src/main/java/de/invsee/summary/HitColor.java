package de.invsee.summary;

import de.invsee.summary.mixin.OverlayTextureAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Eigene Farbe für das Aufblinken getroffener Figuren. */
public final class HitColor {
	private static final int VANILLA = 0xB2FF0000; // Rot, wie Minecraft es selbst einträgt
	private static int applied = VANILLA;

	private HitColor() {}

	public static boolean on() {
		return Settings.getBool("hitColor", false);
	}

	public static int red() {
		return Settings.getInt("hitR", 160);
	}

	public static int green() {
		return Settings.getInt("hitG", 80);
	}

	public static int blue() {
		return Settings.getInt("hitB", 255);
	}

	public static int strength() {
		return Settings.getInt("hitStrength", 45);
	}

	/** Schreibt die Farbe in die Textur, sobald sich etwas geändert hat. */
	public static void tick(MinecraftClient client) {
		if (client.gameRenderer == null) return;
		// Im Bild steht der Anteil der Originalfarbe als Deckkraft, deshalb 100 - Stärke
		int wanted = Settings.active() && on() ? (100 - strength()) * 255 / 100 << 24 | red() << 16 | green() << 8 | blue() : VANILLA;
		if (wanted == applied) return;
		NativeImageBackedTexture texture =
				((OverlayTextureAccessor) client.gameRenderer.getOverlayTexture()).invsee$getTexture();
		NativeImage image = texture.getImage();
		if (image == null) return;
		// Die oberen 8 Zeilen gehören zum Schaden, die unteren zum weißen Blinken
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) image.setColorArgb(x, y, wanted);
		}
		texture.upload();
		applied = wanted;
	}
}
