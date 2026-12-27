package io.github.rxap3r.blockdimmer;

/** The colour calculation. Colours are ARGB, as Fabric's quad colours are. */
public final class DimColor {
	/** Multiplying by white changes nothing. */
	public static final int NO_CHANGE = 0xFFFFFFFF;
	public static final int MAX_DARKNESS = 90;

	private DimColor() {
	}

	/** Limits a darkness to 0 to 90 percent. */
	public static int clamp(int darknessPercent) {
		return Math.clamp(darknessPercent, 0, MAX_DARKNESS);
	}

	/**
	 * The colour to multiply a quad by: opaque, so transparency stays as it is, and the same grey in
	 * all channels, so the hue stays as it is.
	 *
	 * @param darknessPercent 0 (unchanged) to 90; values outside are clamped
	 */
	public static int multiplier(int darknessPercent) {
		int channel = Math.round(255 * (100 - clamp(darknessPercent)) / 100f);
		return 0xFF000000 | channel << 16 | channel << 8 | channel;
	}
}
