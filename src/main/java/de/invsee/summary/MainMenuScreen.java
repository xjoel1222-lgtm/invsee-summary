package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntConsumer;

/** Hauptmenü: Kopfzeile mit Reitern und Suche, Seitenleiste und Einstellungskarten. */
public class MainMenuScreen extends TileScreen {
	private enum Kind { OPEN, TOGGLE, SELECT, SLIDER, DROPDOWN, SEGMENT }

	/** Eine Einstellung. reset ist nur gesetzt, wenn sie vom Standard abweicht. */
	private record Entry(Kind kind, String id, String label, Text help, String value, boolean on, int number, int min,
			int max, List<String> options, Runnable action, IntConsumer choose, Runnable reset) {
		int height() {
			return kind == Kind.SLIDER ? 28 : 22;
		}
	}

	/** Ein Reiter mit seinen Karten. */
	private record Section(String name, List<List<Entry>> cards) {}

	/** Eine Kachel auf der Theme-Seite. */
	private record Tile(String name, int[] colors, Design style, boolean active, Runnable action) {}

	/** Geöffnete Auswahlliste. */
	private record Dropdown(List<String> options, int selected, IntConsumer choose) {}

	/** Welches Icon zu welcher Einstellung gehört. */
	private static final Map<String, String> ROW_ICONS = Map.ofEntries(
			Map.entry("SHOW_PANEL", "panel"), Map.entry("OWN_INVENTORY", "inventory"),
			Map.entry("HIDE_ZERO", "hidezero"), Map.entry("STACKS", "stacks"),
			Map.entry("BLAST_RED", "blast"), Map.entry("TURTLE_BLUE", "turtle"),
			Map.entry("GAPPLE_GOLD", "gapple"), Map.entry("SHOW_ENEMY_HEALTH", "player"),
			Map.entry("colors", "color"), Map.entry("menuDim", "opacity"), Map.entry("menuCorners", "corners"),
			Map.entry("menuOpacity", "opacity"), Map.entry("menuAnimate", "animate"), Map.entry("QUICK_INVSEE", "inventory"), Map.entry("quickkey", "key"),
			Map.entry("quickMode", "position"), Map.entry("quickTeam", "player"), Map.entry("quickRange", "scale"), Map.entry("menuBlur", "visuals"),
			Map.entry("titleFont", "color"), Map.entry("titleEffect", "animate"), Map.entry("accentFrame", "corners"),
			Map.entry("motifStrength", "opacity"), Map.entry("animSpeed", "animate"), Map.entry("tooltips", "visuals"),
			Map.entry("quickMessage", "player"), Map.entry("mateTeam", "player"), Map.entry("mateColor", "color"),
			Map.entry("mateArmor", "blast"), Map.entry("matekey", "key"), Map.entry("mates", "player"), Map.entry("menuSize", "scale"), Map.entry("updateCheck", "reset"), Map.entry("checkNow", "reset"), Map.entry("menuFx", "animate"), Map.entry("boxDesign", "color"), Map.entry("itemDesigns", "panel"), Map.entry("blockView", "visuals"), Map.entry("mateList", "player"), Map.entry("freecamKey", "key"), Map.entry("freecamHere", "visuals"), Map.entry("freecamSpeed", "scale"), Map.entry("armorWarn", "blast"), Map.entry("lowWarn", "panel"), Map.entry("hitArmor", "blast"), Map.entry("autoSprint", "player"), Map.entry("textPick", "color"), Map.entry("modEnabled", "config"), Map.entry("togglekey", "key"), Map.entry("hitColor", "combat"), Map.entry("hitColorEditor", "color"), Map.entry("crosshair", "position"), Map.entry("crosshairEditor", "position"), Map.entry("hideHelmet", "blast"),
			Map.entry("hideChest", "blast"), Map.entry("hideLegs", "blast"), Map.entry("hideBoots", "blast"));

	/** Einstellungen, die mit diesem Update dazugekommen sind. */
	private static final Set<String> NEW_IDS = Set.of("menuFx", "boxDesign", "itemDesigns", "blockView", "mateList", "freecamKey", "freecamHere", "freecamSpeed");
	private static final Set<String> NEW_DESIGNS = Set.of("ROSEGOLD", "MONDSTEIN", "WARDEN", "TRIAL", "TIEFSEE",
			"LAVENDEL", "VULKAN", "VAPOR", "LIMETTE", "ECLIPSE", "GRAPHIT", "KARMESIN");

	private static int category = 0;
	private static int tab = 0;
	private int scroll = 0;
	private int contentHeight, viewHeight;
	private int winX, winY, winW, winH, box;
	private String query = "";
	private String openDropdown;
	private Dropdown dropdown;
	private int dropdownX, dropdownY;
	private boolean confirmReset = false;
	/** Taste, für die gerade eine neue Belegung erwartet wird (sonst null). */
	private KeyBinding waitingForKey;
	// Gleitende Markierung in der Seitenleiste; -1 = noch nicht gesetzt
	private float markX = -1, markY = -1;
	private String page = "";
	private long pageSince;
	// Lage der Scrollleiste, für das Ziehen mit der Maus; Höhe 0 = keine
	private int barX, barTop, barHeight, barThumb, barGrab;
	private boolean barDragging;
	private static int styleFilter = 0;
	/** Design unter der Maus, für den Rechtsklick (Favorit). */
	private Design hoveredStyle;

	public MainMenuScreen(Screen parent) {
		super(Settings.t("Rechnungen Mod", "Calculator Mod"), parent);
	}

	@Override
	protected boolean focusSearch() {
		return false;
	}

	@Override
	protected void init() {
		winW = ButtonLayout.windowWidth(width);
		winH = ButtonLayout.windowHeight(height);
		winX = Preview.windowX(width, winW);
		winY = (height - winH) / 2;
		search(winX + winW - 114, winY + 8, 82, query, text -> {
			query = text;
			scroll = 0;
			openDropdown = null;
		});
	}

	// ---- Einträge ----

	private static Entry entry(Kind kind, String id, String label, Text help, String value, boolean on, int number,
			int min, int max, List<String> options, Runnable action, IntConsumer choose, Runnable reset) {
		return new Entry(kind, id, label, help, value, on, number, min, max, options, action, choose, reset);
	}

	private static Entry open(String id, String label, Runnable action) {
		return entry(Kind.OPEN, id, label, null, "", false, 0, 0, 0, null, action, null, null);
	}

	private static Entry feature(Feature f) {
		return entry(Kind.TOGGLE, f.name(), f.label(), f.help(), "", f.on(), 0, 0, 0, null, f::toggle, null,
				f.changed() ? f::toggle : null);
	}

	/** Schalter für eine Einstellung, die von Haus aus an ist. */
	private static Entry flag(String id, String label, Text help) {
		boolean on = Settings.getBool(id, true);
		Runnable toggle = () -> Settings.setBool(id, !Settings.getBool(id, true));
		return entry(Kind.TOGGLE, id, label, help, "", on, 0, 0, 0, null, toggle, null, on ? null : toggle);
	}

	/** Schalter "eigenes Rüstungsteil unsichtbar", von Haus aus aus. */
	private static Entry hide(String id, String label) {
		return hide(id, label, Settings.t("Nur bei dir unsichtbar, du trägst sie weiterhin.",
				"Invisible only for you, you still wear it."));
	}

	private static Entry hide(String id, String label, Text help) {
		boolean on = Settings.getBool(id, false);
		Runnable toggle = () -> Settings.setBool(id, !Settings.getBool(id, false));
		return entry(Kind.TOGGLE, id, label, help, "", on, 0, 0, 0, null, toggle, null, on ? toggle : null);
	}

	private static Entry select(String id, String label, Text help, String value, Runnable action, Runnable reset) {
		return entry(Kind.SELECT, id, label, help, value, false, 0, 0, 0, null, action, null, reset);
	}

