package com.popcord.freecam.mixin;

import com.popcord.freecam.PopcordFreecam;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hides the first-person hand and the block outline, which belong to the player rather than the camera. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$hideHand(CallbackInfo ci) {
		if (PopcordFreecam.controller().isActive()) {
			ci.cancel();
		}
	}

	@Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$hideBlockOutline(CallbackInfoReturnable<Boolean> cir) {
		if (PopcordFreecam.controller().isActive()) {
			cir.setReturnValue(false);
		}
	}
}
