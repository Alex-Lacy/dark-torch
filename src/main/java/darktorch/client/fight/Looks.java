package darktorch.client.fight;

import darktorch.client.HindererAnimations;
import darktorch.client.HindererModel;
import darktorch.client.ObelusAnimations;
import darktorch.client.ObelusModel;
import darktorch.client.SmithAnimations;
import darktorch.client.SmithModel;
import darktorch.fight.Hinderer;
import darktorch.fight.Obelus;
import darktorch.fight.Smith;
import darktorch.fight.Smith.Act;
import darktorch.fight.Smith.Blade;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Which body each of the later bosses has, and which of its movements goes with what it does. */
final class Looks {
    private Looks() {}

    static void load() {}

    static final Played.Look<Smith> SMITH = new Played.Look<Smith>("gevurah/smith", SmithModel::createBodyLayer).sized(1, 1.6)
            .stands(SmithAnimations.IDLE, SmithAnimations.MOVE, 1).dies(SmithAnimations.DEATH, 120)
            .on(Act.WORKS, SmithAnimations.HAMMER, 40, 1.5).on(Act.HAMMERS, SmithAnimations.HAMMER).on(Act.HEATS, SmithAnimations.HEAT).on(Act.QUENCHES, SmithAnimations.QUENCH)
            .on(Act.READS, SmithAnimations.MEASURE).on(Act.CHECKS, SmithAnimations.MEASURE).on(Act.TAKES, SmithAnimations.HEAT)
            .on(Act.BACKHAND, SmithAnimations.BACKHAND, Smith.BACK, 0.9).on(Act.UPSETS, SmithAnimations.UPSETTING, Smith.UPSET, 1.46).on(Act.RINGS, SmithAnimations.UPSETTING, Smith.UPSET, 1.46)
            .on(Act.STRAIGHT, SmithAnimations.PROOF, Smith.PROOF, 1.52).on(Act.TAPS, SmithAnimations.BACKHAND, Smith.TAP, 0.9).on(Act.CUTS, SmithAnimations.DRAW_CUT, Smith.CUT, 1.18)
            .on(Act.THRUSTS, SmithAnimations.THRUST, Smith.THRUST, 1.39).on(Act.BUTTS, SmithAnimations.BACKHAND, Smith.BUTT, 0.9).on(Act.SHOVES, SmithAnimations.SHOVE, Smith.SHOVE, 1.12)
            .on(Act.SLAMS, SmithAnimations.SLAM, Smith.SLAM, 1.48).on(Act.THROWS, SmithAnimations.THROW, Smith.THROW, 1.31).on(Act.DRAUGHT, SmithAnimations.BELLOWS, 12, 1.1, 24, 2.35, 36, 1.1, 48, 2.35, 60, 1.1, 72, 2.35, 84, 1.1, 100, 2.35)
            .on(Act.GAP, SmithAnimations.BROKEN).on(Act.ENDS, SmithAnimations.BROKEN, Smith.ENDING, 3.1)
            .reads(SmithBody::read).held(SmithBody::marks, "body", "leftArm", "leftElbow", "leftWrist", "leftFist").shape((p, s) -> {
                Blade b = Blade.values()[(int) s.more[0]];
                boolean gone = s.dying >= 0, works = s.is(Act.WORKS) || s.is(Act.HAMMERS) || s.is(Act.HEATS);
                p.apply("bar").visible = !gone && (works || b == Blade.DARTS);
                p.apply("blade").visible = !gone && !works && (b == Blade.PLAIN || b == Blade.HOT);
                p.apply("reach").visible = !gone && !works && b == Blade.REACH;
                p.apply("door").visible = !gone && !works && b == Blade.DOOR;
                p.apply("master").visible = !gone && !works && b == Blade.MASTER;
            });

