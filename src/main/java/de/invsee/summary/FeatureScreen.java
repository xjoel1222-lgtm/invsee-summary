package de.invsee.summary;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

/** Menü für die weiteren Funktionen, zwei Spalten mit Erklärungen beim Drüberfahren. */
public class FeatureScreen extends Screen {
	private static final int W = 154;

	private final Screen parent;
	private int slot;
	private boolean confirmReset = false;
	private boolean waitingForKey = false;
	private ButtonWidget keyButton;

	public FeatureScreen(Screen parent) {
		super(Settings.t("Funktionen", "Features"));
		this.parent = parent;
	}

	private int nextX() {
		return width / 2 - W - 2 + (slot % 2) * (W + 4);
	}

	private int nextY() {
		return 26 + (slot++ / 2) * 24;
	}

	private void button(Text label, Text help, ButtonWidget.PressAction action) {
		int x = nextX();
		ButtonWidget button = ButtonWidget.builder(label, action).dimensions(x, nextY(), W, 20).build();
		button.setTooltip(Tooltip.of(help));
		addDrawableChild(button);
	}

	@Override
	protected void init() {
		slot = 0;
		waitingForKey = false;
		int keyX = nextX();
		keyButton = ButtonWidget.builder(keyText(), b -> {
			waitingForKey = true;
			b.setMessage(Settings.t("Taste drücken", "Press a key"));
			setFocused(null);
		}).dimensions(keyX, nextY(), W, 20).build();
		keyButton.setTooltip(Tooltip.of(Settings.t("Taste zum Öffnen des Menüs.", "Key that opens the menu.")));
		addDrawableChild(keyButton);
		for (Feature feature : Feature.values()) {
			button(label(feature), feature.help(), b -> {
				feature.toggle();
				b.setMessage(label(feature));
			});
		}

		int x = nextX();
		ColorSlider opacity = new ColorSlider(x, nextY(), W, 10, 100, Settings.opacity(),
				v -> Settings.s("Deckkraft: ", "Opacity: ") + v + "%", v -> Settings.setInt("opacity", v));
		opacity.setTooltip(Tooltip.of(Settings.t("Wie durchsichtig die Kästchen sind.", "How see-through the boxes are.")));
		addDrawableChild(opacity);

		button(colorLabel(), Settings.t("Farbe der Zahlen.", "Color of the numbers."), b -> {
			Settings.setInt("textColor", (Settings.getInt("textColor", 0) + 1) % Settings.TEXT_COLORS.length);
			b.setMessage(colorLabel());
		});
		button(cornerLabel(), Settings.t("Runde oder eckige Kästchen.", "Round or square boxes."), b -> {
			Settings.setBool("square", !Settings.getBool("square", false));
			b.setMessage(cornerLabel());
		});
		button(animationLabel(), Settings.t("Kästchen gleiten beim Öffnen herein.", "Boxes slide in when opened."), b -> {
			Settings.setBool("animate", !Settings.getBool("animate", true));
			b.setMessage(animationLabel());
		});
		button(Settings.t("Sprache: Deutsch", "Language: English"),
				Settings.t("Zu Englisch wechseln.", "Switch to German."), b -> {
					Settings.setBool("english", !Settings.english());
					client.setScreen(new FeatureScreen(parent));
				});
		button(Settings.t("Alles zurücksetzen", "Reset everything"),
				Settings.t("Items, Designs, Position, Taste und Funktionen auf Anfang.",
						"Items, designs, position, key and features back to default."), b -> {
					if (!confirmReset) {
						confirmReset = true;
						b.setMessage(Settings.t("§cWirklich? Nochmal klicken", "§cSure? Click again"));
						return;
					}
					resetAll();
					client.setScreen(new FeatureScreen(parent));
				});

		addDrawableChild(ButtonWidget.builder(Settings.t("Fertig", "Done"), b -> close())
				.dimensions(width / 2 - 50, height - 26, 100, 20).build());
	}

	private Text keyText() {
		return Text.literal(Settings.s("Taste: ", "Key: ")).append(InvseeSummaryClient.openKey.getBoundKeyLocalizedText());
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (!waitingForKey) return super.keyPressed(input);
		if (!input.isEscape()) { // Esc bricht ab
			InvseeSummaryClient.openKey.setBoundKey(InputUtil.fromKeyCode(input));
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
		waitingForKey = false;
		keyButton.setMessage(keyText());
		setFocused(null);
		return true;
	}

	private void resetAll() {
		Settings.reset();
		Feature.reset();
		Position.reset();
		Design.select(Design.KRISTALL);
		SummaryConfig.SELECTED.clear();
		SummaryConfig.save();
		InvseeSummaryClient.openKey.setBoundKey(InvseeSummaryClient.openKey.getDefaultKey());
		KeyBinding.updateKeysByCode();
		client.options.write();
	}

	private static Text label(Feature feature) {
		return Text.literal(feature.label() + ": " + (feature.on() ? Settings.s("§aAN", "§aON") : Settings.s("§cAUS", "§cOFF")));
	}

	private static Text colorLabel() {
		return Text.literal(Settings.s("Textfarbe: ", "Text color: ") + Settings.textColorName());
	}

	private static Text cornerLabel() {
		return Settings.getBool("square", false)
				? Settings.t("Ecken: eckig", "Corners: square")
				: Settings.t("Ecken: rund", "Corners: round");
	}

	private static Text animationLabel() {
		return Settings.getBool("animate", true)
				? Settings.t("Animation: §aAN", "Animation: §aON")
				: Settings.t("Animation: §cAUS", "Animation: §cOFF");
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFFFF);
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
