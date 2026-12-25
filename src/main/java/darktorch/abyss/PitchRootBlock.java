package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** What the Tree is in Malkuth: root, black and wet with pitch. It's climbed like veilbark and never mined, and a stick dipped in it is a torch. */
public class PitchRootBlock extends RotatedPillarBlock {
    public PitchRootBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!held.is(Items.STICK)) return super.useItemOn(held, state, level, pos, player, hand, hit);
        if (!level.isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.TORCH)));
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.8f, 0.7f);
        }
        return InteractionResult.SUCCESS;
    }
}
