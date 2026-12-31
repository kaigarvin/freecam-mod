package com.popcord.freecam.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.popcord.freecam.PopcordFreecam;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/** Loads and saves config/popcord_freecam.json. */
public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static FreecamConfig config = new FreecamConfig();

	private ConfigManager() {
	}

	public static FreecamConfig get() {
		return config;
	}

	public static void load() {
		Path file = file();

		if (!Files.exists(file)) {
			config = new FreecamConfig();
			save();
			return;
		}

		try {
			FreecamConfig loaded = GSON.fromJson(Files.readString(file), FreecamConfig.class);
			config = loaded != null ? loaded : new FreecamConfig();
			config.sanitize();
		} catch (JsonParseException e) {
			PopcordFreecam.LOGGER.warn("The settings file is not valid, so defaults are being used", e);
			config = new FreecamConfig();
			keepBrokenFile(file);
			save();
		} catch (IOException e) {
			PopcordFreecam.LOGGER.warn("Could not read the settings file, so defaults are being used", e);
			config = new FreecamConfig();
		}
	}

	public static void save() {
		Path file = file();
		Path temporary = file.resolveSibling(file.getFileName() + ".tmp");

		try {
			Files.createDirectories(file.getParent());
			// Write to a second file first, so a crash cannot leave half a settings file behind.
			Files.writeString(temporary, GSON.toJson(config));
			Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			PopcordFreecam.LOGGER.error("Could not save the settings file", e);
		}
	}

	public static void reset() {
		config = new FreecamConfig();
		save();
	}

	private static void keepBrokenFile(Path file) {
		try {
			Files.move(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			PopcordFreecam.LOGGER.warn("Could not keep a copy of the invalid settings file", e);
		}
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve(PopcordFreecam.MOD_ID + ".json");
	}
}
