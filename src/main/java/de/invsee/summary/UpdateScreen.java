package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.Arrays;
import java.util.List;

/** Fenster für ein neues Update: Neuigkeiten lesen und herunterladen. */
public class UpdateScreen extends TileScreen {
	public UpdateScreen(Screen parent) {
		super(Settings.t("Update verfügbar", "Update available"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		List<String> lines = Arrays.stream(Updater.notes().split("\\R"))
				.map(line -> line.replaceFirst("^\\s*[-*#]+\\s*", "").trim()).filter(line -> !line.isEmpty()).limit(10).toList();
		int w = 300, h = 90 + lines.size() * 12;
		int x = (width - w) / 2, y = Math.max(2, (height - h) / 2);
		window(context, x, y, w, h);
		text(context, Settings.lit(Updater.current() + "  ->  " + Updater.version()), x + 12, y + 30, w - 24,
				Glass.ACCENT_LIGHT);
		for (int i = 0; i < lines.size(); i++) {
			text(context, Settings.lit(lines.get(i)), x + 12, y + 46 + i * 12, w - 24, Glass.TEXT);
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
}
