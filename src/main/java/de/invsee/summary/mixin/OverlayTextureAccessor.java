package de.invsee.summary.mixin;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Zugriff auf das kleine Bild, aus dem Minecraft das rote Aufblinken bei Schaden nimmt. */
@Mixin(OverlayTexture.class)
public interface OverlayTextureAccessor {
	@Accessor("texture")
	NativeImageBackedTexture invsee$getTexture();
}
