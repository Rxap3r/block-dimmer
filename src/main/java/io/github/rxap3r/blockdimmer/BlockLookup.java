package io.github.rxap3r.blockdimmer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Finds blocks by the IDs used in the settings. */
public final class BlockLookup {
	private BlockLookup() {
	}

	public static Optional<Block> find(String id) {
		return Optional.ofNullable(Identifier.tryParse(id)).flatMap(BuiltInRegistries.BLOCK::getOptional);
	}

	public static String id(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block).toString();
	}

	/**
	 * Whether the block has a model with visible faces. Water, lava, chests and banners are drawn
	 * in other ways, which this mod doesn't change.
	 */
	public static boolean canBeDarkened(Block block) {
		return block.getStateDefinition().getPossibleStates().stream().anyMatch(BlockLookup::hasFaces);
	}

	private static boolean hasFaces(BlockState state) {
		if (state.getRenderShape() != RenderShape.MODEL) {
			return false;
		}

		List<BlockStateModelPart> parts = new ArrayList<>();
		Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state)
				.collectParts(RandomSource.create(0), parts);
		return parts.stream().anyMatch(part -> !part.getQuads(null).isEmpty()
				|| Arrays.stream(Direction.values()).anyMatch(side -> !part.getQuads(side).isEmpty()));
	}

	/** The IDs of all blocks that can be darkened, for the search. */
	public static List<String> searchableIds() {
		return BuiltInRegistries.BLOCK.stream().filter(BlockLookup::canBeDarkened).map(BlockLookup::id).toList();
	}
}
