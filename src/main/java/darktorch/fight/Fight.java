package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.SquareOn;
import darktorch.boss.Routines;
import darktorch.music.MusicNet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What the later bosses share. Each is one thing at a time (its act), says so to everyone's screen, and marks where a blow will land before
 * it does. Its numbers are in its file in {@code data/darktorch/boss_routines}, by the name it gives itself.
 *
 * <p>Its health can be more than the 1,024 the game allows: see {@link #pool}. It loses no more than a tenth of itself in two seconds, and
 * stops at the end of a form until it has changed.
 */
public abstract class Fight<A extends Enum<A>> extends Monster {
    /** A blow no shield stops. */
    public static final ResourceKey<DamageType> CRUSH = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("crush"));
    /** The most health the game gives anything. */
    public static final double GAME_MOST = 1024;

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Fight.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(Fight.class, EntityDataSerializers.INT);

    protected final A[] acts;
    /** Its name in its numbers, its music and its bar. */
    protected final String name;
    private final ServerBossEvent bar;
    private final Set<UUID> joined = new HashSet<>();
    /** Whom this act has hit already. */
    private final Set<UUID> struck = new HashSet<>();
    protected @Nullable Vec3 home;
    protected float homeYaw;
    @Nullable String lair;
    /** Ticks into what it's doing. */
    protected int since;
    private double pool, alone;
    private float lately;
    private int latelyFor, empty, stoppedCd;
    private int most = 1;
    /** Nothing runs near it for this long, in ticks, unless everybody who was there has died or gone a long way. Then it's all to do again. */
    private static final int STILL = 100;
    /** When it last looked who was there. The land stops with the last of them gone, and it with it, so it can't count for itself how long that is. */
    private long looked = -1;
    protected @Nullable UUID lastStruckBy;

    // ---- Client only ----
    private int began, wasAct = -1, before, beforeFor;

    protected Fight(EntityType<? extends Fight<A>> type, Level level, String name, Class<A> acts, BossEvent.BossBarColor colour) {
        super(type, level);
        this.acts = acts.getEnumConstants();
        this.name = name;
        bar = new ServerBossEvent(UUID.randomUUID(), getType().getDescription(), colour, BossEvent.BossBarOverlay.PROGRESS);
        bar.setVisible(false);
        xpReward = 60;
        setPersistenceRequired();
        if (level.isClientSide()) return;
        health(number("health", 600));
        Arena.ABOUT.add(this);
    }

    // ---- Its place ----

    /** The ground it's fought on, or null if it's fought wherever it's found. */
    public @Nullable Arena arena() {
        return null;
    }

    /** Whether a block is its own while it lives, and can't be dug or built on. */
    protected boolean keeps(BlockPos p) {
        return false;
    }

    /** Whether somebody may put a block there all the same. A fight that says so has to take it away again. */
    protected boolean lets(BlockPos p) {
        return false;
    }

    /** Whether somebody may take away a block that's there, because it's theirs and not the ground's. */
    protected boolean gives(BlockPos p) {
        return false;
    }

    /** Somebody has used their hand on a block of its own. Returns whether that's all that comes of it. */
    protected boolean touched(ServerLevel level, ServerPlayer by, BlockPos p) {
        return false;
    }

    /** Somebody has struck one of its blocks, whatever comes of it. */
    protected void hitsGround(ServerLevel level, ServerPlayer by, BlockPos p) {}

    /** What it mustn't walk into: where each stands, and how far round it to go. */
    protected List<Vec3> posts() {
        return List.of();
    }

    // ---- Its things ----

    /** Something of its own has been used for so many ticks on end. Returns whether that's done with. */
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        return false;
    }

    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        return false;
    }

    /** Something it threw has come down. */
    protected void lands(ServerLevel level, Prop what) {}

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, GAME_MOST).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.2).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    // ---- Its numbers ----

    protected double number(String key, double otherwise) {
        return Routines.get(name, key, otherwise);
    }

    protected int ticks(String key, int otherwise) {
        return (int) Math.round(number(key, otherwise));
    }

    /** What its health is worth. The entity's own health is this or 1,024, whichever is less, and each blow counts for so much less of it. */
    public double pool() {
        return pool;
    }

    private void health(double all) {
        alone = alone == 0 ? all : alone;
        float share = pool == 0 ? 1 : getHealth() / getMaxHealth();
        pool = all;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(darktorch.boss.BossHealth.attribute(all));
        setHealth(getMaxHealth() * share);
    }

    /** Makes it worth so much alone, for one that's more on some days than on others. What it has lost stays lost, as a share. */
    protected void worth(double all) {
        alone = all;
        health(all);
    }

    /** How much of it is left, from 1 to 0. */
    public float left() {
        return getHealth() / getMaxHealth();
    }

    /** Takes off, or puts back, so much of what it's worth. */
    protected void mend(double points) {
        setHealth((float) Math.min(getMaxHealth(), getHealth() + points * getMaxHealth() / pool));
    }

    // ---- What it's doing ----

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
        builder.define(FORM, 0);
    }

    public A act() {
        return acts[(entityData.get(ACT) & 255) % acts.length];
    }

    public void act(A to) {
        entityData.set(ACT, (entityData.get(ACT) >> 8) + 1 << 8 | to.ordinal());
        since = 0;
        struck.clear();
        getNavigation().stop();
    }

    public int form() {
        return entityData.get(FORM);
    }

    protected void form(int to) {
        entityData.set(FORM, to);
    }

    /** On a screen: how long it has been at this. */
    public float age(float partial) {
        return tickCount - began + partial;
    }

    /** On a screen: what it did before this, and for how long. */
    public A before() {
        return acts[before % acts.length];
    }

    public int beforeFor() {
        return beforeFor;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!ACT.equals(key) || entityData.get(ACT) == wasAct) return;
        before = wasAct < 0 ? 0 : wasAct & 255;
        beforeFor = tickCount - began;
        wasAct = entityData.get(ACT);
        began = tickCount;
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (home == null) home(position(), getYRot());
        since++;
        if (latelyFor > 0 && --latelyFor == 0) lately = 0;
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 80 * 80) up.put(p.getUUID(), p.onGround() ? 0 : up.getOrDefault(p.getUUID(), 0) + 1);
        stoppedCd--;
        crowd(level);
        fight(level);
    }

    /** One tick of the fight. */
    protected abstract void fight(ServerLevel level);

    /** Somebody has begun it, with whoever has joined. By default it does as it would have anyway. */
    public void begins(ServerLevel level) {}

    /** Does one thing now, by its name, for the tests and the film. */
    public void does(String what) {
        for (A a : acts) if (a.name().equals(what)) act(a);
    }

    /** Whose place this is, if it was put there by {@link Lairs}. Such a one isn't kept with the world: its place puts it back. */
    public void lair(String key) {
        lair = key;
    }

    /** Something about it that lasts, as a number, for as long as the world does. A boss with no lair of its own remembers nothing. */
    protected long recall(ServerLevel level, String what) {
        return lair == null ? 0 : Lairs.Ledger.of(level).get(lair + "#" + what);
    }

    protected void remember(ServerLevel level, String what, long value) {
        if (lair != null) Lairs.Ledger.of(level).gone(lair + "#" + what, value);
    }

    /** It's over, without its dying. */
    protected void beaten(ServerLevel level) {
        if (lair != null) Lairs.beaten(level, lair, number("days_away", 3));
        net.minecraft.world.entity.ExperienceOrb.award(level, position(), ticks("experience", 300));
        for (ServerPlayer p : fighters(level)) MusicNet.over(p, getId());
    }

    /** It has gone off, and won't be back for as long as if it had been beaten. */
    protected void away(ServerLevel level) {
        away(level, number("days_away", 3));
    }

    protected void away(ServerLevel level, double days) {
        if (lair != null) Lairs.beaten(level, lair, days);
    }

    /** Drops so many chests' worth of what's found in one kind of chest. */
    protected static void spills(ServerLevel level, String chest, Vec3 at, int times) {
        var all = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/" + chest)));
        var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, at).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (int k = 0; k < times; k++) for (var s : all.getRandomItems(with)) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, at.x, at.y, at.z, s));
    }

    @Override
    public boolean shouldBeSaved() {
        return lair == null && super.shouldBeSaved();
    }

    public void home(Vec3 at, float yaw) {
        home = at;
        homeYaw = yaw;
    }

    public @Nullable Vec3 home() {
        return home;
    }

    /** How far from its place somebody can go and still be in the fight. */
    protected double leash() {
        return number("leash", 48);
    }

    /** Everyone has gone, or died. */
    protected void alone(ServerLevel level) {
        setHealth(getMaxHealth());
        form(0);
        act(acts[0]);
        if (home != null) teleportTo(home.x, home.y, home.z);
    }

    /** How much of its bar is full. */
    protected float shown() {
        return left();
    }

    /** Which step of its music plays; see MusicDirector. */
    protected int music() {
        return 1;
    }

    /** Whether it has a bar and a song of its own. One of several has neither. */
    protected boolean barred() {
        return true;
    }

    /** Whether it shows a bar at all, music or no music. */
    protected boolean bars() {
        return true;
    }

    /** Whether somebody near it sees its bar. */
    protected boolean barred(ServerPlayer p) {
        return true;
    }

    /** What's written on its bar. */
    protected void calls(Component what) {
        bar.setName(what);
    }

    private void crowd(ServerLevel level) {
        long now = level.getGameTime(), away = looked < 0 ? 0 : now - looked;
        looked = now;
        if (away >= STILL && !joined.isEmpty()) {
            forgets(level);
            return;
        }
        List<ServerPlayer> all = fighters(level);
        if (all.size() > most && pool > 0) {
            most = all.size();
            health(alone * (1 + number("health_each", 0.5) * (most - 1)));
        }
        bar.setVisible(barred() && bars() && !joined.isEmpty());
        bar.setProgress(Math.clamp(shown(), 0, 1));
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 80 * 80 && barred(p)) bar.addPlayer(p);
        else bar.removePlayer(p);
        if (barred() && tickCount % 10 == 0) for (ServerPlayer p : all) MusicNet.fight(p, song(), getId(), true, music());
        if (joined.isEmpty()) return;
        empty = all.isEmpty() ? empty + 1 : 0;
        if (empty >= ticks("forgets", 200)) forgets(level);
    }

    /** They've been gone long enough that whoever comes now begins it again. */
    private void forgets(ServerLevel level) {
        empty = 0;
        joined.clear();
        most = 1;
        health(alone);
        alone(level);
    }

    /** For the tests: as if the land had stood still under it for so long. */
    public void stoodStill(int ticks) {
        looked -= ticks;
    }

    /** Its song, or none. */
    protected String song() {
        return MusicNet.QUIET;
    }

    // ---- Who it's fighting ----

    public void join(Player p) {
        if (Blows.fair(p)) joined.add(p.getUUID());
    }

    protected void leave(Player p) {
        joined.remove(p.getUUID());
        if (p instanceof ServerPlayer s) MusicNet.over(s, getId());
    }

    public boolean joined(Player p) {
        return joined.contains(p.getUUID());
    }

    /** Whoever's in it, alive and near enough. */
    public List<ServerPlayer> fighters(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        Vec3 from = home == null ? position() : home;
        for (ServerPlayer p : level.players()) if (joined.contains(p.getUUID()) && Blows.fair(p) && Math.min(p.distanceToSqr(from), p.distanceToSqr(this)) < leash() * leash()) out.add(p);
        return out;
    }

    /** Whoever struck it last, or else whoever's nearest. */
    protected @Nullable ServerPlayer foe(ServerLevel level) {
        ServerPlayer best = null;
        for (ServerPlayer p : fighters(level)) {
            if (p.getUUID().equals(lastStruckBy)) return p;
            if (best == null || p.distanceToSqr(this) < best.distanceToSqr(this)) best = p;
        }
        return best;
    }

    private final java.util.Map<UUID, Integer> up = new java.util.HashMap<>();

    /** How many ticks somebody has been off the ground. A jump is about twelve. */
    protected int up(Player p) {
        return up.getOrDefault(p.getUUID(), 0);
    }

    /** Off the ground, and not just jumping. */
    public static boolean aloft(Entity e) {
        if (e.onGround()) return false;
        BlockPos.MutableBlockPos at = e.blockPosition().mutable();
        for (int k = 0; k < 4; k++) if (!e.level().getBlockState(at.move(0, -1, 0)).getCollisionShape(e.level(), at).isEmpty()) return false;
        return true;
    }

    protected static boolean eats(LivingEntity e) {
        return e.isUsingItem() && e.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD);
    }

    // ---- Its blows ----

    protected void mark(ServerLevel level, Zone zone, int ticks) {
        FightNet.mark(level, zone, ticks, colour());
    }

    /** What colour its marks are. */
    protected int colour() {
        return 0xE8E4F4;
    }

    /** Everyone in a zone takes a blow, once an act, and goes flying so far. Returns whom it hit. */
    protected List<ServerPlayer> strike(ServerLevel level, Zone zone, double hearts, boolean shielded, double out, double up) {
        List<ServerPlayer> hit = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && zone.holds(p) && hit(level, p, hearts, shielded)) {
            Blows.push(p, p.position().subtract(position()), out, up);
            hit.add(p);
        }
        return hit;
    }

    /** One blow to one player, once an act. */
    protected boolean hit(ServerLevel level, LivingEntity to, double hearts, boolean shielded) {
        if (!struck.add(to.getUUID())) return false;
        boolean guards = shielded && to instanceof ServerPlayer && to.isBlocking();
        float had = to.getHealth() + to.getAbsorptionAmount();
        // A blow of its own isn't lost because something else had just landed.
        to.damageCooldownTime = 0;
        boolean landed = Blows.hit(level, shielded ? damageSources().mobAttack(this) : damageSources().source(CRUSH, this), to, hearts);
        if (guards && to.getHealth() + to.getAbsorptionAmount() >= had) {
            blocked(level, (ServerPlayer) to);
            return false;
        }
        return landed;
    }

    /** Somebody caught a blow on their shield. */
    protected void blocked(ServerLevel level, ServerPlayer p) {}

    /** Lets this act hit people it has already hit. */
    protected void again() {
        struck.clear();
    }

    protected boolean hitAnyone() {
        return !struck.isEmpty();
    }

    /** Their shield is knocked down for so long. */
    protected static void disarm(Player p, int ticks) {
        var shield = p.getItemBlockingWith();
        if (shield == null) return;
        p.getCooldowns().addCooldown(shield, ticks);
        p.stopUsingItem();
        p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1, 0.8f);
    }

    // ---- What it takes ----

    /** Below this share of its health it can't go until it has changed. 0 when there's nothing left to change into. */
    protected float floor() {
        return 0;
    }

    /** How much of a blow counts now. 0 is none of it. */
    protected double counts(DamageSource source) {
        return 1;
    }

    /** The most it can lose in two seconds, as a share. */
    protected double burst() {
        return number("burst", 0.1);
    }

    /** The most one blow can take off what it's worth, whatever it was struck with. 0 when only the two seconds count. */
    protected double single() {
        return number("blow_most", 0);
    }

    /** How long that counts for, in ticks. */
    protected int span() {
        return 40;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        // Nor by a wall it has come down against.
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING) || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return false;
        if (source.getEntity() instanceof ServerPlayer p) {
            join(p);
            lastStruckBy = p.getUUID();
        }
        double counts = counts(source);
        double lands = amount * counts, most = single();
        if (most > 0 && lands > most) {
            lands = most;
            stopped(level);
        }
        float worth = darktorch.boss.BossHealth.take(this, pool, (float) lands);
        float room = (float) Math.min(getMaxHealth() * burst() - lately, getHealth() - getMaxHealth() * floor());
        if (worth > room) {
            worth = Math.max(0, room);
            if (counts > 0) stopped(level);
        }
        if (worth <= 0) return false;
        float had = getHealth();
        boolean took = super.hurtServer(level, source, worth);
        lately += Math.max(0, had - getHealth());
        if (latelyFor == 0) latelyFor = span();
        return took;
    }

    /** Every boss says it the same way when a blow has done all it can: grey sparks and a dull knock, so that it's never taken for a fault. */
    private void stopped(ServerLevel level) {
        if (stoppedCd > 0) return;
        stoppedCd = 6;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, getX(), getY(0.6), getZ(), 24, getBbWidth() * 0.4, getBbHeight() * 0.25, getBbWidth() * 0.4, 0);
        level.playSound(null, getX(), getY(0.5), getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.7f, 0.5f);
    }

    // ---- Getting about ----

    protected void face(Vec3 at, float most) {
        Vec3 to = at.subtract(position());
        if (to.horizontalDistanceSqr() < 0.01) return;
        turn(Zone.yaw(to), most);
    }

    /** Faces it that way at once. */
    public void turn(float yaw) {
        turn(yaw, 360);
    }

    protected void turn(float yaw, float most) {
        setYRot(Mth.approachDegrees(getYRot(), yaw, most));
        yBodyRot = yHeadRot = getYRot();
    }

    protected Vec3 way() {
        return Vec3.directionFromRotation(0, getYRot());
    }

    /** Walks straight at a place, at so many blocks a tick. Returns whether it's there. */
    protected boolean walk(Vec3 to, double pace, float turns) {
        Vec3 left = to.subtract(position()).multiply(1, 0, 1);
        if (left.length() <= pace) {
            setDeltaMovement(0, getDeltaMovement().y, 0);
            return true;
        }
        face(to, turns);
        push(left.normalize(), pace);
        return false;
    }

    /** Walks to a place, round whatever of its own is in the way. */
    protected boolean goes(Vec3 to, double pace, float turns) {
        Vec3 left = to.subtract(position()).multiply(1, 0, 1);
        if (left.length() <= pace) return walk(to, pace, turns);
        Vec3 way = left.normalize();
        double most = left.length();
        for (Vec3 post : posts()) {
            Vec3 at = post.subtract(position()).multiply(1, 0, 1);
            double wide = post.y + getBbWidth() / 2, along = at.dot(way);
            Vec3 aside = at.subtract(way.scale(along));
            if (along <= 0 || along > most + 0.5 || at.length() > wide + 3 || aside.length() >= wide) continue;
            // Past it on whichever side is nearer.
            Vec3 off = aside.length() < 0.05 ? new Vec3(-way.z, 0, way.x) : aside.normalize().scale(-1);
            double close = Math.clamp((wide + 0.6 - at.length()) / 0.6, 0, 1);
            way = way.scale(1 - 0.9 * Math.max(close, 0.45)).add(off).normalize();
            if (at.length() < wide) way = way.add(at.normalize().scale(-0.4)).normalize();
            break;
        }
        turn(Zone.yaw(way), turns);
        push(way, pace);
        return false;
    }

    /** Moves it this tick, whichever way it faces. */
    protected void push(Vec3 way, double pace) {
        setDeltaMovement(way.x * pace, getDeltaMovement().y, way.z * pace);
    }

    protected void stand() {
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
    }

    /** Its feet go where it's put, and nothing slows them. */
    @Override
    public void travel(Vec3 input) {
        if (!(level() instanceof ServerLevel)) return;
        Vec3 go = getDeltaMovement();
        // Nothing else lifts it: not hot air, nor a blast, nor a bubble.
        if (!isNoGravity()) go = new Vec3(go.x, fall, go.z);
        move(net.minecraft.world.entity.MoverType.SELF, go);
        fall = onGround() && fall <= 0 ? -0.08 : Math.max(-2, fall - 0.08);
        setDeltaMovement(0, isNoGravity() ? 0 : fall, 0);
    }

    private double fall;

    /** Off the ground, at so many blocks a tick. */
    protected void leap(double up) {
        fall = up;
        setOnGround(false);
    }

    /** Hangs where it is, or lets go. */
    protected void hangs(boolean does) {
        setNoGravity(does);
        fall = 0;
    }

    /** Down to the ground under a place, or the place itself if there's none near. */
    protected static Vec3 ground(Level level, Vec3 at) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, at.y + 3, at.z).mutable();
        for (int k = 0; k < 14; k++, p.move(0, -1, 0)) {
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) return new Vec3(at.x, p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), at.z);
        }
        return at;
    }

    protected void sound(SoundEvent what, float loud, float pitch) {
        level().playSound(null, getX(), getY(0.5), getZ(), what, SoundSource.HOSTILE, loud, pitch);
    }

    // ---- The rest ----

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isPushable() {
        return false;
    }

    /** Nothing here can be put in a boat or a cart. */
    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    /** How long it takes to come down. */
    protected int dying() {
        return 40;
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < dying() || !(level() instanceof ServerLevel level) || isRemoved()) return;
        if (lair != null) Lairs.beaten(level, lair, number("days_away", 3));
        net.minecraft.world.entity.ExperienceOrb.award(level, position(), ticks("experience", 300));
        gone(level);
        remove(RemovalReason.KILLED);
    }

    /** The last of it. */
    protected void gone(ServerLevel level) {
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY(0.4), getZ(), 40, getBbWidth() * 0.5, getBbHeight() * 0.3, getBbWidth() * 0.5, 0.03);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) for (ServerPlayer p : fighters(level)) MusicNet.over(p, getId());
        bar.removeAllPlayers();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    public void setCustomName(@Nullable Component to) {
        super.setCustomName(to);
        if (bar != null) bar.setName(getDisplayName());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Form", form());
        out.putFloat("Left", left());
        if (home != null) {
            out.putDouble("HomeX", home.x);
            out.putDouble("HomeY", home.y);
            out.putDouble("HomeZ", home.z);
            out.putFloat("HomeYaw", homeYaw);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        form(in.getIntOr("Form", 0));
        double y = in.getDoubleOr("HomeY", Double.NaN);
        if (!Double.isNaN(y)) home(new Vec3(in.getDoubleOr("HomeX", 0), y, in.getDoubleOr("HomeZ", 0)), in.getFloatOr("HomeYaw", 0));
        // Its numbers may have changed since, and it's alone now.
        alone = pool = 0;
        health(number("health", 600));
        setHealth(getMaxHealth() * Math.clamp(in.getFloatOr("Left", 1), 0.01f, 1));
    }
}
