package org.aoc.days;

import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;

public class Day02 implements Day {
    public final List<long[]> grid;

    public Day02() {
        this.grid = InputReader.readInputID(2, false);
    }

    @Override
    public Object part1() {
        long sum = 0;
        for (long[] longs : grid) {
            long start = longs[0];
            long end = longs[1];
            for (long id = start; id <= end; id++) {
                if (isInvalidId(id)) {
                    sum += id;
                }
            }
        }
        return sum;
    }

    @Override
    public Object part2() {
        long sum = 0;
        for (long[] longs : grid) {
            long start = longs[0];
            long end = longs[1];
            for (long id = start; id <= end; id++) {
                if (isInvalidIdUpdated(id)) {
                    sum += id;
                }
            }
        }
        return sum;
    }

    private boolean isInvalidId(long id) {
        String s = Long.toString(id);

        if (s.length() % 2 != 0) {
            return false;
        }

        String firstHalf = s.substring(0, s.length() / 2);
        String secondHalf = s.substring(s.length() / 2);

        if (firstHalf.startsWith("0")) {
            return false;
        }

        return firstHalf.equals(secondHalf);
    }

    private boolean isInvalidIdUpdated(long id) {
        String s = Long.toString(id);
        String doubleS = s + s;

        String trimmed = doubleS.substring(1, doubleS.length() - 1);

        if (trimmed.contains(s)) {
            int len = smallestRepeatedSegmentLength(s);
            return len > 0 && !s.substring(0, len).startsWith("0");
        }

        return false;
    }

    private static int smallestRepeatedSegmentLength(String s) {
        int n = s.length();
        for (int len = 1; len <= n / 2; len++) {
            if (n % len == 0) {
                String segment = s.substring(0, len);
                StringBuilder sb = new StringBuilder();
                int times = n / len;
                for (int i = 0; i < times; i++) {
                    sb.append(segment);
                }
                if (sb.toString().equals(s)) {
                    return len;
                }
            }
        }
        return 0;
    }
}
