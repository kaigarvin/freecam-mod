package com.popcord.freecam.camera;

import com.popcord.freecam.config.ConfigManager;
import com.popcord.freecam.config.FreecamConfig;
import com.popcord.freecam.input.FreecamKeys;
import com.popcord.freecam.input.PlayerInputLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Turns freecam on and off and moves the camera.
 *
 * <p>Only the rendered camera moves. The player stays the game's camera entity and keeps running through
 * Minecraft's own code with no movement keys held, so nothing here creates, changes or blocks a packet.
 */
public final class FreecamController {
	/** A long frame, such as a loading hitch, must not throw the camera across the world. */
	private static final double MAX_FRAME_SECONDS = 0.1;
	/** Closer than this, the camera would be inside the player's own head. */
	private static final double PLAYER_VISIBLE_DISTANCE_SQUARED = 0.75 * 0.75;

	private final PlayerInputLock inputLock = new PlayerInputLock();
	private @Nullable FreecamSession session;

	public boolean isActive() {
		return session != null;
	}

	/** True when freecam should replace the view for this camera entity. Checked for every frame. */
	public boolean controlsCamera(@Nullable Entity cameraEntity) {
		return session != null && cameraEntity == session.player && session.isValid(Minecraft.getInstance());
	}

	public void tick(Minecraft client) {
		if (session != null) {
			checkSession(client);
		}

		while (FreecamKeys.consumeToggle()) {
			toggle(client);
		}

		inputLock.tick(client);
	}

	public void toggle(Minecraft client) {
		if (session != null) {
			disable(client);
			showStatus(client, Component.translatable("popcord_freecam.message.disabled"));
		} else if (enable(client)) {
			showStatus(client, Component.translatable("popcord_freecam.message.enabled"));
		}
	}

	private boolean enable(Minecraft client) {
		LocalPlayer player = client.player;

		// Leave spectating other entities, death screens and loading screens alone.
		if (player == null || client.level == null || !player.isAlive() || client.getCameraEntity() != player) {
			return false;
		}

		if (client.gameMode != null) {
			client.gameMode.stopDestroyBlock();
		}

		session = new FreecamSession(client);
		inputLock.lock(player);
		// Otherwise Minecraft hides terrain whenever the camera is inside a block.
		client.smartCull = false;
		return true;
	}

	public void disable(Minecraft client) {
		FreecamSession ended = session;

		if (ended == null) {
			return;
		}

		session = null;
		client.smartCull = ended.previousSmartCull;
		inputLock.releaseWhenKeysAreUp(client);
	}

	private void checkSession(Minecraft client) {
		if (!session.isValid(client)) {
			disable(client);
			return;
		}

		float health = session.player.getHealth();
		boolean hurt = health < session.lastHealth;
		session.lastHealth = health;

		if (hurt && ConfigManager.get().exitOnDamage) {
			disable(client);
			showStatus(client, Component.translatable("popcord_freecam.message.damage"));
		}
	}

	/** Mouse movement, before Minecraft's own turning scale is applied. */
	public void turn(double deltaYaw, double deltaPitch) {
		if (session != null) {
			session.motion.turn(deltaYaw, deltaPitch);
		}
	}

	/** Moves the camera to the current moment. Called once per rendered frame. */
	public void updateFrame(Minecraft client) {
		if (session == null) {
			return;
		}

		long now = System.nanoTime();
		double seconds = Math.min((now - session.lastFrameNanos) / 1.0E9, MAX_FRAME_SECONDS);
		session.lastFrameNanos = now;

		if (client.gui.isPausing()) {
			session.motion.stop();
			return;
		}

		FreecamConfig config = ConfigManager.get();
		double multiplier = FreecamKeys.isBoosting() ? config.speedMultiplier : 1.0;
		session.motion.step(
				seconds,
				FreecamKeys.forward(),
				FreecamKeys.right(),
				FreecamKeys.up(),
				config.cameraSpeed * multiplier,
				config.verticalSpeed * multiplier,
				config.smoothMovement ? config.acceleration : 0.0,
				config.smoothMovement ? config.deceleration : 0.0
		);
	}

	public Vec3 position() {
		CameraMotion motion = requireSession().motion;
		return new Vec3(motion.x(), motion.y(), motion.z());
	}

	public float yaw() {
		return requireSession().motion.yaw();
	}

	public float pitch() {
		return requireSession().motion.pitch();
	}

	public boolean shouldRenderPlayer() {
		if (!ConfigManager.get().showPlayer) {
			return false;
		}

		Vec3 eyes = requireSession().player.getEyePosition();
		Vec3 camera = position();
		double x = eyes.x - camera.x;
		double y = eyes.y - camera.y;
		double z = eyes.z - camera.z;
		return x * x + y * y + z * z > PLAYER_VISIBLE_DISTANCE_SQUARED;
	}

	private FreecamSession requireSession() {
		if (session == null) {
			throw new IllegalStateException("Freecam is not active");
		}

		return session;
	}

	public static void showStatus(Minecraft client, Component message) {
		if (client.player != null) {
			client.player.sendOverlayMessage(message);
		}
	}
}
