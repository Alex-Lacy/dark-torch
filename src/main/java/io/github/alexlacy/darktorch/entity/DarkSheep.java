package io.github.alexlacy.darktorch.entity;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * A sheep of its own kind: black wool that sheds dark wool, a pool of shadow round it like a walking
 * dark torch, and it breeds only with its own kind (Animal.canMate wants the same class), so dark wool
 * stays scarce. Can't be dyed.
 */
public class DarkSheep extends Sheep {
    public DarkSheep(EntityType<? extends Sheep> type, Level level) {
        super(type, level);
    }

    protected ItemLike wool() {
        return ModBlocks.DARK_WOOL.get();
    }

    @Override
    public DyeColor getColor() {
        return DyeColor.BLACK;
    }

    @Override
    public void setColor(DyeColor color) {
        super.setColor(DyeColor.BLACK);
    }

    @Override
    public Sheep getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return (Sheep) getType().create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public void shear(ServerLevel level, SoundSource source, ItemStack tool) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0f, 0.8f);
        setSheared(true);
        int n = 1 + getRandom().nextInt(3);
        for (int i = 0; i < n; i++) spawnAtLocation(level, new ItemStack(wool()));
    }
}
