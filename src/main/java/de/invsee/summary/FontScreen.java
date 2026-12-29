package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Schriftart, fett und kursiv. */
public class FontScreen extends TileScreen {
	private static final int CARD = 68;

	private int[] shown;

	public FontScreen(Screen parent) {
		super(Settings.t("Schriftart", "Font"), parent);
	}

	@Override
	protected int[] previewWindow() {
		return shown;
	}

	@Override
	protected void draw(DrawContext context) {
		Fonts[] fonts = Fonts.values();
		int columns = Math.max(3, Math.min(5, (width - 28) / (CARD + 5)));
		int rows = (fonts.length + columns - 1) / columns;
		int w = columns * (CARD + 5) + 11;
		int h = 29 + rows * 36 + 30;
		int x = Preview.windowX(width, w);
		int y = Math.max(2, (height - h) / 2);
		window(context, x, y, w, h);
		for (int i = 0; i < fonts.length; i++) {
			Fonts font = fonts[i];
			int cardX = x + 8 + (i % columns) * (CARD + 5);
			int cardY = y + 29 + (i / columns) * 36;
			card(context, cardX, cardY, CARD, 31, font == Fonts.current(),
					() -> Settings.setInt("font", font.ordinal()));
			// Name und Beispiel in der jeweiligen Schrift
			Text name = Text.literal(font.label).setStyle(font.style());
			Text sample = Text.literal("64x Totem").setStyle(font.style());
			centered(context, name, cardX + CARD / 2, cardY + 5, CARD - 6, Glass.TEXT);
			centered(context, sample, cardX + CARD / 2, cardY + 18, CARD - 6, Glass.MUTED);
		}
		shown = new int[]{x, y, w, h};
		int bottom = y + h - 25;
		option(context, x + 8, bottom, Settings.s("Fett", "Bold"), "bold");
		option(context, x + 82, bottom, Settings.s("Kursiv", "Italic"), "italic");
		button(context, x + w - 66, bottom, 58, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	private void option(DrawContext context, int x, int y, String label, String key) {
		boolean on = Settings.getBool(key, false);
		card(context, x, y, 70, 18, false, () -> Settings.setBool(key, !on));
		text(context, Settings.lit(label), x + 6, y + 5, 32, Glass.SILVER);
		Glass.toggle(context, x + 41, y + 3, animate(key, on));
	}
}
