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

    /** It pinches whoever walks on it without taking care. */
    @Override
    public void stepOn(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.Entity on) {
        if (level instanceof ServerLevel s && on instanceof net.minecraft.world.entity.player.Player p && !p.isSteppingCarefully() && Yesod.here(level, pos) && p.hurtServer(s, level.damageSources().cactus(), 1))
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.TURTLE_EGG_CRACK, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.6f);
        super.stepOn(level, pos, state, on);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        YesodMobs.Crab.broken(level, pos, player);
    }
}
