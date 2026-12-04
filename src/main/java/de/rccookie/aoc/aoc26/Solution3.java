package de.rccookie.aoc.aoc26;

import de.rccookie.aoc.aoc26.util.FastSolution;

public class Solution3 extends FastSolution {

    private long countSquares(boolean rotated) {
        return grid.sum(pos -> {
            if(grid.charAt(pos) != '#')
                return 0;
            int x = pos.x();
            int y = pos.y();
            int count = 0;
            for(int dy=1; dy<grid.height - y; dy++) {
                int xs = rotated ? Math.min(grid.width - x - dy, y + 1) : 1;
                for(int dx=0; dx<xs; dx++) {
                    if(
                        grid.charAt(x+dx, y+dy) == '#' &&
                        grid.charAt(x+dx+dy, y+dy-dx) == '#' &&
                        grid.charAt(x+dy, y-dx) == '#'
                    ) count++;
                }
            }
            return count;
        });
    }

    @Override
    public Object task1() {
        return countSquares(false);
    }

    @Override
    public Object task2() {
        return countSquares(true);
    }
}
