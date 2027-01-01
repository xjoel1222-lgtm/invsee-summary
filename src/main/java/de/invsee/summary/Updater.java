package de.invsee.summary;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Prüft auf GitHub, ob es eine neuere Version gibt, und lädt sie auf Wunsch herunter. */
public final class Updater {
	private static final String REPO = "xjoel1222-lgtm/invsee-summary";

	public enum State { NONE, AVAILABLE, LOADING, READY, FAILED }

	private static volatile State state = State.NONE;
	private static volatile String version = "", notes = "", url = "", digest = "";

	private static volatile int search = 0; // 0 noch nicht, 1 läuft, 2 aktuell, 3 fehlgeschlagen

	private Updater() {}

	/** Text für den Knopf "Jetzt suchen". */
	public static String searchText() {
		if (state != State.NONE) return Settings.s("Neu: ", "New: ") + version;
		return switch (search) {
			case 1 -> Settings.s("Sucht...", "Looking...");
			case 2 -> Settings.s("Aktuell", "Up to date");
			case 3 -> Settings.s("Kein Netz?", "Offline?");
			default -> Settings.s("Suchen", "Search");
		};
	}

	public static State state() {
		return state;
	}

	public static String version() {
		return version;
	}

	public static String notes() {
		return notes;
	}

	public static String current() {
		return FabricLoader.getInstance().getModContainer("invseesummary")
				.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("0");
	}

	/** true, wenn diese Version schon einmal geladen wurde, die alte aber noch läuft. */
	public static boolean swapFailed() {
		return state == State.AVAILABLE && version.equals(Settings.getString("updateLoaded", ""));
	}

	private static HttpClient client() {
		return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL)
				.connectTimeout(Duration.ofSeconds(10)).build();
	}

	private static HttpRequest request(String address) {
		return HttpRequest.newBuilder(URI.create(address)).header("User-Agent", "invsee-summary")
				.timeout(Duration.ofSeconds(60)).build();
	}

	/** Einmal beim Start, im Hintergrund; ohne Internet passiert einfach nichts. */
	public static void check() {
		if (Settings.active() && Settings.getBool("updateCheck", true)) searchNow();
	}

	public static void searchNow() {
		if (state != State.NONE || search == 1) return;
		search = 1;
		background(() -> {
			try {
				HttpResponse<String> response = client().send(
						request("https://api.github.com/repos/" + REPO + "/releases/latest"),
						HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
				if (response.statusCode() != 200) {
					search = 3;
					return;
				}
				JsonObject release = JsonParser.parseString(response.body()).getAsJsonObject();
				String found = release.get("tag_name").getAsString().replaceFirst("^v", "");
				if (!found.matches("[0-9]+(\\.[0-9]+)*") || !newer(found, current())) {
					search = 2;
					return;
				}
				for (JsonElement element : release.getAsJsonArray("assets")) {
					JsonObject asset = element.getAsJsonObject();
					String name = asset.get("name").getAsString();
					String link = asset.get("browser_download_url").getAsString();
					if (!name.endsWith(".jar") || name.endsWith("-sources.jar")
							|| !link.startsWith("https://github.com/" + REPO + "/")) continue;
					version = found;
					url = link;
					digest = asset.has("digest") && !asset.get("digest").isJsonNull() ? asset.get("digest").getAsString() : "";
					notes = release.get("body").isJsonNull() ? "" : release.get("body").getAsString();
					state = State.AVAILABLE;
					return;
				}
				search = 2; // neue Version ohne Jar: noch nichts zu laden
			} catch (IOException | InterruptedException | RuntimeException e) {
				search = 3;
				System.err.println("[Invsee Summary] Update-Prüfung fehlgeschlagen: " + e);
			}
		});
	}

	/** Lädt die neue Jar neben die alte; getauscht wird erst beim Beenden. */
	public static void download() {
		if (state != State.AVAILABLE && state != State.FAILED) return;
		state = State.LOADING;
		background(() -> {
			try {
				Path old = ownJar();
				Path loaded = old.resolveSibling("invsee-summary-" + version + ".jar.update");
				HttpResponse<Path> response = client().send(request(url), HttpResponse.BodyHandlers.ofFile(loaded));
				if (response.statusCode() != 200 || !valid(loaded)) {
					Files.deleteIfExists(loaded);
					state = State.FAILED;
					return;
				}
				swapOnExit(old, loaded, old.resolveSibling("invsee-summary-" + version + ".jar"));
				Settings.setString("updateLoaded", version);
				state = State.READY;
			} catch (IOException | InterruptedException | NoSuchAlgorithmException | RuntimeException e) {
				System.err.println("[Invsee Summary] Update konnte nicht geladen werden: " + e);
				state = State.FAILED;
			}
		});
	}

	private static void background(Runnable task) {
		Thread thread = new Thread(task, "invsee-update");
		thread.setDaemon(true);
		thread.start();
	}

	private static Path ownJar() throws IOException {
		Path path = FabricLoader.getInstance().getModContainer("invseesummary")
				.map(mod -> mod.getOrigin().getPaths().get(0)).orElse(null);
		if (path == null || !path.toString().endsWith(".jar")) throw new IOException("Keine Jar gefunden: " + path);
		return path.toAbsolutePath();
	}

	/** Prüfsumme (falls GitHub eine nennt) und Inhalt: ist es wirklich diese Mod? */
	private static boolean valid(Path file) throws IOException, NoSuchAlgorithmException {
		if (digest.startsWith("sha256:")) {
			String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
			if (!digest.substring(7).equalsIgnoreCase(hash)) return false;
		}
		try (ZipFile zip = new ZipFile(file.toFile())) {
			ZipEntry entry = zip.getEntry("fabric.mod.json");
			if (entry == null) return false;
			String json = new String(zip.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
			return JsonParser.parseString(json).getAsJsonObject().get("id").getAsString().equals("invseesummary");
		}
	}

	private static void swapOnExit(Path old, Path loaded, Path target) throws IOException {
		// Kopie im Temp-Ordner, damit das Hilfsprogramm keine der beiden Dateien selbst blockiert
		Path helper = Files.createTempFile("invsee-update", ".jar");
		Files.copy(loaded, helper, StandardCopyOption.REPLACE_EXISTING);
		boolean windows = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).startsWith("windows");
		String java = Path.of(System.getProperty("java.home"), "bin", windows ? "javaw.exe" : "java").toString();
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			try {
				new ProcessBuilder(java, "-cp", helper.toString(), "de.invsee.summary.UpdateSwapper",
						old.toString(), loaded.toString(), target.toString())
						.redirectOutput(ProcessBuilder.Redirect.DISCARD)
						.redirectError(ProcessBuilder.Redirect.DISCARD)
						.start();
			} catch (IOException e) {
				System.err.println("[Invsee Summary] Update konnte nicht eingesetzt werden: " + e);
			}
		}));
	}

	/** Vergleicht Versionen Zahl für Zahl, z. B. 1.0.12 ist neuer als 1.0.9. */
	static boolean newer(String found, String installed) {
		String[] a = found.split("\\."), b = installed.split("[^0-9]+");
		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			long x = i < a.length ? Long.parseLong(a[i]) : 0;
			long y = i < b.length && !b[i].isEmpty() ? Long.parseLong(b[i]) : 0;
			if (x != y) return x > y;
		}
		return false;
	}
}
