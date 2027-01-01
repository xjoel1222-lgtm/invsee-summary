package de.invsee.summary;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Warnt unter dem Fadenkreuz, wenn ein eigenes Rüstungsteil fast kaputt ist. */
public final class ArmorWarning {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private ArmorWarning() {}

	/** Schwelle in Prozent, 0 = aus. */
	public static int limit() {
		return Settings.getInt("armorWarn", 0);
	}

	public static void hud(DrawContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!Settings.active() || limit() <= 0 || client.player == null) return;
		int y = context.getScaledWindowHeight() / 2 + 18;
		for (int i = 0; i < ARMOR.length; i++) {
			ItemStack stack = client.player.getEquippedStack(ARMOR[i]);
			if (stack.isEmpty() || !stack.isDamageable()) continue;
			int left = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
			if (left > limit()) continue;
			String line = stack.getName().getString() + ": " + left + "%"; // richtiger Name, auch bei Elytra
			int x = (context.getScaledWindowWidth() - client.textRenderer.getWidth(Settings.lit(line))) / 2;
			// Die Warnung pulsiert, damit man sie im Kampf nicht übersieht
			int glow = (int) (110 * Math.abs(Math.sin(System.currentTimeMillis() / 260.0)));
			context.drawText(client.textRenderer, Settings.lit(line), x, y, 0xFFFF0000 | (0x45 + glow) * 0x0101, true);
			y += 11;
		}
	}
}
