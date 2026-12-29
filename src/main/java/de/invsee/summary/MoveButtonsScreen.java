package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Die Buttons des Hauptmenüs mit der Maus verschieben. */
public class MoveButtonsScreen extends Screen {
	private final Screen parent;
	private int dragged = -1;
	private int grabX, grabY, dragX, dragY, lastMouseX, lastMouseY;

	public MoveButtonsScreen(Screen parent) {
		super(Settings.t("Menü-Buttons ziehen", "Drag the menu buttons"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> ButtonLayout.reset())
				.dimensions(width - 190, height - 26, 90, 20).build());
		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(width - 96, height - 26, 90, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
		for (int i = 0; i < ButtonLayout.COUNT; i++) {
			int[] pos = ButtonLayout.position(i, width, height);
			if (i == dragged) {
				dragX = Math.max(0, Math.min(mouseX - grabX, width - ButtonLayout.WIDTH));
				dragY = Math.max(0, Math.min(mouseY - grabY, height - ButtonLayout.HEIGHT));
				pos = new int[]{dragX, dragY};
			}
			Design.roundedRect(context, pos[0], pos[1], ButtonLayout.WIDTH, ButtonLayout.HEIGHT,
					0xE0606068, 0xE0404048);
			context.drawCenteredTextWithShadow(textRenderer, Text.literal(ButtonLayout.label(i)),
					pos[0] + ButtonLayout.WIDTH / 2, pos[1] + 7, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) return true;
		if (click.button() != 0) return false;
		for (int i = ButtonLayout.COUNT - 1; i >= 0; i--) {
			int[] pos = ButtonLayout.position(i, width, height);
			if (lastMouseX >= pos[0] && lastMouseX < pos[0] + ButtonLayout.WIDTH
					&& lastMouseY >= pos[1] && lastMouseY < pos[1] + ButtonLayout.HEIGHT) {
				dragged = i;
				grabX = lastMouseX - pos[0];
				grabY = lastMouseY - pos[1];
				dragX = pos[0];
				dragY = pos[1];
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (dragged >= 0) {
			ButtonLayout.set(dragged, dragX, dragY);
			dragged = -1;
			return true;
		}
		return super.mouseReleased(click);
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
