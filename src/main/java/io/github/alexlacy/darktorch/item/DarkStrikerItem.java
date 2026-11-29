package io.github.alexlacy.darktorch.item;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Flint and steel with a darkness core for a flint: strikes dark (or abyssal) fire, on a block's top or its side. */
public class DarkStrikerItem extends Item {
    private final Supplier<? extends Block> fire;

    public DarkStrikerItem(Supplier<? extends Block> fire, Properties properties) {
        super(properties);
        this.fire = fire;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        // Fire clings to whatever it was struck against, the side of a block as well as its top.
        BlockState flame = fire.get() instanceof io.github.alexlacy.darktorch.block.DarkFireBlock dark ? dark.placement(level, pos) : fire.get().defaultBlockState();
        if (player != null && !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())) return InteractionResult.FAIL;
        if (!level.getBlockState(pos).canBeReplaced() || !level.getBlockState(pos).getFluidState().isEmpty() || !flame.canSurvive(level, pos))
            return InteractionResult.FAIL;
        level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 0.55f + level.getRandom().nextFloat() * 0.2f);
        level.setBlock(pos, flame, 11);
        level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
        if (player != null) context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
        return InteractionResult.SUCCESS;
    }
}
