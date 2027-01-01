package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Öffnet per Taste mit /invsee das Inventar eines Spielers. */
public final class QuickInvsee {
	private static final long COOLDOWN_MILLIS = 500; // gegen versehentliches Spammen des Befehls
	private static long last = 0;

	private QuickInvsee() {}

	private static final long OPEN_WAIT_MILLIS = 3000; // so lange darf der Server zum Öffnen brauchen
	private static final Set<UUID> SEEN = new HashSet<>(); // beim Durchschalten schon gezeigt
	private static long waiting = 0;
	private static Screen window = null;
	private static String viewed = null; // zuletzt geöffneter Spieler

	/** Taste im Spiel: Spieler nach dem eingestellten Modus öffnen. */
	public static void run(MinecraftClient client) {
		if (!ready(client)) return;
		SEEN.clear();
		open(client, target(client));
	}

	/** Taste im offenen InvSee: der nächste Spieler, der noch nicht dran war. */
	public static void next(MinecraftClient client) {
		if (!ready(client)) return;
		List<PlayerEntity> players = candidates(client);
		if (players.stream().allMatch(p -> SEEN.contains(p.getUuid()))) SEEN.clear(); // von vorne
		players.removeIf(p -> SEEN.contains(p.getUuid()));
		open(client, Settings.getInt("quickMode", 0) == 3 ? weakest(players) : nearest(client, players));
	}

	/** Mate-Taste im offenen InvSee: Das ist mein Mate, merken und gleich den nächsten zeigen. */
	public static void markViewed(MinecraftClient client) {
		if (viewed == null || !Settings.active() || client.player == null) return;
		String key = viewed.toLowerCase(Locale.ROOT);
		if (!Settings.getSet("mates").contains(key)) Settings.toggleInSet("mates", key);
		client.player.sendMessage(Settings.lit(viewed + Settings.s(" ist jetzt dein Mate.", " is now your mate.")), true);
		viewed = null;
		last = 0; // sofort weiter, ohne Wartezeit
		next(client);
	}

	/** Merkt sich das Fenster, das nach unserem Befehl aufgeht. */
	public static void claim(Screen screen) {
		if (System.currentTimeMillis() - waiting > OPEN_WAIT_MILLIS) return;
		window = screen;
		waiting = 0;
	}

	/** Wurde dieses Fenster per Quick InvSee geöffnet? */
	public static boolean opened(Screen screen) {
		return screen == window;
	}

	private static boolean ready(MinecraftClient client) {
		return Settings.active() && Feature.QUICK_INVSEE.on() && client.player != null && client.world != null
				&& System.currentTimeMillis() - last >= COOLDOWN_MILLIS;
	}

	private static void open(MinecraftClient client, PlayerEntity target) {
		if (target == null) {
			// Sagen, woran es liegt: niemand da, oder alle gelten als Mates
			boolean onlyMates = Settings.getInt("quickTeam", 0) != 1 && candidates(client).isEmpty()
					&& !players(client, range()).isEmpty();
			client.player.sendMessage(onlyMates
					? Settings.t("Alle Spieler in Reichweite gelten als Mates.", "All players in range count as mates.")
					: Settings.t("Kein passender Spieler.", "No matching player."), true);
			return;
		}
		last = waiting = System.currentTimeMillis();
		SEEN.add(target.getUuid());
		viewed = target.getNameForScoreboard();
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
			case 3 -> weakest(players);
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

	private static int range() {
		return RANGES[Math.floorMod(Settings.getInt("quickRange", 0), RANGES.length)];
	}

	private static PlayerEntity weakest(List<PlayerEntity> players) {
		return players.stream()
				.min(Comparator.comparingDouble(p -> p.getHealth() + p.getAbsorptionAmount())).orElse(null);
	}

	/** Alle echten Spieler, die zu Team- und Reichweiten-Einstellung passen. */
	private static List<PlayerEntity> candidates(MinecraftClient client) {
		boolean everyone = Settings.getInt("quickTeam", 0) == 1;
		List<PlayerEntity> found = players(client, range());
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
		Vec3d end = eye.add(look.multiply(256));
		// Zuerst: Fadenkreuz liegt wirklich auf einer Figur (wichtig im Nahkampf), die vorderste zählt
		PlayerEntity hit = nearest(client, players.stream()
				.filter(p -> p.getBoundingBox().expand(0.3).raycast(eye, end).isPresent() && client.player.canSee(p))
				.toList());
		if (hit != null) return hit;
		// Sonst: knapp daneben auf Entfernung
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
