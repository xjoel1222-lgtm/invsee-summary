package de.invsee.summary.mixin;

import de.invsee.summary.Feature;
import de.invsee.summary.GlowState;
import de.invsee.summary.HitColor;
import de.invsee.summary.Palette;
import de.invsee.summary.Settings;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Färbt getragene Rüstung mit Blast Protection rot. Bei Turtle- oder Gapple-Farbe
 * bleiben nur Hose und Schuhe rot; Helm und Brustplatte zeigen den Effekt.
 */
@Mixin(EquipmentRenderer.class)
public class EquipmentRendererMixin {
	@Unique
	private static final String RENDER = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;"
			+ "Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
			+ "Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;"
			+ "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V";

	@Unique
	private static boolean invsee$red = false;

	@Unique
	private static int invsee$glow = 0;

	@Unique
	private static boolean invsee$hurt = false;

	@Inject(method = RENDER, at = @At("HEAD"), cancellable = true)
	private void invsee$start(EquipmentModel.LayerType layerType, RegistryKey<?> assetKey, Model<?> model,
			Object state, ItemStack stack, MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
			Identifier textureId, int outlineColor, int initialOrder, CallbackInfo ci) {
		invsee$hurt = Settings.active() && HitColor.on() && Settings.getBool("hitArmor", false)
				&& state instanceof LivingEntityRenderState living && living.hurt;
		if (!Settings.active()) {
			invsee$glow = 0;
			invsee$red = false;
			return;
		}
		// Eigene Rüstung ausblenden: wird nur bei dir nicht gezeichnet, getragen bleibt sie
		if (state instanceof GlowState self && self.invsee$isSelf() && invsee$hidden(stack)) {
			ci.cancel();
			return;
		}
		invsee$glow = state instanceof GlowState glow ? glow.invsee$getGlow() : 0;
		invsee$red = Feature.BLAST_RED.on() && stack.getEnchantments().getEnchantments().stream()
				.anyMatch(entry -> entry.matchesKey(Enchantments.BLAST_PROTECTION))
				&& (invsee$glow == 0 || stack.isIn(ItemTags.LEG_ARMOR) || stack.isIn(ItemTags.FOOT_ARMOR));
	}

	/** Elytra gehört zu keinem Rüstungs-Tag und bleibt deshalb sichtbar. */
	@Unique
	private static boolean invsee$hidden(ItemStack stack) {
		return Settings.getBool("hideHelmet", false) && stack.isIn(ItemTags.HEAD_ARMOR)
				|| Settings.getBool("hideChest", false) && stack.isIn(ItemTags.CHEST_ARMOR)
				|| Settings.getBool("hideLegs", false) && stack.isIn(ItemTags.LEG_ARMOR)
				|| Settings.getBool("hideBoots", false) && stack.isIn(ItemTags.FOOT_ARMOR);
	}

	@Inject(method = RENDER, at = @At("RETURN"))
	private void invsee$end(EquipmentModel.LayerType layerType, RegistryKey<?> assetKey, Model<?> model,
			Object state, ItemStack stack, MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
			Identifier textureId, int outlineColor, int initialOrder, CallbackInfo ci) {
		invsee$red = false;
		invsee$glow = 0;
		invsee$hurt = false;
	}

	@Inject(method = "getDyeColor", at = @At("RETURN"), cancellable = true)
	private static void invsee$color(EquipmentModel.Layer layer, int dyeColor, CallbackInfoReturnable<Integer> cir) {
		// 0 bedeutet "Ebene nicht zeichnen", das bleibt so
		if (cir.getReturnValueI() == 0) return;
		if (invsee$hurt) {
			// Getroffen: die Rüstung bekommt kurz die Trefferfarbe
			int color = HitColor.red() << 16 | HitColor.green() << 8 | HitColor.blue();
			cir.setReturnValue(0xFF000000 | Palette.mix(cir.getReturnValueI() & 0xFFFFFF, color,
					Math.min(1f, HitColor.strength() / 60f)));
		} else if (invsee$red) cir.setReturnValue(0xFFFF2020);
		else if (invsee$glow != 0) cir.setReturnValue(invsee$glow);
	}
}
