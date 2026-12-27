package com.poppy.mod.creature;

import com.poppy.mod.creature.CreatureDef.Part;

/** Geometry shared by the model builder and the client baker: spline sampling and "where is the surface of this part". */
public final class Shapes {
    public static final int BOX = 0, BALL = 1, TUBE = 2, PATCH = 3, PRISM = 4;

    /** Catmull-Rom through rows of `s` floats; row i, fraction t. Ends are clamped. */
    public static void spline(float[] g, int s, int from, int to, int i, float t, float[] o) {
        int a = Math.max(from, i - 1) * s, b = i * s, c = Math.min(to, i + 1) * s, d = Math.min(to, i + 2) * s;
        float t2 = t * t, t3 = t2 * t;
        for (int k = 0; k < s; k++) o[k] = 0.5f * (2 * g[b + k] + (g[c + k] - g[a + k]) * t + (2 * g[a + k] - 5 * g[b + k] + 4 * g[c + k] - g[d + k]) * t2 + (3 * g[b + k] - g[a + k] - 3 * g[c + k] + g[d + k]) * t3);
    }

    /**
     * Point (o[0..2]) and normal (o[3..5]) on a part, in its own space. Ball: a = degrees round from the front centre (+ = its right), b = degrees up.
     * Upright tube: a = degrees round, b = height px. Box: a, b = x, y px on the front face.
     */
    public static void surf(Part q, float a, float b, float lift, float[] o) {
        double t = Math.toRadians(a), f = Math.toRadians(b);
        if (q.shape == BALL) {
            float x = (float) (Math.sin(t) * Math.cos(f)), y = (float) Math.sin(f), z = (float) (-Math.cos(t) * Math.cos(f)), s = 1 - q.pear * y;
            put(o, q.cx, q.cy, q.cz, x * s * q.w / 2, y * q.h / 2, z * s * q.d / 2, x / q.w / s, (y + (1 - y * y) * q.pear / s) / q.h, z / q.d / s, lift);
        } else if (q.shape == TUBE) {
            float[] r = ring(q, b); float sx = (float) Math.sin(t), cz = (float) -Math.cos(t);
            put(o, r[0] * q.sqx, b, r[2] * q.sqz, sx * r[3] * q.sqx, 0, cz * r[3] * q.sqz, sx / q.sqx, -r[4], cz / q.sqz, lift);
        } else put(o, a, b, q.cz - q.d / 2, 0, 0, 0, 0, 0, -1, lift);
    }
    private static void put(float[] o, float cx, float cy, float cz, float x, float y, float z, float nx, float ny, float nz, float lift) {
        float l = (float) (1 / Math.sqrt(nx * nx + ny * ny + nz * nz)); nx *= l; ny *= l; nz *= l;
        o[0] = cx + x + nx * lift; o[1] = cy + y + ny * lift; o[2] = cz + z + nz * lift; o[3] = nx; o[4] = ny; o[5] = nz;
    }

    /** Centre, radius and radius slope of an upright tube at height y (dense search along the first spline). */
    private static float[] ring(Part q, float y) {
        int n = 0; while (n * 4 < q.geo.length && !Float.isNaN(q.geo[n * 4])) n++;
        float[] best = null, c = new float[4], p = null; float bd = 1e9f;
        for (int i = 0; i + 1 < n; i++) for (int k = 0; k <= 12; k++) {
            spline(q.geo, 4, 0, n - 1, i, k / 12f, c);
            float e = Math.abs(c[1] - y);
            if (e < bd) { bd = e; float dy = p == null ? 0 : c[1] - p[1]; best = new float[]{c[0], c[1], c[2], Math.max(0, c[3]), Math.abs(dy) < 1e-4f ? 0 : (c[3] - p[3]) / dy}; }
            p = c.clone();
        }
        return best;
    }

    /** Inverse of surf for patches: is this point (part space) under the patch? */
    public static boolean under(Part q, Part patch, float x, float y, float z) {
        float a, b;
        if (q.shape == BALL) { float Y = (y - q.cy) / q.h, s = Math.max(0.2f, 1 - q.pear * Y * 2), X = (x - q.cx) / q.w / s, Z = (z - q.cz) / q.d / s; a = (float) Math.toDegrees(Math.atan2(X, -Z)); b = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, Y / Math.sqrt(X * X + Y * Y + Z * Z))))); }
        else if (q.shape == TUBE) { a = (float) Math.toDegrees(Math.atan2(x / q.sqx, -z / q.sqz)); b = y; }
        else { if (z > q.cz) return false; a = x; b = y; }
        float[] g = patch.geo; int n = g.length / 3;
        if (a < g[0] || a > g[(n - 1) * 3]) return false;
        for (int i = 0; i + 1 < n; i++) if (a <= g[i * 3 + 3]) { float t = (a - g[i * 3]) / Math.max(1e-4f, g[i * 3 + 3] - g[i * 3]); return b < g[i * 3 + 1] + (g[i * 3 + 4] - g[i * 3 + 1]) * t && b > g[i * 3 + 2] + (g[i * 3 + 5] - g[i * 3 + 2]) * t; }
        return false;
    }
    private Shapes() {}
}
