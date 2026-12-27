package io.github.rxap3r.blockdimmer.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;

class PresetsTest {
	@BeforeAll
	static void startMinecraft() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	/** Preset IDs are saved in the config file. Removing or renaming one loses settings. */
	@Test
	void presetIdsStayTheSame() {
		assertEquals(List.of("mines_of_divan", "crystal_hollows", "the_end", "crimson_isle", "dwarven_mines", "glacite",
				"bricks_and_stone", "light_sources", "stained_glass", "wool_concrete_terracotta"),
				Presets.ALL.stream().map(Preset::id).toList());
	}

	@Test
	void everyBlockExistsInThisMinecraftVersion() {
		for (Preset preset : Presets.ALL) {
			assertEquals(preset.blocks().size(), new HashSet<>(preset.blocks()).size());

			for (String id : preset.blocks()) {
				assertTrue(BuiltInRegistries.BLOCK.containsKey(Identifier.parse(id)), preset.id() + ": " + id);
			}
		}
	}
}
