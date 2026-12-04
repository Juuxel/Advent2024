package juuxel.advent2026;

import juuxel.advent.Loader;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Day4 {
    public static void main(String[] args) throws Exception {
        part1(Loader.lines(2026, 4));
        part2(Loader.lines(2026, 4));
    }

    public static void part1(Stream<String> lines) {
        IO.println(lines.mapToInt(Day4::solve).sum());
    }

    public static void part2(Stream<String> lines) {
        var input = lines.collect(Collectors.joining());
        IO.println(solve(input));
    }

    private static int solve(String barcode) {
        Set<Character> usedInsns = new HashSet<>();
        int len = barcode.length();

        outer: for (int segmentLength = 1; segmentLength <= len; segmentLength++) {
            int segmentCount = (int) Math.ceil((double) len / (double) segmentLength);

            for (int j = 0; j < segmentLength; j++) {
                usedInsns.clear();

                for (int k = 0; k < segmentCount && k * segmentLength + j < len; k++) {
                    char c = barcode.charAt(k * segmentLength + j);
                    if (c != '?') {
                        usedInsns.add(c);
                        if (usedInsns.size() > 1) continue outer;
                    }
                }
            }

            return segmentLength;
        }

        return len;
    }
}
