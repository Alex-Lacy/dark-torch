package darktorch.abyss;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The little brass plate by every door in Hod. It hangs on the wall behind it and faces the room. */
public class ShelfmarkBlock extends HorizontalDirectionalBlock {
    private static final Map<Direction, VoxelShape> SHAPE = Map.of(
            Direction.NORTH, Block.box(2, 4, 15, 14, 12, 16), Direction.SOUTH, Block.box(2, 4, 0, 14, 12, 1),
            Direction.WEST, Block.box(15, 4, 2, 16, 12, 14), Direction.EAST, Block.box(0, 4, 2, 1, 12, 14));

    public ShelfmarkBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        BlockState state = defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction face = state.getValue(FACING);
        BlockPos behind = pos.relative(face.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, face);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos beside, BlockState there, net.minecraft.util.RandomSource random) {
        return side == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : state;
    }

    /** Anyone can make out which stacks these are and how far down, if not the rest. */
    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt(pos.getX(), pos.getZ()) != AbyssMap.HOD) return net.minecraft.world.InteractionResult.PASS;
        AbyssMap map = AbyssLight.map(level);
        int storey = HodMap.storey(pos.getY());
        if (map == null || storey < 0 || storey >= HodMap.STOREYS) return net.minecraft.world.InteractionResult.PASS;
        if (player instanceof net.minecraft.server.level.ServerPlayer p) {
            HodMap.Section section = map.hod.at(HodMap.cell(Slabs.virtualX(pos.getX())), storey, HodMap.cell(Slabs.virtualZ(pos.getZ()))).section;
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.abyss.shelfmark." + section.name().toLowerCase(java.util.Locale.ROOT), storey + 1, HodMap.STOREYS), true);
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }
}
