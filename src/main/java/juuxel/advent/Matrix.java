package juuxel.advent;

public interface Matrix {
    int width();
    int height();

    default int rowCount() {
        return height();
    }

    default int columnCount() {
        return width();
    }

    double mget(int row, int column);
    void mset(int row, int column, double value);

    Matrix copy();
    Matrix transpose();

    default Matrix multiply(Matrix other) {
        if (width() != other.height()) throw new IllegalArgumentException("Incompatible dimensions");
        int outWidth = other.width();
        int outHeight = height();
        var out = new ArrayMatrix(outWidth, outHeight);

        for (int row = 0; row < outHeight; row++) {
            for (int col = 0; col < outWidth; col++) {
                double val = 0;

                for (int k = 0; k < width(); k++) {
                    val += mget(row, k) * other.mget(k, col);
                }

                out.mset(row, col, val);
            }
        }

        return out;
    }

    default Vector multiply(Vector other) {
        var mat = multiply((Matrix) other);
        double[] x = new double[mat.height()];

        for (int i = 0; i < mat.height(); i++) {
            x[i] = mat.mget(i, 0);
        }

        return new Vector(x);
    }

    Grid<Double> asGrid();

    static Matrix rbind(Matrix... matrices) {
        return switch (matrices.length) {
            case 0 -> throw new IllegalArgumentException("No matrices given");
            case 1 -> matrices[0];
            default -> {
                int width = matrices[0].width();
                int height = 0;

                for (Matrix matrix : matrices) {
                    if (matrix.width() != width) throw new IllegalArgumentException("Inconsistent widths");
                    height += matrix.height();
                }

                var out = new ArrayMatrix(width, height);
                int offset = 0;

                for (Matrix matrix : matrices) {
                    for (int x = 0; x < width; x++) {
                        for (int y = 0; y < matrix.height(); y++) {
                            out.mset(offset + y, x, matrix.mget(y, x));
                        }
                    }

                    offset += matrix.height();
                }

                yield out;
            }
        };
    }
}
