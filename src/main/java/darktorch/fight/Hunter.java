package darktorch.fight;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import darktorch.abyss.mob.Blows;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The hunter in the tide (yesod-fights.md section 1): the husk of the Leviathan, among the Leviathan's own ribs. It's blind, and never goes for
 * anybody. It goes for rings on the tide, and everything it knows can be seen. Its body goes wherever its head has been, so rings laid one after
 * another will wind it round a bone.
 */
public class Hunter extends Fight<Hunter.Act> {
    /** DOMES to JOINS each come after the head has gone where it's going; COMES is its first way in. */
    public enum Act { WAITS, COMES, PASSES, HOMES, DOMES, STRIKES, LEANS, RAKES, DRAWS, BREACHES, SPLITS, SWELLS, LINES, JOINS, WINDS, COILS, HANGS, FOULED, KNOTTED, SINKS, RUNS, ENDS }

    public static final int DOME = 24, UP = 36, LEAN = 30, RAKE = 16, DRAW = 40, LEAP = 28, SPLIT = 60, SWELL = 60, LINE = 30, WIND = 60, COIL = 64, HANG = 60, FOUL = 120, KNOT = 240, SINK = 80, RUN = 800, END = 130;
    /** The body: how long, and how far apart its lengths are. */
    public static final int LINKS = 36;
    public static final double GAP = 1.94, THICK = 2.2;
    /** The ribs: how many along each row, how far apart, how far out each row is, and how tall. */
    public static final int ALONG = 7, APART = 14, ROW = 13, TALL = 40;
    private static final int BELL = 16, LEDGE = 4;
    /** How long a ring lasts. */
    public static final int RING = 160;
    public static final int FAINT = 1, SMALL = 2, MEDIUM = 3, BRIGHT = 4, BRIGHTEST = 5;

    private static final EntityDataAccessor<Float> LIFT = SynchedEntityData.defineId(Hunter.class, EntityDataSerializers.FLOAT), TIDE = SynchedEntityData.defineId(Hunter.class, EntityDataSerializers.FLOAT), FRILL = SynchedEntityData.defineId(Hunter.class, EntityDataSerializers.FLOAT);
    /** Which rib it's caught on, from 1, and the ribs' own middle, for the screen. */
    private static final EntityDataAccessor<Integer> CAUGHT = SynchedEntityData.defineId(Hunter.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> PLACE = SynchedEntityData.defineId(Hunter.class, EntityDataSerializers.BLOCK_POS);

    /** Something that moved the tide. */
    public static final class Ring {
        public final Vec3 at;
        public final int bright, born;
        final @Nullable UUID by;
        boolean heard;

        Ring(Vec3 at, int bright, int born, @Nullable UUID by) {
            this.at = at;
            this.bright = bright;
            this.born = born;
            this.by = by;
        }
    }

    private final List<Ring> rings = new ArrayList<>();
    /** Where its head has been, the latest last. */
    private final List<Vec3> trail = new ArrayList<>();
    private final Prop[] flesh = new Prop[14];
    private final Prop[] buoys = new Prop[2];
    private final int[] rung = new int[2];
    private @Nullable Prop bell, clapper, tail;
    private @Nullable UUID carries;
    private final Map<UUID, Integer> spared = new HashMap<>(), shoved = new HashMap<>(), stepped = new HashMap<>();
    private final java.util.Set<Integer> sunk = new java.util.HashSet<>(), wet = new java.util.HashSet<>();
    private final Map<UUID, Integer> coiled = new HashMap<>();
    private final double[] wound = new double[ALONG * 2];
    private final boolean[] let = new boolean[ALONG * 2];
    private Vec3 heading = new Vec3(1, 0, 0), goal = Vec3.ZERO, from = Vec3.ZERO, to = Vec3.ZERO;
    private int leg, quiet, tailRests, foulRests, ran, sameFor, rib, laps;
    private @Nullable Act last;
    private @Nullable Ring after;
    private double flood = -1, angle;
    private boolean hung, missed, sweeps;

    public Hunter(EntityType<? extends Hunter> type, Level level) {
        super(type, level, "tide_hunter", Act.class, BossEvent.BossBarColor.BLUE);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LIFT, 0f).define(TIDE, 0f).define(FRILL, 0f).define(CAUGHT, 0).define(PLACE, BlockPos.ZERO);
    }

    // ---- Its place ----

    private static final Arena RIBS = ribs();

    /** Where a rib stands, from the middle: 0 to 6 along the north row, and then the south. */
    public static Vec3 rib(int k) {
        return new Vec3((k % ALONG - ALONG / 2) * APART, 0, k < ALONG ? -ROW : ROW);
    }

