package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.Comparator;

/** Design-Menü: viele kleine Kacheln pro Reihe, Name darüber, Scrollleiste rechts. */
public class DesignScreen extends TileScreen {
	private static final int CARD_WIDTH = 60;
	private static final int CARD_HEIGHT = 26;
	private static final float SCALE = 1.2f;
	private static final int GAP = 6;
	private static final int ROW = CARD_HEIGHT + 15;

	private int winX, winY, winW, winH, top;
	private Design hovered;
	private int scroll = 0;
	private int filter = 0; // 0 = alle, sonst Kategorie
	private int rows = 1;
	private int columns = 4;
	private boolean dragging = false;
	private int grab;

	/** null = Design für alle Kästchen. */
	private final Item target;

	public DesignScreen(Screen parent) {
		this(parent, null);
	}

	public DesignScreen(Screen parent, Item target) {
		super(Settings.t("Design auswählen", "Choose design"), parent);
		this.target = target;
	}

	private Design chosen() {
		return target == null ? Design.current() : Design.forItem(target);
	}

	/** Nur abdunkeln: Weichzeichnen kostet bei großen Listen Leistung. */
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		Glass.applyTheme();
		Glass.backdrop(context, width, height);
	}

	@Override
	protected void init() {
		columns = Math.max(3, Math.min(6, (width - 40) / (CARD_WIDTH + GAP)));
		rows = Math.max(1, Math.min(3, (height - 72) / ROW));
		winW = Math.max(288, columns * (CARD_WIDTH + GAP) + 24);
		winW = Math.min(winW, width - 4);
		winH = 29 + rows * ROW + 28;
		winX = Preview.windowX(width, winW);
		winY = Math.max(2, (height - winH) / 2);
		top = winY + 29;
		list = null;
		scroll = Math.min(scroll, maxScroll());
	}

	private Text filterText() {
		return filter == 0 ? Settings.t("Alle", "All") : Settings.lit(Design.Category.values()[filter - 1].label());
	}

	private Design[] list;

	/** Designs der gewählten Kategorie, Favoriten zuerst (nur bei Änderungen neu sortiert). */
	private Design[] visibleDesigns() {
		if (list == null) {
			list = Arrays.stream(Design.values())
					.filter(d -> filter == 0 || d.category == Design.Category.values()[filter - 1])
					.toArray(Design[]::new);
			Arrays.sort(list, Comparator.comparing((Design d) -> !d.favorite()));
		}
		return list;
	}

	private int totalRows() {
		return (visibleDesigns().length + columns - 1) / columns;
	}

	private int maxScroll() {
		return Math.max(0, totalRows() - rows);
	}

	private int gridX() {
		return winX + (winW - (columns * CARD_WIDTH + (columns - 1) * GAP)) / 2;
	}

	private int barX() {
		return winX + winW - 10;
	}

	private int trackHeight() {
		return rows * ROW - 4;
	}

	private int thumbHeight() {
		return Math.max(16, trackHeight() * rows / Math.max(rows, totalRows()));
	}

	private int thumbY() {
		if (maxScroll() == 0) return top;
		return top + (trackHeight() - thumbHeight()) * scroll / maxScroll();
	}

	@Override
	protected int[] previewWindow() {
		return new int[]{winX, winY, winW, winH};
	}

	@Override
	protected boolean previewForced() {
		return target == null && hovered != null && hovered != Design.current();
	}

	@Override
	protected Design previewDesign() {
		return hovered;
	}

	@Override
	protected void draw(DrawContext context) {
		window(context, winX, winY, winW, winH);
		int travel = trackHeight() - thumbHeight();
		if (dragging && travel > 0) {
			int target = Math.round((mouseY - top - grab) * maxScroll() / (float) travel);
			scroll = Math.max(0, Math.min(maxScroll(), target));
		}

		Design[] designs = visibleDesigns();
		ItemStack totem = Items.TOTEM_OF_UNDYING.getDefaultStack();
		hovered = null;

		for (int i = scroll * columns; i < designs.length && i < (scroll + rows) * columns; i++) {
			Design design = designs[i];
			int x = gridX() + (i % columns) * (CARD_WIDTH + GAP);
			int y = top + (i / columns - scroll) * ROW;
			int cardY = y + 11;
			if (mouseX >= x && mouseX < x + CARD_WIDTH && mouseY >= cardY && mouseY < cardY + CARD_HEIGHT) {
				hovered = design;
			}
			boolean selected = design == chosen();

			centered(context, Settings.lit((design.favorite() ? "§6★ §r" : "") + design.label()), x + CARD_WIDTH / 2, y,
					CARD_WIDTH + 4, selected ? Glass.TEXT : Glass.SILVER);
			if (selected || design == hovered) {
				Glass.outline(context, x - 3, cardY - 3, CARD_WIDTH + 6, CARD_HEIGHT + 6, 6,
						selected ? Glass.ACCENT_LIGHT : Glass.alpha(Glass.TEXT, 0x80));
			}
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(x, cardY);
			context.getMatrices().scale(SCALE, SCALE);
			design.draw(context, textRenderer, totem, "64x", false, 0, 0, (int) (CARD_WIDTH / SCALE));
			context.getMatrices().popMatrix();
		}

		scrollbar(context, barX(), top, trackHeight(), thumbY(), thumbHeight(), dragging);

		int by = winY + winH - 24;
		button(context, winX + 8, by, 80, 18, filterText(), false, () -> {
			filter = (filter + 1) % (Design.Category.values().length + 1);
			scroll = 0;
			list = null;
		});
		if (button(context, winX + winW / 2 - 50, by, 100, 18, Settings.t("Eigenes Design", "Custom design"), false,
				() -> client.setScreen(new DesignerScreen(this)))) {
			tooltip(Settings.t("Eigene Farben mischen. Rechtsklick auf ein Design = Favorit.",
					"Mix your own colors. Right-click a design = favorite."));
		}
		button(context, winX + winW - 88, by, 80, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 1 && hovered != null) {
			Settings.toggleInSet("favoriteDesigns", hovered.name());
			list = null;
			return true;
		}
		if (click.button() == 0) {
			if (over(barX() - 2, top, 9, trackHeight())) {
				boolean onThumb = mouseY >= thumbY() && mouseY < thumbY() + thumbHeight();
				grab = onThumb ? mouseY - thumbY() : thumbHeight() / 2;
				dragging = true;
				return true;
			}
			if (hovered != null) {
				if (target == null) Design.select(hovered);
				else Design.setFor(target, hovered);
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
		return true;
	}
}
