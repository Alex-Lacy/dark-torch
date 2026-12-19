package darktorch.entity;

import darktorch.ModBlocks;
import darktorch.mixin.CreeperAccessor;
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

    /** Set on creepers a dark or abyssal sheep spawned, so pens can be counted apart from natural spawns. Saved. */
    private boolean fromSheep;

    public boolean fromSheep() {
        return fromSheep;
    }

    public void setFromSheep(boolean fromSheep) {
        this.fromSheep = fromSheep;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (fromSheep) out.putBoolean("DarktorchFromSheep", true);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        fromSheep = in.getBooleanOr("DarktorchFromSheep", false);
    }

    /** The fire its blast leaves behind. */
    public Block fire() {
        return ModBlocks.DARK_FIRE.get();
    }
}
