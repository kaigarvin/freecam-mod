package com.popcord.freecam.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.popcord.freecam.PopcordFreecam;
import com.popcord.freecam.config.ConfigManager;
import com.popcord.freecam.config.FreecamConfigScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** Starts the real game and checks the promises made in the README. */
public final class FreecamGameTest implements FabricClientGameTest {
	private static final int FLY_TICKS = 20;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Fails if any mixin no longer matches this Minecraft version.
		MixinEnvironment.getCurrentEnvironment().audit();

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			context.waitTicks(20);

			Vec3 player = playerPosition(context);
			context.getInput().pressKey(InputConstants.KEY_F8);
			context.waitTicks(2);
			check(isActive(context), "F8 turns freecam on");

			int[] keys = {InputConstants.KEY_W, InputConstants.KEY_S, InputConstants.KEY_A, InputConstants.KEY_D,
					InputConstants.KEY_SPACE, InputConstants.KEY_LSHIFT};

			for (int key : keys) {
				Vec3 before = cameraPosition(context);
				context.getInput().holdKeyFor(key, FLY_TICKS);
				context.waitTicks(FLY_TICKS);
				check(distance(before, cameraPosition(context)) > 1.0, "key " + key + " moves the camera");
				check(distance(player, playerPosition(context)) < 0.01, "key " + key + " leaves the player in place");
			}

			float yaw = context.computeOnClient(client -> client.player.getYRot());
			context.getInput().moveCursor(200, 0);
			context.waitTicks(2);
			check(yaw == context.computeOnClient(client -> client.player.getYRot()), "the mouse does not turn the player");

			context.getInput().holdKeyFor(InputConstants.KEY_SPACE, FLY_TICKS);
			context.takeScreenshot("popcord_freecam_active");
			context.getInput().pressKey(InputConstants.KEY_F8);
			context.waitTicks(5);
			check(!isActive(context), "F8 turns freecam off");
			Vec3 eyes = context.computeOnClient(client -> client.player.getEyePosition());
			check(distance(eyes, cameraPosition(context)) < 0.1, "the camera returns to the player");

			context.setScreen(() -> new FreecamConfigScreen(null));
			context.waitForScreen(FreecamConfigScreen.class);
			context.takeScreenshot("popcord_freecam_settings");
			context.setScreen(() -> null);

			context.runOnClient(client -> {
				ConfigManager.get().cameraSpeed = 42;
				ConfigManager.save();
				ConfigManager.load();
				check(ConfigManager.get().cameraSpeed == 42, "settings survive a reload");
				ConfigManager.reset();
			});

			context.getInput().pressKey(InputConstants.KEY_F8);
			context.waitTicks(2);
			check(isActive(context), "freecam is on before leaving the world");
		}

		context.waitTicks(2);
		check(!isActive(context), "leaving the world turns freecam off");
	}

	private static boolean isActive(ClientGameTestContext context) {
		return context.computeOnClient(client -> PopcordFreecam.controller().isActive());
	}

	private static Vec3 playerPosition(ClientGameTestContext context) {
		return context.computeOnClient(client -> client.player.position());
	}

	private static Vec3 cameraPosition(ClientGameTestContext context) {
		return context.computeOnClient((Minecraft client) -> client.gameRenderer.mainCamera().position());
	}

	private static double distance(Vec3 first, Vec3 second) {
		double x = first.x - second.x;
		double y = first.y - second.y;
		double z = first.z - second.z;
		return Math.sqrt(x * x + y * y + z * z);
	}

	private static void check(boolean condition, String expectation) {
		if (!condition) {
			throw new AssertionError("Expected: " + expectation);
		}
	}
}
