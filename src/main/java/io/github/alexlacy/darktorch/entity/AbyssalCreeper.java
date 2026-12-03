package io.github.alexlacy.darktorch.entity;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** As quick as a dark creeper, a bigger blast, and abyssal fire after it. */
public class AbyssalCreeper extends DarkCreeper {
    public AbyssalCreeper(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
    }

    @Override
    public double fuseStart() {
        return 3.8;
    }

    @Override
    protected int radius() {
        return 5;
    }

    @Override
    public Block fire() {
        return ModBlocks.ABYSSAL_FIRE.get();
    }
}
