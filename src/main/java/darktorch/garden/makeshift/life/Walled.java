package darktorch.garden.makeshift.life;

import darktorch.abyss.Immured;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

/** Two stones, one on the other, with somebody inside them: no makeshift is made out of those, nor out of anything that has been stacked on them. */
final class Walled {
    private Walled() {}

    /** How far down a pile is followed, in blocks. */
    private static final int DEEP = 64;

    /** Whether this block is one of the two stones, or stands on them, with nothing but blocks between. */
    static boolean up(ServerLevel level, BlockPos top) {
        BlockPos low = top;
        while (top.getY() - low.getY() < DEEP && !level.getBlockState(low).isAir()) low = low.below();
        for (Immured who : level.getEntitiesOfClass(Immured.class, new AABB(top).expandTowards(0, low.getY() - top.getY(), 0))) {
            BlockPos at = who.blockPosition();
            // Once it is out, its stones are gone, and it stands in the air.
            if (at.getX() == top.getX() && at.getZ() == top.getZ() && at.getY() <= top.getY() && at.getY() > low.getY() && !level.getBlockState(at).isAir()) return true;
        }
        return false;
    }
}
