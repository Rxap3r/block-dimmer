package io.github.rxap3r.blockdimmer.screen;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.DimColor;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** 0 to 90% in steps of 1. The world is redrawn when the slider is released, not while dragging. */
final class DarknessSlider extends AbstractSliderButton {
	private final IntSupplier current;
	private final IntFunction<Component> label;
	private final IntConsumer onChange;
	private boolean uncommitted;

	DarknessSlider(int width, IntSupplier current, IntFunction<Component> label, IntConsumer onChange) {
		super(0, 0, width, DEFAULT_HEIGHT, CommonComponents.EMPTY, 0);
		this.current = current;
		this.label = label;
		this.onChange = onChange;
		refresh();
	}

	/** Shows the current setting again after it changed elsewhere. */
	void refresh() {
		value = current.getAsInt() / (double) DimColor.MAX_DARKNESS;
		updateMessage();
	}

	/** Puts a change that hasn't been shown in the world yet into effect. */
	void commit() {
		if (uncommitted) {
			uncommitted = false;
			BlockDimmer.commit();
		}
	}

	@Override
	protected void applyValue() {
		int percent = (int) Math.round(value * DimColor.MAX_DARKNESS);
		value = percent / (double) DimColor.MAX_DARKNESS;

		if (percent != current.getAsInt()) {
			uncommitted = true;
			onChange.accept(percent);
		}
	}

	@Override
	protected void updateMessage() {
		setMessage(label.apply(current.getAsInt()));
	}

	@Override
	public void onRelease(MouseButtonEvent event) {
		super.onRelease(event);
		commit();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (canChangeValue && (event.isLeft() || event.isRight())) {
			setValue(value + (event.isLeft() ? -1.0 : 1.0) / DimColor.MAX_DARKNESS);
			commit();
			return true;
		}

		return super.keyPressed(event);
	}
}
