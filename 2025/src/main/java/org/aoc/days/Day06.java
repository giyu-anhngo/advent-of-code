package org.aoc.days;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;

public class Day06 implements Day {

    public final List<List<String>> worksheets;
    public final List<String> inputs;
    public final List<String> operations;

    public Day06() {
        this.worksheets = InputReader.readColumnsString(6, false);
        this.inputs = InputReader.readLines(6, false);
        this.operations = getOperations();
    }

    @Override
    public Object part1() {
        return calculateWorksheets(worksheets);
    }

    @Override
    public Object part2() {
        char[][] gridInputs = convertToGrid(inputs);
        List<List<String>> newInputs = convertToReversedNumber(gridInputs);
        return calculateWorksheets(newInputs);
    }

    private List<String> getOperations() {
        List<String> tempOperations = new ArrayList<>();
        int operationIndex = worksheets.get(0).size() - 1;

        for (List<String> worksheet: worksheets) {
            tempOperations.add(worksheet.get(operationIndex));
            worksheet.remove(operationIndex);
        }

        return tempOperations;
    }

    private long calculateWorksheets(List<List<String>> worksheets) {
        long total = 0;
        for (int i = 0; i < worksheets.size(); i++) {
            List<String> workSheetRow = worksheets.get(i);
            boolean isMultiply = operations.get(i).equals("*");
            long product = 1;
            long sum = 0;

            for (String string : workSheetRow) {
                int number = Integer.parseInt(string);

                if (isMultiply) {
                    product *= number;
                    continue;
                }

                sum += number;
            }

            if (isMultiply) {
                total += product;
                continue;
            }

            total += sum;
        }

        return total;
    }

    private char[][] convertToGrid(List<String> lines) {
        if (lines.isEmpty()) {
            return new char[0][0];
        }

        int maxWidth = lines.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        // Ignore operations line
        char[][] grid = new char[lines.size() - 1][maxWidth];
        for (int r = 0; r < lines.size() - 1; r++) {
            String line = lines.get(r);
            for (int c = 0; c < maxWidth; c++) {
                grid[r][c] = c < line.length()
                        ? line.charAt(c)
                        : ' ';
            }
        }
        return grid;
    }

    private List<List<String>> convertToReversedNumber(char[][] grid) {
        int cols = grid[0].length;
        int c = cols - 1;

        List<int[]> validBlocks = findValidBlocks(grid, c);
        Collections.reverse(validBlocks);
        List<List<String>> result = new ArrayList<>();

        for (int[] block : validBlocks) {
            List<String> blockTokens = new ArrayList<>();
            for (int cc = block[1]; cc >= block[0]; cc--) {
                StringBuilder number = new StringBuilder();
                for (char[] chars : grid) {
                    char ch = chars[cc];
                    if (Character.isDigit(ch)) {
                        number.append(ch);
                    }
                }
                if (number.length() > 0) {
                    blockTokens.add(number.toString());
                }
            }

            result.add(blockTokens);
        }

        return result;
    }

    private List<int[]> findValidBlocks(char[][] grid, int c) {
        List<int[]> validBlocks = new ArrayList<>();

        while (c >= 0) {
            while (c >= 0 && isColumnAllSpace(grid, c)) {
                c--;
            }

            if (c < 0) {
                break;
            }

            int endCol = c;

            while (c >= 0 && !isColumnAllSpace(grid, c)) {
                c--;
            }

            int startCol = c + 1;

            validBlocks.add(new int[]{startCol, endCol});
        }

        return validBlocks;
    }

    private boolean isColumnAllSpace(char[][] grid, int col) {
        for (char[] chars : grid) {
            if (chars[col] != ' ') {
                return false;
            }
        }
        return true;
    }
}
