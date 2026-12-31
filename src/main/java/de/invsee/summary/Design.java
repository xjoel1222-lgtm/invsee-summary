package de.invsee.summary;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Aussehen der Kästchen. Die Wahl steht in config/invseesummary_design.txt. */
public enum Design {
	KRISTALL(Category.EDEL, "Kristall", "Crystal", 0xD0B8F0FF, 0xD07060D0, 0xE8FFFF, 0xFFFFFFFF, Effect.FACETS),
	DIAMANT(Category.EDEL, "Diamant", "Diamond", 0xF036D8D8, 0xF00A4A70, 0xA0FFF8, 0xFFFFFFFF, Effect.SPARKLE),
	SMARAGD(Category.EDEL, "Smaragd", "Emerald", 0xF028C868, 0xF0045030, 0xB8FFD8, 0xFFFFFFFF, Effect.FACETS),
	AMETHYST(Category.EDEL, "Amethyst", "Amethyst", 0xF0A870E8, 0xF02C1050, 0xF0D0FF, 0xFFFFFFFF, Effect.SPARKLE),
	RUBIN(Category.EDEL, "Rubin", "Ruby", 0xF0E82850, 0xF0480414, 0xFFC0CC, 0xFFFFFFFF, Effect.FACETS),
	SAPHIR(Category.EDEL, "Saphir", "Sapphire", 0xF03868F0, 0xF0081460, 0xB0D0FF, 0xFFFFFFFF, Effect.SPARKLE),
	TOPAS(Category.EDEL, "Topas", "Topaz", 0xF0FFB838, 0xF0904008, 0xFFF0C0, 0xFFFFFFFF, Effect.FACETS),
	OPAL(Category.EDEL, "Opal", "Opal", 0xE8E8F8FF, 0xE8C0B0E8, 0x60E0D0, 0xFF302050, Effect.AURORA),
	PERLE(Category.EDEL, "Perle", "Pearl", 0xF0FFF8F0, 0xF0D0C0D0, 0xFFFFFF, 0xFF503848, Effect.SHINE),
	GOLD(Category.EDEL, "Gold", "Gold", 0xF0FFD850, 0xF0906000, 0xFFFFE0, 0xFFFFFFFF, Effect.SPARKLE),
	KUPFER(Category.EDEL, "Kupfer", "Copper", 0xF0E08860, 0xF0683018, 0x70E0C0, 0xFFFFFFFF, Effect.SHINE),
	EISEN(Category.EDEL, "Eisen", "Iron", 0xF0E0E0E0, 0xF0808088, 0xFFFFFF, 0xFF202028, Effect.SHINE),
	NETHERIT(Category.MC, "Netherit", "Netherite", 0xF0504448, 0xF0141012, 0xFF9050, 0xFFF0DCCF, Effect.EMBERS),
	OBSIDIAN(Category.MC, "Obsidian", "Obsidian", 0xF0241838, 0xF008040C, 0x7040C0, 0xFFFFFFFF, Effect.PIXELS),
	ENDER(Category.MC, "Ender", "Ender", 0xF0145048, 0xF0061418, 0xC060FF, 0xFFE8D0FF, Effect.STARS),
	PERLENWURF(Category.MC, "Enderperle", "Ender Pearl", 0xF0187868, 0xF0042420, 0x60FFD0, 0xFFFFFFFF, Effect.PULSE),
	NETHER(Category.MC, "Nether", "Nether", 0xF0802020, 0xF0280404, 0xFF7020, 0xFFFFFFFF, Effect.FLAMES),
	WIRR(Category.MC, "Wirrwald", "Warped", 0xF0187878, 0xF0201838, 0x40FFE0, 0xFFFFFFFF, Effect.BUBBLES),
	REDSTONE(Category.MC, "Redstone", "Redstone", 0xF0401010, 0xF0100404, 0xFF2020, 0xFFFFC0C0, Effect.CIRCUIT),
	LAPIS(Category.MC, "Lapis", "Lapis", 0xF02850C0, 0xF0102060, 0x80A8FF, 0xFFFFFFFF, Effect.PIXELS),
	GRAS(Category.MC, "Grasblock", "Grass", 0xF060A838, 0xF0684020, 0xB0F070, 0xFFFFFFFF, Effect.PIXELS),
	SCULK(Category.MC, "Sculk", "Sculk", 0xF0083038, 0xF0020C14, 0x20E8F0, 0xFFB0F8FF, Effect.PULSE),
	TOTEM(Category.MC, "Totem", "Totem", 0xF0D8B028, 0xF0386018, 0x80FF60, 0xFFFFFFFF, Effect.SPARKLE),
	PRISMARIN(Category.MC, "Prismarin", "Prismarine", 0xF058B8A8, 0xF0185058, 0xC0FFF0, 0xFFFFFFFF, Effect.WAVES),
	ELYTRA(Category.MC, "Elytra", "Elytra", 0xF0A0A0C0, 0xF0404060, 0xE0E0FF, 0xFFFFFFFF, Effect.SHINE),
	LAVA(Category.NATUR, "Lava", "Lava", 0xF0FF9010, 0xF0901000, 0xFFE060, 0xFFFFFFFF, Effect.FLAMES),
	FEUER(Category.NATUR, "Feuer", "Fire", 0xF0481008, 0xF0180400, 0xFF9020, 0xFFFFFFFF, Effect.EMBERS),
	EIS(Category.NATUR, "Eis", "Ice", 0xE8F0FCFF, 0xE888C0F0, 0xFFFFFF, 0xFF103860, Effect.SNOW),
	OZEAN(Category.NATUR, "Ozean", "Ocean", 0xF02088D0, 0xF0042858, 0x90E0FF, 0xFFFFFFFF, Effect.WAVES),
	WALD(Category.NATUR, "Wald", "Forest", 0xF0286030, 0xF00C2410, 0x90E050, 0xFFFFFFFF, Effect.LEAVES),
	HERBST(Category.NATUR, "Herbst", "Autumn", 0xF0A85820, 0xF0481C08, 0xFFC040, 0xFFFFFFFF, Effect.LEAVES),
	SAKURA(Category.NATUR, "Sakura", "Sakura", 0xF0FFC8E0, 0xF0E070A0, 0xFFFFFF, 0xFF501030, Effect.PETALS),
	GEWITTER(Category.NATUR, "Gewitter", "Storm", 0xF0485878, 0xF0101420, 0xFFF880, 0xFFFFFFFF, Effect.LIGHTNING),
	SUNSET(Category.NATUR, "Sunset", "Sunset", 0xF0FF8050, 0xF0502080, 0xFFD080, 0xFFFFFFFF, Effect.SHINE),
	NORDLICHT(Category.NATUR, "Nordlicht", "Aurora", 0xF0102840, 0xF0040814, 0x40FFA0, 0xFFFFFFFF, Effect.AURORA),
	NEON(Category.NEON, "Neon", "Neon", 0xF00A0A14, 0xF00A0A14, 0x20F0FF, 0xFF60F8FF, Effect.RUNNER),
	PINK(Category.NEON, "Neonpink", "Neon Pink", 0xF0140812, 0xF0140812, 0xFF30C0, 0xFFFF90E0, Effect.RUNNER),
	PLASMA(Category.NEON, "Plasma", "Plasma", 0xF0280850, 0xF0080418, 0xC040FF, 0xFFFFFFFF, Effect.RUNNER),
	CYBER(Category.NEON, "Cyber", "Cyber", 0xF0101830, 0xF0040810, 0x00E8FF, 0xFFC0F8FF, Effect.SCAN),
	SYNTH(Category.NEON, "Synthwave", "Synthwave", 0xF0601878, 0xF0180830, 0xFF60A0, 0xFFFFFFFF, Effect.SCAN),
	MATRIX(Category.NEON, "Matrix", "Matrix", 0xF0041004, 0xF0000400, 0x20FF40, 0xFFC0FFC0, Effect.MATRIX),
	TOXIC(Category.NEON, "Toxic", "Toxic", 0xF0182808, 0xF0081000, 0x90FF20, 0xFFD0FF90, Effect.BUBBLES),
	LASER(Category.NEON, "Laser", "Laser", 0xF0100810, 0xF0100810, 0xFF2060, 0xFFFFFFFF, Effect.STRIPES),
	REGENBOGEN(Category.NEON, "Bunt", "Rainbow", 0x00000000, 0x00000000, 0xFFFFFF, 0xFFFFFFFF, Effect.RAINBOW),
	SCHWARZ(Category.DARK, "Schwarz", "Black", 0xF81C1C1C, 0xF8000000, 0x707070, 0xFFFFFFFF, Effect.SHINE),
	GALAXIE(Category.DARK, "Galaxie", "Galaxy", 0xF0301868, 0xF0060818, 0xA0B8FF, 0xFFFFFFFF, Effect.COMET),
	VOID(Category.DARK, "Void", "Void", 0xF8080010, 0xF8000000, 0x9060FF, 0xFFFFFFFF, Effect.STARS),
	MITTERNACHT(Category.DARK, "Mitternacht", "Midnight", 0xF0182858, 0xF0040818, 0xFFFFC0, 0xFFFFFFFF, Effect.STARS),
	BLUT(Category.DARK, "Blut", "Blood", 0xF0500008, 0xF0100000, 0xE01020, 0xFFFFFFFF, Effect.BUBBLES),
	SCHATTEN(Category.DARK, "Schatten", "Shadow", 0xF0282830, 0xF0080808, 0x8080A0, 0xFFFFFFFF, Effect.PULSE),
	CARBON(Category.DARK, "Carbon", "Carbon", 0xF0282828, 0xF0101010, 0x606060, 0xFFFFFFFF, Effect.STRIPES),
	GLAS(Category.SPASS, "Frost", "Frost", 0x50FFFFFF, 0x18FFFFFF, 0xFFFFFF, 0xFFFFFFFF, Effect.SHINE),
	WEIHNACHT(Category.SPASS, "Xmas", "Xmas", 0xF0B81828, 0xF00E5028, 0xFFFFFF, 0xFFFFFFFF, Effect.SNOW),
	HALLOWEEN(Category.SPASS, "Grusel", "Spooky", 0xF0E87008, 0xF0280838, 0xFFA020, 0xFFFFE0B0, Effect.BATS),
	LIEBE(Category.SPASS, "Liebe", "Love", 0xF0FF6090, 0xF0901040, 0xFFD0E0, 0xFFFFFFFF, Effect.HEARTS),
	ROSEGOLD(Category.EDEL, "Roségold", "Rose Gold", 0xF0F0B0A0, 0xF0804858, 0xFFE8E0, 0xFFFFFFFF, Effect.SPARKLE),
	MONDSTEIN(Category.EDEL, "Mondstein", "Moonstone", 0xF0506890, 0xF0182038, 0xC8E0FF, 0xFFFFFFFF, Effect.FACETS),
	WARDEN(Category.MC, "Warden", "Warden", 0xF00C3844, 0xF0040C14, 0x39D6E0, 0xFFD0FCFF, Effect.PULSE),
	TRIAL(Category.MC, "Tresor", "Vault", 0xF0405058, 0xF0141C20, 0xFF9A40, 0xFFFFFFFF, Effect.EMBERS),
	TIEFSEE(Category.NATUR, "Tiefsee", "Deep Sea", 0xF0083858, 0xF0020818, 0x30D0C0, 0xFFFFFFFF, Effect.BUBBLES),
	LAVENDEL(Category.NATUR, "Lavendel", "Lavender", 0xF0705AA8, 0xF0281C48, 0xD8C0FF, 0xFFFFFFFF, Effect.PETALS),
	VULKAN(Category.NATUR, "Vulkan", "Volcano", 0xF0301814, 0xF00C0604, 0xFF5418, 0xFFFFFFFF, Effect.FLAMES),
	VAPOR(Category.NEON, "Vaporwave", "Vaporwave", 0xF02C1858, 0xF00C0A2C, 0x50F0E0, 0xFFFFD0F4, Effect.SCAN),
	LIMETTE(Category.NEON, "Neonlime", "Neon Lime", 0xF00C1408, 0xF00C1408, 0xB8FF20, 0xFFE8FFB0, Effect.CIRCUIT),
	ECLIPSE(Category.DARK, "Eclipse", "Eclipse", 0xF0181018, 0xF0040206, 0xFFB040, 0xFFFFFFFF, Effect.RUNNER),
	GRAPHIT(Category.DARK, "Graphit", "Graphite", 0xF0343840, 0xF0121418, 0xA8B4C8, 0xFFFFFFFF, Effect.SHINE),
	KARMESIN(Category.DARK, "Karmesin", "Crimson", 0xF0280810, 0xF0080204, 0xFF3050, 0xFFFFFFFF, Effect.RUNNER),
	EIGENES(Category.SPASS, "Eigenes", "Custom", 0x00000000, 0x00000000, 0x000000, 0xFFFFFFFF, Effect.SHINE);

