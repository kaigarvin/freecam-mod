package com.popcord.freecam.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.popcord.freecam.input.FreecamKeys;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Settings screen, built from the same parts as Minecraft's own option screens. */
public final class FreecamConfigScreen extends OptionsSubScreen {
	private static final String PREFIX = "popcord_freecam.option.";
	private static final int BUTTON_WIDTH = 150;

	private @Nullable Button toggleKeyButton;
	private boolean waitingForKey;

	public FreecamConfigScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("popcord_freecam.title"));
	}

	@Override
	protected void addOptions() {
		if (list == null) {
			return;
		}

		FreecamConfig config = ConfigManager.get();

		toggleKeyButton = Button.builder(Component.empty(), button -> {
			waitingForKey = true;
			updateToggleKeyButton();
		}).width(BUTTON_WIDTH).build();
		updateToggleKeyButton();

		Button movementKeys = Button.builder(Component.translatable(PREFIX + "movement_keys"), button ->
				// Return to a fresh screen, because the toggle key can be changed in the key list too.
				minecraft.gui.setScreen(new KeyBindsScreen(new FreecamConfigScreen(lastScreen), options))
		).width(BUTTON_WIDTH).tooltip(Tooltip.create(Component.translatable(PREFIX + "movement_keys.tooltip"))).build();

		list.addSmall(toggleKeyButton, movementKeys);
		list.addSmall(
				slider("camera_speed", FreecamConfig.MIN_SPEED, FreecamConfig.MAX_SPEED, config.cameraSpeed,
						FreecamConfigScreen::blocksPerSecond, value -> config.cameraSpeed = value),
				slider("vertical_speed", FreecamConfig.MIN_SPEED, FreecamConfig.MAX_SPEED, config.verticalSpeed,
						FreecamConfigScreen::blocksPerSecond, value -> config.verticalSpeed = value),
				slider("speed_multiplier", FreecamConfig.MIN_MULTIPLIER, FreecamConfig.MAX_MULTIPLIER, config.speedMultiplier,
						FreecamConfigScreen::multiplier, value -> config.speedMultiplier = value),
				toggle("smooth_movement", config.smoothMovement, value -> config.smoothMovement = value),
				slider("acceleration", FreecamConfig.MIN_RESPONSE, FreecamConfig.MAX_RESPONSE, config.acceleration,
						FreecamConfigScreen::number, value -> config.acceleration = value),
				slider("deceleration", FreecamConfig.MIN_RESPONSE, FreecamConfig.MAX_RESPONSE, config.deceleration,
						FreecamConfigScreen::number, value -> config.deceleration = value),
				toggle("show_player", config.showPlayer, value -> config.showPlayer = value),
				toggle("scroll_adjusts_speed", config.scrollAdjustsSpeed, value -> config.scrollAdjustsSpeed = value),
				toggle("exit_on_damage", config.exitOnDamage, value -> config.exitOnDamage = value)
		);
	}

	@Override
	protected void addFooter() {
		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("popcord_freecam.reset"), button -> resetToDefaults())
				.width(BUTTON_WIDTH).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(BUTTON_WIDTH).build());
	}

	@Override
	public void removed() {
		ConfigManager.save();
		super.removed();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!waitingForKey) {
			return super.keyPressed(event);
		}

		// Escape keeps the current key.
		finishBinding(event.isEscape() ? null : InputConstants.getKey(event));
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (!waitingForKey) {
			return super.mouseClicked(event, doubleClick);
		}

		// Side buttons are fine, but attack and use would make a terrible toggle.
		boolean mainButton = event.button() == InputConstants.MOUSE_BUTTON_LEFT
				|| event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
		finishBinding(mainButton ? null : InputConstants.Type.MOUSE.getOrCreate(event.button()));
		return true;
	}

	private void finishBinding(InputConstants.@Nullable Key key) {
		waitingForKey = false;

		if (key != null && !key.equals(InputConstants.UNKNOWN)) {
			FreecamKeys.bindToggle(minecraft, key);
		}

		updateToggleKeyButton();
	}

	private void updateToggleKeyButton() {
		if (toggleKeyButton == null) {
			return;
		}

		KeyMapping key = FreecamKeys.toggleKey();
		Component name = Component.translatable(PREFIX + "toggle_key");

		if (waitingForKey) {
			toggleKeyButton.setMessage(CommonComponents.optionNameValue(name,
					Component.literal("> ... <").withStyle(ChatFormatting.YELLOW)));
			toggleKeyButton.setTooltip(Tooltip.create(Component.translatable(PREFIX + "toggle_key.waiting")));
			return;
		}

		List<KeyMapping> conflicts = FreecamKeys.toggleConflicts(minecraft);

		if (conflicts.isEmpty()) {
			toggleKeyButton.setMessage(CommonComponents.optionNameValue(name, key.getTranslatedKeyMessage()));
			toggleKeyButton.setTooltip(Tooltip.create(Component.translatable(PREFIX + "toggle_key.tooltip")));
		} else {
			String names = conflicts.stream()
					.map(conflict -> Component.translatable(conflict.getName()).getString())
					.collect(Collectors.joining(", "));
			toggleKeyButton.setMessage(CommonComponents.optionNameValue(name,
					key.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.RED)));
			toggleKeyButton.setTooltip(Tooltip.create(Component.translatable(PREFIX + "toggle_key.conflict", names)));
		}
	}

	private void resetToDefaults() {
		ConfigManager.reset();
		FreecamKeys.bindToggle(minecraft, FreecamKeys.toggleKey().getDefaultKey());
		// A fresh screen shows the default values.
		minecraft.gui.setScreen(new FreecamConfigScreen(lastScreen));
	}

	private static OptionInstance<Integer> slider(String name, int min, int max, int value,
			IntFunction<Component> format, IntConsumer setter) {
		return new OptionInstance<>(
				PREFIX + name,
				OptionInstance.cachedConstantTooltip(Component.translatable(PREFIX + name + ".tooltip")),
				(caption, current) -> CommonComponents.optionNameValue(caption, format.apply(current)),
				new OptionInstance.IntRange(min, max),
				value,
				setter::accept
		);
	}

	private static OptionInstance<Boolean> toggle(String name, boolean value, Consumer<Boolean> setter) {
		return new OptionInstance<>(
				PREFIX + name,
				OptionInstance.cachedConstantTooltip(Component.translatable(PREFIX + name + ".tooltip")),
				(caption, current) -> current ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF,
				OptionInstance.BOOLEAN_VALUES,
				value,
				setter::accept
		);
	}

	private static Component blocksPerSecond(int value) {
		return Component.translatable("popcord_freecam.value.blocks_per_second", value);
	}

	private static Component multiplier(int value) {
		return value == 1 ? CommonComponents.OPTION_OFF : Component.translatable("popcord_freecam.value.multiplier", value);
	}

	private static Component number(int value) {
		return Component.literal(Integer.toString(value));
	}
}