	/** Taste als Text; "!" davor, wenn sie schon für etwas anderes belegt ist (dann geht oft nur eins). */
	private String keyText(KeyBinding binding) {
		if (binding.isUnbound()) return Settings.s("keine", "none");
		String name = binding.getBoundKeyLocalizedText().getString();
		for (KeyBinding other : client.options.allKeys) {
			if (other != binding && other.getBoundKeyTranslationKey().equals(binding.getBoundKeyTranslationKey())) {
				return "§c! " + name;
			}
		}
		return name;
	}

	/** Eine Tastenbelegung: anklicken, dann die neue Taste drücken. */
	private Entry key(String id, String label, Text help, KeyBinding binding) {
		help = help.copy().append(Settings.lit(Settings.s(" Entf löscht die Taste. Rotes ! = doppelt belegt.",
				" Delete clears the key. Red ! = used twice.")));
		return select(id, label, help, waitingForKey == binding ? Settings.s("Taste drücken", "Press a key")
				: keyText(binding), () -> {
					waitingForKey = binding;
					setFocused(null);
				}, null);
	}

	/** Liste oder Umschalter; 'standard' ist die Voreinstellung. */
	private Entry choice(Kind kind, String id, String label, Text help, List<String> options, int selected,
			int standard, IntConsumer choose) {
		if (id.equals(openDropdown)) dropdown = new Dropdown(options, selected, choose);
		return entry(kind, id, label, help, options.get(selected), false, selected, 0, 0, options,
				kind == Kind.DROPDOWN ? () -> openDropdown = id : null, choose,
				selected != standard ? () -> choose.accept(standard) : null);
	}

	private static Entry slider(String id, String label, int value, int min, int max, int standard) {
		return entry(Kind.SLIDER, id, label, null, value + "%", false, value, min, max, null, null, null,
				value != standard ? () -> Settings.setInt(id, standard) : null);
	}

	private static final int[] LOW_LIMITS = {0, 8, 16, 32, 64};

	private static int lowIndex() {
		int now = Settings.getInt("lowWarn", 0);
		for (int i = 0; i < LOW_LIMITS.length; i++) {
			if (LOW_LIMITS[i] == now) return i;
		}
		return 0;
	}

	/** Unter der Überschrift: bei Quick InvSee ein Satz, was die Taste gerade tut. */
	private Text subtitle() {
		if (category != 3 || tab != 0) return Settings.t("Änderungen gelten sofort.", "Changes apply immediately.");
		if (!Feature.QUICK_INVSEE.on()) return Settings.t("Quick InvSee ist aus.", "Quick InvSee is off.");
		if (InvseeSummaryClient.quickKey.isUnbound()) {
			return Settings.t("Lege zuerst eine InvSee-Taste fest.", "Set an InvSee key first.");
		}
		String key = InvseeSummaryClient.quickKey.getBoundKeyLocalizedText().getString();
		boolean all = Settings.getInt("quickTeam", 0) == 1;
		String who = switch (Math.floorMod(Settings.getInt("quickMode", 0), 4)) {
			case 1 -> all ? Settings.s("den Spieler, den du ansiehst", "the player you look at")
					: Settings.s("den Gegner, den du ansiehst", "the enemy you look at");
			case 2 -> all ? Settings.s("den angesehenen, sonst nächsten Spieler", "the aimed or nearest player")
					: Settings.s("den angesehenen, sonst nächsten Gegner", "the aimed or nearest enemy");
			case 3 -> all ? Settings.s("den Spieler mit den wenigsten Leben", "the weakest player")
					: Settings.s("den Gegner mit den wenigsten Leben", "the weakest enemy");
			default -> all ? Settings.s("den nächsten Spieler", "the nearest player")
					: Settings.s("den nächsten Gegner", "the nearest enemy");
		};
		return Settings.lit("[" + key + "] " + Settings.s("öffnet ", "opens ") + who + ".");
	}

