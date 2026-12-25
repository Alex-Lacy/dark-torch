package darktorch.abyss.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The light of something that won't be there long: a burning arrow in the ground, or the lantern on a Lamp-bearer's pole. */
public class PassingLightBlock extends Block {
    public PassingLightBlock(Properties properties) {
        super(properties);
    }

    /** Lights an empty place for so many ticks. */
    static boolean put(ServerLevel level, BlockPos pos, int ticks) {
        Block light = darktorch.abyss.AbyssBlocks.PASSING_LIGHT.get();
        BlockState was = level.getBlockState(pos);
        if (!was.isAir() || was.is(darktorch.abyss.AbyssBlocks.CARRIED_LIGHT.get())) return false;
        if (!was.is(light)) level.setBlock(pos, light.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
        level.scheduleTick(pos, light, ticks);
        return true;
    }

    static void clear(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).is(darktorch.abyss.AbyssBlocks.PASSING_LIGHT.get())) level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getEntitiesOfClass(MalkuthMobs.LampBearer.class, new AABB(pos).inflate(2), b -> b.isAlive() && pos.equals(b.lit)).isEmpty()) clear(level, pos);
        else level.scheduleTick(pos, this, 10);
    }
}
