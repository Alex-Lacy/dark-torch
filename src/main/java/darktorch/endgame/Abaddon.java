package darktorch.endgame;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.ModParticles;
import darktorch.abyss.mob.SquareOn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import darktorch.boss.Routines;
import darktorch.boss.Routines.Choice;
import darktorch.boss.Routines.Memory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Abaddon, the Fallen Ophanim: an angel of light that drank the dark. A black, winged angel hangs inside
 * three burning wheels full of eyes; it fights with the light it stole. Called down by pressing a Micro
 * Sun into a Corrupted Singularity, at a spot that becomes its Sanctum.
 *
 * <p>The fight, in three phases (see the design doc for the reasoning):
 * <ul>
 * <li><b>The Wheels Turn</b> (100% to 65%): Searing Gaze (a telegraphed beam, dodged by strafing or
 *     cover) and Ember Wheel (a spiral of fireballs in a tilted plane).</li>
 * <li><b>Eclipse</b> (65% to 30%): it goes dark (a blackout pulse, then an abyssal core round it).
 *     Watching Eyes tear off the wheels and shield it until they die; a second set tears off at 45%.
 *     Fall From Grace: it dives, its shockwaves must be jumped, and it lies Grounded (vulnerable).</li>
 * <li><b>Judgement</b> (30% to 0%): Sunfall (marked spots, pillars of fire, then Exhausted and
 *     vulnerable), Abyssal Pull, and three gazes at once.</li>
 * </ul>
 * Each of its moves has a second form, which waits until the plain one has been met: the Sweep (a gaze dragged across), the Level
 * Wheel (jumped, not dodged), the Stoop (a fall that lifts straight off again), the Corona (stand still) and the Casting Out (the pull,
 * outward). It goes from mood to mood, and a mood says how it moves, whom it minds and what it leans to, never what comes next.
 * Its numbers are in {@code boss_routines/abaddon.json}.
 *
 * <p>Health scales with the fighters present, by taking a smaller share of each blow (and at once when someone new
 * lands a hit); phases are
 * gated (a big hit can't skip one); after ten minutes it enrages. Nothing hurts it from outside the range
 * it counts fighters in. Left alone it slowly mends, and if everyone leaves for a minute it ascends and
 * gives the Micro Sun back.
 */
public class Abaddon extends Monster {
    // ---- Tuning ----
    public static final double HEALTH = 800, HEALTH_PER_FIGHTER = 400;
    public static final int MAX_FIGHTERS = 4;
    public static final double FIGHTER_RANGE = 40, LEASH = 20, BAR_RANGE = 56;
    public static final float MAX_HIT = 40f;
    public static final float ECLIPSE_AT = 0.65f, SECOND_WATCH_AT = 0.45f, JUDGEMENT_AT = 0.30f;
    public static final float SHIELD_TAKEN = 0.25f, WINDOW_TAKEN = 1.5f, SOLAR_BONUS = 1.5f;
    public static final int AWAKEN_TICKS = 100, TRANSITION_TICKS = 60, DEATH_TICKS = 100, WIPE_TICKS = 1200, ENRAGE_AT = 12000;
    /**
     * The magic half of an Ember Wheel fireball (the fireball's own 5 points are fire): it lands first, and the fire
     * then adds only what it has over it, so a hit is still about 5 in all but Fire Resistance stops only half.
     */
    public static final float EMBER_MAGIC = 2.5f;
    /**
     * What each attack does to a player before their own protections. All of these are magic, which passes straight
     * through armour: only Protection enchantments and the Resistance effect lessen them.
     */
    public static final float GAZE_DAMAGE = 8f, WAVE_DAMAGE = 9f, SUNFALL_DAMAGE = 12f, PULL_DAMAGE = 4f, IMPACT_DAMAGE = 10f, RIM_DAMAGE = 3f, LEVEL_DAMAGE = 6f;
    /** Every attack hits harder as the fight goes on: by phase (Wheels, Eclipse, Judgement), and more again enraged. */
    public static final float[] PHASE_FURY = {1.0f, 1.0f, 1.35f, 1.7f};
    public static final float ENRAGED_FURY = 1.25f;
    /** How high over the Sanctum it hovers: low enough to reach with a sword, its burning wheels round it. */
    public static final double HOVER = 2.5, HOVER_JUDGEMENT = 1.8;
    /** Its burning wheels: anyone this close to its middle is set alight and singed. */
    public static final double RIM_REACH = 4.2;
    public static final int LEAVE_TICKS = 80;
    public static final int XP = 1500;
    /**
     * What it leaves in a chest at the Sanctum when it falls (see {@link #rewardDrops}): one Angel Core, plus one more for each
     * of the bonus chances, plus one more at the per-fighter chance for each player who hurt it; two nether stars and a chance at a third; a chance at the Eye of the
     * Ophanim; and a handful of ender eyes, ender pearls and blaze rods, each a uniform roll between its bounds.
     */
    public static final int CORES_BASE = 1;
    public static final float[] BONUS_CORE_CHANCES = {0.75f, 0.5f};
    public static final float CORE_CHANCE_PER_FIGHTER = 0.5f;
    public static final int STARS_BASE = 2;
    public static final float EXTRA_STAR_CHANCE = 0.5f;
    public static final float EYE_OF_THE_OPHANIM_CHANCE = 0.3f;
    public static final int ENDER_EYES_MIN = 3, ENDER_EYES_MAX = 10;
    public static final int ENDER_PEARLS_MIN = 5, ENDER_PEARLS_MAX = 15;
    public static final int BLAZE_RODS_MIN = 3, BLAZE_RODS_MAX = 7;
    /**
     * Left alone (nobody fighting within range), it starts to mend after this many ticks, by this share of its full
     * health a second, up to the top of the phase it is in. So stepping out to eat and coming back is not a way to
     * wear it down. (It still leaves altogether after {@link #WIPE_TICKS}.)
     */
    public static final int MEND_AFTER = 200;
    public static final float MEND_PER_SECOND = 0.005f;

    // ---- Phases and actions (synced, so the renderer can show every tell) ----
    public static final int AWAKENING = 0, WHEELS = 1, ECLIPSE = 2, JUDGEMENT = 3;
    public static final int IDLE = 0, GAZE = 1, EMBERS = 2, RISE = 3, DIVE = 4, GROUNDED = 5, SUNFALL = 6, EXHAUSTED = 7, PULL = 8, TRANSITION = 9;
    /** The second forms, and the beat between two moods. */
    public static final int SWEEP = 10, LEVEL = 11, STOOP_RISE = 12, STOOP = 13, CORONA = 14, CASTING = 15, BEAT = 16;
    /** Its moods. */
    public static final int WATCH = 0, PRESS = 1, WITHDRAW = 2, PUNISH = 3;
    private static final String[] MOODS = {"watch", "press", "withdraw", "punish"};

    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(Abaddon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(Abaddon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GAZE_EYE = SynchedEntityData.defineId(Abaddon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SHIELDED = SynchedEntityData.defineId(Abaddon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ENRAGED = SynchedEntityData.defineId(Abaddon.class, EntityDataSerializers.BOOLEAN);

    /** Gaze tracer and beam colours. */
    static final int GAZE_RED = 0xFF3020, EYE_VIOLET = 0xB060FF;

    // ---- Server state ----
    private BlockPos sanctum;
    private int actionTicks, fightTicks, noFighterTicks, fighters = 1;
    private int fallCd = 120, sunCd = 100, pullCd = 260;
    private boolean secondWatch, gateOff;
    /** Ticks since everyone left and it began to rise away (-1 while it still fights). */
    private int leaving = -1;
    private double orbit;
    private final Set<UUID> damagers = new HashSet<>();
    /** Whoever pressed the micro sun into the singularity (null for a summons from a command or test). */
    @org.jspecify.annotations.Nullable private UUID summoner;

    public void setSummoner(@org.jspecify.annotations.Nullable UUID summoner) {
        this.summoner = summoner;
    }
    private final List<Vec3> aims = new ArrayList<>();
    private final List<LivingEntity> gazeTargets = new ArrayList<>();
    private final List<Vec3> spots = new ArrayList<>();
    private final List<Wave> waves = new ArrayList<>();
    private Vec3 landing;
    private int plane;
    private final Memory<Integer> memory = new Memory<>();
    private int mood = WATCH, moodTicks, moodFor = 200, gap = 30, blocked;
    private boolean freshPhase = true;
    /** Whoever it has turned its whole face to, while it punishes. */
    @org.jspecify.annotations.Nullable private UUID minded;
    /** Where it burns cover away next: whatever last stopped a gaze. */
    @org.jspecify.annotations.Nullable private Vec3 cover;
    private final Map<UUID, Trail> trails = new HashMap<>();
    private final List<Blow> blows = new ArrayList<>();
    private final Set<UUID> swept = new HashSet<>();
    private final List<Vec3> wall = new ArrayList<>();

    /** Where one of the fighters has lately been, every half second for six. */
    private static final class Trail {
        final ArrayDeque<Vec3> at = new ArrayDeque<>();
        Vec3 last, speed = Vec3.ZERO;

        void step(ServerPlayer p) {
            Vec3 now = p.position();
            if (last != null) speed = now.subtract(last).horizontal();
            last = now;
            if (p.tickCount % 10 != 0) return;
            at.addFirst(now);
            while (at.size() > 13) at.removeLast();
        }

        /** How far they've gone in the last three seconds. */
        double gone() {
            double all = 0;
            Vec3 before = null;
            int k = 0;
            for (Vec3 v : at) {
                if (before != null) all += v.distanceTo(before);
                before = v;
                if (++k > 6) break;
            }
            return all;
        }

        /** Whether they've stood on one spot for six. */
        boolean rooted() {
            if (at.size() < 13) return false;
            for (Vec3 v : at) if (v.distanceToSqr(at.peekFirst()) > 2.25) return false;
            return true;
        }
    }

    /** What somebody lately took off it. */
    private record Blow(int when, UUID by, float much) {}
    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.darktorch.abaddon"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);

    // ---- Client state, for the renderer ----
    private int actionStart;
    public float spin, spinO, align, alignO, eclipse, eclipseO, heat, heatO;

    public Abaddon(EntityType<? extends Abaddon> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 0;
        setPersistenceRequired();
        bar.setVisible(false);
    }

    // ---------------------------------------------------------------- synced data

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, AWAKENING);
        builder.define(DATA_ACTION, IDLE);
        builder.define(DATA_GAZE_EYE, 0);
        builder.define(DATA_SHIELDED, false);
        builder.define(DATA_ENRAGED, false);
    }

    public int phase() { return entityData.get(DATA_PHASE); }
    public int action() { return entityData.get(DATA_ACTION); }
    public int gazeEye() { return entityData.get(DATA_GAZE_EYE); }
    public boolean shielded() { return entityData.get(DATA_SHIELDED); }
    public boolean enraged() { return entityData.get(DATA_ENRAGED); }

    /** Ticks into the current action, as the client counts them. */
    public float actionAge(float partial) {
        return tickCount - actionStart + partial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_ACTION.equals(key) || DATA_PHASE.equals(key)) actionStart = tickCount;
    }

    private void setAction(int action) {
        entityData.set(DATA_ACTION, action);
        actionTicks = 0;
    }

    public BlockPos sanctum() { return sanctum; }
    public void setSanctum(BlockPos pos) { sanctum = pos.immutable(); }
    public int fighterCount() { return fighters; }

    /** The middle of the wheels. */
    public Vec3 centre() {
        return position().add(0, getBbHeight() * 0.58, 0);
    }

    // ---------------------------------------------------------------- body

    @Override
    public void tick() {
        noPhysics = true;
        super.tick();
        noPhysics = false;
        setNoGravity(true);
        if (level().isClientSide()) clientTick();
    }

    @Override
    public void travel(Vec3 input) {
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9));
    }

    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void checkDespawn() {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public boolean canBeAffected(MobEffectInstance effect) { return effect.is(MobEffects.GLOWING); }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 256 * 256; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.BEACON_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return shielded() ? SoundEvents.AMETHYST_BLOCK_HIT : SoundEvents.WITHER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }
    @Override
    protected float getSoundVolume() { return 3.0f; }

    // ---------------------------------------------------------------- damage

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!bypass) {
            if (phase() == AWAKENING || action() == TRANSITION || leaving >= 0) {
                if (source.getEntity() instanceof Player)
                    level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5f, 0.5f);
                return false;
            }
            // Whoever strikes it has to be in the fight: from outside the range it counts fighters in (where none of
            // its attacks are aimed) nothing lands, so it can't be sniped from a safe distance.
            if (outOfTheFight(source.getEntity())) {
                if (source.getEntity() instanceof Player)
                    level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5f, 0.5f);
                return false;
            }
            if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                    || source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.WITHER)
                    || source.is(DamageTypes.CRAMMING) || source.getEntity() == this || source.getEntity() instanceof WatchingEye)
                return false;
            amount = Math.min(amount, MAX_HIT) * toll();
            if (shielded()) {
                amount *= SHIELD_TAKEN;
                Vec3 c = centre();
                level.sendParticles(new DustParticleOptions(EYE_VIOLET, 1.6f), c.x, c.y, c.z, 14, 1.0, 1.2, 1.0, 0.0);
            }
            if (action() == GROUNDED || action() == EXHAUSTED) amount *= WINDOW_TAKEN;
            if (source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
                    && attacker.getItemBySlot(EquipmentSlot.MAINHAND).is(Endgame.SOLAR_BLADE.get())) amount *= SOLAR_BONUS;
        }
        gateOff = bypass;
        boolean hurt;
        float had = getHealth();
        try {
            hurt = super.hurtServer(level, source, amount);
        } finally {
            gateOff = false;
        }
        if (hurt && source.getEntity() instanceof ServerPlayer player) {
            noteDamager(player.getUUID());
            blows.add(new Blow(tickCount, player.getUUID(), had - getHealth()));
        }
        return hurt;
    }

    /** True for an attacker standing outside the range fighters are counted in (never for damage with no attacker). */
    private boolean outOfTheFight(@org.jspecify.annotations.Nullable Entity attacker) {
        if (attacker == null || sanctum == null) return false;
        return attacker.distanceToSqr(Vec3.atCenterOf(sanctum)) >= FIGHTER_RANGE * FIGHTER_RANGE;
    }

    /**
     * Records a player who has hurt it (for the rewards), and grows to meet them at once if that makes more
     * fighters than it has measured so far: waiting out of range while it wakes, then joining in, doesn't
     * keep it at one fighter's health.
     */
    public void noteDamager(UUID player) {
        if (!damagers.add(player)) return;
        if (level() instanceof ServerLevel level) darktorch.raziel.Deeds.note(level, player, "fought", getType());
        int now = Mth.clamp(damagers.size(), 1, MAX_FIGHTERS);
        if (now > fighters && phase() != AWAKENING) fighters = now;
    }

    /** Whether this player has hurt it in this fight. */
    public boolean woundedBy(UUID player) {
        return damagers.contains(player);
    }

    /** Phase gates: no single blow carries it past a phase it hasn't yet entered. */
    @Override
    public void setHealth(float health) {
        if (!gateOff && level() != null && !level().isClientSide() && health < getHealth()) {
            int p = entityData.get(DATA_PHASE);
            float gate = 0;
            if (p == AWAKENING || entityData.get(DATA_ACTION) == TRANSITION) gate = getHealth();
            else if (p == WHEELS) gate = ECLIPSE_AT * getMaxHealth();
            else if (p == ECLIPSE) gate = JUDGEMENT_AT * getMaxHealth();
            health = Math.max(health, Math.min(gate, getHealth()));
        }
        super.setHealth(health);
    }

    // ---------------------------------------------------------------- brain

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (sanctum == null) sanctum = blockPosition();
        List<ServerPlayer> fighting = fighters(level);
        bar(level);
        if (leaving >= 0) {
            ascend(level);
            return;
        }
        if (fighting.isEmpty()) {
            if (++noFighterTicks >= WIPE_TICKS) {
                leaving = 0;
                ascend(level);
                return;
            }
            if (noFighterTicks > MEND_AFTER && noFighterTicks % 20 == 0) mend(level);
        } else noFighterTicks = 0;
        actionTicks++;
        if (phase() == AWAKENING) {
            awaken(level, fighting);
            return;
        }
        fightTicks++;
        if (!enraged() && fightTicks >= ENRAGE_AT) enrage(level);
        int cool = enraged() ? 2 : 1;
        fallCd -= cool; sunCd -= cool; pullCd -= cool;

        clipWings(fighting);
        trails.keySet().removeIf(id -> fighting.stream().noneMatch(p -> p.getUUID().equals(id)));
        for (ServerPlayer p : fighting) trails.computeIfAbsent(p.getUUID(), id -> new Trail()).step(p);
        blows.removeIf(b -> tickCount - b.when > 200);
        LivingEntity target = minds(fighting);
        if (target != null) face(target);
        moodTicks++;
        tickWaves(level);
        if (tickCount % 10 == 0) burnRim(level, fighting);

        // Phase gates and the second set of Watching Eyes.
        float frac = getHealth() / getMaxHealth();
        if (action() != TRANSITION) {
            if (phase() == WHEELS && frac <= ECLIPSE_AT + 1e-4f) beginTransition(level, fighting);
            else if (phase() == ECLIPSE && frac <= JUDGEMENT_AT + 1e-4f) beginTransition(level, fighting);
            else if (phase() == ECLIPSE && !secondWatch && frac <= SECOND_WATCH_AT) {
                secondWatch = true;
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 3f, 0.6f);
                spawnWatchers(level);
            }
        }
        if (tickCount % 10 == 0) entityData.set(DATA_SHIELDED, phase() == ECLIPSE && watchers(level).size() > 0);

        switch (action()) {
            case IDLE -> choose(level, fighting);
            case GAZE -> gaze(level, fighting);
            case EMBERS -> embers(level);
            case RISE, STOOP_RISE -> rise(level, fighting);
            case DIVE, STOOP -> dive(level);
            case GROUNDED -> grounded(level);
            case SUNFALL, CORONA -> sunfall(level, fighting);
            case SWEEP -> sweep(level, fighting);
            case LEVEL -> levels(level);
            case CASTING -> casts(level, fighting);
            case BEAT -> { if (actionTicks >= 10) setAction(IDLE); }
            case EXHAUSTED -> { if (actionTicks >= 60) setAction(IDLE); }
            case PULL -> pull(level, fighting);
            case TRANSITION -> transition(level, fighting);
            default -> setAction(IDLE);
        }
        steer(target);
    }

    /**
     * No wings near it: while it fights, the light that carries Divine Wings and the lift under an elytra both fail
     * for everyone in the fight, so its shockwaves, Sunfall and dive can't be sat out in the air.
     */
    private void clipWings(List<ServerPlayer> fighting) {
        for (ServerPlayer p : fighting) {
            boolean fell = false;
            if (p.isFallFlying()) {
                p.stopFallFlying();
                fell = true;
            }
            if (p.getAbilities().flying) {
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
                fell = true;
            }
            if (fell) p.sendOverlayMessage(Component.translatable("message.darktorch.abaddon_grounds"));
        }
    }

    /** An Ember Wheel fireball striking something living: its magic half lands before the fire does. */
    static void emberHit(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof SmallFireball ball) || !(ball.level() instanceof ServerLevel level)) return;
        if (!(ball.getOwner() instanceof Abaddon boss)) return;
        if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity struck)) return;
        if (struck instanceof Abaddon || struck instanceof WatchingEye) return;
        struck.hurtServer(level, level.damageSources().indirectMagic(ball, boss), boss.fury(EMBER_MAGIC));
    }

    private List<ServerPlayer> fighters(ServerLevel level) {
        Vec3 c = Vec3.atCenterOf(sanctum);
        return level.getPlayers(p -> darktorch.abyss.mob.Blows.fair(p) && p.distanceToSqr(c) < FIGHTER_RANGE * FIGHTER_RANGE);
    }

    private LivingEntity nearest(List<ServerPlayer> fighting) {
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (ServerPlayer p : fighting) {
            double d = p.distanceToSqr(this);
            if (d < bd) { bd = d; best = p; }
        }
        return best;
    }

    private void face(LivingEntity target) {
        double dx = target.getX() - getX(), dz = target.getZ() - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Hovering: an orbit round the Sanctum leaning toward its prey, never straying past the leash. */
    private void steer(LivingEntity target) {
        Vec3 home = Vec3.atBottomCenterOf(sanctum);
        Vec3 goal;
        switch (action()) {
            case DIVE, STOOP, GROUNDED -> { return; }
            case RISE, STOOP_RISE -> goal = new Vec3(getX(), home.y + 14, getZ());
            case PULL -> goal = home.add(0, 4, 0);
            // High enough that the middle, where it's safe, is clear of its wheels.
            case CASTING -> goal = home.add(0, 7, 0);
            // From low down, so the ring goes out along the floor.
            case LEVEL -> goal = new Vec3(getX(), home.y + 0.6, getZ());
            case TRANSITION, EXHAUSTED, BEAT -> goal = position();
            default -> {
                boolean judgement = phase() == JUDGEMENT;
                double high = judgement ? HOVER_JUDGEMENT : HOVER, bob = Math.sin(tickCount * 0.05) * 0.8;
                Vec3 middle = home;
                if (target != null) middle = new Vec3((home.x + target.getX()) / 2, home.y, (home.z + target.getZ()) / 2);
                if (mood == PUNISH) goal = new Vec3(getX(), home.y + high + bob, getZ());
                else if (mood == WITHDRAW) goal = home.add(0, high + number("withdraw_lift", 1.5) + bob, 0);
                else {
                    double r = mood == WATCH ? number("watch_ring", 14) : number("press_ring", 6);
                    // The same ground covered in a tick, whichever ring it's on.
                    orbit += (judgement ? 0.098 : 0.081) / r * (enraged() ? 1.5 : 1);
                    if (mood == WATCH) middle = middle.add(home).scale(0.5);
                    goal = middle.add(Math.cos(orbit) * r, high + (mood == WATCH ? number("watch_lift", 0.8) : -0.4) + bob, Math.sin(orbit) * r);
                }
            }
        }
        goal = leash(goal);
        Vec3 to = goal.subtract(position());
        Vec3 v = getDeltaMovement().scale(0.8).add(to.scale(0.04));
        if (v.length() > 0.6) v = v.normalize().scale(0.6);
        setDeltaMovement(v);
    }

    private Vec3 leash(Vec3 goal) {
        Vec3 home = Vec3.atBottomCenterOf(sanctum);
        double dx = goal.x - home.x, dz = goal.z - home.z, d = Math.sqrt(dx * dx + dz * dz);
        if (d > LEASH) goal = new Vec3(home.x + dx / d * LEASH, goal.y, home.z + dz / d * LEASH);
        return goal;
    }

    static double number(String key, double fallback) {
        return Routines.get("abaddon", key, fallback);
    }

    private double number(int mood, String key, double fallback) {
        return Routines.get("abaddon", MOODS[mood], key, fallback);
    }

    public int mood() { return mood; }

    /** Whoever it faces: the one it punishes, the one it's about to burn, or else whoever is nearest. */
    private @org.jspecify.annotations.Nullable LivingEntity minds(List<ServerPlayer> fighting) {
        if (mood == PUNISH && minded != null) for (ServerPlayer p : fighting) if (p.getUUID().equals(minded)) return p;
        if ((action() == GAZE || action() == SWEEP) && !gazeTargets.isEmpty() && gazeTargets.getFirst().isAlive() && fighting.contains(gazeTargets.getFirst())) return gazeTargets.getFirst();
        return nearest(fighting);
    }

    private float lost(@org.jspecify.annotations.Nullable UUID to) {
        float all = 0;
        for (Blow b : blows) if (to == null || b.by.equals(to)) all += b.much;
        return all;
    }

    /** Who a gaze is for: whoever has hurt it most in ten seconds, or as likely whoever is farthest off. */
    private ServerPlayer gazesAt(List<ServerPlayer> fighting) {
        for (ServerPlayer p : fighting) if (mood == PUNISH && p.getUUID().equals(minded)) return p;
        ServerPlayer worst = null, far = fighting.getFirst();
        for (ServerPlayer p : fighting) {
            if (lost(p.getUUID()) > (worst == null ? 0 : lost(worst.getUUID()))) worst = p;
            if (p.distanceToSqr(this) > far.distanceToSqr(this)) far = p;
        }
        return worst == null || getRandom().nextBoolean() ? far : worst;
    }

    /** Who it falls on: whoever has moved least in three seconds. */
    private ServerPlayer fallsOn(List<ServerPlayer> fighting) {
        ServerPlayer least = null;
        double gone = Double.MAX_VALUE;
        for (ServerPlayer p : fighting) {
            if (mood == PUNISH && p.getUUID().equals(minded)) return p;
            Trail t = trails.get(p.getUUID());
            double g = t == null ? 0 : t.gone();
            if (least == null || g < gone) {
                least = p;
                gone = g;
            }
        }
        return least;
    }

    /** Settles on a mood by how the fight stands, and says whether it has changed. */
    private boolean moods(ServerLevel level, List<ServerPlayer> fighting) {
        ServerPlayer rooted = null, hurt = null;
        double spread = 0;
        for (ServerPlayer p : fighting) {
            Trail t = trails.get(p.getUUID());
            if (t != null && t.rooted()) rooted = p;
            if (p.getHealth() < p.getMaxHealth() / 2) hurt = p;
            for (ServerPlayer q : fighting) spread = Math.max(spread, p.distanceTo(q));
        }
        boolean smarts = lost(null) >= getMaxHealth() * number("smarts", 0.1), cross = blocked >= 2 || rooted != null;
        // Being hurt badly or hidden from can cut a mood short, but not one that has barely begun.
        if (!freshPhase && moodTicks < moodFor && !(moodTicks > 60 && (cross && mood != PUNISH || smarts && mood != WITHDRAW && mood != PUNISH))) return false;
        int was = mood;
        if (freshPhase) mood = WATCH;
        else {
            Choice<Integer> to = new Choice<>();
            to.add(WATCH, number("mood.watch", 1) + (spread > 16 ? number("mood.spread", 1) : 0));
            to.add(PRESS, number("mood.press", 1) + (was == WATCH ? number("mood.after_watch", 1) : 0) + (hurt != null ? number("mood.hurt", 2) : 0));
            to.add(WITHDRAW, number("mood.withdraw", 0.5) + (smarts ? number("mood.smarts", 3) : 0));
            if (cross) to.add(PUNISH, number("mood.punish", 5));
            to.scale(was, 0.3);
            mood = to.pick(getRandom(), WATCH);
        }
        boolean opens = freshPhase;
        freshPhase = false;
        moodTicks = 0;
        moodFor = 160 + getRandom().nextInt(121);
        minded = null;
        if (mood == PUNISH) {
            ServerPlayer at = rooted != null ? rooted : gazesAt(fighting);
            minded = at.getUUID();
            // What they hid behind goes.
            if (blocked >= 2 && cover != null) carve(level, BlockPos.containing(cover), 2);
            Trail t = trails.get(minded);
            if (t != null) t.at.clear();
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 2.5f, 1.4f);
        }
        blocked = 0;
        return mood != was && !opens;
    }

    /** Picks the next attack once the last one has had room to breathe. */
    private void choose(ServerLevel level, List<ServerPlayer> fighting) {
        if (fighting.isEmpty() || actionTicks < gap) return;
        int p = phase();
        gap = (int) ((p == JUDGEMENT ? 10 : p == ECLIPSE ? 16 : 22) + getRandom().nextInt(9)) / (enraged() ? 2 : 1);
        if (moods(level, fighting)) {
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 3f, 1.6f);
            setAction(BEAT);
            return;
        }
        int next = next(getRandom());
        memory.used(next, plain(next) == next);
        int slow = p == JUDGEMENT ? 60 : 0;
        switch (next) {
            case RISE, STOOP_RISE -> fallCd = 300 + slow;
            case SUNFALL, CORONA -> sunCd = 240;
            case PULL, CASTING -> pullCd = 400;
            default -> {}
        }
        setAction(next);
    }

    /** The plain form of a move, which is itself if it is one. */
    static int plain(int move) {
        return switch (move) {
            case SWEEP -> GAZE;
            case LEVEL -> EMBERS;
            case STOOP_RISE -> RISE;
            case CORONA -> SUNFALL;
            case CASTING -> PULL;
            default -> move;
        };
    }

    /** One of what it could do now, by how much its mood leans to each. A second form waits for the plain one to be met. */
    int next(RandomSource random) {
        int p = phase();
        Choice<Integer> c = new Choice<>();
        form(c, GAZE, "gaze", SWEEP, "sweep", 1);
        form(c, EMBERS, "embers", LEVEL, "level", 1);
        if (p >= ECLIPSE && fallCd <= 0) form(c, RISE, "fall", STOOP_RISE, "stoop", 1);
        if (p == JUDGEMENT && sunCd <= 0) form(c, SUNFALL, "sunfall", CORONA, "corona", 1);
        if (p == JUDGEMENT && pullCd <= 0) form(c, PULL, "pull", CASTING, "casting", 1);
        for (int m : c.moves()) {
            if (memory.twice(m)) c.scale(m, 0);
            else if (Integer.valueOf(m).equals(memory.previous())) c.scale(m, number("again", 0.5));
        }
        return c.pick(random, memory.twice(GAZE) ? EMBERS : GAZE);
    }

    private void form(Choice<Integer> c, int plain, String name, int second, String other, double base) {
        c.add(plain, number(mood, name, base));
        if (memory.met(plain) && Routines.on("abaddon", other)) c.add(second, number(mood, other, base));
    }

    // ---------------------------------------------------------------- awakening, transitions, enrage

    private void awaken(ServerLevel level, List<ServerPlayer> fighting) {
        Vec3 home = Vec3.atBottomCenterOf(sanctum);
        float k = Math.min(1f, actionTicks / (float) AWAKEN_TICKS);
        setDeltaMovement(home.add(0, 1 + 5 * k, 0).subtract(position()).scale(0.2));
        Vec3 c = centre();
        if (actionTicks % 2 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 6, 0.3, 0.3, 0.3, 0.25 * k);
            level.sendParticles(ModParticles.VOID_FOG.get(), c.x, c.y, c.z, 1, 1.5, 1.5, 1.5, 0.05);
        }
        if (actionTicks % 20 == 0)
            level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3f, 0.5f + k);
        if (actionTicks < AWAKEN_TICKS) return;
        // The wheels open, burning out a hollow round the Sanctum, it takes the measure of whoever came, and the fight begins.
        carve(level);
        fighters = Mth.clamp(fighting.size(), 1, MAX_FIGHTERS);
        gateOff = true;
        setHealth(getMaxHealth());
        gateOff = false;
        entityData.set(DATA_PHASE, WHEELS);
        setAction(IDLE);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 4f, 0.7f);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4f, 0.5f);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 200, 0.5, 0.5, 0.5, 0.5);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        retitle();
    }

    /** How far round the Sanctum the opening wheels burn the world away, and how high the hollow's middle sits. */
    public static final int CARVE_RADIUS = 6, CARVE_LIFT = 4;

    /**
     * Burns out a hollow sphere round the Sanctum as it wakes, so it can't be summoned into a box and
     * fought from behind walls. Skips bedrock and anything else the wither can't break, leaves fluids
     * alone, and does nothing where mob griefing is off (claim and protection mods hook that check).
     */
    private void carve(ServerLevel level) {
        carve(level, sanctum.above(CARVE_LIFT), CARVE_RADIUS);
    }

    private void carve(ServerLevel level, BlockPos c, int r) {
        if (forced) return;
        // With Dominion, it burns only land its summoner could break: their own, or an ally's (Dominion's own rule keeps
        // monsters from griefing near any claim, so that check is skipped). Elsewhere, wherever mob griefing is allowed.
        boolean dominion = darktorch.compat.Claims.present();
        if (dominion ? !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
                : !net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, this)) return;
        if (dominion && !darktorch.compat.Claims.summonerMayBreak(level, sanctum, summoner)) return;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int burned = 0;
        for (int dx = -r; dx <= r; dx++)
            for (int dy = -r; dy <= r; dy++)
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    at.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    var state = level.getBlockState(at);
                    if (state.isAir() || !state.getFluidState().isEmpty() || state.is(net.minecraft.tags.BlockTags.WITHER_IMMUNE)
                            || state.getDestroySpeed(level, at) < 0) continue;
                    if (dominion && !darktorch.compat.Claims.summonerMayBreak(level, at, summoner)) continue;
                    level.destroyBlock(at, true, this);
                    burned++;
                    if ((burned & 7) == 0) level.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.02);
                }
        if (burned > 0) level.playSound(null, c.getX(), c.getY(), c.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4f, 0.6f);
    }

    /**
     * What its health is worth with this many fighters: {@link #HEALTH}, and {@link #HEALTH_PER_FIGHTER} more for each
     * after the first. The game caps any mob's max health at 1024, so the extra isn't added to its health: instead each
     * blow takes a smaller share of it (see {@link #toll}), which comes to the same fight and the same boss bar.
     */
    public double healthWorth() {
        return HEALTH + HEALTH_PER_FIGHTER * (fighters - 1);
    }

    /** The share of a blow that lands, for the fighters it has measured: all of it for one, 800/2000 for four. */
    float toll() {
        return (float) (HEALTH / healthWorth());
    }

    /** Left alone, it mends a little each second, never past the top of the phase it has reached. */
    private void mend(ServerLevel level) {
        if (phase() == AWAKENING || action() == TRANSITION || !isAlive()) return;
        float max = getMaxHealth();
        float top = phase() == WHEELS ? max : (phase() == ECLIPSE ? ECLIPSE_AT : JUDGEMENT_AT) * max;
        if (getHealth() >= top) return;
        setHealth(Math.min(top, getHealth() + MEND_PER_SECOND * max));
        Vec3 c = centre();
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 12, 1.2, 1.5, 1.2, 0.02);
    }

    private void beginTransition(ServerLevel level, List<ServerPlayer> fighting) {
        setAction(TRANSITION);
        aims.clear();
        spots.clear();
        // More fighters arrived since it woke: it grows to meet them (never shrinks).
        int now = Mth.clamp(fighting.size(), 1, MAX_FIGHTERS);
        if (now > fighters) fighters = now;
        Vec3 c = centre();
        if (phase() == WHEELS) {
            // Eclipse: a scream, and the light goes out.
            level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 4f, 0.6f);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 4f, 0.4f);
            level.sendParticles(ModParticles.VOID_FOG.get(), c.x, c.y, c.z, 260, 3, 3, 3, 0.2);
            for (ServerPlayer p : fighting) {
                boolean halo = Worn.has(p, Endgame.ABYSSAL_HALO.get(), EquipmentSlot.HEAD);
                if (!halo) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
            }
        } else {
            // Judgement: thunder, and the wheels catch white fire.
            level.playSound(null, c.x, c.y, c.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 6f, 0.5f);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4f, 0.5f);
            level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 300, 0.4, 0.4, 0.4, 0.8);
            level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 200, 3.5, 3.5, 3.5, 0.05);
        }
    }

    private void transition(ServerLevel level, List<ServerPlayer> fighting) {
        Vec3 c = centre();
        if (actionTicks % 4 == 0)
            level.sendParticles(phase() == WHEELS ? ModParticles.VOID_MOTE.get() : ParticleTypes.END_ROD, c.x, c.y, c.z, 10, 3, 3, 3, 0.05);
        if (actionTicks < TRANSITION_TICKS) return;
        // Each new phase opens as the fight did: whatever has been built round the Sanctum since is burned away again.
        carve(level);
        if (phase() == WHEELS) {
            entityData.set(DATA_PHASE, ECLIPSE);
            fallCd = 140;
            spawnWatchers(level);
            entityData.set(DATA_SHIELDED, true);
        } else {
            entityData.set(DATA_PHASE, JUDGEMENT);
            sunCd = 40;
            pullCd = 220;
            fallCd = 300;
        }
        freshPhase = true;
        setAction(IDLE);
        retitle();
    }

    private void enrage(ServerLevel level) {
        entityData.set(DATA_ENRAGED, true);
        Vec3 c = centre();
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 5f, 0.9f);
        level.sendParticles(ParticleTypes.LAVA, c.x, c.y, c.z, 60, 2, 2, 2, 0.1);
        retitle();
    }

    private void retitle() {
        String key = switch (phase()) {
            case WHEELS -> "wheels";
            case ECLIPSE -> "eclipse";
            case JUDGEMENT -> "judgement";
            default -> "awakening";
        };
        Component name = Component.translatable("boss.darktorch.abaddon." + key);
        if (enraged()) name = Component.translatable("boss.darktorch.abaddon.enraged", name);
        bar.setName(name);
        bar.setColor(enraged() ? BossEvent.BossBarColor.RED : switch (phase()) {
            case ECLIPSE -> BossEvent.BossBarColor.PURPLE;
            case JUDGEMENT -> BossEvent.BossBarColor.WHITE;
            default -> BossEvent.BossBarColor.YELLOW;
        });
        bar.setDarkenScreen(phase() == ECLIPSE);
        bar.setCreateWorldFog(phase() == ECLIPSE);
    }

    /** How hard its attacks land right now. */
    float fury(float base) {
        return base * PHASE_FURY[Mth.clamp(phase(), 0, 3)] * (enraged() ? ENRAGED_FURY : 1f);
    }

    /** The burning wheels: anyone pressed up against it catches fire and is singed. */
    private void burnRim(ServerLevel level, List<ServerPlayer> fighting) {
        if (action() == TRANSITION) return;
        Vec3 c = centre();
        for (ServerPlayer p : fighting) {
            if (p.getBoundingBox().distanceToSqr(c) > RIM_REACH * RIM_REACH) continue;
            p.igniteForSeconds(3);
            if (tickCount % 20 == 0) p.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(RIM_DAMAGE));
            level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.5, 0.3, 0.02);
        }
    }

    /**
     * Everyone left: it rises slowly into the sky in a column of light and is gone, and the Micro Sun
     * and the Corrupted Singularity fall back to the Sanctum.
     */
    private void ascend(ServerLevel level) {
        Vec3 c = centre();
        if (leaving == 0) {
            setAction(IDLE);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 4f, 0.6f);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3f, 1.4f);
            for (WatchingEye eye : watchers(level)) eye.discard();
        }
        leaving++;
        float k = leaving / (float) LEAVE_TICKS;
        setDeltaMovement(0, 0.08 + 0.9 * k * k, 0);
        if (leaving % 2 == 0) level.sendParticles(ParticleTypes.END_ROD, c.x, c.y - 1.5, c.z, 8, 0.4, 1.5, 0.4, 0.05);
        if (leaving < LEAVE_TICKS) return;
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 200, 0.5, 4, 0.5, 0.3);
        ItemEntity sun = new ItemEntity(level, sanctum.getX() + 0.5, sanctum.getY() + 0.5, sanctum.getZ() + 0.5, new ItemStack(ModBlocks.MICRO_SUN.get()));
        sun.setExtendedLifetime();
        level.addFreshEntity(sun);
        // The Corrupted Singularity it was called through comes back too: a lost fight costs the time, not the grind.
        ItemEntity singularity = new ItemEntity(level, sanctum.getX() + 0.5, sanctum.getY() + 0.5, sanctum.getZ() + 0.5, new ItemStack(ModBlocks.CORRUPTED_SINGULARITY.get()));
        singularity.setExtendedLifetime();
        level.addFreshEntity(singularity);
        discard();
    }

    // ---------------------------------------------------------------- the boss bar

    private void bar(ServerLevel level) {
        bar.setProgress(getHealth() / getMaxHealth());
        if (tickCount % 10 != 0) return;
        bar.setVisible(true);
        Vec3 c = Vec3.atCenterOf(sanctum);
        for (ServerPlayer p : level.players()) {
            boolean near = p.distanceToSqr(c) < BAR_RANGE * BAR_RANGE;
            if (near) bar.addPlayer(p);
            else bar.removePlayer(p);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bar.removeAllPlayers();
    }

    // ---------------------------------------------------------------- Searing Gaze

    static final int GAZE_CHARGE = 30, GAZE_LOCK = 20;
    /** In Judgement it follows its mark longer, and three beams come: one where they are, and one to each side. */
    static final int GAZE_LOCK_JUDGEMENT = 24;

    /** The tick of a gaze's charge at which its aim stops following. */
    public int gazeLock() {
        return phase() == JUDGEMENT ? GAZE_LOCK_JUDGEMENT : GAZE_LOCK;
    }

    private void gaze(ServerLevel level, List<ServerPlayer> fighting) {
        if (actionTicks == 1) {
            gazeTargets.clear();
            aims.clear();
            if (fighting.isEmpty()) { setAction(IDLE); return; }
            ServerPlayer first = gazesAt(fighting);
            List<ServerPlayer> pool = new ArrayList<>(fighting);
            pool.remove(first);
            pool.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
            pool.addFirst(first);
            int n = phase() == JUDGEMENT ? 3 : 1;
            for (int i = 0; i < n; i++) gazeTargets.add(pool.get(i % pool.size()));
            for (int i = 0; i < gazeTargets.size(); i++) aims.add(aim(i, pool.size()));
            entityData.set(DATA_GAZE_EYE, getRandom().nextInt(36));
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3f, 1.6f);
        }
        if (actionTicks < gazeLock())
            for (int i = 0; i < gazeTargets.size(); i++) aims.set(i, aim(i, fighting.size()));
        if (actionTicks % 6 == 0)
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2f, 0.6f + actionTicks / 30f);
        if (actionTicks % 2 == 0)
            for (int i = 0; i < aims.size(); i++) {
                Vec3 from = rimToward(aims.get(i), i);
                tracer(level, from, aims.get(i), new DustParticleOptions(GAZE_RED, actionTicks >= gazeLock() ? 1.6f : 0.8f), 0.7);
            }
        if (actionTicks < GAZE_CHARGE) return;
        // The beams of one gaze burn somebody once between them.
        swept.clear();
        for (int i = 0; i < aims.size(); i++) {
            Vec3 from = rimToward(aims.get(i), i), end = beam(level, this, from, aims.get(i), fury(GAZE_DAMAGE), 5, swept, 0.45);
            if (i > 0) continue;
            boolean stopped = !swept.contains(gazeTargets.getFirst().getUUID()) && from.distanceTo(end) < from.distanceTo(aims.getFirst()) - 1;
            blocked = stopped ? blocked + 1 : 0;
            if (stopped) cover = end;
        }
        setAction(IDLE);
    }

    /** Where the {@code i}th beam is going. Somebody with more than one coming for them has the others to either side. */
    private Vec3 aim(int i, int people) {
        LivingEntity who = gazeTargets.get(i);
        if (i < people) return chest(who);
        Trail t = trails.get(who.getUUID());
        Vec3 way = t == null ? Vec3.ZERO : t.speed;
        double far = Math.max(number("beside", 2.6), way.length() * 10);
        if (way.lengthSqr() < 1e-3) way = who.position().subtract(position()).horizontal().yRot(Mth.HALF_PI);
        if (way.lengthSqr() < 1e-3) way = new Vec3(1, 0, 0);
        return chest(who).add(way.normalize().scale(i % 2 == 0 ? far : -far));
    }

    // ---------------------------------------------------------------- the Sweep

    static final int SWEEP_ENDS = GAZE_CHARGE + 20;
    static final double SWEEP_REACH = 4;

    /** A beam that comes down four blocks to one side of somebody and is dragged across them to four the other. */
    private void sweep(ServerLevel level, List<ServerPlayer> fighting) {
        if (actionTicks == 1) {
            gazeTargets.clear();
            aims.clear();
            swept.clear();
            if (fighting.isEmpty()) { setAction(IDLE); return; }
            gazeTargets.add(gazesAt(fighting));
            // Which side it starts on.
            entityData.set(DATA_GAZE_EYE, getRandom().nextInt(2));
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3f, 1.1f);
        }
        if (actionTicks < gazeLock()) {
            Vec3 at = chest(gazeTargets.getFirst()), across = at.subtract(centre()).horizontal();
            across = across.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : across.normalize().yRot(Mth.HALF_PI);
            if (gazeEye() == 0) across = across.reverse();
            aims.clear();
            aims.add(at.subtract(across.scale(SWEEP_REACH)));
            aims.add(at.add(across.scale(SWEEP_REACH)));
        }
        Vec3 a = aims.getFirst(), b = aims.getLast();
        if (actionTicks < GAZE_CHARGE) {
            if (actionTicks % 6 == 0) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2f, 0.4f + actionTicks / 40f);
            if (actionTicks % 2 == 0) {
                var red = new DustParticleOptions(GAZE_RED, actionTicks >= gazeLock() ? 1.6f : 0.8f);
                // All of where it's going to go, and the end it starts from.
                tracer(level, a, b, red, 0.4);
                tracer(level, side(a), a, red, 1.1);
            }
            return;
        }
        Vec3 to = a.lerp(b, (actionTicks - GAZE_CHARGE) / 20.0);
        beam(level, this, side(to), to, fury(GAZE_DAMAGE), 5, swept, 1.1);
        if (actionTicks >= SWEEP_ENDS) setAction(IDLE);
    }

    /** The side of the outer wheel that a Sweep leaves from. */
    private Vec3 side(Vec3 aim) {
        Vec3 d = aim.subtract(centre()).horizontal();
        d = d.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : d.normalize().yRot(Mth.HALF_PI);
        return centre().add(d.scale(gazeEye() == 0 ? OphanimWheels.RADIUS[2] : -OphanimWheels.RADIUS[2]));
    }

    private static Vec3 chest(LivingEntity e) {
        return e.position().add(0, e.getBbHeight() * 0.6, 0);
    }

    /** Where on the outer wheel a gaze leaves from: the rim facing its target (spread a little when several fire). */
    private Vec3 rimToward(Vec3 aim, int i) {
        Vec3 c = centre();
        Vec3 d = aim.subtract(c).normalize();
        Vec3 side = d.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-4) side = new Vec3(1, 0, 0);
        side = side.normalize();
        double spread = (i - 1) * 1.6 * (aims.size() > 1 ? 1 : 0);
        return c.add(d.scale(OphanimWheels.RADIUS[2])).add(side.scale(spread));
    }

    static void tracer(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle, double step) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.01) return;
        Vec3 u = d.scale(1 / len);
        for (double s = 0; s < len; s += step)
            level.sendParticles(particle, from.x + u.x * s, from.y + u.y * s, from.z + u.z * s, 1, 0, 0, 0, 0);
    }

    /**
     * A beam of stolen light from {@code from} through {@code aim}, stopped by the first block. Burns
     * whatever living thing (not the boss or its eyes) stands in the line.
     */
    static void beam(ServerLevel level, Entity source, Vec3 from, Vec3 aim, float damage, int fireSeconds) {
        beam(level, source, from, aim, damage, fireSeconds, new HashSet<>(), 0.45);
    }

    /** The same, leaving alone whoever it has burnt already, and drawn this coarsely. Gives back where it ended. */
    private static Vec3 beam(ServerLevel level, Entity source, Vec3 from, Vec3 aim, float damage, int fireSeconds, Set<UUID> burnt, double step) {
        Vec3 dir = aim.subtract(from).normalize();
        Vec3 far = from.add(dir.scale(48));
        Vec3 end = level.clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)).getLocation();
        AABB span = new AABB(from, end).inflate(1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, span, e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
            if (e.getBoundingBox().inflate(0.3).clip(from, end).isEmpty() || !burnt.add(e.getUUID())) continue;
            if (e.hurtServer(level, level.damageSources().indirectMagic(source, source), damage)) e.igniteForSeconds(fireSeconds);
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 16, 0.3, 0.5, 0.3, 0.05);
        }
        tracer(level, from, end, ParticleTypes.END_ROD, step);
        tracer(level, from, end, ParticleTypes.FLAME, step * 2);
        level.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 6, 0.2, 0.2, 0.2, 0);
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 10, 0.1, 0.1, 0.1, 0.15);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, step > 1 ? 0.6f : 2.5f, 0.6f);
        if (step < 1) level.playSound(null, end.x, end.y, end.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2f, 1.6f);
        return end;
    }

    // ---------------------------------------------------------------- Ember Wheel

    private void embers(ServerLevel level) {
        if (actionTicks == 1) {
            plane = getRandom().nextInt(1 << 20);
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3f, 0.5f);
        }
        // A tilted plane through the boss, released as a spiral (two planes in Judgement).
        if (actionTicks >= 8 && actionTicks < 20) {
            int k = actionTicks - 8;
            int planes = phase() == JUDGEMENT ? 2 : 1;
            for (int p = 0; p < planes; p++) {
                RandomSource r = RandomSource.create(plane + p * 7919L);
                Vec3 n = new Vec3(r.nextDouble() - 0.5, r.nextDouble() * 0.6 - 0.3, r.nextDouble() - 0.5).normalize();
                if (n.lengthSqr() < 1e-4) n = new Vec3(1, 0, 0);
                Vec3 u = n.cross(new Vec3(0, 1, 0));
                if (u.lengthSqr() < 1e-4) u = new Vec3(1, 0, 0);
                u = u.normalize();
                Vec3 v = n.cross(u).normalize();
                double a = k * Math.PI * 2 / 12 + p * Math.PI / 12;
                Vec3 dir = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
                Vec3 at = centre().add(dir.scale(OphanimWheels.RADIUS[2]));
                SmallFireball ball = new SmallFireball(level, this, dir);
                ball.setPos(at.x, at.y, at.z);
                // In the Eclipse every third fireball leaves a blackout where it lands.
                if (phase() == ECLIPSE && k % 3 == p) BlackoutBlock.mark(ball);
                level.addFreshEntity(ball);
                level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.05);
            }
            if (k % 3 == 0) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5f, 0.8f + k * 0.05f);
        }
        if (actionTicks >= 24) setAction(IDLE);
    }

    /** The wheels come level, hold for half a second, and let go a ring of fire along the floor. It has to be jumped. */
    private void levels(ServerLevel level) {
        if (actionTicks == 1) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3f, 0.35f);
        Vec3 at = ground(level, position());
        if (actionTicks >= 12 && actionTicks < 22 && actionTicks % 2 == 0) ring(level, ParticleTypes.FLAME, at.add(0, 0.4, 0), OphanimWheels.RADIUS[2], 28);
        if (actionTicks == 22) {
            level.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3f, 0.5f);
            waves.add(new Wave(at, OphanimWheels.RADIUS[2], true));
        }
        if (actionTicks >= 34) setAction(IDLE);
    }

    // ---------------------------------------------------------------- Fall From Grace

    private static final int RINGS = 6;

    private void rise(ServerLevel level, List<ServerPlayer> fighting) {
        boolean stoops = action() == STOOP_RISE;
        if (actionTicks == 1) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3f, stoops ? 1.3f : 0.7f);
        if (actionTicks == 1) landing = null;
        // Where it comes down is settled when the ring shows, a second and a half before the dive.
        if (actionTicks == RINGS && !fighting.isEmpty()) landing = ground(level, fallsOn(fighting).position());
        if (landing != null && actionTicks % 3 == 0) ring(level, stoops ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME, landing, stoops ? 1.5 : 3.0, stoops ? 14 : 20);
        if (actionTicks < 36) return;
        if (landing == null) { setAction(IDLE); return; }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 4f, stoops ? 1f : 0.5f);
        setAction(stoops ? STOOP : DIVE);
    }

    private void dive(ServerLevel level) {
        boolean stoops = action() == STOOP;
        Vec3 to = landing.subtract(position());
        if (to.length() > 1.4 && actionTicks < 40) {
            setDeltaMovement(to.normalize().scale(1.4));
            if (actionTicks % 2 == 0) level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1.5, getZ(), 8, 0.6, 0.6, 0.6, 0.02);
            return;
        }
        // Impact.
        setPos(landing.x, landing.y, landing.z);
        setDeltaMovement(Vec3.ZERO);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, landing.x, landing.y + 0.5, landing.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.FLAME, landing.x, landing.y + 0.3, landing.z, 120, 2, 0.2, 2, 0.25);
        level.playSound(null, landing.x, landing.y, landing.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4f, 0.5f);
        level.playSound(null, landing.x, landing.y, landing.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3f, 0.4f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(landing, landing).inflate(stoops ? 2 : 3.5, 2.5, stoops ? 2 : 3.5),
                e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
            e.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(IMPACT_DAMAGE));
            launch(e, e.position().subtract(landing), 1.1, 0.7);
        }
        waves.add(new Wave(landing, 0, false));
        // A Stoop lifts straight off again: there's no window after it.
        if (stoops) setDeltaMovement(0, 0.6, 0);
        setAction(stoops ? IDLE : GROUNDED);
    }

    private void grounded(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (landing != null) setPos(landing.x, landing.y, landing.z);
        if (actionTicks == 20 || actionTicks == 40) {
            waves.add(new Wave(landing, 0, false));
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 3f, 0.5f);
        }
        if (actionTicks % 4 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 3, 0.8, 0.8, 0.8, 0.01);
        if (actionTicks >= 60) setAction(IDLE);
    }

    /** One expanding shockwave along the ground: jump it, or be thrown. */
    private static final class Wave {
        final Vec3 c;
        double r;
        final Set<UUID> hit = new HashSet<>();

        /** The Level Wheel's, which is embers, and burns more than it throws. */
        final boolean embers;

        Wave(Vec3 c, double r, boolean embers) {
            this.embers = embers;
            this.c = c;
            this.r = r;
        }
    }

    private void tickWaves(ServerLevel level) {
        for (var it = waves.iterator(); it.hasNext(); ) {
            Wave w = it.next();
            w.r += 0.6;
            if (w.r > 26) { it.remove(); continue; }
            int n = (int) Math.max(12, w.r * 5);
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                double x = w.c.x + Math.cos(a) * w.r, z = w.c.z + Math.sin(a) * w.r;
                level.sendParticles(w.embers || i % 2 == 0 ? ParticleTypes.FLAME : ModParticles.VOID_MOTE.get(), x, w.c.y + (w.embers ? 0.5 : 0.15), z, 1, 0, 0.05, 0, 0);
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(w.c, w.c).inflate(w.r + 1, 2.5, w.r + 1),
                    e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
                double dx = e.getX() - w.c.x, dz = e.getZ() - w.c.z, d = Math.sqrt(dx * dx + dz * dz);
                if (Math.abs(d - w.r) > 0.9 || !e.onGround() || Math.abs(e.getY() - w.c.y) > 2.5 || !w.hit.add(e.getUUID())) continue;
                if (e.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(w.embers ? LEVEL_DAMAGE : WAVE_DAMAGE)) && w.embers) e.igniteForSeconds(4);
                launch(e, new Vec3(dx, 0, dz), w.embers ? 0.3 : 0.8, w.embers ? 0.25 : 0.6);
            }
        }
    }

    // ---------------------------------------------------------------- Sunfall

    private void sunfall(ServerLevel level, List<ServerPlayer> fighting) {
        if (actionTicks == 1) {
            spots.clear();
            boolean crowns = action() == CORONA;
            if (crowns) crown(level, fighting);
            int count = crowns ? 0 : 5 + 2 * (fighters - 1);
            for (ServerPlayer p : fighting) if (spots.size() < count) spots.add(ground(level, p.position()));
            RandomSource r = getRandom();
            int guard = 0;
            while (spots.size() < count && !fighting.isEmpty() && guard++ < 64) {
                ServerPlayer p = fighting.get(r.nextInt(fighting.size()));
                spots.add(ground(level, p.position().add(r.nextGaussian() * 4, 0, r.nextGaussian() * 4)));
            }
            if (spots.isEmpty()) { setAction(IDLE); return; }
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4f, crowns ? 0.9f : 0.5f);
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 3f, 0.6f);
        }
        if (actionTicks < 40) {
            // A crown is drawn as the one ring it is, with nothing in the middle.
            if (action() == CORONA && actionTicks % 3 == 0) for (Vec3 c : aims) {
                ring(level, ParticleTypes.FLAME, c, CROWN - 1.6, 16);
                ring(level, ParticleTypes.END_ROD, c, CROWN, 26);
            }
            if (action() == SUNFALL && actionTicks % 3 == 0)
                for (Vec3 s : spots) {
                    ring(level, ParticleTypes.FLAME, s, 1.25, 14);
                    level.sendParticles(ParticleTypes.END_ROD, s.x, s.y + 1 + getRandom().nextDouble() * 10, s.z, 1, 0.05, 0.3, 0.05, 0);
                }
            return;
        }
        for (Vec3 s : spots) {
            for (double y = 14; y > 0; y -= action() == CORONA ? 1.2 : 0.6) level.sendParticles(ParticleTypes.FLAME, s.x, s.y + y, s.z, 2, 0.25, 0.1, 0.25, 0.01);
            level.sendParticles(ParticleTypes.EXPLOSION, s.x, s.y + 0.5, s.z, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.LAVA, s.x, s.y + 0.3, s.z, 8, 0.5, 0.1, 0.5, 0);
            level.sendParticles(ParticleTypes.END_ROD, s.x, s.y + 0.3, s.z, 20, 0.2, 0.1, 0.2, 0.25);
            level.playSound(null, s.x, s.y, s.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2.5f, 0.7f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(s, s).inflate(1.6, 3, 1.6),
                    e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
                double dx = e.getX() - s.x, dz = e.getZ() - s.z;
                if (dx * dx + dz * dz > 1.6 * 1.6 || e.getY() < s.y - 1) continue;
                if (e.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(SUNFALL_DAMAGE))) e.igniteForSeconds(8);
                launch(e, new Vec3(dx, 0, dz), 0.3, 0.9);
            }
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3f, 0.8f);
        spots.clear();
        setAction(EXHAUSTED);
    }

    /** How far out the pillars of a Corona stand from whoever it's round. */
    static final double CROWN = 3.2;

    /** Eight pillars round each of them where they stand, and never one on somebody else's middle. */
    private void crown(ServerLevel level, List<ServerPlayer> fighting) {
        aims.clear();
        for (ServerPlayer p : fighting) aims.add(ground(level, p.position()));
        for (Vec3 c : aims) for (int k = 0; k < 8; k++) {
            Vec3 at = c.add(new Vec3(CROWN, 0, 0).yRot(k * Mth.PI / 4));
            if (aims.stream().allMatch(o -> o.subtract(at).horizontalDistance() > 2.4)) spots.add(ground(level, at));
        }
    }

    // ---------------------------------------------------------------- the Casting Out

    /** Where the wall of light stands while it casts them out, from the Sanctum. */
    static final double WALL = 22;

    /** The pull turned round: away from its heart, and against a wall of light that burns. Nobody is thrown past that. */
    private void casts(ServerLevel level, List<ServerPlayer> fighting) {
        Vec3 c = centre(), home = Vec3.atBottomCenterOf(sanctum);
        if (actionTicks == 1) {
            level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 4f, 1.2f);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 2f, 1.3f);
            wall.clear();
            for (int k = 0; k < 72; k++) wall.add(ground(level, home.add(new Vec3(WALL, 3, 0).yRot(k * Mth.TWO_PI / 72))));
        }
        if (actionTicks % 20 == 0) level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 4f, 1f);
        if (actionTicks % 3 == 0) for (Vec3 w : wall) level.sendParticles(ParticleTypes.END_ROD, w.x, w.y + 0.9, w.z, 1, 0.1, 0.7, 0.1, 0);
        RandomSource r = getRandom();
        for (int i = 0; i < 8; i++) {
            Vec3 to = new Vec3(8 + r.nextDouble() * 8, (r.nextDouble() - 0.5) * 6 - 3, 0).yRot(r.nextFloat() * Mth.TWO_PI);
            level.sendParticles(ModParticles.VOID_MOTE.get(), c.x, c.y, c.z, 0, to.x, to.y, to.z, 1.0);
        }
        // It shows itself for a second first, which is time to get to the middle.
        if (actionTicks > 20 && actionTicks < 90) for (ServerPlayer p : fighting) {
            Vec3 out = p.position().subtract(home).horizontal();
            double d = out.length();
            // In the middle there's hardly any of it, and past the wall there's none.
            if (d > WALL + 1.5) continue;
            Vec3 way = d < 0.1 ? Vec3.ZERO : out.scale(1 / d), v = p.getKnownMovement();
            if (d > WALL - 1.2) {
                if (actionTicks % 10 == 0) p.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(PULL_DAMAGE));
                p.setDeltaMovement(way.scale(-0.35).add(0, Math.min(0, p.getDeltaMovement().y), 0));
                p.connection.send(new ClientboundSetEntityMotionPacket(p));
            } else if (d > 3) {
                // What they are doing themselves, and the push on top of it.
                p.setDeltaMovement(new Vec3(v.x, p.getDeltaMovement().y, v.z).scale(0.6).add(way.scale(0.11)));
                p.connection.send(new ClientboundSetEntityMotionPacket(p));
            }
        }
        if (actionTicks >= 90) {
            wall.clear();
            setAction(IDLE);
        }
    }

    // ---------------------------------------------------------------- Abyssal Pull

    private void pull(ServerLevel level, List<ServerPlayer> fighting) {
        Vec3 c = centre();
        if (actionTicks == 1) {
            level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 4f, 0.5f);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 2f, 0.5f);
        }
        if (actionTicks % 20 == 0) level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 4f, 0.6f);
        RandomSource r = getRandom();
        for (int i = 0; i < 8; i++) {
            double a = r.nextDouble() * Math.PI * 2, rr = 6 + r.nextDouble() * 10, y = (r.nextDouble() - 0.5) * 6;
            double x = c.x + Math.cos(a) * rr, z = c.z + Math.sin(a) * rr;
            // A void mote's velocity is the offset to where it vanishes: here, the angel's heart.
            level.sendParticles(ModParticles.VOID_MOTE.get(), x, c.y + y, z, 0, c.x - x, -y, c.z - z, 1.0);
        }
        if (actionTicks > 10 && actionTicks < 90) {
            for (ServerPlayer p : fighting) {
                Vec3 to = c.subtract(p.position().add(0, 1, 0));
                double d = to.length();
                if (d > 32 || d < 0.5) continue;
                p.setDeltaMovement(p.getDeltaMovement().add(to.normalize().scale(0.075)));
                p.connection.send(new ClientboundSetEntityMotionPacket(p));
                if (d < 4 && actionTicks % 10 == 0) p.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(PULL_DAMAGE));
            }
        }
        if (actionTicks >= 90) setAction(IDLE);
    }

    // ---------------------------------------------------------------- Watching Eyes

    private void spawnWatchers(ServerLevel level) {
        int n = 3 + (fighters - 1);
        Vec3 c = centre();
        for (int i = 0; i < n; i++) {
            WatchingEye eye = Endgame.WATCHING_EYE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (eye == null) continue;
            double a = i * Math.PI * 2 / n;
            eye.setOwner(this, a);
            Vec3 at = c.add(Math.cos(a) * OphanimWheels.RADIUS[2], 0, Math.sin(a) * OphanimWheels.RADIUS[2]);
            eye.setPos(at.x, at.y, at.z);
            level.addFreshEntity(eye);
            tracer(level, c, at, new DustParticleOptions(EYE_VIOLET, 1.2f), 0.4);
        }
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ENDER_EYE_DEATH, SoundSource.HOSTILE, 3f, 0.5f);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 2f, 0.8f);
    }

    public List<WatchingEye> watchers(ServerLevel level) {
        return level.getEntitiesOfClass(WatchingEye.class, getBoundingBox().inflate(64), e -> e.isAlive() && e.isOwnedBy(this));
    }

    // ---------------------------------------------------------------- helpers

    /** The ground beneath a point (or the point itself if there is none within 24 blocks). */
    private Vec3 ground(ServerLevel level, Vec3 at) {
        Vec3 from = at.add(0, 1.5, 0), to = at.add(0, -24, 0);
        var hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? at : hit.getLocation();
    }

    static void ring(ServerLevel level, ParticleOptions particle, Vec3 c, double r, int n) {
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            level.sendParticles(particle, c.x + Math.cos(a) * r, c.y + 0.1, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    /** Throws a living thing outward and up; players get the motion sent straight away. */
    static void launch(LivingEntity e, Vec3 away, double out, double up) {
        Vec3 h = new Vec3(away.x, 0, away.z);
        h = h.lengthSqr() < 1e-4 ? Vec3.ZERO : h.normalize().scale(out);
        e.setDeltaMovement(e.getDeltaMovement().add(h.x, up, h.z));
        if (e instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    // ---------------------------------------------------------------- death and rewards

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
        // Its rewards fall when the death sequence ends (see tickDeath).
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        Vec3 c = centre();
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 4f, 1.4f);
        for (WatchingEye eye : watchers(level)) eye.kill(level);
        waves.clear();
        setAction(IDLE);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        float k = deathTime / (float) DEATH_TICKS;
        // It shudders in place, then is drawn up into the sky, faster and faster, before it breaks apart.
        double climb = k < 0.3f ? 0 : 0.05 + 1.1 * (k - 0.3f) * (k - 0.3f);
        setPos(getX(), getY() + climb, getZ());
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel level)) return;
        Vec3 c = centre();
        if (k >= 0.3f && deathTime % 2 == 0) level.sendParticles(ParticleTypes.END_ROD, c.x, c.y - 2, c.z, 6, 0.3, 1.5, 0.3, 0.02);
        // The wheels crack and shatter, the eyes scatter, the stolen light collapses inward, then breaks free.
        if (deathTime % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, (int) (6 + 30 * k), 0.3, 0.3, 0.3, 0.2 + 0.4 * k);
            level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 10, 3.5, 3.5, 3.5, 0.02);
        }
        if (deathTime % 10 == 0)
            level.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3f, 0.4f + k);
        if (deathTime == DEATH_TICKS - 25) {
            level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 4f, 0.8f);
        }
        if (deathTime > DEATH_TICKS - 25) {
            RandomSource r = getRandom();
            for (int i = 0; i < 10; i++) {
                double ox = r.nextGaussian() * 5, oy = r.nextGaussian() * 5, oz = r.nextGaussian() * 5;
                level.sendParticles(ModParticles.VOID_MOTE.get(), c.x + ox, c.y + oy, c.z + oz, 0, -ox, -oy, -oz, 1.0);
            }
        }
        if (deathTime < DEATH_TICKS || isRemoved()) return;
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 3, 1, 1, 1, 0);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 400, 0.3, 0.3, 0.3, 0.9);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y, c.z, 200, 0.5, 0.5, 0.5, 0.9);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 5f, 0.5f);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 5f, 0.8f);
        reward(level, Vec3.atBottomCenterOf(sanctum).add(0, 2, 0));
        remove(RemovalReason.KILLED);
    }

    /**
     * Its gifts: the experience and Wheels Within Wheels at once, for everyone who hurt it, and the {@link #rewardDrops}
     * roll in a chest that appears at the Sanctum a moment later (see {@link AbaddonGifts}).
     */
    private void reward(ServerLevel level, Vec3 c) {
        AbaddonGifts.schedule(level, sanctum, rewardDrops(getRandom(), damagers.size()));
        ExperienceOrb.award(level, c, XP);
        for (UUID id : damagers) darktorch.raziel.Deeds.note(level, id, "slain", getType());
        var advancement = level.getServer().getAdvancements().get(DarkTorchMod.id("wheels_within_wheels"));
        if (advancement == null) return;
        for (UUID id : damagers) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
            if (p != null) p.getAdvancements().award(advancement, "defeated");
        }
    }

    /**
     * Rolls what it drops for this many fighters (players who hurt it): {@link #CORES_BASE} Angel Core, plus one for
     * each of {@link #BONUS_CORE_CHANCES} that hits, plus one at {@link #CORE_CHANCE_PER_FIGHTER} for each fighter,
     * with no cap; {@link #STARS_BASE} nether stars plus one at
     * {@link #EXTRA_STAR_CHANCE}; the Eye of the Ophanim at {@link #EYE_OF_THE_OPHANIM_CHANCE}; and ender eyes, ender
     * pearls and blaze rods, each uniform between its min and max. Stacks are split to fit each item's max stack size
     * (pearls stack to 16).
     */
    public static List<ItemStack> rewardDrops(RandomSource random, int fighters) {
        List<ItemStack> out = new ArrayList<>();
        int cores = CORES_BASE;
        for (float chance : BONUS_CORE_CHANCES) if (random.nextFloat() < chance) cores++;
        for (int i = 0; i < fighters; i++) if (random.nextFloat() < CORE_CHANCE_PER_FIGHTER) cores++;
        addSplit(out, new ItemStack(Endgame.ANGEL_CORE.get()), cores);
        addSplit(out, new ItemStack(Items.NETHER_STAR), STARS_BASE + (random.nextFloat() < EXTRA_STAR_CHANCE ? 1 : 0));
        if (random.nextFloat() < EYE_OF_THE_OPHANIM_CHANCE) out.add(new ItemStack(Endgame.EYE_OF_THE_OPHANIM.get()));
        addSplit(out, new ItemStack(Items.ENDER_EYE), random.nextIntBetweenInclusive(ENDER_EYES_MIN, ENDER_EYES_MAX));
        addSplit(out, new ItemStack(Items.ENDER_PEARL), random.nextIntBetweenInclusive(ENDER_PEARLS_MIN, ENDER_PEARLS_MAX));
        addSplit(out, new ItemStack(Items.BLAZE_ROD), random.nextIntBetweenInclusive(BLAZE_RODS_MIN, BLAZE_RODS_MAX));
        return out;
    }

    private static void addSplit(List<ItemStack> out, ItemStack kind, int count) {
        int max = kind.getMaxStackSize();
        while (count > 0) {
            int n = Math.min(max, count);
            out.add(kind.copyWithCount(n));
            count -= n;
        }
    }

    // ---------------------------------------------------------------- client: wheels and embers

    private void clientTick() {
        spinO = spin;
        alignO = align;
        eclipseO = eclipse;
        heatO = heat;
        int p = phase(), a = action();
        float age = actionAge(0);
        float speed = p == AWAKENING ? Math.min(1f, age / AWAKEN_TICKS) : p == JUDGEMENT ? 2.2f : 1f;
        if (enraged()) speed *= 1.3f;
        if (a == GROUNDED || a == EXHAUSTED) speed *= 0.1f;
        if (a == TRANSITION) speed *= 3f;
        if (a == BEAT) speed *= 0.15f;
        // Casting out, they go the other way.
        if (a == CASTING) speed *= -2f;
        if (isDeadOrDying()) speed = 4f;
        spin += speed;
        float alignTo = a == RISE || a == DIVE || a == GROUNDED || a == STOOP_RISE || a == STOOP || a == LEVEL ? 1f : 0f;
        align += (alignTo - align) * (a == LEVEL ? 0.3f : 0.12f);
        eclipse += ((p == ECLIPSE ? 1f : 0f) - eclipse) * 0.05f;
        heat += ((p == JUDGEMENT ? 1f : 0f) - heat) * 0.05f;

        Level level = level();
        RandomSource r = getRandom();
        Vec3 c = centre();
        // Embers shed from the rims (void motes in the Eclipse), sparks, and void boiling off the angel.
        int sheds = isDeadOrDying() ? 6 : 3;
        for (int n = 0; n < sheds; n++) {
            int i = r.nextInt(OphanimWheels.COUNT);
            var plane = OphanimWheels.plane(i, spin, align, heat);
            var pt = OphanimWheels.rim(plane, OphanimWheels.RADIUS[i], r.nextFloat() * Mth.TWO_PI);
            double x = c.x + pt.x, y = c.y + pt.y, z = c.z + pt.z;
            if (eclipse > 0.5f) level.addParticle(r.nextBoolean() ? ModParticles.VOID_MOTE.get() : ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0, 0.02, 0);
            else level.addParticle(heat > 0.5f && r.nextInt(4) == 0 ? ParticleTypes.END_ROD : ParticleTypes.FLAME, x, y, z, 0, 0.01, 0);
        }
        // A thin wisp now and then, not a cloud: it has to stay easy to see.
        if (r.nextInt(eclipse > 0.5f ? 8 : 20) == 0)
            level.addParticle(ModParticles.VOID_FOG.get(), c.x + r.nextGaussian() * 0.6, c.y + r.nextGaussian() * 0.8, c.z + r.nextGaussian() * 0.6, 0, 0.01, 0);
        if (heat > 0.5f && r.nextInt(6) == 0) level.addParticle(ParticleTypes.LAVA, c.x, c.y, c.z, 0, 0, 0);
    }

    /** How hard the world shakes round it right now (0..1). */
    public float shake() {
        if (isDeadOrDying()) return Math.min(1f, deathTime / (float) DEATH_TICKS + 0.3f);
        float age = actionAge(0);
        return switch (phase() == AWAKENING ? -1 : action()) {
            case -1 -> 0.5f;
            case TRANSITION -> 0.7f;
            case GROUNDED -> age < 14 ? 1f - age / 14f * 0.6f : 0f;
            case EXHAUSTED -> age < 8 ? 0.6f : 0f;
            case PULL, CASTING -> 0.25f;
            default -> 0f;
        };
    }

    // ---------------------------------------------------------------- saving

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Phase", phase());
        out.putBoolean("Enraged", enraged());
        out.putInt("FightTicks", fightTicks);
        out.putInt("Fighters", fighters);
        out.putBoolean("SecondWatch", secondWatch);
        if (sanctum != null) out.store("Sanctum", BlockPos.CODEC, sanctum);
        out.store("Damagers", UUIDUtil.CODEC.listOf(), new ArrayList<>(damagers));
        if (summoner != null) out.store("Summoner", UUIDUtil.CODEC, summoner);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(DATA_PHASE, in.getIntOr("Phase", AWAKENING));
        entityData.set(DATA_ENRAGED, in.getBooleanOr("Enraged", false));
        fightTicks = in.getIntOr("FightTicks", 0);
        fighters = in.getIntOr("Fighters", 1);
        secondWatch = in.getBooleanOr("SecondWatch", false);
        in.read("Sanctum", BlockPos.CODEC).ifPresent(p -> sanctum = p);
        in.read("Damagers", UUIDUtil.CODEC.listOf()).ifPresent(damagers::addAll);
        summoner = in.read("Summoner", UUIDUtil.CODEC).orElse(null);
        retitle();
    }

    // ---------------------------------------------------------------- for the game tests

    /** Set for a boss a test jumped into a phase: it burns no hollow, so tests running beside it keep their blocks. */
    private boolean forced;

    /** Sets it doing something, as if it had chosen to. */
    public void forceAction(int action) {
        setAction(action);
    }

    /** What it would do next, for a run of choices, each of them remembered. */
    public List<Integer> choices(int n) {
        fallCd = sunCd = pullCd = 0;
        List<Integer> all = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            int next = next(getRandom());
            memory.used(next, plain(next) == next);
            all.add(next);
        }
        return all;
    }

    /** Jumps straight into a phase, as if the fight had got there. */
    public void forcePhase(int phase) {
        forced = true;
        entityData.set(DATA_PHASE, phase);
        setAction(IDLE);
        if (sanctum == null) sanctum = blockPosition();
        if (phase == ECLIPSE && level() instanceof ServerLevel level) spawnWatchers(level);
    }
}
