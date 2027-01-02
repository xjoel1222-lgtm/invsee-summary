package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Cosmetics an- und ausschalten, Farbe wählen, mit kleiner Vorschau. */
public class CosmeticsScreen extends TileScreen {
	private static final int W = 320, H = 229;
	private static final int[] PRESETS = {0xA855F7, 0xFF3860, 0xFF9030, 0xFFE030, 0x40FF60, 0x30F0FF, 0x4070FF, 0xFFFFFF};

	public CosmeticsScreen(Screen parent) {
		super(Settings.t("Cosmetics", "Cosmetics"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int x = (width - W) / 2;
		int y = Math.max(2, (height - H) / 2);
		window(context, x, y, W, H);
		preview(context, x + 8, y + 29, 110, 167);

		String[] names = {Settings.s("Heiligenschein", "Halo"), Settings.s("Flügel", "Wings"),
				Settings.s("Krone", "Crown"), Settings.s("Aura", "Aura"), Settings.s("Spur", "Trail"),
				Settings.s("Bambus-Stab", "Bamboo stick")};
		int cx = x + 126, cw = W - 134;
		int row = y + 29;
		for (int i = 0; i < Cosmetics.KEYS.length; i++) {
			option(context, cx, row, cw, names[i], Cosmetics.KEYS[i]);
			row += 19;
		}
		option(context, cx, row, cw, Settings.s("Regenbogen", "Rainbow"), "cosRainbow");
		row += 22;

		int step = cw / PRESETS.length;
		for (int i = 0; i < PRESETS.length; i++) {
			int color = PRESETS[i];
			int sx = cx + i * step;
			context.fill(sx, row, sx + step - 3, row + 11, 0xFF000000 | color);
			Glass.outline(context, sx, row, step - 3, 11, 0, Glass.BORDER);
			area(sx, row, step - 3, 11, () -> {
				Settings.setBool("cosRainbow", false);
				Settings.setInt("cosColor", color);
			});
		}
		button(context, cx, row + 15, cw, 16, Settings.lit(Settings.s("Eigene Farbe", "Custom color")), false,
				() -> client.setScreen(new ColorPickerScreen(this, Settings.getInt("cosColor", 0xA855F7), color -> {
					Settings.setBool("cosRainbow", false);
					Settings.setInt("cosColor", color);
				})));

		text(context, Settings.t("Nur du siehst sie. Im Spiel F5 drücken.", "Only you see them. Press F5 in game."),
				x + 8, y + H - 18, W - 90, Glass.MUTED);
		button(context, x + W - 78, y + H - 24, 70, 16, Settings.t("Fertig", "Done"), false, this::close);
	}

	private void option(DrawContext context, int x, int y, int w, String label, String key) {
		boolean on = Settings.getBool(key, false);
		if (card(context, x, y, w, 17, false, () -> Settings.setBool(key, !on)) && key.equals("cosTrail")) {
			tooltip(Settings.t("Die Spur siehst du auch in der Ich-Perspektive.", "The trail also shows in first person."));
		}
		text(context, Settings.lit(label), x + 5, y + 5, w - 34, Glass.SILVER);
		Glass.toggle(context, x + w - 27, y + 3, animate(key, on));
	}

	/** Figur von hinten mit dem gewählten Schmuck. */
	private void preview(DrawContext context, int x, int y, int w, int h) {
		context.fillGradient(x, y, x + w, y + h, 0xFF101426, 0xFF232A40);
		long time = System.currentTimeMillis();
		int color = 0xFF000000 | (Settings.getBool("cosRainbow", false)
				? Cosmetics.rainbow((time % 4000) / 4000f) : Settings.getInt("cosColor", 0xA855F7));
		int mid = x + w / 2, top = y + 38;

		context.fill(mid - 10, top, mid + 10, top + 20, 0xFF6B4A33); // Kopf von hinten
		context.fill(mid - 10, top + 21, mid + 10, top + 55, 0xFF2E8B8B);
		context.fill(mid - 21, top + 21, mid - 11, top + 55, 0xFFC68A63);
		context.fill(mid + 11, top + 21, mid + 21, top + 55, 0xFFC68A63);
		context.fill(mid - 10, top + 56, mid - 1, top + 90, 0xFF3B3F8F);
		context.fill(mid + 1, top + 56, mid + 10, top + 90, 0xFF3B3F8F);

		if (Settings.getBool("cosBamboo", false)) {
			for (int i = 0; i < 52; i += 2) {
				int bx = mid - 19 + i * 3 / 4, by = top + 60 - i;
				context.fill(bx, by, bx + 4, by + 3, i % 16 == 0 ? 0xFF3F6A1E : 0xFF7FB238);
			}
			context.fill(mid + 20, top + 6, mid + 29, top + 9, 0xFF5C9A2C);
			context.fill(mid + 12, top + 2, mid + 18, top + 6, 0xFF5C9A2C);
		}
		if (Settings.getBool("cosWings", false)) {
			int flap = (int) Math.round(Math.sin(time / 200.0) * 3);
			for (int side = -1; side <= 1; side += 2) {
				for (int i = 1; i <= 9; i++) {
					int wx = mid + side * (3 + i * 5);
					int wy = top + 36 - (int) (Math.sin(i / 9.0 * Math.PI * 0.8) * 18) - flap * i / 9;
					context.fill(wx - 2, wy, wx + 2, wy + 3, 0xFFFFFFFF);
					context.fill(wx - 2, wy + 3, wx + 2, wy + 8 + (10 - i) * 2, color);
				}
			}
		}
		for (int i = 0; i < 24; i++) {
			double a = i * Math.PI / 12 + time / 900.0;
			int hx = mid + (int) (Math.cos(a) * 13);
			if (Settings.getBool("cosHalo", false)) {
				int hy = top - 13 + (int) (Math.sin(a) * 4);
				context.fill(hx, hy, hx + 2, hy + 2, color);
			}
		}
		if (Settings.getBool("cosCrown", false)) {
			context.fill(mid - 10, top - 4, mid + 10, top, color);
			for (int i = 0; i < 3; i++) {
				context.fill(mid - 10 + i * 8, top - 9, mid - 6 + i * 8, top - 4, color);
				context.fill(mid - 9 + i * 8, top - 11, mid - 7 + i * 8, top - 9, 0xFFFFFFFF);
			}
		}
		if (Settings.getBool("cosAura", false)) {
			for (int i = 0; i < 9; i++) {
				double a = time / 300.0 + i * Math.PI * 2 / 9;
				int up = (int) ((time / 25 + i * 31) % 92);
				int ax = mid + (int) (Math.cos(a) * 32);
				context.fill(ax, top + 90 - up, ax + 3, top + 93 - up, color);
			}
		}
		if (Settings.getBool("cosTrail", false)) {
			for (int i = 0; i < 12; i++) {
				int tx = mid - 24 + (int) ((i * 17 + time / 90) % 48);
				context.fill(tx, top + 91 + i % 3 * 2, tx + 2, top + 93 + i % 3 * 2, color);
			}
		}
	}
}