	private List<Section> sections(int which) {
		List<Section> list = new ArrayList<>();
		switch (which) {
			case 0 -> {
				list.add(new Section("Items & HUD", List.of(
						List.of(open("items", Settings.s("Items wählen", "Choose items"), () -> client.setScreen(new ItemSelectScreen(this, false)))),
						List.of(open("boxDesign", Settings.s("Design für alle Items", "Design for all items"),
										() -> client.setScreen(new DesignScreen(this))),
								open("itemDesigns", Settings.s("Design pro Item", "Design per item"),
										() -> client.setScreen(new ItemDesignScreen(this)))),
						List.of(feature(Feature.SHOW_PANEL), feature(Feature.OWN_INVENTORY)),
						List.of(feature(Feature.HIDE_ZERO), feature(Feature.STACKS)),
						List.of(slider("scale", Settings.s("Anzeige-Größe", "Display size"), Settings.scale(), 50, 200, 100),
								open("position", Settings.s("Verschieben", "Move"),
										() -> client.setScreen(new PositionScreen(this)))),
						List.of(choice(Kind.DROPDOWN, "lowWarn", Settings.s("Wenig-Warnung", "Low warning"),
								Settings.t("Roter Strich im eigenen Inventar, wenn von einem Item weniger da ist.",
										"Red line in your inventory when you have fewer of an item."),
								List.of(Settings.s("Aus", "Off"), "< 8", "< 16", "< 32", "< 64"),
								lowIndex(), 0, i -> Settings.setInt("lowWarn", LOW_LIMITS[i]))))));
			}
			case 1 -> list.add(new Section("Combat", List.of(
					List.of(entry(Kind.TOGGLE, "hitColor", Settings.s("Trefferfarbe", "Hit color"),
									Settings.t("Getroffene blinken in deiner Farbe statt rot.", "Hit entities flash in your color."),
									"", HitColor.on(), 0, 0, 0, null, () -> Settings.setBool("hitColor", !HitColor.on()), null,
									HitColor.on() ? () -> Settings.setBool("hitColor", false) : null),
							open("hitColorEditor", Settings.s("Farbe einstellen", "Set color"),
									() -> client.setScreen(new HitColorScreen(this))),
							hide("hitArmor", Settings.s("Rüstung mit einfärben", "Tint armor too"),
									Settings.t("Auch die Rüstung blinkt in der Trefferfarbe.", "Armor flashes in the hit color too."))),
					List.of(feature(Feature.BLAST_RED)),
					List.of(feature(Feature.TURTLE_BLUE), feature(Feature.GAPPLE_GOLD)),
					List.of(feature(Feature.SHOW_ENEMY_HEALTH)),
					List.of(slider("armorWarn", Settings.s("Rüstungs-Warnung", "Armor warning"),
							ArmorWarning.limit(), 0, 50, 0)))));
			case 2 -> {
				List<String> colors = new ArrayList<>();
				for (int i = 0; i < Settings.TEXT_COLORS.length; i++) colors.add(Settings.colorName(i));
				boolean animated = Settings.getBool("animate", true);
				Runnable animate = () -> Settings.setBool("animate", !Settings.getBool("animate", true));
				boolean cross = Crosshair.on();
				Runnable toggleCross = () -> Settings.setBool("crosshair", !Crosshair.on());
				list.add(new Section("Designs", List.of(
						List.of(entry(Kind.TOGGLE, "crosshair", Settings.s("Eigenes Fadenkreuz", "Custom crosshair"), null, "",
										cross, 0, 0, 0, null, toggleCross, null, cross ? toggleCross : null),
								open("crosshairEditor", Settings.s("Fadenkreuz-Editor", "Crosshair editor"),
										() -> client.setScreen(new CrosshairScreen(this)))),
						List.of(open("designs", Settings.s("Kästchen-Designs", "Box designs"), () -> client.setScreen(new DesignScreen(this)))),
						List.of(choice(Kind.DROPDOWN, "color", Settings.s("Zahlenfarbe", "Number color"),
										Settings.t("Farbe der Zahlen.", "Color of the numbers."), colors,
										Math.floorMod(Settings.getInt("textColor", 0), colors.size()), 0,
										i -> Settings.setInt("textColor", i)),
								select("textPick", Settings.s("Eigene Farbe", "Custom color"),
										Settings.t("Öffnet den Farbwähler für die Zahlen.", "Opens the color picker for the numbers."),
										"#" + Palette.hex(Settings.getInt("textRgb", 0xA070FF)),
										() -> client.setScreen(new ColorPickerScreen(this, Settings.getInt("textRgb", 0xA070FF), color -> {
											Settings.setInt("textRgb", color);
											Settings.setInt("textColor", Settings.TEXT_COLORS.length - 1);
										})), null),
								choice(Kind.SEGMENT, "corners", Settings.s("Ecken", "Corners"),
										Settings.t("Runde oder eckige Kästchen.", "Round or square boxes."),
										List.of(Settings.s("rund", "round"), Settings.s("eckig", "square")),
										Settings.getBool("square", true) ? 1 : 0, 1,
										i -> Settings.setBool("square", i == 1))),
						List.of(entry(Kind.TOGGLE, "animate", Settings.s("Einblend-Effekt", "Slide-in effect"),
										Settings.t("Kästchen gleiten beim Öffnen herein.", "Boxes slide in when opened."), "",
										animated, 0, 0, 0, null, animate, null, animated ? null : animate),
								slider("opacity", Settings.s("Kästchen-Deckkraft", "Box opacity"), Settings.opacity(), 10, 100, 100)),
						List.of(select("font", Settings.s("Schriftart", "Font"),
								Settings.t("Schrift für die Mod wählen.", "Choose the font of the mod."),
								Fonts.current().label, () -> client.setScreen(new FontScreen(this)),
								Fonts.current() != Fonts.MODERN ? () -> Settings.setInt("font", Fonts.MODERN.ordinal()) : null)),
						List.of(hide("hideHelmet", Settings.s("Eigenen Helm verstecken", "Hide own helmet")),
								hide("hideChest", Settings.s("Eigene Brustplatte verstecken", "Hide own chestplate")),
								hide("hideLegs", Settings.s("Eigene Hose verstecken", "Hide own leggings")),
								hide("hideBoots", Settings.s("Eigene Schuhe verstecken", "Hide own boots"))))));
			}
			case 3 -> {
				list.add(new Section("Quick InvSee", List.of(
						List.of(feature(Feature.QUICK_INVSEE),
							choice(Kind.DROPDOWN, "quickMode", Settings.s("Wen ansehen?", "Whom to view?"),
									quickModeHelp(),
									List.of(Settings.s("Den Nächsten", "Nearest"), Settings.s("Den ich ansehe", "Aimed at"),
											Settings.s("Blick, sonst nah", "Aim, else near"), Settings.s("Wenig Leben", "Low health")),
									Math.floorMod(Settings.getInt("quickMode", 0), 4), 0,
									i -> Settings.setInt("quickMode", i)),
							choice(Kind.SEGMENT, "quickTeam", Settings.s("Wen dabei?", "Include whom?"),
									Settings.t("Nur Gegner: Deine Mates werden übersprungen. Alle: Auch Mates werden geöffnet.",
											"Enemies: your mates are skipped. All: mates are opened too."),
									List.of(Settings.s("Nur Gegner", "Enemies"), Settings.s("Alle", "All")),
									Settings.getInt("quickTeam", 0) == 1 ? 1 : 0, 0,
									i -> Settings.setInt("quickTeam", i)),
							choice(Kind.DROPDOWN, "quickRange", Settings.s("Wie weit weg?", "How far?"),
									Settings.t("Spieler, die weiter weg sind, werden nicht geöffnet.",
											"Players farther away are not opened."),
									List.of(Settings.s("Egal", "Any"), Settings.s("16 Blöcke", "16 blocks"),
											Settings.s("32 Blöcke", "32 blocks"), Settings.s("64 Blöcke", "64 blocks")),
									Math.floorMod(Settings.getInt("quickRange", 0), QuickInvsee.RANGES.length), 0,
									i -> Settings.setInt("quickRange", i)),
							key("quickkey", Settings.s("InvSee-Taste", "InvSee key"),
									Settings.t("Öffnet das InvSee. Im offenen InvSee erneut drücken: nächster Spieler.",
											"Opens InvSee. Press again inside it for the next player."),
									InvseeSummaryClient.quickKey),
							flag("quickMessage", Settings.s("Namen einblenden", "Show name"),
									Settings.t("Zeigt kurz den Namen des Spielers, den du öffnest.", "Briefly shows the name of the player you open."))))));
				list.add(new Section("Mates", List.of(
						List.of(flag("mateTeam", Settings.s("Gleiches Team", "Same team"),
									Settings.t("An: Spieler in deinem Minecraft-Team gelten als Mate.", "On: players in your team count as mates.")),
							flag("mateColor", Settings.s("Gleiche Namensfarbe", "Same name color"),
									Settings.t("An: Wer deine Namensfarbe hat, gilt als Mate. Weiß und Grau zählen nicht.",
											"On: same name color counts as mate. White and gray are ignored.")),
							flag("mateArmor", Settings.s("Gleiche Lederfarbe", "Same leather color"),
									Settings.t("An: Wer Lederrüstung in deiner Farbe trägt, gilt als Mate.",
											"On: leather armor in your color counts as mate.")),
							open("mateList", Settings.s("Mates anklicken", "Click your mates"),
									() -> client.setScreen(new MatesScreen(this))),
							key("matekey", Settings.s("Mate-Taste", "Mate key"),
									Settings.t("Spieler ansehen oder sein InvSee öffnen und drücken: Er wird als Mate gemerkt.",
											"Look at a player or open their InvSee and press: remembered as mate."),
									InvseeSummaryClient.mateKey),
							select("mates", Settings.s("Liste leeren", "Clear list"), null,
									Settings.getSet("mates").size() + " Mates", () -> Settings.clear("mates"), null)))));
				list.add(new Section("Freecam", List.of(
						List.of(key("freecamKey", Settings.s("Freecam Taste", "Freecam key"),
									Settings.t("Kamera frei fliegen lassen. Deine Figur bleibt stehen.",
											"Fly the camera around while your player stays put."),
									InvseeSummaryClient.freecamKey),
							entry(Kind.TOGGLE, "freecamHere", Settings.s("Hier erlaubt", "Allowed here"),
									Settings.t("Gilt für Freecam und Durchsicht. Nur einschalten, wenn der Server beides erlaubt, sonst droht ein Bann.",
											"For freecam and see-through. Only turn on if the server allows both, otherwise you risk a ban."),
									"", Freecam.allowed(client), 0, 0, 0, null, () -> Freecam.toggleAllowed(client), null, null),
							entry(Kind.TOGGLE, "blockView", Settings.s("Durchsicht im Block", "See through blocks"),
									Settings.t("Steckst du nach einer Perle in einem Block, siehst du durch die Wände. Braucht \"Hier erlaubt\".",
											"When stuck in a block after a pearl, see through walls. Needs \"Allowed here\"."),
									"", Settings.getBool("blockView", false), 0, 0, 0, null,
									() -> Settings.setBool("blockView", !Settings.getBool("blockView", false)), null, null),
							slider("freecamSpeed", Settings.s("Freecam-Tempo", "Freecam speed"),
									Settings.getInt("freecamSpeed", 100), 25, 300, 100)))));
				list.add(new Section(Settings.s("Extras", "Extras"), List.of(
						List.of(hide("autoSprint", "Auto Sprint",
							Settings.t("Du sprintest immer, sobald du vorwärts läufst.", "You always sprint when walking forward."))),
						List.of(open("lock", "Drop-Tweaks", () -> client.setScreen(new ItemSelectScreen(this, true)))))));
			}
			case ButtonLayout.THEME -> {
				// Der erste Reiter zeigt Vorschaukacheln statt Karten (siehe designs)
				list.add(new Section(Settings.s("Menü-Designs", "Menu designs"), List.of()));
				boolean blur = Settings.getBool("menuBlur", true);
				Runnable toggleBlur = () -> Settings.setBool("menuBlur", !Settings.getBool("menuBlur", true));
				boolean motion = animations();
				Runnable toggleMotion = () -> Settings.setBool("menuAnimate", !animations());
				list.add(new Section(Settings.s("Anpassen", "Customize"), List.of(
						List.of(slider("menuSize", Settings.s("Menü-Größe", "Menu size"),
								Settings.getInt("menuSize", 100), 60, 150, 100)),
						List.of(choice(Kind.DROPDOWN, "titleFont", Settings.s("Titel-Schrift", "Title font"), null,
										TitleStyle.FONT_NAMES, TitleStyle.font(), 0, i -> Settings.setInt("titleFont", i)),
								choice(Kind.DROPDOWN, "titleEffect", Settings.s("Titel-Effekt", "Title effect"), null,
										List.of(Settings.s("Aus", "Off"), Settings.s("Verlauf", "Gradient"), Settings.s("Welle", "Wave")),
										TitleStyle.effect(), 1, i -> Settings.setInt("titleEffect", i)),
								slider("menuFx", Settings.s("Menü-Effekte", "Menu effects"),
										Settings.getInt("menuFx", 100), 0, 200, 100),
								flag("accentFrame", Settings.s("Leuchtrahmen", "Glow frame"), null),
								slider("motifStrength", Settings.s("Muster-Stärke", "Pattern strength"),
										Settings.getInt("motifStrength", 100), 0, 200, 100),
								choice(Kind.DROPDOWN, "animSpeed", Settings.s("Animations-Tempo", "Animation speed"), null,
										List.of(Settings.s("Langsam", "Slow"), "Normal", Settings.s("Schnell", "Fast")),
										Math.floorMod(Settings.getInt("animSpeed", 1), 3), 1,
										i -> Settings.setInt("animSpeed", i)),
								flag("tooltips", Settings.s("Erklärungen zeigen", "Show tooltips"), null)),
						List.of(open("colors", Settings.s("Farben selbst einstellen", "Set your own colors"),
								() -> client.setScreen(new ColorEditorScreen(this)))),
						List.of(choice(Kind.SEGMENT, "menuCorners", Settings.s("Ecken", "Corners"), null,
										List.of(Settings.s("rund", "round"), Settings.s("eckig", "square")),
										Glass.square() ? 1 : 0, 1, i -> Settings.setBool("menuSquare", i == 1))),
						List.of(slider("menuDim", Settings.s("Spiel abdunkeln", "Dim the game"),
										Settings.getInt("menuDim", 35), 0, 100, 35),
								slider("menuOpacity", Settings.s("Fenster-Deckkraft", "Window opacity"),
										Settings.getInt("menuOpacity", 100), 30, 100, 100),
								entry(Kind.TOGGLE, "menuBlur", Settings.s("Hintergrund unscharf", "Blur background"),
										null, "", blur, 0, 0, 0, null, toggleBlur, null, blur ? null : toggleBlur),
								entry(Kind.TOGGLE, "menuAnimate", Settings.s("Menü-Animationen", "Menu animations"),
										null, "", motion, 0, 0, 0, null, toggleMotion, null, motion ? null : toggleMotion)))));
			}
			default -> list.add(new Section("Settings", List.of(
					List.of(flag("modEnabled", Settings.s("Mod aktiv", "Mod enabled"),
									Settings.t("Aus = die Mod verändert nichts am Spiel. Nur das Menü geht noch auf.",
											"Off = the mod changes nothing in game. Only the menu still opens.")),
							key("togglekey", Settings.s("Mod an/aus Taste", "Mod on/off key"),
									Settings.t("Schaltet die ganze Mod schnell ab.", "Quickly turns the whole mod off."),
									InvseeSummaryClient.toggleKey)),
					List.of(select("language", Settings.s("Sprache", "Language"),
									Settings.t("Sprache der Mod wählen.", "Choose the language of the mod."),
									Languages.current().name(), () -> client.setScreen(new LanguageScreen(this)), null),
							key("key", Settings.s("Menü-Taste", "Menu key"),
									Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu."),
									InvseeSummaryClient.openKey)),
					List.of(flag("updateCheck", Settings.s("Nach Updates suchen", "Check for updates"),
							Settings.t("Schaut beim Start auf GitHub nach einer neuen Version. Deine: " + Updater.current(),
									"Looks for a new version on GitHub at start. Yours: " + Updater.current())),
							select("checkNow", Settings.s("Jetzt suchen", "Check now"),
									Settings.t("Sucht sofort nach einem Update.", "Looks for an update right away."),
									Updater.searchText(), Updater::searchNow, null)),
					List.of(open("buttons", Settings.s("Knöpfe anordnen", "Arrange buttons"),
									() -> client.setScreen(new MoveButtonsScreen(this))),
							select("reset", Settings.s("Alles zurücksetzen", "Reset everything"),
									Settings.t("Items, Designs, Position, Taste und Funktionen auf Anfang.",
											"Items, designs, position, key and features back to default."),
									confirmReset ? Settings.s("§cNochmal klicken", "§cClick again") : "Reset", () -> {
										if (!confirmReset) {
											confirmReset = true;
											return;
										}
										confirmReset = false;
										resetAll();
									}, null)))));
		}
		return list;
	}

