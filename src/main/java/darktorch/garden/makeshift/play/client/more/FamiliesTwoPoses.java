package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.more.FamiliesTwo;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** How the acts and the moves of mercy, wrath, laurel, paper, dream and kingdom look. */
public final class FamiliesTwoPoses {
    private FamiliesTwoPoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.ofEntries(
            Map.entry(FamiliesTwo.ANSWERS, (b, t, m) -> WrathPoses.answers(b, t)),
            Map.entry(FamiliesTwo.SPENT, (b, t, m) -> WrathPoses.spent(b, t)),
            Map.entry(FamiliesTwo.STEPS_BACK, (b, t, m) -> WrathPoses.stepsBack(b, t)),
            Map.entry(FamiliesTwo.RETURNS, (b, t, m) -> LaurelPoses.returns(b, t)),
            Map.entry(FamiliesTwo.TAKES_IT, (b, t, m) -> KingdomPoses.takesIt(b, t)),
            Map.entry(FamiliesTwo.PATS_BACK, (b, t, m) -> MercyPoses.patsBack(b, t)),
            Map.entry(FamiliesTwo.HOLDS_OUT, (b, t, m) -> MercyPoses.holdsOut(b, t)),
            Map.entry(FamiliesTwo.SLID, (b, t, m) -> DreamPoses.slid(b, t)),
            Map.entry(FamiliesTwo.WAKES, (b, t, m) -> DreamPoses.wakes(b, t)),
            Map.entry(FamiliesTwo.LEANS_ON, (b, t, m) -> DreamPoses.leansOn(b, t)),
            Map.entry(FamiliesTwo.BLOWN, (b, t, m) -> PaperPoses.blown(b, t)),
            Map.entry(FamiliesTwo.LANDS, (b, t, m) -> PaperPoses.lands(b, t)));

    /** Ticks it takes to get into the way it lies in water, and out of it. */
    private static final float SETTLES = 8;
    private static final String AFLOAT = "families.two.afloat";

    private static final class Afloat {
        float much, at;
    }

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        KingdomPoses.shaken(b, m, partial);
        if (m.block(FEET) == null) return;
        Family feet = m.family(FEET);
        // Shoved along, or up on its stilts, its walk is over, and its mitts have nothing to do with it.
        if ((feet == Family.LAUREL || feet == Family.DREAM || feet == Family.KINGDOM) && (m.stilts() || m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON)) mitts(b, 0, 0, 0, 0);
        switch (feet) {
            case KINGDOM -> KingdomPoses.treads(m, partial);
            case LAUREL -> LaurelPoses.jogsOnTheSpot(b, m, partial);
            case PAPER -> PaperPoses.afloat(b, afloat(m, partial), m.tickCount + partial);
            case DREAM -> {
                DreamPoses.afloat(b, afloat(m, partial));
                DreamPoses.dots(b, m, partial);
            }
            default -> {}
        }
    }

    /** 0 out of the water, 1 settled in it. */
    private static float afloat(Makeshift m, float partial) {
        Afloat a = (Afloat) m.notes.computeIfAbsent(AFLOAT, k -> new Afloat());
        float now = m.tickCount + partial, since = Math.clamp(now - a.at, 0, SETTLES);
        a.at = now;
        // In a stack, or asleep, or on stilts, it stands as those do.
        boolean in = m.isInWater() && !m.stilts() && PlayActs.free(m) && !m.isNoGravity();
        a.much = Math.clamp(a.much + (in ? since : -since) / SETTLES, 0, 1);
        return smooth(a.much);
    }

    /** Bellies that stay upright however they are knocked, and with whatever head. */
    public static boolean upright(Family belly) {
        return belly == Family.MERCY || belly == Family.PAPER || belly == Family.DREAM || belly == Family.KINGDOM;
    }

    /** Stood still, with its mitts in, whatever its walk was doing with it. */
    static void quiet(Body b) {
        still(b);
        mitts(b, 0, 0, 0, 0);
    }

    /** Plain steps, {@code u} from 0 to 1: one foot is lifted on and stood on, and then the other comes after it. */
    static void steps(Body b, float u, float reach, float lift) {
        float apart = 1 - Math.abs(2 * u - 1);
        b.stubZ[0] += reach * apart;
        b.stubZ[1] -= reach * apart;
        b.stubUp[0] += lift * bump(part(u, 0, 0.5f));
        b.stubUp[1] += lift * bump(part(u, 0.5f, 1));
    }

    /** How much of these pixels to its left are clear, for a move that takes it off to the side. */
    static float room(Makeshift m, float pixels) {
        float yaw = m.yBodyRot * Mth.DEG_TO_RAD, most = pixels + HALF_WIDE;
        Vec3 from = m.position().add(0, 0.4, 0), to = from.add(Mth.cos(yaw) * most / 16, 0, Mth.sin(yaw) * most / 16);
        HitResult hit = m.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        return hit.getType() == HitResult.Type.MISS ? pixels : Math.max(0, (float) hit.getLocation().distanceTo(from) * 16 - HALF_WIDE);
    }

    private static final float HALF_WIDE = 4;

    /** A signature move. {@code light} is 1 in wool, and a tenth in copper. */
    public static void move(Move move, Body b, float t, Makeshift m, float light) {
        switch (move) {
            case SHAKE -> MercyPoses.shakesOff(b, t, light);
            case FUME -> WrathPoses.fume(b, t, light);
            case LAP -> LaurelPoses.lap(b, t, light, room(m, 2 * LaurelPoses.ROUND));
            case FILE -> PaperPoses.file(b, t, light, room(m, PaperPoses.FAR));
            case DOZE -> DreamPoses.doze(b, t, light);
            case STAND -> KingdomPoses.stand(b, t, light);
            default -> {}
        }
    }
}
