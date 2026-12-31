package darktorch.garden.fledge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A post with one long arm, for one bird. Its owner, with an empty hand, swings the arm a quarter turn. */
public final class PerchBlock extends LoftBlock {
    public static final EnumProperty<Direction> ARM = EnumProperty.create("arm", Direction.class, Direction.Plane.HORIZONTAL);
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 17, 11);
    /** Where a bird's feet go: how high, and how far along the arm from the block's middle. */
    private static final double TIP_UP = 16.5 / 16, TIP_OUT = 14.75 / 16;

    PerchBlock(Properties properties) {
        super(properties);
    }

    @Override
    EnumProperty<Direction> way() {
        return ARM;
    }

    static Vec3 tip(BlockPos pos, BlockState state) {
        Direction arm = state.getValue(ARM);
        return Vec3.atBottomCenterOf(pos).add(arm.getStepX() * TIP_OUT, TIP_UP, arm.getStepZ() * TIP_OUT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Perch(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && player.isSecondaryUseActive() && owns(level, pos, player)) {
            // Crouching, they call down the one that has been overhead the longest.
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            Lofts lofts = Lofts.of(p.level().getServer());
            Bird up = Lofts.longestUp(lofts.loft(p.getUUID()));
            // Not from one with a bird on it.
            Vec3 tip = tip(pos, state);
            if (up == null || Lofts.bodies(p.getUUID()).stream().anyMatch(b -> b.position().distanceTo(tip) < 0.3)) return InteractionResult.PASS;
            lofts.callDown(p, up.id, pos);
            return InteractionResult.SUCCESS;
        }
        if (!player.getMainHandItem().isEmpty() || !owns(level, pos, player)) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) {
            level.setBlock(pos, state.setValue(ARM, state.getValue(ARM).getClockWise()), Block.UPDATE_ALL);
            Sounds.creak(level, Vec3.atCenterOf(pos));
            Lofts.of(p.level().getServer()).reconcile(p);
        }
        return InteractionResult.SUCCESS;
    }
}
