package org.aoc.y2026.days;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.aoc.common.InputReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Checks the solution against the example in the puzzle text.
 * Skipped (not failed) until inputs/day01_example.txt exists and the expected answers are filled in,
 * so a fresh clone without inputs still builds.
 */
class Day01Test {

    private static final Object PART1_EXAMPLE = null; // TODO: answer given in the puzzle text
    private static final Object PART2_EXAMPLE = null; // TODO

    @BeforeEach
    void requireExampleInput() {
        assumeTrue(InputReader.exists(1, InputReader.EXAMPLE), "add src/main/resources/inputs/day01_example.txt");
    }

    @Test
    void part1Example() {
        assumeTrue(PART1_EXAMPLE != null, "fill in PART1_EXAMPLE");
        assertEquals(String.valueOf(PART1_EXAMPLE), String.valueOf(new Day01(true).part1()));
    }

    @Test
    void part2Example() {
        assumeTrue(PART2_EXAMPLE != null, "fill in PART2_EXAMPLE");
        assertEquals(String.valueOf(PART2_EXAMPLE), String.valueOf(new Day01(true).part2()));
    }
}
