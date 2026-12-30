package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/** Öffnet per Taste mit /invsee das Inventar des nächsten Gegners. */
public final class QuickInvsee {
	private static final long COOLDOWN_MILLIS = 500; // gegen versehentliches Spammen des Befehls
	private static long last = 0;

	private QuickInvsee() {}

	public static void run(MinecraftClient client) {
		if (!Feature.QUICK_INVSEE.on() || client.player == null || client.world == null) return;
		long now = System.currentTimeMillis();
		if (now - last < COOLDOWN_MILLIS) return;

		PlayerEntity target = nearestEnemy(client);
		if (target == null) {
			client.player.sendMessage(Settings.t("Kein Gegner in der Nähe.", "No opponent nearby."), true);
			return;
		}
		last = now;
		client.player.networkHandler.sendChatCommand("invsee " + target.getNameForScoreboard());
	}

	/** Der nächste geladene Spieler, der nicht in deinem Team ist. */
	private static PlayerEntity nearestEnemy(MinecraftClient client) {
		PlayerEntity nearest = null;
		double best = Double.MAX_VALUE;
		for (PlayerEntity player : client.world.getPlayers()) {
			if (player == client.player || !player.isAlive() || player.isSpectator()
					|| client.player.isTeammate(player)) continue;
			// NPCs haben oft keinen gültigen Namen oder stehen nicht in der Spielerliste
			if (!player.getNameForScoreboard().matches("[A-Za-z0-9_.]{1,20}")
					|| client.player.networkHandler.getPlayerListEntry(player.getUuid()) == null) continue;
			double distance = client.player.squaredDistanceTo(player);
			if (distance < best) {
				best = distance;
				nearest = player;
			}
		}
		return nearest;
	}
}
