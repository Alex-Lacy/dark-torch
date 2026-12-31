package darktorch.garden.fledge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** A perch's record, which is only whose it is. */
public final class Perch extends Owned {
    public Perch(BlockPos pos, BlockState state) {
        super(Fledge.PERCH_ENTITY.get(), pos, state);
    }
}
