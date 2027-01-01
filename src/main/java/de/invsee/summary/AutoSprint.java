package de.invsee.summary;

import net.minecraft.client.MinecraftClient;

/** Hält die Sprint-Taste gedrückt, wie wenn man sie selbst festhält. */
public final class AutoSprint {
	private static boolean holding = false;

	private AutoSprint() {}

	public static void tick(MinecraftClient client) {
		if (client.player == null || client.currentScreen != null) return;
		boolean wanted = Settings.active() && Settings.getBool("autoSprint", false)
				&& !Freecam.active(); // sonst wäre die Freecam immer im Schnellflug
		if (wanted) {
			// Bei "Sprinten umschalten" bleibt die Taste an, sonst wird sie einfach gehalten
			if (!client.options.sprintKey.isPressed()) client.options.sprintKey.setPressed(true);
			holding = true;
		} else if (holding) {
			boolean toggles = client.options.getSprintToggled().getValue();
			if (!toggles) client.options.sprintKey.setPressed(false);
			else if (client.options.sprintKey.isPressed()) client.options.sprintKey.setPressed(true);
			holding = false;
		}
	}
}