	public enum Category {
		EDEL("Edelsteine", "Gems"), MC("Minecraft", "Minecraft"), NATUR("Natur", "Nature"),
		NEON("Neon", "Neon"), DARK("Dunkel", "Dark"), SPASS("Spezial", "Special");

		private final String de, en;

		Category(String de, String en) {
			this.de = de;
			this.en = en;
		}

		public String label() {
			return Settings.s(de, en);
		}
	}

	private enum Effect {
		SHINE, SPARKLE, STARS, FACETS, SNOW, BATS, RAINBOW, FLAMES, WAVES, BUBBLES, HEARTS, LEAVES, PETALS,
		MATRIX, LIGHTNING, EMBERS, AURORA, SCAN, STRIPES, PIXELS, RUNNER, PULSE, COMET, CIRCUIT
	}

	public static final int BOX_HEIGHT = 22;
	private static final int[] ROUND = {4, 2, 1, 1};
	private static final int[] SQUARE = {};

	/** Für die Einblend-Animation: 0 = unsichtbar, 1 = ganz sichtbar. */
	public static float fade = 1f;
	/** Design, das gerade nur in der Vorschau gezeigt wird (sonst null). */
	public static Design preview;
	/** true = Motiv steht still (spart Leistung im Design-Menü). */
	public static boolean still = false;

