package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Kurze Einführung in alle Bereiche; überspringbar und jederzeit über "?" erreichbar. */
public class TutorialScreen extends TileScreen {
	private int page = 0;

	public TutorialScreen(Screen parent) {
		super(Settings.t("Tutorial", "Tutorial"), parent);
	}

	/** Jede Seite: Überschrift, dann die Zeilen. */
	private static String[][] pages() {
		String open = InvseeSummaryClient.openKey.getBoundKeyLocalizedText().getString();
		String quick = InvseeSummaryClient.quickKey.getBoundKeyLocalizedText().getString();
		return new String[][]{
				{Settings.s("Willkommen", "Welcome"),
						Settings.s("Mit [" + open + "] öffnest du dieses Menü.", "Press [" + open + "] to open this menu."),
						Settings.s("Links sind die Kategorien, oben die Suche.", "Categories on the left, search on top."),
						Settings.s("Fahr über eine Option, um sie erklärt zu bekommen.", "Hover an option to see what it does."),
						Settings.s("Der Pfeil rechts setzt eine Option zurück.", "The arrow on the right resets an option.")},
				{"Main",
						Settings.s("\"Items wählen\": was gezählt werden soll.", "\"Choose items\": what gets counted."),
						Settings.s("Die Zahlen stehen neben /invsee, Kisten", "The numbers appear next to /invsee, chests"),
						Settings.s("und deinem Inventar.", "and your inventory."),
						Settings.s("Größe und Position stellst du hier ein.", "Size and position are set here.")},
				{"Combat & Visuals",
						Settings.s("Combat: Trefferfarbe und Rüstungsfarben.", "Combat: hit color and armor colors."),
						Settings.s("Visuals: Fadenkreuz-Editor mit Teilen-Code,", "Visuals: crosshair editor with share code,"),
						Settings.s("Item-Designs, Schrift und Textfarbe.", "item designs, font and text color."),
						Settings.s("Eigene Rüstung kannst du verstecken.", "You can hide your own armor.")},
				{"Player",
						Settings.s("Quick InvSee: [" + quick + "] öffnet /invsee.", "Quick InvSee: [" + quick + "] opens /invsee."),
						Settings.s("Mates markierst du mit einer eigenen Taste.", "Mark mates with their own key."),
						Settings.s("Auto Sprint und Drop-Tweaks findest du hier.", "Auto sprint and drop tweaks are here.")},
				{Settings.s("Theme & Einstellungen", "Theme & Settings"),
						Settings.s("Theme: Menü-Designs, Farben und Größe.", "Theme: menu designs, colors and size."),
						Settings.s("Rechtsklick auf ein Design = Favorit.", "Right-click a design = favorite."),
						Settings.s("Einstellungen: \"Mod aktiv\" schaltet alles ab,", "Settings: \"Mod enabled\" turns everything off,"),
						Settings.s("z. B. auf Servern, die das nicht erlauben.", "e.g. on servers that do not allow it."),
						Settings.s("Verbietet ein Server die Mod, entferne die Jar.", "If a server bans the mod, remove the jar.")}};
	}

	@Override
	protected void draw(DrawContext context) {
		String[][] pages = pages();
		int w = 300, h = 160;
		int x = (width - w) / 2, y = Math.max(2, (height - h) / 2);
		window(context, x, y, w, h);
		String[] shown = pages[page];
		text(context, Fonts.heading(shown[0]), x + 14, y + 33, w - 28, Glass.ACCENT_LIGHT);
		for (int i = 1; i < shown.length; i++) {
			text(context, Settings.lit(shown[i]), x + 14, y + 35 + i * 14, w - 28, Glass.TEXT);
		}
		for (int i = 0; i < pages.length; i++) {
			int dotX = x + w / 2 - pages.length * 5 + i * 10;
			context.fill(dotX, y + h - 33, dotX + 6, y + h - 30, i == page ? Glass.ACCENT_LIGHT : Glass.LINE);
		}
		int bottom = y + h - 24;
		boolean last = page == pages.length - 1;
		if (!last) {
			button(context, x + 8, bottom, 80, 17, Settings.lit(Settings.s("Überspringen", "Skip")), false, this::close);
		}
		if (page > 0) {
			button(context, x + w - 152, bottom, 68, 17, Settings.lit(Settings.s("Zurück", "Back")), false, () -> page--);
		}
		button(context, x + w - 80, bottom, 72, 17,
				Settings.lit(last ? Settings.s("Fertig", "Done") : Settings.s("Weiter", "Next")), true, () -> {
					if (last) close();
					else page++;
				});
	}

	@Override
	public void close() {
		Settings.setBool("tutorialDone", true);
		super.close();
	}
}
