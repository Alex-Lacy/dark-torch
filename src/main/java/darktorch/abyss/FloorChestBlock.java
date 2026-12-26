package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A chest in the wood of its floor. It is the game's own in everything but its look, and two of the same wood make a pair. */
public class FloorChestBlock extends ChestBlock {
    public FloorChestBlock(Properties properties) {
        super(AbyssBlocks.FLOOR_CHEST_ENTITY::get, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    /** Whether this is a plain wooden chest, the game's or a floor's. */
    public static boolean is(BlockState state) {
        return state.is(Blocks.CHEST) || state.getBlock() instanceof FloorChestBlock;
    }

    public static class Entity extends ChestBlockEntity {
        public Entity(BlockPos pos, BlockState state) {
            super(AbyssBlocks.FLOOR_CHEST_ENTITY.get(), pos, state);
        }
    }
}