	public final Category category;
	private final String de, en;
	private final int top, bottom, accent, text;
	private final Effect effect;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary_design.txt");
	private static Design current;

	Design(Category category, String de, String en, int top, int bottom, int accent, int text, Effect effect) {
		this.category = category;
		this.de = de;
		this.en = en;
		this.top = top;
		this.bottom = bottom;
		this.accent = accent;
		this.text = text;
		this.effect = effect;
	}

	public String label() {
		return Settings.s(de, en);
	}

	public int top() {
		return top & 0xFFFFFF;
	}

	public int bottom() {
		return bottom & 0xFFFFFF;
	}

	public int accent() {
		return accent & 0xFFFFFF;
	}

	/** Name des Motivs, z. B. "SNOW". */
	public String effect() {
		return effect.name();
	}

	public boolean favorite() {
		return Settings.getSet("favoriteDesigns").contains(name());
	}

	/** Zeichnet ein Item-Kästchen mit Anzahl (oder in der Vorschau mit Namen). */
	public void draw(DrawContext context, TextRenderer font, ItemStack icon, String value, boolean empty,
			int x, int y, int width) {
		long time = still ? 1200 : System.currentTimeMillis();
		int first = top;
		int second = bottom;
		if (effect == Effect.RAINBOW) {
			float hue = (time % 6000) / 6000f;
			first = 0xE0000000 | hue(hue);
			second = 0xE0000000 | hue(hue + 0.25f);
		} else if (this == EIGENES) {
			first = 0xE8000000 | Settings.getInt("customTop", 0x3060C0);
			second = 0xE8000000 | Settings.getInt("customBottom", 0x101830);
		}

		if (effect == Effect.RUNNER) {
			box(context, x - 1, y - 1, width + 2, BOX_HEIGHT + 2, visible(alpha(0x60)), visible(alpha(0x60)));
		}
		box(context, x, y, width, BOX_HEIGHT, visible(first), visible(second));
		decorate(context, x, y, width, time);
		box(context, x + 3, y + 2, 20, 18, visible(alpha(0x38)), visible(alpha(0x18)));
		context.drawItem(icon, x + 5, y + 3);

		int color = Settings.textColor() != 0 ? Settings.textColor() : text;
		boolean dark = ((color >> 16) & 0xFF) < 0x80 && ((color >> 8) & 0xFF) < 0x80;
		context.drawText(font, Settings.lit(value), x + 28, y + 7, empty ? 0xFFA0A0A0 : color, !dark);
	}

