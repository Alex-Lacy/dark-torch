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

    /** Distance at which its fuse starts (vanilla: 3 blocks). It stops beyond 7, as vanilla's does. */
    public double fuseStart() {
        return 3.3;
    }

    public static final double FUSE_STOP = 7.0;

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Vanilla's swell goal sits at priority 2; ours replaces it there with the longer fuse start.
        goalSelector.removeAllGoals(g -> g instanceof net.minecraft.world.entity.ai.goal.SwellGoal);
        fuse = new FuseGoal(this, fuseStart(), FUSE_STOP);
        goalSelector.addGoal(2, fuse);
    }

    /** Set in registerGoals, which runs inside the constructor (so no initializer here, or it would be wiped). */
    private FuseGoal fuse;

    public FuseGoal fuseGoal() {
        return fuse;
    }

    /** The fire its blast leaves behind. */
    public Block fire() {
        return ModBlocks.DARK_FIRE.get();
    }
}
