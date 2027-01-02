package darktorch.garden.makeshift.play;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** How much of its speed a knocked makeshift keeps each tick, by what is under it. */
public final class Ground {
    private Ground() {}

    public static final float ICE = 0.985f, ORDINARY = 0.86f, SOFT = 0.66f;
    /** What an ice belly keeps on ordinary ground, and on soft. */
    private static final float SLIPPERY = 0.96f, SLIPPERY_SOFT = 0.82f;

    public static float keeps(Level level, Vec3 at) {
        BlockState b = level.getBlockState(BlockPos.containing(at.x, at.y - 0.2, at.z));
        if (b.getBlock().getFriction() > 0.9f) return ICE;
        if (b.is(BlockTags.SAND) || b.is(Blocks.SOUL_SAND) || b.is(Blocks.SOUL_SOIL) || b.is(Blocks.MUD) || b.is(Blocks.SNOW_BLOCK) || b.is(Blocks.HONEY_BLOCK)) return SOFT;
        return ORDINARY;
    }

    public static float keepsOnIce(float keeps) {
        return keeps >= ICE ? 0.992f : keeps <= SOFT ? SLIPPERY_SOFT : SLIPPERY;
    }

    /** How far a loose block skitters here, in pixels. The pose and the server agree on it. */
    public static float skitters(Level level, Vec3 at) {
        float keeps = keeps(level, at);
        return keeps >= ICE ? 30 : keeps <= SOFT ? 9 : 18;
    }
}
