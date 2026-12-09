package juuxel.advent2026;

import juuxel.advent.ArrayGrid;
import juuxel.advent.CharGrid;
import juuxel.advent.Grid;
import juuxel.advent.Loader;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Stream;

public final class Day9 {
    private static final char RIGHT_DOWN = 'F';
    private static final char RIGHT_UP = 'L';
    private static final char LEFT_DOWN = '7';
    private static final char LEFT_UP = 'J';
    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char DAMAGED = '.';
    private static final char OBSTRUCTED = '#';

    static void main() throws Exception {
        part1(Loader.lines(2026, 9));
        part2(Loader.lines(2026, 9));
    }

    public static void part1(Stream<String> lines) {
        var grid = new ArrayGrid<>(new CharGrid(lines));
        var connectionGrid = grid.map(_ -> new Connections());

        Set<Direction> connections = EnumSet.noneOf(Direction.class);
        int changed;
        do {
            changed = 0;

            // Build connection grid
            for (int x = 0; x < grid.width(); x++) {
                for (int y = 0; y < grid.height(); y++) {
                    switch (grid.get(x, y)) {
                        case RIGHT_DOWN -> {
                            setConnection(connectionGrid, x, y, Direction.RIGHT, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, true);
                            setConnection(connectionGrid, x, y, Direction.UP, false);
                            setConnection(connectionGrid, x, y, Direction.LEFT, false);
                        }

                        case RIGHT_UP -> {
                            setConnection(connectionGrid, x, y, Direction.RIGHT, true);
                            setConnection(connectionGrid, x, y, Direction.UP, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, false);
                            setConnection(connectionGrid, x, y, Direction.LEFT, false);
                        }

                        case LEFT_DOWN -> {
                            setConnection(connectionGrid, x, y, Direction.LEFT, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, true);
                            setConnection(connectionGrid, x, y, Direction.UP, false);
                            setConnection(connectionGrid, x, y, Direction.RIGHT, false);
                        }

                        case LEFT_UP -> {
                            setConnection(connectionGrid, x, y, Direction.LEFT, true);
                            setConnection(connectionGrid, x, y, Direction.UP, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, false);
                            setConnection(connectionGrid, x, y, Direction.RIGHT, false);
                        }

                        case HORIZONTAL -> {
                            setConnection(connectionGrid, x, y, Direction.LEFT, true);
                            setConnection(connectionGrid, x, y, Direction.RIGHT, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, false);
                            setConnection(connectionGrid, x, y, Direction.UP, false);
                        }

                        case VERTICAL -> {
                            setConnection(connectionGrid, x, y, Direction.UP, true);
                            setConnection(connectionGrid, x, y, Direction.DOWN, true);
                            setConnection(connectionGrid, x, y, Direction.LEFT, false);
                            setConnection(connectionGrid, x, y, Direction.RIGHT, false);
                        }

                        case OBSTRUCTED -> {
                            setConnection(connectionGrid, x, y, Direction.UP, false);
                            setConnection(connectionGrid, x, y, Direction.DOWN, false);
                            setConnection(connectionGrid, x, y, Direction.LEFT, false);
                            setConnection(connectionGrid, x, y, Direction.RIGHT, false);
                        }
                    }
                }
            }

            // Apply connections
            for (int x = 0; x < grid.width(); x++) {
                for (int y = 0; y < grid.height(); y++) {
                    if (grid.get(x, y) != DAMAGED) continue;

                    var c = connectionGrid.get(x, y);

                    for (var dir : Direction.values()) {
                        if (!grid.contains(x + dir.x, y + dir.y)) {
                            c.set(dir, TriState.FALSE);
                        }
                    }

                    if (c.trueCount() == 2) {
                        c.setToForcedTrue(connections);
                    } else if (c.falseCount() == 2) {
                        c.setToComplementOfForcedFalse(connections);
                    } else {
                        continue;
                    }

                    if (connections.size() != 2) throw new IllegalStateException();

                    var iter = connections.iterator();
                    Direction a = iter.next();
                    Direction b = iter.next();

                    char newChar = switch (a) {
                        case UP -> switch (b) {
                            case UP -> throw new IllegalStateException();
                            case DOWN -> VERTICAL;
                            case LEFT -> LEFT_UP;
                            case RIGHT -> RIGHT_UP;
                        };

                        case DOWN -> switch (b) {
                            case UP -> VERTICAL;
                            case DOWN -> throw new IllegalStateException();
                            case LEFT -> LEFT_DOWN;
                            case RIGHT -> RIGHT_DOWN;
                        };

                        case LEFT -> switch (b) {
                            case UP -> LEFT_UP;
                            case DOWN -> LEFT_DOWN;
                            case LEFT -> throw new IllegalStateException();
                            case RIGHT -> HORIZONTAL;
                        };

                        case RIGHT -> switch (b) {
                            case UP -> RIGHT_UP;
                            case DOWN -> RIGHT_DOWN;
                            case LEFT -> HORIZONTAL;
                            case RIGHT -> throw new IllegalStateException();
                        };
                    };

                    grid.set(x, y, newChar);
                    changed++;
                }
            }

            Connections.reset(connectionGrid);
        } while (changed > 0);

        IO.println(grid.prettyPrint(Object::toString));
        long part1 = 0;

        for (int x = 0; x < grid.width(); x++) {
            for (int y = 0; y < grid.height(); y++) {
                int baseCost = switch (grid.get(x, y)) {
                    case VERTICAL -> 2;
                    case HORIZONTAL -> 3;
                    case RIGHT_DOWN -> 5;
                    case LEFT_DOWN -> 7;
                    case RIGHT_UP -> 11;
                    case LEFT_UP -> 13;
                    default -> 0;
                };
                long positionFactor = 1 + x * 1000L + y;
                part1 += baseCost * positionFactor;
            }
        }

        IO.println(part1);
    }

