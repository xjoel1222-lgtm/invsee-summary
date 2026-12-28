package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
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

/** Kreativ-artiges Auswahlmenü mit Suchleiste. */
public class ItemSelectScreen extends Screen {
	private static final int CELL = 20;

	private final HandledScreen<?> parent;
	private final List<Item> shown = new ArrayList<>();
	private String query = "";
	private boolean onlySelected = false;
	private int scroll = 0;
	private int columns, rows, gridX, gridY;
	private Item hovered;
	private ButtonWidget keyButton;
	private boolean waitingForKey = false;

	public ItemSelectScreen(HandledScreen<?> parent) {
		super(Text.literal("Items zum Zusammenzählen"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		columns = Math.max(1, Math.min(16, (width - 40) / CELL));
		rows = Math.max(1, (height - 90) / CELL);
		gridX = (width - columns * CELL) / 2;
		gridY = 48;

		TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 - 100, 22, 200, 18, Text.literal("Suche"));
		search.setText(query);
		search.setPlaceholder(Text.literal("Suchen..."));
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
			b.setMessage(Text.literal("Taste drücken"));
			setFocused(null);
		}).dimensions(4, 2, 80, 18).build());

		addDrawableChild(ButtonWidget.builder(designText(), b -> {
			Design.next();
			b.setMessage(designText());
		}).dimensions(width - 84, 2, 80, 18).build());

		int by = height - 28;
		addDrawableChild(ButtonWidget.builder(filterText(), b -> {
			onlySelected = !onlySelected;
			b.setMessage(filterText());
			scroll = 0;
			refresh();
		}).dimensions(width / 2 - 155, by, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Alle abwählen"), b -> {
			SummaryConfig.SELECTED.clear();
			SummaryConfig.save();
			refresh();
		}).dimensions(width / 2 - 50, by, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
				.dimensions(width / 2 + 55, by, 100, 20).build());

		refresh();
	}

	private Text filterText() {
		return Text.literal(onlySelected ? "Alle anzeigen" : "Nur gewählte");
	}

	private Text designText() {
		return Text.literal("Design: " + Design.current().label);
	}

	private Text keyText() {
		return Text.literal("Taste: ").append(InvseeSummaryClient.openKey.getBoundKeyLocalizedText());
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
		for (Item item : Registries.ITEM) {
			if (item == Items.AIR) continue;
			if (onlySelected && !SummaryConfig.SELECTED.contains(item)) continue;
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

		hovered = null;
		int start = scroll * columns;
		for (int i = 0; i < columns * rows && start + i < shown.size(); i++) {
			Item item = shown.get(start + i);
			int x = gridX + (i % columns) * CELL;
			int y = gridY + (i / columns) * CELL;
			boolean selected = SummaryConfig.SELECTED.contains(item);
			boolean over = mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL;

			context.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1,
					selected ? 0xFF2E7D32 : over ? 0x80FFFFFF : 0x60000000);
			context.drawItem(item.getDefaultStack(), x + 2, y + 2);
			if (over) hovered = item;
		}

		context.drawCenteredTextWithShadow(textRenderer,
				Text.literal(SummaryConfig.SELECTED.size() + " ausgewählt"), width / 2, height - 40, 0xFFA0A0A0);
		if (hovered != null) context.drawItemTooltip(textRenderer, hovered.getDefaultStack(), mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && hovered != null) {
			SummaryConfig.toggle(hovered);
			if (onlySelected) {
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
		// Zurück ins Invsee-Fenster, falls es serverseitig noch offen ist
		boolean stillOpen = parent != null && client.player != null
				&& client.player.currentScreenHandler == parent.getScreenHandler();
		client.setScreen(stillOpen ? parent : null);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
