package darktorch.client.fight;

import darktorch.client.ConcordancerAnimations;
import darktorch.client.ConcordancerModel;
import darktorch.fight.Concordancer;
import darktorch.fight.Concordancer.Act;
import darktorch.fight.Concordancer.Deed;
import java.util.function.Predicate;
import net.minecraft.util.Mth;

/** The Concordancer, and his six books with a picture on the back of each. */
final class ConcordancerBody {
    private ConcordancerBody() {}

    private static final String SHELF = "darktorch:abyss/sage_shelf", STONE = "darktorch:abyss/sagestone_bricks", PAPER = "white_wool", INK = "black_concrete";
    /** What each book is bound in. */
    private static final int[] BOUND = {0xFF8C3A3A, 0xFF4F6E3C, 0xFF3D5A86, 0xFF8A6A2E, 0xFF7A4A2A, 0xFF5E4C86};
    /** Seven by seven, from the top. */
    private static final String[][] PICTURES = {
            {"......x", ".....xx", "....xx.", "x..xx..", ".xxx...", ".xx....", "x..x..."},
            {".xxx...", "x..x...", "...xx..", "xxxxxxx", "...xx..", "x..x...", ".xxx..."},
            {"xxxxxxx", "x..x..x", "x..x..x", "xxxxxxx", "x..x..x", ".x.x.x.", "..xxx.."},
            {"...x...", "..xxx..", ".xxxxx.", "...x...", "...x...", ".......", "xxxxxxx"},
            {".......", "..xxx..", ".xxxxx.", "xx.x.xx", "xxxxxxx", ".xxxxx.", "......."},
            {"x.....x", "xx...xx", "xxx.xxx", "xxxxxxx", ".xxxxx.", "..x.x..", "......."}};

    private static Predicate<FightState> is(Deed d) {
        return s -> s.more[0] == d.ordinal();
    }

    static final Played.Look<Concordancer> LOOK = new Played.Look<Concordancer>("chokmah/concordancer", ConcordancerModel::createBodyLayer).sized(1, 0.6)
            .stands(ConcordancerAnimations.IDLE, ConcordancerAnimations.MOVE, 0.4)
            .on(Act.ARRIVES, ConcordancerAnimations.READS, 0, 0, 20, 0.3, 40, 0.75, 60, 0.3, Concordancer.ARRIVE, 1.5)
            .on(Act.READS, ConcordancerAnimations.READS, Concordancer.READ, 1.5)
            .on(Act.MIMES, is(Deed.BLADE), ConcordancerAnimations.MIME_BLADE).on(Act.MIMES, is(Deed.SHOT), ConcordancerAnimations.MIME_SHOT).on(Act.MIMES, is(Deed.GUARD), ConcordancerAnimations.MIME_GUARD)
            .on(Act.MIMES, is(Deed.LEAP), ConcordancerAnimations.MIME_LEAP).on(Act.MIMES, is(Deed.MEAL), ConcordancerAnimations.MIME_MEAL).on(Act.MIMES, ConcordancerAnimations.MIME_WING)
            .on(Act.SHELF, ConcordancerAnimations.SHELF_MARK, Concordancer.CALLS, 1.2, Concordancer.SHELF_ENDS, 1.8).on(Act.SLIDE, ConcordancerAnimations.SHELF_MARK, Concordancer.CALLS, 1.2, Concordancer.SHELF_ENDS, 1.8)
            .on(Act.LEANS, ConcordancerAnimations.LEANS, Concordancer.LEAN - Concordancer.DOWN, 1.95, Concordancer.LEAN_ENDS, 2.6)
            .on(Act.PEN, ConcordancerAnimations.PEN, Concordancer.THRUST, 0.86, Concordancer.PEN_ENDS, 1.5).on(Act.MARGIN, ConcordancerAnimations.MARGIN, Concordancer.LINE, 1.15, Concordancer.LINE_ENDS, 1.7)
            .on(Act.REFUTED, ConcordancerAnimations.REFUTED).on(Act.PINNED, ConcordancerAnimations.REFUTED).on(Act.ENDS, ConcordancerAnimations.DEATH, Concordancer.END, 3)
            .dies(ConcordancerAnimations.DEATH, Concordancer.END)
            .reads((e, s) -> s.more[0] = e.says());

