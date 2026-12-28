package darktorch.client.fight;

import darktorch.client.LadonAnimations;
import darktorch.client.LadonModel;
import darktorch.fight.Ladon;
import darktorch.fight.Ladon.Act;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Ladon, made at half size. Whichever of its heads are awake are up off its coils, looking where the watch looks. */
final class LadonBody {
    private LadonBody() {}

    static final Played.Look<Ladon> LOOK = new Played.Look<Ladon>("netzach/ladon", LadonModel::createBodyLayer).sized(2, 0)
            .stands(LadonAnimations.IDLE, LadonAnimations.IDLE, 1).on(Act.CLOSES, LadonAnimations.ALL_AWAKE)
            .reads((e, s) -> {
                for (int k = 0; k < Ladon.HEADS; k++) {
                    s.more[k] = e.lift(k);
                    s.more[8 + k] = e.gaze(k);
                    s.more[16 + k] = e.apple(k) ? 1 : 0;
                }
            })
            .shape(LadonBody::shape);

    private static void shape(Function<String, ModelPart> p, FightState s) {
        for (int k = 0; k < Ladon.HEADS; k++) {
            float up = s.more[k], aside = s.more[8 + k] * Mth.DEG_TO_RAD * up;
            p.apply("apple_" + k).visible = s.more[16 + k] > 0;
            if (s.is(Act.CLOSES) || up <= 0) continue;
            float eased = up * up * (3 - 2 * up);
            // Asleep they lie turned along the coils. Awake they face the way that head looks out.
            for (String of : new String[] {"neck_" + k, "neck_b_" + k, "head_" + k}) {
                ModelPart part = p.apply(of);
                part.yRot = Mth.lerp(eased, part.yRot, part.getInitialPose().yRot());
                part.zRot = Mth.lerp(eased, part.zRot, part.getInitialPose().zRot());
            }
            p.apply("neck_" + k).xRot -= 34 * Mth.DEG_TO_RAD * eased;
            p.apply("neck_b_" + k).xRot += 10 * Mth.DEG_TO_RAD * eased;
            p.apply("neck_b_" + k).yRot += aside * 0.7f;
            p.apply("head_" + k).xRot += 18 * Mth.DEG_TO_RAD * eased;
            p.apply("head_" + k).yRot += aside * 0.3f;
            // It yawns as it wakes and as it goes back.
            p.apply("jaw_" + k).xRot += 50 * Mth.DEG_TO_RAD * Mth.sin(Mth.PI * up);
            if (up < 0.4f) continue;
            for (String side : new String[] {"_left", "_right"}) {
                ModelPart eye = p.apply("eye_" + k + side), lid = p.apply("lid_" + k + side);
                eye.xScale = eye.yScale = eye.zScale = 1;
                lid.xScale = lid.yScale = lid.zScale = 0.01f;
            }
        }
    }
}
