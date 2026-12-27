package io.github.rxap3r.blockdimmer;

import net.minecraft.world.level.block.Blocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;

public final class BlockDimmerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Proof version: one fixed block. The config replaces this line.
		DarknessTable.entry(Blocks.GOLD_BLOCK).setDarkness(60);

		// The last phase, so models replaced by resource packs or other mods are wrapped too.
		ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register(
				ModelModifier.WRAP_LAST_PHASE,
				(model, bake) -> new DimmedBlockStateModel(model, DarknessTable.entry(bake.state().getBlock()))));
	}
}
