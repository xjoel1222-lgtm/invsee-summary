package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;

import java.util.List;

/** Farbeditor: Farbfelder, Color Picker, RGB-Regler, HEX-Feld und eigene Themes. */
public class ColorEditorScreen extends TileScreen {
	private static final int SV_W = 118, SV_H = 78;

	private Palette.Role role = Palette.Role.ACCENT;
	private TextFieldWidget hexField, nameField;
	private int winX, winY, winW, winH;
	private float hue, saturation, brightness;
	private int pickerRgb = -1, hexRgb = -1;
	private int dragging; // 0 = nichts, 1 = Farbfeld, 2 = Farbton
	private int listScroll;
	private String name;
	private String status = "";
	private String confirmDelete;

	public ColorEditorScreen(Screen parent) {
		super(Settings.t("Farb-Editor", "Color editor"), parent);
		name = Palette.active();
	}

	@Override
	protected void init() {
		winW = Math.min(440, width - 8);
		winH = Math.min(252, height - 8);
		winX = (width - winW) / 2;
		winY = (height - winH) / 2;
		pickerRgb = -1;
		hexRgb = -1;
		hexField = field(winX + 156, winY + 113, 96, 7, "");
		hexField.setChangedListener(value -> {
			Integer rgb = Palette.parseHex(value);
			if (rgb != null && rgb != Palette.get(role)) Palette.set(role, rgb);
		});
		nameField = field(winX + 132, winY + 184, 118, 24, name);
		nameField.setPlaceholder(Settings.t("Theme-Name", "Theme name"));
		nameField.setChangedListener(value -> name = value);
	}

	// ---- Zeichnen ----

	@Override
	protected void draw(DrawContext context) {
		window(context, winX, winY, winW, winH);
		roles(context);
		picker(context);
		preview(context, winX + 262, winY + 27, winW - 270, 72);
		themes(context, winX + 262, winY + 103, winW - 270);
		buttons(context);
	}

	/** Die neun Farbfelder links. */
	private void roles(DrawContext context) {
		Palette.Role[] roles = Palette.Role.values();
		for (int i = 0; i < roles.length; i++) {
			Palette.Role entry = roles[i];
			int x = winX + 8;
			int y = winY + 27 + i * 19;
			card(context, x, y, 112, 17, entry == role, () -> {
				role = entry;
				status = "";
				confirmDelete = null;
			});
			Glass.fill(context, x + 4, y + 3, 11, 11, 3, 0xFF000000 | Palette.get(entry));
			Glass.outline(context, x + 4, y + 3, 11, 11, 3, Glass.alpha(Glass.TEXT, 0x80));
			text(context, Settings.lit(entry.label()), x + 20, y + 5, 88, Glass.TEXT);
		}
	}

	private void picker(DrawContext context) {
		int x = winX + 126;
		int y = winY + 27;
		if (dragging == 1) {
			saturation = clamp((mouseX - x) / (float) (SV_W - 1));
			brightness = 1 - clamp((mouseY - y) / (float) (SV_H - 1));
			apply();
		} else if (dragging == 2) {
			hue = Math.min(0.999f, clamp((mouseY - y) / (float) (SV_H - 1)));
			apply();
		}
		sync();

		// Farbfeld: nach rechts kräftiger, nach unten dunkler
		for (int i = 0; i < SV_W; i += 2) {
			int top = 0xFF000000 | hsv(hue, i / (float) (SV_W - 2), 1);
			context.fillGradient(x + i, y, x + i + 2, y + SV_H, top, 0xFF000000);
		}
		int markX = x + Math.round(saturation * (SV_W - 1));
		int markY = y + Math.round((1 - brightness) * (SV_H - 1));
		context.drawStrokedRectangle(markX - 3, markY - 3, 7, 7, 0xFF000000);
		context.drawStrokedRectangle(markX - 2, markY - 2, 5, 5, 0xFFFFFFFF);

		int barX = x + SV_W + 4;
		for (int i = 0; i < 6; i++) {
			context.fillGradient(barX, y + i * SV_H / 6, barX + 8, y + (i + 1) * SV_H / 6,
					0xFF000000 | hsv(i / 6f, 1, 1), 0xFF000000 | hsv((i + 1) / 6f, 1, 1));
		}
		int hueY = y + Math.round(hue * (SV_H - 1));
		context.drawStrokedRectangle(barX - 1, hueY - 2, 10, 5, 0xFFFFFFFF);

		Glass.pane(context, x, winY + 108, 130, 17, 0, false);
		text(context, Settings.lit("HEX"), x + 6, winY + 113, 24, Glass.MUTED);

		String[] channels = {"R", "G", "B"};
		for (int i = 0; i < 3; i++) {
			int shift = 16 - i * 8;
			int value = (Palette.get(role) >> shift) & 0xFF;
			int rowY = winY + 131 + i * 14;
			text(context, Settings.lit(channels[i] + " " + value), x, rowY + 1, 30, Glass.SILVER);
			slider(context, "rgb" + i, x + 34, rowY, 96, 0, 255, value,
					v -> Palette.set(role, (Palette.get(role) & ~(0xFF << shift)) | (v << shift)));
		}
		text(context, Settings.lit(status.isEmpty() && Palette.unsaved() ? Settings.s("Nicht gespeichert", "Not saved yet") : status),
				x, winY + 171, 130, Glass.MUTED);
		Glass.pane(context, x, winY + 179, 130, 17, 0, false);
	}

