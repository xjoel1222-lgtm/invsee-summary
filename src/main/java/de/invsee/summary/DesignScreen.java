package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Design-Menü: links die Gruppen, in der Mitte die Kästchen, rechts eine große Vorschau. */
public class DesignScreen extends TileScreen {
	private static final int SIDE = 78;
	private static final int PANEL = 120;
	private static final int CARD = 66;
	private static final int GAP = 4;
	private static final int ROW = 36;

	/** 0 = alle, 1 = Favoriten, ab 2 die Gruppen; bleibt beim nächsten Öffnen erhalten. */
	private static int filter = 0;

	/** null = Design für alle Kästchen. */
	private final Item target;

	private int winX, winY, winW, winH;
	private int gridX, gridY, gridW, gridH, columns, panel;
	private Design hovered;
	private Design[] list;
	private int scroll = 0;
	private float shownScroll = 0;
	private long since;
	private boolean dragging = false;
	private int grab;

	public DesignScreen(Screen parent) {
		this(parent, null);
	}

	public DesignScreen(Screen parent, Item target) {
		super(target == null ? Settings.t("Design für alle Items", "Design for all items")
				: Settings.lit("Design: " + target.getDefaultStack().getName().getString()), parent);
		this.target = target;
	}

	private Design chosen() {
		return target == null ? Design.current() : Design.forItem(target);
	}

	private void choose(Design design) {
		if (target == null) Design.select(design);
		else Design.setFor(target, design);
	}

