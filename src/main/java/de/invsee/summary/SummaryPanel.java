package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Das Fenster neben dem Inventar. */
public final class SummaryPanel {
	private static final int ROW = 18;

	private SummaryPanel() {}

	public static void render(DrawContext context, GenericContainerScreen screen) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || SummaryConfig.SELECTED.isEmpty()) return;

		// Nur die oberen Slots (das angesehene Inventar), nicht dein eigenes.
		// Shulkerboxen werden nicht geöffnet bzw. ihr Inhalt nicht gezählt.
		Map<Item, Long> counts = new HashMap<>();
		for (Slot slot : screen.getScreenHandler().slots) {
			if (slot.inventory == client.player.getInventory() || !slot.hasStack()) continue;
			ItemStack stack = slot.getStack();
			counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
		}

		TextRenderer font = client.textRenderer;
		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		long total = 0;
		int column = 40;
		for (Item item : items) {
			long n = counts.getOrDefault(item, 0L);
			total += n;
			column = Math.max(column, 24 + font.getWidth(n + "x"));
		}
		String totalText = "Gesamt: " + total;

		HandledScreenAccessor gui = (HandledScreenAccessor) screen;
		int perColumn = Math.max(1, (screen.height - 40) / ROW);
		int columns = (items.size() + perColumn - 1) / perColumn;
		int rows = Math.min(items.size(), perColumn);
		int width = Math.max(columns * column, font.getWidth(totalText) + 8) + 4;
		int height = rows * ROW + 20;

		int x = gui.invsee$getX() + gui.invsee$getBackgroundWidth() + 4;
		if (x + width > screen.width) x = Math.max(0, gui.invsee$getX() - width - 4);
		int y = Math.max(0, Math.min(gui.invsee$getY(), screen.height - height));

		context.fill(x, y, x + width, y + height, 0xE0101010);
		context.drawStrokedRectangle(x, y, width, height, 0xFF8040C0);

		for (int i = 0; i < items.size(); i++) {
			int ix = x + 4 + (i / perColumn) * column;
			int iy = y + 3 + (i % perColumn) * ROW;
			long n = counts.getOrDefault(items.get(i), 0L);
			context.drawItem(items.get(i).getDefaultStack(), ix, iy);
			context.drawTextWithShadow(font, n + "x", ix + 19, iy + 4, n == 0 ? 0xFF808080 : 0xFFFFFFFF);
		}
		context.drawTextWithShadow(font, totalText, x + 4, y + height - 12, 0xFFFFD040);
	}
}
