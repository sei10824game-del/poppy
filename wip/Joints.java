package com.poppy.mod.creature;

import java.util.ArrayList;
import java.util.List;

/** Splits single-box limbs at mid length so every creature gets real knees and elbows (parts shin#/fore#). */
final class Joints {
    static void split(CreatureDef d) {
        List<CreatureDef.Part> all = new ArrayList<>(d.parts);
        for (var q : all) {
            if (!q.name.matches("^(leg|arm)[B-D]?[LR]$") || q.decal != null) continue;
            boolean leg = q.name.startsWith("leg");
            String low = (leg ? "shin" : "fore") + q.name.substring(3);
            if (q.cy > -q.h * 0.3f || q.h < 1.35f * Math.max(q.w, q.d)) continue; // only limbs that hang from their pivot
            boolean jointed = d.parts.stream().anyMatch(k -> k.name.equals(low) || q.name.equals(k.parent) && k.name.matches("^(fore|shin|legL?r?\\d).*"));
            if (jointed) continue;
            int i = d.parts.indexOf(q);
            var up = copy(q, q.name, q.parent, q.px, q.py, q.pz, q.h / 2, q.cy + q.h / 4);
            up.walkAmp = q.walkAmp; up.walkPhase = q.walkPhase; up.swayAmp = q.swayAmp; up.swaySpeed = q.swaySpeed; up.swayPhase = q.swayPhase; up.swayAxis = q.swayAxis; up.rx = q.rx; up.ry = q.ry; up.rz = q.rz; up.scl = q.scl;
            d.parts.set(i, up);
            d.parts.add(i + 1, copy(q, low, q.name, 0, q.cy, 0, q.h / 2, -q.h / 4));
            for (int k = i + 2; k < d.parts.size(); k++) {
                var c = d.parts.get(k);
                if (!q.name.equals(c.parent) || c.py + c.cy > q.cy + 0.01f) continue;
                var m = new CreatureDef.Part(c.name, low, c.px, c.py - q.cy, c.pz, c.w, c.h, c.d, c.cx, c.cy, c.cz, c.color);
                m.glow = c.glow; m.mat = c.mat; m.decal = c.decal; m.detail = c.detail; m.rx = c.rx; m.ry = c.ry; m.rz = c.rz; m.scl = c.scl;
                m.walkAmp = c.walkAmp; m.walkPhase = c.walkPhase; m.swayAmp = c.swayAmp; m.swaySpeed = c.swaySpeed; m.swayPhase = c.swayPhase; m.swayAxis = c.swayAxis;
                d.parts.set(k, m);
            }
        }
    }
    private static CreatureDef.Part copy(CreatureDef.Part q, String name, String parent, float px, float py, float pz, float h, float cy) {
        var n = new CreatureDef.Part(name, parent, px, py, pz, q.w, h, q.d, q.cx, cy, q.cz, q.color);
        n.glow = q.glow; n.mat = q.mat; n.detail = q.detail; return n;
    }
    private Joints() {}
}
