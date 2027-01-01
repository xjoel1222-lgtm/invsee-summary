package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;

import java.util.List;

/** Einführung in alle Bereiche: Kapitel links, Text rechts, "Zeig mir" springt zur passenden Seite. */
public class TutorialScreen extends TileScreen {
	/** Ein Kapitel; 'category' ist die Seite im Menü, -1 = keine. */
	private record Page(String name, int category, int tab, List<String> lines) {}

	private static final int LIST = 96;
	private int page = 0;
	private int scroll = 0;
	private int max = 0;

	public TutorialScreen(Screen parent) {
		super(Settings.t("Tutorial", "Tutorial"), parent);
	}

	private static String key(KeyBinding binding) {
		return binding.isUnbound() ? Settings.s("noch keine Taste", "no key yet")
				: binding.getBoundKeyLocalizedText().getString();
	}

	private static List<Page> pages() {
		String open = key(InvseeSummaryClient.openKey);
		String quick = key(InvseeSummaryClient.quickKey);
		String mate = key(InvseeSummaryClient.mateKey);
		String toggle = key(InvseeSummaryClient.toggleKey);
		return List.of(
				new Page(Settings.s("Start", "Start"), -1, 0, List.of(
						Settings.s("Dieses Menü öffnest du mit der Taste: " + open + ".", "Open this menu with: " + open + "."),
						Settings.s("Links wählst du eine Kategorie, oben rechts kannst du nach Optionen suchen.",
								"Pick a category on the left, search for options at the top right."),
						Settings.s("Fährst du mit der Maus über eine Option, wird sie erklärt.",
								"Hover over an option to see what it does."),
						Settings.s("Der Pfeil rechts neben einer Option setzt sie zurück.",
								"The arrow next to an option resets it."))),
				new Page(Settings.s("Item-Anzeige", "Item display"), 0, 0, List.of(
						Settings.s("Unter Items wählst du bei \"Items wählen\", was gezählt werden soll.",
								"In Items, use \"Choose items\" to pick what gets counted."),
						Settings.s("Die Anzahl steht dann neben dem InvSee, neben Kisten und neben deinem Inventar.",
								"The counts appear next to InvSee, chests and your inventory."),
						Settings.s("Mit \"Anzeige-Größe\" und \"Verschieben\" passt du die Kästchen an.",
								"Use \"Display size\" and \"Move\" to adjust the boxes."),
						Settings.s("Die Wenig-Warnung zeigt dir mit einem roten Strich, was dir ausgeht.",
								"The low warning marks items you are running out of."))),
				new Page(Settings.s("Kampf", "Combat"), 1, 0, List.of(
						Settings.s("Trefferfarbe: Getroffene blinken in deiner Farbe statt in Rot.",
								"Hit color: hit entities flash in your color instead of red."),
						Settings.s("Turtle-Gegner werden blau, Gapple-Gegner gold. Mates werden nicht gefärbt.",
								"Turtle enemies turn blue, gapple enemies gold. Mates are not colored."),
						Settings.s("Herzen im InvSee: Du siehst die Leben des Spielers, dessen Inventar offen ist.",
								"Hearts in InvSee: see the health of the player you are viewing."),
						Settings.s("Die Rüstungs-Warnung meldet sich, bevor ein Teil kaputtgeht.",
								"The armor warning tells you before a piece breaks."))),
				new Page(Settings.s("Anzeige", "Visuals"), 2, 0, List.of(
						Settings.s("Im Fadenkreuz-Editor baust du dein eigenes Fadenkreuz und teilst es als Code.",
								"Build your own crosshair in the editor and share it as a code."),
						Settings.s("Designs, Schrift und Zahlenfarbe findest du unter Items, Reiter Kästchen.",
								"Box designs, font and number color are under Items, Boxes."),
						Settings.s("Deine eigene Rüstung kannst du ausblenden, um deinen Skin zu sehen.",
								"Hide your own armor to see your skin."))),
				new Page("Quick InvSee", 3, 0, List.of(
						Settings.s("Deine Taste dafür: " + quick + ". Der Server muss dir /invsee erlauben.",
								"Your key: " + quick + ". The server has to allow /invsee for you."),
						Settings.s("Bei \"Wen ansehen?\" legst du fest, welches Inventar sich öffnet.",
								"\"Whom to view?\" decides which inventory opens."),
						Settings.s("Drückst du die Taste im offenen InvSee erneut, kommt der nächste Spieler.",
								"Press the key again inside the InvSee for the next player."),
						Settings.s("Mates werden übersprungen. Zum Markieren: " + mate + ".",
								"Mates are skipped. Key to mark one: " + mate + "."))),
				new Page(Settings.s("Sprint & Drops", "Sprint & drops"), 3, 3, List.of(
						Settings.s("Auto Sprint: Du sprintest automatisch, sobald du vorwärts läufst.",
								"Auto sprint: you sprint automatically when walking forward."),
						Settings.s("Drop-Tweaks: Gesperrte Items kannst du nicht aus Versehen wegwerfen.",
								"Drop tweaks: locked items cannot be dropped by accident."))),
				new Page("Freecam", 3, 2, List.of(
						Settings.s("Lege unter Spieler eine Freecam-Taste fest. Deine Figur bleibt stehen, nur die Kamera fliegt.",
								"Set a freecam key under Player. Your player stays put, only the camera flies."),
						Settings.s("Auf Servern musst du \"Hier erlaubt\" einschalten. Mach das nur, wenn die Regeln es erlauben.",
								"On servers, turn on \"Allowed here\". Only do this if the rules allow it."),
						Settings.s("Bei Schaden springt die Kamera sofort zurück.", "Taking damage brings the camera back at once."))),
				new Page(Settings.s("Menü-Look", "Theme"), ButtonLayout.THEME, 0, List.of(
						Settings.s("Hier änderst du das Aussehen dieses Menüs: Designs, Farben und Größe.",
								"Change the look of this menu: designs, colors and size."),
						Settings.s("Mit einem Rechtsklick merkst du dir ein Design als Favorit.",
								"Right-click a design to mark it as a favorite."))),
				new Page(Settings.s("Sicherheit", "Safety"), 4, 0, List.of(
						Settings.s("\"Mod aktiv\" schaltet alle Funktionen ab. Taste dafür: " + toggle + ".",
								"\"Mod enabled\" turns all features off. Key for it: " + toggle + "."),
						Settings.s("Verbietet ein Server die Mod ganz, entferne die Jar aus dem mods-Ordner.",
								"If a server bans the mod, remove the jar from the mods folder."),
						Settings.s("Gibt es ein Update, erscheint unten links ein gelber Knopf.",
								"When there is an update, a yellow button appears at the bottom left."))));
	}

