package io.github.rxap3r.blockdimmer.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigFileTest {
	@TempDir
	Path folder;
	private Path path;

	@BeforeEach
	void setUp() {
		path = folder.resolve("config/block-dimmer.json");
	}

	private DimConfig load(String json) throws IOException {
		Files.createDirectories(path.getParent());
		Files.writeString(path, json);
		return new ConfigFile(path).load();
	}

	@Test
	void withoutAFileGoldIsSixtyAndGlobalFortyFive() {
		DimConfig config = new ConfigFile(path).load();
		assertTrue(config.enabled());
		assertEquals(45, config.globalDarkness());
		assertEquals(List.of("minecraft:gold_block"), List.copyOf(config.blocks().keySet()));
		assertEquals(60, config.blocks().get("minecraft:gold_block").darkness());
	}

	@Test
	void everythingSurvivesSavingAndLoading() {
		DimConfig config = DimConfig.defaults();
		config.setEnabled(false);
		config.setGlobalDarkness(33);
		config.blocks().put("minecraft:stone", new Setting(false, null));
		PresetSetting preset = config.preset("the_end");
		preset.setEnabled(true);
		preset.setDarkness(70);
		preset.block("minecraft:end_stone").setDarkness(12);
		preset.block("minecraft:obsidian").setEnabled(false);
		assertTrue(new ConfigFile(path).save(config));

		DimConfig loaded = new ConfigFile(path).load();
		assertFalse(loaded.enabled());
		assertEquals(33, loaded.globalDarkness());
		assertEquals(List.of("minecraft:gold_block", "minecraft:stone"), List.copyOf(loaded.blocks().keySet()));
		assertFalse(loaded.blocks().get("minecraft:stone").enabled());
		assertNull(loaded.blocks().get("minecraft:stone").darkness());
		assertTrue(loaded.preset("the_end").enabled());
		assertEquals(70, loaded.preset("the_end").darkness());
		assertEquals(12, loaded.preset("the_end").block("minecraft:end_stone").darkness());
		assertFalse(loaded.preset("the_end").block("minecraft:obsidian").enabled());
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "{ \"enabled\": tr", "[]", "null", "12", "not json at all {{{"})
	void aBrokenFileGivesDefaultsAndIsKept(String broken) throws IOException {
		assertEquals(60, load(broken).blocks().get("minecraft:gold_block").darkness());
		assertEquals(broken, Files.readString(path.resolveSibling("block-dimmer.json.broken")));
	}

	@Test
	void singleBadValuesDontSpoilTheRest() throws IOException {
		DimConfig config = load("""
				{"enabled": "yes", "globalDarkness": 500, "presets": [], "blocks": {
				"minecraft:stone": {"darkness": -4}, "minecraft:dirt": {"darkness": "dark"},
				"No Good!": {}, "minecraft:sand": 5, "othermod:lamp": {"enabled": false, "darkness": 20}}}""");
		assertTrue(config.enabled());
		assertEquals(90, config.globalDarkness());
		assertEquals(0, config.blocks().get("minecraft:stone").darkness());
		assertNull(config.blocks().get("minecraft:dirt").darkness());
		assertEquals(List.of("minecraft:stone", "minecraft:dirt", "othermod:lamp"),
				List.copyOf(config.blocks().keySet()));
	}

	/** Changing any of these names loses the settings of existing players. */
	@Test
	void theSavedFormatStaysTheSame() throws IOException {
		DimConfig config = DimConfig.defaults();
		config.preset("the_end").block("minecraft:obsidian").setEnabled(false);
		new ConfigFile(path).save(config);
		assertEquals("""
				{
				  "version": 1,
				  "enabled": true,
				  "globalDarkness": 45,
				  "presets": {
				    "the_end": {
				      "enabled": false,
				      "blocks": {
				        "minecraft:obsidian": {
				          "enabled": false
				        }
				      }
				    }
				  },
				  "blocks": {
				    "minecraft:gold_block": {
				      "enabled": true,
				      "darkness": 60
				    }
				  }
				}
				""", Files.readString(path));
	}

	@Test
	void removingAllBlocksStaysThatWay() {
		DimConfig config = DimConfig.defaults();
		config.blocks().clear();
		new ConfigFile(path).save(config);
		assertTrue(new ConfigFile(path).load().blocks().isEmpty());
	}

	@Test
	void savingToAnImpossiblePlaceReportsFailure() throws IOException {
		Path file = Files.createFile(folder.resolve("file"));
		assertFalse(new ConfigFile(file.resolve("block-dimmer.json")).save(DimConfig.defaults()));
	}
}
