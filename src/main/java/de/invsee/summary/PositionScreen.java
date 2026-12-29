package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Hier zieht man die Kästchen mit der Maus an die gewünschte Stelle. */
public class PositionScreen extends Screen {
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 166;
	private static final int BOX_WIDTH = 76;
	private static final int GAP = 4;

	private final Screen parent;
	private boolean dragging = false;
	private int grabX, grabY, lastMouseX, lastMouseY;
	private int panelX, panelY, panelWidth, panelHeight;

	public PositionScreen(Screen parent) {
		super(Settings.t("Kästchen mit der Maus verschieben", "Drag the boxes with your mouse"));
		this.parent = parent;
	}

	private int guiX() {
		return (width - GUI_WIDTH) / 2;
	}

	private int guiY() {
		return (height - GUI_HEIGHT) / 2;
	}

	@Override
	protected void init() {
		Position.load();
		addDrawableChild(ButtonWidget.builder(Settings.t("Automatisch", "Automatic"), b -> Position.reset())
				.dimensions(width / 2 - 105, height - 24, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(width / 2 + 5, height - 24, 100, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);

		// Platzhalter für das Inventar
		Design.roundedRect(context, guiX(), guiY(), GUI_WIDTH, GUI_HEIGHT, 0xC0505058, 0xC0303038);
		context.drawCenteredTextWithShadow(textRenderer, Settings.t("Inventar", "Inventory"), width / 2, height / 2 - 4,
				0xFFC0C0C0);

		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		if (items.isEmpty()) items = List.of(Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE);
		int perColumn = Math.max(1, (height - 8 + GAP) / (Design.BOX_HEIGHT + GAP));
		int columns = (items.size() + perColumn - 1) / perColumn;
		panelWidth = columns * (BOX_WIDTH + GAP) - GAP;
		panelHeight = Math.min(items.size(), perColumn) * (Design.BOX_HEIGHT + GAP) - GAP;

		if (dragging) {
			panelX = mouseX - grabX;
			panelY = mouseY - grabY;
		} else if (Position.custom) {
			panelX = guiX() + Position.dx;
			panelY = guiY() + Position.dy;
		} else {
			panelX = guiX() - panelWidth - 6;
			panelY = guiY();
		}
		panelX = Math.max(0, Math.min(panelX, width - panelWidth));
		panelY = Math.max(0, Math.min(panelY, height - panelHeight));

		for (int i = 0; i < items.size(); i++) {
			Design.current().draw(context, textRenderer, items.get(i).getDefaultStack(), "64x", false,
					panelX + (i / perColumn) * (BOX_WIDTH + GAP),
					panelY + (i % perColumn) * (Design.BOX_HEIGHT + GAP), BOX_WIDTH);
		}
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		// Buttons haben Vorrang, falls die Kästchen darüber liegen
		if (super.mouseClicked(click, doubled)) return true;
		if (click.button() == 0 && lastMouseX >= panelX && lastMouseX < panelX + panelWidth
				&& lastMouseY >= panelY && lastMouseY < panelY + panelHeight) {
			grabX = lastMouseX - panelX;
			grabY = lastMouseY - panelY;
			dragging = true;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (dragging) {
			dragging = false;
			Position.set(panelX - guiX(), panelY - guiY());
			return true;
		}
		return super.mouseReleased(click);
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
