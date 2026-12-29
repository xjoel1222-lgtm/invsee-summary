package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Position und Größe einstellen, mit Inventar-Vorschau, die sich sofort mitändert. */
public class PositionScreen extends TileScreen {
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 166;

	private boolean dragging = false;
	private int grabX, grabY;
	private int panelX, panelY, panelWidth, panelHeight;

	public PositionScreen(Screen parent) {
		super(Settings.t("Ziehen = verschieben, Regler/Mausrad = Größe", "Drag = move, slider/wheel = size"), parent);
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
	}

	private void controls(DrawContext context) {
		int barW = Math.min(330, width - 4);
		int left = (width - barW) / 2;
		int by = height - 28;
		Glass.window(context, left, 2, barW, 20);
		centered(context, Settings.lit(title.getString()), width / 2, 8, barW - 44, Glass.TEXT);
		closeButton(context, left + barW - 18, 4);
		Glass.window(context, left, by - 2, barW, 28);
		text(context, Settings.lit(Settings.s("Größe: ", "Size: ") + Settings.scale() + "%"), left + 8, by + 8, 58,
				Glass.SILVER);
		slider(context, "scale", left + 72, by + 7, barW - 250, 50, 200, Settings.scale(),
				v -> Settings.setInt("scale", v));
		button(context, left + barW - 170, by + 3, 76, 18, Settings.t("Menü-Buttons", "Menu buttons"), false,
				() -> client.setScreen(new MoveButtonsScreen(this)));
		button(context, left + barW - 90, by + 3, 40, 18, Settings.t("Reset", "Reset"), false, () -> {
			Position.reset();
			Settings.setInt("scale", 100);
		});
		button(context, left + barW - 46, by + 3, 40, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	protected void draw(DrawContext context) {
		controls(context);
		Preview.inventory(context, guiX(), guiY());

		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		if (items.isEmpty()) items = List.of(Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE);
		Map<Item, Long> counts = new HashMap<>();
		for (Item item : items) counts.put(item, 64L);

		SummaryPanel.Layout layout = SummaryPanel.layout(items, counts, height);
		panelWidth = layout.width();
		panelHeight = layout.height();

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
		SummaryPanel.draw(context, items, counts, layout, panelX, panelY);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		// Regler und Buttons haben Vorrang
		if (super.mouseClicked(click, doubled)) return true;
		if (click.button() == 0 && over(panelX, panelY, panelWidth, panelHeight)) {
			grabX = mouseX - panelX;
			grabY = mouseY - panelY;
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
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		int scale = Settings.scale() + (int) Math.signum(vertical) * 5;
		Settings.setInt("scale", Math.max(50, Math.min(200, scale)));
		return true;
	}
}
