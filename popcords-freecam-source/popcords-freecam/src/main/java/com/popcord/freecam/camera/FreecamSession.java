package com.popcord.freecam.camera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Everything that belongs to one use of freecam, including what has to be put back afterwards. */
final class FreecamSession {
	final LocalPlayer player;
	final ClientLevel level;
	final CameraMotion motion;
	final boolean previousSmartCull;
	float lastHealth;
	long lastFrameNanos;

	FreecamSession(Minecraft client) {
		player = client.player;
		level = client.level;
		previousSmartCull = client.smartCull;
		lastHealth = player.getHealth();
		lastFrameNanos = System.nanoTime();

		Vec3 eyes = player.getEyePosition();
		motion = new CameraMotion(eyes.x, eyes.y, eyes.z, player.getYRot(), player.getXRot());
	}

	/** False after death, respawning, changing dimension, disconnecting, or when the game moves the camera elsewhere. */
	boolean isValid(Minecraft client) {
		return client.player == player
				&& client.level == level
				&& client.getCameraEntity() == player
				&& player.isAlive();
	}
}
