package com.poppy.mod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;

/** One puff of gas: swells, turns slowly, rises and thins out. */
class MistParticle extends TextureSheetParticle {
    /** The stock particle shader drops everything under 10% opacity, which would cut hard edges into thin smoke. */
    private static final ParticleRenderType SMOKE = new ParticleRenderType() {
        @Override public void begin(BufferBuilder b, TextureManager t) {
            RenderSystem.depthMask(false); RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }
        @Override public void end(Tesselator t) { t.getBuilder().setQuadSorting(VertexSorting.DISTANCE_TO_ORIGIN); t.end(); }
        @Override public String toString() { return "poppyplaytime:smoke"; }
    };
    private final float size, spin, r, g, b;

    MistParticle(ClientLevel l, double x, double y, double z, double dx, double dy, double dz, DustParticleOptions o, SpriteSet s) {
        super(l, x, y + 0.2 + o.getScale() * 0.3 + l.random.nextFloat() * 0.4, z);
        xd = dx * 0.5 + (random.nextFloat() - 0.5f) * 0.02f; yd = Math.abs(dy) * 0.3 + 0.004 + random.nextFloat() * 0.012; zd = dz * 0.5 + (random.nextFloat() - 0.5f) * 0.02f;
        friction = 0.96f; hasPhysics = false; lifetime = 34 + random.nextInt(26);
        size = o.getScale() * (0.5f + random.nextFloat() * 0.35f); spin = (random.nextFloat() - 0.5f) * 0.035f; roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        float v = 0.75f + random.nextFloat() * 0.3f; r = Math.min(1, o.getColor().x() * v); g = Math.min(1, o.getColor().y() * v); b = Math.min(1, o.getColor().z() * v);
        pickSprite(s); light(); alpha = 0;
    }
    /** That shader has no light map either, so the puff is shaded by hand. */
    private void light() { float k = 0.25f + 0.05f * level.getMaxLocalRawBrightness(BlockPos.containing(x, y, z)); setColor(r * k, g * k, b * k); }
    @Override public void tick() { oRoll = roll; light(); roll += spin; super.tick(); float t = age / (float) lifetime; alpha = 0.42f * Math.min(1, t * 6) * (1 - t) * (1 - t * 0.4f); }
    @Override public float getQuadSize(float pt) { float t = Math.min(1, (age + pt) / lifetime); return size * (0.6f + 1.1f * Mth.sqrt(t)); }
    @Override public ParticleRenderType getRenderType() { return SMOKE; }

    /** Lingering clouds ask for a full disc of dust every tick (rising at exactly 0.01); a quarter of that is plenty for big soft puffs. */
    static MistParticle make(DustParticleOptions o, ClientLevel l, double x, double y, double z, double dx, double dy, double dz, SpriteSet s) {
        return dy == 0.01F && l.random.nextInt(4) > 0 ? null : new MistParticle(l, x, y, z, dx, dy, dz, o, s);
    }
}
