package io.github.alexlacy.darktorch.block;

import net.minecraft.world.level.block.Block;

/** A dark block: it absorbs exactly the light its vanilla twin, in the same state, gives out. */
public interface DarkSource {
    Block twin();

    /** How much this state drinks, given what its twin gives out in the same state (override to differ). */
    default int absorption(net.minecraft.world.level.block.state.BlockState state, int twinEmission) {
        return twinEmission;
    }
}
