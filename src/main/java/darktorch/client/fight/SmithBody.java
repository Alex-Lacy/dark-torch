package darktorch.client.fight;

import darktorch.fight.Prop;
import darktorch.fight.Smith;
import darktorch.fight.Smith.Act;
import darktorch.fight.Smith.Blade;
import net.minecraft.util.Mth;

/** What the Smith's blades show, and what's lying about in his forge. */
final class SmithBody {
    private SmithBody() {}

    static void read(Smith e, FightState s) {
        s.more[0] = e.blade().ordinal();
        s.more[1] = e.cracks();
        s.more[2] = e.white() ? 1 : 0;
        int bands = 0, lit = 0;
        for (Blade b : Blade.values()) {
            if (e.band(b)) bands |= 1 << b.ordinal();
            if (e.lit(b)) lit = b.ordinal();
        }
        s.more[3] = bands;
        s.more[4] = lit;
    }

    /** What shows on whatever's in his fist, along the way it points: how hot it is, its cracks, and which band of his last one is alight. */
    static void marks(Rig r, FightState s) {
        Blade b = Blade.values()[(int) s.more[0]];
        if (s.dying >= 0 || b == Blade.NONE || b == Blade.DARTS || s.is(Act.WORKS) || s.is(Act.HAMMERS) || s.is(Act.HEATS)) return;
        r.nod(-90).turn(90);
        boolean white = s.more[2] > 0, hot = b == Blade.HOT;
        double from = 0.85, to = b == Blade.DOOR ? 3.36 : b == Blade.REACH ? 6.6 : b == Blade.MASTER ? 6.1 : 4.1, wide = b == Blade.DOOR ? 2.02 : b == Blade.REACH ? 0.3 : b == Blade.MASTER ? 1.14 : 0.64, deep = b == Blade.DOOR ? 0.46 : b == Blade.REACH ? 0.3 : b == Blade.MASTER ? 0.28 : 0.22;
        if (white || hot) r.bright(true).tint(white ? 0xFFFFF4DC : 0xFFFFB070).box(white ? "ochre_froglight_side" : "magma", -wide / 2, from, -deep / 2, wide / 2, to, deep / 2);
        if (b == Blade.MASTER) {
            // Each thing it's made of is a band along it, and the one that's coming is alight.
            Blade[] of = {Blade.REACH, Blade.DOOR, Blade.DARTS, Blade.HOT};
            for (int k = 0; k < 4; k++) if (((int) s.more[3] >> of[k].ordinal() & 1) != 0) {
                boolean lit = (int) s.more[4] == of[k].ordinal();
                r.bright(true).tint(lit ? 0xFFFFE0A0 : 0xFF7A3418).box(lit ? "shroomlight" : "magma", -0.62, 1.7 + k * 1.05, -0.17, 0.62, 2.1 + k * 1.05, 0.17);
            }
        }
        // Its cracks go right across, and show the heat inside.
        r.bright(true).tint(white ? 0xFF6A2A10 : 0xFFFF7A30);
        for (int k = 0; k < (int) s.more[1]; k++) r.push().move(0, from + (to - from) * (0.3 + 0.3 * k), 0).lean(k == 0 ? 24 : -31).round("magma", wide * 1.15, 0.1, deep + 0.06).pop();
        r.plain();
    }

    // ---- What's in his forge ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "iron_hand" -> {
                r.tint(0xFF8C8890).stand("iron_block", 0.36, 0.5, 0.26);
                for (int k = 0; k < 4; k++) r.push().move(-0.15 + k * 0.1, 0.5, 0).nod(-8).stand("iron_block", 0.07, 0.36 - Math.abs(k - 1.4) * 0.05, 0.07).move(0, 0.34, 0).stand("netherite_block", 0.03, 0.14, 0.03).pop();
                r.push().move(0.2, 0.3, 0).lean(-50).stand("iron_block", 0.08, 0.26, 0.08).pop().plain();
            }
            case "bellows" -> {
                float squash = 0.55f + 0.45f * Mth.sin((s.state * 6 + Math.min(6, s.since)) * 0.52f);
                r.push().move(0, 0.1, 0).tint(0xFF9A6A48).stand("dark_oak_planks", 1.7, 0.14, 1.5).move(0, 0.14, 0).stand("mud", 1.4, 0.2 + 0.7 * squash, 1.2).move(0, 0.2 + 0.7 * squash, 0).stand("dark_oak_planks", 1.7, 0.14, 1.5).move(0, 0.1, 0.9).round("dark_oak_log", 0.2, 0.2, 0.7).pop();
                r.push().move(-1, 0.6, -0.4).tint(0xFFFFFFFF).round("polished_blackstone", 0.8, 0.3, 0.3).pop();
            }
            case "bar" -> {
                Blade b = Blade.values()[s.state & 15];
                float beats = 0.85f + 0.15f * Mth.sin(s.ageInTicks * 0.5f);
                int c = (int) (255 * beats);
                r.bright(true).tint(0xFF000000 | 255 << 16 | c << 8 | (int) (170 * beats)).move(0, 0.12, 0);
                switch (b) {
                    case REACH -> r.round("magma", 2.8, 0.18, 0.18);
                    case DOOR -> r.round("magma", 1.8, 0.2, 1);
                    case DARTS -> {
                        for (int k = -1; k <= 1; k++) r.push().move(0, 0, k * 0.24).round("magma", 1.7, 0.12, 0.12).pop();
                    }
                    case HOT -> r.round("shroomlight", 1.9, 0.34, 0.4);
                    case MASTER -> r.round("shroomlight", 3, 0.2, 0.5).round("magma", 2.4, 0.24, 0.3);
                    default -> r.round("magma", 2, 0.18, 0.34);
                }
                if ((s.state & 16) != 0) r.tint(0xFF301008).bright(false).push().turn(30).round("blackstone", 0.08, 0.5, 1).pop();
                r.plain();
            }
            case "dart" -> r.push().move(0, 0, 0).nod(s.flying ? 95 : 14).tint(0xFFB9B4B8).stand("iron_block", 0.12, 2.3, 0.12).tint(0xFFFFFFFF).move(0, 2.1, 0).stand("netherite_block", 0.26, 0.4, 0.06).pop().plain();
            case "piece" -> {
                boolean magma = s.state == Blade.HOT.ordinal();
                r.tint(0xFFA8A2A6).push().move(0, 0.06, 0).turn(20).round(magma ? "magma" : "iron_block", s.state == Blade.DOOR.ordinal() ? 1.2 : 0.4, 0.1, 1.4).pop().push().move(0.7, 0.06, 0.5).turn(70).round(magma ? "magma" : "iron_block", 0.36, 0.1, 0.9).pop().plain();
            }
            default -> {}
        }
    }
}
