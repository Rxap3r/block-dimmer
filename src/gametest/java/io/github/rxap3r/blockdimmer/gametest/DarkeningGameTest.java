package io.github.rxap3r.blockdimmer.gametest;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

import com.mojang.blaze3d.platform.InputConstants;
import com.terraformersmc.modmenu.api.ModMenuApi;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.BlockLookup;
import io.github.rxap3r.blockdimmer.config.DimConfig;
import io.github.rxap3r.blockdimmer.config.Presets;
import io.github.rxap3r.blockdimmer.config.Setting;
import io.github.rxap3r.blockdimmer.screen.MainScreen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Looks at a wall that is half gold (right) and half diamond (left) in the real game, with a gold
 * block in the hotbar, and compares screenshots with and without darkening.
 */
public class DarkeningGameTest implements FabricClientGameTest {
	// Parts of the screenshot: left, right, top and bottom as fractions of its size.
	private static final double[] GOLD = {0.60, 0.70, 0.30, 0.45};
	private static final double[] DIAMOND = {0.30, 0.40, 0.30, 0.45};
	private static final double[] GRASS = {0.05, 0.20, 0.90, 0.97};
	private static final double[] HOTBAR = {0.48, 0.52, 0.94, 0.98};

	@Override
	public void runTest(ClientGameTestContext context) {
		System.out.println("[block-dimmer] Sodium installed: " + FabricLoader.getInstance().isModLoaded("sodium"));

		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			for (String command : new String[] {
					"time set noon",
					"fill -5 100 -1 5 100 5 minecraft:grass_block",
					"fill -5 101 4 0 106 4 minecraft:gold_block",
					"fill 1 101 4 5 106 4 minecraft:diamond_block",
					"tp @a 1.0 101 0.5 0 0",
					"item replace entity @a hotbar.4 with minecraft:gold_block"}) {
				game.getServer().runCommand(command);
			}

			context.waitFor(client -> client.level.getBlockState(new BlockPos(0, 102, 4)).is(Blocks.GOLD_BLOCK)
					&& client.player.getY() > 100);
			context.waitTicks(20);

			// The shading at the screen edges changes slowly over time and would spoil the comparison.
			context.runOnClient(client -> client.options.vignette().set(false));

			// The normal world to compare with.
			change(context, config -> {
				config.setEnabled(true);
				config.setGlobalDarkness(45);
				config.blocks().clear();
				Presets.ALL.forEach(preset -> config.preset(preset.id()).setEnabled(false));
			});
			BufferedImage normal = screenshot(context, game, "normal");

			change(context, config -> {
				config.blocks().put("minecraft:gold_block", new Setting(true, 60));
				config.blocks().put("minecraft:grass_block", new Setting(true, 30));
			});
			BufferedImage own = screenshot(context, game, "gold_60_grass_30");
			expect("gold block at 60%", own, normal, GOLD, 0.40);
			expect("unlisted diamond block", own, normal, DIAMOND, 1.0);
			expect("tinted grass block at 30%", own, normal, GRASS, 0.70);
			expect("gold block in the hotbar", own, normal, HOTBAR, 1.0);

			// A preset, with one block differing from it.
			change(context, config -> {
				config.blocks().clear();
				config.preset("mines_of_divan").setEnabled(true);
				config.preset("mines_of_divan").setDarkness(null);
				config.preset("mines_of_divan").block("minecraft:diamond_block").setDarkness(80);
			});
			BufferedImage preset = screenshot(context, game, "preset");
			expect("gold block following the global 45%", preset, normal, GOLD, 0.55);
			expect("diamond block with its own 80%", preset, normal, DIAMOND, 0.20);

			dragGlobalSliderOnScreen(context, game, normal);
			lookAroundTheScreens(context);

			// The key for the master switch.
			context.getInput().pressKey(InputConstants.KEY_J);
			BufferedImage off = screenshot(context, game, "master_off");
			expect("gold block while switched off", off, normal, GOLD, 1.0);
			context.getInput().pressKey(InputConstants.KEY_J);

			// The key to add the block in front of the player.
			context.getInput().lookAt(new BlockPos(3, 102, 4));
			context.waitTicks(2);
			context.getInput().pressKey(InputConstants.KEY_H);
			context.waitTicks(2);
			check(context.computeOnClient(_ -> BlockDimmer.config().blocks().containsKey("minecraft:diamond_block")),
					"The add key did not add the diamond block");
			check(Files.exists(FabricLoader.getInstance().getConfigDir().resolve("block-dimmer.json")),
					"The settings were not saved");
			context.runOnClient(_ -> {
				for (String id : new String[] {"chest", "white_banner", "water", "lava", "air"}) {
					check(!BlockDimmer.add(id).added(), id + " was accepted although it can't be darkened");
				}

				Presets.ALL.forEach(some -> some.blocks().forEach(id -> check(
						BlockLookup.canBeDarkened(BlockLookup.find(id).orElseThrow()),
						some.id() + " contains " + id + ", which can't be darkened")));
				// Creates the settings button class if Mod Menu is there.
				if (FabricLoader.getInstance().isModLoaded("modmenu")) {
					check(FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class).stream()
							.filter(entry -> entry.getProvider().getMetadata().getId().equals("block-dimmer"))
							.anyMatch(entry -> entry.getEntrypoint().getModConfigScreenFactory()
									.create(null) instanceof MainScreen), "Mod Menu can't open the settings");
					System.out.println("[block-dimmer] Mod Menu button works");
				}
			});
		}
	}

	/** Drags the global slider to 72% and checks that the world only changes on release. */
	private static void dragGlobalSliderOnScreen(ClientGameTestContext context, TestSingleplayerContext game,
			BufferedImage normal) {
		context.getInput().pressKey(InputConstants.KEY_K);
		context.waitForScreen(MainScreen.class);
		moveTo(context, 0, 35);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTick();
		moveTo(context, -38 + 4 + 182 * 0.8, 35);
		context.waitTick();
		context.takeScreenshot("screen_while_dragging");
		int dragged = context.computeOnClient(_ -> BlockDimmer.config().globalDarkness());
		check(Math.abs(dragged - 72) <= 1, "The slider shows " + dragged + "% instead of 72%");
		check(!savedSettings().contains("\"globalDarkness\": " + dragged), "The slider took effect before release");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTick();
		check(savedSettings().contains("\"globalDarkness\": " + dragged), "Releasing the slider did nothing");
		context.setScreen(() -> null);
		expect("gold block after releasing", screenshot(context, game, "slider_72"), normal, GOLD, 0.28);
	}

	private static void lookAroundTheScreens(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyChat);
		context.waitTick();
		context.getInput().typeChars("/blockdimmer");
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitForScreen(MainScreen.class);
		context.takeScreenshot("screen_main");
		moveTo(context, 173, 94);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTick();
		check(context.computeOnClient(client -> client.gui.screen().getTitle().getString()).equals("Mines of Divan"),
				"The blocks button did not open the preset");
		context.takeScreenshot("screen_preset");
		context.clickScreenButton("gui.done");
		context.waitForScreen(MainScreen.class);
		context.clickScreenButton("block-dimmer.add");
		context.waitTick();
		context.getInput().typeChars("gold_blok");
		context.getInput().pressKey(InputConstants.KEY_RETURN);
		context.waitTick();
		context.takeScreenshot("screen_add_unknown");
		context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
		context.getInput().pressKey(InputConstants.KEY_BACKSPACE);
		context.waitTick();
		context.takeScreenshot("screen_add_suggestions");
		context.clickScreenButton("gui.done");
		context.waitForScreen(MainScreen.class);
		context.setScreen(() -> null);
	}

	/** Moves the mouse to a place in GUI units, counted from the middle of the top edge. */
	private static void moveTo(ClientGameTestContext context, double x, double y) {
		double[] pixels = context.computeOnClient(client -> {
			double scale = client.getWindow().getGuiScale();
			return new double[] {(client.getWindow().getGuiScaledWidth() / 2.0 + x) * scale, y * scale};
		});
		context.getInput().setCursorPos(pixels[0], pixels[1]);
	}

	private static void change(ClientGameTestContext context, Consumer<DimConfig> change) {
		context.runOnClient(_ -> {
			change.accept(BlockDimmer.config());
			BlockDimmer.commit();
		});
	}

	/** Saving and redrawing happen together, so the file shows whether a change took effect. */
	private static String savedSettings() {
		try {
			return Files.readString(FabricLoader.getInstance().getConfigDir().resolve("block-dimmer.json"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}

	private static BufferedImage screenshot(ClientGameTestContext context, TestSingleplayerContext game, String name) {
		game.getConnection().waitForChunksRender();
		context.waitTicks(5);

		try {
			return ImageIO.read(context.takeScreenshot(name).toFile());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void expect(String what, BufferedImage image, BufferedImage normal, double[] region,
			double expected) {
		double actual = brightness(image, region) / brightness(normal, region);
		System.out.printf("[block-dimmer] %s: brightness %.3f, expected %.2f%n", what, actual, expected);
		check(Math.abs(actual - expected) <= 0.03, what + " has the wrong brightness");
	}

	/** The sum of all channels in a region given as fractions of the image size. */
	private static double brightness(BufferedImage image, double[] region) {
		double sum = 0;

		for (int y = (int) (region[2] * image.getHeight()); y < region[3] * image.getHeight(); y++) {
			for (int x = (int) (region[0] * image.getWidth()); x < region[1] * image.getWidth(); x++) {
				int rgb = image.getRGB(x, y);
				sum += (rgb >> 16 & 0xFF) + (rgb >> 8 & 0xFF) + (rgb & 0xFF);
			}
		}

		return sum;
	}
}
