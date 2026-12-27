package io.github.rxap3r.blockdimmer.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class DimConfigTest {
	private static final List<Preset> PRESETS = List.of(
			new Preset("one", true, List.of("m:a", "m:b")),
			new Preset("two", true, List.of("m:b", "m:c")));
	private final DimConfig config = new DimConfig();

	@Test
	void presetsAreOffAtFirst() {
		assertEquals(Map.of(), config.resolve(PRESETS));
	}

	@Test
	void presetFollowsGlobalUntilItHasItsOwnValue() {
		config.preset("one").setEnabled(true);
		config.setGlobalDarkness(30);
		assertEquals(Map.of("m:a", 30, "m:b", 30), config.resolve(PRESETS));
		config.preset("one").setDarkness(50);
		assertEquals(Map.of("m:a", 50, "m:b", 50), config.resolve(PRESETS));
	}

	@Test
	void blocksInsideAPresetCanDifferOrBeOff() {
		config.preset("one").setEnabled(true);
		config.preset("one").block("m:a").setDarkness(10);
		config.preset("one").block("m:b").setEnabled(false);
		assertEquals(Map.of("m:a", 10), config.resolve(PRESETS));
	}

	@Test
	void theDarkestPresetWins() {
		config.preset("one").setEnabled(true);
		config.preset("one").setDarkness(70);
		config.preset("two").setEnabled(true);
		config.preset("two").setDarkness(20);
		assertEquals(Map.of("m:a", 70, "m:b", 70, "m:c", 20), config.resolve(PRESETS));
	}

	@Test
	void anAddedBlockWinsOverPresetsUnlessItIsOff() {
		config.preset("one").setEnabled(true);
		config.preset("one").setDarkness(70);
		config.blocks().put("m:a", new Setting(true, 5));
		assertEquals(Map.of("m:a", 5, "m:b", 70), config.resolve(PRESETS));
		config.blocks().get("m:a").setEnabled(false);
		assertEquals(Map.of("m:a", 70, "m:b", 70), config.resolve(PRESETS));
	}

	@Test
	void theMasterSwitchTurnsEverythingOff() {
		config.blocks().put("m:a", new Setting(true, 5));
		config.setEnabled(false);
		assertEquals(Map.of(), config.resolve(PRESETS));
	}
}