	/** Wendet Deckkraft und Einblenden auf eine Farbe an. */
	private static int visible(int color) {
		int a = Math.round((color >>> 24) * (Settings.opacity() / 100f) * fade);
		return (a << 24) | (color & 0xFFFFFF);
	}

	private int accentColor() {
		return this == EIGENES ? Settings.getInt("customAccent", 0x80C0FF) : accent;
	}

	private int alpha(int a) {
		return (a << 24) | accentColor();
	}

	// Zeichenfläche des aktuellen Kästchens, damit kein Effekt darüber hinausragt
	private static int minX, minY, maxX, maxY;

	private void dot(DrawContext context, int x, int y, int w, int h, int color) {
		int x1 = Math.max(x, minX), y1 = Math.max(y, minY);
		int x2 = Math.min(x + w, maxX), y2 = Math.min(y + h, maxY);
		if (x1 < x2 && y1 < y2) context.fill(x1, y1, x2, y2, visible(color));
	}

	private static int wave(double v, int size) {
		return (int) Math.round(Math.sin(v) * size);
	}

	private void shine(DrawContext context, int x, int y, int width, long time) {
		int pos = (int) (time / 16 % (width * 3L));
		for (int row = 1; row < BOX_HEIGHT - 1; row++) {
			int sx = x + pos - row / 2;
			dot(context, sx, y + row, 3, 1, 0x40FFFFFF);
			dot(context, sx + 5, y + row, 1, 1, 0x30FFFFFF);
		}
	}

