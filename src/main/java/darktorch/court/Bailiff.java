package darktorch.court;

import darktorch.abyss.mob.SquareOn;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * The Bailiff, an armoured officer of Gevurah's court (gevurah-boss-trial.md section 1). He detains; he does not duel. His left arm
 * ends in a hooked chain: he whirls it for a second, fixes his aim at 0.7 s with a stamp, throws, and drags whoever it takes to within
 * 8 blocks, stakes them at his feet, and walks in with his cudgel. A creature caught in your place becomes his prisoner instead.
 * Half the time, in place of a blow on someone his stake holds, he takes the chain in both hands and hauls them 3 blocks to him
 * (boss-behaviour-pass-2026-12-25.md, the Bailiff).
 */
public class Bailiff extends Monster {
    public static final float HEALTH = 50, HOOK_HEARTS = 2, CUDGEL_HEARTS = 3;
    public static final double RANGE = 20, DRAG_TO = 8, CUDGEL_REACH = 3, SHOVE = 3;
    public static final int WHIRL = 20, FIX = 14, STAKING = 12, HALT = 16, MISS_WAIT = 80, AFTER_CHAIN = 120, PRISONER_TICKS = 200,
            DRAG_MOST = 40, CUDGEL_WAIT = 30, SHIELD_TORN = 100, HAUL_WARN = 16;
    public static final double HAUL = 3;

    public static final int WALK = 0, WHIRLING = 1, THROWN = 2, DRAGGING = 3, KNEELING = 4, HALTING = 5, SWINGING = 6, HAULING = 7;

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(Bailiff.class, EntityDataSerializers.INT);
    /** Who the hook holds while he drags them in, for the chain's picture. */
    private static final EntityDataAccessor<Integer> DATA_HELD = SynchedEntityData.defineId(Bailiff.class, EntityDataSerializers.INT);
    /** His iron hand is nailed to a stake somewhere, so his arm is bare. */
    private static final EntityDataAccessor<Boolean> DATA_BARE = SynchedEntityData.defineId(Bailiff.class, EntityDataSerializers.BOOLEAN);
    /** Ticks he takes to come down when he dies. */
    private static final int DYING = 50;

    private int actionTicks, actionStart, seen, lastAction, lastActionAge;
    private long nextThrow, nextCudgel, prisonerUntil;
    private Vec3 aim;
    @Nullable private LivingEntity held, prisoner;
    @Nullable private Stake stake;
    private boolean testHold;

