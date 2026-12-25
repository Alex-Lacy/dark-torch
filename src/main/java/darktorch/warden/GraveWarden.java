package darktorch.warden;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Grave Warden: Death as a rider, a miniboss that guards a graveyard in Binah from grave robbers. The spec is
 * floor 3 (Binah) of the Abyss design.
 *
 * <ul>
 * <li><b>Arrival:</b> a bell tolls once, and three seconds later it rides in from the gate.</li>
 * <li><b>Mounted</b> (above 40% health): the Charge down a marked line, the Reap (a half circle in front, 4 blocks
 *     deep), and the Summons (2 to 4 heavy skeletons, at most three times a fight).</li>
 * <li><b>On foot</b> (below 40%): the horse collapses. It is faster, and gains the Thrown Scythe.</li>
 * </ul>
 * It never leaves its graveyard and can't be hurt from outside it. If every robber leaves, it watches from the
 * fence, heals, and fades after a minute.
 *
 * <p>Graveyards aren't in the mod yet. Whatever builds them calls {@link #wake}; until then the spawn egg makes a
 * plain square of ground round itself the graveyard.
 */
public class GraveWarden extends Monster {
    // ---- Tuning: first guesses, for the Balance pass ----
    public static final double HEALTH = 300, HEALTH_PER_ROBBER = 150, ARMOR = 10;

    // ---- Balance's damage pass (FloorDamage, config floorDamagePass): the number before, and after. ----
    public static float chargeDamage() { return darktorch.abyss.mob.FloorDamage.pick(CHARGE_DAMAGE, 38f); }
    public static float reapDamage() { return darktorch.abyss.mob.FloorDamage.pick(REAP_DAMAGE, 31f); }
    public static float scytheDamage() { return darktorch.abyss.mob.FloorDamage.pick(SCYTHE_DAMAGE, 22f); }
    public static float wheelDamage() { return darktorch.abyss.mob.FloorDamage.pick(WHEEL_DAMAGE, 22f); }
    /** Balance asked for 22; held at 20 so a follow-up stays within two thirds of the reap it follows (Routines.FOLLOW_UP_SHARE). */
    public static float returnDamage() { return darktorch.abyss.mob.FloorDamage.pick(RETURN_DAMAGE, 20f); }
    public static float passDamage() { return darktorch.abyss.mob.FloorDamage.pick(PASS_DAMAGE, 27f); }
    public static float gatherDamage() { return darktorch.abyss.mob.FloorDamage.pick(GATHER_DAMAGE, 27f); }
    public static double health() { return darktorch.abyss.mob.FloorDamage.pick(HEALTH, 600.0); }
    /** The game caps max health at 1024, so it stops growing at four robbers (750). */
    public static final int MAX_ROBBERS = 4;
    public static final double WALK_SPEED = 0.26, FOOT_SPEED = 1.35;
    public static final float ON_FOOT_BELOW = 0.4f;
    public static final float CHARGE_DAMAGE = 18f, REAP_DAMAGE = 16f, SCYTHE_DAMAGE = 10f;
    public static final double REAP_REACH = 4, CHARGE_SPEED = 0.6, CHARGE_WIDTH = 0.6;
    public static final int CHARGE_LENGTH = 26, CHARGE_MIN = 6;
    public static final int CHARGE_COOLDOWN = 140, REAP_COOLDOWN = 30, SUMMON_COOLDOWN = 440, THROW_COOLDOWN = 120;
    public static final int MAX_SUMMONS = 3, SUMMON_MIN = 2, SUMMON_MAX = 4;
    public static final int MOUNTED_GAP = 24, FOOT_GAP = 12;
    public static final int XP = 100;
    /** How far its body keeps others off, from its middle: along the horse and to its sides, and all round on foot. And how hard, a tick. */
    private static final double BODY_LENGTH = 2.6, BODY_WIDTH = 0.9, ROBE = 1.5, PUSH = 0.3;
    /** As thick as a fence: someone pressed up against the inside of it is still inside. */
    private static final double FENCE = 0.6;
    /** Its bar still shows this far outside the fence, so anyone who runs sees it heal. */
    private static final double BAR_REACH = 24;
    /** The bar never looks empty while it is still standing. */
    private static final float BAR_SLIVER = 0.02f;

    // ---- Set by the spec ----
    public static final int TOLL_TICKS = 60, FADE_AFTER = 1200;

    // ---- Timed to the movements ----
    public static final int REAR_TICKS = 40, REAR_LOCK = 8;
    public static final int REAP_TICKS = 42, REAP_LOCK = 19, REAP_CUT = 25;
    public static final int REAP_FOOT_TICKS = 34, REAP_FOOT_LOCK = 13, REAP_FOOT_CUT = 19;
    /** The charging sweep ends its cut on this tick; a shorter charge leaves the sweep out. */
    public static final int CHARGE_SWEEP_TICKS = 37;
    public static final int SUMMON_TICKS = 50, SUMMON_TOLL = 14, SUMMON_RISE = 24;
    public static final int COLLAPSE_TICKS = 40, THROW_RELEASE = 16, THROW_LIMIT = 100, FADE_TICKS = 40, DEATH_TICKS = 40;

    /** Half the width of the graveyard a spawn egg makes. */
    public static final int EGG_YARD = 14;

    // ---- Actions (synced, so the renderer can play each movement) ----
    public static final int IDLE = 0, TOLL = 1, RIDE_IN = 2, REAR = 3, CHARGE = 4, CHARGE_REAP = 5, REAP = 6, SUMMON = 7, COLLAPSE = 8, THROW = 9, FADE = 10,
            GATHER = 11, STUMBLE = 12, WHEEL = 13, PASS = 14, LOOK = 15;

    // ---- Its moods (boss-behaviour-pass Part 2): what it wants, which picks the weights its moves are chosen by ----
    /** Mounted and you far off: it rides the fence line and turns in. Mounted and you close: it rides you down. On foot. */
    public static final String BOUNDS = "riding_the_bounds", RIDING_DOWN = "riding_down", ON_FOOT = "on_foot";
    /** It starts riding you down when you come this close, and stops when you are this far again. */
    public static final double PRESS_IN = 6, PRESS_OUT = 9;
    /** A mood's change is seen: half a second that does no harm. A grave robbed in the fight, and rising from a pit, are longer looks. */
    public static final int BEAT_TICKS = 10, ROBBED_LOOK = 24, PIT_LOOK = 20, BEHIND_LOOK = 6;

