package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Trefferfarbe einstellen: Regler für Rot, Grün, Blau und Stärke mit Vorschau. */
public class HitColorScreen extends TileScreen {
	private static final int W = 320, H = 168;
	private static final int[] PRESETS = {0xFF0000, 0x40FF40, 0x30F0FF, 0xFFE030, 0xFF50D0, 0xA050FF, 0xFFFFFF, 0x000000};

	public HitColorScreen(Screen parent) {
		super(Settings.t("Trefferfarbe", "Hit color"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int x = (width - W) / 2;
		int y = Math.max(2, (height - H) / 2);
		window(context, x, y, W, H);

		// Vorschau: eine kleine Figur, die abwechselnd getroffen wird
		int px = x + 8, py = y + 29;
		context.fill(px, py, px + 80, py + 108, 0xFF20242C);
		boolean hit = System.currentTimeMillis() % 1400 < 900;
		int part = px + 40;
		figure(context, part - 10, py + 10, 20, 20, 0xC68A63, hit); // Kopf
		figure(context, part - 10, py + 31, 20, 34, 0x2E8B8B, hit); // Körper
		figure(context, part - 21, py + 31, 10, 34, 0xC68A63, hit); // Arme
		figure(context, part + 11, py + 31, 10, 34, 0xC68A63, hit);
		figure(context, part - 10, py + 66, 9, 34, 0x3B3F8F, hit); // Beine
		figure(context, part + 1, py + 66, 9, 34, 0x3B3F8F, hit);

		int cx = x + 98, cw = W - 106;
		int row = y + 31;
		row = valueSlider(context, cx, row, cw, Settings.s("Rot", "Red"), "hitR", 0, 255, HitColor.red());
		row = valueSlider(context, cx, row, cw, Settings.s("Grün", "Green"), "hitG", 0, 255, HitColor.green());
		row = valueSlider(context, cx, row, cw, Settings.s("Blau", "Blue"), "hitB", 0, 255, HitColor.blue());
		row = valueSlider(context, cx, row, cw, Settings.s("Stärke", "Strength"), "hitStrength", 10, 90, HitColor.strength());

		row += 4;
		int step = cw / PRESETS.length;
		for (int i = 0; i < PRESETS.length; i++) {
			int color = PRESETS[i];
			int sx = cx + i * step;
			context.fill(sx, row, sx + step - 3, row + 11, 0xFF000000 | color);
			Glass.outline(context, sx, row, step - 3, 11, 0, Glass.BORDER);
			area(sx, row, step - 3, 11, () -> {
				Settings.setInt("hitR", color >> 16 & 0xFF);
				Settings.setInt("hitG", color >> 8 & 0xFF);
				Settings.setInt("hitB", color & 0xFF);
			});
		}

		boolean on = HitColor.on();
		int bottom = y + H - 24;
		card(context, x + 8, bottom, 96, 16, false, () -> Settings.setBool("hitColor", !on));
		text(context, Settings.lit(Settings.s("Aktiv", "Enabled")), x + 13, bottom + 4, 60, Glass.SILVER);
		Glass.toggle(context, x + 77, bottom + 2, animate("hitColor", on));
		button(context, x + W - 78, bottom, 70, 16, Settings.t("Fertig", "Done"), false, this::close);
	}

	private void figure(DrawContext context, int x, int y, int w, int h, int skin, boolean hit) {
		int color = hit ? Palette.mix(skin, HitColor.red() << 16 | HitColor.green() << 8 | HitColor.blue(),
				HitColor.strength() / 100f) : skin;
		context.fill(x, y, x + w, y + h, 0xFF000000 | color);
	}
}
