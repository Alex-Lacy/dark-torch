package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The moon: goes by slow, huge leaps, whatever its feet are, to the highest place near home that they'll take it to, and looks up from there. With
 * others about, it leaps over each of them in turn. It never leaves the ground unless the whole way through the air is clear; where it isn't, it walks.
 */
public final class MoonWant extends MarksTwoWant {
    /** Blocks: how far a leap goes, how high, the highest step it lands on, and how far down. */
    static final double FAR = 4, HIGH = 2.5, UP = 2, DOWN = 4;
    /** A short leap goes this much over where it lands, and none is lower than the other or shorter than the last. */
    private static final double OVER = 0.6, LEAST_HIGH = 1.5, LEAST_FAR = 1.4;
    /** How far from home it looks for a high place, how far up and down, and how much higher is worth it. */
    private static final int RANGE = 9, ABOVE = 9, BELOW = 4;
    private static final double WORTH = 0.9;
    /** How many places it thinks about on the way there, how many leaps it tries from each, and how many it makes. */
    private static final int THINKS = 14, TRIES = 9, LEAPS = 8;
    /** Others: how far off, how many, where it leaps from, and how far over their heads it goes. */
    private static final double SEES = 8, BESIDE = 1.7, CLEARS = 0.5, SAME_LEVEL = 0.4;
    private static final int MOST = 4;
    /** Ticks it waits for one that is busy. */
    private static final int BUSY = 25;
    private static final int GETS_TO = 140, WALKS = 300, LONGEST = 590;

    private final ArrayDeque<Makeshift> frogs = new ArrayDeque<>();
    private final ArrayDeque<Vec3> route = new ArrayDeque<>();
    private @Nullable Makeshift frog;
    /** Somewhere it can only walk to. */
    private @Nullable Vec3 afoot;
    private int going, looksUp, again, waits;

    @Override
    public boolean wants(Makeshift m) {
        if (!begins(m)) return false;
        frogs.clear();
        route.clear();
        afoot = null;
        for (Makeshift o : others(m, SEES)) if (frogs.size() < MOST && soon(o) && Math.abs(o.getY() - m.getY()) < SAME_LEVEL) frogs.add(o);
        if (frogs.isEmpty()) plan(m);
        return !frogs.isEmpty() || !route.isEmpty() || afoot != null;
    }

    @Override
    public void start(Makeshift m) {
        super.start(m);
        frog = null;
        going = looksUp = waits = 0;
        again = frogs.size() * 2;
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (MarksTwoArc.on(m) || m.act() == MarksTwoActs.LEAPS) return;
        if (looksUp > 0) {
            if (++looksUp > MarksTwoActs.LENGTHS.get(MarksTwoActs.MOONS)) over = true;
            return;
        }
        if (t > LONGEST || Learning.late(m) && route.isEmpty()) {
            over = true;
            return;
        }
        if (afoot != null) {
            walks(m);
            return;
        }
        if (!route.isEmpty()) {
            Vec3 to = route.poll();
            MarksTwoArc a = arc(m, m.position(), to);
            if (a != null) {
                turn(m, to);
                a.begin(m);
            } else {
                // Something has been put in the way since.
                route.clear();
                over = true;
            }
            return;
        }
        if (frog == null) {
            if (!frogs.isEmpty() && waits-- > 0) return;
            waits = 0;
            frog = frogs.poll();
            going = 0;
        }
        if (frog != null) leapsOver(m);
        else looksUp(m);
    }

    private void looksUp(Makeshift m) {
        m.walk().halt(m);
        m.act(MarksTwoActs.MOONS);
        looksUp = 1;
    }

    private void walks(Makeshift m) {
        if (going++ == 0) MarksTwoLooking.go(m, afoot);
        if (afoot.subtract(m.position()).horizontalDistance() < 1 || going > WALKS || going > 20 && !m.walk().going(m)) {
            afoot = null;
            looksUp(m);
        }
    }

    // ---- Over the others ----

    private void leapsOver(Makeshift m) {
        if (!minds(frog) || Math.abs(frog.getY() - m.getY()) > SAME_LEVEL || going > GETS_TO) {
            // Busy just now with something of its own: it comes back to it, after the rest.
            if (!minds(frog) && again > 0 && soon(frog)) {
                again--;
                frogs.add(frog);
                waits = BUSY;
            }
            frog = null;
            m.walk().halt(m);
            return;
        }
        Vec3 to = frog.position().subtract(m.position()).multiply(1, 0, 1);
        double far = to.length();
        if (far > 0.9 && far < FAR - LEAST_FAR + 0.3 && m.onGround()) {
            MarksTwoArc a = over(m, frog, to.scale(1 / far), far);
            if (a != null) {
                Held.hold(frog, MarksTwoActs.CROUCH + MarksTwoActs.LEAP_FLIGHT);
                turn(frog, m.position());
                PlayActs.play(frog, MarksTwoActs.DUCKS);
                turn(m, frog.position());
                a.begin(m);
                frog = null;
                return;
            }
        }
        // Up to it, to the side it is on already.
        if (going++ % 60 == 0) MarksTwoLooking.go(m, frog.position().subtract(to.scale(BESIDE / Math.max(0.1, far))));
        if (far < BESIDE && going > 40) going = GETS_TO + 1;
    }

