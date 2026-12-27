package com.poppy.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.creature.Creatures;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** Offline model viewer: draws baked creatures to transparent PNGs in seconds, without starting Minecraft (see tools/preview.sh). */
final class Preview implements VertexConsumer {
    static BufferedImage atlas; static int[] tex; static int TW, TH;
    final int W, H; final float[] z; final int[] px; final float f, dist, cy;
    final float[] q = new float[4 * 11]; int n;
    Preview(int size, float dist, float cy) { W = H = size; z = new float[W * H]; java.util.Arrays.fill(z, -1e9f); px = new int[W * H]; f = size * 1.55f; this.dist = dist; this.cy = cy; }

    @Override public void vertex(float x, float y, float zz, float r, float g, float b, float a, float u, float v, int ov, int light, float nx, float ny, float nz) {
        float l = light > 0xF00000 ? 1 : Math.min(1, 0.6f * (Math.max(0, 0.162f * nx + 0.811f * ny + 0.567f * nz) + Math.max(0, -0.162f * nx + 0.811f * ny - 0.567f * nz)) + 0.4f);
        int o = n * 11; q[o] = W / 2f - -x * f / -zz; q[o + 1] = H / 2f - y * f / -zz; q[o + 2] = zz; q[o + 3] = r * l; q[o + 4] = g * l; q[o + 5] = b * l; q[o + 6] = u; q[o + 7] = v;
        if (++n == 4) { n = 0; tri(0, 1, 2); tri(0, 2, 3); }
    }
    private void tri(int a, int b, int c) {
        a *= 11; b *= 11; c *= 11;
        float x0 = q[a], y0 = q[a + 1], x1 = q[b], y1 = q[b + 1], x2 = q[c], y2 = q[c + 1], A = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
        if (Math.abs(A) < 1e-6f) return;
        int ax = (int) Math.max(0, Math.min(x0, Math.min(x1, x2))), bx = (int) Math.min(W - 1, Math.max(x0, Math.max(x1, x2)) + 1), ay = (int) Math.max(0, Math.min(y0, Math.min(y1, y2))), by = (int) Math.min(H - 1, Math.max(y0, Math.max(y1, y2)) + 1);
        for (int y = ay; y <= by; y++) for (int x = ax; x <= bx; x++) {
            float X = x + .5f, Y = y + .5f, w0 = ((x1 - X) * (y2 - Y) - (x2 - X) * (y1 - Y)) / A, w1 = ((x2 - X) * (y0 - Y) - (x0 - X) * (y2 - Y)) / A, w2 = 1 - w0 - w1;
            if (w0 < 0 || w1 < 0 || w2 < 0) continue;
            float d = w0 * q[a + 2] + w1 * q[b + 2] + w2 * q[c + 2]; int i = y * W + x; if (d <= z[i]) continue;
            int t = tex[Math.min(TH - 1, Math.max(0, (int) ((w0 * q[a + 7] + w1 * q[b + 7] + w2 * q[c + 7]) * TH))) * TW + Math.min(TW - 1, Math.max(0, (int) ((w0 * q[a + 6] + w1 * q[b + 6] + w2 * q[c + 6]) * TW)))];
            if ((t >>> 24) < 26) continue;
            z[i] = d; int col = 0xFF; for (int k = 0; k < 3; k++) col = col << 8 | Math.min(255, (int) ((t >> 16 - 8 * k & 255) * (w0 * q[a + 3 + k] + w1 * q[b + 3 + k] + w2 * q[c + 3 + k])));
            px[i] = col;
        }
    }
    static void draw(Rig.Node n, PoseStack ps, Preview vc, boolean open) {
        CreatureDef.Part p = n.p; if (p.when == (open ? 1 : 2)) return;
        ps.pushPose(); ps.translate(p.px, p.py, p.pz); ps.mulPose(new Quaternionf().rotationZYX(p.rz, p.ry, p.rx)); if (p.scl != 0) ps.scale(p.scl, p.scl, p.scl);
        int l = p.glow ? 0xF000F0 : 0xA000A0; boolean furry = n.fur != null && !p.glow;
        n.lod[furry ? 1 : LOD].emit(ps.last(), vc, new Mesh.Look(Mesh.tileOf(p.mat), p.color, Mesh.BRIGHT[p.mat], n.spec, n.specPow, n.rim, 0, 0), l, 0);
        if (n.art[0] != null) n.art[LOD].emit(ps.last(), vc, new Mesh.Look(-1, 0xffffff, 1, n.spec, n.specPow, n.rim, 0, 0), l, 0);
        if (furry && LOD == 0) n.fur.emit(ps.last(), vc, new Mesh.Look(Mesh.furOf(p.mat), p.color, 1.3f, 0, 1, n.rim, Mesh.SHELLS, n.furLen), l, 0);
        for (Rig.Node c : n.kids) draw(c, ps, vc, open);
        ps.popPose();
    }
    static final int LOD = Integer.getInteger("lod", 0);

