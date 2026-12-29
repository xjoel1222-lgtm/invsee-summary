package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Menü für die weiteren Funktionen. */
public class FeatureScreen extends Screen {
	private final Screen parent;

	public FeatureScreen(Screen parent) {
		super(Text.literal("Funktionen"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int y = 32;
		for (Feature feature : Feature.values()) {
			addDrawableChild(ButtonWidget.builder(label(feature), b -> {
				feature.toggle();
				b.setMessage(label(feature));
			}).dimensions(width / 2 - 110, y, 220, 20).build());
			y += 24;
		}
		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
				.dimensions(width / 2 - 50, height - 28, 100, 20).build());
	}

	private static Text label(Feature feature) {
		return Text.literal(feature.label + ": " + (feature.on() ? "§aAN" : "§cAUS"));
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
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
