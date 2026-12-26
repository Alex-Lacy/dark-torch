package darktorch.fight;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.Abyss;
import darktorch.abyss.PitchBlock;
import darktorch.abyss.Tiferet;
import darktorch.abyss.kin.MalkuthMobs;
import darktorch.abyss.mob.Blows;
import darktorch.music.MusicDirector;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Lilith, the Monarch of the Void (malkuth-fights.md section 1). One person fights her, whoever called her; whoever stood by burns as a
 * candle at the rim. Only what a light reaches can be hurt, and she puts the lights out. A light is something this fight counts, never the
 * game's own light: a flame in the hand, a candle, a river set burning, a lantern one of hers carries, what she has eaten, and at the last
 * the gem in her crown.
 */
public class Lilith extends Fight<Lilith.Act> {
    public enum Act {
        WAITS, COMES,
        SITS, POINTS, PINCHES, BECKONS, BOTH, DISMISSES, CROWNS, CLAPS, UNVEILS,
        WALKS, REACHES, TAKES, SWEEPS, HIGH, BLOWS, LABOURS, EMBRACES, TENDS, MOURNS, CHANGES,
        CIRCLES, STOOPS, GLIDES, PERCHES, PELLETS, LISTENS
    }

    /** What was laid on the altar. Whoever offers less than one of their own may run from her and live. */
    public enum Offering {
        PLAYER, VILLAGER, RAM, SHEEP
    }

    public enum End {
        WON, DIED, FLED, LATE
    }

    /** What comes of it for whoever was offered, and for what they were carried in. */
    public interface Ends {
        void of(ServerLevel level, Lilith her, End how, @Nullable ServerPlayer caller);

        /** What rolls to whoever beat her. */
        default ItemStack crown() {
            return ItemStack.EMPTY;
        }
    }

    public static final int COMES = 220, AGAIN = 120, LOCKS = 20, POINT = 40, POINTED = 60, PINCH = 14, BECKON = 20, DISMISS = 16, CROWN = 40, CLAP = 20, UNVEIL = 80;
    public static final int REACH_LOCKS = 12, REACH = 20, RESTS = 50, TAKE = 22, HOLDS = 30, SWEEP = 30, BLOW = 30, LABOUR = 120, EMBRACE = 24, STOOPS_OVER = 100, CHANGE = 120;
    public static final int STRIP = 30, LOW = 50, LOWER = 80, GLIDE = 20, PERCH = 30, TURN = 200, PELLET = 24, LISTEN = 100, DYING = 136;
    /** How far out the candles stand, and how far is running away. */
    public static final double RIM = 32, AWAY = 64;
    /** From her seat to the altar. */
    static final double SEAT = 14.5;
    /** How far the hand and the candle light. The rest are in {@link Kind}. */
    private static final double TALL = 4;
    /** Her parts, by the bits they're told apart by. */
    public static final int SKIRT = 0, LEFT = 1, RIGHT = 2, BREAST = 3, HEAD = 4;
    /** A candle's state: out for good, burning, smouldering, or flaring. How tall it stands is above that. */
    public static final int DEAD = 0, BURNS = 1, SMOULDERS = 2, FLARES = 3;

    /** What's lit, a bit for each part; which of three ways she dismisses somebody; whether she's bent over a light; whether her head is low. */
    private static final EntityDataAccessor<Integer> NOTE = SynchedEntityData.defineId(Lilith.class, EntityDataSerializers.INT);
    /** Where her look starts from, in degrees, and which way round it goes. How dim the coal is, in hundredths. */
    private static final EntityDataAccessor<Integer> LOOKS = SynchedEntityData.defineId(Lilith.class, EntityDataSerializers.INT), COAL = SynchedEntityData.defineId(Lilith.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Float> FLOOR = SynchedEntityData.defineId(Lilith.class, EntityDataSerializers.FLOAT);

    enum Kind {
        FLAME(7), CANDLE(8), PITCH(5), LANTERN(7), GEM(6), STUB(6);

        final double out;

        Kind(double out) {
            this.out = out;
        }
    }

    /** One light: where its foot is, how far it goes sideways, and whose it is. */
    record Shine(Kind kind, Vec3 at, double out, @Nullable Object of) {
        Vec3 flame() {
            return at.add(0, 1.1, 0);
        }
    }

    static final class Candle {
        final Prop shown;
        final @Nullable UUID who;
        final String name;
        int state = BURNS, smoulders, flared;
        boolean relit, asks;

        Candle(Prop shown, @Nullable UUID who, String name) {
            this.shown = shown;
            this.who = who;
            this.name = name;
        }

        boolean burning() {
            return state == BURNS || state == FLARES;
        }
    }

    private @Nullable UUID caller;
    private Offering offering = Offering.VILLAGER;
    private @Nullable Ends ends;
    /** How far her seat is over the floor, and how high the floor is. */
    private double raised, floorY = Double.NaN;
    private int comes = COMES, clock, far, dark;
    private boolean over, felled;
    private @Nullable ItemEntity crown;

    private boolean out;
    private int catches;
    private final List<Candle> candles = new ArrayList<>();
    private final List<Prop> pitch = new ArrayList<>(), stubs = new ArrayList<>();
    private final List<Mob> children = new ArrayList<>();
    private final Set<BlockPos> placed = new HashSet<>();
    private final Prop[] parts = new Prop[5];
    private @Nullable Prop eye, coal;
    private final java.util.Map<Prop, Candle> thieves = new java.util.HashMap<>();
    private List<Shine> shines = List.of();

    private float was = 1;
    private double insult, lost, labour, wounds;
    private int dismissed, pinchRest, lastPoint, rest, misses, reaches, pressed, still, shielding, palm, births, humRest, high, folded, stooped, stoops, boards, owed;
    private long boardRest;
    private boolean tending, freed, holding, onLight;
    private Act last = Act.WAITS, lastButOne = Act.WAITS;
    private Vec3 aim = Vec3.ZERO, line = Vec3.ZERO, from = Vec3.ZERO, stood = Vec3.ZERO;
    private float aimYaw;
    private @Nullable Object goal;
    /** Whose hand the blow is going to: how much it counts for. */
    private double by;

    public Lilith(EntityType<? extends Lilith> type, Level level) {
        super(type, level, "lilith", Act.class, BossEvent.BossBarColor.PURPLE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NOTE, 0).define(LOOKS, 0).define(COAL, 100).define(FLOOR, 0f);
    }

    // ---- Where, and who ----

    /** Hers, if she's anywhere in that world and it isn't over. */
    public static @Nullable Lilith in(Level level) {
        if (level.isClientSide()) return null;
        for (Fight<?> f : Arena.ABOUT) if (f instanceof Lilith l && !l.isRemoved() && l.level() == level && l.act() != Act.WAITS) return l;
        return null;
    }

    /** Whether what somebody carries has been put out by her. */
    public static boolean snuffed(Player p) {
        return in(p.level()) instanceof Lilith l && p.getUUID().equals(l.caller) && (l.out || l.form() == 2);
    }

    /** Whether the pitch here has gone out for as long as she's up. */
    public static boolean cold(ServerLevel level, BlockPos at) {
        if (!(in(level) instanceof Lilith l) || at.distToCenterSqr(l.middle()) > 200 * 200) return false;
        for (Prop p : l.pitch) if (at.distToCenterSqr(p.position()) < 3.6 * 3.6) return false;
        return true;
    }

    /** She's called to a seat, by one player. What burns nearby goes out for them all. */
    public static @Nullable Lilith called(ServerLevel level, Vec3 seat, float yaw, double raised, ServerPlayer by, Offering what, boolean again, Ends ends) {
        if (in(level) != null) return null;
        Lilith l = Fights.place(level, FightMobs.LILITH.get(), seat, yaw);
        if (l == null) return null;
        l.raised = raised;
        l.offering = what;
        l.ends = ends;
        if (again) l.comes = AGAIN;
        l.join(by);
        l.begins(level);
        return l;
    }

    @Override
    public void join(Player p) {
        // One, and only the first.
        if (caller == null && Blows.fair(p)) caller = p.getUUID();
        if (p.getUUID().equals(caller)) super.join(p);
    }

    public @Nullable ServerPlayer caller(ServerLevel level) {
        return caller != null && level.getServer().getPlayerList().getPlayer(caller) instanceof ServerPlayer p ? p : caller != null && level.getPlayerByUUID(caller) instanceof ServerPlayer q ? q : null;
    }

    /** Who's fighting her, if they still are. */
    private @Nullable ServerPlayer one(ServerLevel level) {
        return caller(level) instanceof ServerPlayer p && p.level() == level && Blows.fair(p) ? p : null;
    }

    private Vec3 ahead() {
        return Vec3.directionFromRotation(0, homeYaw);
    }

    public double floorY() {
        return floorY;
    }

    /** The altar, on the floor. */
    public Vec3 middle() {
        Vec3 at = home == null ? position() : home.add(ahead().scale(SEAT));
        return new Vec3(at.x, floorY, at.z);
    }

    /** A place on the floor under or over here. */
    private Vec3 floor(Vec3 at) {
        return ground(level(), new Vec3(at.x, floorY, at.z));
    }

    /** Anywhere within the rim, or the nearest place that is. */
    private Vec3 within(Vec3 at, double most) {
        Vec3 off = at.subtract(middle()).multiply(1, 0, 1);
        return off.length() <= most ? at : middle().add(off.normalize().scale(most)).add(0, at.y - floorY, 0);
    }

    @Override
    protected boolean keeps(BlockPos p) {
        if (act() == Act.WAITS || home == null || placed.contains(p)) return false;
        Vec3 off = Vec3.atCenterOf(p).subtract(middle());
        return off.horizontalDistance() < AWAY && off.y > -12 && off.y < 40;
    }

    /** They can build, until she sweeps it away. */
    @Override
    protected boolean lets(BlockPos p) {
        if (!over) placed.add(p.immutable());
        return true;
    }

    @Override
    protected boolean touched(ServerLevel level, ServerPlayer p, BlockPos at) {
        if (!(level.getBlockState(at).getBlock() instanceof PitchBlock) || !p.getUUID().equals(caller) || form() == 2) return false;
        ItemStack in = p.getMainHandItem();
        if (!in.is(Items.FLINT_AND_STEEL) && !in.is(Items.FIRE_CHARGE) && !flame(p)) return false;
        if (in.is(Items.FLINT_AND_STEEL)) in.hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        lights(level, Vec3.atBottomCenterOf(at));
        return true;
    }

    /** Six blocks of a river burn for a while. */
    public void lights(ServerLevel level, Vec3 at) {
        for (Prop p : pitch) if (p.position().distanceTo(at) < 3) {
            p.until = tickCount + ticks("pitch", 500);
            return;
        }
        Prop p = Prop.put(level, this, "pitch", at.add(0, 0.5, 0), 0, 0.1, 0.1);
        p.until = tickCount + ticks("pitch", 500);
        pitch.add(p);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.4f, 0.7f);
    }

