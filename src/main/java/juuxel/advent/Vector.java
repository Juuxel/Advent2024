package juuxel.advent;

import org.jetbrains.annotations.Contract;

import java.util.List;

public final class Vector implements Matrix {
    private final double[] data;

    public Vector(double[] data) {
        this.data = data;
    }

    public Vector(List<Double> data) {
        this(data.stream().mapToDouble(Double::doubleValue).toArray());
    }

    public double get(int i) {
        return data[i];
    }

    public void set(int i, double value) {
        data[i] = value;
    }

    public int dimension() {
        return data.length;
    }

    @Override
    public int width() {
        return 1;
    }

    @Override
    public int height() {
        return dimension();
    }

    @Override
    public double mget(int row, int column) {
        assertColumn(column);
        return get(row);
    }

    @Override
    public void mset(int row, int column, double value) {
        assertColumn(column);
        set(row, value);
    }

    @Override
    public Vector copy() {
        return new Vector(data.clone());
    }

    @Override
    public Matrix transpose() {
        var x = new ArrayMatrix(dimension(), 1);

        for (int i = 0; i < dimension(); i++) {
            x.mset(0, i, data[i]);
        }

        return x;
    }

    @Override
    public Grid<Double> asGrid() {
        var x = new ArrayMatrix(1, dimension());

        for (int i = 0; i < dimension(); i++) {
            x.mset(i, 0, data[i]);
        }

        return x;
    }

    public double dotProduct(Vector other) {
        if (dimension() != other.dimension()) throw new IllegalArgumentException("Dimensions don't match");

        double out = 0;

        for (int i = 0; i < dimension(); i++) {
            out += data[i] * other.data[i];
        }

        return out;
    }

    public double squaredLength() {
        return dotProduct(this);
    }

    public double length() {
        return Math.sqrt(squaredLength());
    }

    @Contract("-> this")
    public Vector normaliseInPlace() {
        return scaleInPlace(1 / length());
    }

    @Contract("-> new")
    public Vector normalised() {
        return copy().normaliseInPlace();
    }

    public Vector scaleInPlace(double scale) {
        for (int i = 0; i < dimension(); i++) {
            data[i] *= scale;
        }

        return this;
    }

    public Vector scaled(double scale) {
        return copy().scaleInPlace(scale);
    }

    public Vector addInPlace(Vector other) {
        if (dimension() != other.dimension()) throw new IllegalArgumentException("Dimensions don't match");

        for (int i = 0; i < dimension(); i++) {
            data[i] += other.data[i];
        }

        return this;
    }

    public Vector added(Vector other) {
        return copy().addInPlace(other);
    }

    public Vector subtractInPlace(Vector other) {
        if (dimension() != other.dimension()) throw new IllegalArgumentException("Dimensions don't match");

        for (int i = 0; i < dimension(); i++) {
            data[i] -= other.data[i];
        }

        return this;
    }

    public Vector subtracted(Vector other) {
        return copy().subtractInPlace(other);
    }

    private void assertColumn(int col) {
        if (col != 0) throw new IndexOutOfBoundsException("Vectors only have column 0, tried to access " + col);
    }
}
