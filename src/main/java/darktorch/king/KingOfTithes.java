package darktorch.king;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.mob.SquareOn;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Malki-Tzedek, the King of Tithes (chesed-boss-king-of-tithes.md, draft 2).
 *
 * <p>Form one, the Audience: he walks at whoever hit him last and Sweeps, calls the Reckoning (his eight clouds strung
 * across the hall, bolts in three rows with a gap), and Anoints. Every tenth blow is his: at nine points on his crown he
 * demands payment at the Coffer, and a blow struck unpaid takes a heart. Form two, the Storm, from half health: he sits,
 * the hall storms and heals everything, until rods have grounded its charges. Form three, the Debtor: sudden, not quick;
 * now his own attacks count, and at nine he must cross the hall to pay. At the end, the floor's mercy saves him once,
 * and he kneels with bread and wine: eat and he is spared, strike him by hand and he dies.
 *
 * <p>PROVISIONAL numbers, for Balance (section 14): all of TUNING below. Raw damage is set high because the spec's
 * hearts are hearts lost through full enchanted netherite.
 */
public final class KingOfTithes extends Monster {
    // ---- Tuning ----
    static final double HEALTH = 900, MORE = 0.6, WALK = 0.16;
    static final float SWEEP = 16, RECKON = 34, JOLT = 8, UNPAID = 10, STRIDE = 22, GROUND = 22, SUMMONS = 16;
    static final int CROWN = 9, MOST_TAKEN = 5, GRACE = 30, DEMAND = 80, PAY = 20, CHARGES = 6, RODS = 6, RODS_MORE = 3;
    static final double CAP = 1 / 15.0, STORM_CAP = 0.65, HEAVY = 0.03, DEBT_BREAK = 0.04;

    /** How high his clouds hang over the floor for the Reckoning, and over a head for the Anointing. */
    private static final double CLOUD_UP = 9, OIL_UP = 6;

    // ---- Actions, synced for the renderer ----
    public static final int GATHER = 0, RISE = 1, IDLE = 2, WALKING = 3, SWEEPING = 4, RECKONING = 5, ANOINTING = 6, DEMANDING = 7, BOWING = 8,
            TO_THRONE = 9, SEATED = 10, STORM_BREAKS = 11, STILL = 12, STRIDING = 13, GROUNDING = 14, SUMMONING = 15, KNEELING = 16, GONE = 17, HIGH_SWEEP = 18;
    /** The high sweep's line runs this far above his floor: over the heads of those standing, through anyone flying or on a pillar top. */
    public static final double HIGH = 3;

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(KingOfTithes.class, EntityDataSerializers.INT);
    /** Points lit on his crown, 0 to 9. */
    private static final EntityDataAccessor<Integer> DATA_CROWN = SynchedEntityData.defineId(KingOfTithes.class, EntityDataSerializers.INT);
    /** 1, 2 or 3; 4 kneeling. */
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(KingOfTithes.class, EntityDataSerializers.INT);
    /** His clouds are out across the hall for the Reckoning. */
    private static final EntityDataAccessor<Boolean> DATA_BARE = SynchedEntityData.defineId(KingOfTithes.class, EntityDataSerializers.BOOLEAN);

    // ---- The fight ----
    private ThroneHall.Hall hall;
    private BlockPos coffer;
    private boolean offering, again;
    private final Set<UUID> fighters = new LinkedHashSet<>();
    private final Map<UUID, Integer> taken = new HashMap<>();
    private UUID lastHit, lastPayer;
    private int actionTicks, cooldown = 40, charges, chargesMost, sinceGrounded, demandSince = -1, debtDamage;
    private boolean rackFilled, mercied, secondMobs;
    private float debtStart;
    private final List<KingFight.Bolt> bolts = new ArrayList<>();
    private final Map<UUID, Integer> near = new HashMap<>(), paying = new HashMap<>();
    private Vec3 oil, gap;
    private int oilUntil, row;
    private boolean groundedThisVolley;
    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.darktorch.king_of_tithes"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);

    // ---- Client ----
    private int actionStart, seenAction, lastAction, crownStart;
    private float lastActionAge;

    public KingOfTithes(EntityType<? extends KingOfTithes> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 200;
        bar.setVisible(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, WALK)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }

    void start(ServerLevel level, ThroneHall.Hall hall, BlockPos coffer, boolean offering, boolean again) {
        this.hall = hall;
        this.coffer = coffer.immutable();
        this.offering = offering;
        this.again = again;
        ThroneHall.restore(level, hall.corner(), hall.rotation());
        ThroneHall.flood(level, hall, false);
        ThroneHall.windows(level, hall, 0);
        Vec3 seat = hall.centre(SITTING);
        snapTo(seat.x, seat.y, seat.z, yaw(hall.rotation()), 0);
        setAction(GATHER);
        List<ServerPlayer> in = here(level);
        for (ServerPlayer p : in) fighters.add(p.getUUID());
        int n = Math.max(1, in.size());
        // Past the game's cap of 1,024 (two players or more), each blow takes a matching share instead.
        darktorch.boss.BossHealth.setWorth(this, HEALTH * (1 + MORE * (n - 1)));
        setHealth(getMaxHealth());
        rack(level, RODS + RODS_MORE * (n - 1));
        mobs(level, 2 * n);
        level.playSound(null, coffer, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 3f, 0.6f);
    }

    /** He faces down the hall, toward the gate. */
    private static float yaw(Rotation r) {
        return switch (r) {
            case NONE -> 180;
            case CLOCKWISE_90 -> -90;
            case CLOCKWISE_180 -> 0;
            case COUNTERCLOCKWISE_90 -> 90;
        };
    }

    public ThroneHall.Hall hall() {
        return hall;
    }

