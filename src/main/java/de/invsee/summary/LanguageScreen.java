package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;

/** Sprachen als Kacheln mit Suchleiste und Scrollleiste. */
public class LanguageScreen extends TileScreen {
	private static final int CARD = 68;
	private static final int ROW = 34;

	private String query = "";
	private int scroll = 0;
	private int columns = 5, rows = 4;
	private int x, y, w, h;
	private boolean dragging = false;

	public LanguageScreen(Screen parent) {
		super(Settings.t("Sprache", "Language"), parent);
	}

	@Override
	protected void init() {
		columns = Math.max(3, Math.min(5, (width - 36) / (CARD + 5)));
		rows = Math.max(1, Math.min(5, (height - 90) / ROW));
		w = columns * (CARD + 5) + 19;
		h = 51 + rows * ROW + 26;
		x = (width - w) / 2;
		y = Math.max(2, (height - h) / 2);
		search(x + 8, y + 28, w - 16, query, text -> {
			query = text;
			scroll = 0;
		});
	}

	private List<Languages.Language> matches() {
		String q = query.toLowerCase(Locale.ROOT).trim();
		return Languages.ALL.stream().filter(l -> l.name().toLowerCase(Locale.ROOT).contains(q)
				|| l.english().toLowerCase(Locale.ROOT).contains(q) || l.code().startsWith(q)).toList();
	}

	private int maxScroll() {
		return Math.max(0, (matches().size() + columns - 1) / columns - rows);
	}

	@Override
	protected void draw(DrawContext context) {
		window(context, x, y, w, h);
		Glass.pane(context, x + 8, y + 28, w - 16, 18, 0, false);
		int top = y + 51;
		int max = maxScroll();
		int track = rows * ROW - 4;
		int thumb = Math.max(16, track * rows / (rows + max));
		if (dragging && max > 0) {
			scroll = Math.max(0, Math.min(max, Math.round((mouseY - top - thumb / 2f) * max / (track - thumb))));
		}

		List<Languages.Language> list = matches();
		for (int i = scroll * columns; i < list.size() && i < (scroll + rows) * columns; i++) {
			Languages.Language language = list.get(i);
			int cardX = x + 8 + (i % columns) * (CARD + 5);
			int cardY = top + (i / columns - scroll) * ROW;
			card(context, cardX, cardY, CARD, 29, language.equals(Languages.current()),
					() -> Settings.setString("language", language.code()));
			// Eigenname in der Standardschrift, damit alle Zeichen lesbar sind
			centered(context, Text.literal(language.name()), cardX + CARD / 2, cardY + 5, CARD - 6, Glass.TEXT);
			centered(context, Text.literal(language.english()), cardX + CARD / 2, cardY + 17, CARD - 6, Glass.MUTED);
		}
		scrollbar(context, x + w - 10, top, track, max == 0 ? top : top + (track - thumb) * scroll / max, thumb,
				dragging);
		button(context, x + w / 2 - 40, y + h - 23, 80, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && over(x + w - 13, y + 51, 10, rows * ROW - 4)) {
			dragging = true;
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
		return true;
	}
}
