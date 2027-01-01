package de.invsee.summary.mixin;

import de.invsee.summary.BlockView;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blendet das Block-Bild vor den Augen aus. */
@Mixin(InGameOverlayRenderer.class)
public class BlockViewOverlayMixin {
	@Inject(method = "getInWallBlockState", at = @At("HEAD"), cancellable = true)
	private static void invsee$clear(PlayerEntity player, CallbackInfoReturnable<BlockState> cir) {
		if (BlockView.active()) cir.setReturnValue(null);
	}
}