    private static void setConnection(Grid<Connections> grid, int x, int y, Direction d, boolean state) {
        x += d.x;
        y += d.y;

        if (grid.contains(x, y)) {
            var c = grid.get(x, y);
            var tri = state ? TriState.TRUE : TriState.FALSE;
            c.set(d.opposite(), tri);
        }
    }

    private static boolean connectsTo(Grid<Character> grid, int x, int y, Direction d) {
        x += d.x;
        y += d.y;
        return grid.contains(x, y) && connectsTo(grid.get(x, y), d.opposite());
    }

    private static boolean connectsTo(char c, Direction d) {
        return switch (c) {
            case RIGHT_DOWN -> d == Direction.RIGHT || d == Direction.DOWN;
            case RIGHT_UP -> d == Direction.RIGHT || d == Direction.UP;
            case LEFT_DOWN -> d == Direction.LEFT || d == Direction.DOWN;
            case LEFT_UP -> d == Direction.LEFT || d == Direction.UP;
            case VERTICAL -> d == Direction.UP || d == Direction.DOWN;
            case HORIZONTAL -> d == Direction.LEFT || d == Direction.RIGHT;
            case DAMAGED -> true;
            case OBSTRUCTED -> false;
            default -> throw new IllegalArgumentException();
        };
    }

    public static void part2(Stream<String> lines) {
    }

    private enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        private final int x;
        private final int y;

        Direction(int x, int y) {
            this.x = x;
            this.y = y;
        }
        
        Direction opposite() {
            return switch (this) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }
    }

    private static final class Connections {
        TriState left = TriState.DEFAULT;
        TriState right = TriState.DEFAULT;
        TriState up = TriState.DEFAULT;
        TriState down = TriState.DEFAULT;

        int trueCount() {
            int count = 0;
            if (left == TriState.TRUE) count++;
            if (right == TriState.TRUE) count++;
            if (up == TriState.TRUE) count++;
            if (down == TriState.TRUE) count++;
            return count;
        }

        int falseCount() {
            int count = 0;
            if (left == TriState.FALSE) count++;
            if (right == TriState.FALSE) count++;
            if (up == TriState.FALSE) count++;
            if (down == TriState.FALSE) count++;
            return count;
        }

        void reset() {
            left = right = up = down = TriState.DEFAULT;
        }

        void set(Direction d, TriState tri) {
            switch (d) {
                case LEFT -> left = tri;
                case RIGHT -> right = tri;
                case UP -> up = tri;
                case DOWN -> down = tri;
            }
        }

        void setToForcedTrue(Set<Direction> set) {
            set.clear();
            if (left == TriState.TRUE) set.add(Direction.LEFT);
            if (right == TriState.TRUE) set.add(Direction.RIGHT);
            if (up == TriState.TRUE) set.add(Direction.UP);
            if (down == TriState.TRUE) set.add(Direction.DOWN);
        }

        void setToComplementOfForcedFalse(Set<Direction> set) {
            set.addAll(EnumSet.allOf(Direction.class));
            if (left == TriState.FALSE) set.remove(Direction.LEFT);
            if (right == TriState.FALSE) set.remove(Direction.RIGHT);
            if (up == TriState.FALSE) set.remove(Direction.UP);
            if (down == TriState.FALSE) set.remove(Direction.DOWN);
        }

        static void reset(Grid<Connections> grid) {
            for (int x = 0; x < grid.width(); x++) {
                for (int y = 0; y < grid.height(); y++) {
                    grid.get(x, y).reset();
                }
            }
        }
    }

    private enum TriState {
        TRUE,
        FALSE,
        DEFAULT
    }
}