    static final Played.Look<Hinderer> HINDERER = new Played.Look<Hinderer>("chokmah/hinderer", HindererModel::createBodyLayer).sized(0.85, 1.6)
            .stands(HindererAnimations.IDLE, HindererAnimations.IDLE, 1).dies(HindererAnimations.DEATH, 40)
            .on(Hinderer.Act.ROLLS, HindererAnimations.MOVE, 1, 0.1, 25, 2.5).on(Hinderer.Act.LEAVES, HindererAnimations.MOVE)
            .on(Hinderer.Act.SETTLES, HindererAnimations.SETTLES, Hinderer.SETTLE, 1.5).on(Hinderer.Act.SITS, HindererAnimations.SETTLED)
            .on(Hinderer.Act.LEANS, HindererAnimations.LEANS, Hinderer.LEAN, 1.4).on(Hinderer.Act.SHUTS, HindererAnimations.FOOLED, Hinderer.SHUT, 2)
            .reads(Arc::read).shape((p, s) -> {
                ModelPart eye = p.apply("eye");
                eye.yRot += Mth.clamp(s.more[0], -0.8f, 0.8f) * 0.7f;
                eye.xRot -= Mth.clamp(s.more[1], -0.8f, 0.8f) * 0.7f;
                // A third for each time it's been fooled.
                float lid = s.more[3] * 86 * Mth.DEG_TO_RAD;
                p.apply("lid_top").xRot = Math.max(p.apply("lid_top").xRot, -86 * Mth.DEG_TO_RAD + lid);
                p.apply("lid_low").xRot = Math.min(p.apply("lid_low").xRot, 86 * Mth.DEG_TO_RAD - lid);
            });

    /** Its legs go where the fight puts them, and only its hinge and its face are free to move as they like. */
    static final Played.Look<Obelus> OBELUS = new Played.Look<Obelus>("hod/obelus", ObelusModel::createBodyLayer).sized(1.19, 1)
            .stands(ObelusAnimations.IDLE, ObelusAnimations.IDLE, 1).dies(ObelusAnimations.DEATH, 60).on(Obelus.Act.DOUBTS, ObelusAnimations.DOUBT).on(Obelus.Act.WIPES, ObelusAnimations.WIPE)
            .reads(Dividers::read).shape((p, s) -> {
                if (s.dying >= 0) return;
                float lx = s.more[0], lz = s.more[2], rx = s.more[3], rz = s.more[5], high = 0.7f;
                ModelPart body = p.apply("body");
                double across = Math.atan2(lz - rz, lx - rx);
                body.yRot = (float) across - s.bodyRot * Mth.DEG_TO_RAD;
                body.xRot = body.zRot = 0;
                body.x = body.z = 0;
                body.y = 24 - high * 16 / 1.19f;
                float shakes = s.is(Obelus.Act.REELS) && s.age < 34 ? Mth.sin(s.age * 1.7f) * 0.2f : 0;
                p.apply("hinge").zRot += shakes;
                double x = Math.cos(across), z = Math.sin(across);
                float a = (float) Math.atan2(lx * x + lz * z, high - s.more[1]), b = (float) Math.atan2(-rx * x - rz * z, high - s.more[4]);
                p.apply("leg_left").zRot = -a;
                p.apply("leg_right").zRot = b;
                p.apply("shin_left").zRot = p.apply("shin_right").zRot = 0;
                p.apply("arc").visible = a + b < 2;
            });

    static final List<Played.Look<?>> ALL = List.of(SMITH, HINDERER, OBELUS, HermitBody.BATH, MillBody.LOOK, DragonBody.LOOK, VintnerBody.LOOK, VintnerBody.GUEST, ZizBody.LOOK, KineBody.LEAN, KeeperBody.LOOK, BeetleBody.LOOK, SwallowerBody.LOOK, AstrologerBody.LOOK, ProxyBody.LOOK, FeltBody.DARK, FeltBody.LIT, CovererBody.LOOK, GeneralBody.LOOK, RiderBody.LOOK, KnightBody.LOOK, ArgusBody.LOOK, RunnerBody.LOOK, FrogBody.LOOK, GluttonBody.LOOK, LadonBody.LOOK, MothBody.LOOK, MoonBody.LOOK, CalfBody.LOOK, AmanuensisBody.LOOK, WrestlerBody.LOOK, ConcordancerBody.LOOK, WatcherBody.LOOK);
}
