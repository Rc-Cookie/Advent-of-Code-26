package de.rccookie.aoc.aoc26;

import de.rccookie.aoc.aoc26.util.FastSolution;
import de.rccookie.math.Mathf;

public class Solution8 extends FastSolution {
    @Override
    public Object task1() {
        return getPassword(0);
    }

    @Override
    public Object task2() {
        return getPassword(100000000000000L);
    }

    private String getPassword(long offset) {
        int seedLen = input.indexOf('\n') - 6;
        int[] params = parseInts(input);
        char[] pwd = new char[params[1]];
        for(int i=0; i<params[1]; i++)
            pwd[i] = getChar(seedLen, params[0] + i - 1 + offset);
        return new String(pwd);
    }

    private char getChar(int seedLen, long i) {
        while(i >= seedLen) {
            long sector = Mathf.ceilL(0.5 * (Math.sqrt(1 + 8 * (i - seedLen + 1)) - 1));
            i = (sector - 1) * sector / 2 + seedLen + 2 * sector - i - 2;
        }
        return input.charAt((int) i + 6);
    }
}
