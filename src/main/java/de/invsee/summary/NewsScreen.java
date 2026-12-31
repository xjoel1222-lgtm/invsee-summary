package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Fenster "Neuigkeiten"; nach dem Schließen ist man im Menü. */
public class NewsScreen extends TileScreen {
	private int scroll = 0;
	private int max = 0;

	public NewsScreen(Screen parent) {
		super(Settings.t("Neuigkeiten", "What's new"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int w = Math.min(420, width - 12), h = Math.min(260, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);
		int room = h - 62;
		int total = paragraphs(context, News.lines(), x + 14, y + 32, w - 30, room, scroll);
		max = Math.max(0, total - room);
		scroll = Math.min(scroll, max);
		if (max > 0) {
			int thumb = Math.max(16, room * room / total);
			scrollbar(context, x + w - 10, y + 32, room, y + 32 + (room - thumb) * scroll / max, thumb, false);
		}
		button(context, x + w / 2 - 50, y + h - 24, 100, 17, Settings.lit(Settings.s("Schließen", "Close")), true, this::close);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 16)));
		return true;
	}

	@Override
	public void close() {
		Settings.setString("seenNews", News.VERSION);
		super.close();
	}
}
