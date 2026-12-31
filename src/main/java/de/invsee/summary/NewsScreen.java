package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

/** Fenster "Neuigkeiten"; nach dem Schließen ist man im Menü. */
public class NewsScreen extends TileScreen {
	public NewsScreen(Screen parent) {
		super(Settings.t("Neuigkeiten", "What's new"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		List<String> lines = News.lines();
		int w = 290, h = 62 + lines.size() * 14;
		int x = (width - w) / 2, y = Math.max(2, (height - h) / 2);
		window(context, x, y, w, h);
		for (int i = 0; i < lines.size(); i++) {
			int rowY = y + 31 + i * 14;
			context.fill(x + 12, rowY + 2, x + 16, rowY + 6, 0xFFFFD21E);
			text(context, Settings.lit(lines.get(i)), x + 22, rowY, w - 32, Glass.TEXT);
		}
		button(context, x + w / 2 - 50, y + h - 24, 100, 17, Settings.lit(Settings.s("Schließen", "Close")), true, this::close);
	}

	@Override
	public void close() {
		Settings.setString("seenNews", News.VERSION);
		super.close();
	}
}
