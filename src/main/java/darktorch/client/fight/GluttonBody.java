package darktorch.client.fight;

import darktorch.client.GluttonAnimations;
import darktorch.client.GluttonModel;
import darktorch.fight.Glutton;
import darktorch.fight.Glutton.Act;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The Glutton. Its belly is as big as what's in it, and its neck goes wherever it's reaching. */
final class GluttonBody {
    private GluttonBody() {}

    /** The longest a joint is drawn out before it would come away from the next. */
    private static final double DRAWN = 21;

    static final Played.Look<Glutton> LOOK = new Played.Look<Glutton>("chesed/glutton", GluttonModel::createBodyLayer).sized(1, 2.4)
            .stands(GluttonAnimations.IDLE, GluttonAnimations.MOVE, 1)
            .on(Act.PLEA, GluttonAnimations.PLEA, Glutton.ASKS, 0.9).on(Act.UPWARD, GluttonAnimations.UPWARD, Glutton.ASKS, 0.9).on(Act.BITES, GluttonAnimations.UPWARD, 0, 2.6, 6, 2.6, 20, 3)
            .on(Act.NUZZLE, GluttonAnimations.NUZZLE, Glutton.NUZZLES, 0.88).on(Act.SNATCH, GluttonAnimations.SNATCH, Glutton.SNATCHES, 0.84)
            .on(Act.SWALLOW, s -> s.form == 0, GluttonAnimations.SWALLOW, 4, 0.3, 38, 3).on(Act.SWALLOW, s -> s.form == 1, GluttonAnimations.SWALLOW, 4, 0.3, 58, 3).on(Act.SWALLOW, GluttonAnimations.SWALLOW, 4, 0.3, 78, 3)
            .on(Act.THRASH, GluttonAnimations.THRASH, Glutton.LASHES, 0.98).on(Act.GAPE, GluttonAnimations.GAPE)
            .on(Act.FLOP, s -> s.form == 0, GluttonAnimations.FLOP, 20, 1.45, 50, 3, 62, 3.9).on(Act.FLOP, s -> s.form == 1, GluttonAnimations.FLOP, 28, 1.45, 68, 3, 80, 3.9).on(Act.FLOP, GluttonAnimations.FLOP, 36, 1.45, 86, 3, 98, 3.9)
            .on(Act.ROLL, GluttonAnimations.ROLL, Glutton.TIPS, 1.4, Glutton.ROLLS, 2.4).on(Act.SOBS, GluttonAnimations.SOB)
            .on(Act.ENDS, s -> s.age < Glutton.BEGS, GluttonAnimations.PLEA, Glutton.ASKS, 0.9).on(Act.ENDS, GluttonAnimations.DEATH, Glutton.BEGS, 0, Glutton.BEGS + 26, 1.4)
            .reads((e, s) -> {
                s.more[0] = e.left();
                s.more[1] = e.out();
                s.more[2] = e.up();
            })
            .shape(GluttonBody::shape);

    private static void shape(Function<String, ModelPart> p, FightState s) {
        float big = (float) Glutton.belly(s.more[0]);
        ModelPart belly = p.apply("belly"), rags = p.apply("rags"), chest = p.apply("chest");
        belly.xScale *= big;
        belly.yScale *= big;
        belly.zScale *= big;
        rags.xScale *= big;
        rags.zScale *= big;
        chest.y += 57 * (1 - big);
        for (String side : new String[] {"leg_left", "leg_right"}) {
            p.apply(side).x *= big;
            p.apply(side).z *= big;
        }
        float w = (float) Glutton.reach((Act) s.act, s.age);
        if (w > 0) reaches(p, w, s.more[1], s.more[2] - Glutton.chest(s.more[0]));
    }

    /** Leans the whole neck, and draws it out, until the head's there: so far out before its chest, and so far up from it, in blocks. */
    private static void reaches(Function<String, ModelPart> p, float w, double out, double up) {
        ModelPart[] neck = new ModelPart[6];
        for (int i = 0; i < 6; i++) neck[i] = p.apply("neck_" + i);
        ModelPart head = p.apply("head");
        // How it's bent, seen from the side as if its first joint stood straight up.
        double bent = 0, ahead = 0, high = 0;
        for (int i = 1; i <= 6; i++) {
            double run = i < 6 ? -neck[i].y : -head.y;
            ahead += Math.sin(bent) * run;
            high += Math.cos(bent) * run;
            if (i < 6) bent += neck[i].xRot;
        }
        double toOut = out * 16 + neck[0].z + p.apply("chest").z - 6, toUp = up * 16 + neck[0].y;
        double far = Math.hypot(toOut, toUp) / Math.max(1, Math.hypot(ahead, high));
        float lean = (float) (Math.atan2(toOut, toUp) - Math.atan2(ahead, high)) - neck[0].xRot;
        lean = Mth.wrapDegrees(lean * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * w;
        double most = 0;
        for (int i = 1; i < 6; i++) most = Math.max(most, -neck[i].y);
        double drawn = Math.min(far, DRAWN / most);
        float by = (float) Mth.lerp(w, 1, drawn);
        for (int i = 1; i < 6; i++) neck[i].y *= by;
        head.y *= by;
        // What's left to go, the whole of it grows.
        float more = (float) Mth.lerp(w, 1, far / drawn);
        neck[0].yScale *= more;
        if (more > 1) {
            neck[0].xScale *= more;
            neck[0].zScale *= more;
        }
        neck[0].xRot += lean;
        neck[0].zRot *= 1 - w;
        head.xRot -= lean;
    }
}
