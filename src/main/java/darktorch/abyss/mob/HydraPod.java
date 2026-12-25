package darktorch.abyss.mob;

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
import org.jspecify.annotations.Nullable;

/** The part of a {@link HydraHead} at the far end of its neck. It's only there to be hit. */
public class HydraPod extends Entity {
    private static final EntityDataAccessor<Integer> ON = SynchedEntityData.defineId(HydraPod.class, EntityDataSerializers.INT);

    public HydraPod(EntityType<? extends HydraPod> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void on(HydraHead of) {
        entityData.set(ON, of.getId());
        setPos(of.position().add(of.head(0)));
    }

    public @Nullable HydraHead head() {
        return level().getEntity(entityData.get(ON)) instanceof HydraHead h ? h : null;
    }

    @Override
    public void tick() {
        super.tick();
        HydraHead h = head();
        if (h != null) setPos(h.position().add(h.head(0)).add(0, -0.5, 0));
        else if (!level().isClientSide()) discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        HydraHead h = head();
        return h != null && h.hurtServer(level, source, damage);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(ON, -1); }
    @Override public boolean isPickable() { return true; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
