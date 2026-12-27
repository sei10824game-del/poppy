package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;

final class HuggyWuggy {
    static CreatureDef def() {
        return CreatureDef.of("huggy_wuggy", "Huggy Wuggy", "ハギーワギー").size(1.1f, 4.9f).hp(140).dmg(8).speed(0.34).kbRes(0.6).egg(0x2f6fe0, 0xd8262b).spawn(1)
                .atk(Atk.SWIPE, 8, 4.2f, 0, 30)
                .atk(Atk.GRAB, 7, 3.2f, 0, 160, 50, "")
                .atk(Atk.CHARGE, 9, 14f, 5f, 200)
                .atk(Atk.SCREAM, 3, 9f, 3f, 260);
    }
}
