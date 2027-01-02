package de.invsee.summary;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Durchsicht, wenn die Kamera im Block steckt (z. B. nach einer Perle): kein Block vor den Augen, und alles
 * dahinter wird gezeichnet. Nur dort, wo auch die Freecam erlaubt ist.
 */
public final class BlockView {
	private static final long HOLD_MILLIS = 300; // gegen Flackern, wenn man kurz aus dem Block rutscht
	private static boolean active = false;
	private static boolean culling = true; // Einstellung von Minecraft vor der Durchsicht
	private static long lastInside = 0;

	private BlockView() {}

	public static boolean active() {
		return active;
	}

	public static void tick(MinecraftClient client) {
		boolean enabled = Settings.active() && Settings.getBool("blockView", false) && client.player != null
				&& client.world != null;
		boolean inside = enabled && inBlock(client);
		boolean allowed = enabled && Freecam.allowed(client);
		long now = System.currentTimeMillis();
		if (inside && allowed) lastInside = now;
		boolean wanted = allowed && (inside || active && now - lastInside < HOLD_MILLIS);
		if (wanted != active) {
			active = wanted;
			if (wanted) culling = client.chunkCullingEnabled;
			// Sonst blendet Minecraft Bereiche aus, die "eigentlich" verdeckt wären
			client.chunkCullingEnabled = !wanted && culling;
			if (client.worldRenderer != null) client.worldRenderer.scheduleTerrainUpdate();
		}
	}

	/** Steckt die Sicht in einem Block? Geprüft wird auch knapp neben den Augen, weil man dort schon durchschaut. */
	private static boolean inBlock(MinecraftClient client) {
		boolean free = Freecam.active();
		if (!free && client.player.isInsideWall()) return true;
		Vec3d eye = free ? Freecam.position() : client.player.getCameraPosVec(1f);
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					BlockPos pos = BlockPos.ofFloored(eye.x + x * 0.15, eye.y + y * 0.1, eye.z + z * 0.15);
					BlockState state = client.world.getBlockState(pos);
					if (state.isOpaqueFullCube()) return true;
				}
			}
		}
		return false;
	}
}
