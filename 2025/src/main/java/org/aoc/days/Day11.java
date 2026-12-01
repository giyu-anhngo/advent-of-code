package org.aoc.days;

import static org.aoc.utils.InputReader.readGraph;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.aoc.Day;

import lombok.EqualsAndHashCode;

public class Day11 implements Day {
    private final Map<String, List<String>> graph;

    public Day11() {
        this.graph = readGraph(11, false);
    }

    @Override
    public Object part1() {
        return countPaths(graph, "you", "out");
    }

    @Override
    public Object part2() {
        return countPathsThroughDacAndFft(graph, "svr", "out", "dac", "fft");
    }

    @EqualsAndHashCode
    private static class StateKey {
        final String node;
        final boolean hasDac;
        final boolean hasFft;

        StateKey(String node, boolean hasDac, boolean hasFft) {
            this.node = node;
            this.hasDac = hasDac;
            this.hasFft = hasFft;
        }
    }

    public static long countPathsThroughDacAndFft(Map<String, List<String>> graph, String start, String end, String dac, String fft) {
        Map<StateKey, Long> memo = new HashMap<>();
        return dfsCountWithConstraints(start, end, dac, fft, false, false, graph, memo, new HashSet<>());
    }

    private static long dfsCountWithConstraints(String node,
                                                String end,
                                                String dac,
                                                String fft,
                                                boolean hasDac,
                                                boolean hasFft,
                                                Map<String, List<String>> graph,
                                                Map<StateKey, Long> memo,
                                                Set<String> visiting) {
        if (node.equals(dac)) hasDac = true;
        if (node.equals(fft)) hasFft = true;

        if (node.equals(end)) {
            return (hasDac && hasFft) ? 1L : 0L;
        }

        StateKey key = new StateKey(node, hasDac, hasFft);
        if (memo.containsKey(key)) {
            return memo.get(key);
        }

        if (!visiting.add(node)) {
            return 0L;
        }

        long ways = 0L;
        List<String> neighbors = graph.getOrDefault(node, Collections.emptyList());
        for (String next : neighbors) {
            ways += dfsCountWithConstraints(next, end, dac, fft,
                    hasDac, hasFft,
                    graph, memo, visiting);
        }

        visiting.remove(node);
        memo.put(key, ways);
        return ways;
    }

    public static long countPaths(Map<String, List<String>> graph, String start, String end) {
        Map<String, Long> memo = new HashMap<>();
        return dfsCount(start, end, graph, memo, new HashSet<>());
    }

    private static long dfsCount(String node, String end,
                                 Map<String, List<String>> graph,
                                 Map<String, Long> memo,
                                 Set<String> visiting) {

        if (node.equals(end)) return 1L;
        if (memo.containsKey(node)) return memo.get(node);

        if (!visiting.add(node)) return 0L;

        long ways = 0L;
        List<String> neighbors = graph.getOrDefault(node, Collections.emptyList());
        for (String next : neighbors) {
            ways += dfsCount(next, end, graph, memo, visiting);
        }

        visiting.remove(node);
        memo.put(node, ways);
        return ways;
    }
}
