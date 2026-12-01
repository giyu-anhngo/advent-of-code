package org.aoc.common;

/**
 * One Advent of Code puzzle. Implementations live in {@code org.aoc.y<year>.days.DayNN}
 * and have a public no-arg constructor that loads the real input, so {@link Runner}
 * can find and run them by name.
 */
public interface Day {
    Object part1();

    Object part2();
}
