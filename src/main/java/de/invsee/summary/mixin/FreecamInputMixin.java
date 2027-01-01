package de.invsee.summary.mixin;

import de.invsee.summary.Freecam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Während der Freecam bleibt die Figur stehen. */
@Mixin(KeyboardInput.class)
public abstract class FreecamInputMixin extends Input {
	@Inject(method = "tick", at = @At("TAIL"))
	private void invsee$stand(CallbackInfo ci) {
		if (!Freecam.active()) return;
		playerInput = PlayerInput.DEFAULT;
		movementVector = Vec2f.ZERO;
	}
}