    // ---- The routine (boss_routines/grave_warden.json can change every weight and switch) ----
    static final String ROUTINE = "grave_warden";
    public static final String ROUTINE_ID = ROUTINE;
    /** The wheel: at the fence the Charge turns and runs back along a new line, shown for this long first. */
    public static final int WHEEL_WARN = 16;
    public static final float WHEEL_DAMAGE = 10f;
    /** The reap in passing: a canter past you, the scythe out level to one side. */
    public static final int PASS_WARN = 12, PASS_LENGTH = 16;
    public static final double PASS_SPEED = 0.35, PASS_SIDE = 2.2, PASS_REACH = 9;
    public static final float PASS_DAMAGE = 12f;
    /** The return: on foot, the blade comes back along the same arc this long after the first cut. */
    public static final int RETURN_GAP = 13;
    public static final float RETURN_DAMAGE = 10f;
    /** It summons as its health falls past each of these, while fewer than two of its skeletons stand. */
    public static final float[] SUMMON_AT = {0.8f, 0.6f, 0.45f};
    public static final int SUMMON_GAP = 200;
    /** Blocking this long makes the gathering likelier. */
    public static final int BLOCK_TICKS = 40;
    /** The memory key of the Reap on foot, which is learnt apart from the Reap from the saddle. */
    private static final int REAP_FOOT = 100;
    /** On foot, the gathering: the blade reaches out past you and is drawn back, so it comes from behind. */
    public static final int GATHER_TICKS = 34, GATHER_WARN = 20, GATHER_COOLDOWN = 100;
    public static final double GATHER_INNER = 2, GATHER_REACH = 6.5, GATHER_SPREAD = Math.toRadians(35), GATHER_DRAG = 0.75;
    public static final float GATHER_DAMAGE = 13f;
    /** A Charge into a robbed grave: the horse goes down, and it lies stunned for 3 s. */
    public static final int STUMBLE_TICKS = 60;
    public static final float STUMBLE_SHARE = 0.05f;
    /** The fence counts as this tall; above it you're outside. Healing waits this long after the graveyard empties; tolls come this far apart. */
    public static final double CEILING = 12;
    public static final int HEAL_DELAY = 100, TOLL_EVERY = 40;

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.INT);
    /** Two corners of the graveyard, packed, and how high its ground lies: for the curtain. */
    private static final EntityDataAccessor<Long> DATA_LEAST = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.LONG), DATA_MOST = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> DATA_GROUND = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_MOUNTED = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ARMED = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.BOOLEAN);
    /** Whether the move under way is its variant: the return, the wide arc, a wheel to come, or (for PASS) always. */
    private static final EntityDataAccessor<Boolean> DATA_VARIANT = SynchedEntityData.defineId(GraveWarden.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDimensions MOUNTED_SIZE = EntityDimensions.scalable(1.6f, 3.8f).withEyeHeight(3.3f);
    private static final EntityDimensions FOOT_SIZE = EntityDimensions.scalable(1.0f, 3.1f).withEyeHeight(2.6f);

    private static final DustParticleOptions PALE = new DustParticleOptions(0xBBFBE7, 1.5f);

    // ---- Server state ----
    private @Nullable BoundingBox yard;
    private List<BlockPos> graves = List.of();
    private boolean arrived;
    private int actionTicks, robbers = 1, summons, leftTicks;
    private int chargeCd = 60, reapCd, summonCd = 240, throwCd = 40, gatherCd = 40;
    /** Where the bones lie under each grave that could be robbed, the ones that have caved in under a fall, and how many graves were robbed here. */
    private List<BlockPos> pits = List.of();
    private final Set<BlockPos> caved = new HashSet<>();
    private int robbedHere, tollsLeft;
    private double ceilingY = Double.NaN;
    /** The robbed grave this Charge ends in, if any. */
    private @Nullable BlockPos tripAt;
    /** Headstones the Charge has shattered, to stand again when the fight is over. */
    private final java.util.Map<BlockPos, BlockState> shattered = new java.util.HashMap<>();
    private Vec3 gatherDir = Vec3.ZERO;
    private @Nullable Vec3 lastSeen;
    /** Where it is riding, one point a block, while it gallops in or charges. */
    private @Nullable List<Vec3> rail;
    private double railed;
    private final Set<UUID> struck = new HashSet<>();
    private final darktorch.boss.Routines.Memory<Integer> memory = new darktorch.boss.Routines.Memory<>();
    private boolean hitThisMove;
    private int blockTicks, fenceDir = 1;
    private String mood = BOUNDS;
    /** What a LOOK looks at, for how long, and whether it looks down into the ground there first. */
    private @Nullable Vec3 lookAt;
    private int lookTicks;
    private boolean lookDown, robbedInFight;
    private final Set<UUID> skeletons = new HashSet<>();
    private final List<Hoofprint> prints = new ArrayList<>();
    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.darktorch.grave_warden"),
            BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);

    private record Hoofprint(Vec3 at, int until) {}

    // ---- Client state, for the renderer ----
    private int actionStart, seenAction, lastAction;
    private float lastActionAge, wheelFrom;

    public GraveWarden(EntityType<? extends GraveWarden> type, Level level) {
        super(type, level);
        xpReward = XP;
        setPersistenceRequired();
        bar.setVisible(false);
        // Its health for one robber, as the damage pass has it (a saved Warden's own numbers load over this).
        if (!level.isClientSide()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(health());
            setHealth(getMaxHealth());
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, ARMOR)
                .add(Attributes.MOVEMENT_SPEED, WALK_SPEED).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }

    /**
     * Calls the Warden of a graveyard: the bell tolls, and it rides in from the gate three seconds later.
     *
     * @param yard   everything inside the fence, and as high as the fight reaches
     * @param graves where its skeletons climb out (the ground on top of each grave); empty picks open ground
     * @param gate   where it rides in, just inside the fence
     * @param again  true when it has been here before and faded: it comes back at once
     */
    public static @Nullable GraveWarden wake(ServerLevel level, BoundingBox yard, List<BlockPos> graves, Vec3 gate, boolean again) {
        return wake(level, yard, graves, List.of(), 0, gate, again);
    }

    /** As above, with where the bones lie under every grave that can be robbed, and how many have been. */
    public static @Nullable GraveWarden wake(ServerLevel level, BoundingBox yard, List<BlockPos> graves, List<BlockPos> pits, int robbed, Vec3 gate, boolean again) {
        GraveWarden warden = GraveWardens.GRAVE_WARDEN.get().create(level, EntitySpawnReason.TRIGGERED);
        if (warden == null) return null;
        warden.setYard(yard, graves);
        warden.setPits(pits);
        warden.robbed(robbed);
        warden.ceilingY = gate.y + CEILING;
        warden.setPos(gate);
        warden.setAction(TOLL);
        if (again) warden.actionTicks = TOLL_TICKS;
        level.addFreshEntity(warden);
        return warden;
    }

    /** Where the bones lie under the graves of its graveyard: once robbed, each is an open pit that trips the horse. */
    public void setPits(List<BlockPos> pits) {
        this.pits = List.copyOf(pits);
    }

    /** How many graves have been robbed here: it tolls once for each as the robbers go. */
    public void robbed(int n) {
        if (n > robbedHere && arrived && action() != TOLL && action() != RIDE_IN && action() != FADE) robbedInFight = true;
        robbedHere = Math.max(robbedHere, n);
    }

    /** Gives it a graveyard to guard. */
    public void setYard(BoundingBox yard, List<BlockPos> graves) {
        this.yard = yard;
        this.graves = List.copyOf(graves);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor accessor, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        SpawnGroupData data = super.finalizeSpawn(accessor, difficulty, reason, group);
        if (yard != null) return data;
        ServerLevel level = accessor.getLevel();
        Vec3 middle = position();
        setYard(yardRound(blockPosition()), List.of());
        // It rides in from the side away from whoever called it.
        Player near = level.getNearestPlayer(this, 64);
        Vec3 away = near == null ? new Vec3(0, 0, -1) : middle.subtract(near.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 0.01 ? new Vec3(0, 0, -1) : away.normalize();
        List<Vec3> path = path(level, middle, away, EGG_YARD - 2);
        setPos(path.get(path.size() - 1));
        setAction(TOLL);
        return data;
    }

    private static BoundingBox yardRound(BlockPos c) {
        return new BoundingBox(c.getX() - EGG_YARD, c.getY() - 8, c.getZ() - EGG_YARD, c.getX() + EGG_YARD, c.getY() + 20, c.getZ() + EGG_YARD);
    }

    // ---------------------------------------------------------------- synced data

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, IDLE);
        builder.define(DATA_MOUNTED, true);
        builder.define(DATA_ARMED, true);
        builder.define(DATA_VARIANT, false);
        builder.define(DATA_LEAST, 0L);
        builder.define(DATA_MOST, 0L);
        builder.define(DATA_GROUND, Float.NaN);
    }

    public int action() { return entityData.get(DATA_ACTION); }
    /** The pale curtain that rises from the fence to its 12 blocks while it is here, so the ceiling can be seen. Null while there is none. */
    public @Nullable AABB curtain() {
        float ground = entityData.get(DATA_GROUND);
        if (unseen() || Float.isNaN(ground)) return null;
        BlockPos least = BlockPos.of(entityData.get(DATA_LEAST)), most = BlockPos.of(entityData.get(DATA_MOST));
        return new AABB(least.getX(), ground, least.getZ(), most.getX() + 1, ground + CEILING, most.getZ() + 1);
    }

    public boolean mounted() { return entityData.get(DATA_MOUNTED); }
    /** False while its scythe is in the air. */
    public boolean armed() { return entityData.get(DATA_ARMED); }
    /** Whether the move under way is its variant (the return, the wide arc, a Charge that will wheel at the fence). */
    public boolean variant() { return entityData.get(DATA_VARIANT); }
    public int robberCount() { return robbers; }
    public int summonsUsed() { return summons; }
    public @Nullable BoundingBox yard() { return yard; }

    /** Ticks into the current action, as the client counts them. */
    public float actionAge(float partial) { return tickCount - actionStart + partial; }
    /** The action before this one, and how far into it it was: the renderer blends out of it. */
    public int lastAction() { return lastAction; }
    public float lastActionAge() { return lastActionAge; }
    /** The way it faced when it began to wheel, on the client: it is drawn coming round from there. */
    public float wheelFrom() { return wheelFrom; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_MOUNTED.equals(key)) refreshDimensions();
        if (DATA_ACTION.equals(key)) {
            lastAction = seenAction;
            lastActionAge = actionAge(0);
            seenAction = action();
            actionStart = tickCount;
            if (action() == WHEEL) wheelFrom = yBodyRot;
        }
    }

    private void setAction(int action) {
        if (action == IDLE && action() != IDLE) {
            memory.landed(hitThisMove);
            entityData.set(DATA_VARIANT, false);
        }
        entityData.set(DATA_ACTION, action);
        actionTicks = 0;
    }

    // ---------------------------------------------------------------- body

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) { return mounted() ? MOUNTED_SIZE : FOOT_SIZE; }

    /** Its body always faces where it is facing: there is no head to turn on its own. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                yBodyRot = getYRot();
                yHeadRot = getYRot();
            }
        };
    }

    /** Not yet ridden in: only the bell has been heard. */
    public boolean unseen() { return action() == TOLL; }

    @Override public boolean isInvisible() { return unseen() || super.isInvisible(); }
    @Override public boolean isPickable() { return !unseen() && super.isPickable(); }
    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}

    /** Nobody stands inside the horse or the robe: they are pushed out. Only while it gallops does it pass through them. */
    @Override
    protected void pushEntities() {
        if (unseen() || !isAlive() || action() == RIDE_IN || action() == CHARGE || action() == CHARGE_REAP) return;
        boolean horse = mounted() || action() == COLLAPSE;
        double length = horse ? BODY_LENGTH : ROBE, width = horse ? BODY_WIDTH : ROBE;
        Vec3 along = forward(), side = new Vec3(-along.z, 0, along.x);
        for (Entity e : level().getPushableEntities(this, getBoundingBox().inflate(length, 0, length))) {
            Vec3 to = flat(e.position().subtract(position()));
            double a = to.dot(along) / (length + e.getBbWidth() / 2), b = to.dot(side) / (width + e.getBbWidth() / 2);
            double in = Math.sqrt(a * a + b * b);
            if (in >= 1) continue;
            Vec3 out = to.lengthSqr() < 1e-4 ? along : to.normalize();
            double push = PUSH * Math.min(1, (1 - in) * 5);
            e.push(out.x * push, 0, out.z * push);
        }
    }

    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean canBreatheUnderwater() { return true; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean startRiding(Entity entity, boolean force, boolean events) { return false; }
    @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    /** It is at home in the dark and doesn't mind the light: no path is better than another. */
    @Override public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0; }

    @Override
    public void travel(Vec3 input) {
        if (rail != null || unseen()) setDeltaMovement(Vec3.ZERO);
        else super.travel(input);
    }

    @Override protected @Nullable SoundEvent getAmbientSound() { return unseen() ? null : mounted() ? WardenSounds.AMBIENT.get() : WardenSounds.FOOT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return WardenSounds.HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return WardenSounds.DEATH.get(); }
    @Override public float getVoicePitch() { return 0.6f; }
    @Override protected float getSoundVolume() { return 2f; }

    private void sound(ServerLevel level, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, getX(), getY() + 1.5, getZ(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    /** One of our own sounds, at its own pitch, heard as far as the Minecraft sound it goes with. */
    private void layer(ServerLevel level, SoundEvent sound, float volume) {
        sound(level, sound, volume, 1f);
    }

    /** How long before the cut the swing's rush starts, so that it peaks on the cut (0.35 seconds). */
    private static final int SWING_LEAD = 7;
    /** When the rear's hooves land: 1.25 seconds in. */
    private static final int REAR_STAMP = 25;

    /** Whether the fight is under way: its first attack has landed or missed, or someone has struck it. Its music waits for this. */
    private boolean engaged;

    // ---------------------------------------------------------------- damage

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (unseen() || action() == FADE) return false;
            if (source.getEntity() instanceof Player) engaged = true;
            if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FALL)
                    || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) return false;
            Entity attacker = source.getEntity();
            if (attacker == this || attacker instanceof GraveSkeleton) return false;
            if (fromOutside(source)) {
                if (attacker instanceof Player) sound(level, WardenSounds.KNELL.get(), 0.6f, 1.6f);
                return false;
            }
            amount = darktorch.boss.BossHealth.take(this, amount);
        }
        boolean hurt = super.hurtServer(level, source, amount);
        // Struck from behind while it stands: it turns its head to you, which costs you nothing.
        if (hurt && source.getEntity() != null && action() == IDLE && arrived) {
            Vec3 to = flat(source.getEntity().position().subtract(position()));
            if (to.lengthSqr() > 1e-4 && to.normalize().dot(forward()) < -0.3) look(level, source.getEntity().position(), BEHIND_LOOK, false);
        }
        return hurt;
    }

    /**
     * Whether a blow came from beyond the fence, or can't be shown not to have: a shot nobody fired (a dispenser's)
     * doesn't say where it began, nor does a blast with no source.
     */
    private boolean fromOutside(DamageSource source) {
        Entity attacker = source.getEntity(), direct = source.getDirectEntity();
        if (attacker != null && !inYard(attacker) || direct != null && !inYard(direct)) return true;
        Vec3 at = source.getSourcePosition();
        if (at != null && !inYard(at)) return true;
        return attacker == null && (direct instanceof Projectile || at == null && source.is(DamageTypeTags.IS_EXPLOSION));
    }

    public boolean inYard(Entity e) { return inYard(e.position()); }

    private boolean inYard(Vec3 p) {
        if (!Double.isNaN(ceilingY) && p.y > ceilingY) return false;
        return yard == null || AABB.of(yard).inflate(FENCE, 0, FENCE).contains(p);
    }

    /** Never outside the fence, whatever moves it. */
    private boolean inBounds(Vec3 p) {
        return yard == null || p.x >= yard.minX() + 1 && p.x <= yard.maxX() && p.z >= yard.minZ() + 1 && p.z <= yard.maxZ();
    }

    private Vec3 bounded(Vec3 p) {
        if (yard == null) return p;
        return new Vec3(Mth.clamp(p.x, yard.minX() + 1, yard.maxX()), p.y, Mth.clamp(p.z, yard.minZ() + 1, yard.maxZ()));
    }

    // ---------------------------------------------------------------- brain

    private List<ServerPlayer> robbers(ServerLevel level) {
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && inYard(p));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (yard == null) setYard(yardRound(blockPosition()), graves);
        if (Double.isNaN(ceilingY) && arrived) ceilingY = getY() + CEILING;
        entityData.set(DATA_LEAST, new BlockPos(yard.minX(), yard.minY(), yard.minZ()).asLong());
        entityData.set(DATA_MOST, new BlockPos(yard.maxX(), yard.maxY(), yard.maxZ()).asLong());
        entityData.set(DATA_GROUND, (float) (ceilingY - CEILING));
        if (!arrived && action() != TOLL && action() != RIDE_IN) setAction(TOLL);
        if (!inBounds(position())) {
            setPos(bounded(position()));
            getNavigation().stop();
        }
        actionTicks++;
        glow(level);
        bar(level);
        List<ServerPlayer> here = robbers(level);
        switch (action()) {
            case TOLL -> { toll(level); return; }
            case RIDE_IN -> { rideIn(level); return; }
            case FADE -> { fade(level); return; }
            default -> {}
        }

        grow(here.size());
        chargeCd--;
        reapCd--;
        summonCd--;
        throwCd--;
        gatherCd--;
        ServerPlayer nearest = nearestOf(this, here);
        // A grave robbed in front of it: it stops whatever it can and turns to look at you.
        if (robbedInFight && nearest != null && interruptible()) {
            robbedInFight = false;
            look(level, nearest.position(), ROBBED_LOOK, false);
            sound(level, SoundEvents.BELL_BLOCK, 2.5f, 1.2f);
        }
        blockTicks = nearest != null && nearest.isBlocking() ? blockTicks + 1 : 0;
        if (here.isEmpty()) leftTicks++;
        else {
            leftTicks = 0;
            tollsLeft = 0;
            lastSeen = here.get(0).position();
        }
        if (mounted() && getHealth() < ON_FOOT_BELOW * getMaxHealth() && rail == null) collapseBegins(level);

        switch (action()) {
            case REAR -> rear(level);
            case CHARGE, CHARGE_REAP -> charge(level);
            case WHEEL -> { if (actionTicks < WHEEL_WARN) showLine(level); else charge(level); }
            case PASS -> pass(level);
            case LOOK -> looking(level);
            case REAP -> reap(level, here);
            case SUMMON -> summon(level);
            case COLLAPSE -> collapse(level);
            case THROW -> hurl(level, here);
            case GATHER -> gather(level, here);
            case STUMBLE -> stumble(level);
            default -> {
                if (here.isEmpty()) watch(level);
                else choose(level, here);
            }
        }
    }

    /** Its health grows with the robbers in the graveyard, keeping the share it has left. It never shrinks. */
    private void grow(int here) {
        int now = Mth.clamp(here, 1, MAX_ROBBERS);
        if (now <= robbers) return;
        robbers = now;
        // Past the game's cap of 1,024 (four robbers), each blow takes a matching share instead.
        darktorch.boss.BossHealth.setWorth(this, health() + HEALTH_PER_ROBBER * (now - 1));
    }

    private void choose(ServerLevel level, List<ServerPlayer> here) {
        ServerPlayer near = here.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElseThrow();
        double far = flat(near.position().subtract(position())).length() - near.getBbWidth() / 2;
        // Its mood, from where you are: a change is seen first, and does no harm.
        String now = !mounted() ? ON_FOOT : mood.equals(RIDING_DOWN) ? (far > PRESS_OUT ? BOUNDS : RIDING_DOWN) : (far <= PRESS_IN ? RIDING_DOWN : BOUNDS);
        if (!now.equals(mood)) {
            boolean seen = mounted() && !mood.equals(ON_FOOT);
            mood = now;
            if (seen) {
                look(level, near.position(), BEAT_TICKS, false);
                sound(level, WardenSounds.AMBIENT.get(), 1.5f, now.equals(RIDING_DOWN) ? 0.8f : 0.55f);
                return;
            }
        }
        if (actionTicks >= (mounted() ? MOUNTED_GAP : FOOT_GAP)) {
            int move = pick(level, here, near, far);
            if (move != IDLE) {
                start(level, move == REAP_FOOT ? REAP : move, near);
                return;
            }
            // It holds a moment, and thinks again.
            actionTicks = (mounted() ? MOUNTED_GAP : FOOT_GAP) - 8;
        }
        between(near, far);
    }

    private double w(String key, double fallback) {
        return darktorch.boss.Routines.get(ROUTINE, mood, key, fallback);
    }

    /** Its mood now (for tests and the renderer). */
    public String mood() { return mood; }

    /** Stops to look at something: a mood's beat, a robbed grave, the pit it fell in. Looking does no harm. */
    private void look(ServerLevel level, Vec3 at, int ticks, boolean down) {
        getNavigation().stop();
        lookAt = at;
        lookTicks = ticks;
        lookDown = down;
        setAction(LOOK);
    }

    private void looking(ServerLevel level) {
        if (lookAt != null) face(lookAt, 14);
        // Into the pit first, then up at you.
        float pitch = lookDown && actionTicks < lookTicks - 8 ? 55 : 0;
        setXRot(Mth.approach(getXRot(), pitch, 6));
        if (actionTicks < lookTicks) return;
        setXRot(0);
        lookAt = null;
        lookDown = false;
        setAction(IDLE);
    }

    /** A move it can be stopped in to turn and look: anything but a run, a fall, a call or a throw under way. */
    private boolean interruptible() {
        int a = action();
        return a == IDLE || a == REAR || a == REAP && actionTicks < (mounted() ? REAP_LOCK : REAP_FOOT_LOCK) || a == GATHER && actionTicks < GATHER_WARN - 6 || a == LOOK;
    }

    /**
     * Its routine: every move it could make now, weighted by where you are and what you are doing, and one picked at
     * random by weight. Holding back is always among them, so nothing is certain.
     */
    int pick(ServerLevel level, List<ServerPlayer> here, ServerPlayer near, double far) {
        var c = new darktorch.boss.Routines.Choice<Integer>();
        boolean even = Math.abs(near.getY() - getY()) < 3;
        c.add(IDLE, w("hold", 0.6));
        if (summonDue(level)) c.add(SUMMON, w("summon", 6));
        if (mounted()) {
            if (chargeCd <= 0 && far >= CHARGE_MIN) c.add(REAR, far >= 8 ? w("charge", 3) : w("charge_mid", 1));
            if (reapCd <= 0 && far <= REAP_REACH - 0.5 && even) c.add(REAP, w("reap", 3));
            if (darktorch.boss.Routines.on(ROUTINE, "in_passing") && memory.met(REAP) && reapCd <= 0 && far > REAP_REACH - 0.5 && far <= PASS_REACH && even)
                c.add(PASS, w("in_passing", 1.5));
        } else {
            // Up from the fallen horse, its first answer is always the thrown scythe.
            if (throwCd <= 0 && !memory.met(THROW)) return THROW;
            if (throwCd <= 0) c.add(THROW, here.stream().anyMatch(this::airborne) ? w("throw_airborne", 4) : far > 6 ? w("throw", 2) : w("throw_close", 0.5));
            if (gatherCd <= 0 && far > 3 && far <= GATHER_REACH - 0.5 && even)
                c.add(GATHER, w("gather", 2) * (blockTicks >= BLOCK_TICKS ? w("gather_blocking", 3) : 1));
            if (reapCd <= 0 && far <= REAP_REACH - 0.5 && even) c.add(REAP_FOOT, w("reap", 3));
        }
        // Never the same move three times running, and one that just missed is less likely; but the Charge is the
        // fight's opening, so missing never makes it rarer.
        memory.weigh(c, ROUTINE, REAR);
        return c.pick(getRandom(), IDLE);
    }

    /** A Summons is due when its health has fallen past the next mark and fewer than two of its skeletons stand. */
    private boolean summonDue(ServerLevel level) {
        if (summons >= MAX_SUMMONS || summonCd > 0) return false;
        if (getHealth() / getMaxHealth() > SUMMON_AT[Math.min(summons, SUMMON_AT.length - 1)]) return false;
        int standing = 0;
        for (UUID id : skeletons) if (level.getEntity(id) instanceof GraveSkeleton k && k.isAlive()) standing++;
        return standing < 2;
    }

    /** Begins a move, deciding now (as its tell begins) whether this is the variant. A variant waits until its plain form has been met. */
    private void start(ServerLevel level, int move, ServerPlayer near) {
        var r = getRandom();
        boolean variant = switch (move) {
            case REAP -> !mounted() && darktorch.boss.Routines.on(ROUTINE, "return") && memory.met(REAP_FOOT)
                    && memory.previous() != null && memory.previous() != GATHER && darktorch.boss.Routines.chance(ROUTINE, "return_chance", 0.4, r);
            case THROW -> darktorch.boss.Routines.on(ROUTINE, "wide_arc") && memory.met(THROW) && darktorch.boss.Routines.chance(ROUTINE, "wide_arc_chance", 0.4, r);
            case REAR -> darktorch.boss.Routines.on(ROUTINE, "wheel") && memory.met(REAR) && darktorch.boss.Routines.chance(ROUTINE, "wheel_chance", 0.5, r);
            case PASS -> true;
            default -> false;
        };
        int key = move == REAP && !mounted() ? REAP_FOOT : move == PASS ? REAP : move;
        memory.used(move == PASS ? PASS : key, !variant);
        hitThisMove = false;
        begin(move);
        entityData.set(DATA_VARIANT, variant);
        if (move == PASS) passBegins(level, near);
    }

    /** Lets its routine count a blow that landed. */
    void landed() { hitThisMove = true; }

    /**
     * Between attacks it is never still. Mounted and with you out of reach, it rides the fence line and turns in when it
     * chooses to; close, or on foot, it walks at you with the scythe trailing.
     */
    private void between(ServerPlayer near, double far) {
        if (mounted() && yard != null && far > 6 && darktorch.boss.Routines.on(ROUTINE, "fence_ride")) {
            if (tickCount % 10 == 0 || getNavigation().isDone()) {
                Vec3 p = fencePoint();
                getNavigation().moveTo(p.x, p.y, p.z, 1);
            }
            return;
        }
        if (far > (mounted() ? BODY_LENGTH : 2.4)) {
            if (tickCount % 8 == 0 || getNavigation().isDone()) getNavigation().moveTo(near, mounted() ? 1 : FOOT_SPEED);
        } else {
            getNavigation().stop();
            face(near.position(), 6);
        }
    }

    /** A point a few blocks on along the fence line, three blocks inside the fence, the way it is riding round. */
    Vec3 fencePoint() {
        double cx = (yard.minX() + yard.maxX() + 1) / 2.0, cz = (yard.minZ() + yard.maxZ() + 1) / 2.0;
        double hx = Math.max(1, (yard.maxX() + 1 - yard.minX()) / 2.0 - 3), hz = Math.max(1, (yard.maxZ() + 1 - yard.minZ()) / 2.0 - 3);
        double a = Math.atan2(getZ() - cz, getX() - cx) + fenceDir * 6 / Math.max(4, Math.min(hx, hz));
        double x = cx + Math.cos(a) * hx * 1.5, z = cz + Math.sin(a) * hz * 1.5;
        return new Vec3(Mth.clamp(x, cx - hx, cx + hx), getY(), Mth.clamp(z, cz - hz, cz + hz));
    }

    private void begin(int action) {
        getNavigation().stop();
        struck.clear();
        setAction(action);
    }

    private void face(Vec3 at, float most) {
        float want = (float) (Mth.atan2(at.z - getZ(), at.x - getX()) * Mth.RAD_TO_DEG) - 90f;
        setYRot(Mth.approachDegrees(getYRot(), want, most));
        yBodyRot = yHeadRot = getYRot();
    }

    private Vec3 forward() { return Vec3.directionFromRotation(0, getYRot()); }

    private static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z); }

    private static @Nullable ServerPlayer nearestOf(Entity to, List<ServerPlayer> players) {
        return players.stream().min(Comparator.comparingDouble(to::distanceToSqr)).orElse(null);
    }

    // ---------------------------------------------------------------- arrival, watching, fading

    private void toll(ServerLevel level) {
        if (actionTicks == 1) {
            BlockPos c = yard.getCenter();
            level.playSound(null, c.getX(), getY() + 4, c.getZ(), WardenSounds.TOLL.get(), SoundSource.HOSTILE, 6f, 0.5f);
            level.playSound(null, c.getX(), getY() + 4, c.getZ(), WardenSounds.KNELL.get(), SoundSource.HOSTILE, 6f, 0.5f);
            level.playSound(null, c.getX(), getY() + 4, c.getZ(), WardenSounds.BELL.get(), SoundSource.HOSTILE, 6f, 1f);
        }
        if (actionTicks < TOLL_TICKS) return;
        BlockPos c = yard.getCenter();
        Vec3 in = flat(new Vec3(c.getX() + 0.5 - getX(), 0, c.getZ() + 0.5 - getZ()));
        if (in.length() > 5) {
            rail = path(level, position(), in.normalize(), (int) in.length() - 3);
            railed = 0;
            faceAlong(in);
        }
        setAction(RIDE_IN);
        sound(level, WardenSounds.AMBIENT.get(), 4f, 0.6f);
        layer(level, WardenSounds.APPEAR.get(), 4f);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 60, 0.6, 1.2, 0.6, 0.05);
    }

    private void rideIn(ServerLevel level) {
        if (rail != null && !gallop(level)) return;
        rail = null;
        arrived = true;
        setAction(IDLE);
    }

    /** No robbers left inside: it stops at the fence and watches them go, heals, and fades after a minute. */
    private void watch(ServerLevel level) {
        Player outside = level.getNearestPlayer(this, 64);
        Vec3 look = outside != null ? outside.position() : lastSeen;
        if (look != null) {
            Vec3 post = bounded(look);
            if (flat(post.subtract(position())).length() > 2) {
                if (tickCount % 10 == 0) getNavigation().moveTo(post.x, getY(), post.z, 1);
            } else getNavigation().stop();
            if (getNavigation().isDone()) face(look, 6);
        }
        // One smaller bell for each grave they robbed, slowly, as they go.
        if (leftTicks == 1) tollsLeft = robbedHere;
        if (tollsLeft > 0 && leftTicks % TOLL_EVERY == 1) {
            tollsLeft--;
            sound(level, SoundEvents.BELL_BLOCK, 2.5f, 1.5f);
        }
        if (leftTicks > HEAL_DELAY && leftTicks % 20 == 0 && getHealth() < getMaxHealth()) {
            heal(getMaxHealth() * 0.02f);
            sound(level, WardenSounds.MEND.get(), 6f, 0.8f);
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.6, getZ(), 12, 0.7, 0.9, 0.7, 0.02);
        }
        if (leftTicks >= FADE_AFTER) {
            begin(FADE);
            sound(level, SoundEvents.SOUL_ESCAPE.value(), 4f, 0.5f);
        }
    }

    private void fade(ServerLevel level) {
        if (actionTicks % 2 == 0) level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 3, 0.6, 1, 0.6, 0.02);
        if (actionTicks < FADE_TICKS) return;
        layToRest(level);
        discard();
    }

    /** Its skeletons go when it goes. */
    private void layToRest(ServerLevel level) {
        for (UUID id : skeletons) if (level.getEntity(id) instanceof GraveSkeleton s && s.isAlive()) s.kill(level);
        standAgain(level);
    }

    /** The headstones the Charge shattered stand again when the fight is over. */
    private void standAgain(ServerLevel level) {
        shattered.forEach((at, state) -> {
            if (level.getBlockState(at).isAir()) level.setBlock(at, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        });
        shattered.clear();
    }

    // ---------------------------------------------------------------- the Charge

    private void rear(ServerLevel level) {
        if (actionTicks == 1) {
            sound(level, WardenSounds.REAR.get(), 3f, 0.6f);
            layer(level, WardenSounds.REAR_CRY.get(), 3f);
        }
        if (actionTicks == REAR_STAMP) layer(level, WardenSounds.REAR_STAMP.get(), 3f);
        if (actionTicks < REAR_LOCK) {
            ServerPlayer mark = nearestOf(this, robbers(level));
            if (mark != null) face(mark.position(), 20);
            return;
        }
        if (actionTicks == REAR_LOCK) {
            rail = null;
            if (!lay(level, forward())) {
                // Nowhere to run from here.
                chargeCd = 40;
                setAction(IDLE);
                return;
            }
            // The swell runs while the line shows and ends as the charge starts.
            layer(level, WardenSounds.CHARGE_SWELL.get(), 3f);
        }
        showLine(level);
        if (actionTicks < REAR_TICKS) return;
        begin((rail.size() - 1) / CHARGE_SPEED >= CHARGE_SWEEP_TICKS ? CHARGE_REAP : CHARGE);
        engaged = true;
        sound(level, WardenSounds.AMBIENT.get(), 3f, 0.5f);
    }

    /** Lays the line a Charge runs down, ending in a robbed grave if there is one on it. False if there is nowhere to run. */
    private boolean lay(ServerLevel level, Vec3 dir) {
        List<Vec3> line = path(level, position(), dir, CHARGE_LENGTH);
        if (line.size() < 4) return false;
        rail = line;
        railed = 0;
        // A robbed grave on the line: the horse will go down in it.
        tripAt = null;
        for (int i = 1; i < line.size() && tripAt == null; i++) {
            BlockPos pit = pitAt(level, line.get(i));
            if (pit != null) {
                tripAt = pit;
                rail = new ArrayList<>(line.subList(0, i + 1));
            }
        }
        return true;
    }

    /** The line it will run down: nothing outside it is in danger. */
    private void showLine(ServerLevel level) {
        if (rail == null || actionTicks % 3 != 0) return;
        Vec3 side = new Vec3(-forward().z, 0, forward().x).scale(0.8 + CHARGE_WIDTH);
        for (int i = 1; i < rail.size(); i++) {
            Vec3 p = rail.get(i);
            level.sendParticles(PALE, p.x, p.y + 0.12, p.z, 2, 0.12, 0, 0.12, 0);
            level.sendParticles(PALE, p.x + side.x, p.y + 0.12, p.z + side.z, 1, 0, 0, 0, 0);
            level.sendParticles(PALE, p.x - side.x, p.y + 0.12, p.z - side.z, 1, 0, 0, 0, 0);
        }
        // The line shows the pit it ends in, so this is chosen and not luck.
        if (tripAt != null) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, tripAt.getX() + 0.5, tripAt.getY() + 2.1, tripAt.getZ() + 0.5, 4, 0.3, 0.05, 0.3, 0.01);
    }

    private void charge(ServerLevel level) {
        if (rail == null) { setAction(IDLE); return; }
        boolean done = gallop(level, CHARGE_SPEED);
        float damage = action() == WHEEL ? wheelDamage() : chargeDamage();
        Vec3 along = forward(), side = new Vec3(-along.z, 0, along.x);
        shatter(level);
        for (LivingEntity e : victims(level, getBoundingBox().inflate(CHARGE_WIDTH, 0, CHARGE_WIDTH))) {
            if (!struck.add(e.getUUID())) continue;
            // Thrown aside, to whichever side of the line it stood on. A shield stops the hurt, not the horse.
            boolean braced = e.isBlocking();
            if (e.hurtServer(level, damageSources().mobAttack(this), damage) || braced) {
                if (!braced) landed();
                fling(e, side.scale(e.position().subtract(position()).dot(side) < 0 ? -1 : 1), 1.1, 0.45);
                layer(level, WardenSounds.CHARGE_HIT.get(), 3f);
            }
        }
        if (!done) return;
        rail = null;
        chargeCd = CHARGE_COOLDOWN;
        if (tripAt != null) {
            goDown(level, tripAt);
            tripAt = null;
            return;
        }
        if (getRandom().nextFloat() < 0.3f) fenceDir = -fenceDir;
        // The wheel: brought up at the fence, it turns and runs back along a new line at whoever is nearest.
        if (action() != WHEEL && variant() && !inBounds(position().add(forward().scale(2))) && wheel(level)) return;
        setAction(IDLE);
    }

    private boolean wheel(ServerLevel level) {
        ServerPlayer mark = nearestOf(this, robbers(level));
        if (mark == null) return false;
        Vec3 to = flat(mark.position().subtract(position()));
        if (to.lengthSqr() < 1) return false;
        faceAlong(to.normalize());
        if (!lay(level, to.normalize())) return false;
        struck.clear();
        setAction(WHEEL);
        entityData.set(DATA_VARIANT, true);
        layer(level, WardenSounds.REAR_CRY.get(), 3f);
        layer(level, WardenSounds.CHARGE_SWELL.get(), 3f);
        return true;
    }

    // ---------------------------------------------------------------- the reap in passing

    private void passBegins(ServerLevel level, ServerPlayer mark) {
        Vec3 to = flat(mark.position().subtract(position()));
        Vec3 dir0 = to.lengthSqr() < 1e-4 ? forward() : to.normalize();
        // It rides by with you on its scythe hand.
        Vec3 aim = mark.position().subtract(handSide(dir0).scale(PASS_SIDE));
        Vec3 dir = flat(aim.subtract(position()));
        dir = dir.lengthSqr() < 1e-4 ? dir0 : dir.normalize();
        rail = null;
        List<Vec3> line = path(level, position(), dir, Math.min(PASS_LENGTH, (int) Math.ceil(to.length()) + 6));
        if (line.size() < 4) {
            reapCd = REAP_COOLDOWN;
            setAction(IDLE);
            return;
        }
        rail = line;
        railed = 0;
        faceAlong(dir);
        sound(level, WardenSounds.RAISE.get(), 3f, 0.6f);
        layer(level, WardenSounds.SCYTHE_RAISE.get(), 3f);
    }

    /** The side its scythe hand is on, riding along a heading. */
    static Vec3 handSide(Vec3 dir) {
        return new Vec3(dir.z, 0, -dir.x);
    }

    private void pass(ServerLevel level) {
        if (rail == null) { setAction(IDLE); return; }
        if (actionTicks < PASS_WARN) {
            // The scythe held out level to one side as it comes.
            if (actionTicks % 3 == 0) {
                Vec3 blade = position().add(handSide(forward()).scale(REAP_REACH - 0.6));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, blade.x, blade.y + 1.2, blade.z, 1, 0.05, 0.05, 0.05, 0);
            }
            return;
        }
        if (actionTicks == PASS_WARN) layer(level, WardenSounds.SCYTHE_SWING.get(), 3f);
        boolean done = gallop(level, PASS_SPEED);
        Vec3 along = forward(), hand = handSide(along);
        for (LivingEntity e : victims(level, getBoundingBox().inflate(REAP_REACH, 0.5, REAP_REACH))) {
            Vec3 rel = flat(e.position().subtract(position()));
            double side = rel.dot(hand), ahead = rel.dot(along);
            // The quarter circle on its scythe side, just ahead of the rider.
            if (side <= 0 || ahead < -0.5 || ahead > side || rel.length() - e.getBbWidth() / 2 > REAP_REACH) continue;
            if (!struck.add(e.getUUID())) continue;
            sound(level, WardenSounds.SWEEP.get(), 3f, 0.6f);
            if (e.hurtServer(level, damageSources().mobAttack(this), passDamage())) {
                landed();
                fling(e, hand, 0.6, 0.25);
            }
        }
        if (!done) return;
        rail = null;
        reapCd = REAP_COOLDOWN;
        setAction(IDLE);
    }

    /** A robbed grave near a point of the line: its bones gone and the pit above them open. One that has caved in counts no more. */
    private @Nullable BlockPos pitAt(ServerLevel level, Vec3 p) {
        for (BlockPos bones : pits) {
            if (caved.contains(bones) || Math.abs(bones.getX() + 0.5 - p.x) > 1.0 || Math.abs(bones.getZ() + 0.5 - p.z) > 1.0 || Math.abs(bones.getY() + 1 - p.y) > 2.5) continue;
            if (robbedPit(level, bones)) return bones;
        }
        return null;
    }

    static boolean robbedPit(ServerLevel level, BlockPos bones) {
        return !level.getBlockState(bones).is(darktorch.abyss.AbyssBlocks.BURIED_BONES.get()) && !solid(level, bones.above());
    }

    /** The horse goes down in the pit: thrown, stunned 3 s, a twentieth of its health, and the grave caves in. */
    private void goDown(ServerLevel level, BlockPos bones) {
        caved.add(bones);
        tripped = bones;
        BlockState soil = darktorch.abyss.AbyssBlocks.GRAVESOIL.get().defaultBlockState();
        level.setBlock(bones, soil, net.minecraft.world.level.block.Block.UPDATE_ALL);
        level.setBlock(bones.above(), soil, net.minecraft.world.level.block.Block.UPDATE_ALL);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), bones.getX() + 0.5, bones.getY() + 1.5, bones.getZ() + 0.5, 50, 0.6, 0.3, 0.6, 0.1);
        sound(level, WardenSounds.COLLAPSE.get(), 3f, 0.8f);
        layer(level, WardenSounds.HORSE_FALL.get(), 3f);
        // No more than a twentieth, and never past the point where the horse falls for good.
        float floor = ON_FOOT_BELOW * getMaxHealth() + 1;
        setHealth(Math.max(Math.min(getHealth(), floor), getHealth() - STUMBLE_SHARE * getMaxHealth()));
        begin(STUMBLE);
    }

    private void stumble(ServerLevel level) {
        if (actionTicks % 10 == 0) level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 4, 0.6, 0.4, 0.6, 0.02);
        if (actionTicks < STUMBLE_TICKS) return;
        setAction(IDLE);
        // It rises slowly and looks down into the grave before it looks at you.
        if (tripped != null) look(level, Vec3.atCenterOf(tripped), PIT_LOOK, true);
        tripped = null;
    }

    /** The grave it went down in, until it has looked. */
    private @Nullable BlockPos tripped;

    /** Whether it lies stunned in a grave. */
    public boolean stunned() { return action() == STUMBLE; }

    /** The Charge shatters every headstone on its line; they stand again when the fight is over. */
    private void shatter(ServerLevel level) {
        AABB body = getBoundingBox().inflate(0.3, 0, 0.3);
        for (BlockPos at : BlockPos.betweenClosed(BlockPos.containing(body.minX, body.minY, body.minZ), BlockPos.containing(body.maxX, body.maxY, body.maxZ))) {
            BlockState s = level.getBlockState(at);
            if (!s.is(darktorch.abyss.AbyssBlocks.HEADSTONE.get())) continue;
            shattered.put(at.immutable(), s);
            level.setBlock(at, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 30, 0.3, 0.4, 0.3, 0.15);
            level.playSound(null, at, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 2f, 0.6f);
        }
    }

    // ---------------------------------------------------------------- on foot: the gathering

    private void gather(ServerLevel level, List<ServerPlayer> here) {
        if (actionTicks == 1) {
            ServerPlayer mark = nearestOf(this, here);
            Vec3 to = mark == null ? forward() : flat(mark.position().subtract(position()));
            gatherDir = to.lengthSqr() < 1e-4 ? forward() : to.normalize();
            sound(level, WardenSounds.RAISE.get(), 3f, 0.6f);
            layer(level, WardenSounds.SCYTHE_RAISE.get(), 3f);
        }
        face(position().add(gatherDir), 20);
        if (actionTicks < GATHER_WARN) {
            if (actionTicks == GATHER_WARN - SWING_LEAD) layer(level, WardenSounds.SCYTHE_SWING.get(), 3f);
            return;
        }
        if (actionTicks == GATHER_WARN) {
            sound(level, WardenSounds.SWEEP.get(), 3f, 0.4f);
            for (LivingEntity e : victims(level, getBoundingBox().inflate(GATHER_REACH, 0.5, GATHER_REACH))) {
                if (!inGather(e.position())) continue;
                Vec3 to = flat(e.position().subtract(position()));
                // From behind: the blade is drawn back toward it, so a shield held toward it stops nothing.
                Vec3 blade = e.position().add(to.normalize().scale(1.5)).add(0, 1, 0);
                DamageSource cut = new DamageSource(damageSources().mobAttack(this).typeHolder(), this, this) {
                    @Override public Vec3 getSourcePosition() { return blade; }
                };
                if (e.hurtServer(level, cut, gatherDamage())) {
                    landed();
                    fling(e, to.reverse(), GATHER_DRAG, 0.15);
                }
            }
        }
        if (actionTicks < GATHER_TICKS) return;
        gatherCd = GATHER_COOLDOWN;
        setAction(IDLE);
    }

    /** Whether a point lies in the gathering's crescent. */
    public boolean inGather(Vec3 p) {
        Vec3 to = flat(p.subtract(position()));
        double d = to.length();
        if (d < GATHER_INNER || d > GATHER_REACH + 0.4) return false;
        double off = Math.acos(Mth.clamp(to.normalize().dot(gatherDir), -1, 1));
        return off <= GATHER_SPREAD;
    }

    /** One tick further along the rail. True at its end. */
    private boolean gallop(ServerLevel level) { return gallop(level, CHARGE_SPEED); }

    private boolean gallop(ServerLevel level, double speed) {
        railed = Math.min(railed + speed, rail.size() - 1);
        int i = Math.min((int) railed, rail.size() - 2);
        setPos(i < 0 ? rail.get(0) : rail.get(i).lerp(rail.get(i + 1), railed - i));
        fallDistance = 0;
        if (tickCount % 5 == 0) sound(level, WardenSounds.GALLOP.get(), 2.5f, 0.6f);
        // Three hooves to each gallop, a moment apart.
        if (tickCount % 5 == 0 || tickCount % 5 == 1 || tickCount % 5 == 3) layer(level, WardenSounds.HOOF.get(), 2.5f);
        return railed >= rail.size() - 1;
    }

    private void faceAlong(Vec3 dir) { face(position().add(dir), 360); }

    /**
     * A straight run over the ground, one point a block: through whatever stands in the way, but never past the fence
     * or over an edge, and always ending somewhere it can stand.
     */
    private List<Vec3> path(ServerLevel level, Vec3 from, Vec3 dir, int length) {
        List<Vec3> points = new ArrayList<>();
        points.add(from);
        double y = from.y;
        for (int i = 1; i <= length; i++) {
            Vec3 p = new Vec3(from.x + dir.x * i, y, from.z + dir.z * i);
            if (!inBounds(p)) break;
            BlockPos at = BlockPos.containing(p.x, y + 0.01, p.z);
            double ground = ground(level, at, 1, 3);
            if (!Double.isNaN(ground)) y = ground;
            else if (!solid(level, at) || !solid(level, at.above())) break; // a drop, not a wall
            points.add(new Vec3(p.x, y, p.z));
        }
        while (points.size() > 1 && !level.noCollision(this, MOUNTED_SIZE.makeBoundingBox(points.get(points.size() - 1).add(0, 0.05, 0)).deflate(0.2, 0, 0.2)))
            points.remove(points.size() - 1);
        return points;
    }

    private static boolean solid(ServerLevel level, BlockPos at) {
        return !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    /** The height of the ground at a column, from so many blocks up to so many down (NaN if there is none). */
    static double ground(ServerLevel level, BlockPos at, int up, int down) {
        for (int dy = up; dy >= -down; dy--) {
            BlockPos feet = at.above(dy), below = feet.below();
            if (!solid(level, feet) && solid(level, below))
                return below.getY() + level.getBlockState(below).getCollisionShape(level, below).max(net.minecraft.core.Direction.Axis.Y);
        }
        return Double.NaN;
    }

    // ---------------------------------------------------------------- the Reap

    private void reap(ServerLevel level, List<ServerPlayer> here) {
        boolean foot = !mounted(), back = foot && variant();
        int returnAt = REAP_FOOT_CUT + RETURN_GAP;
        if (back && actionTicks == returnAt - SWING_LEAD) layer(level, WardenSounds.SCYTHE_SWING.get(), 3f);
        if (back && actionTicks == returnAt) cut(level, returnDamage(), -1);
        if (actionTicks == 1) {
            sound(level, WardenSounds.RAISE.get(), 3f, 0.5f);
            layer(level, WardenSounds.SCYTHE_RAISE.get(), 3f);
        }
        if (actionTicks == (foot ? REAP_FOOT_CUT : REAP_CUT) - SWING_LEAD) layer(level, WardenSounds.SCYTHE_SWING.get(), 3f);
        if (actionTicks <= (foot ? REAP_FOOT_LOCK : REAP_LOCK)) {
            ServerPlayer mark = nearestOf(this, here);
            if (mark != null) face(mark.position(), foot ? 12 : 7);
        }
        if (actionTicks == (foot ? REAP_FOOT_CUT : REAP_CUT)) cut(level, reapDamage(), 1);
        if (actionTicks < (foot ? REAP_FOOT_TICKS : REAP_TICKS) + (back ? RETURN_GAP : 0)) return;
        reapCd = REAP_COOLDOWN;
        setAction(IDLE);
    }

    /** One cut of the Reap over the half circle in front, the way it faces (the return holds the same angle). Its flame runs the way the blade goes. */
    private void cut(ServerLevel level, float damage, int way) {
        sound(level, WardenSounds.SWEEP.get(), 3f, way > 0 ? 0.5f : 0.6f);
        engaged = true;
        Vec3 along = forward();
        for (LivingEntity e : victims(level, getBoundingBox().inflate(REAP_REACH, 0.5, REAP_REACH))) {
            Vec3 to = flat(e.position().subtract(position()));
            // The half circle in front: nothing beyond its reach, and nothing behind the rider.
            if (to.length() - e.getBbWidth() / 2 > REAP_REACH || to.dot(along) < 0) continue;
            if (e.hurtServer(level, damageSources().mobAttack(this), damage)) {
                landed();
                fling(e, to, 0.5, 0.2);
            }
        }
        for (int i = -6; i <= 6; i++) {
            Vec3 p = position().add(along.yRot(way * i * Mth.PI / 13).scale(REAP_REACH - 0.3));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y + 1, p.z, 1, 0.1, 0.1, 0.1, 0.01);
        }
    }

    // ---------------------------------------------------------------- the Summons

    /** Where this Summons' skeletons will climb out: the soil there heaves and glows pale until they do. */
    private List<Vec3> rising = List.of();

    private void summon(ServerLevel level) {
        if (actionTicks == 1) {
            summons++;
            rising = openGraves(level, SUMMON_MIN + getRandom().nextInt(SUMMON_MAX - SUMMON_MIN + 1));
        }
        if (actionTicks < SUMMON_RISE && actionTicks % 2 == 0)
            for (Vec3 at : rising) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, darktorch.abyss.AbyssBlocks.GRAVESOIL.get().defaultBlockState()), at.x, at.y + 0.1, at.z, 4, 0.35, 0.05, 0.35, 0.05);
                level.sendParticles(PALE, at.x, at.y + 0.15, at.z, 2, 0.3, 0.05, 0.3, 0);
            }
        if (actionTicks == SUMMON_TOLL) {
            sound(level, WardenSounds.TOLL.get(), 5f, 0.5f);
            sound(level, WardenSounds.KNELL.get(), 5f, 0.5f);
            layer(level, WardenSounds.BELL.get(), 5f);
        }
        if (actionTicks == SUMMON_RISE) {
            for (Vec3 at : rising) {
                if (!level.noCollision(GraveSkeleton.room(at))) continue;
                GraveSkeleton s = GraveWardens.GRAVE_SKELETON.get().create(level, EntitySpawnReason.MOB_SUMMONED);
                if (s == null) continue;
                s.climbOut(level, at);
                level.addFreshEntity(s);
                skeletons.add(s.getUUID());
            }
        }
        if (actionTicks < SUMMON_TICKS) return;
        summonCd = SUMMON_GAP;
        setAction(IDLE);
    }

    /** The nearest graves with standing room, or open ground a few blocks off where there aren't enough. */
    private List<Vec3> openGraves(ServerLevel level, int n) {
        List<Vec3> spots = new ArrayList<>();
        graves.stream().filter(g -> g.distToCenterSqr(position()) < 20 * 20 && level.noCollision(GraveSkeleton.room(Vec3.atBottomCenterOf(g))))
                .sorted(Comparator.comparingDouble(g -> g.distToCenterSqr(position()))).limit(n).forEach(g -> spots.add(Vec3.atBottomCenterOf(g)));
        for (int tries = 0; spots.size() < n && tries < 80; tries++) {
            double a = getRandom().nextDouble() * Mth.TWO_PI, r = 3 + getRandom().nextDouble() * 5;
            Vec3 p = position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BlockPos at = BlockPos.containing(p.x, p.y + 0.01, p.z);
            double y = ground(level, at, 2, 3);
            Vec3 spot = new Vec3(at.getX() + 0.5, y, at.getZ() + 0.5);
            if (!Double.isNaN(y) && inBounds(spot) && level.noCollision(GraveSkeleton.room(spot)) && spots.stream().noneMatch(s -> s.distanceToSqr(spot) < 2)) spots.add(spot);
        }
        return spots;
    }

    // ---------------------------------------------------------------- on foot: the horse collapses, the Thrown Scythe

    private void collapseBegins(ServerLevel level) {
        begin(COLLAPSE);
        entityData.set(DATA_MOUNTED, false);
        sound(level, WardenSounds.COLLAPSE.get(), 4f, 0.6f);
        layer(level, WardenSounds.HORSE_FALL.get(), 4f);
    }

    private void collapse(ServerLevel level) {
        if (actionTicks == 14 || actionTicks == 22 || actionTicks == 30) {
            sound(level, WardenSounds.BONES.get(), 3f, 0.6f);
            layer(level, WardenSounds.BONES_BREAK.get(), 3f);
            layer(level, WardenSounds.BONES_THUD.get(), 3f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), getX(), getY() + 0.5, getZ(), 40, 0.8, 0.3, 0.8, 0.1);
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 0.5, getZ(), 8, 0.7, 0.3, 0.7, 0.04);
        }
        if (actionTicks < COLLAPSE_TICKS) return;
        throwCd = 20;
        setAction(IDLE);
    }

    /** Whoever is in the air, or else whoever is furthest away. */
    ServerPlayer scytheMark(List<ServerPlayer> here) {
        Comparator<ServerPlayer> byDistance = Comparator.comparingDouble(this::distanceToSqr);
        return here.stream().filter(this::airborne).max(byDistance).orElseGet(() -> here.stream().max(byDistance).orElseThrow());
    }

    /** Flying, or a jump's height off the ground. */
    private boolean airborne(ServerPlayer p) {
        return Grounding.flying(p) || !p.onGround() && level().noCollision(p, p.getBoundingBox().expandTowards(0, -2, 0));
    }

    private void hurl(ServerLevel level, List<ServerPlayer> here) {
        if (actionTicks <= THROW_RELEASE) {
            if (here.isEmpty()) {
                if (actionTicks == THROW_RELEASE) setAction(IDLE);
                return;
            }
            ServerPlayer mark = scytheMark(here);
            face(mark.position(), 20);
            if (actionTicks < THROW_RELEASE) return;
            WardenScythe scythe = GraveWardens.WARDEN_SCYTHE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (scythe == null) { setAction(IDLE); return; }
            scythe.launch(this, aim(mark), variant() ? (getRandom().nextBoolean() ? 1 : -1) : 0);
            level.addFreshEntity(scythe);
            entityData.set(DATA_ARMED, false);
            sound(level, WardenSounds.THROW.get(), 3f, 0.5f);
            engaged = true;
            return;
        }
        // It stands empty-handed until the scythe comes back.
        if (!armed() && actionTicks >= THROW_LIMIT) catchScythe();
        if (armed() && actionTicks >= THROW_RELEASE + 12) {
            throwCd = THROW_COOLDOWN;
            setAction(IDLE);
        }
    }

    /** At someone on the ground: straight at them, so stepping aside works. At someone in the air: at where they'll be when it gets there. */
    private Vec3 aim(ServerPlayer mark) {
        Vec3 at = mark.getBoundingBox().getCenter(), hand = hand();
        if (!airborne(mark)) {
            // On level ground it stays at chest height all the way out, rather than digging in just past them.
            Vec3 to = flat(at.subtract(hand));
            return Math.abs(mark.getY() - getY()) > 1 || to.lengthSqr() < 1 ? at : hand.add(to.normalize().scale(WardenScythe.RANGE)).add(0, -0.7, 0);
        }
        Vec3 moving = mark.getKnownMovement(), ahead = at;
        for (int i = 0; i < 4; i++) ahead = at.add(moving.scale(Math.min(ahead.distanceTo(hand), WardenScythe.RANGE) / WardenScythe.SPEED));
        return ahead;
    }

    /** The hand the scythe leaves from and comes back to. */
    Vec3 hand() {
        Vec3 f = forward();
        return position().add(f.x * 0.6 + f.z * 0.7, 1.7, f.z * 0.6 - f.x * 0.7);
    }

    void catchScythe() {
        entityData.set(DATA_ARMED, true);
        if (level() instanceof ServerLevel level) sound(level, WardenSounds.CATCH.get(), 2f, 0.6f);
    }

    // ---------------------------------------------------------------- helpers

    /** Everything its blows land on: anything alive but itself, its own skeletons and players in creative. Armour stands aren't alive. */
    List<LivingEntity> victims(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof GraveSkeleton) && !(e instanceof ArmorStand) && !(e instanceof Player p && p.isCreative()));
    }

    private static void fling(LivingEntity e, Vec3 away, double out, double up) {
        Vec3 h = flat(away);
        h = h.lengthSqr() < 1e-4 ? Vec3.ZERO : h.normalize().scale(out);
        e.setDeltaMovement(h.x, up, h.z);
        if (e instanceof ServerPlayer p && p.connection != null) p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    /** The horse's burning hoofprints: they light nothing, and go out after four seconds. */
    private void glow(ServerLevel level) {
        if (mounted() && !unseen() && onOrRiding() && tickCount % 4 == 0) {
            Vec3 f = forward();
            double side = tickCount % 8 == 0 ? 0.36 : -0.36;
            prints.add(new Hoofprint(new Vec3(getX() - f.x * 0.8 - f.z * side, getY() + 0.06, getZ() - f.z * 0.8 + f.x * side), tickCount + 80));
        }
        if (tickCount % 5 != 0) return;
        prints.removeIf(p -> p.until < tickCount);
        for (Hoofprint p : prints) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.at.x, p.at.y, p.at.z, 1, 0.06, 0, 0.06, 0);
    }

    private boolean onOrRiding() {
        return rail != null && action() != REAR || flat(position().subtract(xo, yo, zo)).lengthSqr() > 0.002;
    }

    // ---------------------------------------------------------------- the boss bar

    private void bar(ServerLevel level) {
        bar.setProgress(Math.max(getHealth() / getMaxHealth(), BAR_SLIVER));
        bar.setVisible(!unseen());
        if (tickCount % 10 != 0) return;
        AABB near = AABB.of(yard).inflate(BAR_REACH);
        // Level first: someone who left for another dimension is no longer among this one's players.
        for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (p.level() != level || !near.contains(p.position())) bar.removePlayer(p);
        for (ServerPlayer p : level.players()) if (near.contains(p.position())) bar.addPlayer(p);
        // Its music, for whoever is in the fight (darktorch.music): refreshed every half second while it lasts.
        if (!unseen() && action() != FADE && isAlive())
            for (ServerPlayer p : bar.getPlayers()) if (p.isAlive()) darktorch.music.MusicNet.fight(p, "grave_warden", getId(), engaged, mounted() ? 1 : 2);
    }

    /** Whether this player is being shown its bar. */
    public boolean showsBarTo(ServerPlayer player) { return bar.getPlayers().contains(player); }

    /** However it goes: killed, faded, or its chunk unloaded behind someone who died and woke up far away. */
    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        bar.removeAllPlayers();
        if (level() instanceof ServerLevel level && reason.shouldDestroy()) standAgain(level);
    }

    // ---------------------------------------------------------------- death

    @Override
    public void die(DamageSource source) {
        super.die(source);
        rail = null;
        bar.setProgress(0);
        for (ServerPlayer p : bar.getPlayers()) darktorch.music.MusicNet.over(p, getId());
        if (level() instanceof ServerLevel level) {
            layToRest(level);
            sound(level, WardenSounds.TOLL.get(), 5f, 0.4f);
            level.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 40, 0.5, 1, 0.5, 0.06);
        }
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < DEATH_TICKS || level().isClientSide() || isRemoved()) return;
        darktorch.abyss.Graves.laid((ServerLevel) level(), blockPosition());
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    // ---------------------------------------------------------------- saving

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (yard != null) out.store("Yard", BoundingBox.CODEC, yard);
        out.store("Graves", BlockPos.CODEC.listOf(), graves);
        out.putBoolean("Arrived", arrived);
        out.putBoolean("Mounted", mounted());
        out.putInt("Robbers", robbers);
        out.putInt("Summons", summons);
        out.putInt("LeftTicks", leftTicks);
        out.store("Skeletons", UUIDUtil.CODEC.listOf(), new ArrayList<>(skeletons));
        out.store("Pits", BlockPos.CODEC.listOf(), pits);
        out.store("Caved", BlockPos.CODEC.listOf(), new ArrayList<>(caved));
        out.putInt("RobbedHere", robbedHere);
        if (!Double.isNaN(ceilingY)) out.putDouble("Ceiling", ceilingY);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.read("Yard", BoundingBox.CODEC).ifPresent(b -> yard = b);
        graves = in.read("Graves", BlockPos.CODEC.listOf()).orElse(List.of());
        arrived = in.getBooleanOr("Arrived", false);
        entityData.set(DATA_MOUNTED, in.getBooleanOr("Mounted", true));
        robbers = in.getIntOr("Robbers", 1);
        summons = in.getIntOr("Summons", 0);
        leftTicks = in.getIntOr("LeftTicks", 0);
        in.read("Skeletons", UUIDUtil.CODEC.listOf()).ifPresent(skeletons::addAll);
        pits = in.read("Pits", BlockPos.CODEC.listOf()).orElse(List.of());
        in.read("Caved", BlockPos.CODEC.listOf()).ifPresent(caved::addAll);
        robbedHere = in.getIntOr("RobbedHere", 0);
        ceilingY = in.getDoubleOr("Ceiling", Double.NaN);
    }

    // ---------------------------------------------------------------- for the game tests

    /** Skips the arrival and starts one action now, as if the fight had chosen it. */
    public void force(int action) {
        arrived = true;
        rail = null;
        begin(action);
    }

    /** For tests: as force, but the move is its variant (the wheel, the return, the wide arc). */
    public void forceVariant(int action) {
        force(action);
        entityData.set(DATA_VARIANT, true);
    }

    /** For tests: rides by this player with the reap in passing. */
    public void forcePass(ServerPlayer near) {
        arrived = true;
        rail = null;
        start((ServerLevel) level(), PASS, near);
    }

    /** For tests: one choice of its routine against one player, without starting it. */
    public int testPick(ServerPlayer near) {
        double far = flat(near.position().subtract(position())).length() - near.getBbWidth() / 2;
        int move = pick((ServerLevel) level(), List.of(near), near, far);
        return move == REAP_FOOT ? REAP : move;
    }

    /** For tests: as if the player had met this move's plain form. */
    public void testMet(int move) {
        memory.used(move == REAP && !mounted() ? REAP_FOOT : move, true);
        memory.used(IDLE, false);
    }

    /** Holds the next choice back, so a test sees only the action it asked for. */
    public void pause(int ticks) {
        chargeCd = reapCd = summonCd = throwCd = gatherCd = ticks;
    }

    public void leaveFor(int ticks) { leftTicks = ticks; }
}
