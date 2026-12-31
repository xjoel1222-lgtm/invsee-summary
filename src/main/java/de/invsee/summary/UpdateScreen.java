package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.Arrays;
import java.util.List;

/** Fenster für ein neues Update: Neuigkeiten lesen und herunterladen. */
public class UpdateScreen extends TileScreen {
	private int scroll = 0;
	private int max = 0;

	public UpdateScreen(Screen parent) {
		super(Settings.t("Update verfügbar", "Update available"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		// Jede Zeile der Release-Notizen ist ein Absatz; ein vorhandenes "-" wird nicht doppelt gezeichnet
		List<String> lines = Arrays.stream(Updater.notes().split("\\R"))
				.map(line -> line.replaceFirst("^\\s*[-*#]+\\s*", "").trim()).filter(line -> !line.isEmpty()).toList();
		int w = Math.min(420, width - 12), h = Math.min(260, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);
		text(context, Settings.lit(Updater.current() + "  ->  " + Updater.version()), x + 14, y + 30, w - 28,
				Glass.ACCENT_LIGHT);
		int room = h - 90;
		int total = paragraphs(context, lines, x + 14, y + 46, w - 30, room, scroll);
		max = Math.max(0, total - room);
		scroll = Math.min(scroll, max);
		if (max > 0) {
			int thumb = Math.max(16, room * room / total);
			scrollbar(context, x + w - 10, y + 46, room, y + 46 + (room - thumb) * scroll / max, thumb, false);
		}

		Updater.State state = Updater.state();
		String status = switch (state) {
			case LOADING -> Settings.s("Wird geladen ...", "Downloading ...");
			case READY -> Settings.s("Fertig! Minecraft neu starten.", "Done! Restart Minecraft.");
			case FAILED -> Settings.s("Download fehlgeschlagen.", "Download failed.");
			default -> Updater.swapFailed()
					? Settings.s("Austausch ging nicht: Jar von Hand ersetzen.", "Swap failed: replace the jar by hand.") : "";
		};
		text(context, Settings.lit(status), x + 12, y + h - 38, w - 24,
				state == Updater.State.READY ? 0xFF60E070 : Glass.MUTED);
		if (state == Updater.State.AVAILABLE || state == Updater.State.FAILED) {
			button(context, x + 8, y + h - 24, 130, 17, Settings.lit(Settings.s("Herunterladen", "Download")), true,
					Updater::download);
		}
		button(context, x + w - 88, y + h - 24, 80, 17,
				Settings.lit(state == Updater.State.READY ? "OK" : Settings.s("Später", "Later")), false, this::close);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 16)));
		return true;
	}
}
