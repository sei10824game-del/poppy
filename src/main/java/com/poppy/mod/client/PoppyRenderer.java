package com.poppy.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Renders a creature's baked Rig with Anim poses: rounded skin, fur shells, wrapped decals, eye bloom. */
public class PoppyRenderer extends EntityRenderer<PoppyMob> {
    static final ResourceLocation WHITE = new ResourceLocation("poppyplaytime", "textures/entity/white.png");
    private static final RenderType SKIN = RenderType.entityCutoutNoCull(new ResourceLocation("poppyplaytime", "textures/entity/skin_atlas.png"));
    private static final RenderType HALO = RenderType.eyes(new ResourceLocation("poppyplaytime", "textures/entity/halo.png"));
    /** Vertices per frame above which every creature drops detail a little sooner. */
    private static final int BUDGET = 250_000;
    private static float frame, crowd = 1;
    private boolean blink, hurt, open;
    private int lod, layers;
    private final List<Runnable> late = new ArrayList<>();
    static final java.util.Set<String> STATES = java.util.Set.of("huggy", "kissy", "huggy_nm");
    static final java.util.Set<String> HURT = java.util.Set.of("toy_nm_eyes","proto_nm_eyes","toy","toy_nm","glare_maggie_mako","glare_allister_gator","glare_poe","glare_rabie_baby","glare_simon_smoke","glare_icky_licky","glare_baba_chops","glare_touille","longlegs","daddy","longlegs_nm","delight","delight_nm","bunzo","bunzo_nm","doey","yarnaby","boxy","poppy","lily","catbee","candy","bron","pj","catnap","catnap_nm","huggy","kissy","huggy_nm");
    static final java.util.Set<String> BLINK = java.util.Set.of("huggy_nm","glare_maggie_mako","glare_allister_gator","glare_poe","glare_rabie_baby","glare_simon_smoke","glare_icky_licky","glare_baba_chops","glare_touille","catnap","catnap_nm","proto_nm_eyes","toy","toy_nm","toy_nm_eyes","huggy","kissy","longlegs","daddy","longlegs_nm","delight","delight_nm","bunzo","bunzo_nm","doey","yarnaby","boxy","poppy","lily","catbee","candy","bron","pj");
    static final Map<String, ResourceLocation> DECALS = new HashMap<>();

