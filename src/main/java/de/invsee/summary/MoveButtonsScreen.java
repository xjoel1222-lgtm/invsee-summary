package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Die Buttons des Hauptmenüs mit der Maus verschieben. */
public class MoveButtonsScreen extends TileScreen {
	private int dragged = -1;
	private int grabX, grabY, dragX, dragY;

	public MoveButtonsScreen(Screen parent) {
		super(Settings.t("Menü-Buttons ziehen", "Drag the menu buttons"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int w = ButtonLayout.windowWidth(width);
		int h = ButtonLayout.windowHeight(height);
		int x = Preview.windowX(width, w);
		int y = (height - h) / 2;
		window(context, x, y, w, h);
		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int[] pos = ButtonLayout.position(i, width, height);
			if (i == dragged) {
				dragX = Math.max(0, Math.min(mouseX - grabX, width - ButtonLayout.WIDTH));
				dragY = Math.max(0, Math.min(mouseY - grabY, height - ButtonLayout.HEIGHT));
				pos = new int[]{dragX, dragY};
			}
			Glass.pane(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT, i == dragged ? 1 : 0, true);
			Glass.icon(context, pos[0] + 8, pos[1] + 4, ButtonLayout.icon(i), Glass.TEXT);
			text(context, Settings.lit(ButtonLayout.label(i)), pos[0] + 24, pos[1] + 5, ButtonLayout.WIDTH - 28,
					Glass.TEXT);
		}
		button(context, x + w - 158, y + h - 24, 72, 18, Settings.lit("Reset"), false, ButtonLayout::reset);
		button(context, x + w - 80, y + h - 24, 72, 18, Settings.t("Fertig", "Done"), false, this::close);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			for (int i = ButtonLayout.COUNT - 1; i >= 0; i--) {
				int[] pos = ButtonLayout.position(i, width, height);
				if (over(pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT)) {
					dragged = i;
					grabX = mouseX - pos[0];
					grabY = mouseY - pos[1];
					dragX = pos[0];
					dragY = pos[1];
					return true;
				}
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (dragged >= 0) {
			ButtonLayout.set(dragged, dragX, dragY, width, height);
			dragged = -1;
			return true;
		}
		return super.mouseReleased(click);
	}
}
