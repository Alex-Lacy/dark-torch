package darktorch.abyss.mob;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** An arrow of Tiferet's: the archers' porcelain one, which may trail a cord, or the great one from a stone angel's bow. Nobody can pick it up. */
public class AbyssArrow extends AbstractArrow {
    private static final EntityDataAccessor<Boolean> DATA_CORDED = SynchedEntityData.defineId(AbyssArrow.class, EntityDataSerializers.BOOLEAN);

    public AbyssArrow(EntityType<? extends AbyssArrow> type, Level level) {
        super(type, level);
        pickup = Pickup.DISALLOWED;
    }

    AbyssArrow(EntityType<? extends AbyssArrow> type, Level level, LivingEntity by) {
        super(type, by, level, new ItemStack(Items.ARROW), null);
        pickup = Pickup.DISALLOWED;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CORDED, false);
    }

    /** Whether it has a cord on it that drags whoever it hits. */
    public boolean corded() { return entityData.get(DATA_CORDED); }
    void cord() { entityData.set(DATA_CORDED, true); }

    /** Whether it stands in something, and is still. */
    public boolean stuck() { return isInGround(); }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}
