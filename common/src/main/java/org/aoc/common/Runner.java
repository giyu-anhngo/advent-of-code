package org.aoc.common;

import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

/**
 * Finds {@code org.aoc.y<year>.days.DayNN} by name and prints both parts with their timings.
 * Adding a day means adding one class; nothing else needs to change.
 */
public final class Runner {

    private static final int LAST_DAY = 25;

    private Runner() {
    }

    /**
     * @param year the puzzle year; selects the package {@code org.aoc.y<year>.days}
     * @param args optional day number; without it, the highest implemented day runs
     */
    public static void run(int year, String[] args) {
        Optional<Integer> day = args.length > 0 ? parseDay(args[0]) : latestDay(year);
        if (day.isEmpty()) {
            System.out.println(args.length > 0
                    ? "Invalid day argument: " + args[0]
                    : "No day implemented yet for " + year);
            return;
        }

        Optional<Class<?>> dayClass = findDayClass(year, day.get());
        if (dayClass.isEmpty()) {
            System.out.printf("Day %d of %d is not implemented yet (%s)%n",
                    day.get(), year, className(year, day.get()));
            return;
        }

        Day solution;
        try {
            solution = instantiate(dayClass.get());
        } catch (InputNotFoundException e) {
            System.out.printf("%s%nDownload it from https://adventofcode.com/%d/day/%d/input%n",
                    e.getMessage(), year, day.get());
            return;
        }

        System.out.printf("Advent of Code %d - Day %d%n", year, day.get());
        timed("Part 1", solution::part1);
        timed("Part 2", solution::part2);
    }

    static String className(int year, int day) {
        return String.format("org.aoc.y%d.days.Day%02d", year, day);
    }

    static Optional<Class<?>> findDayClass(int year, int day) {
        try {
            return Optional.of(Class.forName(className(year, day)));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    static Optional<Integer> latestDay(int year) {
        for (int day = LAST_DAY; day >= 1; day--) {
            if (findDayClass(year, day).isPresent()) {
                return Optional.of(day);
            }
        }
        return Optional.empty();
    }

    private static Optional<Integer> parseDay(String arg) {
        try {
            int day = Integer.parseInt(arg.trim());
            return day >= 1 && day <= LAST_DAY ? Optional.of(day) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Day instantiate(Class<?> dayClass) {
        try {
            return (Day) dayClass.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw new IllegalStateException("Cannot create " + dayClass.getName(), e.getCause());
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new IllegalStateException(
                    dayClass.getName() + " must implement Day and have a public no-arg constructor", e);
        }
    }

    private static void timed(String label, java.util.function.Supplier<Object> part) {
        long start = System.nanoTime();
        Object answer = part.get();
        long micros = (System.nanoTime() - start) / 1_000;
        System.out.printf("%s: %s  (%.1f ms)%n", label, answer, micros / 1_000.0);
    }
}
