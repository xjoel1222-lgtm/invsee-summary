package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.OrderedText;

import java.util.List;

/** Ausführliche Erklärungen: Themen links, Text rechts. Zeilen mit "# " sind Zwischenüberschriften. */
public class ExplainScreen extends TileScreen {
	private record Topic(String name, List<String> lines) {}

	private static final int LIST = 92;
	private static int topic = 0;
	private int scroll = 0;
	private int max = 0;

	public ExplainScreen(Screen parent) {
		super(Settings.t("Erklärungen", "Guide"), parent);
	}

	private static String key(KeyBinding binding) {
		return binding.isUnbound() ? "noch keine, lege sie im Menü fest" : binding.getBoundKeyLocalizedText().getString();
	}

	private static List<Topic> topics() {
		String open = key(InvseeSummaryClient.openKey);
		String quick = key(InvseeSummaryClient.quickKey);
		String mate = key(InvseeSummaryClient.mateKey);
		String toggle = key(InvseeSummaryClient.toggleKey);
		String freecam = key(InvseeSummaryClient.freecamKey);
		return List.of(
				new Topic("Menü", List.of(
						"# Öffnen und Schließen",
						"Deine Menü-Taste: " + open + ". Sie funktioniert im Spiel, in Kisten und im Inventar.",
						"Das Menü geht nur auf, wenn du selbst die Taste drückst. Mit Esc, dem X oder nochmal der Menü-Taste schließt du es.",
						"# Aufbau",
						"Links stehen die Kategorien. Oben stehen die Reiter der gewählten Kategorie. Alle Tasten findest du unter Einstellungen, Reiter Tasten.",
						"Mit der Suche oben rechts findest du Optionen aus allen Kategorien.",
						"# Bedienen",
						"Fahr mit der Maus über eine Option, um eine kurze Erklärung zu sehen.",
						"Der kleine Pfeil rechts setzt eine Option auf den Standard zurück.",
						"Änderungen gelten sofort, du musst nichts speichern.")),
				new Topic("Item-Anzeige", List.of(
						"# Was sie macht",
						"Sie zählt Items zusammen und zeigt die Anzahl in Kästchen neben dem Fenster.",
						"In Kisten und im InvSee zählt sie nur den oberen Teil, also nicht dein eigenes Inventar.",
						"In deinem Inventar zählt sie deine Items samt Rüstung und Zweithand.",
						"Der Inhalt von Shulkerboxen wird nicht mitgezählt.",
						"# Items wählen",
						"Unter Items, Reiter Zählen, auf \"Items wählen\" und die Items anklicken. Die Suche oben hilft dabei.",
						"Rechtsklick merkt ein Item als Favorit. Unten wechselst du zwischen Alle, Gewählt und Favoriten.",
						"# Optionen",
						"Item-Anzeige: schaltet die Kästchen an oder aus.",
						"Auch im Inventar: zeigt die Kästchen auch in deinem eigenen Inventar.",
						"Im Spiel anzeigen: Die Kästchen stehen dauerhaft links, rechts oder oben links, zum Beispiel für deine Totems.",
						"Fehlende verstecken: Items mit Anzahl 0 werden nicht angezeigt.",
						"Anzahl in Stacks: 2s+10 bedeutet zwei volle Stacks und zehn einzelne.",
						"Wenig-Warnung: roter Strich in deinem Inventar, wenn von einem Item weniger als die gewählte Zahl da ist.",
						"# Größe und Platz",
						"Mit \"Anzeige-Größe\" machst du die Kästchen größer oder kleiner.",
						"Bei \"Verschieben\" ziehst du sie mit der Maus. Reset setzt Platz und Größe zurück.")),
				new Topic("Designs", List.of(
						"# Item-Kästchen",
						"\"Design für alle Items\" gibt jedem Kästchen dasselbe Aussehen.",
						"\"Design pro Item\": Kästchen anklicken und ein eigenes Design wählen, zum Beispiel eins nur für Totems.",
						"\"Alle wie Standard\" entfernt die eigenen Designs pro Item wieder.",
						"Rechtsklick auf ein Design macht es zum Favoriten. Favoriten stehen vorne.",
						"Unter \"Eigenes Design\" mischst du deine eigenen Farben.",
						"# Weitere Einstellungen unter Items, Reiter Kästchen",
						"Zahlenfarbe und Eigene Farbe ändern die Farbe der Zahlen.",
						"Ecken: runde oder eckige Kästchen. Kästchen-Deckkraft: wie durchsichtig sie sind.",
						"Einblend-Effekt: Die Kästchen gleiten beim Öffnen herein.",
						"Schriftart: ändert die Schrift der Mod.")),
				new Topic("Quick InvSee", List.of(
						"# Was es macht",
						"Ein Tastendruck schickt /invsee mit dem Namen eines Spielers. Der Server muss dir den Befehl erlauben.",
						"Deine Taste: " + quick + ".",
						"Drückst du sie im geöffneten InvSee nochmal, kommt der nächste Spieler. Sind alle dran gewesen, geht es von vorne los.",
						"# Wen ansehen?",
						"Den Nächsten: der Spieler, der am nächsten bei dir steht.",
						"Den ich ansehe: nur der Spieler in deinem Fadenkreuz. Durch Wände geht das nicht.",
						"Blick, sonst nah: zuerst der angeschaute Spieler. Schaust du niemanden an, der nächste.",
						"Wenig Leben: der Spieler mit den wenigsten Herzen, Absorption zählt mit.",
						"# Wen dabei? und Wie weit weg?",
						"Nur Gegner: Mates werden übersprungen. Alle: auch Mates werden geöffnet.",
						"Bei der Reichweite wählst du 16, 32 oder 64 Blöcke oder Egal. Es zählen nur Spieler, die dein Spiel geladen hat.",
						"# Gut zu wissen",
						"Zwischen zwei Aufrufen liegt eine halbe Sekunde Pause, damit du den Befehl nicht spammst.",
						"\"Namen einblenden\" zeigt kurz, wessen Inventar du öffnest.",
						"Mit \"Herzen im InvSee\" unter Kampf siehst du dabei seine Leben.")),
				new Topic("Mates", List.of(
						"# Warum",
						"Mates werden bei Quick InvSee übersprungen (außer bei \"Alle\") und nicht blau oder gold gefärbt.",
						"# Automatisch erkennen",
						"Gleiches Team: Spieler in deinem Minecraft-Team.",
						"Gleiche Namensfarbe: Wer deine Namensfarbe hat. Weiß und Grau zählen nicht.",
						"Gleiche Lederfarbe: Wer Lederrüstung in derselben Farbe trägt wie du.",
						"Werden Gegner fälschlich als Mate erkannt, schalte die passende Erkennung aus.",
						"# Selbst markieren",
						"\"Mates anklicken\" zeigt alle Spieler auf dem Server. Ein Klick macht sie zum Mate oder wieder nicht.",
						"Deine Mate-Taste: " + mate + ".",
						"Schaust du einen Spieler an und drückst sie, wird er Mate. Nochmal drücken entfernt ihn.",
						"Im per Quick InvSee geöffneten Inventar merkt sie den Spieler und springt zum nächsten.",
						"\"Liste leeren\" entfernt alle selbst markierten Mates.")),
				new Topic("Freecam", List.of(
						"# Was sie macht",
						"Die Kamera fliegt frei herum. Deine Figur bleibt stehen.",
						"Deine Taste: " + freecam + ". Einmal drücken: an. Nochmal drücken: aus.",
						"# Steuern",
						"Lauftasten zum Fliegen, Springen nach oben, Schleichen nach unten, Maus zum Umschauen.",
						"Mit der Sprint-Taste fliegst du 2,5-mal so schnell. Das Grundtempo stellst du bei \"Freecam-Tempo\" ein.",
						"Während der Freecam kannst du nicht schlagen, abbauen oder etwas benutzen.",
						"# Sicherheit",
						"Nimmst du Schaden, springt die Kamera sofort zurück. Auch bei Tod oder Weltwechsel geht sie aus.",
						"In deiner Einzelspieler-Welt ist sie immer erlaubt.",
						"Auf Servern musst du \"Hier erlaubt\" einschalten. Das gilt nur für diese Server-Adresse.",
						"Schalte das nur ein, wenn die Regeln Freecam erlauben. Sonst droht ein Bann.")),
				new Topic("Durchsicht", List.of(
						"# Was sie macht",
						"Steckst du nach einer Perle in einem Block, verschwindet die Blocktextur vor den Augen und du siehst durch die Wände.",
						"Sobald du wieder frei bist, sieht alles normal aus.",
						"# Einschalten",
						"Spieler, Reiter Freecam, dann \"Durchsicht im Block\" einschalten.",
						"Auf Servern braucht sie zusätzlich \"Hier erlaubt\".",
						"Viele Server verbieten so etwas. Prüf vorher die Regeln.")),
				new Topic("Kampf", List.of(
						"# Trefferfarbe",
						"Getroffene blinken in deiner Farbe statt in Rot. Farbe und Stärke stellst du bei \"Farbe einstellen\" ein.",
						"\"Rüstung mit einfärben\" lässt auch die Rüstung blinken.",
						"# Gegner-Farben",
						"Turtle-Gegner blau: Spieler mit Turtle Master werden blau.",
						"Gapple-Gegner gold: Wer einen verzauberten goldenen Apfel isst, während du ihn siehst, wird gold, bis die Absorption weg ist.",
						"Blast-Rüstung rot: getragene Rüstung mit Blast Protection wird rot.",
						"# Anzeigen",
						"Herzen im InvSee: Leben und Absorption des Spielers, dessen Inventar offen ist.",
						"Rüstungs-Warnung: Sinkt die Haltbarkeit unter deinen Wert, steht eine rote Meldung unter dem Fadenkreuz. 0% schaltet sie aus.")),
				new Topic("Fadenkreuz", List.of(
						"# Einschalten",
						"Unter Anzeige \"Eigenes Fadenkreuz\" anschalten. Es ersetzt das von Minecraft.",
						"# Editor",
						"Form, Größe, Abstand, Dicke, Deckkraft und Farbe stellst du mit Vorschau ein.",
						"Zusätze: Punkt in der Mitte, dunkler Rand, Rot bei Spieler und Ladebalken für den Angriff.",
						"# Teilen",
						"\"Code kopieren\" kopiert dein Fadenkreuz als Text, den du verschicken kannst.",
						"Zum Laden kopierst du einen Code, der mit FK1 anfängt, und klickst auf \"Code einfügen\".")),
				new Topic("Extras", List.of(
						"# Auto Sprint",
						"Du sprintest automatisch, sobald du vorwärts läufst. Während der Freecam ist er aus.",
						"# Drop-Tweaks",
						"Gesperrte Items kannst du nicht aus Versehen wegwerfen. Sie bekommen ein kleines Schloss.",
						"Unter Spieler, Reiter Extras, auf \"Drop-Tweaks\" und die Items anklicken.",
						"# Rüstung verstecken",
						"Unter Anzeige, Reiter Eigene Rüstung, blendest du Helm, Brustplatte, Hose oder Schuhe einzeln aus.",
						"Das sieht nur bei dir so aus. Du trägst die Rüstung weiterhin.")),
				new Topic("Menü-Look", List.of(
						"# Menü-Designs",
						"Unter Menü-Look wählst du das Aussehen des Menüs. Mit dem Knopf oben filterst du nach Gruppen, \"Zufall\" wählt eins aus.",
						"Rechtsklick auf ein Design macht es zum Favoriten.",
						"# Anpassen",
						"Menü-Größe, Titel-Schrift, Titel-Effekt, Ecken, Abdunkeln, Deckkraft und Unschärfe.",
						"Menü-Effekte regelt Funken, Lichtlauf und Klick-Wellen. Bei 0% sind sie aus.",
						"Läuft dein Spiel langsam, stell Menü-Effekte auf 0% und die Menü-Animationen aus.",
						"# Eigene Farben",
						"Im Farb-Editor änderst du jede Farbe, speicherst eigene Themes und teilst sie mit Export und Import.")),
				new Topic("Tasten", List.of(
						"# Deine Belegung",
						"Menü: " + open, "Quick InvSee: " + quick, "Mate: " + mate, "Freecam: " + freecam, "Mod an/aus: " + toggle,
						"# Ändern",
						"Im Menü auf die Taste klicken und die neue Taste drücken. Esc bricht ab.",
						"Entf oder Rücktaste löscht die Belegung.",
						"Ein rotes Ausrufezeichen heißt: Die Taste ist doppelt belegt, dann geht oft nur eins davon.",
						"Du findest die Tasten auch in den Steuerungs-Optionen von Minecraft.")),
				new Topic("Updates", List.of(
						"# Suchen",
						"Die Mod sucht beim Start von Minecraft nach einer neuen Version. Mit \"Jetzt suchen\" unter Einstellungen geht es sofort.",
						"# Installieren",
						"Gibt es ein Update, erscheint unten links ein gelber Knopf.",
						"Anklicken, auf \"Herunterladen\" drücken und danach Minecraft neu starten.",
						"Klappt der Austausch nicht, ersetzt du die Jar-Datei im mods-Ordner von Hand.",
						"# Deine Version",
						"Installiert ist: " + Updater.current())),
				new Topic("Probleme", List.of(
						"# Nichts funktioniert",
						"Prüf unter Einstellungen, ob \"Mod aktiv\" an ist.",
						"# Quick InvSee geht nicht",
						"Ist Quick InvSee an und eine Taste belegt? Erlaubt dir der Server /invsee?",
						"Bei \"Den ich ansehe\" muss der Spieler sichtbar in deinem Fadenkreuz sein.",
						"# Mein Mate wird geöffnet",
						"Markier ihn unter \"Mates anklicken\". Stell außerdem \"Wen dabei?\" auf \"Nur Gegner\".",
						"# Keine Kästchen",
						"Sind Items gewählt und ist \"Item-Anzeige\" an?",
						"# Freecam geht nicht",
						"Taste belegen und auf Servern \"Hier erlaubt\" einschalten.",
						"# Server verbietet die Mod",
						"Entferne die Jar-Datei aus dem mods-Ordner.")));
	}

