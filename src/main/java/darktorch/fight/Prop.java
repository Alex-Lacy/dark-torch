package darktorch.fight;

import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Something in a boss's fight that can be used or struck: a bellows, a bar on an anvil, a spear in the floor. What comes of it is the boss's business. */
public class Prop extends Entity {
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.INT), TIED = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.INT), OWNER = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> WIDE = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.FLOAT), HIGH = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.FLOAT);
    private @Nullable Fight<?> owner;
    private @Nullable UUID holder;
    private int held, last;
    private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
    private int flies = -1;
    int flown;
    private double arc;
    /** The boss's own notes on it. */
    public int count, until;
    /** On a screen: when its state last changed. */
    public int since;

    public Prop(EntityType<? extends Prop> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static Prop put(ServerLevel level, Fight<?> owner, String kind, Vec3 at, float yaw, double wide, double high) {
        Prop p = new Prop(FightMobs.PROP.get(), level);
        p.belongs(owner, kind, wide, high);
        p.snapTo(at.x, at.y, at.z, yaw, 0);
        p.refreshDimensions();
        level.addFreshEntity(p);
        return p;
    }

    void belongs(Fight<?> owner, String kind, double wide, double high) {
        this.owner = owner;
        entityData.set(KIND, kind);
        entityData.set(OWNER, owner.getId());
        entityData.set(WIDE, (float) wide);
        entityData.set(HIGH, (float) high);
    }

    /** Another size. Something no bigger than this can be neither struck nor used: see {@link #isPickable}. */
    static final double NOTHING = 0.1;

    void sized(double wide, double high) {
        if (entityData.get(WIDE) == (float) wide && entityData.get(HIGH) == (float) high) return;
        entityData.set(WIDE, (float) wide);
        entityData.set(HIGH, (float) high);
        refreshDimensions();
    }

    void kind(String to) {
        entityData.set(KIND, to);
    }

    public String kind() {
        return entityData.get(KIND);
    }

    public int state() {
        return entityData.get(STATE) & 0xFFFF;
    }

    public Prop state(int to) {
        entityData.set(STATE, entityData.get(STATE) & ~0xFFFF | to);
        return this;
    }

    /** Of two that are the same, this one's on the left (1) or on the right (-1). */
    public int side() {
        return (entityData.get(STATE) & 0x10000) != 0 ? -1 : 1;
    }

    Prop side(int to) {
        entityData.set(STATE, to < 0 ? entityData.get(STATE) | 0x10000 : entityData.get(STATE) & 0xFFFF);
        return this;
    }

    /** Whose it is, on either side. */
    public @Nullable Fight<?> owner() {
        return owner != null ? owner : level().getEntity(entityData.get(OWNER)) instanceof Fight<?> f ? f : null;
    }

    /** What the other end of it is fast to: a chain is drawn from it to there. */
    void ties(@Nullable Entity to) {
        entityData.set(TIED, to == null ? -1 : to.getId());
    }

    public @Nullable Entity tied() {
        return entityData.get(TIED) < 0 ? null : level().getEntity(entityData.get(TIED));
    }

    /** Sends it somewhere through the air, over so many ticks, rising so far on the way. */
    void fly(Vec3 to, int ticks, double arc) {
        from = position();
        this.to = to;
        flies = Math.max(1, ticks);
        flown = 0;
        this.arc = arc;
    }

    boolean flying() {
        return flies > 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, "").define(STATE, 0).define(OWNER, -1).define(TIED, -1).define(WIDE, 1f).define(HIGH, 1f);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (WIDE.equals(key) || HIGH.equals(key)) refreshDimensions();
        // A ghost is as old as it is, whatever changes about it.
        if (STATE.equals(key) && !kind().equals("ghost")) since = tickCount;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(entityData.get(WIDE), entityData.get(HIGH));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (owner == null || owner.isRemoved()) {
            discard();
            return;
        }
        if (flies > 0) {
            flown++;
            double t = flown / (double) flies;
            Vec3 at = from.lerp(to, t).add(0, Math.sin(Math.PI * t) * arc, 0);
            setPos(at);
            if (flown >= flies) {
                flies = -1;
                owner.lands(level, this);
            }
        }
        if (holder != null && tickCount - last > 6) {
            holder = null;
            held = 0;
        }
    }

    /** Holding the button asks again every fourth tick, so what a boss hears is how many ticks somebody has been at it. */
    @Override
    public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!(p instanceof ServerPlayer s)) return InteractionResult.SUCCESS;
        if (owner == null) return InteractionResult.PASS;
        if (!p.getUUID().equals(holder)) {
            holder = p.getUUID();
            held = 0;
        } else held += Math.max(1, tickCount - last);
        last = tickCount;
        if (owner.used((ServerLevel) level(), this, s, held)) {
            held = 0;
            holder = null;
        }
        return InteractionResult.SUCCESS;
    }

    /** Seen from anywhere in the fight, however thin it is. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160 * 160;
    }

    /** Whether whoever's at this screen is falling hard: only they can find what's there to be struck in a fall. Set by the client. */
    public static java.util.function.BooleanSupplier dives = () -> false;

    @Override
    public boolean isPickable() {
        // The smallest are only there to be seen.
        return !isRemoved() && getBbWidth() > 0.11f && (!kind().equals("target") || level().isClientSide() && dives.getAsBoolean());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return owner != null && owner.struck(level, this, source, damage);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}
}
