package com.popcord.freecam.input;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.jspecify.annotations.Nullable;

/**
 * Swaps the player's keyboard input for one with no keys held, and puts it back later.
 *
 * <p>After freecam ends, the lock stays until the movement keys are let go. Otherwise a key that is still held
 * from flying the camera would make the player walk, possibly off a ledge.
 */
public final class PlayerInputLock {
	private @Nullable LocalPlayer player;
	private @Nullable ClientInput originalInput;
	private @Nullable ClientInput idleInput;
	private boolean releasing;

	public void lock(LocalPlayer target) {
		releasing = false;

		// Freecam was turned on again before the last lock was released.
		if (player == target && idleInput != null && target.input == idleInput) {
			return;
		}

		player = target;
		originalInput = target.input;
		idleInput = new ClientInput();
		// Keep sneaking if the player was sneaking, so they do not slip off an edge.
		idleInput.keyPresses = new Input(false, false, false, false, false, target.input.keyPresses.shift(), false);
		target.input = idleInput;
	}

	public void releaseWhenKeysAreUp(Minecraft client) {
		if (player == null) {
			return;
		}

		releasing = true;
		tick(client);
	}

	public void tick(Minecraft client) {
		if (player == null) {
			return;
		}

		// A respawn or a new world creates a new player with its own input.
		if (client.player != player) {
			restore();
			return;
		}

		if (releasing) {
			if (!isMovementKeyDown(client.options)) {
				restore();
			}
		} else if (player.input != idleInput) {
			// Another mod replaced the input. Remember theirs and keep the player still.
			originalInput = player.input;
			player.input = idleInput;
		}
	}

	private void restore() {
		if (player != null && originalInput != null && player.input == idleInput) {
			player.input = originalInput;
		}

		player = null;
		originalInput = null;
		idleInput = null;
		releasing = false;
	}

	private static boolean isMovementKeyDown(Options options) {
		return options.keyUp.isDown()
				|| options.keyDown.isDown()
				|| options.keyLeft.isDown()
				|| options.keyRight.isDown()
				|| options.keyJump.isDown();
	}
}
