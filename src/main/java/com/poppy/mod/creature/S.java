package com.poppy.mod.creature;

import com.poppy.mod.creature.CreatureDef.Part;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Sculpting kit for creature models: balls, spline tubes, skins and emblems instead of boxes. Lengths are free units, scaled so `total` units = the creature's height.
 * '#' in a name = mirrored L/R pair, written for the right (+x) side. Modifiers (rot, on, glow...) act on the part(s) just added.
 */
final class S {
    static final float N = Float.NaN;
    static final int FUR = 1, FELT = 2, PLASTIC = 3, METAL = 4, SHAG = 5, YARN = 6, HAIR = 7, CURL = 8, ROPE = 9;
    final CreatureDef d; final float k; int mat = FELT;
    private final List<Part> last = new ArrayList<>();
    S(CreatureDef d, float total) { this.d = d; k = d.h * 16 / total; }

    S m(int mat) { this.mat = mat; return this; }
    Part get(String n) { for (Part p : d.parts) if (p.name.equals(n)) return p; throw new IllegalStateException(d.id + ": no part " + n); }

    private interface Make { Part of(String n, String par, int side); }
    private S add(String n, String par, Make f) {
        last.clear();
        for (int s : n.contains("#") ? new int[]{-1, 1} : new int[]{0}) {
            String c = s < 0 ? "L" : "R"; Part p = f.of(n.replace("#", c), par == null ? null : par.replace("#", c), s == 0 ? 1 : s);
            p.mat = mat; d.parts.add(p); last.add(p);
        }
        return this;
    }

