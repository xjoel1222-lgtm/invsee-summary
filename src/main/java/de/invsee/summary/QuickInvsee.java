package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Öffnet per Taste mit /invsee das Inventar eines Spielers. */
public final class QuickInvsee {
	private static final long COOLDOWN_MILLIS = 500; // gegen versehentliches Spammen des Befehls
	private static long last = 0;

	private QuickInvsee() {}

	public static void run(MinecraftClient client) {
		if (!Settings.active() || !Feature.QUICK_INVSEE.on() || client.player == null || client.world == null) return;
		long now = System.currentTimeMillis();
		if (now - last < COOLDOWN_MILLIS) return;

		PlayerEntity target = target(client);
		if (target == null) {
			client.player.sendMessage(Settings.t("Kein passender Spieler.", "No matching player."), true);
			return;
		}
		last = now;
		if (Settings.getBool("quickMessage", true)) {
			client.player.sendMessage(Settings.lit("InvSee: " + target.getNameForScoreboard()), true);
		}
		client.player.networkHandler.sendChatCommand("invsee " + target.getNameForScoreboard());
	}

	/** Reichweiten in Blöcken; 0 = alles, was geladen ist. */
	public static final int[] RANGES = {0, 16, 32, 64};
	private static final double LOOK_ANGLE = Math.cos(Math.toRadians(8)); // so genau muss man hinschauen

	/** Wer geöffnet wird, je nach Einstellung "quickMode". */
	private static PlayerEntity target(MinecraftClient client) {
		List<PlayerEntity> players = candidates(client);
		return switch (Settings.getInt("quickMode", 0)) {
			case 1 -> lookedAt(client, players);
			case 2 -> {
				PlayerEntity seen = lookedAt(client, players);
				yield seen != null ? seen : nearest(client, players);
			}
			case 3 -> players.stream()
					.min(Comparator.comparingDouble(p -> p.getHealth() + p.getAbsorptionAmount())).orElse(null);
			default -> nearest(client, players);
		};
	}

	/** Den angeschauten Spieler in die Mate-Liste aufnehmen oder wieder entfernen. */
	public static void markMate(MinecraftClient client) {
		if (!Settings.active() || client.player == null || client.world == null) return;
		PlayerEntity player = lookedAt(client, players(client, 0));
		if (player == null) {
			client.player.sendMessage(Settings.t("Schau einen Spieler an.", "Look at a player."), true);
			return;
		}
		boolean added = !Settings.getSet("mates").contains(Teams.key(player));
		Settings.toggleInSet("mates", Teams.key(player));
		client.player.sendMessage(Settings.lit(player.getNameForScoreboard() + (added
				? Settings.s(" ist jetzt dein Mate.", " is now your mate.")
				: Settings.s(" ist kein Mate mehr.", " is no longer your mate."))), true);
	}

	/** Alle echten Spieler, die zu Team- und Reichweiten-Einstellung passen. */
	private static List<PlayerEntity> candidates(MinecraftClient client) {
		boolean everyone = Settings.getInt("quickTeam", 0) == 1;
		int range = RANGES[Math.floorMod(Settings.getInt("quickRange", 0), RANGES.length)];
		List<PlayerEntity> found = players(client, range);
		if (!everyone) found.removeIf(player -> Teams.isMate(client, player));
		return found;
	}

	/** Alle echten Spieler außer dir, höchstens 'range' Blöcke entfernt (0 = egal). */
	private static List<PlayerEntity> players(MinecraftClient client, int range) {
		List<PlayerEntity> found = new ArrayList<>();
		for (PlayerEntity player : client.world.getPlayers()) {
			if (player == client.player || !player.isAlive() || player.isSpectator()) continue;
			if (range > 0 && client.player.squaredDistanceTo(player) > range * range) continue;
			// NPCs haben oft keinen gültigen Namen oder stehen nicht in der Spielerliste
			if (!player.getNameForScoreboard().matches("[A-Za-z0-9_.]{1,20}")
					|| client.player.networkHandler.getPlayerListEntry(player.getUuid()) == null) continue;
			found.add(player);
		}
		return found;
	}

	private static PlayerEntity nearest(MinecraftClient client, List<PlayerEntity> players) {
		return players.stream().min(Comparator.comparingDouble(p -> client.player.squaredDistanceTo(p))).orElse(null);
	}

	/** Der sichtbare Spieler, der dem Fadenkreuz am nächsten ist (nicht durch Wände). */
	private static PlayerEntity lookedAt(MinecraftClient client, List<PlayerEntity> players) {
		Vec3d eye = client.player.getEyePos();
		Vec3d look = client.player.getRotationVec(1.0f);
		PlayerEntity best = null;
		double bestDot = LOOK_ANGLE;
		for (PlayerEntity player : players) {
			Vec3d direction = player.getBoundingBox().getCenter().subtract(eye).normalize();
			double dot = look.dotProduct(direction);
			if (dot > bestDot && client.player.canSee(player)) {
				bestDot = dot;
				best = player;
			}
		}
		return best;
	}
}
