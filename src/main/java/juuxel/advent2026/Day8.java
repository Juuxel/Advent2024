package juuxel.advent2026;

import juuxel.advent.Loader;

import java.util.List;

public final class Day8 {
    static void main() throws Exception {
        part1(Loader.lines(2026, 8).toList());
        part2(Loader.lines(2026, 8).toList());
    }

    public static void part1(List<String> lines) {
        var input = parse(lines);

        var seed = new StringBuilder(input.seed);
        for (int n = 0; seed.length() < input.start + input.length - 1; n++) {
            for (int i = n; i >= 0; i--) {
                seed.append(seed.charAt(n + i));
            }
        }

        IO.println(seed.substring(input.start - 1, input.start + input.length - 1));
    }

    public static void part2(List<String> lines) {
        long offset = 100_000_000_000_000L;
        var input = parse(lines);
        var sb = new StringBuilder(input.length);
        long seedLength = input.seed.length();

        for (int i = 0; i < input.length; i++) {
            long fullIndex = offset + input.start + i - 1;
            long step = stepOf(fullIndex, seedLength);
            long indexInStep = toStepIndex(fullIndex, step, seedLength);
            int j = (int) backtrack(indexInStep, step, seedLength);
            sb.append(input.seed.charAt(j));
        }

        IO.println(sb);
    }

    private static long stepOf(long index, long seedLength) {
        if (index < seedLength) return 0;

        index += 1 - seedLength;
        double stepD = 0.5 * (Math.sqrt(1 + 8 * index) - 1.0);
        return (long) Math.ceil(stepD);
    }

    private static long getStepStart(long step, long seedLength) {
        return step > 0 ? seedLength + step * (step - 1) / 2 : 0;
    }

    private static long toStepIndex(long index, long step, long seedLength) {
        long stepStart = getStepStart(step, seedLength);
        return index - stepStart;
    }

    private static long backtrack(long indexInStep, long step, long seedLength) {
        while (step > 0) {
            long mirroredIndex = 2 * (step - 1) - indexInStep;
            step = stepOf(mirroredIndex, seedLength);
            indexInStep = toStepIndex(mirroredIndex, step, seedLength);
        }

        return indexInStep;
    }

    private static Input parse(List<String> lines) {
        var seed = lines.get(0).substring("Seed: ".length());
        int start = Integer.parseInt(lines.get(1).substring("Password start: ".length()));
        int length = Integer.parseInt(lines.get(2).substring("Password length: ".length()));
        return new Input(seed, start, length);
    }

    private record Input(String seed, int start, int length) {
    }
}
