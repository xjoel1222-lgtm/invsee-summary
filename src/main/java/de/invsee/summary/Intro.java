package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/** Vorspann beim ersten Öffnen nach dem Spielstart: Funkenwirbel, Lichtblitz, Explosion; danach geht das Menü auf. */
public final class Intro {
	private static final long LENGTH = 2900;
	private static final long FLASH = 900; // hier treffen sich die Funken

	private static boolean played = false;
	private static long start = 0;
	private static int sounds = 0; // wie viele Töne dieser Durchlauf schon gespielt hat

	private Intro() {}

	/** Startet den Vorspann, falls er in diesem Spielstart noch nicht lief. */
	public static void begin() {
		if (played) return;
		played = true;
		if (Settings.getBool("intro", true) && MenuFx.strength() > 0) replay();
	}

	/** Von vorne abspielen (auch der Knopf unten rechts). */
	public static void replay() {
		start = System.currentTimeMillis();
		sounds = 0;
	}

	private static void sound(String id, float pitch, float volume) {
		if (!Settings.getBool("introSound", true)) return;
		MinecraftClient.getInstance().getSoundManager().play(
				PositionedSoundInstance.ui(SoundEvent.of(Identifier.of("minecraft", id)), pitch, volume));
	}

	/** Jeder Ton genau einmal, sobald sein Moment erreicht ist. */
	private static void playSounds(long time) {
		if (sounds == 0) {
			sounds = 1;
			sound("block.beacon.activate", 1.6f, 0.7f);
		} else if (sounds == 1 && time >= FLASH) {
			sounds = 2;
			sound("entity.firework_rocket.large_blast", 0.8f, 0.8f);
		} else if (sounds == 2 && time >= FLASH + 700) {
			sounds = 3;
			sound("block.amethyst_block.chime", 1.2f, 1.0f);
		}
	}

	public static boolean running() {
		return start > 0 && System.currentTimeMillis() - start < LENGTH;
	}

	public static void skip() {
		start = 0;
	}

	private static int color(int rgb, float alpha) {
		return Math.max(0, Math.min(255, Math.round(alpha))) << 24 | (rgb & 0xFFFFFF);
	}

	private static float clamp(float value) {
		return Math.max(0f, Math.min(1f, value));
	}

