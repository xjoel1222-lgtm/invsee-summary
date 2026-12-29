package de.invsee.summary;

/** Farbstile für alle Menüs der Mod. */
public enum Theme {
	//     Akzent      hell        Fensterfarbe  Knopf im eingeschalteten Schalter
	LILA(0x8B5CF6, 0xA78BFA, 0xA8262438, 0xFFEDE9FE),
	WEISS(0xE8ECF2, 0xFFFFFF, 0x80303640, 0xFF4A505C),
	BLAU(0x2F55F4, 0x7C97FF, 0xD4141519, 0xFFFFFFFF),
	TUERKIS(0x14B8C4, 0x5EE6EE, 0xA8142A30, 0xFFE6FDFF),
	GRUEN(0x22C55E, 0x6EE7A0, 0xA8172A20, 0xFFECFFF3),
	GOLD(0xD9A21B, 0xFFD666, 0xA82E2616, 0xFFFFF7E0),
	ROT(0xE5484D, 0xFF8A8E, 0xA8301A1E, 0xFFFFECEC),
	PINK(0xEC4899, 0xFF8CC6, 0xA8301A2A, 0xFFFFEAF5),
	SCHWARZ(0x6B7280, 0xC4C9D4, 0xE00C0D11, 0xFFFFFFFF);

	public final int accent, light, window, knob;

	Theme(int accent, int light, int window, int knob) {
		this.accent = accent;
		this.light = light;
		this.window = window;
		this.knob = knob;
	}

	public String label() {
		return switch (this) {
			case LILA -> Settings.s("Lila", "Purple");
			case WEISS -> Settings.s("Weiß", "White");
			case BLAU -> Settings.s("Blau", "Blue");
			case TUERKIS -> Settings.s("Türkis", "Aqua");
			case GRUEN -> Settings.s("Grün", "Green");
			case GOLD -> Settings.s("Gold", "Gold");
			case ROT -> Settings.s("Rot", "Red");
			case PINK -> Settings.s("Pink", "Pink");
			case SCHWARZ -> Settings.s("Schwarz", "Black");
		};
	}

	public static Theme current() {
		return values()[Math.floorMod(Settings.getInt("theme", BLAU.ordinal()), values().length)];
	}
}
