package darktorch.abyss;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The top of the land where a dying star has been over it. It becomes what it was, a block here and a block there, once the star is born again. */
public final class BurntBlock extends Block {
    private final Supplier<? extends Block> was;

    BurntBlock(BlockBehaviour.Properties p, Supplier<? extends Block> was) {
        super(p.randomTicks());
        this.was = was;
    }

    /** What a block burns to, or null if it doesn't. */
    static @Nullable BlockState of(BlockState b) {
        return b.is(AbyssBlocks.STAR_DUST.get()) ? AbyssBlocks.BURNT_STAR_DUST.get().defaultBlockState() : b.is(AbyssBlocks.SAGESTONE.get()) ? AbyssBlocks.BURNT_SAGESTONE.get().defaultBlockState() : null;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AbyssMap map = AbyssLight.map(level);
        if (map != null && Slabs.slabAt(pos.getX(), pos.getZ()) == AbyssMap.CHOKMAH) {
            Vec3 v = Slabs.virtual(Vec3.atCenterOf(pos));
            AbyssMap.Star s = map.nearestStar(AbyssMap.CHOKMAH, v.x, v.y, v.z, StarLife.GIANT + 8);
            if (s != null && !StarLife.now(map, s, level.getGameTime()).is(StarLife.Stage.STAR)) return;
        }
        level.setBlock(pos, was.get().defaultBlockState(), Block.UPDATE_ALL);
    }
}
