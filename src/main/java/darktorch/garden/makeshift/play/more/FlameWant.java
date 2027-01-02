package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.Performs;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The flame: goes to the nearest warm thing, sits by it and holds its mitts out. The others it fetches one at a time, the farthest first, until
 * they all sit round it in a ring. One with ice for a belly sits further off and fans itself. It lights nothing, and warms nothing.
 */
final class FlameWant extends MarksOneWant {
    FlameWant() {
        super(200, 260);
    }

    /** How far off it sits, and one that would melt. */
    static final double SITS = 2, MELTS = 4;
    /** Who it fetches, how many of them, and how many places there are round a fire to try. */
    private static final double FETCHES = 12;
    private static final int MOST = 7, ROUND = 16;
    /** How near behind somebody it gets before it shoos them, how long it tries to, and how long it can spend on fetching them all. */
    private static final double BEHIND = 0.9, NEAR = 1.4;
    private static final int CHASES = 90, FETCHING = 360;
    /** Ticks it sits there by itself, and with others once they have come. */
    private static final int STAYS = 260;
    private static final int[] CORNERS = {0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6, -6, 7, -7, 8};

    private record Place(Makeshift who, Vec3 at) {}

    private @Nullable BlockPos fire;
    private @Nullable Vec3 seat;
    private final List<Place> fetch = new ArrayList<>(), called = new ArrayList<>();
    private int chasing, sat;

    /** Whether something gives off warmth as anyone can see. */
    static boolean warm(Level level, BlockPos p) {
        BlockState b = level.getBlockState(p);
        if (b.isAir()) return false;
        if (b.getBlock() instanceof CampfireBlock) return b.getValue(CampfireBlock.LIT);
        if (b.getBlock() instanceof AbstractFurnaceBlock) return b.getValue(AbstractFurnaceBlock.LIT);
        return b.is(BlockTags.FIRE) || b.is(Blocks.MAGMA_BLOCK) || b.getFluidState().is(FluidTags.LAVA);
    }

