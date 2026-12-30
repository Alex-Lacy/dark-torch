package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import darktorch.abyss.CityPlan.Arms;
import darktorch.abyss.Tiferet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A stone angel, and what it is when it's awake. In the dark it's a statue that nothing can break. Real light wakes it,
 * and so does robbing a living city; in one of a city's courts, a lit bowl brings it down to wrestle.
 */
public class Malach extends Monster {
    /** STONE stands on its plinth. STIRRING is the three seconds of warning. HOME is on its way back. KNEEL has been beaten in a court and stays down until the trial is over. */
    public enum State { STONE, STIRRING, AWAKE, HOME, KNEEL }

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Malach.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ARMS = SynchedEntityData.defineId(Malach.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WEAR = SynchedEntityData.defineId(Malach.class, EntityDataSerializers.INT);
    /** Whether it belongs to a living city, whose angels are much the stronger. */
    private static final EntityDataAccessor<Boolean> LIVING = SynchedEntityData.defineId(Malach.class, EntityDataSerializers.BOOLEAN);
    /** How far through its blow it is, in ticks, or 0. */
    private static final EntityDataAccessor<Integer> BLOW = SynchedEntityData.defineId(Malach.class, EntityDataSerializers.INT);

    public static final int STIR = 60, WIND = 14, SWING = 22, LIT_FOR = 200, WRESTLING = 80;
    /** How near someone carrying a light has to be, and how bright a block's light has to be. */
    private static final double CARRIED = 12;
    private static final int BRIGHT = 8;

    private Vec3 home = Vec3.ZERO;
    private float homeYaw;
    private int court = -1, since, awakeUntil, rest;
    /** In a court's trial. It can't be killed there, only put on its knees. */
    private boolean trial;
    /** Client only: how far the stone has gone from it, 0 to 1. */
    public float warm, warmBefore, fast, fastBefore;
    /** Client only: when it last changed what it was doing. */
    public int changed;
    /** Client only: how many blows it has begun. Its two kinds take turns. */
    public int blows;
    private boolean blowing;
    private State was = State.STONE;

    public Malach(EntityType<? extends Malach> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
        xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, 0);
        builder.define(ARMS, 0);
        builder.define(WEAR, 0);
        builder.define(LIVING, false);
        builder.define(BLOW, 0);
    }

    public State state() {
        return State.values()[Math.floorMod(entityData.get(STATE), State.values().length)];
    }

    public Arms arms() {
        return Arms.values()[Math.floorMod(entityData.get(ARMS), Arms.values().length)];
    }

    /** 0 whole, 1 chipped, 2 headless. A headless one never wakes. */
    public int wear() {
        return entityData.get(WEAR);
    }

    public boolean living() {
        return entityData.get(LIVING);
    }

    public int blow() {
        return entityData.get(BLOW);
    }

    public int court() {
        return court;
    }

    public Vec3 home() {
        return home;
    }

    public void set(Arms arms, int wear, boolean living, int court, float yaw) {
        entityData.set(ARMS, arms.ordinal());
        entityData.set(WEAR, wear);
        this.court = court;
        home = position();
        homeYaw = yaw;
        living(living);
        face(yaw);
        setHealth(getMaxHealth());
    }

    private void living(boolean living) {
        entityData.set(LIVING, living);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(living ? 120 : 60);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(living ? FloorDamage.pick(14.0, 20.0) : FloorDamage.pick(8.0, 14.0));
    }

    private void to(State state) {
        entityData.set(STATE, state.ordinal());
        entityData.set(BLOW, 0);
        since = 0;
    }

    // ---- Waking and sleeping ----

    /** Starts it stirring, whatever woke it. */
    public void wake() {
        if (wear() == 2 || state() != State.STONE) {
            if (state() == State.AWAKE) awakeUntil = tickCount + LIT_FOR;
            return;
        }
        to(State.STIRRING);
        playSound(SoundEvents.GRINDSTONE_USE, 1.6f, 0.5f);
    }

