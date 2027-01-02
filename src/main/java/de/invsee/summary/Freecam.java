package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * Freie Kamera: nur die Kamera fliegt, die Figur bleibt stehen. Auf Servern erst,
 * nachdem man sie für genau diesen Server erlaubt hat.
 */
public final class Freecam {
	private static final String SERVERS = "freecamServers";
	private static final double SPEED = 12; // Blöcke pro Sekunde bei 100 %

	private static boolean active = false;
	private static Vec3d pos = Vec3d.ZERO;
	private static float yaw, pitch;
	private static float health;
	private static Object world;
	private static long lastFrame;

	private Freecam() {}

	public static boolean active() {
		return active;
	}

	/** Adresse des Servers; null in der eigenen Welt und im Hauptmenü. */
	private static String server(MinecraftClient client) {
		ServerInfo info = client.getCurrentServerEntry();
		return client.isInSingleplayer() || info == null ? null : info.address.toLowerCase(Locale.ROOT).trim();
	}

	public static boolean allowed(MinecraftClient client) {
		if (client.isInSingleplayer()) return true;
		String address = server(client);
		return address != null && Settings.getSet(SERVERS).contains(address);
	}

	/** Erlaubnis für den Server, auf dem man gerade ist, an- oder ausschalten. */
	public static void toggleAllowed(MinecraftClient client) {
		String address = server(client);
		if (address != null) Settings.toggleInSet(SERVERS, address);
	}

	public static void toggle(MinecraftClient client) {
		if (active) {
			stop(client, Settings.s("Freecam aus", "Freecam off"));
			return;
		}
		if (!Settings.active() || client.player == null || client.world == null) return;
		if (!allowed(client)) {
			client.player.sendMessage(Settings.t("Freecam hier nicht erlaubt (Menü > Spieler > Freecam).",
					"Freecam not allowed here (menu > Player)."), true);
			return;
		}
		pos = client.player.getEyePos();
		yaw = client.player.getYaw();
		pitch = client.player.getPitch();
		health = client.player.getHealth();
		world = client.world;
		lastFrame = System.nanoTime();
		active = true;
		client.player.sendMessage(Settings.t("Freecam an", "Freecam on"), true);
	}

	private static void stop(MinecraftClient client, String message) {
		active = false;
		if (client.player != null) client.player.sendMessage(Settings.lit(message), true);
	}

	/** Jeden Tick: bei Schaden, Tod, Weltwechsel oder Verbot sofort zurück zur Figur. */
	public static void tick(MinecraftClient client) {
		if (!active) return;
		// hurtTime meldet auch Treffer, die nur Absorptionsherzen kosten
		if (client.player != null && (client.player.hurtTime > 0 || client.player.getHealth() < health)) {
			stop(client, Settings.s("Freecam aus: Du nimmst Schaden!", "Freecam off: you are taking damage!"));
			return;
		}
		if (!Settings.active() || client.player == null || client.world != world || !client.player.isAlive()
				|| !allowed(client)) {
			active = false;
			return;
		}
		health = client.player.getHealth();
	}

	/** Maus bewegt die Kamera statt die Figur. */
	public static void look(double dx, double dy) {
		yaw += (float) dx * 0.15f;
		pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
	}

	/** Einmal pro Bild: mit den Bewegungstasten fliegen. */
	public static Vec3d move(MinecraftClient client) {
		long now = System.nanoTime();
		double seconds = Math.min(0.1, (now - lastFrame) / 1_000_000_000.0);
		lastFrame = now;
		if (client.currentScreen != null) return pos;

		GameOptions keys = client.options;
		double forward = (keys.forwardKey.isPressed() ? 1 : 0) - (keys.backKey.isPressed() ? 1 : 0);
		double side = (keys.leftKey.isPressed() ? 1 : 0) - (keys.rightKey.isPressed() ? 1 : 0);
		double up = (keys.jumpKey.isPressed() ? 1 : 0) - (keys.sneakKey.isPressed() ? 1 : 0);
		double speed = SPEED * Settings.getInt("freecamSpeed", 100) / 100.0 * (keys.sprintKey.isPressed() ? 2.5 : 1);

		double angle = Math.toRadians(yaw);
		double sin = Math.sin(angle), cos = Math.cos(angle);
		pos = pos.add((-sin * forward + cos * side) * speed * seconds, up * speed * seconds,
				(cos * forward + sin * side) * speed * seconds);
		return pos;
	}

	public static Vec3d position() {
		return pos;
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}
}
