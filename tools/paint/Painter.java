package com.poppy.mod.client;

import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.creature.CreatureDef.Part;
import com.poppy.mod.creature.Creatures;
import com.poppy.mod.creature.Faces;
import com.poppy.mod.creature.Shapes;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Draws every face painting of Faces into skin_atlas.png below the material tiles (run tools/paint.sh).
 * Coordinates while drawing: heads in degrees (a to the creature's right, b up; the same numbers the sculpts use), eyes -1..1, mouths and teeth 0..1 with y up.
 */
final class Painter {
    static BufferedImage atlas;
    final int w, h; final float x0, y0, x1, y1; final float[] c; final String key; final Random rnd; CreatureDef d; Part head;

    Painter(String key, int w, int h, float x0, float y0, float x1, float y1) { this.key = key; this.w = w; this.h = h; this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1; c = new float[w * h * 3]; rnd = new Random(key.hashCode()); }

    // ---- masks: grey drawings, optionally blurred (blur in drawing units)
    interface Ink { void draw(Graphics2D g); }
    float[] mask(double blur, Ink ink) {
        int s = 2; BufferedImage im = new BufferedImage(w * s, h * s, BufferedImage.TYPE_BYTE_GRAY); Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); g.setColor(Color.WHITE);
        g.scale(w * s / (x1 - x0), h * s / (y1 - y0)); g.translate(-x0, -y0); ink.draw(g); g.dispose();
        byte[] p = ((java.awt.image.DataBufferByte) im.getRaster().getDataBuffer()).getData(); float[] m = new float[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int i = (y * s) * w * s + x * s; m[y * w + x] = ((p[i] & 255) + (p[i + 1] & 255) + (p[i + w * s] & 255) + (p[i + w * s + 1] & 255)) / 1020f; }
        return blur > 0 ? soft(m, blur * w / (x1 - x0)) : m;
    }
    /** Three box blurs = nearly gaussian. */
    float[] soft(float[] m, double px) { int r = Math.max(1, (int) Math.round(px)); for (int k = 0; k < 3; k++) { m = box(m, r, true); m = box(m, r, false); } return m; }
    private float[] box(float[] m, int r, boolean hor) {
        float[] o = new float[m.length]; int A = hor ? h : w, B = hor ? w : h, sa = hor ? w : 1, sb = hor ? 1 : w;
        for (int a = 0; a < A; a++) { float s = 0; for (int k = -r; k <= r; k++) s += m[a * sa + Math.max(0, Math.min(B - 1, k)) * sb];
            for (int b = 0; b < B; b++) { o[a * sa + b * sb] = s / (2 * r + 1); s += m[a * sa + Math.min(B - 1, b + r + 1) * sb] - m[a * sa + Math.max(0, b - r) * sb]; } }
        return o;
    }
    static Shape ell(double x, double y, double rx, double ry) { return new Ellipse2D.Double(x - rx, y - ry, 2 * rx, 2 * ry); }
    /** Smooth curve through x,y pairs. */
    static Path2D curve(boolean close, double... p) {
        Path2D q = new Path2D.Double(); int n = p.length / 2; q.moveTo(p[0], p[1]);
        for (int i = 0; i < (close ? n : n - 1); i++) { int a = close ? (i + n - 1) % n : Math.max(0, i - 1), b = i, e = close ? (i + 1) % n : i + 1, f = close ? (i + 2) % n : Math.min(n - 1, i + 2);
            q.curveTo(p[b * 2] + (p[e * 2] - p[a * 2]) / 6, p[b * 2 + 1] + (p[e * 2 + 1] - p[a * 2 + 1]) / 6, p[e * 2] - (p[f * 2] - p[b * 2]) / 6, p[e * 2 + 1] - (p[f * 2 + 1] - p[b * 2 + 1]) / 6, p[e * 2], p[e * 2 + 1]); }
        if (close) q.closePath(); return q;
    }
    static void line(Graphics2D g, double width, double... p) { g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(curve(false, p)); }
    /** Fractal value noise 0..1 at `freq` cells per drawing unit. */
    float[] noise(double fx, double fy, int oct, int seed) {
        float[] m = new float[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { double X = (x0 + (x1 - x0) * x / w) * fx + 1000, Y = (y0 + (y1 - y0) * y / h) * fy + 1000, v = 0, a = 1, t = 0; for (int o = 0; o < oct; o++) { v += a * val(X, Y, seed + o); t += a; a *= 0.5; X *= 2.03; Y *= 2.03; } m[y * w + x] = (float) (v / t); }
        return m;
    }
    private static double val(double x, double y, int s) { int i = (int) Math.floor(x), j = (int) Math.floor(y); double u = x - i, v = y - j; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); return (hash(i, j, s) * (1 - u) + hash(i + 1, j, s) * u) * (1 - v) + (hash(i, j + 1, s) * (1 - u) + hash(i + 1, j + 1, s) * u) * v; }
    static double hash(int x, int y, int s) { int n = x * 374761393 + y * 668265263 + s * 1274126177; n = (n ^ n >>> 13) * 1274126177; return ((n ^ n >>> 16) & 0xffffff) / (double) 0xffffff; }
    float[] cut(float[] n, double lo, double hi) { float[] m = new float[n.length]; for (int i = 0; i < m.length; i++) { double t = Math.max(0, Math.min(1, (n[i] - lo) / (hi - lo))); m[i] = (float) (t * t * (3 - 2 * t)); } return m; }
    float[] and(float[] a, float[] b) { float[] m = a.clone(); for (int i = 0; i < m.length; i++) m[i] *= b[i]; return m; }

    // ---- paint
    Painter fill(int rgb) { for (int i = 0; i < w * h; i++) for (int k = 0; k < 3; k++) c[i * 3 + k] = ch(rgb, k); return this; }
    static float ch(int rgb, int k) { return (rgb >> 16 - 8 * k & 255) / 255f; }
    /** Opaque-ish paint. */
    Painter over(int rgb, double k, float[] m) { for (int i = 0; i < w * h; i++) { float a = (float) Math.min(1, m[i] * k); if (a > 0) for (int e = 0; e < 3; e++) c[i * 3 + e] += (ch(rgb, e) - c[i * 3 + e]) * a; } return this; }
    /** Glaze: multiplies, so texture shows through. */
    Painter glaze(int rgb, double k, float[] m) { for (int i = 0; i < w * h; i++) { float a = (float) Math.min(1, m[i] * k); if (a > 0) for (int e = 0; e < 3; e++) c[i * 3 + e] *= 1 + (ch(rgb, e) - 1) * a; } return this; }
    Painter light(int rgb, double k, float[] m) { for (int i = 0; i < w * h; i++) { float a = (float) (m[i] * k); for (int e = 0; e < 3; e++) c[i * 3 + e] = 1 - (1 - Math.min(1, c[i * 3 + e])) * (1 - Math.min(1, a * ch(rgb, e))); } return this; }
    /** Treat the mask as height lit from above. */
    Painter emboss(double k, float[] m) { for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { float s = (m[Math.max(0, y - 1) * w + x] - m[Math.min(h - 1, y + 1) * w + x]) + 0.4f * (m[y * w + Math.max(0, x - 1)] - m[y * w + Math.min(w - 1, x + 1)]); for (int e = 0; e < 3; e++) c[(y * w + x) * 3 + e] *= (float) Math.max(0.3, 1 + k * s); } return this; }
    /** Mean colour, for shadows that stay in key. */
    int shade(int rgb, double k) { float t = Math.max(ch(rgb, 0), Math.max(ch(rgb, 1), ch(rgb, 2))) + 1e-3f; int o = 0; for (int e = 0; e < 3; e++) o = o << 8 | (int) (255 * Math.min(1, k * (0.35 + 0.65 * Math.pow(ch(rgb, e) / t, 0.7)))); return o; }

    // ---- small vocabulary
    Painter glow(int rgb, double k, double blur, double... e) { return glaze(rgb, k, mask(blur, g -> { for (int i = 0; i < e.length; i += 4) g.fill(ell(e[i], e[i + 1], e[i + 2], e[i + 3])); })); }
    /** Same on both sides: a,b,ra,rb. */
    Painter pair(int rgb, double k, double blur, double a, double b, double ra, double rb) { return glow(rgb, k, blur, a, b, ra, rb, -a, b, ra, rb); }
    /** Fold in cloth or skin: dark groove with a lit lower lip, mirrored. */
    Painter fold(double k, double width, double... p) { double[] q = p.clone(); for (int i = 0; i < q.length; i += 2) q[i] = -q[i]; return crease(k, width, p).crease(k, width, q); }
    Painter crease(double k, double width, double... p) { float[] m = mask(width * 0.45, g -> line(g, width, p)); return glaze(0x5a4650, k, m).emboss(-k * 2.2, m); }
    Painter crack(int rgb, double width, double a, double b, double dir, double len) {
        List<double[]> seg = new ArrayList<>(); grow(seg, a, b, dir, len, 0);
        return glaze(rgb, 0.85, mask(0, g -> { for (double[] s : seg) { g.setStroke(new BasicStroke((float) (width * s[4]), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Double(s[0], s[1], s[2], s[3])); } })).light(0xffffff, 0.16, mask(0, g -> { g.translate(0, -width); for (double[] s : seg) { g.setStroke(new BasicStroke((float) (width * s[4] * 0.8))); g.draw(new Line2D.Double(s[0], s[1], s[2], s[3])); } }));
    }
    private void grow(List<double[]> o, double a, double b, double dir, double len, int gen) { int n = 7; for (int i = 0; i < n; i++) { dir += (rnd.nextDouble() - 0.5) * 1.1; double A = a + Math.cos(dir) * len / n, B = b + Math.sin(dir) * len / n; o.add(new double[]{a, b, A, B, 1 - i * 0.11}); a = A; b = B; if (gen < 2 && rnd.nextDouble() < 0.34) grow(o, a, b, dir + (rnd.nextBoolean() ? 0.9 : -0.9), len * 0.42, gen + 1); } }
    /** Dashed thread along a curve, puckering the cloth. */
    Painter stitch(int thread, double width, double gap, double... p) {
        crease(0.5, width * 2.4, p); float[] m = mask(0, g -> { g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{(float) (gap * 0.55), (float) (gap * 0.75)}, 0)); g.draw(curve(false, p)); });
        return glaze(0x201418, 0.5, shift(m, 0, -1)).over(thread, 0.95, m).emboss(0.6, m);
    }
    float[] shift(float[] m, int dx, int dy) { float[] o = new float[m.length]; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) o[y * w + x] = m[Math.max(0, Math.min(h - 1, y - dy)) * w + Math.max(0, Math.min(w - 1, x - dx))]; return o; }
    /** Drips running down from b with random lengths. */
    Painter drips(int rgb, double k, double a0, double a1, double b, int n, double len, double wid) { double[][] p = new double[n][]; for (int i = 0; i < n; i++) p[i] = new double[]{a0 + (a1 - a0) * (i + rnd.nextDouble()) / n, len * (0.25 + 0.75 * rnd.nextDouble()), wid * (0.5 + rnd.nextDouble())};
        return glaze(rgb, k, mask(0.25, g -> { for (double[] q : p) { line(g, q[2], q[0], b, q[0] + 0.4, b - q[1] * 0.5, q[0], b - q[1]); g.fill(ell(q[0], b - q[1], q[2] * 0.8, q[2] * 1.1)); } })); }
    Painter specks(int rgb, double k, int n, double size, double a, double b, double ra, double rb) { double[][] p = new double[n][]; for (int i = 0; i < n; i++) { double t = rnd.nextDouble() * 6.28, r = Math.sqrt(rnd.nextDouble()); p[i] = new double[]{a + Math.cos(t) * r * ra, b + Math.sin(t) * r * rb, size * (0.5 + rnd.nextDouble())}; } return glaze(rgb, k, mask(0, g -> { for (double[] q : p) g.fill(ell(q[0], q[1], q[2], q[2])); })); }
    /** Dirt: warm brown clouds, denser low down. */
    Painter grime(int rgb, double k, int seed) { float[] n = cut(noise(1 / 26.0, 1 / 20.0, 5, seed), 0.46, 0.72); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) n[y * w + x] *= 1.15f - 0.6f * y / h; return glaze(rgb, k, n); }
    /** Everything stays inside the front of the head: fade the art towards the seam so it meets the plain material behind. */
    Painter scratch(int n, double len, int rgb, double k) { double[][] p = new double[n][]; for (int i = 0; i < n; i++) { double a = (rnd.nextDouble() - 0.5) * 140, b = (rnd.nextDouble() - 0.4) * 110, t = rnd.nextDouble() * 3.14, l = len * (0.3 + rnd.nextDouble()); p[i] = new double[]{a, b, a + Math.cos(t) * l * 0.5 + 0.6, b + Math.sin(t) * l * 0.5, a + Math.cos(t) * l, b + Math.sin(t) * l}; } float[] m = mask(0, g -> { for (double[] q : p) line(g, 0.35, q); }); return glaze(rgb, k, m).light(0xffffff, k * 0.25, shift(m, 0, -1)); }

    // ---------------------------------------------------------------- heads
    Rig rig;
    /** The head's own material and colour, so the painting continues seamlessly into the unpainted back. */
    void base() {
        int t = Mesh.tileOf(head.mat), tx = t % 8 * 256, ty = t / 8 * 256; float br = Mesh.BRIGHT[head.mat], top = Math.max(1, Math.max(head.color >> 16 & 255, Math.max(head.color >> 8 & 255, head.color & 255))); br = Math.min(br, 262f / top);
        double ku = head.w * Math.PI / 360 / rig.tile * 256, kv = head.h * Math.PI / 360 / rig.tile * 256;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { double a = x0 + (x1 - x0) * x / w, b = y0 + (y1 - y0) * y / h; int u = Math.floorMod((int) Math.floor(a * Math.cos(Math.toRadians(b)) * ku), 256), v = Math.floorMod((int) Math.floor(b * kv), 256); float f = (atlas.getRGB(tx + u, ty + v) >> 8 & 255) / 255f * br; for (int e = 0; e < 3; e++) c[(y * w + x) * 3 + e] = Math.min(1, ch(head.color, e) * f); }
    }
    /** Head space point -> degrees and relative height above the surface. */
    double[] at(float x, float y, float z) { double Y = (y - head.cy) / head.h * 2, s = 1 - head.pear * Math.max(-1, Math.min(1, Y)), X = (x - head.cx) / head.w * 2 / s, Z = (z - head.cz) / head.d * 2 / s, r = Math.sqrt(X * X + Y * Y + Z * Z); return new double[]{Math.toDegrees(Math.atan2(X, -Z)), Math.toDegrees(Math.asin(Y / r)), r}; }
    /** Rows of a surface tube or patch as one path in degrees. */
    List<double[]> rows(Part p) { List<double[]> o = new ArrayList<>(); List<Double> cur = new ArrayList<>(); for (int i = 0; i <= p.geo.length; i += 4) { if (i == p.geo.length || Float.isNaN(p.geo[i])) { if (cur.size() > 2) o.add(cur.stream().mapToDouble(v -> v).toArray()); cur = new ArrayList<>(); continue; } double[] q = at(p.geo[i], p.geo[i + 1], p.geo[i + 2]); cur.add(q[0]); cur.add(q[1]); } return o; }
    static Path2D area(Part p) { int n = p.geo.length / 3; double[] t = new double[n * 2], u = new double[n * 2]; for (int i = 0; i < n; i++) { t[i * 2] = p.geo[i * 3]; t[i * 2 + 1] = p.geo[i * 3 + 1]; int j = n - 1 - i; u[i * 2] = p.geo[j * 3]; u[i * 2 + 1] = p.geo[j * 3 + 2]; } Path2D q = curve(false, t); q.append(curve(false, u), true); q.closePath(); return q; }
    static double thick(Part p) { double r = 0; int n = 0; for (int i = 3; i < p.geo.length; i += 4) if (!Float.isNaN(p.geo[i])) { r += p.geo[i]; n++; } return r / Math.max(1, n); }
    /** Soft contact shadow around every eye, lip, nose and horn sitting on the skull. */
    void contact(double k) {
        Rig.Node hn = rig.by.get(head.name); double deg = 114.6 / head.h;
        Ink ink = g -> { for (Rig.Node n : rig.by.values()) { Part p = n.p; if (p == head || p.when == 2 || p.detail) continue; boolean on = false; for (Rig.Node a = n.parent; a != null; a = a.parent) on |= a == hn; if (!on) continue;
            if (p.shape == Shapes.PATCH) { if (p.parent.equals(head.name) && p.name.matches("grin|maw|socket.*|eyeHole.*|eye[LR]")) { g.setStroke(new BasicStroke(3.5f)); g.draw(area(p)); g.fill(area(p)); } continue; }
            Matrix4f m = new Matrix4f(hn.inv).mul(n.rest); Vector3f v = m.transformPosition(new Vector3f(p.cx, p.cy, p.cz)); double[] q = at(v.x, v.y, v.z); if (Math.abs(q[0]) > 86 || q[2] > 1.7) continue;
            if (p.shape == Shapes.BALL || p.shape == Shapes.BOX || p.shape == Shapes.PRISM) { double r = Math.max(0.2, Math.cos(Math.toRadians(q[1]))); if (q[2] < 1.45) g.fill(ell(q[0], q[1] - 1.5, p.w / 2 * 114.6 / head.w / r + 2.6, p.h / 2 * deg + 2.6)); }
            else if (p.parent.equals(head.name) && p.name.matches("(lip|brow|gum|lash|socketRim|eyeRim|nose|smile|fringe|whisker).*")) for (double[] r : rows(p)) line(g, thick(p) * 2 * deg + 3, r);
            else { int i = 0; for (; i < p.geo.length && !Float.isNaN(p.geo[i]); i += 4) { Vector3f e = m.transformPosition(new Vector3f(p.geo[i], p.geo[i + 1], p.geo[i + 2])); double[] r = at(e.x, e.y, e.z); if (r[2] < 1.12 + p.geo[i + 3] / head.w * 2 && Math.abs(r[0]) < 86) g.fill(ell(r[0], r[1], p.geo[i + 3] * deg + 2, p.geo[i + 3] * deg + 2)); } } } };
        int s = shade(head.color, 0.5); glaze(s, 0.75 * k, mask(6, ink)); glaze(s, 0.8 * k, mask(1.6, ink));
    }
    /** Broad modelling: crown lit, jaw in shade; nothing near the seam. */
    void form(double k) { float[] lo = mask(16, g -> g.fill(new Rectangle2D.Double(-66, -90, 132, 44))), hi = mask(14, g -> g.fill(ell(0, 58, 48, 16))); glaze(shade(head.color, 0.72), k, lo); light(head.color, 0.16 * k, hi); }

    void head() {
        String id = d.id; int col = head.color; base();
        boolean ruin = id.startsWith("nightmare_"), critter = d.parts.stream().anyMatch(p -> ("mouth/critter").equals(p.art) || "mouth/ruin".equals(p.art));
        // flat details first, so shadows and dirt lie on top of them
        for (Part p : Faces.INK.getOrDefault(key, List.of())) {
            boolean soft = p.name.matches("(cheek|blush).*");
            if (p.name.matches("(muscle|tornJaw|tornEdge|eyeBag|crack).*")) continue; // painted by delight()
            if (p.shape == Shapes.PATCH) { float[] m = mask(soft ? 5 : 0.35, g -> g.fill(area(p))); if (soft) glaze(p.color, 0.85, m); else { tint(p.color, m); if (p.name.equals("muzzle")) crease(0.35, 0.8, top(p)); } }
            else if (p.name.startsWith("seam")) for (double[] r : rows(p)) stitch(mix(col, 0xf4ece0, 0.45), 0.7, 4.4, r);
            else if (p.name.startsWith("freckle")) specks(p.color, 0.6, 26, 0.45, p.name.endsWith("R") ? 24 : -24, -21, 15, 7);
            else { double t = Math.max(0.7, thick(p) * 2 * 114.6 / head.h); float[] m = mask(0.25, g -> { for (double[] r : rows(p)) line(g, t, r); }); over(p.color, 0.95, m); }
        }
        if (critter) critter(ruin);
        else switch (id) {
            case "poppy" -> poppy(); case "lily_lovebraids" -> lily(); case "miss_delight", "nightmare_miss_delight" -> delight(ruin);
            case "mommy_long_legs" -> rubber(false); case "baby_long_legs" -> baby(); case "nightmare_mommy" -> rubber(true); case "daddy_long_legs" -> daddy();
            case "catnap" -> catnap(); case "nightmare_catnap" -> bone(); case "bunzo_bunny", "nightmare_bunzo" -> bunzo(ruin);
            case "doey_the_doughman", "mini_doughman" -> dough(); case "yarnaby" -> yarnaby(); case "the_prototype" -> skull();
            case "bron", "candy_cat" -> toy(); case "pianosaurus" -> piano(); case "cat_bee" -> catbee();
            default -> plush();
        }
        // meet the plain material at the seam
        float[] keep = new float[w * h], art = c.clone(); base(); for (int x = 0; x < w; x++) { double a = Math.abs(x0 + (x1 - x0) * (x + 0.5) / w); float f = (float) Math.max(0, Math.min(1, (90 - a) / 18)); for (int y = 0; y < h; y++) for (int e = 0; e < 3; e++) { int i = (y * w + x) * 3 + e; c[i] += (art[i] - c[i]) * f; } }
    }
    static double[] top(Part p) { int n = p.geo.length / 3; double[] t = new double[n * 2]; for (int i = 0; i < n; i++) { t[i * 2] = p.geo[i * 3]; t[i * 2 + 1] = p.geo[i * 3 + 1]; } return t; }
    static int mix(int a, int b, double t) { int o = 0; for (int e = 0; e < 3; e++) o = o << 8 | (int) (255 * (ch(a, e) + (ch(b, e) - ch(a, e)) * t)); return o; }
    /** Recolour but keep the weave of the material. */
    void tint(int rgb, float[] m) { float[] n = c.clone(); int k = head.color; for (int i = 0; i < w * h; i++) if (m[i] > 0) { float l = 0; for (int e = 0; e < 3; e++) l = Math.max(l, n[i * 3 + e] / Math.max(0.06f, ch(k, e) * Mesh.BRIGHT[head.mat])); for (int e = 0; e < 3; e++) c[i * 3 + e] += (Math.min(1, ch(rgb, e) * Mesh.BRIGHT[head.mat] * l) - c[i * 3 + e]) * m[i]; } }

    void critter(boolean ruin) {
        emboss(ruin ? 0.2 : 0.14, noise(0.7, 0.7, 2, 3)); form(0.45); contact(0.7);
        for (int s = -1; s <= 1; s += 2) stitch(mix(head.color, 0x201818, 0.4), 0.45, 2.6, s * 76, -14, s * 80, 8, s * 80, 26, s * 72, 37, s * 61, 38.5, s * 50, 30, s * 39, 17.5); // seam round the rolled edge
        // cloth pulled tight round the grin: folds at the corners, under the eyes and over the nose
        double f = ruin ? 1 : 0.45; fold(0.4 * f, 1.2, 64, 42, 66, 49, 63, 56); fold(0.35 * f, 1.1, 53, 34, 55, 41, 51, 48); fold(0.35 * f, 1, 8, 13, 13, 15.5, 20, 15); fold(0.3 * f, 1.1, 9, 48, 16, 54, 26, 54); fold(0.28 * f, 1.2, 30, 62, 44, 56, 54, 46);
        fold(0.3 * f, 1.2, 30, -72, 44, -62, 58, -46);
        light(head.color, 0.1, mask(7, g -> { g.fill(ell(34, 58, 12, 7)); g.fill(ell(-34, 58, 12, 7)); }));
        if (!ruin) { glaze(0xc8b8ac, 0.35, cut(noise(1 / 22.0, 1 / 16.0, 4, 11), 0.55, 0.8)); return; }
        grime(0xa88a78, 0.45, 21); glaze(0x4a2c26, 0.45, cut(noise(1 / 13.0, 1 / 11.0, 5, 31), 0.68, 0.8)); scratch(26, 11, 0x4a2a28, 0.5);
        drips(0x501c1c, 0.4, 13, 28, 22, 4, 16, 0.8);
        for (int s = -1; s <= 1; s += 2) crack(0x3a1816, 0.6, s * 40, 44, s > 0 ? 0.4 : 2.6, 26);
        glow(0x3a2026, 0.6, 3, 20, 28, 14, 14, -20, 28, 14, 14); stitch(0x1c1416, 0.9, 3.4, -30, 60, -22, 52, -26, 44);
    }
    void poppy() {
        glaze(0xc9c4c8, 0.55, cut(noise(1 / 30.0, 1 / 24.0, 4, 2), 0.4, 0.75)); form(0.6); contact(0.55);
        pair(0xd88880, 0.75, 4, 25, -2, 25, 24); pair(0xb8584e, 0.55, 2, 25, 11, 21, 9); // rosy lids
        fold(0.5, 0.9, 7, 14, 16, 23.5, 27, 25, 38, 19, 45, 8); fold(0.35, 0.8, 9, -18, 20, -25, 32, -24, 41, -16);
        for (int s = -1; s <= 1; s += 2) { int S = s; glaze(0x5a3a30, 0.85, mask(0.35, g -> { line(g, 1.5, S * 11, 20, S * 20, 25, S * 30, 23.5); line(g, 0.9, S * 30, 23.5, S * 40, 18); })); } // brows
        pair(0xe0463c, 0.7, 5, 41, -28, 12, 9); pair(0xc83a34, 0.35, 2.5, 41, -28, 6, 4.5);
        glow(0xd89088, 0.6, 2, 0, -13.5, 6, 4.5); glow(0xa86a66, 0.55, 1.2, 0, -18.4, 5, 1.6); glow(0x8a4a48, 0.6, 0.6, 2.2, -17.6, 1, 0.7, -2.2, -17.6, 1, 0.7); light(0xffffff, 0.5, mask(1, g -> g.fill(ell(0.6, -11.5, 1.6, 1.2)))); // nose
        glow(0xc89890, 0.5, 1.4, 0, -24, 1.6, 3.4); glow(0xb88880, 0.6, 2.4, 0, -39, 8, 2.2); glow(0xc87068, 0.4, 2, 0, -31, 12, 5);
        specks(0xa86a50, 0.55, 46, 0.42, 24, -20, 17, 8); specks(0xa86a50, 0.55, 46, 0.42, -24, -20, 17, 8);
        crack(0x6a5654, 0.4, 58, 22, -1.9, 30); crack(0x6a5654, 0.36, -56, -8, -1.1, 26); crack(0x7a6664, 0.3, 14, -46, 0.4, 20);
        light(0xffffff, 0.22, mask(5, g -> { g.fill(ell(30, -40, 10, 4)); g.fill(ell(-14, 36, 26, 7)); }));
    }
    void lily() {
        form(0.6); contact(0.55); pair(0xe08870, 0.6, 5, 34, -14, 13, 9); pair(0xc07060, 0.35, 3, 23, 2, 22, 22); fold(0.45, 0.8, 9, -12, 20, -18, 32, -16, 39, -8); fold(0.35, 0.8, 10, 22, 22, 28, 35, 24);
        glow(0xd07a66, 0.6, 1.8, 0, -8, 6, 5); glow(0x9a5248, 0.6, 0.8, 0, -12.4, 4.6, 1.2); light(0xffffff, 0.45, mask(1, g -> g.fill(ell(0.8, -6, 1.8, 1.4)))); fold(0.5, 0.9, 37, -14, 41, -20, 40, -26); glow(0xb87868, 0.6, 2, 0, -51, 10, 2.4);
        specks(0xb06a4c, 0.45, 26, 0.45, 22, -12, 14, 5); specks(0xb06a4c, 0.45, 26, 0.45, -22, -12, 14, 5); light(0xfff0e0, 0.2, mask(5, g -> { g.fill(ell(0, 30, 20, 6)); g.fill(ell(30, -26, 9, 4)); g.fill(ell(-30, -26, 9, 4)); }));
        crease(0.4, 0.5, -50, -60, -42, -40, -44, -20); crease(0.4, 0.5, 50, -60, 42, -40, 44, -20); // doll jaw seams
    }
    void delight(boolean nm) {
        glaze(0xb8a498, 0.5, cut(noise(1 / 24.0, 1 / 18.0, 4, 4), 0.42, 0.74)); form(0.6);
        // a ragged hole runs from the brow round both eyes down to the jaw; pale skin is left on the cheeks and chin
        double[] ring = {4, 46, 9, 34, 22, 32, 38, 26, 45, 10, 42, -6, 50, -14, 58, -26, 48, -44, 30, -60, 0, -66, -30, -60, -48, -44, -58, -26, -50, -14, -42, -6, -45, 10, -38, 26, -22, 31, -7, 33, -3, 42}, edge = new double[ring.length * 2 + 2];
        for (int i = 0, n = ring.length / 2; i <= n; i++) for (int k = 0; k < 2 && i * 2 + k <= n * 2; k++) { double jag = i == n ? 0 : 3.4; int p = i % n, q = (i + 1) % n; edge[i * 4 + k * 2] = (ring[p * 2] * (2 - k) + ring[q * 2] * k) / 2 + (rnd.nextDouble() - 0.5) * jag; edge[i * 4 + k * 2 + 1] = (ring[p * 2 + 1] * (2 - k) + ring[q * 2 + 1] * k) / 2 + (rnd.nextDouble() - 0.5) * jag; }
        edge[edge.length - 2] = edge[0]; edge[edge.length - 1] = edge[1]; Path2D raw = curve(true, edge);
        float[] flesh = mask(0.2, g -> g.fill(raw)); over(nm ? 0x5a1a1c : 0x9a2c28, 1, flesh); over(0xd06a58, 0.6, and(flesh, cut(noise(0.42, 0.05, 3, 9), 0.5, 0.8))); glaze(0x3a0a10, 0.8, and(flesh, cut(noise(0.3, 0.04, 3, 19), 0.52, 0.76))); light(0xffc8b8, 0.3, and(flesh, cut(noise(0.7, 0.12, 2, 29), 0.74, 0.86)));
        glaze(0x1a0408, 0.7, and(flesh, mask(2.4, g -> { g.setStroke(new BasicStroke(5)); g.draw(raw); }))); over(0xf6dcc0, 0.95, mask(0.2, g -> { g.setStroke(new BasicStroke(1.5f)); g.draw(raw); })); glaze(0xa06a58, 0.7, mask(0.9, g -> { g.setStroke(new BasicStroke(0.8f)); g.draw(raw); }));
        pair(0x7a2c28, 0.85, 2.4, 23, 8, 23, 23); pair(0x3a1014, 0.75, 1.1, 23, 7, 18.5, 18.5); // bruised sockets
        crack(0x4a1816, 0.75, 3, 26, 1.4, 40); crack(0x4a1816, 0.55, -34, 30, 1.9, 26); crack(0x4a1816, 0.5, 40, 28, 1.1, 26); drips(0x6e1814, 0.75, -8, 10, 44, 6, 22, 1); drips(0x6e1814, 0.6, -46, -30, 26, 4, 16, 0.8); drips(0x6e1814, 0.6, 28, 48, 24, 5, 20, 0.8);
        pair(0xe0584c, 0.85, 2.5, 60, 2, 9, 9); contact(0.5); scratch(20, 10, 0x6a3430, 0.5); if (nm) { grime(0x5a4038, 0.85, 13); drips(0x180406, 0.9, 10, 36, -2, 8, 30, 1.6); drips(0x180406, 0.9, -36, -10, -2, 8, 30, 1.6); }
    }
    void rubber(boolean mad) {
        int s = shade(head.color, 0.55); form(0.7); contact(0.6); pair(s, 0.7, 5, 23, 22, 20, 10); pair(shade(head.color, 0.7), 0.6, 5, 44, -14, 13, 10); // eye shadow, cheek hollows
        fold(0.55, 1.1, 48, -8, 53, 0, 52, 9); fold(0.4, 0.8, 8, -3, 20, -7, 33, -4); fold(0.35, 0.8, 11, 27, 22, 31, 36, 28); glow(s, 0.6, 2.4, 0, -51, 13, 2.4); glow(s, 0.45, 1.8, 0, -3, 4.5, 2);
        light(0xffffff, 0.2, mask(5, g -> { g.fill(ell(40, -4, 7, 4)); g.fill(ell(-40, -4, 7, 4)); g.fill(ell(0, -58, 12, 3)); })); glaze(s, 0.22, cut(noise(1 / 18.0, 1 / 14.0, 4, 8), 0.5, 0.8));
        if (mad) { grime(0x6a3a4a, 0.8, 17); drips(0x2a0c18, 0.85, 14, 34, -2, 8, 34, 1.2); drips(0x2a0c18, 0.85, -34, -14, -2, 8, 34, 1.2); scratch(26, 14, 0x5a1430, 0.7); crack(0x4a0c24, 0.6, 46, 34, 1.8, 28); crack(0x4a0c24, 0.6, -40, -26, -2, 24); }
    }
    void baby() {
        int s = shade(head.color, 0.6); form(0.6); contact(0.7); pair(s, 0.7, 4, 27, 9, 28, 27); pair(0xf08a50, 0.5, 6, 50, -20, 11, 9); fold(0.5, 1, 20, -8, 24, -12, 26, -18); glow(s, 0.4, 2, 0, -63, 9, 2);
        light(0xffffff, 0.25, mask(6, g -> { g.fill(ell(30, 52, 16, 7)); g.fill(ell(-30, 52, 16, 7)); })); glaze(0xc08434, 0.2, cut(noise(1 / 9.0, 1 / 40.0, 3, 8), 0.45, 0.85)); scratch(22, 9, s, 0.3);
    }
    void daddy() { int s = shade(head.color, 0.5); form(0.7); contact(0.65); pair(s, 0.8, 4, 25, 21, 24, 24); fold(0.5, 1, 8, 6, 20, -1, 34, 0, 44, 8); fold(0.45, 1, 34, -14, 41, -8, 44, 0); fold(0.4, 1, 48, 30, 56, 26, 62, 28); fold(0.4, 1, 48, 22, 56, 20, 62, 20); glow(s, 0.6, 2.5, 0, -46, 13, 2.6); grime(0x8898a8, 0.45, 9); specks(s, 0.5, 40, 0.5, 0, -40, 34, 16); }
    void catnap() {
        int s = shade(head.color, 0.36); emboss(0.35, noise(0.35, 0.35, 3, 3)); form(0.8); contact(0.9); pair(s, 0.8, 5, 23, 36, 27, 26); glaze(0x6a4a9a, 0.8, mask(10, g -> { g.setStroke(new BasicStroke(18)); g.draw(ell(0, -8, 84, 62)); }));
        fold(0.6, 1.4, 62, 30, 70, 40, 70, 52); fold(0.5, 1.2, 54, 22, 60, 34, 58, 48); fold(0.5, 1.2, 4, 18, 9, 24, 9, 34); fold(0.45, 1.3, 10, 62, 22, 66, 36, 62); fold(0.4, 1.2, 14, 72, 30, 74, 44, 66); fold(0.4, 1.2, 30, -76, 46, -66, 62, -46); crease(0.5, 1, 0, 14, 0, 40, 0, 70, 0, 86);
        light(0x9a6ae0, 0.24, mask(4, g -> { g.fill(ell(24, 60, 12, 4)); g.fill(ell(-24, 60, 12, 4)); g.fill(ell(0, 6, 9, 3)); })); glaze(0x4a3a6a, 0.6, cut(noise(1 / 15.0, 1 / 12.0, 5, 14), 0.55, 0.78)); scratch(16, 12, 0x2a1848, 0.55);
    }
    void bone() { glaze(0x8a8a78, 0.7, cut(noise(1 / 20.0, 1 / 20.0, 5, 6), 0.42, 0.7)); emboss(1.1, noise(1 / 7.0, 1 / 7.0, 4, 16)); form(0.7); contact(1); for (int i = 0; i < 6; i++) crack(0x23241f, 0.6, -60 + i * 24, 20 + i % 3 * 18, i, 30); specks(0x2a2c26, 0.7, 90, 0.7, 0, 20, 80, 60); pair(0x20221e, 0.7, 5, 28, 26, 30, 26); }
    void bunzo(boolean nm) {
        emboss(0.35, noise(0.5, 0.5, 2, 3)); form(0.5); contact(0.75); fold(0.45, 1.2, 46, -4, 52, 4, 51, 12); fold(0.3, 1, 14, 6, 22, 5, 30, 5); fold(0.35, 1, 18, 25, 28, 28, 38, 24); stitch(0xc89a4c, 0.6, 4, 0, 30, 0, 52, 0, 80); glow(0xc87a3c, 0.4, 3, 0, 4, 10, 4); glaze(0xc8a878, 0.4, cut(noise(1 / 22.0, 1 / 18.0, 4, 12), 0.5, 0.8));
        if (nm) { grime(0x6a4a2c, 0.9, 23); glaze(0x4a1c14, 0.75, cut(noise(1 / 12.0, 1 / 10.0, 5, 41), 0.58, 0.72)); drips(0x4a100c, 0.85, -36, 36, -40, 14, 30, 1.6); scratch(30, 14, 0x4a2a1a, 0.6); crack(0x3a1c10, 0.7, 30, 60, 2.4, 30); }
    }
    /** Marbled play dough: colours folded into each other, thumb dents, wet shine. */
    void dough() {
        float[] n = noise(1 / 34.0, 1 / 22.0, 3, 5), m = noise(1 / 26.0, 1 / 30.0, 3, 15); int[] mix = d.id.equals("mini_doughman") ? new int[]{0x35c4e0, 0xe86aa8, 0x3f8fe0} : new int[]{0xc82a34, 0xf09a30, 0xf2dc2c};
        float[] side = mask(9, g -> { g.fill(new Rectangle2D.Double(46, -90, 60, 180)); g.fill(new Rectangle2D.Double(-110, -90, 46, 180)); g.fill(new Rectangle2D.Double(-90, 56, 180, 40)); }), low = mask(8, g -> g.fill(ell(-30, -70, 40, 14)));
        over(mix[0], 0.95, and(side, cut(n, 0.5, 0.54))); over(mix[1], 0.95, and(side, cut(m, 0.56, 0.6))); over(mix[2], 0.9, and(low, cut(n, 0.42, 0.47))); over(mix[2], 0.9, and(side, and(cut(n, 0.44, 0.47), cut(m, 0.5, 0.53))));
        light(0xffffff, 0.16, cut(noise(1 / 30.0, 1 / 9.0, 3, 25), 0.55, 0.7)); emboss(2.4, soft(noise(1 / 13.0, 1 / 11.0, 3, 35), 2)); form(0.6); contact(0.7); fold(0.5, 1.6, 60, 8, 68, 14, 72, 24); fold(0.4, 1.4, 8, 14, 20, 18, 34, 16); fold(0.4, 1.8, 30, -70, 46, -60, 58, -42);
        light(0xffffff, 0.42, mask(2.6, g -> { g.fill(ell(26, 56, 13, 4)); g.fill(ell(-34, 48, 7, 3)); g.fill(ell(0, 12, 9, 2)); }));
    }
    /** Hoppy-toy denim: twill lines, a stitched centre seam, puckers and handling dirt. */
    void plush() {
        float[] n = new float[w * h]; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) n[y * w + x] = (float) (0.5 + 0.5 * Math.sin((x * 0.9 + y) * 1.25)) * (0.6f + 0.4f * (float) hash(x, y / 3, 5)); emboss(0.1, n); glaze(0xc8c0bc, 0.5, n);
        light(0xffffff, 0.12, cut(noise(0.09, 0.5, 3, 7), 0.5, 0.8)); glaze(0x9a8c84, 0.4, cut(noise(1 / 20.0, 1 / 16.0, 5, 9), 0.5, 0.78)); form(0.45); contact(0.75);
        int thread = mix(head.color, 0xffffff, 0.45); stitch(thread, 0.6, 4, 0, -88, 0, -40, 0, 0, 0, 40, 0, 86); stitch(thread, 0.5, 3.6, -86, 13, -60, 12, -30, 11, 0, 11, 30, 11, 60, 12, 86, 13); fold(0.3, 1, 4, 30, 10, 34, 18, 33); fold(0.3, 1, 4, -30, 11, -34, 20, -32); scratch(8, 7, 0x5a4a48, 0.35);
    }
    void yarnaby() { emboss(0.22, noise(0.6, 0.6, 2, 3)); form(0.7); contact(0.85); crease(0.7, 1.5, 0, -88, 0, -30, 0, 6, 0, 42, 0, 86); over(0xf4d8a8, 0.8, mask(0.15, g -> { g.translate(0.9, 0); line(g, 0.5, 0, -88, 0, -30, 0, 6, 0, 42, 0, 86); })); fold(0.5, 1.2, 44, -10, 51, -4, 52, 4); fold(0.35, 1.2, 14, -40, 26, -44, 40, -38); fold(0.35, 1.1, 8, 36, 22, 42, 38, 38); grime(0xb88c60, 0.5, 7); glow(0xb87a48, 0.5, 4, 0, -34, 26, 8); scratch(12, 9, 0x7a4c28, 0.5); }
    void skull() { glaze(0xc8b490, 0.7, cut(noise(1 / 20.0, 1 / 20.0, 5, 6), 0.42, 0.72)); form(0.7); contact(1); pair(0x4a3626, 0.8, 4, 24, 8, 21, 23); glow(0x4a3626, 0.7, 2, 0, -10, 7, 9); fold(0.7, 1.4, 40, -8, 48, -18, 46, -30); fold(0.5, 1.2, 12, 27, 24, 31, 36, 26); for (int i = 0; i < 5; i++) crack(0x3a2a20, 0.7, -50 + i * 25, 28 + i % 2 * 10, 1.2 + i * 0.3, 26); drips(0x5a3a22, 0.6, -40, 40, -36, 14, 16, 1.2); grime(0x7a6248, 0.6, 27); }
    void toy() { form(0.7); contact(0.7); boolean cat = d.id.equals("candy_cat"); int s = shade(head.color, 0.6); if (!cat) { pair(s, 0.6, 5, 38, 22, 20, 17); glaze(0xb05a3c, 0.3, cut(noise(1 / 18.0, 1 / 14.0, 4, 8), 0.5, 0.8)); } else { pair(0xe09ab8, 0.5, 4, 44, -8, 9, 7); crease(0.5, 0.6, 0, 6, 0, 40, 0, 86); } light(0xffffff, 0.22, mask(6, g -> { g.fill(ell(22, 54, 16, 7)); g.fill(ell(-22, 54, 16, 7)); })); scratch(26, 9, s, 0.45); grime(0xa89c98, 0.35, 19); }
    void catbee() { emboss(0.15, noise(0.5, 0.5, 2, 3)); form(0.6); contact(0.8); pair(0xb06a3a, 0.5, 5, 27, 9, 20, 17); fold(0.45, 0.9, 14, -4, 26, -9, 38, -4); fold(0.35, 0.9, 44, 24, 52, 20, 58, 22); glaze(0x9a7a3c, 0.5, cut(noise(1 / 24.0, 1 / 18.0, 4, 13), 0.5, 0.78)); stitch(0xb87a2c, 0.6, 4, 0, 40, 0, 56); specks(0x5a2c24, 0.6, 5, 0.6, 14, -14, 5, 3); specks(0x5a2c24, 0.6, 5, 0.6, -14, -14, 5, 3); }
    void piano() {
        float[] m = new float[w * h]; for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) m[y * w + x] = (float) cell((x0 + (x1 - x0) * x / w) / 6.2, (y0 + (y1 - y0) * y / h) / 5.2); // scales
        glaze(0x2c5a22, 0.8, cut(m, 0.75, 0.98)); emboss(0.9, cut(m, 0.2, 1)); form(0.6); contact(0.8); drips(0x9a1410, 0.9, -64, 64, 6, 20, 13, 1.8); glaze(0x9a1410, 0.6, cut(noise(1 / 9.0, 1 / 9.0, 4, 44), 0.68, 0.74)); scratch(16, 10, 0x1c3a16, 0.6); glaze(0x4a7a3a, 0.5, cut(noise(1 / 22.0, 1 / 18.0, 4, 13), 0.5, 0.78));
    }
    /** Worley cell pattern: 0 at the middle of a scale, 1 on its border. */
    static double cell(double x, double y) { int i = (int) Math.floor(x), j = (int) Math.floor(y); double p = 9, q = 9; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { double X = i + a + 0.2 + 0.6 * hash(i + a, j + b, 1) - x, Y = j + b + 0.2 + 0.6 * hash(i + a, j + b, 2) - y, e = Math.sqrt(X * X + Y * Y); if (e < p) { q = p; p = e; } else if (e < q) q = e; } return 1 - Math.min(1, (q - p) * 1.6); }

    // ---------------------------------------------------------------- eyes
    void iris(int in, int out, int limb, double r, double pupil, boolean rings) {
        Random q = rnd; float[] disc = mask(0.012, g -> g.fill(ell(0, 0, r, r))); over(out, 1, disc);
        over(in, 0.95, and(disc, mask(r * 0.16, g -> g.fill(ell(0, -r * 0.12, r * 0.66, r * 0.62)))));
        float[] f = mask(0.004, g -> { for (int i = 0; i < 90; i++) { double t = q.nextDouble() * 6.283, a = pupil * 0.9 + q.nextDouble() * r * 0.2, b = r * (0.7 + 0.28 * q.nextDouble()); g.setStroke(new BasicStroke((float) (0.008 + 0.012 * q.nextDouble()))); g.draw(new Line2D.Double(Math.cos(t) * a, Math.sin(t) * a, Math.cos(t + 0.05) * b, Math.sin(t + 0.05) * b)); } });
        light(mix(in, 0xffffff, 0.4), 0.4, and(disc, f)); glaze(limb, 0.5, and(disc, shift(f, 3, 2)));
        if (rings) glaze(limb, 0.6, mask(0.01, g -> { g.setStroke(new BasicStroke(0.03f)); for (double k = 0.55; k < 0.95; k += 0.17) g.draw(ell(0, 0, r * k, r * k)); }));
        glaze(limb, 0.95, mask(0.02, g -> { g.setStroke(new BasicStroke((float) (r * 0.13))); g.draw(ell(0, 0, r * 0.96, r * 0.96)); }));
        over(0x060506, 1, mask(0.008, g -> g.fill(ell(0, 0, pupil, pupil))));
    }
    void sclera(int col, int edge, int veins) {
        fill(col); glaze(edge, 0.7, mask(0.09, g -> { g.setStroke(new BasicStroke(0.2f)); g.draw(ell(0, 0, 1.02, 1.02)); }));
        Random q = rnd; if (veins > 0) glaze(0xb8302c, 0.7, mask(0.005, g -> { for (int i = 0; i < veins; i++) { double t = q.nextDouble() * 6.283, r = 1; double[] p = new double[10]; for (int k = 0; k < 5; k++) { p[k * 2] = Math.cos(t) * r; p[k * 2 + 1] = Math.sin(t) * r; r -= 0.09; t += (q.nextDouble() - 0.5) * 0.24; } line(g, 0.012 + 0.01 * q.nextDouble(), p); } }));
    }
    /** Lid shadow above, then window and bounce highlights. */
    void wet(double k) {
        glaze(0x4a4044, 0.6, mask(0.08, g -> { g.setStroke(new BasicStroke(0.28f)); g.draw(new Arc2D.Double(-1.02, -1.02, 2.04, 2.04, 200, 140, Arc2D.OPEN)); }));
        light(0xffffff, 0.98 * k, mask(0.012, g -> g.fill(ell(0.26, 0.34, 0.13, 0.15)))); light(0xffffff, 0.7 * k, mask(0.012, g -> g.fill(ell(-0.22, -0.3, 0.06, 0.05)))); light(0xffffff, 0.3 * k, mask(0.05, g -> { g.setStroke(new BasicStroke(0.07f)); g.draw(new Arc2D.Double(-0.7, -0.7, 1.4, 1.4, 50, 80, Arc2D.OPEN)); }));
    }
    void eye(String s) {
        switch (s) {
            case "huggy" -> { sclera(0xc8beb2, 0x4a4240, 0); over(0x0c0706, 1, mask(0.012, g -> g.fill(ell(0, 0, 0.84, 0.84)))); // smoked amber glass, lit from below
                light(0xa85a20, 0.85, and(mask(0.14, g -> g.fill(ell(0, -0.3, 0.5, 0.36))), mask(0.02, g -> g.fill(ell(0, 0, 0.78, 0.78))))); over(0x080404, 0.85, mask(0.1, g -> g.fill(ell(0, 0.1, 0.42, 0.42)))); wet(1); }
            case "poppy" -> { sclera(0xf6ece6, 0xd89a94, 10); iris(0x9ad4f2, 0x3f8fd0, 0x1c3f78, 0.56, 0.2, false); wet(1); }
            case "mommy" -> { sclera(0xf8f6f2, 0xc8a0b0, 0); iris(0xa8f078, 0x4cbc2c, 0x1a5a18, 0.66, 0.3, true); wet(1); }
            case "baby" -> { fill(0xf08c1e); light(0xffc060, 0.7, mask(0.2, g -> g.fill(ell(0, -0.45, 0.6, 0.34)))); glaze(0x8a3c08, 0.6, mask(0.1, g -> { g.setStroke(new BasicStroke(0.12f)); g.draw(ell(0, 0, 0.97, 0.97)); })); over(0x0c0a10, 1, mask(0.012, g -> g.fill(ell(0, 0, 0.44, 0.46)))); wet(0.6); light(0xffffff, 0.95, mask(0.012, g -> { g.fill(ell(0.2, 0.3, 0.2, 0.2)); g.fill(ell(-0.26, -0.28, 0.11, 0.11)); })); }
            case "mad" -> { sclera(0xece4dc, 0x9a5a68, 26); iris(0xc8d0b4, 0x8a9a7a, 0x3a4634, 0.72, 0.5, true); over(0x4a4a50, 0.35, mask(0.05, g -> g.fill(ell(0, -0.1, 0.36, 0.3)))); wet(0.8); }
            case "daddy" -> { sclera(0xe8e4d8, 0x5a6a78, 4); over(0x0a0a0e, 1, mask(0.012, g -> g.fill(ell(0, 0, 0.86, 0.86)))); light(0x5a6480, 0.5, mask(0.05, g -> { g.setStroke(new BasicStroke(0.06f)); g.draw(ell(0, 0, 0.74, 0.74)); })); over(0x4a4c56, 0.9, mask(0.02, g -> g.fill(ell(0, 0.04, 0.26, 0.26)))); wet(1); }
            case "delight" -> { sclera(0xe6dcc4, 0x7a3a34, 22); iris(0x54402e, 0x241a14, 0x0a0606, 0.76, 0.44, false); wet(1); }
            case "lily" -> { sclera(0xfcfaf8, 0xc8a8c0, 0); iris(0x4a2a6a, 0x201028, 0x080408, 0.3, 0.24, false); wet(0.9); over(0xffffff, 1, mask(0.008, g -> g.fill(ell(0.09, 0.1, 0.06, 0.06)))); }
            case "bron" -> { sclera(0xf2eade, 0xb08a78, 0); iris(0x7a4428, 0x3a1e14, 0x140a08, 0.6, 0.34, false); wet(1); }
            case "catbee" -> { sclera(0xeae2d4, 0xa88a70, 0); iris(0x8a6a50, 0x4a342a, 0x1c1210, 0.56, 0.3, false); wet(0.9); }
            case "candy" -> { fill(0x3f86c8); iris(0x7ac0f0, 0x2f70b8, 0x123a68, 0.98, 0.42, false); wet(1); }
            case "piano" -> { fill(0x3f7a2e); iris(0x9ac85a, 0x3f7a2e, 0x183a14, 0.92, 0.1, true); over(0x060806, 1, mask(0.012, g -> g.fill(ell(0, 0, 0.26, 0.5)))); wet(1); }
            case "yarnaby" -> { sclera(0xe4d8c0, 0x6a5038, 0); over(0x0c0808, 1, mask(0.015, g -> g.fill(ell(0, 0, 0.84, 0.84)))); glass(); }
            case "grille" -> { // the voice box: a perforated steel cap
                fill(0x3c3a40); emboss(0.5, noise(14, 14, 3, 5)); float[] holes = mask(0.004, g -> { for (int i = -7; i <= 7; i++) for (int j = -7; j <= 7; j++) { double x = (i + (j & 1) * 0.5) * 0.145, y = j * 0.126; if (x * x + y * y < 0.62) g.fill(ell(x, y, 0.05, 0.05)); } });
                over(0x040404, 1, holes); emboss(1.2, soft(holes, 1.5)); glaze(0x101012, 0.8, mask(0.03, g -> { g.setStroke(new BasicStroke(0.07f)); g.draw(ell(0, 0, 0.87, 0.87)); })); light(0xffffff, 0.22, mask(0.03, g -> { g.setStroke(new BasicStroke(0.06f)); g.draw(new Arc2D.Double(-0.95, -0.95, 1.9, 1.9, 30, 120, Arc2D.OPEN)); }));
            }
            case "worn" -> { fill(0x2e2e34); emboss(0.5, noise(9, 9, 4, 5)); light(0x9a9ca6, 0.3, cut(noise(3, 4, 5, 23), 0.45, 0.8)); glaze(0x181414, 0.6, cut(noise(5, 4, 5, 33), 0.55, 0.75)); Random q = rnd; light(0xc8ccd4, 0.5, mask(0.002, g -> { for (int i = 0; i < 34; i++) { double a = q.nextDouble() * 2 - 1, b = q.nextDouble() * 2 - 1, t = q.nextDouble() * 3.14, l = 0.1 + q.nextDouble() * 0.4; g.setStroke(new BasicStroke(0.012f)); g.draw(new Line2D.Double(a, b, a + Math.cos(t) * l, b + Math.sin(t) * l)); } })); glaze(0x08080a, 0.9, mask(0.06, g -> { g.setStroke(new BasicStroke(0.12f)); g.draw(ell(0, 0, 0.94, 0.94)); })); light(0xffffff, 0.45, mask(0.05, g -> g.fill(ell(0.3, 0.42, 0.16, 0.1)))); }
            case "goggle" -> { fill(0x040405); light(0x7a8078, 0.5, mask(0.06, g -> { g.setStroke(new BasicStroke(0.08f)); g.draw(ell(0, 0, 0.94, 0.94)); })); }
            case "hollow" -> { fill(0x050406); glaze(0x000000, 1, mask(0.2, g -> g.fill(ell(0, 0, 0.6, 0.6)))); light(0x6a5a68, 0.45, mask(0.06, g -> { g.setStroke(new BasicStroke(0.07f)); g.draw(ell(0, 0, 0.93, 0.93)); })); light(0x9a90a0, 0.3, mask(0.05, g -> g.fill(ell(0.3, 0.45, 0.16, 0.08)))); }
            default -> { fill(0x0e0c10); glass(); }
        }
    }
    /** Polished black button: cloudy sky reflection, rim bounce, hairline scratches. */
    void glass() {
        light(0x9aa0ae, 0.62, and(mask(0.12, g -> g.fill(ell(0.05, 0.42, 0.62, 0.34))), cut(noise(2.6, 3.4, 4, 3), 0.36, 0.7))); light(0x70768a, 0.3, and(mask(0.1, g -> g.fill(ell(-0.1, -0.5, 0.5, 0.2))), cut(noise(4, 5, 3, 13), 0.4, 0.7))); light(0x5a6484, 0.4, mask(0.08, g -> { g.setStroke(new BasicStroke(0.09f)); g.draw(new Arc2D.Double(-0.8, -0.8, 1.6, 1.6, 40, 100, Arc2D.OPEN)); }));
        Random q = rnd; light(0xa0a4b0, 0.12, mask(0, g -> { for (int i = 0; i < 26; i++) { double a = q.nextDouble() * 2 - 1, b = q.nextDouble() * 2 - 1, t = q.nextDouble() * 3.14, l = 0.1 + q.nextDouble() * 0.3; g.setStroke(new BasicStroke(0.008f)); g.draw(new Line2D.Double(a, b, a + Math.cos(t) * l, b + Math.sin(t) * l)); } }));
        light(0xffffff, 0.95, mask(0.015, g -> g.fill(ell(0.32, 0.42, 0.13, 0.11)))); light(0xffffff, 0.5, mask(0.015, g -> g.fill(ell(0.1, 0.56, 0.05, 0.04))));
    }

    // ---------------------------------------------------------------- mouths (0..1, y up; the patch narrows towards both corners)
    void mouth(String s) {
        switch (s) {
            case "critter", "ruin" -> {
                fill(0x1c1a1d); light(0x4a464c, 0.4, mask(0.05, g -> { g.setStroke(new BasicStroke(0.13f)); g.draw(curve(false, 0, 0.55, 0.12, 0.16, 0.5, 0.03, 0.88, 0.16, 1, 0.55)); })); glaze(0x000000, 0.9, mask(0.05, g -> g.fill(new Rectangle2D.Double(0, 0.82, 1, 0.3)))); emboss(1.3, noise(46, 40, 2, 3)); emboss(0.9, noise(12, 9, 3, 13));
                for (int i = 1; i < 10; i++) { double u = i / 10.0; if (i != 5) crease(0.4, 0.012, u, 0.03, 0.5 + (u - 0.5) * 0.8, 0.2, 0.5 + (u - 0.5) * 0.66, 0.36); }
                stitch(0x8a8686, 0.006, 0.03, 0.5, 0, 0.5, 0.45, 0.5, 1);
                if (s.equals("ruin")) { glaze(0x5a3a30, 0.7, cut(noise(7, 5, 4, 23), 0.5, 0.75)); over(0x4a1518, 0.7, cut(noise(9, 6, 5, 33), 0.64, 0.74)); }
            }
            case "flesh" -> {
                fill(0x5a0e14); over(0x120205, 1, mask(0.13, g -> g.fill(ell(0.5, 0.52, 0.27, 0.3)))); for (int i = 0; i < 7; i++) { double y = 0.98 - i * 0.055, k = 0.4 - i * 0.03; crease(0.7, 0.02, 0.5 - k, y - 0.14, 0.5 - k * 0.5, y - 0.02, 0.5, y, 0.5 + k * 0.5, y - 0.02, 0.5 + k, y - 0.14); }
                over(0x9a3038, 0.8, mask(0.03, g -> { g.fill(ell(0.5, 0.1, 0.24, 0.2)); })); crease(0.6, 0.018, 0.5, 0, 0.5, 0.15, 0.5, 0.28); light(0xffb0a8, 0.3, and(mask(0.04, g -> { g.fill(ell(0.42, 0.16, 0.07, 0.06)); g.fill(ell(0.58, 0.16, 0.07, 0.06)); g.fill(ell(0.5, 0.9, 0.3, 0.05)); }), cut(noise(24, 18, 2, 5), 0.4, 0.7))); glaze(0x2a0408, 0.7, cut(noise(8, 6, 4, 9), 0.5, 0.78)); glaze(0x200306, 0.8, mask(0.03, g -> { g.setStroke(new BasicStroke(0.07f)); g.draw(new Rectangle2D.Double(0, 0, 1, 1)); }));
            }
            case "toy" -> { fill(0x6a141c); over(0x1c0408, 0.96, mask(0.12, g -> g.fill(ell(0.5, 0.62, 0.3, 0.24)))); light(0xe0606a, 0.3, mask(0.06, g -> { g.setStroke(new BasicStroke(0.08f)); g.draw(curve(false, 0.04, 0.3, 0.25, 0.08, 0.5, 0.04, 0.75, 0.08, 0.96, 0.3)); })); glaze(0x4a0a14, 0.7, mask(0.05, g -> g.fill(new Rectangle2D.Double(0, 0.86, 1, 0.3)))); for (int i = 0; i < 4; i++) { double y = 0.95 - i * 0.07; crease(0.4, 0.018, 0.2, y - 0.16, 0.5, y, 0.8, y - 0.16); } }
            default -> { fill(0x060408); light(0x4a3a52, 0.55, mask(0.06, g -> { g.setStroke(new BasicStroke(0.09f)); g.draw(curve(false, 0, 0.6, 0.12, 0.16, 0.5, 0.02, 0.88, 0.16, 1, 0.6)); })); light(0x2c2236, 0.5, and(mask(0.1, g -> g.fill(ell(0.5, 0.2, 0.34, 0.14))), cut(noise(12, 8, 3, 7), 0.4, 0.8))); glaze(0x000000, 0.9, mask(0.06, g -> g.fill(new Rectangle2D.Double(0, 0.8, 1, 0.3)))); }
        }
    }
    void teeth(String s) {
        int n = s.equals("pj") ? 9 : s.equals("lily") ? 10 : 12; fill(s.equals("pj") ? 0xf4f0e4 : 0xfbf8f2); glaze(0xc8a890, 0.7, mask(0.08, g -> g.fill(new Rectangle2D.Double(0, 0.84, 1, 0.3)))); glaze(0x9a8878, 0.6, mask(0.05, g -> { g.fill(new Rectangle2D.Double(-0.1, 0, 0.16, 1)); g.fill(new Rectangle2D.Double(0.94, 0, 0.16, 1)); }));
        float[] gaps = mask(0.002, g -> { for (int i = 1; i < n; i++) { double x = i / (double) n; line(g, s.equals("pj") ? 0.012 : 0.005, x, 1, x, 0.5, x, 0); if (s.equals("pj")) { Path2D t = new Path2D.Double(); t.moveTo(x - 0.022, -0.02); t.lineTo(x + 0.022, -0.02); t.lineTo(x, 0.22); t.closePath(); g.fill(t); } } });
        glaze(0x7a6458, 0.55, soft(gaps, 5)); over(0x5a3c38, s.equals("pj") ? 0.95 : 0.6, gaps); light(0xffffff, 0.5, mask(0.01, g -> { for (int i = 0; i < n; i++) g.fill(ell((i + 0.4) / n, 0.62, 0.012, 0.14)); }));
    }

    public static void main(String[] a) throws Exception {
        File f = new File("src/main/resources/assets/poppyplaytime/textures/entity/skin_atlas.png"); BufferedImage old = ImageIO.read(f);
        atlas = new BufferedImage(Faces.W, Faces.H, BufferedImage.TYPE_INT_ARGB); Graphics2D g = atlas.createGraphics(); g.drawImage(old.getSubimage(0, 0, Faces.W, Faces.TOP), 0, 0, null); g.dispose();
        try { net.minecraft.SharedConstants.tryDetectVersion(); net.minecraft.server.Bootstrap.bootStrap(); } catch (Throwable t) { System.out.println("bootstrap: " + t); }
        Map<String, CreatureDef> owner = new HashMap<>(); for (CreatureDef d : Creatures.ALL) for (Part p : d.parts) if (p.art != null) { if (p.art.equals("head/" + d.id)) owner.put(p.art, d); else owner.putIfAbsent(p.art, d); }
        Faces.cells().entrySet().parallelStream().forEach(e -> {
            String k = e.getKey(), s = k.substring(k.indexOf('/') + 1); float[] r = e.getValue(); int x = (int) r[0], y = (int) r[1], w = (int) r[2], h = (int) r[3]; Painter p; CreatureDef d = owner.get(k);
            if (d == null) { System.out.println("unused " + k); return; }
            if (k.startsWith("head")) { p = new Painter(k, w, h, -90, -90, 90, 90); p.d = d; p.rig = new Rig(d); p.head = d.parts.stream().filter(q -> k.equals(q.art)).findFirst().get(); p.head(); }
            else if (k.startsWith("eye")) { p = new Painter(k, w, h, -1, -1, 1, 1); p.eye(s); }
            else { p = new Painter(k, w, h, 0, 0, 1, 1); if (k.startsWith("teeth")) p.teeth(s); else p.mouth(s); }
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) { int rgb = 255; for (int c = 0; c < 3; c++) /* 6 bits a channel: halves the file */ rgb = rgb << 8 | Math.max(0, Math.min(255, Math.round(p.c[(j * w + i) * 3 + c] * 63.75f) * 4)); atlas.setRGB(x + i, y + j, rgb); }
        });
        ImageIO.write(atlas, "png", f); System.out.println("painted " + owner.size() + " cells, " + f.length() / 1024 + " KB");
    }
}
