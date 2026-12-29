package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** Design-Menü: links die Auswahl, rechts eine große Vorschau. */
public class DesignScreen extends Screen {
	private static final int CARD = 80;
	private static final int PREVIEW = 136;
	private static final int STEP = Design.BOX_HEIGHT + 4;

	private final Screen parent;
	private Design hovered;

	public DesignScreen(Screen parent) {
		super(Text.literal("Design auswählen"));
		this.parent = parent;
	}

	private int left() {
		return (width - (2 * CARD + 4 + 10 + PREVIEW)) / 2;
	}

	@Override
	protected void init() {
		int previewX = left() + 2 * CARD + 14;
		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
				.dimensions(previewX + 18, height - 24, 100, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);

		Design[] designs = Design.values();
		int gridX = left();
		int gridY = 28;
		int step = Math.min(STEP, (height - gridY - 4) / ((designs.length + 1) / 2));
		ItemStack totem = Items.TOTEM_OF_UNDYING.getDefaultStack();
		hovered = null;

		for (int i = 0; i < designs.length; i++) {
			Design design = designs[i];
			int x = gridX + (i % 2) * (CARD + 4);
			int y = gridY + (i / 2) * step;
			if (mouseX >= x && mouseX < x + CARD && mouseY >= y && mouseY < y + Design.BOX_HEIGHT) hovered = design;
			if (design == Design.current()) {
				Design.roundedRect(context, x - 2, y - 2, CARD + 4, Design.BOX_HEIGHT + 4, 0xFFFFFFFF, 0xFFFFFFFF);
			} else if (design == hovered) {
				Design.roundedRect(context, x - 1, y - 1, CARD + 2, Design.BOX_HEIGHT + 2, 0x90FFFFFF, 0x90FFFFFF);
			}
			design.draw(context, textRenderer, totem, design.label, false, x, y, CARD);
		}

		// Große Vorschau des Designs unter der Maus, sonst des gewählten
		Design preview = hovered != null ? hovered : Design.current();
		int px = gridX + 2 * CARD + 14;
		Design.roundedRect(context, px, gridY, PREVIEW, 174, 0xB0202028, 0xB0101014);
		context.drawCenteredTextWithShadow(textRenderer, Text.literal(preview.label), px + PREVIEW / 2, gridY + 7,
				0xFFFFFFFF);

		ItemStack[] icons = {totem, Items.END_CRYSTAL.getDefaultStack(),
				Items.ENCHANTED_GOLDEN_APPLE.getDefaultStack(), Items.OBSIDIAN.getDefaultStack()};
		String[] counts = {"12x", "64x", "26x", "128x"};
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(px + 11, gridY + 24);
		context.getMatrices().scale(1.5f, 1.5f);
		for (int i = 0; i < icons.length; i++) {
			preview.draw(context, textRenderer, icons[i], counts[i], false, 0, i * 25, 76);
		}
		context.getMatrices().popMatrix();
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
