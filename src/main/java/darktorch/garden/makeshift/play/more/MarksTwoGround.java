package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What is under a makeshift, and whether it could stand somewhere. */
final class MarksTwoGround {
    private MarksTwoGround() {}

    private static final double STEP = 0.5;

    /** Something whole under it, and nothing in the way of a body or its head. */
    static boolean stands(Level level, BlockPos p) {
        return level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) && open(level, p) && open(level, p.above());
    }

    static boolean stands(Level level, Vec3 at) {
        return stands(level, BlockPos.containing(at));
    }

    private static boolean open(Level level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    /** Ground that a root would go down in. */
    static boolean soft(BlockState b) {
        // Grass and mud are no longer dirt, by that name.
        return b.is(BlockTags.DIRT) || b.is(BlockTags.SAND) || b.is(BlockTags.MOSS_BLOCKS) || b.is(BlockTags.SUBSTRATE_OVERWORLD) || Family.of(b) == Family.LOOSE;
    }

    /** How far it could walk that way on the level, up to so many blocks. */
    static double clear(Makeshift m, Vec3 from, Vec3 way, double most) {
        double far = 0;
        while (far + STEP <= most && stands(m.level(), from.add(way.scale(far + STEP)))) far += STEP;
        // Not right up against what stopped it.
        return far + STEP <= most ? Math.max(0, far - STEP) : far;
    }

    static Vec3 flat(Vec3 v) {
        Vec3 f = v.multiply(1, 0, 1);
        return f.lengthSqr() < 1.0e-4 ? Vec3.ZERO : f.normalize();
    }
}
