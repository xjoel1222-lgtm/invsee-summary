package de.invsee.summary;

/** Die Kategorie-Buttons des Hauptmenüs: Platz in der Seitenleiste, frei verschiebbar. */
public final class ButtonLayout {
	public static final int WIDTH = 92;
	public static final int HEIGHT = 17;
	public static final int COUNT = 6;
	public static final int THEME = 5;

	private static final String[] ICONS = {Glass.HOME, Glass.SWORD, Glass.EYE, Glass.PERSON, Glass.GEAR, "theme"};

	/** Höhe der Buttons im Fenster; dazwischen stehen die Überschriften. */
	private static final int[] TOPS = {50, 67, 84, 101, 140, 157};

	private ButtonLayout() {}

	public static String label(int i) {
		return switch (i) {
			case 0 -> "Items";
			case 1 -> Settings.s("Kampf", "Combat");
			case 2 -> Settings.s("Anzeige", "Visuals");
			case 3 -> Settings.s("Spieler", "Player");
			case THEME -> Settings.s("Menü-Look", "Theme");
			default -> Settings.s("Einstellungen", "Settings");
		};
	}

	public static String icon(int i) {
		return ICONS[i];
	}

	public static int windowWidth(int screenWidth) {
		return Math.min(440, screenWidth - 12);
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
		int x = defaultX(screenWidth) + Settings.getInt("nav" + i + "x", 0);
		int y = defaultY(i, screenHeight) + Settings.getInt("nav" + i + "y", 0);
		return new int[]{
				Math.max(0, Math.min(x, screenWidth - WIDTH)),
				Math.max(0, Math.min(y, screenHeight - HEIGHT))};
	}

	public static void set(int i, int x, int y, int screenWidth, int screenHeight) {
		Settings.setInt("nav" + i + "x", x - defaultX(screenWidth));
		Settings.setInt("nav" + i + "y", y - defaultY(i, screenHeight));
	}

	public static void reset() {
		for (int i = 0; i < COUNT; i++) {
			Settings.clear("nav" + i + "x");
			Settings.clear("nav" + i + "y");
		}
	}
}
