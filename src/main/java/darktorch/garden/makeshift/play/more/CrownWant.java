package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Glances;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The crown: makes a slow round of its home, stops at each corner of it, and nods to whatever is nearest. The others fall in behind and come along
 * where it went, each by its own walk, and at each stop it waits for the last of them.
 */
final class CrownWant extends MarksOneWant {
    CrownWant() {
        super(220, 260);
    }

    /** How far from home its round goes, how much higher or lower each stop can be, and how near whoever joins in is. */
    private static final int OUT = 5, LEVEL = 3;
    private static final double JOINS = 10;
    private static final int MOST = 7;
    /** Blocks between one and the next in the line, and between what it remembers of its way. */
    private static final double APART = 1.2, STEP = 0.3;
    private static final int REMEMBERS = 60;
    /** How far behind their places they can be when it goes on, and how long it waits for that. */
    private static final double LAST = 1.3;
    private static final int WAITS = 200;
    /** Ticks at a stop before it nods, and how far off it looks for something to nod to. */
    private static final int TURNS = 8;
    private static final double SEES = 5;
    private static final int LOOKS = 3;
    /** How long it goes on trying to get to a stop. */
    private static final int TRIES = 260, ALONE = 1000;

    private final List<Vec3> stops = new ArrayList<>();
    private final Deque<Vec3> trail = new ArrayDeque<>();
    private List<Makeshift> line = List.of();
    private int at, walking, stopped;
    private boolean nodded, blocked;

    @Override
    boolean finds(Makeshift m) {
        stops.clear();
        BlockPos home = Looking.home(m);
        // Round from whichever is nearest, one way or the other.
        int first = 0, way = m.getRandom().nextBoolean() ? 1 : -1;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            double far = home.relative(Direction.from2DDataValue(i), OUT).distToCenterSqr(m.position());
            if (far >= least) continue;
            least = far;
            first = i;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos p = Looking.ground(m.level(), home.relative(Direction.from2DDataValue(Math.floorMod(first + i * way, 4)), OUT), LEVEL);
            if (p != null) stops.add(Vec3.atBottomCenterOf(p));
        }
        return stops.size() > 1;
    }

    @Override
    void begin(Makeshift m) {
        at = walking = stopped = 0;
        nodded = false;
        trail.clear();
        trail.addFirst(m.position());
        List<Makeshift> others = Herds.others(m, JOINS);
        line = new ArrayList<>(others.subList(0, Math.min(MOST, others.size())));
        sets(m, stops.getFirst());
    }

    /** By itself it has all the time it needs to get right round. */
    @Override
    int longest() {
        return line.isEmpty() ? ALONE : LONGEST;
    }

    @Override
    void does(Makeshift m, int t) {
        if (m.position().distanceTo(trail.getFirst()) > STEP) {
            trail.addFirst(m.position());
            if (trail.size() > REMEMBERS) trail.removeLast();
        }
        if (t % 5 == 0) follow(m, t);
        if (Learning.performing(m) || m.act() == MarksOneActs.NODS) return;
        Vec3 stop = stops.get(at);
        if (stopped == 0) {
            boolean there = to(m, stop).horizontalDistance() < 0.7;
            if (!there && blocked) {
                goesOn(m);
                return;
            }
            if (!there && ++walking < TRIES) {
                if (!m.walk().going(m) && !Held.still(m) && walking % 10 == 0) sets(m, stop);
                return;
            }
            m.walk().halt(m);
            walking = 0;
        }
        stopped++;
        if (!nodded) {
            Vec3 thing = nearest(m);
            turn(m, thing == null ? to(m, stop.add(stop.subtract(Vec3.atBottomCenterOf(Looking.home(m))))) : to(m, thing), 20);
            if (stopped < TURNS) return;
            nodded = PlayActs.play(m, MarksOneActs.NODS);
            Noise.of(m, Makeshift.HEAD, SoundType::getStepSound, 0.4f, 1.2f);
            return;
        }
        if (stopped < WAITS && !gathered(m)) return;
        goesOn(m);
    }

    /** To the next stop. */
    private void goesOn(Makeshift m) {
        if (++at >= stops.size()) {
            over = true;
            return;
        }
        walking = stopped = 0;
        nodded = false;
        m.walk().halt(m);
        sets(m, stops.get(at));
    }

    /** Sets off, and finds out whether there's any getting there at all. */
    private void sets(Makeshift m, Vec3 to) {
        blocked = Looking.go(m, to) && m.getNavigation().getPath() instanceof Path way && !way.canReach();
    }

    /** Whether everyone in the line has come up to about their own place in it. */
    private boolean gathered(Makeshift m) {
        for (int i = 0; i < line.size(); i++) if (Herds.leader(line.get(i)) == m && line.get(i).distanceTo(m) > APART * (i + 1) + LAST) return false;
        return true;
    }

    /** Each is sent to where it was, a little further back along its way than the one before. */
    private void follow(Makeshift m, int t) {
        line.removeIf(o -> !Herds.may(m, o));
        double back = 0, wants = APART;
        int next = 0;
        Vec3 last = m.position(), far = trail.getLast();
        for (Vec3 p : trail) {
            back += p.distanceTo(last);
            last = p;
            while (back >= wants && next < line.size()) {
                Herds.lead(m, line.get(next++), p, LONGEST - t);
                wants += APART;
            }
        }
        // It hasn't gone far enough yet for the rest, who come up to where it set out.
        for (; next < line.size(); next++) if (line.get(next).position().distanceTo(far) > APART * 2) Herds.lead(m, line.get(next), far, LONGEST - t);
    }

    /** Whatever is nearest that stands up out of the ground, or is alive and isn't one of its followers. */
    private @Nullable Vec3 nearest(Makeshift m) {
        Vec3 best = null;
        double least = SEES;
        for (Entity e : m.level().getEntities(m, m.getBoundingBox().inflate(SEES), e -> Glances.minds(e) && !line.contains(e) && m.hasLineOfSight(e))) {
            if (e.distanceTo(m) >= least) continue;
            least = e.distanceTo(m);
            best = e.position();
        }
        BlockPos here = m.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(here.offset(-LOOKS, 0, -LOOKS), here.offset(LOOKS, 1, LOOKS))) {
            double far = Math.sqrt(p.distToCenterSqr(m.position()));
            if (far >= least || p.getX() == here.getX() && p.getZ() == here.getZ() || m.level().getBlockState(p).isAir()) continue;
            least = far;
            best = Vec3.atCenterOf(p);
        }
        return best;
    }
}