	private void decorate(DrawContext context, int x, int y, int width, long time) {
		minX = x + 2;
		maxX = x + width - 2;
		minY = y + 1;
		maxY = y + BOX_HEIGHT - 1;
		int h = BOX_HEIGHT;
		dot(context, x + 4, y + 1, width - 8, 1, alpha(0x70));
		dot(context, x + 4, y + h - 2, width - 8, 1, 0x50000000);
		switch (effect) {
			case SHINE -> shine(context, x, y, width, time);
			case SPARKLE -> {
				shine(context, x, y, width, time);
				sparkle(context, x + width - 8, y + 6, time);
				sparkle(context, x + width - 18, y + 15, time + 500);
				sparkle(context, x + width - 30, y + 7, time + 950);
			}
			case FACETS -> {
				for (int row = 0; row < h; row++) {
					dot(context, x + width - 34 + row / 2, y + row, 10, 1, alpha(0x38));
					dot(context, x + width - 18 - row / 3, y + row, 7, 1, 0x28FFFFFF);
					dot(context, x + width - 9 + row / 2, y + row, 12, 1, alpha(0x22));
				}
				sparkle(context, x + width - 12, y + 7, time);
				shine(context, x, y, width, time);
			}
			case STARS -> {
				for (int i = 0; i < 14; i++) {
					int a = 0x30 + (int) (0xB0 * Math.abs(Math.sin(time / 500.0 + i * 1.7)));
					dot(context, x + 25 + (i * 37) % Math.max(1, width - 28), y + 2 + (i * 11) % 18, 1, 1, alpha(a));
				}
				sparkle(context, x + width - 10, y + 8, time);
			}
			case COMET -> {
				for (int i = 0; i < 10; i++) {
					dot(context, x + 4 + (i * 29) % width, y + 2 + (i * 7) % 18, 1, 1, alpha(0x90));
				}
				int pos = (int) (time / 14 % (width * 2L));
				for (int i = 0; i < 14; i++) {
					dot(context, x + pos - i * 2, y + 4 + pos / 12 % 10 - i / 3, 2, 1, alpha(0xF0 - i * 16));
				}
			}
			case SNOW -> {
				for (int i = 0; i < 14; i++) {
					int sy = (int) ((time / (80 + i * 9) + i * 7) % h);
					int size = i % 4 == 0 ? 2 : 1;
					dot(context, x + 3 + (i * 23) % width + wave(time / 400.0 + i, 2), y + sy, size, size, 0xD0FFFFFF);
				}
				dot(context, x + 3, y + 1, width - 6, 1, 0xF0FFFFFF);
				for (int i = 0; i < width / 9; i++) dot(context, x + 5 + i * 9, y + 2, 4, 1 + i % 2, 0xF0FFFFFF);
			}
			case BATS -> {
				dot(context, x + width - 14, y + 4, 6, 6, 0xC0FFE080); // Mond
				for (int i = 0; i < 3; i++) {
					int bx = x + 24 + (int) ((time / (35 + i * 20) + i * 31) % width);
					int by = y + 3 + i * 6 + wave(time / 200.0 + i * 3, 2);
					int wing = (int) ((time / 140 + i) % 2);
					dot(context, bx, by + 1, 2, 2, 0xF0100010);
					dot(context, bx - 3, by + wing, 3, 1, 0xF0100010);
					dot(context, bx + 2, by + wing, 3, 1, 0xF0100010);
				}
			}
			case RAINBOW -> {
				for (int i = 0; i < width; i += 2) {
					dot(context, x + i, y + h - 4, 2, 2, 0xF0000000 | hue((i / (float) width + time / 2000f) % 1f));
				}
				shine(context, x, y, width, time);
			}
			case FLAMES -> {
				for (int i = 0; i < width; i += 2) {
					int tall = 5 + wave(time / 130.0 + i * 0.7, 3) + wave(time / 210.0 + i * 0.3, 2);
					dot(context, x + i, y + h - tall, 2, tall, alpha(0x80));
					dot(context, x + i, y + h - tall / 2, 2, tall / 2, 0x90FFE080);
				}
			}
			case EMBERS -> {
				for (int i = 0; i < 16; i++) {
					int rise = (int) ((time / (60 + i * 7) + i * 13) % h);
					dot(context, x + 4 + (i * 31) % width + wave(time / 300.0 + i, 2), y + h - rise, 1, 1,
							alpha(0xF0 - rise * 8));
				}
				dot(context, x, y + h - 4, width, 3, alpha(0x38));
			}
			case WAVES -> {
				for (int i = 0; i < width; i++) {
					dot(context, x + i, y + 13 + wave(time / 260.0 + i * 0.22, 2), 1, h, alpha(0x30));
					dot(context, x + i, y + 16 + wave(time / 190.0 + i * 0.31 + 2, 2), 1, h, alpha(0x40));
					dot(context, x + i, y + 13 + wave(time / 260.0 + i * 0.22, 2), 1, 1, alpha(0xB0));
				}
			}
			case BUBBLES -> {
				for (int i = 0; i < 8; i++) {
					int rise = (int) ((time / (55 + i * 11) + i * 17) % (h + 6));
					int bx = x + 24 + (i * 19) % Math.max(1, width - 28);
					int by = y + h - rise;
					int r = 2 + i % 3;
					dot(context, bx, by, r, 1, alpha(0xB0));
					dot(context, bx, by + r + 1, r, 1, alpha(0xB0));
					dot(context, bx - 1, by + 1, 1, r, alpha(0xB0));
					dot(context, bx + r, by + 1, 1, r, alpha(0xB0));
				}
			}
			case HEARTS -> {
				for (int i = 0; i < 5; i++) {
					int rise = (int) ((time / (90 + i * 15) + i * 9) % (h + 6));
					int hx = x + 26 + (i * 17) % Math.max(1, width - 32);
					int hy = y + h - rise;
					dot(context, hx, hy, 2, 2, alpha(0xD0));
					dot(context, hx + 3, hy, 2, 2, alpha(0xD0));
					dot(context, hx, hy + 1, 5, 2, alpha(0xD0));
					dot(context, hx + 1, hy + 3, 3, 1, alpha(0xD0));
					dot(context, hx + 2, hy + 4, 1, 1, alpha(0xD0));
				}
			}
			case LEAVES, PETALS -> {
				boolean petals = effect == Effect.PETALS;
				for (int i = 0; i < 9; i++) {
					int fall = (int) ((time / (90 + i * 12) + i * 8) % (h + 4));
					int lx = x + 22 + (i * 21) % Math.max(1, width - 24) + wave(time / 350.0 + i, 3);
					dot(context, lx, y + fall - 2, 3, 2, alpha(petals ? 0xE0 : 0xC0));
					dot(context, lx + 1, y + fall, 3, 1, alpha(petals ? 0xB0 : 0x90));
				}
			}
			case MATRIX -> {
				for (int c = 0; c * 5 < width; c++) {
					int head = (int) ((time / (60 + (c * 37) % 70) + c * 13) % (h + 12));
					for (int i = 0; i < 6; i++) dot(context, x + 3 + c * 5, y + head - i * 3, 2, 2, alpha(0xC0 - i * 0x1E));
				}
			}
			case LIGHTNING -> {
				long cycle = time % 1700;
				if (cycle < 220 && cycle / 60 % 2 == 0) {
					int lx = x + width - 16 - (int) (time / 1700 % 3) * 12;
					dot(context, x, y, width, h, 0x50FFFFFF);
					for (int row = 0; row < h; row += 3) dot(context, lx + (row / 3 % 2) * 3 - row / 4, y + row, 2, 4, alpha(0xFF));
				}
				for (int i = 0; i < 10; i++) {
					int fall = (int) ((time / 20 + i * 9) % h);
					dot(context, x + 5 + (i * 17) % width, y + fall, 1, 3, 0x60A0C0FF);
				}
			}
			case AURORA -> {
				for (int i = 0; i < width; i += 2) {
					int top1 = 4 + wave(time / 600.0 + i * 0.09, 3);
					dot(context, x + i, y + top1, 2, 7, alpha(0x40));
					dot(context, x + i, y + top1, 2, 1, alpha(0xA0));
					dot(context, x + i, y + 11 + wave(time / 450.0 + i * 0.12 + 3, 3), 2, 6, 0x309060FF);
				}
			}
			case SCAN -> {
				for (int i = 4; i < width; i += 8) dot(context, x + i, y + 11, 1, h, alpha(0x40));
				for (int row = 12; row < h; row += 3) dot(context, x, y + row, width, 1, alpha(0x50));
				dot(context, x, y + (int) (time / 70 % h), width, 1, alpha(0x80));
			}
			case STRIPES -> {
				int shift = (int) (time / 80 % 12);
				for (int i = -h; i < width; i += 12) {
					for (int row = 0; row < h; row++) dot(context, x + i + shift + (h - row) / 2, y + row, 5, 1, alpha(0x30));
				}
			}
			case PIXELS -> {
				for (int px = 0; px * 3 < width; px++) {
					for (int py = 0; py * 3 < h; py++) {
						int n = ((px * 73856093) ^ (py * 19349663) ^ (ordinal() * 83492791)) >>> 3;
						if (n % 5 == 0) dot(context, x + px * 3, y + py * 3, 3, 3, alpha(0x38));
						else if (n % 5 == 1) dot(context, x + px * 3, y + py * 3, 3, 3, 0x38000000);
					}
				}
				shine(context, x, y, width, time);
			}
			case RUNNER -> {
				int round = 2 * (width - 6) + 2 * (h - 2);
				for (int i = 0; i < round; i++) {
					int p = (int) ((i + time / 18) % round);
					int glow = i < round / 3 ? 0xFF - i * 0xC0 / (round / 3) : 0x38;
					int top = width - 6, side = h - 2;
					if (p < top) dot(context, x + 3 + p, y + 1, 1, 1, alpha(glow));
					else if (p < top + side) dot(context, x + width - 3, y + 1 + p - top, 1, 1, alpha(glow));
					else if (p < 2 * top + side) dot(context, x + width - 4 - (p - top - side), y + h - 2, 1, 1, alpha(glow));
					else dot(context, x + 2, y + h - 2 - (p - 2 * top - side), 1, 1, alpha(glow));
				}
			}
			case PULSE -> {
				int grow = (int) (time / 30 % width);
				dot(context, x + 13 + grow, y + 2, 2, h - 4, alpha(Math.max(0, 0xC0 - grow * 0xC0 / width)));
				int second = (grow + width / 2) % width;
				dot(context, x + 13 + second, y + 4, 2, h - 8, alpha(Math.max(0, 0xA0 - second * 0xA0 / width)));
				int a = (int) (0x40 * Math.abs(Math.sin(time / 600.0)));
				dot(context, x, y, width, h, alpha(a));
			}
			case CIRCUIT -> {
				for (int i = 0; i < 4; i++) {
					int ly = y + 4 + i * 5;
					int bend = x + 30 + (i * 17) % Math.max(1, width - 40);
					dot(context, x + 24, ly, bend - x - 24, 1, alpha(0x60));
					dot(context, bend, ly, 1, 4, alpha(0x60));
					dot(context, bend, ly + 3, width, 1, alpha(0x60));
					int p = (int) ((time / 20 + i * 23) % width);
					dot(context, x + 24 + p, p < bend - x - 24 ? ly : ly + 3, 3, 1, alpha(0xFF));
				}
			}
		}
	}

