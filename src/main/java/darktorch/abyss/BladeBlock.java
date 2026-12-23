package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A piece of a great blade, one pane thick. Brushing it cuts, and coming down on its point is much worse. */
public class BladeBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    private static final VoxelShape X = Block.box(0, 0, 7, 16, 16, 9), Z = Block.box(7, 0, 0, 9, 16, 16), X_TIP = Block.box(3, 0, 7, 13, 12, 9), Z_TIP = Block.box(7, 0, 3, 9, 12, 13);
    static final float CUT = 1, PIERCE = 6;

    public BladeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(TIP, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, TIP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getClockWise().getAxis()).setValue(TIP, context.getLevel().getBlockState(context.getClickedPos().above()).isAir());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(AXIS) == Direction.Axis.X;
        return state.getValue(TIP) ? x ? X_TIP : Z_TIP : x ? X : Z;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (!(level instanceof ServerLevel s) || !(entity instanceof LivingEntity e) || e instanceof Enemy) return;
        if (!getShape(state, level, pos, CollisionContext.empty()).bounds().move(pos).inflate(0.06).intersects(e.getBoundingBox())) return;
        // Only moving against an edge cuts you. Standing still beside one is safe.
        Vec3 moved = e.isClientAuthoritative() ? e.getKnownMovement() : e.oldPosition().subtract(e.position());
        if (moved.horizontalDistanceSqr() > 1e-5) e.hurtServer(s, level.damageSources().cactus(), CUT);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (fallDistance > 1 && level instanceof ServerLevel s && entity instanceof LivingEntity e && !(e instanceof Enemy)) pierce(s, e);
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    /** What the point does: three hearts, and a second stuck on it. */
    static void pierce(ServerLevel level, LivingEntity e) {
        e.hurtServer(level, level.damageSources().stalagmite(), PIERCE);
        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 9, false, false, true));
    }
}
