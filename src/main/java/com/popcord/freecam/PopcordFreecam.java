package com.popcord.freecam;

import com.popcord.freecam.camera.FreecamController;
import com.popcord.freecam.config.ConfigManager;
import com.popcord.freecam.input.FreecamKeys;
import com.popcord.freecam.input.ScrollSpeedHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entrypoint. The mod has no common or server entrypoint and registers no network channels. */
public final class PopcordFreecam implements ClientModInitializer {
	public static final String MOD_ID = "popcord_freecam";
	public static final Logger LOGGER = LoggerFactory.getLogger("Popcord's Freecam");

	private static final FreecamController CONTROLLER = new FreecamController();

	public static FreecamController controller() {
		return CONTROLLER;
	}

	@Override
	public void onInitializeClient() {
		ConfigManager.load();
		FreecamKeys.register();
		ScrollSpeedHandler.register();
		ClientTickEvents.START_CLIENT_TICK.register(CONTROLLER::tick);
	}
}