    private static @Nullable BlockPos nearest(Makeshift m) {
        BlockPos home = Looking.home(m), best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(home.offset(-Looking.FAR, -Looking.DOWN, -Looking.FAR), home.offset(Looking.FAR, Looking.UP, Looking.FAR))) {
            double far = p.distToCenterSqr(m.position());
            if (far >= least || !warm(m.level(), p)) continue;
            least = far;
            best = p.immutable();
        }
        return best;
    }

    /** A place to sit by the fire, as near as can be to the way it is coming from, that nobody else has been given. */
    private @Nullable Vec3 seat(Makeshift m, List<Vec3> taken) {
        Vec3 mid = Vec3.atBottomCenterOf(fire), out = m.position().subtract(mid);
        double from = Math.atan2(out.z, out.x), far = m.family(Makeshift.BELLY) == Family.ICE ? MELTS : SITS;
        for (int corner : CORNERS) {
            double a = from + corner * Mth.TWO_PI / ROUND;
            Vec3 at = mid.add(Math.cos(a) * far, 0, Math.sin(a) * far);
            BlockPos p = Looking.ground(m.level(), BlockPos.containing(at), 1);
            if (p == null || warm(m.level(), p) || warm(m.level(), p.below())) continue;
            Vec3 seat = new Vec3(at.x, p.getY(), at.z);
            if (taken.stream().noneMatch(t -> t.distanceTo(seat) < 0.75)) return seat;
        }
        return null;
    }

    @Override
    boolean finds(Makeshift m) {
        fire = nearest(m);
        return true;
    }

    @Override
    void begin(Makeshift m) {
        fetch.clear();
        called.clear();
        chasing = sat = 0;
        if (fire == null) {
            m.walk().halt(m);
            PlayActs.play(m, MarksOneActs.RUBS);
            return;
        }
        List<Vec3> taken = new ArrayList<>();
        seat = seat(m, taken);
        if (seat == null) {
            over = true;
            return;
        }
        taken.add(seat);
        Vec3 mid = Vec3.atCenterOf(fire);
        List<Makeshift> others = new ArrayList<>(Herds.others(m, FETCHES));
        // The farthest from the fire first.
        others.sort(Comparator.comparingDouble((Makeshift o) -> -o.position().distanceToSqr(mid)));
        for (Makeshift o : others.subList(0, Math.min(MOST, others.size()))) {
            Vec3 at = seat(o, taken);
            if (at == null) continue;
            taken.add(at);
            fetch.add(new Place(o, at));
        }
        if (fetch.isEmpty()) Looking.go(m, seat);
    }

    @Override
    void does(Makeshift m, int t) {
        if (fire == null) {
            if (m.act() != MarksOneActs.RUBS) over = true;
            return;
        }
        for (Place each : called) if (Herds.leader(each.who) == m) sits(each.who, each.at);
        if (t % 20 == 0 && !warm(m.level(), fire)) {
            over = true;
            return;
        }
        if (Learning.performing(m)) return;
        if (!fetch.isEmpty()) {
            fetches(m, t);
            return;
        }
        boolean there = to(m, seat).horizontalDistance() < 0.6;
        if (sat == 0 && !there) {
            if (!m.walk().going(m) && !Held.still(m)) {
                // As near as it can get will do.
                if (++chasing > 8 || late(m)) there = to(m, seat).horizontalDistance() < NEAR;
                if (!there && chasing > 60) over = true;
                else if (!there && t % 10 == 0) Looking.go(m, seat);
            }
            if (!there) return;
        }
        if (sat++ == 0) m.walk().halt(m);
        warms(m);
        Performs.within(m);
        if (sat > STAYS) over = true;
    }

    /** Round behind the next of them, both arms, and off they go. */
    private void fetches(Makeshift m, int t) {
        Place next = fetch.getFirst();
        if (!Herds.may(m, next.who)) {
            fetch.removeFirst();
            chasing = 0;
            return;
        }
        if (m.act() == MarksOneActs.SHOOS) {
            if ((int) m.into(0) != MarksOneActs.SHOOED) return;
            shoo(m, next, t);
            return;
        }
        Vec3 away = to(next.who, Vec3.atCenterOf(fire)).reverse(), behind = next.who.position().add(away.normalize().scale(BEHIND));
        boolean near = m.distanceTo(next.who) < NEAR || to(m, behind).horizontalDistance() < 0.5;
        chasing++;
        if (near || chasing > CHASES || t > FETCHING) {
            m.walk().halt(m);
            Knocked.turn(m, to(m, near ? next.who.position() : next.at));
            // With no time left for it, a wave of the arms from here will do.
            if (!PlayActs.play(m, MarksOneActs.SHOOS)) shoo(m, next, t);
        } else if (chasing % 30 == 1) Looking.go(m, behind);
    }

    private void shoo(Makeshift m, Place next, int t) {
        fetch.removeFirst();
        chasing = 0;
        Noise.of(m, Makeshift.HEAD, SoundType::getHitSound, 0.4f, 1.5f);
        if (Herds.lead(m, next.who, next.at, LONGEST - t)) called.add(next);
    }

    /** Whoever has got there sits down with it. */
    private void sits(Makeshift o, Vec3 at) {
        if (!Herds.there(o) || Learning.performing(o)) return;
        warms(o);
    }

    private void warms(Makeshift m) {
        turn(m, to(m, Vec3.atCenterOf(fire)), 15);
        boolean melts = m.family(Makeshift.BELLY) == Family.ICE;
        if (m.act() == 0) PlayActs.play(m, melts ? MarksOneActs.FANS : MarksOneActs.WARMS);
        if (melts && m.tickCount % 14 == 0) specks(m, ParticleTypes.FALLING_WATER, m.position().add(0, 0.7, 0), 1, 0.2, 0);
    }
}
