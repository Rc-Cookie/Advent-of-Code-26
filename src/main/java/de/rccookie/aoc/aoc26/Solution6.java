package de.rccookie.aoc.aoc26;

import java.util.NoSuchElementException;

import de.rccookie.aoc.aoc26.util.FastSolution;
import de.rccookie.aoc.aoc26.util.IntSet;
import de.rccookie.aoc.aoc26.util.LongAsList;
import de.rccookie.math.Mathf;
import de.rccookie.math.int4;

public class Solution6 extends FastSolution {

    private static final LongAsList LIST = new LongAsList(4);
    private static final int MAX = 2026;
    private static final int TARGET = 2026;
    private static final int EXAMPLE_TARGET = 7;

    private static final int[][] TRANSFORMATIONS2 = {
        {  1,  0,  0,  1 },
        {  0, -1,  1,  0 },
        { -1,  0,  0, -1 },
        {  0,  1, -1,  0 },
        {  0,  1,  1,  0 },
        { -1,  0,  0,  1 },
        {  0, -1, -1,  0 },
        {  1,  0,  0, -1 },
    };
    private static final int X1 = 47, Y1 = 30;
    private static final int X2 = 29, Y2 = 59;
    private static final int X3 = 56, Y3 = 35;
    private static final int DX12 = X2 - X1, DY12 = Y2 - Y1;
    private static final int DX13 = X3 - X1, DY13 = Y3 - Y1;

    private static final int EXAMPLE_X1 = 11, EXAMPLE_Y1 = 20;
    private static final int EXAMPLE_X2 = 10, EXAMPLE_Y2 = 22;
    private static final int EXAMPLE_X3 = 12, EXAMPLE_Y3 = 20;
    private static final int EXAMPLE_DX12 = EXAMPLE_X2 - EXAMPLE_X1, EXAMPLE_DY12 = EXAMPLE_Y2 - EXAMPLE_Y1;
    private static final int EXAMPLE_DX13 = EXAMPLE_X3 - EXAMPLE_X1, EXAMPLE_DY13 = EXAMPLE_Y3 - EXAMPLE_Y1;

    private <T> T withGrid(boolean half, GridAction<T> action) {

        long[] adj = new long[MAX + 1];
        IntSet remaining = new IntSet(MAX + 1);

        {
            int i = 0;
            byte b;
            while(i < bytes.length) {
                int x = bytes[i] - '0';
                while((b = bytes[++i]) >= '0')
                    x = 10 * x + b - '0';
                remaining.set(x);

                while(b != '\n') {
                    int y = bytes[++i] - '0';
                    while((b = bytes[++i]) >= '0')
                        y = 10 * y + b - '0';
                    //noinspection SuspiciousNameCombination
                    remaining.set(y);
                    LIST.add(adj, x, y);
                    LIST.add(adj, y, x);
                }
                ++i;
            }
        }

        int size = Mathf.round(Math.sqrt(remaining.size()));
        if(half)
            size = (size + 1) / 2;
        int[] grid = new int[size * size];

        int corner = remaining.stream().filter(n -> LIST.size(adj[n]) == 2).findAny().getAsInt();
        grid[0] = corner;
        remaining.clear(corner);

        int4 locs = new int4(-1);
        switch(corner) {
            case 1 -> locs.setX(0);
            case 2 -> locs.setY(0);
            case 3 -> locs.setZ(0);
            case TARGET -> locs.setW(0);
            case EXAMPLE_TARGET -> {
                if(example)
                    locs.setW(0);
            }
        }

        gridCreation: for(int i=1; i<size; i++) {
            for(int j=0; j<=i; j++) {
                for(int k=(j<i?0:1); k<2; k++) {
                    int pos, above, prev;
                    if(k == 0) {
                        pos = size * i + j;
                        above = pos - size;
                        prev = pos - 1;
                    }
                    else {
                        pos = size * j + i;
                        above = pos - 1;
                        prev = pos - size;
                    }

                    int node = 0;
                    for(int n : LIST.it(adj[grid[above]]))
                        if(remaining.is(n) && (node == 0 || (j == 0) || LIST.contains(adj[grid[prev]], n)))
                            node = n;

                    remaining.clear(node);
                    grid[pos] = node;

                    exitCheck:
                    //noinspection LoopStatementThatDoesntLoop
                    while(!half) {
                        switch(node) {
                            case 1 -> locs.setX(pos);
                            case 2 -> locs.setY(pos);
                            case 3 -> locs.setZ(pos);
                            case TARGET -> locs.setW(pos);
                            case EXAMPLE_TARGET -> {
                                if(example)
                                    locs.setW(pos);
                            }
                            default -> {
                                break exitCheck;
                            }
                        }
                        if(locs.x() >= 0 && locs.y() >= 0 && locs.z() >= 0 && locs.w() >= 0)
                            break gridCreation;
                        break;
                    }
                }
            }
        }

        return action.apply(grid, size, locs);
    }

    private int transformX(int x, int y, int[] mat) {
        return x * mat[0] + y * mat[1];
    }

    private int transformY(int x, int y, int[] mat) {
        return x * mat[2] + y * mat[3];
    }


    @Override
    public Object task1() {
        return withGrid(true, (g,s,_) -> g[g.length - 1]);
    }

    @Override
    public Object task2() {
        return withGrid(false, (g,s,ls) -> {
            int localX1 = ls.x() % s, localY1 = ls.x() / s;
            int localDx12 = ls.y() % s - localX1, localDy12 = ls.y() / s - localY1;
            int localDx13 = ls.z() % s - localX1, localDy13 = ls.z() / s - localY1;

            int targetDx12 = example ? EXAMPLE_DX12 : DX12;
            int targetDy12 = example ? EXAMPLE_DY12 : DY12;
            int targetDx13 = example ? EXAMPLE_DX13 : DX13;
            int targetDy13 = example ? EXAMPLE_DY13 : DY13;

            for(int[] tx : TRANSFORMATIONS2) {
                if(transformX(localDx12, localDy12, tx) == targetDx12 &&
                   transformY(localDx12, localDy12, tx) == targetDy12 &&
                   transformX(localDx13, localDy13, tx) == targetDx13 &&
                   transformY(localDx13, localDy13, tx) == targetDy13) {
                    int dx = (example ? EXAMPLE_X1 : X1) - transformX(localX1, localY1, tx);
                    int dy = (example ? EXAMPLE_Y1 : Y1) - transformY(localX1, localY1, tx);
                    int localTX = ls.w() % s, localTY = ls.w() / s;
                    return (transformX(localTX, localTY, tx) + dx) + "," + (transformY(localTX, localTY, tx) + dy);
                }
            }
            throw new NoSuchElementException();
        });
    }


    interface GridAction<T> {
        T apply(int[] grid, int size, int4 posTarget);
    }
}
