package de.invsee.summary.mixin;

import de.invsee.summary.Freecam;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Während der Freecam kein Schlagen, Abbauen oder Benutzen. */
@Mixin(MinecraftClient.class)
public class FreecamActionMixin {
	@Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
	private void invsee$attack(CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.active()) cir.setReturnValue(false);
	}

	@Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
	private void invsee$use(CallbackInfo ci) {
		if (Freecam.active()) ci.cancel();
	}

	@Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
	private void invsee$break(boolean breaking, CallbackInfo ci) {
		if (Freecam.active()) ci.cancel();
	}
}
