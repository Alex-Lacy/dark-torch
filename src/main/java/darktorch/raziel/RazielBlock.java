package darktorch.raziel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Book of Raziel where it stands: a sapphire tablet in a stone foot, with an eye in two crossed rings floating over
 * it. Two blocks tall; the lower half holds the block entity and draws all of it. By itself it won't speak: it needs the machine (see {@link InterfacePartBlock}).
 */
public class RazielBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    /** In its place in the machine. */
    public static final BooleanProperty SEATED = InterfacePartBlock.SEATED;

    private static final VoxelShape FOOT = Block.box(1, 0, 1, 15, 3, 15), EYE = Block.box(4, 4, 4, 12, 16, 12);
    private static final VoxelShape LOWER_Z = Shapes.or(FOOT, Block.box(3, 3, 6, 13, 16, 10)), LOWER_X = Shapes.or(FOOT, Block.box(6, 3, 3, 10, 16, 13));
    private static final VoxelShape UPPER_Z = Shapes.or(EYE, Block.box(3, 0, 6, 13, 4, 10)), UPPER_X = Shapes.or(EYE, Block.box(6, 0, 3, 10, 4, 13));

    public RazielBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(SEATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, SEATED);
    }

    private static boolean lower(BlockState s) {
        return s.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    static BlockPos foot(BlockState s, BlockPos pos) {
        return lower(s) ? pos : pos.below();
    }

    static boolean seated(BlockState s) {
        return s.getBlock() instanceof RazielBlock && s.getValue(SEATED);
    }

    /** A Book already standing where a machine has just been made round it. */
    static void seat(Level level, BlockPos foot, Direction facing) {
        BlockState s = level.getBlockState(foot).setValue(FACING, facing).setValue(SEATED, true);
        level.setBlock(foot, s, UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
        level.setBlock(foot.above(), s.setValue(HALF, DoubleBlockHalf.UPPER), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean z = s.getValue(FACING).getAxis() == Direction.Axis.Z;
        return lower(s) ? z ? LOWER_Z : LOWER_X : z ? UPPER_Z : UPPER_X;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockPos pos = c.getClickedPos();
        Level level = c.getLevel();
        if (pos.getY() >= level.getMaxY() || !level.getBlockState(pos.above()).canBeReplaced(c)) return null;
        Direction machine = InterfacePartBlock.socketAt(level, pos);
        return defaultBlockState().setValue(FACING, machine != null ? machine : c.getHorizontalDirection().getOpposite()).setValue(SEATED, machine != null);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    /** Either half goes with the other, and a seated Book with its machine. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction to, BlockPos neighbourPos,
                                     BlockState neighbour, RandomSource random) {
        if (to == Direction.DOWN && lower(state) && seated(state) && InterfacePartBlock.socketAt(level, pos) != state.getValue(FACING)) return Blocks.AIR.defaultBlockState();
        if (to != (lower(state) ? Direction.UP : Direction.DOWN)) return super.updateShape(state, level, ticks, pos, to, neighbourPos, neighbour, random);
        return neighbour.is(this) && lower(neighbour) != lower(state) ? state.setValue(FACING, neighbour.getValue(FACING)) : Blocks.AIR.defaultBlockState();
    }

    /** Only the lower half has loot, so breaking the upper one with the wrong tool (or in creative) must take the lower away first, as doors do. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !lower(state) && (player.preventsBlockDrops() || !player.hasCorrectToolForDrops(state, level, pos))) {
            BlockState below = level.getBlockState(pos.below());
            if (below.is(this) && lower(below)) {
                level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, pos.below(), Block.getId(below));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return lower(state) ? new RazielBlockEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? createTickerHelper(type, Raziel.TYPE.get(), RazielBlockEntity::clientTick) : createTickerHelper(type, Raziel.TYPE.get(), RazielBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer p && level.getBlockEntity(foot(state, pos)) instanceof RazielBlockEntity book) book.use(p);
        return InteractionResult.SUCCESS;
    }
}
