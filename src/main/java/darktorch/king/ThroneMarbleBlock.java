package darktorch.king;

import net.minecraft.util.StringRepresentable;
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
}