	private void sparkle(DrawContext context, int cx, int cy, long time) {
		int a = (int) (0xF0 * Math.abs(Math.sin(time / 420.0)));
		if (a < 0x10) return;
		dot(context, cx, cy - 3, 1, 7, alpha(a));
		dot(context, cx - 3, cy, 7, 1, alpha(a));
		dot(context, cx - 1, cy - 1, 3, 3, alpha(a / 2));
	}

	/** Regenbogenfarbe zu einem Farbton zwischen 0 und 1. */
	private static int hue(float h) {
		int rgb = 0;
		for (int i = 0; i < 3; i++) {
			float k = (h * 6 + new float[]{5, 3, 1}[i]) % 6;
			float v = 1 - 0.75f * Math.max(0, Math.min(1, Math.min(k, 4 - k)));
			rgb = (rgb << 8) | Math.round(v * 220);
		}
		return rgb;
	}

	/** Kästchen mit der gewählten Eckenform. */
	private static void box(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
		fillShape(context, x, y, width, height, top, bottom, Settings.getBool("square", true) ? SQUARE : ROUND);
	}

	/** Rechteck mit runden Ecken und Farbverlauf (für die Menüs). */
	public static void roundedRect(DrawContext context, int x, int y, int width, int height, int top, int bottom) {
		fillShape(context, x, y, width, height, top, bottom, ROUND);
	}

