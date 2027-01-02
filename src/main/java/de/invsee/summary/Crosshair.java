package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.entity.player.PlayerEntity;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Eigenes Fadenkreuz. Alle Maße sind echte Bildschirmpixel, unabhängig von der GUI-Skalierung. */
public final class Crosshair {
	public static final List<String> SHAPES_DE = List.of("Kreuz", "X", "Punkt", "Kreis", "Quadrat");
	public static final List<String> SHAPES_EN = List.of("Cross", "X", "Dot", "Circle", "Square");

	private Crosshair() {}

	public static boolean on() {
		return Settings.getBool("crosshair", false);
	}

	public static int shape() {
		return Math.floorMod(Settings.getInt("chShape", 0), SHAPES_DE.size());
	}

	private static final String PREFIX = "FK1";
	private static final String[] NUMBERS = {"chShape", "chSize", "chGap", "chThick", "chAlpha", "chR", "chG", "chB"};
	private static final int[] DEFAULTS = {0, 8, 3, 2, 100, 255, 255, 255};
	private static final int[] MIN = {0, 1, 0, 1, 10, 0, 0, 0};
	private static final int[] MAX = {4, 30, 20, 8, 100, 255, 255, 255};
	private static final String[] SWITCHES = {"chDot", "chOutline", "chTarget", "chCooldown"};

	/** Das ganze Fadenkreuz als kurzer Text zum Weitergeben. */
	public static String code() {
		StringBuilder code = new StringBuilder(PREFIX);
		for (int i = 0; i < NUMBERS.length; i++) code.append(';').append(Settings.getInt(NUMBERS[i], DEFAULTS[i]));
		for (String key : SWITCHES) code.append(';').append(Settings.getBool(key, !key.equals("chDot")) ? 1 : 0);
		return code.toString();
	}

	/** Der Code darf mitten in einem Text stehen, z. B. mit Anführungszeichen aus einem Chat. */
	private static final Pattern CODE = Pattern.compile(
			PREFIX + "((?:\\s*;\\s*[0-9]{1,3}){" + (NUMBERS.length + SWITCHES.length) + "})(?![0-9;])",
			Pattern.CASE_INSENSITIVE);

	/** Übernimmt einen Code; false, wenn keiner drinsteht (dann ändert sich nichts). */
	public static boolean load(String text) {
		Matcher found = text == null ? null : CODE.matcher(text);
		if (found == null || !found.find()) return false;
		// Vor dem ersten ';' steht nichts, deshalb beginnen die Werte bei Teil 1
		String[] parts = found.group(1).replaceAll("\\s", "").split(";");
		int[] values = new int[NUMBERS.length];
		for (int i = 0; i < NUMBERS.length; i++) {
			values[i] = Math.max(MIN[i], Math.min(MAX[i], Integer.parseInt(parts[1 + i])));
		}
		for (int i = 0; i < NUMBERS.length; i++) Settings.setInt(NUMBERS[i], values[i]);
		for (int i = 0; i < SWITCHES.length; i++) {
			Settings.setBool(SWITCHES[i], parts[1 + NUMBERS.length + i].equals("1"));
		}
		Settings.setBool("crosshair", true); // wer einen Code einfügt, will ihn auch sehen
		return true;
	}

	/** Zeichnet das Fadenkreuz in der Bildschirmmitte. */
	public static void hud(DrawContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || !client.options.getPerspective().isFirstPerson()) return;
		float pixel = 1f / (float) client.getWindow().getScaleFactor();
		boolean target = Settings.getBool("chTarget", true) && client.targetedEntity instanceof PlayerEntity;
		draw(context, context.getScaledWindowWidth() / 2f, context.getScaledWindowHeight() / 2f, pixel, target);

		// Ersatz für die Angriffs-Anzeige von Minecraft, die mit dem alten Fadenkreuz verschwindet
		float charge = client.player.getAttackCooldownProgress(0);
		// Nur, wenn Minecraft die Anzeige auch am Fadenkreuz hätte (sonst wäre sie doppelt)
		if (Settings.getBool("chCooldown", true) && charge < 1
				&& client.options.getAttackIndicator().getValue() == AttackIndicator.CROSSHAIR) {
			int x = context.getScaledWindowWidth() / 2 - 8;
			int y = context.getScaledWindowHeight() / 2 + 10;
			context.fill(x, y, x + 16, y + 2, 0x80000000);
			context.fill(x, y, x + Math.round(16 * charge), y + 2, 0xFFFFFFFF);
		}
	}

	/** @param pixel Größe eines Fadenkreuz-Pixels in GUI-Einheiten */
	public static void draw(DrawContext context, float x, float y, float pixel, boolean target) {
		int size = Settings.getInt("chSize", 8);
		int gap = Settings.getInt("chGap", 3);
		int thick = Settings.getInt("chThick", 2);
		int alpha = Settings.getInt("chAlpha", 100) * 255 / 100;
		int rgb = target ? 0xFF3030 : Settings.getInt("chR", 255) << 16 | Settings.getInt("chG", 255) << 8
				| Settings.getInt("chB", 255);
		int color = alpha << 24 | rgb;
		int shadow = alpha << 24;
		boolean outline = Settings.getBool("chOutline", true);
		int shape = shape();

		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y);
		context.getMatrices().scale(pixel, pixel);
		if (shape == 1) context.getMatrices().rotate((float) (Math.PI / 4));
		// Erst der dunkle Rand, dann die Farbe darüber
		for (int pass = outline ? 0 : 1; pass < 2; pass++) {
			int grow = pass == 0 ? 1 : 0;
			int paint = pass == 0 ? shadow : color;
			switch (shape) {
				case 0, 1 -> {
					int from = -thick / 2, to = from + thick;
					rect(context, from, -gap - size, to, -gap, grow, paint);
					rect(context, from, gap, to, gap + size, grow, paint);
					rect(context, -gap - size, from, -gap, to, grow, paint);
					rect(context, gap, from, gap + size, to, grow, paint);
				}
				case 2 -> dot(context, Math.max(2, size / 2 + thick), grow, paint);
				case 3 -> {
					int radius = gap + size;
					int steps = Math.max(24, radius * 7);
					for (int i = 0; i < steps; i++) {
						double angle = i * Math.PI * 2 / steps;
						int px = (int) Math.round(Math.cos(angle) * radius) - thick / 2;
						int py = (int) Math.round(Math.sin(angle) * radius) - thick / 2;
						rect(context, px, py, px + thick, py + thick, grow, paint);
					}
				}
				default -> {
					int r = gap + size;
					rect(context, -r, -r, r, -r + thick, grow, paint);
					rect(context, -r, r - thick, r, r, grow, paint);
					rect(context, -r, -r, -r + thick, r, grow, paint);
					rect(context, r - thick, -r, r, r, grow, paint);
				}
			}
			if (shape != 2 && Settings.getBool("chDot", false)) dot(context, thick, grow, paint);
		}
		context.getMatrices().popMatrix();
	}

	private static void dot(DrawContext context, int size, int grow, int color) {
		rect(context, -size / 2, -size / 2, -size / 2 + size, -size / 2 + size, grow, color);
	}

	private static void rect(DrawContext context, int x1, int y1, int x2, int y2, int grow, int color) {
		context.fill(x1 - grow, y1 - grow, x2 + grow, y2 + grow, color);
	}
}
