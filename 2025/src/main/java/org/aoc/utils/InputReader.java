package org.aoc.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.aoc.days.Day05;
import org.aoc.days.Day08;
import org.aoc.days.Day09;
import org.apache.commons.lang3.tuple.Pair;

public final class InputReader {
    private InputReader() {}

    public static final Pattern MUL_PATTERN = Pattern.compile("mul\\((\\d+),(\\d+)\\)");

    public static final Pattern DO_DONT_MUL_PATTERN = Pattern.compile("do\\(\\)|don't\\(\\)|mul\\((\\d+),(\\d+)\\)");


    /**
     * Read all lines from input file (classpath resource).
     * Automatically loads from inputs/dayXX.txt or inputs/dayXX_example.txt
     * <p>
     * Example: readLines(1, false) → loads inputs/day01.txt
     * Example: readLines(3, true)  → loads inputs/day03_example.txt
     */
    public static List<String> readLines(int day) {
        return readLines(day, false);
    }

    public static List<String> readLines(int day, boolean example) {
        String path = pathFor(day, example);
        InputStream input = InputReader.class.getClassLoader().getResourceAsStream(path);

        if (input == null) {
            throw new IllegalArgumentException("Input file not found: " + path);
        }

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            List<String> result = new ArrayList<>();
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                result.add(line);
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("Error reading input: " + path, e);
        }
    }

    private static String pathFor(int day, boolean example) {
        return String.format("inputs/day%02d%s.txt", day, example ? "_example" : "");
    }

    /**
     * Read a single row of integers from the first line of input.
     * Handles any delimiter (space, comma, etc.) automatically.
     * <p>
     * Example: "199 200 211" -> [199, 200, 211]
     * Example: "3,4,3,1,2"   -> [3, 4, 3, 1, 2]
     */
    public static List<Integer> readSingleRowInts(int day) {
        return readSingleRowInts(day, false);
    }

    public static List<Integer> readSingleRowInts(int day, boolean example) {
        List<String> lines = readLines(day, example);
        if (lines.isEmpty()) return new ArrayList<>();

        String line = lines.get(0).trim();
        List<Integer> result = new ArrayList<>();

        // Split by any non-digit character sequence (comma, space, etc.)
        // Regex "[^-\\d]+" means "one or more characters that are NOT a digit or minus sign"
        String[] tokens = line.split("[^-\\d]+");

        for (String token : tokens) {
            if (!token.isEmpty()) {
                result.add(Integer.parseInt(token));
            }
        }
        return result;
    }

    /**
     * Read a single column of integers (one number per line).
     * <p>
     * Example:
     * 199
     * 200
     * 208
     * Result: [199, 200, 208]
     */
    public static List<Integer> readSingleColumnInts(int day) {
        return readSingleColumnInts(day, false);
    }

    public static List<Integer> readSingleColumnInts(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<Integer> result = new ArrayList<>();

        for (String line : lines) {
            // Skip empty lines
            if (line != null && !line.trim().isEmpty()) {
                // Extract the first number found on the line
                String[] tokens = line.trim().split("[^-\\d]+");
                for (String token : tokens) {
                    if (!token.isEmpty()) {
                        result.add(Integer.parseInt(token));
                        break; // Take only the first number per line
                    }
                }
            }
        }
        return result;
    }

    /**
     * Read grid as rows: one row per line, numbers separated by any non-digit characters.
     * Handles: spaces, commas, arrows, brackets, etc.
     * <p>
     * Example: "1 2 3"           -> [1, 2, 3]
     * Example: "1,2,3"           -> [1, 2, 3]
     * Example: "[1] [2] [3]"     -> [1, 2, 3]
     * Example: "1 -> 2 -> 3"     -> [1, 2, 3]
     */
    public static List<List<Integer>> readRowsInt(int day) {
        return readRowsInt(day, false);
    }

    public static List<List<Integer>> readRowsInt(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<List<Integer>> grid = new ArrayList<>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            List<Integer> row = new ArrayList<>();
            // Split by any character that is NOT a digit or minus sign
            String[] parts = line.trim().split("[^-\\d]+");

            for (String p : parts) {
                if (!p.isEmpty()) {
                    row.add(Integer.parseInt(p));
                }
            }

            grid.add(row);
        }

        return grid;
    }

    /**
     * Read grid as columns: transpose rows to return columns (top → bottom).
     * Handles: spaces, commas, arrows, brackets, etc.
     *
     * Example:
     * 1 2 3
     * 4 5 6
     * Result: [[1,4], [2,5], [3,6]]
     *
     * Example:
     * 1,2,3
     * 4,5,6
     * Result: [[1,4], [2,5], [3,6]]
     */
    public static List<List<String>> readColumnsString(int day) {
        return readColumnsString(day, false);
    }

    public static List<List<String>> readColumnsString(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<List<String>> cols = new ArrayList<>();

        if (lines.isEmpty()) {
            return cols;
        }

        List<List<String>> rows = new ArrayList<>();
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            List<String> row = new ArrayList<>();
            String[] parts = line.trim().split("[^0-9+\\-*/]+");

            for (String p : parts) {
                if (!p.isEmpty()) {
                    row.add(p);
                }
            }

            rows.add(row);
        }

        if (rows.isEmpty()) {
            return cols;
        }

        int colCount = rows.get(0).size();

        // Initialize column lists
        for (int c = 0; c < colCount; c++) {
            cols.add(new ArrayList<>());
        }

        // Fill columns from rows
        for (List<String> row : rows) {
            for (int c = 0; c < colCount; c++) {
                cols.get(c).add(row.get(c));
            }
        }

        return cols;
    }

    /**
     * Read entire input file as a single string (preserving newlines).
     *
     * Example Input:
     * line1
     * line2
     * Result: "line1\nline2\n"
     */
    public static String readAsString(int day) {
        return readAsString(day, false);
    }

    public static String readAsString(int day, boolean example) {
        StringBuilder sb = new StringBuilder();
        for (String line : readLines(day, example)) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    /**
     * Extract pairs of integers matching regex pattern (exactly 2 capture groups).
     *
     * Example Input: xmul(2,4)%&mul[3,7]!@^do_not_mul(5,5)
     * Pattern: "mul\\((\\d+),(\\d+)\\)"
     * Result: [[2,4], [5,5]]
     */
    public static List<List<Integer>> readPairsByPattern(int day, Pattern pattern) {
        return readPairsByPattern(day, false, pattern);
    }

    public static List<List<Integer>> readPairsByPattern(int day, boolean example, Pattern pattern) {
        String text = readAsString(day, example);
        List<List<Integer>> result = new ArrayList<>();
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            result.add(getInput(m));
        }
        return result;
    }

    /**
     * Extract pairs with state control: doToken enables, dontToken disables extraction.
     *
     * Example Input: do() mul(1,2) don't() mul(3,4) do() mul(5,6)
     * Pattern: "do\\(\\)|don't\\(\\)|mul\\((\\d+),(\\d+)\\)"
     * Result: [[1,2], [5,6]]  (mul(3,4) skipped - disabled state)
     */
    public static List<List<Integer>> readPairsByPatternWithIgnoreToken(int day, Pattern pattern, String doToken, String dontToken) {
        return readPairsByPatternWithIgnoreToken(day, false, pattern, doToken, dontToken);
    }

    public static List<List<Integer>> readPairsByPatternWithIgnoreToken(int day, boolean example, Pattern pattern, String doToken, String dontToken) {
        String text = readAsString(day, example);
        List<List<Integer>> result = new ArrayList<>();
        Matcher m = pattern.matcher(text);
        boolean enabled = true;

        while (m.find()) {
            String token = m.group(0);
            if (doToken.equals(token)) {
                enabled = true;
            } else if (dontToken.equals(token)) {
                enabled = false;
            } else if (enabled) {
                result.add(getInput(m));
            }
        }
        return result;
    }

    private static List<Integer> getInput(Matcher m) {
        int a = Integer.parseInt(m.group(1));
        int b = Integer.parseInt(m.group(2));
        List<Integer> pair = new ArrayList<>(2);
        pair.add(a);
        pair.add(b);
        return pair;
    }

    /**
     * Read grid as List<List<Character>>: one row per line, each character is a cell.
     * Example:
     * ..##.......
     * #...#...#..
     * .#....#..#.
     * Result: [['.','.','.','#',...], ['#','.','.','.',...], ...]
     * <p>
     */
    public static List<List<Character>> readGridAsChars(int day) {
        return readGridAsChars(day, false);
    }

    public static List<List<Character>> readGridAsChars(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<List<Character>> grid = new ArrayList<>();

        for (String line : lines) {
            if (line == null || line.isEmpty()) {
                continue;
            }

            List<Character> row = new ArrayList<>();
            for (char c : line.toCharArray()) {
                row.add(c);
            }
            grid.add(row);
        }

        return grid;
    }

    /**
     * Read grid as char[][]: one row per line, each character is a cell.
     * Faster than List<List<Character>> for grid iteration.
     *
     * Example:
     * ..##.......
     * #...#...#..
     * .#....#..#.
     * Result: char[][] with [11][3] dimensions
     */

    public static char[][] readGridAsChars02(int day) {
        return readGridAsChars02(day, false);
    }

    public static char[][] readGridAsChars02(int day, boolean example) {
        List<String> lines = readLines(day, example);

        if (lines.isEmpty()) {
            return new char[0][0];
        }

        // Remove empty lines
        List<String> nonEmptyLines = new ArrayList<>();
        for (String line : lines) {
            if (line != null && !line.isEmpty()) {
                nonEmptyLines.add(line);
            }
        }

        if (nonEmptyLines.isEmpty()) {
            return new char[0][0];
        }

        int rows = nonEmptyLines.size();
        int cols = nonEmptyLines.get(0).length();
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            String line = nonEmptyLines.get(r);
            for (int c = 0; c < cols; c++) {
                grid[r][c] = line.charAt(c);
            }
        }

        return grid;
    }

    /**
     * Read grid as integers (each character = one digit).
     * Used for heightmaps, pixel grids, etc.
     *
     * Example:
     * 034565433
     * 125674344
     * 545981265
     * Result: [[0,3,4,5,6,5,4,3,3], [1,2,5,6,7,4,3,4,4], [5,4,5,9,8,1,2,6,5]]
     */
    public static List<List<Integer>> readGridAsInts(int day) {
        return readGridAsInts(day, false);
    }

    public static List<List<Integer>> readGridAsInts(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<List<Integer>> grid = new ArrayList<>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            List<Integer> row = new ArrayList<>();
            for (char c : line.trim().toCharArray()) {
                // Convert character '0'-'9' to integer 0-9
                if (Character.isDigit(c)) {
                    row.add(c - '0');
                }
            }
            grid.add(row);
        }

        return grid;
    }

    /**
     * Read graph as edges (pairs of strings separated by a delimiter).
     * Used for network/graph problems like Day 23.
     *
     * Example:
     * ey-qp
     * jc-kl
     * sh-re
     * Result: [["ey","qp"], ["jc","kl"], ["sh","re"]]
     */
    public static List<List<String>> readEdgesAsStrings(int day, boolean example, String delimiter) {
        List<String> lines = readLines(day, example);
        List<List<String>> edges = new ArrayList<>();

        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.trim().split(Pattern.quote(delimiter));
            if (parts.length == 2) {
                edges.add(Arrays.asList(parts[0].trim(), parts[1].trim()));
            }
        }

        return edges;
    }

    public static List<List<String>> readEdgesAsStrings(int day, String delimiter) {
        return readEdgesAsStrings(day, false, delimiter);
    }

    /**
     * Build an adjacency list from edge list.
     * Useful for graph traversal (BFS, DFS).
     *
     * Example Input:
     * ey-qp
     * jc-kl
     * sh-re
     *
     * Result (undirected):
     * {
     *   "ey" -> ["qp"],
     *   "qp" -> ["ey"],
     *   "jc" -> ["kl"],
     *   "kl" -> ["jc"],
     *   ...
     * }
     */
    public static Map<String, List<String>> buildAdjacencyList(int day, boolean example, String delimiter, boolean directed) {
        List<List<String>> edges = readEdgesAsStrings(day, example, delimiter);
        Map<String, List<String>> graph = new HashMap<>();

        for (List<String> edge : edges) {
            String from = edge.get(0);
            String to = edge.get(1);

            // Add forward edge
            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);

            // Add backward edge (if undirected)
            if (!directed) {
                graph.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            }
        }

        return graph;
    }

    public static Map<String, List<String>> buildAdjacencyList(int day, String delimiter, boolean directed) {
        return buildAdjacencyList(day, false, delimiter, directed);
    }

    /**
     * Build an undirected adjacency list (convenience method).
     * Most graph problems are undirected.
     */
    public static Map<String, List<String>> buildGraphUndirected(int day, String delimiter) {
        return buildAdjacencyList(day, false, delimiter, false);
    }

    /**
     * Build a directed adjacency list (convenience method).
     */
    public static Map<String, List<String>> buildGraphDirected(int day, String delimiter) {
        return buildAdjacencyList(day, false, delimiter, true);
    }

    /**
     * Read edge list as pairs and return as Set<Set<String>> for unordered pairs.
     * Useful when you don't care about direction and want to avoid duplicates.
     *
     * Example:
     * ey-qp
     * jc-kl
     * Result: [{ey,qp}, {jc,kl}]
     */
    public static Set<Set<String>> readEdgesAsUnorderedPairs(int day, boolean example, String delimiter) {
        List<List<String>> edges = readEdgesAsStrings(day, example, delimiter);
        Set<Set<String>> pairs = new HashSet<>();

        for (List<String> edge : edges) {
            pairs.add(new HashSet<>(edge));
        }

        return pairs;
    }

    public static Set<Set<String>> readEdgesAsUnorderedPairs(int day, String delimiter) {
        return readEdgesAsUnorderedPairs(day, false, delimiter);
    }

    /**
     * Read input as blocks of text separated by empty lines.
     * Useful for "Passport" style problems.
     */
    public static List<String> readBlocks(int day, boolean example) {
        String raw = readAsString(day, example);
        // Split by double newline (handles Windows \r\n or Unix \n)
        String[] blocks = raw.trim().split("\\R{2,}");
        return Arrays.asList(blocks);
    }

    public static List<String> readBlocks(int day) {
        return readBlocks(day, false);
    }

    public static List<Pair<Character, Integer>> readRotationInstructions(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<Pair<Character, Integer>> instructions = new ArrayList<>();
        for (String line : lines) {
            if (line != null && !line.trim().isEmpty()) {
                char dir = line.charAt(0);
                int amount = Integer.parseInt(line.substring(1).trim());
                instructions.add(Pair.of(dir, amount));
            }
        }
        return instructions;
    }

    public static List<long[]> readInputID(int day, boolean example) {
        List<String> lines = InputReader.readLines(day, example);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Input file is empty");
        }

        String inputLine = lines.get(0);
        List<long[]> ranges = new ArrayList<>();
        String[] parts = inputLine.trim().split(",");
        for (String part : parts) {
            String[] bounds = part.split("-");
            long start = Long.parseLong(bounds[0]);
            long end = Long.parseLong(bounds[1]);
            ranges.add(new long[]{start, end});
        }
        return ranges;
    }

    public static List<String> readBatteryBanks(int day, boolean example) {
        List<String> lines = InputReader.readLines(day, example);
        return lines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
    }

    public static List<String> readPaperGrid(int day, boolean example) {
        List<String> lines = InputReader.readLines(day, example);
        return lines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
    }

    public static List<List<String>> readColumnsStringReversed(int day, boolean example) {
        List<String> lines = readLines(day, example);
        List<List<String>> cols = new ArrayList<>();

        if (lines.isEmpty()) {
            return cols;
        }

        List<List<String>> rows = new ArrayList<>();
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }

            List<String> row = new ArrayList<>();
            String[] parts = line.trim().split("[^0-9+\\-*/]+");

            for (String p : parts) {
                if (!p.isEmpty()) {
                    row.add(p);
                }
            }

            rows.add(row);
        }

        if (rows.isEmpty()) {
            return cols;
        }

        int colCount = rows.get(0).size();

        // Initialize column lists
        for (int c = 0; c < colCount; c++) {
            cols.add(new ArrayList<>());
        }

        // Fill columns from rows
        for (List<String> row : rows) {
            for (int c = 0; c < colCount; c++) {
                cols.get(c).add(row.get(c));
            }
        }

        return cols;
    }

    public static char[][] readGrid(int day, boolean example) {
        List<String> lines = readLines(day, example);
        int rows = lines.size();
        int cols = lines.get(0).length();

        char[][] grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            grid[r] = lines.get(r).toCharArray();
        }
        return grid;
    }

    public static List<Day08.Point3D> readPoint3Ds(int day, boolean example) {
        return InputReader.readLines(day, example)
                .stream()
                .map(InputReader::parsePoint3D)
                .collect(Collectors.toList());
    }

    private static Day08.Point3D parsePoint3D(String line) {
        String[] coords = line.trim().split(",");
        return new Day08.Point3D(Integer.parseInt(coords[0]), Integer.parseInt(coords[1]), Integer.parseInt(coords[2]));
    }

    public static List<Day09.Point> readPoint2Ds(int day, boolean isExample) {
        return InputReader.readLines(day, isExample).stream()
                .map(InputReader::parsePoint2D)
                .collect(java.util.stream.Collectors.toList());
    }

    private static Day09.Point parsePoint2D(String line) {
        String[] parts = line.trim().split(",");
        int x = Integer.parseInt(parts[0].trim());
        int y = Integer.parseInt(parts[1].trim());
        return new Day09.Point(x, y);
    }

    public static Map<String, List<String>> readGraph(int day, boolean example) {
        List<String> lines = readLines(day, example);
        Map<String, List<String>> graph = new HashMap<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(":");
            String from = parts[0].trim();
            List<String> tos = new ArrayList<>();

            if (parts.length > 1) {
                String right = parts[1].trim();
                if (!right.isEmpty()) {
                    String[] targets = right.split("\\s+");
                    for (String t : targets) {
                        tos.add(t.trim());
                    }
                }
            }

            graph.put(from, tos);
        }

        return graph;
    }

    public static Day05.Database readDatabase(int day, boolean example) {
        List<String> lines = InputReader.readLines(day, example);
        List<Day05.Range> ranges = new ArrayList<>();
        List<Long> ids = new ArrayList<>();

        boolean readingRanges = true;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) {
                readingRanges = false;
                continue;
            }

            if (readingRanges) {
                String[] parts = line.split("-");
                long a = Long.parseLong(parts[0]);
                long b = Long.parseLong(parts[1]);
                ranges.add(new Day05.Range(a, b));
            } else {
                ids.add(Long.parseLong(line));
            }
        }

        return new Day05.Database(ranges, ids);
    }
}
