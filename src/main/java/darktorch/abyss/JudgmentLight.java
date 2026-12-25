package darktorch.abyss;

import darktorch.abyss.mob.GreatScales;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A wall of gold light. Nothing passes it, and it's gone a few seconds after whoever raised it stops holding it up. */
public class JudgmentLight extends TransparentBlock {
    private static final int LASTS = 160;

    public JudgmentLight(Properties properties) {
        super(properties);
    }

    public static void raise(ServerLevel level, BlockPos pos) {
        BlockState s = AbyssBlocks.JUDGMENT_LIGHT.get().defaultBlockState();
        level.setBlock(pos, s, 2 | 16);
        level.scheduleTick(pos, s.getBlock(), LASTS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (GreatScales s : GreatScales.all(level)) if (s.sealed(Vec3.atCenterOf(pos))) {
            level.scheduleTick(pos, this, 20);
            return;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
    }
}
