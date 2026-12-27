package com.poppy.mod.creature;

import java.util.ArrayList;
import java.util.List;

/** Batch H – extra canon villains not covered earlier (Pianosaurus). */
public final class BatchH {
    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(pianosaurus());
        return l;
    }

    /** Green theropod with a piano-key underside, three coloured horns (red/orange/yellow), long spiked neck and tail. */
    static CreatureDef pianosaurus() {
        int gr = 0x58b848, wh = 0xf4f1ea;
        CreatureDef d = CreatureDef.of("pianosaurus", "Pianosaurus", "ピアノサウルス").size(1.8f, 3.6f).hp(260).dmg(10).speed(0.3).kbRes(0.8).armor(3).egg(gr, wh).spawn(1);
        return d.atk(com.poppy.mod.entity.Atk.BITE, 12, 4.4f, 0, 50);
    }
    private BatchH() {}
}
