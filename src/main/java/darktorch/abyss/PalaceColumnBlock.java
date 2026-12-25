package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * A round column of the King's palaces, a little thicker than a block. Stacked, the lowest is its foot and the highest its head.
 * A broken one stays broken until something is built on it.
 */
public final class PalaceColumnBlock extends Block {
    public static final EnumProperty<Piece> PIECE = EnumProperty.create("piece", Piece.class);

    public enum Piece implements StringRepresentable {
        BASE, SHAFT, CAPITAL, BROKEN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    PalaceColumnBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PIECE, Piece.BASE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PIECE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return joined(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        if (side.getAxis() != Direction.Axis.Y) return state;
        if (state.getValue(PIECE) == Piece.BROKEN && !level.getBlockState(pos.above()).is(this)) return state;
        return joined(state, level, pos);
    }

    private BlockState joined(BlockState state, BlockGetter level, BlockPos pos) {
        return state.setValue(PIECE, !level.getBlockState(pos.below()).is(this) ? Piece.BASE : level.getBlockState(pos.above()).is(this) ? Piece.SHAFT : Piece.CAPITAL);
    }
}
