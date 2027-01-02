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
    public enum Act { RUNS }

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
    /** Which hands still have their lamps. */
    private static final EntityDataAccessor<Integer> LAMPS = SynchedEntityData.defineId(Procession.class, EntityDataSerializers.INT);

    public final Track track = new Track();
    private final Plate[] plates = new Plate[PLATES];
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
        for (int k = 0; k < PLATES; k++) plates[k] = new Plate(this, k);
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
            return EntityDimensions.fixed(2.5f, 2.1f);
        }

        @Override
        public boolean isPickable() {
            return true;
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
        if (plates != null) for (int k = 0; k < PLATES; k++) if (plates[k] != null) plates[k].setId(id + k + 1);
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
        builder.define(ALONG, 0f).define(PACE, 0f).define(LENGTH, 0f).define(OUT, 0f).define(TIP, new Vector3f()).define(LAMPS, (1 << HANDS) - 1);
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
        List<At> even = Track.even(rough, 4);
        track.put(from, even);
        if (level() instanceof ServerLevel level) FightNet.track(level, this, from, even);
    }

    private void run(double by) {
        double n = Math.abs(keeps - in), eases = 0.5;
        lay(rim.run(round, in, way * by, keeps, eases));
        in += Math.signum(keeps - in) * Math.min(n, by * eases);
        round += way * by;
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
        lay(c.line(way, toWay));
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
            Rim.Crossing c = r == null ? null : rim.to(r, about, reach);
            if (c != null) out.add(c);
        }
        return out;
    }

    private int laps;

    @Override
    public void does(String what) {
        if (what.equals("CROSSES")) laps = 99;
        else super.does(what);
    }

    private void plans(ServerLevel level) {
        if (laps++ < 8) {
            run(14);
            if (laps == 3) keeps = Rim.UNDER;
            if (laps == 7) keeps = Rim.LIP;
            return;
        }
        laps = 0;
        List<Rim.Crossing> ways = ways(45);
        if (ways.isEmpty()) return;
        cross(ways.get(getRandom().nextInt(ways.size())));
    }

    // ---- Each tick ----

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
        double want = number("travels", 0.7);
        pace = Mth.approach((float) pace, (float) want, pace < want ? 0.04f : 0.1f);
        alongO = along;
        along += pace;
        for (int k = 0; k < 4 && track.end() - along < AHEAD; k++) plans(level);
        along = Math.min(along, track.end() - 2);
        track.forget((int) along - BEHIND);
        entityData.set(ALONG, (float) along);
        entityData.set(PACE, (float) pace);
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

    private boolean struck(ServerLevel level, int plate, DamageSource source, float damage) {
        return hurtServer(level, source, damage);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 320 * 320;
    }
}
