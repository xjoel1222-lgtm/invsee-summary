package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Items;

/** Eigenes Design: drei Farben mit Reglern mischen. */
public class DesignerScreen extends TileScreen {
	private static final String[] KEYS = {"customTop", "customBottom", "customAccent"};
	private static final int[] DEFAULTS = {0x3060C0, 0x101830, 0x80C0FF};
	private static final int COLUMN = 100;

	public DesignerScreen(Screen parent) {
		super(Settings.t("Eigenes Design", "Custom design"), parent);
	}

	@Override
	protected int[] previewWindow() {
		return new int[]{Preview.windowX(width, 3 * COLUMN + 32), Math.max(2, (height - 190) / 2), 3 * COLUMN + 32, 190};
	}

	@Override
	protected Design previewDesign() {
		return Design.EIGENES;
	}

	@Override
	protected void draw(DrawContext context) {
		int w = 3 * COLUMN + 32;
		int h = 190;
		int x = Preview.windowX(width, w);
		int y = Math.max(2, (height - h) / 2);
		window(context, x, y, w, h);
		String[] heads = {Settings.s("Oben", "Top"), Settings.s("Unten", "Bottom"), Settings.s("Akzent", "Accent")};
		String[] channels = {Settings.s("Rot", "Red"), Settings.s("Grün", "Green"), Settings.s("Blau", "Blue")};
		for (int column = 0; column < 3; column++) {
			int left = x + 8 + column * (COLUMN + 8);
			Glass.pane(context, left, y + 28, COLUMN, 84, 0, false);
			centered(context, Settings.lit(heads[column]), left + COLUMN / 2, y + 33, COLUMN - 8, Glass.TEXT);
			String key = KEYS[column];
			int fallback = DEFAULTS[column];
			context.fill(left + COLUMN - 17, y + 31, left + COLUMN - 5, y + 41, 0xFF000000 | Settings.getInt(key, fallback));
			Glass.outline(context, left + COLUMN - 17, y + 31, 12, 10, 0, Glass.TEXT);
			area(left, y + 28, COLUMN, 15, () -> client.setScreen(new ColorPickerScreen(this,
					Settings.getInt(key, fallback), color -> Settings.setInt(key, color))));
			if (over(left, y + 28, COLUMN, 15)) tooltip(Settings.t("Klicken: Farbwähler.", "Click: color picker."));
			for (int channel = 0; channel < 3; channel++) {
				int shift = 16 - channel * 8;
				int value = (Settings.getInt(key, fallback) >> shift) & 0xFF;
				int rowY = y + 45 + channel * 22;
				text(context, Settings.lit(channels[channel] + ": " + value), left + 6, rowY, COLUMN - 12, Glass.MUTED);
				slider(context, key + channel, left + 6, rowY + 10, COLUMN - 12, 0, 255, value,
						v -> Settings.setInt(key, (Settings.getInt(key, fallback) & ~(0xFF << shift)) | (v << shift)));
			}
		}
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x + w / 2 - 76, y + 116);
		context.getMatrices().scale(2f, 2f);
		Design.EIGENES.draw(context, textRenderer, Items.TOTEM_OF_UNDYING.getDefaultStack(), "64x", false, 0, 0, 76);
		context.getMatrices().popMatrix();
		button(context, x + w / 2 - 104, y + h - 23, 100, 18, Settings.t("Verwenden", "Use"), false, () -> {
			Design.select(Design.EIGENES);
			close();
		});
		button(context, x + w / 2 + 4, y + h - 23, 100, 18, Settings.t("Zurück", "Back"), false, this::close);
	}
}
