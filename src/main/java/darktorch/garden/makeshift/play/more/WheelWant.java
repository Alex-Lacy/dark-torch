package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The wheel: goes cartwheeling off in a straight line until something stops it, and then in another. It never goes over an edge or into water.
 * With somebody by, it goes three times round them instead, and they turn to watch until they have to sit down.
 */
final class WheelWant extends MarksOneWant {
    WheelWant() {
        super(200, 240);
    }

    /** Blocks a tick in a line and round somebody, how far one line goes at most and how far it must be able to go to be worth it. */
    private static final double SPEED = 0.08, ROUND_SPEED = 0.11, FARTHEST = 8, WORTH = 2;
    private static final int LINES = 3, WAYS = 8;
    /** How far out it goes round somebody, how many times, how near they are, and how many it tries. */
    private static final double RING = 1.5, NEAR = 8;
    private static final int RINGS = 3, POINTS = 16, TRIES = 3;
    /** From this weight up its feet are heard, and dust comes up. */
    private static final int HEAVY = 5;
    private static final double LOOKS_AHEAD = 0.5;

    private @Nullable Makeshift round;
    private Vec3 way = Vec3.ZERO, mid = Vec3.ZERO, from = Vec3.ZERO;
    private int lines, comes, rolled, stuck;
    private double angle, turned;
    private boolean rolling;

    @Override
    boolean finds(Makeshift m) {
        round = null;
        List<Makeshift> others = Herds.others(m, NEAR);
        for (Makeshift o : others.subList(0, Math.min(TRIES, others.size()))) if (o.onGround() && clearRound(o)) {
            round = o;
            return true;
        }
        way = line(m);
        return way != null;
    }

    /** Level ground with nothing on it, all the way round somebody. */
    private static boolean clearRound(Makeshift o) {
        for (int i = 0; i < POINTS; i++) {
            double a = i * Mth.TWO_PI / POINTS;
            if (!Looking.stands(o.level(), BlockPos.containing(o.getX() + Math.cos(a) * RING, o.getY() + 0.2, o.getZ() + Math.sin(a) * RING))) return false;
        }
        return true;
    }

    /** One of the ways it could go far enough. */
    private static @Nullable Vec3 line(Makeshift m) {
        int first = m.getRandom().nextInt(WAYS);
        Vec3 best = null;
        double most = WORTH;
        for (int i = 0; i < WAYS; i++) {
            Vec3 way = Vec3.directionFromRotation(0, (first + i) * 360f / WAYS);
            double far = clear(m.level(), m.position(), way, FARTHEST);
            if (far <= most) continue;
            most = far;
            best = way;
            // Any that is long enough will do, or it would always go the same way.
            if (far >= FARTHEST / 2) break;
        }
        return best;
    }

