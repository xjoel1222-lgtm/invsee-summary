package de.invsee.summary.mixin;

import de.invsee.summary.DropLock;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Verhindert das Wegwerfen gesperrter Items aus Inventar-Fenstern. */
@Mixin(ClientPlayerInteractionManager.class)
public class ClickSlotMixin {
	@Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
	private void invsee$lock(int syncId, int slotId, int button, SlotActionType actionType, PlayerEntity player,
			CallbackInfo ci) {
		ItemStack stack = ItemStack.EMPTY;
		if (actionType == SlotActionType.THROW && slotId >= 0 && slotId < player.currentScreenHandler.slots.size()) {
			// Q oder Strg+Q über einem Platz in deinem Inventar
			Slot slot = player.currentScreenHandler.getSlot(slotId);
			if (slot.inventory == player.getInventory()) stack = slot.getStack();
		} else if (actionType == SlotActionType.PICKUP && slotId == -999) {
			// Klick neben das Fenster mit einem Item an der Maus
			stack = player.currentScreenHandler.getCursorStack();
		}
		if (!stack.isEmpty() && DropLock.isLocked(stack.getItem())) ci.cancel();
	}
}
