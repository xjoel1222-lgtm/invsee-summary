package de.invsee.summary;

/** Positionen der Buttons im Hauptmenü (frei verschiebbar). */
public final class ButtonLayout {
	public static final int WIDTH = 120;
	public static final int HEIGHT = 22;
	public static final int COUNT = 5;

	private ButtonLayout() {}

	public static String label(int i) {
		return switch (i) {
			case 0 -> "Invsee Summary";
			case 1 -> "Drop-Tweaks";
			case 2 -> "Designs";
			case 3 -> Settings.s("Pos. & Größe", "Pos. & Size");
			default -> "Settings";
		};
	}

	/** Gespeicherte oder Standard-Position, immer innerhalb des Fensters. */
	public static int[] position(int i, int screenWidth, int screenHeight) {
		int x = Settings.getInt("button" + i + "x", 30);
		int y = Settings.getInt("button" + i + "y", 50 + i * 28);
		return new int[]{
				Math.max(0, Math.min(x, screenWidth - WIDTH)),
				Math.max(0, Math.min(y, screenHeight - HEIGHT))};
	}

	public static void set(int i, int x, int y) {
		Settings.setInt("button" + i + "x", x);
		Settings.setInt("button" + i + "y", y);
	}

	public static void reset() {
		for (int i = 0; i < COUNT; i++) {
			Settings.clear("button" + i + "x");
			Settings.clear("button" + i + "y");
		}
	}
}
