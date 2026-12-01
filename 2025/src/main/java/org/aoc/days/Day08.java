package org.aoc.days;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.aoc.Day;
import org.aoc.utils.InputReader;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Value;

public class Day08 implements Day {
    private static final int TOP_K = 1000;

    @Value
    @AllArgsConstructor
    @Getter
    public static class Point3D {
        int x;
        int y;
        int z;
    }

    @Value
    @AllArgsConstructor
    @Getter
    public static class Edge {
        int a;
        int b;
        double distance;
    }

    static class UnionFind {
        private final int[] parent;
        private final int[] rank;
        private final int[] size;
        private int components;

        UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            components = n;

            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int value) {
            if (parent[value] != value) {
                parent[value] = find(parent[value]);  // Path compression
            }
            return parent[value];
        }

        void union(int x, int y) {
            int px = find(x);
            int py = find(y);

            if (px == py) {
                return;
            }

            // Union by rank
            if (rank[px] < rank[py]) {
                parent[px] = py;
                size[py] += size[px];
            } else {
                parent[py] = px;
                size[px] += size[py];
                if (rank[px] == rank[py]) rank[px]++;
            }

            components--;
        }

        List<Integer> getComponentSizes() {
            Set<Integer> roots = new HashSet<>();
            for (int i = 0; i < parent.length; i++) {
                roots.add(find(i));
            }
            return roots.stream().map(root -> size[root]).collect(Collectors.toList());
        }

        int getComponentCount() {
            return components;
        }
    }

    private final List<Point3D> points;

    public Day08() {
        this.points = InputReader.readPoint3Ds(8, true);
    }

    @Override
    public Object part1() {
        List<Edge> allEdges = generateAllEdges();
        allEdges.sort(Comparator.comparingDouble(Edge::getDistance));

        UnionFind uf = new UnionFind(points.size());

        for (int i = 0; i < Math.min(TOP_K, allEdges.size()); i++) {
            Edge edge = allEdges.get(i);
            uf.union(edge.getA(), edge.getB());
        }

        List<Integer> sizes = uf.getComponentSizes();
        sizes.sort(Collections.reverseOrder());

        return (long) sizes.get(0) * sizes.get(1) * sizes.get(2);
    }

    @Override
    public Object part2() {
        List<Edge> allEdges = generateAllEdges();
        allEdges.sort(Comparator.comparingDouble(Edge::getDistance));

        UnionFind uf = new UnionFind(points.size());

        for (Edge edge: allEdges) {
            uf.union(edge.getA(), edge.getB());
            if (uf.getComponentCount() == 1) {
                Point3D p1 = points.get(edge.a);
                Point3D p2 = points.get(edge.b);
                return (long) p1.x * p2.x;
            }
        }

        return null;
    }

    private List<Edge> generateAllEdges() {
        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                double dist = distance(points.get(i), points.get(j));
                edges.add(new Edge(i, j, dist));
            }
        }
        return edges;
    }

    // Euclidean distance 3D
    private double distance(Point3D p1, Point3D p2) {
        double dx = p1.getX() - p2.getX();
        double dy = p1.getY() - p2.getY();
        double dz = p1.getZ() - p2.getZ();
        return Math.sqrt(dx*dx + dy*dy + dz*dz);
    }
}
