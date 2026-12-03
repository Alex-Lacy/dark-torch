package io.github.alexlacy.darktorch.entity;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/** The rarer kind: abyssal wool, and an abyssal core of blackness round it. Breeds only with abyssal sheep. */
public class AbyssalSheep extends DarkSheep {
    public AbyssalSheep(EntityType<? extends Sheep> type, Level level) {
        super(type, level);
    }

    @Override
    protected EntityType<? extends DarkCreeper> creeper() {
        return io.github.alexlacy.darktorch.ModEntities.ABYSSAL_CREEPER.get();
    }

    @Override
    protected ItemLike wool() {
        return ModBlocks.ABYSSAL_WOOL.get();
    }
}
