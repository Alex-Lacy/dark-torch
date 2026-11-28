package io.github.alexlacy.darktorch.block;

import net.minecraft.world.level.block.Block;

/** A dark block: it absorbs exactly the light its vanilla twin, in the same state, gives out. */
public interface DarkSource {
    Block twin();
}
