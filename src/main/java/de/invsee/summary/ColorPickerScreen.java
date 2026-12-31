package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;

import java.util.function.IntConsumer;

/** Farbwähler: Farbfeld, Farbton-Leiste, R/G/B und HEX. Änderungen wirken sofort. */
public class ColorPickerScreen extends TileScreen {
	private static final int W = 252, H = 168, SV = 118;

	private final IntConsumer apply;
	private final int before;
	private int rgb;
	private float hue, saturation, brightness;
	private int dragging; // 0 = nichts, 1 = Farbfeld, 2 = Farbton
	private final TextFieldWidget[] channels = new TextFieldWidget[3];
	private TextFieldWidget hex;
	private boolean syncing;

	public ColorPickerScreen(Screen parent, int initial, IntConsumer apply) {
		super(Settings.t("Farbe", "Color"), parent);
		this.apply = apply;
		this.before = initial & 0xFFFFFF;
		this.rgb = before;
		fromRgb();
	}

	private int winX() {
		return (width - W) / 2;
	}

	private int winY() {
		return Math.max(2, (height - H) / 2);
	}

	@Override
	protected boolean focusSearch() {
		return false;
	}

	@Override
	protected void init() {
		int x = winX() + 170;
		for (int i = 0; i < 3; i++) {
			int index = i;
			channels[i] = field(x + 5, winY() + 34 + i * 19, 60, 3, "");
			channels[i].setChangedListener(value -> {
				if (syncing || !value.matches("[0-9]{1,3}")) return;
				int shift = 16 - index * 8;
				set((rgb & ~(0xFF << shift)) | (Math.min(255, Integer.parseInt(value)) << shift), channels[index]);
			});
		}
		hex = field(x + 5, winY() + 91, 60, 7, "");
		hex.setChangedListener(value -> {
			Integer typed = Palette.parseHex(value);
			if (!syncing && typed != null) set(typed, hex);
		});
		write(null);
	}

	@Override
	protected void draw(DrawContext context) {
		int x = winX(), y = winY();
		window(context, x, y, W, H);
		int px = x + 8, py = y + 29;
		if (dragging == 1) {
			saturation = clamp((mouseX - px) / (float) (SV - 1));
			brightness = 1 - clamp((mouseY - py) / (float) (SV - 1));
			fromPicker();
		} else if (dragging == 2) {
			hue = Math.min(0.999f, clamp((mouseY - py) / (float) (SV - 1)));
			fromPicker();
		}

		// Farbfeld: nach rechts kräftiger, nach unten dunkler
		for (int i = 0; i < SV; i += 2) {
			context.fillGradient(px + i, py, px + i + 2, py + SV, 0xFF000000 | hsv(hue, i / (float) (SV - 2), 1), 0xFF000000);
		}
		int markX = px + Math.round(saturation * (SV - 1));
		int markY = py + Math.round((1 - brightness) * (SV - 1));
		context.drawStrokedRectangle(markX - 3, markY - 3, 7, 7, 0xFF000000);
		context.drawStrokedRectangle(markX - 2, markY - 2, 5, 5, 0xFFFFFFFF);

		int barX = px + SV + 6;
		for (int i = 0; i < 6; i++) {
			context.fillGradient(barX, py + i * SV / 6, barX + 10, py + (i + 1) * SV / 6,
					0xFF000000 | hsv(i / 6f, 1, 1), 0xFF000000 | hsv((i + 1) / 6f, 1, 1));
		}
		context.drawStrokedRectangle(barX - 1, py + Math.round(hue * (SV - 1)) - 2, 12, 5, 0xFFFFFFFF);

		String[] names = {"R", "G", "B", "#"};
		for (int i = 0; i < 4; i++) {
			int rowY = y + 30 + i * 19;
			text(context, Settings.lit(names[i]), x + 157, rowY + 4, 10, Glass.TEXT);
			Glass.pane(context, x + 170, rowY, 74, 16, 0, false);
		}
		context.fill(x + 157, y + 108, x + 200, y + 147, 0xFF000000 | rgb);
		context.fill(x + 201, y + 108, x + 244, y + 147, 0xFF000000 | before);
		if (over(x + 157, y + 108, 87, 39)) tooltip(Settings.t("Links neu, rechts vorher.", "Left new, right before."));
		if (over(px, py, SV, SV)) tooltip(Settings.t("Ziehen: Helligkeit und Sättigung.", "Drag: brightness and saturation."));
		if (over(barX, py, 10, SV)) tooltip(Settings.t("Ziehen: Farbton.", "Drag: hue."));

		button(context, x + W - 146, y + H - 20, 62, 15, Settings.lit("OK"), true, this::close);
		button(context, x + W - 80, y + H - 20, 72, 15, Settings.lit(Settings.s("Abbrechen", "Cancel")), false, () -> {
			apply.accept(before);
			close();
		});
	}

	private void set(int color, TextFieldWidget typing) {
		rgb = color & 0xFFFFFF;
		fromRgb();
		apply.accept(rgb);
		write(typing);
	}

	private void fromPicker() {
		int next = hsv(hue, saturation, brightness);
		if (next == rgb) return;
		rgb = next;
		apply.accept(rgb);
		write(null);
	}

	/** Schreibt die Farbe in alle Felder, außer in das, in dem gerade getippt wird. */
	private void write(TextFieldWidget typing) {
		syncing = true;
		for (int i = 0; i < 3; i++) {
			if (channels[i] != typing) channels[i].setText(Integer.toString(rgb >> (16 - i * 8) & 0xFF));
		}
		if (hex != typing) hex.setText(Palette.hex(rgb));
		syncing = false;
	}

	private void fromRgb() {
		int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
		int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
		brightness = max / 255f;
		saturation = max == 0 ? 0 : (max - min) / (float) max;
		if (max != min) {
			float d = max - min;
			float h = max == r ? (g - b) / d : max == g ? 2 + (b - r) / d : 4 + (r - g) / d;
			hue = (h / 6 + 1) % 1;
		}
	}

	private static float clamp(float value) {
		return Math.max(0, Math.min(1, value));
	}

	private static int hsv(float h, float s, float v) {
		int out = 0;
		for (int n : new int[]{5, 3, 1}) {
			float k = (n + h * 6) % 6;
			float part = v - v * s * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			out = (out << 8) | Math.round(part * 255);
		}
		return out;
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			if (over(winX() + 8, winY() + 29, SV, SV)) {
				dragging = 1;
				return true;
			}
			if (over(winX() + 8 + SV + 5, winY() + 29, 12, SV)) {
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
}
