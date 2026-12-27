package io.github.rxap3r.blockdimmer.gametest;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

import io.github.rxap3r.blockdimmer.DarknessTable;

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
	@Override
	public void runTest(ClientGameTestContext context) {
		System.out.println("[block-dimmer] Sodium installed: " + FabricLoader.getInstance().isModLoaded("sodium"));

		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			for (String command : new String[] {
					"time set noon",
					"fill -5 100 -1 5 100 5 minecraft:stone",
					"fill -5 101 4 0 106 4 minecraft:gold_block",
					"fill 1 101 4 5 106 4 minecraft:diamond_block",
					"tp @a 1.0 101 0.5 0 0",
					"item replace entity @a hotbar.4 with minecraft:gold_block"}) {
				game.getServer().runCommand(command);
			}

			context.waitFor(client -> client.level.getBlockState(new BlockPos(0, 102, 4)).is(Blocks.GOLD_BLOCK)
					&& client.player.getY() > 100);
			context.waitTicks(20);

			BufferedImage dark = screenshot(context, game, "gold_60_percent_darker");
			context.runOnClient(client -> {
				DarknessTable.entry(Blocks.GOLD_BLOCK).setDarkness(0);
				client.levelExtractor.allChanged();
			});
			BufferedImage normal = screenshot(context, game, "gold_normal");

			double gold = ratio(dark, normal, 0.60, 0.70, 0.30, 0.45);
			double diamond = ratio(dark, normal, 0.30, 0.40, 0.30, 0.45);
			double hotbar = ratio(dark, normal, 0.48, 0.52, 0.94, 0.98);
			System.out.printf("[block-dimmer] dark/normal: placed gold %.3f, placed diamond %.3f, hotbar gold %.3f%n",
					gold, diamond, hotbar);
			expect("placed gold block", gold, 0.40);
			expect("unlisted diamond block", diamond, 1.0);
			expect("gold block in the hotbar", hotbar, 1.0);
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

	private static void expect(String what, double actual, double expected) {
		if (Math.abs(actual - expected) > 0.03) {
			throw new AssertionError("%s: brightness ratio %.3f, expected %.2f".formatted(what, actual, expected));
		}
	}

	private static double ratio(BufferedImage a, BufferedImage b, double x0, double x1, double y0, double y1) {
		return brightness(a, x0, x1, y0, y1) / brightness(b, x0, x1, y0, y1);
	}

	/** The sum of all channels in a region given as fractions of the image size. */
	private static double brightness(BufferedImage image, double x0, double x1, double y0, double y1) {
		double sum = 0;

		for (int y = (int) (y0 * image.getHeight()); y < y1 * image.getHeight(); y++) {
			for (int x = (int) (x0 * image.getWidth()); x < x1 * image.getWidth(); x++) {
				int rgb = image.getRGB(x, y);
				sum += (rgb >> 16 & 0xFF) + (rgb >> 8 & 0xFF) + (rgb & 0xFF);
			}
		}

		return sum;
	}
}
