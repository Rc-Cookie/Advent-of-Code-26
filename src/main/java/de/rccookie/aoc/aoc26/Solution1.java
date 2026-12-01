package de.rccookie.aoc.aoc26;

import de.rccookie.aoc.aoc26.util.FastSolution;
import de.rccookie.math.Mathf;

public class Solution1 extends FastSolution {

    private long solve(int sign) {
        int[] counts = new int[1000];
        for(int x : parseInts(input))
            counts[x] += sign;
        for(int i=0; i<counts.length; i++)
            if(counts[i] == 0)
                counts[i] = Integer.MIN_VALUE;

        long product = 1;
        for(int i=0; i<3; i++) {
            int x = Mathf.maxIndex(counts);
            product *= x;
            counts[x] = Integer.MIN_VALUE;
        }
        return product;
    }

    @Override
    public Object task1() {
        return solve(1);
    }

    @Override
    public Object task2() {
        return solve(-1);
    }
}
