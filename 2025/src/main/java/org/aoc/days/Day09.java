package org.aoc.days;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.aoc.Day;
import org.aoc.utils.InputReader;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

public class Day09 implements Day {

    @AllArgsConstructor
    @EqualsAndHashCode
    public static final class Point {
        final int x;
        final int y;
    }

    private final List<Day09.Point> reds;

    public Day09() {
        this.reds = InputReader.readPoint2Ds(9, false);
    }

    @Override
    public Object part1() {
        int n = reds.size();
        long maxArea = 0L;

        for (int i = 0; i < n; i++) {
            Point a = reds.get(i);
            for (int j = i + 1; j < n; j++) {
                Point b = reds.get(j);

                long width = Math.abs((long) a.x - b.x) + 1;
                long height = Math.abs((long) a.y - b.y) + 1;
                long area = width * height;

                if (area > maxArea) {
                    maxArea = area;
                }
            }
        }

        return maxArea;
    }

    @Override
    public Object part2() {
        int n = reds.size();
        long best = 0L;

        for (int i = 0; i < n; i++) {
            Point a = reds.get(i);
            for (int j = i + 1; j < n; j++) {
                Point b = reds.get(j);

                long width  = Math.abs((long) a.x - b.x) + 1;
                long height = Math.abs((long) a.y - b.y) + 1;
                long area   = width * height;

                if (area <= best) {
                    continue;
                }

                int minX = Math.min(a.x, b.x);
                int maxX = Math.max(a.x, b.x);
                int minY = Math.min(a.y, b.y);
                int maxY = Math.max(a.y, b.y);

                boolean ok = true;

                for (int x = minX; x <= maxX && ok; x++) {
                    if (!inLoop(x, minY) || !inLoop(x, maxY)) {
                        ok = false;
                    }
                }

                for (int y = minY; y <= maxY && ok; y++) {
                    if (!inLoop(minX, y) || !inLoop(maxX, y)) {
                        ok = false;
                    }
                }

                if (ok) {
                    best = area;
                }
            }
        }

        return best;
    }

    private boolean inLoop(int x, int y) {
        int m = reds.size();

        for (int i = 0; i < m; i++) {
            Point curr = reds.get(i);
            Point next = reds.get((i + 1) % m);

            if (curr.x == next.x && curr.x == x) {
                int lowY  = Math.min(curr.y, next.y);
                int highY = Math.max(curr.y, next.y);
                if (y >= lowY && y <= highY) {
                    return true;
                }
            } else if (curr.y == next.y && curr.y == y) {
                int lowX  = Math.min(curr.x, next.x);
                int highX = Math.max(curr.x, next.x);
                if (x >= lowX && x <= highX) {
                    return true;
                }
            }
        }

        int crossings = 0;
        for (int i = 0; i < m; i++) {
            Point curr = reds.get(i);
            Point next = reds.get((i + 1) % m);

            if (curr.y == next.y) {
                continue;
            }

            int minY = Math.min(curr.y, next.y);
            int maxY = Math.max(curr.y, next.y);

            if (y >= minY && y < maxY && x < curr.x) {
                crossings++;
            }
        }

        return (crossings & 1) == 1;
    }
}


