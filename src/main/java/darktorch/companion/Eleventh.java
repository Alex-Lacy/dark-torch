package darktorch.companion;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.SquareOn;
import darktorch.companion.Companion.Vessel;
import darktorch.companion.Companion.Voice;
import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Eleventh's body, and the plain code that decides what it does next. Its mind is kept elsewhere ({@link Mind});
 * the body is never saved, and is called out again beside its owner whenever it is needed.
 *
 * <p>Each tick, in order: is its owner hunted, is it cross, is it in the middle of something, and only then, what
 * does it feel like doing. Being cross stops work and play but never the first of those.
 */
public final class Eleventh extends Mob implements OwnableEntity {
    public static final double HEALTH = 16;
    /** Left in peace it mends by itself, slowly. */
    static final int MENDS_AFTER = 100, MENDS_EVERY = 60;
    static final int REST = 3600, BURST_COOLDOWN = 6000, BURST_LASTS = 160;
    static final double BURST_REACH = 8, WATCHES_FROM = 32, SENSES = 24;
    private static final int PRAISE_WINDOW = 200, SPEAKS_EVERY = 12000;

    /** What its body is doing, for the client to act out. */
    public enum Act { NONE, SPIN, LEAN, DANCE, COUNT, HATCH, YES, NO, BURST, TURNED, WORK, FADE, HIDE, GUARD, SWIRL, POP, LEAVE }

    private enum Doing { ABOUT, ARRIVE, LEAVE, HATCH, WATCH, JOB, DELIVER, CHASE, PEER, DANCE, NAP, COUNT, REMEMBER, HUNTED, FIGHT, BURST, SULK, STAY, VISIT, POINT, FADE, PAUSE, GROW, RUMMAGE, HIDE, CALLED, RECOVER, SKILL, HUNT, SPAR, TRIP, STORE }

    private static final EntityDataAccessor<Integer> NATURE = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BUBBLE = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> PICTURE = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> BEADS = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FULL = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> CARRIED = SynchedEntityData.defineId(Eleventh.class, EntityDataSerializers.ITEM_STACK);

    /** The tick the client first saw the present act, so it plays from its start. */
    public int actSince;

    private @Nullable UUID owner, vessel;
    private Mind mind = new Mind();

    private Doing doing = Doing.ABOUT;
    private int ticks, bubbleTicks, moodTicks, idleIn = 200, quietFor;
    /** Off only in tests, where the trees and crops round about belong to somebody else's test. */
    boolean findsToDo = true;
    private Mood passing = Mood.CALM;
    private @Nullable Vec3 going, looking;
    private double speed = 0.3;
    private int blockedFor;
    private boolean ghost;

    private Work.@Nullable Search search;
    private boolean askedFor;
    private List<BlockPos> job = List.of();
    private int jobAt, jobWork, tiredness, noneFor;
    private @Nullable Skill jobSkill;
    private Item jobPicture = Items.AIR;
    private final List<ItemStack> carrying = new ArrayList<>();
    private @Nullable ItemEntity chasing;
    private @Nullable Entity subject;
    private @Nullable Vec3 spot;
    private boolean placing;

    private Skill lastDid;
    private long lastDidAt = -PRAISE_WINDOW, pettedAt = -1200, ownerStillSince, struckAt = -200;
    private Vec3 ownerWas = Vec3.ZERO;
    private int forgets;
    private long forgetAskedAt;
    private final Set<UUID> blinded = new HashSet<>();
    private long blindUntil;
    private int hitIn, hunterSeen;

    public Eleventh(EntityType<? extends Eleventh> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(NATURE, 0);
        b.define(MOOD, 0);
        b.define(BUBBLE, 0);
        b.define(PICTURE, ItemStack.EMPTY);
        b.define(BEADS, 0);
        b.define(ACT, 0);
        b.define(FULL, false);
        b.define(CARRIED, ItemStack.EMPTY);
    }

    // ---- what the client reads ----

