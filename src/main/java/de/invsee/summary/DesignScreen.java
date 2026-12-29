package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.Comparator;

/** Design-Menü: viele kleine Kacheln pro Reihe, Name darüber, Scrollleiste rechts. */
public class DesignScreen extends Screen {
	private static final int CARD_WIDTH = 60;
	private static final int CARD_HEIGHT = 26;
	private static final float SCALE = 1.2f;
	private static final int GAP = 6;
	private static final int ROW = CARD_HEIGHT + 15;
	private static final int TOP = 24;

	private final Screen parent;
	private Design hovered;
	private int scroll = 0;
	private int filter = 0; // 0 = alle, sonst Kategorie
	private int rows = 1;
	private int columns = 4;
	private boolean dragging = false;
	private int grab, lastMouseX, lastMouseY;

	public DesignScreen(Screen parent) {
		super(Settings.t("Design auswählen", "Choose design"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		columns = Math.max(3, Math.min(9, (width - 30) / (CARD_WIDTH + GAP)));
		rows = Math.max(1, (height - TOP - 28) / ROW);
		scroll = Math.min(scroll, maxScroll());
		addDrawableChild(ButtonWidget.builder(filterText(), b -> {
			filter = (filter + 1) % (Design.Category.values().length + 1);
			scroll = 0;
			b.setMessage(filterText());
		}).dimensions(4, 2, 90, 18).build());
		ButtonWidget custom = ButtonWidget.builder(Settings.t("Eigenes Design", "Custom design"),
				b -> client.setScreen(new DesignerScreen(this))).dimensions(width / 2 - 105, height - 24, 100, 20).build();
		custom.setTooltip(Tooltip.of(Settings.t("Eigene Farben mischen. Rechtsklick auf ein Design = Favorit.",
				"Mix your own colors. Right-click a design = favorite.")));
		addDrawableChild(custom);
		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(width / 2 + 5, height - 24, 100, 20).build());
	}

	private Text filterText() {
		return filter == 0 ? Settings.t("Alle", "All") : Text.literal(Design.Category.values()[filter - 1].label());
	}

	/** Designs der gewählten Kategorie, Favoriten zuerst. */
	private Design[] visibleDesigns() {
		Design[] list = Arrays.stream(Design.values())
				.filter(d -> filter == 0 || d.category == Design.Category.values()[filter - 1])
				.toArray(Design[]::new);
		Arrays.sort(list, Comparator.comparing((Design d) -> !d.favorite()));
		return list;
	}

	private int totalRows() {
		return (visibleDesigns().length + columns - 1) / columns;
	}

	private int maxScroll() {
		return Math.max(0, totalRows() - rows);
	}

	private int gridX() {
		return (width - (columns * CARD_WIDTH + (columns - 1) * GAP)) / 2;
	}

	private int barX() {
		return Math.min(width - 8, gridX() + columns * CARD_WIDTH + (columns - 1) * GAP + 6);
	}

	private int trackHeight() {
		return rows * ROW - 4;
	}

	private int thumbHeight() {
		return Math.max(16, trackHeight() * rows / Math.max(rows, totalRows()));
	}

	private int thumbY() {
		if (maxScroll() == 0) return TOP;
		return TOP + (trackHeight() - thumbHeight()) * scroll / maxScroll();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);

		int travel = trackHeight() - thumbHeight();
		if (dragging && travel > 0) {
			int target = Math.round((mouseY - TOP - grab) * maxScroll() / (float) travel);
			scroll = Math.max(0, Math.min(maxScroll(), target));
		}

		Design[] designs = visibleDesigns();
		ItemStack totem = Items.TOTEM_OF_UNDYING.getDefaultStack();
		hovered = null;

		for (int i = scroll * columns; i < designs.length && i < (scroll + rows) * columns; i++) {
			Design design = designs[i];
			int x = gridX() + (i % columns) * (CARD_WIDTH + GAP);
			int y = TOP + (i / columns - scroll) * ROW;
			int cardY = y + 11;
			if (mouseX >= x && mouseX < x + CARD_WIDTH && mouseY >= cardY && mouseY < cardY + CARD_HEIGHT) {
				hovered = design;
			}
			boolean selected = design == Design.current();

			context.drawCenteredTextWithShadow(textRenderer, Text.literal((design.favorite() ? "§6★ §r" : "") + design.label()), x + CARD_WIDTH / 2, y,
					selected ? 0xFF80FF90 : 0xFFFFFFFF);
			if (selected || design == hovered) {
				int color = selected ? 0xFF60E070 : 0x90FFFFFF;
				Design.roundedRect(context, x - 2, cardY - 2, CARD_WIDTH + 4, CARD_HEIGHT + 4, color, color);
			}
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(x, cardY);
			context.getMatrices().scale(SCALE, SCALE);
			design.draw(context, textRenderer, totem, "64x", false, 0, 0, (int) (CARD_WIDTH / SCALE));
			context.getMatrices().popMatrix();
		}

		context.fill(barX(), TOP, barX() + 6, TOP + trackHeight(), 0x80000000);
		context.fill(barX(), thumbY(), barX() + 6, thumbY() + thumbHeight(), dragging ? 0xFFFFFFFF : 0xFFB0B0B0);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 1 && hovered != null) {
			Settings.toggleInSet("favoriteDesigns", hovered.name());
			return true;
		}
		if (click.button() == 0) {
			if (lastMouseX >= barX() - 1 && lastMouseX < barX() + 7
					&& lastMouseY >= TOP && lastMouseY < TOP + trackHeight()) {
				boolean onThumb = lastMouseY >= thumbY() && lastMouseY < thumbY() + thumbHeight();
				grab = onThumb ? lastMouseY - thumbY() : thumbHeight() / 2;
				dragging = true;
				return true;
			}
			if (hovered != null) {
				Design.select(hovered);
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

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