	/** Ohne Suche der gewählte Reiter, sonst Treffer aus allen Kategorien. */
	private List<Section> visibleSections() {
		String q = query.toLowerCase(Locale.ROOT).trim();
		if (q.isEmpty()) {
			List<Section> own = sections(category);
			tab = Math.min(tab, own.size() - 1);
			return List.of(own.get(tab));
		}
		List<Section> found = new ArrayList<>();
		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			for (Section section : sections(i)) {
				List<Entry> hits = section.cards().stream().flatMap(List::stream)
						.filter(e -> e.label().toLowerCase(Locale.ROOT).contains(q)).toList();
				if (!hits.isEmpty()) found.add(new Section(section.name(), List.of(hits)));
			}
		}
		return found;
	}

	// ---- Zeichnen ----

	private void select(int newCategory) {
		category = newCategory;
		tab = 0;
		query = "";
		scroll = 0;
		confirmReset = false;
		waitingForKey = null;
		openDropdown = null;
		clearAndInit();
	}

	/** Fläche in der Auswahlfarbe für alles, was ausgewählt ist. */
	private void highlight(DrawContext context, int x, int y, int w, int h) {
		Glass.fill(context, x, y, w, h, 4, Glass.alpha(Glass.SELECT, 0xE0));
		Glass.outline(context, x, y, w, h, 4, Glass.ACCENT_LIGHT);
	}

	private void sidebar(DrawContext context) {
		Glass.fill(context, winX + 3, winY + 36, ButtonLayout.WIDTH + 9, winH - 39, 7, Glass.alpha(Glass.SIDEBAR, 0xE0));
		text(context, Settings.t("KATEGORIEN", "CATEGORIES"), winX + 10, winY + 39, 80, Glass.MUTED);
		context.fill(winX + 10, winY + 123, winX + ButtonLayout.WIDTH + 4, winY + 124, Glass.LINE);
		text(context, Settings.t("OPTIONEN", "OPTIONS"), winX + 10, winY + 128, 80, Glass.MUTED);

		if (query.isBlank()) {
			int[] target = ButtonLayout.position(category, width, height);
			markX = markX < 0 ? target[0] : glide(markX, target[0]);
			markY = markY < 0 ? target[1] : glide(markY, target[1]);
			highlight(context, Math.round(markX), Math.round(markY), ButtonLayout.WIDTH, ButtonLayout.HEIGHT);
		}

		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int index = i;
			int[] pos = ButtonLayout.position(i, width, height);
			boolean active = category == i && query.isBlank();
			float glow = animate("cat" + i, over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT));
			if (!active && glow > 0) {
				Glass.fill(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, 6,
						Glass.alpha(Glass.HOVER, Math.round(glow * 0xD0)));
			}
			Glass.icon(context, pos[0] + 7, pos[1] + 4, ButtonLayout.icon(i), active ? Glass.ON_SELECT : Glass.ACCENT_LIGHT);
			// Beim Drüberfahren rückt die Beschriftung etwas nach rechts
			text(context, Settings.lit(ButtonLayout.label(i)), pos[0] + 22 + Math.round(active ? 0 : glow * 2), pos[1] + 5, ButtonLayout.WIDTH - 26,
					active ? Glass.ON_SELECT : Glass.TEXT);
			if (over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT)) tooltip(Settings.lit(categoryHelp(i)));
			area(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, () -> select(index));
		}
	}

	/** Erklärt genau die gerade gewählte Einstellung. */
	private static Text quickModeHelp() {
		return switch (Math.floorMod(Settings.getInt("quickMode", 0), 4)) {
			case 1 -> Settings.t("Öffnet nur den Spieler, den du gerade anschaust.",
					"Opens only the player you are looking at.");
			case 2 -> Settings.t("Schaust du einen Spieler an, wird er geöffnet. Sonst der nächste bei dir.",
					"Opens the player you look at. Otherwise the one closest to you.");
			case 3 -> Settings.t("Öffnet den Spieler mit den wenigsten Herzen.", "Opens the player with the fewest hearts.");
			default -> Settings.t("Öffnet den Spieler, der am nächsten bei dir steht.", "Opens the player closest to you.");
		};
	}

	private static String categoryHelp(int i) {
		return switch (i) {
			case 0 -> Settings.s("Item-Anzeige und ihre Einstellungen", "Item display and its settings");
			case 1 -> Settings.s("Trefferfarbe und Rüstungsfarben", "Hit color and armor colors");
			case 2 -> Settings.s("Fadenkreuz, Designs, Rüstung verstecken", "Crosshair, designs, hide armor");
			case 3 -> Settings.s("Freecam, Auto Sprint, Quick InvSee, Mates", "Freecam, auto sprint, Quick InvSee, mates");
			case ButtonLayout.THEME -> Settings.s("Aussehen dieses Menüs", "Look of this menu");
			default -> Settings.s("Sprache, Tasten, Mod an/aus", "Language, keys, mod on/off");
		};
	}

	/** Kopfzeile: Logo, Name, Reiter als Knöpfe, Suche und Schließen. */
	private void header(DrawContext context, int left, int right) {
		TitleStyle.draw(context, textRenderer, winX + 8, winY + 13, left - winX - 12);

		int searchX = right - 105;
		Glass.pane(context, searchX, winY + 8, 88, 18, 0, false);
		Glass.icon(context, searchX + 76, winY + 12, Glass.LENS, Glass.MUTED);
		closeButton(context, right - 13, winY + 9);
		context.fill(winX + 1, winY + 33, winX + winW - 1, winY + 34, Glass.LINE);
		context.fill(winX + 8, winY + 33, winX + ButtonLayout.WIDTH + 8, winY + 34, Glass.ACCENT);

		if (!query.isBlank()) return;
		List<Section> own = sections(category);
		int room = searchX - left - 6 - (own.size() - 1) * 4 - own.size() * 10;
		int natural = own.stream().mapToInt(s -> textRenderer.getWidth(Settings.lit(s.name()))).sum();
		float fit = Math.min(1f, room / (float) Math.max(1, natural));
		int x = left;
		for (int i = 0; i < own.size(); i++) {
			int index = i;
			Text label = Settings.lit(own.get(i).name());
			int textWidth = Math.round(textRenderer.getWidth(label) * fit);
			int w = textWidth + 10;
			if (i == tab) highlight(context, x, winY + 8, w, 18);
			else Glass.pane(context, x, winY + 8, w, 18, over(x, winY + 8, w, 18) ? 1 : 0, false);
			text(context, label, x + 5, winY + 13, textWidth, i == tab ? Glass.ON_SELECT : Glass.TEXT);
			area(x, winY + 8, w, 18, () -> {
				tab = index;
				scroll = 0;
				openDropdown = null;
			});
			x += w + 4;
		}
	}

	/** Gewählte Menü-Größe, höchstens so groß, dass das Fenster auf den Bildschirm passt. */
	@Override
	protected float uiScale() {
		float wanted = Settings.getInt("menuSize", 100) / 100f;
		float fits = Math.min((width - 4) / (float) Math.max(1, winW), (height - 4) / (float) Math.max(1, winH));
		return Math.min(wanted, Math.max(1f, fits));
	}

	@Override
	protected int[] previewWindow() {
		return new int[]{winX, winY, winW, winH};
	}

	@Override
	protected void draw(DrawContext context) {
		if (barDragging) dragBar(mouseY);
		Glass.window(context, winX, winY, winW, winH);
		MenuFx.window(context, winX, winY, winW, winH);
		dropdown = null;
		int left = winX + ButtonLayout.WIDTH + 16;
		int right = winX + winW - 9;
		context.fill(left - 8, winY + 34, left - 7, winY + winH - 6, Glass.LINE);
		box = Math.min(92, (right - left) * 44 / 100);
		header(context, left, right);
		sidebar(context);
		corner(context);

		String now = category + ":" + tab + ":" + query.isBlank();
		if (!now.equals(page)) {
			page = now;
			pageSince = System.currentTimeMillis();
		}
		barHeight = 0;
		hoveredStyle = null;
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((1 - ease(pageSince)) * 12, 0f);
		content(context, left, right);
		context.getMatrices().popMatrix();
	}

	/** Unten links: Erklärungen, darüber Tutorial und Neuigkeiten, bei Bedarf ganz oben das Update. */
	private void corner(DrawContext context) {
		int x = winX + 7, w = ButtonLayout.WIDTH, y = winY + winH - 21, half = (w - 2) / 2;
		if (button(context, x, y, w, 13, Settings.lit(Settings.s("Erklärungen", "Guide")), false,
				() -> client.setScreen(new ExplainScreen(this)))) {
			tooltip(Settings.t("Ausführliche Infos zu jedem Thema.", "Detailed info on every topic."));
		}
		if (button(context, x, y - 15, half, 13, Settings.lit("Tutorial"), false,
				() -> client.setScreen(new TutorialScreen(this)))) {
			tooltip(Settings.t("Kurze Einführung in die Mod.", "A short introduction to the mod."));
		}
		if (button(context, x + half + 2, y - 15, w - half - 2, 13, Settings.lit(Settings.s("Neues", "News")), false,
				() -> client.setScreen(new NewsScreen(this)))) {
			tooltip(Settings.t("Was sich mit dem letzten Update geändert hat.", "What changed in the last update."));
		}
		if (Updater.state() != Updater.State.NONE) {
			context.fill(x - 1, y - 31, x + w + 1, y - 16, 0xFFFFD21E);
			if (button(context, x, y - 30, w, 13, Settings.lit(Settings.s("Update laden", "Get update")), false,
					() -> client.setScreen(new UpdateScreen(this)))) {
				tooltip(Settings.t("Neue Version " + Updater.version(), "New version " + Updater.version()));
			}
		}
	}

	/** Springt beim nächsten Anzeigen auf diese Kategorie. */
	static void show(int which, int page) {
		category = which;
		tab = page;
	}

	/** Beim ersten Öffnen das Tutorial, nach jedem Update einmal die Neuigkeiten. */
	@Override
	public void tick() {
		super.tick();
		if (!Settings.getBool("tutorialDone", false)) client.setScreen(new TutorialScreen(this));
		else if (!News.seen()) client.setScreen(new NewsScreen(this));
	}

	/** Alles rechts neben der Seitenleiste. */
	private void content(DrawContext context, int left, int right) {
		List<Section> sections = visibleSections();
		int top = winY + 39;
		if (query.isBlank() && !sections.isEmpty()) {
			text(context, Fonts.heading(sections.get(0).name()), left, top + 2, right - left, Glass.TEXT);
			boolean active = Settings.active();
			text(context, active ? subtitle()
					: Settings.t("Mod ist AUS (unter Einstellungen anschalten).", "Mod is OFF (turn on in Settings)."),
					left, top + 13, right - left, active ? Glass.MUTED : 0xFFFF5555);
			top += 27;
		}
		viewHeight = winY + winH - 7 - top;

		if (query.isBlank() && category == ButtonLayout.THEME && tab == 0) {
			designs(context, left, right, top);
			return;
		}

		contentHeight = -6;
		for (Section section : sections) {
			if (!query.isBlank()) contentHeight += 13;
			for (List<Entry> card : section.cards()) contentHeight += cardHeight(card) + 6;
		}
		scroll = Math.max(0, Math.min(scroll, contentHeight - viewHeight));

		int shownCards = 0;
		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		int cursor = top - scroll;
		for (Section section : sections) {
			if (!query.isBlank()) {
				text(context, Settings.lit(section.name()), left + 1, cursor + 2, right - left, Glass.MUTED);
				cursor += 13;
			}
			for (List<Entry> card : section.cards()) {
				int h = cardHeight(card);
				// Karten schieben sich beim Seitenwechsel nacheinander herein
				context.getMatrices().pushMatrix();
				context.getMatrices().translate((1 - ease(pageSince + Math.min(6, shownCards++) * 45L)) * 26, 0f);
				Glass.pane(context, left, cursor, right - left, h, 0, false);
				int rowY = cursor + 2;
				for (Entry entry : card) {
					row(context, entry, left, rowY, right - left, top);
					rowY += entry.height();
				}
				context.getMatrices().popMatrix();
				cursor += h + 6;
			}
		}
		context.disableScissor();
		if (sections.isEmpty()) {
			text(context, Settings.t("Nichts gefunden. Versuch ein anderes Wort.", "Nothing found. Try another word."),
					left, top + 4, right - left, Glass.MUTED);
		}

		contentBar(context, right + 3, top);
		if (dropdown != null) popup(context);
	}

	/** Menü-Styles und eigene Themes als Vorschaubilder; Rechtsklick merkt Favoriten. */
	private void designs(DrawContext context, int left, int right, int top) {
		Design.Category[] categories = Design.Category.values();
		int favorites = categories.length + 1;
		String filter = styleFilter == 0 ? Settings.s("Alle", "All")
				: styleFilter == favorites ? Settings.s("Favoriten", "Favorites") : categories[styleFilter - 1].label();
		button(context, left, top, 96, 15, Settings.lit(filter + "  >"), false, () -> {
			styleFilter = (styleFilter + 1) % (categories.length + 2);
			scroll = 0;
		});
		button(context, left + 100, top, 62, 15, Settings.lit(Settings.s("Zufall", "Random")), false, () -> {
			Design[] all = Design.values();
			Design pick;
			do {
				pick = all[(int) (Math.random() * all.length)];
			} while (pick == Design.EIGENES || pick == MenuStyle.current());
			Palette.select(pick);
		});
		if (over(left, top, 96, 15)) tooltip(Settings.t("Designs nach Gruppe filtern.", "Filter designs by group."));
		if (over(left + 100, top, 62, 15)) tooltip(Settings.t("Zufälliges Design wählen.", "Pick a random design."));
		top += 19;
		viewHeight -= 19;

		List<Tile> tiles = new ArrayList<>();
		String own = Palette.active();
		boolean saved = !Palette.unsaved();
		Design current = MenuStyle.current();
		Set<String> marked = Settings.getSet("favoriteThemes");
		if (styleFilter == 0) {
			for (String name : Palette.names()) {
				tiles.add(new Tile(name, Palette.saved(name), null, saved && name.equalsIgnoreCase(own),
						() -> Palette.select(name)));
			}
			tiles.add(new Tile("Standard", Palette.preset(Theme.VIOLETT), null,
					saved && current == null && Palette.saved(own) == null, () -> Palette.select(Theme.VIOLETT)));
		}
		List<Design> designs = new ArrayList<>(List.of(Design.values()));
		designs.sort(java.util.Comparator.comparing((Design d) -> !marked.contains(d.name())));
		for (Design design : designs) {
			if (design == Design.EIGENES) continue;
			if (styleFilter == favorites && !marked.contains(design.name())) continue;
			if (styleFilter > 0 && styleFilter < favorites && design.category != categories[styleFilter - 1]) continue;
			tiles.add(new Tile(design.label(), MenuStyle.colors(design), design,
					saved && design == current && Palette.saved(own) == null, () -> Palette.select(design)));
		}

		if (tiles.isEmpty()) {
			text(context, Settings.t("Rechtsklick auf ein Design = Favorit.", "Right-click a design = favorite."),
					left, top + 6, right - left, Glass.MUTED);
		}
		int columns = 3;
		int w = (right - left - (columns - 1) * 5) / columns;
		int h = 52;
		contentHeight = Math.max(0, (tiles.size() + columns - 1) / columns * (h + 5) - 5);
		scroll = Math.max(0, Math.min(scroll, contentHeight - viewHeight));

		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		for (int i = 0; i < tiles.size(); i++) {
			Tile tile = tiles.get(i);
			int x = left + i % columns * (w + 5);
			int y = top + i / columns * (h + 5) - scroll;
			if (y + h < top || y > top + viewHeight) continue;
			boolean hover = over(x, y, w, h) && mouseY >= top && mouseY < top + viewHeight;
			tile(context, tile, x, y, w, h, hover);
			if (tile.style() != null && marked.contains(tile.style().name())) {
				text(context, Settings.lit("★"), x + w - 10, y + 3, 8, 0xFFFFC62E);
			}
			if (hover && tile.style() != null) hoveredStyle = tile.style();
			if (tile.style() != null && NEW_DESIGNS.contains(tile.style().name())) badge(context, x + 3, y + 4);
			if (hover) {
				tooltip(Settings.t("Klick: verwenden. Rechtsklick: Favorit.", "Click: use. Right-click: favorite."));
			}
			clipped(x, y, w, h, top, tile.action());
		}
		context.disableScissor();

		contentBar(context, right + 3, top);
	}

	/** Ein Vorschaubild: kleines Menü mit Titelzeile, Seitenleiste und Namensband. */
	private void tile(DrawContext context, Tile tile, int x, int y, int w, int h, boolean hover) {
		int[] c = tile.colors();
		int menu = 0xFF000000 | c[Palette.Role.MENU.ordinal()];
		int side = 0xFF000000 | c[Palette.Role.SIDEBAR.ordinal()];
		int accent = 0xFF000000 | c[Palette.Role.ACCENT.ordinal()];
		int button = 0xFF000000 | c[Palette.Role.BUTTON.ordinal()];
		context.fillGradient(x, y, x + w, y + h, menu, side);
		if (tile.style() != null) {
			MenuStyle.motif(context, tile.style(), x, y, w, h, c[Palette.Role.ACCENT.ordinal()],
					animations() ? System.currentTimeMillis() : 1200);
		}
		context.fill(x, y, x + w, y + 2, accent);
		context.fill(x + 4, y + 6, x + 18, y + h - 17, 0xC0000000 | c[Palette.Role.SIDEBAR.ordinal()]);
		context.fill(x + 6, y + 9, x + 16, y + 12, accent);
		context.fill(x + 6, y + 15, x + 16, y + 17, button);
		context.fill(x + 6, y + 20, x + 16, y + 22, button);
		context.fill(x + 22, y + 7, x + w - 14, y + 13, 0xE0000000 | c[Palette.Role.BUTTON.ordinal()]);
		context.fill(x + 22, y + 17, x + w - 5, y + 23, 0xC0000000 | c[Palette.Role.BUTTON.ordinal()]);
		context.fill(x + w - 14, y + 19, x + w - 7, y + 21, accent);
		context.fill(x + 22, y + 26, x + w - 5, y + 32, 0xC0000000 | c[Palette.Role.BUTTON.ordinal()]);
		context.fill(x, y + h - 14, x + w, y + h, 0xD0000000 | c[Palette.Role.SIDEBAR.ordinal()]);
		centered(context, Settings.lit((tile.active() ? "✔ " : "") + tile.name()), x + w / 2, y + h - 11, w - 6,
				0xFF000000 | c[Palette.Role.TEXT.ordinal()]);
		Glass.outline(context, x, y, w, h, 6, tile.active() || hover ? accent
				: 0xFF000000 | c[Palette.Role.BORDER.ordinal()]);
		if (tile.active()) Glass.outline(context, x - 1, y - 1, w + 2, h + 2, 6, Glass.ACCENT_LIGHT);
		else if (hover) Glass.outline(context, x - 1, y - 1, w + 2, h + 2, 6, Glass.alpha(accent, 0x80));
	}

	private void contentBar(DrawContext context, int x, int top) {
		if (contentHeight <= viewHeight) return;
		barX = x;
		barTop = top;
		barHeight = viewHeight;
		barThumb = Math.max(16, viewHeight * viewHeight / contentHeight);
		int thumbY = top + (viewHeight - barThumb) * scroll / (contentHeight - viewHeight);
		scrollbar(context, x, top, viewHeight, thumbY, barThumb, barDragging);
	}

	/** Verschiebt den Inhalt passend zur Maus an der Scrollleiste. */
	private void dragBar(double y) {
		int travel = barHeight - barThumb;
		if (travel <= 0) return;
		int max = contentHeight - viewHeight;
		scroll = Math.max(0, Math.min(max, (int) Math.round((y - barTop - barGrab) * max / travel)));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && openDropdown == null && barHeight > 0 && over(barX - 3, barTop, 10, barHeight)) {
			int thumbY = barTop + (barHeight - barThumb) * scroll / Math.max(1, contentHeight - viewHeight);
			// Auf dem Griff: Abstand merken; daneben: Griff unter die Maus holen
			barGrab = mouseY >= thumbY && mouseY < thumbY + barThumb ? mouseY - thumbY : barThumb / 2;
			barDragging = true;
			dragBar(mouseY);
			return true;
		}
		if (click.button() == 1 && hoveredStyle != null) {
			Settings.toggleInSet("favoriteThemes", hoveredStyle.name());
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		barDragging = false;
		return super.mouseReleased(click);
	}

	/** Klickfläche, die nicht über den Scrollbereich hinausragt. */
	private void clipped(int x, int y, int w, int h, int clipTop, Runnable action) {
		int from = Math.max(y, clipTop), to = Math.min(y + h, clipTop + viewHeight);
		if (to > from) area(x, from, w, to - from, action);
	}

	private static int cardHeight(List<Entry> card) {
		return card.stream().mapToInt(Entry::height).sum() + 4;
	}

	private void row(DrawContext context, Entry entry, int x, int y, int w, int clipTop) {
		int h = entry.height();
		// Außerhalb des Scrollbereichs nicht anklickbar
		boolean visible = y + h / 2 >= clipTop && y + h / 2 <= clipTop + viewHeight;
		boolean over = visible && openDropdown == null && over(x, y, w, h);
		Text help = entry.help() != null ? entry.help() : helpFor(entry.id());
		if (over && help != null) tooltip(help);
		float glow = animate("row" + entry.id(), over);
		if (glow > 0) {
			Glass.fill(context, x + 2, y, w - 4, h, 4, Glass.alpha(Glass.HOVER, Math.round(glow * 0x90)));
			int bar = Math.round((h - 8) * glow);
			context.fill(x + 2, y + (h - bar) / 2, x + 4, y + (h + bar) / 2, Glass.ACCENT);
		}

		int end = x + w - 18; // rechts bleibt Platz für den Zurücksetzen-Pfeil
		Glass.icon(context, x + 8, y + (entry.kind() == Kind.SLIDER ? 3 : 6),
				ROW_ICONS.getOrDefault(entry.id(), entry.id()), Glass.SILVER);
		if (visible && entry.action() != null) clipped(x, y, w - 16, h, clipTop, entry.action());

		if (entry.kind() == Kind.SLIDER) {
			Text value = Settings.lit(entry.value());
			int valueWidth = Math.min(40, textRenderer.getWidth(value));
			int room = end - x - valueWidth - 26;
			if (NEW_IDS.contains(entry.id())) {
				int badgeX = end - valueWidth - 26;
				badge(context, badgeX, y + 3);
				room = badgeX - x - 30;
			}
			text(context, Settings.lit(entry.label()), x + 22, y + 4, room, Glass.TEXT);
			text(context, value, end - valueWidth, y + 4, 40, Glass.MUTED);
			if (visible) {
				slider(context, entry.id(), x + 8, y + 15, end - x - 8, entry.min(), entry.max(), entry.number(),
						v -> Settings.setInt(entry.id(), v));
			}
		} else {
			// Das NEU-Schild steht rechts beim Schalter, mit Abstand zur Schrift
			int control = end - switch (entry.kind()) {
				case TOGGLE -> 24;
				case OPEN -> 10;
				default -> box;
			};
			int room = end - x - box - 26;
			if (NEW_IDS.contains(entry.id())) {
				int badgeX = control - 26;
				badge(context, badgeX, y + 7);
				room = Math.min(room, badgeX - x - 30);
			}
			text(context, Settings.lit(entry.label()), x + 22, y + 7, room, Glass.TEXT);
			switch (entry.kind()) {
				case TOGGLE -> Glass.toggle(context, end - 24, y + 5, animate("t" + entry.id(), entry.on()));
				case OPEN -> Glass.icon(context, end - 10, y + 6, Glass.NEXT, Glass.SILVER);
				case SELECT, DROPDOWN -> {
					Glass.pane(context, end - box, y + 3, box, 17, glow, false);
					text(context, Settings.lit(entry.value()), end - box + 6, y + 7, box - 20, Glass.SILVER);
					Glass.icon(context, end - 12, y + 7, Glass.CHEVRON, Glass.MUTED);
					if (entry.id().equals(openDropdown)) {
						dropdownX = end - box;
						dropdownY = y + 21;
					}
				}
				case SEGMENT -> segment(context, entry, end - box, y + 3, visible);
				default -> { }
			}
		}
		if (entry.reset() != null) {
			int resetY = y + (entry.kind() == Kind.SLIDER ? 11 : 7);
			boolean hot = visible && over(x + w - 14, resetY - 2, 11, 11);
			Glass.icon(context, x + w - 13, resetY - 1, Glass.RESET, hot ? Glass.TEXT : Glass.MUTED);
			if (visible) area(x + w - 14, resetY - 2, 11, 11, entry.reset());
		}
	}

	/** Gelbes Schild "NEU". */
	private void badge(DrawContext context, int x, int y) {
		context.fill(x, y, x + 20, y + 9, 0xFFFFD21E);
		Text label = Settings.lit(Settings.s("NEU", "NEW"));
		float fit = Math.min(0.75f, 16f / Math.max(1, textRenderer.getWidth(label)));
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x + 10 - textRenderer.getWidth(label) * fit / 2, y + 4.5f - 4 * fit);
		context.getMatrices().scale(fit, fit);
		context.drawText(textRenderer, label, 0, 0, 0xFF2A1E00, false);
		context.getMatrices().popMatrix();
	}

	/** Erklärung zu Einstellungen, die keine eigene mitbringen. */
	private static Text helpFor(String id) {
		return switch (id) {
			case "armorWarn" -> Settings.t("Warnt, wenn ein Rüstungsteil so wenig Haltbarkeit hat. 0% = aus.",
					"Warns when an armor piece drops to this durability. 0% = off.");
			case "freecamSpeed" -> Settings.t("Wie schnell die Kamera fliegt. Mit der Sprint-Taste noch schneller.",
					"How fast the camera flies. Even faster with the sprint key.");
			case "mateList" -> Settings.t("Alle Spieler auf dem Server anzeigen und deine Mates anklicken.",
					"Show all players on the server and click your mates.");
			case "menuFx" -> Settings.t("Funken, Lichtlauf, Leuchten und Klick-Wellen. 0% = aus.",
					"Sparks, running light, glow and click ripples. 0% = off.");
			case "boxDesign" -> Settings.t("Ein Design für alle Item-Kästchen.", "One design for all item boxes.");
			case "itemDesigns" -> Settings.t("Jedes Item bekommt sein eigenes Design.", "Give each item its own design.");
			case "items" -> Settings.t("Wählt, welche Items gezählt werden.", "Choose which items are counted.");
			case "scale" -> Settings.t("Größe der Item-Kästchen.", "Size of the item boxes.");
			case "position" -> Settings.t("Item-Kästchen mit der Maus an eine andere Stelle ziehen.", "Drag the item boxes to another spot.");
			case "hitColor" -> Settings.t("Getroffene blinken in deiner Farbe.", "Hit entities flash in your color.");
			case "hitColorEditor" -> Settings.t("Farbe und Stärke der Trefferfarbe.", "Color and strength of the hit color.");
			case "crosshair" -> Settings.t("Ersetzt das Fadenkreuz von Minecraft.", "Replaces Minecraft's crosshair.");
			case "crosshairEditor" -> Settings.t("Form, Größe und Farbe mit Vorschau.", "Shape, size and color with preview.");
			case "designs" -> Settings.t("Aussehen der Item-Kästchen.", "Look of the item boxes.");
			case "opacity" -> Settings.t("Durchsichtigkeit der Kästchen.", "Transparency of the boxes.");
			case "lock" -> Settings.t("Gesperrte Items kannst du nicht aus Versehen wegwerfen.", "Locked items cannot be dropped by accident.");
			case "colors" -> Settings.t("Jede Menüfarbe selbst wählen und speichern.", "Choose and save every menu color.");
			case "menuCorners" -> Settings.t("Ecken des Menüs rund oder eckig.", "Round or square menu corners.");
			case "menuSize" -> Settings.t("Das Menü größer oder kleiner machen.", "Make the menu bigger or smaller.");
			case "titleFont" -> Settings.t("Schrift des Schriftzugs oben.", "Font of the title on top.");
			case "titleEffect" -> Settings.t("Farbeffekt des Schriftzugs.", "Color effect of the title.");
			case "accentFrame" -> Settings.t("Farbige Leiste und Leuchten ums Fenster.", "Colored bar and glow around the window.");
			case "motifStrength" -> Settings.t("Wie deutlich das Muster im Menü ist.", "How visible the menu pattern is.");
			case "animSpeed" -> Settings.t("Geschwindigkeit der Animationen.", "Speed of the animations.");
			case "tooltips" -> Settings.t("Diese Erklärungen an- oder ausschalten.", "Turn these explanations on or off.");
			case "menuDim" -> Settings.t("Wie dunkel das Spiel hinter dem Menü wird.", "How dark the game behind the menu gets.");
			case "menuOpacity" -> Settings.t("Durchsichtigkeit des Fensters.", "Transparency of the window.");
			case "menuBlur" -> Settings.t("Das Spiel dahinter weichzeichnen.", "Blur the game behind the menu.");
			case "menuAnimate" -> Settings.t("Bewegungen im Menü an oder aus.", "Menu motion on or off.");
			case "buttons" -> Settings.t("Die Knöpfe links verschieben.", "Move the buttons on the left.");
			case "mates" -> Settings.t("Entfernt alle markierten Mates.", "Removes all marked mates.");
			default -> null;
		};
	}

	/** Zwei nebeneinander liegende Knöpfe, der gewählte ist farbig. */
	private void segment(DrawContext context, Entry entry, int x, int y, boolean visible) {
		Glass.pane(context, x, y, box, 17, 0, false);
		int part = box / entry.options().size();
		for (int i = 0; i < entry.options().size(); i++) {
			int index = i;
			if (i == entry.number()) Glass.fill(context, x + i * part + 1, y + 1, part - 2, 15, 5, Glass.SELECT);
			centered(context, Settings.lit(entry.options().get(i)), x + i * part + part / 2, y + 5, part - 4,
					i == entry.number() ? Glass.ON_SELECT : Glass.TEXT);
			if (visible) area(x + i * part, y, part, 17, () -> entry.choose().accept(index));
		}
	}

	private void popup(DrawContext context) {
		// Klick daneben schließt die Liste
		area(0, 0, width, height, () -> openDropdown = null);
		int count = dropdown.options().size();
		int h = count * 13 + 4;
		int y = Math.max(2, Math.min(dropdownY, height - h - 2));
		Glass.fill(context, dropdownX, y, box, h, 6, Glass.alpha(Glass.MENU, 0xFA));
		Glass.outline(context, dropdownX, y, box, h, 6, Glass.BORDER);
		IntConsumer choose = dropdown.choose();
		for (int i = 0; i < count; i++) {
			int index = i;
			int rowY = y + 2 + i * 13;
			if (over(dropdownX, rowY, box, 13)) {
				Glass.fill(context, dropdownX + 2, rowY, box - 4, 13, 4, Glass.alpha(Glass.SELECT, 0x60));
			}
			text(context, Settings.lit(dropdown.options().get(i)), dropdownX + 7, rowY + 3, box - 14,
					i == dropdown.selected() ? Glass.ACCENT_LIGHT : Glass.SILVER);
			area(dropdownX, rowY, box, 13, () -> {
				choose.accept(index);
				openDropdown = null;
			});
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		openDropdown = null;
		scroll = Math.max(0, Math.min(contentHeight - viewHeight, scroll - (int) (vertical * 14)));
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (waitingForKey == null) return super.keyPressed(input);
		if (!input.isEscape()) { // Esc bricht ab, Entf oder Rücktaste löscht die Belegung
			boolean remove = input.getKeycode() == GLFW.GLFW_KEY_DELETE || input.getKeycode() == GLFW.GLFW_KEY_BACKSPACE;
			waitingForKey.setBoundKey(remove ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(input));
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
		waitingForKey = null;
		return true;
	}

	private void resetAll() {
		boolean active = Settings.active();
		String news = Settings.getString("seenNews", "");
		boolean tutorial = Settings.getBool("tutorialDone", false);
		Settings.reset();
		Settings.setString("seenNews", news);
		Settings.setBool("tutorialDone", tutorial);
		// Zurücksetzen schaltet eine ausgeschaltete Mod nicht heimlich wieder ein
		if (!active) Settings.setBool("modEnabled", false);
		Feature.reset();
		Position.reset();
		Design.select(Design.KRISTALL);
		Palette.discard();
		SummaryConfig.SELECTED.clear();
		SummaryConfig.save();
		InvseeSummaryClient.openKey.setBoundKey(InvseeSummaryClient.openKey.getDefaultKey());
		InvseeSummaryClient.quickKey.setBoundKey(InvseeSummaryClient.quickKey.getDefaultKey());
		InvseeSummaryClient.mateKey.setBoundKey(InvseeSummaryClient.mateKey.getDefaultKey());
		InvseeSummaryClient.toggleKey.setBoundKey(InvseeSummaryClient.toggleKey.getDefaultKey());
		InvseeSummaryClient.freecamKey.setBoundKey(InvseeSummaryClient.freecamKey.getDefaultKey());
		KeyBinding.updateKeysByCode();
		client.options.write();
	}

	@Override
	public void close() {
		// Zurück ins Invsee-Fenster nur, falls es serverseitig noch offen ist
		boolean closedContainer = parent instanceof HandledScreen<?> container
				&& (client.player == null || client.player.currentScreenHandler != container.getScreenHandler());
		client.setScreen(closedContainer ? null : parent);
	}
}
