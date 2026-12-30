package darktorch.abyss.mob;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One of the nine places on the {@link Hydra} where a head can be: a head on its neck, or the stump that's left when it
 * has been cut, or the black end of one that was burned. It never moves from its socket.
 */
public class HydraHead extends Monster {
    /** What one can take, and how far it can reach from its socket. */
    public static final double HEALTH = 80, UNDYING = 110, REACH = 6.2;
    /** Hearts, through good netherite. */
    static final double BITES = 3.2, SWEEPS = 1.5;
    /** How fast the copper one bites next to the others, and how much further it gets. */
    private static final float OLD = 0.8f;
    private static final double LONGER = 1;

    // ---- Timed to the movements ----
    public static final int LOCKS = 10, SNAPS = 16, HOME = 32, STICKS = 30, SPITS = 20, SPAT = 36, GROWS = 30, SWELLS = 100, CHEWS = 80, LAID = 13, GOES = 18, SWEPT = 28, SWEEP_DONE = 50, SHRINKS = 28;
    /** How far round a sweep goes. */
    private static final float ROUND = 110;

    public enum Act { SHUT, IDLE, BITE, STUCK, SPIT, CHEW, GNAW, GROW, STUMP, BURNED, WITHER, AGAIN, SWEEP, RECOILS;
        /** Whether there's a head on it. */
        public boolean headed() {
            return this != STUMP && this != BURNED;
        }
    }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(HydraHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GREEN = SynchedEntityData.defineId(HydraHead.class, EntityDataSerializers.BOOLEAN);
    /** How much of a burn it has had, and how far on its bud is, 0 to 1. */
    private static final EntityDataAccessor<Float> CHARRED = SynchedEntityData.defineId(HydraHead.class, EntityDataSerializers.FLOAT), BUD = SynchedEntityData.defineId(HydraHead.class, EntityDataSerializers.FLOAT);

    @Nullable Hydra of;
    int socket, cooldown = 40;
    private @Nullable HydraPod pod;
    private @Nullable ServerPlayer prey;
    private @Nullable BlockPos gnaws;
    private Vec3 aim = Vec3.ZERO;
    private int since, swelled, gnawed;
    private float side = 1, start;
    private boolean bit;
    private final java.util.Set<java.util.UUID> swept = new java.util.HashSet<>();
    /** What a bite does, of the usual. The second of two is lighter. */
    private double hard = 1;
    final Hydra.Burn burn = new Hydra.Burn();

    // ---- Client only ----
    private int began = -1000;
    private Act was = Act.SHUT, before = Act.SHUT;

    public HydraHead(EntityType<? extends HydraHead> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }

    void roots(Hydra of, int socket, boolean green, Act as) {
        this.of = of;
        this.socket = socket;
        entityData.set(GREEN, green);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(green ? UNDYING : HEALTH);
        setHealth(getMaxHealth());
        Vec3 at = of.position().add(of.socket(socket)), out = of.socket(socket);
        float yaw = (float) Math.toDegrees(Math.atan2(-out.x, out.z));
        snapTo(at.x, at.y, at.z, yaw, 0);
        yBodyRot = yHeadRot = yaw;
        act(as);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
        builder.define(GREEN, false);
        builder.define(CHARRED, 0f);
        builder.define(BUD, 0f);
    }

    public Act act() {
        return Act.values()[Math.floorMod(entityData.get(ACT), Act.values().length)];
    }

    public void act(Act to) {
        entityData.set(ACT, to.ordinal());
        since = 0;
        bit = false;
    }

    /** The copper one, that nothing burns. */
    public boolean green() {
        return entityData.get(GREEN);
    }

    public float charred() {
        return entityData.get(CHARRED);
    }

    public float bud() {
        return entityData.get(BUD);
    }

    public float age(float partial) {
        return (tickCount - began + partial) * (biting() && green() ? OLD : 1);
    }

    boolean biting() {
        return act() == Act.BITE || act() == Act.AGAIN;
    }

    double longest() {
        return REACH + (green() ? LONGER : 0);
    }

    public Act before() {
        return before;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!ACT.equals(key)) return;
        if (was != act()) {
            before = was;
            began = tickCount;
        }
        was = act();
        refreshDimensions();
    }

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        // The neck when there is one, and a stump that's easy to find with a flame when there isn't.
        return act().headed() ? net.minecraft.world.entity.EntityDimensions.scalable(1.3f, act() == Act.SHUT ? 2.2f : 4.2f) : net.minecraft.world.entity.EntityDimensions.scalable(1.8f, 1.6f);
    }

    /** Where the head is, from the socket, on both sides. */
    public Vec3 head(float partial) {
        double t = level().isClientSide() ? age(partial) : since;
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        Vec3 rest = ahead.scale(1.7).add(0, 3.9, 0), far = ahead.scale(longest() - 0.5).add(0, -0.4, 0);
        return switch (act()) {
            case SHUT, WITHER -> ahead.scale(0.9).add(0, 1.2, 0);
            case GROW -> rest.scale(Mth.clamp(t / GROWS, 0.2, 1));
            case BITE, AGAIN -> t < SNAPS - 3 ? rest.lerp(ahead.scale(-0.3).add(0, 1.7, 0), Mth.clamp(t / LOCKS, 0, 1)) : t < SNAPS ? ahead.scale(-0.3).add(0, 1.7, 0).lerp(far, (t - SNAPS + 3) / 3) : t < SNAPS + 5 ? far : far.lerp(rest, Mth.clamp((t - SNAPS - 5) / (HOME - SNAPS - 5), 0, 1));
            case STUCK -> far;
            // The whole neck along the mud.
            case SWEEP -> rest.lerp(ahead.scale(REACH - 0.9).add(0, -0.45, 0), Mth.clamp(t / LAID, 0, 1) * Mth.clamp((SWEEP_DONE - t) / 14, 0, 1));
            case SPIT -> rest.lerp(ahead.scale(0.35).add(0, 5.4, 0), Mth.clamp(t / 10, 0, 1) * Mth.clamp((SPAT - t) / 8, 0, 1));
            // In over the back, and low.
            case RECOILS -> rest.lerp(ahead.scale(-0.5).add(0, 2.5, 0), Mth.clamp(t / 6, 0, 1) * Mth.clamp((SHRINKS - t) / 8, 0, 1));
            case GNAW, CHEW -> ahead.scale(3.4).add(0, 0, 0);
            default -> rest;
        };
    }

    // ---- What it's told to do ----

    boolean free() {
        return act() == Act.IDLE && cooldown <= 0;
    }

    /** Whether somebody is somewhere it can get its jaws to. It bends round the body, but not back over it. */
    boolean reaches(Vec3 at) {
        Vec3 off = at.subtract(position()).multiply(1, 0, 1), out = position().subtract(of.position()).multiply(1, 0, 1).normalize();
        return off.length() < longest() + 0.3 && Math.abs(at.y - of.getY()) < 2.6 && (off.length() < 1.5 || off.normalize().dot(out) > -0.45);
    }

    /** Whether it's drawing back for something. */
    boolean winding() {
        return biting() && since < SNAPS || act() == Act.SWEEP && since < GOES || act() == Act.SPIT && since < SPITS;
    }

    void bites(ServerPlayer p) {
        bites(p, 1);
    }

    /** Something that was thrown past it. It can't see that it isn't anybody. */
    void bites(Vec3 at) {
        prey = null;
        aim = at;
        hard = 1;
        act(Act.BITE);
        sound(Voices.HYDRA_RATTLE.get(), 1.5f, 1);
    }

    /** Lays its neck down on one side of somebody and takes it round to the other. */
    public void sweeps(ServerPlayer p) {
        prey = p;
        aim = p.position();
        side = random.nextBoolean() ? 1 : -1;
        swept.clear();
        act(Act.SWEEP);
        // Not the bite's rattle: the answer is the opposite (jump, not step aside), so it has its own caption.
        sound(Voices.HYDRA_SWEEP.get(), 1.6f, 0.6f);
    }

    void bites(ServerPlayer p, double hard) {
        prey = p;
        aim = p.position();
        gnawed = 0;
        this.hard = hard;
        act(Act.BITE);
        sound(Voices.HYDRA_RATTLE.get(), 1.5f, 1);
    }

    void spits(ServerPlayer p, Vec3 at) {
        prey = p;
        aim = at;
        act(Act.SPIT);
        sound(Voices.HYDRA_GULP.get(), 1.6f, 1);
    }

    void gnaws(BlockPos at) {
        gnaws = at;
        gnawed++;
        act(Act.GNAW);
    }

    /** Twice, and then it remembers there's somebody there. */
    boolean gnaws() {
        return gnawed < 2;
    }

    /** One of the dead that follow people about. It stops for that, and all of them are the better for it. */
    void eats(ServerLevel level, Mob m) {
        turn(m.position(), 180);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, m.getX(), m.getY() + 1, m.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
        darktorch.abyss.Bodies.strip(level, m);
        act(Act.CHEW);
        sound(Voices.HYDRA_CHEWS.get(), 1.6f, 0.7f);
    }

    void mended(ServerLevel level) {
        if (!act().headed() || act() == Act.WITHER) return;
        setHealth(getMaxHealth());
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2, getZ(), 8, 0.4, 1, 0.4, 0);
    }

    void grows() {
        setHealth(getMaxHealth());
        burn.clear();
        entityData.set(CHARRED, 0f);
        entityData.set(BUD, 0f);
        swelled = 0;
        cooldown = 20;
        act(Act.GROW);
        sound(Voices.HYDRA_GROWS.get(), 1.5f, pitch());
    }

    /** Its own note. There's one for every head that's breathing. */
    float pitch() {
        return green() ? 0.5f : 0.66f + socket * 0.09f;
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (level() instanceof ServerLevel level) step(level);
    }

    private void step(ServerLevel level) {
        if (of == null || of.isRemoved()) {
            discard();
            return;
        }
        since++;
        cooldown--;
        Vec3 at = of.position().add(of.socket(socket));
        if (position().distanceToSqr(at) > 1e-6) setPos(at);
        if (act().headed() && act() != Act.WITHER) {
            if (pod == null || pod.isRemoved()) {
                pod = new HydraPod(NetzachMobs.HYDRA_POD.get(), level);
                pod.on(this);
                level.addFreshEntity(pod);
            }
        } else if (pod != null) {
            pod.discard();
            pod = null;
        }
        switch (act()) {
            case SHUT, BURNED, WITHER -> {}
            case IDLE -> idles();
            case BITE, AGAIN -> bite(level);
            case SWEEP -> sweep(level);
            case STUCK -> {
                if (since == 1) sound(Voices.HYDRA_STUCK.get(), 1.5f, 0.8f);
                if (since % 6 == 0) level.sendParticles(mud(), getX() + head(0).x, getY() + 0.2, getZ() + head(0).z, 8, 0.4, 0.1, 0.4, 0.05);
                if (since >= STICKS) rests(24);
            }
            case SPIT -> spit(level);
            case CHEW -> {
                if (since % 14 == 0) sound(Voices.HYDRA_CHEWS.get(), 1, 0.7f + (since % 3) * 0.1f);
                if (since >= CHEWS) rests(10);
            }
            case GNAW -> gnaw(level);
            case RECOILS -> {
                if (since >= SHRINKS) rests(4);
            }
            case GROW -> {
                if (since >= GROWS) rests(12);
            }
            case STUMP -> stump(level);
        }
    }

    private void rests(int before) {
        act(Act.IDLE);
        // The last of them don't wait about.
        cooldown = of.few() ? before / 4 + random.nextInt(8) : before + random.nextInt(16);
    }

    /** The others hold still while one of them draws back. */
    private void idles() {
        // Something has been lit. All of them, at once.
        if (of.startled() != null) {
            turn(of.startled(), 16);
            return;
        }
        if (of.winding(this)) return;
        ServerPlayer p = of.nearest(position());
        if (p != null) turn(p.position(), 4);
    }

    private void bite(ServerLevel level) {
        // The old one is slower about it.
        if (green() && tickCount % 5 == 0) {
            since--;
            return;
        }
        if (since < LOCKS) {
            if (prey != null && prey.isAlive()) aim = prey.position();
            // Two that were stepped out of, and the next one may go for where they're going. Stop, or turn back, and it misses.
            if (since == LOCKS - 1 && prey != null && of.dodged >= 2 && random.nextInt(5) < 3) aim = aim.add(prey.getKnownMovement().multiply(5, 0, 5));
            turn(aim, 24);
        }
        if (since == SNAPS) {
            of.dodged++;
            sound(Voices.HYDRA_SNAPS.get(), 1.6f, 0.9f + random.nextFloat() * 0.2f);
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
            for (ServerPlayer p : of.players()) {
                Vec3 off = p.position().subtract(position());
                double on = off.dot(ahead);
                if (on > 0.4 && on < longest() + 0.5 && Math.abs(off.y) < 2.4 && off.multiply(1, 0, 1).subtract(ahead.scale(on)).length() < 0.85) {
                    bit = true;
                    of.dodged = 0;
                    if (Blows.hit(level, this, p, BITES * hard)) Blows.push(p, ahead, 0.35, 0.15);
                }
            }
        }
        // The last one left doesn't wait to pull itself free.
        if (since == SNAPS + 3 && act() == Act.BITE && prey != null && prey.isAlive() && of.last(this) && random.nextInt(5) < 3) {
            hard = 0.7;
            act(Act.AGAIN);
            sound(Voices.HYDRA_RATTLE.get(), 1.6f, 1);
            return;
        }
        if (since == SNAPS + 3 && !bit) act(Act.STUCK);
        if (since >= HOME) rests(26);
    }

    /** A quarter of the way round, a hand's breadth off the mud. It goes under somebody who jumps. */
    private void sweep(ServerLevel level) {
        if (since < LAID - 3 && prey != null) aim = prey.position();
        Vec3 off = aim.subtract(position());
        float at = (float) Math.toDegrees(Math.atan2(-off.x, off.z));
        if (since < LAID) turn(position().add(Vec3.directionFromRotation(0, at - side * ROUND / 2)), 14);
        if (since == LAID) start = getYRot();
        if (since > 4 && since < SWEPT) level.sendParticles(mud(), getX() + head(0).x, getY() - 0.8, getZ() + head(0).z, since < GOES ? 3 : 10, 0.4, 0.1, 0.4, 0.08);
        if (since == GOES) sound(Voices.HYDRA_SNAPS.get(), 1.8f, 0.6f);
        if (since > GOES && since <= SWEPT) {
            float was = getYRot(), step = ROUND / (SWEPT - GOES);
            face(start + side * step * (since - GOES));
            for (ServerPlayer p : of.players()) {
                Vec3 to = p.position().subtract(position());
                double far = to.horizontalDistance();
                float by = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - was) * side;
                if (far < 0.8 || far > REACH + 0.3 || by < -8 || by > step + 6 || p.getY() - of.getY() > 0.55 || p.getY() - of.getY() < -2 || !swept.add(p.getUUID())) continue;
                Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
                if (Blows.hit(level, this, p, SWEEPS)) Blows.push(p, new Vec3(-ahead.z, 0, ahead.x).scale(side), 0.55, 0.25);
            }
        }
        if (since >= SWEEP_DONE) rests(20);
    }

    private void face(float yaw) {
        setYRot(Mth.wrapDegrees(yaw));
        yBodyRot = yHeadRot = getYRot();
    }

    private void spit(ServerLevel level) {
        if (prey != null && prey.isAlive() && since <= SPITS) aim = prey.position();
        if (since < SPITS) turn(aim, 16);
        if (since == SPITS) {
            sound(Voices.HYDRA_SPITS.get(), 1.8f, 1);
            HydraGlob.spat(level, of, this, position().add(0, 5.6, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(0.6)), aim);
        }
        if (since >= SPAT) rests(20);
    }

    private void gnaw(ServerLevel level) {
        if (gnaws == null || !of.placed(gnaws) || level.getBlockState(gnaws).isAir()) {
            rests(4);
            return;
        }
        turn(Vec3.atCenterOf(gnaws), 14);
        BlockState s = level.getBlockState(gnaws);
        if (since % 8 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), gnaws.getX() + 0.5, gnaws.getY() + 0.8, gnaws.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.05);
            level.playSound(null, gnaws, s.getSoundType(level, gnaws, this).getHitSound(), getSoundSource(), 1.2f, 0.7f);
            level.destroyBlockProgress(getId(), gnaws, since * 10 / CHEWS);
        }
        if (since < CHEWS) return;
        level.destroyBlockProgress(getId(), gnaws, -1);
        level.destroyBlock(gnaws, true, this);
        rests(4);
    }

    private void stump(ServerLevel level) {
        if (burn.tick(level)) {
            entityData.set(CHARRED, burn.done());
            if (burn.over()) {
                act(Act.BURNED);
                entityData.set(CHARRED, 1f);
                entityData.set(BUD, 0f);
                sound(Voices.HYDRA_SEALED.get(), 2, 0.6f);
                level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1, getZ(), 14, 0.25, 0.1, 0.25, 0);
                level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 40, 0.2, 0.2, 0.2, 0.12);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 24, 0.3, 0.3, 0.3, 0.02);
                return;
            }
        } else if (charred() != burn.done()) entityData.set(CHARRED, burn.done());
        // The copper one's stump waits for its own head. A bud holds still while it burns, and while there's nobody here.
        if (green() || burn.lit(level) || !of.attended()) return;
        swelled++;
        if (swelled % 5 == 0) entityData.set(BUD, (float) swelled / SWELLS);
        if (swelled % Math.max(5, 26 - swelled / 5) == 0) sound(Voices.HYDRA_BUD.get(), 0.9f, 0.7f + swelled * 0.005f);
        if (swelled >= SWELLS) grows();
    }

    static BlockParticleOption mud() {
        return new BlockParticleOption(ParticleTypes.BLOCK, darktorch.abyss.AbyssBlocks.MIRE_MUD.get().defaultBlockState());
    }

    private void turn(Vec3 at, float most) {
        Vec3 off = at.subtract(position());
        if (off.horizontalDistanceSqr() < 0.04) return;
        float yaw = Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-off.x, off.z)), most);
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 1.5, getZ(), sound, getSoundSource(), volume, pitch);
    }

    // ---- Being cut ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || of == null) return super.hurtServer(level, source, amount);
        // Shut, or there's nothing there to hurt.
        if (!act().headed() || act() == Act.SHUT || act() == Act.WITHER || source.getEntity() instanceof HydraHead || source.is(DamageTypeTags.IS_FIRE) && source.getEntity() == null) return false;
        return super.hurtServer(level, source, Math.min(amount, getMaxHealth()));
    }

    @Override
    public void die(DamageSource source) {
        if (!(level() instanceof ServerLevel level) || of == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            super.die(source);
            return;
        }
        setHealth(getMaxHealth());
        dead = false;
        removeAllEffects();
        clearFire();
        if (gnaws != null) level.destroyBlockProgress(getId(), gnaws, -1);
        Vec3 from = position().add(head(0)), out = from.subtract(of.position()).multiply(1, 0, 1).normalize();
        swelled = 0;
        burn.clear();
        entityData.set(CHARRED, 0f);
        entityData.set(BUD, 0f);
        act(Act.STUMP);
        sound(Voices.HYDRA_CUT.get(), 2, 1);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, getX(), getY() + 1.2, getZ(), 40, 0.3, 0.4, 0.3, 0.1);
        of.cut(level, this, from, out);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (pod != null) pod.discard();
        super.remove(reason);
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean isNoAi() { return true; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance e) { return false; }
    @Override public boolean displayFireAnimation() { return false; }
    @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return Voices.HYDRA_HURT.get(); }
    @Override public float getVoicePitch() { return pitch(); }

}
