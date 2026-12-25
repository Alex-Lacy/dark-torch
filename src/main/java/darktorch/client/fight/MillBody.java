package darktorch.client.fight;

import darktorch.client.GiantOfTheMillAnimations;
import darktorch.client.GiantOfTheMillModel;
import darktorch.fight.MillGiant;
import darktorch.fight.MillGiant.Act;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The Giant of the Great Mill. Its sails, and how low it bows, go by the fight and not by the drawing: whoever's on them has to be where they are. */
final class MillBody {
    private MillBody() {}

    private static final float DEG = Mth.DEG_TO_RAD;

    static final Played.Look<MillGiant> LOOK = new Played.Look<MillGiant>("yesod/giant_of_the_mill", GiantOfTheMillModel::createBodyLayer).sized(2, 5)
            .stands(GiantOfTheMillAnimations.IDLE, GiantOfTheMillAnimations.MOVE, 0.8).later(GiantOfTheMillAnimations.HANDS, GiantOfTheMillAnimations.MOVE_HANDS)
            .on(Act.MILLS, GiantOfTheMillAnimations.MILLING).on(Act.RISES, GiantOfTheMillAnimations.RISE).on(Act.POLES, GiantOfTheMillAnimations.TAIL_POLE, MillGiant.POLE, 0.95)
            .on(Act.CHAFFS, GiantOfTheMillAnimations.CHAFF).on(Act.SITS, GiantOfTheMillAnimations.SIT, MillGiant.SIT, 2.15).on(Act.SHRUGS, GiantOfTheMillAnimations.SHRUG, MillGiant.SHRUG, 1.8)
            .on(Act.WAKES, GiantOfTheMillAnimations.BRIAREUS).on(Act.FLOURS, GiantOfTheMillAnimations.FLOUR, MillGiant.FLOUR, 1.55).on(Act.PALMS, GiantOfTheMillAnimations.PALM, MillGiant.PALM, 1.1)
            .on(Act.FALLS, GiantOfTheMillAnimations.DEATH)
            .reads((e, s) -> {
                float t = s.ageInTicks - e.tickCount;
                s.more[0] = Mth.rotLerp(t, e.angleO, e.angleNow);
                s.more[1] = Mth.lerp(t, e.bowO, e.bowNow);
                s.more[2] = e.cloth() ? 1 : 0;
                s.more[3] = e.open() ? 1 : 0;
            }).shape(MillBody::shape).held(MillBody::hatch, "body", "buck", "cap");

    private static void shape(Function<String, ModelPart> p, FightState s) {
        if (!s.is(Act.FALLS)) p.apply("sails").zRot = s.more[0] * DEG;
        for (int k = 0; k < 4; k++) p.apply("cloth_" + k).visible = s.more[2] > 0;
        float bow = s.more[1];
        if (bow > 0.001f) {
            boolean mows = s.is(Act.MOWS);
            float fold = bow * (mows ? 0.3f : 0.55f);
            p.apply("body").y += 71 * fold;
            for (String end : new String[] {"front", "back"}) for (int k = -1; k < 2; k += 2) {
                String leg = end + (k > 0 ? "_left" : "_right");
                p.apply("leg_" + leg).zRot -= 74 * fold * k * DEG;
                p.apply("shin_" + leg).zRot += 118 * fold * k * DEG;
            }
            ModelPart buck = p.apply("buck");
            buck.xRot = Mth.lerp(bow, buck.xRot, (mows ? 72 : 24) * DEG);
        }
        // It comes right down on the bricks.
        if (s.is(Act.FALLS)) p.apply("body").y = Math.max(p.apply("body").y, -52 + 71 * s.t(24, 60));
        // Its four hands: none till it has them, and then wherever they were when a movement has nothing to say of them.
        boolean none = s.form == 0;
        for (String job : new String[] {"cloth", "sack", "brake", "free"}) {
            ModelPart arm = p.apply("arm_" + job);
            if (none) arm.visible = false;
            else {
                arm.visible = true;
                if (!s.is(Act.POLES) && !s.is(Act.CHAFFS) && !s.is(Act.SITS) && !s.is(Act.SHRUGS)) continue;
                boolean high = job.equals("cloth") || job.equals("sack");
                int k = job.equals("cloth") || job.equals("brake") ? 1 : -1;
                p.apply("shutter_" + job).zRot = -10 * k * DEG;
                arm.yRot = (high ? 18 : -14) * k * DEG;
                arm.zRot = (high ? -34 : 6) * k * DEG;
                p.apply("fore_" + job).yRot = (high ? 52 : 30) * k * DEG;
                p.apply("fore_" + job).zRot = (high ? 24 : -20) * k * DEG;
            }
        }
    }

    /** The housing on its cap, which is where to strike it: up, with its gear turning, or shut. */
    private static void hatch(Rig r, FightState s) {
        r.move(0, 28 / 16.0, 0).plain().tint(0xFFFFFFFF);
        boolean open = s.more[3] > 0;
        for (int k = -1; k < 2; k += 2) r.push().move(0.5 * k, 0.05, 0).lean(open ? -115 * k : 0).box("spruce_planks", k > 0 ? -0.5 : 0, 0, -0.5, k > 0 ? 0 : 0.5, 0.08, 0.5).pop();
        if (!open) return;
        r.push().move(0, 0.3, 0).lean(s.more[0]);
        for (int k = 0; k < 4; k++) r.push().lean(k * 45).box("cut_copper", -0.34, -0.06, -0.1, 0.34, 0.06, 0.1).pop();
        r.bright(true).tint(0xFFFFE0A0).box("gold_block", -0.12, -0.12, -0.3, 0.12, 0.12, 0.3).pop();
        r.plain();
    }

    /** A broken lance, stuck in its bricks. */
    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("lance")) return;
        r.tint(0xFFFFFFFF).move(0, 0.1, 0).nod(-24);
        r.box("stripped_birch_log", -0.07, 0, -0.07, 0.07, 1.9, 0.07).box("iron_block", -0.2, 0.5, -0.2, 0.2, 0.62, 0.2);
        r.push().move(0, 1.86, 0).lean(20).box("stripped_birch_log", -0.05, 0, -0.05, 0.02, 0.32, 0.02).pop();
        r.push().move(0, 1.5, 0).turn(20).box("red_wool", 0.05, -0.3, -0.02, 0.8, 0.12, 0.02).pop();
    }
}
