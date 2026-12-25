package darktorch.king;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Tithe Coffer (abyss-chesed-spec.md 10.3): a chest with its own screen. Put things in, read their worth, take them
 * out again; nothing happens until you press Offer. It faces the gate of its hall. While it stands, its palace works.
 */
public final class TitheCofferBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    /** The King's tenth is due: it blazes in the gold of his crown until somebody pays. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    TitheCofferBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
        return new Coffer(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer p) || !(level.getBlockEntity(pos) instanceof Coffer c)) return InteractionResult.PASS;
        // In a fight it is used to pay the tenth, never opened.
        if (KingFight.at((ServerLevel) level, pos) != null) {
            KingFight.payStart(p, pos);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (c.dead) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.king.dead"));
            return InteractionResult.SUCCESS_SERVER;
        }
        BlockPos at = pos.immutable();
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new CofferMenu(id, inv, at), Component.translatable("container.darktorch.tithe_coffer")));
        return InteractionResult.SUCCESS_SERVER;
    }

    /** What a Coffer keeps: who has offered there and when, and whether its palace is dead. */
    public static final class Coffer extends BlockEntity {
        private static final Codec<Map<UUID, Long>> OFFERS = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG);
        /** When each player last offered here, in real milliseconds. */
        final Map<UUID, Long> offered = new HashMap<>();
        /** Dead for good: no offerings, no King. */
        public boolean dead;
        /** Its throne was broken: it dies when the fight ends. */
        boolean doomed;
        /** He has fought here before: he comes quicker the next time. */
        boolean fought;

        public Coffer(BlockPos pos, BlockState state) {
            super(King.COFFER_ENTITY.get(), pos, state);
        }

        void die() {
            dead = true;
            setChanged();
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.store("offered", OFFERS, Map.copyOf(offered));
            out.putBoolean("dead", dead);
            out.putBoolean("doomed", doomed);
            out.putBoolean("fought", fought);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            offered.clear();
            in.read("offered", OFFERS).ifPresent(offered::putAll);
            dead = in.getBooleanOr("dead", false);
            doomed = in.getBooleanOr("doomed", false);
            fought = in.getBooleanOr("fought", false);
        }
    }
}
