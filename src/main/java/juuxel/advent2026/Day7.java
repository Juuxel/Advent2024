package juuxel.advent2026;

import juuxel.advent.ArrayMatrix;
import juuxel.advent.Loader;
import juuxel.advent.QrDecomposition;
import juuxel.advent.Vector;
import org.intellij.lang.annotations.Language;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;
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
        part12(Loader.lines(2026, 7));
    }

    public static void part12(Stream<String> lines) {
        var instructions = lines.map(Day7::parse).toList();
        var allLocations = instructions
            .stream()
            .flatMap(insn -> switch (insn) {
                case Instruction.Absolute(var loc, int _, int _) -> Stream.of(loc);
                case Instruction.Relative(var to, var from, int _, int _) -> Stream.of(to, from);
                case Instruction.Between(var mid, var a, var b) -> Stream.of(mid, a, b);
            })
            .distinct()
            .toList();

        List<Double> rhsX = new ArrayList<>();
        List<Double> rhsY = new ArrayList<>();
        List<Vector> rowsX = instructions.stream()
            .map(toRow(allLocations, Instruction.Absolute::x, Instruction.Relative::offsetX))
            .peek(pair -> rhsX.add(pair.second()))
            .map(Pair::first)
            .toList();
        List<Vector> rowsY = instructions.stream()
            .map(toRow(allLocations, Instruction.Absolute::y, Instruction.Relative::offsetY))
            .peek(pair -> rhsY.add(pair.second()))
            .map(Pair::first)
            .toList();
        var matrixX = ArrayMatrix.ofRows(rowsX);
        var matrixY = ArrayMatrix.ofRows(rowsY);

        var solvedX = QrDecomposition.solve(matrixX, new Vector(rhsX));
        var solvedY = QrDecomposition.solve(matrixY, new Vector(rhsY));

        int shovelIndex = allLocations.indexOf("SHOVEL");
        int xIndex = allLocations.indexOf("X");

        System.out.printf("%d,%d%n", Math.round(solvedX.get(shovelIndex)), Math.round(solvedY.get(shovelIndex)));
        System.out.printf("%d,%d%n", Math.round(solvedX.get(xIndex)), Math.round(solvedY.get(xIndex)));
    }

    private static Function<Instruction, Pair<Vector, Double>> toRow(List<String> locations, ToIntFunction<Instruction.Absolute> absPicker, ToIntFunction<Instruction.Relative> relPicker) {
        return insn -> {
            int loc = locations.indexOf(insn.location());
            var vec = new Vector(new double[locations.size()]);
            double rhs;

            switch (insn) {
                case Instruction.Absolute a -> {
                    vec.set(loc, 1);
                    rhs = absPicker.applyAsInt(a);
                }

                case Instruction.Relative r -> {
                    vec.set(loc, 1);
                    vec.set(locations.indexOf(r.base), -1);
                    rhs = relPicker.applyAsInt(r);
                }

                case Instruction.Between b -> {
                    vec.set(locations.indexOf(b.a), 1);
                    vec.set(locations.indexOf(b.b), 1);
                    vec.set(loc, -2);
                    rhs = 0;
                }
            }

            return new Pair<>(vec, rhs);
        };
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

    private record Pair<T, U>(T first, U second) {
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
