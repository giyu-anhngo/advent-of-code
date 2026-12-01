package org.aoc.days;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.aoc.Day;
import org.aoc.utils.InputReader;
import org.apache.commons.lang3.tuple.Pair;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class Day07 implements Day {
    private static final char SPLITTER = '^';
    private static final char EMPTY = '.';
    private static final char START = 'S';
    private final char[][] grids;
    private final int rows;
    private final int cols;
    private final Pair<Integer, Integer> beginLocation;
    private final Map<Beam, Long> memo = new HashMap<>();

    public Day07() {
        this.grids = InputReader.readGrid(7, true);
        this.rows = grids.length;
        this.cols = grids[0].length;
        this.beginLocation = findBeginLocation();
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @EqualsAndHashCode
    @Getter
    private static class Beam {
        int row;
        int column;

        public static Beam of(int row, int column) {
            Beam beam = new Beam();
            beam.row = row;
            beam.column = column;
            return beam;
        }
    }

    private Pair<Integer, Integer> findBeginLocation() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grids[row][col] == START) {
                    return Pair.of(row, col);
                }
            }
        }
        return Pair.of(-1, -1);
    }

    @Override
    public Object part1() {
        validateStartPosition();

        Deque<Beam> beamsProcessing = new ArrayDeque<>();
        Set<Beam> visitedBeams = new HashSet<>();
        int maxColumns = cols - 1;
        int maxRows = rows - 1;

        // Add begin beam
        beamsProcessing.add(Beam.of(beginLocation.getLeft(), beginLocation.getRight()));
        visitedBeams.add(beamsProcessing.peek());

        long splits = 0;

        while (!beamsProcessing.isEmpty()) {
            Beam currentBeam = beamsProcessing.poll();
            int currentColumnIndex = currentBeam.getColumn();
            int nextRow = currentBeam.getRow() + 1;

            // Beam exit the manifold
            if (nextRow > maxRows) {
                continue;
            }

            char cell = grids[nextRow][currentColumnIndex];

            if (cell == SPLITTER) {
                splits++;
                // Add right beam
                if (currentColumnIndex < maxColumns - 1) {
                    createNewBeam(nextRow, currentColumnIndex + 1, visitedBeams, beamsProcessing);
                }
                // Add left beam
                if (currentColumnIndex > 0) {
                    createNewBeam(nextRow, currentColumnIndex - 1, visitedBeams, beamsProcessing);
                }
            } else if (cell == EMPTY) {
                createNewBeam(nextRow, currentColumnIndex, visitedBeams, beamsProcessing);
            }
        }

        return splits;
    }

    private void validateStartPosition() {
        if (beginLocation.getLeft() == -1) {
            throw new IllegalStateException("No S found");
        }
    }


    private void createNewBeam(int nextRow, int currentColumn, Set<Beam> visitedBeams, Deque<Beam> beamsProcessing) {
        Beam newBeam = Beam.of(nextRow, currentColumn);
        if (!visitedBeams.contains(newBeam)) {
            beamsProcessing.add(newBeam);
            visitedBeams.add(newBeam);
        }
    }

    @Override
    public Object part2() {
        return dfs(beginLocation.getLeft(), beginLocation.getRight());
    }

    private long dfs(int row, int col) {
        Beam beam = Beam.of(row, col);
        if (memo.containsKey(beam)) {
            return memo.get(beam);
        }

        // Move down one row
        int nextRow = row + 1;
        if (nextRow >= rows) {
            return 1; // Beam exits → 1 timeline
        }

        char nextCell = grids[nextRow][col];
        if (nextCell == SPLITTER) {
            // Split: create TWO timelines (left + right)
            long leftTimelines = 0;
            if (col - 1 >= 0) {
                leftTimelines = dfs(nextRow, col - 1);
            }

            long rightTimelines = 0;
            if (col + 1 < grids[nextRow].length) {
                rightTimelines = dfs(nextRow, col + 1);
            }

            long total = leftTimelines + rightTimelines;
            memo.put(beam, total);
            return total;
        } else if (nextCell == EMPTY) {
            long total = dfs(nextRow, col);
            memo.put(beam, total);
            return total;
        } else {
            memo.put(beam, 0L);
            return 0;
        }
    }
}
