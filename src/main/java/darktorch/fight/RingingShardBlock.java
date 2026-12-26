package darktorch.fight;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** One of the stones of the Watcher's Court: a piece of a halo, hung to be struck. It's five blocks high and drawn from the lowest of them. It rings whether or not the Watcher is there. */
public final class RingingShardBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty ROOT = BooleanProperty.create("root");
    public static final int HIGH = 5;
    private static final VoxelShape ACROSS = Block.box(0, 0, 5, 16, 16, 11), ALONG = Block.box(5, 0, 0, 11, 16, 16);

    public RingingShardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ROOT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ROOT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? ACROSS : ALONG;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        rings(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        rings(level, pos);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        rings(level, hit.getBlockPos());
    }

    private static void rings(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server)) return;
        for (int k = 0; k < HIGH && !level.getBlockState(pos).getOptionalValue(ROOT).orElse(true); k++) pos = pos.below();
        rung(server, pos);
    }

    /** It sounds, as if under ash, and swings on everybody's screen. */
    static void rung(ServerLevel level, BlockPos root) {
        level.playSound(null, root.getX() + 0.5, root.getY() + 2, root.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 3, 0.6f);
        if (level.getBlockState(root).is(FightMobs.RINGING_SHARD.get())) level.blockEvent(root, FightMobs.RINGING_SHARD.get(), 1, 0);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int what, int with) {
        BlockEntity e = level.getBlockEntity(pos);
        return e != null && e.triggerEvent(what, with);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(ROOT) ? new Hung(pos, state) : null;
    }

    /** Holds nothing: it's here to be drawn, and to swing. */
    public static final class Hung extends BlockEntity {
        /** On a screen: when it was last struck. */
        public long struck = Long.MIN_VALUE / 2;

        public Hung(BlockPos pos, BlockState state) {
            super(FightMobs.RINGING_SHARD_ENTITY.get(), pos, state);
        }

        @Override
        public boolean triggerEvent(int what, int with) {
            if (what != 1) return false;
            if (level != null) struck = level.getGameTime();
            return true;
        }
    }
}
