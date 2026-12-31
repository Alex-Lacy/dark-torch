package darktorch.abyss;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Light in the Abyss, above Malkuth. Everything reads 0 there: torches, lava and glowstone light nothing. The exceptions are worked
 * out from the map rather than spread by the light engine: a star's glow, and a camp's lamp.
 */
public final class AbyssLight {
    private AbyssLight() {}

    /** How far a vigil lamp shines, and how bright it is beside it. */
    public static final double LAMP = 16;

    /** The map of the Abyss this client is in, told to it by the server; null until then. */
    private static volatile AbyssMap client;
    private static volatile ServerMap server;

    private record ServerMap(ServerLevel level, AbyssMap map) {}

    public static void setClient(long abyssSeed) {
        AbyssMap now = client;
        if (now != null && now.seed() == abyssSeed) return;
        client = new AbyssMap(abyssSeed);
        SOURCES.clear();
    }

    public static AbyssMap client() {
        return client;
    }

    /** The map of a level, or null if it isn't the Abyss (or a client hasn't been told yet). */
    public static AbyssMap map(Level level) {
        if (level.dimension() != Abyss.LEVEL) return null;
        if (!(level instanceof ServerLevel s)) return client;
        ServerMap known = server;
        if (known == null || known.level != s) server = known = new ServerMap(s, new AbyssMap(AbyssMap.abyssSeed(s.getSeed())));
        return known.map;
    }

    static void forget(Level level) {
        ServerMap known = server;
        if (known != null && known.level == level) server = null;
        SOURCES.clear();
    }

    /** What could light each 16-block cube, kept so that reading light costs a lookup. Keyed by real section and by map. */
    private record Key(long seed, long section) {}

    private record Lamp(double x, double y, double z) {}

    private record Sources(List<AbyssMap.Star> stars, List<Lamp> lamps) {}

    private static final Sources NONE = new Sources(List.of(), List.of());
    private static final ConcurrentHashMap<Key, Sources> SOURCES = new ConcurrentHashMap<>();

    /** The true light at a real position in the Abyss. */
    public static int at(AbyssMap map, BlockPos pos) {
        if (map == null) return 0;
        int slab = Slabs.slabAt(pos.getX(), pos.getZ());
        if (slab <= AbyssMap.KETER || slab >= AbyssMap.FLOORS || slab == AbyssMap.DAAT) return 0;
        if (slab == AbyssMap.HOD) return hod(map.hod, Slabs.virtualX(pos.getX()), pos.getY(), Slabs.virtualZ(pos.getZ()));
        Key key = new Key(map.seed(), net.minecraft.core.SectionPos.asLong(pos));
        Sources s = SOURCES.get(key);
        if (s == null) {
            if (SOURCES.size() > 40_000) SOURCES.clear();
            SOURCES.put(key, s = find(map, slab, pos));
        }
        if (s == NONE) return 0;
        double x = Slabs.virtualX(pos.getX()) + 0.5, y = pos.getY() + 0.5, z = Slabs.virtualZ(pos.getZ()) + 0.5;
        int best = 0;
        for (AbyssMap.Star star : s.stars) best = Math.max(best, StarLife.light(StarLife.light(star, StarLife.now(map, star, map.clock)), Math.sqrt(sq(star.x() - x) + sq(star.y() - y) + sq(star.z() - z))));
        for (Lamp l : s.lamps) if (!CoveredBlock.dark(l.x, l.y, l.z)) best = Math.max(best, (int) Math.round(15 * (1 - Math.sqrt(sq(l.x - x) + sq(l.y - y) + sq(l.z - z)) / LAMP)));
        return best;
    }

    /** Hod's lamps are too many to count, so each room has a light of its own, a little less in its corners, and its stairs and doors borrow from it. */
    private static int hod(HodMap hod, long x, int y, long z) {
        int s = HodMap.storey(y);
        if (s < 0 || s >= HodMap.STOREYS) return 0;
        int cx = HodMap.cell(x), cz = HodMap.cell(z);
        if (hod.lodge(cx, s, cz)) return 14;
        int light = hod.light(cx, s, cz);
        if (light == 0 || hod.at(cx, s, cz).kind[HodMap.index(cx, cz)] != HodMap.PLAIN) return light;
        double far = Math.sqrt(sq(HodMap.local(x) - 8) + sq(HodMap.local(z) - 8));
        return Math.max(1, light - (int) Math.max(0, (far - 4) * 0.6));
    }

    private static Sources find(AbyssMap map, int slab, BlockPos pos) {
        double x = (Slabs.virtualX(pos.getX()) & ~15) + 8, y = (pos.getY() & ~15) + 8, z = (Slabs.virtualZ(pos.getZ()) & ~15) + 8;
        double r = StarLife.LIGHT + 14, l = LAMP + 14;
        List<AbyssMap.Star> stars = map.stars(slab, x - r, y - r, z - r, x + r, y + r, z + r);
        List<Lamp> lamps = map.islands(slab, x - l, z - l, x + l, z + l, y - l, y + l).stream().filter(i -> i.kind() == AbyssMap.Kind.CAMP)
                .map(i -> new Lamp(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1.5, Math.floor(i.z()) + 0.5)).toList();
        return stars.isEmpty() && lamps.isEmpty() ? NONE : new Sources(stars, lamps);
    }

    /** The camp lamp within a distance of a virtual position, or null. */
    public static net.minecraft.world.phys.Vec3 lamp(AbyssMap map, int slab, double x, double y, double z, double within) {
        for (AbyssMap.Island i : map.islands(slab, x - within, z - within, x + within, z + within, y - within, y + within)) {
            if (i.kind() != AbyssMap.Kind.CAMP) continue;
            var at = new net.minecraft.world.phys.Vec3(Math.floor(i.x()) + 0.5, Math.floor(i.y()) + 1.5, Math.floor(i.z()) + 0.5);
            if (at.distanceToSqr(x, y, z) <= within * within && !CoveredBlock.dark(at.x, at.y, at.z)) return at;
        }
        return null;
    }

    private static double sq(double v) {
        return v * v;
    }
}