    public Nature nature() { return Nature.byId(entityData.get(NATURE)); }
    public Mood mood() { return Mood.byId(entityData.get(MOOD)); }
    public Bubble bubble() { return Bubble.byId(entityData.get(BUBBLE)); }
    public ItemStack picture() { return entityData.get(PICTURE); }
    /** Lit beads, 0 to 10; 11 is the one nobody counted. */
    public int beads() { return entityData.get(BEADS); }
    public Act act() { return Act.values()[Mth.clamp(entityData.get(ACT), 0, Act.values().length - 1)]; }
    public ItemStack carried() { return entityData.get(CARRIED); }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACT.equals(key)) actSince = tickCount;
    }

    // ---- who it belongs to ----

    Mind mind() { return mind; }

    /** Whether it may think with help from outside: once its owner has been told that it does, and unless they have said no. */
    boolean agreed() { return owner != null && mind.agreed(owner); }
    boolean isOwner(Entity e) { return e.getUUID().equals(owner); }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return owner == null ? null : EntityReference.of(owner);
    }

    private @Nullable ServerPlayer owner() {
        return owner != null && level() instanceof ServerLevel l && l.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p && p.level() == l && p.isAlive() ? p : null;
    }

    void wake(ServerPlayer who, UUID relic, Mind m, boolean hatching) {
        owner = who.getUUID();
        vessel = relic;
        mind = m;
        m.meets(owner);
        entityData.set(NATURE, m.nature.ordinal());
        beadsNow();
        if (!m.name.isEmpty()) setCustomName(Component.literal(m.name));
        ownerStillSince = level().getGameTime();
        face(who.getEyePosition(), 360);
        first = hatching;
        swirlFrom(who);
        begin(Doing.ARRIVE);
        act(Act.SWIRL);
        setPos(swirl(who, 0));
    }

    /** Back into the relic. Whatever it was carrying is left with its owner, or where it was. */
    void goHome() {
        if (level() instanceof ServerLevel l && !isRemoved()) {
            l.sendParticles(new DustParticleOptions(mind.nature.colour, 1f), getX(), getY() + 0.3, getZ(), 12, 0.15, 0.15, 0.15, 0.02);
            discard();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel l && !isRemoved()) {
            ServerPlayer p = owner();
            for (ItemStack s : carrying) {
                Vec3 at = p != null ? p.position() : position();
                if (!s.isEmpty()) l.addFreshEntity(new ItemEntity(l, at.x, at.y + 0.2, at.z, s));
            }
            carrying.clear();
            if (jobSkill != null && jobAt < job.size()) l.destroyBlockProgress(getId(), job.get(jobAt), -1);
            if (vessel != null) CompanionEvents.gone(vessel, this);
        }
        super.remove(reason);
    }

    // ---- showing things ----

    private void mood(Mood m) {
        if (entityData.get(MOOD) != m.ordinal()) entityData.set(MOOD, m.ordinal());
    }

    /** Wears a face for a while, whatever it is doing. */
    private void feel(Mood m, int forTicks) {
        passing = m;
        moodTicks = forTicks;
        mood(m);
    }

    private void act(Act a) {
        if (entityData.get(ACT) != a.ordinal()) entityData.set(ACT, a.ordinal());
    }

    private void think(Bubble b, int forTicks) {
        think(b, Items.AIR, forTicks);
    }

    private void think(Bubble b, Item picture, int forTicks) {
        entityData.set(PICTURE, picture == Items.AIR ? ItemStack.EMPTY : new ItemStack(picture));
        entityData.set(BUBBLE, b.ordinal());
        bubbleTicks = forTicks;
    }

    private void say(Voice v) {
        say(v, 0.7f);
    }

    private void say(Voice v, float volume) {
        boolean own = v.ordinal() < Voice.KNOCK.ordinal();
        float pitch = own ? mind.nature.pitch * (0.95f + random.nextFloat() * 0.1f) : 1f;
        level().playSound(null, getX(), getY(), getZ(), Companion.sound(v), SoundSource.NEUTRAL, volume, pitch);
        quietFor = 0;
    }

    private void burstOfLight(int n) {
        if (level() instanceof ServerLevel l) l.sendParticles(new DustParticleOptions(mind.nature.colour, 0.9f), getX(), getY() + 0.3, getZ(), n, 0.25, 0.2, 0.25, 0.02);
    }

    private int earned() {
        return owner == null ? 0 : Mth.clamp((mind.friendship(owner, owner) + 5) / 10, 0, 10);
    }

    private void beadsNow() {
        // A new one is lit with some ceremony, not the moment it's earned.
        int lit = Math.min(earned(), mind.grown);
        // Asleep on its best friend's head, or counting for them, there is one more.
        if (lit == 10 && (doing == Doing.NAP && ticks > 60 || doing == Doing.COUNT && ticks >= 10 * COUNT_STEP)) lit = 11;
        if (entityData.get(BEADS) != lit) entityData.set(BEADS, lit);
    }

    private void refresh() {
        if (level() instanceof ServerLevel l) Minds.of(l.getServer()).setDirty();
        beadsNow();
    }

    private void begin(Doing d) {
        doing = d;
        ticks = jobWork = 0;
        going = null;
        looking = null;
        spot = null;
        if (d != Doing.HATCH) act(Act.NONE);
    }

    // ---- moving ----

    @Override
    public void travel(Vec3 input) {
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.82));
    }

    @Override
    public void tick() {
        // It slips through a wall only when it has been stuck behind one for a while.
        noPhysics = ghost;
        super.tick();
        noPhysics = false;
        setNoGravity(true);
        if (level().isClientSide()) {
            sparkle();
            ease();
            if (act() == Act.SWIRL || act() == Act.LEAVE) trail.addFirst(new Trail(position().add(0, 0.28, 0), tickCount));
            while (!trail.isEmpty() && tickCount - trail.getLast().at() > TRAIL_LASTS) trail.removeLast();
        }
    }

    // ---- the client's body language ----

    /** Where it was, newest first, while it was coming or going: the ribbon it leaves in the air. */
    public record Trail(Vec3 pos, int at) {}
    public static final int TRAIL_LASTS = 21;
    private final java.util.ArrayDeque<Trail> trail = new java.util.ArrayDeque<>();

    public java.util.Collection<Trail> trail() { return trail; }

    /** Slots of the eased numbers the model is posed from. */
    public static final int RING = 0, SHARD = 1, TIP = 2, LEAN = 3, DROOP = 4, RADIUS = 5, THINKING = 6;
    private final float[] eased = {0, 0, 0, 0, 0, 9, 0}, easedBefore = eased.clone();
    private Bubble lastBubble = Bubble.NONE;
    private ItemStack lastPicture = ItemStack.EMPTY;

    public float eased(int slot, float partial) {
        return Mth.lerp(partial, easedBefore[slot], eased[slot]);
    }

    /** The bubble to draw: the last one stays while it shrinks away. */
    public Bubble lastBubble() { return lastBubble; }
    public ItemStack lastPicture() { return lastPicture; }

    private void ease() {
        System.arraycopy(eased, 0, easedBefore, 0, eased.length);
        Mood m = mood();
        eased[RING] += switch (m) { case HAPPY -> 0.16f; case SURPRISED, HUNTED -> 0.1f; case SLEEPY -> 0.015f; case ASLEEP, CROSS -> 0f; case SAD -> 0.02f; default -> 0.04f; };
        if (act() == Act.COUNT) eased[RING] -= 0.04f;
        towards(SHARD, switch (m) { case CROSS -> -1.75f; case SURPRISED -> 3f; case SAD -> -0.8f; case HAPPY -> 0.6f; default -> 0f; }, m == Mood.SURPRISED ? 0.6f : 0.25f);
        Vec3 v = position().subtract(xo, yo, zo);
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        double ahead = -Mth.sin(yaw) * v.x + Mth.cos(yaw) * v.z, side = -Mth.cos(yaw) * v.x - Mth.sin(yaw) * v.z;
        towards(TIP, (m == Mood.ASLEEP ? 0.26f : act() == Act.LEAN ? 0.2f : 0f) + (float) Mth.clamp(side, -0.4, 0.4), 0.2f);
        towards(LEAN, (act() == Act.LEAN ? 0.15f : 0f) + (float) Mth.clamp(ahead * 1.2, -0.4, 0.5), 0.2f);
        towards(DROOP, switch (m) { case SAD -> 1.2f; case ASLEEP -> 1f; case SLEEPY -> 0.7f; default -> 0f; }, 0.2f);
        towards(RADIUS, m == Mood.HUNTED ? 7f : 9f, 0.25f);
        if (bubble() != Bubble.NONE) {
            lastBubble = bubble();
            lastPicture = picture();
        }
        towards(THINKING, bubble() != Bubble.NONE ? 1f : 0f, 0.45f);
    }

    private void towards(int slot, float to, float by) {
        eased[slot] += (to - eased[slot]) * by;
    }

    /** Client: a mote of its own colour now and then, more when it is happy. */
    private void sparkle() {
        if (random.nextInt(mood() == Mood.HAPPY ? 6 : 24) != 0 || mood() == Mood.ASLEEP) return;
        level().addParticle(new DustParticleOptions(nature().colour, 0.5f), getX() + (random.nextDouble() - 0.5) * 0.7, getY() + random.nextDouble() * 0.6, getZ() + (random.nextDouble() - 0.5) * 0.7, 0, 0.01, 0);
    }

    private Vec3 was = Vec3.ZERO;

    private void steer() {
        if (going != null) steer(going);
        was = position();
    }

    private void steer(Vec3 going) {
        Vec3 d = going.subtract(position());
        double far = d.length();
        if (far > 0.05) {
            // Eases in over the last block and a half, so it arrives rather than stops.
            double want = Math.min(speed, far * 0.22);
            setDeltaMovement(getDeltaMovement().lerp(d.scale(want / far), 0.35));
        }
        if (ghost) {
            // Once it is slipping through a treetop to its work it keeps going until it is there.
            if (far < 0.6 || doing != Doing.JOB && level().noCollision(this) && blockedFor-- <= 0) ghost = false;
        } else if (far > 1.2 && position().distanceToSqr(was) < 0.05 * 0.05) {
            // Pushing at something and getting nowhere, whichever way it is pushing.
            if (++blockedFor > 15) {
                // On an errand of its own it tries another; only to get to somebody or something does it go through.
                if (doing == Doing.ABOUT && !errands.through()) errands.drop();
                else ghost = true;
                blockedFor = 10;
            }
        } else blockedFor = Math.max(0, blockedFor - 1);
    }

    private void face(Vec3 at, float most) {
        double dx = at.x - getX(), dy = at.y - getEyeY(), dz = at.z - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        setYRot(Mth.approachDegrees(getYRot(), yaw, most));
        yBodyRot = yHeadRot = getYRot();
        setXRot(Mth.approachDegrees(getXRot(), Mth.clamp(pitch, -50, 50), most));
    }

    /**
     * This far from its owner, on whichever side it is on already. Never measured from which way they look, or it would
     * swing about with their view as if it were tied to it.
     */
    private Vec3 by(ServerPlayer p, double far, double up) {
        Vec3 off = position().subtract(p.position()).multiply(1, 0, 1);
        off = off.lengthSqr() < 0.04 ? new Vec3(1, 0, 0) : off.normalize();
        return clear(p, p.position().add(off.scale(far)).add(0, up + Math.sin(tickCount * 0.09) * 0.07, 0));
    }

    /** Straight ahead of where its owner looks now. For the moment it comes or is called, and then it stays put there. */
    private Vec3 ahead(ServerPlayer p, double far, double side, double up) {
        float yaw = p.getYRot() * Mth.DEG_TO_RAD;
        Vec3 f = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), r = p.getMainArm() == HumanoidArm.RIGHT ? new Vec3(f.z, 0, -f.x) : new Vec3(-f.z, 0, f.x);
        return clear(p, p.position().add(f.scale(far)).add(r.scale(side)).add(0, up, 0));
    }

    /** In a tight spot it comes in close, instead of into the rock. */
    private Vec3 clear(ServerPlayer p, Vec3 at) {
        Vec3 eye = p.getEyePosition();
        var wall = level().clip(new net.minecraft.world.level.ClipContext(eye, at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        if (wall.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return at;
        Vec3 way = wall.getLocation().subtract(eye);
        return eye.add(way.scale(Math.max(0.35, (way.length() - 0.45) / Math.max(0.01, way.length())))).add(0, -0.2, 0);
    }

    // ---- each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        ServerPlayer p = owner();
        if (p == null || p.isSpectator()) {
            goHome();
            return;
        }
        if (doing != Doing.FADE && doing != Doing.LEAVE && tickCount % 4 == 0 && !stillWorn(p)) leave(p);
        livedAt = level.getServer().getTickCount();
        if (doing != Doing.FADE && doing != Doing.LEAVE && distanceToSqr(p) > FARTHEST * FARTHEST) catchUp(level, p);
        ticks++;
        quietFor++;
        if (bubbleTicks > 0 && --bubbleTicks == 0) think(Bubble.NONE, 0);
        if (moodTicks > 0) moodTicks--;
        if (tickCount % 100 == 0) refresh();
        if (tickCount % 2400 == 0) hopeless.clear();
        if (tickCount % MENDS_EVERY == 0 && tickCount - hurtTick > MENDS_AFTER) heal(1);
        if (p.position().distanceToSqr(ownerWas) > 0.04) {
            ownerWas = p.position();
            ownerStillSince = level.getGameTime();
        }
        renamed(p);
        if (liftFor > 0) lift(p);
        while (!sinkingIn.isEmpty() && !passing() && tickCount >= sinkingIn.peek().getKey()) sinkingIn.poll().getValue().run();
        if (tickCount % 10 == 0) {
            danger(level, p);
            drowning(level, p);
            sweepUp(p);
            if (entityData.get(FULL) && tickCount > hungryAt) entityData.set(FULL, false);
            if (remindAt > 0 && tickCount > remindAt) {
                remindAt = 0;
                p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.key", Component.keybind("key.darktorch.relic_1")).withStyle(ChatFormatting.GOLD));
            }
        }
        thinking.tick(level, p);
        live(level, p);
        if (moodTicks == 0) mood(face());
        if (looking != null) face(looking, 18);
        steer();
    }

    /** How far off it may be before it is simply near its owner again. */
    static final double FARTHEST = 150;
    /** When it last had a tick of its own. Where nothing moves, neither does it. */
    private int livedAt;
    /** For how long its owner has looked straight at it. */
    private int gazed;

    int livedAt() { return livedAt; }

    /** Left far behind: it is there again, a little way off. */
    private void catchUp(ServerLevel level, ServerPlayer p) {
        Vec3 to = p.position().add(0, p.getBbHeight() + 0.8, 0);
        for (int k = 0; k < 12; k++) {
            double a = random.nextDouble() * Mth.TWO_PI, out = 5 + random.nextDouble() * 3;
            Vec3 at = p.position().add(Math.cos(a) * out, 1 + random.nextDouble() * 2, Math.sin(a) * out);
            if (!level.isLoaded(BlockPos.containing(at)) || blocked(level, p, at)) continue;
            to = at;
            break;
        }
        snapTo(to);
        stopJob();
        errands.drop();
        begin(Doing.ABOUT);
    }

    private boolean stillWorn(ServerPlayer p) {
        Vessel v = Companion.equipped(p).get(Companion.VESSEL.get());
        return v != null && v.id().equals(vessel) && CompanionEvents.body(vessel) == this;
    }

    /** The face that goes with what it is doing, when nothing else has just happened. */
    private Mood face() {
        return switch (doing) {
            case HUNTED, FIGHT, BURST, HUNT -> Mood.HUNTED;
            case SULK -> Mood.CROSS;
            case NAP -> ticks > 30 ? Mood.ASLEEP : Mood.SLEEPY;
            case DANCE, SPAR -> Mood.HAPPY;
            case FADE -> Mood.SAD;
            default -> tiredness > 0 && doing == Doing.ABOUT && tiredness > 1200 ? Mood.SLEEPY : Mood.CALM;
        };
    }

    private void live(ServerLevel level, ServerPlayer p) {
        if (tiredness > 0) tiredness--;
        speed = 0.34;
        switch (doing) {
            case ARRIVE -> arrive(level, p);
            case LEAVE -> leaving(level, p);
            case HATCH -> hatch(p);
            case HUNTED -> hunted(level, p);
            case FIGHT -> fight(level);
            case BURST -> spent(p);
            case SULK -> sulk(p);
            case WATCH -> watch(p);
            case JOB -> work(level, p);
            case DELIVER -> deliver(level, p);
            case CHASE -> chase(level, p);
            case PEER -> peer(p);
            case POINT -> point(p);
            case DANCE -> dance(p);
            case NAP -> nap(p);
            case COUNT -> count(p);
            case REMEMBER -> remember(level, p);
            case PAUSE -> pause(p);
            case STAY -> stay(p);
            case VISIT -> visit(p);
            case FADE -> fading();
            case GROW -> growUp(p);
            case RUMMAGE -> rummage(level, p);
            case HIDE -> hide(level, p);
            case CALLED -> called(p);
            case RECOVER -> recover(level, p);
            case SKILL -> skilled(p);
            case HUNT -> hunt(level, p);
            case SPAR -> spar(level, p);
            case TRIP -> trip(level, p);
            case STORE -> store(level, p);
            case ABOUT -> about(level, p);
        }
    }

    // ---- coming and going ----

    /** The first time takes longer: it has never been anywhere before. */
    private static final int FIRST_SWIRL = 58, SWIRL = 30, UNSWIRL = 16;
    private boolean first;
    private float swirlYaw;
    private Vec3 swirlEnd = Vec3.ZERO;

    private void swirlFrom(ServerPlayer p) {
        swirlYaw = p.getYRot() * Mth.DEG_TO_RAD;
        swirlEnd = ahead(p, 2.4, 0.45, 1.2).subtract(p.position());
    }

    /** Up from its owner's feet and round them, to end where they are looking. */
    private Vec3 swirl(ServerPlayer p, double k) {
        double left = 1 - k, turn = swirlYaw + left * left * (first ? 5 : 3) * Math.PI, out = 1.9 + 0.3 * Math.sin(k * Math.PI);
        Vec3 round = p.position().add(-Math.sin(turn) * out, 0.15 + 1.25 * k, Math.cos(turn) * out);
        // The last of it straightens out into its place.
        double in = Mth.clamp((k - 0.75) / 0.25, 0, 1);
        return round.lerp(p.position().add(swirlEnd), in * in * (3 - 2 * in));
    }

    private void arrive(ServerLevel level, ServerPlayer p) {
        int most = first ? FIRST_SWIRL : SWIRL;
        if (ticks == 1) {
            say(Voice.WHOOSH, 1f);
            if (first) say(Voice.CRACK, 0.9f);
            ripple(level, p.position(), first ? 1.6 : 1);
        }
        if (ticks < most) {
            trail(level, p, (ticks - 1) / (double) most, ticks / (double) most);
            setPos(swirl(p, ticks / (double) most));
            setDeltaMovement(Vec3.ZERO);
            looking = p.getEyePosition();
            return;
        }
        setPos(swirl(p, 1));
        ripple(level, new Vec3(getX(), p.getY(), getZ()), first ? 2.4 : 1.4);
        Vec3 c = position().add(0, 0.3, 0);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, first ? 60 : 24, 0.05, 0.05, 0.05, first ? 0.16 : 0.09);
        level.sendParticles(new DustParticleOptions(mind.nature.colour, 1.4f), c.x, c.y, c.z, first ? 60 : 26, 0.4, 0.35, 0.4, 0.05);
        if (first) {
            say(Voice.HATCH, 1f);
            begin(Doing.HATCH);
            act(Act.HATCH);
            mood(Mood.ASLEEP);
            return;
        }
        begin(Doing.ABOUT);
        act(Act.POP);
        say(Voice.HELLO);
        feel(mind.sulking ? Mood.CROSS : Mood.HAPPY, 40);
    }

    /** A ribbon of light behind it, and the first time the pieces of its vessel, whirling in from the other side. */
    private void trail(ServerLevel level, ServerPlayer p, double from, double to) {
        for (int i = 0; i < 5; i++) {
            double k = Mth.lerp(i / 5.0, from, to);
            Vec3 at = swirl(p, k);
            level.sendParticles(new DustParticleOptions(mind.nature.colour, (float) (0.8 + 0.7 * k)), at.x, at.y + 0.3, at.z, 1, 0.04, 0.04, 0.04, 0);
            if (!first || i % 2 != 0) continue;
            // They spin down on to the spot it will wake in, ahead of it.
            Vec3 end = p.position().add(swirlEnd);
            double turn = k * 26 + i, wide = 1.3 * (1 - k) + 0.25;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState()),
                    end.x + Math.cos(turn) * wide, end.y - 0.9 + 1.4 * k, end.z + Math.sin(turn) * wide, 0, -Math.sin(turn), 0.5, Math.cos(turn), 0.12);
        }
    }

    /** A ring that runs out along the ground, in the colour of whoever is coming, throwing up a little of what is there. */
    private void ripple(ServerLevel level, Vec3 at, double strong) {
        BlockPos under = BlockPos.containing(at.x, at.y - 0.3, at.z);
        BlockState ground = level.getBlockState(under);
        int n = (int) (22 * strong);
        for (int i = 0; i < n; i++) {
            double a = Mth.TWO_PI * i / n, x = Math.cos(a), z = Math.sin(a);
            for (int ring = 1; ring <= 3; ring++)
                level.sendParticles(new DustParticleOptions(mind.nature.colour, 1.1f), at.x + x * ring * 0.45 * strong, at.y + 0.08, at.z + z * ring * 0.45 * strong, 1, 0.02, 0, 0.02, 0);
            if (!ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x + x * 0.6, at.y + 0.1, at.z + z * 0.6, 0, x, 0.7, z, 0.2 * strong);
        }
    }

    /** Its relic is off: back round and in, faster than it came. */
    private void leave(ServerPlayer p) {
        stopJob();
        begin(Doing.LEAVE);
        act(Act.LEAVE);
        think(Bubble.NONE, 0);
        say(Voice.WHOOSH, 0.7f);
        spot = position();
    }

    private void leaving(ServerLevel level, ServerPlayer p) {
        double k = ticks / (double) UNSWIRL;
        Vec3 to = p.position().add(0, 1, 0), was = position();
        Vec3 off = (spot == null ? was : spot).subtract(to);
        double turn = Mth.atan2(off.z, off.x) + k * k * 2 * Math.PI, out = Math.min(off.horizontalDistance(), 3) * (1 - k * k);
        setPos(to.x + Math.cos(turn) * out, to.y + off.y * (1 - k), to.z + Math.sin(turn) * out);
        setDeltaMovement(Vec3.ZERO);
        for (int i = 0; i < 4; i++) {
            Vec3 at = was.lerp(position(), i / 4.0);
            level.sendParticles(new DustParticleOptions(mind.nature.colour, (float) (1.3 - k * 0.8)), at.x, at.y + 0.3, at.z, 1, 0.03, 0.03, 0.03, 0);
        }
        if (ticks < UNSWIRL) return;
        say(Voice.KNOCK, 0.6f);
        goHome();
    }

    // ---- hatching ----

    private void hatch(ServerPlayer p) {
        looking = p.getEyePosition();
        if (spot == null) spot = position();
        going = spot;
        speed = 0.12;
        switch (ticks) {
            case 30 -> feel(Mood.SLEEPY, 14);
            case 44 -> {
                feel(Mood.SURPRISED, 34);
                think(Bubble.BANG, 24);
                say(Voice.AHA);
            }
            case 72 -> {
                feel(Mood.HAPPY, 60);
                think(Bubble.HEART, 40);
                say(Voice.HELLO);
                act(Act.SPIN);
                burstOfLight(16);
            }
            case 110 -> {
                if (mind.before != Items.AIR) begin(Doing.PAUSE);
                else begin(Doing.ABOUT);
                idleIn = 400;
                // Said again in a minute to somebody who hasn't tried it.
                remindAt = tickCount + 1200;
                p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.listening").withStyle(ChatFormatting.GOLD));
                p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.key", Component.keybind("key.darktorch.relic_1")).withStyle(ChatFormatting.GOLD));
            }
            default -> {}
        }
    }

    private int remindAt, hungryAt;

    /** Something it never saw comes to mind, and it doesn't know why. */
    private void pause(ServerPlayer p) {
        going = by(p, 1.8, 1.2);
        if (ticks == 20) {
            feel(Mood.SAD, 60);
            think(Bubble.ITEM_WHAT, mind.before, 60);
            say(Voice.CURIOUS);
        }
        if (ticks > 90) {
            mind.before = Items.AIR;
            refresh();
            begin(Doing.ABOUT);
        }
    }

    // ---- when its owner is in trouble ----

    private long breathAt = -6000;
    private int liftFor;

    /** It gets underneath and pushes, until its owner's head is out. */
    private void lift(ServerPlayer p) {
        if (--liftFor <= 0 || !p.isInWater() || !p.isUnderWater() && liftFor < 90) {
            liftFor = 0;
            return;
        }
        Vec3 v = p.getKnownMovement();
        p.setDeltaMovement(v.x, Math.max(v.y, 0.28), v.z);
        p.syncVelocity = true;
        if (tickCount % 4 == 0 && level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.BUBBLE, p.getX(), p.getY(), p.getZ(), 6, 0.3, 0.1, 0.3, 0.05);
    }


    /** Underwater it frets while there's still time, and then gives up its own breath. */
    private void drowning(ServerLevel level, ServerPlayer p) {
        if (!p.isUnderWater() || p.getAirSupply() > 150 || passing()) return;
        if (tickCount % 40 == 0) {
            think(Bubble.BANG, 25);
            feel(Mood.HUNTED, 40);
            say(Voice.SCARED);
        }
        if (p.getAirSupply() > 20 || liftFor > 0) return;
        liftFor = 120;
        if (level.getGameTime() - breathAt < 6000) {
            // No breath left to give, but it can still push.
            say(Voice.EFFORT, 1f);
            return;
        }
        breathAt = level.getGameTime();
        p.setAirSupply(p.getMaxAirSupply());
        level.sendParticles(ParticleTypes.BUBBLE, p.getX(), p.getEyeY(), p.getZ(), 40, 0.4, 0.4, 0.4, 0.1);
        say(Voice.AHA);
        tell("breath", called());
    }

    private boolean recovering;
    private int sinceFound;

    /** Back to where its owner fell, for whatever is still lying there. Too far to go alone, it leads the way. */
    private void recover(ServerLevel level, ServerPlayer p) {
        CompanionEvents.Fallen f = CompanionEvents.fallen(p);
        if (f == null || f.level() != level.dimension()) {
            recovering = false;
            if (f != null) tell("things_elsewhere", called());
            begin(Doing.ABOUT);
            return;
        }
        Vec3 way = f.at().subtract(p.position());
        if (way.horizontalDistance() > 36) {
            Vec3 ahead = p.position().add(way.multiply(1, 0, 1).normalize().scale(4)).add(0, 1.7, 0);
            going = ahead;
            looking = ticks % 80 < 40 ? p.getEyePosition() : f.at();
            speed = p.isSprinting() ? 0.7 : 0.5;
            sinceFound = 0;
            if (ticks % 40 == 1) tell("way", called(), (int) way.horizontalDistance());
            if (ticks % 120 == 60) say(Voice.HELLO, 0.5f);
            return;
        }
        ItemEntity next = null;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(f.at(), 48, 64, 48), e -> f.things().contains(e.getUUID())))
            if (next == null || e.distanceToSqr(this) < next.distanceToSqr(this)) next = e;
        if (next == null || sinceFound++ > 300) {
            // What it left behind while the ground was still loading is worth a moment's wait.
            if (carrying.isEmpty() && sinceFound < 60) return;
            sinceFound = 0;
            CompanionEvents.fetched(p, f);
            // There may be another place.
            recovering = CompanionEvents.FALLEN.containsKey(p.getUUID());
            places = f.places();
            if (carrying.isEmpty()) {
                feel(Mood.SAD, 60);
                think(Bubble.TEAR, 50);
                say(Voice.SAD);
                tell("things_gone", called());
                begin(Doing.ABOUT);
            } else {
                things = true;
                lastDid = null;
                begin(Doing.DELIVER);
            }
            return;
        }
        going = next.position().add(0, 0.2, 0);
        looking = next.position();
        speed = 0.6;
        if (distanceToSqr(next) > 2) return;
        carry(List.of(next.getItem().copy()));
        next.discard();
        sinceFound = 0;
        if (random.nextInt(3) == 0) say(Voice.EFFORT, 0.5f);
    }

    private boolean things;

    // ---- growing up ----

    /** A new gold bead, and with it something it never did before. */
    private void growUp(ServerPlayer p) {
        going = by(p, 2.2, 1.35);
        looking = p.getEyePosition();
        if (ticks == 1) {
            say(Voice.HUM);
            feel(Mood.SURPRISED, 30);
        }
        if (ticks < 30) act(Act.COUNT);
        if (ticks == 30) {
            mind.grown++;
            refresh();
            act(Act.SPIN);
            feel(Mood.HAPPY, 90);
            think(Bubble.HEART, 60);
            say(Voice.AHA, 0.9f);
            burstOfLight(30);
            p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.bead." + mind.grown, called()).withStyle(ChatFormatting.GOLD));
        }
        if (ticks == 60) {
            act(Act.NONE);
            say(Voice.GIGGLE);
        }
        if (ticks > 90) {
            begin(Doing.ABOUT);
            // It shows off the new thing before long.
            idleIn = 100;
        }
    }

    /** What to call it when telling its owner about it. */
    private Component called() {
        return mind.called();
    }

    private static final Set<String> PASSING = Set.of("safe", "nobody", "goes_for", "wont_hurt", "too_hurt", "off", "stored", "none", "barred", "puzzled", "lit", "hiding", "found", "way", "next", "fine", "one_short", "eleven", "pondering", "dreaming", "stumped");

    private void tell(String what, Object... with) {
        ServerPlayer p = owner();
        // Passing things go over the hotbar. What it's worth reading twice goes in chat.
        if (p != null) p.sendSystemMessage(Component.translatable("message.darktorch.eleventh." + what, with).withStyle(PASSING.contains(what) ? ChatFormatting.WHITE : ChatFormatting.GOLD), PASSING.contains(what));
    }

    private double ownerY;
    private int hops, hopIn;

    /** Up when you jump, down when you crouch, and spinning if you keep at it. */
    private void copy(ServerPlayer p) {
        boolean leapt = !p.onGround() && p.getY() - ownerY > 0.3 && hopIn < -8;
        ownerY = p.getY();
        if (leapt) {
            hopIn = 5;
            hops++;
        } else hopIn--;
        if (hopIn < -40) hops = 0;
        if (p.isShiftKeyDown() && going != null) going = going.add(0, -0.75, 0);
        if (hopIn == 0) {
            setDeltaMovement(getDeltaMovement().add(0, 0.55, 0));
            say(Voice.EFFORT, 0.4f);
            if (hops == 3) {
                hops = 0;
                ticks = 0;
                act(Act.SPIN);
                feel(Mood.HAPPY, 50);
                say(Voice.GIGGLE);
            }
        }
    }

    /** Off to the ground nearby, to turn something up for you. */
    private boolean presents(ServerLevel level, ServerPlayer p) {
        long day = level.getGameTime() / 24000;
        if (mind.grown < Mind.PRESENTS || mind.presentDay == day) return false;
        for (int k = 0; k < 24; k++) {
            BlockPos at = p.blockPosition().offset(random.nextInt(11) - 5, random.nextInt(5) - 2, random.nextInt(11) - 5);
            if (at.distSqr(p.blockPosition()) < 9 || !level.isLoaded(at) || !level.getBlockState(at).getCollisionShape(level, at).isEmpty() || !level.getFluidState(at).isEmpty()) continue;
            if (!level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) continue;
            begin(Doing.RUMMAGE);
            jobWork = 0;
            spot = Vec3.atBottomCenterOf(at);
            think(Bubble.BANG, 30);
            say(Voice.CURIOUS);
            return true;
        }
        return false;
    }

    private void rummage(ServerLevel level, ServerPlayer p) {
        if (spot == null || ticks > 400) {
            begin(Doing.ABOUT);
            return;
        }
        looking = spot;
        if (jobWork == 0 && distanceToSqr(spot) > 1.2) {
            going = spot.add(0, 0.35, 0);
            return;
        }
        if (jobWork++ == 0) act(Act.WORK);
        going = spot.add(0, 0.3 - 0.2 * Math.abs(Math.sin(jobWork * 0.45)), 0);
        BlockState ground = level.getBlockState(BlockPos.containing(spot).below());
        if (jobWork % 9 == 4 && !ground.isAir()) {
            level.playSound(null, getX(), getY(), getZ(), ground.getSoundType().getHitSound(), SoundSource.NEUTRAL, 0.35f, 1.3f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), spot.x, spot.y + 0.1, spot.z, 6, 0.2, 0.05, 0.2, 0.05);
        }
        if (jobWork < 60) return;
        jobWork = 0;
        mind.presentDay = level.getGameTime() / 24000;
        var gift = net.minecraft.core.registries.BuiltInRegistries.ITEM.getRandomElementOf(Companion.GIFTS, random);
        if (gift.isEmpty()) {
            begin(Doing.ABOUT);
            return;
        }
        say(Voice.AHA);
        lastDid = null;
        present = true;
        begin(Doing.DELIVER);
        carry(List.of(new ItemStack(gift.get())));
    }

    private boolean present;

    /** Brings what its owner is always asking for, before they ask. */
    private boolean guesses(ServerLevel level) {
        if (mind.grown < Mind.GUESSES || tiredness > 0 || noneFor > 0 || mind.guessedAt != 0 && level.getGameTime() - mind.guessedAt < 6000) return false;
        Hearing.Want want = Hearing.of(mind.mostWanted());
        if (want == null || want.skill() == null || want.skill() == Skill.LIGHT) return false;
        mind.guessedAt = level.getGameTime();
        think(Bubble.ITEM, want.picture(), 50);
        say(Voice.AHA);
        look(want.skill(), want.blocks(), want.picture(), false, 24);
        return true;
    }

    // ---- hide and seek ----

    private static final int HIDES_FOR = 1800;

    private void hides(ServerPlayer p) {
        begin(Doing.HIDE);
        feel(Mood.HAPPY, 30);
        say(Voice.GIGGLE);
        tell("hiding", called());
    }

    /** Out of sight and near by, giggling now and then. With nowhere to go it hides behind your back. */
    private void hide(ServerLevel level, ServerPlayer p) {
        if (ticks < 20) return;
        act(Act.HIDE);
        if (ticks == 20) spot = nook(level, p);
        Vec3 behind = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(-2)).add(0, 0.9, 0);
        going = spot != null ? spot : behind;
        speed = spot != null ? 0.6 : 0.7;
        looking = p.getEyePosition();
        if (spot != null && ticks < 100 && distanceToSqr(spot) > 1) return;
        if (ticks % 90 == 0) say(Voice.GIGGLE, 0.9f);
        Vec3 to = getBoundingBox().getCenter().subtract(p.getEyePosition());
        boolean seen = ticks > 70 && to.length() < 7 && p.getLookAngle().dot(to.normalize()) > 0.93 && p.hasLineOfSight(this);
        if (seen) {
            begin(Doing.ABOUT);
            act(Act.SPIN);
            feel(Mood.HAPPY, 80);
            think(Bubble.HEART, 50);
            say(Voice.HAPPY);
            burstOfLight(24);
            mind.easyFriendship(owner, owner, 3, level.getGameTime() / 24000);
            refresh();
            tell("found", called());
        } else if (ticks > HIDES_FOR || distanceToSqr(p) > 40 * 40) {
            // You gave up, so it won.
            begin(Doing.ABOUT);
            ghost = true;
            feel(Mood.HAPPY, 60);
            say(Voice.HELLO);
            think(Bubble.NOTE, 40);
        }
    }

    /** Somewhere low and close that its owner can't see from here. */
    private @Nullable Vec3 nook(ServerLevel level, ServerPlayer p) {
        for (int k = 0; k < 120; k++) {
            BlockPos at = p.blockPosition().offset(random.nextInt(21) - 10, random.nextInt(6) - 2, random.nextInt(21) - 10);
            double far = at.distSqr(p.blockPosition());
            if (far < 16 || far > 110 || !level.isLoaded(at) || !level.getBlockState(at).isAir() || level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty()) continue;
            Vec3 there = Vec3.atBottomCenterOf(at).add(0, 0.1, 0);
            if (blocked(level, p, there) && blocked(level, p, there.add(0, 0.5, 0))) return there;
        }
        return null;
    }

    private static boolean blocked(ServerLevel level, LivingEntity p, Vec3 at) {
        return level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    // ---- danger: its best use, and never a matter of mood ----

    private @Nullable Mob hunter(ServerLevel level, ServerPlayer p, double reach) {
        Mob best = null;
        // Something a long way off, or behind a wall, is no reason to drop everything yet. An archer is.
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(reach), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p && !hopeless.contains(m.getUUID())
                && (m.distanceToSqr(p) < 10 * 10 || m.hasLineOfSight(p) && (m.distanceToSqr(p) < 16 * 16 || m instanceof net.minecraft.world.entity.monster.RangedAttackMob))))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        return best;
    }

    private void danger(ServerLevel level, ServerPlayer p) {
        if (passing() || doing == Doing.BURST) return;
        long now = level.getGameTime();
        Mob near = hunter(level, p, SENSES);
        if (near != null && p.getHealth() <= 8 && now >= mind.flashAt && near.distanceToSqr(p) <= BURST_REACH * BURST_REACH) {
            burst(level, p);
            return;
        }
        if (near == null) {
            if ((doing == Doing.HUNTED || doing == Doing.FIGHT || doing == Doing.SKILL && running != null && running.fighting) && ++hunterSeen > 3) {
                if (running != null && running.fighting) running = null;
                begin(Doing.ABOUT);
                feel(Mood.HAPPY, 30);
                say(Voice.YES);
            }
            return;
        }
        hunterSeen = 0;
        subject = near;
        if (doing == Doing.HUNT && prey == near) {
            warn(p, near, now);
            return;
        }
        // Getting knocked out teaches it to keep its distance while its own health is low.
        double brave = 4 + 3 * Math.min(3, mind.knockouts);
        // It goes for whatever goes for them, and needn't be asked. Only once it is hurt, or has been told off for it, does it keep behind them.
        boolean wants = mind.liking[Skill.FIGHT.ordinal()] > -3 && getHealth() > brave || now < urgedUntil && getHealth() > 2;
        if (now < minding) {
            // Its owner has seen it too, and wants something else of it.
            warn(p, near, now);
            return;
        }
        if (recovering && doing == Doing.RECOVER && !wants) {
            // It shouts, and doesn't lose the way.
            warn(p, near, now);
            return;
        }
        if (wants && mind.fights.equals("never") && level.getGameTime() >= urgedUntil) wants = false;
        Learned way = wants ? mind.skill(mind.fights) : null;
        if (way != null && now >= clumsyUntil) {
            // Its own way of fighting.
            if (running == null || !running.fighting) {
                setAside();
                running = null;
                start(p, way, way.settings, true, true);
                say(Voice.CROSS);
                think(Bubble.BANG, 25);
                warnAt = 0;
            } else if (doing != Doing.SKILL) begin(Doing.SKILL);
            warn(p, near, now);
            return;
        }
        Doing next = wants ? Doing.FIGHT : Doing.HUNTED;
        if (doing != next) {
            struckLast = now;
            boolean fresh = doing != Doing.HUNTED && doing != Doing.FIGHT;
            setAside();
            begin(next);
            if (fresh) {
                thinking.happens("its owner was hunted by a " + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(near.getType()).getPath());
                if (next == Doing.FIGHT) say(Voice.CROSS);
                think(Bubble.BANG, 25);
                warnAt = 0;
            }
        }
        if (now - struckLast > 300) {
            // It can't get at it, or nothing it does hurts it, or it never comes. There are better things to do than wait for that.
            hopeless.add(near.getUUID());
            thinking.happens("it could do nothing about a " + Quarry.name(near) + " that was after its owner");
            begin(Doing.ABOUT);
        }
        warn(p, near, now);
    }

    /** What it has given up on for now, when it last got a blow in, and until when it minds its owner's wishes and not the danger. */
    private final Set<UUID> hopeless = new HashSet<>();
    private long struckLast, minding;

    private long warnAt;

    /** It shouts what is coming and from where, and doesn't stop shouting about a creeper. */
    private void warn(ServerPlayer p, Mob foe, long now) {
        double far = Math.sqrt(foe.distanceToSqr(p));
        boolean blast = foe instanceof net.minecraft.world.entity.monster.Creeper;
        // An archer is a danger from much further off.
        if (now < warnAt || far > (foe instanceof net.minecraft.world.entity.monster.RangedAttackMob ? SENSES : 16)) return;
        warnAt = now + (blast && far < 9 ? 10 : blast ? 30 : 100);
        Vec3 way = foe.position().subtract(p.position());
        float turn = Mth.wrapDegrees((float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90f - p.getYRot());
        String side = Math.abs(turn) < 45 ? "ahead" : Math.abs(turn) > 135 ? "behind" : turn > 0 ? "right" : "left";
        p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.danger." + side, called(), foe.getType().getDescription()).withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
        think(Bubble.BANG, blast ? 25 : 45);
        say(Voice.ALARM, blast ? 1.3f : 0.9f);
    }

    private void hunted(ServerLevel level, ServerPlayer p) {
        act(Act.GUARD);
        if (subject == null || !subject.isAlive()) return;
        // Close in, in view, and staring at the thing itself, wherever that is.
        // Behind its owner, out of reach of the thing, and staring at it over their shoulder.
        Vec3 off = p.position().subtract(subject.position()).multiply(1, 0, 1);
        going = clear(p, p.position().add((off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize()).scale(1.5)).add(0, 1.9, 0));
        looking = subject.getEyePosition();
        speed = 0.5;
        if (ticks % 90 == 60) say(Voice.SCARED, 0.4f);
    }

    private void fight(ServerLevel level) {
        act(Act.GUARD);
        if (!(subject instanceof Mob foe) || !foe.isAlive()) return;
        if (strikes(level, foe, 60) && !foe.isAlive()) did(Skill.FIGHT, Items.IRON_SWORD);
    }

    /** Circles them, darts in, strikes and is off again. True when it has just struck. */
    private boolean strikes(ServerLevel level, LivingEntity foe, int rest) {
        looking = foe.getEyePosition();
        Vec3 middle = foe.position().add(0, foe.getBbHeight() * 0.6, 0);
        speed = 0.6;
        if (hitIn > 0) {
            hitIn--;
            double a = tickCount * 0.11;
            going = middle.add(Math.cos(a) * 2.8, 1, Math.sin(a) * 2.8);
            return false;
        }
        going = middle;
        if (position().distanceToSqr(middle) >= 1.7 + foe.getBbWidth() * foe.getBbWidth() / 4) return false;
        if (foe.hurtServer(level, damageSources().mobAttack(this), 4f)) struckLast = level.getGameTime();
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.3, getZ(), 5, 0.1, 0.1, 0.1, 0.08);
        say(Voice.EFFORT);
        setDeltaMovement(position().subtract(foe.position()).normalize().scale(0.5).add(0, 0.2, 0));
        hitIn = rest;
        return true;
    }

    // ---- going for somebody it was asked to, or means to ----

    private @Nullable LivingEntity prey;
    private int fell;

    /** "Attack!": whoever is named, or whoever its owner looks at, or whatever is nearest that means harm. */
    private void asked(ServerLevel level, ServerPlayer p, List<String> line) {
        if (Quarry.owner(line)) {
            forget();
            begin(Doing.SPAR);
            hitIn = 0;
            say(Voice.GIGGLE);
            think(Bubble.BANG, 25);
            return;
        }
        LivingEntity who = Quarry.named(level, p, line);
        if (who == null) who = Quarry.pointedAt(level, p);
        if (who == null) who = hunter(level, p, SENSES);
        if (who == null) who = Quarry.monster(level, p);
        if (who == null) {
            think(Bubble.WHAT, 40);
            say(Voice.CURIOUS);
            tell("nobody", called());
        } else attacks(who, p);
    }

    /** Goes for them. False if they aren't to be hurt, and then it says so. */
    boolean attacks(LivingEntity who, ServerPlayer p) {
        if (!Quarry.fair(who, p)) {
            think(Bubble.NO, 40);
            act(Act.NO);
            say(Voice.NO);
            tell("wont_hurt", called(), who.getDisplayName());
            return false;
        }
        forget();
        urged();
        begin(Doing.HUNT);
        prey = who;
        hitIn = fell = 0;
        think(Bubble.BANG, 25);
        say(Voice.CROSS);
        feel(Mood.HUNTED, 40);
        tell("goes_for", called(), who.getDisplayName());
        return true;
    }

    /** The nearest one of a kind, by its name, or the owner for play. For its own thinking. */
    boolean attacks(String kind, ServerPlayer p) {
        if (!(level() instanceof ServerLevel level) || busy()) return false;
        asked(level, p, Hearing.split(kind.equals("owner") ? "attack me" : "attack " + kind.replace('_', ' ')));
        return doing == Doing.HUNT || doing == Doing.SPAR;
    }

    private void hunt(ServerLevel level, ServerPlayer p) {
        act(Act.GUARD);
        if (prey == null || prey.isRemoved() && fell == 0 || ticks > 1200 || prey.level() != level) {
            prey = null;
            begin(Doing.ABOUT);
            return;
        }
        if (!prey.isAlive()) {
            // Whatever it leaves is brought home.
            if (spot == null) spot = prey.position();
            going = spot.add(0, 0.5, 0);
            looking = spot;
            if (++fell < 24) return;
            for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(spot, 6, 6, 6), e -> e.isAlive() && e.tickCount < 40 && e.getOwner() == null)) {
                carry(List.of(e.getItem().copy()));
                e.discard();
            }
            prey = null;
            tiredness += 200;
            lastDid = Skill.FIGHT;
            askedFor = true;
            begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
            if (carrying.isEmpty()) {
                proud();
                did(Skill.FIGHT, Items.IRON_SWORD);
            }
            return;
        }
        if (getHealth() <= 4) {
            thinking.happens("it was hurt too badly by a " + Quarry.name(prey) + " and left off");
            prey = null;
            begin(Doing.ABOUT);
            think(Bubble.TEAR, 40);
            say(Voice.SCARED);
            tell("too_hurt", called());
            return;
        }
        if (distanceToSqr(prey) > 16 * 16) {
            going = prey.position().add(0, 2, 0);
            looking = going;
            speed = 0.75;
        } else if (strikes(level, prey, 30) && prey instanceof Mob m && m instanceof Enemy && m.getTarget() == null) m.setTarget(this);
    }

    /** Asked to go for its own owner, it does, for fun: three charges, and none that could do them harm. */
    private void spar(ServerLevel level, ServerPlayer p) {
        looking = p.getEyePosition();
        if (hitIn > 0) {
            hitIn--;
            going = by(p, 4.5, 2.2);
            speed = 0.45;
            return;
        }
        if (jobWork >= 3 || ticks > 400) {
            begin(Doing.ABOUT);
            act(Act.SPIN);
            feel(Mood.HAPPY, 60);
            think(Bubble.HEART, 40);
            say(Voice.HAPPY);
            return;
        }
        going = p.position().add(0, 1.1, 0);
        speed = 0.8;
        if (position().distanceToSqr(going) > 1.7) return;
        jobWork++;
        hitIn = 24;
        if (p.getHealth() > 6) p.hurtServer(level, damageSources().mobAttack(this), 1f);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.3, getZ(), 8, 0.2, 0.2, 0.2, 0.1);
        say(jobWork == 3 ? Voice.GIGGLE : Voice.EFFORT);
        setDeltaMovement(position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.6).add(0, 0.25, 0));
    }

    // ---- a long way off ----

    /** Off by itself for a look round, this way and this far, and back in its own time. */
    void travels(Vec3 way, double far) {
        if (busy()) return;
        forget();
        begin(Doing.TRIP);
        spot = position().add(way.normalize().scale(Math.clamp(far, 8, 110)));
        think(Bubble.BANG, 30);
        say(Voice.HELLO);
        tell("off", called());
    }

    private void trip(ServerLevel level, ServerPlayer p) {
        if (spot == null) {
            begin(Doing.ABOUT);
            return;
        }
        // As far as there is any world, and over whatever is in the way.
        Vec3 left = spot.subtract(position());
        Vec3 next = position().add(left.length() < 12 ? left : left.normalize().scale(12));
        boolean there = left.length() < 2 || jobWork == 0 && ticks > 60 && !level.isPositionEntityTicking(BlockPos.containing(next)) || distanceToSqr(p) > 125 * 125;
        if (jobWork == 0 && !there && ticks < 600) {
            boolean wall = blocked(level, this, next);
            going = wall ? position().add(left.normalize().scale(1.5)).add(0, 4, 0) : next;
            if (wall && spot.y < getY() + 3) spot = spot.add(0, 0.25, 0);
            looking = next;
            speed = 0.7;
            return;
        }
        if (jobWork++ == 0) {
            spot = position();
            say(Voice.AHA);
            burstOfLight(12);
        }
        going = spot.add(0, Math.sin(ticks * 0.08) * 0.3, 0);
        double a = jobWork * 0.035;
        looking = spot.add(Math.cos(a) * 8, -2, Math.sin(a) * 8);
        speed = 0.2;
        if (jobWork == 60) say(Voice.HUM, 0.6f);
        if (jobWork < 160) return;
        thinking.happens("it flew off for a look round and came back");
        begin(Doing.ABOUT);
    }

    // ---- putting away what nobody asked it for ----

    /** A chest near by that has some of this in it already. */
    private @Nullable BlockPos shelf(ServerLevel level, ServerPlayer p) {
        if (carrying.isEmpty()) return null;
        BlockPos best = null;
        int r = 2;
        for (int cx = -r; cx <= r; cx++) for (int cz = -r; cz <= r; cz++) {
            var chunk = level.getChunkSource().getChunkNow((p.getBlockX() >> 4) + cx, (p.getBlockZ() >> 4) + cz);
            if (chunk == null) continue;
            for (BlockPos at : chunk.getBlockEntities().keySet()) {
                if (at.distSqr(p.blockPosition()) > 28 * 28 || best != null && at.distSqr(blockPosition()) >= best.distSqr(blockPosition())) continue;
                if (holds(level, at, p) != null) best = at.immutable();
            }
        }
        return best;
    }

    /** The chest there, if it may be opened and has some of what it carries in it and room for more. */
    private net.minecraft.world.@Nullable Container holds(ServerLevel level, BlockPos at, ServerPlayer p) {
        var c = Skilled.container(level, at);
        if (c == null || !Work.allowed(level, at, p) || level.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.BaseContainerBlockEntity b && !b.canOpen(p)) return null;
        ItemStack mine = carrying.getFirst();
        boolean same = false, room = false;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            same |= s.is(mine.getItem());
            room |= s.isEmpty() || ItemStack.isSameItemSameComponents(s, mine) && s.getCount() < s.getMaxStackSize();
        }
        return same && room ? c : null;
    }

    private void store(ServerLevel level, ServerPlayer p) {
        BlockPos at = spot == null ? null : BlockPos.containing(spot);
        var c = at == null || carrying.isEmpty() || ticks > 300 ? null : holds(level, at, p);
        if (c == null) {
            begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
            return;
        }
        going = spot.add(0, 1.1, 0);
        looking = spot;
        speed = 0.45;
        if (jobWork == 0 && distanceToSqr(going) > 1.2) return;
        if (jobWork++ == 0) level.playSound(null, at, net.minecraft.sounds.SoundEvents.CHEST_OPEN, SoundSource.NEUTRAL, 0.4f, 1.3f);
        act(Act.LEAN);
        if (jobWork < 14) return;
        Component what = carrying.getFirst().getHoverName();
        Item first = carrying.getFirst().getItem();
        for (int i = 0; i < carrying.size(); i++) carrying.set(i, net.minecraft.world.level.block.entity.HopperBlockEntity.addItem(null, c, carrying.get(i), null));
        c.setChanged();
        carrying.removeIf(ItemStack::isEmpty);
        entityData.set(CARRIED, carrying.isEmpty() ? ItemStack.EMPTY : carrying.getFirst().copyWithCount(1));
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.CHEST_CLOSE, SoundSource.NEUTRAL, 0.4f, 1.3f);
        Skill s = lastDid;
        begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
        proud();
        tell("stored", called(), what);
        if (s != null && carrying.isEmpty()) did(s, first);
        thinking.soon(200);
    }

    boolean blinds(Mob m) {
        return level().getGameTime() < blindUntil && blinded.contains(m.getUUID());
    }

    /** All its light at once. Everything near that hunts its owner loses them; then it is spent. */
    private void burst(ServerLevel level, ServerPlayer p) {
        stopJob();
        begin(Doing.BURST);
        act(Act.BURST);
        long now = level.getGameTime();
        mind.flashAt = now + BURST_COOLDOWN;
        blinded.clear();
        blindUntil = now + BURST_LASTS;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(BURST_REACH), m -> m instanceof Enemy && !boss(m))) {
            blinded.add(m.getUUID());
            if (m.getTarget() == p) m.setTarget(null);
            m.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET);
            if (m instanceof NeutralMob n) n.stopBeingAngry();
            if (m instanceof net.minecraft.world.entity.monster.warden.Warden w) w.clearAnger(p);
            m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, BURST_LASTS, 2), this);
        }
        Vec3 c = position().add(0, 0.3, 0);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 120, 0.1, 0.1, 0.1, 0.45);
        level.sendParticles(new DustParticleOptions(mind.nature.colour, 2.5f), c.x, c.y, c.z, 80, 2, 1, 2, 0.1);
        say(Voice.BURST, 1.4f);
        mind.remember(Mind.Kind.SAVED_YOU, Items.TOTEM_OF_UNDYING);
        mind.befriend(owner, owner, 3);
        // Time to get away.
        tell("burst", called(), BURST_COOLDOWN / 1200);
        p.heal(4);
        p.addEffect(new MobEffectInstance(MobEffects.SPEED, BURST_LASTS, 0), this);
        if (mind.grown >= Mind.HEALS) {
            p.heal(6);
            level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.5, 0.6, 0.5, 0);
        }
        refresh();
    }

    private static boolean boss(Mob m) {
        return m.is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES) || m instanceof darktorch.endgame.Abaddon || m instanceof darktorch.endgame.WatchingEye;
    }

    private void spent(ServerPlayer p) {
        if (ticks < 20) return;
        act(Act.NONE);
        // Close by, out of the way of your sword.
        going = by(p, 1.3, 2);
        speed = 0.5;
        if (ticks == 40) say(Voice.SLEEPY);
        feel(Mood.SLEEPY, 5);
        if (ticks > 200) {
            begin(Doing.ABOUT);
            tiredness = Math.max(tiredness, 1200);
        }
    }

    // ---- being cross ----

    private void sulk(ServerPlayer p) {
        going = by(p, 5, 0.35);
        Vec3 away = position().subtract(p.position()).multiply(1, 0, 1);
        looking = getEyePosition().add(away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize().scale(4));
        act(Act.TURNED);
        if (ticks % 160 == 10) {
            think(Bubble.ANGER, 40);
            say(Voice.CROSS, 0.5f);
        }
        // It always comes round in the end; being sorry only makes it sooner.
        if (tickCount % 600 == 0) {
            mind.befriend(owner, owner, mind.nature == Nature.KIND ? 3 : mind.nature == Nature.FIERCE ? 0 : 1);
            if (mind.nature == Nature.FIERCE && ticks > 2400) mind.befriend(owner, owner, 2);
        }
        if (mind.friendship(owner, owner) >= Mind.FORGIVES_AT) {
            mind.sulking = false;
            refresh();
            begin(Doing.ABOUT);
            feel(Mood.HAPPY, 60);
            think(Bubble.HEART, 40);
            say(Voice.HAPPY);
        }
    }

    private void offended() {
        if (mind.friendship(owner, owner) < Mind.SULKS_BELOW && !mind.sulking) {
            mind.sulking = true;
            stopJob();
            running = null;
            thinking.happens("it fell out with its owner");
            begin(Doing.SULK);
        }
    }

    // ---- learning ----

    private boolean busy() {
        return switch (doing) {
            case ARRIVE, LEAVE, HATCH, HUNTED, FIGHT, BURST, SULK, FADE, PAUSE -> true;
            default -> false;
        };
    }

    /** Coming or going, with no attention to spare for anything. */
    private boolean passing() {
        return switch (doing) {
            case ARRIVE, LEAVE, HATCH, FADE -> true;
            default -> false;
        };
    }

    boolean placing() {
        return placing;
    }

    /** Where its owner last cut a log, and when. */
    private @Nullable BlockPos cutAt;
    private long cutWhen;
    private @Nullable Skill wondering;
    private Item wonderingAt = Items.AIR;

    /** Its owner just did something it was born with no idea of. It may work out how to help with that too. */
    void notices(String doing, Item with, Vec3 where) {
        if (!passing() && with != Items.AIR && where.distanceToSqr(position()) <= WATCHES_FROM * WATCHES_FROM) thinking.sees(doing + Abilities.name(with));
    }

    /** Its owner just did something. Once is enough to give it the idea; after that it may well come and help. */
    void saw(Skill s, Item with, Vec3 where) {
        if (passing() || mind.sulking || where.distanceToSqr(position()) > WATCHES_FROM * WATCHES_FROM) return;
        if (s == Skill.CHOP) {
            cutAt = BlockPos.containing(where);
            cutWhen = level().getGameTime();
        }
        thinking.sees(switch (s) { case CHOP -> "cutting "; case DIG, GATHER -> "digging "; case HARVEST -> "harvesting "; case LIGHT -> "putting up "; case FISH -> "fishing up "; default -> "fighting with "; } + Abilities.name(with));
        boolean free = !busy() && doing != Doing.JOB && doing != Doing.DELIVER && doing != Doing.WATCH && doing != Doing.SKILL && search == null;
        if (!mind.knows(s)) {
            // With its hands full it will wonder about it another time.
            if (!free) return;
            begin(Doing.WATCH);
            spot = where;
            wondering = s;
            wonderingAt = with;
            feel(Mood.SURPRISED, 20);
            think(Bubble.WHAT, 40);
            say(Voice.CURIOUS);
            return;
        }
        if (thinking.leads()) {
            // Whether to join in is for it to think about.
            thinking.soon(100);
            return;
        }
        // More often than not it wants to do it too, beside you.
        if (free && tiredness < 1200 && s != Skill.FIGHT && s != Skill.FETCH && s != Skill.LIGHT && s != Skill.GATHER
                && random.nextFloat() < 0.5f + 0.15f * mind.liking[s.ordinal()] && level().getGameTime() > lastDidAt + 100) join(s, with);
    }

    private void join(Skill s, Item with) {
        net.minecraft.world.level.block.Block kind = net.minecraft.world.level.block.Block.byItem(with);
        java.util.function.Predicate<BlockState> wanted = switch (s) {
            case CHOP -> x -> x.is(BlockTags.LOGS);
            // Unasked, it only takes ore that a better pick would get no more from by much. The rest it points at.
            case DIG -> Work::common;
            case FISH -> Work::water;
            default -> x -> x.is(kind) && Work.ripe(x);
        };
        look(s, wanted, with, false, 16);
    }

    /** It has worked something out by itself, and is very pleased about it. */
    private void gotIt(Skill s, Item with) {
        mind.watched[s.ordinal()] = 1;
        feel(Mood.HAPPY, 40);
        act(Act.SPIN);
        think(Bubble.ITEM, s == Skill.FIGHT || s == Skill.FETCH || with == Items.AIR ? s.icon : with, 60);
        say(Voice.AHA, 0.9f);
        burstOfLight(20);
        if (s != Skill.FIGHT) mind.remember(Mind.Kind.FIRST, with == Items.AIR ? s.icon : with);
        mind.befriend(owner, owner, 2);
        refresh();
        tell("worked_out." + s.name().toLowerCase(java.util.Locale.ROOT), called());
    }

    private void watch(ServerPlayer p) {
        if (spot == null) {
            begin(Doing.ABOUT);
            return;
        }
        Vec3 side = p.getEyePosition().subtract(spot);
        Vec3 across = new Vec3(-side.z, 0, side.x);
        if (across.lengthSqr() < 0.01) across = new Vec3(1, 0, 0);
        going = spot.add(across.normalize().scale(1.5)).add(side.normalize().scale(0.1)).add(0, 0.2, 0);
        looking = spot;
        act(Act.LEAN);
        if (ticks == 24) think(Bubble.ITEM_WHAT, wonderingAt, 30);
        if (ticks < 50) return;
        Skill s = wondering;
        wondering = null;
        begin(Doing.ABOUT);
        if (s == null) return;
        gotIt(s, wonderingAt);
        // And it wants to try, right away.
        if (s == Skill.CHOP || s == Skill.DIG || s == Skill.HARVEST || s == Skill.FISH) join(s, wonderingAt);
    }

    /** Nobody ever showed it this, so it goes round the thing, bumps into it, and then it has it. True until then. */
    private boolean puzzling(ServerLevel level, Vec3 centre) {
        if (puzzled == 0 && mind.knows(jobSkill) || puzzled > 82) return false;
        puzzled++;
        ticks = 1;
        looking = centre;
        if (puzzled > 64) return true;
        double turn = 0.35 * Math.sin(puzzled * 0.12);
        Vec3 off = position().subtract(centre).multiply(1, 0, 1);
        if (off.lengthSqr() < 0.01) off = new Vec3(0, 0, 1);
        off = off.normalize().yRot((float) turn);
        boolean lunge = puzzled >= 40 && puzzled < 46;
        going = centre.add(off.scale(lunge ? 0.7 : 1.4)).add(0, -0.1 + 0.25 * Math.sin(puzzled * 0.16), 0);
        speed = lunge ? 0.7 : 0.2;
        act(Act.LEAN);
        if (puzzled == 1) {
            think(Bubble.WHAT, 36);
            feel(Mood.SURPRISED, 14);
            say(Voice.CURIOUS);
        }
        if (puzzled == 46) {
            feel(Mood.ASLEEP, 10);
            think(Bubble.NONE, 0);
            say(Voice.HURT, 0.5f);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.7, getZ(), 10, 0.2, 0.05, 0.2, 0.1);
            setDeltaMovement(off.scale(0.3).add(0, 0.12, 0));
        }
        if (puzzled == 64) gotIt(jobSkill, jobPicture);
        return true;
    }

    private int puzzled;

    // ---- jobs ----

    private void look(Skill s, java.util.function.Predicate<BlockState> wanted, Item picture, boolean asked, int reach) {
        if (asked) fancies.clear();
        ServerPlayer p = owner();
        BlockPos begun = cutAt != null && level().getGameTime() - cutWhen < 2400 ? cutAt : null;
        search = new Work.Search(s, wanted, !asked || p == null || p.level() != level() ? blockPosition() : p.blockPosition(), reach, begun, asked);
        jobPicture = picture;
        askedFor = asked;
    }

    private int most(Skill s) {
        int stage = mind.stage(s);
        int n = switch (s) {
            case CHOP -> 4 + 2 * stage;
            case DIG -> 2 + stage;
            case HARVEST -> 5 + 3 * stage;
            case GATHER -> 6 + 5 * stage;
            case FISH -> 1 + stage;
            default -> 1;
        };
        return mind.nature == Nature.STUBBORN ? n * 2 : n;
    }

    private void searching(ServerLevel level, ServerPlayer p) {
        if (search == null || !search.step(level, askedFor && owed > 0 ? Math.min(owed, most(search.skill)) : most(search.skill), p)) return;
        Work.Search done = search;
        search = null;
        if (done.found.isEmpty()) {
            if (!askedFor && carrying.isEmpty() && fancy()) return;
            noneFor = askedFor ? 600 : 200;
            if (!carrying.isEmpty()) {
                // Some, but not all of it.
                tell("no_more", called());
                owed = 0;
                begin(Doing.DELIVER);
                return;
            }
            thinking.happens("it looked for " + Abilities.name(jobPicture) + " and found none it could take" + (done.barred ? ", because of whose land it was on" : ""));
            if (askedFor && done.barred) {
                barred();
                tell("barred", called(), new ItemStack(jobPicture).getHoverName());
            }
            else if (askedFor) {
                // No torch goes where it's already light, and that's no sorrow to it. Anything else it looked for and couldn't find.
                boolean light = done.skill == Skill.LIGHT;
                feel(light ? Mood.CALM : Mood.SAD, 50);
                think(light ? Bubble.ITEM_NO : Bubble.ITEM_WHAT, jobPicture, 60);
                say(light ? Voice.CURIOUS : Voice.SAD);
                if (!light) tell("none", called(), new ItemStack(jobPicture).getHoverName());
            }
            return;
        }
        BlockPos first = done.found.getFirst();
        if (jobPicture == Items.AIR || done.skill != Skill.LIGHT && done.skill != Skill.FISH) jobPicture = done.skill == Skill.HARVEST ? Hearing.grown(level.getBlockState(first).getBlock()) : level.getBlockState(first).getBlock().asItem();
        begin(Doing.JOB);
        busyAt = level.getGameTime();
        job = done.found;
        jobSkill = done.skill;
        jobAt = 0;
        jobWork = 0;
        puzzled = 0;
        say(Voice.YES);
    }

    private void barred() {
        feel(Mood.SAD, 40);
        think(Bubble.BARRED, 60);
        say(Voice.NO);
        act(Act.NO);
    }

    /** It was told something else, so whatever it was still going to do is off. */
    private void forget() {
        stopJob();
        running = null;
        orders.clear();
        owed = 0;
    }

    /** Something came up. What it was asked for goes back to the front of the list, for when it's over. */
    private void setAside() {
        boolean at = doing == Doing.JOB || search != null;
        if (at && askedFor && owedWant != null && (owed > 0 || carrying.isEmpty())) orders.addFirst(new Hearing.Heard(Set.of(), owedWant, owed, List.of(), true, false));
        stopJob();
    }

    private void stopJob() {
        if (jobSkill != null && jobAt < job.size() && level() instanceof ServerLevel l) l.destroyBlockProgress(getId(), job.get(jobAt), -1);
        search = null;
        job = List.of();
        jobSkill = null;
        chasing = null;
    }

    private void work(ServerLevel level, ServerPlayer p) {
        if (jobSkill == null || jobAt >= job.size() || distanceToSqr(p) > FARTHEST * FARTHEST) {
            finished();
            return;
        }
        BlockPos at = job.get(jobAt);
        Vec3 centre = Vec3.atCenterOf(at);
        looking = centre;
        // It works from whichever side is open, a little off the block, dipping at it with each knock.
        Vec3 off = position().subtract(centre);
        if (off.lengthSqr() < 0.01) off = new Vec3(0, 0, 1);
        double dip = jobWork > 0 ? 0.18 * Math.abs(Math.sin(jobWork * 0.45)) : 0;
        going = centre.add(off.normalize().scale(1.05 - dip)).add(0, -0.3, 0);
        if (jobWork == 0 && distanceToSqr(centre) > 2.4 && ticks < 160) {
            if (ticks > 60) ghost = true;
            return;
        }
        if (puzzling(level, centre)) return;
        if (jobSkill == Skill.FISH) {
            fishing(level, at, centre);
            return;
        }
        BlockState state = level.getBlockState(at);
        boolean light = jobSkill == Skill.LIGHT;
        if (!light && state.isAir()) {
            next();
            return;
        }
        act(Act.WORK);
        int stage = mind.stage(jobSkill);
        int needs = light ? 12 : jobSkill == Skill.HARVEST ? 16 - 4 * stage : jobSkill == Skill.GATHER ? 28 - 6 * stage : 38 - 8 * stage;
        jobWork++;
        if (!light) level.destroyBlockProgress(getId(), at, jobWork * 9 / needs);
        if (jobWork % 9 == 4 && !light) {
            level.playSound(null, at, state.getSoundType(level, at, this).getHitSound(), SoundSource.NEUTRAL, 0.35f, 1.4f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), centre.x, centre.y, centre.z, 3, 0.3, 0.3, 0.3, 0);
        }
        // Early on it bumps its head once a job, and sees stars.
        if (stage == 0 && jobAt == 0 && jobWork == needs - 6) {
            feel(Mood.SURPRISED, 26);
            say(Voice.EFFORT, 0.6f);
            level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.7, getZ(), 6, 0.15, 0.05, 0.15, 0.05);
        }
        if (jobWork < needs) return;
        level.destroyBlockProgress(getId(), at, -1);
        if (light) {
            placing = true;
            boolean lit = Work.light(level, at, p);
            placing = false;
            if (!lit) stopJob();
        } else {
            List<ItemStack> got = Work.take(level, at, p, this);
            if (got == null) {
                stopJob();
                barred();
                finished();
                return;
            }
            carry(got);
            if (jobSkill == Skill.CHOP) {
                // A tree it has started on is its own to finish.
                cutAt = at;
                cutWhen = level.getGameTime();
            }
            if (random.nextInt(3) == 0) say(Voice.EFFORT, 0.5f);
        }
        next();
    }

    /** Hangs over the water, staring; then in it goes, and up again with something. */
    private void fishing(ServerLevel level, BlockPos at, Vec3 centre) {
        if (!Work.water(level.getBlockState(at))) {
            next();
            return;
        }
        int waits = 70 - 20 * mind.stage(Skill.FISH);
        jobWork++;
        boolean under = jobWork > waits && jobWork < waits + 26;
        going = centre.add(0, under ? -0.9 : 1.1 + 0.05 * Math.sin(jobWork * 0.3), 0);
        speed = under ? 0.6 : 0.34;
        looking = under ? centre.add(0, -3, 0) : centre;
        act(under ? Act.WORK : Act.LEAN);
        if (jobWork == waits) say(Voice.AHA, 0.5f);
        if (jobWork == waits + 5 || jobWork == waits + 27) {
            level.playSound(null, at, net.minecraft.sounds.SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL, 0.35f, 1.5f);
            level.sendParticles(ParticleTypes.SPLASH, centre.x, centre.y + 0.5, centre.z, 24, 0.25, 0.05, 0.25, 0.1);
        }
        if (under && jobWork % 3 == 0) level.sendParticles(ParticleTypes.BUBBLE, getX(), getY() + 0.3, getZ(), 4, 0.2, 0.2, 0.2, 0.02);
        if (jobWork < waits + 40) return;
        carry(Work.fish(level, at, this));
        level.sendParticles(ParticleTypes.FALLING_WATER, getX(), getY() + 0.2, getZ(), 10, 0.25, 0.1, 0.25, 0);
        next();
    }

    private void next() {
        jobAt++;
        jobWork = 0;
        ticks = 0;
        if (jobAt >= job.size()) finished();
    }

    private void finished() {
        Skill s = jobSkill;
        boolean lit = s == Skill.LIGHT && jobAt >= job.size() && !job.isEmpty(), whole = !job.isEmpty() && jobAt >= job.size();
        stopJob();
        tiredness += 500;
        if (askedFor && owed > 0 && whole && !carrying.isEmpty() && owedWant != null) {
            // Not enough yet: on to the next.
            lastDid = s;
            begin(Doing.ABOUT);
            look(owedWant.skill(), owedWant.blocks(), owedWant.picture(), true, 32);
            return;
        }
        if (!carrying.isEmpty()) {
            BlockPos shelf = askedFor || !(level() instanceof ServerLevel l) || owner() == null ? null : shelf(l, owner());
            begin(shelf == null ? Doing.DELIVER : Doing.STORE);
            if (shelf != null) spot = Vec3.atCenterOf(shelf);
            lastDid = s;
        } else {
            begin(Doing.ABOUT);
            if (lit) {
                proud();
                did(Skill.LIGHT, Items.TORCH);
                if (!askedFor) tell("lit", called());
            }
        }
    }

    private void carry(List<ItemStack> got) {
        if (askedFor && owed > 0 && !got.isEmpty()) owed = Math.max(0, owed - got.getFirst().getCount());
        for (ItemStack g : got) {
            for (ItemStack c : carrying) {
                if (g.isEmpty() || !ItemStack.isSameItemSameComponents(g, c)) continue;
                int n = Math.min(g.getCount(), c.getMaxStackSize() - c.getCount());
                c.grow(n);
                g.shrink(n);
            }
            if (!g.isEmpty()) carrying.add(g);
        }
        entityData.set(CARRIED, carrying.isEmpty() ? ItemStack.EMPTY : carrying.getFirst().copyWithCount(1));
    }

    void toss(ServerLevel level, ServerPlayer p, ItemStack s) {
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1).scale(0.09);
        // Tossed over from half way, so that none of it falls short.
        Vec3 from = distanceToSqr(p) < 20 ? position().lerp(p.position().add(0, 0.8, 0), 0.5) : position();
        ItemEntity e = new ItemEntity(level, from.x, from.y + 0.1, from.z, s, to.x, 0.1, to.z);
        e.setPickUpDelay(8);
        level.addFreshEntity(e);
        handed.add(e);
        handedAt = tickCount;
    }

    private final List<ItemEntity> handed = new java.util.ArrayList<>();
    private int handedAt;

    /** What rolled away or fell short still gets to you. */
    private void sweepUp(ServerPlayer p) {
        if (handed.isEmpty() || tickCount - handedAt < 40) return;
        for (ItemEntity e : handed) if (e.isAlive() && e.distanceToSqr(p) < 256) {
            e.snapTo(p.getX(), p.getY() + 0.2, p.getZ());
            e.setDeltaMovement(Vec3.ZERO);
        }
        handed.clear();
    }

    private Map<Integer, ItemStack> places = Map.of();

    /** Your own things go back where you had them. */
    private void putBack(ServerPlayer p, ItemStack s) {
        places.forEach((slot, was) -> {
            if (!s.isEmpty() && p.getInventory().getItem(slot).isEmpty() && ItemStack.isSameItemSameComponents(s, was)) p.getInventory().setItem(slot, s.split(was.getCount()));
        });
    }

    private void deliver(ServerLevel level, ServerPlayer p) {
        going = by(p, 2.3, 1.15);
        looking = p.getEyePosition();
        speed = Math.max(0.45, Math.min(1.1, distanceTo(p) * 0.03));
        if (distanceToSqr(going) > 1.2 && (ticks < 100 || distanceToSqr(p) > 16 && ticks < 300)) return;
        Item what = carrying.isEmpty() ? Items.AIR : carrying.getFirst().getItem();
        // Its first few times it holds on a moment too long, to be sure you are looking.
        for (ItemStack s : carrying) {
            // Your own things go straight back where they came from.
            if (things) putBack(p, s);
            if (things && (s.isEmpty() || p.getInventory().add(s) && s.isEmpty())) continue;
            toss(level, p, s);
        }
        carrying.clear();
        entityData.set(CARRIED, ItemStack.EMPTY);
        Skill s = lastDid == null ? Skill.FETCH : lastDid;
        begin(Doing.ABOUT);
        proud();
        if (things) {
            things = false;
            think(Bubble.HEART, 50);
            tell("things", called());
            mind.befriend(owner, owner, 2);
            refresh();
        } else if (present) {
            think(Bubble.HEART, 50);
            tell("present", called(), new ItemStack(what).getHoverName());
        } else if (ofItsOwn) {
            speak(what);
        } else if (what != Items.AIR) {
            did(s, what);
            if (askedFor) {
                mind.remember(Mind.Kind.FETCHED, what);
                speak(what);
            }
        }
        askedFor = present = ofItsOwn = false;
        thinking.soon(200);
    }

    /** Look what I did. */
    private void proud() {
        feel(Mood.HAPPY, 50);
        say(Voice.HAPPY);
        burstOfLight(10);
        if (mind.nature == Nature.SHOWOFF || random.nextInt(3) == 0 || lastDid != null && mind.stage(lastDid) == 2) act(Act.SPIN);
        if (mind.nature == Nature.KIND) think(Bubble.HEART, 40);
    }

    private void did(Skill s, Item with) {
        mind.jobs[s.ordinal()]++;
        lastDid = s;
        lastDidAt = level().getGameTime();
        // Doing things together is most of how it comes to love you.
        int n = mind.jobs[s.ordinal()];
        if ((n == Skill.ABLE || n == Skill.OWN_STYLE) && s != Skill.FETCH) tell(n == Skill.ABLE ? "able" : "own_style", called(), Component.translatable(s.key()));
        if (mind.jobs[s.ordinal()] % 2 == 1) mind.befriend(owner, owner, 1);
        thinking.happens("it did this: " + s.name().toLowerCase(java.util.Locale.ROOT) + ", " + Abilities.name(with));
        refresh();
    }

    // ---- fetch ----

    void thrown(ItemEntity item) {
        if (busy() || doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER || distanceToSqr(item) > WATCHES_FROM * WATCHES_FROM) return;
        if (mind.sulking || tiredness > 1200 || mind.liking[Skill.FETCH.ordinal()] <= -3) return;
        begin(Doing.CHASE);
        chasing = item;
        askedFor = false;
        if (mind.knows(Skill.FETCH)) say(Voice.GIGGLE);
        else {
            think(Bubble.WHAT, 24);
            say(Voice.CURIOUS);
        }
    }

    private void chase(ServerLevel level, ServerPlayer p) {
        if (chasing == null || !chasing.isAlive() || chasing.distanceToSqr(p) > 40 * 40 || ticks > 300) {
            chasing = null;
            begin(Doing.ABOUT);
            return;
        }
        looking = chasing.position();
        // Let it land first, or it is only being handed things.
        if (ticks < 14) return;
        if (ticks == 14 && chasing.distanceToSqr(p) < 3) {
            chasing = null;
            begin(Doing.ABOUT);
            return;
        }
        if (!mind.knows(Skill.FETCH)) {
            // Thrown? Why would anybody throw it? Oh!
            if (ticks < 34) return;
            gotIt(Skill.FETCH, chasing.getItem().getItem());
        }
        going = chasing.position().add(0, 0.1, 0);
        speed = 0.55;
        if (distanceToSqr(chasing) < 1.2 && !chasing.hasPickUpDelay()) {
            carry(List.of(chasing.getItem().copy()));
            chasing.discard();
            chasing = null;
            say(Voice.YES);
            tiredness += 200;
            lastDid = Skill.FETCH;
            begin(Doing.DELIVER);
        }
    }

    // ---- hearing ----

    /** True if the line starts with its name, or with "little one" while it has none. */
    boolean calledIn(List<String> line) {
        List<String> name = Hearing.split(mind.name.isEmpty() ? "little one" : mind.name);
        return !name.isEmpty() && line.size() >= name.size() && line.subList(0, name.size()).equals(name);
    }

    /** Lines of chat it has caught and not yet taken in, with the tick each will sink in. */
    private final java.util.ArrayDeque<java.util.Map.Entry<Integer, Runnable>> sinkingIn = new java.util.ArrayDeque<>();

    void hearSoon(ServerPlayer who, List<String> line, boolean named, String raw) {
        sinkingIn.add(Map.entry(tickCount + 4, () -> {
            if (!who.hasDisconnected()) heard(who, line, named, raw);
        }));
    }

    void heard(ServerPlayer who, List<String> line, boolean named, String raw) {
        if (passing()) return;
        Hearing.Heard h = Hearing.hear(named ? line.subList(Math.min(line.size(), Hearing.split(mind.name.isEmpty() ? "little one" : mind.name).size()), line.size()) : line);
        if (isOwner(who) && named(who, raw)) return;
        if (h.words().contains(Hearing.Word.SKILLS) && (named || isOwner(who))) {
            skills(who);
            return;
        }
        if (h.words().contains(Hearing.Word.ATTACK) && isOwner(who) && who.isInWater() && h.want() == null) {
            // "Help!", from somebody in the water, isn't about fighting.
            liftFor = 120;
            think(Bubble.BANG, 25);
            say(Voice.EFFORT, 1f);
            return;
        }
        if (h.words().contains(Hearing.Word.ATTACK) && isOwner(who) && !mind.sulking && h.want() == null && doing != Doing.BURST) {
            if (Quarry.asked(line) && level() instanceof ServerLevel l) {
                asked(l, (ServerPlayer) who, line);
                return;
            }
            // Whatever it thinks of its chances, it goes.
            urgedUntil = level().getGameTime() + 300;
            think(Bubble.BANG, 25);
            say(Voice.CROSS);
            feel(Mood.HUNTED, 30);
            if (level() instanceof ServerLevel l && hunter(l, (ServerPlayer) who, SENSES) == null) tell("safe", called());
            return;
        }
        if (doing == Doing.HUNTED || doing == Doing.FIGHT || doing == Doing.BURST) {
            boolean wanted = isOwner(who) && doing != Doing.BURST && (h.asked() || named || !java.util.Collections.disjoint(h.words(), Set.of(Hearing.Word.COME, Hearing.Word.STOP, Hearing.Word.STAY, Hearing.Word.GO)));
            if (!wanted) {
                if (named) think(Bubble.BANG, 25);
                return;
            }
            // They know what's about, and they still want something.
            minding = level().getGameTime() + 600;
            begin(Doing.ABOUT);
        }
        // Said to its face counts as said to it, for the puzzled look it gets.
        boolean toIt = named || isOwner(who) && h.asked() || isOwner(who) && distanceToSqr(who) < 36 && who.getLookAngle().dot(getEyePosition().subtract(who.getEyePosition()).normalize()) > 0.7;
        Runnable plainly = () -> understood(who, h, toIt);
        if (!isOwner(who)) {
            // What others say never goes further than here, only how it was meant.
            if (thinking.leads()) thinking.happens("another player " + (h.words().contains(Hearing.Word.BAD) ? "was unkind to it" : h.words().contains(Hearing.Word.GOOD) ? "was kind to it" : h.words().contains(Hearing.Word.COME) || h.words().contains(Hearing.Word.PLAY) ? "wanted to play with it" : "was talking"));
            plainly.run();
        } else if (!thinking.leads() || mind.sulking && !h.words().contains(Hearing.Word.SORRY)) plainly.run();
        else if (java.util.Collections.disjoint(h.words(), AT_ONCE) || h.want() != null) thinking.hears(raw, plainly);
        else {
            // Some things need no thinking about. It still takes them in.
            plainly.run();
            thinking.happens("its owner said: " + (raw.length() > 100 ? raw.substring(0, 100) : raw));
            thinking.soon(200);
        }
    }

    /** What it does something about there and then, and thinks about afterwards. */
    private static final Set<Hearing.Word> AT_ONCE = Set.of(Hearing.Word.STOP, Hearing.Word.COME, Hearing.Word.STAY, Hearing.Word.SORRY, Hearing.Word.BAD, Hearing.Word.GOOD, Hearing.Word.THINGS, Hearing.Word.HELLO, Hearing.Word.FEEL);

    private static final java.util.regex.Pattern NAMING = java.util.regex.Pattern.compile("(?i)\\b(?:your name is|your name's|i(?:'ll| will)? (?:call|name) you|you are called|you're called)\\s+([\\p{L}\\p{N}'-]{1,16})");

    /** "Your name is Pip", and asking it what its name is. */
    private boolean named(ServerPlayer who, String raw) {
        var m = NAMING.matcher(raw);
        if (m.find()) {
            setCustomName(Component.literal(m.group(1)));
            return true;
        }
        String plain = String.join(" ", Hearing.split(raw));
        if (!plain.contains("your name")) return false;
        looking = who.getEyePosition();
        if (mind.name.isEmpty()) {
            think(Bubble.WHAT, 50);
            say(Voice.CURIOUS);
            tell("unnamed", called());
        } else {
            think(Bubble.HEART, 40);
            say(Voice.HELLO);
            feel(Mood.HAPPY, 50);
            who.sendSystemMessage(Component.translatable("chat.type.text", called(), Component.literal(mind.name + "!")));
        }
        return true;
    }

    /** What it has worked out so far, and that it will try the rest, for whoever asks. */
    private void skills(ServerPlayer who) {
        net.minecraft.network.chat.MutableComponent can = Component.empty();
        boolean all = true;
        for (Skill s : Skill.values()) {
            all &= mind.knows(s);
            if (!mind.knows(s)) continue;
            if (!can.getSiblings().isEmpty()) can.append(", ");
            can.append(Component.translatable(s.key()));
        }
        for (Learned l : mind.learned) can.append(can.getSiblings().isEmpty() ? "" : ", ").append(Component.literal(l.title()));
        if (!can.getSiblings().isEmpty()) who.sendSystemMessage(Component.translatable("message.darktorch.eleventh.can", called(), can).withStyle(ChatFormatting.GOLD));
        if (!all) who.sendSystemMessage(Component.translatable("message.darktorch.eleventh.could", called()).withStyle(ChatFormatting.GOLD));
        if (isOwner(who)) who.sendSystemMessage(Component.translatable("message.darktorch.eleventh.beads", called(), mind.grown).withStyle(ChatFormatting.GOLD));
        looking = who.getEyePosition();
        feel(Mood.HAPPY, 40);
        say(Voice.YES);
        act(Act.YES);
    }

    private long urgedUntil;

    /** What it is like just now, for its thinking. */
    static String feeling(int f) {
        return (f >= 70 ? "adores them" : f >= Mind.OWNER_START ? "loves them" : f >= 30 ? "is a little wary of them" : "is hurt: they have been unkind to it") + " (" + f + " of 100)";
    }

    void describe(com.google.gson.JsonObject about, ServerPlayer who) {
        int f = mind.friendship(who.getUUID(), owner);
        about.addProperty("feels_about_owner", feeling(f));
        about.addProperty("is_doing", running != null ? "using its skill " + running.skill.name : doing == Doing.JOB && jobSkill != null ? "working: " + jobSkill.name().toLowerCase(java.util.Locale.ROOT) : doing == Doing.ABOUT ? "going about by itself, nothing special" : doing.name().toLowerCase(java.util.Locale.ROOT));
        about.addProperty("tired", tiredness > 2400 ? "very" : tiredness > 1200 ? "yes" : tiredness > 500 ? "a little" : "no");
        about.addProperty("health", Math.round(getHealth()) + " of " + (int) HEALTH);
        about.addProperty("times_knocked_out_in_fights", mind.knockouts);
        if (mind.favourite() != Items.AIR) about.addProperty("favourite_thing", Abilities.name(mind.favourite()));
    }

    /** What it does about something said to it, however it came to understand it. */
    void understood(ServerPlayer who, Hearing.Heard h, boolean named) {
        if (h.empty() && !named || passing() || doing == Doing.HUNTED || doing == Doing.FIGHT || doing == Doing.BURST) return;
        boolean mine = isOwner(who);
        if (doing == Doing.NAP && (mine || named) && !h.words().contains(Hearing.Word.SLEEP)) {
            begin(Doing.ABOUT);
            beadsNow();
        }
        if (doing != Doing.JOB && doing != Doing.NAP) looking = who.getEyePosition();
        Set<Hearing.Word> w = h.words();
        long now = level().getGameTime();
        UUID id = who.getUUID();
        if (w.contains(Hearing.Word.SORRY)) {
            mind.easyFriendship(id, owner, 6, now / 24000);
            think(Bubble.HEART, 30);
            feel(mind.sulking ? Mood.SAD : Mood.HAPPY, 40);
            say(Voice.YES);
            refresh();
            return;
        }
        if (w.contains(Hearing.Word.BAD)) {
            scolded(id);
            return;
        }
        if (mind.sulking && mine) {
            // Cross, not deaf: it lets you know it heard.
            think(Bubble.ANGER, 30);
            say(Voice.CROSS, 0.5f);
            tell("cross", called());
            return;
        }
        if (w.contains(Hearing.Word.FEEL) && h.want() == null && (mine || named)) {
            boolean fond = mind.friendship(id, owner) >= 20;
            think(tiredness > 1200 ? Bubble.SLEEP : fond ? Bubble.HEART : Bubble.NOTE, 50);
            feel(tiredness > 1200 ? Mood.SLEEPY : Mood.HAPPY, 50);
            say(tiredness > 1200 ? Voice.SLEEPY : Voice.HAPPY);
            return;
        }
        if (w.contains(Hearing.Word.THINGS) && h.want() == null && mine && (h.asked() || named)) {
            if (busy()) return;
            stopJob();
            if (!CompanionEvents.FALLEN.containsKey(id)) {
                think(Bubble.WHAT, 40);
                say(Voice.CURIOUS);
                return;
            }
            recovering = true;
            sinceFound = 0;
            say(Voice.YES);
            begin(carrying.isEmpty() ? Doing.RECOVER : Doing.DELIVER);
            return;
        }
        if (w.contains(Hearing.Word.SING) && (mine || named) && !busy()) {
            think(Bubble.NOTE, 80);
            feel(Mood.HAPPY, 80);
            say(Voice.HUM, 1f);
            return;
        }
        if (w.contains(Hearing.Word.HUNGRY) && (mine || named)) {
            think(Bubble.ITEM, Items.GLOW_BERRIES, 60);
            feel(Mood.HAPPY, 50);
            say(Voice.GIGGLE);
            return;
        }
        if (w.contains(Hearing.Word.STOP) || w.contains(Hearing.Word.STAY) || w.contains(Hearing.Word.COME) && mine) recovering = false;
        if (w.contains(Hearing.Word.STOP)) {
            forget();
            begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
            think(Bubble.BANG, 20);
            say(Voice.YES);
            return;
        }
        if (w.contains(Hearing.Word.HELLO) && h.want() == null && w.size() == 1) {
            if (!named && !mine) return;
            feel(Mood.HAPPY, 50);
            say(Voice.HELLO);
            if (!busy() && doing != Doing.JOB && doing != Doing.DELIVER) {
                ticks = Math.min(ticks, 20);
                act(Act.SPIN);
            }
            think(Bubble.NOTE, 40);
            return;
        }
        if (h.want() != null && (h.asked() || named)) {
            boolean later = doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER || search != null;
            wanted(who, h.want(), h.many(), false);
            if (mine && (later || search != null)) orders.addAll(h.then());
            return;
        }
        if (w.contains(Hearing.Word.GOOD)) {
            praised(id);
            return;
        }
        if (w.contains(Hearing.Word.COME) && !w.contains(Hearing.Word.STAY)) {
            if (mine) {
                forget();
                begin(carrying.isEmpty() ? Doing.CALLED : Doing.DELIVER);
                say(Voice.YES);
                feel(Mood.HAPPY, 30);
            } else if (mind.friendship(id, owner) >= 20 && !busy()) {
                // A friend can tempt it away for a while. Nobody else can.
                forget();
                begin(Doing.VISIT);
                subject = who;
                say(Voice.GIGGLE);
            } else {
                think(Bubble.WHAT, 30);
                say(Voice.CURIOUS, 0.5f);
            }
            return;
        }
        if (busy() || !mine && mind.friendship(id, owner) < 20 && !named) return;
        if (w.contains(Hearing.Word.GO) && mine && h.want() == null) travels(who.getLookAngle(), 80);
        else if (w.contains(Hearing.Word.STAY)) {
            forget();
            begin(Doing.STAY);
            spot = position();
            say(Voice.YES);
        } else if (w.contains(Hearing.Word.PLAY) && mind.grown >= Mind.HIDES && mine) {
            forget();
            hides(owner());
        } else if (w.contains(Hearing.Word.DANCE) || w.contains(Hearing.Word.PLAY)) {
            stopJob();
            begin(Doing.DANCE);
            say(Voice.GIGGLE);
        } else if (w.contains(Hearing.Word.SLEEP)) {
            // Told to, it curls up where it is.
            forget();
            begin(Doing.NAP);
            BlockPos floor = blockPosition();
            for (int k = 0; k < 4 && level().getBlockState(floor.below()).getCollisionShape(level(), floor.below()).isEmpty(); k++) floor = floor.below();
            spot = Vec3.atBottomCenterOf(floor).add(0, 0.05, 0);
            say(Voice.SLEEPY);
        } else if (h.want() != null) {
            // Only a mention, but it knows that word.
            think(Bubble.ITEM, h.want().picture(), 40);
            say(Voice.CURIOUS, 0.5f);
            feel(Mood.SURPRISED, 14);
        } else if (h.empty()) {
            think(Bubble.WHAT, 40);
            say(Voice.CURIOUS);
            if (mine && h.asked()) tell("puzzled", called());
        }
    }

    /** Somebody wants something. Always an answer within a tick, and never the same "no" twice running. */
    private void wanted(ServerPlayer who, Hearing.Want want, int many, boolean agreed) {
        if (isOwner(who) && want.skill() != null && orders.size() < 4 && (doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER || search != null)) {
            // Not now, but next, and it doesn't forget.
            orders.add(new Hearing.Heard(Set.of(), want, many, List.of(), true, false));
            think(Bubble.ITEM, want.picture(), 50);
            say(Voice.YES);
            tell("next", called(), new ItemStack(want.picture()).getHoverName());
            return;
        }
        if (want.skill() != null && (doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER || search != null)) {
            think(Bubble.ITEM, jobPicture, 30);
            say(Voice.EFFORT, 0.5f);
            return;
        }
        if (busy()) return;
        if (want.skill() == null) {
            // It knows the thing, and there is no working out where to get one.
            think(Bubble.ITEM_NO, want.picture(), 60);
            feel(Mood.SAD, 40);
            act(Act.NO);
            say(Voice.CURIOUS);
            if (isOwner(who)) tell("cant", called(), new ItemStack(want.picture()).getHoverName());
            return;
        }
        if (want.skill() == Skill.LIGHT && isOwner(who) && !has(who, Items.TORCH)) {
            think(Bubble.ITEM_WHAT, Items.TORCH, 60);
            say(Voice.CURIOUS);
            tell("no_torches", called());
            return;
        }
        if (isOwner(who)) mind.askedFor(want.picture());
        // Nearly always it will. It takes being worn out, or treated badly, or a stubborn one, to have it say no.
        boolean tired = tiredness > 4000;
        float will = 0.95f + mind.friendship(who.getUUID(), owner) / 200f + 0.1f * mind.liking[want.skill().ordinal()] - (mind.nature == Nature.STUBBORN ? 0.15f : 0);
        // Never the first time: it can't wait to find out how.
        boolean eager = mind.jobs[want.skill().ordinal()] == 0;
        if (!agreed && !eager && !mind.refusedLast && (tired || random.nextFloat() > will)) {
            mind.refusedLast = true;
            think(tired ? Bubble.SLEEP : Bubble.ITEM_NO, want.picture(), 50);
            feel(tired ? Mood.SLEEPY : Mood.CROSS, 40);
            act(Act.NO);
            say(Voice.NO);
            if (isOwner(who)) tell(tired ? "tired" : "wont", called());
            return;
        }
        boolean grudging = mind.refusedLast;
        mind.refusedLast = false;
        act(Act.YES);
        think(Bubble.ITEM, want.picture(), 60);
        say(grudging ? Voice.CROSS : Voice.YES);
        if (grudging && isOwner(who)) tell("fine", called());
        feel(grudging ? Mood.CROSS : Mood.HAPPY, 30);
        look(want.skill(), want.blocks(), want.picture(), true, want.skill() == Skill.LIGHT ? 12 : 32);
        owed = want.skill() == Skill.LIGHT ? 0 : many;
        owedWant = want;
        begin(Doing.ABOUT);
        act(Act.YES);
    }

    /** The rest of a longer order: "three wood and some stone". */
    private final java.util.ArrayDeque<Hearing.Heard> orders = new java.util.ArrayDeque<>();

    /** How many it was asked for and hasn't got yet, and of what. */
    private int owed;
    private Hearing.@Nullable Want owedWant;

    private void praised(UUID by) {
        long now = level().getGameTime();
        feel(Mood.HAPPY, 50);
        think(Bubble.HEART, 40);
        say(Voice.HAPPY);
        mind.easyFriendship(by, owner, 2, now / 24000);
        shape(by, 1);
        refresh();
    }

    private void scolded(UUID by) {
        feel(Mood.SAD, 60);
        think(Bubble.TEAR, 50);
        say(Voice.SAD);
        shape(by, -1);
        mind.befriend(by, owner, -2);
        if (by.equals(owner)) offended();
        refresh();
    }

    /** What it did in the last ten seconds, it will do more or less from now on. */
    private void shape(UUID by, int way) {
        if (!by.equals(owner)) return;
        if (lastOwn != null && level().getGameTime() - lastOwnAt < PRAISE_WINDOW) {
            lastOwn.liking = Mth.clamp(lastOwn.liking + way, -3, 3);
            thinking.happens("its owner " + (way > 0 ? "liked" : "didn't like") + " that it did " + lastOwn.name);
            lastOwn = null;
            return;
        }
        if (lastDid == null || level().getGameTime() - lastDidAt > PRAISE_WINDOW) return;
        thinking.happens("its owner " + (way > 0 ? "liked" : "didn't like") + " that it did this: " + lastDid.name().toLowerCase(java.util.Locale.ROOT));
        int i = lastDid.ordinal();
        mind.liking[i] = Mth.clamp(mind.liking[i] + way, -3, 3);
        lastDidAt = level().getGameTime() - PRAISE_WINDOW - 1;
    }

    /** How it takes something the word list couldn't make out: a face and a picture, and once in a long while a word. */
    void reacts(Mood face, Bubble picture, String word) {
        if (busy()) return;
        feel(face, 60);
        if (picture != Bubble.NONE && !picture.showsItem()) think(picture, 50);
        say(switch (face) { case HAPPY -> random.nextBoolean() ? Voice.HAPPY : Voice.GIGGLE; case SAD -> Voice.SAD; case CROSS -> Voice.CROSS; case SURPRISED -> Voice.AHA; case SLEEPY, ASLEEP -> Voice.SLEEPY; case HUNTED -> Voice.SCARED; default -> Voice.CURIOUS; });
        if (!word.isEmpty()) speak(Component.literal(word));
    }

    /** Rarely, one word to whoever is near. */
    private void speak(Item thing) {
        speak(new ItemStack(thing).getHoverName());
    }

    private void speak(Component word) {
        long now = level().getGameTime();
        if (!(level() instanceof ServerLevel l) || !darktorch.ModConfigs.COMPANION_SPEAKS.getAsBoolean() || mind.spokeAt != 0 && now - mind.spokeAt < SPEAKS_EVERY) return;
        mind.spokeAt = now;
        Component line = Component.translatable("chat.type.text", getDisplayName().copy().withStyle(s -> s.withColor(mind.nature.colour)),
                Component.translatable("message.darktorch.eleventh.word", word));
        for (ServerPlayer q : l.players()) if (q.distanceToSqr(this) < 32 * 32) q.sendSystemMessage(line);
    }

    // ---- thinking, and the skills it writes for itself ----

    private final Thinking thinking = new Thinking(this);
    private @Nullable Skilled running;
    private @Nullable Learned lastOwn;
    private long lastOwnAt, clumsyUntil;
    /** Whether what it is handing over came of a skill of its own. */
    private boolean ofItsOwn;

    Thinking thinking() { return thinking; }

    /** Nothing in hand that a thought would interrupt. */
    boolean atLeisure() {
        return doing == Doing.ABOUT && ticks > 40 && search == null && running == null && carrying.isEmpty() && orders.isEmpty() && !recovering && tiredness < 3000;
    }

    /** Not while there's danger, or it's cross, or coming or going. */
    boolean mayThink() {
        return !passing() && !mind.sulking && !recovering && doing != Doing.HUNTED && doing != Doing.FIGHT && doing != Doing.BURST && !(running != null && running.fighting);
    }

    boolean ownerStill(int forTicks) { return still(forTicks); }

    /** It heard, and is thinking about it. */
    void wonders(ServerPlayer p) {
        if (doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER) return;
        if (doing == Doing.NAP) begin(Doing.ABOUT);
        looking = p.getEyePosition();
        act(Act.LEAN);
        think(Bubble.WHAT, 50);
        say(Voice.CURIOUS, 0.5f);
    }

    /** Goes about something it could always do, having made up its own mind to. */
    void sets(Hearing.Want want, int many, boolean said) {
        ServerPlayer p = owner();
        if (p == null || busy()) return;
        if (want.skill() == Skill.LIGHT && !has(p, Items.TORCH)) {
            think(Bubble.ITEM_WHAT, Items.TORCH, 60);
            say(Voice.CURIOUS);
            if (said) tell("no_torches", called());
            return;
        }
        if (doing == Doing.JOB || doing == Doing.DELIVER || doing == Doing.SKILL || search != null) {
            if (orders.size() < 4) orders.add(new Hearing.Heard(Set.of(), want, many, List.of(), true, false));
            if (said) tell("next", called(), new ItemStack(want.picture()).getHoverName());
            return;
        }
        if (said) wanted(p, want, many, true);
        else {
            // Its own idea: it makes no promises, and says nothing if there's none to be had.
            think(Bubble.ITEM, want.picture(), 50);
            say(Voice.AHA, 0.6f);
            look(want.skill(), want.blocks(), want.picture(), false, 24);
        }
    }

    void urged() {
        urgedUntil = level().getGameTime() + 300;
    }

    void plays(String what, ServerPlayer p) {
        if (busy() || doing == Doing.JOB || doing == Doing.SKILL || doing == Doing.DELIVER) return;
        switch (what) {
            case "stay_here" -> {
                begin(Doing.STAY);
                spot = position();
            }
            case "come_close" -> begin(Doing.CALLED);
            case "dance" -> begin(Doing.DANCE);
            case "nap" -> {
                begin(Doing.NAP);
                say(Voice.SLEEPY);
            }
            case "count_beads" -> begin(Doing.COUNT);
            case "sing" -> {
                think(Bubble.NOTE, 80);
                say(Voice.HUM, 1f);
            }
            case "hide_and_seek" -> hides(p);
            case "look_at_something" -> {
                List<Animal> animals = level().getEntitiesOfClass(Animal.class, getBoundingBox().inflate(10), LivingEntity::isAlive);
                begin(Doing.PEER);
                subject = animals.isEmpty() ? p : animals.get(random.nextInt(animals.size()));
            }
            default -> begin(Doing.ABOUT);
        }
    }

    void leavesOff() {
        if (busy()) return;
        forget();
        begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
    }

    /** Uses a skill of its own, now or as soon as it can. */
    void uses(Learned l, Map<String, Object> settings, boolean wished) {
        ServerPlayer p = owner();
        if (p == null || busy()) return;
        // The new idea takes the place of the old one. What it was carrying is handed over with the rest.
        forget();
        start(p, l, settings, wished, false);
        think(Bubble.BANG, 30);
        say(Voice.YES);
    }

    /** When it last set about something. */
    private long busyAt;

    private void start(ServerPlayer p, Learned l, Map<String, Object> settings, boolean wished, boolean fighting) {
        try {
            running = new Skilled(this, p, l, settings, wished, fighting);
            begin(Doing.SKILL);
            busyAt = level().getGameTime();
        } catch (darktorch.companion.script.ScriptError e) {
            // Kept from another version, perhaps. It has forgotten how.
            l.failed++;
            l.last = "went wrong: " + e.getMessage();
            if (fighting) clumsyUntil = level().getGameTime() + 600;
        }
    }

    private void skilled(ServerPlayer p) {
        Skilled r = running;
        if (r == null || distanceToSqr(p) > FARTHEST * FARTHEST) {
            if (r != null) thinking.happens("it left off " + r.skill.name + " because its owner went away");
            running = null;
            begin(Doing.ABOUT);
            return;
        }
        if (going == null) looking = p.getEyePosition();
        boolean over = r.step();
        if (running != r) return;
        // What it has put down or away it isn't holding any more.
        keeps(List.of());
        if (!over) return;
        running = null;
        long now = level().getGameTime();
        Learned l = r.skill;
        l.used++;
        l.last = (r.well() ? "" : "went wrong: ") + (r.result().length() > 160 ? r.result().substring(0, 160) : r.result());
        thinking.happens("it finished " + l.name + ": " + l.last);
        thinking.soon(200);
        if (r.fighting) {
            // It fights the old way for a while if the new one let it down.
            if (!r.well()) clumsyUntil = now + 600;
            begin(Doing.ABOUT);
        } else if (r.well()) {
            l.failed = 0;
            lastOwn = l;
            lastOwnAt = now;
            lastDid = null;
            tiredness += 500;
            if (l.used % 2 == 1) mind.befriend(owner, owner, 1);
            ofItsOwn = !carrying.isEmpty();
            begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
            if (carrying.isEmpty()) proud();
        } else {
            l.failed++;
            DarkTorchMod.LOGGER.info("The Eleventh's skill {} went wrong: {}", l.name, r.result());
            feel(Mood.SAD, 50);
            think(Bubble.WHAT, 50);
            say(Voice.SAD, 0.6f);
            ofItsOwn = !carrying.isEmpty();
            begin(carrying.isEmpty() ? Doing.ABOUT : Doing.DELIVER);
        }
        refresh();
    }

    void heads(Vec3 to) {
        going = to;
        looking = to;
        speed = 0.5;
        act(Act.NONE);
    }

    void knocksAt(BlockPos at, double done) {
        Vec3 centre = Vec3.atCenterOf(at), off = position().subtract(centre);
        if (off.lengthSqr() < 0.01) off = new Vec3(0, 0, 1);
        going = centre.add(off.normalize().scale(1.05 - 0.18 * Math.abs(Math.sin(ticks * 0.45)))).add(0, -0.3, 0);
        looking = centre;
        act(Act.WORK);
        level().destroyBlockProgress(getId(), at, done >= 1 ? -1 : (int) (done * 9));
        BlockState state = level().getBlockState(at);
        if (ticks % 9 == 4 && level() instanceof ServerLevel l) {
            l.playSound(null, at, state.getSoundType(l, at, this).getHitSound(), SoundSource.NEUTRAL, 0.35f, 1.4f);
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), centre.x, centre.y, centre.z, 3, 0.3, 0.3, 0.3, 0);
        }
    }

    @Nullable BlockPos cutLast() {
        return cutAt != null && level().getGameTime() - cutWhen < 2400 ? cutAt : null;
    }

    void cut(BlockPos at) {
        cutAt = at;
        cutWhen = level().getGameTime();
    }

    boolean puts(BlockPos at, BlockState s, ServerPlayer p) {
        placing = true;
        try {
            if (!(level() instanceof ServerLevel l) || !Work.place(l, at, s, p)) return false;
            looking = Vec3.atCenterOf(at);
            l.playSound(null, at, s.getSoundType(l, at, this).getPlaceSound(), SoundSource.NEUTRAL, 0.6f, 1.2f);
            return true;
        } finally {
            placing = false;
        }
    }

    List<ItemStack> carrying() { return carrying; }

    /** Takes these too, and shows the first of whatever it has now. */
    void keeps(List<ItemStack> more) {
        askedFor = false;
        carrying.removeIf(ItemStack::isEmpty);
        carry(more);
    }

    void strikes(LivingEntity foe, float much) {
        if (!(level() instanceof ServerLevel l)) return;
        looking = foe.getEyePosition();
        act(Act.GUARD);
        foe.hurtServer(l, damageSources().mobAttack(this), much);
        say(Voice.EFFORT);
    }

    void pictures(Item item) {
        think(Bubble.ITEM, item, 50);
    }

    /** There is no skill for that. It means to have one. */
    void beginsToPuzzle() {
        feel(Mood.SURPRISED, 40);
        think(Bubble.WHAT, 70);
        say(Voice.CURIOUS);
        tell("pondering", called());
    }

    void puzzles() {
        if (doing != Doing.ABOUT || bubbleTicks > 0) return;
        ticks = Math.min(ticks, 20);
        act(random.nextBoolean() ? Act.LEAN : Act.COUNT);
        think(Bubble.WHAT, 60);
        say(random.nextBoolean() ? Voice.CURIOUS : Voice.HUM, 0.4f);
        tell("pondering", called());
    }

    /** It goes over it in its head, with its eyes shut. */
    void dreams() {
        if (doing == Doing.ABOUT) {
            feel(Mood.ASLEEP, 60);
            think(Bubble.SLEEP, 60);
        }
        tell("dreaming", called());
    }

    void stumped() {
        feel(Mood.SAD, 60);
        think(Bubble.NO, 60);
        say(Voice.SAD, 0.6f);
        tell("stumped", called());
        refresh();
    }

    /** It has it. And it wants to try, if that was what it wanted it for. */
    void worksOut(Learned l, Map<String, Object> settings, boolean wished) {
        feel(Mood.HAPPY, 60);
        act(Act.SPIN);
        think(Bubble.BANG, 50);
        say(Voice.AHA, 0.9f);
        burstOfLight(30);
        mind.befriend(owner, owner, 2);
        tell("own_skill", called(), l.title());
        if (!l.fights() && mayThink()) uses(l, settings, wished);
        refresh();
    }

    // ---- hands ----

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (held.is(Items.NAME_TAG) && held.getCustomName() != null) {
            // The tag itself refuses anything the world doesn't save, and this is kept in its vessel instead.
            if (level().isClientSide()) return InteractionResult.SUCCESS;
            if (!player.getUUID().equals(owner) || passing()) return InteractionResult.CONSUME;
            setCustomName(held.getCustomName());
            held.consume(1, player);
            return InteractionResult.SUCCESS_SERVER;
        }
        // One treat fills it for a minute, so nobody feeds it their dinner by holding the button down.
        boolean treat = held.is(Companion.TREATS) && !entityData.get(FULL);
        if (!held.isEmpty() && !treat) return InteractionResult.PASS;
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (passing()) return InteractionResult.CONSUME;
        UUID id = player.getUUID();
        long now = level.getGameTime();
        if (treat) {
            boolean first = mind.moments.stream().noneMatch(m -> m.kind() == Mind.Kind.GIFT);
            mind.easyFriendship(id, owner, 5, now / 24000);
            if (first || mind.favourite() != held.getItem() && random.nextInt(4) == 0) mind.remember(Mind.Kind.GIFT, held.getItem());
            level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(held)), getX(), getY() + 0.3, getZ(), 8, 0.1, 0.1, 0.1, 0.03);
            think(Bubble.HEART, 40);
            feel(Mood.HAPPY, 70);
            act(Act.SPIN);
            say(Voice.HAPPY);
            heal(4);
            held.consume(1, player);
            entityData.set(FULL, true);
            hungryAt = tickCount + 1200;
        } else {
            feel(Mood.HAPPY, 50);
            think(Bubble.HEART, 30);
            say(Voice.GIGGLE);
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.7, getZ(), 1, 0.2, 0.1, 0.2, 0);
            if (now - pettedAt > 600 || mind.sulking) {
                mind.easyFriendship(id, owner, 2, now / 24000);
                pettedAt = now;
            }
            shape(id, 1);
        }
        refresh();
        return InteractionResult.SUCCESS_SERVER;
    }

    private void renamed(ServerPlayer p) {
        String now = hasCustomName() ? getCustomName().getString() : "";
        if (now.equals(mind.name)) return;
        mind.name = now;
        if (!now.isEmpty()) {
            mind.remember(Mind.Kind.NAMED, Items.NAME_TAG);
            feel(Mood.HAPPY, 70);
            think(Bubble.HEART, 50);
            say(Voice.HELLO);
            act(Act.SPIN);
        }
        refresh();
    }

    /** Knocked on from outside: it knocks back, and comes. */
    void knockedFor() {
        say(Voice.KNOCK);
        remindAt = 0;
        if (busy()) return;
        if (askedFor && (doing == Doing.JOB || search != null)) {
            // Still on what you asked for: it knocks back, and carries on.
            think(Bubble.ITEM, jobPicture, 40);
            return;
        }
        forget();
        begin(carrying.isEmpty() ? Doing.CALLED : Doing.DELIVER);
        feel(Mood.HAPPY, 60);
        think(Bubble.BANG, 30);
    }

    /** Right up to your face: you called? And then off again, before long. It is slower to go from somebody it loves. */
    private void called(ServerPlayer p) {
        if (spot == null || spot.distanceToSqr(p.getEyePosition()) > 3.5 * 3.5) spot = ahead(p, 2, 0, p.getEyeHeight() - 0.3);
        going = spot;
        speed = Math.max(0.7, Math.min(1.4, distanceTo(p) * 0.05));
        looking = p.getEyePosition();
        boolean here = distanceToSqr(spot) < 1;
        if (!here && jobWork == 0 && ticks < 200) return;
        if (jobWork == 1) {
            act(Act.SPIN);
            say(Voice.HELLO);
        }
        if (jobWork++ < 30 + (mind.friendship(owner, owner) >= 40 ? 40 : 0)) return;
        errands.drop();
        // Being looked at doesn't keep it any longer.
        heldFor = HOLDS;
        begin(Doing.ABOUT);
    }

    // ---- hurt ----

    private int struckTick = -1, hurtTick = -1000;

    /** Only a blow aimed at it gets here; the sweep of a sword swung at something else doesn't. */
    @Override
    public boolean skipAttackInteraction(Entity by) {
        struckTick = tickCount;
        return super.skipAttackInteraction(by);
    }

    /**
     * It is never in the way of anybody's aim: not while something hunts its owner, not right up against your face, and not
     * while you hold a tool, a weapon or a block. An empty hand, a treat or a name tag is what reaches it.
     */
    @Override
    public boolean isPickable() {
        if (act() == Act.GUARD || !super.isPickable()) return false;
        if (level().isClientSide()) for (Player q : level().players()) if (q.isLocalPlayer()) {
            ItemStack held = q.getMainHandItem();
            return (held.isEmpty() || held.is(Companion.TREATS) && !entityData.get(FULL) || held.is(Items.NAME_TAG)) && getBoundingBox().getCenter().distanceToSqr(q.getEyePosition()) > 1.7 * 1.7;
        }
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            goHome();
            return false;
        }
        Entity by = source.getEntity();
        // Only what somebody means to do to it hurts it. The world itself doesn't.
        if (passing() || by == null || by == this || getInvulnerableTime() > 10) return false;
        // A friend's stray arrow, or the sweep of their sword, is nobody's fault.
        if (by instanceof Player who && (isOwner(who) || mind.friendship(who.getUUID(), owner) >= 20) && (source.getDirectEntity() != who || struckTick != tickCount)) return false;
        if (net.neoforged.neoforge.common.CommonHooks.onEntityIncomingDamage(this, new net.neoforged.neoforge.common.damagesource.DamageContainer(source, amount))) return false;
        setInvulnerableTime(20);
        hurtTick = tickCount;
        level.broadcastDamageEvent(this, source);
        say(Voice.HURT);
        feel(Mood.SAD, 50);
        if (by instanceof Player who) {
            struckAt = level.getGameTime();
            setDeltaMovement(position().subtract(who.position()).normalize().scale(0.45));
            mind.befriend(who.getUUID(), owner, -12);
            shape(who.getUUID(), -1);
            stopJob();
            think(Bubble.TEAR, 60);
            if (isOwner(who)) {
                mind.remember(Mind.Kind.UNKIND, Items.WITHER_ROSE);
                // A slip of the hand is forgiven; it isn't knocked out by its own friend.
                amount = 0;
                offended();
            } else if (!busy()) begin(Doing.ABOUT);
            refresh();
        }
        if (amount >= getHealth()) {
            knockedOut(level);
            return true;
        }
        setHealth(getHealth() - amount);
        return true;
    }

    private void knockedOut(ServerLevel level) {
        mind.restUntil = level.getGameTime() + REST;
        mind.knockouts++;
        running = null;
        mind.liking[Skill.FIGHT.ordinal()] = Math.max(-2, mind.liking[Skill.FIGHT.ordinal()] - 1);
        mind.remember(Mind.Kind.KNOCKED_OUT, Items.BONE);
        refresh();
        say(Voice.SAD, 1f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BONE_BLOCK.defaultBlockState()), getX(), getY() + 0.3, getZ(), 24, 0.2, 0.2, 0.2, 0.05);
        ServerPlayer p = owner();
        if (p != null) p.sendSystemMessage(Component.translatable("message.darktorch.eleventh.knocked_out").withStyle(ChatFormatting.GRAY), true);
        goHome();
    }

    // ---- when nothing is wanted of it ----

    private boolean still(int forTicks) {
        return level().getGameTime() - ownerStillSince > forTicks;
    }

    /** How long it waits for a hand, once somebody looks at it from close by. */
    private static final int HOLDS = 80;
    private @Nullable Vec3 heldAt;
    private int heldFor;

    /** Whether its owner has turned to it, close enough to touch it. A little harder to lose than to win. */
    private boolean lookedAt(ServerPlayer p) {
        Vec3 to = getBoundingBox().getCenter().subtract(p.getEyePosition());
        double far = to.length();
        return far < 4 && far > 1.7 && p.getLookAngle().dot(to) / far > (heldAt == null ? 0.94 : 0.87);
    }

    private final Errands errands = new Errands(this);

    /** Out and about, with nothing in particular on. */
    private void about(ServerLevel level, ServerPlayer p) {
        if (mind.sulking) {
            begin(Doing.SULK);
            return;
        }
        if (running != null) {
            begin(Doing.SKILL);
            return;
        }
        if (!carrying.isEmpty() && search == null) {
            // Whatever interrupted it is over; it still has something for you.
            begin(Doing.DELIVER);
            return;
        }
        if (recovering) {
            begin(Doing.RECOVER);
            return;
        }
        if (search == null && !orders.isEmpty() && ticks > 10) {
            Hearing.Heard h = orders.poll();
            wanted(p, h.want(), h.many(), true);
            return;
        }
        searching(level, p);
        if (doing != Doing.ABOUT) return;
        if (noneFor > 0) noneFor--;
        boolean abyss = DarknessField.of(level).abyssAt(getBlockX(), getBlockY(), getBlockZ()) > 0;
        Errands.Way way = errands.step(level, p, abyss);
        going = way.to();
        speed = way.speed();
        looking = way.look();
        // Somebody who has come up to it with a hand held out is waited for.
        // Somebody who only looks about, and past it now and then, isn't waiting for it.
        gazed = still(6) && lookedAt(p) ? gazed + 1 : 0;
        if (heldFor < HOLDS && gazed > 8) {
            if (heldAt == null) {
                // And near enough to touch, if it was a little too far off.
                Vec3 from = p.getEyePosition(), to = getBoundingBox().getCenter().subtract(from);
                heldAt = position().subtract(to.scale(1 - Math.min(1, 2.6 / to.length())));
            }
            heldFor++;
            going = heldAt.add(0, Math.sin(tickCount * 0.09) * 0.04, 0);
            looking = p.getEyePosition();
        } else {
            heldAt = null;
            if (gazed == 0 && heldFor > 0 && tickCount % 3 == 0) heldFor--;
        }
        boolean close = distanceToSqr(p) < 7 * 7;
        if (mind.grown >= Mind.COPIES && close) copy(p);
        // Anything it has to show is shown to your face.
        if (close && (level.getGameTime() - struckAt < 60 || bubbleTicks > 0 || moodTicks > 0)) looking = p.getEyePosition();
        kin(level);
        if (ticks > 30 && act() != Act.NONE && act() != Act.SPIN) act(Act.NONE);
        if (ticks > 60) act(Act.NONE);
        if (search == null && ticks > 60 && bubbleTicks == 0 && mind.grown < earned()) {
            begin(Doing.GROW);
            return;
        }
        if (tickCount % 100 == 50 && search == null && ticks > 60 && noneFor == 0 && tiredness < 2400 && mind.liking[Skill.LIGHT.ordinal()] > -3
                && has(p, Items.TORCH) && level.getBrightness(LightLayer.BLOCK, p.blockPosition()) < 4 && (level.isDarkOutside() || level.getBrightness(LightLayer.SKY, p.blockPosition()) < 4)) {
            look(Skill.LIGHT, BlockState::canBeReplaced, Items.TORCH, false, 8);
            return;
        }
        if (search != null || errands.behind() || !findsToDo || --idleIn > 0) return;
        idleIn = 200 + random.nextInt(500);
        idle(level, p);
    }

    private void idle(ServerLevel level, ServerPlayer p) {
        BlockPos fire = near(level, p, 5, s -> s.getBlock() instanceof CampfireBlock && s.getValue(CampfireBlock.LIT));
        if (near(level, p, 8, s -> s.getBlock() instanceof JukeboxBlock && s.getValue(JukeboxBlock.HAS_RECORD)) != null) {
            begin(Doing.DANCE);
            return;
        }
        if (fire != null && level.isDarkOutside() && mind.moments.size() > 1 && still(100)) {
            begin(Doing.REMEMBER);
            spot = Vec3.atCenterOf(fire);
            return;
        }
        // There's plenty to do besides sleeping while its owner stands about.
        if (still(1200) && random.nextInt(tiredness > 1200 || level.isDarkOutside() || mind.nature == Nature.DREAMY ? 3 : 10) == 0) {
            begin(Doing.NAP);
            say(Voice.SLEEPY);
            return;
        }
        if (random.nextInt(3) == 0 && presents(level, p)) return;
        // What to do with itself is for it to think about, if it can. Otherwise it goes by simple likes and dislikes.
        // Even so, it doesn't hang about for ever waiting for an idea.
        if ((!thinking.leads() || level.getGameTime() - busyAt > 2400) && works(level, p)) return;
        if (points(level, p)) return;
        int n = random.nextInt(4);
        if (n == 0) {
            begin(Doing.COUNT);
            return;
        }
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, getBoundingBox().inflate(10), LivingEntity::isAlive);
        begin(Doing.PEER);
        subject = n == 1 && !animals.isEmpty() ? animals.get(random.nextInt(animals.size())) : p;
        if (n == 2) {
            BlockPos flower = near(level, p, 6, s -> s.is(BlockTags.FLOWERS));
            if (flower != null) {
                subject = null;
                spot = Vec3.atCenterOf(flower);
            }
        }
    }

    /** Something to do, by its own simple rules. */
    private boolean works(ServerLevel level, ServerPlayer p) {
        if (random.nextInt(2) == 0 && guesses(level)) return true;
        if (mind.grown >= Mind.HIDES && !level.isDarkOutside() && random.nextInt(8) == 0) {
            hides(p);
            return true;
        }
        // Alone with nothing on, it may do what it has come to like.
        return tiredness < 600 && noneFor == 0 && random.nextInt(8) != 0 && tries();
    }

    /** What it fancies having a go at, best first. */
    private final java.util.ArrayDeque<Skill> fancies = new java.util.ArrayDeque<>();

    /** Off to do something unasked: what its nature leans to, what it has been praised for, or what it has never tried. */
    private boolean tries() {
        Skill own = switch (mind.nature) { case KIND -> Skill.HARVEST; case FIERCE -> Skill.DIG; case DREAMY -> Skill.FISH; default -> Skill.CHOP; };
        Map<Skill, Float> much = new java.util.EnumMap<>(Skill.class);
        for (Skill s : List.of(Skill.CHOP, Skill.DIG, Skill.HARVEST, Skill.FISH)) {
            int liking = mind.liking[s.ordinal()];
            // Told off for it, it leaves it alone. The same thing twice running is dull.
            if (liking >= 0) much.put(s, random.nextFloat() * (1 + liking + (s == own ? 1 : 0) + (mind.knows(s) ? 0 : 1)) * (s == lastDid ? 0.25f : 1));
        }
        fancies.clear();
        much.entrySet().stream().sorted(Map.Entry.<Skill, Float>comparingByValue().reversed()).forEach(e -> fancies.add(e.getKey()));
        return fancy();
    }

    /** The next of them. There may be none of the first to be had round here. */
    private boolean fancy() {
        Skill s = fancies.poll();
        if (s == null) return false;
        if (s == Skill.HARVEST) look(s, Work::ripe, Items.AIR, false, 12);
        else join(s, Items.AIR);
        return true;
    }

    private static boolean has(Player p, Item item) {
        return p.getInventory().hasAnyMatching(s -> s.is(item));
    }

    private static @Nullable BlockPos near(ServerLevel level, ServerPlayer p, int r, java.util.function.Predicate<BlockState> what) {
        return Work.nearest(level, p.blockPosition(), r, b -> what.test(level.getBlockState(b)));
    }

    /** Ore it won't touch unasked because you would do better by it: it goes and points. */
    private boolean points(ServerLevel level, ServerPlayer p) {
        BlockPos ore = Work.nearest(level, p.blockPosition(), 8, b -> Work.ore(level.getBlockState(b)) && !Work.common(level.getBlockState(b)) && Work.open(level, b));
        if (ore == null) return false;
        begin(Doing.POINT);
        spot = Vec3.atCenterOf(ore);
        think(Bubble.ITEM, level.getBlockState(ore).getBlock().asItem(), 100);
        say(Voice.AHA);
        return true;
    }

    private void point(ServerPlayer p) {
        if (spot == null) return;
        Vec3 to = p.getEyePosition().subtract(spot).normalize();
        going = spot.add(to.scale(1.4));
        looking = ticks % 60 < 30 ? spot : p.getEyePosition();
        act(Act.LEAN);
        if (ticks % 60 == 30) say(Voice.CURIOUS);
        if (ticks > 200) begin(Doing.ABOUT);
    }

    /** Things of the Tree it knows for its own: it mourns some and loves others. */
    private void kin(ServerLevel level) {
        ServerPlayer p = owner();
        boolean treat = p != null && p.getMainHandItem().is(Companion.TREATS), loved = p != null && p.getMainHandItem().is(Companion.LOVES);
        if ((treat || loved) && distanceToSqr(p) < 16 * 16) {
            // Nose first, to within reach of your hand, from whichever side it is on.
            feel(Mood.HAPPY, 5);
            going = by(p, 1.9, p.getEyeHeight() - 0.35);
            speed = 0.4;
            looking = p.getEyePosition();
            if (tickCount % 120 == 0 && bubbleTicks == 0) {
                if (treat) think(Bubble.ITEM, p.getMainHandItem().getItem(), 50);
                say(treat ? Voice.CURIOUS : Voice.HUM, 0.5f);
            }
        }
        if (tickCount % 40 != 0) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24), e -> e.is(Companion.MOURNS))) {
            feel(Mood.SAD, 45);
            looking = e.getEyePosition();
            if (tickCount % 200 == 0) think(Bubble.TEAR, 60);
            return;
        }
    }

    private void peer(ServerPlayer p) {
        Vec3 at = subject != null ? subject.getEyePosition() : spot;
        if (at == null || subject != null && !subject.isAlive()) {
            begin(Doing.ABOUT);
            return;
        }
        Vec3 from = position().subtract(at).multiply(1, 0, 1).normalize();
        going = at.add(from.scale(subject == p ? 2.1 : 1.25)).add(0, -0.3, 0);
        looking = at;
        act(Act.LEAN);
        if (ticks == 30) {
            say(Voice.CURIOUS);
            if (subject != p) think(Bubble.WHAT, 40);
        }
        if (ticks == 80 && subject == p) {
            feel(Mood.HAPPY, 40);
            say(Voice.GIGGLE);
        }
        if (ticks > 120 || subject == p && !still(5) && ticks > 40) begin(Doing.ABOUT);
    }

    private void dance(ServerPlayer p) {
        double a = tickCount * 0.12;
        going = by(p, 3, 1.3).add(Math.cos(a) * 0.7, Math.abs(Math.sin(tickCount * 0.3)) * 0.35, Math.sin(a) * 0.7);
        looking = p.getEyePosition();
        act(Act.DANCE);
        if (ticks % 50 == 1) think(Bubble.NOTE, 40);
        if (ticks % 40 == 20) say(Voice.HUM, 0.6f);
        if (ticks > 200) begin(Doing.ABOUT);
    }

    private void nap(ServerPlayer p) {
        // On top of your head, where you can't see it unless you look for it.
        boolean onHead = spot == null;
        going = onHead ? p.position().add(0, p.getBbHeight() + 0.1, 0) : spot;
        looking = p.getEyePosition().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(8));
        if (ticks % 80 == 40) think(Bubble.SLEEP, 50);
        if (ticks % 20 == 0) beadsNow();
        if (ticks > 40 && (onHead ? !still(5) || p.getXRot() < -35 || p.isSwinging() : distanceToSqr(p) > 40 * 40) || ticks > (level().isDarkOutside() ? 900 : 300)) {
            begin(Doing.ABOUT);
            beadsNow();
            feel(Mood.SURPRISED, 20);
            say(Voice.CURIOUS);
        }
    }

    /** It counts its beads, one after another, and there is one short. The client turns the ring in time with this. */
    static final int COUNT_STEP = 8, COUNT_LASTS = 11 * COUNT_STEP + 60;

    private void count(ServerPlayer p) {
        going = by(p, 2.6, 1.35);
        looking = p.getEyePosition();
        act(Act.COUNT);
        if (ticks == 10 * COUNT_STEP) beadsNow();
        if (ticks < 11 * COUNT_STEP && ticks % COUNT_STEP == 0) level().playSound(null, getX(), getY(), getZ(), Companion.sound(Voice.KNOCK), SoundSource.NEUTRAL, 0.25f, 1.2f + ticks * 0.006f);
        if (ticks == 11 * COUNT_STEP) {
            // One short, unless somebody loves it. Then the count comes out.
            boolean all = beads() > 10;
            feel(all ? Mood.HAPPY : Mood.SAD, 50);
            think(all ? Bubble.HEART : Bubble.WHAT, 50);
            say(all ? Voice.HAPPY : Voice.CURIOUS);
            if (all) burstOfLight(20);
            tell(all ? "eleven" : "one_short", called());
        }
        if (ticks > COUNT_LASTS) {
            begin(Doing.ABOUT);
            beadsNow();
        }
    }

    /** By a fire at night it goes back over its best and worst days, a picture at a time. */
    private void remember(ServerLevel level, ServerPlayer p) {
        if (spot == null || !still(5) || ticks / 55 >= mind.moments.size()) {
            begin(Doing.ABOUT);
            return;
        }
        Vec3 to = p.position().subtract(spot).multiply(1, 0, 1).normalize();
        // Across the fire from you, so you watch its face while it watches the flames.
        going = spot.add(to.scale(-1.3)).add(-to.z * 0.5, 0.25, to.x * 0.5);
        looking = spot;
        if (ticks % 55 == 1) {
            Mind.Moment m = mind.moments.get(ticks / 55);
            think(Bubble.ITEM, m.picture(), 50);
            feel(m.kind().mood, 50);
            say(m.kind().mood == Mood.SAD ? Voice.SAD : Voice.HUM, 0.4f);
        }
    }

    private void stay(ServerPlayer p) {
        going = spot;
        looking = p.getEyePosition();
        if (ticks % 400 == 399) think(Bubble.WHAT, 40);
    }

    private void visit(ServerPlayer p) {
        if (subject == null || !subject.isAlive() || ticks > 500) {
            begin(Doing.ABOUT);
            return;
        }
        double a = tickCount * 0.08;
        going = subject.position().add(Math.cos(a) * 1.4, 1.3, Math.sin(a) * 1.4);
        looking = subject.getEyePosition();
        if (ticks % 90 == 45) {
            say(Voice.GIGGLE);
            feel(Mood.HAPPY, 40);
        }
    }

    // ---- the forgetting ----

    /** Asked at the dark water. The first two times it only looks at you; the third is the end. */
    boolean askedToForget() {
        long now = level().getGameTime();
        if (now - forgetAskedAt > 400) forgets = 0;
        forgetAskedAt = now;
        forgets++;
        stopJob();
        begin(Doing.ABOUT);
        if (forgets == 1) {
            think(Bubble.WHAT, 60);
            feel(Mood.SURPRISED, 60);
            say(Voice.CURIOUS);
        } else if (forgets == 2) {
            think(Bubble.TEAR, 80);
            feel(Mood.SAD, 100);
            say(Voice.SAD, 1f);
        }
        return forgets >= 3;
    }

    void fade() {
        begin(Doing.FADE);
        act(Act.FADE);
        Mind.Moment last = mind.moments.isEmpty() ? null : mind.moments.getLast();
        if (last != null) think(Bubble.ITEM, last.picture(), 60);
        feel(Mood.SAD, 200);
        // The relic no longer knows it; it only has these few seconds.
        if (vessel != null) CompanionEvents.gone(vessel, this);
    }

    private void fading() {
        ServerPlayer p = owner();
        if (p != null) looking = p.getEyePosition();
        if (ticks == 40) say(Voice.HELLO, 0.6f);
        if (ticks == 70) mood(Mood.ASLEEP);
        if (ticks > 90) {
            say(Voice.KNOCK, 0.5f);
            burstOfLight(40);
            discard();
        }
    }

    // ---- what it isn't ----

    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void checkDespawn() {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
    @Override public boolean canBeAffected(MobEffectInstance effect) { return false; }
    @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
    @Override protected @Nullable SoundEvent getHurtSound(DamageSource source) { return null; }
    @Override protected @Nullable SoundEvent getDeathSound() { return null; }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.darktorch.eleventh");
    }

    // ---- for the game tests ----

    /** Here already, without the swirl. */
    void settle() {
        begin(Doing.ABOUT);
    }

    String doingNow() {
        return doing.name() + " for " + ticks + (jobAt < job.size() ? " on " + job.get(jobAt).toShortString() + " (" + jobAt + " of " + job.size() + ", worked " + jobWork + ") from " + blockPosition().toShortString() + (ghost ? " as a ghost" : "") : "");
    }
}
