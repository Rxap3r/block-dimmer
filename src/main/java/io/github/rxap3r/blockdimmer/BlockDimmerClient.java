package io.github.rxap3r.blockdimmer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;

public final class BlockDimmerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// The last phase, so models replaced by resource packs or other mods are wrapped too.
		ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register(
				ModelModifier.WRAP_LAST_PHASE,
				(model, bake) -> new DimmedBlockStateModel(model, DarknessTable.entry(bake.state().getBlock()))));
		// Not earlier, because blocks of other mods may not be registered yet.
		ClientLifecycleEvents.CLIENT_STARTED.register(_ -> BlockDimmer.load());
		Controls.register();
	}
}
