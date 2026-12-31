package com.popcord.freecam.mixin;

import com.popcord.freecam.PopcordFreecam;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops clicks and item keys from acting through the player while they are not in view. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	@Final
	public Options options;

	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void popcordFreecam$discardActionKeys(CallbackInfo ci) {
		if (PopcordFreecam.controller().isActive()) {
			popcordFreecam$discard(options.keyAttack);
			popcordFreecam$discard(options.keyUse);
			popcordFreecam$discard(options.keyPickItem);
			popcordFreecam$discard(options.keyDrop);
			popcordFreecam$discard(options.keySwapOffhand);
		}
	}

	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$blockAttack(CallbackInfoReturnable<Boolean> cir) {
		if (PopcordFreecam.controller().isActive()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$blockMining(boolean attacking, CallbackInfo ci) {
		if (PopcordFreecam.controller().isActive()) {
			ci.cancel();
		}
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$blockUse(CallbackInfo ci) {
		if (PopcordFreecam.controller().isActive()) {
			ci.cancel();
		}
	}

	@Unique
	private static void popcordFreecam$discard(KeyMapping mapping) {
		while (mapping.consumeClick()) {
			// Only the click counter matters.
		}
	}
}
