package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Das Fenster neben dem Inventar. */
public final class SummaryPanel {
	private static final int BOX_HEIGHT = 22;
	private static final int GAP = 4;

	private SummaryPanel() {}

	public static void render(DrawContext context, HandledScreen<?> screen) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || SummaryConfig.SELECTED.isEmpty()) return;

		// Im eigenen Inventar (E): deine Items. In Kisten/invsee: nur die oberen Slots.
		boolean own = screen instanceof InventoryScreen;
		// Shulkerboxen werden nicht geöffnet bzw. ihr Inhalt nicht gezählt.
		Map<Item, Long> counts = new HashMap<>();
		for (Slot slot : screen.getScreenHandler().slots) {
			if ((slot.inventory == client.player.getInventory()) != own || !slot.hasStack()) continue;
			ItemStack stack = slot.getStack();
			counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
		}

		TextRenderer font = client.textRenderer;
		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		int boxWidth = 76;
		for (Item item : items) {
			long n = counts.getOrDefault(item, 0L);
			boxWidth = Math.max(boxWidth, 36 + font.getWidth(n + "x"));
		}

		// Jedes Item bekommt ein eigenes Kästchen
		HandledScreenAccessor gui = (HandledScreenAccessor) screen;
		int perColumn = Math.max(1, (screen.height - 8 + GAP) / (BOX_HEIGHT + GAP));
		int columns = (items.size() + perColumn - 1) / perColumn;
		int rows = Math.min(items.size(), perColumn);
		int width = columns * (boxWidth + GAP) - GAP;
		int height = rows * (BOX_HEIGHT + GAP) - GAP;

		int x = gui.invsee$getX() + gui.invsee$getBackgroundWidth() + 6;
		if (x + width > screen.width) x = Math.max(0, gui.invsee$getX() - width - 6);
		int y = Math.max(0, Math.min(gui.invsee$getY(), screen.height - height));

		Design design = Design.current();
		for (int i = 0; i < items.size(); i++) {
			int bx = x + (i / perColumn) * (boxWidth + GAP);
			int by = y + (i % perColumn) * (BOX_HEIGHT + GAP);
			long n = counts.getOrDefault(items.get(i), 0L);
			if (design != Design.OHNE) {
				context.fill(bx, by, bx + boxWidth, by + BOX_HEIGHT, design.background);
				context.drawStrokedRectangle(bx, by, boxWidth, BOX_HEIGHT, design.border);
			}
			context.drawItem(items.get(i).getDefaultStack(), bx + 6, by + 3);
			context.drawTextWithShadow(font, n + "x", bx + 30, by + 7, n == 0 ? 0xFF808080 : design.text);
		}
	}
}
