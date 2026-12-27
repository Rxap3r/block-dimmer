package io.github.rxap3r.blockdimmer.config;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import io.github.rxap3r.blockdimmer.DimColor;

/** Everything the player can set. Blocks are named by ID, such as {@code minecraft:gold_block}. */
public final class DimConfig {
	public static final int DEFAULT_GLOBAL_DARKNESS = 45;

	private boolean enabled = true;
	private int globalDarkness = DEFAULT_GLOBAL_DARKNESS;
	private final Map<String, PresetSetting> presets = new LinkedHashMap<>();
	private final Map<String, Setting> blocks = new LinkedHashMap<>();

	public static DimConfig defaults() {
		DimConfig config = new DimConfig();
		config.blocks.put("minecraft:gold_block", new Setting(true, 60));
		return config;
	}

	public boolean enabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public int globalDarkness() {
		return globalDarkness;
	}

	public void setGlobalDarkness(int percent) {
		globalDarkness = DimColor.clamp(percent);
	}

	/** The setting of a preset; off and following the global slider until changed. */
	public PresetSetting preset(String id) {
		return presets.computeIfAbsent(id, _ -> new PresetSetting(false, null));
	}

	Map<String, PresetSetting> presets() {
		return presets;
	}

	/** The blocks the player added one by one, in the order they were added. */
	public Map<String, Setting> blocks() {
		return blocks;
	}

	/**
	 * How dark each block is, for all blocks that are darkened. A block the player added wins over the
	 * presets. If several presets that are on contain a block, the darkest one wins.
	 */
	public Map<String, Integer> resolve(Iterable<Preset> known) {
		Map<String, Integer> result = new HashMap<>();

		if (!enabled) {
			return result;
		}

		for (Preset preset : known) {
			PresetSetting setting = presets.get(preset.id());

			if (setting == null || !setting.enabled()) {
				continue;
			}

			int presetDarkness = setting.darknessOr(globalDarkness);

			for (String block : preset.blocks()) {
				Setting own = setting.blocks().get(block);

				if (own == null) {
					result.merge(block, presetDarkness, Math::max);
				} else if (own.enabled()) {
					result.merge(block, own.darknessOr(presetDarkness), Math::max);
				}
			}
		}

		blocks.forEach((id, setting) -> {
			if (setting.enabled()) {
				result.put(id, setting.darknessOr(globalDarkness));
			}
		});
		return result;
	}
}
