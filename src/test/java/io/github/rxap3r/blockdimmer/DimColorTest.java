package io.github.rxap3r.blockdimmer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DimColorTest {
	@Test
	void zeroChangesNothing() {
		assertEquals(DimColor.NO_CHANGE, DimColor.multiplier(0));
	}

	@Test
	void sixtyPercentKeepsFortyPercentOfTheLight() {
		assertEquals(0xFF666666, DimColor.multiplier(60));
	}

	@Test
	void valuesOutsideTheRangeAreClamped() {
		assertEquals(DimColor.NO_CHANGE, DimColor.multiplier(-5));
		assertEquals(DimColor.multiplier(90), DimColor.multiplier(100));
	}

	@Test
	void everyStepIsOpaqueGreyAndDarkerThanTheOneBefore() {
		for (int percent = 1; percent <= DimColor.MAX_DARKNESS; percent++) {
			int color = DimColor.multiplier(percent);
			int channel = color & 0xFF;
			assertEquals(0xFF000000 | channel << 16 | channel << 8 | channel, color);
			assertEquals(true, channel < (DimColor.multiplier(percent - 1) & 0xFF));
		}
	}
}
