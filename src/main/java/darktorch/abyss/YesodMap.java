package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;

/**
 * What there is in Yesod besides its rows of islands, worked out from the seed alone: the low islands that the tide covers and what lies on
 * them, and where the wells are.
 */
final class YesodMap {
    private YesodMap() {}

    /** The low islands' usual height. */
    static final int LOW = Slabs.LAND_MAX_Y - 238;

    /** The height of the ground at a place, or what it would be if there's none. */
    static int low(AbyssMap map, double x, double z) {
        Blob b = best(blobs(map, x, z, x, z), x, z);
        return b == null ? LOW : low(map, b, x, z);
    }

    /** The height of one low island's ground: each lies level at a height of its own, or nearly. The salt pans are quite flat. */
    static int low(AbyssMap map, Blob b, double x, double z) {
        double broad = AbyssMap.noise(b.hash + 301, x / 21, z / 21) - 0.5, fine = AbyssMap.noise(b.hash + 302, x / 8, z / 8) - 0.5;
        return (int) Math.floor(LOW + (AbyssMap.unit(b.hash, 15) - 0.5) * 24 + (pan(b) ? broad : broad * 6 + fine * 3));
    }

    /** Salt pans: wide, flat and white. */
    static boolean pan(Blob b) {
        return AbyssMap.unit(b.hash, 16) < 0.25;
    }

    /** How far apart the small ones with nothing on them may be. */
    private static final int BITS = 88;

    /** How far in from the edge of a low island a place is, 1 in the middle and 0 or less outside it. */
    private static double in(double x, double z, double cx, double cz, double r, double turn, double along, long hash) {
        double dx = x - cx, dz = z - cz, a = dx * Math.cos(turn) + dz * Math.sin(turn), s = dz * Math.cos(turn) - dx * Math.sin(turn);
        return 1 - AbyssMap.hypot(a / (r * along), s / r) / (0.82 + 0.36 * AbyssMap.noise(hash + 7, x / 9 + 50, z / 9 + 50));
    }

    /** One low island: its middle, how wide, which way it's long and by how much. */
    record Blob(double x, double z, double r, double turn, double along, long hash) {}

    /** All that could have ground between two corners. */
    static List<Blob> blobs(AbyssMap map, double x0, double z0, double x1, double z1) {
        List<Blob> out = new ArrayList<>();
        for (long ix = (long) Math.floor(x0 / LOWS) - 1; ix <= (long) Math.floor(x1 / LOWS) + 1; ix++) for (long iz = (long) Math.floor(z0 / LOWS) - 1; iz <= (long) Math.floor(z1 / LOWS) + 1; iz++) {
            Find f = find(map, ix, iz);
            if (f != null) out.add(new Blob(f.x(), f.z(), f.kind().wide, f.turn(), f.kind() == Low.RIBS ? 2 : 1.15, f.hash()));
        }
        for (long ix = (long) Math.floor(x0 / BITS) - 1; ix <= (long) Math.floor(x1 / BITS) + 1; ix++) for (long iz = (long) Math.floor(z0 / BITS) - 1; iz <= (long) Math.floor(z1 / BITS) + 1; iz++) {
            long h = AbyssMap.mix(map.seed() ^ 0x62697473L, ix, 11, iz);
            if (AbyssMap.unit(h, 0) < 0.45) continue;
            out.add(new Blob((ix + AbyssMap.unit(h, 1)) * BITS, (iz + AbyssMap.unit(h, 2)) * BITS, 5 + 15 * Math.pow(AbyssMap.unit(h, 3), 1.6), AbyssMap.unit(h, 4) * 6, 1 + AbyssMap.unit(h, 5), h));
        }
        out.removeIf(b -> b.x + b.r * b.along * 1.2 < x0 || b.x - b.r * b.along * 1.2 > x1 || b.z + b.r * b.along * 1.2 < z0 || b.z - b.r * b.along * 1.2 > z1);
        return out;
    }

