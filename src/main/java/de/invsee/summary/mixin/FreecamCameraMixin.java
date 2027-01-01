package de.invsee.summary.mixin;

import de.invsee.summary.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Setzt die Kamera an die Freecam-Stelle. */
@Mixin(Camera.class)
public abstract class FreecamCameraMixin {
	@Shadow private boolean thirdPerson;

	@Shadow protected abstract void setPos(Vec3d pos);

	@Shadow protected abstract void setRotation(float yaw, float pitch);

	@Inject(method = "update", at = @At("TAIL"))
	private void invsee$freecam(World area, Entity focused, boolean third, boolean inverse, float tickProgress,
			CallbackInfo ci) {
		if (!Freecam.active()) return;
		setRotation(Freecam.yaw(), Freecam.pitch());
		setPos(Freecam.move(MinecraftClient.getInstance()));
		thirdPerson = true; // damit man die eigene Figur stehen sieht
	}
}