    // ---- What's lit ----

    private boolean flame(@Nullable Player p) {
        return p != null && !out && form() < 2 && Tiferet.carriesLight(p);
    }

    /** Whoever fights her has a light in their hand and it's burning. */
    public boolean burning(ServerPlayer p) {
        return flame(p);
    }

    public int candlesLit() {
        int n = 0;
        for (Candle c : candles) if (c.burning()) n++;
        return n;
    }

    /** How far up a light goes, and down. Every candle is a little more of her that can be seen. */
    public double tall() {
        return TALL + 0.5 * Math.min(8, candlesLit());
    }

    /** Whether any light there is reaches a place. */
    public boolean lit(Vec3 at) {
        double tall = tall();
        for (Shine s : shines) {
            double x = at.x - s.at.x, z = at.z - s.at.z, y = at.y - s.at.y;
            if (x * x + z * z <= s.out * s.out && Math.abs(y) <= (s.kind == Kind.GEM ? s.out : tall)) return true;
        }
        return false;
    }

    private void count(ServerLevel level, @Nullable ServerPlayer p) {
        List<Shine> all = new ArrayList<>();
        if (flame(p)) all.add(new Shine(Kind.FLAME, p.position(), Kind.FLAME.out, p));
        for (Candle c : candles) if (c.burning()) all.add(new Shine(Kind.CANDLE, c.shown.position(), c.state == FLARES ? number("flare", 14) : Kind.CANDLE.out, c));
        for (Prop s : pitch) all.add(new Shine(Kind.PITCH, s.position(), Kind.PITCH.out + 1, s));
        for (Mob m : children) if (m.isAlive() && m instanceof MalkuthMobs.LampBearer) all.add(new Shine(Kind.LANTERN, m.position(), Kind.LANTERN.out, m));
        for (Prop s : stubs) all.add(new Shine(Kind.STUB, s.position(), Kind.STUB.out, s));
        if (form() == 2) all.add(new Shine(Kind.GEM, head(), Kind.GEM.out, null));
        shines = all;
    }