	/** Kleines Abbild des Menüs, damit man alle Farben auf einmal sieht. */
	private void preview(DrawContext context, int x, int y, int w, int h) {
		Glass.fill(context, x, y, w, h, 6, 0xFF000000 | Palette.get(Palette.Role.BACKGROUND));
		Glass.fill(context, x + 4, y + 4, w - 8, h - 8, 6, 0xFF000000 | Palette.get(Palette.Role.MENU));
		Glass.fill(context, x + 7, y + 7, 40, h - 14, 4, 0xFF000000 | Palette.get(Palette.Role.SIDEBAR));
		Glass.fill(context, x + 10, y + 11, 34, 11, 3, Glass.SELECT);
		text(context, Settings.lit("Items"), x + 14, y + 13, 28, Glass.ON_SELECT);
		text(context, Settings.lit(Settings.s("Kampf", "Combat")), x + 14, y + 28, 28, Glass.TEXT);
		int left = x + 52;
		int room = w - 60;
		text(context, Settings.t("Vorschau", "Preview"), left, y + 9, room, Glass.TEXT);
		Glass.fill(context, left, y + 21, room, 14, 4, 0xFF000000 | Palette.get(Palette.Role.BUTTON));
		text(context, Settings.lit("Button"), left + 5, y + 24, room - 10, Glass.TEXT);
		Glass.fill(context, left, y + 38, room, 14, 4, 0xFF000000 | Palette.get(Palette.Role.HOVER));
		text(context, Settings.lit("Hover"), left + 5, y + 41, room - 10, Glass.TEXT);
		Glass.toggle(context, left, y + 54, 1);
		Glass.toggle(context, left + 28, y + 54, 0);
		Glass.outline(context, x + 4, y + 4, w - 8, h - 8, 6, 0xFF000000 | Palette.get(Palette.Role.BORDER));
	}

	/** Liste der eigenen Themes: Klick wählt, x löscht (zweimal klicken). */
	private void themes(DrawContext context, int x, int y, int w) {
		text(context, Settings.t("Eigene Themes", "My themes"), x, y, w, Glass.TEXT);
		List<String> names = Palette.names();
		if (names.isEmpty()) {
			text(context, Settings.t("Noch keine gespeichert.", "Nothing saved yet."), x, y + 14, w, Glass.MUTED);
			return;
		}
		int rows = 6;
		listScroll = Math.max(0, Math.min(listScroll, names.size() - rows));
		int max = names.size() - rows;
		if (max > 0) {
			int track = rows * 15 - 1;
			dragScrollbar(context, x + w + 1, y + 11, track, Math.max(12, track * rows / names.size()), listScroll, max,
					v -> listScroll = v);
		}
		for (int i = listScroll; i < names.size() && i < listScroll + rows; i++) {
			String entry = names.get(i);
			int rowY = y + 11 + (i - listScroll) * 15;
			boolean active = entry.equalsIgnoreCase(Palette.active()) && !Palette.unsaved();
			card(context, x, rowY, w - 15, 14, active, () -> {
				Palette.select(entry);
				name = entry;
				nameField.setText(entry);
				confirmDelete = null;
			});
			text(context, Settings.lit(entry), x + 5, rowY + 3, w - 25, Glass.TEXT);
			boolean sure = entry.equals(confirmDelete);
			card(context, x + w - 13, rowY, 13, 14, sure, () -> {
				if (sure) {
					Palette.delete(entry);
					confirmDelete = null;
				} else {
					confirmDelete = entry;
					status = Settings.s("Nochmal x = löschen", "Click x again to delete");
				}
			});
			Glass.icon(context, x + w - 11, rowY + 3, Glass.CROSS, sure ? Glass.ACCENT_LIGHT : Glass.MUTED);
		}
	}

