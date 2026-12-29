package de.invsee.summary;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/** Speichert die ausgewählten Items in config/invseesummary.json. */
public final class SummaryConfig {
	public static final Set<Item> SELECTED = new LinkedHashSet<>();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invseesummary.json");

	private SummaryConfig() {}

	public static void load() {
		if (!Files.exists(FILE)) return;
		try {
			String[] ids = GSON.fromJson(Files.readString(FILE), String[].class);
			if (ids == null) return;
			for (String id : ids) {
				Identifier identifier = id == null ? null : Identifier.tryParse(id);
				if (identifier == null) continue;
				Item item = Registries.ITEM.get(identifier);
				if (item != Items.AIR) SELECTED.add(item);
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[Invsee Summary] Config konnte nicht gelesen werden: " + e);
		}
	}

	public static void save() {
		Preview.changed();
		try {
			String[] ids = SELECTED.stream().map(i -> Registries.ITEM.getId(i).toString()).toArray(String[]::new);
			Files.writeString(FILE, GSON.toJson(ids));
		} catch (IOException e) {
			System.err.println("[Invsee Summary] Config konnte nicht gespeichert werden: " + e);
		}
	}

	public static void toggle(Item item) {
		if (!SELECTED.remove(item)) SELECTED.add(item);
		save();
	}
}
