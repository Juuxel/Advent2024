package juuxel.advent2026;

import juuxel.advent.Loader;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public final class Day5 {
    static void main() throws Exception {
        part1(Loader.lines(2026, 5).toList());
        part2(Loader.lines(2026, 5).toList());
    }

    public static void part1(List<String> lines) {
        var buttons = parse(lines.getFirst());
        Set<Integer> outputs = new HashSet<>();
        outputs.add(0);

        for (var buttonA : buttons) {
            for (var buttonB : buttons) {
                for (var buttonC : buttons) {
                    outputs.add(buttonC.apply(buttonB.apply(buttonA.apply(0))));
                }
            }
        }

        int part1 = outputs.stream().mapToInt(x -> x).sum();
        IO.println(part1);
    }

    public static void part2(List<String> lines) {
        var buttons = parse(lines.getFirst());
        Set<Integer> outputs = new HashSet<>();
        Queue<Integer> statesToExplore = new ArrayDeque<>();
        statesToExplore.add(0);

        while (!statesToExplore.isEmpty()) {
            int state = statesToExplore.remove();
            if (!outputs.add(state)) continue;

            for (var button : buttons) {
                int result = button.apply(state);
                if (result < 10_000) {
                    statesToExplore.add(result);
                }
            }
        }

        int part2 = outputs.stream().mapToInt(x -> x).sum();
        IO.println(part2);
    }

    private static List<Button> parse(String input) {
        return Arrays.stream(input.split(" "))
            .<Button>map(button -> switch (button) {
                case String _ when button.contains("->") ->
                    new Button.Replace(button.charAt(1) - '0', button.charAt(4) - '0');
                case String _ when button.contains("*") ->
                    new Button.Multiply(button.charAt(2) - '0');
                case String _ when button.contains("/") ->
                    new Button.Divide(button.charAt(2) - '0');
                case "[oct]" -> new Button.Octal();
                case "[bksp]" -> new Button.Backspace();
                default -> new Button.Append(button.charAt(1) - '0');
            })
            .toList();
    }

    private sealed interface Button {
        int apply(int state);

        record Append(int value) implements Button {
            @Override
            public int apply(int state) {
                return state == 0 ? value : state * 10 + value;
            }
        }

        record Multiply(int value) implements Button {
            @Override
            public int apply(int state) {
                return state * value;
            }
        }

        record Divide(int value) implements Button {
            @Override
            public int apply(int state) {
                return state / value;
            }
        }

        record Replace(int from, int to) implements Button {
            @Override
            public int apply(int state) {
                char f = (char) (from + '0');
                char t = (char) (to + '0');
                return Integer.parseInt(Integer.toString(state).replace(f, t));
            }
        }

        record Octal() implements Button {
            @Override
            public int apply(int state) {
                return Integer.parseInt(Integer.toOctalString(state));
            }
        }

        record Backspace() implements Button {
            @Override
            public int apply(int state) {
                return state / 10;
            }
        }
    }
}
