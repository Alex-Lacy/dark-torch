package darktorch.relic;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Ariadne's Thread: tied off at a block, it leads back there from anywhere on the same floor. Its key ties it where you stand. */
public final class ThreadItem extends RelicItem implements RelicItem.Power {
    ThreadItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) tie(p, context.getItemInHand(), context.getClickedPos().relative(context.getClickedFace()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean power(ServerPlayer player, ItemStack stack) {
        // One slip of a finger would lose the way back, so a tied thread is only moved on purpose.
        if (stack.has(Relics.AIM) && !player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_holds"), true);
            return false;
        }
        tie(player, stack, player.blockPosition());
        return true;
    }

    private static void tie(ServerPlayer player, ItemStack stack, BlockPos at) {
        Level level = player.level();
        stack.set(Relics.AIM, new Relics.Aim(level.dimension().identifier(), at.immutable(), Long.MAX_VALUE));
        level.playSound(null, at, SoundEvents.LEAD_TIED, SoundSource.PLAYERS, 1, 1);
        player.sendSystemMessage(Component.translatable("message.darktorch.relic.thread_tied"), true);
    }
}
