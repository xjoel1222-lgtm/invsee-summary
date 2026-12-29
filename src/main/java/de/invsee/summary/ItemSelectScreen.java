package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Kreativ-artiges Auswahlmenü mit Suchleiste. */
public class ItemSelectScreen extends Screen {
	private static final int CELL = 20;

	private final Screen parent;
	private final List<Item> shown = new ArrayList<>();
	private String query = "";
	private int tab = 0; // 0 = alle, 1 = gewählte, 2 = Favoriten
	private int scroll = 0;
	private int columns, rows, gridX, gridY;
	private Item hovered;
	private ButtonWidget keyButton;
	private boolean waitingForKey = false;
	private boolean dragging = false;
	private int grab;
	private int lastMouseX, lastMouseY;

	public ItemSelectScreen(Screen parent) {
		super(Settings.t("Items zum Zusammenzählen", "Items to count"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		columns = Math.max(1, Math.min(16, (width - 180) / CELL));
		rows = Math.max(1, (height - 90) / CELL);
		gridX = (width - columns * CELL) / 2;
		gridY = 48;

		int searchX = Math.max(90, width / 2 - 100);
		TextFieldWidget search = new TextFieldWidget(textRenderer, searchX, 22, width - 2 * searchX, 18, Settings.t("Suche", "Search"));
		search.setText(query);
		search.setPlaceholder(Settings.t("Suchen...", "Search..."));
		search.setChangedListener(text -> {
			query = text;
			scroll = 0;
			refresh();
		});
		addDrawableChild(search);
		setInitialFocus(search);

		waitingForKey = false;
		keyButton = addDrawableChild(ButtonWidget.builder(keyText(), b -> {
			waitingForKey = true;
			b.setMessage(Settings.t("Taste drücken", "Press a key"));
			setFocused(null);
		}).dimensions(4, 2, 80, 18).build());

		menuButton(22, Settings.t("Designs", "Designs"), Settings.t("Aussehen der Kästchen wählen.", "Pick how the boxes look."),
				new DesignScreen(this));
		menuButton(42, Settings.t("Pos. & Größe", "Pos. & Size"), Settings.t("Kästchen verschieben und Größe ändern.", "Move and resize the boxes."),
				new PositionScreen(this));
		menuButton(62, Settings.t("Funktionen", "Features"), Settings.t("Weitere Einstellungen.", "More settings."),
				new FeatureScreen(this));
		keyButton.setTooltip(Tooltip.of(Settings.t("Taste zum Öffnen dieses Menüs.", "Key that opens this menu.")));

		int by = height - 28;
		addDrawableChild(ButtonWidget.builder(tabText(), b -> {
			tab = (tab + 1) % 3;
			b.setMessage(tabText());
			scroll = 0;
			refresh();
		}).dimensions(width / 2 - 155, by, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Alle abwählen", "Clear all"), b -> {
			SummaryConfig.SELECTED.clear();
			SummaryConfig.save();
			refresh();
		}).dimensions(width / 2 - 50, by, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(width / 2 + 55, by, 100, 20).build());

		refresh();
	}

	private Text tabText() {
		return switch (tab) {
			case 1 -> Settings.t("Ansicht: Gewählt", "View: Selected");
			case 2 -> Settings.t("§6★ Favoriten", "§6★ Favorites");
			default -> Settings.t("Ansicht: Alle", "View: All");
		};
	}

	private void menuButton(int y, Text label, Text help, Screen target) {
		ButtonWidget button = ButtonWidget.builder(label, b -> client.setScreen(target)).dimensions(4, y, 80, 18).build();
		button.setTooltip(Tooltip.of(help));
		addDrawableChild(button);
	}

	private Text keyText() {
		return Text.literal(Settings.s("Taste: ", "Key: ")).append(InvseeSummaryClient.openKey.getBoundKeyLocalizedText());
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (!waitingForKey) return super.keyPressed(input);
		if (!input.isEscape()) { // Esc bricht ab
			InvseeSummaryClient.openKey.setBoundKey(InputUtil.fromKeyCode(input));
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
		waitingForKey = false;
		keyButton.setMessage(keyText());
		setFocused(null);
		return true;
	}

	private void refresh() {
		String q = query.toLowerCase(Locale.ROOT).trim();
		shown.clear();
		Set<String> favorites = Settings.getSet("favoriteItems");
		for (Item item : Registries.ITEM) {
			if (item == Items.AIR) continue;
			if (tab == 1 && !SummaryConfig.SELECTED.contains(item)) continue;
			if (tab == 2 && !favorites.contains(Registries.ITEM.getId(item).toString())) continue;
			String name = item.getDefaultStack().getName().getString().toLowerCase(Locale.ROOT);
			if (name.contains(q) || Registries.ITEM.getId(item).toString().contains(q)) shown.add(item);
		}
		scroll = Math.max(0, Math.min(scroll, maxScroll()));
	}

	private int maxScroll() {
		return Math.max(0, (shown.size() + columns - 1) / columns - rows);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);

		lastMouseX = mouseX;
		lastMouseY = mouseY;
		drawScrollbar(context, mouseY);

		hovered = null;
		int start = scroll * columns;
		Set<String> favorites = Settings.getSet("favoriteItems");
		for (int i = 0; i < columns * rows && start + i < shown.size(); i++) {
			Item item = shown.get(start + i);
			int x = gridX + (i % columns) * CELL;
			int y = gridY + (i / columns) * CELL;
			boolean selected = SummaryConfig.SELECTED.contains(item);
			boolean over = mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL;

			context.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1,
					selected ? 0xFF2E7D32 : over ? 0x80FFFFFF : 0x60000000);
			context.drawItem(item.getDefaultStack(), x + 2, y + 2);
			if (favorites.contains(Registries.ITEM.getId(item).toString())) {
				context.fill(x + 1, y + 1, x + 5, y + 5, 0xFFFFC020); // Favoriten-Markierung
			}
			if (over) hovered = item;
		}

		context.drawCenteredTextWithShadow(textRenderer,
				Text.literal(SummaryConfig.SELECTED.size()
						+ Settings.s(" gewählt · Rechtsklick = Favorit", " selected · right-click = favorite")), width / 2, height - 40, 0xFFA0A0A0);
		if (hovered != null) context.drawItemTooltip(textRenderer, hovered.getDefaultStack(), mouseX, mouseY);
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

	private void drawScrollbar(DrawContext context, int mouseY) {
		int travel = rows * CELL - thumbHeight();
		if (dragging && travel > 0) {
			int target = Math.round((mouseY - gridY - grab) * maxScroll() / (float) travel);
			scroll = Math.max(0, Math.min(maxScroll(), target));
		}
		int x = barX();
		context.fill(x, gridY, x + 6, gridY + rows * CELL, 0x80000000);
		context.fill(x, thumbY(), x + 6, thumbY() + thumbHeight(), dragging ? 0xFFFFFFFF : 0xFFB0B0B0);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && lastMouseX >= barX() - 1 && lastMouseX < barX() + 7
				&& lastMouseY >= gridY && lastMouseY < gridY + rows * CELL) {
			boolean onThumb = lastMouseY >= thumbY() && lastMouseY < thumbY() + thumbHeight();
			grab = onThumb ? lastMouseY - thumbY() : thumbHeight() / 2;
			dragging = true;
			return true;
		}
		if (click.button() == 1 && hovered != null) {
			Settings.toggleInSet("favoriteItems", Registries.ITEM.getId(hovered).toString());
			if (tab == 2) {
				refresh();
				hovered = null;
			}
			return true;
		}
		if (click.button() == 0 && hovered != null) {
			SummaryConfig.toggle(hovered);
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