    /** How far it can go that way, by no more than one block down at a time, and none up. */
    static double clear(Level level, Vec3 from, Vec3 way, double most) {
        int y = Mth.floor(from.y + 0.2);
        for (double d = LOOKS_AHEAD; d <= most; d += LOOKS_AHEAD) {
            BlockPos p = new BlockPos(Mth.floor(from.x + way.x * d), y, Mth.floor(from.z + way.z * d));
            if (Looking.stands(level, p)) continue;
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !Looking.stands(level, p.below())) return d - LOOKS_AHEAD;
            y--;
        }
        return most;
    }

    @Override
    void begin(Makeshift m) {
        lines = comes = rolled = stuck = 0;
        turned = 0;
        rolling = false;
        m.walk().halt(m);
        if (round == null) return;
        mid = round.position();
        if (!Herds.lead(m, round, mid, LONGEST)) {
            over = true;
            return;
        }
        Vec3 out = m.position().subtract(mid).multiply(1, 0, 1);
        if (out.length() < 0.1) out = new Vec3(1, 0, 0);
        angle = Math.atan2(out.z, out.x);
        Looking.go(m, mid.add(out.normalize().scale(RING)));
    }

    @Override
    void does(Makeshift m, int t) {
        if (m.act() == MarksOneActs.LANDS || Learning.performing(m)) return;
        if (round != null) goesRound(m, t);
        else goesOn(m);
    }

    private void goesOn(Makeshift m) {
        if (!rolling) {
            if (lines > 0) way = line(m);
            if (way == null || lines >= LINES || lines > 0 && late(m)) {
                over = true;
                return;
            }
            rolling = true;
            rolled = 0;
            from = m.position();
            Knocked.turn(m, sideways(way));
            PlayActs.play(m, MarksOneActs.WHEELS);
            return;
        }
        if (m.act() != MarksOneActs.WHEELS) {
            over = true;
            return;
        }
        rolled++;
        boolean falls = !m.onGround();
        boolean stops = m.position().subtract(from).horizontalDistance() >= FARTHEST || rolled > 4 && m.horizontalCollision || !falls && clear(m.level(), m.position(), way, LOOKS_AHEAD) < LOOKS_AHEAD;
        if (stops) {
            lands(m);
            lines++;
            return;
        }
        drives(m, way, SPEED);
        thuds(m, rolled);
    }

    private void goesRound(Makeshift m, int t) {
        if (Herds.leader(round) != m) {
            if (rolling) lands(m);
            over = true;
            return;
        }
        turn(round, to(round, m.position()), 14);
        if (!rolling) {
            Vec3 start = mid.add(Math.cos(angle) * RING, 0, Math.sin(angle) * RING);
            if (to(m, start).horizontalDistance() < 0.6) {
                m.walk().halt(m);
                rolling = true;
                PlayActs.play(m, MarksOneActs.WHEELS);
            } else if (++comes > 140) over = true;
            else if (comes % 20 == 0 && !m.walk().going(m)) Looking.go(m, start);
            return;
        }
        if (m.act() != MarksOneActs.WHEELS) {
            over = true;
            return;
        }
        rolled++;
        double on = ROUND_SPEED / RING;
        angle += on;
        turned += on;
        Vec3 next = to(m, mid.add(Math.cos(angle) * RING, 0, Math.sin(angle) * RING));
        way = new Vec3(-Math.sin(angle), 0, Math.cos(angle));
        turn(m, sideways(way), 30);
        drives(m, next.length() < 1.0e-4 ? way : next.normalize(), Math.min(next.length(), ROUND_SPEED * 1.6));
        // Held up by something, or somebody.
        stuck = next.length() > 0.6 ? stuck + 1 : 0;
        thuds(m, rolled);
        if (turned < RINGS * Mth.TWO_PI && stuck < 20) return;
        lands(m);
        over = true;
        Makeshift dizzy = round;
        Herds.free(dizzy);
        if (!PlayActs.play(dizzy, MarksOneActs.DIZZY)) return;
        Held.hold(dizzy, PlayActs.length(MarksOneActs.DIZZY));
        Noise.of(dizzy, Makeshift.FEET, SoundType::getFallSound, 0.5f, 1.1f);
    }

    /** It goes over to its own left. */
    private static Vec3 sideways(Vec3 way) {
        return new Vec3(-way.z, 0, way.x);
    }

    private void lands(Makeshift m) {
        rolling = false;
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        PlayActs.play(m, MarksOneActs.LANDS);
        thud(m, 0.7f);
    }

    /** On its head, and on its feet again. */
    private static void thuds(Makeshift m, int t) {
        if (t % (MarksOneActs.TURN / 2) == MarksOneActs.TURN / 4) thud(m, 0.5f);
    }

    static void thud(Makeshift m, float loud) {
        float weight = Knocked.weight(m) / 3;
        Noise.of(m, Makeshift.FEET, SoundType::getFallSound, loud * (0.5f + weight / 10), 1.3f - 0.08f * weight);
        if (weight >= HEAVY) specks(m, ParticleTypes.POOF, m.position().add(0, 0.1, 0), 4, 0.25, 0.02);
    }
}