    /** How much there is of one at a place: 1 or so in its middle, and 0 or less where it stops. */
    static double land(Blob b, double x, double z) {
        return in(x, z, b.x, b.z, b.r, b.turn, b.along, b.hash);
    }

    /** The one a place is on, or null. */
    static @org.jspecify.annotations.Nullable Blob best(List<Blob> all, double x, double z) {
        Blob best = null;
        double most = 0;
        for (Blob b : all) if (land(b, x, z) > most) {
            most = land(b, x, z);
            best = b;
        }
        return best;
    }

    /** How far apart what the tide covers lies. */
    static final int LOWS = 170, LOW_REACH = 46;

    /** What's on a low island, and how far out the ground goes for it. */
    enum Low {
        WRECK(27), RIBS(30), COLONY(19), STONES(25), WELL(15);

        final int wide;

        Low(int wide) {
            this.wide = wide;
        }
    }

    /** Something lying on the lowland. */
    record Find(Low kind, long x, long z, double turn, long hash) {}

    /** The share of the low islands that have a well. */
    private static final double WELLS = 0.033;

    static Find find(AbyssMap map, long ix, long iz) {
        long h = AbyssMap.mix(map.seed() ^ 0x4C6F77L, ix, 9, iz);
        double k = AbyssMap.unit(h, 0);
        long x = (long) ((ix + AbyssMap.range(h, 1, 0.3, 0.7)) * LOWS), z = (long) ((iz + AbyssMap.range(h, 2, 0.3, 0.7)) * LOWS);
        for (Hearts.Heart heart : map.hearts.touching(x, z, x, z)) if (AbyssMap.hypot(heart.x() - x, heart.z() - z) < LOW_REACH + 38) return null;
        return new Find(AbyssMap.unit(h, 6) < WELLS ? Low.WELL : k < 0.34 ? Low.WRECK : k < 0.46 ? Low.RIBS : k < 0.74 ? Low.COLONY : Low.STONES, x, z, AbyssMap.unit(h, 3) * Math.PI * 2, h);
    }

    // ---- Wells ----

    enum On { ROCK, MOON, LOW }

    /** One of Yesod's: what it stands on, and the ground's top block in its middle. */
    record Well(On on, long x, int y, long z) {
        Moon.State state(long time) {
            return switch (on) {
                case ROCK -> Moon.State.SOLID;
                case MOON -> Moon.moonstone((int) Slabs.realX(AbyssMap.YESOD, x), y - 2, (int) Slabs.realZ(AbyssMap.YESOD, z), Moon.BODY, time);
                case LOW -> Moon.tide(time) < y ? Moon.State.SOLID : Moon.State.GONE;
            };
        }
    }

    /** What the well on an island stands on. */
    static On on(AbyssMap.Island i) {
        return AbyssMap.unit(i.hash(), 290) < 0.3 ? On.ROCK : On.MOON;
    }

    /** All of them within a distance. */
    static List<Well> wells(AbyssMap map, double x, double z, double reach) {
        List<Well> out = new ArrayList<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.YESOD, x - reach, z - reach, x + reach, z + reach, Slabs.landMinY(AbyssMap.YESOD) - 40, Slabs.LAND_MAX_Y + 40))
            if (i.kind() == AbyssMap.Kind.WELL) out.add(new Well(on(i), (long) Math.floor(i.x()), (int) Math.floor(i.y()), (long) Math.floor(i.z())));
        for (long ix = (long) Math.floor((x - reach) / LOWS); ix <= (x + reach) / LOWS; ix++) for (long iz = (long) Math.floor((z - reach) / LOWS); iz <= (z + reach) / LOWS; iz++) {
            Find f = find(map, ix, iz);
            if (f != null && f.kind() == Low.WELL) out.add(new Well(On.LOW, f.x(), low(map, f.x() + 0.5, f.z() + 0.5), f.z()));
        }
        out.removeIf(w -> AbyssMap.hypot(w.x - x, w.z - z) > reach);
        return out;
    }
}