    public PoppyRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0.6f; }
    @Override public ResourceLocation getTextureLocation(PoppyMob e) { return WHITE; }

    @Override public void render(PoppyMob e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        CreatureDef d = e.def; Rig rig = Rig.of(d); Motion mo = Motion.of(e, rig);
        ps.pushPose();
        float dead = e.deathTime > 0 ? Mth.clamp((e.deathTime + pt - 1) / Anim.DEATH, 0, 1) : 0;
        shadowRadius = d.w * 0.6f * (1 - 0.5f * dead);
        ps.mulPose(Axis.YP.rotationDegrees(180f - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));
        if (dead > 0) topple(ps, d, rig.biped, dead);
        float age = e.tickCount + pt, born = age / 14f;
        if (born < 1f && dead == 0) { float u = born - 1f; float k = 1f + 2.7f * u * u * u + 1.7f * u * u; ps.scale(k, k, k); }
        float hy = Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        Pose pose = Anim.compute(e, rig, mo, pt, age, Mth.clamp(hy, -75, 75), Mth.lerp(pt, e.xRotO, e.getXRot()));
        ps.scale(d.scale / 16f, d.scale / 16f, d.scale / 16f);
        ps.translate(0, pose.rootY * (1 - dead), 0);

        blink = (Anim.blinking(e) || System.getProperty("poppy.blink") != null) && e.getHealth() > 0 || dead > 0.55f;
        hurt = e.hurtTime > 0 || System.getProperty("poppy.hurt") != null || dead > 0; open = e.attacking() || e.isAggressive() && e.getHealth() > 0;
        if (frame != age) { frame = age; crowd = Mth.clamp(Mth.lerp(0.1f, crowd, crowd * Mth.sqrt(Mesh.emitted / (float) BUDGET)), 1, 3); Mesh.emitted = 0; }
        double dist = Math.sqrt(e.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())) / Mth.clamp(d.h / 2.2f, 0.8f, 2.2f) * crowd;
        lod = dist < 8 ? 0 : dist < 24 ? 1 : 2;
        layers = dist < 5 ? Mesh.SHELLS : dist < 9 ? 3 : dist < 16 ? 2 : 0;
        int ov = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0));
        VertexConsumer skin = buf.getBuffer(SKIN);
        for (Rig.Node n : rig.roots) draw(n, pose, ps, skin, buf, light, ov);
        for (Runnable r : late) r.run(); // decals and glows use other buffers, so they go after the body batch
        late.clear();
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }

    /** Fall with gravity, hit the ground, bounce once. Tall two-legged bodies pitch forward, everything else rolls onto its side. */
    private static void topple(PoseStack ps, CreatureDef d, boolean biped, float t) {
        float k = Mth.clamp((t - 0.22f) / 0.48f, 0, 1), f = k * k * k;
        if (t > 0.7f) { float b = (t - 0.7f) / 0.18f; if (b < 1) f -= 0.07f * 4 * b * (1 - b); }
        ps.translate(0, d.w * 0.3f * f, 0); // rest on the body's surface, not its axis
        if (biped && d.h >= 2f) ps.mulPose(Axis.XP.rotationDegrees(-f * 88f)); else ps.mulPose(Axis.ZP.rotationDegrees(f * 88f));
    }

    private void draw(Rig.Node n, Pose pose, PoseStack ps, VertexConsumer skin, MultiBufferSource buf, int light, int ov) {
        CreatureDef.Part p = n.p;
        if (lod == 2 && p.detail) return;
        float[] a = pose.g(p.name);
        ps.pushPose();
        ps.translate(p.px + a[3], p.py + a[4], p.pz + a[5]);
        ps.mulPose(new Quaternionf().rotationZYX(a[2], a[1], a[0]));
        ps.scale(a[6], a[7], a[8]);
        PoseStack.Pose pp = ps.last();
        int l = p.glow ? 0xF000F0 : light;
        if (p.decal != null) late.add(() -> decal(n, pp, buf, l, ov));
        else {
            boolean furry = n.fur != null && !p.glow && layers > 0;
            n.lod[furry ? 1 : lod].emit(pp, skin, new Mesh.Look(p.mat, p.color, 1, lod < 2 ? n.spec : 0, n.specPow, n.rim, 0, 0), l, ov);
            if (furry) n.fur.emit(pp, skin, new Mesh.Look((p.mat == 5 ? 2 : p.mat == 6 ? 3 : 1) * Mesh.COLS, p.color, 1.12f, 0, 1, n.rim, layers, n.furLen), l, ov);
            if (n.halo && lod < 2) late.add(() -> halo(n, pp, buf, light));
        }
        for (Rig.Node c : n.kids) draw(c, pose, ps, skin, buf, light, ov);
        ps.popPose();
    }

    private void decal(Rig.Node n, PoseStack.Pose pp, MultiBufferSource buf, int light, int ov) {
        CreatureDef.Part p = n.p;
        String name = hurt && HURT.contains(p.decal) && !(blink && BLINK.contains(p.decal)) ? p.decal + "_hurt" : blink && BLINK.contains(p.decal) ? p.decal + "_blink" : open && STATES.contains(p.decal) ? p.decal + "_open" : p.decal;
        VertexConsumer dv = buf.getBuffer(RenderType.entityTranslucent(DECALS.computeIfAbsent(name, k -> new ResourceLocation("poppyplaytime", "textures/entity/decal/" + k + ".png"))));
        if (n.decal != null) {
            float[] v = n.decal;
            for (int i = 0; i < v.length; i += 9) dv.vertex(pp.pose(), v[i], v[i + 1], v[i + 2]).color(1f, 1f, 1f, 1f).uv(v[i + 6], v[i + 7]).overlayCoords(ov).uv2(light).normal(pp.normal(), v[i + 3], v[i + 4], v[i + 5]).endVertex();
            return;
        }
        float x0 = p.cx - p.w / 2, x1 = p.cx + p.w / 2, y0 = p.cy - p.h / 2, y1 = p.cy + p.h / 2, z = p.cz - p.d / 2;
        for (float[] q : new float[][]{{x1, y0, 0, 1}, {x0, y0, 1, 1}, {x0, y1, 1, 0}, {x1, y1, 0, 0}}) dv.vertex(pp.pose(), q[0], q[1], z).color(1f, 1f, 1f, 1f).uv(q[2], q[3]).overlayCoords(ov).uv2(light).normal(pp.normal(), 0, 0, -1).endVertex();
    }

    /** Soft additive bloom around glowing eyes: strong in the dark, almost gone in daylight. */
    private static void halo(Rig.Node n, PoseStack.Pose pp, MultiBufferSource buf, int light) {
        CreatureDef.Part p = n.p;
        float lit = Math.max(light & 0xFFFF, (light >> 16) * Minecraft.getInstance().level.getSkyDarken(1)) / 240f;
        float s = 0.75f - 0.6f * Mth.clamp(lit, 0, 1);
        Matrix4f m = pp.pose();
        Vector3f c = m.transformPosition(new Vector3f(p.cx, p.cy, p.cz - p.d / 2));
        float sz = m.getScale(new Vector3f()).y * Math.max(p.w, p.h) * 1.9f;
        c.add(c.normalize(new Vector3f()).mul(-sz * 0.25f)); // towards the camera
        VertexConsumer vc = buf.getBuffer(HALO);
        for (int i = 0; i < 4; i++) { float u = i == 1 || i == 2 ? 1 : 0, v = i >= 2 ? 1 : 0;
            vc.vertex(c.x + (u - .5f) * 2 * sz, c.y + (v - .5f) * 2 * sz, c.z, (p.color >> 16 & 255) / 255f * s, (p.color >> 8 & 255) / 255f * s, (p.color & 255) / 255f * s, 1, u, v, OverlayTexture.NO_OVERLAY, 0xF000F0, 0, 0, 1); }
    }

    /** Tile size in model pixels: one texture repeat covers T px, offset per box so neighbours don't line up. */
    static final float T = 16f;
    static void box(Matrix4f m, Matrix3f n, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int c, int l, int ov) {
        float w = (x1 - x0) / T, h = (y1 - y0) / T, d = (z1 - z0) / T, o = ((x0 * 7.3f + y0 * 3.1f + z0 * 5.7f) % 1f + 1f) % 1f;
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        // -z (front), +z, -x, +x, -y, +y
        q(m, n, vc, r, g, b, l, ov, w, h, o, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        q(m, n, vc, r, g, b, l, ov, w, h, o, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        q(m, n, vc, r, g, b, l, ov, d, h, o, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        q(m, n, vc, r, g, b, l, ov, d, h, o, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        q(m, n, vc, r * 0.8f, g * 0.8f, b * 0.8f, l, ov, w, d, o, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        q(m, n, vc, r, g, b, l, ov, w, d, o, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
    }
    private static void q(Matrix4f m, Matrix3f n, VertexConsumer vc, float r, float g, float b, int l, int ov, float ua, float va, float o, float nx, float ny, float nz, float... v) {
        for (int i = 0; i < 4; i++)
            vc.vertex(m, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).color(r, g, b, 1f).uv(o + (i == 1 || i == 2 ? ua : 0), o + (i >= 2 ? va : 0)).overlayCoords(ov).uv2(l).normal(n, nx, ny, nz).endVertex();
    }
}
