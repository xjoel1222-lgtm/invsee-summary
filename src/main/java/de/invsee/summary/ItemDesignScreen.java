package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

/** Jedem gezählten Item ein eigenes Kästchen-Design geben. */
public class ItemDesignScreen extends TileScreen {
	private int scroll = 0;
	private int max = 0;
	private long since;

	public ItemDesignScreen(Screen parent) {
		super(Settings.t("Design pro Item", "Design per item"), parent);
	}

	@Override
	protected void init() {
		since = System.currentTimeMillis(); // Karten fliegen bei jedem Öffnen herein
	}

	@Override
	protected void draw(DrawContext context) {
		int w = Math.min(300, width - 12), h = Math.min(240, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);
		text(context, Settings.t("Kästchen anklicken und Design wählen.", "Click a box and pick a design."),
				x + 10, y + 29, w - 20, Glass.MUTED);

		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		int rows = Math.max(1, (h - 70) / 36);
		max = Math.max(0, (items.size() + 1) / 2 - rows);
		scroll = Math.min(scroll, max);
		int column = (w - 22) / 2;
		if (max > 0) {
			int track = rows * 36 - 4;
			dragScrollbar(context, x + w - 7, y + 41, track, Math.max(12, track * rows / (rows + max)), scroll, max,
					v -> scroll = v);
		}
		for (int i = scroll * 2; i < Math.min(items.size(), (scroll + rows) * 2); i++) {
			Item item = items.get(i);
			int bx = x + 8 + (i % 2) * (column + 6), by = y + 41 + (i / 2 - scroll) * 36;
			float in = ease(since + Math.min(12, i - scroll * 2) * 40L);
			context.getMatrices().pushMatrix();
			context.getMatrices().translate((1 - in) * 24, (1 - in) * 8);
			MenuFx.glow(context, bx, by, column, Design.BOX_HEIGHT, animate("i" + i, over(bx, by, column, Design.BOX_HEIGHT)));
			Design.forItem(item).draw(context, textRenderer, item.getDefaultStack(), Design.forItem(item).label(), false,
					bx, by, column);
			if (over(bx, by, column, Design.BOX_HEIGHT)) Glass.outline(context, bx - 1, by - 1, column + 2,
					Design.BOX_HEIGHT + 2, 4, Glass.ACCENT_LIGHT);
			area(bx, by, column, Design.BOX_HEIGHT, () -> client.setScreen(new DesignScreen(this, item)));
			centered(context, Settings.lit(item.getDefaultStack().getName().getString()), bx + column / 2,
					by + Design.BOX_HEIGHT + 3, column, Glass.SILVER);
			context.getMatrices().popMatrix();
		}
		if (items.isEmpty()) {
			text(context, Settings.t("Wähle zuerst unter Items deine Items aus.", "Choose items under Items first."),
					x + 10, y + 44, w - 20, Glass.TEXT);
		}
		button(context, x + 8, y + h - 24, 110, 17, Settings.t("Alle wie Standard", "All default"), false, () -> {
			for (Item item : items) Design.setFor(item, null);
		});
		button(context, x + w - 80, y + h - 24, 72, 17, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
		return true;
	}
}
