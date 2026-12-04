package de.rccookie.aoc.aoc26;

import de.rccookie.aoc.aoc26.util.FastSolution;

public class Solution4 extends FastSolution {

    @Override
    public Object task1() {
        return sum(this::repeatingPrefixLength);
    }

    @Override
    public Object task2() {
        return repeatingPrefixLength(input.replace("\n", ""));
    }

    private int repeatingPrefixLength(String code) {
        char[] chars = code.toCharArray();
        char[] prefix = new char[chars.length / 2];
        outer: for(int k=1; k<chars.length; k++) {
            System.arraycopy(chars, 0, prefix, 0, Math.min(k, prefix.length));
            for(int i=k; i<chars.length; i++) {
                int j = i % k;
                char expected = prefix[j];
                char actual = chars[i];
                if(expected == '?')
                    prefix[j] = actual;
                else if(expected != actual && actual != '?')
                    continue outer;
            }
            return k;
        }
        return chars.length;
    }
}
