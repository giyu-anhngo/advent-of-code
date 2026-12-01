package org.aoc.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class RunnerTest {

    @Test
    void classNameFollowsTheYearPackageConvention() {
        assertEquals("org.aoc.y2026.days.Day07", Runner.className(2026, 7));
    }

    @Test
    void findsAnImplementedDayByName() {
        assertTrue(Runner.findDayClass(1999, 3).isPresent());
        assertTrue(Runner.findDayClass(1999, 4).isEmpty());
    }

    @Test
    void latestDayIsTheHighestImplementedOne() {
        assertEquals(Optional.of(3), Runner.latestDay(1999));
        assertEquals(Optional.empty(), Runner.latestDay(1998));
    }
}
