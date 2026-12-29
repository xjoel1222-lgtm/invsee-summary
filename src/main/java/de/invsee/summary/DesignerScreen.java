package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Items;

/** Eigenes Design: drei Farben mit Reglern mischen. */
public class DesignerScreen extends Screen {
	private static final String[] KEYS = {"customTop", "customBottom", "customAccent"};
	private static final int[] DEFAULTS = {0x3060C0, 0x101830, 0x80C0FF};
	private static final int COLUMN = 100;

	private final Screen parent;

	public DesignerScreen(Screen parent) {
		super(Settings.t("Eigenes Design", "Custom design"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = width / 2 - (3 * COLUMN + 8) / 2;
		String[] channels = {Settings.s("Rot", "Red"), Settings.s("Grün", "Green"), Settings.s("Blau", "Blue")};
		for (int column = 0; column < 3; column++) {
			String key = KEYS[column];
			int fallback = DEFAULTS[column];
			for (int channel = 0; channel < 3; channel++) {
				int shift = 16 - channel * 8;
				String name = channels[channel];
				addDrawableChild(new ColorSlider(left + column * (COLUMN + 4), 38 + channel * 22, COLUMN, 0, 255,
						(Settings.getInt(key, fallback) >> shift) & 0xFF,
						v -> name + ": " + v,
						v -> Settings.setInt(key, (Settings.getInt(key, fallback) & ~(0xFF << shift)) | (v << shift))));
			}
		}
		addDrawableChild(ButtonWidget.builder(Settings.t("Verwenden", "Use"), b -> {
			Design.select(Design.EIGENES);
			close();
		}).dimensions(width / 2 - 105, height - 26, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Zurück", "Back"), b -> close())
				.dimensions(width / 2 + 5, height - 26, 100, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
		String[] heads = {Settings.s("Oben", "Top"), Settings.s("Unten", "Bottom"), Settings.s("Akzent", "Accent")};
		int left = width / 2 - (3 * COLUMN + 8) / 2;
		for (int i = 0; i < 3; i++) {
			context.drawCenteredTextWithShadow(textRenderer, heads[i], left + i * (COLUMN + 4) + COLUMN / 2, 26,
					0xFFFFFFFF);
		}
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(width / 2 - 76, 115);
		context.getMatrices().scale(2f, 2f);
		Design.EIGENES.draw(context, textRenderer, Items.TOTEM_OF_UNDYING.getDefaultStack(), "64x", false, 0, 0, 76);
		context.getMatrices().popMatrix();
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
