package darktorch.king;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The rod rack beside a throne hall's gate (chesed-boss-king-of-tithes.md section 5): lightning rods standing in stone.
 * Use it to take one. Nothing says what they are for. SHOWN is how many it shows, up to six.
 */
public final class RodRackBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty SHOWN = IntegerProperty.create("rods", 0, 6);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    RodRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHOWN, 6));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHOWN);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Rack(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer p) || !(level.getBlockEntity(pos) instanceof Rack r) || r.rods <= 0) return InteractionResult.PASS;
        r.set(r.rods - 1);
        ItemStack rod = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lightning_rod")));
        if (!p.getInventory().add(rod)) p.drop(rod, false, net.minecraft.util.Prediction.SERVER_ONLY);
        level.playSound(null, pos, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1f, 1.2f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** How many rods a rack holds. */
    public static final class Rack extends BlockEntity {
        public int rods = 6;

        public Rack(BlockPos pos, BlockState state) {
            super(King.RACK_ENTITY.get(), pos, state);
        }

        /** Fills or empties it, and shows up to six. */
        public void set(int n) {
            rods = Math.max(0, n);
            setChanged();
            if (level != null) {
                BlockState b = level.getBlockState(worldPosition);
                if (b.is(King.RACK.get()) && b.getValue(SHOWN) != Math.min(6, rods)) level.setBlock(worldPosition, b.setValue(SHOWN, Math.min(6, rods)), Block.UPDATE_ALL);
            }
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.putInt("rods", rods);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            rods = in.getIntOr("rods", 6);
        }
    }
}
