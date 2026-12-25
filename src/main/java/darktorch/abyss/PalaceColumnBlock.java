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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * A round column of the King's palaces, a little thicker than a block. Stacked, the lowest is its foot and the highest its head.
 * A broken one stays broken until something is built on it. Placed against the side of a block, it is a fallen piece that lies along that way.
 */
public final class PalaceColumnBlock extends Block {
    public static final EnumProperty<Piece> PIECE = EnumProperty.create("piece", Piece.class);

    public enum Piece implements StringRepresentable {
        BASE, SHAFT, CAPITAL, BROKEN, LYING_X, LYING_Z,
        /** A shaft without a joint at its foot; a foot the flood stood over, and the shaft where it stopped. */
        DRUM, SOAKED_BASE, TIDE;

        /** What it is, however it's painted. */
        Piece plain() {
            return this == DRUM || this == TIDE ? SHAFT : this == SOAKED_BASE ? BASE : this;
        }

        boolean lies() {
            return this == LYING_X || this == LYING_Z;
        }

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
        Direction.Axis along = context.getClickedFace().getAxis();
        return along == Direction.Axis.Y ? joined(defaultBlockState(), context.getLevel(), context.getClickedPos()) : lying(along);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        if (side.getAxis() != Direction.Axis.Y || state.getValue(PIECE).lies()) return state;
        if (state.getValue(PIECE) == Piece.BROKEN && !stands(level, pos.above())) return state;
        return joined(state, level, pos);
    }

    private BlockState joined(BlockState state, BlockGetter level, BlockPos pos) {
        Piece piece = !stands(level, pos.below()) ? Piece.BASE : stands(level, pos.above()) ? Piece.SHAFT : Piece.CAPITAL;
        if (state.getValue(PIECE).plain() == piece) return state;
        return state.setValue(PIECE, piece == Piece.SHAFT && Math.floorMod(pos.getY(), 3) != 0 ? Piece.DRUM : piece);
    }

    private boolean stands(BlockGetter level, BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        return there.is(this) && !there.getValue(PIECE).lies();
    }

    /** A fallen piece that lies along this way. */
    BlockState lying(Direction.Axis along) {
        return defaultBlockState().setValue(PIECE, along == Direction.Axis.X ? Piece.LYING_X : Piece.LYING_Z);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (!state.getValue(PIECE).lies() || rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180) return state;
        return lying(state.getValue(PIECE) == Piece.LYING_X ? Direction.Axis.Z : Direction.Axis.X);
    }
}
