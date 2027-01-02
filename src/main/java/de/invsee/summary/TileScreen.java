package de.invsee.summary;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/** Grundlage aller Menüs im Glas-Design: selbst gezeichnete Buttons, Schalter und Regler. */
public abstract class TileScreen extends Screen {
	/** Ein anklickbarer Bereich. */
	private record Area(int x, int y, int width, int height, Runnable action) {}

	private final List<Area> areas = new ArrayList<>();
	private final Map<String, Float> animations = new HashMap<>();
	private final Map<String, Long> hovered = new HashMap<>(); // seit wann die Maus auf einem Knopf ist
	protected final Screen parent;
	protected int mouseX, mouseY;
	private String activeSlider;
	private int scrollGrab; // wo der Scroll-Griff angefasst wurde
	private long lastFrame;
	private long openedAt;
	private float step;
	private Text tooltip;
	private final List<TextFieldWidget> fields = new ArrayList<>();

	protected TileScreen(Text title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	/** Hintergrund weichzeichnen (Stärke wie in den Minecraft-Optionen eingestellt). */
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		if (Settings.getBool("menuBlur", true)) applyBlur(context);
		Glass.applyTheme();
		Glass.backdrop(context, width, height);
	}

	/** Beim nächsten Anzeigen wieder mit Animation hereinkommen. */
	@Override
	public void removed() {
		openedAt = 0;
		super.removed();
	}

	/** Spielt die Öffnen-Animation des Fensters nochmal ab. */
	protected void replayOpen() {
		openedAt = 0;
	}

	/** Das Fenster springt beim Öffnen leicht über seine Größe hinaus und federt zurück. */
	private float pop() {
		if (!animations()) return 1;
		float t = Math.max(0f, Math.min(1f, (System.currentTimeMillis() - openedAt) / duration(280f))) - 1;
		return 0.88f + 0.12f * (1 + 2.70158f * t * t * t + 1.70158f * t * t);
	}

	/** Vergrößerung des Menüs, 1 = normal. */
	protected float uiScale() {
		return 1;
	}

