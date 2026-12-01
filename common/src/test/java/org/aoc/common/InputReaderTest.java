package org.aoc.common;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class InputReaderTest {

    // Fixture uses Windows line endings, a run of blank lines and trailing blank lines on purpose.
    private static final String FIXTURE = "_fixture";

    @Test
    void readLinesStripsCarriageReturnsAndTrailingBlankLines() {
        assertEquals(List.of("p=-3,4 v=10", "ab", "", "", "cd"), InputReader.readLines(1, FIXTURE));
    }

    @Test
    void numbersFindsSignedIntegersWhateverTheSeparators() {
        assertArrayEquals(new long[] {-3, 4, 10}, InputReader.numbers("p=-3,4 v=10"));
        assertArrayEquals(new long[] {}, InputReader.numbers("no digits"));
    }

    @Test
    void existsReportsMissingFiles() {
        assertTrue(InputReader.exists(1, FIXTURE));
        assertFalse(InputReader.exists(1, ""));
    }

    @Test
    void missingInputGivesTheExpectedPath() {
        InputNotFoundException e = assertThrows(InputNotFoundException.class, () -> InputReader.readLines(2, false));
        assertTrue(e.getMessage().endsWith("inputs/day02_input.txt"), e.getMessage());
    }
}
