package org.aoc.days;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.aoc.Day;
import org.aoc.utils.InputReader;

import com.microsoft.z3.*;   // thêm Z3

public class Day10 implements Day {

    static final class Machine {
        final int nLights;
        final int targetMask;
        final int[] buttons;
        final int[] jolts;

        Machine(int nLights, int targetMask, int[] buttons, int[] jolts) {
            this.nLights = nLights;
            this.targetMask = targetMask;
            this.buttons = buttons;
            this.jolts = jolts;
        }
    }

    private final List<Machine> machines;

    public Day10() {
        List<String> lines = InputReader.readLines(10, false);
        this.machines = parseMachines(lines);
    }

    private static List<Machine> parseMachines(List<String> lines) {
        List<Machine> res = new ArrayList<>();
        Pattern buttonPattern = Pattern.compile("\\(([^)]*)\\)");

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            int lb = line.indexOf('[');
            int rb = line.indexOf(']');
            String pattern = line.substring(lb + 1, rb);

            int nLights = pattern.length();
            if (nLights > 30) {
                throw new IllegalArgumentException("nLights > 30, cần đổi sang long/BigInteger");
            }

            int targetMask = 0;
            for (int i = 0; i < nLights; i++) {
                if (pattern.charAt(i) == '#') {
                    targetMask |= (1 << i);
                }
            }

            int braceOpen  = line.indexOf('{');
            int braceClose = line.lastIndexOf('}');
            String between = (braceOpen == -1)
                    ? line.substring(rb + 1)
                    : line.substring(rb + 1, braceOpen);

            Matcher m = buttonPattern.matcher(between);
            List<Integer> btnMasks = new ArrayList<>();
            while (m.find()) {
                String inside = m.group(1).trim();
                if (inside.isEmpty()) continue;
                int mask = 0;
                for (String tok : inside.split(",")) {
                    tok = tok.trim();
                    if (tok.isEmpty()) continue;
                    int idx = Integer.parseInt(tok);
                    mask |= (1 << idx);
                }
                btnMasks.add(mask);
            }
            int[] buttons = btnMasks.stream().mapToInt(Integer::intValue).toArray();

            int[] jolts = new int[0];
            if (braceOpen != -1 && braceClose != -1 && braceClose > braceOpen + 1) {
                String jStr = line.substring(braceOpen + 1, braceClose).trim();
                if (!jStr.isEmpty()) {
                    String[] parts = jStr.split(",");
                    jolts = new int[parts.length];
                    for (int i = 0; i < parts.length; i++) {
                        jolts[i] = Integer.parseInt(parts[i].trim());
                    }
                }
            }

            res.add(new Machine(nLights, targetMask, buttons, jolts));
        }

        return res;
    }

    private int solveLightsBfs(Machine m) {
        int maxState = 1 << m.nLights;
        int[] dist = new int[maxState];
        Arrays.fill(dist, -1);

        int start = 0;
        int goal = m.targetMask;

        ArrayDeque<Integer> q = new ArrayDeque<>();
        dist[start] = 0;
        q.add(start);

        while (!q.isEmpty()) {
            int cur = q.poll();
            if (cur == goal) return dist[cur];
            int nd = dist[cur] + 1;
            for (int mask : m.buttons) {
                int nxt = cur ^ mask;
                if (dist[nxt] == -1) {
                    dist[nxt] = nd;
                    q.add(nxt);
                }
            }
        }
        return -1;
    }

    @Override
    public Object part1() {
        long sum = 0;
        for (Machine m : machines) {
            sum += solveLightsBfs(m);
        }
        return sum;
    }

    @Override
    public Object part2() {
        long total = 0;
        HashMap<String, String> cfg = new HashMap<>();
        cfg.put("model", "true");
        try (Context ctx = new Context(cfg)) {
            for (Machine m : machines) {
                total += solveMachineZ3(ctx, m);
            }
        }
        return total;
    }

    private long solveMachineZ3(Context ctx, Machine m) {
        int numCounters = m.jolts.length;
        int numButtons  = m.buttons.length;

        Optimize opt = ctx.mkOptimize();

        IntExpr[] buttonVars = new IntExpr[numButtons];
        for (int j = 0; j < numButtons; j++) {
            buttonVars[j] = ctx.mkIntConst("button_" + j);
            opt.Add(ctx.mkGe(buttonVars[j], ctx.mkInt(0)));
        }

        @SuppressWarnings("unchecked")
        List<Integer>[] countersToButtons = new List[numCounters];
        for (int i = 0; i < numCounters; i++) {
            countersToButtons[i] = new ArrayList<>();
        }

        for (int b = 0; b < numButtons; b++) {
            int mask = m.buttons[b];
            for (int i = 0; i < numCounters; i++) {
                if (((mask >> i) & 1) != 0) {
                    countersToButtons[i].add(b);
                }
            }
        }

        for (int i = 0; i < numCounters; i++) {
            List<Integer> btns = countersToButtons[i];
            ArithExpr<?> sumExpr;
            if (btns.isEmpty()) {
                sumExpr = ctx.mkInt(0);
            } else {
                IntExpr[] terms = new IntExpr[btns.size()];
                for (int t = 0; t < btns.size(); t++) {
                    terms[t] = buttonVars[btns.get(t)];
                }
                sumExpr = (IntExpr) ctx.mkAdd(terms);
            }
            opt.Add(ctx.mkEq(sumExpr, ctx.mkInt(m.jolts[i])));
        }

        // presses = tổng tất cả buttonVars
        IntExpr presses = ctx.mkIntConst("presses");
        if (numButtons == 0) {
            opt.Add(ctx.mkEq(presses, ctx.mkInt(0)));
        } else {
            ArithExpr<?> total = ctx.mkAdd(buttonVars);
            opt.Add(ctx.mkEq(presses, total));
        }

        opt.MkMinimize(presses);
        Status st = opt.Check();
        if (st != Status.SATISFIABLE && st != Status.UNKNOWN) {
            throw new IllegalStateException("Unsat for machine: " + st);
        }

        Model model = opt.getModel();
        IntNum value = (IntNum) model.evaluate(presses, false);
        return value.getInt();
    }
}