	@Override
	protected void draw(DrawContext context) {
		List<Topic> topics = topics();
		int w = Math.min(460, width - 12), h = Math.min(260, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);

		int step = Math.min(17, (h - 33) / topics.size());
		for (int i = 0; i < topics.size(); i++) {
			int index = i;
			button(context, x + 8, y + 28 + i * step, LIST, step - 1, Settings.lit(topics.get(i).name()), i == topic,
					() -> show(index));
		}
		context.fill(x + LIST + 13, y + 28, x + LIST + 14, y + h - 7, Glass.LINE);

		Topic shown = topics.get(topic);
		int left = x + LIST + 21, textWidth = w - LIST - 36, top = y + 45, room = h - 52;
		text(context, Fonts.heading(shown.name() + ": Infos"), left, y + 31, textWidth, Glass.ACCENT_LIGHT);

		context.enableScissor(left, top, left + textWidth, top + room);
		int row = top - scroll;
		for (String line : shown.lines()) {
			boolean heading = line.startsWith("# ");
			if (heading) {
				if (row > top - scroll) row += 5;
				context.drawText(textRenderer, Settings.lit(line.substring(2)), left, row, Glass.ACCENT_LIGHT, false);
				row += 13;
				continue;
			}
			context.drawText(textRenderer, Settings.lit("-"), left, row, Glass.MUTED, false);
			for (OrderedText part : textRenderer.wrapLines(Settings.lit(line), textWidth - 12)) {
				context.drawText(textRenderer, part, left + 10, row, Glass.TEXT, false);
				row += 11;
			}
			row += 4;
		}
		context.disableScissor();

		int total = row + scroll - top;
		max = Math.max(0, total - room);
		scroll = Math.min(scroll, max);
		if (max > 0) {
			int thumb = Math.max(16, room * room / total);
			scrollbar(context, x + w - 10, top, room, top + (room - thumb) * scroll / max, thumb, false);
		}
	}

	private void show(int index) {
		topic = Math.max(0, Math.min(index, topics().size() - 1));
		scroll = 0;
	}

	/** Links/rechts wechselt das Thema, hoch/runter scrollt. */
	@Override
	public boolean keyPressed(KeyInput input) {
		if (input.isLeft()) show(topic - 1);
		else if (input.isRight()) show(topic + 1);
		else if (input.isUp()) scroll = Math.max(0, scroll - 22);
		else if (input.isDown()) scroll = Math.min(max, scroll + 22);
		else return super.keyPressed(input);
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 16)));
		return true;
	}
}
