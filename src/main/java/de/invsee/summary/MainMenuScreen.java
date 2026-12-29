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
import java.util.Locale;

/** Hauptmenü: Seitenleiste links, Suche oben, Funktionen als Karten. */
public class MainMenuScreen extends TileScreen {
	private static final int ROW = 22;
	private static final int HEADING = 15;
	private static final int SPACE = 8;

	private enum Kind { OPEN, TOGGLE, SELECT, SLIDER, DROPDOWN }

	/** Eine Zeile im Menü. */
	private record Entry(Kind kind, String id, String label, Text help, String value, boolean on, int number, int min,
			int max, Runnable action) {}

	private record Section(String name, List<Entry> entries) {}

	/** Geöffnete Auswahlliste. */
	private record Dropdown(String id, List<String> options, int selected, java.util.function.IntConsumer choose) {}

	private static int category = 0;
	private int scroll = 0;
	private int contentHeight, viewHeight;
	private int winX, winY, winW, winH, box, searchW;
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
		searchW = winW < 340 ? 64 : 96;
		int searchX = winX + winW - searchW - 28;
		// Platz für die Lupe links
		search(searchX + 11, winY + 10, searchW - 11, query, text -> {
			query = text;
			scroll = 0;
			openDropdown = null;
		});
	}

	private static Entry open(String label, Runnable action) {
		return new Entry(Kind.OPEN, label, label, null, "", false, 0, 0, 0, action);
	}

	private static Entry toggle(String id, String label, Text help, boolean on, Runnable action) {
		return new Entry(Kind.TOGGLE, id, label, help, "", on, 0, 0, 0, action);
	}

	private static Entry feature(Feature f) {
		return toggle(f.name(), f.label(), f.help(), f.on(), f::toggle);
	}

	private static Entry select(String id, String label, Text help, String value, Runnable action) {
		return new Entry(Kind.SELECT, id, label, help, value, false, 0, 0, 0, action);
	}

	private Entry dropdown(String id, String label, Text help, List<String> options, int selected,
			java.util.function.IntConsumer choose) {
		if (id.equals(openDropdown)) dropdown = new Dropdown(id, options, selected, choose);
		return new Entry(Kind.DROPDOWN, id, label, help, options.get(selected), false, 0, 0, 0,
				() -> openDropdown = id);
	}

	private static Entry slider(String id, String label, int value, int min, int max) {
		return new Entry(Kind.SLIDER, id, label, null, value + "%", false, value, min, max, null);
	}

	private List<Section> sections(int which) {
		List<Section> list = new ArrayList<>();
		switch (which) {
			case 0 -> {
				list.add(new Section("Invsee Summary", List.of(
						open("Invsee Summary", () -> client.setScreen(new ItemSelectScreen(this, false))),
						feature(Feature.SHOW_PANEL), feature(Feature.OWN_INVENTORY))));
				list.add(new Section("HUD", List.of(
						feature(Feature.HIDE_ZERO), feature(Feature.STACKS),
						slider("scale", Settings.s("Größe", "Size"), Settings.scale(), 50, 200),
						open(Settings.s("Pos. & Größe", "Pos. & Size"), () -> client.setScreen(new PositionScreen(this))))));
			}
			case 1 -> list.add(new Section("Combat", List.of(feature(Feature.BLAST_RED))));
			case 2 -> {
				List<String> colors = new ArrayList<>();
				for (int i = 0; i < Settings.TEXT_COLORS.length; i++) colors.add(Settings.colorName(i));
				List<String> themes = new ArrayList<>();
				for (Theme theme : Theme.values()) themes.add(theme.label());
				list.add(new Section(Settings.s("Menü-Design", "Menu design"), List.of(
						dropdown("theme", Settings.s("Menü-Design", "Menu design"),
								Settings.t("Farbstil des ganzen Menüs.", "Color style of the whole menu."), themes,
								Theme.current().ordinal(), i -> Settings.setInt("theme", i)))));
				list.add(new Section("Designs", List.of(
						open("Designs", () -> client.setScreen(new DesignScreen(this))),
						dropdown("color", Settings.s("Textfarbe", "Text color"),
								Settings.t("Farbe der Zahlen.", "Color of the numbers."), colors,
								Math.floorMod(Settings.getInt("textColor", 0), colors.size()),
								i -> Settings.setInt("textColor", i)),
						dropdown("corners", Settings.s("Ecken", "Corners"),
								Settings.t("Runde oder eckige Kästchen.", "Round or square boxes."),
								List.of(Settings.s("rund", "round"), Settings.s("eckig", "square")),
								Settings.getBool("square", false) ? 1 : 0, i -> Settings.setBool("square", i == 1)),
						toggle("animate", "Animation",
								Settings.t("Kästchen gleiten beim Öffnen herein.", "Boxes slide in when opened."),
								Settings.getBool("animate", true),
								() -> Settings.setBool("animate", !Settings.getBool("animate", true))),
						slider("opacity", Settings.s("Deckkraft", "Opacity"), Settings.opacity(), 10, 100))));
				list.add(new Section(Settings.s("Schriftart", "Font"), List.of(
						select("font", Settings.s("Schriftart", "Font"),
								Settings.t("Schrift für die Mod wählen.", "Choose the font of the mod."),
								Fonts.current().label, () -> client.setScreen(new FontScreen(this))))));
			}
			case 3 -> list.add(new Section("Player", List.of(
					open("Drop-Tweaks", () -> client.setScreen(new ItemSelectScreen(this, true))))));
			default -> list.add(new Section("Settings", List.of(
					select("language", Settings.s("Sprache", "Language"),
							Settings.t("Sprache der Mod wählen.", "Choose the language of the mod."),
							Languages.current().name(), () -> client.setScreen(new LanguageScreen(this))),
					select("key", Settings.s("Taste", "Key"),
							Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu."),
							waitingForKey ? Settings.s("Taste drücken", "Press a key")
									: InvseeSummaryClient.openKey.getBoundKeyLocalizedText().getString(),
							() -> {
								waitingForKey = true;
								setFocused(null);
							}),
					open(Settings.s("Menü-Buttons", "Menu buttons"), () -> client.setScreen(new MoveButtonsScreen(this))),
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
							}))));
		}
		return list;
	}

	/** Ohne Suche die gewählte Kategorie, sonst Treffer aus allen. */
	private List<Section> visibleSections() {
		String q = query.toLowerCase(Locale.ROOT).trim();
		if (q.isEmpty()) return sections(category);
		List<Section> found = new ArrayList<>();
		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			for (Section section : sections(i)) {
				List<Entry> hits = section.entries().stream()
						.filter(e -> e.label().toLowerCase(Locale.ROOT).contains(q)).toList();
				if (!hits.isEmpty()) found.add(new Section(section.name(), hits));
			}
		}
		return found;
	}

	private void sidebar(DrawContext context) {
		int x = winX;
		int y = winY;
		int side = ButtonLayout.WIDTH + 14;
		Glass.fill(context, x + 1, y + 1, side - 1, winH - 2, 9, 0x10FFFFFF);
		context.fill(x + side, y + 1, x + side + 1, y + winH - 1, Glass.LINE);

		text(context, Settings.lit("VISUALS"), x + 10, y + 87, side - 16, Glass.MUTED);
		text(context, Settings.lit("MISC"), x + 10, y + 124, side - 16, Glass.MUTED);

		// Spielerkarte unten
		if (winH >= 195) {
			int cardY = y + winH - 34;
			Glass.fill(context, x + 7, cardY, ButtonLayout.WIDTH, 27, 13, 0x1CFFFFFF);
			Glass.outline(context, x + 7, cardY, ButtonLayout.WIDTH, 27, 13, 0x30FFFFFF);
			Glass.fill(context, x + 10, cardY + 3, 21, 21, 10, 0x30FFFFFF);
			Glass.icon(context, x + 16, cardY + 9, Glass.PERSON, Glass.ACCENT_LIGHT);
			text(context, Settings.lit(client.getSession().getUsername()), x + 35, cardY + 5, ButtonLayout.WIDTH - 34,
					Glass.TEXT);
			text(context, Settings.lit("NoRisk"), x + 35, cardY + 15, ButtonLayout.WIDTH - 34, Glass.MUTED);
		}

		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int index = i;
			int[] pos = ButtonLayout.position(i, width, height);
			boolean active = category == i && query.isBlank();
			float glow = animate("cat" + i, over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT));
			if (active || glow > 0) {
				Glass.pane(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, glow, active);
			}
			if (active) { // leuchtender Strich rechts
				Glass.fill(context, pos[0] + ButtonLayout.WIDTH - 4, pos[1] + 3, 3, ButtonLayout.HEIGHT - 6, 1,
						Glass.ACCENT_LIGHT);
			}
			Glass.icon(context, pos[0] + 8, pos[1] + 6, ButtonLayout.icon(i), active ? Glass.ACCENT_LIGHT : Glass.MUTED);
			text(context, Settings.lit(ButtonLayout.label(i)), pos[0] + 24, pos[1] + 7, ButtonLayout.WIDTH - 32,
					active ? Glass.TEXT : Glass.SILVER);
			area(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, () -> {
				category = index;
				scroll = 0;
				confirmReset = false;
				waitingForKey = false;
				openDropdown = null;
			});
		}
	}

	private void header(DrawContext context, int left) {
		Glass.pane(context, left, winY + 7, 24, 24, 0, false);
		Glass.icon(context, left + 8, winY + 15, ButtonLayout.icon(category), Glass.ACCENT_LIGHT);
		int searchX = winX + winW - searchW - 28;
		int room = searchX - left - 34;
		text(context, Settings.lit(ButtonLayout.label(category)), left + 30, winY + 10, room, Glass.TEXT);
		if (room >= 90) {
			text(context, Settings.t("Stell alles ein, wie du willst", "Configure your experience"), left + 30,
					winY + 21, room, Glass.MUTED);
		}
		Glass.pane(context, searchX, winY + 10, searchW, 18, 0, false);
		Glass.icon(context, searchX + 6, winY + 15, Glass.LENS, Glass.MUTED);
		closeButton(context, winX + winW - 21, winY + 11);
	}

	@Override
	protected void draw(DrawContext context) {
		Glass.window(context, winX, winY, winW, winH);
		dropdown = null;
		sidebar(context);

		int left = winX + ButtonLayout.WIDTH + 23;
		int right = winX + winW - 11;
		int top = winY + 38;
		viewHeight = winH - 45;
		header(context, left);
		box = Math.min(92, (right - left) * 45 / 100);

		List<Section> sections = visibleSections();
		contentHeight = 0;
		for (Section section : sections) contentHeight += HEADING + section.entries().size() * ROW + 4 + SPACE;
		contentHeight -= SPACE;
		scroll = Math.max(0, Math.min(scroll, contentHeight - viewHeight));

		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		int cursor = top - scroll;
		for (Section section : sections) {
			text(context, Settings.lit(section.name()), left + 1, cursor + 3, right - left - 4, Glass.SILVER);
			cursor += HEADING;
			int height = section.entries().size() * ROW + 4;
			Glass.pane(context, left, cursor, right - left, height, 0, false);
			for (int i = 0; i < section.entries().size(); i++) {
				int rowY = cursor + 2 + i * ROW;
				if (i > 0) context.fill(left + 7, rowY, right - 7, rowY + 1, Glass.LINE);
				entry(context, section.entries().get(i), left, rowY, right - left, top);
			}
			cursor += height + SPACE;
		}
		context.disableScissor();

		if (contentHeight > viewHeight) {
			int thumb = Math.max(16, viewHeight * viewHeight / contentHeight);
			int thumbY = top + (viewHeight - thumb) * scroll / (contentHeight - viewHeight);
			scrollbar(context, right + 3, top, viewHeight, thumbY, thumb, false);
		}
		int previewW = Preview.width(width, winW);
		Preview.draw(context, winX + winW + 4, winY, previewW, winH, height);
		if (dropdown != null) popup(context);
	}

	private void entry(DrawContext context, Entry entry, int x, int y, int w, int clipTop) {
		// Außerhalb des Scrollbereichs nicht anklickbar
		boolean visible = y + ROW / 2 >= clipTop && y + ROW / 2 <= clipTop + viewHeight;
		boolean over = visible && openDropdown == null && over(x, y, w, ROW);
		float glow = animate("row" + entry.id(), over);
		if (glow > 0) Glass.fill(context, x + 2, y + 1, w - 4, ROW - 1, 4, (Math.round(glow * 0x16) << 24) | 0xFFFFFF);
		if (over && entry.help() != null) tooltip(entry.help());
		text(context, Settings.lit(entry.label()), x + 9, y + 7, w - box - 24, Glass.TEXT);

		int end = x + w - 8;
		switch (entry.kind()) {
			case TOGGLE -> Glass.toggle(context, end - 24, y + 5, animate("t" + entry.id(), entry.on()));
			case OPEN -> {
				Glass.pane(context, end - 24, y + 3, 24, 16, glow, false);
				context.drawTextWithShadow(textRenderer, "›", end - 14, y + 7, Glass.SILVER);
			}
			case SELECT, DROPDOWN -> {
				Glass.pane(context, end - box, y + 3, box, 17, glow, false);
				text(context, Settings.lit(entry.value()), end - box + 7, y + 7, box - 22, Glass.SILVER);
				Glass.icon(context, end - 11, y + 10, Glass.CHEVRON, Glass.MUTED);
				if (entry.id().equals(openDropdown)) {
					dropdownX = end - box;
					dropdownY = y + 21;
				}
			}
			case SLIDER -> {
				Text value = Settings.lit(entry.value());
				text(context, value, end - box - 6 - Math.min(34, textRenderer.getWidth(value)), y + 7, 34, Glass.SILVER);
				if (visible) {
					slider(context, entry.id(), end - box, y + 6, box, entry.min(), entry.max(), entry.number(),
							v -> Settings.setInt(entry.id(), v));
				}
			}
		}
		if (visible && entry.action() != null) area(x, y, w, ROW, entry.action());
	}

	private void popup(DrawContext context) {
		// Klick daneben schließt die Liste
		area(0, 0, width, height, () -> openDropdown = null);
		int count = dropdown.options().size();
		int h = count * 13 + 4;
		int y = Math.max(2, Math.min(dropdownY, height - h - 2));
		Glass.fill(context, dropdownX, y, box, h, 6, 0xF82A2740);
		Glass.outline(context, dropdownX, y, box, h, 6, 0x60FFFFFF);
		for (int i = 0; i < count; i++) {
			int index = i;
			int rowY = y + 2 + i * 13;
			boolean over = over(dropdownX, rowY, box, 13);
			if (over) Glass.fill(context, dropdownX + 2, rowY, box - 4, 13, 4, Glass.accent(0x50));
			text(context, Settings.lit(dropdown.options().get(i)), dropdownX + 7, rowY + 3, box - 14,
					i == dropdown.selected() ? Glass.ACCENT_LIGHT : Glass.SILVER);
			java.util.function.IntConsumer choose = dropdown.choose();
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
