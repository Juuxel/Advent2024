package juuxel.advent2026;

import juuxel.advent.BooleanGrid;
import juuxel.advent.Loader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Day6 {
    // light id -> layer index
    private final Map<Integer, Integer> layersById = new HashMap<>();

    // layer index -> light ids in layer
    private final List<List<Integer>> layersByIndex = new ArrayList<>();

    // light id -> connected light ids
    private final Map<Integer, List<Integer>> connections = new HashMap<>();

    // light ids that haven't been assigned a position yet
    private final Set<Integer> lightsWithoutPosition;

    // light id -> position
    private final Map<Integer, Vec2i> positionsById = new HashMap<>();

    // the side length of the puzzle square
    private final int sideLength;

    private Day6(Stream<String> lines) {
        var rawConnections = lines.flatMap(Day6::parse).toList();

        for (var connection : rawConnections) {
            connections.computeIfAbsent(connection.x, _ -> new ArrayList<>())
                .add(connection.y);
            connections.computeIfAbsent(connection.y, _ -> new ArrayList<>())
                .add(connection.x);
        }

        lightsWithoutPosition = rawConnections.stream()
            .mapMulti((Vec2i c, Consumer<Integer> sink) -> {
                sink.accept(c.x);
                sink.accept(c.y);
            })
            .collect(Collectors.toCollection(HashSet::new));

        sideLength = (int) Math.sqrt(lightsWithoutPosition.size());
    }

    static void main() throws Exception {
        part12(Loader.lines(2026, 6));
    }

    public static void part12(Stream<String> lines) {
        new Day6(lines).solve();
    }

    private void solve() {
        // Part 1
        // 1. Compute the layer of each point.
        // 2. The middle point is the only point in the innermost (= last) layer.
        // We count also compute this from the part 2 data,
        // but we use this data for part 2 in assignCoordinates() anyway.
        computeLayers();
        System.out.println(layersByIndex.getLast().getFirst());

        // Part 2
        // 1. Assign a temporary set of coordinates to all lights.
        // 2. Figure out the coefficients of the affine map that corrects
        //    them to the puzzle's coordinate system
        //    [x] |-> [m11 m12][x] + [o1]
        //    [y]     [m21 m22][y]   [o2]
        // 3. Apply the map to the temporary coordinates of light 2026.
        assignCoordinates();
        var pos1 = positionsById.get(1);
        var pos2 = positionsById.get(2);
        var pos3 = positionsById.get(3);
        var pos2026 = positionsById.get(2026);
        int x1 = pos1.x;
        int x2 = pos2.x;
        int x3 = pos3.x;
        int x2026 = pos2026.x;
        int y1 = pos1.y;
        int y2 = pos2.y;
        int y3 = pos3.y;
        int y2026 = pos2026.y;

        // Yes I solved these equations by hand :^)
        int m12 = (9 * (x2 - x1) + 18 * (x3 - x1)) / ((y3 - y1) * (x2 - x1) - (y2 - y1) * (x3 - x1));
        int m11 = (-18 - m12 * (y2 - y1)) / (x2 - x1);
        int o1 = 47 - m11 * x1 - m12 * y1;
        int m22 = (5 * (x2 - x1) - 29 * (x3 - x1)) / ((y3 - y1) * (x2 - x1) - (y2 - y1) * (x3 - x1));
        int m21 = (29 - m22 * (y2 - y1)) / (x2 - x1);
        int o2 = 30 - m21 * x1 - m22 * y1;

        int outX = m11 * x2026 + m12 * y2026 + o1;
        int outY = m21 * x2026 + m22 * y2026 + o2;

        System.out.printf("%d,%d%n", outX, outY);
    }

    // Assign every light a "layer": the outermost square is 0, the one inside it is 1, the one inside that one is 2...
    private void computeLayers() {
        int layerCount = sideLength / 2 + 1;

        for (int layer = 0; layer < layerCount; layer++) {
            List<Integer> layerContent = new ArrayList<>();
            layersByIndex.add(layerContent);

            if (layer == 0) {
                connections.forEach((key, connectsTo) -> {
                    if (connectsTo.size() <= 3) {
                        layerContent.add(key);
                        layersById.put(key, 0);
                    }
                });
                continue;
            }

            var prevLayer = layersByIndex.get(layer - 1);

            for (var key : prevLayer) {
                for (var connection : connections.get(key)) {
                    if (layersById.containsKey(connection)) continue;

                    layerContent.add(connection);
                    layersById.put(connection, layer);
                }
            }
        }
    }

    // Assign a coordinate system to the lights where one of the coordinates is arbitrarily picked
    // to be (0, 0) and its neighbours are (1, 0) and (0, 1).
    private void assignCoordinates() {
        var occupied = new BooleanGrid(sideLength, sideLength);

        // Build layer 0 first
        var layerZero = layersByIndex.getFirst();
        int firstCorner = layerZero.stream()
            .filter(x -> connections.get(x).size() == 2)
            .findFirst().orElseThrow();

        occupied.mark(0, 0);
        positionsById.put(firstCorner, new Vec2i(0, 0));
        lightsWithoutPosition.remove(firstCorner);

        // Left edge
        var firstCornerConnections = connections.get(firstCorner);
        int current = firstCornerConnections.getFirst();
        List<Integer> currentConnections;
        int y = 1;
        while ((currentConnections = connections.get(current)).size() <= 3) {
            positionsById.put(current, new Vec2i(0, y));
            occupied.mark(0, y++);
            lightsWithoutPosition.remove(current);

            if (currentConnections.size() == 2) break;

            // Find next
            for (int connectsTo : currentConnections) {
                if (layersById.get(connectsTo) == 0 && lightsWithoutPosition.contains(connectsTo)) {
                    current = connectsTo;
                    break;
                }
            }
        }

        // Bottom edge
        current = firstCornerConnections.getLast();
        int x = 1;
        while ((currentConnections = connections.get(current)).size() <= 3) {
            positionsById.put(current, new Vec2i(x, 0));
            occupied.mark(x++, 0);
            lightsWithoutPosition.remove(current);

            if (currentConnections.size() == 2) break;

            // Find next
            for (int connectsTo : currentConnections) {
                if (layersById.get(connectsTo) == 0 && lightsWithoutPosition.contains(connectsTo)) {
                    current = connectsTo;
                    break;
                }
            }
        }

        // The rest
        while (!lightsWithoutPosition.isEmpty()) {
            current = lightsWithoutPosition.stream()
                .filter(key -> connections.get(key)
                    .stream()
                    .filter(c -> !lightsWithoutPosition.contains(c))
                    .count() >= 2)
                .findAny()
                .orElseThrow();
            lightsWithoutPosition.remove(current);

            currentConnections = connections.get(current);
            var connectionsWithPos = currentConnections
                .stream()
                .filter(positionsById::containsKey)
                .toList();
            int a = connectionsWithPos.getFirst();
            int b = connectionsWithPos.getLast();
            Vec2i posA = positionsById.get(a);
            Vec2i posB = positionsById.get(b);

            if (posA.x == posB.x) {
                x = posA.x;
                y = (posA.y + posB.y) / 2;
            } else if (posA.y == posB.y) {
                x = (posA.x + posB.x) / 2;
                y = posA.y;
            } else {
                int dy = posB.y - posA.y;

                if (occupied.get(posA.x, posA.y + dy)) {
                    x = posB.x;
                    y = posA.y;
                } else {
                    x = posA.x;
                    y = posB.y;
                }
            }

            if (occupied.get(x, y)) throw new IllegalStateException();
            occupied.mark(x, y);
            positionsById.put(current, new Vec2i(x, y));
        }
    }

    private static Stream<Vec2i> parse(String line) {
        String[] fromTo = line.split("-", 2);
        int a = Integer.parseInt(fromTo[0]);
        String[] to = fromTo[1].split(",");

        return Arrays.stream(to)
            .mapToInt(Integer::parseInt)
            .mapToObj(b -> new Vec2i(a, b));
    }

    private record Vec2i(int x, int y) {
    }
}
