package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Live-Vorschau: dein Inventar mit den Item-Kästchen, so wie du es gerade einstellst. */
public final class Preview {
	public static final int INV_WIDTH = 176;
	public static final int INV_HEIGHT = 166;

	private Preview() {}

	/** So lange bleibt die Vorschau nach einer Änderung sichtbar. */
	private static final long SHOW_MILLIS = 3000;
	private static long visibleUntil = 0;

	/** Wird aufgerufen, wenn sich etwas ändert, das man im Inventar sieht. */
	public static void changed() {
		visibleUntil = System.currentTimeMillis() + SHOW_MILLIS;
	}

	public static boolean recent() {
		return System.currentTimeMillis() < visibleUntil;
	}

	public static int windowX(int screenWidth, int windowWidth) {
		return (screenWidth - windowWidth) / 2;
	}

	/** Rechts neben dem Fenster; ist dort kein Platz, kurz über dem linken Rand. */
	public static void show(DrawContext context, int[] window, int screenWidth, int screenHeight, int mouseX,
			int mouseY) {
		int x = window[0] + window[2] + 4;
		int y = window[1];
		int w = Math.min(200, screenWidth - x - 2);
		int h = window[3];
		if (w < 90) {
			x = 2;
			w = Math.min(130, Math.max(112, window[0] + 108));
			// Liegt die Maus dort, bleibt der Platz frei zum Anklicken
			if (mouseX < x + w && mouseY >= y && mouseY < y + h) return;
			Glass.fill(context, x, y, w, h, 10, Glass.alpha(Glass.MENU, 0xF4));
		}
		draw(context, x, y, w, h, screenHeight);
	}

	public static void draw(DrawContext context, int x, int y, int w, int h, int screenHeight) {
		if (w <= 0) return;
		Glass.window(context, x, y, w, h);
		context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
				Settings.t("Vorschau", "Preview"), x + w / 2, y + 7, Glass.TEXT);

		// Gleiche Regeln wie im echten Inventar
		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		boolean sample = items.isEmpty();
		if (sample) items = new ArrayList<>(List.of(Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.GOLDEN_APPLE));
		MinecraftClient client = MinecraftClient.getInstance();
		Map<Item, Long> counts = new HashMap<>();
		if (sample || client.player == null) {
			for (Item item : items) counts.put(item, 64L);
		} else {
			PlayerInventory inventory = client.player.getInventory();
			for (int i = 0; i < inventory.size(); i++) {
				ItemStack stack = inventory.getStack(i);
				if (!stack.isEmpty()) counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
			}
		}
		if (Feature.HIDE_ZERO.on()) items.removeIf(item -> counts.getOrDefault(item, 0L) == 0);
		boolean boxes = Feature.SHOW_PANEL.on() && Feature.OWN_INVENTORY.on() && !items.isEmpty();

		int areaX = x + 5, areaY = y + 20, areaW = w - 10, areaH = h - 25;
		int panelX = 0, panelY = 0, panelW = 0, panelH = 0;
		SummaryPanel.Layout layout = null;
		if (boxes) {
			layout = SummaryPanel.layout(items, counts, screenHeight);
			panelW = layout.width();
			panelH = layout.height();
			Position.load();
			if (Position.custom) {
				panelX = Position.dx;
				panelY = Position.dy;
			} else if (fit(areaW, areaH, INV_WIDTH + panelW + 6, Math.max(INV_HEIGHT, panelH))
					>= fit(areaW, areaH, Math.max(INV_WIDTH, panelW), INV_HEIGHT + panelH + 6)) {
				panelX = -panelW - 6; // links neben dem Inventar, wie im Spiel
			} else {
				panelY = -panelH - 6; // bei wenig Platz darüber
			}
		}

		// Inventar und Kästchen gemeinsam so verkleinern, dass beides hineinpasst
		int minX = Math.min(0, panelX), minY = Math.min(0, panelY);
		int fullW = Math.max(INV_WIDTH, panelX + panelW) - minX;
		int fullH = Math.max(INV_HEIGHT, panelY + panelH) - minY;
		float scale = fit(areaW, areaH, fullW, fullH);
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(areaX + (areaW - fullW * scale) / 2 - minX * scale,
				areaY + (areaH - fullH * scale) / 2 - minY * scale);
		context.getMatrices().scale(scale, scale);
		inventory(context, 0, 0);
		if (boxes) SummaryPanel.draw(context, items, counts, layout, panelX, panelY);
		context.getMatrices().popMatrix();
	}

	private static float fit(int areaW, int areaH, int w, int h) {
		return Math.min(1f, Math.min(areaW / (float) w, areaH / (float) h));
	}

	/** Nachgezeichnetes Inventar mit deinen echten Items und den Schlössern. */
	public static void inventory(DrawContext context, int x, int y) {
		MinecraftClient client = MinecraftClient.getInstance();
		PlayerInventory inventory = client.player == null ? null : client.player.getInventory();
		Glass.fill(context, x, y, INV_WIDTH, INV_HEIGHT, 4, 0xFFC6C6C6);
		for (int i = 0; i < 4; i++) slot(context, x + 8, y + 8 + i * 18, inventory, 39 - i); // Rüstung
		context.fill(x + 26, y + 8, x + 75, y + 78, 0xFF000000); // Spielerfeld
		slot(context, x + 77, y + 62, inventory, 40); // Zweithand
		for (int row = 0; row < 4; row++) {
			int slotY = row == 3 ? y + 142 : y + 84 + row * 18;
			for (int column = 0; column < 9; column++) {
				int index = row == 3 ? column : 9 + row * 9 + column;
				slot(context, x + 8 + column * 18, slotY, inventory, index);
			}
		}
	}

	private static void slot(DrawContext context, int x, int y, PlayerInventory inventory, int index) {
		context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
		if (inventory == null) return;
		ItemStack stack = inventory.getStack(index);
		if (stack.isEmpty()) return;
		context.drawItem(stack, x, y);
		if (DropLock.isLocked(stack.getItem())) DropLock.lock(context, x + 10, y - 1);
	}
}
