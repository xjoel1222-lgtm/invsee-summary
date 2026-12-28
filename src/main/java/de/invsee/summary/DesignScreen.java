package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** Eigenes Menü: alle Designs mit Vorschau, anklicken zum Auswählen. */
public class DesignScreen extends Screen {
	private static final int CARD_WIDTH = 96;
	private static final int CARD_HEIGHT = 44;
	private static final int GAP = 6;

	private final Screen parent;
	private Design hovered;

	public DesignScreen(Screen parent) {
		super(Text.literal("Design auswählen"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
				.dimensions(width / 2 - 50, height - 28, 100, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);

		Design[] designs = Design.values();
		int gridX = (width - (3 * CARD_WIDTH + 2 * GAP)) / 2;
		int gridY = 32;
		ItemStack icon = Items.TOTEM_OF_UNDYING.getDefaultStack();
		hovered = null;

		for (int i = 0; i < designs.length; i++) {
			Design design = designs[i];
			int x = gridX + (i % 3) * (CARD_WIDTH + GAP);
			int y = gridY + (i / 3) * (CARD_HEIGHT + GAP);
			boolean over = mouseX >= x && mouseX < x + CARD_WIDTH && mouseY >= y && mouseY < y + CARD_HEIGHT;
			boolean selected = design == Design.current();
			if (over) hovered = design;

			if (selected || over) {
				Design.roundedRect(context, x, y, CARD_WIDTH, CARD_HEIGHT, selected ? 0x6040C050 : 0x30FFFFFF);
			}
			design.draw(context, textRenderer, icon, 64, x + 10, y + 4, CARD_WIDTH - 20);
			context.drawCenteredTextWithShadow(textRenderer, Text.literal(design.label),
					x + CARD_WIDTH / 2, y + 31, selected ? 0xFF80FF90 : 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && hovered != null) {
			Design.select(hovered);
			return true;
		}
		return super.mouseClicked(click, doubled);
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
