package darktorch.fight;

import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import darktorch.fight.Track.At;
import darktorch.fight.Track.Loose;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import darktorch.abyss.mob.Blows;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The centipede of Gevurah, which has no place. It goes round the lips of islands and under them and across from one to the next, with a lamp
 * in every hand it has. Only how far its head has gone along its {@link Track} is moved; both sides lay the rest of it out along that.
 */
public final class Procession extends Fight<Procession.Act> {
    public enum Act {
        /** Going along its line: round and round, or over to somewhere else. */
        RUNS,
        /** Still, where it can be struck. */
        HALTS, SLACK, RESTS,
        RAKES, LUNGES,
        /** Its front goes up, and then all of it goes straight over the top. */
        RISES, OVERS,
        /** Under somebody, and then up through the ground there. */
        PLUNGES, BURSTS,
        SWINGS, SNATCHES, LASHES, TAKES, CHANGES
    }

    /** Its plates, the ends of them and of its head, and how long each is. */
    public static final int PLATES = 40, JOINTS = PLATES + 2, HANDS = 20;
    public static final double GAP = 2, LONG = GAP * (JOINTS - 1);
    /** How high its middle is off the rock. */
    public static final double HIGH = 1.1;
    /** How much of the line ahead of it is settled. */
    private static final int AHEAD = 14, BEHIND = (int) LONG + 8;

