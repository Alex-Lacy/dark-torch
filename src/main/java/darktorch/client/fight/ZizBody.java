package darktorch.client.fight;

import darktorch.client.ZizAnimations;
import darktorch.client.ZizModel;
import darktorch.fight.Ziz;
import darktorch.fight.Ziz.Act;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The Ziz: an eagle thirty-two from tip to tip, with six long feathers that hold the lightning, and the storm round it. */
final class ZizBody {
    private ZizBody() {}


    static final Played.Look<Ziz> LOOK = new Played.Look<Ziz>("chesed/ziz", ZizModel::createBodyLayer).sized(3, 3)
            .stands(ZizAnimations.FLY, null, 1).later(ZizAnimations.COVER, null).on(Act.BROODS, ZizAnimations.TEND).on(Act.TENDS, ZizAnimations.TEND).on(Act.LIFTS, ZizAnimations.LIFT, Ziz.LIFT, 3).on(Act.CIRCLES, ZizAnimations.CIRCLE)
            .on(Act.STOOPS, ZizAnimations.STOOP, Ziz.LOCK, 1, Ziz.STOOP, 1.6, Ziz.STOOP + 5, 1.8, Ziz.STOOP + 40, 3.4).on(Act.CATCHES, ZizAnimations.CATCH, 9, 0.47).on(Act.CARRIES, ZizAnimations.HAUL)
            .on(Act.BEATS, ZizAnimations.BEAT, Ziz.BEAT, 1.5, Ziz.BEAT + 16, 2.6).on(Act.BOLTS, ZizAnimations.TIP).laterOn(Act.BOLTS, ZizAnimations.SHAKE)
            .on(Act.SETTLES, ZizAnimations.SETTLE, Ziz.SETTLE, 1.95, Ziz.SETTLE + 4, 2.2).laterOn(Act.SETTLES, ZizAnimations.GATHERED, Ziz.SETTLE, 1.95, Ziz.SETTLE + 4, 2.2)
            .on(Act.PLUCKS, ZizAnimations.PLUCK, Ziz.PLUCK, 2).laterOn(Act.PLUCKS, ZizAnimations.PECK, Ziz.PLUCK, 2).on(Act.FLINCHES, ZizAnimations.FLINCH).on(Act.STUNNED, ZizAnimations.CRASH, 10, 0.6, 60, 3.3, 70, 4)
            .on(Act.CHANGES, ZizAnimations.CHANGE, Ziz.CHANGE, 5).on(Act.ROLLS, ZizAnimations.ROLL, Ziz.ROLL, 1.2).on(Act.GATHERS, ZizAnimations.GATHER, Ziz.GATHER, 1.4).on(Act.DELIVERS, ZizAnimations.DELIVER, Ziz.FETCH, 2)
            .on(Act.ENDS, ZizAnimations.END, Ziz.END, 6.5).reads(ZizBody::read).shape((p, s) -> {
                for (int k = 0; k < 6; k++) {
                    p.apply("pinion_" + k).visible = !burnt(s, k) && !lit(s, k);
                    p.apply("bright_" + k).visible = !burnt(s, k) && lit(s, k);
                }
                boolean down = s.form == 0 ? s.is(Act.BROODS) || s.is(Act.TENDS) || s.is(Act.LIFTS) || s.is(Act.SETTLES) || s.is(Act.CHANGES) || s.is(Act.ENDS) : !s.is(Act.STUNNED) && !s.is(Act.CATCHES) && !s.is(Act.CARRIES);
                int up = (int) s.more[2];
                float high = up == 0 ? 0 : lift(s);
                ModelPart[] rows = {p.apply("row_0"), p.apply("row_1")};
                for (int k = 0; k < 36; k++) {
                    ModelPart f = p.apply("cover_" + k), row = rows[k % 2];
                    // Too short to see is folded away.
                    boolean shows = down && row.zScale > 0.15f;
                    // Each of its six takes up one place in it, and leaves a gap there when it's gone.
                    int own = k % 6 == 3 ? k / 6 : -1;
                    f.visible = shows && (own < 0 || !burnt(s, own) && !lit(s, own));
                    float raised = k % 18 != 0 && (up & (k < 18 ? 1 : 2)) != 0 ? high * 58 * Mth.DEG_TO_RAD : 0;
                    // The wind's always at the edge of it.
                    float turned = row.xRot - raised + Mth.sin(s.ageInTicks * 0.1f + k) * 0.012f;
                    move(f, row, turned);
                    if (own < 0) continue;
                    ModelPart bright = p.apply("shine_" + own);
                    bright.visible = shows && !burnt(s, own) && lit(s, own);
                    move(bright, row, turned);
                }
                if ((up & 1) != 0) p.apply("wing_left").zRot -= high * 62 * Mth.DEG_TO_RAD;
                if ((up & 2) != 0) p.apply("wing_right").zRot += high * 62 * Mth.DEG_TO_RAD;
            });

    private static void move(ModelPart feather, ModelPart row, float turned) {
        feather.xRot += turned;
        feather.y += row.y;
        feather.zScale *= row.zScale;
    }

    static void read(Ziz e, FightState s) {
        int lit = 0, burnt = 0;
        for (int k = 0; k < 6; k++) {
            lit |= e.lit(k) ? 1 << k : 0;
            burnt |= e.burnt(k) ? 1 << k : 0;
        }
        s.more[0] = lit;
        s.more[1] = burnt;
        s.more[2] = e.lifted();
    }

    private static boolean lit(FightState s, int k) {
        return ((int) s.more[0] >> k & 1) != 0;
    }

    private static boolean burnt(FightState s, int k) {
        return ((int) s.more[1] >> k & 1) != 0;
    }

    private static float lift(FightState s) {
        if (!s.is(Act.GATHERS)) return 0.75f;
        int at = s.more[2] == 3 ? Ziz.BOTH : Ziz.GATHER;
        return s.t(2, at - 5) - 0.9f * s.t(at - 4, at + 1) + 0.65f * s.t(at + 4, at + 14);
    }

    // ---- What's round it ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "eye" -> {
                // The wall of the storm. It doesn't come in while the bird's sitting there.
                float t = s.age;
                int n = 34;
                for (int row = 0; row < 6; row++) for (int k = 0; k < n; k++) {
                    int h = Math.floorMod(k * 7919 + row * 104729 + k * row * 31, 17);
                    float a = (k + row % 2 * 0.5f) * 360f / n + t * (0.4f - row * 0.05f);
                    double out = 25 + h * 0.22 + Math.abs(row - 2) * 1.1, big = 1 + h % 5 * 0.16;
                    int grey = 92 + h * 5 - row * 9;
                    r.push().turn(a).move(0, 0.5 + row * 5.2 + Mth.sin(t * 0.03f + k * 1.3f) * 1.4, out).nod(h - 8).lean(h * 2 - 16).tint(0x78000000 | grey << 16 | grey + 7 << 8 | grey + 18).round("white_wool", 6.4 * big, 6.2 * big, 2.6).pop();
                }
                r.plain();
            }
            case "shaft" -> {
                float in = Math.min(1, s.since / 10);
                for (int k = 0; k < 2; k++) r.push().turn(k * 45).tint(0x38CFE6FF).bright(true).box("white_concrete", -1.4 * in, 0, -1.4 * in, 1.4 * in, 16, 1.4 * in).pop();
                r.plain();
            }
            default -> {}
        }
    }
}
