package org.aoc.common;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generic input readers. Files are classpath resources of the year module:
 * <ul>
 *   <li>{@code inputs/day01_input.txt} - the real input ({@code example = false})</li>
 *   <li>{@code inputs/day01_example.txt} - the example from the puzzle text ({@code example = true})</li>
 *   <li>any other suffix, e.g. {@code inputs/day01_example2.txt} via {@link #readLines(int, String)}</li>
 * </ul>
 * The puzzle text itself sits next to them as {@code day01_part01.txt} and {@code day01_part02.txt};
 * the code never reads those.
 * Puzzle-specific parsing belongs in the DayNN class, not here.
 */
public final class InputReader {

    public static final String INPUT = "_input";
    public static final String EXAMPLE = "_example";

    private static final Pattern NUMBER = Pattern.compile("-?\\d+");

    private InputReader() {
    }

    public static String path(int day, String suffix) {
        return String.format("inputs/day%02d%s.txt", day, suffix);
    }

    public static boolean exists(int day, String suffix) {
        return InputReader.class.getClassLoader().getResource(path(day, suffix)) != null;
    }

    /** The whole file, with trailing line breaks removed. */
    public static String readAsString(int day, String suffix) {
        String path = path(day, suffix);
        try (InputStream in = InputReader.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new InputNotFoundException(path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r", "").stripTrailing();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    public static String readAsString(int day, boolean example) {
        return readAsString(day, suffix(example));
    }

    public static List<String> readLines(int day, String suffix) {
        return readAsString(day, suffix).lines().toList();
    }

    public static List<String> readLines(int day, boolean example) {
        return readLines(day, suffix(example));
    }

    /** Groups of lines separated by blank lines. */
    public static List<List<String>> readBlocks(int day, boolean example) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : readLines(day, example)) {
            if (line.isBlank()) {
                if (!current.isEmpty()) {
                    blocks.add(current);
                    current = new ArrayList<>();
                }
            } else {
                current.add(line);
            }
        }
        if (!current.isEmpty()) {
            blocks.add(current);
        }
        return blocks;
    }

    /** {@code grid[row][col]}. */
    public static char[][] readGrid(int day, boolean example) {
        return readLines(day, example).stream().map(String::toCharArray).toArray(char[][]::new);
    }

    /** A grid of single digits, e.g. {@code "123"} becomes {@code {1, 2, 3}}. */
    public static int[][] readDigitGrid(int day, boolean example) {
        return readLines(day, example).stream()
                .map(line -> line.chars().map(c -> c - '0').toArray())
                .toArray(int[][]::new);
    }

    /** Every integer of every line, whatever the separators: {@code "p=-3,4 v=10"} becomes {@code {-3, 4, 10}}. */
    public static List<long[]> readNumbers(int day, boolean example) {
        return readLines(day, example).stream().map(InputReader::numbers).toList();
    }

    /** Every integer in a string, whatever the separators. */
    public static long[] numbers(String text) {
        Matcher m = NUMBER.matcher(text);
        List<Long> found = new ArrayList<>();
        while (m.find()) {
            found.add(Long.parseLong(m.group()));
        }
        return found.stream().mapToLong(Long::longValue).toArray();
    }

    private static String suffix(boolean example) {
        return example ? EXAMPLE : INPUT;
    }
}
