package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;

import java.util.Set;

/** Drop-Tweaks: gesperrte Items können nicht weggeworfen werden. */
public final class DropLock {
	private static final String KEY = "lockedItems";

	private DropLock() {}

	public static Set<String> ids() {
		return Settings.getSet(KEY);
	}

	public static boolean isLocked(Item item) {
		return ids().contains(Registries.ITEM.getId(item).toString());
	}

	public static void toggle(Item item) {
		Settings.toggleInSet(KEY, Registries.ITEM.getId(item).toString());
	}

	public static void clear() {
		Settings.clear(KEY);
	}

	/** Zeichnet ein Schloss auf jeden Platz in deinem Inventar mit gesperrtem Item. */
	public static void drawLocks(DrawContext context, HandledScreen<?> screen, int guiX, int guiY) {
		MinecraftClient client = MinecraftClient.getInstance();
		Set<String> locked = ids();
		if (client.player == null || locked.isEmpty()) return;
		for (Slot slot : screen.getScreenHandler().slots) {
			if (slot.inventory != client.player.getInventory() || !slot.hasStack()) continue;
			if (!locked.contains(Registries.ITEM.getId(slot.getStack().getItem()).toString())) continue;
			lock(context, guiX + slot.x + 10, guiY + slot.y - 1);
		}
	}

	/** Kleines Schloss aus einzelnen Rechtecken. */
	public static void lock(DrawContext context, int x, int y) {
		context.fill(x + 1, y, x + 6, y + 1, 0xFF000000);
		context.fill(x, y + 1, x + 7, y + 9, 0xFF000000);
		context.fill(x + 2, y + 1, x + 5, y + 2, 0xFFD0D0D0); // Bügel
		context.fill(x + 1, y + 2, x + 2, y + 4, 0xFFD0D0D0);
		context.fill(x + 5, y + 2, x + 6, y + 4, 0xFFD0D0D0);
		context.fill(x + 1, y + 4, x + 6, y + 8, 0xFFFFC020); // Körper
		context.fill(x + 3, y + 5, x + 4, y + 7, 0xFF503800);
	}
}
