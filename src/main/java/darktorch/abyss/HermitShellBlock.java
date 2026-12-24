package darktorch.abyss;

import darktorch.abyss.mob.YesodMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A hermit crab with its legs in: a stone, solid at any phase. See {@link YesodMobs.Crab}. */
public class HermitShellBlock extends Block {
    public HermitShellBlock(BlockBehaviour.Properties p) {
        super(p);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        YesodMobs.Crab.broken(level, pos, player);
    }
}
