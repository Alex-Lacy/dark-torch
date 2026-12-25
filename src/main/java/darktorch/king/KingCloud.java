package darktorch.king;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * One of the King's clouds, gone out from him: strung across the hall for the Reckoning, or turned to gold and pouring
 * oil for the Anointing. Only a picture: the bolts and the oil are his own doing ({@link KingOfTithes}).
 */
public final class KingCloud extends Entity {
    /** How long it takes to drift from where it was to where it hangs. */
    public static final int DRIFT = 18;
    private static final EntityDataAccessor<Boolean> DATA_GOLD = SynchedEntityData.defineId(KingCloud.class, EntityDataSerializers.BOOLEAN);
    /** Ticks it lasts in all. */
    private static final EntityDataAccessor<Integer> DATA_LIFE = SynchedEntityData.defineId(KingCloud.class, EntityDataSerializers.INT);
    /** Where it came from, as sixteenths of a block from where it hangs. */
    private static final EntityDataAccessor<net.minecraft.core.BlockPos> DATA_FROM = SynchedEntityData.defineId(KingCloud.class, EntityDataSerializers.BLOCK_POS);

    public KingCloud(EntityType<? extends KingCloud> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static void send(ServerLevel level, Vec3 from, Vec3 to, int life, boolean gold) {
        KingCloud c = new KingCloud(King.CLOUD.get(), level);
        c.setPos(to);
        Vec3 off = from.subtract(to).scale(16);
        c.entityData.set(DATA_FROM, net.minecraft.core.BlockPos.containing(off));
        c.entityData.set(DATA_LIFE, life);
        c.entityData.set(DATA_GOLD, gold);
        level.addFreshEntity(c);
    }

    public boolean gold() { return entityData.get(DATA_GOLD); }
    public int life() { return entityData.get(DATA_LIFE); }
    public Vec3 from() { return Vec3.atLowerCornerOf(entityData.get(DATA_FROM)).scale(1 / 16.0); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= life()) discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_GOLD, false);
        builder.define(DATA_LIFE, 40);
        builder.define(DATA_FROM, net.minecraft.core.BlockPos.ZERO);
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
}
