package juuxel.advent;

import java.util.ArrayList;
import java.util.List;

public record QrDecomposition(ArrayMatrix q, ArrayMatrix r, ArrayMatrix r1) {
    private static final double EPSILON = 1e-5;

    public static QrDecomposition decompose(Matrix a) {
        int m = a.rowCount();
        int n = a.columnCount();

        if (m < n) throw new IllegalArgumentException("Must not have more columns than rows");

        List<Vector> columns = new ArrayList<>();
        List<Vector> inputColumns = new ArrayList<>();

        for (var column : a.asGrid().columns()) {
            inputColumns.add(new Vector(column));
        }

        List<Vector> inputs = new ArrayList<>(inputColumns);

        for (int k = 0; k < m; k++) {
            var v = new Vector(new double[m]);
            v.set(k, 1);
            inputs.add(v);
        }

        for (int k = 0; columns.size() < m; k++) {
            var input = inputs.get(k);
            var u = input.copy();

            for (var c : columns) {
                u.subtractInPlace(c.scaled(c.dotProduct(input)));
            }

            if (u.squaredLength() <= EPSILON) continue;

            u.normaliseInPlace();
            columns.add(u);
        }

        var q = ArrayMatrix.ofColumns(columns);
        var r1 = new ArrayMatrix(n, n);

        for (int row = 0; row < n; row++) {
            for (int col = row; col < n; col++) {
                r1.mset(row, col, columns.get(row).dotProduct(inputs.get(col)));
            }
        }

        var r = (ArrayMatrix) Matrix.rbind(r1, new ArrayMatrix(n, m - n));
        return new QrDecomposition(q, r, r1);
    }

    public static Vector solve(Matrix a, Vector b) {
        int m = a.rowCount();
        int n = a.columnCount();

        if (b.dimension() != m) throw new IllegalArgumentException("Incompatible dimensions");

        if (m < n) {
            var at = a.transpose();
            var qr = decompose(at);
            var r1t = qr.r1.transpose();

            var out = new double[n];
            for (int k = 0; k < m; k++) {
                double val = b.get(k);

                for (int j = 0; j < k; j++) {
                    val -= out[j] * r1t.mget(k, j);
                }

                val /= r1t.mget(k, k);
                out[k] = val;
            }

            return qr.q.multiply(new Vector(out));
        } else {
            var qr = decompose(a);
            var q1 = m == n
                ? qr.q
                : ArrayMatrix.ofColumns(qr.q.columns().subList(0, n).stream().map(Vector::new).toList());
            var qtb = q1.transpose().multiply(b);

            var out = new double[n];
            for (int k = n - 1; k >= 0; k--) {
                double val = qtb.get(k);

                for (int j = n - 1; j > k; j--) {
                    val -= out[j] * qr.r.mget(k, j);
                }

                val /= qr.r.mget(k, k);
                out[k] = val;
            }

            return new Vector(out);
        }
    }
}