    // ---- Synced data ----

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, GATHER);
        builder.define(DATA_CROWN, 0);
        builder.define(DATA_FORM, 1);
        builder.define(DATA_BARE, false);
    }

    public int action() { return entityData.get(DATA_ACTION); }
    public int crown() { return entityData.get(DATA_CROWN); }
    public int form() { return entityData.get(DATA_FORM); }
    public boolean bare() { return entityData.get(DATA_BARE); }
    public float actionAge(float partial) { return tickCount - actionStart + partial; }
    public float crownAge(float partial) { return tickCount - crownStart + partial; }
    public int lastAction() { return lastAction; }
    public float lastActionAge() { return lastActionAge; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_CROWN.equals(key)) crownStart = tickCount;
        if (DATA_ACTION.equals(key)) {
            lastAction = seenAction;
            lastActionAge = actionAge(0);
            seenAction = action();
            actionStart = tickCount;
        }
    }

    private void setAction(int a) {
        entityData.set(DATA_ACTION, a);
        actionTicks = 0;
    }

    private void crown(int points) {
        entityData.set(DATA_CROWN, Mth.clamp(points, 0, CROWN));
        // While the tenth is due the Coffer blazes with his crown.
        if (coffer == null || !(level() instanceof ServerLevel level) || !level.isLoaded(coffer)) return;
        var b = level.getBlockState(coffer);
        if (b.is(King.COFFER.get()) && b.getValue(TitheCofferBlock.LIT) != points >= CROWN) level.setBlock(coffer, b.setValue(TitheCofferBlock.LIT, points >= CROWN), Block.UPDATE_ALL);
    }

    private void form(int f) {
        entityData.set(DATA_FORM, f);
    }

    // ---- Body ----

    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean startRiding(Entity entity, boolean force, boolean events) { return false; }
    @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public boolean isInvisible() { return action() == GATHER && (level().isClientSide() ? actionAge(0) : actionTicks) < 40 || super.isInvisible(); }

    /** Where he sits: his feet on the dais, the seat under him (his sitting shape is two blocks up from his feet). */
    public static final BlockPos SITTING = new BlockPos(12, 3, 40), BEFORE_THRONE = new BlockPos(12, 3, 38), BREAD_AT = new BlockPos(10, 1, 34);

    @Override
    public void travel(Vec3 input) {
        int a = action();
        if (a == WALKING || a == TO_THRONE || a == STRIDING) super.travel(input);
        else {
            setDeltaMovement(0, getDeltaMovement().y, 0);
            super.travel(Vec3.ZERO);
        }
    }

    // ---- Who is in the hall ----

    private List<ServerPlayer> here(ServerLevel level) {
        if (hall == null) return List.of();
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && hall.inside(p.position()));
    }

    private List<ServerPlayer> fighting(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : here(level)) if (fighters.contains(p.getUUID()) && !p.isCreative()) out.add(p);
        return out;
    }

    private ServerPlayer target(ServerLevel level) {
        List<ServerPlayer> in = fighting(level);
        if (in.isEmpty()) return null;
        for (ServerPlayer p : in) if (p.getUUID().equals(lastHit)) return p;
        ServerPlayer best = null;
        for (ServerPlayer p : in) if (best == null || p.distanceToSqr(this) < best.distanceToSqr(this)) best = p;
        return best;
    }

    private ServerPlayer furthest(ServerLevel level, boolean airFirst) {
        ServerPlayer best = null;
        for (ServerPlayer p : fighting(level)) {
            if (airFirst && !p.onGround() && (p.isFallFlying() || p.getAbilities().flying || p.getY() > getY() + 3)) return p;
            if (best == null || p.distanceToSqr(this) > best.distanceToSqr(this)) best = p;
        }
        return best;
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (hall == null) {
            discard();
            return;
        }
        KingFight.FIGHTS.putIfAbsent(coffer, this);
        actionTicks++;
        bar(level);
        gate(level);
        bolts(level);
        hearts(level);
        paying(level);
        oil(level);
        List<ServerPlayer> in = fighting(level);
        // Everyone dead or gone: he dissolves.
        if (in.isEmpty() && action() != GATHER && action() != GONE) {
            end(level, false, null);
            return;
        }
        switch (action()) {
            case GATHER -> gather(level);
            case RISE -> { if (actionTicks >= 30) setAction(IDLE); }
            case GONE -> { if (actionTicks > 30) discard(); }
            case KNEELING -> kneel(level);
            case TO_THRONE -> toThrone(level);
            case SEATED -> seated(level, in);
            case STORM_BREAKS -> { if (actionTicks >= 40) { form(3); setAction(STILL); cooldown = 20; } }
            case DEMANDING -> demand(level);
            case BOWING -> { if (actionTicks >= 20) setAction(IDLE); }
            case SWEEPING -> sweep(level, false);
            case HIGH_SWEEP -> sweep(level, true);
            case RECKONING -> reckon(level);
            case ANOINTING -> anoint(level);
            case STRIDING -> stride(level);
            case GROUNDING -> grounding(level);
            case SUMMONING -> summons(level);
            default -> { if (!held) choose(level, in); }
        }
        if (form() == 1 && action() != GATHER && action() != RISE && !held) robe(level, in);
    }

    /** The Coffer spits back what was offered, thunder, and cloud pours down onto the throne and thickens into him. */
    private void gather(ServerLevel level) {
        int length = again ? 60 : offering ? 120 : 80;
        Vec3 seat = position();
        if (actionTicks % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, seat.x, seat.y + 3 + (length - actionTicks) * 0.08, seat.z, 12, 1.2, 1.2, 1.2, 0.02);
        if (actionTicks == length / 2) level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.5f, 0.5f);
        if (actionTicks < length) return;
        setAction(RISE);
        onFeet();
        bar.setVisible(true);
    }

    /** Off the seat: he is carried about a block and a half forward as he stands up (the art's note), clear of the throne. */
    private void onFeet() {
        Vec3 f = Vec3.directionFromRotation(0, getYRot()).scale(1.6);
        setPos(getX() + f.x, getY(), getZ() + f.z);
    }

    private void choose(ServerLevel level, List<ServerPlayer> in) {
        int f = form();
        ServerPlayer t = target(level);
        if (t == null) return;
        getLookControl().setLookAt(t, 30, 30);
        if (f == 1 && getHealth() <= getMaxHealth() * 0.5) {
            toStorm(level);
            return;
        }
        if (f == 3 && crown() >= CROWN) {
            // His own tenth is due: he crosses the hall to pay it.
            setAction(WALKING);
            getNavigation().moveTo(Vec3.atCenterOf(coffer).x, coffer.getY(), Vec3.atCenterOf(coffer).z, 1.0);
            if (debtStart < 0) {
                debtStart = getHealth();
            }
            if (distanceToSqr(Vec3.atCenterOf(coffer)) < 9) payOwn(level);
            if (debtStart - getHealth() >= getMaxHealth() * DEBT_BREAK) staggered(level);
            return;
        }
        if (--cooldown > 0) {
            if (f == 1) walkAt(t, 1.0);
            else if (f == 3 && action() != STILL) setAction(STILL);
            return;
        }
        if (f == 1) {
            boolean air = !t.onGround() && (t.isFallFlying() || t.getAbilities().flying);
            double d = t.distanceTo(this);
            int pick = level.getRandom().nextInt(10);
            // Up on a pillar top, or in the air near him: the high sweep, level with his crown (boss-behaviour-pass-2026-12-25.md, the King).
            boolean up = t.getY() >= getY() + HIGH - 0.5;
            if (up && d < 11 && (!air || pick < 5)) start(HIGH_SWEEP, t);
            else if (air || pick < 2) start(ANOINTING, furthest(level, true));
            else if (d < 11 && pick < 7) start(SWEEPING, t);
            else start(RECKONING, t);
        } else if (f == 3) {
            ServerPlayer far = furthest(level, true);
            boolean air = far != null && !far.onGround() && (far.isFallFlying() || far.getAbilities().flying);
            if (far != null && (air || far.distanceTo(this) > 14)) start(SUMMONING, far);
            else if (overChannel() && level.getRandom().nextInt(3) == 0) start(GROUNDING, t);
            else start(STRIDING, t);
            // The law binds him now: each of his attacks lights a point.
            crown(crown() + 1);
            if (crown() >= CROWN) {
                debtStart = -1;
                level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2f, 1.3f);
                KingFight.say(in, "message.darktorch.king.he_owes");
            }
        }
    }

    private ServerPlayer aimed;

    private void start(int action, ServerPlayer at) {
        aimed = at;
        getNavigation().stop();
        if (at != null) getLookControl().setLookAt(at, 60, 60);
        setAction(action);
    }

    private void walkAt(Entity t, double speed) {
        if (action() != WALKING) setAction(WALKING);
        if (tickCount % 10 == 0) getNavigation().moveTo(t, speed);
    }

    private boolean overChannel() {
        return hall.channel(blockPosition().below()) || hall.channel(blockPosition());
    }

    // ---- Form one ----

    /**
     * The sceptre low behind him for a second; then a line of chained lightning 12 long sweeps a quarter circle in front. High, the sceptre
     * is level with his crown and the line runs 3 blocks up, over the heads of those standing.
     */
    /** Everyone the last sweep found, for its test: other harm can land in the same window. */
    private final Set<UUID> swept = new HashSet<>();

    public boolean swept(Entity e) {
        return swept.contains(e.getUUID());
    }

    private void sweep(ServerLevel level, boolean high) {
        if (actionTicks == 1) swept.clear();
        if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 1.2f, 1.6f);
        if (actionTicks < 20) {
            if (aimed != null) {
                getLookControl().setLookAt(aimed, 30, 30);
                // It goes where he's turned, so all of him turns: with only his head it went wherever he had last walked.
                Vec3 to = aimed.position().subtract(position());
                if (to.horizontalDistanceSqr() > 0.01) setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG), 30));
            }
            return;
        }
        if (actionTicks <= 28) {
            // From his right to his left, an eighth of the quarter each tick.
            float from = getYRot() - 45 + (actionTicks - 20) * 11.25f, to = from + 11.25f;
            Set<UUID> hit = new HashSet<>();
            for (float a = from; a <= to; a += 2.5f) {
                Vec3 dir = Vec3.directionFromRotation(0, a);
                for (double r = 1.5; r <= 12; r += 0.75) {
                    Vec3 at = position().add(dir.scale(r)).add(0, high ? HIGH + 1 : 1, 0);
                    BlockPos b = BlockPos.containing(at);
                    if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() && !level.getBlockState(b).is(net.minecraft.tags.BlockTags.LIGHTNING_RODS)) break;
                    for (int dy = -1; dy <= 2; dy++) KingFight.melt(level, b.above(dy));
                    if (r % 1.5 < 0.75) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.1, 0.3, 0.1, 0.05);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.8, high ? 1.0 : 1.5, 0.8), e -> e != this && e.isAlive())) {
                        if (!hit.add(e.getUUID())) continue;
                        swept.add(e.getUUID());
                        float dmg = e instanceof Player p && p.isBlocking() ? SWEEP / 2 : SWEEP;
                        KingFight.shock(level, e, dmg, 30);
                        // It jumps to anyone in water within 3 blocks.
                        for (LivingEntity w : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(3), x -> x != this && x != e && x.isAlive() && KingFight.inWater(level, x)))
                            if (hit.add(w.getUUID())) KingFight.shock(level, w, SWEEP * 0.6f, 30);
                    }
                }
            }
            if (actionTicks == 24) level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.6f, 1.4f);
            return;
        }
        if (actionTicks >= 44) idle(40);
    }

    /**
     * The Reckoning: his eight clouds leave him and hang in a row across the hall in two groups with a gap of 7 between.
     * Each drops a bolt; the row moves 5 blocks down the hall, twice more. 2 seconds' warning for the first row, 1.5 for
     * the others. He is bare while they are out, and heals 1% for each row in which any bolt reaches the floor.
     */
    private void reckon(ServerLevel level) {
        if (actionTicks == 1) {
            entityData.set(DATA_BARE, true);
            row = 0;
            level.playSound(null, blockPosition(), SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 1f, 0.6f);
            int players = Math.max(1, fighting(level).size());
            gap = null;
            rowAt(level, players, 40);
        }
        if (row < 3 && actionTicks == (row == 1 ? 41 : 71)) rowAt(level, Math.max(1, fighting(level).size()), 30);
        if (actionTicks >= 110 && bolts.isEmpty()) {
            entityData.set(DATA_BARE, false);
            idle(50);
        }
    }

    /** Marks one row of the Reckoning: across the hall, with gaps for the players to stand in. */
    private void rowAt(ServerLevel level, int players, int warning) {
        ServerPlayer t = aimed != null && aimed.isAlive() ? aimed : target(level);
        if (t == null) return;
        BlockPos lt = hall.local(t.blockPosition());
        int z = Mth.clamp(lt.getZ() + 5 - row * 5, 2, ThroneHall.LONG - 12);
        int gaps = Math.max(1, players / 2);
        RandomSourceGap g = new RandomSourceGap(level, gap);
        double gx = g.next();
        gap = new Vec3(gx, 0, 0);
        long when = level.getGameTime() + warning;
        // The eight clouds across the hall, skipping the gap (or gaps).
        int placed = 0;
        for (double x = 1.5; x < ThroneHall.WIDE - 1 && placed < 8 * gaps + 4; x += 2.5) {
            boolean inGap = Math.abs(x - gx) < 3.5;
            for (int k = 1; k < gaps; k++) inGap |= Math.abs(x - ((gx + k * 8) % (ThroneHall.WIDE - 4) + 2)) < 3.5;
            if (inGap) continue;
            Vec3 at = Vec3.atBottomCenterOf(hall.at((int) x, 1, z));
            bolts.add(new KingFight.Bolt(at, when, RECKON, 60, this, row));
            // The first row's clouds leave him; each later row's have only moved on down the hall.
            Vec3 hang = at.add(0, CLOUD_UP, 0);
            KingCloud.send(level, row == 0 ? position().add(0, 3, 0) : Vec3.atBottomCenterOf(hall.at((int) x, 1, z + 5)).add(0, CLOUD_UP, 0), hang, warning + 3, false);
            placed++;
        }
        // He charges a mob by aiming one of the bolts at it.
        for (Mob m : level.getEntitiesOfClass(Mob.class, hall.space(), m -> m instanceof darktorch.abyss.mob.ChesedMobs.Charged && m.isAlive())) {
            bolts.add(new KingFight.Bolt(m.position(), when, RECKON, 0, this, row));
            break;
        }
        row++;
    }

    /** Picks where the Reckoning's gap is: anywhere at first, then no more than 6 blocks from the last. */
    private record RandomSourceGap(ServerLevel level, Vec3 last) {
        double next() {
            double lo = 4.5, hi = ThroneHall.WIDE - 5.5;
            if (last == null) return lo + level.getRandom().nextDouble() * (hi - lo);
            return Mth.clamp(last.x + (level.getRandom().nextDouble() * 12 - 6), lo, hi);
        }
    }

    /** Both arms wide: one cloud turns gold over one player, and oil pours there for 6 seconds. */
    private void anoint(ServerLevel level) {
        if (actionTicks == 1 && aimed != null) oil = aimed.position();
        if (actionTicks == 1 && oil != null) KingCloud.send(level, position().add(0, 5, 0), oil.add(0, OIL_UP, 0), 24 + 120, true);
        if (oil != null && actionTicks < 24) level.sendParticles(ParticleTypes.WAX_ON, oil.x, oil.y + OIL_UP, oil.z, 6, 0.8, 0.2, 0.8, 0);
        if (actionTicks == 24 && oil != null) {
            oilUntil = tickCount + 120;
            level.playSound(null, BlockPos.containing(oil), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 1.5f, 0.5f);
        }
        if (actionTicks >= 40) idle(40);
    }

    /** The oil's column: wings can't lift for 10 seconds; it heals whoever stands in it, and each second of that lights a point. */
    private void oil(ServerLevel level) {
        if (oil == null || tickCount > oilUntil) return;
        if (tickCount % 3 == 0) level.sendParticles(ParticleTypes.DRIPPING_HONEY, oil.x, oil.y + OIL_UP - 1, oil.z, 8, 0.8, 0.3, 0.8, 0);
        if (tickCount % 20 != 0) return;
        for (ServerPlayer p : here(level)) {
            if (Math.hypot(p.getX() - oil.x, p.getZ() - oil.z) > 1.8) continue;
            p.addEffect(new MobEffectInstance(King.OILED, 200, 0, false, true, true));
            if (p.getHealth() < p.getMaxHealth()) {
                p.heal(2);
                if (form() == 1 && crown() < CROWN) light(level, 1);
            }
        }
    }

    /** Stand within 2 blocks of him for 3 seconds and sparks crawl on you; a second later you are jolted. */
    private void robe(ServerLevel level, List<ServerPlayer> in) {
        for (ServerPlayer p : in) {
            int t = p.distanceTo(this) < 2 + getBbWidth() / 2 ? near.getOrDefault(p.getUUID(), 0) + 1 : 0;
            near.put(p.getUUID(), t);
            if (t > 60 && t % 4 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 4, 0.3, 0.6, 0.3, 0.05);
            if (t == 80) {
                KingFight.shock(level, p, JOLT, 30);
                near.put(p.getUUID(), 0);
            }
        }
    }

    private void idle(int rest) {
        cooldown = rest + getRandom().nextInt(20);
        setAction(form() == 3 ? STILL : IDLE);
    }

    // ---- The tenth ----

    /** A blow on him counted: one point, or more for a very heavy one. */
    private void light(ServerLevel level, int points) {
        int before = crown();
        crown(before + points);
        for (int k = before + 1; k <= crown(); k++) level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5f, 0.6f + k * 0.12f);
        if (crown() >= CROWN && before < CROWN) {
            demandSince = tickCount;
            level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6f, 0.5f);
            KingFight.say(fighting(level), "message.darktorch.king.demands");
            int a = action();
            if (a == IDLE || a == WALKING) setAction(DEMANDING);
        }
    }

    /** He stands, palm out, for up to 4 seconds. */
    private void demand(ServerLevel level) {
        getNavigation().stop();
        Vec3 c = Vec3.atCenterOf(coffer);
        if (tickCount % 4 == 0) {
            Vec3 from = position().add(0, getBbHeight(), 0);
            for (int k = 0; k <= 10; k++) {
                Vec3 v = from.lerp(c, k / 10.0);
                level.sendParticles(ParticleTypes.END_ROD, v.x, v.y, v.z, 1, 0, 0, 0, 0);
            }
        }
        if (actionTicks >= DEMAND || crown() < CROWN) idle(20);
    }

    /** Begins paying at the Coffer: a second there unhit. */
    void beginPaying(ServerPlayer p) {
        if (!fighters.contains(p.getUUID()) || form() != 1) return;
        if (p.getUUID().equals(lastPayer) && fighting((ServerLevel) level()).size() > 1) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.king.not_twice"));
            return;
        }
        paying.put(p.getUUID(), 0);
    }

    private void paying(ServerLevel level) {
        for (var it = paying.entrySet().iterator(); it.hasNext();) {
            var e = it.next();
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(e.getKey());
            if (p == null || p.hurtTime > 0 || p.distanceToSqr(Vec3.atCenterOf(coffer)) > 9) {
                it.remove();
                continue;
            }
            int t = e.getValue() + 1;
            e.setValue(t);
            if (t < PAY) continue;
            it.remove();
            paid(level, p);
        }
    }

    private void paid(ServerLevel level, ServerPlayer p) {
        boolean due = crown() >= CROWN;
        crown(0);
        demandSince = -1;
        lastPayer = p.getUUID();
        Vec3 c = Vec3.atCenterOf(coffer);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 0.8, c.z, 12, 0.2, 0.2, 0.2, 0.05);
        level.playSound(null, coffer, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.5f, 1.4f);
        level.playSound(null, coffer, SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1f, 1.6f);
        KingFight.say(fighting(level), "message.darktorch.king.paid");
        if (due && action() != SWEEPING && action() != HIGH_SWEEP && action() != RECKONING) setAction(BOWING);
    }

    /** Struck unpaid: the blow does nothing, a bolt falls on whoever struck, and he takes a tenth of them. */
    private void unpaid(ServerLevel level, ServerPlayer p) {
        level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6f, 0.5f);
        AbyssNet.bolt(level, p.position().add(0, 14, 0), p.getY(), p.position());
        KingFight.shock(level, p, UNPAID, 30);
        int n = taken.getOrDefault(p.getUUID(), 0);
        if (n >= MOST_TAKEN) return;
        taken.put(p.getUUID(), n + 1);
        KingFight.hearts(p, n + 1);
        level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xD0202A, 1.5f), p.getX(), p.getY() + 1.2, p.getZ(), 12, 0.2, 0.2, 0.2, 0);
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1f, 1.6f);
        p.sendOverlayMessage(Component.translatable("message.darktorch.king.tenth_taken"));
    }

    /** Hearts he has taken stay taken while they fight; if a player has died or come back, they're taken again. */
    private void hearts(ServerLevel level) {
        if (tickCount % 20 != 0) return;
        for (var e : taken.entrySet()) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(e.getKey());
            if (p == null) continue;
            var m = p.getAttribute(Attributes.MAX_HEALTH);
            boolean inHall = p.level() == level && hall.inside(p.position()) && p.isAlive();
            if (m != null && inHall != (m.getModifier(KingFight.TENTH) != null)) KingFight.hearts(p, inHall ? e.getValue() : 0);
        }
    }

    // ---- Damage ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        int a = action();
        if (a == GATHER || a == RISE || a == GONE || hall == null) return false;
        // Lightning in his hall heals him, whoever made it.
        if (source.is(DamageTypes.LIGHTNING_BOLT) || source.getDirectEntity() instanceof net.minecraft.world.entity.LightningBolt) {
            heal(amount);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + getBbHeight() / 2, getZ(), 20, 0.8, 1.5, 0.8, 0.2);
            return false;
        }
        Entity by = source.getEntity(), direct = source.getDirectEntity();
        // Damage from outside the hall does nothing.
        if (by != null && !hall.inside(by.position()) || direct != null && !hall.inside(direct.position())) return false;
        int f = form();
        // Fire does half to a body of storm, and is put out at once.
        if (source.is(DamageTypeTags.IS_FIRE)) {
            clearFire();
            if (f < 3) amount *= 0.5f;
        }
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) return false;
        ServerPlayer player = by instanceof ServerPlayer p ? p : null;
        // Damage with no player behind it is cut to a tenth.
        if (player == null) amount *= 0.1f;
        boolean blow = player != null && (direct == player || direct instanceof Projectile) && !ticking(source);
        if (f == 4) {
            // Nothing hurts him for 3 seconds; then only a blow with a weapon in hand kills him.
            if (actionTicks < 60 || !(player != null && direct == player)) return false;
            killedOnKnee(level, player);
            return true;
        }
        if (f == 2 && a != SEATED && a != TO_THRONE) return false;
        if (blow && f == 1) {
            if (crown() >= CROWN) {
                if (demandSince >= 0 && tickCount - demandSince <= GRACE) return false;
                unpaid(level, player);
                return false;
            }
        }
        // While his clouds are out he is bare and takes a quarter more.
        if (bare()) amount *= 1.25f;
        amount = (float) Math.min(darktorch.boss.BossHealth.take(this, amount), getMaxHealth() * CAP);
        // The second form can't heal him past 65%, and nothing ends the fight before the mercy.
        if (getHealth() - amount <= 0) {
            if (f == 3 && !mercied) {
                mercy(level);
                return false;
            }
            amount = getHealth() - 1;
        }
        lastHit = player != null ? player.getUUID() : lastHit;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && blow && f == 1) light(level, Math.max(1, (int) (amount / (getMaxHealth() * HEAVY))));
        if (hurt && f == 3 && crown() >= CROWN) debtDamage += (int) amount;
        return hurt;
    }

    /** Burning, poison, thorns and other ticking or thrown-back harm light nothing. */
    private static boolean ticking(DamageSource s) {
        return s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.THORNS) || s.is(DamageTypeTags.IS_EXPLOSION);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        // Poison and wither work in the last form only.
        if ((effect.is(net.minecraft.world.effect.MobEffects.POISON) || effect.is(net.minecraft.world.effect.MobEffects.WITHER)) && form() < 3) return false;
        return super.canBeAffected(effect);
    }

    @Override
    public void heal(float amount) {
        if (form() == 2) amount = Math.min(amount, (float) (getMaxHealth() * STORM_CAP) - getHealth());
        if (amount > 0) super.heal(amount);
    }

    // ---- Form two ----

    /** At half health he turns his back and walks to the throne, the rain at his heels, and sits. */
    private void toStorm(ServerLevel level) {
        form(2);
        crown(0);
        demandSince = -1;
        entityData.set(DATA_BARE, false);
        setAction(TO_THRONE);
        near.clear();
        Vec3 seat = hall.centre(BEFORE_THRONE);
        getNavigation().moveTo(seat.x, seat.y, seat.z, 1.2);
        int n = Math.max(1, fighting(level).size());
        chargesMost = charges = CHARGES * n;
        if (!rackFilled) {
            rackFilled = true;
            rack(level, RODS + RODS_MORE * (n - 1));
        }
        level.playSound(null, blockPosition(), SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.HOSTILE, 2f, 0.6f);
    }

    private void toThrone(ServerLevel level) {
        Vec3 front = hall.centre(BEFORE_THRONE), seat = hall.centre(SITTING);
        if (actionTicks % 4 == 0) level.sendParticles(ParticleTypes.RAIN, getX(), getY() + 4, getZ(), 30, 3, 0.5, 3, 0);
        if (actionTicks % 20 == 0) getNavigation().moveTo(front.x, front.y, front.z, 1.2);
        // Too far to arrive in 10 seconds: he breaks into cloud and gathers again at the steps.
        if (actionTicks >= 200 || Math.hypot(getX() - front.x, getZ() - front.z) < 2) {
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 2, getZ(), 40, 1, 2, 1, 0.05);
            snapTo(seat.x, seat.y, seat.z, yaw(hall.rotation()), 0);
            ThroneHall.flood(level, hall, true);
            ThroneHall.windows(level, hall, 1);
            setAction(SEATED);
            sinceGrounded = 0;
        }
    }

    /** Seated in his own storm: everything in the hall heals, volleys fall, water conducts, and rods take the storm's charges. */
    private void seated(ServerLevel level, List<ServerPlayer> in) {
        Vec3 seat = hall.centre(SITTING);
        snapTo(seat.x, seat.y, seat.z, yaw(hall.rotation()), 0);
        if (actionTicks % 3 == 0) level.sendParticles(ParticleTypes.RAIN, getX(), getY() + 12, getZ(), 60, 10, 1, 18, 0);
        if (actionTicks % 20 == 0)
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, hall.space(), LivingEntity::isAlive)) {
                e.clearFire();
                e.heal(1);
            }
        // Volleys as in a storm outside, for each player.
        for (ServerPlayer p : in) {
            int next = near.getOrDefault(p.getUUID(), 0) - 1;
            if (next > 0) {
                near.put(p.getUUID(), next);
                continue;
            }
            boolean air = !p.onGround() && (p.isFallFlying() || p.getAbilities().flying);
            near.put(p.getUUID(), air ? 60 + getRandom().nextInt(41) : 100 + getRandom().nextInt(61));
            volley(level, p);
        }
        // He still Sweeps anyone who comes up the dais.
        for (ServerPlayer p : in) {
            if (hall.local(p.blockPosition()).getZ() >= 36 && p.distanceTo(this) < 9 && actionTicks % 60 == 0) {
                aimed = p;
                sweepFromSeat(level);
            }
        }
        // With no rods the storm loses a charge every 20 seconds by itself.
        if (++sinceGrounded >= 400) {
            sinceGrounded = 0;
            discharge(level);
        }
        if (charges <= 0) {
            setAction(STORM_BREAKS);
            onFeet();
            ThroneHall.windows(level, hall, 0);
            level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 4f, 0.4f);
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 8, getZ(), 120, 8, 3, 8, 0.2);
            KingFight.say(in, "message.darktorch.king.storm_broken");
        }
    }

    private void sweepFromSeat(ServerLevel level) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9, 2, 9), x -> x != this && x.isAlive()))
            if (e instanceof Player) KingFight.shock(level, e, SWEEP, 30);
        for (BlockPos q : BlockPos.betweenClosed(blockPosition().offset(-9, -1, -9), blockPosition().offset(9, 3, 9))) KingFight.melt(level, q.immutable());
        level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.6f, 1.4f);
    }

    /** Three to five bolts round one player, a second's warning; a volley a rod grounds takes one charge. */
    private void volley(ServerLevel level, ServerPlayer p) {
        long when = level.getGameTime() + 20;
        int volley = tickCount;
        bolts.add(new KingFight.Bolt(p.position(), when, RECKON * 0.4f, 60, this, -1 - volley));
        Vec3 go = p.getKnownMovement().multiply(1, 0, 1);
        if (go.lengthSqr() < 0.0025) go = Vec3.directionFromRotation(0, getRandom().nextFloat() * 360).scale(0.12);
        Vec3 on = go.normalize(), side = new Vec3(-on.z, 0, on.x);
        for (int k = 0, n = 2 + getRandom().nextInt(3); k < n; k++) {
            double ahead = 3 + k * 2, out = (k % 2 == 0 ? 1 : -1) * (k == 0 ? 0.4 : 2.5 + getRandom().nextDouble() * 3);
            bolts.add(new KingFight.Bolt(p.position().add(on.scale(ahead)).add(side.scale(out)), when, RECKON * 0.4f, 60, this, -1 - volley));
        }
        level.playSound(null, p.blockPosition().above(8), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 1.2f, 0.6f);
    }

    private void discharge(ServerLevel level) {
        if (charges <= 0) return;
        charges--;
        ThroneHall.windows(level, hall, chargesMost == 0 ? 0 : charges / (double) chargesMost);
        level.playSound(null, blockPosition(), SoundEvents.COPPER_BULB_TURN_OFF, SoundSource.HOSTILE, 2f, 0.5f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 3, getZ(), 30, 1, 1.5, 1, 0.3);
    }

    // ---- The bolts ----

    private void bolts(ServerLevel level) {
        if (bolts.isEmpty()) return;
        long now = level.getGameTime();
        Map<Integer, boolean[]> rows = new HashMap<>();
        for (var it = bolts.iterator(); it.hasNext();) {
            KingFight.Bolt b = it.next();
            if (b.when() > now) {
                if (now % 2 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, b.at().x, b.at().y + 0.1, b.at().z, 4, 0.5, 0.05, 0.5, 0.02);
                continue;
            }
            it.remove();
            boolean grounded = KingFight.land(level, b);
            boolean[] r = rows.computeIfAbsent(b.row(), k -> new boolean[2]);
            if (grounded) r[0] = true;
            else r[1] = true;
        }
        for (var e : rows.entrySet()) {
            if (e.getKey() >= 0 && e.getKey() < 3) {
                // A Reckoning row in which any bolt reached the floor heals him 1%.
                if (e.getValue()[1]) super.heal((float) (getMaxHealth() * 0.01));
            } else if (e.getValue()[0] && form() == 2 && action() == SEATED) {
                sinceGrounded = 0;
                discharge(level);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 3, getZ(), 20, 0.8, 1, 0.8, 0.2);
                if (!secondMobs) {
                    secondMobs = true;
                    mobs(level, 2 * Math.max(1, fighting(level).size()));
                }
            }
        }
    }

    // ---- Form three ----

    /** Dead still, the sceptre like a crook; then three long strides and a two-handed blow. */
    private void stride(ServerLevel level) {
        if (actionTicks < 16) return;
        if (actionTicks == 16 && aimed != null) {
            getNavigation().stop();
            Vec3 to = aimed.position().subtract(position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 0.01) setYRot((float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG));
        }
        if (actionTicks <= 31) {
            Vec3 f = Vec3.directionFromRotation(0, getYRot()).scale(0.55);
            setDeltaMovement(f.x, getDeltaMovement().y, f.z);
            if (actionTicks % 5 == 1) level.playSound(null, blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.2f, 0.5f);
            return;
        }
        if (actionTicks == 33) {
            Vec3 at = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2.5));
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.2, 2, 2.2), x -> x != this && x.isAlive())) {
                e.damageCooldownTime = 0;
                e.hurtServer(level, damageSources().mobAttack(this), STRIDE);
            }
            level.playSound(null, BlockPos.containing(at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 1.5f, 0.7f);
        }
        if (actionTicks >= 53) idle(10);
    }

    /** Both hands high over a channel; he drives the sceptre into the water and all of it is live for 2 seconds. */
    private void grounding(ServerLevel level) {
        if (actionTicks == 24 || actionTicks == 44 || actionTicks == 64) {
            KingFight.conduct(level, hall, GROUND / 3, 60);
            if (actionTicks == 24) level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2f, 0.6f);
        }
        if (actionTicks >= 24 + 40 + 30) idle(10);
    }

    /** Sceptre planted, free arm raised toward one player: one column bolt on them. */
    private void summons(ServerLevel level) {
        if (actionTicks == 20 && aimed != null) bolts.add(new KingFight.Bolt(aimed.position(), level.getGameTime() + 20, SUMMONS, 60, this, 100));
        if (actionTicks >= 50) idle(10);
    }

    /** He reaches the Coffer and pays: healed 5%. */
    private void payOwn(ServerLevel level) {
        getNavigation().stop();
        crown(0);
        debtStart = -1;
        super.heal((float) (getMaxHealth() * 0.05));
        level.playSound(null, coffer, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.5f, 1.2f);
        idle(20);
    }

    /** Stopped short of paying: the bolt falls on him, and takes a tenth of his health. */
    private void staggered(ServerLevel level) {
        getNavigation().stop();
        crown(0);
        debtStart = -1;
        AbyssNet.bolt(level, position().add(0, 16, 0), getY(), position());
        level.playSound(null, blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 2.5f, 0.7f);
        float cut = (float) (getMaxHealth() * 0.1);
        if (getHealth() - cut <= 0 && !mercied) mercy(level);
        else setHealth(Math.max(1, getHealth() - cut));
        KingFight.say(fighting(level), "message.darktorch.king.he_staggers");
        idle(30);
    }

    // ---- The end ----

    /** The first blow that would kill him doesn't. He kneels, and sets out bread and wine. */
    private void mercy(ServerLevel level) {
        mercied = true;
        setHealth(1);
        form(4);
        crown(0);
        getNavigation().stop();
        setAction(KNEELING);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 2, getZ(), 80, 1, 2, 1, 0.12);
        level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2f, 1.4f);
        BlockPos bread = hall.at(BREAD_AT);
        if (level.getBlockState(bread).isAir()) level.setBlock(bread, King.BREAD.get().defaultBlockState(), Block.UPDATE_ALL);
        KingFight.say(fighting(level), "message.darktorch.king.mercy");
    }

    private void kneel(ServerLevel level) {
        if (actionTicks % 10 == 0) {
            BlockPos bread = hall.at(BREAD_AT);
            level.sendParticles(ParticleTypes.END_ROD, bread.getX() + 0.5, bread.getY() + 0.7, bread.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0.01);
        }
        // Nothing for 30 seconds: he is spared.
        if (actionTicks >= 600) end(level, true, null);
    }

    /** Someone has eaten the bread: he is spared. */
    public void eaten(ServerLevel level, ServerPlayer by) {
        if (form() != 4) return;
        end(level, true, by);
    }

    private void killedOnKnee(ServerLevel level, ServerPlayer by) {
        // Whoever kills him on his knee spends their own mercy.
        ChesedStorms.spend(by);
        end(level, false, by);
        level.playSound(null, blockPosition(), SoundEvents.WEATHER_RAIN, SoundSource.HOSTILE, 3f, 0.8f);
        level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1f, 1.6f);
        level.sendParticles(ParticleTypes.RAIN, getX(), getY() + 3, getZ(), 200, 1.5, 3, 1.5, 0);
    }

    /**
     * The fight ends, one way or another: killed on his knee, spared, or dissolved with nobody left. Every heart taken
     * comes back; a doomed palace dies.
     */
    private void end(ServerLevel level, boolean spared, ServerPlayer by) {
        boolean won = form() == 4;
        List<ServerPlayer> all = KingFight.players(level, List.copyOf(fighters));
        for (ServerPlayer p : all) KingFight.hearts(p, 0);
        taken.clear();
        BlockPos bread = hall.at(BREAD_AT);
        if (level.getBlockState(bread).is(King.BREAD.get())) level.removeBlock(bread, false);
        ThroneHall.flood(level, hall, false);
        ThroneHall.windows(level, hall, 0);
        Vec3 drop = Vec3.atCenterOf(coffer).add(Vec3.atLowerCornerOf(hall.toGate().getUnitVec3i()).scale(2));
        if (won) {
            for (ServerPlayer p : all) KingsDue.lift(p);
            List<ItemStack> loot = new ArrayList<>(Tithes.hoard(level, drop, spared ? 2 : 5));
            loot.addAll(Tribute.of(level).take(spared ? 0.1 : 1 / 3.0, getRandom()));
            // The Crown of Tithes, his own, 1 time in 6 while none is held.
            if (getRandom().nextInt(6) == 0 && darktorch.relic.RelicRegister.of(level).claim(darktorch.relic.Relics.CROWN_OF_TITHES.get())) loot.add(darktorch.relic.RelicRegister.of(level).again(darktorch.relic.Relics.CROWN_OF_TITHES.get()));
            for (ItemStack s : loot) {
                var e = new net.minecraft.world.entity.item.ItemEntity(level, drop.x, drop.y + 0.5, drop.z, s);
                e.setDeltaMovement((getRandom().nextDouble() - 0.5) * 0.3, 0.3, (getRandom().nextDouble() - 0.5) * 0.3);
                level.addFreshEntity(e);
            }
            if (spared) for (ServerPlayer p : all) {
                if (!hall.inside(p.position())) continue;
                KingsDue.favour(p, 3);
                for (ItemStack s : Tithes.hoard(level, p.position(), 1)) Tithes.give(p, s);
                p.sendSystemMessage(Component.translatable("message.darktorch.king.spared"), true);
            }
        } else {
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 2, getZ(), 60, 1.5, 2, 1.5, 0.05);
        }
        if (level.getBlockEntity(coffer) instanceof TitheCofferBlock.Coffer c && c.doomed) c.die();
        KingFight.FIGHTS.remove(coffer);
        bar.removeAllPlayers();
        bar.setVisible(false);
        if (won && !spared) {
            setHealth(0);
            die(by != null ? damageSources().playerAttack(by) : damageSources().generic());
            discard();
        } else {
            setAction(GONE);
            form(5);
            discard();
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {}

    // ---- The hall ----

    /** The gate's curtain: walked out through only from inside. Anyone else in the hall is put back outside it. */
    private void gate(ServerLevel level) {
        if (tickCount % 10 != 0) return;
        Vec3 gate = hall.centre(ThroneHall.GATE);
        level.sendParticles(ParticleTypes.FALLING_WATER, gate.x, gate.y + 3, gate.z, 20, 2.2, 2.5, 0.2, 0);
        Vec3 out = gate.add(Vec3.atLowerCornerOf(hall.toGate().getUnitVec3i()).scale(3));
        for (ServerPlayer p : here(level)) if (!fighters.contains(p.getUUID()) && !p.isCreative() && !p.isSpectator()) p.teleportTo(out.x, out.y, out.z);
        // Walking out is leaving.
        fighters.removeIf(id -> {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(id);
            return p == null || !p.isAlive() || p.level() != level || !hall.inside(p.position());
        });
    }

    private void bar(ServerLevel level) {
        bar.setProgress(Math.max(0.01f, getHealth() / getMaxHealth()));
        bar.setVisible(action() != GATHER && action() != GONE);
        AABB space = hall.space().inflate(8);
        for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (p.level() != level || !space.contains(p.position())) bar.removePlayer(p);
        for (ServerPlayer p : level.players()) if (space.contains(p.position())) bar.addPlayer(p);
        // His music (darktorch.music): a step up for the Storm and after.
        if (actionTicks % 10 == 0 && bar.isVisible() && isAlive())
            for (ServerPlayer p : bar.getPlayers()) if (p.isAlive()) darktorch.music.MusicNet.fight(p, "king_of_tithes", getId(), true, form() >= 2 ? 2 : 1);
    }

    private void rack(ServerLevel level, int rods) {
        if (level.getBlockEntity(hall.at(ThroneHall.RACK)) instanceof RodRackBlock.Rack r) r.set(rods);
    }

    /** Two Chesed mobs for each player stand in the hall: rain zombies and skeletons. */
    private void mobs(ServerLevel level, int n) {
        for (int k = 0; k < n; k++) {
            int x = 3 + getRandom().nextInt(ThroneHall.WIDE - 6), z = 4 + getRandom().nextInt(26);
            BlockPos at = hall.at(x, 1, z);
            if (!level.getBlockState(at).isAir() || !level.getBlockState(at.above()).isAir()) continue;
            var type = k % 2 == 0 ? darktorch.abyss.mob.ChesedMobs.ZOMBIE.get() : darktorch.abyss.mob.ChesedMobs.SKELETON.get();
            Mob m = type.spawn(level, at, EntitySpawnReason.EVENT);
            if (m != null) m.setPersistenceRequired();
        }
    }

    // ---- Saving ----

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (hall == null) return;
        out.store("Corner", BlockPos.CODEC, hall.corner());
        out.putInt("Rotation", hall.rotation().ordinal());
        out.store("Coffer", BlockPos.CODEC, coffer);
        out.putBoolean("Offering", offering);
        out.store("Fighters", UUIDUtil.CODEC.listOf(), List.copyOf(fighters));
        out.putInt("Form", form());
        out.putInt("Crown", crown());
        out.putInt("Charges", charges);
        out.putInt("ChargesMost", chargesMost);
        out.putBoolean("RackFilled", rackFilled);
        out.putBoolean("Mercied", mercied);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        var corner = in.read("Corner", BlockPos.CODEC);
        if (corner.isEmpty()) return;
        hall = new ThroneHall.Hall(corner.get(), Rotation.values()[Mth.clamp(in.getIntOr("Rotation", 0), 0, 3)]);
        coffer = in.read("Coffer", BlockPos.CODEC).orElse(hall.at(ThroneHall.COFFER));
        offering = in.getBooleanOr("Offering", false);
        in.read("Fighters", UUIDUtil.CODEC.listOf()).ifPresent(fighters::addAll);
        form(in.getIntOr("Form", 1));
        crown(in.getIntOr("Crown", 0));
        charges = in.getIntOr("Charges", 0);
        chargesMost = in.getIntOr("ChargesMost", 0);
        rackFilled = in.getBooleanOr("RackFilled", false);
        mercied = in.getBooleanOr("Mercied", false);
        // Loaded again after a stop: he takes up where he was, standing.
        setAction(form() == 2 ? SEATED : form() == 4 ? KNEELING : IDLE);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && level() instanceof ServerLevel level && hall != null && !taken.isEmpty()) {
            for (ServerPlayer p : KingFight.players(level, List.copyOf(taken.keySet()))) KingFight.hearts(p, 0);
            taken.clear();
        }
        super.remove(reason);
    }

    // ---- For the tests ----

    public int points() { return crown(); }
    public int heartsTaken(Player p) { return taken.getOrDefault(p.getUUID(), 0); }
    public int charges() { return charges; }
    public boolean isFighter(Player p) { return fighters.contains(p.getUUID()); }
    public void skipEntrance() { if (action() == GATHER) actionTicks = 1000; }
    public void addFighter(Player p) { fighters.add(p.getUUID()); }
    private boolean held;
    /** Stops him choosing attacks, so a test can do one thing at a time. */
    public void hold(boolean held) { this.held = held; }
    /** Puts him straight into a form: 1, 2 (seated in his storm) or 3. */
    public void force(int f) {
        if (!(level() instanceof ServerLevel level)) return;
        if (f == 2) { toStorm(level); return; }
        form(f);
        setAction(f == 3 ? STILL : IDLE);
    }
    public boolean kneeling() { return action() == KNEELING; }
    /** Begins a Sweep, low or high, at this player. */
    public void sweepNow(boolean high, ServerPlayer at) { start(high ? HIGH_SWEEP : SWEEPING, at); }
}