	private float scale = 1;

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// Während der Größen-Regler gezogen wird, bleibt die Größe stehen, sonst wackelt er
		if (!"menuSize".equals(activeSlider)) scale = uiScale();
		int rawX = mouseX, rawY = mouseY;
		float middleX = width / 2f, middleY = height / 2f;
		mouseX = Math.round(middleX + (mouseX - middleX) / scale);
		mouseY = Math.round(middleY + (mouseY - middleY) / scale);
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		long now = System.currentTimeMillis();
		step = Math.min(1f, (now - lastFrame) / duration(110f));
		lastFrame = now;
		Glass.applyTheme();
		areas.clear(); // wird beim Zeichnen neu gefüllt
		tooltip = null;
		// Beim Öffnen gleitet das Menü von unten an seinen Platz
		if (openedAt == 0) openedAt = now;
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(middleX, middleY);
		float pop = pop();
		context.getMatrices().scale(scale * pop, scale * pop);
		context.getMatrices().translate(-middleX, -middleY);
		context.getMatrices().translate(0f, (1 - ease(openedAt)) * 10);
		draw(context);
		MenuFx.trail(this.mouseX, this.mouseY);
		MenuFx.ripples(context);
		for (TextFieldWidget field : fields) field.setEditableColor(Glass.TEXT);
		super.render(context, mouseX, mouseY, delta); // Suchleisten liegen über dem Glas
		context.getMatrices().popMatrix();
		int[] window = previewWindow();
		if (window != null && (previewForced() || Preview.recent())) {
			Design.preview = previewDesign();
			int[] shown = {Math.round(middleX + (window[0] - middleX) * scale),
					Math.round(middleY + (window[1] - middleY) * scale),
					Math.round(window[2] * scale), Math.round(window[3] * scale)};
			Preview.show(context, shown, width, height, rawX, rawY);
			Design.preview = null;
		}
		if (tooltip != null && Settings.getBool("tooltips", true)) context.drawOrderedTooltip(textRenderer, textRenderer.wrapLines(tooltip, 190), rawX, rawY);
	}

	protected abstract void draw(DrawContext context);

	protected static boolean animations() {
		return Settings.getBool("menuAnimate", true);
	}

	/** Dauer je nach Einstellung "Tempo": langsam, normal, schnell. */
	private static float duration(float normal) {
		return switch (Settings.getInt("animSpeed", 1)) {
			case 0 -> normal * 2f;
			case 2 -> normal * 0.5f;
			default -> normal;
		};
	}

	/** Fortschritt von 0 bis 1 seit 'start', am Ende abgebremst; ohne Animationen sofort 1. */
	protected static float ease(long start) {
		if (!animations()) return 1;
		// Start in der Zukunft (versetzte Karten) zählt als "noch nicht begonnen"
		float t = Math.max(0f, Math.min(1f, (System.currentTimeMillis() - start) / duration(180f)));
		return 1 - (1 - t) * (1 - t);
	}

	/** Bewegt 'value' weich auf 'target' zu (einmal pro Bild aufrufen). */
	protected float glide(float value, float target) {
		if (!animations() || Math.abs(target - value) < 0.5f) return target;
		return value + (target - value) * Math.min(1f, step * 0.6f);
	}

	/** Fenster {x, y, Breite, Höhe}, neben dem die Vorschau erscheint; null = keine Vorschau. */
	protected int[] previewWindow() {
		return null;
	}

	/** true = Vorschau zeigen, auch ohne dass gerade etwas geändert wurde. */
	protected boolean previewForced() {
		return false;
	}

	protected Design previewDesign() {
		return null;
	}

	protected void tooltip(Text text) {
		tooltip = text;
	}

	protected boolean over(int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	protected void area(int x, int y, int w, int h, Runnable action) {
		areas.add(new Area(x, y, w, h, action));
	}

	/** Weicher Übergang zwischen 0 und 1. */
	protected float animate(String id, boolean active) {
		float target = active ? 1f : 0f;
		float value = animations.getOrDefault(id, target);
		value += Math.max(-step, Math.min(step, target - value));
		animations.put(id, value);
		return value;
	}

	/** Text, der bei breiten Schriftarten verkleinert statt abgeschnitten wird. */
	protected void text(DrawContext context, Text text, int x, int y, int maxWidth, int color) {
		int w = textRenderer.getWidth(text);
		if (w <= maxWidth) {
			context.drawText(textRenderer, text, x, y, color, false);
			return;
		}
		float scale = maxWidth / (float) w;
		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y + 4 * (1 - scale));
		context.getMatrices().scale(scale, scale);
		context.drawText(textRenderer, text, 0, 0, color, false);
		context.getMatrices().popMatrix();
	}

	protected void centered(DrawContext context, Text text, int middle, int y, int maxWidth, int color) {
		int w = Math.min(maxWidth, textRenderer.getWidth(text));
		text(context, text, middle - w / 2, y, maxWidth, color);
	}

	/** Beim Drüberfahren läuft einmal ein Glanz über die Fläche. */
	protected void hoverShine(DrawContext context, String id, int x, int y, int w, int h, boolean over) {
		if (!over) hovered.remove(id);
		else MenuFx.shine(context, x, y, w, h,
				(System.currentTimeMillis() - hovered.computeIfAbsent(id, k -> System.currentTimeMillis())) / 450f);
	}

	/** Glas-Button mit zentrierter Beschriftung; gibt zurück, ob die Maus darauf ist. */
	protected boolean button(DrawContext context, int x, int y, int w, int h, Text label, boolean selected,
			Runnable action) {
		boolean over = over(x, y, w, h);
		float glow = animate("b" + x + "," + y, over);
		MenuFx.glow(context, x, y, w, h, glow);
		Glass.pane(context, x, y, w, h, glow, selected);
		hoverShine(context, "s" + x + "," + y, x, y, w, h, over);
		centered(context, label, x + w / 2, y + (h - 8) / 2, w - 6, Glass.TEXT);
		area(x, y, w, h, action);
		return over;
	}

	/** Glasfläche zum Anklicken ohne Beschriftung. */
	protected boolean card(DrawContext context, int x, int y, int w, int h, boolean selected, Runnable action) {
		boolean over = over(x, y, w, h);
		Glass.pane(context, x, y, w, h, animate("c" + x + "," + y, over), selected);
		area(x, y, w, h, action);
		return over;
	}

	/** Fenster mit Titel und Schließen-Knopf. */
	protected void window(DrawContext context, int x, int y, int w, int h) {
		Glass.window(context, x, y, w, h);
		MenuFx.window(context, x, y, w, h);
		text(context, Fonts.heading(title.getString()), x + 10, y + 9, w - 40, Glass.TEXT);
		context.fill(x + 8, y + 23, x + w - 8, y + 24, Glass.LINE);
		closeButton(context, x + w - 21, y + 5);
	}

	protected void closeButton(DrawContext context, int x, int y) {
		boolean over = over(x, y, 15, 15);
		Glass.pane(context, x, y, 15, 15, animate("close", over), false);
		Glass.icon(context, x + 3, y + 3, Glass.CROSS, Glass.TEXT);
		area(x, y, 15, 15, this::close);
	}

	/** Dünner Regler; sein Wert folgt der Maus, solange die Taste gedrückt ist. */
	protected void slider(DrawContext context, String id, int x, int y, int w, int min, int max, int value,
			IntConsumer onChange) {
		if (id.equals(activeSlider)) {
			float part = Math.max(0, Math.min(1, (mouseX - x) / (float) w));
			int next = Math.round(min + part * (max - min));
			if (next != value) {
				onChange.accept(next);
				value = next;
			}
		}
		int knob = x + Math.round((value - min) / (float) (max - min) * (w - 9));
		Glass.fill(context, x, y + 3, w, 4, 2, Glass.BORDER);
		Glass.fill(context, x, y + 3, knob - x + 5, 4, 2, Glass.ACCENT);
		Glass.fill(context, knob, y, 10, 10, 5, Glass.TEXT);
		area(x - 3, y - 2, w + 6, 14, () -> activeSlider = id);
	}

	/** Zeile mit Name, Regler und Zahl; speichert unter 'key' und gibt die nächste Zeilenhöhe zurück. */
	protected int valueSlider(DrawContext context, int x, int y, int w, String label, String key, int min, int max,
			int now) {
		text(context, Settings.lit(label), x, y + 1, 52, Glass.TEXT);
		slider(context, key, x + 56, y, w - 82, min, max, now, v -> Settings.setInt(key, v));
		text(context, Settings.lit(Integer.toString(now)), x + w - 20, y + 1, 20, Glass.MUTED);
		return y + 14;
	}

	/**
	 * Zeichnet Absätze mit "-" davor und Zeilenumbruch in eine Fläche, verschoben um 'scroll'.
	 * Gibt die Höhe des ganzen Textes zurück.
	 */
	protected int paragraphs(DrawContext context, java.util.List<String> items, int x, int y, int w, int h, int scroll) {
		context.enableScissor(x, y, x + w, y + h);
		int row = y - scroll;
		for (String item : items) {
			context.drawText(textRenderer, Settings.lit("-"), x, row, Glass.ACCENT_LIGHT, false);
			for (net.minecraft.text.OrderedText line : textRenderer.wrapLines(Settings.lit(item), w - 12)) {
				context.drawText(textRenderer, line, x + 10, row, Glass.TEXT, false);
				row += 11;
			}
			row += 6;
		}
		context.disableScissor();
		return row + scroll - y - 6;
	}

	/** Schmale Scrollleiste. */
	protected void scrollbar(DrawContext context, int x, int y, int height, int thumbY, int thumbHeight,
			boolean active) {
		context.fill(x + 1, y, x + 3, y + height, Glass.LINE);
		Glass.fill(context, x, thumbY, 4, thumbHeight, 2, active ? Glass.ACCENT_LIGHT : Glass.ACCENT);
	}

	/** Scrollleiste, die man mit der Maus ziehen oder anklicken kann. */
	protected void dragScrollbar(DrawContext context, int x, int y, int height, int thumbHeight, int scroll, int max,
			IntConsumer onChange) {
		String id = "scroll" + x;
		int travel = height - thumbHeight;
		if (max <= 0 || travel <= 0) return;
		boolean active = id.equals(activeSlider);
		int now = scroll;
		if (active) {
			now = Math.max(0, Math.min(max, Math.round((mouseY - y - scrollGrab) * max / (float) travel)));
			onChange.accept(now);
		}
		int thumbY = y + travel * now / max;
		scrollbar(context, x, y, height, thumbY, thumbHeight, active);
		area(x - 4, y, 12, height, () -> {
			// Auf dem Griff: Abstand merken; daneben: Griff unter die Maus holen
			scrollGrab = (int) (mouseY >= thumbY && mouseY < thumbY + thumbHeight ? mouseY - thumbY : thumbHeight / 2);
			activeSlider = id;
		});
	}

	/** Suchleiste auf Glas. */
	protected TextFieldWidget search(int x, int y, int w, String value, java.util.function.Consumer<String> changed) {
		TextFieldWidget field = new TextFieldWidget(textRenderer, x + 6, y + 5, w - 12, 10,
				Settings.t("Suche", "Search"));
		field.setDrawsBackground(false);
		field.setText(value);
		field.setPlaceholder(Settings.t("Suchen...", "Search..."));
		field.setChangedListener(changed);
		addDrawableChild(field);
		fields.add(field);
		if (focusSearch()) setInitialFocus(field);
		return field;
	}

	/** Textfeld ohne eigenen Hintergrund, in der Textfarbe des Themes. */
	protected TextFieldWidget field(int x, int y, int w, int maxLength, String value) {
		TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, w, 10, Settings.lit(""));
		field.setDrawsBackground(false);
		field.setMaxLength(maxLength);
		field.setText(value);
		addDrawableChild(field);
		fields.add(field);
		return field;
	}

	@Override
	protected void clearChildren() {
		fields.clear();
		super.clearChildren();
	}

	protected boolean focusSearch() {
		return true;
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			MenuFx.click(mouseX, mouseY);
			// zuletzt gezeichnete Bereiche liegen oben
			for (int i = areas.size() - 1; i >= 0; i--) {
				Area area = areas.get(i);
				if (over(area.x, area.y, area.width, area.height)) {
					area.action.run();
					return true;
				}
			}
		}
		if (scale == 1) return super.mouseClicked(click, doubled);
		// Vergrößert stimmen die Klick-Koordinaten nicht: Textfelder selbst treffen
		for (TextFieldWidget field : fields) {
			if (over(field.getX() - 6, field.getY() - 5, field.getWidth() + 12, 18)) {
				setFocused(field);
				return true;
			}
		}
		setFocused(null);
		return false;
	}

	@Override
	public boolean mouseReleased(Click click) {
		activeSlider = null;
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
