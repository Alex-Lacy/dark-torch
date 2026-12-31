package darktorch.garden.yard;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Wet sand that children have patted up. You can walk through it, a tap flattens it, and there's nothing in it. {@link Castles} keeps it. */
public final class Castle extends Entity {
    /** Ticks it's going down for. */
    static final int GOES = 14;
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(Castle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TONE = SynchedEntityData.defineId(Castle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RED = SynchedEntityData.defineId(Castle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLAT = SynchedEntityData.defineId(Castle.class, EntityDataSerializers.BOOLEAN);
    private int went, since;

    public Castle(EntityType<? extends Castle> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Castle put(ServerLevel level, Vec3 at, int size, int tone, boolean red) {
        Castle c = new Castle(YardToys.CASTLE.get(), level);
        c.snapTo(at.x, at.y, at.z, Math.floorMod((int) (at.x * 31 + at.z * 17), 4) * 90, 0);
        c.entityData.set(RED, red);
        c.is(size, tone);
        level.addFreshEntity(c);
        return c;
    }

    void is(int size, int tone) {
        entityData.set(SIZE, size);
        entityData.set(TONE, tone);
    }

    /** From 1, a heap, to 3, which has a flag on it. */
    public int size() {
        return entityData.get(SIZE);
    }

    /** From 0 to 6: the smock-band of whoever finished it. */
    public int tone() {
        return entityData.get(TONE);
    }

    public boolean red() {
        return entityData.get(RED);
    }

    public boolean flat() {
        return entityData.get(FLAT);
    }

    /** Ticks since it was last another size, or went flat. */
    public int since() {
        return tickCount - since;
    }

    void goes() {
        entityData.set(FLAT, true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key) || FLAT.equals(key)) since = tickCount;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && flat() && ++went > GOES) discard();
    }

    @Override
    public boolean isPickable() {
        return !flat();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 where) {
        if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (level() instanceof ServerLevel level) Castles.flattens(level, this, null);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean skipAttackInteraction(Entity by) {
        if (level() instanceof ServerLevel level && by instanceof Player) Castles.flattens(level, this, null);
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 1);
        builder.define(TONE, 3);
        builder.define(RED, false);
        builder.define(FLAT, false);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}
}
