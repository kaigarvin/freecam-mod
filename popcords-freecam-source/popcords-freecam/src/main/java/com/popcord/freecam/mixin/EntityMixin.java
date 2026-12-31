package com.popcord.freecam.mixin;

import com.popcord.freecam.PopcordFreecam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sends look input to the camera instead of the player. Also covers controller mods, which use the same method. */
@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$turnCamera(double deltaYaw, double deltaPitch, CallbackInfo ci) {
		if (PopcordFreecam.controller().isActive() && (Object) this == Minecraft.getInstance().player) {
			PopcordFreecam.controller().turn(deltaYaw, deltaPitch);
			ci.cancel();
		}
	}
}
