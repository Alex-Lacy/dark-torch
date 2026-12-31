package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The dark: goes to the darkest place it can get to near home, tucks itself in with its back to the wall, and peeks out until it is found. */
final class DarkWant implements Doing {
    private static final int RANGE = 12, HIDES = 500, LONGEST = 400, REST = 100;
    private static final String HIDING = "hiding";

    private @Nullable Vec3 to;
    private long next;
    private int hidden, tries;

    static boolean hiding(Makeshift m) {
        return m.notes.containsKey(HIDING);
    }

    /** An eye has found it: it jumps up, and goes to hide again somewhere. */
    static void found(Makeshift m) {
        m.notes.remove(HIDING);
        PlayActs.play(m, PlayActs.FOUND);
    }

    @Override
    public boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (now < next || !PlayActs.idle(m) || Knocked.sliding(m)) return false;
        next = now + 60;
        to = darkest(m);
        return to != null;
    }

    /** Lower is darker: what light there is, less what darkness there is. */
    static int dark(Makeshift m, BlockPos p) {
        return m.level().getMaxLocalRawBrightness(p) - darktorch.darkness.DarknessField.of(m.level()).at(p);
    }

    private static @Nullable Vec3 darkest(Makeshift m) {
        BlockPos home = BlockPos.containing(m.home != null ? m.home : m.position());
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (int x = -RANGE; x <= RANGE; x++) for (int z = -RANGE; z <= RANGE; z++) for (int y = 2; y >= -3; y--) {
            BlockPos p = home.offset(x, y, z);
            if (!stands(m, p)) continue;
            // Nearer is better, but darker is better still, and a wall at its back is worth something.
            double score = dark(m, p) + 0.05 * Math.sqrt(p.distSqr(m.blockPosition())) - (back(m, p) != null ? 0.4 : 0);
            if (score < least) {
                least = score;
                best = p;
            }
        }
        return best == null ? null : Vec3.atBottomCenterOf(best);
    }

    private static boolean stands(Makeshift m, BlockPos p) {
        return m.level().getBlockState(p.below()).isFaceSturdy(m.level(), p.below(), Direction.UP) && m.level().getBlockState(p).getCollisionShape(m.level(), p).isEmpty()
                && m.level().getFluidState(p).isEmpty() && m.level().getBlockState(p.above()).getCollisionShape(m.level(), p.above()).isEmpty();
    }

    /** The way to a wall beside it. */
    private static @Nullable Direction back(Makeshift m, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (m.level().getBlockState(p.relative(d)).isCollisionShapeFullBlock(m.level(), p.relative(d))) return d;
        return null;
    }

    @Override
    public void start(Makeshift m) {
        hidden = tries = 0;
        m.walk().go(m, to);
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (hidden > 0) {
            hidden++;
            if (m.act() == 0) PlayActs.play(m, PlayActs.PEEK);
            return;
        }
        boolean near = to.subtract(m.position()).horizontalDistance() < 0.7;
        if (!near && !m.walk().going(m) && t % 20 == 19) {
            tries++;
            m.walk().go(m, to);
        }
        if (!near && tries < 4) return;
        // As near as it can get will do.
        m.walk().halt(m);
        Direction back = back(m, m.blockPosition());
        if (back != null) Knocked.turn(m, Vec3.atLowerCornerOf(back.getUnitVec3i()).reverse());
        hidden = 1;
        m.notes.put(HIDING, true);
        PlayActs.play(m, PlayActs.PEEK);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return hidden > 0 ? hidden > HIDES || !hiding(m) || !PlayActs.free(m) || Knocked.sliding(m) : t > LONGEST;
    }

    @Override
    public void stop(Makeshift m) {
        m.notes.remove(HIDING);
        if (m.act() == PlayActs.PEEK) m.act(0);
        m.walk().halt(m);
        next = m.level().getGameTime() + REST;
    }
}
