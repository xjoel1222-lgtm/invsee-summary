package de.invsee.summary.mixin;

import de.invsee.summary.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Während der Freecam dreht die Maus nicht die Figur. */
@Mixin(Entity.class)
public class FreecamLookMixin {
	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void invsee$look(double dx, double dy, CallbackInfo ci) {
		if (Freecam.active() && (Object) this == MinecraftClient.getInstance().player) {
			Freecam.look(dx, dy);
			ci.cancel();
		}
	}
}
