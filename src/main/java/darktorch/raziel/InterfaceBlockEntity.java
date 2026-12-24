package darktorch.raziel;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The machine as something to type into while no Book is in it. With one seated, the Book is what hears you. */
public class InterfaceBlockEntity extends Desk {
    public InterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(Raziel.INTERFACE_TYPE.get(), pos, state);
    }

    @Override
    public boolean speaksAs(Mode mode) {
        BlockState s = getBlockState();
        return mode == Mode.MACHINE && s.getBlock() instanceof InterfacePartBlock && s.getValue(InterfacePartBlock.SPOT) == InterfacePartBlock.DESK && !s.getValue(InterfacePartBlock.SEATED);
    }

    void open(ServerPlayer p) {
        Keeper k = Keeper.current();
        if (k == null) return;
        level.playSound(null, worldPosition, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 1f, 0.7f);
        open(p, k, Mode.MACHINE);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, InterfaceBlockEntity b) {
        b.listening(level, id -> {});
    }
}
