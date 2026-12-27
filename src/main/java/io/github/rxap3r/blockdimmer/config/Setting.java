package io.github.rxap3r.blockdimmer.config;

import org.jspecify.annotations.Nullable;

import io.github.rxap3r.blockdimmer.DimColor;

/** An on/off switch with a darkness of its own, or none to follow the level above. */
public class Setting {
	private boolean enabled;
	private @Nullable Integer darkness;

	public Setting(boolean enabled, @Nullable Integer darkness) {
		this.enabled = enabled;
		setDarkness(darkness);
	}

	public boolean enabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	/** Its own darkness in percent, or null if it follows the level above. */
	public @Nullable Integer darkness() {
		return darkness;
	}

	public void setDarkness(@Nullable Integer darkness) {
		this.darkness = darkness == null ? null : DimColor.clamp(darkness);
	}

	public int darknessOr(int inherited) {
		return darkness == null ? inherited : darkness;
	}

	/** Nothing changed from "on and following", so it doesn't need to be saved. */
	boolean isDefault() {
		return enabled && darkness == null;
	}
}
