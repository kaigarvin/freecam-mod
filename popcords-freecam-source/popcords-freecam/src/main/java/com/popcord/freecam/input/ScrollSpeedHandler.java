package com.popcord.freecam.input;

import com.popcord.freecam.PopcordFreecam;
import com.popcord.freecam.camera.FreecamController;
import com.popcord.freecam.config.ConfigManager;
import com.popcord.freecam.config.FreecamConfig;
import net.fabricmc.fabric.api.event.client.player.ClientHotbarScrollEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Lets the scroll wheel change the camera speed in freecam instead of the selected hotbar slot. */
public final class ScrollSpeedHandler {
	private ScrollSpeedHandler() {
	}

	public static void register() {
		ClientHotbarScrollEvents.ALLOW.register((inventory, currentSlot, newSlot, xOffset, yOffset) -> {
			if (!PopcordFreecam.controller().isActive() || !ConfigManager.get().scrollAdjustsSpeed) {
				return true;
			}

			if (yOffset != 0.0) {
				changeSpeed(yOffset > 0.0 ? 1 : -1);
			}

			return false;
		});
	}

	private static void changeSpeed(int direction) {
		FreecamConfig config = ConfigManager.get();
		// Bigger steps at higher speeds, so the whole range is quick to reach.
		int step = Math.max(1, config.cameraSpeed / 10);
		int speed = config.cameraSpeed + direction * step;
		config.cameraSpeed = Math.max(FreecamConfig.MIN_SPEED, Math.min(FreecamConfig.MAX_SPEED, speed));
		ConfigManager.save();
		FreecamController.showStatus(Minecraft.getInstance(),
				Component.translatable("popcord_freecam.message.speed", config.cameraSpeed));
	}
}
