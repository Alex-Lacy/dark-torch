package darktorch.fight;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import darktorch.abyss.Finds;
import darktorch.abyss.GreatHalls;
import darktorch.abyss.HodMap;
import darktorch.abyss.Kingdom;
import darktorch.abyss.Nights;
import darktorch.abyss.Reefs;
import darktorch.abyss.Slabs;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * Where the later bosses wait. Each has some of one kind of island for its own, always the same ones in a world, and stands there whenever
 * somebody comes near. Beaten, it's away for some real days: its numbers say how many, by how rare it is and what it gives.
 */
public final class Lairs {
    private Lairs() {}

    private static final double COMES = 72;

    /** Where on an island it stands, or null if it can't. */
    public interface Placing {
        /** The island is where it stands in the world, as {@link #about} gives it. */
        @Nullable Vec3 at(ServerLevel level, Island island);
    }

    /** {@code share}: how many of these islands are its. No two share one: each takes its slice of an island's own number, from {@code first}. */
    public record Lair(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, int slab, @Nullable Kind kind, double first, double share, double least, Placing place, @Nullable String building) {
        public boolean has(Island i) {
            if (building != null) return i.slab() == slab && i.find() >= 0 && Finds.ALL.get(i.find()).name().equals(building);
            double u = AbyssMap.unit(i.hash(), 77);
            // Not where there's something else to find.
            return i.slab() == slab && i.kind() == kind && i.find() < 0 && i.r() >= least && u >= first && u < first + share;
        }
    }

    private static final List<Lair> ALL = new ArrayList<>();
    private static final Map<String, WeakReference<Fight<?>>> HERE = new HashMap<>();

    private static final java.util.Set<String> BUILDING = new java.util.HashSet<>(), BUILT = new java.util.HashSet<>();

    static void add(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, int slab, Kind kind, double first, double share, double least, Placing place) {
        ALL.add(new Lair(name, boss, slab, kind, first, share, least, place, null));
    }

    /** One that lives in a building: wherever there is one, so far over its island's level. */
    static void building(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, int slab, String building, int up) {
        building(name, boss, slab, building, new Vec3(0, up, 0));
    }