	private void buttons(DrawContext context) {
		int w = (winW - 16 - 4 * 4) / 5;
		int y = winY + winH - 23;
		button(context, winX + 8, y, w, 18, Settings.t("Speichern", "Save"), Palette.unsaved(), () -> {
			name = Palette.save(name);
			nameField.setText(name);
			status = Settings.s("Gespeichert.", "Saved.");
		});
		button(context, winX + 8 + (w + 4), y, w, 18, Settings.t("Zurücksetzen", "Reset"), false, () -> {
			Palette.reset();
			status = Settings.s("Standardfarben.", "Default colors.");
		});
		button(context, winX + 8 + 2 * (w + 4), y, w, 18, Settings.t("Import", "Import"), false, () -> {
			String imported = Palette.importText(client.keyboard.getClipboard());
			if (imported == null) {
				status = Settings.s("Kein Theme kopiert.", "No theme in clipboard.");
				return;
			}
			name = imported;
			nameField.setText(imported);
			status = Settings.s("Importiert.", "Imported.");
		});
		button(context, winX + 8 + 3 * (w + 4), y, w, 18, Settings.t("Export", "Export"), false, () -> {
			client.keyboard.setClipboard(Palette.export(name.isBlank() ? "Theme" : name));
			status = Settings.s("Kopiert (Strg+V).", "Copied (Ctrl+V).");
		});
		button(context, winX + 8 + 4 * (w + 4), y, w, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	// ---- Farbe ----

	/** Hält Picker und HEX-Feld passend zur gewählten Farbe. */
	private void sync() {
		int rgb = Palette.get(role);
		if (rgb != pickerRgb) {
			pickerRgb = rgb;
			int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
			int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
			brightness = max / 255f;
			saturation = max == 0 ? 0 : (max - min) / (float) max;
			if (max != min) { // bei Grau bleibt der alte Farbton
				float d = max - min;
				float h = max == r ? (g - b) / d : max == g ? 2 + (b - r) / d : 4 + (r - g) / d;
				hue = (h / 6 + 1) % 1;
			}
		}
		if (rgb != hexRgb) {
			hexRgb = rgb;
			Integer typed = Palette.parseHex(hexField.getText());
			if (typed == null || typed != rgb) hexField.setText("#" + Palette.hex(rgb));
		}
	}

	/** Übernimmt die Werte aus dem Picker. */
	private void apply() {
		int rgb = hsv(hue, saturation, brightness);
		pickerRgb = rgb;
		Palette.set(role, rgb);
	}

	private static float clamp(float value) {
		return Math.max(0, Math.min(1, value));
	}

	private static int hsv(float h, float s, float v) {
		int rgb = 0;
		for (int n : new int[]{5, 3, 1}) {
			float k = (n + h * 6) % 6;
			float part = v - v * s * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			rgb = (rgb << 8) | Math.round(part * 255);
		}
		return rgb;
	}

	// ---- Maus ----

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			if (over(winX + 126, winY + 27, SV_W, SV_H)) {
				dragging = 1;
				return true;
			}
			if (over(winX + 126 + SV_W + 3, winY + 27, 10, SV_H)) {
				dragging = 2;
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = 0;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		listScroll -= (int) Math.signum(vertical);
		return true;
	}
}
