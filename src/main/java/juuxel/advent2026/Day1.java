package juuxel.advent2026;

import juuxel.advent.Loader;

import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Day1 {
    public static void main(String[] args) throws Exception {
        part1(Loader.lines(2025, 11));
        part2(Loader.lines(2025, 11));
    }

    public static void part1(Stream<String> lines) {
        solve(lines, false);
    }

    public static void part2(Stream<String> lines) {
        solve(lines, true);
    }

    private static void solve(Stream<String> lines, boolean part2) {
        record IntWithCount(int value, int count) {
        }

        Comparator<IntWithCount> comp = Comparator.comparingInt(IntWithCount::count);

        if (!part2) {
            comp = comp.reversed();
        }

        int[] counts = new int[1000];
        lines.mapToInt(Integer::parseInt).forEach(i -> counts[i]++);

        int val = IntStream.range(0, counts.length)
            .mapToObj(i -> new IntWithCount(i, counts[i]))
            .filter(v -> v.count > 0)
            .sorted(comp)
            .limit(3)
            .mapToInt(IntWithCount::value)
            .reduce(1, (a, b) -> a * b);

        System.out.println(val);
    }
}
