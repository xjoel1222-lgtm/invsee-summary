package de.invsee.summary;

/** Farbstile für alle Menüs der Mod. */
public enum Theme {
	//     Akzent      hell        Fensterfarbe  Knopf im eingeschalteten Schalter
	LILA(0x8B5CF6, 0xA78BFA, 0xA8262438, 0xFFEDE9FE),
	WEISS(0xE8ECF2, 0xFFFFFF, 0x80303640, 0xFF4A505C),
	BLAU(0x35C8F2, 0x83E6FF, 0xD4141519, 0xFFFFFFFF),
	TUERKIS(0x14B8C4, 0x5EE6EE, 0xA8142A30, 0xFFE6FDFF),
	GRUEN(0x22C55E, 0x6EE7A0, 0xA8172A20, 0xFFECFFF3),
	GOLD(0xD9A21B, 0xFFD666, 0xA82E2616, 0xFFFFF7E0),
	ROT(0xE5484D, 0xFF8A8E, 0xA8301A1E, 0xFFFFECEC),
	PINK(0xEC4899, 0xFF8CC6, 0xA8301A2A, 0xFFFFEAF5),
	SCHWARZ(0x6B7280, 0xC4C9D4, 0xE00C0D11, 0xFFFFFFFF),
	VIOLETT(0xA855F7, 0xC89BFF, 0xF217162A, 0xFFF5EDFF),
	MITTERNACHT(0x4F7DF3, 0x9BB8FF, 0xF20B1024, 0xFFEAF0FF),
	AMOLED(0x8A8F98, 0xD5D9E0, 0xFF000000, 0xFFFFFFFF),
	SAKURA(0xF472B6, 0xFFC1DF, 0xF2332030, 0xFFFFF0F7),
	OZEAN(0x0EA5E9, 0x7DD3FC, 0xF2071E2E, 0xFFEAF8FF),
	SUNSET(0xF97316, 0xFFB36B, 0xF22A1620, 0xFFFFF1E6),
	MATRIX(0x16A34A, 0x4ADE80, 0xF2041006, 0xFFEFFFF2);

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
			case VIOLETT -> Settings.s("Violett", "Violet");
			case MITTERNACHT -> Settings.s("Mitternacht", "Midnight");
			case AMOLED -> "Amoled";
			case SAKURA -> Settings.s("Sakura", "Sakura");
			case OZEAN -> Settings.s("Ozean", "Ocean");
			case SUNSET -> Settings.s("Sunset", "Sunset");
			case MATRIX -> Settings.s("Matrix", "Matrix");
		};
	}

	public static Theme current() {
		// Einmalig auf das neue Design umstellen, danach gilt wieder die eigene Wahl
		if (!Settings.getBool("gui2", false)) {
			Settings.setInt("theme", VIOLETT.ordinal());
			Settings.setBool("gui2", true);
		}
		return values()[Math.floorMod(Settings.getInt("theme", VIOLETT.ordinal()), values().length)];
	}
}
