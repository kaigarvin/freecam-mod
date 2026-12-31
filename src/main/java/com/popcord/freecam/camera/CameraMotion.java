package com.popcord.freecam.camera;

/**
 * Position, rotation and velocity of the free camera.
 *
 * <p>Movement is solved exactly for the elapsed time, so it feels the same at 30 and 300 frames per second.
 * This class does not touch any Minecraft code.
 */
public final class CameraMotion {
	/** The same factor Minecraft applies to mouse movement. */
	private static final double TURN_SCALE = 0.15;
	/** Turns the 1 to 10 setting into a rate per second. */
	private static final double RESPONSE_SCALE = 2.0;

	private double x;
	private double y;
	private double z;
	private double velocityX;
	private double velocityY;
	private double velocityZ;
	private float yaw;
	private float pitch;

	public CameraMotion(double x, double y, double z, float yaw, float pitch) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.yaw = yaw;
		this.pitch = clampPitch(pitch);
	}

	public void turn(double deltaYaw, double deltaPitch) {
		yaw = (yaw + (float) (deltaYaw * TURN_SCALE)) % 360.0F;
		pitch = clampPitch(pitch + (float) (deltaPitch * TURN_SCALE));
	}

	/**
	 * Moves the camera.
	 *
	 * @param seconds time since the last step
	 * @param forward 1 for forward, -1 for backward
	 * @param right 1 for right, -1 for left
	 * @param up 1 for up, -1 for down
	 * @param acceleration 1 to 10, or 0 for instant changes
	 * @param deceleration 1 to 10, or 0 for instant changes
	 */
	public void step(double seconds, int forward, int right, int up,
			double horizontalSpeed, double verticalSpeed, double acceleration, double deceleration) {
		if (seconds <= 0.0) {
			return;
		}

		double radians = Math.toRadians(yaw);
		double sin = Math.sin(radians);
		double cos = Math.cos(radians);
		double targetX = -sin * forward - cos * right;
		double targetZ = cos * forward - sin * right;
		double length = Math.sqrt(targetX * targetX + targetZ * targetZ);

		// Without this, holding two direction keys would be about 41% faster than one.
		if (length > 0.0) {
			targetX = targetX / length * horizontalSpeed;
			targetZ = targetZ / length * horizontalSpeed;
		}

		double horizontalRate = RESPONSE_SCALE * (length > 0.0 ? acceleration : deceleration);
		double verticalRate = RESPONSE_SCALE * (up != 0 ? acceleration : deceleration);
		double targetY = up * verticalSpeed;

		x += distance(velocityX, targetX, horizontalRate, seconds);
		y += distance(velocityY, targetY, verticalRate, seconds);
		z += distance(velocityZ, targetZ, horizontalRate, seconds);
		velocityX = velocity(velocityX, targetX, horizontalRate, seconds);
		velocityY = velocity(velocityY, targetY, verticalRate, seconds);
		velocityZ = velocity(velocityZ, targetZ, horizontalRate, seconds);
	}

	public void stop() {
		velocityX = 0.0;
		velocityY = 0.0;
		velocityZ = 0.0;
	}

	public double x() {
		return x;
	}

	public double y() {
		return y;
	}

	public double z() {
		return z;
	}

	public float yaw() {
		return yaw;
	}

	public float pitch() {
		return pitch;
	}

	private static double velocity(double current, double target, double rate, double seconds) {
		if (rate <= 0.0) {
			return target;
		}

		return target + (current - target) * Math.exp(-rate * seconds);
	}

	private static double distance(double current, double target, double rate, double seconds) {
		if (rate <= 0.0) {
			return target * seconds;
		}

		return target * seconds + (current - target) * (1.0 - Math.exp(-rate * seconds)) / rate;
	}

	private static float clampPitch(float value) {
		return Math.max(-90.0F, Math.min(90.0F, value));
	}
}
