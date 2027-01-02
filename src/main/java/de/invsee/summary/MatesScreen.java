package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;
import java.util.Locale;

/** Alle Spieler auf dem Server; ein Klick macht sie zum Mate (oder wieder nicht). */
public class MatesScreen extends TileScreen {
	private int scroll = 0;
	private int max = 0;

	public MatesScreen(Screen parent) {
		super(Settings.t("Mates wählen", "Choose mates"), parent);
	}

	private List<String> names() {
		if (client.player == null) return List.of();
		String self = client.player.getNameForScoreboard();
		return client.player.networkHandler.getCommandSource().getPlayerNames().stream()
				.filter(name -> !name.equals(self) && name.matches("[A-Za-z0-9_.]{1,20}"))
				.sorted(String.CASE_INSENSITIVE_ORDER).toList();
	}

	@Override
	protected void draw(DrawContext context) {
		int w = Math.min(300, width - 12), h = Math.min(240, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);
		text(context, Settings.t("Anklicken = Mate. Mates werden übersprungen.", "Click = mate. Mates are skipped."),
				x + 10, y + 29, w - 20, Glass.MUTED);

		List<String> names = names();
		int rows = Math.max(1, (h - 70) / 18);
		max = Math.max(0, (names.size() + 1) / 2 - rows);
		scroll = Math.min(scroll, max);
		int column = (w - 22) / 2;
		if (max > 0) {
			int track = rows * 18 - 2;
			dragScrollbar(context, x + w - 7, y + 41, track, Math.max(12, track * rows / (rows + max)), scroll, max,
					v -> scroll = v);
		}
		for (int i = scroll * 2; i < Math.min(names.size(), (scroll + rows) * 2); i++) {
			String name = names.get(i);
			String key = name.toLowerCase(Locale.ROOT);
			boolean mate = Settings.getSet("mates").contains(key);
			button(context, x + 8 + (i % 2) * (column + 6), y + 41 + (i / 2 - scroll) * 18, column, 16,
					Settings.lit(name), mate, () -> Settings.toggleInSet("mates", key));
		}
		if (names.isEmpty()) {
			text(context, Settings.t("Keine anderen Spieler online.", "No other players online."),
					x + 10, y + 44, w - 20, Glass.TEXT);
		}
		button(context, x + 8, y + h - 24, 90, 17, Settings.t("Alle entfernen", "Remove all"), false,
				() -> Settings.clear("mates"));
		button(context, x + w - 80, y + h - 24, 72, 17, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
		return true;
	}
}
