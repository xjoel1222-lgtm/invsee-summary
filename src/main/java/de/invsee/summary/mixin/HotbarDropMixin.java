package de.invsee.summary.mixin;

import de.invsee.summary.DropLock;
import de.invsee.summary.Feature;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Optional: auch Q in der Hotbar (ohne offenes Inventar) sperren. */
@Mixin(ClientPlayerEntity.class)
public class HotbarDropMixin {
	@Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
	private void invsee$lock(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
		ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
		ItemStack stack = player.getInventory().getSelectedStack();
		if (Feature.LOCK_HOTBAR.on() && !stack.isEmpty() && DropLock.isLocked(stack.getItem())) {
			cir.setReturnValue(false);
		}
	}
}
