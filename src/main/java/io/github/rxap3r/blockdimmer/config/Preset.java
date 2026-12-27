package io.github.rxap3r.blockdimmer.config;

import java.util.List;

/**
 * A ready list of blocks.
 *
 * @param id     saved in the config file, so it never changes
 * @param area   whether this is a SkyBlock area, for grouping on the settings screen
 * @param blocks full block IDs without duplicates
 */
public record Preset(String id, boolean area, List<String> blocks) {
	public String translationKey() {
		return "block-dimmer.preset." + id;
	}
}
