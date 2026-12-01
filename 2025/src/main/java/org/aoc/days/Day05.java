package org.aoc.days;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;

public class Day05 implements Day {

    public static class Range {
        public final long start;
        public final long end;
        public Range(long start, long end) {
            this.start = start;
            this.end = end;
        }
    }

    public static class Database {
        public final List<Range> freshRanges;
        public final List<Long> availableIds;

        public Database(List<Range> freshRanges, List<Long> availableIds) {
            this.freshRanges = freshRanges;
            this.availableIds = availableIds;
        }
    }

    public final Database grid;

    public Day05() {
        this.grid = InputReader.readDatabase(5, false);
    }
    @Override
    public Object part1() {
        return countFresh(grid);
    }

    @Override
    public Object part2() {
        long total = 0;
        List<Range> ranges = mergeRanges(grid.freshRanges);
        for (Range r : ranges) {
            total += (r.end - r.start + 1);
        }
        return total;
    }

    public static long countFresh(Database db) {
        long freshCount = 0;

        for (long id : db.availableIds) {
            if (isFresh(id, db.freshRanges)) {
                freshCount++;
            }
        }

        return freshCount;
    }

    private static boolean isFresh(long id, List<Range> ranges) {
        for (Range r : ranges) {
            if (id >= r.start && id <= r.end) {
                return true;
            }
        }
        return false;
    }

    private static List<Range> mergeRanges(List<Range> ranges) {
        if (ranges.isEmpty()) return new ArrayList<>();

        ranges.sort(Comparator.comparingLong(r -> r.start));

        List<Range> merged = new ArrayList<>();
        Range current = ranges.get(0);

        for (int i = 1; i < ranges.size(); i++) {
            Range next = ranges.get(i);

            if (current.end + 1 >= next.start) {
                current = new Range(current.start, Math.max(current.end, next.end));
            } else {
                merged.add(current);
                current = next;
            }
        }
        merged.add(current);

        return merged;
    }
}
