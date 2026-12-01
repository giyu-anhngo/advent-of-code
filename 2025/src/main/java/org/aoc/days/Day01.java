package org.aoc.days;

import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;
import org.apache.commons.lang3.tuple.Pair;

public class Day01 implements Day {
    private final List<Pair<Character, Integer>> grid;

    public Day01() {
        this.grid = InputReader.readRotationInstructions(1, false);
    }

    @Override
    public Object part1() {
        int result = 0;
        int current = 50;

        for (Pair<Character, Integer> pair: grid) {
            Character c = pair.getLeft();
            Integer target = pair.getRight();

            if (c.equals('L')) {
                current = (current - target) % 100;
                if (current < 0) {
                    current += 100;
                }
            } else if (c.equals('R')) {
                current = (current + target) % 100;
            }

            if (current == 0) {
                result++;
            }
        }

        return result;
    }

    @Override
    public Object part2() {
        int result = 0;
        int current = 50;

        for (Pair<Character, Integer> pair: grid) {
            Character dir = pair.getLeft();
            Integer steps = pair.getRight();
            int delta = (dir == 'R') ? 1 : -1;

            for (int i = 0; i < steps; i++) {
                current += delta;

                if (current == 100) {
                    current = 0;
                }
                else if (current == -1) {
                    current = 99;
                }

                if (current == 0) {
                    result++;
                }
            }
        }

        return result;
    }
}