    private static final EntityDataAccessor<Float> ALONG = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.FLOAT), PACE = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.FLOAT),
            LENGTH = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.FLOAT), OUT = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Vector3fc> TIP = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.VECTOR3);
    /** What an act is about: a plate, or a hand. And the plates that hang slack: the first of them, and how many. */
    private static final EntityDataAccessor<Integer> ABOUT = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.INT), SLACK = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.INT);
    /** Which hands still have their lamps. */
    private static final EntityDataAccessor<Integer> LAMPS = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.INT);

    public final Track track = new Track();
    /** Its plates, and after them its hands. */
    private final Plate[] plates = new Plate[PLATES + HANDS];
    private At[] body = {};
    /** How far its head has gone, and how fast it's going. */
    private double along, pace;
    /** On a screen: the same, smoothed, and as they were a tick ago. */
    private double alongO;
    private Loose loose = Loose.NONE, looseO = Loose.NONE;

    public Procession(EntityType<? extends Procession> type, Level level) {
        super(type, level, "procession", Act.class, BossEvent.BossBarColor.RED);
        noPhysics = true;
        setNoGravity(true);
        for (int k = 0; k < plates.length; k++) plates[k] = new Plate(this, k);
    }

    // ---- One plate of it, to be struck ----

    public static final class Plate extends PartEntity<Procession> {
        public final int which;

        Plate(Procession of, int which) {
            super(of);
            this.which = which;
            refreshDimensions();
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {}

        @Override
        protected void readAdditionalSaveData(ValueInput in) {}

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {}

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return which < PLATES ? EntityDimensions.fixed(2.5f, 2.1f) : EntityDimensions.fixed(1.1f, 1.3f);
        }

        @Override
        public boolean isPickable() {
            return true;
        }

        /** It can be stood on, but only when it's still: nobody can be carried along at a run. */
        @Override
        public boolean canBeCollidedWith(@Nullable Entity other) {
            return which < PLATES && getParent().still() && other instanceof net.minecraft.world.entity.player.Player;
        }

        @Override
        public boolean is(Entity other) {
            return this == other || getParent() == other;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
            return getParent().struck(level, which, source, damage);
        }
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        // The first time it's asked, there are none yet.
        if (plates != null) for (int k = 0; k < plates.length; k++) if (plates[k] != null) plates[k].setId(id + k + 1);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setId(packet.getId());
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return plates;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ALONG, 0f).define(PACE, 0f).define(LENGTH, 0f).define(OUT, 0f).define(TIP, new Vector3f()).define(LAMPS, (1 << HANDS) - 1).define(ABOUT, -1).define(SLACK, 0);
    }

    // ---- Where it all is ----

    public boolean laid() {
        return !track.isEmpty();
    }

    /** Every joint of it, as it was or is or between the two. The first is the front of its head. */
    public At[] body(float partial) {
        return track.body(Mth.lerp(partial, alongO, along), JOINTS, GAP, new Loose(loose.length(), looseO.length() == loose.length() ? looseO.tip().lerp(loose.tip(), partial) : loose.tip(), Mth.lerp(partial, looseO.out(), loose.out())));
    }

    public double along(float partial) {
        return Mth.lerp(partial, alongO, along);
    }

    /** Blocks a tick. */
    public double pace() {
        return pace;
    }

    public boolean lit(int hand) {
        return (entityData.get(LAMPS) >> hand & 1) != 0;
    }

    /** The plate a hand is on, and the side of it: 1 is its left. */
    public static int plate(int hand) {
        return hand * 2 + 1;
    }

    public static int side(int hand) {
        return hand % 2 == 0 ? 1 : -1;
    }

    /** Where a hand is. */
    public Vec3 hand(int h) {
        return body.length < JOINTS ? position() : hand(body, h);
    }

    private static Vec3 hand(At[] body, int h) {
        At a = body[plate(h) + 1], b = body[plate(h) + 2];
        Vec3 way = a.pos().subtract(b.pos());
        way = way.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : way.normalize();
        return a.pos().lerp(b.pos(), 0.5).add(a.up().cross(way).scale(-side(h) * 2.9)).add(a.up().scale(0.8));
    }

    public boolean still() {
        return pace < 0.02 && (act() == Act.HALTS || act() == Act.SLACK || act() == Act.RESTS);
    }

    public int about() {
        return entityData.get(ABOUT);
    }

    /** Whether a plate hangs slack. */
    public boolean slack(int plate) {
        int at = entityData.get(SLACK);
        return act() == Act.SLACK && plate >= (at & 0xFF) && plate < (at & 0xFF) + (at >> 8);
    }

    private static Vec3 middle(At a) {
        return a.pos().add(a.up().scale(HIGH));
    }

    private void stands() {
        if (!laid()) return;
        body = track.body(along, JOINTS, GAP, loose);
        Vec3 head = middle(new At(body[0].pos().lerp(body[1].pos(), 0.5), body[0].up()));
        setPos(head.x, head.y - getBbHeight() / 2, head.z);
        Vec3 way = body[0].pos().subtract(body[1].pos());
        setYRot(Zone.yaw(way));
        yBodyRot = yHeadRot = getYRot();
        for (int k = 0; k < PLATES; k++) {
            Vec3 at = middle(new At(body[k + 1].pos().lerp(body[k + 2].pos(), 0.5), body[k + 1].up()));
            plates[k].setOldPosAndRot();
            plates[k].setPos(at.x, at.y - plates[k].getBbHeight() / 2, at.z);
        }
        for (int h = 0; h < HANDS; h++) {
            Vec3 at = hand(h);
            plates[PLATES + h].setOldPosAndRot();
            plates[PLATES + h].setPos(at.x, at.y - 0.65, at.z);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            double told = entityData.get(ALONG);
            alongO = along;
            pace = entityData.get(PACE);
            along += pace;
            // It's told where its head is once a tick, and not evenly.
            along = Math.abs(told - along) > 6 ? told : along + (told - along) * 0.2;
            if (Math.abs(along - alongO) > 6) alongO = along;
            looseO = loose;
            loose = new Loose(entityData.get(LENGTH), new Vec3(entityData.get(TIP)), entityData.get(OUT));
        }
        stands();
    }

    /** A screen is told where the line goes. */
    public void told(int from, List<At> line) {
        boolean first = track.isEmpty();
        track.put(from, line);
        track.forget((int) along - BEHIND - 20);
        if (first) along = alongO = entityData.get(ALONG);
    }

    // ---- Where it's going ----

    /** The islands it goes among: which there are near a place on the map, and how far the world is from the map. */
    public interface Land {
        List<Island> about(Vec3 at, double within);

        Vec3 off();
    }

    /** The land of the floor it's on. */
    static @Nullable Land land(ServerLevel level, Vec3 at) {
        if (level.dimension() != Abyss.LEVEL) return null;
        AbyssMap map = AbyssLight.map(level);
        int slab = Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
        Vec3 off = at.subtract(Slabs.virtual(at));
        return new Land() {
            @Override
            public List<Island> about(Vec3 v, double within) {
                return map.islands(slab, v.x - within, v.z - within, v.x + within, v.z + within, v.y - within, v.y + within);
            }

            @Override
            public Vec3 off() {
                return off;
            }
        };
    }

    private @Nullable Land land;
    private @Nullable Rim rim;
    /** Where the end of the line is: how far round this edge, how far in, and which way round it goes. */
    private double round, in;
    private int way = 1;
    /** The lengths of the line that go through the air. */
    private final List<int[]> spans = new ArrayList<>();
    /** How far in it means to run. */
    private double keeps = Rim.LIP;

    private static final java.util.Map<Long, java.util.Optional<Rim>> RIMS = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<Long, java.util.Optional<Rim>> eldest) {
            return size() > 160;
        }
    });

    static @Nullable Rim rim(Island i) {
        return RIMS.computeIfAbsent(i.hash() ^ Double.doubleToLongBits(i.x()) * 31 ^ Double.doubleToLongBits(i.z()), k -> java.util.Optional.ofNullable(Rim.of(i))).orElse(null);
    }

    public @Nullable Rim rim() {
        return rim;
    }

    /** Puts all of it round an island, its head so far round the edge. */
    public boolean put(Land land, Island i, double at, double in, int way) {
        Rim r = rim(i);
        if (r == null) return false;
        this.land = land;
        rim = r;
        this.way = way;
        this.in = keeps = in;
        round = at - way * (LONG + 10);
        track.put(0, List.of());
        lay(r.run(round, in, way * (LONG + 10), in, 1));
        round = at;
        along = alongO = LONG + 6;
        stands();
        home(position(), getYRot());
        return true;
    }

    /** More of the line, in the map's own coordinates, from the end of what there is. */
    private void lay(List<At> more) {
        int keep = (int) Math.max(Math.ceil(along) + 2, track.end() - 6);
        List<At> rough = new ArrayList<>(track.isEmpty() ? List.of() : track.from(keep));
        int from = track.isEmpty() ? 0 : track.end() - rough.size();
        for (At a : more) rough.add(new At(a.pos().add(land.off()), a.up()));
        List<At> even = Track.even(rough, 6);
        track.put(from, even);
        if (level() instanceof ServerLevel level) FightNet.track(level, this, from, even);
    }

    private void run(double by) {
        double eases = 0.5, to = keeps - in;
        int n = (int) Math.ceil(Math.abs(by));
        List<At> line = new ArrayList<>();
        for (int k = 0; k <= n; k++) line.add(round(round + way * by * k / Math.max(1, n), in + Math.signum(to) * Math.min(Math.abs(to), k * eases)));
        lay(line);
        double was = in;
        in += Math.signum(to) * Math.min(Math.abs(to), by * eases);
        beneath = in == Rim.UNDER && was == in ? beneath + by : 0;
        round += way * by;
    }

    // ---- What stands in its way ----

    /** How much of the line behind its end is all along the underside. */
    private double beneath;
    /** For each place round this edge, over it and under it, how much further in it has to run to be clear of what stands there, and if it can't, how far over that it has to go. */
    private final java.util.Map<Integer, double[]> clears = new java.util.HashMap<>();
    private @Nullable Rim cleared;
    private static final int EASES = 12;

    /** A place on this edge, and clear of whatever stands on it: a great sword, a ruin, or what somebody has built. */
    private At round(double t, double in) {
        if (cleared != rim) {
            clears.clear();
            cleared = rim;
        }
        double over = 0, up = 0, f = in >= 0 ? Math.min(1, in / Rim.LIP) : Math.min(1, in / Rim.UNDER);
        if (f > 0.05 && level() instanceof ServerLevel level) for (int k = -EASES; k <= EASES; k++) {
            double[] c = clears(level, (int) Math.floor(t) + k, in < 0);
            double near = 1 - ease((Math.abs(k) - 3) / (EASES - 3.0));
            over = Math.max(over, c[0] * near);
            up = Math.max(up, c[1] * near);
        }
        At a = rim.at(t, in + over * f);
        return up == 0 ? a : new At(a.pos().add(0, in < 0 ? -up * f : up * f, 0), a.up());
    }

    private double[] clears(ServerLevel level, int t, boolean below) {
        int key = Math.floorMod(t, rim.length()) * 2 + (below ? 1 : 0);
        double[] had = clears.get(key);
        if (had != null) return had;
        double[] best = {0, 0};
        double low = Double.MAX_VALUE;
        for (int k = 0; k < (below ? 1 : 7); k++) {
            At a = rim.at(t, below ? Rim.UNDER : Rim.LIP + k * 2);
            double high = stands(level, a.pos().add(land.off()), below);
            // Nobody's near enough for it to be there yet.
            if (high < 0) return best;
            if (high < low) {
                low = high;
                best = new double[] {k * 2, high};
            }
            if (high == 0) break;
        }
        clears.put(key, best);
        return best;
    }

    /** How far up from a place what's standing on it goes, or down if it's hanging, or less than nothing if there's no land there to tell by. */
    private static double stands(ServerLevel level, Vec3 at, boolean below) {
        net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();
        if (!level.isLoaded(p.set(at.x, at.y, at.z))) return -1;
        int first = (int) Math.floor(at.y + (below ? -1.6 : 1.1)), none = 0, high = 0;
        for (int y = 0; y < 24 && none < 4; y++) {
            boolean any = false;
            for (int k = 0; k < 9 && !any; k++) {
                p.set(Math.floor(at.x) + (k / 3 - 1) * 1.4 + 0.5, first + (below ? -y : y), Math.floor(at.z) + (k % 3 - 1) * 1.4 + 0.5);
                any = !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
            }
            none = any ? 0 : none + 1;
            if (any) high = y + 1;
        }
        return high;
    }

    /** A line over the top of an island, lifted over what stands in the way of it, or null if something's too tall for that. */
    private @Nullable List<At> lifted(List<At> line) {
        if (!(level() instanceof ServerLevel level)) return line;
        double[] up = new double[line.size()];
        for (int k = 0; k < up.length; k++) if ((up[k] = Math.max(0, stands(level, line.get(k).pos().add(land.off()), false))) > 5) return null;
        List<At> out = new ArrayList<>();
        for (int k = 0; k < up.length; k++) {
            double most = 0;
            for (int j = Math.max(0, k - 8); j < Math.min(up.length, k + 9); j++) most = Math.max(most, up[j] * (1 - ease((Math.abs(k - j) - 1) / 7.0)));
            out.add(new At(line.get(k).pos().add(0, most, 0), line.get(k).up()));
        }
        return out;
    }

    /** Whether nothing stands in a way over to another island. */
    private boolean open(Rim.Crossing c) {
        if (!(level() instanceof ServerLevel level)) return true;
        List<At> line = c.line(1, 1);
        for (int k = 6; k < line.size() - 6; k += 2) {
            Vec3 v = line.get(k).pos().add(land.off());
            net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(v);
            if (level.isLoaded(p) && !level.noBlockCollision(null, net.minecraft.world.phys.AABB.ofSize(v, 2.2, 2.2, 2.2))) return false;
        }
        return true;
    }

    /** Runs on to where it can leave, and goes over. */
    void cross(Rim.Crossing c) {
        int n = rim.length();
        double to = Mth.positiveModulo(way * (c.t() - round), n);
        // Not if there's no room to get there.
        if (to < Math.abs(c.in() - in) * 2) to += n;
        // It may be nearer the other way, but something this long doesn't turn in its own length.
        keeps = c.in();
        run(to);
        Vec3 now = rim.at(c.t() + way * 2, c.in()).pos().subtract(rim.at(c.t() - way * 2, c.in()).pos()), then = c.to().at(c.toT() + 2, c.toIn()).pos().subtract(c.to().at(c.toT() - 2, c.toIn()).pos());
        int toWay = now.add(c.to().at(c.toT(), c.toIn()).pos().subtract(rim.at(c.t(), c.in()).pos()).normalize()).dot(then) >= 0 ? 1 : -1;
        int from = track.end();
        lay(c.line(way, toWay));
        spans.add(new int[] {from, track.end()});
        rim = c.to();
        round = c.toT();
        in = c.toIn();
        way = toWay;
        keeps = Rim.LIP;
        home(rim.at(round, in).pos().add(land.off()), getYRot());
    }

    /** The ways off this island to others. */
    List<Rim.Crossing> ways(double reach) {
        List<Rim.Crossing> out = new ArrayList<>();
        Island here = rim.island;
        List<Island> about = land.about(new Vec3(here.x(), here.y(), here.z()), here.r() * 1.3 + 60 + reach);
        for (Island o : about) {
            if (o.hash() == here.hash() || Math.hypot(o.x() - here.x(), o.z() - here.z()) > (here.r() + o.r()) * 1.15 + reach || Math.abs(o.y() - here.y()) > reach + 30) continue;
            Rim r = rim(o);
            Rim.Crossing c = r == null ? null : rim.to(r, about, reach, this::open);
            if (c != null) out.add(c);
        }
        return out;
    }

    // ---- Each tick ----

    /** Whether it's fighting, and not just going by. */
    private boolean roused;
    /** Until it does something; since it last went over to another island; since it last found something to do. */
    private int next = 60, stayed, stuck;
    private Act did = Act.RUNS, didBefore = Act.RUNS;
    /** Where the line stops until what's being done is done, or none. */
    private double stops = -1;
    private Vec3 aim = Vec3.ZERO, ledge = Vec3.ZERO, was = Vec3.ZERO;
    private @Nullable Zone zone;
    private @Nullable Seat held;
    private int heldBy = -1;
    private int taken;
    private float armHurt;
    private final float[] legs = new float[PLATES], hands = new float[HANDS];
    private final int[] grown = new int[PLATES];
    private final List<net.minecraft.core.BlockPos> dropped = new ArrayList<>();
    private final java.util.Map<java.util.UUID, Integer> shoved = new java.util.HashMap<>();
    private double worn = 1;
    private long mends;
    /** Nothing of it strikes before this. */
    private int spares;

    public boolean roused() {
        return roused;
    }

    @Override
    protected boolean bars() {
        return roused;
    }

    @Override
    protected boolean barred(ServerPlayer p) {
        return joined(p) && p.distanceToSqr(this) < 64 * 64;
    }

    @Override
    protected double leash() {
        return number("leash", 90);
    }

    @Override
    protected float floor() {
        return form() == 0 ? 0.5f : 0;
    }

    @Override
    protected double single() {
        return number("blow_most", 50);
    }

    @Override
    protected double burst() {
        return number("burst", 0.14);
    }

    @Override
    protected int colour() {
        return 0xFF8A2A;
    }

    @Override
    protected int dying() {
        return 150;
    }

    @Override
    public void begins(ServerLevel level) {
        // It knows whether anybody lives here, before they can change that.
        if (rim != null && !roused) lived(level);
        roused = true;
        breaks();
        if (act() == Act.RESTS) act(Act.RUNS);
        next = 50;
        stayed = stuck = 0;
        calls(recall(level, "known") == 0 && Lairs.Ledger.of(level).get("procession#known") == 0 ? net.minecraft.network.chat.Component.empty() : getType().getDescription());
        cry(SoundEvents.RAVAGER_ROAR, 3, 0.6f);
        cry(SoundEvents.CHAIN_PLACE, 3, 0.5f);
    }

    /** Everybody's gone. It goes back to its round, and keeps its wounds for a while. */
    @Override
    protected void alone(ServerLevel level) {
        setHealth((float) Math.max(1, getMaxHealth() * worn));
        mends = level.getGameTime() + 20 * 60 * 10;
        if (walk != null) Rounds.worn(walk.key(), worn, mends);
        calms(level);
    }

    private void calms(ServerLevel level) {
        roused = false;
        lets(level, null);
        loosens();
        stops = -1;
        entityData.set(SLACK, 0);
        act(Act.RUNS);
        stayed = 0;
    }

    @Override
    public void does(String what) {
        if (what.equals("CROSSES")) stayed = 9999;
        else {
            Act to = Act.valueOf(what);
            // The rest need somebody to aim at.
            if (to == Act.CHANGES || to == Act.RUNS || to == Act.RESTS) {
                super.does(what);
                // Told to run, it runs for a while.
                stops = -1;
                loosens();
                next = 400;
            }
            else if (level() instanceof ServerLevel level && foe(level) instanceof ServerPlayer p) {
                if (to == Act.PLUNGES) under(p);
                else if (to == Act.TAKES) taking(level);
                else tries(level, p, to);
            }
        }
    }

    private void cry(net.minecraft.sounds.SoundEvent what, float loud, float pitch) {
        sound(what, loud, pitch);
    }

    private void from(Vec3 at, net.minecraft.sounds.SoundEvent what, float loud, float pitch) {
        level().playSound(null, at.x, at.y, at.z, what, net.minecraft.sounds.SoundSource.HOSTILE, loud, pitch);
    }

    @Override
    protected void fight(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        if (rim == null) {
            Land here = land(level, position());
            if (here == null || !near(here)) {
                discard();
                return;
            }
        }
        if (roused) worn = left();
        else if (mends > 0 && level.getGameTime() > mends) {
            mends = 0;
            mend(pool());
            if (form() > 0) form(0);
        }
        if (form() == 0 && left() <= floor() + 0.001f && act() != Act.CHANGES && !aloft(along)) {
            loosens();
            lets(level, null);
            act(Act.CHANGES);
        }
        next--;
        stayed++;
        ServerPlayer foe = roused ? foe(level) : null;
        double want = switch (act()) {
            case RUNS -> !roused ? number("travels", 0.7) : aloft(along) ? number("crosses", 0.7) : form() > 0 ? number("hunts", 0.6) : number("runs", 0.5);
            case OVERS -> number("crosses", 0.7);
            case RISES, PLUNGES -> there ? 0 : number("crosses", 0.7);
            case BURSTS -> !out ? Math.max(1.1, rush) : 0;
            case TAKES -> since < number("holds", 60) ? number("runs", 0.5) : 0;
            default -> 0;
        };
        acts(level, foe);
        moves(level, want);
        steps(level);
        if (held != null) carries(level);
        for (int k = 0; k < PLATES; k++) if (legs[k] > 0 && --grown[k] <= 0) legs[k] = 0;
        patters(level);
    }

    /** For the tests: what it's about to do, and where. */
    public String says() {
        return act() + " " + since + " aim " + aim + " zone " + zone + " head " + tip() + " out " + loose.out() + " ledge " + ledge + " along " + (int) along + " stops " + (int) stops + " end " + track.end() + " there " + there + " pace " + pace + (aloft(along + 6) ? " aloft" : "");
    }

    private boolean aloft(double at) {
        for (int[] s : spans) if (at > s[0] - 3 && at < s[1] + 1) return true;
        return false;
    }

    private void moves(ServerLevel level, double want) {
        pace = Mth.approach((float) pace, (float) want, pace < want ? act() == Act.BURSTS ? 2 : act() == Act.PLUNGES ? 0.1f : 0.04f : act() == Act.BURSTS ? 9 : stops >= 0 && stops - along < 3 ? 0.3f : 0.1f);
        alongO = along;
        if (stops < 0) for (int k = 0; k < 4 && act() != Act.RESTS && track.end() - along < AHEAD; k++) plans(level);
        along = Math.min(along + pace, stops < 0 ? track.end() - 2 : Math.max(along, stops));
        track.forget((int) along - BEHIND);
        spans.removeIf(s -> s[1] < along - LONG - 4);
        entityData.set(ALONG, (float) along);
        entityData.set(PACE, (float) pace);
    }

    /** It's dry, and there are eighty of them. */
    private void patters(ServerLevel level) {
        if (pace < 0.1 || tickCount % 3 != 0 || body.length < JOINTS) return;
        At a = body[getRandom().nextInt(JOINTS)];
        from(a.pos(), getRandom().nextBoolean() ? SoundEvents.SPIDER_STEP : SoundEvents.POINTED_DRIPSTONE_HIT, 3.4f, 1.1f + getRandom().nextFloat() * 0.6f);
        if (tickCount % 12 == 0) from(a.pos(), SoundEvents.CHAIN_STEP, 1.2f, 0.7f);
    }

    /** Whoever's in its way when it isn't fighting them is gone over. */
    private void steps(ServerLevel level) {
        shoved.values().removeIf(t -> t < tickCount);
        if (pace < 0.3 || body.length < JOINTS) return;
        for (ServerPlayer p : level.players()) {
            if (roused && joined(p) || shoved.containsKey(p.getUUID()) || !Blows.fair(p) || p.distanceToSqr(this) > 100 * 100) continue;
            for (At a : body) {
                if (p.position().add(0, 0.9, 0).distanceToSqr(middle(a)) > 1.9 * 1.9) continue;
                shoved.put(p.getUUID(), tickCount + 60);
                again();
                hit(level, p, number("step", 2), false);
                Vec3 away = p.position().subtract(a.pos());
                // Inland, and not over the edge.
                if (rim != null) away = new Vec3(rim.island.x(), 0, rim.island.z()).add(land.off()).subtract(p.position());
                Blows.push(p, away, 0.9, 0.35);
                break;
            }
        }
    }

    // ---- Where it goes next ----

    private void plans(ServerLevel level) {
        ServerPlayer foe = roused ? foe(level) : null;
        if (foe == null) {
            wanders(level);
            return;
        }
        Vec3 v = foe.position().subtract(land.off());
        Island on = under(v);
        boolean here = on == null || on.hash() == rim.island.hash();
        boolean below = v.y < rim.island.y() - rim.island.thick() * 0.5 - 2 && Math.hypot(v.x - rim.island.x(), v.z - rim.island.z()) < rim.island.r() * 1.3 + 16;
        // It follows whoever goes, and every so often it goes by itself and comes back.
        if (!here && !below || stayed > (lived && livedOn == rim.island ? 200 : ticks("leaves", 800))) {
            Rim.Crossing best = null;
            double least = Double.MAX_VALUE;
            for (Rim.Crossing c : ways(number("gap", 45))) {
                if (strung(c)) continue;
                Island i = c.to().island;
                double d = on != null && i.hash() == on.hash() ? here ? 1e6 : -1 : Math.sqrt(Mth.square(i.x() - v.x) + Mth.square((i.y() - v.y) * 1.5) + Mth.square(i.z() - v.z));
                if (d < least) {
                    least = d;
                    best = c;
                }
            }
            stayed = 0;
            if (best != null) {
                cross(best);
                return;
            }
        }
        keeps = below ? Rim.UNDER : Rim.LIP;
        run(10);
    }

    /** Whether some of it is still strung across there, and it'd be going back down itself. */
    private boolean strung(Rim.Crossing c) {
        Vec3 a = c.from().at(c.t(), c.in()).pos().add(land.off()), b = c.to().at(c.toT(), c.toIn()).pos().add(land.off());
        for (int[] s : spans) for (int k = s[0]; k <= s[1] && k < track.end(); k += 3) {
            Vec3 on = track.at(k).pos(), go = b.subtract(a);
            double f = Math.clamp(on.subtract(a).dot(go) / Math.max(1, go.lengthSqr()), 0, 1);
            if (on.distanceTo(a.add(go.scale(f))) < 6) return true;
        }
        return false;
    }

    /** What somebody stands on, or flies over, on the map. */
    private @Nullable Island under(Vec3 v) {
        Island best = null;
        double least = 40;
        for (Island i : land.about(v, 60)) {
            int[] c = AbyssMap.column(i, v.x, v.z);
            if (c == null || v.y < c[0] - 1 || v.y - c[0] > least) continue;
            least = v.y - c[0];
            best = i;
        }
        return best;
    }

    private int laps;
    /** The round it goes when nobody's fighting it. */
    private Rounds.@Nullable Walk walk;

    void walks(Rounds.Walk w) {
        walk = w;
        if (in == Rim.UNDER) beneath = LONG + 10;
    }

    /** It was hurt before, and hasn't mended. */
    void hurtAlready(double left, long until) {
        worn = left;
        mends = until;
        setHealth((float) Math.max(1, getMaxHealth() * left));
    }

    private void wanders(ServerLevel level) {
        if (walk != null) {
            long now = level.getGameTime();
            int to = walk.at(now), at = walk.of(rim.island, to);
            Island next = at < 0 || at == to ? null : walk.get(at + 1);
            if (at == to) {
                boolean rests = walk.rests(now) && !lived(level);
                if (rests && in == Rim.UNDER && beneath > LONG) {
                    act(Act.RESTS);
                    camps(level);
                    return;
                }
                keeps = rests || walk.here(now) % 1400 > 700 ? Rim.UNDER : Rim.LIP;
                run(14);
                return;
            }
            List<Rim.Crossing> ways = ways(45);
            Rim.Crossing best = null;
            double least = Double.MAX_VALUE;
            Island t = walk.get(to);
            for (Rim.Crossing c : ways) {
                Island i = c.to().island;
                double d = next != null && i.hash() == next.hash() ? -1 : Math.hypot(i.x() - t.x(), i.z() - t.z()) + Math.abs(i.y() - t.y());
                if (d < least) {
                    least = d;
                    best = c;
                }
            }
            if (best != null) cross(best);
            else run(14);
            return;
        }
        if (stayed < 9999 && laps++ < 8) {
            keeps = laps >= 3 && laps < 7 ? Rim.UNDER : Rim.LIP;
            run(14);
            return;
        }
        laps = stayed = 0;
        List<Rim.Crossing> ways = ways(45);
        if (!ways.isEmpty()) cross(ways.get(getRandom().nextInt(ways.size())));
        else run(14);
    }

    // ---- Lying still ----

    private final List<Prop> camp = new ArrayList<>();

    /** It lies underneath, out of sight, with its lamps set out on top, as if somebody had camped there. */
    private void camps(ServerLevel level) {
        for (int h = 0; h < HANDS; h++) if (lit(h)) {
            Vec3 at = rim.at(rim.length() * (h + 0.5) / HANDS, 7).pos().add(land.off());
            at = ground(level, at.add(0, 2, 0));
            if (Math.abs(at.y - rim.at(rim.length() * (h + 0.5) / HANDS, 7).pos().y - land.off().y) < 5) camp.add(Prop.put(level, this, "camp", at, h * 37, 0.7, 0.8));
        }
    }

    private void breaks() {
        camp.forEach(net.minecraft.world.entity.Entity::discard);
        camp.clear();
    }

    private boolean takes(Prop what, ServerPlayer by) {
        if (!camp.contains(what) || roused) return false;
        from(what.position(), SoundEvents.LANTERN_BREAK, 2, 0.7f);
        what.discard();
        join(by);
        begins((ServerLevel) level());
        return true;
    }

    @Override
    protected boolean used(ServerLevel level, Prop what, ServerPlayer by, int held) {
        return takes(what, by);
    }

    @Override
    protected boolean struck(ServerLevel level, Prop what, DamageSource source, float damage) {
        return source.getEntity() instanceof ServerPlayer p && takes(what, p);
    }

    private boolean on(net.minecraft.core.BlockPos p) {
        return Math.abs(p.getY() - livedOn.y()) < 40 && AbyssMap.column(livedOn, p.getX() + 0.5 - land.off().x, p.getZ() + 0.5 - land.off().z) != null;
    }

    private long livedAsked;
    private boolean lived;
    private @Nullable Island livedOn;

    /** Whether somebody has a bed or a chest here. It goes by such an island, and never stops on it. */
    private boolean lived(ServerLevel level) {
        // What's put down in a fight doesn't count.
        if (livedOn == rim.island && roused) return lived;
        if (livedOn == rim.island && level.getGameTime() < livedAsked + 600) return lived;
        livedOn = rim.island;
        livedAsked = level.getGameTime();
        Vec3 o = new Vec3(livedOn.x(), livedOn.y(), livedOn.z()).add(land.off());
        double r = livedOn.r() * 1.3;
        for (int cx = (int) Math.floor((o.x - r) / 16); cx <= (o.x + r) / 16; cx++) for (int cz = (int) Math.floor((o.z - r) / 16); cz <= (o.z + r) / 16; cz++) {
            if (!level.hasChunk(cx, cz)) continue;
            net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunk(cx, cz);
            for (var b : chunk.getBlockEntities().values()) if (b instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c && c.getLootTable() == null && on(b.getBlockPos())) return lived = true;
            boolean[] bed = {false};
            chunk.findBlocks(s -> s.getBlock() instanceof net.minecraft.world.level.block.BedBlock, (p, s) -> bed[0] |= on(p));
            if (bed[0]) return lived = true;
        }
        return lived = false;
    }

    // ---- What it does ----

    private void goes(Act to) {
        again();
        zone = null;
        there = false;
        didBefore = did;
        did = to;
        stuck = 0;
        was = tip();
        act(to);
        since = 0;
    }

    private Vec3 tip() {
        return body.length == 0 ? position() : body[0].pos();
    }

    private void ends(int rests) {
        loosens();
        stops = -1;
        act(Act.RUNS);
        next = rests + getRandom().nextInt(30);
    }

    private void halts(int ticks) {
        loosens();
        entityData.set(ABOUT, ticks);
        act(Act.HALTS);
    }

    /** All of it, or some of it, lets go. */
    private void slack(int from, int many, int ticks) {
        loosens();
        entityData.set(SLACK, from | many << 8);
        entityData.set(ABOUT, ticks);
        stops = -1;
        act(Act.SLACK);
        since = 0;
        spares = tickCount + ticks + ticks("spares", 100);
        cry(SoundEvents.IRON_GOLEM_DAMAGE, 3, 0.5f);
    }

    private void loosens() {
        entityData.set(LENGTH, 0f);
        entityData.set(OUT, 0f);
        loose = Loose.NONE;
    }

    /** Puts the end of so much of it somewhere in the world, all or some of the way out. */
    private void reaches(double length, Vec3 end, double out) {
        At a = track.at(length < 0 ? along - LONG : along);
        Vec3 tip = end.subtract(a.pos());
        entityData.set(LENGTH, (float) length);
        entityData.set(TIP, tip.toVector3f());
        entityData.set(OUT, (float) out);
        loose = new Loose(length, tip, out);
    }

    private static double ease(double x) {
        x = Math.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** Whoever carries the most light, or stands by the most of it, or else whoever struck it last. */
    @Override
    protected @Nullable ServerPlayer foe(ServerLevel level) {
        ServerPlayer best = super.foe(level);
        int most = 0;
        for (ServerPlayer p : fighters(level)) {
            int light = 0;
            for (var s : new net.minecraft.world.item.ItemStack[] {p.getMainHandItem(), p.getOffhandItem()}) if (s.getItem() instanceof net.minecraft.world.item.BlockItem b) light = Math.max(light, b.getBlock().defaultBlockState().getLightEmission(level, p.blockPosition()));
            for (var q : dropped) if (q.closerToCenterThan(p.position(), 6)) light = Math.max(light, 15);
            if (light > most) {
                most = light;
                best = p;
            }
        }
        return best;
    }

    /** Somewhere on solid rock a little in from the edge, for somebody to be put down. */
    private @Nullable Vec3 ledge(ServerLevel level, Vec3 near) {
        double at = rim.nearest(near.x - land.off().x, near.z - land.off().z);
        for (int k = 0; k < 24; k++) {
            At a = rim.at(at + (k % 2 == 0 ? 1 : -1) * (k / 2) * 4, 7);
            Vec3 v = a.pos().add(land.off());
            net.minecraft.core.BlockPos.MutableBlockPos p = net.minecraft.core.BlockPos.containing(v.x, v.y + 3, v.z).mutable();
            for (int j = 0; j < 9; j++, p.move(0, -1, 0)) {
                if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getFluidState(p.above()).isEmpty()) continue;
                if (level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty()) return new Vec3(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5);
                break;
            }
        }
        return null;
    }

    private boolean sees(ServerLevel level, Vec3 from, ServerPlayer p) {
        return level.clip(new net.minecraft.world.level.ClipContext(from, p.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    /** Begins one of them if it can be done from here. */
    private boolean tries(ServerLevel level, ServerPlayer p, Act what) {
        if (body.length < JOINTS) return false;
        Vec3 at = p.position(), head = tip();
        switch (what) {
            case SNATCHES -> {
                if (head.distanceTo(at) > number("snatch_far", 26) || !sees(level, head.add(body[0].up().scale(3)), p) || !(ledge(level, at) instanceof Vec3 l)) return false;
                ledge = l;
                goes(what);
                cry(SoundEvents.RAVAGER_STUNNED, 3, 0.7f);
            }
            case LASHES -> {
                Vec3 pivot = track.at(along - LONG + LASH).pos();
                if (pivot.distanceTo(at) > number("lash_far", 44) || pivot.distanceTo(at) < 8 || !(ledge(level, at) instanceof Vec3 l)) return false;
                ledge = l;
                was = body[JOINTS - 1].pos();
                goes(what);
                was = body[JOINTS - 1].pos();
                aim = at.add(0, 0.9, 0);
                from(was, SoundEvents.CHAIN_BREAK, 3, 0.5f);
            }
            case SWINGS -> {
                if (body[0].up().y > -0.3 || !(ledge(level, at) instanceof Vec3 l)) return false;
                At h = track.at(along - HANG);
                Vec3 to = at.subtract(h.pos());
                if (h.up().y > -0.2 || to.y > -2 || to.length() > HANG + 4) return false;
                ledge = l;
                goes(what);
                aim = to.horizontalDistance() < 1 ? track.way(along - HANG).multiply(1, 0, 1).normalize() : to.multiply(1, 0, 1).normalize();
                cry(SoundEvents.CHAIN_PLACE, 3, 0.4f);
            }
            case RAKES -> {
                int best = -1;
                double least = 6.5;
                for (int k = 3; k < PLATES - 3; k++) {
                    double d = body[k + 1].pos().distanceTo(at);
                    if (body[k + 1].up().y > 0.5 && d < least) {
                        least = d;
                        best = k;
                    }
                }
                if (best < 0) return false;
                goes(what);
                At a = body[best + 1];
                Vec3 run = track.way(along - (best + 1) * GAP).multiply(1, 0, 1).normalize(), in = new Vec3(run.z, 0, -run.x);
                if (in.dot(at.subtract(a.pos())) < 0) in = in.scale(-1);
                // It stops as it does this, and slides on a little.
                double slides = pace * pace / 0.2;
                entityData.set(ABOUT, best | (in.dot(a.up().cross(run)) > 0 ? 0 : 1) << 8);
                zone = Zone.lane(a.pos().add(run.scale(slides - 6)).add(in.scale(3.4)), Zone.yaw(run), 12, 5).tall(2, 3);
                aim = in;
                mark(level, zone, RAKE);
                from(a.pos(), SoundEvents.CHAIN_PLACE, 3, 1.2f);
            }
            case LUNGES -> {
                Vec3 to = at.subtract(head);
                if (to.horizontalDistance() > number("lunge_far", 15) || to.horizontalDistance() < 2 || Math.abs(to.y) > 5 || body[0].up().y < 0.4 || !sees(level, head.add(0, 2, 0), p)) return false;
                Vec3 run = to.multiply(1, 0, 1).normalize();
                double far = number("lunge_far", 15);
                aim = ground(level, head.add(run.scale(far))).add(0, 0.2, 0);
                if (Math.abs(aim.y - head.y) > 7) aim = new Vec3(aim.x, at.y, aim.z);
                // It lies over what's between, and not through it.
                double over = aim.y;
                for (double f = 0.35; f < 1; f += 0.1) over = Math.max(over, head.y + (ground(level, head.lerp(aim, f)).y + 0.2 - head.y) / f);
                if (over > aim.y + 2) return false;
                aim = new Vec3(aim.x, over, aim.z);
                goes(what);
                zone = Zone.lane(head, Zone.yaw(run), far, 3.4).tall(4, 6);
                mark(level, zone, LUNGE);
                cry(SoundEvents.RAVAGER_ATTACK, 3, 0.5f);
            }
            case RISES -> {
                if (body[0].up().y < 0.4 || in < 0 || aloft(track.end() - 1)) return false;
                goes(what);
                // It goes up from where the line ends.
                stops = track.end() - 3;
                aim = at;
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** How long each gives warning, in ticks; how much of it hangs, and how much of its tail it whips. */
    public static final int RAKE = 18, LUNGE = 24, RISE = 24, SWING = 30, SNATCH = 30, LASHED = 26, PLUNGE = 30, TAKE = 14;
    public static final double HANG = 26, REAR = 40, LASH = 48;

    private void acts(ServerLevel level, @Nullable ServerPlayer foe) {
        switch (act()) {
            case RUNS -> {
                if (foe == null) return;
                if (++stuck > ticks("gives_up", 1200)) {
                    for (ServerPlayer p : fighters(level)) leave(p);
                    mends = 1;
                    calms(level);
                    return;
                }
                if (tickCount < spares || aloft(along)) return;
                // An empty hand takes whoever it's going by, whatever else it had in mind.
                if (tickCount >= taken && taking(level)) {
                    taken = tickCount + ticks("takes_again", 160);
                    return;
                }
                if (next > 0) return;
                next = 10;
                chooses(level, foe);
            }
            case HALTS, SLACK -> {
                if (since < about()) return;
                entityData.set(SLACK, 0);
                ends(ticks("between", 40));
            }
            case RAKES -> {
                if (since == RAKE) {
                    for (ServerPlayer p : strike(level, zone, number("rake", 3), true, 0, 0.3)) Blows.push(p, aim, 0.9, 0.3);
                    from(zone.at(), SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6f);
                }
                if (since >= RAKE + 10) halts(ticks("halts", 40));
            }
            case LUNGES -> lunges(level);
            case RISES -> rises(level);
            case OVERS -> {
                overs(level, number("over", 4));
                if (along > stops - 1.5) halts(ticks("halts", 40));
            }
            case PLUNGES -> plunges(level, foe);
            case BURSTS -> bursts(level);
            case SWINGS -> swings(level);
            case SNATCHES -> snatches(level, foe);
            case LASHES -> lashes(level);
            case TAKES -> takes(level);
            case CHANGES -> {
                double up = ease(since / 30.0) * (1 - ease((since - 62) / 18.0));
                reaches(REAR, track.at(along).pos().add(body[JOINTS / 4].up().scale(10)).add(track.way(along).scale(-8)), up);
                if (since == 40) {
                    form(1);
                    from(position(), SoundEvents.IRON_TRAPDOOR_CLOSE, 4, 0.5f);
                    for (int h = 0; h < HANDS; h++) if (lit(h)) level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, hand(h).x, hand(h).y, hand(h).z, 6, 0.2, 0.2, 0.2, 0.01);
                }
                if (since >= 80) ends(40);
            }
            case RESTS -> {
                if (roused || walk == null || !walk.rests(level.getGameTime())) {
                    breaks();
                    act(Act.RUNS);
                }
            }
        }
    }

    private void chooses(ServerLevel level, ServerPlayer p) {
        Vec3 at = p.position();
        boolean up = up(p) > 12 && aloft(p) || p.isFallFlying();
        List<Act> may = new ArrayList<>();
        if (up) {
            for (int k = 0; k < 3; k++) may.add(Act.SNATCHES);
            may.add(Act.SWINGS);
            may.add(Act.SWINGS);
            may.add(Act.LASHES);
            may.add(Act.LASHES);
        } else {
            if (at.y < tip().y - 3) for (int k = 0; k < 4; k++) may.add(Act.SWINGS);
            for (int k = 0; k < 3; k++) may.add(Act.RAKES);
            for (int k = 0; k < 4; k++) may.add(Act.LUNGES);
            may.add(Act.RISES);
            may.add(Act.RISES);
            may.add(Act.PLUNGES);
            // Up on something, and out of its way.
            if (at.y > tip().y + 5) for (int k = 0; k < 3; k++) may.add(Act.SNATCHES);
        }
        java.util.Collections.shuffle(may, new java.util.Random(getRandom().nextLong()));
        for (Act a : may) {
            if (a == did && a == didBefore) continue;
            if (a == Act.PLUNGES ? under(p) : tries(level, p, a)) return;
        }
    }

    private void lunges(ServerLevel level) {
        Vec3 head = track.at(along).pos(), run = aim.subtract(head).multiply(1, 0, 1).normalize(), drawn = head.add(0, 4, 0).subtract(run.scale(3));
        if (since <= LUNGE) reaches(22, drawn, ease(since / 12.0));
        else if (since <= LUNGE + 4) reaches(22, drawn.lerp(aim, (since - LUNGE) / 4.0), 1);
        else if (since <= LUNGE + 46) reaches(22, aim, 1);
        else reaches(22, aim, 1 - ease((since - LUNGE - 46) / 14.0));
        if (since == LUNGE + 3) {
            strike(level, zone, number("lunge", 5), true, 1, 0.3);
            from(aim, SoundEvents.RAVAGER_STEP, 3, 0.5f);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, aim.x, aim.y + 0.3, aim.z, 8, 0.8, 0.1, 0.8, 0.01);
        }
        if (since >= LUNGE + 60) ends(ticks("between", 40));
    }

    /** A shield stops its head, and whoever holds it slides back. */
    @Override
    protected void blocked(ServerLevel level, ServerPlayer p) {
        if (act() == Act.LUNGES) Blows.push(p, aim.subtract(track.at(along).pos()), 1.1, 0.1);
    }

    private double whence, rush;
    /** Whether it has come to where the line stops. */
    private boolean there;

    /** Whether setting off that way would take it back along its own side. */
    private boolean beside(Vec3 from, Vec3 way) {
        for (int k = 3; k < 16; k++) {
            Vec3 off = body[k].pos().subtract(land.off()).subtract(from).multiply(1, 0, 1);
            double on = off.dot(way);
            if (on > 3 && off.subtract(way.scale(on)).length() < 3.6) return true;
        }
        return false;
    }

    private void rises(ServerLevel level) {
        if (!there) {
            there = along >= stops - 0.5;
            since = 0;
            return;
        }
        if (since <= 1) {
            // Through where they were, to the lip on the far side.
            At a = rim.at(round, in);
            Vec3 v = aim.subtract(land.off()), to = v.subtract(a.pos()).multiply(1, 0, 1).normalize();
            double best = -1, turn = 0;
            for (int k = 0; k < rim.length(); k++) {
                Vec3 o = rim.at(k, Rim.LIP).pos().subtract(a.pos()).multiply(1, 0, 1);
                double far = o.length(), by = far < 12 ? -1 : o.scale(1 / far).dot(to) * 4 + far / 200;
                if (by > best && !beside(a.pos(), o.scale(1 / far))) {
                    best = by;
                    turn = k;
                }
            }
            // Not worth going if it would only go past them.
            Vec3 goes = rim.at(turn, Rim.LIP).pos().subtract(a.pos()).multiply(1, 0, 1).normalize(), them = v.subtract(a.pos()).multiply(1, 0, 1);
            if (best < 2 || them.subtract(goes.scale(them.dot(goes))).length() > 3.5) {
                ends(20);
                return;
            }
            List<At> over = new ArrayList<>();
            List<At> flat = lifted(rim.over(round, turn));
            if (flat == null) {
                ends(10);
                return;
            }
            for (int k = 0; k < flat.size(); k++) over.add(new At(flat.get(k).pos().add(0, 2.2 * Math.sin(Math.PI * k / (flat.size() - 1)), 0), flat.get(k).up()));
            zone = Zone.lane(a.pos().add(land.off()), rim.at(turn, Rim.LIP).pos().add(land.off()), 3.4).tall(6, 6);
            mark(level, zone, RISE);
            whence = track.end();
            lay(over);
            Vec3 run = rim.at(turn, Rim.LIP).pos().subtract(a.pos());
            round = turn;
            in = keeps = Rim.LIP;
            way = rim.at(turn + 2, Rim.LIP).pos().subtract(rim.at(turn - 2, Rim.LIP).pos()).dot(run) >= 0 ? 1 : -1;
            cry(SoundEvents.RAVAGER_ROAR, 2.5f, 0.8f);
        }
        Vec3 head = track.at(along).pos();
        reaches(16, head.add(0, 6.5, 0).subtract(track.way(along + 4).scale(1.5)), ease(since / 12.0) * (1 - ease((since - RISE + 6) / 6.0)));
        if (since >= RISE) {
            loosens();
            act(Act.OVERS);
            stops = track.end() - 2;
        }
    }

    /** Whoever's under the front of it as it comes over. */
    private void overs(ServerLevel level, double hearts) {
        for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p)) continue;
            for (int k = 0; k < 6; k++) {
                Vec3 off = p.position().subtract(body[k].pos());
                if (off.horizontalDistance() < 2 && off.y > -4 && off.y < 2.5 && hit(level, p, hearts, false)) Blows.push(p, track.way(along).cross(new Vec3(0, 1, 0)), 0.5, 0.2);
            }
        }
    }

    /** Goes round underneath, to come up under somebody. */
    private boolean under(ServerPlayer p) {
        Vec3 v = p.position().subtract(land.off());
        int[] c = AbyssMap.column(rim.island, v.x, v.z);
        if (c == null || Math.abs(v.y - c[0] - 1) > 3 || !p.onGround() || aloft(track.end() - 1)) return false;
        goes(Act.PLUNGES);
        keeps = Rim.UNDER;
        double to = Mth.positiveModulo(way * (rim.nearest(v.x, v.z) - round), rim.length());
        run(Math.clamp(to, 24, 90));
        List<At> flat = rim.beneath(round, in, v.x, v.z);
        lay(flat);
        stops = track.end() - 2;
        return true;
    }

    private @Nullable Prop set;

    private void plunges(ServerLevel level, @Nullable ServerPlayer foe) {
        if (!there) {
            there = along >= stops - 0.5;
            since = 0;
            return;
        }
        if (since <= 1) {
            Vec3 head = track.at(along).pos();
            Vec3 at = foe == null ? head : foe.position(), off = at.subtract(head).multiply(1, 0, 1);
            if (off.length() > 14) off = off.normalize().scale(14);
            Vec3 v = head.add(off).subtract(land.off());
            int[] c = AbyssMap.column(rim.island, v.x, v.z);
            if (c == null) {
                v = head.subtract(land.off());
                c = AbyssMap.column(rim.island, v.x, v.z);
            }
            if (c == null) {
                ends(20);
                return;
            }
            aim = ground(level, new Vec3(v.x, c[0] + 1, v.z).add(land.off()));
            zone = Zone.disc(aim, 2.8).tall(2, 4);
            mark(level, zone, PLUNGE);
            // A hand has been there before it.
            set = Prop.put(level, this, "lamp", aim, 0, 0.1, 0.1);
            from(aim, SoundEvents.LANTERN_PLACE, 2, 0.6f);
            // Up through the rock, out, and down again on its way to the lip.
            Vec3 up = aim.subtract(head);
            List<At> line = new ArrayList<>();
            Vec3 side = up.multiply(1, 0, 1).lengthSqr() < 0.1 ? track.way(along) : up.multiply(1, 0, 1).normalize();
            int n = (int) Math.ceil(up.length());
            for (int k = 1; k <= n; k++) line.add(new At(head.add(up.scale(k / (double) n)).subtract(land.off()), side.scale(-1)));
            for (int k = 1; k <= 5; k++) line.add(new At(aim.add(0, k, 0).subtract(land.off()), side.scale(-1)));
            whence = along + n + 4;
            lay(line);
            rush = (n + 4) / 9.0;
        }
        if (since % 6 == 0) level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, level.getBlockState(net.minecraft.core.BlockPos.containing(aim).below())), aim.x, aim.y + 0.1, aim.z, 6, 1.2, 0, 1.2, 0);
        if (since >= PLUNGE - 8) {
            act(Act.BURSTS);
            stops = whence;
            out = false;
        }
    }

    private boolean out;

    private void bursts(ServerLevel level) {
        if (!out && along > whence - 6) {
            out = true;
            for (ServerPlayer p : strike(level, zone, number("plunge", 5), false, 0.3, 1.05)) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 50, 0, false, false));
            from(aim, SoundEvents.RAVAGER_ROAR, 3, 0.9f);
            Blows.ripple(level, aim, 6, 0.8);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, aim.x, aim.y + 0.5, aim.z, 3, 1, 0.3, 1, 0);
            if (set != null) set.discard();
            set = null;
            since = 30;
        }
        if (!out || since < 44) return;
        // Down from there to the edge, whatever comes of it.
        double to = rim.nearest(aim.x - land.off().x, aim.z - land.off().z);
        List<At> line = new ArrayList<>();
        Vec3 from = aim.add(0, 5, 0).subtract(land.off()), lip = rim.at(to, Rim.LIP).pos();
        int n = Math.max(6, (int) Math.hypot(lip.x - from.x, lip.z - from.z));
        for (int k = 1; k <= n; k++) {
            double f = k / (double) n, x = from.x + (lip.x - from.x) * f, z = from.z + (lip.z - from.z) * f;
            int[] c = AbyssMap.column(rim.island, x, z);
            double low = c == null ? lip.y : c[0] + 1;
            line.add(new At(new Vec3(x, Math.max(low, from.y + (low - from.y) * Math.min(1, f * n / 7.0)), z), new Vec3(0, 1, 0)));
        }
        lay(lifted(line) instanceof List<At> l ? l : line);
        round = to;
        in = keeps = Rim.LIP;
        way = rim.at(to + 2, Rim.LIP).pos().subtract(rim.at(to - 2, Rim.LIP).pos()).dot(lip.subtract(from)) >= 0 ? 1 : -1;
        if (hitAnyone()) ends(ticks("between", 40) + 60);
        else slack(0, PLATES, 80);
    }

    private void swings(ServerLevel level) {
        Vec3 pivot = track.at(along - HANG).pos();
        // Back once, and then through.
        double back = -0.75, far = 1.35, a;
        if (since <= SWING) a = back * ease(since / 22.0);
        else if (since <= SWING + 14) a = Mth.lerp(ease((since - SWING) / 14.0), back, far);
        else a = Mth.lerp(ease((since - SWING - 14) / 26.0), far, -0.25);
        Vec3 end = pivot.add(aim.scale(Math.sin(a) * HANG)).add(0, -Math.cos(a) * HANG, 0);
        reaches(HANG, end, since <= 22 ? ease(since / 22.0) : since < SWING + 48 ? 1 : 1 - ease((since - SWING - 48) / 22.0));
        if (since <= SWING && since % 3 == 0) for (int k = 0; k <= 10; k++) {
            double b = Mth.lerp(k / 10.0, back, far);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, pivot.x + aim.x * Math.sin(b) * HANG, pivot.y - Math.cos(b) * HANG, pivot.z + aim.z * Math.sin(b) * HANG, 1, 0.2, 0.2, 0.2, 0);
        }
        if (since == SWING) cry(SoundEvents.PLAYER_ATTACK_SWEEP, 4, 0.4f);
        if (since > SWING && since <= SWING + 15) for (ServerPlayer p : level.players()) {
            if (!Blows.fair(p)) continue;
            for (int k = 0; k < 9; k++) if (p.position().add(0, 0.9, 0).distanceTo(middle(body[k])) < 2.9 && hit(level, p, number("swing", 5), false)) {
                    shuts(p, 80);
                    throwsTo(level, p, ledge);
                }
        }
        if (since >= SWING + 70) ends(ticks("between", 40));
    }

    /** Its blow closes wings for so long. */
    private static void shuts(ServerPlayer p, int ticks) {
        p.stopFallFlying();
        darktorch.relic.Wings.close(p, ticks);
    }

    /** Out of the air, and down on solid rock: nobody's left over nothing. */
    private void throwsTo(ServerLevel level, ServerPlayer p, Vec3 to) {
        if (!p.isAlive()) return;
        Seat s = Seat.take(level, this, p, p.position(), "thrown");
        if (s != null) s.fly(to, (int) Math.clamp(p.position().distanceTo(to) * 0.9, 10, 30), Math.max(3, to.y - p.getY() > 0 ? 2 : 4));
    }

    @Override
    protected void lands(ServerLevel level, Prop what) {
        if (what instanceof Seat s && s.kind().equals("thrown")) s.drops();
    }

    private void snatches(ServerLevel level, @Nullable ServerPlayer foe) {
        Vec3 root = track.at(along).pos(), up = track.at(along - REAR / 2).up(), rear = root.add(up.scale(11));
        if (since <= SNATCH - 12) {
            if (foe == null) {
                ends(20);
                return;
            }
            // Where they'll be, if they only go on as they are.
            Vec3 v = foe.getKnownMovement();
            aim = foe.position().add(0, 0.9, 0).add(v.multiply(1, Math.abs(v.y) < 0.1 ? 0 : 0.6, 1).scale(14));
            Vec3 pivot = track.at(along - REAR).pos();
            if (aim.distanceTo(pivot) > REAR + 8) aim = pivot.add(aim.subtract(pivot).normalize().scale(REAR + 8));
            rear = rear.add(aim.subtract(rear).normalize().scale(3));
            was = rear;
        } else if (since < SNATCH && since % 2 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, aim.x, aim.y, aim.z, 10, 1.3, 1.3, 1.3, 0);
        if (since == SNATCH - 12) from(aim, SoundEvents.NOTE_BLOCK_HAT.value(), 3, 0.5f);
        if (since <= SNATCH) reaches(REAR, was, ease(since / 16.0));
        else if (since <= SNATCH + 4) reaches(REAR, was.lerp(aim, (since - SNATCH) / 4.0), 1);
        else if (since <= SNATCH + 10) reaches(REAR, aim, 1);
        else if (since <= SNATCH + 34) reaches(REAR, aim.lerp(held != null ? ledge.add(0, 2.4, 0) : was, ease((since - SNATCH - 10) / 24.0)), 1);
        else {
            if (held != null) lets(level, ledge);
            reaches(REAR, held == null && hitAnyone() ? ledge.add(0, 2.4, 0) : was, 1 - ease((since - SNATCH - 36) / 20.0));
        }
        if (since == SNATCH) cry(SoundEvents.RAVAGER_ATTACK, 4, 0.7f);
        if (since > SNATCH && since <= SNATCH + 6) for (ServerPlayer p : level.players()) {
            if (held != null || !Blows.fair(p) || p.position().add(0, 0.9, 0).distanceTo(tip()) > 2.9 && p.position().add(0, 0.9, 0).distanceTo(aim) > 2.6 || !hit(level, p, number("snatch", 4), false) || !p.isAlive()) continue;
            shuts(p, 80);
            held = Seat.take(level, this, p, p.position(), "jaws");
            heldBy = -1;
        }
        if (since >= SNATCH + 58) ends(ticks("between", 40));
    }

    private void lashes(ServerLevel level) {
        Vec3 pivot = track.at(along - LONG + LASH).pos(), up = track.at(along - LONG + LASH).up(), to = aim.subtract(pivot), run = to.normalize();
        Vec3 coil = pivot.add(up.scale(14)).subtract(run.scale(12)), end = pivot.add(run.scale(Math.min(LASH - 2, to.length() + 5)));
        if (since <= LASHED) {
            reaches(-LASH, coil, ease(since / 20.0));
            if (since % 3 == 0) for (int k = 2; k <= 12; k++) {
                Vec3 at = pivot.lerp(end, k / 12.0);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 1, 0.3, 0.3, 0.3, 0);
            }
        } else if (since <= LASHED + 5) {
            double f = (since - LASHED) / 5.0;
            reaches(-LASH, coil.lerp(end, f).add(up.scale(8 * Math.sin(Math.PI * f))), 1);
        } else reaches(-LASH, end.subtract(0, Math.max(0, since - LASHED - 9) * 0.4, 0), since < LASHED + 14 ? 1 : 1 - ease((since - LASHED - 14) / 24.0));
        if (since == LASHED + 4) {
            from(end, SoundEvents.PLAYER_ATTACK_SWEEP, 4, 0.5f);
            from(end, SoundEvents.CHAIN_BREAK, 4, 0.7f);
            for (ServerPlayer p : level.players()) {
                if (!Blows.fair(p)) continue;
                Vec3 off = p.position().add(0, 0.9, 0).subtract(pivot);
                double on = off.dot(run);
                if (on > 4 && on < to.length() + 6 && off.subtract(run.scale(on)).length() < 2.6 && hit(level, p, number("lash", 3), false)) {
                    shuts(p, 60);
                    throwsTo(level, p, ledge);
                }
            }
        }
        if (since >= LASHED + 40) ends(ticks("between", 40));
    }

    // ---- Its hands ----

    /** An empty one that somebody's beside, near enough to the head for it to come round. */
    private boolean taking(ServerLevel level) {
        // It runs on while the hand opens, so it's the one that'll be passing them when it shuts.
        At[] then = track.body(Math.min(along + pace * TAKE, track.end() - 2), JOINTS, GAP, loose);
        for (int h = 4; h < 11; h++) if (!lit(h)) for (ServerPlayer p : fighters(level)) if (p.position().add(0, 0.9, 0).distanceTo(hand(then, h)) < 2.2) {
            goes(Act.TAKES);
            entityData.set(ABOUT, h);
            from(hand(h), SoundEvents.TURTLE_EGG_CRACK, 2, 0.5f);
            return true;
        }
        return false;
    }

    private void takes(ServerLevel level) {
        int h = about(), holds = ticks("holds", 60);
        if (since == TAKE) {
            for (ServerPlayer p : fighters(level)) if (held == null && p.position().add(0, 0.9, 0).distanceTo(hand(h)) < 2.6) {
                held = Seat.take(level, this, p, hand(h), "hand");
                heldBy = h;
                armHurt = 0;
            }
            if (held == null) ends(30);
            return;
        }
        if (since < TAKE) return;
        ServerPlayer p = held == null ? null : held.rider();
        if (p == null) {
            lets(level, null);
            ends(40);
            return;
        }
        if (since > TAKE + 20 && p.isShiftKeyDown()) {
            lets(level, ledge(level, p.position()));
            ends(40);
            return;
        }
        if (since <= holds) {
            if (since % 10 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 4, 0.3, 0.5, 0.3, 0.01);
            return;
        }
        Vec3 drawn = track.at(along).pos().add(track.at(along).up().scale(6)), at = hand(h).add(0, 0.6, 0);
        int on = since - holds;
        if (on <= 18) reaches(16, drawn, ease(on / 12.0));
        else reaches(16, drawn.lerp(at, ease((on - 18) / 5.0)), 1);
        if (on == 24) {
            hit(level, p, number("taken", 4), false);
            lets(level, ledge(level, p.position()));
            ends(60);
        }
    }

    /** Whoever it has goes where it does. */
    private void carries(ServerLevel level) {
        if (held == null) return;
        if (held.isRemoved() || held.rider() == null && held.sat() > 2) {
            held = null;
            return;
        }
        Vec3 at = heldBy < 0 ? tip().add(0, 0.2, 0) : hand(heldBy).add(0, -0.6, 0);
        held.setPos(at);
    }

    private void lets(ServerLevel level, @Nullable Vec3 down) {
        if (held == null) return;
        ServerPlayer p = held.rider();
        if (p != null && down == null && rim != null) down = ledge(level, p.position());
        if (down != null) held.setPos(down);
        held.drops();
        held = null;
    }

    /** It opens, and its lamp falls and goes on burning where it lands. */
    private void drops(ServerLevel level, int h) {
        Vec3 at = hand(h);
        entityData.set(LAMPS, entityData.get(LAMPS) & ~(1 << h));
        from(at, SoundEvents.TURTLE_EGG_CRACK, 2, 0.5f);
        from(at, SoundEvents.LANTERN_BREAK, 2, 0.7f);
        net.minecraft.core.BlockPos.MutableBlockPos p = net.minecraft.core.BlockPos.containing(at.add(0, 0.5, 0)).mutable();
        for (int k = 0; k < 14; k++, p.move(0, -1, 0)) {
            if (!level.getBlockState(p).isAir() && !level.getBlockState(p).canBeReplaced() || !level.getFluidState(p).isEmpty()) continue;
            if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) continue;
            level.setBlock(p, net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState(), 3);
            dropped.add(p.immutable());
            break;
        }
        setHealth((float) Math.max(getMaxHealth() * floor(), getHealth() - getMaxHealth() * number("lamp", 0.02)));
        if (isDeadOrDying()) die(damageSources().generic());
        else slack(0, PLATES, ticks("flinch", 80));
    }

    /** Takes to the nearest edge there is. */
    private boolean near(Land land) {
        Vec3 v = position().subtract(land.off());
        List<Island> all = new ArrayList<>(land.about(v, 120));
        all.sort(java.util.Comparator.comparingDouble(i -> Math.abs(i.y() - v.y) * 2 + Math.abs(Math.hypot(i.x() - v.x, i.z() - v.z) - i.r())));
        for (Island i : all) {
            Rim r = rim(i);
            if (r != null && put(land, i, r.nearest(v.x, v.z), Rim.LIP, 1)) return true;
        }
        return false;
    }

    @Override
    public void travel(Vec3 input) {}

    /** Somebody has come near enough to see it. */
    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        if (laid()) FightNet.track(p, this, track.first(), track.from(track.first()));
    }

    // ---- What it takes ----

    private double counts = 1;
    private float tally;
    private int tallied;
    private boolean hissed;

    @Override
    protected double counts(DamageSource source) {
        return act() == Act.CHANGES ? 0 : counts;
    }

    /** Its head, which is soft. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) ? super.hurtServer(level, source, amount) : struck(level, -1, source, amount);
    }

    /** One blow to one part of it: a plate, or after those a hand, or its head. */
    private boolean struck(ServerLevel level, int part, DamageSource source, float damage) {
        if (isDeadOrDying() || body.length < JOINTS) return false;
        if (!roused) {
            if (!(source.getEntity() instanceof ServerPlayer p)) return false;
            if (tickCount > tallied + 200) tally = 0;
            tallied = tickCount;
            tally += damage;
            boolean lamp = part >= PLATES;
            if (!lamp && tally < number("rouses", 20)) {
                if (!hissed) cry(SoundEvents.SPIDER_HURT, 3, 0.5f);
                hissed = true;
                return true;
            }
            join(p);
            begins(level);
        }
        counts = 1;
        if (part >= PLATES) {
            int h = part - PLATES;
            if (act() == Act.TAKES && heldBy == h && held != null) {
                if ((armHurt += damage) >= 10) {
                    lets(level, null);
                    ends(40);
                }
                return true;
            }
            if (lit(h) && act() != Act.CHANGES) {
                if (source.getEntity() instanceof ServerPlayer p) {
                    join(p);
                    lastStruckBy = p.getUUID();
                }
                hands[h] += damage;
                from(hand(h), SoundEvents.LANTERN_HIT, 1.5f, 0.7f);
                if (hands[h] >= number("hand", 20)) drops(level, h);
                return true;
            }
            part = plate(h);
            counts = slack(part) ? number("slack", 2) : 1;
            return super.hurtServer(level, source, damage);
        }
        if (part < 0) return super.hurtServer(level, source, damage);
        At a = body[part + 1];
        Vec3 by = source.getDirectEntity() instanceof net.minecraft.world.entity.LivingEntity e ? e.getEyePosition() : source.getSourcePosition() != null ? source.getSourcePosition() : position();
        Vec3 off = by.subtract(middle(a));
        double high = off.dot(a.up()), l = Math.max(0.1, off.length());
        if (slack(part)) counts = number("slack", 2);
        else if (high > 1.3 && high / l > 0.6) {
            // The shell rings, and that's all.
            counts = number("shell", 0.1);
            from(middle(a), SoundEvents.ANVIL_LAND, 0.8f, 1.6f);
        } else if (high > -0.8) {
            legs[part] += damage;
            grown[part] = ticks("grows", 800);
            int first = 0;
            float most = 0;
            for (int k = Math.max(0, part - 5); k <= Math.min(part, PLATES - 6); k++) {
                float sum = 0;
                for (int j = 0; j < 6; j++) sum += legs[k + j];
                if (sum > most) {
                    most = sum;
                    first = k;
                }
            }
            if (most >= number("legs", 60) && act() != Act.CHANGES && act() != Act.BURSTS && act() != Act.PLUNGES && !aloft(along)) {
                java.util.Arrays.fill(legs, first, first + 6, 0);
                lets(level, null);
                slack(first, 6, ticks("hangs", 120));
            }
        }
        return super.hurtServer(level, source, damage);
    }

    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel level) {
            lets(level, null);
            Lairs.Ledger.of(level).gone("procession#known", 1);
        }
        pace = 0;
        entityData.set(PACE, 0f);
        cry(SoundEvents.RAVAGER_DEATH, 4, 0.5f);
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        // One lamp after another.
        if (level() instanceof ServerLevel && deathTime % 6 == 0 && deathTime / 6 < HANDS) from(hand(HANDS - 1 - deathTime / 6), SoundEvents.FIRE_EXTINGUISH, 1.2f, 0.7f);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level) lets(level, null);
        super.remove(reason);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 320 * 320;
    }
}