    /** Steps down to wrestle. */
    public void wrestle() {
        trial = true;
        // There are four of them, and they aren't trying to kill anybody.
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(WRESTLING);
        setHealth(getMaxHealth());
        to(State.STIRRING);
        playSound(SoundEvents.GRINDSTONE_USE, 1.6f, 0.5f);
    }

    /** The trial is over, one way or the other. */
    public void rest(boolean healed) {
        trial = false;
        living(living());
        setTarget(null);
        if (healed) setHealth(getMaxHealth());
        if (state() != State.STONE) to(State.HOME);
    }

    public boolean beaten() {
        return state() == State.KNEEL || !isAlive();
    }

    /** Whether real light is on it: a lit block beside it, or somebody near with a light in their hands. */
    private boolean lit(ServerLevel level) {
        BlockPos at = blockPosition().above(2);
        for (BlockPos p : new BlockPos[] {at, at.north(2), at.south(2), at.east(2), at.west(2)}) if (Tiferet.light(level, p) >= BRIGHT) return true;
        for (Player p : level.players()) if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < CARRIED * CARRIED && Tiferet.carriesLight(p)) return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            warmBefore = warm;
            State s = state();
            if (s != was) {
                was = s;
                changed = tickCount;
            }
            if (blow() > 0 && !blowing) blows++;
            blowing = blow() > 0;
            fastBefore = fast;
            fast += Math.clamp((Math.hypot(getX() - xo, getZ() - zo) > 0.07 ? 1 : 0) - fast, -0.12f, 0.12f);
            float to = s == State.STONE ? living() ? 0.3f : 0 : s == State.STIRRING ? 0.7f : 1;
            warm += Math.clamp(to - warm, -0.03f, 0.03f);
            if (s == State.STIRRING && random.nextInt(2) == 0)
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, darktorch.abyss.AbyssBlocks.BETHEL_STONE.get().defaultBlockState()), getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0, 0);
            if (s != State.STONE && s != State.STIRRING && living() && random.nextInt(5) == 0) level().addParticle(ParticleTypes.END_ROD, getRandomX(0.9), getY() + 1 + random.nextDouble() * 3.5, getRandomZ(0.9), 0, 0.02, 0);
        }
    }

    private void face(float yaw) {
        setYRot(yaw);
        yRotO = yaw;
        setYBodyRot(yaw);
        setYHeadRot(yaw);
        yBodyRotO = yHeadRotO = yaw;
        setXRot(0);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (home == Vec3.ZERO) {
            home = position();
            homeYaw = getYRot();
        }
        since++;
        if (rest > 0) rest--;
        switch (state()) {
            case STONE -> {
                setDeltaMovement(Vec3.ZERO);
                if (distanceToSqr(home) > 0.01) setPos(home);
                face(homeYaw);
                if ((tickCount + getId()) % 10 != 0 || wear() == 2 || !level.hasNearbyAlivePlayer(getX(), getY(), getZ(), 64)) return;
                if (living()) {
                    if (Tiferet.thief(level, this, 32) != null) wake();
                } else if (lit(level)) wake();
            }
            case STIRRING -> {
                setDeltaMovement(Vec3.ZERO);
                if (since < STIR) return;
                to(State.AWAKE);
                awakeUntil = tickCount + LIT_FOR;
                playSound(SoundEvents.TRIDENT_RETURN, 1.5f, 0.6f);
                level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 2, getZ(), 24, 0.6, 1.4, 0.6, 0.04);
            }
            case AWAKE -> awake(level);
            case HOME -> {
                if (distanceToSqr(home) < 0.4 || since > 240) {
                    setPos(home);
                    to(State.STONE);
                    playSound(SoundEvents.DEEPSLATE_PLACE, 1.4f, 0.6f);
                } else glide(home, 0.34);
            }
            case KNEEL -> {
                if (distanceToSqr(home) > 0.4) glide(home, 0.4);
                else {
                    setPos(home);
                    setDeltaMovement(Vec3.ZERO);
                    face(homeYaw);
                }
            }
        }
    }

    private void awake(ServerLevel level) {
        // With the Heart's light off it, a living city's angel is stone wherever it happens to be, unless there's real light by it.
        if (living() && !trial && Tiferet.dark(level, position()) && !lit(level)) {
            setDeltaMovement(Vec3.ZERO);
            entityData.set(BLOW, 0);
            return;
        }
        if (!trial && tickCount % 20 == 0) {
            if (living() ? Tiferet.thief(level, this, 48) != null : lit(level)) awakeUntil = tickCount + LIT_FOR;
            if (tickCount > awakeUntil || distanceToSqr(home) > 128 * 128) {
                rest(false);
                return;
            }
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || tickCount % 40 == 0) {
            target = trial ? Tiferet.wrestler(level, this) : living() ? Tiferet.thief(level, this, 48) : level.getNearestPlayer(this, 40);
            if (target != null && !AbyssRules.canHurt(target)) target = null;
            setTarget(target);
        }
        if (target == null) {
            glide(home, 0.2);
            return;
        }
        getLookControl().setLookAt(target, 30, 30);
        double dx = target.getX() - getX(), dz = target.getZ() - getZ(), d = Math.hypot(dx, dz), up = target.getY() - getY();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        if (blow() < WIND) setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), yaw, 9));
        setYBodyRot(getYRot());
        if (blow() > 0) {
            blow(level, target, d);
            return;
        }
        // In a court they come two at a time, and the rest watch from their plinths until one of those is beaten.
        if (trial && arms() != Arms.TRUMPET && !Tiferet.turn(level, this)) {
            hold();
            return;
        }
        if (living() && !trial && !darktorch.abyss.Keepers.turn(level, this, target)) {
            hold();
            return;
        }
        switch (arms()) {
            case SWORD -> close(target, d, up, 2.9, 0.36);
            // The shield walks in front, and the spear keeps behind it if it can.
            case SHIELD -> close(target, d, up, 2.6, 0.27);
            case SPEAR -> {
                if (up > 4 || d > 13) shoot(level, target, true, 55);
                close(target, d, up, 4.6, 0.3);
            }
            case BOW -> {
                // Lets nobody stand next to it: it goes round the court to the far side of them.
                Vec3 m = middle();
                double away = Math.atan2(m.z - target.getZ(), m.x - target.getX()), at = Math.atan2(getZ() - m.z, getX() - m.x), turn = Math.toRadians(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(away - at)));
                if (trial && d < 5.5) glide(m.add(Math.cos(at + Math.clamp(turn, -0.9, 0.9)) * 10.4, 0.6, Math.sin(at + Math.clamp(turn, -0.9, 0.9)) * 10.4), 0.27);
                else if (trial) setDeltaMovement(getDeltaMovement().scale(0.8));
                else hold();
                shoot(level, target, false, 38);
            }
            case TRUMPET -> {
                hold();
                if (rest <= 0) {
                    rest = 160;
                    entityData.set(BLOW, 1);
                }
            }
            case CENSER -> {
                Vec3 round = target.position().add(Math.cos(tickCount * 0.02 + getId()) * 5, 0.5, Math.sin(tickCount * 0.02 + getId()) * 5);
                glide(round, 0.22);
                smoke(level);
            }
        }
    }

    /** Stays over its plinth. */
    private void hold() {
        if (distanceToSqr(home) > 0.3) glide(home, 0.3);
        else setDeltaMovement(Vec3.ZERO);
    }

    private Vec3 middle() {
        Vec3 m = Tiferet.middle((ServerLevel) level(), this);
        return m == null ? home : m;
    }

    /** Flies in short heavy glides: a push of the wings, a long settle, and another. */
    private void glide(Vec3 to, double speed) {
        Vec3 way = to.subtract(position());
        double beat = 0.55 + 0.45 * Math.max(0, Math.sin((tickCount + getId() * 7) * 0.2));
        Vec3 wish = way.length() < 0.6 ? way.scale(0.4) : way.normalize().scale(speed * beat);
        if (horizontalCollision) wish = wish.add(0, 0.22, 0);
        // Never two in one place, or nobody could tell whose blow is coming.
        if (state() == State.AWAKE) for (Malach m : level().getEntitiesOfClass(Malach.class, getBoundingBox().inflate(2.2), m -> m != this && m.state() == State.AWAKE)) {
            Vec3 off = position().subtract(m.position()).multiply(1, 0, 1);
            wish = wish.add(off.lengthSqr() < 0.01 ? new Vec3(getId() % 2 - 0.5, 0, 0.5) : off.normalize().scale(0.3 * Math.max(0, 3.4 - off.length()) / 3.4));
        }
        setDeltaMovement(getDeltaMovement().lerp(wish, 0.22));
        needsSync = true;
    }

    private void close(LivingEntity target, double d, double up, double reach, double speed) {
        if (d > reach || Math.abs(up) > 3.4) {
            Vec3 to = target.position().add(0, up > 2 ? -0.8 : 0.1, 0);
            glide(to, d > 9 ? speed * 1.35 : speed);
            return;
        }
        setDeltaMovement(getDeltaMovement().scale(0.6));
        if (rest <= 0) {
            entityData.set(BLOW, 1);
            playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7f, 0.5f);
        }
    }

    /** A slow, plain wind-up, one blow, and a pause afterwards that belongs to whoever dodged it. */
    private void blow(ServerLevel level, LivingEntity target, double d) {
        int k = blow() + 1;
        if (arms() == Arms.TRUMPET) {
            if (k == 14) {
                playSound(SoundEvents.RAID_HORN.value(), 6f, 1.3f);
                for (Malach m : level.getEntitiesOfClass(Malach.class, getBoundingBox().inflate(24), m -> m != this)) if (trial) m.hurry(); else m.wake();
            }
            entityData.set(BLOW, k > 40 ? 0 : k);
            return;
        }
        setDeltaMovement(getDeltaMovement().scale(0.5));
        if (k == WIND) {
            double reach = arms() == Arms.SPEAR ? 5.8 : arms() == Arms.SHIELD ? 3.4 : 4.1, wide = arms() == Arms.SPEAR ? 0.93 : arms() == Arms.SHIELD ? 0.6 : 0.25;
            Vec3 way = Vec3.directionFromRotation(0, getYRot());
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.5f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach, 1.5, reach), e -> e instanceof Player && AbyssRules.canHurt(e))) {
                Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
                if (to.length() > reach || to.length() > 1 && to.normalize().dot(way) < wide) continue;
                float hurt = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * (arms() == Arms.SHIELD ? 0.6f : 1);
                if (e.hurtServer(level, damageSources().mobAttack(this), hurt)) {
                    double push = arms() == Arms.SHIELD ? 1.1 : 0.5;
                    e.push(way.x * push, 0.32, way.z * push);
                    e.syncVelocity = true;
                }
            }
            if (arms() == Arms.SWORD) for (int n = -5; n <= 5; n++) {
                Vec3 at = position().add(way.yRot(n * 0.22f).scale(3));
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 1.3, at.z, 0, 0, 0, 0, 0);
            }
        }
        if (k > SWING + 12) {
            entityData.set(BLOW, 0);
            rest = living() ? 18 : 30;
        } else entityData.set(BLOW, k);
    }

    /** The trumpet makes the rest of a court quicker for a while. */
    private void hurry() {
        if (state() != State.AWAKE) return;
        rest = 0;
        addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
        volley = 3;
    }

    private int volley;

    private void shoot(ServerLevel level, LivingEntity target, boolean javelin, int every) {
        if (rest > 0) return;
        if (!hasLineOfSight(target)) return;
        if (since % 2 == 0 && blowUp < 14) {
            blowUp += 2;
            if (blowUp == 2) playSound(SoundEvents.CROSSBOW_LOADING_START.value(), 1.4f, 0.6f);
            return;
        }
        if (blowUp < 14) return;
        blowUp = 0;
        rest = volley > 0 ? 8 : living() ? every * 2 / 3 : every;
        if (volley > 0) volley--;
        Vec3 from = position().add(0, 3.4, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(0.8));
        // Aims a little ahead of someone moving.
        Vec3 aim = target.getBoundingBox().getCenter().add(target.getDeltaMovement().multiply(1, 0, 1).scale(from.distanceTo(target.position()) / 2.4)).subtract(from);
        AbstractArrow shot = new AbyssArrow(TiferetMobs.ANGEL_ARROW.get(), level, this);
        shot.setPos(from);
        shot.pickup = AbstractArrow.Pickup.DISALLOWED;
        shot.setBaseDamage(javelin ? living() ? 4.5 : 3 : living() ? 4.2 : 2.4);
        shot.setNoGravity(true);
        shot.shoot(aim.x, aim.y, aim.z, 2.1f, living() ? 1 : 3);
        level.addFreshEntity(shot);
        playSound(javelin ? SoundEvents.TRIDENT_THROW.value() : SoundEvents.ARROW_SHOOT, 1.5f, 0.6f);
    }

    /** How far a shot is drawn. */
    private int blowUp;

    /** Thick enough to lose somebody in. */
    private void smoke(ServerLevel level) {
        if (tickCount % 3 == 0) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 1.6, getZ(), 6, 2.4, 1.2, 2.4, 0.004);
        if (tickCount % 20 == 0) for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(3.5), AbyssRules::canHurt)) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false), this);
    }

    // ---- What can be done to it ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.GENERIC_KILL)) return super.hurtServer(level, source, amount);
        if (state() != State.AWAKE) {
            if (source.getEntity() instanceof Player && getInvulnerableTime() <= 0) {
                playSound(SoundEvents.ANVIL_LAND, 0.35f, 1.7f);
                setInvulnerableTime(10);
            }
            return false;
        }
        if (source.getEntity() instanceof Malach) return false;
        Vec3 from = source.getSourcePosition();
        if (arms() == Arms.SHIELD && from != null && blow() == 0) {
            Vec3 to = from.subtract(position()).multiply(1, 0, 1).normalize();
            if (to.dot(Vec3.directionFromRotation(0, getYRot())) > 0.35) {
                playSound(SoundEvents.SHIELD_BLOCK.value(), 1.3f, 0.7f);
                amount *= 0.15f;
            }
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void setHealth(float health) {
        float least = getMaxHealth() * 0.1f;
        if (trial && !level().isClientSide() && state() == State.AWAKE && health < least) {
            super.setHealth(least);
            to(State.KNEEL);
            setTarget(null);
            playSound(SoundEvents.BELL_BLOCK, 1.6f, 0.7f);
            ((ServerLevel) level()).sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 30, 0.6, 1.2, 0.6, 0.06);
            return;
        }
        super.setHealth(health);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer) {
        super.dropCustomDeathLoot(level, source, byPlayer);
        spawnAtLocation(level, new ItemStack(Items.GOLD_INGOT, 2 + random.nextInt(living() ? 6 : 4)));
        if (random.nextInt(living() ? 3 : 8) == 0) spawnAtLocation(level, new ItemStack(Items.GOLD_BLOCK));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Arms", arms().ordinal());
        out.putInt("Wear", wear());
        out.putInt("Court", court);
        out.putBoolean("Living", living());
        out.putFloat("HomeYaw", homeYaw);
        out.store("Home", Vec3.CODEC, home == Vec3.ZERO ? position() : home);
        // It's stone again whenever nobody's there to see it: a trial or a chase doesn't outlast the chunk.
        out.putFloat("Wounds", trial ? 0 : getMaxHealth() - getHealth());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(ARMS, in.getIntOr("Arms", 0));
        entityData.set(WEAR, in.getIntOr("Wear", 0));
        court = in.getIntOr("Court", -1);
        living(in.getBooleanOr("Living", false));
        homeYaw = in.getFloatOr("HomeYaw", getYRot());
        home = in.read("Home", Vec3.CODEC).orElse(position());
        setHealth(Math.max(1, getMaxHealth() - in.getFloatOr("Wounds", 0)));
        setPos(home);
        face(homeYaw);
    }

    @Override
    public boolean canBeCollidedWith(net.minecraft.world.entity.@Nullable Entity other) {
        return isAlive() && state() != State.AWAKE && state() != State.HOME;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity other) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return state() == State.AWAKE && super.canBeAffected(effect);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return state() == State.AWAKE ? SoundEvents.AMETHYST_BLOCK_RESONATE : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STONE_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DEEPSLATE_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }
}
