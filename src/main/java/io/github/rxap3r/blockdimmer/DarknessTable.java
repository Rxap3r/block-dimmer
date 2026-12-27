package io.github.rxap3r.blockdimmer;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.level.block.Block;

/**
 * Which block is darkened by how much. Each block model keeps a direct reference to its block's
 * {@link Entry}, so drawing a block reads one field and never searches a map.
 */
public final class DarknessTable {
	private static final Map<Block, Entry> ENTRIES = new ConcurrentHashMap<>();

	private DarknessTable() {
	}

	/** The one entry of this block. It stays the same object for as long as the game runs. */
	static Entry entry(Block block) {
		return ENTRIES.computeIfAbsent(block, _ -> new Entry());
	}

	/** Sets the darkness in percent of all blocks; those not in the map become normal. Returns what changed. */
	static Set<Block> apply(Map<Block, Integer> darkness) {
		darkness.keySet().forEach(DarknessTable::entry);
		Set<Block> changed = new HashSet<>();
		ENTRIES.forEach((block, entry) -> {
			int multiplier = DimColor.multiplier(darkness.getOrDefault(block, 0));

			if (entry.multiplier != multiplier) {
				entry.multiplier = multiplier;
				changed.add(block);
			}
		});
		return changed;
	}

	static final class Entry {
		// Written by the client thread, read by the chunk building threads.
		private volatile int multiplier = DimColor.NO_CHANGE;

		int multiplier() {
			return multiplier;
		}
	}
}
