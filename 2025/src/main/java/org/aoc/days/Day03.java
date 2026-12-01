package org.aoc.days;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.aoc.Day;
import org.aoc.utils.InputReader;

public class Day03 implements Day {
    public final List<String> grid;

    public Day03() {
        this.grid = InputReader.readBatteryBanks(3, false);
    }

    @Override
    public Object part1() {
        return grid.stream()
                .mapToLong(this::findMaxTwoDigits)
                .sum();
    }

    @Override
    public Object part2() {
        long total = 0;
        for (String s: grid) {
            total += findMax12Digits(s);
        }
        return total;
    }

    public int findMaxTwoDigits(String bank) {
        int maxValue = -1;
        for (int i = 0; i < bank.length() - 1; i++) {
            for (int j = i + 1; j < bank.length(); j++) {
                int firstDigit = bank.charAt(i) - '0';
                int secondDigit = bank.charAt(j) - '0';
                int candidate = firstDigit * 10 + secondDigit;

                if (candidate > maxValue) {
                    maxValue = candidate;
                }
            }
        }

        return maxValue;
    }

    public long findMax12Digits(String bank) {
        List<Integer> digits = new ArrayList<>();
        for (char c : bank.toCharArray()) {
            digits.add(c - '0');
        }

        Deque<Integer> stack = new ArrayDeque<>();

        for (int i = 0; i < digits.size(); i++) {
            while (stack.size() + (digits.size() - i - 1) >= 12
                    && !stack.isEmpty() && stack.peekLast() < digits.get(i)) {
                stack.removeLast();
            }
            if (stack.size() < 12) {
                stack.addLast(digits.get(i));
            }
        }

        StringBuilder result = new StringBuilder();
        for (int digit : stack) {
            result.append(digit);
        }

        return Long.parseLong(result.toString());
    }
}
