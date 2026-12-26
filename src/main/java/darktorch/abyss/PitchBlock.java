package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Malkuth's rivers: thick enough to stand in, creeping the way they face, which is always away from an altar. Near one, they burn. */
public class PitchBlock extends HorizontalDirectionalBlock {
    /** You sink in this far. */
    private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 7, 16);
    private final boolean burns;

    public PitchBlock(boolean burns, Properties properties) {
        super(properties);
        this.burns = burns;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FLOOR;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean past) {
        entity.makeStuckInBlock(state, new Vec3(0.35, 0.6, 0.35));
        if (burns && level instanceof ServerLevel s && !entity.fireImmune() && !darktorch.fight.Lilith.cold(s, pos)) entity.igniteForSeconds(5);
    }
}
