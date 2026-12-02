package de.rccookie.aoc.aoc26;

import de.rccookie.aoc.aoc26.util.FastSolution;

public class Solution2 extends FastSolution {

    private static final String ORDER = "roygbv";
    private static final int CYCLE_LENGTH = ORDER.length();
    private static final int[] INDICES = new int[128];
    private static final int[][] DISTS = new int[CYCLE_LENGTH + 1][CYCLE_LENGTH + 1];
    static {
        for(int i=0; i<CYCLE_LENGTH; i++)
            INDICES[ORDER.charAt(i)] = i + 1;
        for(int i=0; i<CYCLE_LENGTH; i++) for(int j=0; j<CYCLE_LENGTH; j++) {
            DISTS[i+1][j+1] = i == j ? CYCLE_LENGTH : (j - i + CYCLE_LENGTH) % CYCLE_LENGTH;
        }
    }
    private static final char[] IDEAL_ORDER = (ORDER.charAt(0) + new String(reverse(ORDER.toCharArray()), 0, CYCLE_LENGTH - 1)).toCharArray();

    @Override
    public Object task1() {
        int dist = 0;
        int last = 1;
        for(char c : chars) {
            int index = INDICES[c];
            dist += DISTS[last][index];
            last = index;
        }
        return dist;
    }

    @Override
    public Object task2() {
        int[] counts = new int[128];
        for(char c : chars)
            counts[c]++;

        int dist = 0;
        int offset = 0;
        for(char c : IDEAL_ORDER) {
            int count = counts[c];
            if(count == 0)
                offset++;
            else {
                dist += 6 * count - offset;
                offset = 1;
            }
        }
        return dist;
    }
}