	@Override
	protected void draw(DrawContext context) {
		List<Page> pages = pages();
		int w = Math.min(420, width - 12), h = Math.min(240, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);

		// Kapitelliste, so hoch wie der Platz reicht
		int step = Math.min(18, (h - 58) / pages.size());
		for (int i = 0; i < pages.size(); i++) {
			int index = i;
			button(context, x + 8, y + 29 + i * step, LIST, step - 2, Settings.lit(pages.get(i).name()), i == page,
					() -> show(index));
		}
		context.fill(x + LIST + 14, y + 29, x + LIST + 15, y + h - 30, Glass.LINE);

		Page shown = pages.get(page);
		int left = x + LIST + 22, textWidth = w - LIST - 36, room = h - 80;
		text(context, Fonts.heading(shown.name()), left, y + 31, textWidth - 30, Glass.ACCENT_LIGHT);
		text(context, Settings.lit((page + 1) + "/" + pages.size()), x + w - 32, y + 31, 24, Glass.MUTED);
		int total = paragraphs(context, shown.lines(), left, y + 47, textWidth, room, scroll);
		max = Math.max(0, total - room);
		scroll = Math.min(scroll, max);
		if (max > 0) {
			int thumb = Math.max(16, room * room / total);
			scrollbar(context, x + w - 10, y + 47, room, y + 47 + (room - thumb) * scroll / max, thumb, false);
		}

		int bottom = y + h - 24;
		boolean last = page == pages.size() - 1;
		button(context, x + 8, bottom, LIST, 17,
				Settings.lit(last ? Settings.s("Schließen", "Close") : Settings.s("Überspringen", "Skip")), false, this::close);
		if (shown.category() >= 0) {
			if (button(context, left, bottom, 62, 17, Settings.lit(Settings.s("Zeig mir", "Show me")), false, () -> {
				MainMenuScreen.show(shown.category(), shown.tab());
				close();
			})) {
				tooltip(Settings.t("Öffnet die passende Seite im Menü.", "Opens the matching page in the menu."));
			}
		}
		if (page > 0) {
			button(context, x + w - 134, bottom, 60, 17, Settings.lit(Settings.s("Zurück", "Back")), false,
					() -> show(page - 1));
		}
		button(context, x + w - 70, bottom, 62, 17,
				Settings.lit(last ? Settings.s("Fertig", "Done") : Settings.s("Weiter", "Next")), true, () -> {
					if (last) close();
					else show(page + 1);
				});
	}

	private void show(int index) {
		page = Math.max(0, Math.min(index, pages().size() - 1));
		scroll = 0;
	}

	/** Mit den Pfeiltasten blättern. */
	@Override
	public boolean keyPressed(KeyInput input) {
		if (input.isLeft()) show(page - 1);
		else if (input.isRight()) show(page + 1);
		else return super.keyPressed(input);
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 16)));
		return true;
	}

	@Override
	public void close() {
		Settings.setBool("tutorialDone", true);
		super.close();
	}
}
