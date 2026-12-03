package juuxel.advent2026;

import juuxel.advent.CharGrid;
import juuxel.advent.Loader;

import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Day3 {
    private static final char TREE = '#';
    private static final char GROUND = '.';

    public static void main(String[] args) throws Exception {
        part1(Loader.lines(2026, 3));
        part2(Loader.lines(2026, 3));
    }

    public static void part1(Stream<String> lines) {
        var grid = new CharGrid(lines);
        int w = grid.width(), h = grid.height();
        int count = 0;

        for (int x = 0; x < w - 1; x++) {
            for (int y = 0; y < h - 1; y++) {
                if (grid.getChar(x, y) == GROUND) continue;

                int maxR = Math.min(w - x, h - y);
                for (int r = 1; r < maxR; r++) {
                    int xo = x + r;
                    int yo = y + r;

                    if (grid.getChar(xo, y) == TREE && grid.getChar(x, yo) == TREE && grid.getChar(xo, yo) == TREE) {
                        count++;
                    }
                }
            }
        }

        IO.println(count);
    }

    public static void part2(Stream<String> lines) {
        var grid = new CharGrid(lines);
        int w = grid.width(), h = grid.height();
        int count = 0;

        for (int x = 0; x < w - 1; x++) {
            for (int y = 0; y < h - 1; y++) {
                if (grid.getChar(x, y) == GROUND) continue;

                int maxXr = Math.min(w - x, h - y);
                for (int xr = 1; xr < maxXr; xr++) {
                    int maxYr = h - y;
                    for (int yr = 0; yr < maxYr; yr++) {
                        int topRightX = x + xr;
                        int topRightY = y + yr;
                        if (!grid.contains(topRightX, topRightY) || grid.getChar(topRightX, topRightY) == GROUND) continue;

                        int bottomLeftX = x - yr;
                        int bottomLeftY = y + xr;
                        if (!grid.contains(bottomLeftX, bottomLeftY) || grid.getChar(bottomLeftX, bottomLeftY) == GROUND) continue;

                        int bottomRightX = x + xr - yr;
                        int bottomRightY = y + xr + yr;
                        if (!grid.contains(bottomRightX, bottomRightY) || grid.getChar(bottomRightX, bottomRightY) == GROUND) continue;

                        count++;
                    }
                }
            }
        }

        IO.println(count);
    }
}
