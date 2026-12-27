package io.github.rxap3r.blockdimmer;

import java.util.Map;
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
	public static Entry entry(Block block) {
		return ENTRIES.computeIfAbsent(block, _ -> new Entry());
	}

	public static final class Entry {
		// Written by the client thread, read by the chunk building threads.
		private volatile int multiplier = DimColor.NO_CHANGE;

		public int multiplier() {
			return multiplier;
		}

		public void setDarkness(int percent) {
			multiplier = DimColor.multiplier(percent);
		}
	}
}
