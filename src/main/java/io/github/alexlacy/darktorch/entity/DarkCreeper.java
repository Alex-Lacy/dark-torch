package io.github.alexlacy.darktorch.entity;

import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.mixin.CreeperAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** A quicker creeper wrapped in shadow, whose blast leaves dark fire burning in the crater. */
public class DarkCreeper extends Creeper {
    public DarkCreeper(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
        ((CreeperAccessor) this).darktorch$setExplosionRadius(radius());
    }

    protected int radius() {
        return 3;
    }

    /** The fire its blast leaves behind. */
    public Block fire() {
        return ModBlocks.DARK_FIRE.get();
    }
}
