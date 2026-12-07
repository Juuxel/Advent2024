package juuxel.advent2026;

import juuxel.advent.Loader;
import org.intellij.lang.annotations.Language;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class Day7 {
    @Language("RegExp")
    private static final String AT_REGEX = "^([A-Z]+) is at ([0-9]+),([0-9]+)$";
    @Language("RegExp")
    private static final String FROM_REGEX = "^([A-Z]+) is ([+-][0-9]+),([+-][0-9]+) from ([A-Z]+)$";
    @Language("RegExp")
    private static final String BETWEEN_REGEX = "^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$";

    static void main() throws Exception {
        part1(Loader.lines(2026, 7));
    }

    public static void part1(Stream<String> lines) {
        Map<String, List<Instruction>> insns = new HashMap<>();
        lines.map(Day7::parse).forEach(insn -> {
            insns.computeIfAbsent(insn.location(), _ -> new ArrayList<>()).add(insn);
        });
        Set<String> deadEnds = new HashSet<>();
        Map<String, Vec2i> positions = new HashMap<>();

        SequencedCollection<String> queue = new LinkedHashSet<>();
        queue.add("SHOVEL");

        while (!queue.isEmpty()) {
            var key = queue.removeFirst();
            if (positions.containsKey(key)) continue;

            var currentInsns = insns.get(key);
            if (currentInsns == null) {
                deadEnds.add(key);
                continue;
            }

            boolean anyWereDefinite = false;

            loop: for (var insn : currentInsns) {
                switch (insn) {
                    case Instruction.Absolute(var _, int x, int y) -> {
                        positions.put(key, new Vec2i(x, y));
                        anyWereDefinite = true;
                        break loop;
                    }
                    case Instruction.Between(var _, var a, var b) -> {
                        var posA = positions.get(a);
                        var posB = positions.get(b);
                        if (posA != null && posB != null) {
                            positions.put(key, new Vec2i((posA.x + posB.x) / 2, (posA.y + posB.y) / 2));
                            anyWereDefinite = true;
                            break loop;
                        }
                    }
                    case Instruction.Relative(var _, var base, int offsetX, int offsetY) -> {
                        var basePos = positions.get(base);

                        if (basePos != null) {
                            positions.put(key, new Vec2i(basePos.x + offsetX, basePos.y + offsetY));
                            anyWereDefinite = true;
                            break loop;
                        }
                    }
                }
            }

            if (!anyWereDefinite) {
                for (var insn : currentInsns) {
                    switch (insn) {
                        case Instruction.Absolute _ -> throw new IllegalStateException();
                        case Instruction.Relative(var _, var base, int _, int _) -> {
                            if (!deadEnds.contains(base)) {
                                queue.addLast(base);
                                queue.addLast(key);
                            }
                        }
                        case Instruction.Between(var _, var a, var b) -> {
                            if (!deadEnds.contains(a) && !deadEnds.contains(b)) {
                                queue.addLast(a);
                                queue.addLast(b);
                                queue.addLast(key);
                            }
                        }
                    }
                }
            }
        }

        var pos = positions.get("SHOVEL");
        System.out.printf("%d,%d%n", pos.x, pos.y);
    }

    private static Instruction parse(String line) {
        var matcher = Pattern.compile(AT_REGEX).matcher(line);

        if (matcher.matches()) {
            return new Instruction.Absolute(matcher.group(1), Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)));
        }

        matcher = Pattern.compile(FROM_REGEX).matcher(line);

        if (matcher.matches()) {
            return new Instruction.Relative(matcher.group(1), matcher.group(4), Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)));
        }

        matcher = Pattern.compile(BETWEEN_REGEX).matcher(line);

        if (matcher.matches()) {
            return new Instruction.Between(matcher.group(1), matcher.group(2), matcher.group(3));
        }

        throw new IllegalArgumentException("Invalid input line");
    }

    private record Vec2i(int x, int y) {
    }

    private sealed interface Instruction {
        String location();

        record Absolute(String location, int x, int y) implements Instruction {
        }

        record Relative(String location, String base, int offsetX, int offsetY) implements Instruction {
        }

        record Between(String location, String a, String b) implements Instruction {
        }
    }
}
