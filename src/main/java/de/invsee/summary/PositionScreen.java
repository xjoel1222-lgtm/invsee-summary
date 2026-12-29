package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Position und Größe einstellen, mit Inventar-Vorschau, die sich sofort mitändert. */
public class PositionScreen extends Screen {
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 166;

	private final Screen parent;
	private boolean dragging = false;
	private int grabX, grabY, lastMouseX, lastMouseY;
	private int panelX, panelY, panelWidth, panelHeight;

	public PositionScreen(Screen parent) {
		super(Settings.t("Ziehen = verschieben, Regler/Mausrad = Größe", "Drag = move, slider/wheel = size"));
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
		int left = width / 2 - 144;
		addDrawableChild(ButtonWidget.builder(Settings.t("Menü-Buttons", "Menu buttons"),
				b -> client.setScreen(new MoveButtonsScreen(this))).dimensions(4, 20, 90, 18).build());
		addDrawableChild(new ColorSlider(left, height - 24, 120, 50, 200, Settings.scale(),
				v -> Settings.s("Größe: ", "Size: ") + v + "%", v -> Settings.setInt("scale", v)));
		addDrawableChild(ButtonWidget.builder(Settings.t("Reset", "Reset"), b -> {
			Position.reset();
			Settings.setInt("scale", 100);
			clearAndInit(); // Regler neu aufbauen
		}).dimensions(left + 124, height - 24, 80, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(left + 208, height - 24, 80, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
		drawInventory(context, guiX(), guiY());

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

	/** Ein nachgezeichnetes Inventar in Originalgröße. */
	private void drawInventory(DrawContext context, int x, int y) {
		Design.roundedRect(context, x, y, GUI_WIDTH, GUI_HEIGHT, 0xFFC6C6C6, 0xFFC6C6C6);
		ItemStack[] sample = {Items.TOTEM_OF_UNDYING.getDefaultStack(), Items.END_CRYSTAL.getDefaultStack(),
				Items.GOLDEN_APPLE.getDefaultStack(), Items.OBSIDIAN.getDefaultStack(),
				Items.ENDER_PEARL.getDefaultStack()};
		ItemStack[] armor = {Items.NETHERITE_HELMET.getDefaultStack(), Items.NETHERITE_CHESTPLATE.getDefaultStack(),
				Items.NETHERITE_LEGGINGS.getDefaultStack(), Items.NETHERITE_BOOTS.getDefaultStack()};
		for (int i = 0; i < 4; i++) slot(context, x + 8, y + 8 + i * 18, armor[i]);
		context.fill(x + 26, y + 8, x + 75, y + 78, 0xFF000000); // Spielerfeld
		for (int row = 0; row < 4; row++) {
			int slotY = row == 3 ? y + 142 : y + 84 + row * 18;
			for (int column = 0; column < 9; column++) {
				int n = row * 9 + column;
				slot(context, x + 8 + column * 18, slotY, n % 3 == 2 ? ItemStack.EMPTY : sample[(n * 7) % sample.length]);
			}
		}
	}

	private void slot(DrawContext context, int x, int y, ItemStack stack) {
		context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
		if (!stack.isEmpty()) context.drawItem(stack, x, y);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		// Regler und Buttons haben Vorrang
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
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		int scale = Settings.scale() + (int) Math.signum(vertical) * 5;
		Settings.setInt("scale", Math.max(50, Math.min(200, scale)));
		clearAndInit();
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
