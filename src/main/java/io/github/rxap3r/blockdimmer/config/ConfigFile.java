package io.github.rxap3r.blockdimmer.config;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads and writes the settings as readable JSON. A value that makes no sense is replaced by its
 * default. A file that can't be read at all is kept as {@code .broken}, and the defaults are used.
 */
public final class ConfigFile {
	private static final Logger LOGGER = LoggerFactory.getLogger("block-dimmer");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final int VERSION = 1;

	private final Path path;

	public ConfigFile(Path path) {
		this.path = path;
	}

	public DimConfig load() {
		if (!Files.exists(path)) {
			return DimConfig.defaults();
		}

		try {
			return fromJson(JsonParser.parseString(Files.readString(path)).getAsJsonObject());
		} catch (IOException | JsonParseException | IllegalStateException e) {
			LOGGER.error("Could not read {}. Using the default settings.", path, e);
			keepBrokenFile();
			return DimConfig.defaults();
		}
	}

	/** Returns whether it worked. The old file stays intact if it didn't. */
	public boolean save(DimConfig config) {
		Path temporary = path.resolveSibling(path.getFileName() + ".tmp");

		try {
			Files.createDirectories(path.toAbsolutePath().getParent());
			Files.writeString(temporary, GSON.toJson(toJson(config)) + "\n");

			try {
				Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
			}

			return true;
		} catch (IOException e) {
			LOGGER.error("Could not save the settings to {}", path, e);
			return false;
		}
	}

	private void keepBrokenFile() {
		try {
			Files.copy(path, path.resolveSibling(path.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			LOGGER.error("Could not keep a copy of the broken settings file", e);
		}
	}

	private static JsonObject toJson(DimConfig config) {
		JsonObject json = new JsonObject();
		json.addProperty("version", VERSION);
		json.addProperty("enabled", config.enabled());
		json.addProperty("globalDarkness", config.globalDarkness());
		JsonObject presets = new JsonObject();
		config.presets().forEach((id, preset) -> {
			JsonObject entry = settingToJson(preset);
			JsonObject blocks = new JsonObject();
			preset.blocks().forEach((block, setting) -> {
				if (!setting.isDefault()) {
					blocks.add(block, settingToJson(setting));
				}
			});

			if (!blocks.isEmpty()) {
				entry.add("blocks", blocks);
			}

			presets.add(id, entry);
		});
		json.add("presets", presets);
		JsonObject blocks = new JsonObject();
		config.blocks().forEach((id, setting) -> blocks.add(id, settingToJson(setting)));
		json.add("blocks", blocks);
		return json;
	}

	/** Without a "darkness" the entry follows the level above. */
	private static JsonObject settingToJson(Setting setting) {
		JsonObject json = new JsonObject();
		json.addProperty("enabled", setting.enabled());

		if (setting.darkness() != null) {
			json.addProperty("darkness", setting.darkness());
		}

		return json;
	}

	private static DimConfig fromJson(JsonObject json) {
		DimConfig config = new DimConfig();
		config.setEnabled(readBoolean(json, "enabled", true));
		Integer global = readPercent(json, "globalDarkness");
		config.setGlobalDarkness(global == null ? DimConfig.DEFAULT_GLOBAL_DARKNESS : global);

		for (Map.Entry<String, JsonElement> entry : children(json, "presets")) {
			if (entry.getValue() instanceof JsonObject value) {
				PresetSetting preset = new PresetSetting(readBoolean(value, "enabled", false),
						readPercent(value, "darkness"));
				readBlocks(value, preset.blocks());
				config.presets().put(entry.getKey(), preset);
			}
		}

		readBlocks(json, config.blocks());
		return config;
	}

	private static void readBlocks(JsonObject json, Map<String, Setting> target) {
		for (Map.Entry<String, JsonElement> entry : children(json, "blocks")) {
			// The block may belong to a mod that is missing right now, so unknown IDs are kept.
			BlockIds.Result id = BlockIds.check(entry.getKey(), _ -> true);

			if (id.problem() == null && entry.getValue() instanceof JsonObject value) {
				target.put(id.id(), new Setting(readBoolean(value, "enabled", true), readPercent(value, "darkness")));
			} else {
				LOGGER.warn("Ignoring the block entry '{}' in the settings file", entry.getKey());
			}
		}
	}

	private static Iterable<Map.Entry<String, JsonElement>> children(JsonObject json, String key) {
		return json.get(key) instanceof JsonObject object ? object.entrySet() : Map.<String, JsonElement>of().entrySet();
	}

	private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
		return json.get(key) instanceof JsonPrimitive value && value.isBoolean() ? value.getAsBoolean() : fallback;
	}

	private static @Nullable Integer readPercent(JsonObject json, String key) {
		return json.get(key) instanceof JsonPrimitive value && value.isNumber()
				? Integer.valueOf((int) Math.round(value.getAsDouble())) : null;
	}
}
