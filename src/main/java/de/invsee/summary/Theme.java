package de.invsee.summary;

/** Farbstile für alle Menüs der Mod. */
public enum Theme {
	//     Akzent      Fensterfarbe (mit Deckkraft)
	LILA(0x8B5CF6, 0xA8262438),
	WEISS(0xE8ECF2, 0x80303640),
	BLAU(0x35C8F2, 0xD4141519),
	TUERKIS(0x14B8C4, 0xA8142A30),
	GRUEN(0x22C55E, 0xA8172A20),
	GOLD(0xD9A21B, 0xA82E2616),
	ROT(0xE5484D, 0xA8301A1E),
	PINK(0xEC4899, 0xA8301A2A),
	SCHWARZ(0x6B7280, 0xE00C0D11),
	VIOLETT(0xA855F7, 0xF217162A),
	MITTERNACHT(0x4F7DF3, 0xF20B1024),
	AMOLED(0x8A8F98, 0xFF000000),
	SAKURA(0xF472B6, 0xF2332030),
	OZEAN(0x0EA5E9, 0xF2071E2E),
	SUNSET(0xF97316, 0xF22A1620),
	MATRIX(0x16A34A, 0xF2041006);

	public final int accent, window;

	Theme(int accent, int window) {
		this.accent = accent;
		this.window = window;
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
