package darktorch.companion;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A small clay pot with its lid still on, and something inside it. Pick it up, or break it off its spot: it's the same relic. */
public final class VesselBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 12, 12);

    public VesselBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, pos, moved);
        Knocking.emptied(level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        level.removeBlock(pos, false);
        level.playSound(null, pos, Companion.sound(Companion.Voice.CURIOUS), SoundSource.NEUTRAL, 0.8f, 1f);
        ItemStack relic = new ItemStack(Companion.ITEM.get());
        if (player.getMainHandItem().isEmpty()) player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, relic);
        else if (!player.addItem(relic)) player.drop(relic, false, net.minecraft.util.Prediction.SERVER_ONLY);
        return InteractionResult.SUCCESS_SERVER;
    }
}