	private static void fillShape(DrawContext context, int x, int y, int width, int height, int top, int bottom,
			int[] insets) {
		int corner = Math.min(insets.length, height / 2);
		float last = Math.max(1, height - 1);
		for (int row = 0; row < corner; row++) {
			int low = height - 1 - row;
			context.fill(x + insets[row], y + row, x + width - insets[row], y + row + 1, mix(top, bottom, row / last));
			context.fill(x + insets[row], y + low, x + width - insets[row], y + low + 1, mix(top, bottom, low / last));
		}
		// Die Mitte in einem Stück statt Zeile für Zeile
		context.fillGradient(x, y + corner, x + width, y + height - corner,
				mix(top, bottom, corner / last), mix(top, bottom, (height - 1 - corner) / last));
	}

	private static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int from = (a >>> shift) & 0xFF;
			int to = (b >>> shift) & 0xFF;
			result |= Math.round(from + (to - from) * t) << shift;
		}
		return result;
	}

	public static Design current() {
		if (current == null) {
			current = KRISTALL;
			try {
				if (Files.exists(FILE)) current = valueOf(Files.readString(FILE).trim());
			} catch (IOException | IllegalArgumentException e) {
				System.err.println("[Invsee Summary] Design konnte nicht gelesen werden: " + e);
			}
		}
		return current;
	}

	public static void select(Design design) {
		current = design;
		Preview.changed();
		try {
			Files.writeString(FILE, design.name());
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Design konnte nicht gespeichert werden: " + e);
		}
	}
}
