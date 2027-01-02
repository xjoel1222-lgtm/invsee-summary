package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.particle.Particle;
import net.minecraft.particle.DustParticleEffect;

/**
 * Schmuck aus Partikeln rund um die eigene Figur. Wird nur auf diesem Rechner erzeugt: Der Server
 * und andere Spieler bekommen davon nichts mit.
 */
public final class Cosmetics {
	public static final String[] KEYS = {"cosHalo", "cosWings", "cosCrown", "cosAura", "cosTrail", "cosBamboo"};
	private static int age = 0;

	private Cosmetics() {}

	public static int color() {
		if (Settings.getBool("cosRainbow", false)) return rainbow((age % 80) / 80f);
		return Settings.getInt("cosColor", 0xA855F7);
	}

	public static boolean any() {
		for (String key : KEYS) {
			if (Settings.getBool(key, false)) return true;
		}
		return false;
	}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		if (client.isPaused() || !Settings.active() || player == null || client.world == null || !any()) return;
		age++;
		if (player.isInvisible() || player.isSpectator()) return;
		int color = color();
		double x = player.getX(), y = player.getY(), z = player.getZ();

		// Die Spur darf man immer sehen, sie liegt am Boden
		if (Settings.getBool("cosTrail", false)) {
			for (int i = 0; i < 2; i++) {
				spawn(client, color, x + Math.sin(age * 1.7 + i * 3) * 0.2, y + 0.1,
						z + Math.cos(age * 1.3 + i * 3) * 0.2, 0.9f, 14);
			}
		}
		// Der Rest würde in der Ich-Perspektive nur die Sicht verdecken
		if (client.options.getPerspective().isFirstPerson() && !Freecam.active()) return;
		if (player.isSleeping() || player.isSwimming() || player.isGliding()) return;

		double head = player.isInSneakingPose() ? 1.5 : 1.8;
		double yaw = Math.toRadians(player.bodyYaw);
		double backX = Math.sin(yaw), backZ = -Math.cos(yaw); // hinter der Figur
		double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);

		if (Settings.getBool("cosHalo", false)) {
			for (int i = 0; i < 20; i++) {
				double a = i * Math.PI / 10 + age * 0.08;
				spawn(client, color, x + Math.cos(a) * 0.32, y + head + 0.35, z + Math.sin(a) * 0.32, 0.5f, 3);
			}
		}
		if (Settings.getBool("cosCrown", false)) {
			for (int i = 0; i < 20; i++) {
				double a = i * Math.PI / 10;
				double cx = x + Math.cos(a) * 0.3, cz = z + Math.sin(a) * 0.3;
				spawn(client, color, cx, y + head + 0.1, cz, 0.45f, 3);
				if (i % 4 == 0) {
					spawn(client, color, cx, y + head + 0.2, cz, 0.4f, 3);
					spawn(client, 0xFFFFFF, cx, y + head + 0.3, cz, 0.4f, 3);
				}
			}
		}
		if (Settings.getBool("cosWings", false)) {
			double flap = 0.12 + 0.12 * Math.sin(age * 0.25);
			for (int side = -1; side <= 1; side += 2) {
				for (int i = 1; i <= 9; i++) {
					double out = i * 0.11;
					double depth = 0.28 + flap * i / 9.0;
					double top = y + head - 0.55 + Math.sin(i / 9.0 * Math.PI * 0.8) * 0.45;
					// Jede "Feder" hängt von der oberen Kante nach unten
					for (int k = 0; k < 2 + (10 - i) / 3; k++) {
						spawn(client, k == 0 ? 0xFFFFFF : color, x + sideX * side * out + backX * depth,
								top - k * 0.13, z + sideZ * side * out + backZ * depth, 0.5f, 3);
					}
				}
			}
		}
		if (Settings.getBool("cosAura", false)) {
			for (int i = 0; i < 3; i++) {
				double a = age * 0.3 + i * Math.PI * 2 / 3;
				double up = (age * 0.06 + i * 0.6) % 1.9;
				spawn(client, color, x + Math.cos(a) * 0.65, y + up, z + Math.sin(a) * 0.65, 0.7f, 8);
			}
		}
	}

	private static void spawn(MinecraftClient client, int color, double x, double y, double z, float size, int life) {
		Particle particle = client.particleManager.addParticle(new DustParticleEffect(color, size), x, y, z, 0, 0, 0);
		if (particle == null) return;
		particle.setVelocity(0, 0, 0); // sonst zittert die Form auseinander
		particle.setMaxAge(life);
	}

	static int rainbow(float hue) {
		int rgb = 0;
		for (int n : new int[]{5, 3, 1}) {
			float k = (n + hue * 6) % 6;
			float part = 1 - Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			rgb = (rgb << 8) | Math.round(part * 255);
		}
		return rgb;
	}
}