    private static Arena ribs() {
        Arena a = new Arena();
        Block rock = AbyssBlocks.VIOLET_ROCK.get(), salt = AbyssBlocks.MOON_SALT.get(), bone = Blocks.BONE_BLOCK;
        for (int x = -56; x <= 56; x++) for (int z = -27; z <= 27; z++) {
            double r = Math.hypot(x / 56.0, z / 27.0);
            if (r > 1) continue;
            int deep = 3 + (int) (16 * (1 - r * r));
            // Hollow under its middle, which nobody sees.
            for (int y = 1; y <= deep; y++) if (y < 4 || y > deep - 3 || r > 0.9) a.set(x, -y, z, y == 1 && Math.floorMod(x * 7 + z * 13 + x * z, 5) != 0 ? salt : rock);
        }
        // The backbone, half sunk, along the middle.
        for (int x = -50; x <= 50; x++) for (int z = -1; z <= 1; z++) if (Math.floorMod(x, 7) < 5 || z == 0) a.set(x, z == 0 && Math.floorMod(x, 7) < 5 ? 0 : -1, z, bone);
        for (int k = 0; k < ALONG * 2; k++) {
            int cx = (int) rib(k).x, cz = (int) rib(k).z, in = cz < 0 ? 1 : -1;
            for (int y = -3; y < TALL; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) a.set(cx + x, y, cz + z, bone);
            // It bends in over the middle at the top.
            for (int n = 0; n < 7; n++) for (int x = -1; x <= 1; x++) for (int y = 0; y < 2; y++) a.set(cx + x, TALL + n / 3 + y, cz + in * (n + 1), bone);
            for (int n = 1; n * LEDGE <= TALL - LEDGE; n++) {
                int y = n * LEDGE - 1;
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.max(Math.abs(x), Math.abs(z)) > 1) a.set(cx + x, y, cz + z, bone);
                // And on to the next in its row.
                if (k % ALONG < ALONG - 1) for (int x = 4; x < APART - 3; x++) for (int z = 0; z < 2; z++) a.set(cx + x, y, cz + z, bone);
            }
            // Steps from each ledge to the next, a side further round each time.
            for (int n = 0; n * LEDGE < TALL - LEDGE; n++) {
                Direction side = Direction.from2DDataValue(n), way = side.getClockWise();
                for (int s = 0; s < LEDGE; s++) {
                    int x = side.getStepX() * 3 + way.getStepX() * (s - 2), z = side.getStepZ() * 3 + way.getStepZ() * (s - 2);
                    a.set(cx + x, n * LEDGE + s, cz + z, Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, way));
                    if (s == 1 || s == 2) a.set(cx + x, (n + 1) * LEDGE - 1, cz + z, Blocks.AIR);
                }
            }
        }
        // The skull, looking in at them.
        for (int x = -7; x <= 7; x++) for (int y = -1; y <= 9; y++) for (int z = -6; z <= 6; z++) {
            double l = x / 7.5, w = z / (5.6 - Math.max(0, x) * 0.32), u = (y - 3.5) / (x > 1 ? 3.4 : 5.2), d = l * l + w * w + u * u;
            if (d > 1 || d < 0.5 || x > -3 && x < 1 && y > 3 && y < 7 && Math.abs(z) > 2 || x > 1 && y > 0 && y < 3) continue;
            a.set(x - 49, y, z, bone);
        }
        return a;
    }

    @Override
    public Arena arena() {
        return RIBS;
    }

    @Override
    protected boolean keeps(BlockPos p) {
        return home != null && RIBS.has(p.subtract(BlockPos.containing(home)));
    }

    // ---- The tide ----

    /** The face of the tide, here and now. */
    public double tide() {
        return entityData.get(TIDE);
    }

    /** For the tests, and for anywhere the real one doesn't come: how far over the ground it stands. */
    public void flood(double over) {
        flood = over;
    }

    private double surface(ServerLevel level) {
        if (flood < 0 && level.dimension() == Abyss.LEVEL) {
            double real = Moon.tide(Yesod.time(level));
            if (real > home.y - 40 && real < home.y + 40) return real;
        }
        return home.y + (flood < 0 ? 18 : flood);
    }

    private static boolean rising(ServerLevel level) {
        return level.dimension() != Abyss.LEVEL || Moon.tide(Yesod.time(level) + 40) > Moon.tide(Yesod.time(level));
    }

    /** Nothing else drowns anybody where it is, nor sends eels at them. */
    public static boolean about(Player p) {
        for (Fight<?> f : new ArrayList<>(Arena.ABOUT)) if (f instanceof Hunter h && !h.isRemoved() && h.level() == p.level() && h.home != null && h.act() != Act.WAITS && h.home.distanceToSqr(p.position()) < 80 * 80) return true;
        return false;
    }

    // ---- What it says of itself ----

    @Override
    protected String song() {
        return "tide_hunter";
    }

    @Override
    protected int music() {
        return switch (act()) {
            case WAITS, SINKS, ENDS -> darktorch.music.MusicDirector.SILENT;
            case RUNS -> 3;
            default -> 1 + form();
        };
    }

    @Override
    protected double leash() {
        return 90;
    }

    @Override
    protected boolean barred() {
        return act() != Act.WAITS;
    }

    @Override
    protected int colour() {
        return 0xD8E4F0;
    }

    public float lift() {
        return entityData.get(LIFT);
    }

    public float frill() {
        return entityData.get(FRILL);
    }

    public int caught() {
        return entityData.get(CAUGHT);
    }

    /** How far round a rib its body goes, in degrees. */
    public double wound(int rib) {
        return wound[rib];
    }

    public List<Ring> rings() {
        return rings;
    }

    // ---- Its body ----

    /** On both sides: its head's own way is what the rest of it follows. */
    @Override
    public void tick() {
        super.tick();
        Vec3 now = position();
        Vec3 was = trail.isEmpty() ? null : trail.getLast();
        if (was == null || was.distanceTo(now) > 12) {
            trail.clear();
            Vec3 back = was == null || level().isClientSide() ? Vec3.directionFromRotation(0, getYRot()).scale(-1) : heading.scale(-1);
            for (int k = 180; k >= 0; k--) trail.add(now.add(back.scale(k * 0.45)));
        } else while (was.distanceTo(now) > 0.45) {
            was = was.add(now.subtract(was).normalize().scale(0.45));
            trail.add(was);
        }
        while (trail.size() > 190) trail.removeFirst();
    }

    /** So many places along its body, from a head that's there. What it's doing lifts some of them. */
    public Vec3[] line(Vec3 head, int many, double gap, float partial) {
        Vec3[] out = new Vec3[many];
        double left = 0;
        Vec3 at = head;
        int k = trail.size() - 1;
        for (int n = 0; n < many; n++) {
            double want = n == 0 ? 0 : gap;
            while (want > 0) {
                Vec3 next = k >= 0 ? trail.get(k) : at.add(out[Math.max(0, n - 1)] == null ? Vec3.ZERO : new Vec3(0, -0.45, 0));
                double far = at.distanceTo(next);
                if (far > want) {
                    at = at.add(next.subtract(at).scale(want / far));
                    want = 0;
                } else {
                    want -= Math.max(far, 1e-3);
                    at = next;
                    k--;
                }
            }
            out[n] = at;
        }
        float lift = lift();
        int caught = caught();
        Vec3 bone = caught > 0 ? Vec3.atBottomCenterOf(entityData.get(PLACE)).add(rib(caught - 1)) : null;
        double drawn = caught > 0 ? Math.min(1, (level().isClientSide() ? age(partial) : since) / 14.0) : 0;
        for (int n = 0; n < many; n++) {
            double d = n * gap, y = 0;
            if (lift != 0) {
                double t = Math.clamp(1 - d / (7 + Math.abs(lift)), 0, 1);
                y = lift * t * t * (3 - 2 * t);
            }
            if (bone != null) {
                double near = out[n].subtract(bone).horizontalDistance();
                if (near < 10) y = Math.max(y, (tide() + 2.8 - out[n].y) * drawn * Math.min(1, (10 - near) / 3));
            }
            if (y != 0) out[n] = out[n].add(0, y, 0);
        }
        return out;
    }

    private void body(ServerLevel level) {
        Vec3[] at = line(position(), flesh.length + 1, 5, 1);
        for (int k = 0; k < flesh.length; k++) {
            if (flesh[k] == null || flesh[k].isRemoved()) flesh[k] = Prop.put(level, this, "flesh", at[k], 0, k == 0 ? 3.6 : k > 10 ? 2.4 : 4.4, k == 0 ? 3.6 : k > 10 ? 2.4 : 4.4);
            flesh[k].setPos(at[k].x, at[k].y - flesh[k].getBbHeight() / 2, at[k].z);
        }
        if (act() == Act.COMES || act() == Act.ENDS) return;
        // It shoves whoever's in its way, and thinks nothing of it.
        for (ServerPlayer p : fighters(level)) {
            if (shoved.getOrDefault(p.getUUID(), 0) > tickCount || p.getY() > tide() + 0.6) continue;
            for (Prop f : flesh) if (f.getBoundingBox().inflate(0.1).intersects(p.getBoundingBox())) {
                shoved.put(p.getUUID(), tickCount + 50);
                again();
                hurts(level, p, number("shove", 1), p.position().subtract(f.position()), 0.7);
                break;
            }
        }
    }

    /** What hurts somebody leaves them be for a while after. */
    private boolean hurts(ServerLevel level, ServerPlayer p, double hearts, Vec3 way, double out) {
        if (!hit(level, p, hearts, true)) return false;
        spared.put(p.getUUID(), tickCount + 80);
        Blows.push(p, way, out, 0.25);
        return true;
    }

    // ---- Rings ----

    /** Something moves the tide there. */
    public void ring(ServerLevel level, Vec3 at, int bright, @Nullable Entity by) {
        if (act() == Act.WAITS || act() == Act.ENDS) return;
        if (by != null && !(by instanceof ServerPlayer p && joined(p))) bright--;
        if (bright < 1 || by != null && spared.getOrDefault(by.getUUID(), 0) > tickCount && bright < BRIGHTEST) return;
        rings.add(new Ring(at, bright, tickCount, by == null ? null : by.getUUID()));
        quiet = 0;
        Prop r = Prop.put(level, this, "ring", new Vec3(at.x, tide() + 0.05, at.z), 0, 0.1, 0.1).state(bright);
        r.until = tickCount + RING;
        waves.add(r);
        level.playSound(null, at.x, tide(), at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.4f + 0.3f * bright, 1.5f - 0.15f * bright);
    }

    private final List<Prop> waves = new ArrayList<>();

    private void listens(ServerLevel level) {
        double tide = tide();
        rings.removeIf(r -> tickCount - r.born > RING);
        waves.removeIf(r -> {
            if (r.until > tickCount && !r.isRemoved()) {
                r.setPos(r.getX(), tide + 0.05, r.getZ());
                return false;
            }
            r.discard();
            return true;
        });
        AABB all = new AABB(home.x - 62, home.y, home.z - 34, home.x + 62, home.y + 60, home.z + 34);
        for (Entity e : level.getEntities(this, all, e -> e instanceof Projectile || e instanceof ItemEntity)) {
            if (e.getY() > tide + 0.3) wet.remove(e.getId());
            else if (e.tickCount > 1 && wet.add(e.getId()) && e.yo > tide - 3 && e.getY() > tide - 6) ring(level, new Vec3(e.getX(), tide, e.getZ()), SMALL, e instanceof Projectile q ? q.getOwner() : ((ItemEntity) e).getOwner());
        }
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p) || !all.contains(p.position())) continue;
            double over = p.getY() - tide;
            boolean in = over < -0.4;
            if (in && sunk.add(p.getId())) {
                if (up(p) > 3) ring(level, new Vec3(p.getX(), tide, p.getZ()), BRIGHT, p);
            } else if (over > 0.2) sunk.remove(p.getId());
            if (tickCount < stepped.getOrDefault(p.getUUID(), 0)) continue;
            Vec3 goes = p.getKnownMovement();
            boolean wings = p.isFallFlying() || p.getAbilities().flying;
            if (wings && over > -1 && over < 8) {
                stepped.put(p.getUUID(), tickCount + 20);
                ring(level, new Vec3(p.getX(), tide + Math.max(0, over), p.getZ()), BRIGHT, p);
            } else if (!p.isCrouching() && goes.horizontalDistance() > 0.08 && (in || p.onGround() && over < 2.2)) {
                stepped.put(p.getUUID(), tickCount + 24);
                ring(level, new Vec3(p.getX(), Math.max(tide, p.getY()), p.getZ()), FAINT, p);
            }
        }
    }

    private double worth(Ring r) {
        return r.bright * 1.4 - (tickCount - r.born) / 60.0 - r.at.subtract(position()).horizontalDistance() / 45;
    }

    private @Nullable Ring best(int least) {
        Ring best = null;
        for (Ring r : rings) if (!r.heard && r.bright >= least && (best == null || worth(r) > worth(best))) best = r;
        return best;
    }

    // ---- What it takes ----

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        if (what == bell) {
            rings(level, source.getEntity() instanceof ServerPlayer p ? p : null);
            return true;
        }
        for (int k = 0; k < 2; k++) if (what == buoys[k]) {
            tolls(level, k, source.getEntity());
            return true;
        }
        for (Prop f : flesh) if (what == f) {
            damageCooldownTime = 0;
            return hurtServer(level, source, damage);
        }
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean took = super.hurtServer(level, source, amount);
        if (took && source.getEntity() instanceof ServerPlayer p && riled()) {
            // The blow rings where whoever struck it stands, however far off they threw it from.
            if (stepped.getOrDefault(p.getUUID(), 0) < tickCount + 10) {
                stepped.put(p.getUUID(), tickCount + 20);
                ring(level, new Vec3(p.getX(), Math.max(tide(), p.getY()), p.getZ()), MEDIUM, p);
            }
            tails(level, p);
        }
        return took;
    }

    private boolean riled() {
        return switch (act()) {
            case WAITS, COMES, SINKS, RUNS, ENDS, FOULED, KNOTTED -> false;
            default -> true;
        };
    }

    private boolean caughtNow() {
        return act() == Act.FOULED || act() == Act.KNOTTED;
    }

    @Override
    protected double counts(DamageSource source) {
        return switch (act()) {
            case WAITS, COMES, SINKS, RUNS, ENDS -> 0;
            case FOULED -> number("fouled", 1.5);
            case KNOTTED -> number("knotted", 2);
            default -> 1;
        };
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.55f : caughtNow() && ran > 0 ? 0.0005f : 0.1f;
    }

    // ---- Its things ----

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        if (!Blows.fair(by)) return true;
        if (what == clapper) {
            carries = by.getUUID();
            clapper.discard();
            says(by, "clapper");
            level.playSound(null, by.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 1, 0.6f);
        } else if (what == bell && !hung) {
            if (by.getUUID().equals(carries)) {
                hung = true;
                remember(level, "hung", 1);
                bell.state(1);
                says(by, "hung");
                bell.playSound(SoundEvents.ANVIL_LAND, 0.6f, 0.8f);
            } else says(by, "dumb");
        } else if (what == bell) rings(level, by);
        else for (int k = 0; k < 2; k++) if (what == buoys[k]) tolls(level, k, by);
        return true;
    }

    private static void says(@Nullable ServerPlayer p, String what) {
        if (p != null) p.sendOverlayMessage(Component.translatable("message.darktorch.tide_hunter." + what));
    }

    private void rings(ServerLevel level, @Nullable ServerPlayer by) {
        if (!hung || act() != Act.WAITS) return;
        bell.playSound(SoundEvents.BELL_BLOCK, 4, 0.4f);
        if (tide() < bell.getY() + 0.5) says(by, "dry");
        else if (!rising(level)) says(by, "ebb");
        else begins(level);
    }

    private void tolls(ServerLevel level, int k, @Nullable Entity by) {
        if (tickCount < rung[k]) return;
        rung[k] = tickCount + ticks("bell_rests", 400);
        buoys[k].state(1);
        buoys[k].playSound(SoundEvents.BELL_BLOCK, 4, 0.6f);
        ring(level, new Vec3(buoys[k].getX(), tide(), buoys[k].getZ()), BRIGHTEST, by);
    }

    @Override
    public void begins(ServerLevel level) {
        if (act() != Act.WAITS) return;
        hung = true;
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.distanceToSqr(home) < 70 * 70) join(p);
        heading = new Vec3(-1, 0, 0);
        entityData.set(TIDE, (float) surface(level));
        // No further off than a server that keeps little awake would let it move.
        Vec3 at = new Vec3(home.x + 74, tide() - 9, home.z);
        snapTo(at.x, at.y, at.z, 90, 0);
        trail.clear();
        long hurt = recall(level, "hurt");
        if (hurt > System.currentTimeMillis()) setHealth(getMaxHealth() * Math.max(0.12f, recall(level, "left") / 1000f));
        act(Act.COMES);
    }

    // ---- Each tick ----

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        entityData.set(PLACE, BlockPos.containing(home));
        float tide = (float) surface(level);
        if (Math.abs(tide - tide()) > 0.02) entityData.set(TIDE, tide);
        things(level);
        if (act() == Act.WAITS) {
            setPos(home.x, home.y - 8, home.z);
            return;
        }
        listens(level);
        if (tide < home.y + 4 && act() != Act.ENDS) {
            // The ground's coming out from under it.
            leaves(level);
            return;
        }
        winds(level);
        if (act() != Act.ENDS && act() != Act.SINKS && act() != Act.RUNS && left() <= floor() + 0.001f) {
            lets();
            if (form() == 0) act(Act.SINKS);
            else if (left() <= 0.001f) act(Act.ENDS);
            else if (ran == 0) {
                ran = 1;
                act(Act.RUNS);
            }
        }
        tailRests--;
        foulRests--;
        tail(level);
        float want = act() == Act.HOMES || act() == Act.DOMES || act() == Act.DRAWS || act() == Act.LINES || act() == Act.LEANS ? 1 : 0;
        if (Math.abs(want - frill()) > 0.01) entityData.set(FRILL, Mth.approach(frill(), want, 0.12f));
        if (circles > 0) {
            circles--;
            Vec3 bone = home.add(rib(3));
            double a = (100 - circles) * 0.5 / 6.5;
            setPos(bone.x + Math.cos(a) * 6.5, tide() - 2, bone.z + Math.sin(a) * 6.5);
            heading = new Vec3(-Math.sin(a), 0, Math.cos(a));
        } else switch (act()) {
            case WAITS -> {}
            case COMES -> {
                if (since == 1) level.playSound(null, home.x, tide, home.z, darktorch.abyss.mob.Voices.LEVIATHAN_NEAR.get(), SoundSource.HOSTILE, 5, 0.6f);
                swims(home.add(40, 0, 0), 0.28, 6);
                if (position().subtract(home).horizontalDistance() < 48) act(Act.PASSES);
            }
            case PASSES -> passes(level);
            case HOMES -> homes(level);
            case DOMES -> domes(level);
            case STRIKES -> strikes(level);
            case LEANS -> leans(level);
            case RAKES -> rakes(level);
            case DRAWS -> draws(level);
            case BREACHES -> breaches(level);
            case SPLITS -> splits(level);
            case SWELLS -> swells(level);
            case LINES -> lines(level);
            case JOINS -> joins(level);
            case WINDS -> windsUp(level);
            case COILS -> coils(level);
            case HANGS -> {
                if (since >= HANG) unwinds();
            }
            case FOULED, KNOTTED -> {
                if (since % 20 == 1) sound(SoundEvents.BONE_BLOCK_BREAK, 2.4f, 0.4f);
                if (since >= (act() == Act.KNOTTED ? KNOT : FOUL)) {
                    lets();
                    if (ran > 0) act(Act.RUNS);
                    else act(Act.PASSES);
                }
            }
            case SINKS -> sinks(level);
            case RUNS -> runs(level);
            case ENDS -> ends(level);
        }
        if (act() != Act.WAITS && !isRemoved()) body(level);
    }

    private void things(ServerLevel level) {
        Vec3 at = home.add(rib(3)).add(0, BELL, 5);
        if (!hung && tickCount < 3 && recall(level, "hung") > 0) hung = true;
        if (bell == null || bell.isRemoved()) bell = Prop.put(level, this, "bell", at, 0, 1.4, 1.6).state(hung ? 1 : 0);
        if (!hung && carries == null && clapper == null) clapper = Prop.put(level, this, "clapper", home.add(-41, 0, 4), 40, 0.8, 0.7);
        for (int k = 0; k < 2; k++) {
            if (buoys[k] == null || buoys[k].isRemoved()) buoys[k] = Prop.put(level, this, "buoy", home.add(k == 0 ? -47 : 49, 0, 0), 0, 1.8, 3);
            buoys[k].setPos(buoys[k].getX(), Math.max(home.y + (k == 0 ? 9 : 0), tide() - 0.4), buoys[k].getZ());
            if (buoys[k].state() == 1 && tickCount >= rung[k]) buoys[k].state(0);
        }
    }

    // ---- Swimming ----

    /** Its head goes that way, no faster than it can turn, and round the bones. */
    private void swims(Vec3 to, double pace, double under) {
        Vec3 want = to.subtract(position()).multiply(1, 0, 1);
        want = want.lengthSqr() < 0.01 ? heading : want.normalize();
        for (int k = 0; k < ALONG * 2; k++) {
            Vec3 off = position().subtract(home.add(rib(k))).multiply(1, 0, 1);
            double near = off.length();
            if (near > 9) continue;
            Vec3 out = near < 0.1 ? new Vec3(0, 0, 1) : off.scale(1 / near);
            double in = -want.dot(out);
            if (in <= 0 || near > 5 && in < 0.3) continue;
            // Along the side it's nearer to already.
            Vec3 aside = new Vec3(-out.z, 0, out.x);
            if (aside.dot(heading.add(want.scale(0.5))) < 0) aside = aside.scale(-1);
            double k2 = Math.clamp((9 - near) / 4, 0, 1);
            want = want.scale(1 - k2).add(aside.scale(k2)).add(out.scale(near < 4.4 ? 0.8 : 0)).normalize();
        }
        double turn = Math.toRadians(number("turn", 9)), is = Math.atan2(heading.z, heading.x), will = Math.atan2(want.z, want.x);
        double by = Math.clamp(Math.IEEEremainder(will - is, Math.PI * 2), -turn, turn);
        heading = new Vec3(Math.cos(is + by), 0, Math.sin(is + by));
        double y = Math.max(home.y + 2.4, tide() - under);
        setPos(getX() + heading.x * pace, getY() + Math.clamp(y - getY(), -0.35, 0.35), getZ() + heading.z * pace);
        setYRot(Zone.yaw(heading));
        yBodyRot = yHeadRot = getYRot();
    }

    private void lift(double to, double by) {
        float now = lift();
        if (Math.abs(to - now) > 0.001) entityData.set(LIFT, (float) Mth.approach(now, (float) to, (float) by));
    }

    /** Its way round the outside, and in between the rows. */
    private Vec3 leg() {
        double x = ALONG / 2 * APART + 10, z = ROW + 10;
        return switch (Math.floorMod(leg, 6)) {
            case 0 -> home.add(x, 0, 0);
            case 1 -> home.add(x - 12, 0, z);
            case 2 -> home.add(-x + 12, 0, z);
            case 3 -> home.add(-x + 2, 0, 0);
            case 4 -> home.add(-x + 12, 0, -z);
            default -> home.add(x - 12, 0, -z);
        };
    }

    private void circuit(double pace, double under) {
        if (position().subtract(leg()).horizontalDistance() < 7) {
            leg++;
            if (Math.floorMod(leg, 6) == 0) laps++;
        }
        swims(leg(), pace, under);
    }

    private void passes(ServerLevel level) {
        lift(0, 0.4);
        circuit(number("pass", 0.5), 1.6);
        if (since % 60 == 1) sound(SoundEvents.CONDUIT_AMBIENT, 3, 0.5f);
        if (++quiet > ticks("quiet", 300)) {
            quiet = 0;
            act(Act.SWELLS);
            return;
        }
        if (since < ticks("between", 24)) return;
        Ring r = best(1);
        if (r != null) chooses(level, r);
    }

    private void chooses(ServerLevel level, Ring r) {
        // Two at once, a good way apart.
        for (Ring o : rings) {
            if (o == r || o.heard || o.at.distanceTo(r.at) < 12) continue;
            if (form() == 0 && o.bright == r.bright && Math.abs(o.born - r.born) <= 20 && last != Act.SPLITS) {
                o.heard = r.heard = true;
                from = r.at;
                to = o.at;
                takes(Act.SPLITS);
                goal = from.add(to).scale(0.5);
                act(Act.HOMES);
                return;
            }
            if (form() > 0 && Math.abs(o.born - r.born) <= 60 && r.at.y < tide() + 3 && o.at.y < tide() + 3 && !(last == Act.LINES && sameFor > 1)) {
                o.heard = r.heard = true;
                boolean first = o.born < r.born;
                from = first ? o.at : r.at;
                to = first ? r.at : o.at;
                takes(Act.LINES);
                goal = from.subtract(to.subtract(from).multiply(1, 0, 1).normalize().scale(8));
                act(Act.HOMES);
                return;
            }
        }
        r.heard = true;
        after = r;
        double over = r.at.y - tide();
        int near = nearest(r.at);
        boolean ledge = r.at.subtract(home.add(rib(near))).horizontalDistance() < 5.2;
        Act what;
        if (over > 16) return;
        if (form() > 0 && over > 5.5 && ledge && last != Act.WINDS) what = Act.WINDS;
        else if (over > 2.5) what = last == Act.DRAWS && sameFor > 1 ? ledge && form() > 0 ? Act.WINDS : Act.LEANS : Act.DRAWS;
        else if (ledge && over > 0.3) what = last == Act.LEANS && sameFor > 1 ? Act.DOMES : Act.LEANS;
        else what = last == Act.DOMES && sameFor > 1 && ledge || missed && ledge && random.nextInt(3) > 0 ? Act.LEANS : Act.DOMES;
        rib = near;
        takes(what);
        switch (what) {
            case DOMES -> goal = r.at;
            case LEANS, WINDS -> {
                Vec3 bone = home.add(rib(near)), out = r.at.subtract(bone).multiply(1, 0, 1).normalize();
                goal = bone.add(out.scale(what == Act.LEANS ? 8 : 5.6));
            }
            case DRAWS -> {
                // Past the bone and not at it.
                Vec3 bone = home.add(rib(near)), out = r.at.subtract(bone).multiply(1, 0, 1), way = ledge && out.lengthSqr() > 0.5 ? new Vec3(-out.z, 0, out.x).normalize() : r.at.subtract(position()).multiply(1, 0, 1).normalize();
                if (way.dot(r.at.subtract(position())) < 0) way = way.scale(-1);
                Vec3 by = ledge && out.lengthSqr() > 0.5 ? bone.add(out.normalize().scale(Math.max(3.4, out.length()))) : r.at;
                from = by.subtract(way.scale(14));
                to = by.add(way.scale(15));
                goal = from;
                angle = r.at.y;
            }
            default -> {}
        }
        act(Act.HOMES);
    }

    /** Never one thing three times running. */
    private void takes(Act what) {
        sameFor = last == what ? sameFor + 1 : 1;
        last = what;
    }

    private int nearest(Vec3 at) {
        int best = 0;
        for (int k = 1; k < ALONG * 2; k++) if (at.subtract(home.add(rib(k))).horizontalDistanceSqr() < at.subtract(home.add(rib(best))).horizontalDistanceSqr()) best = k;
        return best;
    }

    private void homes(ServerLevel level) {
        lift(0, 0.5);
        if (since == 1) sound(SoundEvents.PHANTOM_FLAP, 3, 0.5f);
        swims(goal, number("home", 0.62), last == Act.DOMES || last == Act.SPLITS ? 7 : 3);
        double far = position().subtract(goal).horizontalDistance();
        // It may only be able to go round and round it.
        if (far > (since > 120 ? 9 : 2.2) && since < 260) return;
        act(last == null ? Act.PASSES : last);
        if (since == 0 && act() == Act.DOMES) goal = after == null ? position() : after.at;
    }

    private void rests() {
        after = null;
        act(Act.PASSES);
    }

    // ---- What it does about them ----

    private void domes(ServerLevel level) {
        swims(goal, position().subtract(goal).horizontalDistance() > 0.8 ? 0.12 : 0.02, 7);
        if (since == 1) {
            mark(level, Zone.disc(new Vec3(goal.x, tide(), goal.z), 2.5).tall(3, 6), DOME);
            level.playSound(null, goal.x, tide(), goal.z, SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.HOSTILE, 3, 0.5f);
        }
        if (since % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, goal.x, tide() + 0.3, goal.z, 4, 1.2, 0.1, 1.2, 0.02);
        if (since < DOME) return;
        setPos(goal.x, getY(), goal.z);
        again();
        act(Act.STRIKES);
    }

    private void strikes(ServerLevel level) {
        double high = tide() - getY() + 5;
        if (since == 1) sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3, 0.5f);
        if (since <= 6) {
            lift(high, high / 5);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && since > 2 && Zone.disc(new Vec3(goal.x, tide(), goal.z), 2.5).tall(3, 6).holds(p)) hurts(level, p, number("strike", 5), p.position().subtract(goal), 0.8);
        }
        if (since == 7) {
            sound(SoundEvents.RAVAGER_ROAR, 2, 0.5f);
            missed = !hitAnyone();
        }
        if (since > UP) lift(0, 0.9);
        if (since > UP + 6) rests();
    }

    private void leans(ServerLevel level) {
        Vec3 bone = home.add(rib(rib)), out = goal.subtract(bone).multiply(1, 0, 1).normalize();
        if (since == 1) {
            sound(SoundEvents.PHANTOM_FLAP, 3, 0.4f);
            mark(level, face(bone, out), LEAN);
        }
        lift(tide() - getY() + 1, 0.4);
        if (since >= LEAN) {
            from = position();
            again();
            act(Act.RAKES);
        }
    }

    /** One side of a rib, at the height of the tide. */
    private Zone face(Vec3 bone, Vec3 out) {
        Vec3 along = new Vec3(-out.z, 0, out.x);
        return Zone.lane(new Vec3(bone.x, tide(), bone.z).add(out.scale(3)).subtract(along.scale(5)), Zone.yaw(along), 10, 3.4).tall(2.5, 3.6);
    }

    private void rakes(ServerLevel level) {
        Vec3 bone = home.add(rib(rib)), out = goal.subtract(bone).multiply(1, 0, 1).normalize(), along = new Vec3(-out.z, 0, out.x);
        double t = Math.min(1, since / (double) RAKE);
        Vec3 at = bone.add(out.scale(8 - 3.4 * Math.sin(Math.PI * t))).add(along.scale(-6 + 14 * t));
        // From wherever it was to the start of it, and along.
        Vec3 is = since < 5 ? from.lerp(at, since / 5.0) : at;
        heading = along;
        setPos(is.x, getY(), is.z);
        lift(tide() - getY() + 1, 1);
        if (since == 5) sound(SoundEvents.GRINDSTONE_USE, 3, 0.4f);
        if (since > 3 && since <= RAKE) for (ServerPlayer p : level.players()) if (Blows.fair(p) && face(bone, out).holds(p)) hurts(level, p, number("rake", 4), out, 1);
        if (since > RAKE + 10) {
            missed = false;
            rests();
        }
    }

    private void draws(ServerLevel level) {
        Vec3 way = to.subtract(from).multiply(1, 0, 1).normalize();
        double at = tide();
        if (since == 1) {
            mark(level, Zone.lane(new Vec3(from.x, at, from.z), new Vec3(to.x, at, to.z), 3).tall(2, 18), DRAW + 10);
            sound(SoundEvents.CONDUIT_DEACTIVATE, 3, 0.5f);
        }
        if (since % 2 == 0) for (int k = 0; k < 5; k++) {
            Vec3 p = from.lerp(to, random.nextDouble());
            level.sendParticles(ParticleTypes.CLOUD, p.x, at + 0.2, p.z, 1, 0.2, 0, 0.2, 0.01);
        }
        swims(from.subtract(way.scale(4)), position().subtract(from.subtract(way.scale(4))).horizontalDistance() > 1 ? 0.3 : 0.05, 6);
        if (since < DRAW) return;
        again();
        goal = position();
        act(Act.BREACHES);
    }

    private void breaches(ServerLevel level) {
        double t = Math.min(1, since / (double) LEAP), high = Math.max(4, angle - goal.y + 1.5);
        Vec3 a = goal, b = new Vec3(to.x, tide() - 6, to.z);
        Vec3 at = a.lerp(b, t).add(0, 4 * t * (1 - t) * high, 0);
        // It goes through the ring itself, wherever it had to start from.
        Vec3 mid = from.lerp(to, 0.5), off = mid.subtract(a.lerp(b, 0.5)).multiply(1, 0, 1);
        at = at.add(off.scale(4 * t * (1 - t)));
        heading = to.subtract(from).multiply(1, 0, 1).normalize();
        setPos(at);
        setYRot(Zone.yaw(heading));
        if (since == 6) sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3, 0.4f);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && p.getBoundingBox().getCenter().distanceTo(at) < 3) hurts(level, p, number("breach", 7), heading, 1.1);
        if (since < LEAP) return;
        sound(SoundEvents.GENERIC_SPLASH, 4, 0.4f);
        missed = !hitAnyone();
        rests();
    }

    private void splits(ServerLevel level) {
        lift(tide() - getY() + 3.4, 0.7);
        Vec3 look = (since / 15) % 2 == 0 ? from : to;
        heading = look.subtract(position()).multiply(1, 0, 1).normalize();
        turn(Zone.yaw(heading), 12);
        if (since % 15 == 1) sound(SoundEvents.PHANTOM_AMBIENT, 2, 0.4f);
        if (since < SPLIT) return;
        rests();
    }

    private void swells(ServerLevel level) {
        circuit(0.3, 4);
        double x = -58 + 116 * Math.clamp((since - 20) / 30.0, 0, 1);
        if (since == 4) sound(SoundEvents.CONDUIT_ATTACK_TARGET, 4, 0.4f);
        if (since > 20 && since <= 50) {
            for (int z = -26; z <= 26; z += 2) level.sendParticles(ParticleTypes.CLOUD, home.x + x, tide() + 1 + random.nextDouble() * 1.4, home.z + z, 1, 0.4, 0.4, 0.6, 0.01);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && Math.abs(p.getX() - home.x - x) < 2.4 && p.getY() < tide() + 3 && p.getY() > tide() - 6) ring(level, new Vec3(p.getX(), Math.max(tide(), p.getY()), p.getZ()), BRIGHT, p);
        }
        if (since >= SWELL) rests();
    }

    private void lines(ServerLevel level) {
        Vec3 way = to.subtract(from).multiply(1, 0, 1).normalize();
        if (since == 1) {
            mark(level, joining(), LINE + 6);
            sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4, 0.5f);
        }
        for (int k = 0; k < 4; k++) {
            Vec3 p = from.lerp(to, Math.min(1, since / 20.0) * random.nextDouble());
            level.sendParticles(ParticleTypes.END_ROD, p.x, tide() + 0.4, p.z, 1, 0.1, 0.1, 0.1, 0);
        }
        swims(from.subtract(way.scale(6)), 0.08, 2);
        if (since < LINE) return;
        goal = position();
        again();
        act(Act.JOINS);
    }

    private Zone joining() {
        return Zone.lane(new Vec3(from.x, tide(), from.z), new Vec3(to.x, tide(), to.z), 4).tall(2.5, 2.4);
    }

    private void joins(ServerLevel level) {
        Vec3 way = to.subtract(from).multiply(1, 0, 1).normalize(), end = to.add(way.scale(5));
        double far = from.subtract(goal).horizontalDistance() + end.subtract(from).horizontalDistance(), gone = since * number("join", 1.1), first = from.subtract(goal).horizontalDistance();
        Vec3 at = gone < first ? goal.lerp(from, gone / first) : from.lerp(end, Math.min(1, (gone - first) / (far - first)));
        heading = way;
        setPos(at.x, tide() - 0.6, at.z);
        setYRot(Zone.yaw(way));
        if (since % 6 == 1) sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.5f);
        for (ServerPlayer p : level.players()) if (Blows.fair(p) && joining().holds(p) && p.position().subtract(at).horizontalDistance() < 3.4) hurts(level, p, number("joined", 5), way, 1);
        if (gone < far) return;
        rests();
    }

    // ---- The coil ----

    private void windsUp(ServerLevel level) {
        Vec3 bone = home.add(rib(rib));
        if (since == 1) {
            sound(SoundEvents.CONDUIT_DEACTIVATE, 4, 0.4f);
            mark(level, Zone.disc(new Vec3(bone.x, tide(), bone.z), 5.4).tall(2, 12), WIND);
        }
        double a = since * Math.PI * 2 / WIND * 1.5;
        level.sendParticles(ParticleTypes.CLOUD, bone.x + Math.cos(a) * 6, tide() + 0.2, bone.z + Math.sin(a) * 6, 5, 0.6, 0.1, 0.6, 0.03);
        swims(goal, 0.06, 3);
        if (since < WIND) return;
        Vec3 off = position().subtract(bone);
        angle = Math.atan2(off.z, off.x);
        from = position();
        coiled.clear();
        act(Act.COILS);
    }

    private void coils(ServerLevel level) {
        Vec3 bone = home.add(rib(rib));
        double t = since / (double) COIL, a = angle + t * Math.PI * 2 * 1.3, y = tide() - 3 + 14 * t, r = Mth.lerp(Math.min(1, since / 10.0), from.subtract(bone).horizontalDistance(), 5.4);
        Vec3 at = new Vec3(bone.x + Math.cos(a) * r, y, bone.z + Math.sin(a) * r);
        heading = new Vec3(-Math.sin(a), 0, Math.cos(a));
        setPos(at);
        setYRot(Zone.yaw(heading));
        if (since % 16 == 0) {
            // Each ledge in turn, from the tide up.
            sound(SoundEvents.BONE_BLOCK_HIT, 3, 0.4f);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && !coiled.containsKey(p.getUUID()) && p.position().subtract(bone).horizontalDistance() < 5.6 && Math.abs(p.getY() - y) < 3.4) {
                coiled.put(p.getUUID(), 1);
                again();
                hurts(level, p, number("coil", 6), p.position().subtract(bone), 1);
            }
        }
        if (since >= COIL) act(Act.HANGS);
    }

    /** Off the rib and into the tide, well out from it. */
    private void unwinds() {
        Vec3 bone = home.add(rib(rib)), out = position().subtract(bone).multiply(1, 0, 1).normalize();
        if (act() != Act.HANGS) return;
        double t = (since - HANG) / 18.0;
        if (t <= 1) {
            setPos(getX() + out.x * 0.4 + heading.x * 0.25, getY() - 1.3 * t, getZ() + out.z * 0.4 + heading.z * 0.25);
            return;
        }
        if (getY() > tide() - 2) {
            setPos(getX() + heading.x * 0.3, getY() - 1, getZ() + heading.z * 0.3);
            return;
        }
        rests();
    }

    // ---- Wound round a bone ----

    private void winds(ServerLevel level) {
        if (tickCount % 5 != 0) return;
        Vec3[] at = line(position(), 71, 1, 1);
        int most = -1, two = 0;
        for (int k = 0; k < wound.length; k++) {
            Vec3 bone = home.add(rib(k));
            double all = 0;
            for (int n = 1; n < at.length; n++) {
                double ax = at[n - 1].x - bone.x, az = at[n - 1].z - bone.z, bx = at[n].x - bone.x, bz = at[n].z - bone.z;
                if (ax * ax + az * az > 144 || bx * bx + bz * bz > 144) continue;
                all += Math.toDegrees(Math.atan2(ax * bz - az * bx, ax * bx + az * bz));
            }
            wound[k] = Math.abs(all);
            if (wound[k] < 200) let[k] = false;
            if (wound[k] < number("round", 325)) continue;
            two++;
            if (!let[k]) most = k;
        }
        boolean can = switch (act()) {
            case PASSES, HOMES, DOMES, STRIKES, RUNS, SPLITS -> true;
            default -> false;
        };
        if (most < 0 || !can || foulRests > 0) {
            // What it wound up itself comes loose by itself.
            if (act() == Act.COILS || act() == Act.HANGS) let[rib] = true;
            return;
        }
        catches(level, most, two > 1);
    }

    private void catches(ServerLevel level, int k, boolean both) {
        let[k] = true;
        circles = 0;
        lift(0, 100);
        entityData.set(CAUGHT, k + 1);
        act(both && form() > 0 ? Act.KNOTTED : Act.FOULED);
        sound(SoundEvents.RAVAGER_ROAR, 4, 0.4f);
        for (ServerPlayer p : fighters(level)) says(p, "fouled");
        level.playSound(null, home.x + rib(k).x, tide(), home.z + rib(k).z, SoundEvents.CONDUIT_ATTACK_TARGET, SoundSource.HOSTILE, 4, 0.4f);
    }

    private void lets() {
        if (caught() == 0) return;
        entityData.set(CAUGHT, 0);
        foulRests = ticks("foul_rests", 200);
        quiet = 0;
    }

    // ---- Its tail ----

    private int tailAt;
    private Vec3 tailFor = Vec3.ZERO;

    /** A blow on its body brings the end of it up beside whoever struck. */
    private void tails(ServerLevel level, ServerPlayer p) {
        if (tail != null || tailRests > 0 || p.getY() > tide() + 24 || p.getY() < tide() - 3) return;
        tailRests = ticks("tail_rests", 160);
        tailAt = tickCount;
        tailFor = p.position();
        sweeps = p.onGround() && random.nextBoolean();
        int k = nearest(tailFor);
        Vec3 out = tailFor.subtract(home.add(rib(k))).multiply(1, 0, 1);
        out = out.lengthSqr() < 0.1 ? new Vec3(0, 0, 1) : out.normalize();
        Vec3 at = tailFor.add(out.scale(sweeps ? 5 : 3.4));
        tail = Prop.put(level, this, "tail", new Vec3(at.x, tide() - 8, at.z), Zone.yaw(out.scale(-1)), 1.6, 2).state(sweeps ? 2 : 1);
        tail.fly(new Vec3(at.x, tailFor.y + 3, at.z), 14, 0);
        level.playSound(null, at.x, tide(), at.z, SoundEvents.PLAYER_SPLASH, SoundSource.HOSTILE, 2, 0.5f);
        mark(level, blow(), 20);
    }

    private Zone blow() {
        if (tail == null) return Zone.disc(tailFor, 0.1);
        Vec3 way = Vec3.directionFromRotation(0, tail.getYRot()), side = new Vec3(-way.z, 0, way.x);
        return sweeps ? Zone.lane(tailFor.subtract(side.scale(5)), Zone.yaw(side), 10, 2.6).tall(1, 1.4) : Zone.lane(tailFor.subtract(way.scale(2.6)), Zone.yaw(way), 5, 2.4).tall(2, 3);
    }

    private void tail(ServerLevel level) {
        if (tail == null) return;
        int in = tickCount - tailAt;
        if (in == 20) {
            level.playSound(null, tail.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3, 0.5f);
            Zone z = blow();
            tail.state(tail.state() + 2);
            for (ServerPlayer p : level.players()) if (Blows.fair(p) && z.holds(p)) {
                again();
                // Flat, it goes under a jump.
                Vec3 way = Vec3.directionFromRotation(0, tail.getYRot());
                hurts(level, p, sweeps ? number("sweep", 3) : number("chop", 4), sweeps ? new Vec3(-way.z, 0, way.x) : way, sweeps ? 1.1 : 0.4);
            }
        }
        if (in == 34) tail.fly(new Vec3(tail.getX(), tide() - 9, tail.getZ()), 16, 0);
        if (in > 52) {
            tail.discard();
            tail = null;
        }
    }

    // ---- The change, the run and the end ----

    private void sinks(ServerLevel level) {
        lift(0, 0.5);
        if (since == 1) {
            rings.clear();
            sound(SoundEvents.CONDUIT_DEACTIVATE, 4, 0.3f);
        }
        rib = 3;
        goal = home.add(rib(rib)).add(0, 0, 5.6);
        swims(goal, 0.7, 9);
        if (since % 20 == 0) for (int k = 0; k < ALONG * 2; k += 3) level.playSound(null, home.x + rib(k).x, home.y + 30, home.z + rib(k).z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2, 0.5f);
        if (since < SINK || position().subtract(goal).horizontalDistance() > 9 && since < SINK * 3) return;
        form(1);
        setCustomName(Component.translatable("entity.darktorch.tide_hunter.prince"));
        takes(Act.WINDS);
        act(Act.WINDS);
    }

    private void runs(ServerLevel level) {
        lift(0, 0.5);
        if (since == 1 && ran == 1) {
            laps = 0;
            for (ServerPlayer p : fighters(level)) says(p, "runs");
        }
        ran++;
        Ring r = best(BRIGHT);
        if (r != null) {
            swims(r.at, number("run", 0.94), 7);
            if (position().subtract(r.at).horizontalDistance() < 3) r.heard = true;
        } else circuit(number("run", 0.94), 7);
        if (ran > RUN) leaves(level);
    }

    /** It goes, until the next tide that rises, no better than it was. */
    private void leaves(ServerLevel level) {
        remember(level, "left", (long) (left() * 1000));
        remember(level, "hurt", System.currentTimeMillis() + Moon.CYCLE * 50L);
        for (ServerPlayer p : fighters(level)) says(p, "gone");
        discard();
    }

    @Override
    protected void alone(ServerLevel level) {
        if (act() != Act.ENDS) leaves(level);
    }

    private void ends(ServerLevel level) {
        if (since == 1) {
            sound(SoundEvents.ENDER_DRAGON_GROWL, 3, 0.4f);
            for (Prop f : flesh) if (f != null) f.discard();
        }
        // From the tail forward.
        double d = GAP * LINKS * (1 - Math.min(1, since / 100.0));
        Vec3[] at = line(position(), 2, Math.max(0.1, d), 1);
        level.sendParticles(ParticleTypes.CLOUD, at[1].x, Math.max(at[1].y, tide() - 1), at[1].z, 14, 1.4, 1.4, 1.4, 0.04);
        if (since == 104) level.playSound(null, home.x, tide(), home.z, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 6, 0.35f);
        if (since < END) return;
        // Where somebody can get at it.
        Vec3 on = home.add(rib(caught() > 0 ? caught() - 1 : 3));
        double step = Math.ceil((tide() + 1 - home.y) / LEDGE) * LEDGE;
        spills(level, "yesod_find", new Vec3(on.x + 2, home.y + Math.min(step, TALL - LEDGE) + 0.3, on.z + 2), 6);
        remember(level, "hurt", 0);
        beaten(level);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            for (Prop p : flesh) if (p != null) p.discard();
            for (Prop p : buoys) if (p != null) p.discard();
            for (Prop p : waves) p.discard();
            for (Prop p : new Prop[] {bell, clapper, tail}) if (p != null) p.discard();
        }
        super.remove(reason);
    }

    // ---- For the tests and the film ----

    /** Puts its head somewhere, going that way, with its body straight behind it. */
    public void lies(Vec3 at, Vec3 way) {
        heading = way.normalize();
        setPos(at.x, tide() - 3, at.z);
        setYRot(Zone.yaw(heading));
        trail.clear();
        leg = 0;
    }

    private int circles;

    /** It's the Prince from now on. */
    public void changes() {
        form(1);
    }

    @Override
    public void does(String what) {
        ServerLevel level = (ServerLevel) level();
        if (act() == Act.WAITS) begins(level);
        if (what.equals("CATCH")) {
            // Once and a bit round the middle rib, as if it had been led there.
            lies(home.add(rib(3)).add(6.5, 0, 0), new Vec3(0, 0, 1));
            if (act() != Act.RUNS) act(Act.PASSES);
            circles = 100;
            return;
        }
        ServerPlayer p = foe(level);
        if (what.startsWith("AT_")) {
            lies(home.add(0, 0, 0), new Vec3(1, 0, 0));
            act(Act.PASSES);
            Vec3 at = p == null ? home : p.position();
            ring(level, new Vec3(at.x, what.equals("AT_LEDGE") ? Math.max(tide(), at.y) : tide(), at.z), BRIGHT, null);
            return;
        }
        super.does(what);
    }
}
