package io.github.rxap3r.blockdimmer.config;

import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/** A preset's switch and darkness, and the blocks inside it that differ from the preset. */
public final class PresetSetting extends Setting {
	private final Map<String, Setting> blocks = new LinkedHashMap<>();

	public PresetSetting(boolean enabled, @Nullable Integer darkness) {
		super(enabled, darkness);
	}

	/** The setting of one block in this preset; on and following the preset until changed. */
	public Setting block(String id) {
		return blocks.computeIfAbsent(id, _ -> new Setting(true, null));
	}

	Map<String, Setting> blocks() {
		return blocks;
	}
}
