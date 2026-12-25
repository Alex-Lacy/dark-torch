package darktorch.king;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The stone of the King's throne. Which piece of it a block is only changes how it looks: placed by hand it is the plain stone. */
public final class ThroneMarbleBlock extends Block {
    public static final EnumProperty<Piece> PIECE = EnumProperty.create("piece", Piece.class);

    public enum Piece implements StringRepresentable {
        PLAIN, GILDED, CROWNED, STORM, BOLT, PILLAR, CAPITAL, POINT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    ThroneMarbleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PIECE, Piece.PLAIN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PIECE);
    }

    /** The storm carved in it isn't only carved. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Piece piece = state.getValue(PIECE);
        if (piece != Piece.STORM && piece != Piece.BOLT || random.nextInt(4) != 0) return;
        Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (!level.getBlockState(pos.relative(d)).isAir()) return;
        double along = random.nextDouble() - 0.5;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + (d.getStepX() == 0 ? along : d.getStepX() * 0.55), pos.getY() + random.nextDouble(), pos.getZ() + 0.5 + (d.getStepZ() == 0 ? along : d.getStepZ() * 0.55), 0, 0.02, 0);
    }
}
