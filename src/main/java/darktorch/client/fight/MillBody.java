package darktorch.client.fight;

import darktorch.client.MillGiantAnimations;
import darktorch.client.MillGiantModel;
import darktorch.fight.MillGiant;
import darktorch.fight.MillGiant.Act;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The Giant of the Great Mill. Its sails, and how low it bows, go by the fight and not by the drawing: whoever's on them has to be where they are. */
final class MillBody {
    private MillBody() {}

    private static final float DEG = Mth.DEG_TO_RAD;
    /** How far its hips are off the ground, and how long each half of a leg is. */
    private static final float HIPS = 72, ANKLE = 8, BONE = 38;

    /** Only what its arms do. */
    private static AnimationDefinition arms(AnimationDefinition of) {
        Map<String, List<AnimationChannel>> only = new HashMap<>(of.boneAnimations());
        only.keySet().removeIf(part -> !part.contains("Fore") && !part.contains("Rear"));
        return new AnimationDefinition(of.lengthInSeconds(), of.looping(), only);
    }

    private static Played.Look<MillGiant> mows(Played.Look<MillGiant> look) {
        // It goes round for as long as the Moon says.
        for (int whole : new int[] {120, 144, 192}) look.on(Act.MOWS, s -> s.more[4] <= whole + 4, MillGiantAnimations.MOWING, MillGiant.MOW, 1.5, MillGiant.MOW + whole, 5.3, MillGiant.MOW + whole + 20, 6);
        return look;
    }

    static final Played.Look<MillGiant> LOOK = mows(new Played.Look<MillGiant>("yesod/mill_giant", MillGiantModel::createBodyLayer).sized(MillGiant.SIZE, 5)
            .stands(MillGiantAnimations.IDLE, MillGiantAnimations.MOVE, 0.67).later(MillGiantAnimations.HANDS, MillGiantAnimations.MOVE_HANDS)
            .on(Act.MILLS, MillGiantAnimations.MILLING).on(Act.RISES, MillGiantAnimations.RISE).on(Act.POLES, MillGiantAnimations.TAIL_POLE, MillGiant.POLE, 1.19)
            .on(Act.CHAFFS, MillGiantAnimations.CHAFF).on(Act.SITS, MillGiantAnimations.SIT, MillGiant.SIT, 2.15).on(Act.SHRUGS, MillGiantAnimations.SHRUG, MillGiant.SHRUG, 1.8)
            .on(Act.WAKES, MillGiantAnimations.BRIAREUS).on(Act.FLOURS, MillGiantAnimations.FLOUR, MillGiant.FLOUR, 1.55).on(Act.PALMS, MillGiantAnimations.PALM, MillGiant.PALM, 0.85)
            .on(Act.FALLS, MillGiantAnimations.DEATH)
            .also(arms(MillGiantAnimations.HANDS), s -> s.form > 0 && (s.is(Act.POLES) || s.is(Act.CHAFFS) || s.is(Act.SITS) || s.is(Act.SHRUGS)))
            .reads((e, s) -> {
                float t = s.ageInTicks - e.tickCount;
                s.more[0] = Mth.rotLerp(t, e.angleO, e.angleNow);
                s.more[1] = Mth.lerp(t, e.bowO, e.bowNow);
                s.more[2] = e.cloth() ? 1 : 0;
                s.more[3] = e.open() ? 1 : 0;
                s.more[4] = e.mowing();
                s.more[5] = e.up();
            }).shape(MillBody::shape).held(MillBody::shaft, "tower", "cap"));

    private static boolean open(FightState s) {
        return s.more[3] > 0 && !s.is(Act.MILLS) && !s.is(Act.RISES);
    }

    private static void shape(Function<String, ModelPart> p, FightState s) {
        if (!s.is(Act.FALLS)) p.apply("sails").zRot = s.more[0] * DEG;
        for (int k = 0; k < 4; k++) {
            p.apply("cloth" + k).visible = s.more[2] > 0;
        }
        if (open(s)) p.apply("lid").xRot = -105 * DEG;
        ModelPart tower = p.apply("tower");
        if (s.is(Act.MOWS)) {
            mows(p, tower, s);
            return;
        }
        float bow = s.more[1];
        if (bow < 0.001f) return;
        // It bends at the knee and lets its whole front down.
        tower.xRot = Mth.lerp(bow, tower.xRot, MillGiant.BENDS * DEG);
        tower.yRot *= 1 - bow;
        tower.zRot *= 1 - bow;
        tower.y = Mth.lerp(bow, tower.y, 24 - HIPS + MillGiant.SINKS);
        float knee = (float) Math.acos((HIPS - ANKLE - MillGiant.SINKS) / (2 * BONE));
        for (String side : new String[] {"right", "left"}) {
            ModelPart hip = p.apply(side + "Hip"), shin = p.apply(side + "Knee"), foot = p.apply(side + "Foot");
            hip.y = Mth.lerp(bow, hip.y, 24 - HIPS + MillGiant.SINKS);
            hip.xRot = Mth.lerp(bow, hip.xRot, -knee);
            shin.xRot = Mth.lerp(bow, shin.xRot, 2 * knee);
            foot.xRot = Mth.lerp(bow, foot.xRot, -knee);
        }
    }

    /** Its sails go round where they'll be struck: straight in front of it, just over the ground, however high it's standing on its hill. */
    private static void mows(Function<String, ModelPart> p, ModelPart tower, FightState s) {
        float down = s.t(10, MillGiant.MOW) * (1 - s.t(MillGiant.MOW + s.more[4], MillGiant.MOW + s.more[4] + 8));
        if (down <= 0) return;
        tower.yRot *= 1 - down;
        ModelPart boom = p.apply("boom"), wheel = p.apply("wheel");
        // In the tower's own way of seeing it, which is leaning over.
        float drop = down * s.more[5] * 16 / (float) MillGiant.SIZE, lean = tower.xRot;
        wheel.y += drop * Mth.cos(lean);
        wheel.z -= drop * Mth.sin(lean);
        wheel.xRot = Mth.lerp(down, wheel.xRot, Mth.HALF_PI - lean);
        float along = wheel.y - boom.y, out = wheel.z - boom.z;
        boom.xRot = (float) Math.atan2(out, along);
        boom.yScale = Math.max(1, Mth.sqrt(along * along + out * out) / 2);
    }

    /** What's under the lid on its cap, which is where to strike it: its shaft, with its gear going round. */
    private static void shaft(Rig r, FightState s) {
        if (!open(s)) return;
        r.move(0, 32 / 16.0, 0).tint(0xFFFFFFFF).turn(s.more[0] * 2);
        r.push().move(0, 0.12, 0);
        for (int k = 0; k < 4; k++) r.push().turn(k * 45).box("cut_copper", -0.36, 0, -0.07, 0.36, 0.14, 0.07).pop();
        r.pop().bright(true).tint(0xFFFFE0A0).box("gold_block", -0.11, 0, -0.11, 0.11, 0.42, 0.11);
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
