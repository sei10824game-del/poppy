package com.poppy.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Camera shake from heavy footsteps, slams and roars. Scales with the vanilla "Distortion Effects" accessibility slider. */
public final class ClientFx {
    private static float trauma, last;

    public static void particles(net.minecraftforge.client.event.RegisterParticleProvidersEvent e) { e.registerSpriteSet(com.poppy.mod.Poppy.MIST.get(), s -> (o, l, x, y, z, dx, dy, dz) -> MistParticle.make(o, l, x, y, z, dx, dy, dz, s)); }

    static void shake(Vec3 at, float power, float range) {
        double d = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
        if (d < range) trauma = Math.min(1, Math.max(trauma, power * (float) (1 - d / range)));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) { if (e.phase == TickEvent.Phase.END) { last = trauma; trauma = Math.max(0, trauma * 0.86f - 0.008f); } }
    @SubscribeEvent public static void camera(ViewportEvent.ComputeCameraAngles e) {
        var mc = Minecraft.getInstance();
        float s = Mth.lerp((float) e.getPartialTick(), last, trauma) * mc.options.screenEffectScale().get().floatValue();
        if (s < 0.004f || mc.player == null) return;
        float t = mc.player.tickCount + (float) e.getPartialTick();
        e.setPitch(e.getPitch() + s * 3.2f * (Mth.sin(t * 2.1f) + 0.5f * Mth.sin(t * 4.7f + 1)));
        e.setYaw(e.getYaw() + s * 1.8f * Mth.sin(t * 1.7f + 2)); e.setRoll(e.getRoll() + s * 2.4f * Mth.sin(t * 2.6f + 4));
    }
    private ClientFx() {}
}
