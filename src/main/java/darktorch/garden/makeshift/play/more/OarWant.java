package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The oar: sits down and rows. On the ground it gets two pixels further back with each stroke; on water, if its feet float, it really does go. The
 * others sit down in a row behind it and pull when it does, and all of them scoot.
 */
final class OarWant extends MarksOneWant {
    OarWant() {
        super(200, 260);
    }

    /** Who joins in, how many of them, how far apart they sit, and how much ground there must be behind the last. */
    private static final double JOINS = 10, APART = 1;
    private static final int MOST = 5, ROOM = 2;
    /** How near its own place in the row each gets, and blocks a tick over the last of the way. */
    private static final double NEAR = 0.12, SHUFFLES = 0.04;
    /** Ticks it rows, how many at least once everyone has come, and how long it waits for the rest. */
    private static final int ROWS = 240, LEAST = 120, WAITS = 200;
    /** In each stroke it pulls between these two ticks. How far that gets it on the ground, and blocks a tick on water. */
    private static final int PULLS = 4, PULLED = 12;
    private static final double SCOOTS = 2 / 16.0 / (PULLED - PULLS), GOES = 0.075;
    /** Blocks of water in a line that are worth rowing over, and how many it looks along. */
    private static final int LONG = 3, ALONG = 12;
    /** Everyone who rows together begins on one of these. */
    private static final int BEAT = MarksOneActs.STROKE * MarksOneActs.LOOKS;

    private Vec3 back = Vec3.ZERO;
    private @Nullable Vec3 water, from;
    private final List<Makeshift> row = new ArrayList<>();
    private int waited, rowed, tries;
    private boolean leaving;

    @Override
    boolean finds(Makeshift m) {
        row.clear();
        water = null;
        back = Vec3.directionFromRotation(0, m.yBodyRot).reverse();
        List<Makeshift> others = Herds.others(m, JOINS);
        if (!others.isEmpty() && m.onGround()) {
            int most = 0;
            Direction facing = m.getDirection();
            for (Direction d : new Direction[] {facing, facing.getClockWise(), facing.getCounterClockWise(), facing.getOpposite()}) {
                int room = room(m, d.getOpposite());
                if (room <= most) continue;
                most = room;
                back = Vec3.atLowerCornerOf(d.getOpposite().getUnitVec3i());
            }
            row.addAll(others.subList(0, Math.min(most, others.size())));
            if (!row.isEmpty()) return true;
        }
        if (m.walk().floats) afloat(m);
        return true;
    }

    /** How many could sit behind it that way, and still have somewhere to go. */
    private static int room(Makeshift m, Direction back) {
        int n = 0;
        while (n < MOST + ROOM && Looking.stands(m.level(), BlockPos.containing(m.position().add(0, 0.2, 0)).relative(back, n + 1))) n++;
        return n - ROOM;
    }