    private static void picture(Rig r, int k, double dot, int tint) {
        r.bright(true).tint(tint);
        String[] of = PICTURES[k % PICTURES.length];
        for (int y = 0; y < 7; y++) for (int x = 0; x < 7; x++) if (of[y].charAt(x) == 'x') r.box("white_concrete", (x - 3.5) * dot, (3 - y) * dot, -0.03, (x - 2.5) * dot, (4 - y) * dot, 0.03);
        r.plain();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "tome" -> {
                int k = s.state & 7, out = s.state >> 3 & 7;
                boolean cited = (s.state >> 6 & 1) != 0;
                // Each notch is a third of the way off the shelf, and the last of them tips it.
                float t = Math.min(1, s.since / 5);
                r.push().move(0, 0, out * 0.3 - (1 - t) * 0.1 * Math.min(1, out)).nod(out >= 3 ? 14 : 0);
                r.tint(BOUND[k]).box("white_wool", -0.62, 0, -0.55, -0.5, 2, 0.45).box("white_wool", 0.5, 0, -0.55, 0.62, 2, 0.45).box("white_wool", -0.62, 0, 0.4, 0.62, 2, 0.5).plain();
                r.box(PAPER, -0.5, 0.06, -0.5, 0.5, 1.94, 0.4);
                r.push().move(0, 1.1, 0.53);
                picture(r, k, 0.14, cited ? 0xFFFF6A4A : out == 0 ? 0xFFB49A62 : 0xFFFFE9A8);
                r.pop().pop();
                // How far out it is, as marks on the ledge under it.
                r.bright(true);
                for (int n = 0; n < 3; n++) r.tint(n < out ? 0xFFFFE9A8 : 0xFF2A2E36).box("white_concrete", n * 0.34 - 0.47, -0.32, 0.98, n * 0.34 - 0.21, -0.1, 1.02);
                r.plain();
            }
            case "word" -> {
                r.turn(s.yaw + s.age * 2.4f);
                float grows = Math.min(1, s.age / 6);
                r.size(grows, grows, grows);
                picture(r, s.state, 0.17, 0xFFFF6A4A);
                r.push().lean(45).bright(true).tint(0xFFD8D2C0).box("white_concrete", -0.95, -0.06, -0.05, 0.95, 0.06, 0.05).pop().plain();
            }
            case "glow" -> {
                int a = (int) (70 + 60 * Mth.sin(s.age * 0.6f));
                r.bright(true).tint(a << 24 | 0xFFF0C0);
                if (s.state == 0) r.box("white_concrete", -0.56, 1, -2.06, 0.56, 5.05, 2.06);
                else r.tint(a + 60 << 24 | 0xFFB060).box("white_concrete", -0.58, 0, -2.08, 0.58, 0.9, 2.08);
                r.plain();
            }
            case "fallen" -> {
                // It goes over from its foot, and lies there.
                float t = Math.min(1, s.age / Concordancer.DOWN);
                r.nod(86 * t * t);
                for (int x = -2; x < 2; x++) for (int y = 0; y < 5; y++) r.box(SHELF, x, y, -0.5, x + 1, y + 1, 0.5);
            }
            case "leaf" -> {
                boolean low = (s.state & 8) != 0;
                r.push().move(0, low ? 0.02 : 0, 0);
                if (!low) r.turn(s.age * 31).nod(s.age * 23);
                int k = s.state & 7;
                r.tint(BOUND[k % BOUND.length]).box("white_wool", -0.26, 0, -0.34, 0.26, 0.05, 0.34).box("white_wool", -0.26, 0.15, -0.34, 0.26, 0.2, 0.34).plain().box(PAPER, -0.23, 0.05, -0.31, 0.24, 0.15, 0.31).pop();
            }
            case "ink" -> {
                float in = Math.min(1, s.age / 5);
                r.box(INK, -0.5, 0, -2.5 * in, 0.5, 0.03, 2.5 * in);
                for (int k = 0; k < 6; k++) r.box(INK, k % 2 == 0 ? 0.5 : -0.75, 0, k * 0.8 * in - 2.3 * in, k % 2 == 0 ? 0.8 : -0.5, 0.025, k * 0.8 * in - 2 * in);
            }
            default -> {}
        }
    }
}
