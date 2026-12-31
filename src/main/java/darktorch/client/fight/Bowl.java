package darktorch.client.fight;

import net.minecraft.util.ARGB;

/** What moves in the Weeping Mother's bowl: her children, and what's shot at them. */
final class Bowl {
    private Bowl() {}

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "thread" -> {
                int bow = s.state & 15, lands = Math.max(1, s.state >> 4);
                float t = Math.min(1, s.since / lands), glows = 0.55f + 0.45f * t;
                double wide = (bow == 1 ? 0.34 : 0.13) * (0.6 + 0.6 * t);
                int gold = bow <= 1 || bow == 5 ? 0xFFE0A0 : 0xD8E8FF;
                r.push().nod(s.pitch).bright(true).tint(ARGB.scaleRGB(0xFF000000 | gold, 0.6f + 0.6f * glows)).box("white_concrete", -wide / 2, 0, -wide / 2, wide / 2, 64, wide / 2);
                // It drops down the thread in the last moment.
                float falls = s.since - (lands - 3);
                if (falls > 0) r.tint(0xFF000000 | gold).move(0, Math.max(0, 40 * (1 - falls / 3)), 0).box("white_concrete", -wide, 0, -wide, wide, 6, wide);
                r.pop().plain();
            }
            case "shaft" -> {
                boolean heavy = s.state == 1;
                double w = heavy ? 0.12 : 0.05, high = heavy ? 3.4 : 2;
                r.push().nod(s.pitch).tint(heavy || s.state == 0 || s.state == 5 ? 0xFFE8C888 : 0xFFD0D8E4).box("birch_planks", -w, -0.2, -w, w, high, w).move(0, high - 0.5, 0).sheet("white_wool", w * 6, 0.6).turn(90).sheet("white_wool", w * 6, 0.6).pop().plain();
            }
            case "tear" -> tear(r, s);
            default -> {}
        }
    }

    /** Her Tear, on its end, with something kind in the middle of it. It runs for as long as it's too large to lift. */
    private static void tear(Rig r, FightRenderers.PropState s) {
        float of = 1 - 0.7f * Math.min(7, s.state) / 7, beat = (float) Math.sin(s.age * 0.06f);
        r.push().size(of, of, of).move(0, 0.05 + 0.05 * beat, 0).turn(s.age * 0.6f).bright(true);
        int rows = 22;
        for (int k = 0; k < rows; k++) {
            // Round below, and drawn out to a point above.
            double t = (k + 0.5) / rows, w = wide(t), y = 3.4 * t;
            int g = (int) (128 + 90 * t);
            r.push().move(0, y, 0);
            for (int n = 0; n < 2; n++) r.turn(45).tint(0x78000000 | g - 62 << 16 | g << 8 | g + 30).round(LIGHT, w * 1.7, 3.4 / rows, w * 1.7);
            r.pop();
        }
        r.tint(0xFFFFE0C4).push().move(0, 1.05, 0).turn(45).round(LIGHT, 0.34 + 0.06 * beat, 0.5, 0.34 + 0.06 * beat).pop();
        // A glint down one side.
        r.tint(0xFFF1FBFA).push().move(0.6, 1.5, 0.6).turn(45).round(LIGHT, 0.16, 0.62, 0.05).pop();
        if (s.state < 7) for (int k = 0; k < 8; k++) {
            float t = (s.age * 0.02f + k * 0.37f) % 1, a = k * 2.399f, out = 0.92f * (float) wide(1 - t);
            r.push().move(out * Math.cos(a), 3.4 * (1 - t), out * Math.sin(a)).tint(0xFFCDE8EE).round(LIGHT, 0.06, 0.16, 0.06).pop();
        }
        r.plain().bright(false).pop();
    }

    private static double wide(double t) {
        return t < 0.34 ? Math.sqrt(1 - Math.pow((0.34 - t) / 0.36, 2)) : Math.pow(1 - (t - 0.34) / 0.66, 1.25) * (1 - 0.25 * Math.sin(Math.PI * (t - 0.34) / 0.66));
    }

    private static final String LIGHT = "darktorch:fight/light";

    /** Gold in what was broken and has been mended. */
    static void mended(Rig r) {
        r.push().size(0.95f, 0.95f, 0.95f);
        for (int j = 0; j < 3; j++) r.push().move(0, 0.5 + j * 0.3, 0).lean(20 - j * 25).tint(0xFFB89860).round("gold_block", 0.56, 0.03, 0.4).pop();
        r.pop().plain();
    }
}