	/** window = {x, y, Breite, Höhe} des Menüs, dessen Rahmen am Ende gezeichnet wird. */
	public static void draw(DrawContext context, int width, int height, int[] window) {
		long time = System.currentTimeMillis() - start;
		playSounds(time);
		float out = 1 - clamp((time - (LENGTH - 400)) / 400f); // am Ende ausblenden
		int cx = width / 2, cy = height / 2;
		int accent = Glass.ACCENT_LIGHT;
		context.fill(0, 0, width, height, color(0x000000, 170 * clamp(time / 250f) * out));

		// Funken wirbeln von außen in die Mitte
		if (time < FLASH) {
			float t = time / (float) FLASH;
			// Ein pulsierender Kern lädt sich auf
			int core = (int) (t * t * 14 + Math.sin(time / 45.0) * 2 * t);
			for (int r = core; r > 0; r -= 3) {
				context.fill(cx - r, cy - r / 2, cx + r, cy + r / 2, color(accent, 45 * t));
				context.fill(cx - r / 2, cy - r, cx + r / 2, cy + r, color(accent, 45 * t));
			}
			// Streifen schießen auf die Mitte zu
			for (int i = 0; i < 18; i++) {
				float at = (t * 2.2f + i * 0.137f) % 1;
				double angle = i * 2.39996;
				for (int k = 0; k < 10; k++) {
					double radius = width * 0.6 * (1 - at) + k * 4;
					int px = cx + (int) (Math.cos(angle) * radius);
					int py = cy + (int) (Math.sin(angle) * radius);
					context.fill(px, py, px + 1, py + 1, color(0xFFFFFF, 150 * t * at * (1 - k / 10f)));
				}
			}
			// Drei Ringe aus Punkten kreisen um den Kern und ziehen sich zusammen
			for (int ring = 0; ring < 3; ring++) {
				double radius = (95 - ring * 24) * (1 - 0.75 * t * t);
				double tilt = ring * Math.PI / 3;
				for (int i = 0; i < 48; i++) {
					double a = i * Math.PI / 24 + t * (ring % 2 == 0 ? 7 : -7);
					double ex = Math.cos(a) * radius, ey = Math.sin(a) * radius * 0.35;
					int px = cx + (int) (ex * Math.cos(tilt) - ey * Math.sin(tilt));
					int py = cy + (int) (ex * Math.sin(tilt) + ey * Math.cos(tilt));
					context.fill(px, py, px + 2, py + 2, color(ring == 1 ? 0xFFFFFF : accent, 200 * t * (i % 12 + 4) / 16f));
				}
			}
			double reach = Math.max(width, height) * 0.6;
			for (int i = 0; i < 140; i++) {
				for (int tail = 0; tail < 4; tail++) {
					float at = clamp(t * 1.25f - (i % 7) * 0.035f - tail * 0.025f);
					double radius = reach * (1 - at * at) * (0.4 + (i % 11) / 14.0);
					double angle = i * 2.39996 + at * 4.5;
					int px = cx + (int) (Math.cos(angle) * radius);
					int py = cy + (int) (Math.sin(angle) * radius * 0.7);
					int size = tail == 0 ? 2 : 1;
					context.fill(px, py, px + size, py + size, color(accent, 255 * at * (1 - tail * 0.23f)));
				}
			}
			return;
		}

		float since = time - FLASH;
		// Beim Einschlag wackelt das ganze Bild
		float shake = 5 * (1 - clamp(since / 350f));
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((float) Math.sin(since / 17.0) * shake, (float) Math.cos(since / 23.0) * shake);
		// Blitze zucken aus der Mitte
		if (since < 420 && (int) (since / 70) % 2 == 0) {
			for (int bolt = 0; bolt < 7; bolt++) {
				double angle = bolt * Math.PI * 2 / 7 + (int) (since / 140) * 0.7;
				int lastX = cx, lastY = cy;
				for (int step = 1; step <= 7; step++) {
					double bend = angle + Math.sin(step * 7.3 + bolt * 3 + (int) (since / 70)) * 0.35;
					int nx = cx + (int) (Math.cos(bend) * step * width * 0.05);
					int ny = cy + (int) (Math.sin(bend) * step * width * 0.035);
					line(context, lastX, lastY, nx, ny, color(0xFFFFFF, 230 * (1 - since / 420f)));
					lastX = nx;
					lastY = ny;
				}
			}
		}
		// Drehende Lichtstrahlen aus der Mitte
		float rays = clamp(since / 300f) * out;
		for (int ray = 0; ray < 12; ray++) {
			double angle = ray * Math.PI / 6 + since / 1400.0;
			for (int step = 14; step < 180; step += 5) {
				int px = cx + (int) (Math.cos(angle) * step * 1.5);
				int py = cy + (int) (Math.sin(angle) * step);
				context.fill(px - 1, py - 1, px + 2, py + 2, color(accent, 60 * rays * (1 - step / 180f)));
			}
		}
		// Drei Ringe breiten sich aus
		for (int ring = 0; ring < 3; ring++) {
			float age = (since - ring * 140) / 700f;
			if (age <= 0 || age >= 1) continue;
			double radius = (1 - (1 - age) * (1 - age)) * width * 0.55;
			for (int i = 0; i < 120; i++) {
				double angle = i * Math.PI / 60;
				int px = cx + (int) (Math.cos(angle) * radius);
				int py = cy + (int) (Math.sin(angle) * radius * 0.6);
				context.fill(px, py, px + 2, py + 2, color(accent, 230 * (1 - age)));
			}
		}
		// Funkenexplosion
		float burst = since / 1200f;
		if (burst < 1) {
			for (int i = 0; i < 90; i++) {
				double angle = i * 2.39996;
				double v = (60 + i % 13 * 16) * (1 - (1 - burst) * (1 - burst));
				int px = cx + (int) (Math.cos(angle) * v * 1.4);
				int py = cy + (int) (Math.sin(angle) * v + 70 * burst * burst);
				context.fill(px, py, px + 2, py + 2, color(i % 3 == 0 ? 0xFFFFFF : accent, 255 * (1 - burst)));
			}
		}
		// Kleine Kacheln fliegen von außen herbei und setzen das Menü zusammen
		int wx = window[0], wy = window[1], ww = window[2], wh = window[3];
		for (int i = 0; i < 96; i++) {
			float at = clamp((since - 450 - (i * 37 % 96) * 5) / 550f);
			if (at <= 0) continue;
			float in = 1 - (1 - at) * (1 - at) * (1 - at);
			int tileW = ww / 12, tileH = wh / 8;
			int tx = wx + i % 12 * tileW, ty = wy + i / 12 * tileH;
			int px = (int) (tx + (tx + tileW / 2 - cx) * 2.5f * (1 - in));
			int py = (int) (ty + (ty + tileH / 2 - cy) * 2.5f * (1 - in));
			context.fill(px + 1, py + 1, px + tileW - 1, py + tileH - 1, color(Glass.MENU, 235 * at * out));
			context.fill(px + 1, py + 1, px + tileW - 1, py + 2, color(accent, 200 * (1 - at * 0.7f) * out));
		}
		// Zum Schluss zeichnen zwei Lichtpunkte den Rahmen des Menüs
		float frame = clamp((since - 900) / 750f);
		if (frame > 0) {
			float eased = 1 - (1 - frame) * (1 - frame);
			int x = window[0], y = window[1], w = window[2], h = window[3];
			int length = (int) (eased * (w + h));
			for (int i = 0; i < length; i += 2) {
				float glow = 90 + 165 * clamp(1 - (length - i) / 90f);
				// von oben links nach rechts und runter, und von unten rechts zurück
				if (i < w) {
					context.fill(x + i, y, x + i + 2, y + 2, color(accent, glow));
					context.fill(x + w - i - 2, y + h - 2, x + w - i, y + h, color(accent, glow));
				} else {
					context.fill(x + w - 2, y + i - w, x + w, y + i - w + 2, color(accent, glow));
					context.fill(x, y + h - (i - w) - 2, x + 2, y + h - (i - w), color(accent, glow));
				}
			}
			context.fill(x, y, x + w, y + h, color(accent, 45 * clamp((frame - 0.7f) / 0.3f)));
		}
		context.getMatrices().popMatrix();
		// Kurzer heller Blitz
		if (since < 220) context.fill(0, 0, width, height, color(0xFFFFFF, 110 * (1 - since / 220f)));
	}

	private static void line(DrawContext context, int x1, int y1, int x2, int y2, int color) {
		int steps = Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)) / 2);
		for (int i = 0; i <= steps; i++) {
			int px = x1 + (x2 - x1) * i / steps, py = y1 + (y2 - y1) * i / steps;
			context.fill(px, py, px + 2, py + 2, color);
		}
	}
}
