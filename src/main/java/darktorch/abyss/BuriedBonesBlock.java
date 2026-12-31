package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Someone, in the earth under a headstone. Breaking them out is robbing a grave, and some graveyards mind (see {@link Graves}). */
public class BuriedBonesBlock extends Block {
    /** From a graveyard with no stones, where they were buried with more. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty RICH = net.minecraft.world.level.block.state.properties.BooleanProperty.create("rich");

    public BuriedBonesBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RICH, false));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RICH);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        if (level.dimension() == Abyss.LEVEL) Graves.robbed(level, pos);
    }
}
