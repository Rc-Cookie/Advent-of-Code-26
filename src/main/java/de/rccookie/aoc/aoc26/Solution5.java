package de.rccookie.aoc.aoc26;

import java.util.Arrays;

import de.rccookie.aoc.aoc26.util.FastSolution;
import de.rccookie.aoc.aoc26.util.IntArrayList;
import de.rccookie.aoc.aoc26.util.IntSet;

public class Solution5 extends FastSolution {

    private static final int OP_APPEND = 1;
    private static final int OP_MULTIPLY = 2;
    private static final int OP_DIVIDE = 3;
    private static final int OP_REPLACE = 4;
    private static final int OP_OCT = 5;
    private static final int OP_BACKSPACE = 6;

    private static final int BOUND = 10000;

    private int[] parseOperations() {
        return Arrays.stream(input.trim().split(" ")).mapToInt(op -> {
            if(op.length() == 3)
                return OP_APPEND | (op.charAt(1) - '0') << 16;
            if(op.charAt(1) == '*')
                return OP_MULTIPLY | (op.charAt(2) - '0') << 16;
            if(op.charAt(1) == '/')
                return OP_DIVIDE | (op.charAt(2) - '0') << 16;
            if(op.indexOf('-') > 0)
                return OP_REPLACE | (op.charAt(1) - '0') << 16 | (op.charAt(4) - '0') << 24;
            if(op.length() == 5)
                return OP_OCT;
            return OP_BACKSPACE;
        }).toArray();
    }

    private int apply(int x, int op) {
        return switch(op & 0xFFFF) {
            case OP_APPEND -> 10 * x + (op >>> 16);
            case OP_MULTIPLY -> x * (op >>> 16);
            case OP_DIVIDE -> x / (op >>> 16);
            case OP_REPLACE -> {
                int src = op >>> 16 & 0xFF, dst = op >>> 24;
                int y = 0;
                int p = 1;
                do {
                    int d = x % 10;
                    y += (d == src ? dst : d) * p;
                    x /= 10;
                    p *= 10;
                } while(x != 0);
                yield y;
            }
            case OP_OCT -> {
                int y = 0;
                int p = 1;
                while(x != 0) {
                    y += (x & 7) * p;
                    x >>>= 3;
                    p *= 10;
                }
                yield y;
            }
            default -> x / 10;
        };
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private long solve(int rounds) {
        int[] ops = parseOperations();

        IntArrayList lastStage = new IntArrayList();
        IntArrayList nextStage = new IntArrayList();
        lastStage.add(0);

        IntSet results = new IntSet(rounds < 5 ? Math.min(BOUND, (int) pow10(rounds)) : BOUND);
        results.set(0);

        for(int i=0; i<rounds && !lastStage.isEmpty(); i++) {
            nextStage.clear();
            for(int x : lastStage) for(int op : ops) {
                int y = apply(x, op);
                if(y < BOUND && !results.getAndSet(y))
                    nextStage.add(y);
            }
            IntArrayList tmp = lastStage;
            lastStage = nextStage;
            nextStage = tmp;
        }

        return results.stream().sum();
    }

    @Override
    public Object task1() {
        return solve(3);
    }

    @Override
    public Object task2() {
        return solve(BOUND);
    }
}
