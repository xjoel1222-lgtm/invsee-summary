package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Cosmetics: links die eigene Figur zum Drehen, rechts die Auswahl als Kacheln. */
public class CosmeticsScreen extends TileScreen {
	private static final int CARD = 78, CARD_H = 56;

	private float angle = 180; // 180 = Rückansicht, dort sitzt der Schmuck
	private boolean turning = false;
	private int lastX;
	private int panelX, panelY, panelW, panelH;

	public CosmeticsScreen(Screen parent) {
		super(Settings.t("Cosmetics", "Cosmetics"), parent);
	}

	@Override
	protected void draw(DrawContext context) {
		int w = Math.min(400, width - 12), h = Math.min(240, height - 8);
		int x = (width - w) / 2, y = (height - h) / 2;
		window(context, x, y, w, h);
		text(context, Settings.t("Nur du siehst sie - nichts geht an den Server", "Only you see them - nothing is sent to the server"),
				x + 10, y + 28, w - 20, Glass.MUTED);

		panelX = x + 8;
		panelY = y + 40;
		panelW = w * 36 / 100;
		panelH = h - 48;
		if (turning) {
			angle += (mouseX - lastX) * 1.8f;
			lastX = mouseX;
		}
		figure(context);

		// Reiter oben: Bereich und was gerade ausgewählt ist
		boolean bamboo = Settings.getBool("cosBamboo", false);
		int left = panelX + panelW + 10;
		Glass.pane(context, left, panelY, CARD, 27, 0, false);
		text(context, Settings.t("RÜCKEN", "BACK"), left + 6, panelY + 4, CARD - 12, Glass.TEXT);
		text(context, bamboo ? Settings.t("Bambus-Stab", "Bamboo stick") : Settings.t("Keins", "None"),
				left + 6, panelY + 15, CARD - 12, Glass.MUTED);
		context.fill(left, panelY + 27, left + CARD, panelY + 29, Glass.ACCENT_LIGHT);

		int top = panelY + 36;
		choice(context, left, top, !bamboo, Settings.s("Keins", "None"), () -> Settings.setBool("cosBamboo", false));
		centered(context, Settings.lit("-"), left + CARD / 2, top + CARD_H / 2 - 4, 20, Glass.MUTED);
		int second = left + CARD + 6;
		choice(context, second, top, bamboo, Settings.s("Bambus-Stab", "Bamboo stick"),
				() -> Settings.setBool("cosBamboo", true));
		for (int i = 0; i < 34; i++) { // kleines Bild vom Stab
			int bx = second + CARD / 2 - 14 + i * 3 / 4, by = top + CARD_H / 2 + 16 - i;
			context.fill(bx, by, bx + 4, by + 2, i % 11 == 0 ? 0xFF3F6A1E : 0xFF7FB238);
		}

		button(context, x + w - 78, y + h - 24, 70, 16, Settings.t("Fertig", "Done"), false, this::close);
	}

	/** Kachel mit Namen darunter; die gewählte bekommt Rahmen und grünen Punkt. */
	private void choice(DrawContext context, int x, int y, boolean selected, String name, Runnable action) {
		card(context, x, y, CARD, CARD_H, false, action);
		if (selected) {
			Glass.outline(context, x - 1, y - 1, CARD + 2, CARD_H + 2, 6, Glass.ACCENT_LIGHT);
			Glass.fill(context, x + 5, y + 5, 5, 5, 2, 0xFF50E090);
		}
		centered(context, Settings.lit(name), x + CARD / 2, y + CARD_H + 4, CARD, selected ? Glass.ACCENT_LIGHT : Glass.SILVER);
	}

	/** Die eigene Figur, wie sie im Spiel aussieht. */
	private void figure(DrawContext context) {
		context.fillGradient(panelX, panelY, panelX + panelW, panelY + panelH, 0xFF151A26, 0xFF27384A);
		if (client.player == null) {
			centered(context, Settings.t("Vorschau nur im Spiel", "Preview only in game"), panelX + panelW / 2,
					panelY + panelH / 2, panelW - 8, Glass.MUTED);
			return;
		}
		EntityRenderState state = client.getEntityRenderDispatcher().getRenderer(client.player)
				.getAndUpdateRenderState(client.player, 1f);
		state.light = 0xF000F0;
		state.outlineColor = 0;
		state.shadowPieces.clear();
		state.displayName = null;
		if (state instanceof LivingEntityRenderState living) {
			living.bodyYaw = 180 + angle;
			living.relativeHeadYaw = 0;
			living.pitch = 0;
		}
		float size = Math.min(panelH * 0.4f, panelW * 0.6f);
		context.addEntity(state, size, new Vector3f(0, state.height / 2 + 0.0625f, 0),
				new Quaternionf().rotateZ((float) Math.PI), null, panelX, panelY, panelX + panelW, panelY + panelH);
		centered(context, Settings.t("Ziehen zum Drehen", "Drag to turn"), panelX + panelW / 2, panelY + panelH - 12,
				panelW - 8, Glass.MUTED);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0 && over(panelX, panelY, panelW, panelH)) {
			turning = true;
			lastX = mouseX;
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(Click click) {
		turning = false;
		return super.mouseReleased(click);
	}
}
