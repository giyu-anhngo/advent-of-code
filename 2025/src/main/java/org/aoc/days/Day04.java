package org.aoc.days;

import java.util.ArrayList;
import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;

public class Day04 implements Day {
    private static final int[][] DIRECTIONS = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1},  {1, 0},  {1, 1}};

    public final List<String> grid;

    public Day04() {
        this.grid = InputReader.readPaperGrid(4, false);
    }

    @Override
    public Object part1() {
        int count = 0;
        int rows = grid.size();
        int cols = grid.get(0).length();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                char cell = grid.get(i).charAt(j);
                if (cell == '@') {
                    int adjacentRolls = countAdjacentRolls(grid, i, j);
                    if (adjacentRolls < 4) {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    @Override
    public Object part2() {
        return removeAccessibleRolls(grid);
    }

    public static int removeAccessibleRolls(List<String> grid) {
        char[][] grid2D = new char[grid.size()][];

        for (int i = 0; i < grid.size(); i++) {
            grid2D[i] = grid.get(i).toCharArray();
        }

        int totalRemoved = 0;
        int rows = grid2D.length;
        int cols = grid2D[0].length;
        boolean hasRemoved = true;

        while (hasRemoved) {
            hasRemoved = false;
            List<int[]> toRemove = new ArrayList<>();

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (grid2D[i][j] == '@') {
                        int adjacentRolls = countAdjacentRolls2D(grid2D, i, j);
                        if (adjacentRolls < 4) {
                            toRemove.add(new int[]{i, j});
                            hasRemoved = true;
                        }
                    }
                }
            }

            for (int[] pos : toRemove) {
                grid2D[pos[0]][pos[1]] = '.';
                totalRemoved++;
            }
        }

        return totalRemoved;
    }

    private static int countAdjacentRolls2D(char[][] grid, int row, int col) {
        int count = 0;
        int rows = grid.length;
        int cols = grid[0].length;

        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];

            if (newRow >= 0 && newRow < rows &&
                    newCol >= 0 && newCol < cols &&
                    grid[newRow][newCol] == '@') {
                    count++;
                }

        }
        return count;
    }

    private static int countAdjacentRolls(List<String> grid, int row, int col) {
        int count = 0;
        int rows = grid.size();
        int cols = grid.get(0).length();

        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];

            if (newRow >= 0 && newRow < rows &&
                    newCol >= 0 && newCol < cols &&
                    grid.get(newRow).charAt(newCol) == '@') {
                    count++;
            }

        }
        return count;
    }
}
