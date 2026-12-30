package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Kreativ-artiges Auswahlmenü mit Suchleiste. */
public class ItemSelectScreen extends TileScreen {
	private static final int CELL = 20;

	private int winX, winY, winW, winH;
	private final boolean locking; // true = Drop-Tweaks, false = Zusammenzählen
	/** Einmal vorbereitet, damit beim Zeichnen nichts neu berechnet wird. */
	private record Cell(Item item, String id, ItemStack stack, String name) {}

	private final List<Cell> all = new ArrayList<>();
	private final List<Cell> shown = new ArrayList<>();
	private String query = "";
	private int tab = 0; // 0 = alle, 1 = gewählte, 2 = Favoriten
	private int scroll = 0;
	private int columns, rows, gridX, gridY;
	private Cell hovered;
	private boolean dragging = false;
	private int grab;

	public ItemSelectScreen(Screen parent, boolean locking) {
		super(locking ? Settings.t("Drop-Tweaks: Items sperren", "Drop tweaks: lock items")
				: Settings.t("Items zum Zusammenzählen", "Items to count"), parent);
		this.locking = locking;
	}

	private boolean isChosen(Item item) {
		return locking ? DropLock.isLocked(item) : SummaryConfig.SELECTED.contains(item);
	}

	private void choose(Item item) {
		if (locking) DropLock.toggle(item);
		else SummaryConfig.toggle(item);
	}

	/** Nur abdunkeln: Weichzeichnen kostet bei großen Listen Leistung. */
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		Glass.applyTheme();
		Glass.backdrop(context, width, height);
	}

	@Override
	protected void init() {
		columns = Math.max(9, Math.min(16, (width - 40) / CELL));
		rows = Math.max(1, Math.min(9, (height - 98) / CELL));
		winW = columns * CELL + 24;
		winH = rows * CELL + 92;
		winX = Preview.windowX(width, winW);
		winY = Math.max(2, (height - winH) / 2);
		gridX = winX + 8;
		gridY = winY + 50;

		search(winX + 8, winY + 28, winW - 16, query, text -> {
			query = text;
			scroll = 0;
			refresh();
		});
		refresh();
	}

	private Text tabText() {
		return switch (tab) {
			case 1 -> Settings.t("Ansicht: Gewählt", "View: Selected");
			case 2 -> Settings.t("§6★ Favoriten", "§6★ Favorites");
			default -> Settings.t("Ansicht: Alle", "View: All");
		};
	}

	private void refresh() {
		if (all.isEmpty()) {
			for (Item item : Registries.ITEM) {
				if (item == Items.AIR) continue;
				ItemStack stack = item.getDefaultStack();
				all.add(new Cell(item, Registries.ITEM.getId(item).toString(), stack,
						stack.getName().getString().toLowerCase(Locale.ROOT)));
			}
		}
		String q = query.toLowerCase(Locale.ROOT).trim();
		shown.clear();
		Set<String> favorites = Settings.getSet("favoriteItems");
		for (Cell cell : all) {
			if (tab == 1 && !isChosen(cell.item())) continue;
			if (tab == 2 && !favorites.contains(cell.id())) continue;
			if (cell.name().contains(q) || cell.id().contains(q)) shown.add(cell);
		}
		scroll = Math.max(0, Math.min(scroll, maxScroll()));
	}

	private int maxScroll() {
		return Math.max(0, (shown.size() + columns - 1) / columns - rows);
	}

	@Override
	protected int[] previewWindow() {
		return new int[]{winX, winY, winW, winH};
	}

	@Override
	protected void draw(DrawContext context) {
		window(context, winX, winY, winW, winH);
		Glass.pane(context, winX + 8, winY + 28, winW - 16, 18, 0, false);
		drawScrollbar(context);

		hovered = null;
		int start = scroll * columns;
		Set<String> favorites = Settings.getSet("favoriteItems");
		Set<String> locked = DropLock.ids();
		for (int i = 0; i < columns * rows && start + i < shown.size(); i++) {
			Cell cell = shown.get(start + i);
			int x = gridX + (i % columns) * CELL;
			int y = gridY + (i / columns) * CELL;
			boolean selected = locking ? locked.contains(cell.id()) : SummaryConfig.SELECTED.contains(cell.item());
			boolean over = mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL;

			context.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1,
					selected ? Glass.alpha(Glass.SELECT, 0x90) : over ? Glass.HOVER : Glass.BUTTON);
			if (selected) context.drawStrokedRectangle(x, y, CELL, CELL, Glass.SELECT);
			context.drawItem(cell.stack(), x + 2, y + 2);
			if (favorites.contains(cell.id())) {
				context.fill(x + 1, y + 1, x + 5, y + 5, 0xFFFFC020); // Favoriten-Markierung
			}
			if (locking && selected) DropLock.lock(context, x + 12, y + 1);
			if (over) hovered = cell;
		}

		centered(context, Settings.lit((locking ? DropLock.ids().size() : SummaryConfig.SELECTED.size())
				+ Settings.s(" gewählt · Rechtsklick = Favorit", " selected · right-click = favorite")),
				winX + winW / 2, gridY + rows * CELL + 6, winW - 16, Glass.MUTED);

		int by = winY + winH - 23;
		int third = (winW - 24) / 3;
		button(context, winX + 8, by, third, 18, tabText(), false, () -> {
			tab = (tab + 1) % 3;
			scroll = 0;
			refresh();
		});
		button(context, winX + 12 + third, by, third, 18, Settings.t("Alle abwählen", "Clear all"), false, () -> {
			if (locking) {
				DropLock.clear();
			} else {
				SummaryConfig.SELECTED.clear();
				SummaryConfig.save();
			}
			refresh();
		});
		button(context, winX + 16 + 2 * third, by, third, 18, Settings.t("Fertig", "Done"), false, this::close);
		if (hovered != null) context.drawItemTooltip(textRenderer, hovered.stack(), mouseX, mouseY);
	}

	private int barX() {
		return gridX + columns * CELL + 4;
	}

	private int thumbHeight() {
		int track = rows * CELL;
		return Math.max(16, track * rows / Math.max(rows, rows + maxScroll()));
	}

	private int thumbY() {
		if (maxScroll() == 0) return gridY;
		return gridY + (rows * CELL - thumbHeight()) * scroll / maxScroll();
	}

	private void drawScrollbar(DrawContext context) {
		int travel = rows * CELL - thumbHeight();
		if (dragging && travel > 0) {
			int target = Math.round((mouseY - gridY - grab) * maxScroll() / (float) travel);
			scroll = Math.max(0, Math.min(maxScroll(), target));
		}
		scrollbar(context, barX(), gridY, rows * CELL, thumbY(), thumbHeight(), dragging);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && over(barX() - 2, gridY, 9, rows * CELL)) {
			boolean onThumb = mouseY >= thumbY() && mouseY < thumbY() + thumbHeight();
			grab = onThumb ? mouseY - thumbY() : thumbHeight() / 2;
			dragging = true;
			return true;
		}
		if (click.button() == 1 && hovered != null) {
			Settings.toggleInSet("favoriteItems", hovered.id());
			if (tab == 2) {
				refresh();
				hovered = null;
			}
			return true;
		}
		if (click.button() == 0 && hovered != null) {
			choose(hovered.item());
			if (tab == 1) {
				refresh();
				hovered = null;
			}
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
		return true;
	}
}
