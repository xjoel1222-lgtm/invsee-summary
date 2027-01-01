package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Erkennt Mitspieler. Viele Server nutzen keine Minecraft-Teams, deshalb zählen zusätzlich
 * Namensfarbe, Farbe der Lederrüstung und die eigene Mate-Liste.
 */
public final class Teams {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private Teams() {}

	public static boolean isMate(MinecraftClient client, PlayerEntity player) {
		if (Settings.getSet("mates").contains(key(player))) return true;
		PlayerEntity self = client.player;
		if (Settings.getBool("mateTeam", true) && self.isTeammate(player)) return true;
		if (Settings.getBool("mateColor", true)
				&& !Collections.disjoint(nameColors(client, self), nameColors(client, player))) return true;
		if (Settings.getBool("mateArmor", true)) {
			Set<Integer> own = armorColors(self);
			own.retainAll(armorColors(player));
			return !own.isEmpty();
		}
		return false;
	}

	/** Eintrag in der Mate-Liste. */
	public static String key(PlayerEntity player) {
		return player.getNameForScoreboard().toLowerCase(Locale.ROOT);
	}

	/**
	 * Farben des Namens in der Spielerliste und über dem Kopf; manche Server färben nur eines davon.
	 * Weiß und Grau sagen nichts aus und zählen nicht.
	 */
	private static Set<Integer> nameColors(MinecraftClient client, PlayerEntity player) {
		Set<Integer> colors = new HashSet<>();
		PlayerListEntry entry = client.player.networkHandler.getPlayerListEntry(player.getUuid());
		String name = player.getNameForScoreboard();
		if (entry != null && entry.getDisplayName() != null) addColor(colors, entry.getDisplayName(), name);
		addColor(colors, player.getDisplayName(), name);
		if (player.getScoreboardTeam() != null) {
			Integer team = player.getScoreboardTeam().getColor().getColorValue();
			if (team != null) colors.add(team);
		}
		colors.removeIf(color -> color == 0xFFFFFF || color == 0xAAAAAA || color == 0x555555);
		return colors;
	}

	private static void addColor(Set<Integer> colors, Text shown, String name) {
		Integer color = shown.visit((style, part) -> part.contains(name) && style.getColor() != null
				? Optional.of(style.getColor().getRgb()) : Optional.<Integer>empty(), Style.EMPTY).orElse(null);
		if (color == null) color = legacyColor(shown.getString(), name);
		if (color != null) colors.add(color);
	}

	/** Letzter Farbcode (§c usw.) vor dem Namen. */
	private static Integer legacyColor(String text, String name) {
		int end = text.indexOf(name);
		for (int i = end - 2; i >= 0; i--) {
			if (text.charAt(i) != '§') continue;
			Formatting format = Formatting.byCode(text.charAt(i + 1));
			if (format != null && format.isColor()) return format.getColorValue();
		}
		return null;
	}

	private static Set<Integer> armorColors(PlayerEntity player) {
		Set<Integer> colors = new HashSet<>();
		for (EquipmentSlot slot : ARMOR) {
			DyedColorComponent dyed = player.getEquippedStack(slot).get(DataComponentTypes.DYED_COLOR);
			if (dyed != null) colors.add(dyed.rgb());
		}
		return colors;
	}
}
