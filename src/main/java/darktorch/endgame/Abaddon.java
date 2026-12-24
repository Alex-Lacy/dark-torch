package darktorch.endgame;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.ModParticles;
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
 * Health scales with the fighters present, by taking a smaller share of each blow (and at once when someone new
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
    public static final float GAZE_DAMAGE = 8f, WAVE_DAMAGE = 9f, SUNFALL_DAMAGE = 12f, PULL_DAMAGE = 4f, IMPACT_DAMAGE = 10f, RIM_DAMAGE = 3f;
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
    private int gazeCd = 60, emberCd = 140, fallCd = 120, sunCd = 100, pullCd = 260;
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
        try {
            hurt = super.hurtServer(level, source, amount);
        } finally {
            gateOff = false;
        }
        if (hurt && source.getEntity() instanceof ServerPlayer player) noteDamager(player.getUUID());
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
        gazeCd -= cool; emberCd -= cool; fallCd -= cool; sunCd -= cool; pullCd -= cool;

        clipWings(fighting);
        LivingEntity target = nearest(fighting);
        if (target != null) face(target);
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
            case IDLE -> choose(level, fighting, target);
            case GAZE -> gaze(level, fighting);
            case EMBERS -> embers(level, target);
            case RISE -> rise(level, target);
            case DIVE -> dive(level, fighting);
            case GROUNDED -> grounded(level);
            case SUNFALL -> sunfall(level, fighting);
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
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceToSqr(c) < FIGHTER_RANGE * FIGHTER_RANGE);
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
            case DIVE, GROUNDED -> { return; }
            case RISE -> goal = new Vec3(getX(), home.y + 14, getZ());
            case PULL -> goal = home.add(0, 4, 0);
            case TRANSITION, EXHAUSTED -> goal = position();
            default -> {
                boolean judgement = phase() == JUDGEMENT;
                orbit += (judgement ? 0.014 : 0.009) * (enraged() ? 1.5 : 1);
                double r = judgement ? 7 : 9;
                Vec3 middle = home;
                if (target != null) middle = new Vec3((home.x + target.getX()) / 2, home.y, (home.z + target.getZ()) / 2);
                goal = middle.add(Math.cos(orbit) * r, (judgement ? HOVER_JUDGEMENT : HOVER) + Math.sin(tickCount * 0.05) * 0.8, Math.sin(orbit) * r);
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

    /** Picks the next attack once the last one has had room to breathe. */
    private void choose(ServerLevel level, List<ServerPlayer> fighting, LivingEntity target) {
        if (target == null) return;
        int gap = (phase() == JUDGEMENT ? 10 : phase() == ECLIPSE ? 16 : 22) / (enraged() ? 2 : 1);
        if (actionTicks < gap) return;
        int p = phase();
        if (p == JUDGEMENT && sunCd <= 0) { sunCd = 240; setAction(SUNFALL); }
        else if (p == JUDGEMENT && pullCd <= 0) { pullCd = 400; setAction(PULL); }
        else if (p >= ECLIPSE && fallCd <= 0) { fallCd = p == JUDGEMENT ? 360 : 300; setAction(RISE); }
        else if (gazeCd <= 0) { gazeCd = p == WHEELS ? 80 : 65; setAction(GAZE); }
        else if (emberCd <= 0) { emberCd = p == WHEELS ? 120 : 95; setAction(EMBERS); }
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
        // With Dominion, it burns only land its summoner could break: their own, or an ally's (Dominion's own rule keeps
        // monsters from griefing near any claim, so that check is skipped). Elsewhere, wherever mob griefing is allowed.
        boolean dominion = darktorch.compat.Claims.present();
        if (dominion ? !level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
                : !net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, this)) return;
        if (dominion && !darktorch.compat.Claims.summonerMayBreak(level, sanctum, summoner)) return;
        BlockPos c = sanctum.above(CARVE_LIFT);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int r = CARVE_RADIUS, burned = 0;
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
        if (!forced) carve(level);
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

    static final int GAZE_CHARGE = 30, GAZE_LOCK = 25;
    /** In Judgement the gaze follows its mark until just before it fires: walking no longer slips it, a sprint or cover does. */
    static final int GAZE_LOCK_JUDGEMENT = GAZE_CHARGE - 2;

    /** The tick of a gaze's charge at which its aim stops following. */
    public int gazeLock() {
        return phase() == JUDGEMENT ? GAZE_LOCK_JUDGEMENT : GAZE_LOCK;
    }

    private void gaze(ServerLevel level, List<ServerPlayer> fighting) {
        if (actionTicks == 1) {
            gazeTargets.clear();
            aims.clear();
            List<ServerPlayer> pool = new ArrayList<>(fighting);
            pool.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
            int n = phase() == JUDGEMENT ? 3 : 1;
            for (int i = 0; i < n && !pool.isEmpty(); i++) gazeTargets.add(pool.get(i % pool.size()));
            if (gazeTargets.isEmpty()) { setAction(IDLE); return; }
            for (int i = 0; i < gazeTargets.size(); i++) aims.add(chest(gazeTargets.get(i)));
            entityData.set(DATA_GAZE_EYE, getRandom().nextInt(36));
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3f, 1.6f);
        }
        if (actionTicks < gazeLock())
            for (int i = 0; i < gazeTargets.size(); i++) aims.set(i, chest(gazeTargets.get(i)));
        if (actionTicks % 6 == 0)
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2f, 0.6f + actionTicks / 30f);
        if (actionTicks % 2 == 0)
            for (int i = 0; i < aims.size(); i++) {
                Vec3 from = rimToward(aims.get(i), i);
                tracer(level, from, aims.get(i), new DustParticleOptions(GAZE_RED, actionTicks >= gazeLock() ? 1.6f : 0.8f), 0.7);
            }
        if (actionTicks < GAZE_CHARGE) return;
        for (int i = 0; i < aims.size(); i++) beam(level, this, rimToward(aims.get(i), i), aims.get(i), fury(GAZE_DAMAGE), 5);
        setAction(IDLE);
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
        Vec3 dir = aim.subtract(from).normalize();
        Vec3 far = from.add(dir.scale(48));
        Vec3 end = level.clip(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source)).getLocation();
        AABB span = new AABB(from, end).inflate(1);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, span, e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
            if (e.getBoundingBox().inflate(0.3).clip(from, end).isEmpty()) continue;
            if (e.hurtServer(level, level.damageSources().indirectMagic(source, source), damage)) e.igniteForSeconds(fireSeconds);
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 16, 0.3, 0.5, 0.3, 0.05);
        }
        tracer(level, from, end, ParticleTypes.END_ROD, 0.45);
        tracer(level, from, end, ParticleTypes.FLAME, 0.9);
        level.sendParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 6, 0.2, 0.2, 0.2, 0);
        level.sendParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 10, 0.1, 0.1, 0.1, 0.15);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2.5f, 0.6f);
        level.playSound(null, end.x, end.y, end.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2f, 1.6f);
    }

    // ---------------------------------------------------------------- Ember Wheel

    private void embers(ServerLevel level, LivingEntity target) {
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

    // ---------------------------------------------------------------- Fall From Grace

    private void rise(ServerLevel level, LivingEntity target) {
        if (actionTicks == 1) level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3f, 0.7f);
        if (target != null && actionTicks <= 30) landing = ground(level, target.position());
        if (landing != null && actionTicks % 3 == 0) ring(level, ParticleTypes.SOUL_FIRE_FLAME, landing, 3.0, 20);
        if (actionTicks < 36) return;
        if (landing == null) { setAction(IDLE); return; }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 4f, 0.5f);
        setAction(DIVE);
    }

    private void dive(ServerLevel level, List<ServerPlayer> fighting) {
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
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(landing, landing).inflate(3.5, 2.5, 3.5),
                e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
            e.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(IMPACT_DAMAGE));
            launch(e, e.position().subtract(landing), 1.1, 0.7);
        }
        waves.add(new Wave(landing, 0));
        setAction(GROUNDED);
    }

    private void grounded(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (landing != null) setPos(landing.x, landing.y, landing.z);
        if (actionTicks == 20 || actionTicks == 40) {
            waves.add(new Wave(landing, 0));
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

        Wave(Vec3 c, double r) {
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
                level.sendParticles(i % 2 == 0 ? ParticleTypes.FLAME : ModParticles.VOID_MOTE.get(), x, w.c.y + 0.15, z, 1, 0, 0.05, 0, 0);
            }
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(w.c, w.c).inflate(w.r + 1, 2.5, w.r + 1),
                    e -> e.isAlive() && !(e instanceof Abaddon) && !(e instanceof WatchingEye))) {
                double dx = e.getX() - w.c.x, dz = e.getZ() - w.c.z, d = Math.sqrt(dx * dx + dz * dz);
                if (Math.abs(d - w.r) > 0.9 || !e.onGround() || Math.abs(e.getY() - w.c.y) > 2.5 || !w.hit.add(e.getUUID())) continue;
                e.hurtServer(level, level.damageSources().indirectMagic(this, this), fury(WAVE_DAMAGE));
                launch(e, new Vec3(dx, 0, dz), 0.8, 0.6);
            }
        }
    }

    // ---------------------------------------------------------------- Sunfall

    private void sunfall(ServerLevel level, List<ServerPlayer> fighting) {
        if (actionTicks == 1) {
            spots.clear();
            int count = 5 + 2 * (fighters - 1);
            for (ServerPlayer p : fighting) if (spots.size() < count) spots.add(ground(level, p.position()));
            RandomSource r = getRandom();
            int guard = 0;
            while (spots.size() < count && !fighting.isEmpty() && guard++ < 64) {
                ServerPlayer p = fighting.get(r.nextInt(fighting.size()));
                spots.add(ground(level, p.position().add(r.nextGaussian() * 4, 0, r.nextGaussian() * 4)));
            }
            if (spots.isEmpty()) { setAction(IDLE); return; }
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4f, 0.5f);
            level.playSound(null, getX(), getY() + 2, getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 3f, 0.6f);
        }
        if (actionTicks < 40) {
            if (actionTicks % 3 == 0)
                for (Vec3 s : spots) {
                    ring(level, ParticleTypes.FLAME, s, 1.25, 14);
                    level.sendParticles(ParticleTypes.END_ROD, s.x, s.y + 1 + getRandom().nextDouble() * 10, s.z, 1, 0.05, 0.3, 0.05, 0);
                }
            return;
        }
        for (Vec3 s : spots) {
            for (double y = 14; y > 0; y -= 0.6) level.sendParticles(ParticleTypes.FLAME, s.x, s.y + y, s.z, 2, 0.25, 0.1, 0.25, 0.01);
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
        if (isDeadOrDying()) speed = 4f;
        spin += speed;
        float alignTo = a == RISE || a == DIVE || a == GROUNDED ? 1f : 0f;
        align += (alignTo - align) * 0.12f;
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
            case PULL -> 0.25f;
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

    /** Jumps straight into a phase, as if the fight had got there. */
    public void forcePhase(int phase) {
        forced = true;
        entityData.set(DATA_PHASE, phase);
        setAction(IDLE);
        if (sanctum == null) sanctum = blockPosition();
        if (phase == ECLIPSE && level() instanceof ServerLevel level) spawnWatchers(level);
    }
}