    /** args: output dir, size, yaw degrees, ids (all = everything; id+ = attacking state) */
    public static void main(String[] a) throws Exception {
        atlas = ImageIO.read(new File("src/main/resources/assets/poppyplaytime/textures/entity/skin_atlas.png")); TW = atlas.getWidth(); TH = atlas.getHeight(); tex = atlas.getRGB(0, 0, TW, TH, null, 0, TW);
        try { net.minecraft.SharedConstants.tryDetectVersion(); net.minecraft.server.Bootstrap.bootStrap(); } catch (Throwable t) { System.out.println("bootstrap: " + t); } // registries only; creature data needs mob effects
        try { Creatures.ALL.size(); } catch (Throwable t) { while (t.getCause() != null) t = t.getCause(); System.out.println(t); for (int i = 0; i < 5; i++) System.out.println("  " + t.getStackTrace()[i]); System.exit(1); }
        int size = Integer.parseInt(a[1]), ss = 2; float yaw = Float.parseFloat(a[2]), pitch = Float.parseFloat(System.getProperty("pitch", "6"));
        java.util.List<String> ids = a[3].equals("all") ? Creatures.ALL.stream().map(d -> d.id).toList() : java.util.List.of(a).subList(3, a.length);
        ids.parallelStream().forEach(raw -> { try {
            boolean open = raw.endsWith("+"); String id = raw.replace("+", ""); CreatureDef d = Creatures.BY_ID.get(id); long t0 = System.nanoTime(); Rig r = new Rig(d); long ms = (System.nanoTime() - t0) / 1000000;
            float[] lo = {1e9f, 1e9f, 1e9f}, hi = {-1e9f, -1e9f, -1e9f}; Vector3f v = new Vector3f();
            boolean face = Boolean.getBoolean("face") && r.by.containsKey("head"); // -Dface=true: frame the head only
            for (var n : r.by.values()) if (n.p.shape != 3 && (!face || n.p.name.matches("head|jaw|face"))) for (int i = 0; i < 8; i++) { n.rest.transformPosition(n.p.cx + ((i & 1) - .5f) * n.p.w, n.p.cy + ((i >> 1 & 1) - .5f) * n.p.h, n.p.cz + ((i >> 2) - .5f) * n.p.d, v); for (int k = 0; k < 3; k++) { lo[k] = Math.min(lo[k], v.get(k)); hi[k] = Math.max(hi[k], v.get(k)); } }
            float ext = Math.max(hi[1] - lo[1], Math.max(hi[0] - lo[0], (hi[2] - lo[2]) * (float) Math.abs(Math.sin(Math.toRadians(yaw))))), dist = ext * (face ? 2.1f : 1.75f) + (hi[2] - lo[2]) / 2;
            Preview p = new Preview(size * ss, dist, 0); PoseStack ps = new PoseStack();
            ps.translate(0, 0, -dist); ps.mulPose(new Quaternionf().rotationX((float) Math.toRadians(pitch))); ps.mulPose(new Quaternionf().rotationY((float) Math.toRadians(180 + yaw))); ps.translate(-(lo[0] + hi[0]) / 2, -(lo[1] + hi[1]) / 2, -(lo[2] + hi[2]) / 2);
            synchronized (Preview.class) { for (var n : r.roots) draw(n, ps, p, open); } // Mesh.emit reuses one buffer
            BufferedImage big = new BufferedImage(p.W, p.H, BufferedImage.TYPE_INT_ARGB); big.setRGB(0, 0, p.W, p.H, p.px, 0, p.W);
            BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB); var g = out.createGraphics(); g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR); g.drawImage(big, 0, 0, size, size, null); g.dispose();
            ImageIO.write(out, "png", new File(a[0], raw + ".png"));
            int verts = 0; for (var n : r.by.values()) { boolean fur = n.fur != null && !n.p.glow; verts += (n.art[0] == null ? 0 : n.art[0].v.length / Mesh.S) + n.lod[fur ? 1 : 0].v.length / Mesh.S + (fur ? n.fur.v.length / Mesh.S * 5 : 0); }
            System.out.printf("%s parts %d verts %d thrift %d bake %dms h %.1f/%.1f feet %.2f w %.1f (box %.1f) legs %s arms %s%n", raw, r.by.size(), verts, r.thrift, ms, hi[1], d.h * 16, lo[1], hi[0] - lo[0], d.w * 16, r.legs.stream().map(l -> l.name).toList(), r.arms.stream().map(l -> l.name).toList());
        } catch (Throwable t) { System.out.println(raw + " FAILED"); for (Throwable c = t; c != null; c = c.getCause()) { System.out.println("  " + c); for (int i = 0; i < Math.min(6, c.getStackTrace().length); i++) System.out.println("    " + c.getStackTrace()[i]); } } });
        System.exit(0);
    }

    @Override public VertexConsumer vertex(double x, double y, double z) { return this; }
    @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
    @Override public VertexConsumer uv(float u, float v) { return this; }
    @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
    @Override public VertexConsumer uv2(int u, int v) { return this; }
    @Override public VertexConsumer normal(float x, float y, float z) { return this; }
    @Override public void endVertex() {}
    @Override public void defaultColor(int r, int g, int b, int a) {}
    @Override public void unsetDefaultColor() {}
}
