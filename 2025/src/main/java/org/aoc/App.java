package org.aoc;
import org.aoc.days.Day01;
import org.aoc.days.Day10;
import org.aoc.days.Day02;
import org.aoc.days.Day03;
import org.aoc.days.Day04;
import org.aoc.days.Day05;
import org.aoc.days.Day06;
import org.aoc.days.Day07;
import org.aoc.days.Day08;
import org.aoc.days.Day09;
import org.aoc.days.Day11;

public class App {
    public static void main(String[] args) {
        int day = 11;

        if (args.length > 0) {
            try {
                day = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid day argument, defaulting to 1");
            }
        }

        Day solution = getDay(day);

        if (solution == null) {
            System.out.println("Day " + day + " not implemented yet");
            return;
        }

        Object part1 = solution.part1();
        Object part2 = solution.part2();

        System.out.println("Solution part 1: " + part1);
        System.out.println("Solution part 2: " + part2);
    }

    private static Day getDay(int day) {
        switch (day) {
            case 1:
                return new Day01();
            case 2:
                return new Day02();
            case 3:
                return new Day03();
            case 4:
                return new Day04();
            case 5:
                return new Day05();
            case 6:
                return new Day06();
            case 7:
                return new Day07();
            case 8:
                return new Day08();
            case 9:
                return new Day09();
            case 10:
                return new Day10();
            case 11:
                return new Day11();
            default:
                return null;
        }
    }
}