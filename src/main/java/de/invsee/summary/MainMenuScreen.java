package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Hauptmenü, das sich mit der Taste öffnet. */
public class MainMenuScreen extends Screen {
	private final Screen parent;

	public MainMenuScreen(Screen parent) {
		super(Settings.t("Rechnungen Mod", "Calculator Mod"));
		this.parent = parent;
	}

	private Screen target(int i) {
		return switch (i) {
			case 0 -> new ItemSelectScreen(this, false);
			case 1 -> new ItemSelectScreen(this, true);
			case 2 -> new DesignScreen(this);
			case 3 -> new PositionScreen(this);
			default -> new FeatureScreen(this);
		};
	}

	@Override
	protected void init() {
		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int index = i;
			int[] pos = ButtonLayout.position(i, width, height);
			addDrawableChild(ButtonWidget.builder(Text.literal(ButtonLayout.label(i)),
					b -> client.setScreen(target(index)))
					.dimensions(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT).build());
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		// große Überschrift mit Unterstrich
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(width / 2f, 12);
		context.getMatrices().scale(2f, 2f);
		context.drawCenteredTextWithShadow(textRenderer, title, 0, 0, 0xFFFFFFFF);
		context.getMatrices().popMatrix();
		context.fill(width / 2 - 100, 33, width / 2 + 100, 34, 0xFFFFFFFF);
	}

	@Override
	public void close() {
		// Zurück ins Invsee-Fenster nur, falls es serverseitig noch offen ist
		boolean closedContainer = parent instanceof HandledScreen<?> container
				&& (client.player == null || client.player.currentScreenHandler != container.getScreenHandler());
		client.setScreen(closedContainer ? null : parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
