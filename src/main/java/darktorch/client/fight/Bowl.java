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
            default -> {}
        }
    }

    /** Gold in what was broken and has been mended, and an arrow in what's cracked. */
    static void marks(Rig r, boolean cracked, boolean mended) {
        r.push().size(0.95f, 0.95f, 0.95f);
        if (mended) for (int j = 0; j < 3; j++) r.push().move(0, 0.5 + j * 0.3, 0).lean(20 - j * 25).tint(0xFFB89860).round("gold_block", 0.56, 0.03, 0.4).pop();
        if (cracked) {
            for (int j = 0; j < 3; j++) r.push().move(0, 0.55 + j * 0.28, 0).lean(35 - j * 40).tint(0xFF202026).round("blackstone", 0.54, 0.035, 0.4).pop();
            r.push().move(0.1, 0.9, 0).nod(14).lean(10).tint(0xFFE8C888).stand("birch_planks", 0.05, 1.3, 0.05).pop();
        }
        r.pop().plain();
    }
}
