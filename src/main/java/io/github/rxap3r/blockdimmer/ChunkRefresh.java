package io.github.rxap3r.blockdimmer;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Redraws the loaded parts of the world that contain certain blocks, and leaves the rest alone. */
final class ChunkRefresh {
	// The furthest distance the game can keep chunks at: 32, plus a margin of 3.
	private static final int RADIUS = 35;

	private ChunkRefresh() {
	}

	static void redraw(Minecraft client, Set<Block> blocks) {
		if (blocks.isEmpty() || client.level == null || client.player == null) {
			return;
		}

		ChunkPos center = client.player.chunkPosition();

		for (int x = center.x() - RADIUS; x <= center.x() + RADIUS; x++) {
			for (int z = center.z() - RADIUS; z <= center.z() + RADIUS; z++) {
				LevelChunk chunk = client.level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);

				if (chunk != null) {
					redraw(client, chunk, blocks);
				}
			}
		}
	}

	private static void redraw(Minecraft client, LevelChunk chunk, Set<Block> blocks) {
		LevelChunkSection[] sections = chunk.getSections();

		for (int i = 0; i < sections.length; i++) {
			// Checks the section's short list of block types, not each block.
			if (!sections[i].hasOnlyAir() && sections[i].maybeHas(state -> blocks.contains(state.getBlock()))) {
				client.levelExtractor.setSectionDirty(chunk.getPos().x(), chunk.getSectionYFromSectionIndex(i),
						chunk.getPos().z());
			}
		}
	}
}
