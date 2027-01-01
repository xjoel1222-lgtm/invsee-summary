package de.invsee.summary;

import net.minecraft.client.MinecraftClient;

/**
 * Durchsicht, wenn man im Block steckt (z. B. nach einer Perle): kein Block vor den Augen, und alles
 * dahinter wird gezeichnet. Nur dort, wo auch die Freecam erlaubt ist.
 */
public final class BlockView {
	private static boolean active = false;

	private BlockView() {}

	public static boolean active() {
		return active;
	}

	public static void tick(MinecraftClient client) {
		boolean wanted = Settings.active() && Settings.getBool("blockView", false) && client.player != null
				&& client.world != null && Freecam.allowed(client) && client.player.isInsideWall();
		if (wanted == active) return;
		active = wanted;
		// Sonst blendet Minecraft Bereiche aus, die "eigentlich" verdeckt wären
		client.chunkCullingEnabled = !wanted;
		if (client.worldRenderer != null) client.worldRenderer.scheduleTerrainUpdate();
	}
}