    /** The nearest water with a fair way to go on it, and which way that is. */
    private void afloat(Makeshift m) {
        List<BlockPos> waters = WaveWant.waters(m);
        List<BlockPos> tops = waters.subList(0, Math.min(waters.size(), ALONG));
        for (BlockPos w : tops) {
            int most = 0;
            Direction along = Direction.NORTH;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int far = 0;
                while (far < ALONG && waters.contains(w.relative(d, far))) far++;
                if (far <= most) continue;
                most = far;
                along = d;
            }
            if (most < LONG) continue;
            BlockPos p = Looking.reached(m, List.of(w), 1);
            if (p == null) return;
            water = Vec3.atBottomCenterOf(p);
            back = Vec3.atLowerCornerOf(along.getUnitVec3i());
            return;
        }
    }

    @Override
    void begin(Makeshift m) {
        waited = rowed = tries = 0;
        leaving = false;
        from = water != null ? ashore(m) : m.position();
        m.walk().halt(m);
        if (water != null) Looking.go(m, water);
        for (int i = 0; i < row.size(); i++) Herds.lead(m, row.get(i), from.add(back.scale(APART * (i + 1))), LONGEST);
    }

    @Override
    void does(Makeshift m, int t) {
        if (Learning.performing(m)) return;
        if (water != null) {
            onWater(m, t);
            return;
        }
        turn(m, back.reverse(), 15);
        if (!row.isEmpty() && rowed == 0 && !ready(m)) return;
        if (++rowed == 1) {
            pulls(m);
            row.forEach(OarWant::pulls);
        }
        if (row.isEmpty()) keeps(m, MarksOneActs.ROWS);
        if (m.act() != MarksOneActs.ROWS) {
            if (!row.isEmpty()) over = true;
            return;
        }
        int stroke = (int) m.into(0) % MarksOneActs.STROKE;
        if (stroke >= PULLS && stroke < PULLED) {
            scoots(m);
            for (Makeshift o : row) if (Herds.leader(o) == m && o.act() == MarksOneActs.ROWS) scoots(o);
        }
        if (stroke == PULLS) {
            Noise.of(m, Makeshift.FEET, SoundType::getStepSound, 0.5f, 0.8f);
            for (Makeshift o : row) if (o.act() == MarksOneActs.ROWS) Noise.of(o, Makeshift.FEET, SoundType::getStepSound, 0.4f, 0.8f);
        }
        if (rowed >= ROWS || rowed >= LEAST && late(m)) over = true;
    }

    /** Whether everyone who is coming has come. They all begin on the same beat. */
    private boolean ready(Makeshift m) {
        waited++;
        row.removeIf(o -> Herds.leader(o) != m);
        boolean all = true;
        for (int i = 0; i < row.size(); i++) {
            Makeshift o = row.get(i);
            Vec3 off = to(o, from.add(back.scale(APART * (i + 1))));
            boolean there = Herds.there(o), near = off.length() < NEAR;
            all &= there && near;
            if (!there || Learning.performing(o)) continue;
            // The last bit it shuffles, so that they sit in a straight line.
            if (!near && o.onGround()) drives(o, off.normalize(), Math.min(SHUFFLES, off.length()));
            turn(o, back.reverse(), 15);
        }
        if (waited < WAITS && !all) return false;
        if (m.level().getGameTime() % BEAT != 0) return false;
        for (Makeshift o : row) if (!Herds.there(o)) Herds.free(o);
        row.removeIf(o -> Herds.leader(o) != m);
        return true;
    }

    private static void pulls(Makeshift m) {
        PlayActs.play(m, MarksOneActs.ROWS);
    }

    private void scoots(Makeshift m) {
        turn(m, back.reverse(), 15);
        drives(m, back, SCOOTS);
    }

    /** It goes the way its back is, and at the far side it turns round and rows home. */
    private void onWater(Makeshift m, int t) {
        if (leaving) {
            if (!m.isInWater() && m.onGround()) over = true;
            else if (!m.walk().going(m) && !Held.still(m) && t % 10 == 0) Looking.go(m, from);
            return;
        }
        if (rowed == 0) {
            if (!m.isInWater() || to(m, water).horizontalDistance() > 1) {
                if (t % 10 == 9 && !m.walk().going(m) && !Held.still(m) && Looking.go(m, water)) tries++;
                if (tries > 6 || late(m)) over = true;
                return;
            }
            m.walk().halt(m);
            Knocked.turn(m, back.reverse());
        }
        rowed++;
        if (!m.isInWater()) {
            // Run aground, which is as good a place to get out as any.
            over = true;
            return;
        }
        keeps(m, MarksOneActs.ROWS);
        if (m.horizontalCollision && rowed > 5) back = back.reverse();
        turn(m, back.reverse(), 18);
        if (m.act() == MarksOneActs.ROWS) {
            int stroke = (int) m.into(0) % MarksOneActs.STROKE;
            drives(m, back, stroke >= PULLS && stroke < PULLED ? GOES * 1.5 : GOES * 0.7);
            if (stroke == PULLS) {
                Vec3 side = new Vec3(-back.z, 0, back.x).scale(0.5);
                for (int k = -1; k < 2; k += 2) specks(m, ParticleTypes.SPLASH, m.position().add(side.scale(k)).add(0, 0.6, 0), 6, 0.12, 0.05);
                Noise.make(m, SoundEvents.BOAT_PADDLE_WATER, 0.35f, 1.4f);
            }
        }
        if (rowed < ROWS && !late(m)) return;
        leaving = true;
        if (m.act() == MarksOneActs.ROWS) m.act(0);
    }
}
