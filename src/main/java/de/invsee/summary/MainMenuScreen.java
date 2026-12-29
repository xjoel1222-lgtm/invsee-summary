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

/** Hauptmenü: Seitenleiste mit Kategorien links, rechts alle Funktionen. */
public class MainMenuScreen extends TileScreen {
	private static final int ROW = 21;
	private static final int HEADING = 16;
	private static final int SPACE = 8;

	/** Eine Zeile: Schalter (on), Wert/Pfeil (value) oder Regler (slider). */
	private record Entry(String label, Text help, String value, Feature feature, String setting, boolean slider,
			Runnable action) {}

	private record Section(String name, List<Entry> entries) {}

	private static int category = 0;
	private int scroll = 0;
	private int contentHeight, viewHeight;
	private boolean confirmReset = false;
	private boolean waitingForKey = false;

	public MainMenuScreen(Screen parent) {
		super(Settings.t("Rechnungen Mod", "Calculator Mod"), parent);
	}

	private static Entry open(String label, Runnable action) {
		return new Entry(label, null, "›", null, null, false, action);
	}

	private static Entry feature(Feature f) {
		return new Entry(f.label(), f.help(), null, f, null, false, f::toggle);
	}

	private List<Section> sections() {
		List<Section> list = new ArrayList<>();
		switch (category) {
			case 0 -> {
				list.add(new Section("Invsee Summary", List.of(
						open("Invsee Summary", () -> client.setScreen(new ItemSelectScreen(this, false))),
						feature(Feature.SHOW_PANEL), feature(Feature.OWN_INVENTORY))));
				list.add(new Section("HUD", List.of(
						feature(Feature.HIDE_ZERO), feature(Feature.STACKS),
						open(Settings.s("Pos. & Größe", "Pos. & Size"), () -> client.setScreen(new PositionScreen(this))))));
			}
			case 1 -> list.add(new Section("Combat", List.of(feature(Feature.BLAST_RED))));
			case 2 -> {
				list.add(new Section("Designs", List.of(
						open("Designs", () -> client.setScreen(new DesignScreen(this))),
						new Entry(Settings.s("Textfarbe", "Text color"), Settings.t("Farbe der Zahlen.", "Color of the numbers."),
								Settings.textColorName(), null, null, false, () -> Settings.setInt("textColor",
										(Settings.getInt("textColor", 0) + 1) % Settings.TEXT_COLORS.length)),
						new Entry(Settings.s("Ecken", "Corners"), Settings.t("Runde oder eckige Kästchen.", "Round or square boxes."),
								Settings.getBool("square", false) ? Settings.s("eckig", "square") : Settings.s("rund", "round"),
								null, null, false, () -> Settings.setBool("square", !Settings.getBool("square", false))),
						new Entry("Animation", Settings.t("Kästchen gleiten beim Öffnen herein.", "Boxes slide in when opened."),
								null, null, "animate", false,
								() -> Settings.setBool("animate", !Settings.getBool("animate", true))),
						new Entry(Settings.s("Deckkraft: ", "Opacity: ") + Settings.opacity() + "%", null, null, null,
								null, true, null))));
				list.add(new Section(Settings.s("Schriftart", "Font"), List.of(
						new Entry(Settings.s("Schriftart", "Font"),
								Settings.t("Schrift für die Mod wählen.", "Choose the font of the mod."),
								Fonts.current().label + "  ›", null, null, false,
								() -> client.setScreen(new FontScreen(this))))));
			}
			case 3 -> list.add(new Section("Player", List.of(
					open("Drop-Tweaks", () -> client.setScreen(new ItemSelectScreen(this, true))))));
			default -> list.add(new Section("Settings", List.of(
					new Entry(Settings.s("Sprache", "Language"),
							Settings.t("Sprache der Mod wählen.", "Choose the language of the mod."),
							Languages.current().name() + "  ›", null, null, false,
							() -> client.setScreen(new LanguageScreen(this))),
					new Entry(Settings.s("Taste", "Key"),
							Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu."),
							waitingForKey ? Settings.s("Taste drücken", "Press a key")
									: InvseeSummaryClient.openKey.getBoundKeyLocalizedText().getString(),
							null, null, false, () -> waitingForKey = true),
					open(Settings.s("Menü-Buttons", "Menu buttons"), () -> client.setScreen(new MoveButtonsScreen(this))),
					new Entry(Settings.s("Alles zurücksetzen", "Reset everything"),
							Settings.t("Items, Designs, Position, Taste und Funktionen auf Anfang.",
									"Items, designs, position, key and features back to default."),
							confirmReset ? Settings.s("§cNochmal klicken", "§cClick again") : "!", null, null, false, () -> {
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

	@Override
	protected void draw(DrawContext context) {
		int w = ButtonLayout.windowWidth(width);
		int h = ButtonLayout.windowHeight(height);
		int x = (width - w) / 2;
		int y = (height - h) / 2;
		window(context, x, y, w, h);
		context.fill(x + ButtonLayout.WIDTH + 13, y + 29, x + ButtonLayout.WIDTH + 14, y + h - 8, Glass.LINE);

		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int index = i;
			int[] pos = ButtonLayout.position(i, width, height);
			boolean over = over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT);
			float glow = animate("cat" + i, over);
			if (category == i || glow > 0) {
				Glass.pane(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, glow, category == i);
			}
			Glass.icon(context, pos[0] + 8, pos[1] + 6, ButtonLayout.icon(i), category == i ? Glass.TEXT : Glass.MUTED);
			text(context, Settings.lit(ButtonLayout.label(i)), pos[0] + 24, pos[1] + 7, ButtonLayout.WIDTH - 28,
					category == i ? Glass.TEXT : Glass.SILVER);
			area(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, () -> {
				category = index;
				scroll = 0;
				confirmReset = false;
				waitingForKey = false;
			});
		}

		int left = x + ButtonLayout.WIDTH + 21;
		int right = x + w - 10;
		int top = y + 29;
		viewHeight = h - 36;
		List<Section> sections = sections();
		contentHeight = 0;
		for (Section section : sections) contentHeight += HEADING + section.entries().size() * ROW + SPACE;
		contentHeight -= SPACE;
		scroll = Math.max(0, Math.min(scroll, contentHeight - viewHeight));

		context.enableScissor(left - 1, top, right + 1, top + viewHeight);
		int cursor = top - scroll;
		for (Section section : sections) {
			text(context, Settings.lit(section.name()), left + 2, cursor + 4, right - left - 4, Glass.TEXT);
			context.fill(left + 2, cursor + 14, right - 2, cursor + 15, Glass.LINE);
			cursor += HEADING;
			int height = section.entries().size() * ROW;
			Glass.pane(context, left, cursor, right - left, height, 0, false);
			for (int i = 0; i < section.entries().size(); i++) {
				entry(context, section.entries().get(i), left, cursor + i * ROW, right - left, top);
				if (i > 0) context.fill(left + 8, cursor + i * ROW, right - 8, cursor + i * ROW + 1, Glass.LINE);
			}
			cursor += height + SPACE;
		}
		context.disableScissor();

		if (contentHeight > viewHeight) {
			int thumb = Math.max(16, viewHeight * viewHeight / contentHeight);
			int thumbY = top + (viewHeight - thumb) * scroll / (contentHeight - viewHeight);
			scrollbar(context, right + 3, top, viewHeight, thumbY, thumb, false);
		}
	}

	private void entry(DrawContext context, Entry entry, int x, int y, int w, int clipTop) {
		// Außerhalb des Scrollbereichs nicht anklickbar
		boolean visible = y >= clipTop - ROW / 2 && y + ROW / 2 <= clipTop + viewHeight;
		boolean over = visible && over(x, y, w, ROW);
		float glow = animate("row" + category + entry.label().replaceAll("[0-9]", ""), over);
		if (glow > 0) Glass.fill(context, x + 2, y + 1, w - 4, ROW - 1, (Math.round(glow * 0x20) << 24) | 0xFFFFFF);
		if (over && entry.help() != null) tooltip(entry.help());

		if (entry.slider()) {
			int half = w / 2;
			text(context, Settings.lit(entry.label()), x + 9, y + 7, half - 14, Glass.SILVER);
			if (visible) {
				slider(context, "opacity", x + half, y + 6, w - half - 10, 10, 100, Settings.opacity(),
						v -> Settings.setInt("opacity", v));
			}
			return;
		}

		text(context, Settings.lit(entry.label()), x + 9, y + 7, w / 2 + 16, Glass.SILVER);
		if (entry.feature() != null || entry.setting() != null) {
			boolean on = entry.feature() != null ? entry.feature().on() : Settings.getBool(entry.setting(), true);
			Glass.toggle(context, x + w - 32, y + 5, animate("t" + entry.label(), on));
		} else {
			Text value = Settings.lit(entry.value());
			int valueWidth = Math.min(w / 2 - 30, textRenderer.getWidth(value));
			text(context, value, x + w - 9 - valueWidth, y + 7, w / 2 - 30, Glass.MUTED);
		}
		if (visible) area(x, y, w, ROW, entry.action());
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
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
