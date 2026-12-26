package darktorch.court;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The ring on top of the chopping block in the Executioner's block scene, with its four links. They're pulled taut one after another, and only
 * a taut link can be broken: always the first that's still whole, so that one missed isn't the end of whoever's held. Each has 15 health in the
 * first scene and 20 in the second.
 */
public class Shackles extends Entity {
    public static final int LINKS = 4;
    private static final EntityDataAccessor<Integer> DATA_TAUT = SynchedEntityData.defineId(Shackles.class, EntityDataSerializers.INT);
    /** One bit for each broken link. */
    private static final EntityDataAccessor<Integer> DATA_BROKEN = SynchedEntityData.defineId(Shackles.class, EntityDataSerializers.INT);

    private final float[] health = new float[LINKS];

    public Shackles(EntityType<? extends Shackles> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void links(float each) {
        java.util.Arrays.fill(health, each);
        entityData.set(DATA_BROKEN, 0);
        entityData.set(DATA_TAUT, 0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TAUT, -1);
        builder.define(DATA_BROKEN, 0);
    }

    /** Which link can be broken now: 0 to 3, or -1 for none. */
    public int taut() {
        for (int k = 0; k <= entityData.get(DATA_TAUT); k++) if (!broken(k)) return k;
        return -1;
    }

    /** From now on that one can be, and every one before it. */
    public void taut(int k) { entityData.set(DATA_TAUT, k); }
    public boolean broken(int k) { return (entityData.get(DATA_BROKEN) & 1 << k) != 0; }
    public boolean allBroken() { return entityData.get(DATA_BROKEN) == (1 << LINKS) - 1; }
    public float health(int k) { return health[k]; }

    @Override
    public boolean isPickable() { return true; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int k = taut();
        if (!(source.getEntity() instanceof Player) || k < 0) {
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 0.8f, 0.6f);
            return false;
        }
        health[k] -= amount;
        level.playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.2f, 1.0f);
        if (health[k] <= 0) {
            entityData.set(DATA_BROKEN, entityData.get(DATA_BROKEN) | 1 << k);
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.6f, 1.4f);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.3, getZ(), 12, 0.2, 0.2, 0.2, 0.2);
        }
        return true;
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
}
