package com.popcord.freecam.config;

/** Plain settings object, stored as JSON. The toggle key itself is stored by Minecraft in options.txt. */
public final class FreecamConfig {
	public static final int MIN_SPEED = 1;
	public static final int MAX_SPEED = 100;
	public static final int MIN_MULTIPLIER = 1;
	public static final int MAX_MULTIPLIER = 10;
	public static final int MIN_RESPONSE = 1;
	public static final int MAX_RESPONSE = 10;

	/** Horizontal speed in blocks per second. */
	public int cameraSpeed = 10;
	/** Vertical speed in blocks per second. */
	public int verticalSpeed = 8;
	/** Applied while the speed boost key is held. 1 turns the boost off. */
	public int speedMultiplier = 3;
	public boolean smoothMovement = true;
	/** 1 is slow and floaty, 10 is almost instant. Only used with smooth movement. */
	public int acceleration = 6;
	/** 1 is a long glide, 10 is almost instant. Only used with smooth movement. */
	public int deceleration = 6;
	public boolean showPlayer = true;
	public boolean scrollAdjustsSpeed = true;
	public boolean exitOnDamage = true;

	/** Pulls hand-edited values back into range. */
	void sanitize() {
		cameraSpeed = clamp(cameraSpeed, MIN_SPEED, MAX_SPEED);
		verticalSpeed = clamp(verticalSpeed, MIN_SPEED, MAX_SPEED);
		speedMultiplier = clamp(speedMultiplier, MIN_MULTIPLIER, MAX_MULTIPLIER);
		acceleration = clamp(acceleration, MIN_RESPONSE, MAX_RESPONSE);
		deceleration = clamp(deceleration, MIN_RESPONSE, MAX_RESPONSE);
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
