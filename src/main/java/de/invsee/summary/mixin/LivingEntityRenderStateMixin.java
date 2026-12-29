package de.invsee.summary.mixin;

import de.invsee.summary.GlowState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements GlowState {
	@Unique
	private int invsee$glow = 0;

	@Override
	public int invsee$getGlow() {
		return invsee$glow;
	}

	@Override
	public void invsee$setGlow(int color) {
		invsee$glow = color;
	}
}