    public Bailiff(EntityType<? extends Bailiff> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 14).add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.ATTACK_DAMAGE, 1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, WALK);
        builder.define(DATA_HELD, -1);
        builder.define(DATA_BARE, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        // His armour and his cudgel are part of him.
    }

    public int action() { return entityData.get(DATA_ACTION); }
    public float actionAge(float partial) { return tickCount - actionStart + partial; }

    @Nullable
    public Entity held() {
        int id = entityData.get(DATA_HELD);
        return id < 0 ? null : level().getEntity(id);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!DATA_ACTION.equals(key)) return;
        lastAction = seen;
        lastActionAge = tickCount - actionStart;
        seen = action();
        actionStart = tickCount;
    }

    /** For drawing: what he did before this and for how long, and whether his hand is off his arm. */
    public int lastAction() { return lastAction; }
    public int lastActionAge() { return lastActionAge; }
    public boolean bare() { return entityData.get(DATA_BARE); }

    /** So much iron takes a while to come down. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < DYING || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    private void act(int a) {
        entityData.set(DATA_ACTION, a);
        actionTicks = 0;
        actionStart = tickCount;
    }

    /** Where the chain leaves his left hand. */
    public Vec3 hand() {
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        return position().add(Math.cos(yaw) * 0.45, getBbHeight() * 0.75, Math.sin(yaw) * 0.45);
    }

    /** Where he drives his stake in: before him and to his right, under the blow of his cudgel. */
    Vec3 stakeAt() {
        float yaw = yBodyRot * Mth.DEG_TO_RAD, sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        return position().add(-sin * 1.6 - cos * 0.5, 0, cos * 1.6 - sin * 0.5);
    }

    /** Turns all of him one way, not only his head: his throw and his blow go where his body points. */
    private void face(Vec3 at) {
        getLookControl().setLookAt(at);
        Vec3 d = at.subtract(position());
        if (d.horizontalDistanceSqr() < 0.01) return;
        setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 30));
        yBodyRot = yHeadRot = getYRot();
    }

    /** Whom he works on: his prisoner first, else his target. */
    @Nullable
    private LivingEntity focus() {
        if (prisoner != null && prisoner.isAlive()) return prisoner;
        LivingEntity t = getTarget();
        return t != null && t.isAlive() ? t : null;
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        actionTicks++;
        long now = level.getGameTime();
        if (prisoner != null && (!prisoner.isAlive() || now >= prisonerUntil)) {
            if (stake != null && stake.prisoner() == prisoner) stake.snap(level);
            prisoner = null;
        }
        entityData.set(DATA_BARE, stake != null && !stake.isRemoved());
        if (testHold && action() == WALK) return;
        LivingEntity f = focus();
        switch (action()) {
            case WALK -> walk(level, f, now);
            case WHIRLING -> whirl(level, now);
            case THROWN -> {
                getNavigation().stop();
                if (aim != null) face(aim);
                if (actionTicks > BailiffHook.FLIGHT + 10) missed();
            }
            case DRAGGING -> drag(level);
            case KNEELING -> kneel(level);
            case HALTING -> {
                getNavigation().stop();
                if (f != null) face(f.getEyePosition());
                if (actionTicks >= HALT) swingCudgel(level, f, now);
            }
            case SWINGING -> {
                if (actionTicks >= 6) act(WALK);
            }
            case HAULING -> {
                getNavigation().stop();
                if (f != null) face(f.getEyePosition());
                if (actionTicks >= HAUL_WARN) haul(level, f, now);
            }
            default -> act(WALK);
        }
    }

    private void walk(ServerLevel level, @Nullable LivingEntity f, long now) {
        if (f == null) return;
        double d = distanceTo(f);
        getLookControl().setLookAt(f);
        if (d <= CUDGEL_REACH && now >= nextCudgel) {
            act(HALTING);
            level.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.HOSTILE, 1.2f, 0.6f);
            return;
        }
        boolean armBare = stake != null && !stake.isRemoved();
        // The haul: the one his stake holds, out of the cudgel's reach. He turns side-on, takes the chain in both hands, and yanks.
        if (armBare && stake.prisoner() == f && d > CUDGEL_REACH + 0.5 && d <= DRAG_TO + 1 && now >= nextCudgel && getRandom().nextBoolean()) {
            act(HAULING);
            entityData.set(DATA_HELD, f.getId());
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.4f, 0.6f);
            return;
        }
        if (!armBare && prisoner == null && now >= nextThrow && d <= RANGE && d > CUDGEL_REACH + 1 && hasLineOfSight(f) && Stake.chainable(level, f)) {
            act(WHIRLING);
            aim = null;
            return;
        }
        if (tickCount % 10 == 0) getNavigation().moveTo(f, 1.0);
    }

    /** A second's whirl overhead with a rising whirr; at 0.7 s a stamp, the whirr cuts out, and his aim is fixed; at 1.0 s he throws. */
    private void whirl(ServerLevel level, long now) {
        getNavigation().stop();
        LivingEntity t = focus();
        if (t == null) {
            act(WALK);
            return;
        }
        face(aim == null ? t.getEyePosition() : aim);
        if (actionTicks < FIX && actionTicks % 3 == 0)
            level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.9f, 0.6f + actionTicks * 0.06f);
        if (actionTicks == FIX) {
            aim = aimAt(t);
            level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_STEP, SoundSource.HOSTILE, 1.4f, 0.7f);
        }
        if (actionTicks >= WHIRL && aim != null) {
            BailiffHook.thrown(level, this, aim);
            act(THROWN);
        }
    }

    /** Where to throw: at their middle, and against someone in the air, where they will be when the hook arrives. */
    public Vec3 aimAt(LivingEntity t) {
        Vec3 at = t.position().add(0, t.getBbHeight() * 0.55, 0);
        if (!t.onGround()) at = at.add(t.getDeltaMovement().scale(hand().distanceTo(at) / BailiffHook.SPEED));
        return at;
    }

    /** Where the hook is aimed, once fixed; for tests. */
    @Nullable
    public Vec3 aim() {
        return aim;
    }

    /** The hook flew wide, or hit a wall: 4 s before he can throw again. */
    void missed() {
        if (action() == THROWN) act(WALK);
        nextThrow = level().getGameTime() + MISS_WAIT;
    }

    /** The hook has taken someone. A raised shield catches it; otherwise 2 hearts, and he drags them in. */
    void caught(LivingEntity e, Vec3 flying) {
        if (!(level() instanceof ServerLevel level) || action() != THROWN) return;
        if (e instanceof Player p && p.isBlocking() && p.getLookAngle().dot(flying) < 0) {
            ItemStack shield = p.getItemBlockingWith();
            if (shield != null) p.getCooldowns().addCooldown(shield, SHIELD_TORN);
            p.stopUsingItem();
            level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1f, 0.8f);
            missed();
            return;
        }
        if (!Stake.chainable(level, e)) {
            missed();
            return;
        }
        e.hurtServer(level, damageSources().mobAttack(this), hearts(e, HOOK_HEARTS));
        level.playSound(null, e.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.4f, 0.6f);
        held = e;
        entityData.set(DATA_HELD, e.getId());
        if (!(e instanceof Player)) {
            // He wants a prisoner: this one will do.
            prisoner = e;
            prisonerUntil = level.getGameTime() + PRISONER_TICKS;
        }
        act(DRAGGING);
    }

    /** Along the ground to within 8 blocks; across a gap or lava, the hand lets go. */
    private void drag(ServerLevel level) {
        getNavigation().stop();
        if (held == null || !held.isAlive()) {
            letGo();
            return;
        }
        face(held.getEyePosition());
        double d = distanceTo(held);
        if (d <= DRAG_TO || actionTicks > DRAG_MOST) {
            act(KNEELING);
            return;
        }
        if (gapBetween(level, held)) {
            letGo();
            return;
        }
        Vec3 in = position().subtract(held.position());
        Vec3 flat = new Vec3(in.x, 0, in.z).normalize().scale(0.6);
        held.setDeltaMovement(flat.x, Math.min(held.getDeltaMovement().y, 0.1), flat.z);
        held.needsSync = true;
    }

    /** Whether open air or lava lies along the ground between them. */
    public boolean gapBetween(Level level, Entity e) {
        Vec3 a = e.position(), b = position();
        int steps = (int) Math.ceil(a.distanceTo(b));
        for (int i = 1; i < steps; i++) {
            Vec3 at = a.lerp(b, i / (double) steps);
            BlockPos feet = BlockPos.containing(at.x, Math.min(a.y, b.y) + 0.1, at.z);
            if (level.getFluidState(feet).is(FluidTags.LAVA) || level.getFluidState(feet.below()).is(FluidTags.LAVA)) return true;
            boolean ground = false;
            for (int down = 1; down <= 3 && !ground; down++) ground = !level.getBlockState(feet.below(down)).getCollisionShape(level, feet.below(down)).isEmpty();
            if (!ground) return true;
        }
        return false;
    }

    private void letGo() {
        held = null;
        entityData.set(DATA_HELD, -1);
        if (prisoner != null && stake == null) prisoner = null;
        act(WALK);
        nextThrow = level().getGameTime() + MISS_WAIT;
    }

    /** Down on one knee, one blow on a stake at his feet: the chain holds. */
    private void kneel(ServerLevel level) {
        getNavigation().stop();
        if (held == null || !held.isAlive()) {
            letGo();
            return;
        }
        face(held.getEyePosition());
        if (distanceTo(held) > DRAG_TO + 0.5) {
            Vec3 in = position().subtract(held.position());
            held.setDeltaMovement(new Vec3(in.x, 0, in.z).normalize().scale(0.4));
            held.needsSync = true;
        }
        if (actionTicks >= STAKING) {
            stake = Stake.driven(level, this, held);
            held = null;
            entityData.set(DATA_HELD, -1);
            act(WALK);
        }
    }

    /** His stake has gone: he winds the hand back in, and can't throw for 6 s. */
    void unchained(Stake s) {
        if (s != stake) return;
        stake = null;
        if (prisoner != null && s.prisoner() == prisoner) prisoner = null;
        nextThrow = level().getGameTime() + AFTER_CHAIN;
    }

    /** Hearts are a player's in full netherite; a creature takes them as plain hearts, so a ram taken in your place lives to be beaten. */
    static float hearts(LivingEntity e, float hearts) {
        return e instanceof Player ? Judgment.raw(hearts) : hearts * 2;
    }

    /** The haul: 3 blocks along the floor toward him, a set distance whatever armour says. No harm of its own; the cudgel comes next. */
    private void haul(ServerLevel level, @Nullable LivingEntity f, long now) {
        entityData.set(DATA_HELD, -1);
        nextCudgel = now + 10;
        act(WALK);
        // Whoever his stake holds: that is who the chain is on.
        if (stake != null && !stake.isRemoved() && stake.prisoner() instanceof LivingEntity held) f = held;
        if (f == null) return;
        Vec3 in = position().subtract(f.position()).multiply(1, 0, 1);
        if (in.lengthSqr() < 0.01) return;
        hauls++;
        // About 3 blocks: a push of 0.75 a tick slows to a stop over about four.
        Vec3 pull = in.normalize().scale(Math.min(HAUL, in.length() - 1.5) * 0.25);
        f.setDeltaMovement(pull.x, 0.2, pull.z);
        f.needsSync = true;
        level.playSound(null, f.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.2f, 0.7f);
    }

    /** "Halt": the chain arm out flat, then the cudgel. 3 hearts and a shove of 3 blocks. */
    private void swingCudgel(ServerLevel level, @Nullable LivingEntity f, long now) {
        act(SWINGING);
        swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        nextCudgel = now + CUDGEL_WAIT;
        if (f == null || distanceTo(f) > CUDGEL_REACH + 0.5) return;
        f.hurtServer(level, damageSources().mobAttack(this), hearts(f, CUDGEL_HEARTS));
        Vec3 away = f.position().subtract(position());
        Vec3 flat = new Vec3(away.x, 0, away.z).normalize();
        // A set distance, whatever armour says.
        f.setDeltaMovement(flat.x * 0.55, 0.32, flat.z * 0.55);
        f.needsSync = true;
        level.playSound(null, f.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6f, 0.5f);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // Armour that clanks, heard from 24 blocks.
        playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.5f, 0.7f + random.nextFloat() * 0.1f);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (stake != null && level() instanceof ServerLevel level) stake.snap(level);
        super.remove(reason);
    }

    // ---- For the tests ----

    /** Stops him choosing on his own, so a test can do one thing at a time. */
    public void hold(boolean held) { testHold = held; }
    /** Begins the whirl at once, at his target. */
    public void whirlNow() { act(WHIRLING); aim = null; }
    /** Begins the haul at once, on whoever his stake holds. */
    public void haulNow() { act(HAULING); }
    /** How many times he has hauled, for the tests. */
    public int hauls() { return hauls; }
    private int hauls;
    @Nullable public Stake stake() { return stake; }
    /** Chains this one at his feet at once, as if the hook had taken them. */
    public Stake chainNow(LivingEntity who) {
        stake = Stake.driven((ServerLevel) level(), this, who);
        return stake;
    }
    @Nullable public LivingEntity prisoner() { return prisoner; }
    public long nextThrow() { return nextThrow; }
    public boolean ready(Level level) { return level.getGameTime() >= nextThrow; }
}
