package de.invsee.summary;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/** Der Schriftzug oben im Menü: wählbare Schrift und Farbeffekt. */
public final class TitleStyle {
	public static final List<String> FONT_NAMES = List.of("Poppins", "Righteous", "Russo", "Rajdhani", "Orbitron");
	private static final String[] FONT_IDS = {"title_poppins", "title_righteous", "title_russoone", "title_rajdhani", "orbitron"};
	static final String NAME = "Rechnungen-Mod";

	/** Ein Buchstabe des Schriftzugs in der gewählten Titel-Schrift. */
	static Text letter(int i) {
		Style style = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("invseesummary", FONT_IDS[font()])));
		return Text.literal(NAME.substring(i, i + 1)).setStyle(style);
	}

	private TitleStyle() {}

	public static int font() {
		return Math.floorMod(Settings.getInt("titleFont", 0), FONT_IDS.length);
	}

	/** 0 = einfarbig, 1 = Verlauf, 2 = wandernde Welle. */
	public static int effect() {
		return Math.floorMod(Settings.getInt("titleEffect", 1), 3);
	}

	/** Zeichnet den Schriftzug und verkleinert ihn, falls der Platz nicht reicht. */
	public static void draw(DrawContext context, TextRenderer renderer, int x, int y, int maxWidth) {
		Style style = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("invseesummary", FONT_IDS[font()])));
		int width = renderer.getWidth(Text.literal(NAME).setStyle(style));
		float scale = Math.min(1f, maxWidth / (float) Math.max(1, width));
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y + 4 * (1 - scale));
		context.getMatrices().scale(scale, scale);
		int effect = effect();
		double time = TileScreen.animations() ? System.currentTimeMillis() / 450.0 : 0;
		if (effect == 0) {
			context.drawText(renderer, Text.literal(NAME).setStyle(style), 0, 0, Glass.ACCENT_LIGHT, true);
		} else {
			int cursor = 0;
			for (int i = 0; i < NAME.length(); i++) {
				Text letter = Text.literal(NAME.substring(i, i + 1)).setStyle(style);
				float part = effect == 1 ? i / (float) (NAME.length() - 1)
						: (float) (0.5 + 0.5 * Math.sin(time - i * 0.55));
				int color = 0xFF000000 | Palette.mix(Glass.ACCENT & 0xFFFFFF, 0xFFFFFF, 0.08f + 0.8f * part);
				context.drawText(renderer, letter, cursor, 0, color, true);
				cursor += renderer.getWidth(letter);
			}
		}
		context.getMatrices().popMatrix();
	}
}