	/** Nur abdunkeln: Weichzeichnen kostet bei großen Listen Leistung. */
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		Glass.applyTheme();
		Glass.backdrop(context, width, height);
	}

	@Override
	protected void init() {
		winW = Math.min(450, width - 8);
		winH = Math.min(250, height - 8);
		winX = (width - winW) / 2;
		winY = (height - winH) / 2;
		panel = winW >= 380 ? PANEL : 0; // auf kleinen Bildschirmen ohne große Vorschau
		gridX = winX + SIDE + 16;
		gridY = winY + 29;
		gridW = winW - SIDE - 16 - (panel > 0 ? panel + 12 : 0) - 14;
		gridH = winH - 58;
		columns = Math.max(1, (gridW + GAP) / (CARD + GAP));
		reload();
	}

	/** Liste neu aufbauen und die Karten nochmal hereinfliegen lassen. */
	private void reload() {
		list = null;
		scroll = 0;
		shownScroll = 0;
		since = System.currentTimeMillis();
	}

	private static String filterName(int index) {
		if (index == 0) return Settings.s("Alle", "All");
		if (index == 1) return Settings.s("Favoriten", "Favorites");
		return Design.Category.values()[index - 2].label();
	}

	/** Designs der gewählten Gruppe, Favoriten zuerst. */
	private Design[] visible() {
		if (list == null) {
			list = Arrays.stream(Design.values())
					.filter(d -> filter == 0 || filter == 1 && d.favorite()
							|| filter > 1 && d.category == Design.Category.values()[filter - 2])
					.toArray(Design[]::new);
			Arrays.sort(list, Comparator.comparing((Design d) -> !d.favorite()));
		}
		return list;
	}

	private int totalHeight() {
		return (visible().length + columns - 1) / columns * ROW;
	}

	private int maxScroll() {
		return Math.max(0, totalHeight() - gridH);
	}

	private int thumbHeight() {
		return Math.max(16, gridH * gridH / Math.max(gridH, totalHeight()));
	}

	private int barX() {
		return gridX + gridW + 5;
	}

	@Override
	protected void draw(DrawContext context) {
		window(context, winX, winY, winW, winH);
		sidebar(context);
		grid(context);
		if (panel > 0) preview(context, winX + winW - panel - 8, winY + 29);
		buttons(context);
	}

	private void sidebar(DrawContext context) {
		int count = Design.Category.values().length + 2;
		int step = Math.min(19, gridH / count);
		for (int i = 0; i < count; i++) {
			int index = i;
			// Die Reiter schieben sich nacheinander von links herein
			context.getMatrices().pushMatrix();
			context.getMatrices().translate((ease(since + i * 25L) - 1) * 14, 0f);
			button(context, winX + 8, gridY + i * step, SIDE, step - 2, Settings.lit(filterName(i)), filter == i, () -> {
				filter = index;
				reload();
			});
			context.getMatrices().popMatrix();
		}
		context.fill(winX + SIDE + 11, gridY, winX + SIDE + 12, gridY + gridH, Glass.LINE);
	}

	private void grid(DrawContext context) {
		if (dragging) {
			int travel = gridH - thumbHeight();
			if (travel > 0) scroll = Math.round((mouseY - gridY - grab) * maxScroll() / (float) travel);
		}
		scroll = Math.max(0, Math.min(scroll, maxScroll()));
		shownScroll = glide(shownScroll, scroll);

		Design[] designs = visible();
		ItemStack icon = target == null ? Items.TOTEM_OF_UNDYING.getDefaultStack() : target.getDefaultStack();
		Design current = chosen();
		int left = gridX + (gridW - (columns * CARD + (columns - 1) * GAP)) / 2;
		boolean inside = over(gridX - 2, gridY, gridW + 4, gridH);
		hovered = null;

		context.enableScissor(gridX - 3, gridY, gridX + gridW + 3, gridY + gridH);
		for (int i = 0; i < designs.length; i++) {
			Design design = designs[i];
			int x = left + i % columns * (CARD + GAP);
			int y = gridY + 2 + i / columns * ROW - Math.round(shownScroll);
			if (y + ROW < gridY || y > gridY + gridH) continue;
			boolean over = inside && over(x, y, CARD, ROW - 3);
			if (over) hovered = design;
			float glow = animate("d" + design.name(), over);
			// Beim Öffnen fliegen die Karten nacheinander herein, unter der Maus heben sie sich an
			float in = ease(since + Math.min(20, i) * 22L);
			context.getMatrices().pushMatrix();
			context.getMatrices().translate((1 - in) * 24, (1 - in) * 8 - glow * 2);
			if (design == current || over) {
				Glass.outline(context, x - 2, y - 2, CARD + 4, Design.BOX_HEIGHT + 4, 5,
						design == current ? Glass.ACCENT_LIGHT : Glass.alpha(Glass.TEXT, 0x90));
			}
			MenuFx.glow(context, x, y, CARD, Design.BOX_HEIGHT, glow);
			design.draw(context, textRenderer, icon, "64x", false, x, y, CARD);
			if (design.favorite()) text(context, Settings.lit("★"), x + CARD - 8, y + 1, 8, 0xFFFFC62E);
			centered(context, Settings.lit((design == current ? "✔ " : "") + design.label()), x + CARD / 2,
					y + Design.BOX_HEIGHT + 3, CARD, design == current ? Glass.TEXT : Glass.SILVER);
			context.getMatrices().popMatrix();
		}
		context.disableScissor();

		if (designs.length == 0) {
			text(context, Settings.t("Rechtsklick = Favorit.", "Right-click = favorite."), gridX, gridY + 6, gridW,
					Glass.MUTED);
		}
		if (maxScroll() > 0) {
			int thumbY = gridY + (gridH - thumbHeight()) * scroll / maxScroll();
			scrollbar(context, barX(), gridY, gridH, thumbY, thumbHeight(), dragging);
		}
	}

	/** Das Design unter der Maus (sonst das gewählte) groß und auf mehreren Items. */
	private void preview(DrawContext context, int x, int y) {
		Design shown = hovered != null ? hovered : chosen();
		Glass.pane(context, x, y, panel, gridH, 0, false);

		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x + 6, y + 8);
		context.getMatrices().scale(1.8f, 1.8f);
		shown.draw(context, textRenderer,
				target == null ? Items.TOTEM_OF_UNDYING.getDefaultStack() : target.getDefaultStack(), "64x", false,
				0, 0, (int) ((panel - 12) / 1.8f));
		context.getMatrices().popMatrix();

		centered(context, Fonts.heading(shown.label()), x + panel / 2, y + 53, panel - 8, Glass.TEXT);
		centered(context, Settings.lit(shown.category.label()), x + panel / 2, y + 65, panel - 8, Glass.MUTED);

		// So sieht es mit deinen Items aus, solange noch Platz ist
		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		if (target != null) items = List.of(target);
		if (items.isEmpty()) items = List.of(Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE);
		int row = y + 78;
		for (int i = 0; i < items.size() && row + Design.BOX_HEIGHT <= y + gridH - 24; i++) {
			shown.draw(context, textRenderer, items.get(i).getDefaultStack(), (i + 2) * 8 + "x", false, x + 12, row,
					panel - 24);
			row += Design.BOX_HEIGHT + 3;
		}

		Design current = chosen();
		button(context, x + 6, y + gridH - 20, panel - 12, 15, Settings.lit(current.favorite()
				? Settings.s("★ Favorit entfernen", "★ Remove favorite")
				: Settings.s("★ Als Favorit", "★ Favorite")), current.favorite(), () -> {
					Settings.toggleInSet("favoriteDesigns", current.name());
					list = null;
				});
	}

	private void buttons(DrawContext context) {
		int y = winY + winH - 23;
		int w = (winW - 16 - 8) / 3;
		if (button(context, winX + 8, y, w, 17, Settings.t("Eigenes Design", "Custom design"), false,
				() -> client.setScreen(new DesignerScreen(this)))) {
			tooltip(Settings.t("Eigene Farben mischen.", "Mix your own colors."));
		}
		if (target == null) {
			button(context, winX + 12 + w, y, w, 17, Settings.t("Zufall", "Random"), false, () -> {
				Design[] all = Design.values();
				Design pick;
				do {
					pick = all[(int) (Math.random() * all.length)];
				} while (pick == Design.EIGENES || pick == Design.current());
				Design.select(pick);
			});
		} else {
			if (button(context, winX + 12 + w, y, w, 17, Settings.t("Wie alle anderen", "Same as others"), false,
					() -> Design.setFor(target, null))) {
				tooltip(Settings.t("Entfernt das eigene Design dieses Items.", "Removes this item's own design."));
			}
		}
		button(context, winX + 16 + 2 * w, y, w, 17, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 1 && hovered != null) {
			Settings.toggleInSet("favoriteDesigns", hovered.name());
			list = null;
			return true;
		}
		if (click.button() == 0) {
			if (maxScroll() > 0 && over(barX() - 3, gridY, 10, gridH)) {
				int thumbY = gridY + (gridH - thumbHeight()) * scroll / maxScroll();
				grab = mouseY >= thumbY && mouseY < thumbY + thumbHeight() ? mouseY - thumbY : thumbHeight() / 2;
				dragging = true;
				return true;
			}
			if (hovered != null) {
				MenuFx.click(mouseX, mouseY);
				choose(hovered);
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
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical) * ROW));
		return true;
	}
}
