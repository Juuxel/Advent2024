package juuxel.advent2026;

import juuxel.advent.Loader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Day2 {
    static void main() throws Exception {
        part1(Loader.lines(2026, 2));
        part2(Loader.lines(2026, 2));
    }

    public static void part1(Stream<String> lines) {
        var insns = read(lines);
        IO.println(solve(insns));
    }

    public static void part2(Stream<String> lines) {
        var insns = new ArrayList<>(read(lines));
        insns.sort(Comparator.comparingInt((Integer x) -> distanceToNext(0, x)).reversed());
        IO.println(solve(insns));
    }

    private static List<Integer> read(Stream<String> lines) {
        var line = lines.findFirst().orElseThrow();
        return IntStream.range(0, line.length())
            .mapToObj(i -> "roygbv".indexOf(line.charAt(i)))
            .toList();
    }

    private static int distanceToNext(int state, int nextState) {
        return nextState <= state ? nextState + 6 - state : nextState - state;
    }

    private static int solve(List<Integer> instructions) {
        int state = 0;
        int totalDistance = 0;

        for (int nextState : instructions) {
            totalDistance += distanceToNext(state, nextState);
            state = nextState;
        }

        return totalDistance;
    }
}
