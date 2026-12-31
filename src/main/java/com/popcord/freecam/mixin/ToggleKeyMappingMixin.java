package com.popcord.freecam.mixin;

import com.popcord.freecam.PopcordFreecam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With "Sneak: Toggle" on, lowering the camera with Shift would otherwise leave the player sneaking. */
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
	@Inject(method = "setDown(Z)V", at = @At("HEAD"), cancellable = true)
	private void popcordFreecam$ignorePress(boolean down, CallbackInfo ci) {
		if (!down || !PopcordFreecam.controller().isActive()) {
			return;
		}

		Options options = Minecraft.getInstance().options;
		Object self = this;

		if (self == options.keyShift || self == options.keySprint || self == options.keyAttack || self == options.keyUse) {
			ci.cancel();
		}
	}
}
