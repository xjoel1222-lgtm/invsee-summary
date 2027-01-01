package de.invsee.summary;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Vorspann beim ersten Öffnen nach dem Spielstart: Funkenwirbel, Lichtblitz, Schriftzug. */
public final class Intro {
	private static final long LENGTH = 2600;
	private static final long FLASH = 800; // hier treffen sich die Funken

	private static boolean played = false;
	private static long start = 0;

	private Intro() {}

	/** Startet den Vorspann, falls er in diesem Spielstart noch nicht lief. */
	public static void begin() {
		if (played) return;
		played = true;
		if (Settings.getBool("intro", true) && MenuFx.strength() > 0) start = System.currentTimeMillis();
	}

	/** Nochmal ansehen (Knopf unter Menü-Look). */
	public static void replay() {
		start = System.currentTimeMillis();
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

	public static void draw(DrawContext context, TextRenderer renderer, int width, int height) {
		long time = System.currentTimeMillis() - start;
		float out = 1 - clamp((time - (LENGTH - 400)) / 400f); // am Ende ausblenden
		int cx = width / 2, cy = height / 2;
		int accent = Glass.ACCENT_LIGHT;
		context.fill(0, 0, width, height, color(0x000000, 170 * clamp(time / 250f) * out));

		// Funken wirbeln von außen in die Mitte
		if (time < FLASH) {
			float t = time / (float) FLASH;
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
		// Drehende Lichtstrahlen hinter dem Schriftzug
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
		// Kurzer heller Blitz
		if (since < 220) context.fill(0, 0, width, height, color(0xFFFFFF, 150 * (1 - since / 220f)));

		title(context, renderer, cx, cy, width, since, out);

		// Strich wächst aus der Mitte, darunter die Version
		int half = (int) (clamp((since - 500) / 400f) * Math.min(120, width / 2 - 10));
		if (half > 0) context.fill(cx - half, cy + 18, cx + half, cy + 19, color(accent, 255 * out));
		float fade = 255 * clamp((since - 700) / 400f) * out;
		if (fade >= 8) {
			Text version = Settings.lit("Version " + Updater.current());
			context.drawText(renderer, version, cx - renderer.getWidth(version) / 2, cy + 26, color(0xFFFFFF, fade), true);
			Text hint = Settings.lit(Settings.s("Klicken zum Überspringen", "Click to skip"));
			context.drawText(renderer, hint, cx - renderer.getWidth(hint) / 2, height - 20, color(0xFFFFFF, fade * 0.5f), false);
		}
	}

	/** Die Buchstaben fallen nacheinander von oben herein und federn nach. */
	private static void title(DrawContext context, TextRenderer renderer, int cx, int cy, int width, float since,
			float out) {
		String name = TitleStyle.NAME;
		int total = 0;
		for (int i = 0; i < name.length(); i++) total += renderer.getWidth(TitleStyle.letter(i));
		float scale = Math.min(3f, (width - 20) / (float) Math.max(1, total));
		float zoom = scale * (1 + (1 - out) * 0.6f);
		float cursor = -total / 2f;
		for (int i = 0; i < name.length(); i++) {
			Text letter = TitleStyle.letter(i);
			float t = clamp((since - i * 45) / 420f) - 1;
			float drop = 1 + 2.70158f * t * t * t + 1.70158f * t * t; // leicht über das Ziel hinaus
			float alpha = 255 * clamp((since - i * 45) / 200f) * out;
			if (alpha >= 8) {
				float wave = (float) (0.5 + 0.5 * Math.sin(since / 180.0 - i * 0.55));
				int rgb = Palette.mix(Glass.ACCENT & 0xFFFFFF, 0xFFFFFF, 0.1f + 0.8f * wave);
				context.getMatrices().pushMatrix();
				context.getMatrices().translate(cx + cursor * zoom, cy - 4 * zoom - (1 - drop) * 60);
				context.getMatrices().scale(zoom, zoom);
				context.drawText(renderer, letter, 0, 0, color(rgb, alpha), true);
				context.getMatrices().popMatrix();
			}
			cursor += renderer.getWidth(letter);
		}
	}
}
