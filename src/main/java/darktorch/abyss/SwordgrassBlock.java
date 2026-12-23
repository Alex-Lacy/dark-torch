package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Swords and snapped blades of a person's size, standing as thick as grass. They break like grass too. Walk through them and they cut;
 * creep, and you can pick your way between; drop onto them and it's much worse.
 */
public class SwordgrassBlock extends Block {
    /** From shards round your ankles to swords taller than you. */
    public static final IntegerProperty SIZE = IntegerProperty.create("size", 1, 4);
    private static final VoxelShape[] SHAPES = {Block.box(2, 0, 2, 14, 7, 14), Block.box(3, 0, 3, 13, 15, 13), Block.box(4, 0, 4, 12, 23, 12), Block.box(4, 0, 4, 12, 31, 12)};
    /** Faster than creeping, and slower than a walk. */
    private static final double CAREFUL = 0.09;

    public SwordgrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(SIZE, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIZE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(SIZE, 1 + context.getLevel().getRandom().nextInt(4));
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SIZE) - 1].move(state.getOffset(pos));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction from, BlockPos neighbour, BlockState other, RandomSource random) {
        return from == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, from, neighbour, other, random);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (!(level instanceof ServerLevel s) || !(entity instanceof LivingEntity e) || e instanceof Enemy) return;
        if (!getShape(state, level, pos, CollisionContext.empty()).bounds().move(pos).intersects(e.getBoundingBox())) return;
        Vec3 moved = e.isClientAuthoritative() ? e.getKnownMovement() : e.position().subtract(e.oldPosition());
        if (moved.y < -0.55) BladeBlock.pierce(s, e);
        // Half a heart a second, however many you're running through.
        else if (moved.horizontalDistance() > CAREFUL && (level.getGameTime() + e.getId()) % 20 == 0) BladeBlock.cut(s, e);
    }
}
