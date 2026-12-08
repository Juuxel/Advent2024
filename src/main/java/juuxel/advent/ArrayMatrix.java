package juuxel.advent;

import java.util.List;
import java.util.function.ToDoubleFunction;

public final class ArrayMatrix implements Grid<Double>, Matrix {
    private final double[][] data;
    private final int width;
    private final int height;

    private ArrayMatrix(int width, int height, double[][] data) {
        this.width = width;
        this.height = height;
        this.data = data;
    }

    public ArrayMatrix(int width, int height) {
        this(width, height, new double[width][height]);
    }

    public <T> ArrayMatrix(Grid<T> grid, ToDoubleFunction<T> converter) {
        this(grid.width(), grid.height());

        for (int col = 0; col < width; col++) {
            for (int row = 0; row < height; row++) {
                data[col][row] = converter.applyAsDouble(grid.get(col, row));
            }
        }
    }

    public static ArrayMatrix ofRows(List<Vector> rows) {
        int height = rows.size();
        int width = rows.getFirst().dimension();
        var out = new ArrayMatrix(width, height);

        for (int y = 0; y < height; y++) {
            Vector row = rows.get(y);

            for (int x = 0; x < width; x++) {
                out.mset(y, x, row.get(x));
            }
        }

        return out;
    }

    public static ArrayMatrix ofColumns(List<Vector> columns) {
        int width = columns.size();
        int height = columns.getFirst().dimension();
        var out = new ArrayMatrix(width, height);

        for (int x = 0; x < width; x++) {
            Vector column = columns.get(x);

            for (int y = 0; y < height; y++) {
                out.mset(y, x, column.get(y));
            }
        }

        return out;
    }

    public static ArrayMatrix ofData(int rows, int cols, boolean byRow, double... data) {
        if (data.length != rows * cols) throw new IllegalArgumentException("Mismatched dimensions");

        var out = new ArrayMatrix(cols, rows);

        for (int i = 0; i < data.length; i++) {
            int row, col;

            if (byRow) {
                col = i % cols;
                row = i / cols;
            } else {
                row = i % rows;
                col = i / rows;
            }

            out.mset(row, col, data[i]);
        }

        return out;
    }

    public static ArrayMatrix ofData(int rows, int cols, boolean byRow, List<Double> data) {
        return ofData(rows, cols, byRow, data.stream().mapToDouble(Double::doubleValue).toArray());
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public Double get(int x, int y) {
        return getDouble(x, y);
    }

    public double getDouble(int x, int y) {
        return data[x][y];
    }

    public void set(int x, int y, double value) {
        data[x][y] = value;
    }

    @Override
    public double mget(int row, int column) {
        return getDouble(column, row);
    }

    @Override
    public void mset(int row, int column, double value) {
        set(column, row, value);
    }

    @Override
    public ArrayMatrix copy() {
        return new ArrayMatrix(width, height, data.clone());
    }

    @Override
    public ArrayMatrix transpose() {
        // noinspection SuspiciousNameCombination
        var out = new ArrayMatrix(height, width);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // noinspection SuspiciousNameCombination
                out.set(y, x, getDouble(x, y));
            }
        }

        return out;
    }

    @Override
    public Grid<Double> asGrid() {
        return this;
    }
}
