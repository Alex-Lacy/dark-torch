package darktorch.court;

import darktorch.abyss.Gevurah;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * The stake the Bailiff drives in at his feet, and the chain from it to his prisoner. The prisoner can't get further from it than the
 * chain, which ratchets 2 shorter every 3 seconds down to 4 (and each point of Wrath they hold takes a block off, down to 4). It is
 * enforced on both sides: here, and on the prisoner's own client, so it holds without jitter.
 *
 * <p>Three ways out: break the stake (30 health), kill the Bailiff, or post bail (hold use on the stake for a second and pay 2 hearts).
 * After any chain ends its prisoner can't be chained again for 5 seconds.
 */
public class Stake extends Entity {
    public static final float HEALTH = 30, LONGEST = 8, SHORTEST = 4, STEP = 2;
    public static final int RATCHET = 60, BAIL_TICKS = 20, FREE_TICKS = 100;
    public static final float BAIL_HEALTH = 4;

    private static final EntityDataAccessor<Integer> DATA_PRISONER = SynchedEntityData.defineId(Stake.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_LENGTH = SynchedEntityData.defineId(Stake.class, EntityDataSerializers.FLOAT);

    /** When each freed prisoner may be chained again (game time). */
    private static final Map<Entity, Long> FREED = new WeakHashMap<>();

    private float health = HEALTH, length = LONGEST;
    private int age;
    private long bailFrom = -1, bailLast = -1;
    @Nullable private Bailiff bailiff;

    public Stake(EntityType<? extends Stake> type, Level level) {
        super(type, level);
    }

    static Stake driven(ServerLevel level, Bailiff by, LivingEntity prisoner) {
        Stake s = new Stake(Court.STAKE.get(), level);
        s.bailiff = by;
        // Where his blow falls, if there is ground and room for it there; otherwise at his feet.
        s.setPos(by.stakeAt());
        BlockPos under = BlockPos.containing(s.getX(), s.getY() - 0.1, s.getZ());
        if (!level.noCollision(s) || level.getBlockState(under).getCollisionShape(level, under).isEmpty()) s.setPos(by.position());
        s.setYRot(by.yBodyRot);
        s.entityData.set(DATA_PRISONER, prisoner.getId());
        s.length = LONGEST;
        s.entityData.set(DATA_LENGTH, s.reach(prisoner));
        level.addFreshEntity(s);
        level.playSound(null, s.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.8f, 0.7f);
        return s;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PRISONER, -1);
        builder.define(DATA_LENGTH, LONGEST);
    }

    @Nullable
    public Entity prisoner() {
        int id = entityData.get(DATA_PRISONER);
        return id < 0 ? null : level().getEntity(id);
    }

    /** How long the chain is now. */
    public float length() {
        return entityData.get(DATA_LENGTH);
    }

    public float health() {
        return health;
    }

    @Nullable
    public Bailiff bailiff() {
        return bailiff;
    }

    /** The chain's length for this prisoner: the ratchet's, and no more than 8 less their Wrath, down to 4. */
    private float reach(Entity prisoner) {
        float most = prisoner instanceof Player p ? Math.max(SHORTEST, LONGEST - Gevurah.wrath(p)) : LONGEST;
        return Math.min(length, most);
    }

    /** Where the chain meets the stake. */
    public Vec3 anchor() {
        return position().add(0, 0.5, 0);
    }

    // ---- Each tick ----

    @Override
    public void tick() {
        super.tick();
        Entity p = prisoner();
        if (level().isClientSide()) return;
        ServerLevel level = (ServerLevel) level();
        if (bailiff == null || !bailiff.isAlive() || p == null || !p.isAlive() || p.isRemoved() || p.level() != level) {
            snap(level);
            return;
        }
        age++;
        if (age % RATCHET == 0 && length > SHORTEST) {
            length = Math.max(SHORTEST, length - STEP);
            level.playSound(null, blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.HOSTILE, 1.6f, 0.6f);
        }
        entityData.set(DATA_LENGTH, reach(p));
        if (p instanceof Player pl && pl.isFallFlying()) pl.stopFallFlying();
        hold(p, length(), true);
    }

    /** Keeps the prisoner within the chain. On the server a player gets a little slack, since their own client holds them exactly. */
    public void hold(Entity p, float length, boolean server) {
        Vec3 from = anchor(), at = p.position().add(0, p.getBbHeight() * 0.5, 0), out = at.subtract(from);
        double d = out.length();
        float slack = server && p instanceof Player ? 1.5f : 0;
        if (d <= length + slack || d < 1e-4) return;
        Vec3 dir = out.scale(1 / d), back = from.add(dir.scale(length)).subtract(0, p.getBbHeight() * 0.5, 0);
        Vec3 v = p.getDeltaMovement();
        double outward = v.dot(dir);
        Vec3 kept = outward > 0 ? v.subtract(dir.scale(outward)) : v;
        if (p instanceof ServerPlayer sp && server) {
            sp.connection.teleport(back.x, back.y, back.z, sp.getYRot(), sp.getXRot());
            sp.setDeltaMovement(kept);
            sp.needsSync = true;
        } else {
            p.setPos(back);
            p.setDeltaMovement(kept);
        }
        // Taut: the links ring.
        if (server && tickCount % 10 == 0) level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 0.6f, 1.2f);
    }

    /** The chain breaks: a bright snap, and its prisoner is free, and can't be taken again for 5 seconds. */
    void snap(ServerLevel level) {
        if (isRemoved()) return;
        Entity p = prisoner();
        if (p != null) FREED.put(p, level.getGameTime() + FREE_TICKS);
        level.playSound(null, blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.4f, 1.6f);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.5, getZ(), 12, 0.3, 0.3, 0.3, 0.2);
        if (bailiff != null) bailiff.unchained(this);
        discard();
    }

    // ---- Who may be chained ----

    /** The stake holding this creature, if one does. */
    @Nullable
    public static Stake holding(Level level, Entity e) {
        for (Stake s : level.getEntitiesOfClass(Stake.class, e.getBoundingBox().inflate(LONGEST + 4)))
            if (s.entityData.get(DATA_PRISONER) == e.getId() && !s.isRemoved()) return s;
        return null;
    }

    /** Whether a chain could take it now: not already chained, and not freed in the last 5 seconds. */
    public static boolean chainable(Level level, Entity e) {
        Long until = FREED.get(e);
        return (until == null || level.getGameTime() >= until) && holding(level, e) == null;
    }

    // ---- Breaking it ----

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isRemoved() || isInvulnerableToBase(source)) return false;
        health -= amount;
        level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.5f, 1.4f);
        if (health <= 0) snap(level);
        return true;
    }

    /** Bail: the prisoner holds use on the stake's iron hand for a second, and pays 2 hearts. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 at) {
        if (!(level() instanceof ServerLevel level) || player != prisoner()) return InteractionResult.PASS;
        long now = level.getGameTime();
        if (bailLast < 0 || now - bailLast > 8) bailFrom = now;
        bailLast = now;
        if (now - bailFrom < BAIL_TICKS) {
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.PLAYERS, 0.6f, 0.8f);
            return InteractionResult.SUCCESS;
        }
        if (player.getHealth() <= BAIL_HEALTH) {
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.8f, 0.5f);
            return InteractionResult.FAIL;
        }
        player.setHealth(player.getHealth() - BAIL_HEALTH);
        level.playSound(null, blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1f, 0.6f);
        snap(level);
        return InteractionResult.SUCCESS;
    }

    // ---- Saving: a stake doesn't outlast a reload ----

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
