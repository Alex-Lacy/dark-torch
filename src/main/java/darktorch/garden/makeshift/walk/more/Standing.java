package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Whether a makeshift could stand in a place. */
final class Standing {
    private Standing() {}

    static boolean floor(Makeshift m, BlockPos at) {
        BlockPos under = at.below();
        return m.level().getBlockState(under).isFaceSturdy(m.level(), under, Direction.UP);
    }

    static boolean clear(Makeshift m, BlockPos at) {
        return m.level().getBlockState(at).getCollisionShape(m.level(), at).isEmpty();
    }

    /** On a floor, dry, with room for all of it. */
    static boolean stands(Makeshift m, BlockPos at) {
        return floor(m, at) && clear(m, at) && clear(m, at.above()) && m.level().getFluidState(at).isEmpty();
    }
}