    /** Ellipsoid with radii, centred at pivot + (cx,cy,cz). */
    S ball(String n, String par, float px, float py, float pz, float rx, float ry, float rz, float cx, float cy, float cz, int col) {
        return add(n, par, (a, b, s) -> { Part p = new Part(a, b, s * px * k, py * k, pz * k, 2 * rx * k, 2 * ry * k, 2 * rz * k, s * cx * k, cy * k, cz * k, col); p.shape = Shapes.BALL; return p; });
    }
    S ball(String n, String par, float px, float py, float pz, float rx, float ry, float rz, int col) { return ball(n, par, px, py, pz, rx, ry, rz, 0, 0, 0, col); }
    S box(String n, String par, float px, float py, float pz, float w, float h, float dd, float cx, float cy, float cz, int col) {
        return add(n, par, (a, b, s) -> new Part(a, b, s * px * k, py * k, pz * k, w * k, h * k, dd * k, s * cx * k, cy * k, cz * k, col));
    }
    /** Smooth tube through x,y,z,radius rows; an N,N,N,N row starts another tube in the same part. */
    S tube(String n, String par, float px, float py, float pz, int col, float... g) {
        return add(n, par, (a, b, s) -> raw(a, b, s * px * k, py * k, pz * k, col, scaled(g, s)));
    }
    private float[] scaled(float[] g, int s) { float[] r = new float[g.length]; for (int i = 0; i < g.length; i++) r[i] = g[i] * k * (i % 4 == 0 ? s : 1); return r; }
    private static Part raw(String n, String par, float px, float py, float pz, int col, float[] g) {
        float[] lo = {1e9f, 1e9f, 1e9f}, hi = {-1e9f, -1e9f, -1e9f};
        for (int i = 0; i < g.length; i += 4) if (!Float.isNaN(g[i])) for (int c = 0; c < 3; c++) { lo[c] = Math.min(lo[c], g[i + c] - g[i + 3]); hi[c] = Math.max(hi[c], g[i + c] + g[i + 3]); }
        Part p = new Part(n, par, px, py, pz, hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2], (hi[0] + lo[0]) / 2, (hi[1] + lo[1]) / 2, (hi[2] + lo[2]) / 2, col);
        p.shape = Shapes.TUBE; p.geo = g; return p;
    }
    /** Upright body of revolution from y,radius pairs. */
    S lathe(String n, String par, float px, float py, float pz, int col, float... yr) {
        float[] g = new float[yr.length * 2]; for (int i = 0; i < yr.length / 2; i++) { g[i * 4 + 1] = yr[i * 2]; g[i * 4 + 3] = yr[i * 2 + 1]; }
        return tube(n, par, px, py, pz, col, g);
    }
    /** Raised cord lying on the parent's surface through a,b rows (degrees on balls; see Shapes.surf). N,N starts another cord. */
    S cord(String n, String par, int col, float r, float... ab) { return cordUp(n, par, col, r, r * 0.25f, ab); }
    S cordUp(String n, String par, int col, float r, float lift, float... ab) {
        return add(n, par, (a, b, s) -> {
            Part q = get(b); float[] g = new float[ab.length * 2], o = new float[6];
            for (int i = 0; i < ab.length / 2; i++) { if (Float.isNaN(ab[i * 2])) { Arrays.fill(g, i * 4, i * 4 + 4, N); continue; } Shapes.surf(q, s * ab[i * 2] * u(q), ab[i * 2 + 1] * v(q), lift * k, o); System.arraycopy(o, 0, g, i * 4, 3); g[i * 4 + 3] = r * k; }
            return raw(a, b, 0, 0, 0, col, g);
        });
    }
    /** Hair combed over a ball: `count` flat locks spread over guide lines (a,b rows, all with the same number of points), thick in the middle and pointed at the tip. */
    S locks(String n, String par, int col, float r, int count, float lift, float[]... lines) {
        return add(n, par, (a, b, s) -> {
            Part q = get(b); int m = lines[0].length / 2, w = (m + 1) * 4; float[] g = new float[count * w], o = new float[6]; java.util.Random rnd = new java.util.Random(n.hashCode());
            for (int i = 0; i < count; i++) {
                float t = count == 1 ? 0 : i * (lines.length - 1f) / (count - 1); int e = Math.min(lines.length - 2, (int) t); float f = t - e, big = 0.8f + 0.4f * rnd.nextFloat(), da = (rnd.nextFloat() - 0.5f) * 5, db = (rnd.nextFloat() - 0.6f) * 9;
                for (int j = 0; j < m; j++) {
                    float u = j / (m - 1f), A = lines[e][j * 2] + (lines[e + 1][j * 2] - lines[e][j * 2]) * f + da * u, B = lines[e][j * 2 + 1] + (lines[e + 1][j * 2 + 1] - lines[e][j * 2 + 1]) * f + db * u * u;
                    Shapes.surf(q, s * A * u(q), B * v(q), (lift + (i % 2 == 0 ? 0 : r * 0.35f)) * k, o); System.arraycopy(o, 0, g, i * w + j * 4, 3); g[i * w + j * 4 + 3] = r * k * big * (u < 0.35f ? 0.6f + u * 1.15f : 1 - (u - 0.35f) * 1.45f + 0.001f);
                }
                Arrays.fill(g, i * w + m * 4, i * w + w, N);
            }
            return raw(a, b, 0, 0, 0, col, g);
        });
    }
    static float[] row(float... ab) { return ab; }
    private float u(Part q) { return q.shape == Shapes.BOX ? k : 1; }
    private float v(Part q) { return q.shape == Shapes.BALL ? 1 : k; }
    /** Thin skin on the parent's surface: rows a, top, bottom (left to right). */
    S skin(String n, String par, int col, float... atb) {
        return add(n, par, (a, b, s) -> {
            Part q = get(b); int c = atb.length / 3; float[] g = new float[atb.length];
            for (int i = 0; i < c; i++) { int j = s < 0 ? c - 1 - i : i; g[i * 3] = s * atb[j * 3] * u(q); g[i * 3 + 1] = atb[j * 3 + 1] * v(q); g[i * 3 + 2] = atb[j * 3 + 2] * v(q); }
            long under = d.parts.stream().filter(e -> e.shape == Shapes.PATCH && e.parent.equals(b)).count(); // later skins lie on top of earlier ones
            Part p = new Part(a, b, 0, 0, 0, 0, 0, 0, 0, 0, (0.08f + 0.05f * under) * Math.max(0.35f, Math.min(1, k * 1.4f)), col); p.shape = Shapes.PATCH; p.geo = g; return p;
        });
    }
    /** Oval spot centred at a,b with half sizes ra,rb. */
    S spot(String n, String par, int col, float a, float b, float ra, float rb) {
        int c = 9; float[] g = new float[c * 3];
        for (int i = 0; i < c; i++) { double t = Math.PI * i / (c - 1); float h = rb * (float) Math.sin(t); g[i * 3] = a - ra * (float) Math.cos(t); g[i * 3 + 1] = b + h; g[i * 3 + 2] = b - h; }
        return skin(n, par, col, g);
    }
    /** Spikes growing out of the parent's surface: rows a, b, length; lean = how much they follow -y (teeth: + down, - up) instead of the surface normal. */
    S teeth(String n, String par, int col, float r, float lean, float... abl) { return grown(n, par, col, r, lean, 0.62f, 0.02f, abl); }
    /** Blunt human teeth, same rows. */
    S pegs(String n, String par, int col, float r, float lean, float... abl) { return grown(n, par, col, r, lean, 1.04f, 0.92f, abl).flat(); }
    S grown(String n, String par, int col, float r, float lean, float mid, float tip, float... abl) {
        return add(n, par, (a, b, s) -> {
            Part q = get(b); int c = abl.length / 3; float[] g = new float[c * 16], o = new float[6];
            for (int i = 0; i < c; i++) {
                float L = abl[i * 3 + 2] * k, m = 1 - Math.abs(lean); Shapes.surf(q, s * abl[i * 3] * u(q), abl[i * 3 + 1] * v(q), 0, o);
                for (int j = 0; j < 3; j++) { float t = j * 0.5f; for (int e = 0; e < 3; e++) g[i * 16 + j * 4 + e] = o[e] + o[3 + e] * (L * t * m + r * k * 0.3f) - (e == 1 ? L * t * lean : 0); g[i * 16 + j * 4 + 3] = r * k * (j == 0 ? 1 : j == 1 ? mid : tip); }
                Arrays.fill(g, i * 16 + 12, i * 16 + 16, N);
            }
            return raw(a, b, 0, 0, 0, col, g);
        });
    }
    /** Domed emblem from an outline around 0,0. */
    S prism(String n, String par, float px, float py, float pz, float depth, int col, float... xy) {
        return add(n, par, (a, b, s) -> { float[] g = new float[xy.length]; float w = 0, h = 0; for (int i = 0; i < g.length; i++) { g[i] = xy[i] * k * (i % 2 == 0 ? s : 1); if (i % 2 == 0) w = Math.max(w, Math.abs(g[i])); else h = Math.max(h, Math.abs(g[i])); }
            Part p = new Part(a, b, s * px * k, py * k, pz * k, 2 * w, 2 * h, depth * k, 0, 0, 0, col); p.shape = Shapes.PRISM; p.geo = g; return p; });
    }
    static float[] star(float R, float r, int pts) { float[] g = new float[pts * 4]; for (int i = 0; i < pts * 2; i++) { double t = Math.PI * i / pts; float q = i % 2 == 0 ? R : r; g[i * 2] = (float) Math.sin(t) * q; g[i * 2 + 1] = (float) Math.cos(t) * q; } return g; }
    static float[] heart(float R) { float[] g = new float[32]; for (int i = 0; i < 16; i++) { double t = Math.PI * 2 * i / 16; g[i * 2] = (float) (Math.pow(Math.sin(t), 3)) * R; g[i * 2 + 1] = (float) (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 16f * R; } return g; }
    /** Coil spring rows from (0,0,0) down to -len. */
    static float[] coil(float len, float R, float wire, int turns) { int c = turns * 7 + 1; float[] g = new float[c * 4]; for (int i = 0; i < c; i++) { double t = Math.PI * 2 * i / 7; g[i * 4] = (float) Math.cos(t) * R; g[i * 4 + 1] = -len * i / (c - 1); g[i * 4 + 2] = (float) Math.sin(t) * R; g[i * 4 + 3] = wire; } return g; }

    // ---- modifiers
    /** Rest rotation; y and z mirror on the left. */
    S rot(float x, float y, float z) { for (Part p : last) { int s = last.size() == 2 && p == last.get(0) ? -1 : 1; p.rx = x; p.ry = s * y; p.rz = s * z; } return this; }
    /** Move the part onto its parent's surface at a,b and turn its front (-z) outward. */
    S on(float a, float b, float lift) {
        for (int i = 0; i < last.size(); i++) {
            Part p = last.get(i), q = get(p.parent); int s = last.size() == 2 && i == 0 ? -1 : 1; float[] o = new float[6]; Shapes.surf(q, s * a * u(q), b * v(q), lift * k, o);
            float in = p.name.startsWith("eyeW") ? 0.55f : 1; // white eyeballs look ahead, not sideways
            p.px = o[0]; p.py = o[1]; p.pz = o[2]; p.rx = (float) Math.asin(o[4]) * in; p.ry = (float) Math.atan2(-o[3], -o[5]) * in;
        }
        return this;
    }
    /** Extra roll on top of on(): a > 0 slants the inner end down (angry). */
    S tilt(float a) { for (int i = 0; i < last.size(); i++) last.get(i).rz = (last.size() == 2 && i == 0 ? -1 : 1) * a; return this; }
    /** Belly panel on an upright "body". */
    S belly(int col) { return skin("belly", "body", col, -52, 9, 6, -40, 15, 1.5f, -22, 20, 0, 0, 22, -0.5f, 22, 20, 0, 40, 15, 1.5f, 52, 9, 6); }
    S glow() { for (Part p : last) p.glow = true; return this; }
    S det() { for (Part p : last) p.detail = true; return this; }
    S when(int w) { for (Part p : last) p.when = w; return this; }
    S fur(float len) { for (Part p : last) p.fur = len * k; return this; }
    S pear(float k) { for (Part p : last) p.pear = k; return this; }
    /** Turns a skin on a ball into a hollow of this depth. */
    S bowl(float depth) { for (Part p : last) p.bowl = depth * k; return this; }
    S flat() { for (Part p : last) p.flat = true; return this; }
    /** Tube cross-section stretch in x and z. */
    S sq(float x, float z) { for (Part p : last) { p.sqx = x; p.sqz = z; p.w *= x; p.cx *= x; p.d *= z; p.cz *= z; } return this; }
    S walk(float amp, float phase) { for (int i = 0; i < last.size(); i++) { last.get(i).walkAmp = amp; last.get(i).walkPhase = phase + (last.size() == 2 && i == 1 ? Canon.PI : 0); } return this; }
    S sway(float amp, float speed, float phase, int axis) { for (Part p : last) { p.swayAmp = amp; p.swaySpeed = speed; p.swayPhase = phase; p.swayAxis = axis; } return this; }
}
