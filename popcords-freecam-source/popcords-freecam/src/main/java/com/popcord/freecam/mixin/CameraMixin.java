package com.popcord.freecam.mixin;

import com.popcord.freecam.PopcordFreecam;
import com.popcord.freecam.camera.FreecamController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Places the camera after Minecraft has aligned it with the player. */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private Entity entity;
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	public abstract boolean isPanoramicMode();

	@Inject(method = "alignWithEntity(F)V", at = @At("RETURN"))
	private void popcordFreecam$applyFreecam(float partialTicks, CallbackInfo ci) {
		FreecamController freecam = PopcordFreecam.controller();

		if (!freecam.controlsCamera(entity)) {
			return;
		}

		freecam.updateFrame(Minecraft.getInstance());
		setPosition(freecam.position());

		if (!isPanoramicMode()) {
			setRotation(freecam.yaw(), freecam.pitch());
		}

		// Minecraft draws the player only when the camera is detached from them.
		detached = freecam.shouldRenderPlayer();
	}
}
