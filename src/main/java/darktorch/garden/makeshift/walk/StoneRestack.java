package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.play.Noise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Shoots its bottom block out and restacks on it. Down a step it tumbles: feet, belly and head go over the edge one after another. */
public final class StoneRestack extends Walk {
    /** Ticks a step down takes, and how many more its walk takes to come back into it. */
    public static final int TUMBLE = 20, SETTLES = 6;
    /** When each block lands on the one below, in ticks. */
    private static final int[] LANDS = {8, 14, 19};
    /** How far down a step is, in blocks, and how near it must be to set out over the edge, from the middle of the place below. */
    private static final double LEAST = 0.4, MOST = 1.3, FARTHEST = 1.1, NEAREST = 0.8;
    /** How far to the side of straight on it may be going. */
    private static final double SQUARE = 0.94;

    private @Nullable Vec3 over;
    private int tumbling;
    private long ended;

    StoneRestack() {
        super(30, 24, 0.85f);
        clambers(0.11);
    }

    /** The middle of the place a step down from here that way, on its floor, or null if there's no step. The pose works it out the same way. */
    public static @Nullable Vec3 below(Level level, Vec3 from, Direction way) {
        BlockPos at = BlockPos.containing(from.x + way.getStepX(), from.y - 0.01, from.z + way.getStepZ());
        if (!level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return null;
        for (int down = 0; down < 3; down++) {
            BlockPos under = at.below(down);
            if (level.getBlockState(under).getCollisionShape(level, under).isEmpty()) continue;
            double floor = WalkNodeEvaluator.getFloorLevel(level, under.above()), drop = from.y - floor;
            return drop >= LEAST && drop <= MOST ? new Vec3(at.getX() + 0.5, floor, at.getZ() + 0.5) : null;
        }
        return null;
    }

    @Override
    public boolean going(Makeshift m) {
        return tumbling > 0 || super.going(m);
    }

    @Override
    public void halt(Makeshift m) {
        super.halt(m);
        tumbling = 0;
        if (m.act() == Acts.DOWNSTAIRS) m.act(Acts.NONE);
    }

    @Override
    public void tick(Makeshift m) {
        if (tumbling == 0) return;
        if (m.act() != Acts.DOWNSTAIRS || m.isInWater()) {
            tumbling = 0;
            return;
        }
        for (int i = 0; i < 3; i++) if (TUMBLE - tumbling == LANDS[i]) Noise.of(m, i, SoundType::getPlaceSound, 0.6f, 0.95f - 0.1f * i);
        Vec3 left = over.subtract(m.position());
        m.setDeltaMovement(left.x / tumbling, m.getDeltaMovement().y, left.z / tumbling);
        if (--tumbling == 0) ended = m.level().getGameTime();
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        // Its last tick of falling is still to be moved.
        if (tumbling > 0 || m.level().getGameTime() == ended || !Held.still(m) && sets(m, to)) return;
        super.step(m, to);
    }

    private boolean sets(Makeshift m, Vec3 to) {
        if (!m.onGround() || m.act() >= 10 || to.y - m.getY() > -LEAST || m.isInWater()) return false;
        Vec3 going = to.subtract(m.position()).multiply(1, 0, 1);
        if (going.lengthSqr() < 0.01) return false;
        Direction way = Direction.getApproximateNearest(going.x, 0, going.z);
        if (going.normalize().dot(Vec3.atLowerCornerOf(way.getUnitVec3i())) < SQUARE) return false;
        Vec3 low = below(m.level(), m.position(), way);
        if (low == null) return false;
        double far = low.subtract(m.position()).dot(Vec3.atLowerCornerOf(way.getUnitVec3i()));
        if (far > FARTHEST || far < NEAREST) return false;
        face(m, way.getStepX(), way.getStepZ(), 180);
        over = low;
        tumbling = TUMBLE;
        m.act(Acts.DOWNSTAIRS);
        return true;
    }
}
