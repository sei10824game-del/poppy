package com.poppy.mod.client;

import com.poppy.mod.Poppy;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Dev-only visual check. -Dpoppy.shot=id,id;id,id : each ';' group is lined up in front of the player and photographed in turn (poppy_00.png ...), then the game quits.
 * poppy.yaw/gap/dist/pitch place them (gap/dist 0 = fit to size), poppy.time sets the clock, poppy.film=count:step takes a sequence per group,
 * poppy.atk=INDEX:OFFSET / poppy.kill=OFFSET start an attack / kill OFFSET ticks before the first picture.
 */
public class DevShot {
    private static final int SETTLE = 40;
    private final java.util.List<PoppyMob> mobs = new java.util.ArrayList<>();
    private final String[] groups = System.getProperty("poppy.shot").split(";"), film = System.getProperty("poppy.film", "1:1").split(":");
    private final int count = Integer.parseInt(film[0]), step = Integer.parseInt(film[1]), span = SETTLE + count * step + 2;
    private volatile int group = -1, since;
    private int shot;

    private static double num(String k, String def) { return Double.parseDouble(System.getProperty("poppy." + k, def)); }

    @SubscribeEvent public void server(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount < (group < 0 ? 60 : 110)) return;
        if (group < 0) {
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); // attacks must not shove the camera
            var lv = p.serverLevel(); lv.setDayTime(Long.getLong("poppy.time", 6000L)); lv.setWeatherParameters(6000, 0, false, false);
            for (int dx = -40; dx <= 40; dx++) for (int dz = -8; dz <= 40; dz++) lv.setBlock(new net.minecraft.core.BlockPos(dx, 220, dz), net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 2);
            p.teleportTo(0.5, 221, 0.5); p.setYRot(0); p.setXRot((float) num("pitch", "3"));
        }
        if (group < 0 || since >= span) {
            if (group + 1 < groups.length) { spawn(p, groups[group + 1].split(",")); since = 0; group++; } else group = groups.length;
            return;
        }
        since++;
        String atk = System.getProperty("poppy.atk"), kill = System.getProperty("poppy.kill");
        if (atk != null) { int i = Integer.parseInt(atk.split(":")[0]); if (since == SETTLE - Integer.parseInt(atk.split(":")[1])) for (PoppyMob m : mobs) if (m.def.attacks.size() > i) m.startAttack(i); }
        if (kill != null && since == SETTLE - Integer.parseInt(kill)) mobs.forEach(PoppyMob::kill);
    }

    private void spawn(ServerPlayer p, String[] ids) {
        mobs.forEach(PoppyMob::discard); mobs.clear();
        var lv = p.serverLevel(); float yaw = (float) num("yaw", "180"); double gap = num("gap", "0"), dist = num("dist", "0"), w = 0, tall = 0;
        java.util.List<Double> xs = new java.util.ArrayList<>();
        for (String id : ids) { var t = Poppy.TYPES.get(id); if (t == null) continue; PoppyMob m = t.get().create(lv); mobs.add(m); double half = gap > 0 ? gap / 2 : Math.max(m.def.w, m.def.h * 0.55) * 0.75 + 0.2; xs.add(w + half); w += half * 2; tall = Math.max(tall, m.def.h); }
        if (dist == 0) dist = Math.max(w * 0.42, tall * 0.8 + 0.6) + 0.8;
        for (int i = 0; i < mobs.size(); i++) {
            PoppyMob m = mobs.get(i);
            m.moveTo(0.5 + w / 2 - xs.get(i), 221, 0.5 + dist, yaw, 0);
            m.setNoAi(true); m.setPersistenceRequired(); m.setYHeadRot(yaw); m.setYBodyRot(yaw); lv.addFreshEntity(m);
        }
    }

    @SubscribeEvent public void client(TickEvent.ClientTickEvent e) {
        var mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.player == null) return;
        mc.options.hideGui = true;
        if (group >= groups.length) { mc.stop(); return; }
        if (group >= 0 && shot < (group + 1) * count && since >= SETTLE + shot % count * step && shot / count == group) Screenshot.grab(mc.gameDirectory, String.format("poppy_%02d.png", shot++), mc.getMainRenderTarget(), m -> { });
    }
}
