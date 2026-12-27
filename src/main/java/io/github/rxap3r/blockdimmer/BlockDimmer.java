package io.github.rxap3r.blockdimmer;

import java.util.HashMap;
import java.util.Map;

import io.github.rxap3r.blockdimmer.config.BlockIds;
import io.github.rxap3r.blockdimmer.config.ConfigFile;
import io.github.rxap3r.blockdimmer.config.DimConfig;
import io.github.rxap3r.blockdimmer.config.Presets;
import io.github.rxap3r.blockdimmer.config.Setting;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import net.fabricmc.loader.api.FabricLoader;

/** The current settings, and what happens when they change. Client thread only. */
public final class BlockDimmer {
	public static final String ID = "block-dimmer";
	private static final ConfigFile FILE =
			new ConfigFile(FabricLoader.getInstance().getConfigDir().resolve(ID + ".json"));
	private static DimConfig config = DimConfig.defaults();

	private BlockDimmer() {
	}

	public static DimConfig config() {
		return config;
	}

	static void load() {
		config = FILE.load();
		apply();
	}

	/** Shows the changed settings in the world and saves them. */
	public static void commit() {
		apply();

		if (!FILE.save(config) && Minecraft.getInstance().player != null) {
			Minecraft.getInstance().player.sendSystemMessage(Component.translatable("block-dimmer.error.save"));
		}
	}

	private static void apply() {
		Map<Block, Integer> darkness = new HashMap<>();
		config.resolve(Presets.ALL).forEach((id, percent) ->
				BlockLookup.find(id).ifPresent(block -> darkness.put(block, percent)));
		ChunkRefresh.redraw(Minecraft.getInstance(), DarknessTable.apply(darkness));
	}

	public static void toggle() {
		config.setEnabled(!config.enabled());
		commit();
	}

	/** Adds a block by the ID the player typed. */
	public static AddResult add(String input) {
		BlockIds.Result id = BlockIds.check(input, known -> BlockLookup.find(known).isPresent());

		if (id.problem() != null) {
			return new AddResult(false, Component.translatable(id.problem().translationKey(), id.id()));
		}

		return add(BlockLookup.find(id.id()).orElseThrow());
	}

	/** Adds a block that follows the global slider. Returns the text to show the player. */
	public static AddResult add(Block block) {
		String id = BlockLookup.id(block);

		if (!BlockLookup.canBeDarkened(block)) {
			return new AddResult(false, Component.translatable("block-dimmer.error.unsupported", block.getName()));
		}

		if (config.blocks().containsKey(id)) {
			return new AddResult(false, Component.translatable("block-dimmer.error.duplicate", block.getName()));
		}

		config.blocks().put(id, new Setting(true, null));
		commit();
		return new AddResult(true,
				Component.translatable("block-dimmer.added", block.getName(), config.globalDarkness()));
	}

	public record AddResult(boolean added, Component message) {
	}
}
