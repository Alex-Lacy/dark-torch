package darktorch.garden.fledge;

import java.util.List;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** An owner's birds that fly over the loft, as one thing in the world, high up: who they are is on record in {@link Lofts}, and where each flies is worked out on each screen. Never saved. */
public final class FledgeFlock extends Entity {
    /** One that is drawn as the stray, among packed {@link Marks}. */
    private static final long STRAY = -1;
    private static final EntityDataAccessor<List<Long>> BIRDS = SynchedEntityData.defineId(FledgeFlock.class, Fledge.LOOKS.get());

    @Nullable UUID owner;

    public FledgeFlock(EntityType<? extends FledgeFlock> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Those of an owner's birds that are overhead, as many as are drawn. */
    static List<Long> looks(Loft loft) {
        return loft.birds.stream().filter(b -> b.where == Where.WHEEL && b.stage == Stage.FLIER).limit(Numbers.FLOCK_DRAWN).map(b -> b.stray ? STRAY : b.marks.packed()).toList();
    }

    void show(List<Long> birds) {
        entityData.set(BIRDS, birds);
    }

    public int size() {
        return entityData.get(BIRDS).size();
    }

    public boolean stray(int i) {
        return entityData.get(BIRDS).get(i) == STRAY;
    }

    public Marks marks(int i) {
        return stray(i) ? Marks.PLAIN : Marks.unpacked(entityData.get(BIRDS).get(i));
    }

    /** Blocks above home's floor, lowest and highest. */
    public static int low() {
        return Numbers.FLOCK_LOW;
    }

    public static int high() {
        return Numbers.FLOCK_HIGH;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BIRDS, List.of());
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && owner == null) discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < SEEN_FROM * SEEN_FROM;
    }

    private static final double SEEN_FROM = 160;

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}
}
