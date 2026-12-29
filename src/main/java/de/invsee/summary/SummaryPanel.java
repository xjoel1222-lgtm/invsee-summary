package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Das Fenster neben dem Inventar. */
public final class SummaryPanel {
	private static final int BOX_HEIGHT = Design.BOX_HEIGHT;
	private static final int GAP = 4;

	private SummaryPanel() {}

	/** Zeitpunkt, zu dem das Fenster geöffnet wurde. */
	static long openedAt = 0;

	public static void render(DrawContext context, HandledScreen<?> screen) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || SummaryConfig.SELECTED.isEmpty() || !Feature.SHOW_PANEL.on()) return;

		// Im eigenen Inventar (E): deine Items. In Kisten/invsee: nur die oberen Slots.
		boolean own = screen instanceof InventoryScreen;
		if (own && !Feature.OWN_INVENTORY.on()) return;
		// Shulkerboxen werden nicht geöffnet bzw. ihr Inhalt nicht gezählt.
		Map<Item, Long> counts = new HashMap<>();
		if (own) {
			// Direkt aus dem Inventar lesen: Hotbar, Inventar, Rüstung und Zweithand
			PlayerInventory inventory = client.player.getInventory();
			for (int i = 0; i < inventory.size(); i++) {
				ItemStack stack = inventory.getStack(i);
				if (!stack.isEmpty()) counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
			}
		} else {
			for (Slot slot : screen.getScreenHandler().slots) {
				if (slot.inventory == client.player.getInventory() || !slot.hasStack()) continue;
				ItemStack stack = slot.getStack();
				counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
			}
		}

		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		if (Feature.HIDE_ZERO.on()) items.removeIf(item -> counts.getOrDefault(item, 0L) == 0);
		if (items.isEmpty()) return;

		HandledScreenAccessor gui = (HandledScreenAccessor) screen;
		int guiX = gui.invsee$getX();
		int guiY = gui.invsee$getY();
		Layout layout = layout(items, counts, screen.height);

		// Automatisch links vom Inventar, damit rechts die Trankeffekte frei bleiben
		int left = guiX;
		// Ist das Rezeptbuch offen, rückt das Inventar nach rechts; dann auch am Buch vorbei
		if (own && left > (screen.width - gui.invsee$getBackgroundWidth()) / 2) left -= 150;
		int x = left - layout.width() - 6;
		if (x < 0) x = 2;
		int y = Math.max(0, Math.min(guiY, screen.height - layout.height()));

		Position.load();
		if (Position.custom) { // selbst gewählte Position
			x = Math.max(0, Math.min(guiX + Position.dx, screen.width - layout.width()));
			y = Math.max(0, Math.min(guiY + Position.dy, screen.height - layout.height()));
		}

		float progress = Settings.getBool("animate", true)
				? Math.min(1f, (System.currentTimeMillis() - openedAt) / 220f) : 1f;
		float eased = 1 - (1 - progress) * (1 - progress);
		x -= Math.round((1 - eased) * 14);
		Design.fade = eased;
		draw(context, items, counts, layout, x, y);
		Design.fade = 1f;
	}

	/** Maße der Anzeige; width und height sind bereits mit der Größe verrechnet. */
	public record Layout(int boxWidth, int perColumn, int width, int height, float scale) {}

	public static Layout layout(List<Item> items, Map<Item, Long> counts, int screenHeight) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		int boxWidth = 76;
		for (Item item : items) {
			boxWidth = Math.max(boxWidth, 36 + font.getWidth(Settings.lit(format(item, counts.getOrDefault(item, 0L)))));
		}
		float scale = Settings.scale() / 100f;
		int perColumn = Math.max(1, (int) (((screenHeight - 8) / scale + GAP) / (BOX_HEIGHT + GAP)));
		int columns = (items.size() + perColumn - 1) / perColumn;
		int rows = Math.min(items.size(), perColumn);
		int width = (int) Math.ceil((columns * (boxWidth + GAP) - GAP) * scale);
		int height = (int) Math.ceil((rows * (BOX_HEIGHT + GAP) - GAP) * scale);
		return new Layout(boxWidth, perColumn, width, height, scale);
	}

	/** Zeichnet alle Kästchen ab der Ecke x/y (auch für die Vorschau). */
	public static void draw(DrawContext context, List<Item> items, Map<Item, Long> counts, Layout layout, int x, int y) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		Design design = Design.preview != null ? Design.preview : Design.current();
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y);
		context.getMatrices().scale(layout.scale(), layout.scale());
		for (int i = 0; i < items.size(); i++) {
			long n = counts.getOrDefault(items.get(i), 0L);
			design.draw(context, font, items.get(i).getDefaultStack(), format(items.get(i), n), n == 0,
					(i / layout.perColumn()) * (layout.boxWidth() + GAP),
					(i % layout.perColumn()) * (BOX_HEIGHT + GAP), layout.boxWidth());
		}
		context.getMatrices().popMatrix();
	}

	private static String format(Item item, long n) {
		int max = item.getDefaultStack().getMaxCount();
		if (!Feature.STACKS.on() || max <= 1 || n < max) return n + "x";
		return (n / max) + "s" + (n % max == 0 ? "" : "+" + n % max);
	}
}
