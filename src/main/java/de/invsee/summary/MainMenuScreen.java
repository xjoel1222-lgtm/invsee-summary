package de.invsee.summary;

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

/** Hauptmenü: Seitenleiste mit Suche, Reiter oben, Einstellungen als Karten. */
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

	/** Geöffnete Auswahlliste. */
	private record Dropdown(List<String> options, int selected, IntConsumer choose) {}

	/** Welches Icon zu welcher Einstellung gehört. */
	private static final Map<String, String> ROW_ICONS = Map.ofEntries(
			Map.entry("SHOW_PANEL", "panel"), Map.entry("OWN_INVENTORY", "inventory"),
			Map.entry("HIDE_ZERO", "hidezero"), Map.entry("STACKS", "stacks"),
			Map.entry("BLAST_RED", "blast"), Map.entry("TURTLE_BLUE", "turtle"),
			Map.entry("GAPPLE_GOLD", "gapple"), Map.entry("SHOW_ENEMY_HEALTH", "player"));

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
	private boolean waitingForKey = false;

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
		search(winX + 18, winY + 28, ButtonLayout.WIDTH - 11, query, text -> {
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
				list.add(new Section("Invsee Summary", List.of(
						List.of(open("items", "Invsee Summary", () -> client.setScreen(new ItemSelectScreen(this, false)))),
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
				List<String> themes = new ArrayList<>();
				for (Theme theme : Theme.values()) themes.add(theme.label());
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
				list.add(new Section(Settings.s("Menü-Design", "Menu design"), List.of(List.of(
						choice(Kind.DROPDOWN, "theme", Settings.s("Menü-Design", "Menu design"),
								Settings.t("Farbstil des ganzen Menüs.", "Color style of the whole menu."), themes,
								Theme.current().ordinal(), Theme.BLAU.ordinal(), i -> Settings.setInt("theme", i))))));
				list.add(new Section(Settings.s("Schriftart", "Font"), List.of(List.of(
						select("font", Settings.s("Schriftart", "Font"),
								Settings.t("Schrift für die Mod wählen.", "Choose the font of the mod."),
								Fonts.current().label, () -> client.setScreen(new FontScreen(this)),
								Fonts.current() != Fonts.MODERN ? () -> Settings.setInt("font", Fonts.MODERN.ordinal()) : null)))));
			}
			case 3 -> list.add(new Section("Player", List.of(List.of(
					open("lock", "Drop-Tweaks", () -> client.setScreen(new ItemSelectScreen(this, true)))))));
			default -> list.add(new Section("Settings", List.of(
					List.of(select("language", Settings.s("Sprache", "Language"),
									Settings.t("Sprache der Mod wählen.", "Choose the language of the mod."),
									Languages.current().name(), () -> client.setScreen(new LanguageScreen(this)), null),
							select("key", Settings.s("Taste", "Key"),
									Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu."),
									waitingForKey ? Settings.s("Taste drücken", "Press a key")
											: InvseeSummaryClient.openKey.getBoundKeyLocalizedText().getString(),
									() -> {
										waitingForKey = true;
										setFocused(null);
									}, null)),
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
		scroll = 0;
		confirmReset = false;
		waitingForKey = false;
		openDropdown = null;
	}

	private void sidebar(DrawContext context) {
		text(context, Fonts.heading(title.getString()), winX + 9, winY + 11, ButtonLayout.WIDTH + 2, Glass.TEXT);
		Glass.pane(context, winX + 7, winY + 23, ButtonLayout.WIDTH, 18, 0, false);
		Glass.icon(context, winX + 12, winY + 27, Glass.LENS, Glass.MUTED);
		text(context, Settings.lit("MOD"), winX + 10, winY + 50, 80, Glass.MUTED);
		text(context, Settings.lit("SYSTEM"), winX + 10, winY + 125, 80, Glass.MUTED);

		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int index = i;
			int[] pos = ButtonLayout.position(i, width, height);
			boolean active = category == i && query.isBlank();
			float glow = animate("cat" + i, over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT));
			if (active) {
				Glass.fill(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, 6, Glass.accent(0x48));
			} else if (glow > 0) {
				Glass.fill(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, 6,
						(Math.round(glow * 0x18) << 24) | 0xFFFFFF);
			}
			Glass.icon(context, pos[0] + 7, pos[1] + 5, ButtonLayout.icon(i), Glass.TEXT);
			text(context, Settings.lit(ButtonLayout.label(i)), pos[0] + 22, pos[1] + 6, ButtonLayout.WIDTH - 26,
					Glass.TEXT);
			area(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, () -> select(index));
		}
	}

	/** Reiter mit farbigem Strich unter dem gewählten. */
	private void tabs(DrawContext context, int left, int right) {
		boolean searching = !query.isBlank();
		List<Section> own = searching ? List.of() : sections(category);
		int gear = right - 30;
		int room = gear - left - 4;
		int x = left;
		int natural = own.stream().mapToInt(s -> textRenderer.getWidth(Settings.lit(s.name()))).sum();
		float fit = Math.min(1f, (room - own.size() * 8) / (float) Math.max(1, natural));
		for (int i = 0; i < own.size(); i++) {
			int index = i;
			Text name = Settings.lit(own.get(i).name());
			int w = Math.round(textRenderer.getWidth(name) * fit);
			boolean over = over(x, winY + 7, w, 16);
			text(context, name, x, winY + 11, w, i == tab || over ? Glass.TEXT : Glass.MUTED);
			if (i == tab) context.fill(x, winY + 22, x + w, winY + 24, Glass.ACCENT);
			area(x, winY + 7, w, 16, () -> {
				tab = index;
				scroll = 0;
				openDropdown = null;
			});
			x += w + 8;
		}
		context.fill(left, winY + 24, right, winY + 25, Glass.LINE);
		// Zahnrad springt zu den Einstellungen
		boolean over = over(gear - 2, winY + 6, 13, 13);
		Glass.icon(context, gear, winY + 8, Glass.GEAR, over ? Glass.TEXT : Glass.MUTED);
		area(gear - 2, winY + 6, 13, 13, () -> select(4));
		closeButton(context, right - 14, winY + 5);
	}

	@Override
	protected int[] previewWindow() {
		return new int[]{winX, winY, winW, winH};
	}

	@Override
	protected void draw(DrawContext context) {
		Glass.window(context, winX, winY, winW, winH);
		dropdown = null;
		sidebar(context);

		int left = winX + ButtonLayout.WIDTH + 16;
		int right = winX + winW - 9;
		context.fill(left - 8, winY + 8, left - 7, winY + winH - 8, Glass.LINE);
		box = Math.min(92, (right - left) * 44 / 100);
		tabs(context, left, right);

		List<Section> sections = visibleSections();
		int top = winY + 29;
		if (query.isBlank() && !sections.isEmpty()) {
			text(context, Fonts.heading(sections.get(0).name()), left, top + 2, right - left, Glass.TEXT);
			text(context, Settings.t("Änderungen gelten sofort.", "Changes apply immediately."), left, top + 13,
					right - left, Glass.MUTED);
			top += 27;
		}
		viewHeight = winY + winH - 7 - top;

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

		if (contentHeight > viewHeight) {
			int thumb = Math.max(16, viewHeight * viewHeight / contentHeight);
			int thumbY = top + (viewHeight - thumb) * scroll / (contentHeight - viewHeight);
			scrollbar(context, right + 3, top, viewHeight, thumbY, thumb, false);
		}
		if (dropdown != null) popup(context);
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
		if (glow > 0) Glass.fill(context, x + 2, y, w - 4, h, 4, (Math.round(glow * 0x10) << 24) | 0xFFFFFF);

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
			if (i == entry.number()) Glass.fill(context, x + i * part + 1, y + 1, part - 2, 15, 5, Glass.ACCENT);
			centered(context, Settings.lit(entry.options().get(i)), x + i * part + part / 2, y + 5, part - 4, Glass.TEXT);
			if (visible) area(x + i * part, y, part, 17, () -> entry.choose().accept(index));
		}
	}

	private void popup(DrawContext context) {
		// Klick daneben schließt die Liste
		area(0, 0, width, height, () -> openDropdown = null);
		int count = dropdown.options().size();
		int h = count * 13 + 4;
		int y = Math.max(2, Math.min(dropdownY, height - h - 2));
		Glass.fill(context, dropdownX, y, box, h, 6, 0xFA1D1E24);
		Glass.outline(context, dropdownX, y, box, h, 6, 0x50FFFFFF);
		IntConsumer choose = dropdown.choose();
		for (int i = 0; i < count; i++) {
			int index = i;
			int rowY = y + 2 + i * 13;
			if (over(dropdownX, rowY, box, 13)) {
				Glass.fill(context, dropdownX + 2, rowY, box - 4, 13, 4, Glass.accent(0x60));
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
		if (!waitingForKey) return super.keyPressed(input);
		if (!input.isEscape()) { // Esc bricht ab
			InvseeSummaryClient.openKey.setBoundKey(InputUtil.fromKeyCode(input));
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
		waitingForKey = false;
		return true;
	}

	private void resetAll() {
		Settings.reset();
		Feature.reset();
		Position.reset();
		Design.select(Design.KRISTALL);
		SummaryConfig.SELECTED.clear();
		SummaryConfig.save();
		InvseeSummaryClient.openKey.setBoundKey(InvseeSummaryClient.openKey.getDefaultKey());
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
