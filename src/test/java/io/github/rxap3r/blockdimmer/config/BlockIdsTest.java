package io.github.rxap3r.blockdimmer.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import io.github.rxap3r.blockdimmer.config.BlockIds.Problem;
import io.github.rxap3r.blockdimmer.config.BlockIds.Result;

class BlockIdsTest {
	private static final List<String> IDS = List.of("minecraft:raw_gold_block", "minecraft:gold_block",
			"minecraft:gold_ore", "minecraft:stone", "othermod:gold_lamp");

	@ParameterizedTest
	@CsvSource({"minecraft:gold_block", "gold_block", "' Gold Block '", "MINECRAFT:GOLD_BLOCK"})
	void acceptsAnyUsualSpelling(String input) {
		assertEquals(new Result("minecraft:gold_block", null), BlockIds.check(input, IDS::contains));
	}

	@ParameterizedTest
	@CsvSource({"'', EMPTY", "'  ', EMPTY", "gold$block, MALFORMED", "a:b:c, MALFORMED", ":stone, MALFORMED",
			"minecraft:, MALFORMED", "gold_blok, UNKNOWN", "othermod:stone, UNKNOWN"})
	void namesTheProblem(String input, Problem problem) {
		assertEquals(problem, BlockIds.check(input, IDS::contains).problem());
	}

	@Test
	void suggestsNamesStartingWithTheTextFirst() {
		assertEquals(List.of("minecraft:gold_ore", "othermod:gold_lamp", "minecraft:gold_block",
				"minecraft:raw_gold_block"), BlockIds.suggest("gold", IDS, 10));
		assertEquals(2, BlockIds.suggest("gold", IDS, 2).size());
		assertEquals(List.of(), BlockIds.suggest(" ", IDS, 10));
	}
}
