package de.invsee.summary;

import de.invsee.summary.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/** Das Fenster neben dem Inventar. */
public final class SummaryPanel {
	private static final int BOX_HEIGHT = Design.BOX_HEIGHT;
	private static final int GAP = 4;

	private SummaryPanel() {}

	/** Zeitpunkt, zu dem das Fenster geöffnet wurde. */
	static long openedAt = 0;
	/** Unter dieser Anzahl bekommt ein Kästchen einen roten Strich; 0 = aus. */
	private static int lowLimit = 0;
	/** true, während im Spiel gezeichnet wird (nicht in der Vorschau). */
	private static boolean live = false;
	private static final Map<Item, Long> LAST = new HashMap<>();
	private static final Map<Item, Long> CHANGED = new HashMap<>(); // wann sich die Anzahl geändert hat

	public static void render(DrawContext context, HandledScreen<?> screen) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!Settings.active() || client.player == null || SummaryConfig.SELECTED.isEmpty() || !Feature.SHOW_PANEL.on()) return;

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

		lowLimit = own ? Settings.getInt("lowWarn", 0) : 0;
		live = true;
		draw(context, items, counts, layout, x, y);
		live = false;
		lowLimit = 0;
		if (!own && Feature.SHOW_ENEMY_HEALTH.on()) {
			PlayerEntity target = findViewedPlayer(screen, client);
			if (target != null) drawEnemyHealth(context, client, target, x, y);
		}
		Design.fade = 1f;
	}

	/** Item-Zähler im Spiel, ohne ein Fenster zu öffnen: 0 = aus, 1 = links, 2 = rechts, 3 = oben links. */
	public static void hud(DrawContext context) {
		int place = Settings.getInt("hudCounter", 0);
		MinecraftClient client = MinecraftClient.getInstance();
		// In Kisten und im Inventar gibt es schon die Kästchen daneben
		if (place <= 0 || !Settings.active() || client.player == null || client.currentScreen instanceof HandledScreen<?>
				|| client.inGameHud.getDebugHud().shouldShowDebugHud() // F3 nicht überdecken
				|| SummaryConfig.SELECTED.isEmpty()) return;
		Map<Item, Long> counts = new HashMap<>();
		PlayerInventory inventory = client.player.getInventory();
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (!stack.isEmpty()) counts.merge(stack.getItem(), (long) stack.getCount(), Long::sum);
		}
		List<Item> items = new ArrayList<>(SummaryConfig.SELECTED);
		if (Feature.HIDE_ZERO.on()) items.removeIf(item -> counts.getOrDefault(item, 0L) == 0);
		if (items.isEmpty()) return;

		int width = context.getScaledWindowWidth(), height = context.getScaledWindowHeight();
		// Höchstens 60 % der Höhe, damit Chat und Hotbar frei bleiben
		Layout layout = layout(items, counts, height * 3 / 5);
		int x = place == 2 ? width - layout.width() - 4 : 4;
		int y = place == 3 ? 4 : Math.max(4, (height - layout.height()) / 2);
		lowLimit = Settings.getInt("lowWarn", 0);
		Design.still = Settings.lowPower(); // die Anzeige ist immer zu sehen, also sparsam zeichnen
		draw(context, items, counts, layout, x, y);
		Design.still = false;
		lowLimit = 0;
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
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y);
		context.getMatrices().scale(layout.scale(), layout.scale());
		for (int i = 0; i < items.size(); i++) {
			long n = counts.getOrDefault(items.get(i), 0L);
			Design design = Design.preview != null ? Design.preview : Design.forItem(items.get(i));
			int bx = (i / layout.perColumn()) * (layout.boxWidth() + GAP);
			int by = (i % layout.perColumn()) * (BOX_HEIGHT + GAP);
			float in = 1, bump = 0;
			if (live && Settings.getBool("animate", true)) {
				long now = System.currentTimeMillis();
				// Die Kästchen kommen nacheinander herein
				float t = Math.max(0f, Math.min(1f, (now - openedAt - i * 45L) / 240f));
				in = 1 - (1 - t) * (1 - t);
				// Ändert sich die Anzahl, hüpft das Kästchen kurz
				Long before = LAST.put(items.get(i), n);
				if (before != null && before != n && now - openedAt > 400) CHANGED.put(items.get(i), now);
				float age = (now - CHANGED.getOrDefault(items.get(i), 0L)) / 280f;
				if (age < 1) bump = (float) Math.sin(age * Math.PI) * 0.14f;
			}
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(bx + layout.boxWidth() / 2f - (1 - in) * 22, by + BOX_HEIGHT / 2f);
			context.getMatrices().scale(1 + bump, 1 + bump);
			context.getMatrices().translate(-layout.boxWidth() / 2f, -BOX_HEIGHT / 2f);
			Design.fade = in;
			design.draw(context, font, items.get(i).getDefaultStack(), format(items.get(i), n), n == 0, 0, 0,
					layout.boxWidth());
			if (n < lowLimit) {
				// Der rote Strich blinkt weich
				int red = 0x40 + (int) (0x80 * Math.abs(Math.sin(System.currentTimeMillis() / 240.0)));
				context.fill(0, BOX_HEIGHT - 2, layout.boxWidth(), BOX_HEIGHT, 0xFFFF0000 | red << 8 | red);
			}
			Design.fade = 1f;
			context.getMatrices().popMatrix();
		}
		context.getMatrices().popMatrix();
	}

	/** Findet den Spieler anhand des Namens im Titel des geöffneten InvSee-Fensters. */
	private static PlayerEntity findViewedPlayer(HandledScreen<?> screen, MinecraftClient client) {
		String title = screen.getTitle().getString().toLowerCase(Locale.ROOT);
		PlayerEntity best = null;
		int length = 0;
		for (PlayerEntity player : client.world.getPlayers()) {
			if (player == client.player) continue;
			String name = player.getName().getString().toLowerCase(Locale.ROOT);
			String display = player.getDisplayName().getString().toLowerCase(Locale.ROOT);
			if (!name.isBlank() && name.length() > length && (title.contains(name) || !display.isBlank() && title.contains(display))) {
				best = player;
				length = name.length();
			}
		}
		return best;
	}

	private static void drawEnemyHealth(DrawContext context, MinecraftClient client, PlayerEntity target, int x, int y) {
		float health = Math.max(0, target.getHealth()) / 2.0F;
		float absorption = Math.max(0, target.getAbsorptionAmount()) / 2.0F;
		String label = String.format(Locale.ROOT, "♥ %.1f   + %.1f", health, absorption);
		int width = client.textRenderer.getWidth(label) + 12;
		int badgeY = Math.max(2, y - 16);
		Glass.applyTheme();
		Glass.fill(context, x, badgeY, width, 14, 5, Glass.alpha(Glass.MENU, 0xE5));
		Glass.outline(context, x, badgeY, width, 14, 5, Glass.alpha(Glass.ACCENT, 0xB0));
		context.drawText(client.textRenderer, Text.literal(label), x + 6, badgeY + 3, Glass.TEXT, false);
	}

	private static String format(Item item, long n) {
		int max = item.getDefaultStack().getMaxCount();
		if (!Feature.STACKS.on() || max <= 1 || n < max) return n + "x";
		return (n / max) + "s" + (n % max == 0 ? "" : "+" + n % max);
	}
}
