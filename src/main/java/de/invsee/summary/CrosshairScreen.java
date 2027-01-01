package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Fadenkreuz-Editor: links die Live-Vorschau, rechts die Einstellungen. */
public class CrosshairScreen extends TileScreen {
	private static final int W = 360, H = 252;
	private static final int[] PRESETS = {0xFFFFFF, 0x40FF40, 0x30F0FF, 0xFFE030, 0xFF4040, 0xFF50D0, 0xA070FF, 0x000000};
	// Hintergründe der Vorschau: Himmel, Gras, Nacht (oben, unten)
	private static final int[][] SCENES = {{0xFF78A7FF, 0xFFB8D4FF}, {0xFF5C8F3A, 0xFF3F6A28}, {0xFF0A0C18, 0xFF1C1E30}};
	private static int scene = 0;
	/** Rückmeldung nach Kopieren oder Einfügen. */
	private String status = "";

	public CrosshairScreen(Screen parent) {
		super(Settings.t("Fadenkreuz-Editor", "Crosshair editor"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int x = (width - W) / 2;
		int y = Math.max(2, (height - H) / 2);
		window(context, x, y, W, H);

		// Vorschau: groß (3-fach) und darunter in Originalgröße
		float pixel = 1f / (float) client.getWindow().getScaleFactor();
		int px = x + 8, py = y + 29, pw = 136;
		context.fillGradient(px, py, px + pw, py + 112, SCENES[scene][0], SCENES[scene][1]);
		context.enableScissor(px, py, px + pw, py + 112);
		Crosshair.draw(context, px + pw / 2f, py + 56, pixel * 3, false);
		context.disableScissor();
		context.fillGradient(px, py + 116, px + pw, py + 156, SCENES[scene][0], SCENES[scene][1]);
		Crosshair.draw(context, px + pw / 2f, py + 136, pixel, false);
		text(context, Settings.t("3x vergrößert", "3x zoom"), px + 4, py + 4, 80, 0xFFFFFFFF);
		text(context, Settings.t("Original", "Actual size"), px + 4, py + 119, 60, 0xFFFFFFFF);
		button(context, px, py + 162, pw, 16, Settings.lit(Settings.s("Hintergrund  >", "Background  >")), false,
				() -> scene = (scene + 1) % SCENES.length);

		int cx = x + 154, cw = W - 162;
		int row = y + 29;
		String shape = Settings.s(Crosshair.SHAPES_DE.get(Crosshair.shape()), Crosshair.SHAPES_EN.get(Crosshair.shape()));
		button(context, cx, row, cw, 16, Settings.lit(Settings.s("Form: ", "Shape: ") + shape + "  >"), false,
				() -> Settings.setInt("chShape", (Crosshair.shape() + 1) % Crosshair.SHAPES_DE.size()));
		row += 20;
		row = valueSlider(context, cx, row, cw, Settings.s("Größe", "Size"), "chSize", 1, 30, Settings.getInt("chSize", 8));
		row = valueSlider(context, cx, row, cw, Settings.s("Abstand", "Gap"), "chGap", 0, 20, Settings.getInt("chGap", 3));
		row = valueSlider(context, cx, row, cw, Settings.s("Dicke", "Thickness"), "chThick", 1, 8, Settings.getInt("chThick", 2));
		row = valueSlider(context, cx, row, cw, Settings.s("Deckkraft", "Opacity"), "chAlpha", 10, 100, Settings.getInt("chAlpha", 100));
		row = valueSlider(context, cx, row, cw, Settings.s("Rot", "Red"), "chR", 0, 255, Settings.getInt("chR", 255));
		row = valueSlider(context, cx, row, cw, Settings.s("Grün", "Green"), "chG", 0, 255, Settings.getInt("chG", 255));
		row = valueSlider(context, cx, row, cw, Settings.s("Blau", "Blue"), "chB", 0, 255, Settings.getInt("chB", 255));

		int step = cw / PRESETS.length;
		for (int i = 0; i < PRESETS.length; i++) {
			int color = PRESETS[i];
			int sx = cx + i * step;
			context.fill(sx, row, sx + step - 3, row + 11, 0xFF000000 | color);
			Glass.outline(context, sx, row, step - 3, 11, 0, Glass.BORDER);
			area(sx, row, step - 3, 11, () -> {
				Settings.setInt("chR", color >> 16 & 0xFF);
				Settings.setInt("chG", color >> 8 & 0xFF);
				Settings.setInt("chB", color & 0xFF);
			});
		}
		row += 16;

		int half = cw / 2 - 2;
		option(context, cx, row, half, Settings.s("Punkt Mitte", "Center dot"), "chDot", false);
		option(context, cx + half + 4, row, half, Settings.s("Rand", "Outline"), "chOutline", true);
		option(context, cx, row + 18, half, Settings.s("Rot bei Spieler", "Red on player"), "chTarget", true);
		option(context, cx + half + 4, row + 18, half, Settings.s("Ladebalken", "Cooldown"), "chCooldown", true);

		int share = row + 37;
		button(context, cx, share, half, 16, Settings.lit(Settings.s("Code kopieren", "Copy code")), false, () -> {
			client.keyboard.setClipboard(Crosshair.code());
			status = Settings.s("Code kopiert.", "Code copied.");
		});
		button(context, cx + half + 4, share, half, 16, Settings.lit(Settings.s("Code einfügen", "Paste code")), false,
				() -> status = Crosshair.load(client.keyboard.getClipboard())
						? Settings.s("Geladen und aktiv.", "Loaded and on.")
						: Settings.s("Erst FK1-Code kopieren.", "Copy an FK1 code first."));

		button(context, px, py + 180, pw, 16, Settings.lit(Settings.s("Farbwähler öffnen", "Open color picker")), false,
				() -> client.setScreen(new ColorPickerScreen(this, Settings.getInt("chR", 255) << 16
						| Settings.getInt("chG", 255) << 8 | Settings.getInt("chB", 255), color -> {
							Settings.setInt("chR", color >> 16 & 0xFF);
							Settings.setInt("chG", color >> 8 & 0xFF);
							Settings.setInt("chB", color & 0xFF);
						})));
		String[] help = {Settings.s("Länge der Striche bzw. Radius.", "Length of the lines or radius."),
				Settings.s("Lücke in der Mitte.", "Gap in the middle."), Settings.s("Dicke der Striche.", "Line thickness."),
				Settings.s("Wie durchsichtig.", "How transparent."), Settings.s("Rot-Anteil.", "Red channel."),
				Settings.s("Grün-Anteil.", "Green channel."), Settings.s("Blau-Anteil.", "Blue channel.")};
		for (int i = 0; i < help.length; i++) {
			if (over(cx, y + 49 + i * 14, cw, 12)) tooltip(Settings.lit(help[i]));
		}
		if (over(cx, y + 29, cw, 16)) tooltip(Settings.t("Klicken wechselt die Form.", "Click to change the shape."));
		if (over(cx, share, cw, 16)) {
			tooltip(Settings.t("Code kopieren und verschicken. Zum Laden: Code kopieren, dann Einfügen klicken.",
					"Copy and share the code. To load one: copy it, then click Paste."));
		}

		int bottom = y + H - 24;
		option(context, x + 8, bottom, 96, Settings.s("Aktiv", "Enabled"), "crosshair", false);
		text(context, Settings.lit(status), x + 110, bottom + 4, W - 270, Glass.MUTED);
		button(context, x + W - 154, bottom, 72, 16, Settings.lit(Settings.s("Zurücksetzen", "Reset")), false, () -> {
			for (String key : new String[]{"chShape", "chSize", "chGap", "chThick", "chAlpha", "chR", "chG", "chB",
					"chDot", "chOutline", "chTarget", "chCooldown"}) {
				Settings.clear(key);
			}
		});
		button(context, x + W - 78, bottom, 70, 16, Settings.t("Fertig", "Done"), false, this::close);
	}

	private void option(DrawContext context, int x, int y, int w, String label, String key, boolean standard) {
		boolean on = Settings.getBool(key, standard);
		card(context, x, y, w, 16, false, () -> Settings.setBool(key, !on));
		if (over(x, y, w, 16)) {
			tooltip(switch (key) {
				case "chDot" -> Settings.t("Zusätzlicher Punkt in der Mitte.", "Extra dot in the middle.");
				case "chOutline" -> Settings.t("Dunkler Rand, gut auf hellem Grund.", "Dark outline for bright backgrounds.");
				case "chTarget" -> Settings.t("Rot, wenn du einen Spieler anschaust.", "Red when you look at a player.");
				case "chCooldown" -> Settings.t("Balken, bis der Angriff geladen ist.", "Bar until your attack is charged.");
				default -> Settings.t("Eigenes Fadenkreuz im Spiel benutzen.", "Use your crosshair in game.");
			});
		}
		text(context, Settings.lit(label), x + 5, y + 4, w - 34, Glass.SILVER);
		Glass.toggle(context, x + w - 27, y + 2, animate(key, on));
	}
}