    static void building(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, int slab, String building, Vec3 off) {
        ALL.add(new Lair(name, boss, slab, null, 0, 1, 0, (level, i) -> new Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()), Math.floor(i.z()) + 0.5).add(off), building));
    }

    public static List<Lair> all() {
        return List.copyOf(ALL);
    }

    /** Something small that belongs to a fight and is found somewhere else: one block, in the middle of its share of islands. It's put there once. */
    private record Thing(String name, Supplier<? extends net.minecraft.world.level.block.Block> block, int slab, Kind kind, double share) {}

    private static final List<Thing> THINGS = new ArrayList<>();

    static void thing(String name, Supplier<? extends net.minecraft.world.level.block.Block> block, int slab, Kind kind, double share) {
        THINGS.add(new Thing(name, block, slab, kind, share));
    }

    private static void leaves(ServerLevel level, Thing t, Island i) {
        if (i.slab() != t.slab || i.kind() != t.kind || AbyssMap.unit(i.hash(), 79) >= t.share) return;
        String key = t.name + "/" + Long.toHexString(i.hash());
        if (Ledger.of(level).get(key) != 0 || !level.isPositionEntityTicking(BlockPos.containing(i.x(), i.y(), i.z()))) return;
        Vec3 at = open(level, i);
        if (at == null) return;
        Ledger.of(level).gone(key, 1);
        level.setBlock(BlockPos.containing(at), t.block.get().defaultBlockState(), 3);
    }

    static void register(IEventBus bus) {
        bus.addListener(Lairs::tick);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            HERE.clear();
            BUILDING.clear();
            BUILT.clear();
        });
    }

    static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Ledger::new, l -> Map.copyOf(l.until));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("lairs"), () -> new Ledger(Map.of()), CODEC);
        private final Map<String, Long> until;

        private Ledger(Map<String, Long> until) {
            this.until = new HashMap<>(until);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        long get(String key) {
            return until.getOrDefault(key, 0L);
        }

        boolean away(String key) {
            return until.getOrDefault(key, 0L) > System.currentTimeMillis();
        }

        List<String> keys(String under) {
            return until.keySet().stream().filter(k -> k.startsWith(under)).toList();
        }

        void forgets(String key) {
            if (until.remove(key) != null) setDirty();
        }

        void gone(String key, long until) {
            this.until.put(key, until);
            setDirty();
        }
    }

    /** It has been beaten, and won't be back for a while. */
    static void beaten(ServerLevel level, String key, double days) {
        Ledger.of(level).gone(key, System.currentTimeMillis() + (long) (days * 24 * 60 * 60 * 1000));
    }

    /** How many real days it is until one comes back, for the tests. */
    public static double away(ServerLevel level, String key) {
        return Math.max(0, Ledger.of(level).get(key) - System.currentTimeMillis()) / (24 * 60 * 60 * 1000.0);
    }

    /**
     * Whether a boss's place is within this far: the islands a boss keeps (checked from the map, so whether or not it's awake), and any boss
     * that stands near now. Queequeg's Coffin can't be set this close, or it would wear any boss down.
     */
    public static boolean nearBoss(ServerLevel level, Vec3 at, double within) {
        if (!level.getEntitiesOfClass(Fight.class, new net.minecraft.world.phys.AABB(at, at).inflate(within), f -> f.distanceToSqr(at) <= within * within).isEmpty()) return true;
        if (level.dimension() != Abyss.LEVEL) return false;
        int slab = Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z));
        if (slab < 0 || ALL.stream().noneMatch(l -> l.slab == slab)) return false;
        for (Island i : about(AbyssLight.map(level), slab, at, within + 64, Slabs.HEIGHT))
            for (Lair l : ALL) if (l.has(i) && Math.hypot(i.x() - at.x, i.z() - at.z) <= within) return true;
        return false;
    }

    /** The islands round a place in the world, each where it stands in the world: the map itself gives them in the shared coordinates. */
    public static List<Island> about(AbyssMap map, int slab, Vec3 at, double within, double over) {
        Vec3 v = Slabs.virtual(at);
        List<Island> all = new ArrayList<>();
        for (Island i : map.islands(slab, v.x - within, v.z - within, v.x + within, v.z + within, v.y - over, v.y + over))
            all.add(new Island(i.slab(), i.x() + Slabs.realX(slab, 0), i.y(), i.z() + Slabs.realZ(slab, 0), i.r(), i.thick(), i.kind(), i.scorched(), i.hash(), i.country(), i.form(), i.find()));
        return all;
    }

    private static Vec3 real(Reefs.Reef r) {
        return Vec3.atBottomCenterOf(r.at()).add(Slabs.realX(AbyssMap.YESOD, 0), 0, Slabs.realZ(AbyssMap.YESOD, 0));
    }

    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % 20 != 13 || level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        for (ServerPlayer p : level.players()) {
            int slab = Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
            if (slab == AbyssMap.HOD && !p.isSpectator()) rooms(level, p);
            // The map of a floor goes by the shared coordinates; whatever stands on it goes by the world's own.
            Vec3 v = Slabs.virtual(p.position());
            // The Great Hermit's bathhouse is a little north of the middle of its reef.
            if (slab == AbyssMap.YESOD && !p.isSpectator() && Reefs.low(p.getY())) for (Reefs.Reef r : Reefs.near(AbyssLight.map(level), v.x, v.z, COMES + 20, 0.2)) wakes(level, "great_hermit/" + Long.toHexString(r.hash()), FightMobs.GREAT_HERMIT, real(r).add(0, 0, -HermitPlace.MIDDLE), 0);
            if (slab == AbyssMap.YESOD && !p.isSpectator() && Reefs.low(p.getY())) for (Reefs.Reef r : Reefs.ribs(AbyssLight.map(level), v.x, v.z, COMES + 30)) wakes(level, "tide_hunter/" + Long.toHexString(r.hash()), FightMobs.TIDE_HUNTER, real(r), 0);
            if (slab == AbyssMap.YESOD && !p.isSpectator() && Reefs.low(p.getY())) for (Reefs.Reef r : Reefs.hulks(AbyssLight.map(level), v.x, v.z, COMES)) wakes(level, "eel_mother/" + Long.toHexString(r.hash()), FightMobs.EEL_MOTHER, real(r), 0);
            // He's in a living city's crypt, once its three lamps are lit.
            if (slab == AbyssMap.TIFERET && !p.isSpectator() && Nights.crypt(level, p.position()) instanceof darktorch.abyss.Hearts.Heart h) wakes(level, "wrestler/" + Long.toHexString(h.key()), FightMobs.WRESTLER, Nights.pillow(h), Nights.yaw(h));
            if (slab == AbyssMap.MALKUTH && !p.isSpectator()) pits(level, p);
            // The Deep's own face comes to whoever's in the Hollow Crown.
            if (slab == AbyssMap.DAAT && !p.isSpectator()) FaceOfTheDeep.nears(level, p);
            else FaceOfTheDeep.leaves(p);
            if (p.isSpectator() || ALL.stream().noneMatch(l -> l.slab == slab)) continue;
            for (Island i : about(AbyssLight.map(level), slab, p.position(), COMES, 40)) {
                for (Lair l : ALL) if (l.has(i)) wakes(level, l, i);
                for (Thing t : THINGS) leaves(level, t, i);
                if (FirstCup.owes(i)) FirstCup.due(level, i);
            }
        }
    }

    /** The Chained Dragon is under the great pit. The last three of its terraces are where he's fought, and they're made shallower for it. */
    private static void pits(ServerLevel level, ServerPlayer p) {
        Kingdom k = AbyssLight.map(level).kingdom;
        Vec3 v = Slabs.virtual(p.position());
        for (Kingdom.Pit pit : k.pits(k.altar(v.x, v.z))) {
            if (!pit.great() || Math.max(Math.abs(pit.x() - v.x), Math.abs(pit.z() - v.z)) > COMES) continue;
            wakes(level, "chained_dragon/" + Long.toHexString(pit.hash()), FightMobs.CHAINED_DRAGON, new Vec3(Slabs.realX(AbyssMap.MALKUTH, pit.x()) + 0.5, Kingdom.LEVEL - 94, Slabs.realZ(AbyssMap.MALKUTH, pit.z()) + 0.5), 0);
        }
    }

    // ---- In Hod, which is all rooms ----

    private record Lobby(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, double first, double share, int up) {}

    private static final List<Lobby> LOBBIES = new ArrayList<>(), HALLS = new ArrayList<>();

    /** It has a share of the rooms two storeys high in the sealed sections. */
    static void lobby(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, double share) {
        LOBBIES.add(new Lobby(name, boss, 0, share, 0));
    }

    /** It has a share of the great halls with nothing in the middle, and stands so far over the floor. */
    static void hall(String name, Supplier<? extends EntityType<? extends Fight<?>>> boss, double first, double share, int up) {
        HALLS.add(new Lobby(name, boss, first, share, up));
    }

    private static void rooms(ServerLevel level, ServerPlayer p) {
        HodMap hod = AbyssLight.map(level).hod;
        Vec3 v = Slabs.virtual(p.position());
        long x = (long) Math.floor(v.x), z = (long) Math.floor(v.z);
        int s = HodMap.storey(p.getBlockY());
        for (Lobby l : HALLS) for (GreatHalls.Bare h : GreatHalls.near(hod, p.position(), COMES)) {
            double u = AbyssMap.unit(h.hash(), 78);
            if (u >= l.first && u < l.first + l.share) wakes(level, l.name + "/" + Long.toHexString(h.hash()), l.boss, h.at().add(0, l.up, 0), 0);
        }
        if (s < 0 || s >= HodMap.STOREYS) return;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            int cx = HodMap.cell(x) + dx * 2, cz = HodMap.cell(z) + dz * 2, i = HodMap.index(cx, cz);
            HodMap.Floor f = hod.at(cx, s, cz);
            if (f.section != HodMap.Section.SEALED || f.kind[i] != HodMap.MIDDLE) continue;
            HodMap.Room r = f.room(i);
            for (Lobby l : LOBBIES) {
                if (AbyssMap.unit(r.hash(), 77) >= l.share) continue;
                long mx = HodMap.start((long) Math.floorDiv(cx, HodMap.N) * HodMap.N + r.x0() + 1), mz = HodMap.start((long) Math.floorDiv(cz, HodMap.N) * HodMap.N + r.z0() + 1);
                wakes(level, l.name + "/" + Long.toHexString(r.hash()), l.boss, new Vec3(Slabs.realX(AbyssMap.HOD, mx) + 0.5, HodMap.floorY(r.bottom()) + 1, Slabs.realZ(AbyssMap.HOD, mz) + 0.5), 0);
            }
        }
    }

    private static void wakes(ServerLevel level, Lair l, Island i) {
        String key = l.name + "/" + Long.toHexString(i.hash());
        WeakReference<Fight<?>> was = HERE.get(key);
        if (was != null && was.get() instanceof Fight<?> f && !f.isRemoved() && f.level() == level) return;
        if (Ledger.of(level).away(key)) return;
        if (!level.isPositionEntityTicking(BlockPos.containing(i.x(), i.y(), i.z()))) return;
        Vec3 at = l.place.at(level, i);
        if (at != null) wakes(level, key, l.boss, at, (float) (AbyssMap.unit(i.hash(), 78) * 360));
    }

    /** One that nothing keeps there, and that comes when it's called. */
    static void comes(ServerLevel level, String key, Supplier<? extends EntityType<? extends Fight<?>>> boss, Vec3 at) {
        wakes(level, key, boss, at, level.getRandom().nextFloat() * 360);
    }

    /** The one that has come there, or null. */
    static @Nullable Fight<?> here(String key) {
        WeakReference<Fight<?>> f = HERE.get(key);
        return f == null || f.get() == null || f.get().isRemoved() ? null : f.get();
    }

    private static void wakes(ServerLevel level, String key, Supplier<? extends EntityType<? extends Fight<?>>> boss, Vec3 at, float yaw) {
        WeakReference<Fight<?>> was = HERE.get(key);
        if (was != null && was.get() instanceof Fight<?> f && !f.isRemoved() && f.level() == level) return;
        if (Ledger.of(level).away(key) || !level.isPositionEntityTicking(BlockPos.containing(at))) return;
        Fight<?> f = boss.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (f == null) return;
        Arena a = f.arena();
        if (a != null && !BUILT.contains(key)) {
            // First the ground, and then whoever stands on it.
            if (BUILDING.add(key)) a.slowly(level, BlockPos.containing(at), () -> {
                BUILDING.remove(key);
                BUILT.add(key);
            });
            return;
        }
        BUILT.remove(key);
        f = Fights.place(level, boss.get(), at, a != null ? 0 : yaw);
        if (f == null) return;
        f.lair(key);
        HERE.put(key, new WeakReference<>(f));
    }

    /** Somewhere flat on it with nothing built there, for what's fought in the open. */
    static @Nullable Vec3 open(ServerLevel level, Island i) {
        for (int k = 0; k < 24; k++) {
            double a = AbyssMap.unit(i.hash(), 90 + k) * Math.PI * 2, r = i.r() * (0.35 + 0.3 * AbyssMap.unit(i.hash(), 130 + k));
            Vec3 at = Fight.ground(level, new Vec3(i.x() + Math.cos(a) * r, i.y() + 6, i.z() + Math.sin(a) * r));
            boolean flat = !level.getBlockState(BlockPos.containing(at).below()).isAir();
            for (int x = -2; x <= 2 && flat; x += 2) for (int z = -2; z <= 2; z += 2) flat &= Math.abs(Fight.ground(level, at.add(x, 0, z)).y - at.y) <= 1;
            if (flat) return at;
        }
        return middle(level, i);
    }

    /** The highest ground at the middle of an island, or within a few blocks of it. */
    static @Nullable Vec3 middle(ServerLevel level, Island i) {
        for (int r = 0; r < 12; r += 2) for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4;
            BlockPos.MutableBlockPos p = BlockPos.containing(i.x() + Math.cos(a) * r, i.y() + 14, i.z() + Math.sin(a) * r).mutable();
            for (int n = 0; n < 26; n++, p.move(0, -1, 0)) {
                if (level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) continue;
                if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty()) return Vec3.atBottomCenterOf(p);
                break;
            }
        }
        return null;
    }
}
