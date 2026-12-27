package io.github.rxap3r.blockdimmer;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import io.github.rxap3r.blockdimmer.config.BlockIds;
import io.github.rxap3r.blockdimmer.screen.MainScreen;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

/** The keys and the {@code /blockdimmer} command. The command stays on this computer. */
final class Controls {
	private static final double LOOK_DISTANCE = 32;
	private static final int SUGGESTIONS = 30;

	private static KeyMapping settingsKey;
	private static KeyMapping toggleKey;
	private static KeyMapping addKey;
	// The chat closes after a command and would close the settings with it, so they open a tick later.
	private static boolean openSettings;

	private Controls() {
	}

	static void register() {
		KeyMapping.Category category =
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BlockDimmer.ID, "main"));
		settingsKey = key("settings", InputConstants.KEY_K, category);
		toggleKey = key("toggle", InputConstants.KEY_J, category);
		addKey = key("add", InputConstants.KEY_H, category);
		ClientTickEvents.END_CLIENT_TICK.register(Controls::tick);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> dispatcher.register(command()));
	}

	private static KeyMapping key(String name, int code, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.block-dimmer." + name, code, category));
	}

	private static void tick(Minecraft client) {
		if (client.player == null) {
			return;
		}

		while (toggleKey.consumeClick()) {
			BlockDimmer.toggle();
			show(client, toggleMessage());
		}

		while (addKey.consumeClick()) {
			show(client, addLookedAt(client));
		}

		while (settingsKey.consumeClick()) {
			openSettings = true;
		}

		if (openSettings) {
			openSettings = false;
			client.gui.setScreen(new MainScreen(null));
		}
	}

	private static void show(Minecraft client, Component message) {
		client.gui.hud.setOverlayMessage(message, false);
	}

	private static Component toggleMessage() {
		return Component.translatable(BlockDimmer.config().enabled() ? "block-dimmer.on" : "block-dimmer.off");
	}

	private static Component addLookedAt(Minecraft client) {
		if (client.player.pick(LOOK_DISTANCE, 1, false) instanceof BlockHitResult hit
				&& hit.getType() == HitResult.Type.BLOCK) {
			return BlockDimmer.add(client.level.getBlockState(hit.getBlockPos()).getBlock()).message();
		}

		return Component.translatable("block-dimmer.error.no_block");
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> command() {
		return ClientCommands.literal("blockdimmer")
				.executes(_ -> {
					openSettings = true;
					return 1;
				})
				.then(ClientCommands.literal("toggle").executes(context -> {
					BlockDimmer.toggle();
					context.getSource().sendFeedback(toggleMessage());
					return 1;
				}))
				.then(ClientCommands.literal("add").then(ClientCommands
						.argument("block", StringArgumentType.greedyString())
						.suggests((_, builder) -> {
							BlockIds.suggest(builder.getRemaining(), BlockLookup.searchableIds(), SUGGESTIONS)
									.forEach(builder::suggest);
							return builder.buildFuture();
						})
						.executes(context -> {
							BlockDimmer.AddResult result =
									BlockDimmer.add(StringArgumentType.getString(context, "block"));

							if (result.added()) {
								context.getSource().sendFeedback(result.message());
							} else {
								context.getSource().sendError(result.message());
							}

							return result.added() ? 1 : 0;
						})));
	}
}
