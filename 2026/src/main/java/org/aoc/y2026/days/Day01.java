package org.aoc.y2026.days;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.aoc.common.Day;
import org.aoc.common.InputReader;

/**
 * Day 1: Dusty Shed. Count how often each container ID appears, then multiply three IDs together:
 * the three most common (part 1) or the three least common (part 2).
 */
public class Day01 implements Day {

    private final Map<Long, Long> countById;

    public Day01() {
        this(false);
    }

    public Day01(boolean example) {
        this.countById = InputReader.readLines(1, example).stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    @Override
    public Object part1() {
        return productOfFirstThree(Map.Entry.<Long, Long>comparingByValue().reversed());
    }

    @Override
    public Object part2() {
        return productOfFirstThree(Map.Entry.comparingByValue());
    }

    /** Sorts the IDs by how often they appear and multiplies the first three together. */
    private long productOfFirstThree(Comparator<Map.Entry<Long, Long>> byCount) {
        List<Long> ids = countById.entrySet().stream()
                .sorted(byCount)
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
        return ids.stream().reduce(1L, Math::multiplyExact);
    }
}
