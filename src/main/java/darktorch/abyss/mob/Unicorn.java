package darktorch.abyss.mob;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.Slabs;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Very rare, on Chesed's meadows. It watches your hands: a weapon out within sixteen blocks gets three seconds of stamping, and
 * then it's gone across the open air, and won't have you near it for ten minutes. Struck, it fights. Fed blue lotus by someone who
 * has never killed one, it stays, and gives up its bridle.
 */
public class Unicorn extends GevurahBeasts.Beast implements net.minecraft.world.entity.PlayerRideableJumping {
    /** What it's at. Everything but grazing is something the eye has to follow from its start. */
    public enum Does { GRAZES, STAMPS, GALLOPS, BOWS, CHARGES, GORES }

    private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(Unicorn.class, EntityDataSerializers.INT);
    /** Ticks of empty air it may still gallop on, ridden. */
    private static final EntityDataAccessor<Integer> AIR = SynchedEntityData.defineId(Unicorn.class, EntityDataSerializers.INT);
    /** The Unicorn's Bridle: 4 seconds on air, 2 on ground to have it again; how fast it runs on air; how slowly it falls after. */
    public static final int AIR_RUN = 80, GROUND_AGAIN = 40;
    private static final double AIR_PACE = 0.5, FALLS = -0.12;
    /** Which bridle calls it, and who may ride it. */
    public @Nullable UUID bond, rider;
    private int grounded;
    private float jumpPending;
    public static final int STAMP = 60, BOW = 68, GORE = 21, DIES = 64;
    /** When the horn arrives, how hard, and how long it stays angry after the last blow. */
    private static final int LANDS = 7, ANGER = 400;
    private static final float HORN = 14;
    private static final double SEES = 16, LEAVES = 80, FAST = 0.6;
    private static final int SHUNS = 12_000, WITHDRAWN = 72_000, FED = 5, OWED = 6;
    /** On the player, and kept through death: they've killed one. */
    private static final String SLEW = "darktorch_slew_unicorn";

    private final Map<UUID, Long> shunned = new HashMap<>();
    private @Nullable Player warned;
    private Vec3 to = Vec3.ZERO, way = Vec3.ZERO;
    private int at, fed, angry, rest;
    /** Whoever struck it once, and what they owe it for that. */
    private final java.util.Set<UUID> scars = new java.util.HashSet<>();
    private boolean tame;
    /** The tick what it's doing began, on whichever side is asked. */
    public int since;

