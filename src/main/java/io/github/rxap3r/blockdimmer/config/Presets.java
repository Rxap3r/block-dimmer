package io.github.rxap3r.blockdimmer.config;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The built-in presets. The area lists hold the blocks that can be mined there, taken from the
 * per-island ore data of the SkyHanni mod (OreBlock.kt). Purely decorative blocks are missing.
 */
public final class Presets {
	private static final List<String> COLORS = List.of("white", "light_gray", "gray", "black", "brown", "red",
			"orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink");
	private static final String[] ORES = {"coal_ore", "iron_ore", "gold_ore", "lapis_ore", "redstone_ore",
			"emerald_ore", "diamond_ore"};
	private static final String[] PURE_ORES = {"coal_block", "iron_block", "gold_block", "lapis_block",
			"redstone_block", "emerald_block", "diamond_block", "quartz_block"};

	public static final List<Preset> ALL = List.of(
			new Blocks().add("gold_block", "diamond_block", "emerald_block", "redstone_block")
					.area("mines_of_divan"),
			new Blocks().add(PURE_ORES).add(ORES).add("nether_quartz_ore", "obsidian")
					.gemstones("red", "orange", "purple", "lime", "light_blue", "yellow", "magenta")
					.add("prismarine", "prismarine_bricks", "dark_prismarine", "light_blue_wool", "gray_wool",
							"green_wool", "clay", "stone", "diorite", "granite", "andesite", "stone_bricks",
							"mossy_stone_bricks", "cracked_stone_bricks", "chiseled_stone_bricks")
					.colored(List.of("light_gray", "gray", "black", "brown", "red", "lime", "green", "cyan", "blue"),
							"terracotta")
					.area("crystal_hollows"),
			new Blocks().add("end_stone", "obsidian").area("the_end"),
			new Blocks().add("glowstone", "sponge", "nether_quartz_ore", "red_sand", "mycelium", "netherrack")
					.gemstones("white").area("crimson_isle"),
			new Blocks().add("polished_diorite", "light_blue_wool", "gray_wool", "cyan_terracotta", "prismarine",
					"prismarine_bricks", "dark_prismarine", "stone", "cobblestone").add(PURE_ORES).add(ORES)
					.area("dwarven_mines"),
			new Blocks().add("packed_ice", "clay", "polished_diorite", "light_blue_wool", "gray_wool",
					"light_gray_wool", "cyan_terracotta", "brown_terracotta", "terracotta", "smooth_red_sandstone",
					"prismarine", "prismarine_bricks", "dark_prismarine", "infested_stone", "infested_cobblestone",
					"cobblestone", "cobblestone_slab", "cobblestone_stairs", "stone", "obsidian", "gold_block")
					.gemstones(COLORS.stream().filter(c -> !List.of("light_gray", "gray", "cyan", "pink").contains(c))
							.toArray(String[]::new))
					.area("glacite"),

			new Blocks().add("stone", "smooth_stone", "cobblestone", "mossy_cobblestone", "stone_bricks",
					"mossy_stone_bricks", "cracked_stone_bricks", "chiseled_stone_bricks", "andesite",
					"polished_andesite", "diorite", "polished_diorite", "granite", "polished_granite", "bricks",
					"mud_bricks", "end_stone_bricks", "quartz_block", "quartz_bricks", "smooth_quartz",
					"nether_bricks", "red_nether_bricks", "deepslate", "deepslate_bricks", "tuff", "tuff_bricks")
					.general("bricks_and_stone"),
			new Blocks().add("glowstone", "sea_lantern", "shroomlight", "redstone_lamp", "ochre_froglight",
					"verdant_froglight", "pearlescent_froglight", "jack_o_lantern", "lantern", "soul_lantern", "torch",
					"wall_torch", "soul_torch", "soul_wall_torch", "end_rod", "magma_block", "beacon", "campfire",
					"soul_campfire", "crying_obsidian")
					.general("light_sources"),
			new Blocks().add("glass", "glass_pane").colored(COLORS, "stained_glass", "stained_glass_pane")
					.general("stained_glass"),
			new Blocks().add("terracotta").colored(COLORS, "wool", "concrete", "terracotta")
					.general("wool_concrete_terracotta"));

	private Presets() {
	}

	private static final class Blocks {
		private final Set<String> ids = new LinkedHashSet<>();

		Blocks add(String... names) {
			for (String name : names) {
				ids.add("minecraft:" + name);
			}

			return this;
		}

		Blocks colored(List<String> colors, String... kinds) {
			for (String kind : kinds) {
				colors.forEach(color -> add(color + "_" + kind));
			}

			return this;
		}

		/** SkyBlock gemstones are stained glass blocks and panes. */
		Blocks gemstones(String... colors) {
			return colored(List.of(colors), "stained_glass", "stained_glass_pane");
		}

		Preset area(String id) {
			return new Preset(id, true, List.copyOf(ids));
		}

		Preset general(String id) {
			return new Preset(id, false, List.copyOf(ids));
		}
	}
}
