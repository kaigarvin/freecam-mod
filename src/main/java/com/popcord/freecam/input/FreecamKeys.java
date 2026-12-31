package com.popcord.freecam.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.popcord.freecam.PopcordFreecam;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Key bindings. They all appear in Options, Controls, Key Binds.
 *
 * <p>The camera keys use their own context. That lets W move the camera in freecam and the player outside it
 * without the controls screen reporting a conflict.
 */
public final class FreecamKeys {
	private static final KeyMappingContext CAMERA = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null && PopcordFreecam.controller().isActive();
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return this == other;
		}
	};

	/** The toggle works both in and out of freecam, so it conflicts with both sets of keys. */
	private static final KeyMappingContext TOGGLE = new KeyMappingContext() {
		@Override
		public boolean isActive(Minecraft client) {
			return client.gui.screen() == null;
		}

		@Override
		public boolean conflicts(KeyMappingContext other) {
			return this == other || other == CAMERA || other == IN_GAME;
		}
	};

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(PopcordFreecam.MOD_ID, "main"));

	private static final KeyMapping TOGGLE_KEY = create("toggle", InputConstants.KEY_F8);
	private static final KeyMapping FORWARD = create("forward", InputConstants.KEY_W);
	private static final KeyMapping BACKWARD = create("backward", InputConstants.KEY_S);
	private static final KeyMapping LEFT = create("left", InputConstants.KEY_A);
	private static final KeyMapping RIGHT = create("right", InputConstants.KEY_D);
	private static final KeyMapping UP = create("up", InputConstants.KEY_SPACE);
	private static final KeyMapping DOWN = create("down", InputConstants.KEY_LSHIFT);
	private static final KeyMapping BOOST = create("boost", InputConstants.KEY_LCONTROL);

	private FreecamKeys() {
	}

	public static void register() {
		KeyMappingHelper.registerKeyMapping(TOGGLE_KEY, TOGGLE);

		for (KeyMapping mapping : List.of(FORWARD, BACKWARD, LEFT, RIGHT, UP, DOWN, BOOST)) {
			KeyMappingHelper.registerKeyMapping(mapping, CAMERA);
		}
	}

	private static KeyMapping create(String name, int key) {
		return new KeyMapping("key.popcord_freecam." + name, InputConstants.Type.KEYBOARD, key, CATEGORY);
	}

	public static KeyMapping toggleKey() {
		return TOGGLE_KEY;
	}

	public static boolean consumeToggle() {
		return TOGGLE_KEY.consumeClick();
	}

	public static int forward() {
		return axis(FORWARD, BACKWARD);
	}

	public static int right() {
		return axis(RIGHT, LEFT);
	}

	public static int up() {
		return axis(UP, DOWN);
	}

	public static boolean isBoosting() {
		return BOOST.isDown();
	}

	/** Every other binding that would react to the toggle key as well. */
	public static List<KeyMapping> toggleConflicts(Minecraft client) {
		List<KeyMapping> conflicts = new ArrayList<>();

		if (TOGGLE_KEY.isUnbound()) {
			return conflicts;
		}

		for (KeyMapping other : client.options.keyMappings) {
			if (other != TOGGLE_KEY && other.same(TOGGLE_KEY)) {
				conflicts.add(other);
			}
		}

		return conflicts;
	}

	public static void bindToggle(Minecraft client, InputConstants.Key key) {
		TOGGLE_KEY.setKey(key);
		KeyMapping.resetMapping();
		client.options.save();
	}

	private static int axis(KeyMapping positive, KeyMapping negative) {
		return (positive.isDown() ? 1 : 0) - (negative.isDown() ? 1 : 0);
	}
}