    /** From where it stands to as far beyond the other, and half a block clear of its head. */
    private static @Nullable MarksTwoArc over(Makeshift m, Makeshift o, Vec3 way, double far) {
        for (double beyond : new double[] {Math.min(BESIDE, FAR - far), LEAST_FAR - 0.2}) {
            Vec3 to = o.position().add(way.scale(beyond));
            if (!MarksTwoGround.stands(m.level(), to)) continue;
            MarksTwoArc a = MarksTwoArc.leap(m, m.position(), new Vec3(to.x, m.getY(), to.z), HIGH);
            if (a != null && a.at(far / (far + beyond)).y - o.getY() >= o.getBbHeight() + CLEARS) return a;
        }
        return null;
    }

    // ---- Up ----

    static @Nullable MarksTwoArc arc(Makeshift m, Vec3 from, Vec3 to) {
        double far = to.subtract(from).horizontalDistance(), up = to.y - from.y;
        if (far > FAR || far < LEAST_FAR || up > UP || up < -DOWN) return null;
        return MarksTwoArc.leap(m, from, to, Math.min(HIGH, Math.max(LEAST_HIGH, up + OVER)));
    }

    /** One place on the way: how it is got to, and in how many leaps. */
    private record Step(Vec3 at, @Nullable Step before, int leaps) {}

    /** The leaps that take it to the highest place it can find round home. With nowhere higher, one to somewhere else. */
    private void plan(Makeshift m) {
        List<Vec3> all = places(m);
        Vec3 here = m.position();
        Vec3 goal = null;
        for (Vec3 p : all) if (p.y > here.y + WORTH && (goal == null || p.y > goal.y || p.y == goal.y && p.distanceToSqr(here) < goal.distanceToSqr(here))) goal = p;
        if (goal == null) {
            Collections.shuffle(all, new java.util.Random(m.getRandom().nextLong()));
            int tried = 0;
            for (Vec3 p : all) {
                double far = p.subtract(here).horizontalDistance();
                if (far > FAR || far < FAR * 0.6 || ++tried > TRIES) continue;
                if (arc(m, here, p) == null) continue;
                route.add(p);
                return;
            }
            return;
        }
        Vec3 to = goal;
        Comparator<Vec3> nearer = Comparator.comparingDouble(p -> p.distanceTo(to) + Math.abs(p.y - to.y));
        PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparing(Step::at, nearer));
        Map<Vec3, Step> seen = new HashMap<>();
        Step best = new Step(here, null, 0);
        open.add(best);
        seen.put(here, best);
        for (int i = 0; i < THINKS && !open.isEmpty() && best.at.y < to.y; i++) {
            Step s = open.poll();
            if (s.leaps >= LEAPS) continue;
            int tried = 0;
            List<Vec3> next = new ArrayList<>();
            for (Vec3 p : all) if (!seen.containsKey(p) && p.y - s.at.y <= UP && s.at.y - p.y <= DOWN && p.subtract(s.at).horizontalDistance() <= FAR) next.add(p);
            next.sort(nearer);
            for (Vec3 p : next) {
                if (++tried > TRIES) break;
                if (arc(m, s.at, p) == null) continue;
                Step n = new Step(p, s, s.leaps + 1);
                seen.put(p, n);
                open.add(n);
                if (p.y > best.at.y) best = n;
            }
        }
        if (best.at.y > here.y + WORTH / 2) for (Step s = best; s.before != null; s = s.before) route.addFirst(s.at);
        // No leap will do it. Its feet might.
        else afoot = to;
    }

    /** Everywhere round home that it could stand, one for each column of ground, floor and roof. */
    private static List<Vec3> places(Makeshift m) {
        BlockPos home = BlockPos.containing(m.home == null ? m.position() : m.home);
        int low = Math.min(home.getY(), m.blockPosition().getY()) - BELOW, top = home.getY() + ABOVE;
        List<Vec3> all = new ArrayList<>();
        for (int x = -RANGE; x <= RANGE; x++) for (int z = -RANGE; z <= RANGE; z++) for (int y = low; y <= top; y++) {
            BlockPos p = new BlockPos(home.getX() + x, y, home.getZ() + z);
            if (MarksTwoGround.stands(m.level(), p)) all.add(Vec3.atBottomCenterOf(p));
        }
        return all;
    }

    // ---- Off the ground, and on it again ----

    static void sets(Makeshift m) {
        Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 0.7f);
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 0.05, m.getZ(), 4, 0.15, 0, 0.15, 0.01);
    }

    /** Hardly to be heard, whatever it weighs. */
    static void lands(Makeshift m, boolean there) {
        Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.35f, 1);
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 0.05, m.getZ(), 5, 0.2, 0, 0.2, 0.01);
        if (there) LaurelFeats.done(m, m, LaurelFeats.Kind.LEAP);
    }
}
