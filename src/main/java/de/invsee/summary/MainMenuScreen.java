package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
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
			Map.entry("quickMode", "position"), Map.entry("quickTeam", "player"), Map.entry("quickRange", "scale"), Map.entry("menuBlur", "visuals"));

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

	private static Entry select(String id, String label, Text help, String value, Runnable action, Runnable reset) {
		return entry(Kind.SELECT, id, label, help, value, false, 0, 0, 0, null, action, null, reset);
	}

	/** Eine Tastenbelegung: anklicken, dann die neue Taste drücken. */
	private Entry key(String id, String label, Text help, KeyBinding binding) {
		return select(id, label, help, waitingForKey == binding ? Settings.s("Taste drücken", "Press a key")
				: binding.getBoundKeyLocalizedText().getString(), () -> {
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

	private List<Section> sections(int which) {
		List<Section> list = new ArrayList<>();
		switch (which) {
			case 0 -> {
				list.add(new Section("Items", List.of(
						List.of(open("items", Settings.s("Items wählen", "Choose items"), () -> client.setScreen(new ItemSelectScreen(this, false)))),
						List.of(feature(Feature.SHOW_PANEL), feature(Feature.OWN_INVENTORY)))));
				list.add(new Section("HUD", List.of(
						List.of(feature(Feature.HIDE_ZERO), feature(Feature.STACKS)),
						List.of(slider("scale", Settings.s("Größe", "Size"), Settings.scale(), 50, 200, 100),
								open("position", Settings.s("Pos. & Größe", "Pos. & Size"),
										() -> client.setScreen(new PositionScreen(this)))))));
			}
			case 1 -> list.add(new Section("Combat", List.of(List.of(feature(Feature.BLAST_RED)),
					List.of(feature(Feature.TURTLE_BLUE), feature(Feature.GAPPLE_GOLD)),
					List.of(feature(Feature.SHOW_ENEMY_HEALTH)))));
			case 2 -> {
				List<String> colors = new ArrayList<>();
				for (int i = 0; i < Settings.TEXT_COLORS.length; i++) colors.add(Settings.colorName(i));
				boolean animated = Settings.getBool("animate", true);
				Runnable animate = () -> Settings.setBool("animate", !Settings.getBool("animate", true));
				list.add(new Section("Designs", List.of(
						List.of(open("designs", "Designs", () -> client.setScreen(new DesignScreen(this)))),
						List.of(choice(Kind.DROPDOWN, "color", Settings.s("Textfarbe", "Text color"),
										Settings.t("Farbe der Zahlen.", "Color of the numbers."), colors,
										Math.floorMod(Settings.getInt("textColor", 0), colors.size()), 0,
										i -> Settings.setInt("textColor", i)),
								choice(Kind.SEGMENT, "corners", Settings.s("Ecken", "Corners"),
										Settings.t("Runde oder eckige Kästchen.", "Round or square boxes."),
										List.of(Settings.s("rund", "round"), Settings.s("eckig", "square")),
										Settings.getBool("square", false) ? 1 : 0, 0,
										i -> Settings.setBool("square", i == 1))),
						List.of(entry(Kind.TOGGLE, "animate", "Animation",
										Settings.t("Kästchen gleiten beim Öffnen herein.", "Boxes slide in when opened."), "",
										animated, 0, 0, 0, null, animate, null, animated ? null : animate),
								slider("opacity", Settings.s("Deckkraft", "Opacity"), Settings.opacity(), 10, 100, 100)))));
				list.add(new Section(Settings.s("Schriftart", "Font"), List.of(List.of(
						select("font", Settings.s("Schriftart", "Font"),
								Settings.t("Schrift für die Mod wählen.", "Choose the font of the mod."),
								Fonts.current().label, () -> client.setScreen(new FontScreen(this)),
								Fonts.current() != Fonts.MODERN ? () -> Settings.setInt("font", Fonts.MODERN.ordinal()) : null)))));
			}
			case 3 -> list.add(new Section("Player", List.of(
					List.of(open("lock", "Drop-Tweaks", () -> client.setScreen(new ItemSelectScreen(this, true)))),
					List.of(feature(Feature.QUICK_INVSEE),
							choice(Kind.DROPDOWN, "quickMode", Settings.s("Ziel", "Target"),
									Settings.t("Nah = nächster, Blick = angeschaut, Blick/Nah = angeschaut, sonst nächster, HP = wenigste Leben.",
											"Near = nearest, Look = looked at, Look/Near = looked at, else nearest, HP = lowest health."),
									List.of(Settings.s("Nah", "Near"), Settings.s("Blick", "Look"),
											Settings.s("Blick/Nah", "Look/Near"), "HP"),
									Math.floorMod(Settings.getInt("quickMode", 0), 4), 0,
									i -> Settings.setInt("quickMode", i)),
							choice(Kind.SEGMENT, "quickTeam", Settings.s("Wer", "Who"),
									Settings.t("Nur Gegner oder auch dein Team.", "Opponents only or your team too."),
									List.of(Settings.s("Gegner", "Enemy"), Settings.s("Alle", "All")),
									Settings.getInt("quickTeam", 0) == 1 ? 1 : 0, 0,
									i -> Settings.setInt("quickTeam", i)),
							choice(Kind.DROPDOWN, "quickRange", Settings.s("Reichweite", "Range"),
									Settings.t("Wie weit entfernt der Spieler sein darf (Blöcke).",
											"How far away the player may be (blocks)."),
									List.of(Settings.s("Alles", "Any"), "16", "32", "64"),
									Math.floorMod(Settings.getInt("quickRange", 0), QuickInvsee.RANGES.length), 0,
									i -> Settings.setInt("quickRange", i)),
							key("quickkey", Settings.s("Quick InvSee Taste", "Quick InvSee key"),
									Settings.t("Taste, die das InvSee öffnet.",
											"Key that opens InvSee."),
									InvseeSummaryClient.quickKey)))));
			case ButtonLayout.THEME -> {
				// Der erste Reiter zeigt Vorschaukacheln statt Karten (siehe designs)
				list.add(new Section(Settings.s("Menü-Designs", "Menu designs"), List.of()));
				boolean blur = Settings.getBool("menuBlur", true);
				Runnable toggleBlur = () -> Settings.setBool("menuBlur", !Settings.getBool("menuBlur", true));
				boolean motion = animations();
				Runnable toggleMotion = () -> Settings.setBool("menuAnimate", !animations());
				list.add(new Section(Settings.s("Anpassen", "Customize"), List.of(
						List.of(open("colors", Settings.s("Farben selbst einstellen", "Set your own colors"),
								() -> client.setScreen(new ColorEditorScreen(this)))),
						List.of(choice(Kind.SEGMENT, "menuCorners", Settings.s("Ecken", "Corners"), null,
										List.of(Settings.s("rund", "round"), Settings.s("eckig", "square")),
										Glass.square() ? 1 : 0, 0, i -> Settings.setBool("menuSquare", i == 1))),
						List.of(slider("menuDim", Settings.s("Abdunkeln", "Dim background"),
										Settings.getInt("menuDim", 35), 0, 100, 35),
								slider("menuOpacity", Settings.s("Deckkraft", "Opacity"),
										Settings.getInt("menuOpacity", 100), 30, 100, 100),
								entry(Kind.TOGGLE, "menuBlur", Settings.s("Hintergrund unscharf", "Blur background"),
										null, "", blur, 0, 0, 0, null, toggleBlur, null, blur ? null : toggleBlur),
								entry(Kind.TOGGLE, "menuAnimate", Settings.s("Menü-Animationen", "Menu animations"),
										null, "", motion, 0, 0, 0, null, toggleMotion, null, motion ? null : toggleMotion)))));
			}
			default -> list.add(new Section("Settings", List.of(
					List.of(select("language", Settings.s("Sprache", "Language"),
									Settings.t("Sprache der Mod wählen.", "Choose the language of the mod."),
									Languages.current().name(), () -> client.setScreen(new LanguageScreen(this)), null),
							key("key", Settings.s("Taste", "Key"),
									Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu."),
									InvseeSummaryClient.openKey)),
					List.of(open("buttons", Settings.s("Menü-Buttons", "Menu buttons"),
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
			area(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, () -> select(index));
		}
	}

	/** Kopfzeile: Logo, Name, Reiter als Knöpfe, Suche und Schließen. */
	private void header(DrawContext context, int left, int right) {
		// Feste Schrift, ohne Fett; text() verkleinert, falls der Platz nicht reicht
		Text name = Text.literal("Rechnungen-Mod")
				.setStyle(Fonts.ORBITRON.style().withBold(false).withItalic(false));
		text(context, name, winX + 8, winY + 13, left - winX - 12, Glass.ACCENT_LIGHT);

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

	@Override
	protected int[] previewWindow() {
		return new int[]{winX, winY, winW, winH};
	}

	@Override
	protected void draw(DrawContext context) {
		if (barDragging) dragBar(mouseY);
		Glass.window(context, winX, winY, winW, winH);
		dropdown = null;
		int left = winX + ButtonLayout.WIDTH + 16;
		int right = winX + winW - 9;
		context.fill(left - 8, winY + 34, left - 7, winY + winH - 6, Glass.LINE);
		box = Math.min(92, (right - left) * 44 / 100);
		header(context, left, right);
		sidebar(context);

		String now = category + ":" + tab + ":" + query.isBlank();
		if (!now.equals(page)) {
			page = now;
			pageSince = System.currentTimeMillis();
		}
		barHeight = 0;
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((1 - ease(pageSince)) * 12, 0f);
		content(context, left, right);
		context.getMatrices().popMatrix();
	}

	/** Alles rechts neben der Seitenleiste. */
	private void content(DrawContext context, int left, int right) {
		List<Section> sections = visibleSections();
		int top = winY + 39;
		if (query.isBlank() && !sections.isEmpty()) {
			text(context, Fonts.heading(sections.get(0).name()), left, top + 2, right - left, Glass.TEXT);
			text(context, Settings.t("Änderungen gelten sofort.", "Changes apply immediately."), left, top + 13,
					right - left, Glass.MUTED);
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

		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		int cursor = top - scroll;
		for (Section section : sections) {
			if (!query.isBlank()) {
				text(context, Settings.lit(section.name()), left + 1, cursor + 2, right - left, Glass.MUTED);
				cursor += 13;
			}
			for (List<Entry> card : section.cards()) {
				int h = cardHeight(card);
				Glass.pane(context, left, cursor, right - left, h, 0, false);
				int rowY = cursor + 2;
				for (Entry entry : card) {
					row(context, entry, left, rowY, right - left, top);
					rowY += entry.height();
				}
				cursor += h + 6;
			}
		}
		context.disableScissor();

		contentBar(context, right + 3, top);
		if (dropdown != null) popup(context);
	}

	/** Menü-Styles und eigene Themes als kleine Vorschaubilder, oben der Kategorie-Filter. */
	private void designs(DrawContext context, int left, int right, int top) {
		Design.Category[] categories = Design.Category.values();
		String filter = styleFilter == 0 ? Settings.s("Alle", "All") : categories[styleFilter - 1].label();
		button(context, left, top, 96, 15, Settings.lit(filter + "  >"), false, () -> {
			styleFilter = (styleFilter + 1) % (categories.length + 1);
			scroll = 0;
		});
		top += 19;
		viewHeight -= 19;

		List<Tile> tiles = new ArrayList<>();
		String own = Palette.active();
		boolean saved = !Palette.unsaved();
		Design current = MenuStyle.current();
		if (styleFilter == 0) {
			for (String name : Palette.names()) {
				tiles.add(new Tile(name, Palette.saved(name), null, saved && name.equalsIgnoreCase(own),
						() -> Palette.select(name)));
			}
			tiles.add(new Tile("Standard", Palette.preset(Theme.VIOLETT), null,
					saved && current == null && Palette.saved(own) == null, () -> Palette.select(Theme.VIOLETT)));
		}
		for (Design design : Design.values()) {
			if (design == Design.EIGENES || styleFilter != 0 && design.category != categories[styleFilter - 1]) continue;
			tiles.add(new Tile(design.label(), MenuStyle.colors(design), design,
					saved && design == current && Palette.saved(own) == null, () -> Palette.select(design)));
		}

		int columns = 4;
		int w = (right - left - (columns - 1) * 4) / columns;
		int h = 36;
		contentHeight = (tiles.size() + columns - 1) / columns * (h + 4) - 4;
		scroll = Math.max(0, Math.min(scroll, contentHeight - viewHeight));

		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		for (int i = 0; i < tiles.size(); i++) {
			Tile tile = tiles.get(i);
			int x = left + i % columns * (w + 4);
			int y = top + i / columns * (h + 4) - scroll;
			boolean visible = y + h / 2 >= top && y + h / 2 <= top + viewHeight;
			int[] c = tile.colors();
			Glass.fill(context, x, y, w, h, 6, 0xFF000000 | c[Palette.Role.MENU.ordinal()]);
			boolean hover = visible && over(x, y, w, h);
			if (tile.style() != null) {
				// Nur die Kachel unter der Maus bewegt sich (spart Leistung)
				context.fillGradient(x, y + 6, x + w, y + h - 6, 0xFF000000 | c[Palette.Role.MENU.ordinal()],
						0xFF000000 | c[Palette.Role.SIDEBAR.ordinal()]);
				MenuStyle.motif(context, tile.style(), x, y, w, h, c[Palette.Role.ACCENT.ordinal()],
						hover && animations() ? System.currentTimeMillis() : 1200);
			}
			Glass.fill(context, x + 4, y + 4, 10, 16, 2, 0xC0000000 | c[Palette.Role.SIDEBAR.ordinal()]);
			Glass.fill(context, x + 17, y + 4, w - 21, 6, 2, 0xFF000000 | c[Palette.Role.ACCENT.ordinal()]);
			Glass.fill(context, x + 17, y + 13, w - 21, 7, 2, 0xC0000000 | c[Palette.Role.BUTTON.ordinal()]);
			centered(context, Settings.lit(tile.name()), x + w / 2, y + 25, w - 6,
					0xFF000000 | c[Palette.Role.TEXT.ordinal()]);
			Glass.outline(context, x, y, w, h, 6, tile.active() ? Glass.ACCENT_LIGHT
					: hover ? Glass.HOVER : 0xFF000000 | c[Palette.Role.BORDER.ordinal()]);
			if (visible) area(x, y, w, h, tile.action());
		}
		context.disableScissor();

		contentBar(context, right + 3, top);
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
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		barDragging = false;
		return super.mouseReleased(click);
	}

	private static int cardHeight(List<Entry> card) {
		return card.stream().mapToInt(Entry::height).sum() + 4;
	}

	private void row(DrawContext context, Entry entry, int x, int y, int w, int clipTop) {
		int h = entry.height();
		// Außerhalb des Scrollbereichs nicht anklickbar
		boolean visible = y + h / 2 >= clipTop && y + h / 2 <= clipTop + viewHeight;
		boolean over = visible && openDropdown == null && over(x, y, w, h);
		if (over && entry.help() != null) tooltip(entry.help());
		float glow = animate("row" + entry.id(), over);
		if (glow > 0) {
			Glass.fill(context, x + 2, y, w - 4, h, 4, Glass.alpha(Glass.HOVER, Math.round(glow * 0x90)));
			int bar = Math.round((h - 8) * glow);
			context.fill(x + 2, y + (h - bar) / 2, x + 4, y + (h + bar) / 2, Glass.ACCENT);
		}

		int end = x + w - 18; // rechts bleibt Platz für den Zurücksetzen-Pfeil
		Glass.icon(context, x + 8, y + (entry.kind() == Kind.SLIDER ? 3 : 6),
				ROW_ICONS.getOrDefault(entry.id(), entry.id()), Glass.SILVER);
		if (visible && entry.action() != null) area(x, y, w - 16, h, entry.action());

		if (entry.kind() == Kind.SLIDER) {
			Text value = Settings.lit(entry.value());
			int valueWidth = Math.min(40, textRenderer.getWidth(value));
			text(context, Settings.lit(entry.label()), x + 22, y + 4, end - x - valueWidth - 26, Glass.TEXT);
			text(context, value, end - valueWidth, y + 4, 40, Glass.MUTED);
			if (visible) {
				slider(context, entry.id(), x + 8, y + 15, end - x - 8, entry.min(), entry.max(), entry.number(),
						v -> Settings.setInt(entry.id(), v));
			}
		} else {
			text(context, Settings.lit(entry.label()), x + 22, y + 7, end - x - box - 26, Glass.TEXT);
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
		if (!input.isEscape()) { // Esc bricht ab
			waitingForKey.setBoundKey(InputUtil.fromKeyCode(input));
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
		waitingForKey = null;
		return true;
	}

	private void resetAll() {
		Settings.reset();
		Feature.reset();
		Position.reset();
		Design.select(Design.KRISTALL);
		Palette.discard();
		SummaryConfig.SELECTED.clear();
		SummaryConfig.save();
		InvseeSummaryClient.openKey.setBoundKey(InvseeSummaryClient.openKey.getDefaultKey());
		InvseeSummaryClient.quickKey.setBoundKey(InvseeSummaryClient.quickKey.getDefaultKey());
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
