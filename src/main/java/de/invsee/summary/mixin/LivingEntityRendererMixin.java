package de.invsee.summary.mixin;

import de.invsee.summary.EnemyGlow;
import de.invsee.summary.GlowState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Färbt die Figur ein und zeichnet sie hell, ohne den Durch-Wände-Umriss. */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	private static final int FULL_BRIGHT = 0xF000F0;

	@Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;"
			+ "Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void invsee$state(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
		int color = EnemyGlow.colorOf(entity);
		((GlowState) state).invsee$setGlow(color);
		((GlowState) state).invsee$setSelf(entity == MinecraftClient.getInstance().player);
		if (color != 0) state.light = FULL_BRIGHT;
	}

	@Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
	private void invsee$color(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
		int color = ((GlowState) state).invsee$getGlow();
		if (color != 0) cir.setReturnValue(color);
	}
}
