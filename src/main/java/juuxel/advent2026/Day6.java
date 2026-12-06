package juuxel.advent2026;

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
    static void main() throws Exception {
        part12(Loader.lines(2026, 6));
    }

    public static void part12(Stream<String> lines) {
        Map<Integer, Integer> layersById = new HashMap<>();
        List<List<Integer>> layersByIndex = new ArrayList<>();
        Map<Integer, List<Integer>> connections = new HashMap<>();

        var rawConnections = lines.flatMap(Day6::parse).toList();

        for (var connection : rawConnections) {
            connections.computeIfAbsent(connection.a, _ -> new ArrayList<>())
                .add(connection.b);
            connections.computeIfAbsent(connection.b, _ -> new ArrayList<>())
                .add(connection.a);
        }

        Set<Integer> remainingKeys = rawConnections.stream()
            .mapMulti((Connection x, Consumer<Integer> sink) -> {
                sink.accept(x.a);
                sink.accept(x.b);
            })
            .collect(Collectors.toCollection(HashSet::new));

        int sideLength = (int) Math.sqrt(remainingKeys.size());
        int layerCount = sideLength / 2 + 1;

        // PART 1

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

        System.out.println(layersByIndex.getLast().getFirst());

        // PART 2

        // Strategy:
        // 1. assign *some* coordinates to each point
        // 2. remap the coordinate system so that the coords match
        // 3. apply that mapping to the coords of 2026

        record Vec2i(int x, int y) {
        }

        Map<Integer, Vec2i> positionById = new HashMap<>();
        int[][] world = new int[sideLength][sideLength];

        // Build layer 0 first
        var layerZero = layersByIndex.getFirst();
        int firstCorner = layerZero.stream()
            .filter(x -> connections.get(x).size() == 2)
            .findFirst().orElseThrow();

        world[0][0] = firstCorner;
        positionById.put(firstCorner, new Vec2i(0, 0));
        remainingKeys.remove(firstCorner);
        // Left edge
        var firstCornerConnections = connections.get(firstCorner);
        int current = firstCornerConnections.getFirst();
        List<Integer> currentConnections;
        int y = 1;
        while ((currentConnections = connections.get(current)).size() <= 3) {
            positionById.put(current, new Vec2i(0, y));
            world[0][y++] = current;
            remainingKeys.remove(current);

            if (currentConnections.size() == 2) break;

            // Find next
            for (int connectsTo : currentConnections) {
                if (layersById.get(connectsTo) == 0 && remainingKeys.contains(connectsTo)) {
                    current = connectsTo;
                    break;
                }
            }
        }

        // Bottom edge
        current = firstCornerConnections.getLast();
        int x = 1;
        while ((currentConnections = connections.get(current)).size() <= 3) {
            positionById.put(current, new Vec2i(x, 0));
            world[x++][0] = current;
            remainingKeys.remove(current);

            if (currentConnections.size() == 2) break;

            // Find next
            for (int connectsTo : currentConnections) {
                if (layersById.get(connectsTo) == 0 && remainingKeys.contains(connectsTo)) {
                    current = connectsTo;
                    break;
                }
            }
        }

        // The rest
        while (!remainingKeys.isEmpty()) {
            current = remainingKeys.stream()
                .filter(key -> connections.get(key)
                    .stream()
                    .filter(c -> !remainingKeys.contains(c))
                    .count() >= 2)
                .findAny()
                .orElseThrow();
            remainingKeys.remove(current);

            currentConnections = connections.get(current);
            var connectionsWithPos = currentConnections
                .stream()
                .filter(positionById::containsKey)
                .toList();
            int a = connectionsWithPos.getFirst();
            int b = connectionsWithPos.getLast();
            Vec2i posA = positionById.get(a);
            Vec2i posB = positionById.get(b);

            if (posA.x == posB.x) {
                x = posA.x;
                y = (posA.y + posB.y) / 2;
            } else if (posA.y == posB.y) {
                x = (posA.x + posB.x) / 2;
                y = posA.y;
            } else {
                int dy = posB.y - posA.y;

                if (dy == 1) {
                    // .B  or  B.
                    // A.      .A
                    if (world[posA.x][posA.y + 1] > 0) {
                        x = posB.x;
                        y = posA.y;
                    } else {
                        x = posA.x;
                        y = posB.y;
                    }
                } else { // dy == -1
                    // A.  or  .A
                    // .B      B.
                    if (world[posA.x][posA.y - 1] > 0) {
                        x = posB.x;
                        y = posA.y;
                    } else {
                        x = posA.x;
                        y = posB.y;
                    }
                }
            }

            if (world[x][y] > 0)
                throw new IllegalStateException();
            world[x][y] = current;
            positionById.put(current, new Vec2i(x, y));
        }

        var pos1 = positionById.get(1);
        var pos2 = positionById.get(2);
        var pos3 = positionById.get(3);
        var pos2026 = positionById.get(2026);
        double x1 = pos1.x;
        double x2 = pos2.x;
        double x3 = pos3.x;
        double x2026 = pos2026.x;
        double y1 = pos1.y;
        double y2 = pos2.y;
        double y3 = pos3.y;
        double y2026 = pos2026.y;

        // Yes I solved these equations by hand :^)
        double m12 = (9 * (x2 - x1) + 18 * (x3 - x1)) / ((y3 - y1) * (x2 - x1) - (y2 - y1) * (x3 - x1));
        double m11 = (-18.0 - m12 * (y2 - y1)) / (x2 - x1);
        double o1 = 47.0 - m11 * x1 - m12 * y1;
        double m22 = (5 * (x2 - x1) - 29 * (x3 - x1)) / ((y3 - y1) * (x2 - x1) - (y2 - y1) * (x3 - x1));
        double m21 = (29.0 - m22 * (y2 - y1)) / (x2 - x1);
        double o2 = 30.0 - m21 * x1 - m22 * y1;

        double outX = m11 * x2026 + m12 * y2026 + o1;
        double outY = m21 * x2026 + m22 * y2026 + o2;

        System.out.printf("%d,%d%n", (int) outX, (int) outY);
    }

    private static Stream<Connection> parse(String line) {
        String[] fromTo = line.split("-", 2);
        int a = Integer.parseInt(fromTo[0]);
        String[] to = fromTo[1].split(",");

        return Arrays.stream(to)
            .mapToInt(Integer::parseInt)
            .mapToObj(b -> new Connection(a, b));
    }

    private record Connection(int a, int b) {
    }
}