    private void puff(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 8, 0.12, 0.2, 0.12, 0.01);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 2, 0.7f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.5f, 1.7f);
    }

    /** Puts one light out. Before the last of her she never takes the last candle. Returns whether it went. */
    private boolean dims(ServerLevel level, Shine s) {
        switch (s.kind) {
            case FLAME -> {
                if (out) return false;
                out = true;
                catches = 0;
            }
            case CANDLE -> {
                Candle c = (Candle) s.of;
                if (!c.burning() || form() < 2 && candlesLit() < 2) return false;
                c.state = form() == 2 ? DEAD : SMOULDERS;
                c.smoulders = ticks("smoulders", 400);
            }
            case PITCH -> {
                pitch.remove((Prop) s.of);
                ((Prop) s.of).discard();
            }
            case LANTERN -> ((Mob) s.of).discard();
            case STUB -> {
                stubs.remove((Prop) s.of);
                ((Prop) s.of).discard();
            }
            default -> {
                return false;
            }
        }
        puff(level, s.flame());
        shines = shines.stream().filter(o -> o != s).toList();
        return true;
    }

    private int dimsAll(ServerLevel level, Zone in) {
        int n = 0;
        for (Shine s : List.copyOf(shines)) {
            double y = s.flame().y - in.at().y;
            if (s.kind != Kind.GEM && in.holds(s.at, 0.3) && y > -in.below() && y < in.above() && dims(level, s)) n++;
        }
        return n;
    }

    /** What the lights do by themselves: a flame catches from another, a candle smoulders out, a river burns down. */
    private void burn(ServerLevel level, @Nullable ServerPlayer p) {
        if (p != null && out && form() < 2) {
            boolean near = Tiferet.carriesLight(p) && shines.stream().anyMatch(s -> s.kind != Kind.FLAME && s.at.distanceTo(p.position()) < (s.kind == Kind.PITCH ? 4.2 : 2.4));
            catches = near ? catches + 1 : 0;
            if (near && catches % 4 == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, p.getX(), p.getY(1), p.getZ(), 2, 0.3, 0.2, 0.3, 0.01);
            if (catches >= ticks("catches", 20)) kindles(level, p);
        }
        for (Candle c : candles) {
            if (c.state == SMOULDERS) {
                if (--c.smoulders <= 0) c.state = DEAD;
                else if (tickCount % 10 == 0) level.sendParticles(ParticleTypes.SMOKE, c.shown.getX(), c.shown.getY() + 1.5, c.shown.getZ(), 2, 0.05, 0.1, 0.05, 0.005);
                if (!c.relit && flame(p) && p.distanceTo(c.shown) < 1.9) relights(level, c);
            }
            if (c.burning()) {
                c.state = c.asks && c.flared < ticks("flares", 1200) ? FLARES : BURNS;
                if (c.state == FLARES) c.flared++;
            }
            c.shown.state(c.state | tallness(c) << 4);
        }
        pitch.removeIf(s -> {
            if (tickCount < s.until) return false;
            puff(level, s.position());
            s.discard();
            return true;
        });
        stubs.removeIf(s -> {
            if (tickCount < s.until) return false;
            puff(level, s.position());
            s.discard();
            return true;
        });
        // The dark won't have a light that nobody carries.
        placed.removeIf(b -> {
            BlockState s = level.getBlockState(b);
            if (s.isAir()) return true;
            if (tickCount % 10 != 0 || s.getLightEmission(level, b) <= 0) return false;
            level.destroyBlock(b, true);
            puff(level, Vec3.atCenterOf(b));
            return true;
        });
    }

    private void kindles(ServerLevel level, ServerPlayer p) {
        out = false;
        catches = 0;
        level.playSound(null, p.getX(), p.getY(1), p.getZ(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1, 1);
        level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY(1), p.getZ(), 10, 0.3, 0.2, 0.3, 0.02);
    }

    /** A smouldering candle catches again, once. */
    private void relights(ServerLevel level, Candle c) {
        c.relit = true;
        c.state = BURNS;
        level.playSound(null, c.shown.getX(), c.shown.getY() + 1, c.shown.getZ(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.HOSTILE, 1.4f, 1.1f);
    }

    /** From 10 for a whole one down to 3 for one that has flared for as long as it can. */
    private int tallness(Candle c) {
        return 10 - (int) (7.0 * c.flared / Math.max(1, ticks("flares", 1200)));
    }

    /** Somebody who sees from a candle asks it to burn higher, or stops asking. */
    public void flare(UUID who, boolean on) {
        for (Candle c : candles) if (who.equals(c.who)) c.asks = on;
    }

    /** One more candle at the rim, for somebody who stood by. */
    public void candle(ServerLevel level, @Nullable ServerPlayer friend, String name) {
        // The rivers leave by the corners, so the candles stand between them.
        int k = candles.size(), side = k % 4, along = k / 4;
        double a = Math.toRadians(homeYaw + 90 * (side == 0 ? 1 : side == 1 ? 3 : side == 2 ? 2 : 0) + (along == 0 ? 0 : (along + 1) / 2 * (along % 2 == 0 ? -14 : 14)) + (side == 2 || side == 3 ? 16 : 0));
        Vec3 at = middle().add(-Math.sin(a) * RIM, 0, Math.cos(a) * RIM);
        at = floor(at);
        Prop p = Prop.put(level, this, "candle", at, 0, 0.7, 1.5);
        if (!name.isEmpty()) p.setCustomName(net.minecraft.network.chat.Component.literal(name));
        Candle c = new Candle(p, friend == null ? null : friend.getUUID(), name);
        p.state(BURNS | 10 << 4);
        candles.add(c);
        // Over the flame, even when it flares, or it would be all they saw.
        if (friend != null) Watch.hold(friend, sees(level, at.add(0, 3.3, 0)));
    }

    /** Somewhere to look on from. */
    private Prop sees(ServerLevel level, Vec3 at) {
        Vec3 to = middle().add(0, 2.5, 0).subtract(at);
        Prop p = Prop.put(level, this, "eye", at, Zone.yaw(to), 0.05, 0.05);
        p.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        return p;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer p, int held) {
        for (Candle c : candles) if (c.shown == what && c.state == SMOULDERS && !c.relit && flame(p)) {
            relights(level, c);
            return true;
        }
        return false;
    }

    private static int slab(Entity e) {
        return darktorch.abyss.Slabs.slabAt(e.getBlockX(), e.getBlockZ());
    }

    /** What the floor's mobs and everybody else on it do while she's up. */
    private void others(ServerLevel level) {
        if (level.dimension() != Abyss.LEVEL || tickCount % 5 != 0) return;
        for (ServerPlayer p : List.copyOf(level.players())) {
            if (p.getUUID().equals(caller) || Watch.watches(p) || slab(p) != AbyssMap.MALKUTH || !Blows.fair(p)) continue;
            if (eye == null || eye.isRemoved()) eye = sees(level, middle().add(ahead().yRot((float) Math.PI / 2).scale(27)).add(0, 9, 0));
            Watch.hold(p, eye);
        }
        if (tickCount % 20 != 0) return;
        List<Entity> gone = new ArrayList<>();
        for (Entity e : level.getAllEntities()) if (e instanceof Mob m && e instanceof Enemy && !(e instanceof Fight<?>) && !children.contains(m) && !m.hasCustomName() && slab(e) == AbyssMap.MALKUTH) gone.add(e);
        gone.forEach(Entity::discard);
    }

    private void wrecks(ServerLevel level) {
        if (tickCount % 10 != 0) return;
        for (Entity e : level.getEntities(this, new AABB(middle(), middle()).inflate(RIM + 8, 30, RIM + 8), e -> e instanceof net.minecraft.world.entity.vehicle.VehicleEntity)) {
            e.ejectPassengers();
            level.sendParticles(ParticleTypes.POOF, e.getX(), e.getY(0.5), e.getZ(), 12, 0.5, 0.3, 0.5, 0.02);
            e.discard();
        }
    }

    // ---- The course of it ----

    @Override
    public void begins(ServerLevel level) {
        if (home == null || act() != Act.WAITS || one(level) == null) return;
        floorY = raised > 0 ? home.y - raised : home.y;
        entityData.set(FLOOR, (float) floorY);
        // While she comes, this says for how long.
        entityData.set(LOOKS, comes);
        act(Act.COMES);
        coal = Prop.put(level, this, "coal", middle().add(0, raised > 0 ? 4 : 0, 0), 0, 0.1, 0.1);
        ServerPlayer mine = one(level);
        for (ServerPlayer p : List.copyOf(level.players())) if (p != mine && Blows.fair(p) && p.distanceTo(mine) < number("friends", 32) && candles.size() < 12) candle(level, p, p.getGameProfile().name());
    }

    /** For the tests and the film, besides an act's own name: so many candles, or one of her changes. */
    @Override
    public void does(String what) {
        if (what.startsWith("CANDLES")) {
            for (int k = Integer.parseInt(what.substring(7)); k > 0; k--) candle((ServerLevel) level(), null, "");
            return;
        }
        if (what.equals("MOTHER") || what.equals("MONARCH")) {
            boolean last = what.equals("MONARCH");
            setHealth(getMaxHealth() * (last ? 0.3f : 0.88f));
            was = left();
            if (last) monarch();
            else mother();
            return;
        }
        if (what.equals("ENDS")) {
            setHealth(getMaxHealth() * 0.004f);
            was = left();
            return;
        }
        if (what.equals("PERCHES")) looks();
        super.does(what);
    }

    @Override
    protected void fight(ServerLevel level) {
        if (act() == Act.WAITS) {
            stand();
            turn(homeYaw);
            return;
        }
        if (over) return;
        ServerPlayer p = one(level);
        if (Double.isNaN(floorY)) floorY = home.y;
        others(level);
        wrecks(level);
        if (caller(level) == null) {
            finish(level, End.FLED);
            return;
        }
        if (p == null) {
            finish(level, caller(level).isAlive() && caller(level).level() == level ? End.FLED : caller(level).isAlive() ? End.FLED : End.DIED);
            return;
        }
        if (act() != Act.COMES) clock++;
        int lasts = ticks("lasts", 24000);
        entityData.set(COAL, Math.clamp(100 - (int) (100L * clock / lasts), 0, 100));
        if (coal != null) coal.state(coal());
        if (clock >= lasts) {
            finish(level, End.LATE);
            return;
        }
        far = p.position().subtract(middle()).horizontalDistance() > AWAY ? far + 1 : 0;
        if (far > 0 && far % 20 == 1) p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.lilith.far", (ticks("runs", 200) - far) / 20 + 1));
        if (far >= ticks("runs", 200)) {
            finish(level, End.FLED);
            return;
        }
        count(level, p);
        burn(level, p);
        kids(level, p);
        owls(level, p);
        heals(level);
        // What she has lost since the last tick.
        double now = Math.max(0, was - left()) * pool();
        was = left();
        lost = now;
        if (form() == 0 && act() != Act.UNVEILS) insult += now;
        if (form() == 1) labour += now;
        wounds += now;
        // Struck hard, and her crown's over her eyes for a moment.
        if (form() == 0 && now >= number("slips", 14) && tickCount >= slipped + 60) {
            slipped = tickCount;
            level.broadcastEntityEvent(this, SLIPS);
            sound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.4f, 1.3f);
        }
        pinchRest--;
        humRest--;
        rest--;
        dark = shines.isEmpty() ? dark + 1 : 0;
        // Standing about, or behind a shield.
        still = p.position().distanceTo(stood) < 0.6 ? still + 1 : 0;
        if (still == 0) stood = p.position();
        shielding = p.isBlocking() ? shielding + 1 : 0;
        folds(level, p);
        if (form() == 0 && left() <= floor() + 0.0005 && act() != Act.UNVEILS) act(Act.UNVEILS);
        if (form() == 1 && left() <= floor() + 0.0005 && act() != Act.CHANGES) changes(level);
        switch (act()) {
            case COMES -> rises(level);
            case SITS -> sits(level, p);
            case POINTS -> points(level, p);
            case PINCHES -> pinches(level, p);
            case BECKONS, BOTH -> beckons(level, p);
            case DISMISSES -> dismisses(level, p);
            case CROWNS -> {
                if (form() == 0) seated();
                else stand();
                if (since == 6) sound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.5f, 0.7f);
                if (since >= CROWN) next(10);
            }
            case CLAPS -> claps(level, p);
            case UNVEILS -> unveils(level);
            case WALKS -> walks(level, p);
            case REACHES -> reaches(level, p);
            case TAKES -> takes(level, p);
            case SWEEPS, HIGH -> sweeps(level, p);
            case BLOWS -> blows(level, p);
            case LABOURS -> labours(level, p);
            case EMBRACES -> embraces(level, p);
            case TENDS -> tends(level, p);
            case MOURNS -> {
                stand();
                if (since % 6 == 1 && since < 18) level.playSound(null, getX(), getY() + 5, getZ(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 1.6f, new float[] {0.71f, 0.84f, 0.63f}[since / 6]);
                if (since >= 18) next(rest);
            }
            case CHANGES -> changing(level);
            case CIRCLES -> circles(level, p);
            case STOOPS -> stoops(level, p);
            case GLIDES -> glides(level, p);
            case PERCHES -> perches(level, p);
            case PELLETS -> pellets(level, p);
            case LISTENS -> listens(level);
            default -> {}
        }
        limbs(level);
    }

    /** What she does between one thing and the next. */
    private void next(int wait) {
        rest = wait;
        act(form() == 0 ? Act.SITS : form() == 1 ? Act.WALKS : Act.CIRCLES);
    }

    private void chosen(Act what) {
        lastButOne = last;
        last = what;
        act(what);
    }

    /** Nothing three times running. */
    private boolean stale(Act what) {
        return last == what && lastButOne == what;
    }

    /** One of these, by how likely each is. */
    private @Nullable Act pick(Object... each) {
        int all = 0;
        for (int k = 0; k < each.length; k += 2) if (!stale((Act) each[k])) all += (int) each[k + 1];
        if (all <= 0) return null;
        int at = getRandom().nextInt(all);
        for (int k = 0; k < each.length; k += 2) if (!stale((Act) each[k]) && (at -= (int) each[k + 1]) < 0) return (Act) each[k];
        return null;
    }

    private void seated() {
        stand();
        turn(homeYaw);
        if (home != null) setPos(home);
    }

    private void rises(ServerLevel level) {
        seated();
        int left = comes - since;
        // The fires go out from a long way off inward, and then there's a hand on the edge of the last.
        if (left > 60 && since % 7 == 1) {
            double a = getRandom().nextDouble() * Math.PI * 2, d = 6 + 90.0 * (left - 60) / comes;
            Vec3 at = middle().add(Math.cos(a) * d, 1, Math.sin(a) * d);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 5, 0.5f + 0.2f * getRandom().nextFloat());
        }
        if (left == 60) level.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_LISTENING, SoundSource.HOSTILE, 3, 0.5f);
        if (left <= 60) smoke(level, home.add(ahead().scale(2.6 * left / 60)), 8, 0.4);
        if (left == 1) sound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 2, 0.6f);
        if (left <= 0) next(30);
    }

    private static void smoke(ServerLevel level, Vec3 at, int many, double wide) {
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 0.2, at.z, many, wide, 0.3, wide, 0.01);
    }

    // ---- The Handmaid ----

    private void sits(ServerLevel level, ServerPlayer p) {
        seated();
        // An insult doesn't wait.
        if (insult >= number("insult", 110)) {
            insult -= number("insult", 110);
            variant(dismissed++ % 3);
            act(Act.DISMISSES);
            return;
        }
        if (pinchRest <= 0 && eats(p)) {
            act(Act.PINCHES);
            return;
        }
        if (rest > 0) return;
        if (dark >= ticks("vain", 200)) {
            act(Act.CLAPS);
            return;
        }
        if (pinchRest <= 0 && near(number("pinch_near", 4)) != null) {
            act(Act.PINCHES);
            return;
        }
        boolean holds = !p.getOffhandItem().isEmpty();
        Act a = pick(Act.POINTS, pointsAt() == null ? 0 : 3 + shines.size(), Act.BECKONS, holds ? p.getOffhandItem().has(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS) ? 6 : 3 : 0, Act.BOTH, holds && candlesLit() > 1 ? 3 : 0);
        if (a != null) chosen(a);
        else rest = 10;
    }

    /** The nearest light to her, within so far. */
    private @Nullable Shine near(double within) {
        return shines.stream().filter(s -> s.kind != Kind.GEM && s.at.subtract(position()).horizontalDistance() <= within).min(Comparator.comparingDouble(s -> s.at.distanceToSqr(position()))).orElse(null);
    }

    /** By turns the nearest and the brightest, and never the only candle there is. */
    private @Nullable Shine pointsAt() {
        var all = shines.stream().filter(s -> s.kind != Kind.GEM && !(s.kind == Kind.CANDLE && candlesLit() < 2));
        return lastPoint % 2 == 0 ? all.min(Comparator.comparingDouble(s -> s.at.distanceToSqr(position()))).orElse(null)
                : all.max(Comparator.<Shine>comparingDouble(s -> s.out).thenComparingDouble(s -> -s.at.distanceToSqr(position()))).orElse(null);
    }

    private Vec3 finger() {
        return position().add(0, 1.35, 0);
    }

    private void points(ServerLevel level, ServerPlayer p) {
        stand();
        if (since == 1) {
            Shine s = pointsAt();
            lastPoint++;
            if (s == null) {
                next(10);
                return;
            }
            goal = s.of;
            aim = s.flame();
        }
        if (since <= LOCKS) {
            for (Shine s : shines) if (s.of == goal) aim = s.flame();
            face(aim, 12);
        }
        if (since == LOCKS) {
            line = aim.subtract(finger()).normalize();
            sound(SoundEvents.CANDLE_HIT, 2, 0.5f);
            mark(level, Zone.lane(new Vec3(getX(), floorY, getZ()), Zone.yaw(line), 44, 0.8), POINT - LOCKS);
        }
        if (since > LOCKS && since < POINT && since % 2 == 0) thread(level, 44, ParticleTypes.ASH, 3);
        if (since == POINT) {
            // The first thing in its way: a light, or a block somebody put there, which it eats.
            for (double d = 0.6; d < 46; d += 0.4) {
                Vec3 at = finger().add(line.scale(d));
                BlockPos b = BlockPos.containing(at);
                if (placed.contains(b) && !level.getBlockState(b).getCollisionShape(level, b).isEmpty()) {
                    level.destroyBlock(b, true);
                    placed.remove(b);
                    break;
                }
                Shine hit = null;
                for (Shine s : shines) if (s.flame().distanceTo(at) < 1.1) hit = s;
                if (hit != null && dims(level, hit)) break;
            }
            thread(level, 44, ParticleTypes.SQUID_INK, 1);
            sound(SoundEvents.CANDLE_EXTINGUISH, 3, 0.5f);
        }
        if (since >= POINTED) next(ticks("rests", 50));
    }

    private void thread(ServerLevel level, double far, ParticleOptions of, int each) {
        for (double d = 1; d < far; d += each) {
            Vec3 at = finger().add(line.scale(d));
            level.sendParticles(of, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0);
        }
    }

    private boolean eats(ServerPlayer p) {
        return p.isUsingItem() && p.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && p.position().subtract(position()).horizontalDistance() < number("pinch_near", 4) + 0.6;
    }

    /** When her crown last slipped, as whoever's drawing her counts it too. */
    private int slipped = -99;
    private static final byte SLIPS = 91;

    /** How long ago that was. */
    public int slipped() {
        return tickCount - slipped;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SLIPS) slipped = tickCount;
        else super.handleEntityEvent(id);
    }

    private void pinches(ServerLevel level, ServerPlayer p) {
        stand();
        Shine s = near(4.6);
        // Whoever eats at her table loses the mouthful, and their light with it if they have one.
        if (eats(p)) face(p.position(), 14);
        else if (s != null) face(s.at, 14);
        if (lost > 0) {
            pinchRest = ticks("pinch_rests", 90);
            sound(SoundEvents.CANDLE_HIT, 1.4f, 0.6f);
            next(14);
            return;
        }
        if (since == PINCH && eats(p)) {
            p.stopUsingItem();
            level.playSound(null, p.getX(), p.getEyeY(), p.getZ(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 1.2f, 0.7f);
        }
        if (since == PINCH && s != null) dims(level, s);
        if (since >= PINCH + 12) {
            pinchRest = ticks("pinch_rests", 90);
            next(ticks("rests", 50));
        }
    }

    private void beckons(ServerLevel level, ServerPlayer p) {
        seated();
        face(p.position(), 360);
        Vec3 away = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        if (since == 1 || since == 11 && act() == Act.BOTH) {
            // One owl's note, from behind them.
            Vec3 at = p.position().add(away.scale(12)).add(0, 3, 0);
            hoots(level, at, since == 1 ? 0.8f : 0.65f);
        }
        if (since == BECKON) {
            owl(level, p.position().add(away.scale(13)).add(0, 4, 0), null);
            if (act() == Act.BOTH) {
                List<Candle> lit = candles.stream().filter(Candle::burning).toList();
                if (lit.size() > 1) {
                    Candle c = lit.get(getRandom().nextInt(lit.size()));
                    owl(level, c.shown.position().add(c.shown.position().subtract(middle()).normalize().scale(14)).add(0, 6, 0), c);
                }
            }
        }
        if (since >= BECKON + 8) next(ticks("rests", 50));
    }

    private static void hoots(ServerLevel level, Vec3 at, float pitch) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 2.2f, pitch);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PHANTOM_AMBIENT, SoundSource.HOSTILE, 0.6f, 0.5f);
    }

    private void owl(ServerLevel level, Vec3 at, @Nullable Candle to) {
        Prop o = Prop.put(level, this, "owl", at, 0, 1.1, 1.1);
        thieves.put(o, to);
    }

    private void owls(ServerLevel level, ServerPlayer p) {
        thieves.entrySet().removeIf(e -> {
            Prop o = e.getKey();
            if (o.isRemoved()) return true;
            Candle c = e.getValue();
            Vec3 to = c != null ? c.shown.position().add(0, 1.6, 0) : p.position().add(0, 1.2, 0), way = to.subtract(o.position());
            o.setYRot(Zone.yaw(way));
            if (o.tickCount % 9 == 0) level.playSound(null, o.getX(), o.getY(), o.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 0.7f, 1.4f);
            double pace = number("owl", 0.55);
            if (way.length() > pace + 0.7 && o.tickCount < 200) {
                o.setPos(o.position().add(way.normalize().scale(pace)));
                return false;
            }
            if (c != null) for (Shine s : shines) if (s.of == c) dims(level, s);
            if (c == null) steals(level, p);
            smoke(level, o.position(), 10, 0.3);
            o.discard();
            return true;
        });
    }

    /** Off with whatever's in the other hand, to be dropped twenty blocks away. */
    private void steals(ServerLevel level, ServerPlayer p) {
        ItemStack s = p.getOffhandItem();
        if (s.isEmpty()) return;
        p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
        double a = getRandom().nextDouble() * Math.PI * 2;
        Vec3 at = floor(within(p.position().add(Math.cos(a) * 20, 0, Math.sin(a) * 20), RIM - 4));
        ItemEntity e = new ItemEntity(level, at.x, at.y + 3, at.z, s.copy());
        e.setDeltaMovement(Vec3.ZERO);
        e.setUnlimitedLifetime();
        e.setGlowingTag(true);
        level.addFreshEntity(e);
        level.playSound(null, p.getX(), p.getY(1), p.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.4f, 1.3f);
    }

    private void dismisses(ServerLevel level, ServerPlayer p) {
        seated();
        double wide = number("dismiss_wide", 5);
        Zone z = Zone.disc(new Vec3(getX(), floorY, getZ()), wide).tall(1.5, raised + 3.5);
        if (since == 1) mark(level, z, DISMISS);
        if (since == DISMISS) {
            sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.6f, 0.6f);
            level.sendParticles(ParticleTypes.SQUID_INK, getX(), floorY + 1, getZ(), 50, wide * 0.4, 0.5, wide * 0.4, 0.12);
            if (!strike(level, z, number("dismiss", 2), false, 1.15, 0.38).isEmpty()) for (Shine s : shines) if (s.kind == Kind.FLAME) dims(level, s);
        }
        if (since >= DISMISS + 14) act(Act.CROWNS);
    }

    private void claps(ServerLevel level, ServerPlayer p) {
        if (form() == 0) seated();
        else stand();
        if (since == 8 || since == 14) sound(SoundEvents.BAMBOO_WOOD_HIT, 2.4f, 0.8f);
        if (since == CLAP) {
            dark = 0;
            double a = getRandom().nextDouble() * Math.PI * 2;
            child(level, p, MalkuthMobs.LAMP_BEARER.get(), floor(middle().add(Math.cos(a) * 20, 0, Math.sin(a) * 20)), 1);
        }
        if (since >= CLAP + 10) next(ticks("rests", 50));
    }

    private void unveils(ServerLevel level) {
        seated();
        if (since == 1) thieves.keySet().forEach(Entity::discard);
        if (since == 40) sound(SoundEvents.WOOL_BREAK, 3, 0.5f);
        if (since == 50) sound(SoundEvents.WARDEN_LISTENING_ANGRY, 3, 0.5f);
        if (since > 40) smoke(level, position().add(0, (since - 40) / 12.0, 0), 6, 0.5);
        if (since >= UNVEIL) mother();
    }

    // ---- The Mother ----

    private void mother() {
        form(1);
        refreshDimensions();
        Vec3 at = floor(home.add(ahead().scale(5)));
        setPos(at.x, at.y, at.z);
        labour = 0;
        pressed = misses = reaches = 0;
        tending = false;
        next(40);
    }

    /** Along the floor, whatever's in the way of anyone smaller. Returns whether she's there. */
    private boolean goesTo(Vec3 to, double pace, float turns) {
        Vec3 off = to.subtract(position()).multiply(1, 0, 1);
        face(to, turns);
        double step = Math.min(pace, off.length());
        Vec3 at = off.length() < 0.01 ? position() : position().add(off.normalize().scale(step));
        double y = floor(at).y;
        setPos(at.x, getY() + Math.clamp(y - getY(), -0.3, 0.3), at.z);
        setDeltaMovement(Vec3.ZERO);
        return off.length() <= pace + 0.05;
    }

    private double away(Entity p) {
        return p.position().subtract(position()).horizontalDistance();
    }

    private void walks(ServerLevel level, ServerPlayer p) {
        double d = away(p);
        pressed++;
        if (d > number("near", 5.5)) goesTo(p.position(), number("walks", 0.13), 5);
        else face(p.position(), 5);
        bears(level, p);
        if (since % 14 == 7 && d > number("near", 5.5)) sound(SoundEvents.WOOL_STEP, 1.5f, 0.5f);
        if (rest > 0) return;
        if (labour >= pool() * number("labour_every", 0.12) || reaches >= 2) {
            labour = 0;
            reaches = 0;
            wounds = 0;
            births = 0;
            act(Act.LABOURS);
            return;
        }
        if (dark >= ticks("vain", 200)) {
            act(Act.CLAPS);
            return;
        }
        if ((still >= 80 || shielding >= 60) && d < 12) {
            chosen(Act.EMBRACES);
            still = shielding = 0;
            return;
        }
        if ((pressed >= ticks("press", 400) || misses >= 2) && d >= 9 && tends() != null) {
            pressed = misses = 0;
            wounds = 0;
            stooped = 0;
            goal = tends().of;
            act(Act.TENDS);
            return;
        }
        if (d > 13) return;
        double up = p.getY() - floorY;
        boolean off = !p.onGround() && up > 2.2;
        long lights = shines.stream().filter(s -> s.at.distanceTo(p.position()) < 6).count();
        Act a = pick(Act.REACHES, flame(p) && !off ? 3 : 0, Act.TAKES, off ? 5 : 2, Act.SWEEPS, d > 9.5 || off ? 0 : placed.size() > 2 ? 6 : 3, Act.HIGH, up > 2.8 && up < 9 ? 5 : 0, Act.BLOWS, d < 11 && up < 6 ? lights > 1 ? 4 : 2 : 0);
        if (a == null) a = Act.TAKES;
        chosen(a);
    }

    /** A light she'd go round to by herself: a candle that isn't the last of them, or a burning river. */
    private @Nullable Shine tends() {
        return shines.stream().filter(s -> s.kind == Kind.PITCH || s.kind == Kind.CANDLE && candlesLit() > 1).min(Comparator.comparingDouble(s -> s.at.distanceToSqr(position()))).orElse(null);
    }

    /** Something is born at the edge of the light every four seconds. */
    private void bears(ServerLevel level, ServerPlayer p) {
        if (++births % ticks("bears", 80) == 0) births(level, p);
    }

    private void births(ServerLevel level, ServerPlayer p) {
        if (children.size() >= ticks("children", 6)) return;
        double a = getRandom().nextDouble() * Math.PI * 2, d = flame(p) ? 7.4 : 9;
        Vec3 at = floor(within(p.position().add(Math.cos(a) * d, 0, Math.sin(a) * d), RIM - 2));
        int k = getRandom().nextInt(8);
        child(level, p, k < 2 ? MalkuthMobs.SNUFFER.get() : k == 2 ? MalkuthMobs.LAMP_BEARER.get() : MalkuthMobs.TORCH_EATER.get(), at, number("child_size", 0.62));
    }

    private void child(ServerLevel level, ServerPlayer p, EntityType<? extends Mob> what, Vec3 at, double size) {
        Mob m = what.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (m == null) return;
        m.snapTo(at.x, at.y, at.z, Zone.yaw(p.position().subtract(at)), 0);
        if (size < 1) {
            m.getAttribute(Attributes.SCALE).setBaseValue(size);
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(number("child_health", 24));
            if (m.getAttribute(Attributes.ATTACK_DAMAGE) != null) m.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(number("child_hits", 8));
            m.setHealth(m.getMaxHealth());
        }
        m.setPersistenceRequired();
        m.setTarget(p);
        level.addFreshEntity(m);
        children.add(m);
        smoke(level, at.add(0, 0.3, 0), 16, 0.35);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.HOSTILE, 1.4f, 0.6f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.VILLAGER_AMBIENT, SoundSource.HOSTILE, 0.5f, 1.9f);
    }

    private void kids(ServerLevel level, ServerPlayer p) {
        children.removeIf(m -> {
            if (m.isAlive()) {
                if (m.getTarget() != p) m.setTarget(p);
                return false;
            }
            Vec3 at = m.position();
            // One that burst put out whatever was near it.
            if (m instanceof MalkuthMobs.Snuffer && m.getRemovalReason() == RemovalReason.DISCARDED && m.getHealth() > 0) {
                if (at.distanceTo(p.position()) < 7) for (Shine s : List.copyOf(shines)) if (s.kind == Kind.FLAME) dims(level, s);
                return true;
            }
            if (m.getHealth() > 0) return true;
            if (m instanceof MalkuthMobs.LampBearer) {
                // Its light is theirs now.
                if (Tiferet.carriesLight(p) || p.getInventory().contains(new ItemStack(Items.LANTERN))) {
                    if (out && form() < 2) kindles(level, p);
                } else level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.4, at.z, new ItemStack(Items.LANTERN)));
                if (form() < 2) out = false;
            }
            if (form() == 1 && at.distanceTo(position()) < 8 && humRest <= 0 && act() == Act.WALKS) {
                humRest = 200;
                act(Act.MOURNS);
            }
            return true;
        });
    }

    private void reaches(ServerLevel level, ServerPlayer p) {
        stand();
        if (since <= REACH_LOCKS) {
            face(p.position(), 8);
            aim = floor(within(p.position(), RIM + 4));
            if (since == 1) sound(SoundEvents.WOOL_HIT, 2, 0.5f);
        }
        if (since == REACH_LOCKS) mark(level, Zone.disc(aim, 1.4), REACH - REACH_LOCKS);
        if (since == REACH) {
            boolean got = flame(p) && Zone.disc(aim, 1.4).holds(p);
            if (got) for (Shine s : List.copyOf(shines)) if (s.kind == Kind.FLAME) dims(level, s);
            tells(got);
            if (!got) sound(SoundEvents.CANDLE_HIT, 1.6f, 0.6f);
        }
        if (since >= RESTS) next(ticks("rests", 50));
    }

    private void tells(boolean got) {
        misses = got ? 0 : misses + 1;
        reaches = got ? 0 : reaches + 1;
    }

    private void takes(ServerLevel level, ServerPlayer p) {
        stand();
        if (since == 1) {
            holding = freed = false;
            palm = 0;
        }
        if (since <= REACH_LOCKS) {
            face(p.position(), 8);
            // Whoever's in the air is caught in the air.
            aim = p.onGround() ? floor(within(p.position(), RIM + 4)) : within(p.position(), RIM + 4);
        }
        Zone z = Zone.disc(aim, 2).tall(1.5, 3.2);
        if (since == REACH_LOCKS) {
            mark(level, z, TAKE - REACH_LOCKS);
            sound(SoundEvents.WOOL_HIT, 2.4f, 0.4f);
        }
        if (since == TAKE) {
            holding = z.holds(p) && hit(level, p, number("take", 2), false);
            tells(holding);
            if (holding) from = p.position();
        }
        if (holding && since > TAKE) {
            int t = since - TAKE;
            Vec3 at = from.add(0, Math.max(0, floorY + 8 - from.y) * Math.min(1, t / 10.0), 0);
            if (palm >= 2 || t >= HOLDS + 10) {
                holding = false;
                freed = palm >= 2;
                p.resetFallDistance();
                if (!freed) {
                    again();
                    folded = ticks("folds", 100);
                    p.setDeltaMovement(0, -1.2, 0);
                    p.syncVelocity = true;
                    hit(level, p, number("drop", 2), false);
                }
                // It's her doing, and it's counted already.
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 40, 0, false, false));
            } else {
                p.stopFallFlying();
                p.setDeltaMovement(Vec3.ZERO);
                p.resetFallDistance();
                p.teleportTo(at.x, at.y, at.z);
                aim = at;
            }
        }
        if (since >= (holding ? 999 : TAKE + 30)) next(ticks("rests", 50));
    }

    private void sweeps(ServerLevel level, ServerPlayer p) {
        stand();
        boolean up = act() == Act.HIGH;
        if (since == 1) {
            turn(Zone.yaw(p.position().subtract(position())), 360);
            aimYaw = getYRot();
            aim = new Vec3(getX(), floorY + (up ? 4 : 0), getZ());
            if (!up) mark(level, Zone.arc(aim, aimYaw, number("sweep_far", 9), 90), SWEEP);
            sound(SoundEvents.GRINDSTONE_USE, 1.6f, up ? 0.8f : 0.5f);
        }
        Zone z = Zone.arc(aim, aimYaw, number("sweep_far", 9), 90).tall(up ? 0 : 1, up ? 4 : 3);
        // Sparks, along the stone or hanging over it.
        if (since < SWEEP) for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(aimYaw - 90 + 180.0 * Math.min(1, since / (SWEEP - 4.0)) - getRandom().nextDouble() * 20), d = up ? 3 + getRandom().nextDouble() * 6 : 8.6;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, aim.x - Math.sin(a) * d, aim.y + (up ? 0.2 : 0.15), aim.z + Math.cos(a) * d, 1, 0.05, up ? 0.6 : 0.02, 0.05, 0.02);
        }
        if (since == SWEEP) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4f, 0.4f);
            sound(SoundEvents.WOOL_BREAK, 2, 0.4f);
            boolean got = !strike(level, z, number("sweep", 3), true, 0.9, 0.35).isEmpty();
            misses = got ? 0 : misses + 1;
            dimsAll(level, z);
            for (BlockPos b : List.copyOf(placed)) if (z.holds(Vec3.atCenterOf(b), 0.5) && b.getY() >= z.at().y - 1 && b.getY() <= z.at().y + z.above()) {
                level.destroyBlock(b, true);
                placed.remove(b);
            }
        }
        if (since >= SWEEP + 20) next(ticks("rests", 50));
    }

    private void blows(ServerLevel level, ServerPlayer p) {
        stand();
        double far = number("blow_far", 12);
        if (since == 1) {
            turn(Zone.yaw(p.position().subtract(position())), 360);
            aimYaw = getYRot();
            aim = new Vec3(getX(), floorY, getZ());
            for (ServerPlayer q : level.players()) if (q.distanceTo(this) < 60) q.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, SoundSource.AMBIENT));
            mark(level, Zone.fan(aim, aimYaw, far, 18.4), BLOW);
        }
        // Everything that burns leans towards her mouth.
        if (since < BLOW && since % 2 == 0) for (Shine s : shines) if (s.at.distanceTo(position()) < 18) {
            Vec3 to = position().add(0, 5, 0).subtract(s.flame()).normalize();
            level.sendParticles(ParticleTypes.SMALL_FLAME, s.flame().x, s.flame().y + 0.4, s.flame().z, 0, to.x, to.y, to.z, 0.25);
        }
        Zone z = Zone.fan(aim, aimYaw, far, 18.4).tall(1.5, 6);
        if (since == BLOW) {
            sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 3, 0.5f);
            Vec3 way = Vec3.directionFromRotation(0, aimYaw);
            for (int k = 1; k < 12; k++) level.sendParticles(ParticleTypes.CLOUD, aim.x + way.x * k, aim.y + 1.4, aim.z + way.z * k, 5, k * 0.12, 0.6, k * 0.12, 0.04);
            boolean got = !strike(level, z, number("blow", 5), true, 1.2, 0.3).isEmpty();
            misses = got ? 0 : misses + 1;
            dimsAll(level, z);
        }
        if (since >= BLOW + 20) next(ticks("rests", 50));
    }

    private void labours(ServerLevel level, ServerPlayer p) {
        stand();
        if (since == 1) {
            wounds = 0;
            sound(SoundEvents.WARDEN_DEATH, 1.2f, 0.7f);
        }
        if (since % 30 == 20) births(level, p);
        if (since >= LABOUR || wounds >= number("labour_wounds", 150) && since > 20) next(ticks("rests", 50));
    }

    private void embraces(ServerLevel level, ServerPlayer p) {
        stand();
        if (since == 1) {
            aim = floor(p.position());
            aimYaw = Zone.yaw(p.position().subtract(position()));
            turn(aimYaw, 360);
            // From one palm to the other, across the way she faces.
            Vec3 side = Vec3.directionFromRotation(0, aimYaw + 90);
            line = side;
            mark(level, Zone.lane(aim.subtract(side.scale(3.2)), aimYaw + 90, 6.4, 2.2), EMBRACE);
            sound(SoundEvents.WOOL_HIT, 2.4f, 0.4f);
        }
        Zone z = Zone.lane(aim.subtract(line.scale(3.2)), aimYaw + 90, 6.4, 2.2).tall(1.5, 4);
        if (since == EMBRACE) {
            level.playSound(null, aim.x, aim.y + 1, aim.z, SoundEvents.BAMBOO_WOOD_HIT, SoundSource.HOSTILE, 3, 0.4f);
            holding = z.holds(p);
            strike(level, z, number("embrace", 5), false, 0, 0);
            misses = holding ? 0 : misses + 1;
            from = p.position();
        }
        if (since > EMBRACE && since < EMBRACE + 20 && holding) {
            p.setDeltaMovement(Vec3.ZERO);
            p.teleportTo(from.x, from.y, from.z);
        }
        if (since >= EMBRACE + 20) {
            holding = false;
            next(ticks("rests", 50));
        }
    }

    private void tends(ServerLevel level, ServerPlayer p) {
        bears(level, p);
        Shine s = null;
        for (Shine o : shines) if (o.of == goal) s = o;
        if (s == null || since > 900) {
            next(20);
            return;
        }
        Vec3 beside = s.at.add(middle().subtract(s.at).multiply(1, 0, 1).normalize().scale(2.6));
        if (stooped == 0) {
            if (goesTo(beside, number("tends", 0.2), 9)) {
                stooped = 1;
                wounds = 0;
            }
            return;
        }
        face(s.at, 20);
        stooped++;
        if (wounds >= number("tend_wounds", 60)) {
            // Slapped away.
            sound(SoundEvents.WOOL_HIT, 2.4f, 0.4f);
            pressed = 0;
            stooped = 0;
            next(ticks("rests", 50));
            return;
        }
        if (stooped >= STOOPS_OVER) {
            dims(level, s);
            stooped = 0;
            next(20);
        }
    }

    private void changes(ServerLevel level) {
        act(Act.CHANGES);
        holding = false;
        thieves.keySet().forEach(Entity::discard);
        children.forEach(m -> {
            smoke(level, m.position(), 8, 0.3);
            m.discard();
        });
        children.clear();
        sound(SoundEvents.WARDEN_ROAR, 3, 0.5f);
    }

    private void changing(ServerLevel level) {
        stand();
        if (since == 30) for (Shine s : List.copyOf(shines)) if (s.kind != Kind.CANDLE) dims(level, s);
        if (since > 30) smoke(level, position().add(0, 2 + since / 30.0, 0), 14, 1.4);
        if (since >= CHANGE) monarch();
    }

    // ---- The Monarch ----

    private void monarch() {
        form(2);
        refreshDimensions();
        out = true;
        pitch.forEach(Entity::discard);
        pitch.clear();
        stoops = 0;
        tending = false;
        act(Act.CIRCLES);
        rest = 60;
    }

    /** Through the air to a place, never faster than that. Returns whether she's there. */
    private boolean flies(Vec3 to, double pace, float turns) {
        Vec3 way = to.subtract(position());
        if (way.horizontalDistance() > 0.4) face(to, turns);
        Vec3 at = way.length() <= pace ? to : position().add(way.normalize().scale(pace));
        setPos(at.x, at.y, at.z);
        setDeltaMovement(Vec3.ZERO);
        return way.length() <= pace;
    }

    private double angle;

    private void circles(ServerLevel level, ServerPlayer p) {
        if (since == 1) {
            Vec3 off = position().subtract(middle());
            angle = Math.atan2(off.z, off.x);
        }
        angle += 0.03;
        flies(middle().add(Math.cos(angle + 0.5) * 20, number("aloft", 13), Math.sin(angle + 0.5) * 20), number("flies", 0.75), 12);
        if (rest > 0) return;
        if (stoops >= 2) {
            stoops = 0;
            looks();
            act(Act.PERCHES);
            return;
        }
        boolean out = p.position().subtract(middle()).horizontalDistance() > 20;
        Act a = pick(Act.STOOPS, out ? 2 : 4, Act.GLIDES, out ? 4 : 1);
        chosen(a == null ? Act.STOOPS : a);
    }

    /** Along the strip that her gem lays on the ground, in the second and a half it lies there. */
    private void stoops(ServerLevel level, ServerPlayer p) {
        if (since == 1) {
            // A light on the ground draws her before anybody does: what she has spat out first, and sometimes a candle.
            Shine s = shines.stream().filter(o -> o.kind == Kind.STUB).findFirst().orElse(null);
            List<Shine> lit = shines.stream().filter(o -> o.kind == Kind.CANDLE).toList();
            if (s == null && !lit.isEmpty() && getRandom().nextInt(5) < 2) s = lit.get(getRandom().nextInt(lit.size()));
            onLight = s != null;
            goal = s == null ? null : s.of;
            aim = floor(s != null ? s.at : within(p.position(), RIM + 2));
            line = aim.subtract(position()).multiply(1, 0, 1);
            line = line.lengthSqr() < 0.1 ? way() : line.normalize();
            Zone z = strip();
            mark(level, z, STRIP);
            from = position();
            sound(SoundEvents.BELL_RESONATE, 1.4f, 1.6f);
        }
        Vec3 above = aim.subtract(line.scale(13)).add(0, 11, 0), end = aim.add(line.scale(2));
        if (since <= STRIP - 8) {
            Vec3 at = from.lerp(above, ease(since / (STRIP - 8.0)));
            setPos(at.x, at.y, at.z);
            turn(Zone.yaw(line), 20);
        } else if (since <= STRIP) {
            Vec3 at = above.lerp(end, (since - STRIP + 8) / 8.0);
            setPos(at.x, at.y, at.z);
            turn(Zone.yaw(line), 40);
        }
        setDeltaMovement(Vec3.ZERO);
        if (since == STRIP) {
            sound(SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 0.5f);
            Blows.ripple(level, aim, 4, 0.5);
            Zone z = strip().tall(1.5, 5);
            strike(level, z, number("stoop", 7), false, 0.9, 0.4);
            if (onLight) for (Shine s : List.copyOf(shines)) if (s.of == goal) dims(level, s);
        }
        int low = onLight ? LOWER : LOW;
        if (since > STRIP + low) {
            stoops++;
            next(ticks("aloft_rests", 60));
        }
    }

    private Zone strip() {
        return Zone.lane(aim.subtract(line.scale(4.5)), Zone.yaw(line), 9, 5);
    }

    private static double ease(double t) {
        return t * t * (3 - 2 * t);
    }

    private void glides(ServerLevel level, ServerPlayer p) {
        if (since == 1) {
            line = p.position().subtract(position()).multiply(1, 0, 1);
            line = line.lengthSqr() < 0.1 ? way() : line.normalize();
            // From rim to rim along the line through whoever it's for.
            Vec3 off = p.position().subtract(middle()).multiply(1, 0, 1);
            double along = off.dot(line);
            aim = middle().add(off.subtract(line.scale(along))).subtract(line.scale(RIM));
            mark(level, Zone.lane(aim, Zone.yaw(line), RIM * 2, 7), STRIP);
            from = position();
            sound(SoundEvents.BELL_RESONATE, 1.4f, 1.2f);
        }
        if (since <= STRIP) {
            Vec3 at = from.lerp(aim.subtract(line.scale(6)).add(0, 7, 0), ease(since / (double) STRIP));
            setPos(at.x, at.y, at.z);
        } else {
            double t = Math.min(1, (since - STRIP) / (double) GLIDE), along = RIM * 2 * t;
            setPos(aim.x + line.x * along, floorY + 0.6 + 6 * Math.pow(Math.abs(2 * t - 1), 3), aim.z + line.z * along);
            Zone z = Zone.lane(aim.add(line.scale(Math.max(0, along - 5))), Zone.yaw(line), Math.min(9, along + 4), 7).tall(1.5, 5);
            strike(level, z, number("glide", 4), false, 1.15, 0.4);
        }
        turn(Zone.yaw(line), 20);
        setDeltaMovement(Vec3.ZERO);
        if (since >= STRIP + GLIDE) next(ticks("aloft_rests", 60));
    }

    /** Where she sits when she's done circling: the back of the throne. */
    private Vec3 perch() {
        return home.add(0, 7, 0).subtract(ahead().scale(1.5));
    }

    /** Her look begins with her back to them, and goes the way it goes. */
    private void looks() {
        if (!(level() instanceof ServerLevel level) || one(level) == null) return;
        float yaw = Zone.yaw(one(level).position().subtract(perch())) + 180;
        entityData.set(LOOKS, Math.floorMod((int) yaw, 360) | (getRandom().nextBoolean() ? 1 << 10 : 0));
    }

    /** Which way her gem looks so many ticks after she has settled. */
    public float looks(float t) {
        int l = entityData.get(LOOKS);
        return (l & 1023) + ((l & 1 << 10) != 0 ? 1 : -1) * 360 * Math.clamp(t / TURN, 0, 1);
    }

    /** What her gem lights: from her to this far, so wide and so high. */
    public static final double BEAM = 40, BEAM_WIDE = 5, BEAM_HIGH = 4;

    private void perches(ServerLevel level, ServerPlayer p) {
        flies(perch(), 1.1, 12);
        if (since <= PERCH) {
            if (since == PERCH) {
                sound(SoundEvents.DEEPSLATE_BRICKS_HIT, 3, 0.4f);
                setPos(perch());
            }
            return;
        }
        turn(homeYaw + 180, 14);
        int t = since - PERCH;
        if (t % 40 == 1) sound(SoundEvents.GRINDSTONE_USE, 0.8f, 0.5f);
        if (t > 10 && seen(level, p, looks(t))) {
            aim = floor(p.position());
            act(Act.PELLETS);
            return;
        }
        if (t >= TURN) act(Act.LISTENS);
    }

    /** Whether her look is on somebody, and nothing's between. */
    private boolean seen(ServerLevel level, ServerPlayer p, float yaw) {
        Vec3 off = p.position().subtract(perch()), way = Vec3.directionFromRotation(0, yaw);
        double along = off.x * way.x + off.z * way.z, across = Math.abs(off.x * way.z - off.z * way.x);
        if (along < 0 || along > BEAM || across > BEAM_WIDE / 2 + 0.3 || p.getY() - floorY > BEAM_HIGH) return false;
        Vec3 eye = perch().add(way.scale(2.5)).add(0, 3, 0);
        return level.clip(new ClipContext(eye, p.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
    }

    private void pellets(ServerLevel level, ServerPlayer p) {
        setDeltaMovement(Vec3.ZERO);
        face(aim, 12);
        if (since == 1) mark(level, Zone.disc(aim, 2.5), PELLET);
        if (since % 8 == 1 && since < PELLET) sound(SoundEvents.CAMEL_EAT, 2, 0.5f);
        if (since == 16) {
            Prop s = Prop.put(level, this, "pellet", head(), 0, 0.1, 0.1);
            s.fly(aim, PELLET - 16, 2);
        }
        if (since == PELLET) {
            strike(level, Zone.disc(aim, 2.5), number("pellet", 4), true, 0.6, 0.3);
            for (Prop o : level.getEntitiesOfClass(Prop.class, new AABB(aim, aim).inflate(6), o -> o.kind().equals("pellet") && o.owner() == this)) o.discard();
            // A light she ate, and hasn't quite.
            Prop s = Prop.put(level, this, "stub", aim, 0, 0.1, 0.1);
            s.until = tickCount + ticks("stub", 300);
            stubs.add(s);
            level.playSound(null, aim.x, aim.y, aim.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 2.4f, 0.5f);
            level.sendParticles(ParticleTypes.FLAME, aim.x, aim.y + 0.3, aim.z, 24, 0.4, 0.2, 0.4, 0.06);
        }
        if (since >= PELLET + 20) next(20);
    }

    private void listens(ServerLevel level) {
        if (since == 1) sound(SoundEvents.WARDEN_LISTENING, 3, 0.6f);
        flies(floor(home.add(ahead().scale(6))), 0.8, 12);
        if (since > 20) turn(homeYaw, 12);
        if (since >= LISTEN) next(20);
    }

    /** Whether her head is where a sword can get at it. */
    public boolean low() {
        return form() == 2 && switch (act()) {
            case STOOPS -> since >= STRIP;
            case LISTENS -> since > 15;
            default -> false;
        };
    }

    // ---- Her parts ----

    private Vec3 local(double left, double up, double ahead) {
        Vec3 f = way(), l = new Vec3(f.z, 0, -f.x);
        return position().add(l.scale(left)).add(f.scale(ahead)).add(0, up, 0);
    }

    /** The middle of her crowned head, as the Monarch. */
    private Vec3 head() {
        return low() ? local(0, 1.9, 4) : local(0, act() == Act.PERCHES || act() == Act.PELLETS ? 5.2 : 2.4, act() == Act.PERCHES || act() == Act.PELLETS ? 0.8 : 3);
    }

    /** Where each part's middle is just now, or null for one that isn't there. */
    private @Nullable Vec3 where(int part) {
        if (form() == 2) return part == HEAD ? head() : null;
        boolean kneels = act() == Act.LABOURS && since > 10 && since < LABOUR - 8;
        double down = kneels ? 2.4 : 0;
        return switch (part) {
            case SKIRT -> local(0, 1.3, 0);
            case BREAST -> local(0, 3.7 - down, 0.1);
            case HEAD -> local(0, 5.4 - down, kneels ? 1.1 : 0.2);
            default -> {
                int side = part == LEFT ? 1 : -1;
                if (part == RIGHT && (act() == Act.REACHES || act() == Act.TAKES) && since > 4) {
                    double t = ease(Math.min(1, since / (double) REACH_LOCKS));
                    Vec3 rests = local(side * 1.6, 2.8, 0.9), at = aim.add(0, act() == Act.TAKES && !holding ? 0.9 : 0.6, 0);
                    if (since > RESTS - 8 && !holding) t *= Math.max(0, (RESTS - since) / 8.0);
                    yield rests.lerp(at, t);
                }
                if (act() == Act.EMBRACES) {
                    double t = Math.min(1, since / (double) EMBRACE);
                    yield aim.add(line.scale(-side * (3.4 - 2.7 * t * t))).add(0, 1.1, 0);
                }
                if (part == RIGHT && act() == Act.TENDS && stooped > 0) for (Shine s : shines) if (s.of == goal) yield s.at.add(0, 1.9, 0).add(position().subtract(s.at).multiply(1, 0, 1).normalize().scale(0.8));
                yield local(side * 1.6, 2.8 - down * 0.6, 0.9);
            }
        };
    }

    private static final String[] NAMES = {"skirt", "left", "right", "breast", "head"};
    private static final double[][] SIZES = {{2.4, 2.6}, {1.2, 1.2}, {1.2, 1.2}, {1.7, 1.6}, {1.6, 1.6}};

    private void limbs(ServerLevel level) {
        int now = entityData.get(NOTE) & ~0x7FF | (stooped > 0 ? 1 << 7 : 0) | (low() ? 1 << 8 : 0) | (holding ? 1 << 9 : 0) | (out ? 1 << 10 : 0) | (entityData.get(NOTE) & 0x60);
        if (form() == 0) {
            if (lit(position().add(0, 0.9, 0))) now |= 1 << HEAD;
        } else for (int k = 0; k < parts.length; k++) {
            Vec3 at = act() == Act.CHANGES ? null : where(k);
            if (at == null) {
                if (parts[k] != null) parts[k].discard();
                parts[k] = null;
                continue;
            }
            boolean shows = lit(at) || form() == 2;
            if (shows) now |= 1 << k;
            double w = !shows ? Prop.NOTHING : form() == 2 ? 5 : SIZES[k][0], h = !shows ? Prop.NOTHING : form() == 2 ? 3.6 : SIZES[k][1];
            if (parts[k] == null || parts[k].isRemoved()) parts[k] = Prop.put(level, this, NAMES[k], at.subtract(0, h / 2, 0), getYRot(), w, h);
            parts[k].sized(w, h);
            parts[k].setPos(at.x, at.y - h / 2, at.z);
        }
        entityData.set(NOTE, now);
    }

    public boolean shows(int part) {
        return (entityData.get(NOTE) & 1 << part) != 0;
    }

    private void variant(int to) {
        entityData.set(NOTE, entityData.get(NOTE) & ~0x60 | to << 5);
    }

    /** Which way she sends somebody off: with her hand, with her face turned away, or without looking at all. */
    public int variant() {
        return entityData.get(NOTE) >> 5 & 3;
    }

    public boolean stooped() {
        return (entityData.get(NOTE) & 1 << 7) != 0;
    }

    /** On a screen: whether her head is down. */
    public boolean lies() {
        return (entityData.get(NOTE) & 1 << 8) != 0;
    }

    /** On a screen: whether the light in the hand of whoever fights her is out. */
    public boolean quenched() {
        return (entityData.get(NOTE) & 1 << 10) != 0;
    }

    /** On a screen: how many ticks she takes to come, while she does. */
    public int takes() {
        return entityData.get(LOOKS);
    }

    /** On a screen: how high the floor is. */
    public float ground() {
        return entityData.get(FLOOR);
    }

    public int coal() {
        return entityData.get(COAL);
    }

    /** One of her parts, or null if it isn't there. */
    public @Nullable Prop part(int k) {
        return parts[k];
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return form() == 0 ? super.getDefaultDimensions(pose) : EntityDimensions.fixed(form() == 1 ? 2.6f : 6, form() == 1 ? 6 : 5);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        refreshDimensions();
    }

    /** Standing, she's only as much of her as is lit. */
    @Override
    public boolean isPickable() {
        return super.isPickable() && form() == 0 && (level().isClientSide() ? shows(HEAD) : act() == Act.WAITS || shows(HEAD));
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (thieves.containsKey(what)) {
            // One blow, and it lets go of the idea.
            if (!(source.getEntity() instanceof Player)) return false;
            level.sendParticles(ParticleTypes.SQUID_INK, what.getX(), what.getY(0.5), what.getZ(), 16, 0.3, 0.3, 0.3, 0.08);
            level.playSound(null, what.getX(), what.getY(), what.getZ(), SoundEvents.PHANTOM_HURT, SoundSource.HOSTILE, 1.4f, 1.3f);
            what.discard();
            return true;
        }
        for (int k = 0; k < parts.length; k++) if (parts[k] == what) {
            if (what.getBbWidth() <= 0.11 || !lit(what.position().add(0, what.getBbHeight() / 2, 0))) return false;
            double worth = form() == 2 ? low() ? 1 : source.is(DamageTypeTags.IS_PROJECTILE) ? 0.5 : 1 : switch (k) {
                case SKIRT -> number("skirt", 0.5);
                case BREAST -> number("breast", 1.5);
                case HEAD -> number("head", 2);
                default -> 1;
            };
            if (holding && act() == Act.TAKES && (k == RIGHT) && source.getEntity() instanceof Player) palm++;
            by = worth;
            try {
                return hurtServer(level, source, damage);
            } finally {
                by = 0;
            }
        }
        return false;
    }

    @Override
    protected double counts(DamageSource source) {
        // Nobody else's blow is worth anything.
        if (source.getEntity() instanceof Player p && !p.getUUID().equals(caller)) return 0;
        return switch (act()) {
            case WAITS, COMES, UNVEILS, CHANGES -> 0;
            default -> form() == 0 ? shows(HEAD) || lit(position().add(0, 0.9, 0)) ? 1 : 0 : by;
        };
    }

    @Override
    protected float floor() {
        return form() == 0 ? (float) number("mother", 0.88) : form() == 1 ? (float) number("monarch", 0.3) : 0;
    }

    // ---- Boards ----

    /** Whoever was offered has solved one more. It heals her by a tenth, four times at most and never sooner than three minutes after the last; one that's early waits its turn. */
    public boolean board() {
        if (over || boards + owed >= ticks("boards", 4)) return false;
        owed++;
        return true;
    }

    private void heals(ServerLevel level) {
        if (owed == 0 || act() == Act.COMES || act() == Act.UNVEILS || act() == Act.CHANGES || boards > 0 && clock - boardRest < ticks("board_rests", 3600)) return;
        owed--;
        boards++;
        boardRest = clock;
        mend(pool() * number("board", 0.1));
        was = left();
        sound(SoundEvents.BEACON_ACTIVATE, 1.6f, 0.6f);
        level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY(0.6), getZ(), 24, 0.8, 1, 0.8, 0.02);
    }

    public int boards() {
        return boards;
    }

    // ---- The rest ----

    /** Above eight blocks in the last of it, feathers brush them, and after a second their wings fold. After she has dropped them, too. */
    private void folds(ServerLevel level, ServerPlayer p) {
        high = form() == 2 && p.getY() - floorY > number("ceiling", 8) ? high + 1 : 0;
        if (high > 0 && high % 5 == 1) level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY(1), p.getZ(), 4, 0.5, 0.3, 0.5, 0.01);
        if (high >= 20) {
            high = 0;
            folded = ticks("folds", 100);
            sound(SoundEvents.PHANTOM_FLAP, 2, 0.5f);
            p.setDeltaMovement(p.getDeltaMovement().x * 0.4, -0.5, p.getDeltaMovement().z * 0.4);
            p.syncVelocity = true;
        }
        if (folded > 0) {
            folded--;
            if (p.isFallFlying()) p.stopFallFlying();
        }
    }

    @Override
    protected String song() {
        return "boss.lilith";
    }

    @Override
    protected int music() {
        return form() < 2 ? MusicDirector.SILENT : left() > 0.2 ? 1 : left() > 0.1 ? 2 : 3;
    }

    @Override
    protected int colour() {
        return form() == 2 ? 0xF2D9A0 : 0xC8BCE8;
    }

    @Override
    protected double leash() {
        return 200;
    }

    /** Everyone being gone is for {@link #fight} to judge. */
    @Override
    protected void alone(ServerLevel level) {}

    public boolean over() {
        return over;
    }

    public Offering offering() {
        return offering;
    }

    private void finish(ServerLevel level, End how) {
        if (over) return;
        over = true;
        lets(level);
        ServerPlayer p = caller(level);
        if (p != null) darktorch.music.MusicNet.over(p, getId());
        if (p != null && offering == Offering.PLAYER && (how == End.FLED || how == End.LATE) && p.isAlive()) p.hurtServer(level, damageSources().source(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL, this), Float.MAX_VALUE);
        if (ends != null) ends.of(level, this, how, p);
        if (how == End.WON) return;
        smoke(level, position(), 80, 1.6);
        sound(SoundEvents.WARDEN_LISTENING, 3, 0.4f);
        discard();
    }

    /** Nobody has to look on any longer, and nothing of hers is left. */
    private void lets(ServerLevel level) {
        for (ServerPlayer p : List.copyOf(level.players())) if (Watch.watches(p)) Watch.release(p);
        children.forEach(Entity::discard);
        children.clear();
        thieves.keySet().forEach(Entity::discard);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        for (Prop q : parts) if (q != null) q.discard();
        stubs.forEach(Entity::discard);
    }

    @Override
    protected int dying() {
        return felled ? deathTime : Integer.MAX_VALUE;
    }

    @Override
    protected void tickDeath() {
        if (level() instanceof ServerLevel level) {
            Vec3 down = floor(home.add(ahead().scale(5)));
            // She folds up, back towards her seat.
            Vec3 at = position().lerp(down, 0.06);
            setPos(at.x, at.y, at.z);
            if (deathTime == DYING - 20) sound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 3, 0.5f);
            if (deathTime == DYING) {
                ItemStack s = ends == null ? ItemStack.EMPTY : ends.crown();
                ServerPlayer p = caller(level);
                if (!s.isEmpty()) {
                    crown = new ItemEntity(level, down.x, down.y + 0.6, down.z, s);
                    crown.setUnlimitedLifetime();
                    crown.setGlowingTag(true);
                    if (p != null) {
                        crown.setTarget(p.getUUID());
                        Vec3 to = p.position().subtract(down).multiply(1, 0, 1);
                        crown.setDeltaMovement(to.scale(0.06).add(0, 0.12, 0));
                    }
                    level.addFreshEntity(crown);
                }
            }
            // The fires wait for whoever picks it up.
            if (deathTime > DYING && (crown == null || crown.isRemoved() || deathTime > DYING + 1200)) {
                felled = true;
                finish(level, End.WON);
            }
        }
        super.tickDeath();
    }

    /** What she leaves. */

    @Override
    public void remove(RemovalReason reason) {
        if (!over && act() != Act.WAITS && level() instanceof ServerLevel level) {
            over = true;
            lets(level);
        }
        super.remove(reason);
    }

    /** A world that stops in the middle of it starts again without her. */
    @Override
    public boolean shouldBeSaved() {
        return act() == Act.WAITS && super.shouldBeSaved();
    }
}
