package de.invsee.summary;

/** Die Kategorie-Buttons des Hauptmenüs: Platz in der Seitenleiste, frei verschiebbar. */
public final class ButtonLayout {
	public static final int WIDTH = 82;
	public static final int HEIGHT = 21;
	public static final int COUNT = 5;

	private static final String[] LABELS = {"Main", "Combat", "Visuals", "Player", "Config"};
	private static final String[][] ICONS = {Glass.HOME, Glass.SWORD, Glass.EYE, Glass.PERSON, Glass.GEAR};

	/** Höhe der Buttons im Fenster; dazwischen stehen die Überschriften. */
	private static final int[] TOPS = {12, 34, 100, 56, 136};

	private ButtonLayout() {}

	public static String label(int i) {
		return LABELS[i];
	}

	public static String[] icon(int i) {
		return ICONS[i];
	}

	public static int windowWidth(int screenWidth) {
		return Math.min(Math.min(364, screenWidth - 12), Math.max(290, screenWidth - 132));
	}

	public static int windowHeight(int screenHeight) {
		return Math.min(252, screenHeight - 8);
	}

	private static int defaultX(int screenWidth) {
		return Preview.windowX(screenWidth, windowWidth(screenWidth)) + 7;
	}

	private static int defaultY(int i, int screenHeight) {
		return (screenHeight - windowHeight(screenHeight)) / 2 + TOPS[i];
	}

	/** Standardplatz plus gespeicherte Verschiebung, immer innerhalb des Bildschirms. */
	public static int[] position(int i, int screenWidth, int screenHeight) {
		int x = defaultX(screenWidth) + Settings.getInt("category" + i + "x", 0);
		int y = defaultY(i, screenHeight) + Settings.getInt("category" + i + "y", 0);
		return new int[]{
				Math.max(0, Math.min(x, screenWidth - WIDTH)),
				Math.max(0, Math.min(y, screenHeight - HEIGHT))};
	}

	public static void set(int i, int x, int y, int screenWidth, int screenHeight) {
		Settings.setInt("category" + i + "x", x - defaultX(screenWidth));
		Settings.setInt("category" + i + "y", y - defaultY(i, screenHeight));
	}

	public static void reset() {
		for (int i = 0; i < COUNT; i++) {
			Settings.clear("category" + i + "x");
			Settings.clear("category" + i + "y");
		}
	}
}