    public Unicorn(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DOES, 0);
        builder.define(AIR, AIR_RUN);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DOES.equals(key)) since = tickCount;
    }

    public Does does() {
        return Does.values()[entityData.get(DOES)];
    }

    public boolean tame() {
        return tame;
    }

    /** Called by its bridle: tame, and it lets the caller up. */
    public void called(Player by, UUID bond) {
        tame = true;
        this.bond = bond;
        rider = by.getUUID();
        setPersistenceRequired();
    }

    private void now(Does what) {
        entityData.set(DOES, what.ordinal());
        since = tickCount;
        at = 0;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override
            public boolean canUse() {
                return does() == Does.GRAZES && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return does() == Does.GRAZES && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 14));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    // ---- Your hands ----

    /** A weapon is what's made for killing. Tools don't frighten it. */
    public static boolean armed(Player p) {
        return weapon(p.getMainHandItem()) || weapon(p.getOffhandItem());
    }

    private static boolean weapon(ItemStack s) {
        return s.is(ItemTags.SWORDS) || s.is(ItemTags.AXES) || s.is(ItemTags.SPEARS) || s.is(Items.MACE) || s.is(Items.TRIDENT) || s.is(Items.BOW) || s.is(Items.CROSSBOW);
    }

    private static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
    }

    private static boolean slew(Player p) {
        return kept(p).getBooleanOr(SLEW, false);
    }

    private boolean shuns(Player p) {
        return !tame && (slew(p) || shunned.getOrDefault(p.getUUID(), 0L) > level().getGameTime());
    }

    // ---- What it does ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (angry > 0) angry--;
        if (rest > 0) rest--;
        at++;
        if (getControllingPassenger() != null) {
            ridden();
            return;
        }
        grounded = 0;
        entityData.set(AIR, AIR_RUN);
        switch (does()) {
            case GRAZES -> watch(level);
            case STAMPS -> {
                getNavigation().stop();
                if (warned != null) {
                    getLookControl().setLookAt(warned, 30, 30);
                    turn(warned.position().subtract(position()), 12);
                }
                if (at == 12 || at == 26 || at == 40) playSound(SoundEvents.HORSE_GALLOP, 1.2f, 0.7f);
                if (at < STAMP) return;
                if (warned != null && warned.isAlive() && armed(warned) && distanceToSqr(warned) < SEES * SEES * 2) {
                    shunned.put(warned.getUUID(), level.getGameTime() + SHUNS);
                    leave(level, warned.position());
                } else now(Does.GRAZES);
            }
            case GALLOPS -> gallop(level);
            case BOWS -> {
                getNavigation().stop();
                if (at >= BOW) now(Does.GRAZES);
            }
            case CHARGES -> charge(level);
            case GORES -> {
                if (at == LANDS) gore(level);
                setDeltaMovement(getDeltaMovement().multiply(0.7, 1, 0.7));
                if (at >= GORE) {
                    rest = 25;
                    now(Does.GRAZES);
                }
            }
        }
    }

    private void watch(ServerLevel level) {
        if (angry > 0) {
            LivingEntity by = getLastHurtByMob();
            if (by != null && by.isAlive() && by.level() == level && distanceToSqr(by) < 32 * 32 && (!(by instanceof Player p) || AbyssRules.canHurt(p))) {
                getNavigation().stop();
                getLookControl().setLookAt(by, 40, 40);
                turn(by.position().subtract(position()), 14);
                if (rest == 0) {
                    way = by.position().subtract(position()).normalize();
                    playSound(SoundEvents.HORSE_ANGRY, 1.6f, 0.7f);
                    now(Does.CHARGES);
                }
                return;
            }
        }
        if (tickCount % 5 != 0 || tame) return;
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(SEES), AbyssRules::canHurt)) {
            if (distanceToSqr(p) > SEES * SEES) continue;
            if (shuns(p)) {
                leave(level, p.position());
                return;
            }
            if (!armed(p) || !hasLineOfSight(p)) continue;
            warned = p;
            playSound(SoundEvents.HORSE_BREATHE, 1.6f, 0.6f);
            now(Does.STAMPS);
            return;
        }
    }

    private void turn(Vec3 to, float most) {
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), yaw, most));
        yBodyRot = getYRot();
    }

    /** Off over the edge, to another island if there's one far enough away, and in any case to somewhere else. */
    private void leave(ServerLevel level, Vec3 from) {
        Vec3 off = position().subtract(from).multiply(1, 0, 1).normalize();
        if (off.lengthSqr() < 0.5) off = Vec3.directionFromRotation(0, getYRot());
        to = position().add(off.scale(LEAVES));
        if (level.dimension() == Abyss.LEVEL && Slabs.slabAt(getBlockX(), getBlockZ()) == AbyssMap.CHESED) {
            Vec3 v = Slabs.virtual(position()), shift = position().subtract(v);
            double best = Double.MAX_VALUE;
            for (AbyssMap.Island i : AbyssLight.map(level).islands(AbyssMap.CHESED, v.x - 180, v.z - 180, v.x + 180, v.z + 180, v.y - 60, v.y + 60)) {
                double dx = i.x() - v.x, dz = i.z() - v.z, d = Math.hypot(dx, dz), ahead = (dx * off.x + dz * off.z) / Math.max(1, d);
                if (d - i.r() * 0.5 < 64 || i.r() < 10) continue;
                double worth = d - ahead * 60;
                if (worth >= best) continue;
                best = worth;
                to = new Vec3(i.x() + shift.x, i.y() + 3, i.z() + shift.z);
            }
        }
        getNavigation().stop();
        playSound(SoundEvents.HORSE_ANGRY, 2, 0.8f);
        now(Does.GALLOPS);
    }

    private void gallop(ServerLevel level) {
        Vec3 left = to.subtract(position()), flat = left.multiply(1, 0, 1);
        if (at > 400 || flat.length() < 4 || at > 60 && !AbyssRules.ready(level, BlockPos.containing(position().add(flat.normalize().scale(8))))) {
            // It's far beyond you by now. What nobody can see any more needn't arrive.
            if (at > 400 || flat.length() >= 4) discard();
            else now(Does.GRAZES);
            return;
        }
        turn(flat, 15);
        double up = Math.clamp(left.y / Math.max(10, flat.length()) * FAST * 1.5, -0.35, 0.35);
        // Whatever's in the way, it goes over.
        if (horizontalCollision) up = 0.6;
        Vec3 wish = flat.normalize().scale(Math.min(FAST, 0.15 + at * 0.05)).add(0, up, 0);
        setDeltaMovement(getDeltaMovement().lerp(wish, 0.3));
        needsSync = true;
        fallDistance = 0;
        hooves(level);
    }

    private void hooves(ServerLevel level) {
        if (at % 5 == 0) playSound(onGround() ? SoundEvents.HORSE_GALLOP : SoundEvents.WOOL_STEP, 1, onGround() ? 0.9f : 1.3f);
        if (!onGround() && at % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 2, 0.3, 0.05, 0.3, 0.01);
    }

    private void charge(ServerLevel level) {
        LivingEntity by = getLastHurtByMob();
        // It bends towards you as it comes, and only a little: step aside late.
        if (by != null) way = way.lerp(by.position().subtract(position()).normalize(), 0.06).normalize();
        turn(way, 20);
        setDeltaMovement(getDeltaMovement().lerp(way.scale(Math.min(FAST, 0.1 + at * 0.06)).add(0, horizontalCollision ? 0.4 : 0, 0), 0.4));
        needsSync = true;
        fallDistance = 0;
        hooves(level);
        if (by != null && by.distanceToSqr(this) < 3.2 * 3.2 && by.position().subtract(position()).normalize().dot(way) > 0.5) {
            now(Does.GORES);
            return;
        }
        if (at > 50) {
            rest = 20;
            now(Does.GRAZES);
        }
    }

    private void gore(ServerLevel level) {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot()), tip = position().add(ahead.scale(2)).add(0, 1.2, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3), e -> e != this && e.isAlive() && (!(e instanceof Player p) || AbyssRules.canHurt(p)))) {
            if (e.getBoundingBox().getCenter().distanceTo(tip) > 2.2) continue;
            if (!e.hurtServer(level, damageSources().mobAttack(this), HORN)) continue;
            // A horn that cures poison takes the good with the bad.
            for (var effect : e.getActiveEffects().stream().filter(x -> x.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL).map(MobEffectInstance::getEffect).toList()) e.removeEffect(effect);
            e.push(ahead.x * 0.5, 0.75, ahead.z * 0.5);
            e.needsSync = true;
            level.sendParticles(ParticleTypes.CRIT, tip.x, tip.y, tip.z, 14, 0.2, 0.3, 0.2, 0.3);
            playSound(SoundEvents.GOAT_RAM_IMPACT, 1.4f, 0.8f);
        }
    }

    // ---- Ridden ----

    /** Its rider, if it's let one up: whoever its bridle called it for, or whoever tamed it when the bridle was already out. */
    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p && p.getUUID().equals(rider) ? p : super.getControllingPassenger();
    }

    public int airLeft() {
        return entityData.get(AIR);
    }

    /** Server side, each tick it's ridden: air is spent off the ground, and comes back after 2 seconds on it. */
    public void ridden() {
        if (does() != Does.GRAZES) now(Does.GRAZES);
        getNavigation().stop();
        if (onGround()) {
            if (++grounded >= GROUND_AGAIN) entityData.set(AIR, AIR_RUN);
        } else {
            grounded = 0;
            if (airLeft() > 0) entityData.set(AIR, airLeft() - 1);
        }
    }

    @Override
    protected void tickRidden(Player controller, Vec3 input) {
        super.tickRidden(controller, input);
        setRot(controller.getYRot(), controller.getXRot() * 0.5f);
        yRotO = yBodyRot = yHeadRot = getYRot();
        Vec3 v = getDeltaMovement();
        if (onGround()) {
            if (jumpPending > 0) {
                setDeltaMovement(v.x, 0.9 * jumpPending, v.z);
                needsSync = true;
            }
            jumpPending = 0;
        } else if (airLeft() > 0) {
            // On air: it holds its height and runs as you look.
            Vec3 ahead = input.z > 0 ? Vec3.directionFromRotation(0, getYRot()).scale(AIR_PACE) : v.multiply(0.9, 0, 0.9);
            setDeltaMovement(ahead.x, Math.max(v.y, 0), ahead.z);
        } else if (v.y < FALLS) setDeltaMovement(v.x, FALLS, v.z);
    }

    @Override
    protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
        float forward = controller.zza;
        return new Vec3(controller.xxa * 0.5f, 0, forward <= 0 ? forward * 0.25f : forward);
    }

    @Override
    protected float getRiddenSpeed(Player controller) {
        return (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 1.5f;
    }

    @Override
    public void onPlayerJump(int amount) {
        jumpPending = amount <= 0 ? 0 : getPlayerJumpPendingScale(amount);
    }

    @Override
    public boolean canJump() {
        return true;
    }

    @Override
    public void handleStartJump(int scale) {}

    @Override
    public void handleStopJump() {}

    /** Oil and shock don't stop it. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(darktorch.abyss.ChesedStorms.OILED) && !effect.is(darktorch.abyss.ChesedStorms.SHOCKED) && super.canBeAffected(effect);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 side = Vec3.directionFromRotation(0, getYRot() + 90).scale(1.4);
        return position().add(side);
    }

    /** Mounting: an empty hand, and you're the one it lets up. */
    private boolean mounts(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty() || !player.getUUID().equals(rider) || isVehicle() || player.isSecondaryUseActive() || does() != Does.GRAZES || angry > 0) return false;
        if (!level().isClientSide()) player.startRiding(this);
        return true;
    }

    // ---- Blue lotus ----

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (tame && mounts(player, hand)) return InteractionResult.SUCCESS;
        if (!held.is(AbyssBlocks.BLUE_LOTUS.get().asItem()) || does() != Does.GRAZES || angry > 0) return super.mobInteract(player, hand);
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (armed(player) || shuns(player)) return InteractionResult.FAIL;
        held.consume(1, player);
        playSound(SoundEvents.HORSE_EAT, 1, 0.8f);
        heal(20);
        turn(player.position().subtract(position()), 180);
        now(Does.BOWS);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getEyeY(), getZ(), 6, 0.6, 0.4, 0.6, 0);
        if (tame || ++fed < (scars.contains(player.getUUID()) ? OWED : FED)) return InteractionResult.SUCCESS_SERVER;
        tame = true;
        setPersistenceRequired();
        level.sendParticles(ParticleTypes.HEART, getX(), getEyeY(), getZ(), 9, 0.7, 0.5, 0.7, 0);
        // One bridle in the world. A second unicorn has only its company to give.
        Item bridle = BuiltInRegistries.ITEM.getOptional(DarkTorchMod.id("unicorns_bridle")).orElse(null);
        rider = player.getUUID();
        if (bridle != null && RelicRegister.of(level).claim(bridle)) {
            ItemStack b = RelicRegister.of(level).again(bridle);
            darktorch.relic.UnicornsBridle.bind(b, this);
            spawnAtLocation(level, b);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    // ---- Struck ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean hurt = super.hurtServer(level, source, damage);
        if (!hurt || !(source.getEntity() instanceof LivingEntity by)) return hurt;
        if (by instanceof ServerPlayer p) {
            if (isAlive() && Blows.fair(p) && !p.isFakePlayer() && darktorch.fight.AtBay.of(level, this, p) != null) {
                if (level.dimension() == Abyss.LEVEL) ChesedStorms.withdraw(p, WITHDRAWN);
                return true;
            }
            tame = false;
            shunned.put(p.getUUID(), level.getGameTime() + SHUNS);
            if (level.dimension() == Abyss.LEVEL) ChesedStorms.withdraw(p, WITHDRAWN);
        }
        angry = ANGER;
        if (isAlive() && (does() == Does.BOWS || does() == Does.STAMPS || does() == Does.GALLOPS)) now(Does.GRAZES);
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel l && bond != null) darktorch.relic.UnicornsBridle.died(l, this);
        if (!(level() instanceof ServerLevel level) || !(source.getEntity() instanceof ServerPlayer p)) return;
        slain(level, this, java.util.Set.of(p.getUUID()));
    }

    /** One's dead, and everyone who had a hand in it will never have the bridle. */
    public static void slain(ServerLevel level, LivingEntity it, java.util.Set<UUID> by) {
        for (UUID u : by) if (level.getPlayerByUUID(u) instanceof ServerPlayer p) {
            CompoundTag kept = kept(p);
            kept.putBoolean(SLEW, true);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
            darktorch.relic.UnicornsBridle.fallsApart(level, p);
        }
        if (RelicRegister.of(level).claim(Relics.ALICORN.get())) it.spawnAtLocation(level, RelicRegister.of(level).again(Relics.ALICORN.get()));
    }

    /** One that was fought and lived: as hurt as it is, and dearer to whoever hurt it. */
    public static void scarred(ServerLevel level, LivingEntity was, float left, java.util.Set<UUID> by) {
        Unicorn u = ChesedBeasts.UNICORN.get().create(level, net.minecraft.world.entity.EntitySpawnReason.CONVERSION);
        if (u == null) return;
        u.snapTo(was.getX(), was.getY(), was.getZ(), was.getYRot(), 0);
        u.setHealth(Math.max(1, u.getMaxHealth() * left));
        u.scars.addAll(by);
        level.addFreshEntity(u);
    }

    /** It takes a long time to lie down. */
    @Override
    protected void tickDeath() {
        if (++deathTime < DIES || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, net.minecraft.world.entity.EntityEvent.POOF);
        remove(RemovalReason.KILLED);
    }

    /** Lightning has never struck one. */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {}

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean isNoGravity() {
        return isAlive() && (does() == Does.GALLOPS || does() == Does.CHARGES && !onGround());
    }

    @Override
    public boolean causeFallDamage(double distance, float by, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !tame && super.removeWhenFarAway(distance);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("fed", fed);
        output.store("scars", net.minecraft.core.UUIDUtil.CODEC.listOf(), java.util.List.copyOf(scars));
        output.putBoolean("tame", tame);
        output.storeNullable("bond", net.minecraft.core.UUIDUtil.CODEC, bond);
        output.storeNullable("rider", net.minecraft.core.UUIDUtil.CODEC, rider);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        fed = input.getIntOr("fed", 0);
        input.read("scars", net.minecraft.core.UUIDUtil.CODEC.listOf()).ifPresent(scars::addAll);
        tame = input.getBooleanOr("tame", false);
        bond = input.read("bond", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        rider = input.read("rider", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return does() == Does.GRAZES ? SoundEvents.HORSE_BREATHE : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.65f;
    }

    // ---- Where one is ----

    /** Which meadows have had theirs lately, by the island's own number. */
    private static final Map<Long, Long> CAME = new HashMap<>();
    private static final int AGAIN = 24_000;

    /** One meadow in three has one, and once it's come it's a day before another does. */
    static void appear(ServerLevel level, AbyssMap.Island i, double dx, double dz, ServerPlayer near) {
        if (i.kind() != AbyssMap.Kind.MEADOW || AbyssMap.unit(i.hash(), 101) > 0.34 || CAME.getOrDefault(i.hash(), -(long) AGAIN) + AGAIN > level.getGameTime()) return;
        var r = level.getRandom();
        double a = r.nextDouble() * Math.PI * 2, d = i.r() * 0.6 * Math.sqrt(r.nextDouble());
        BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(i.x() + dx + Math.cos(a) * d, i.y() + 8, i.z() + dz + Math.sin(a) * d), 14);
        if (at == null || near.distanceToSqr(Vec3.atCenterOf(at)) < 24 * 24) return;
        if (ChesedBeasts.UNICORN.get().spawn(level, at, net.minecraft.world.entity.EntitySpawnReason.NATURAL) != null) CAME.put(i.hash(), level.getGameTime());
    }

    /** For the game's own end: another world's meadows are others. */
    public static void clear() {
        CAME.clear();
    }
}
