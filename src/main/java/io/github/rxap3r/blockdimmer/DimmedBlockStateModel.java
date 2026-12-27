package io.github.rxap3r.blockdimmer;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;

/** Draws the wrapped block model with darker vertex colours. */
final class DimmedBlockStateModel extends WrapperBlockStateModel {
	private final DarknessTable.Entry entry;

	DimmedBlockStateModel(BlockStateModel wrapped, DarknessTable.Entry entry) {
		super(wrapped);
		this.entry = entry;
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
			RandomSource random, Predicate<@Nullable Direction> cullTest) {
		int multiplier = entry.multiplier();

		if (multiplier == DimColor.NO_CHANGE) {
			super.emitQuads(emitter, level, pos, state, random, cullTest);
			return;
		}

		// Transforms pushed first run last, so this also covers colours set by the wrapped model.
		emitter.pushTransform(quad -> {
			quad.multiplyColor(multiplier);
			return true;
		});

		try {
			super.emitQuads(emitter, level, pos, state, random, cullTest);
		} finally {
			emitter.popTransform();
		}
	}

	@Override
	public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state,
			RandomSource random) {
		Object key = super.createGeometryKey(level, pos, state, random);
		int multiplier = entry.multiplier();
		return key == null || multiplier == DimColor.NO_CHANGE ? key : new GeometryKey(key, multiplier);
	}

	private record GeometryKey(Object wrapped, int multiplier) {
	}
}
