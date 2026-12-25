package darktorch.abyss;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Yesod's Moon, and which of its ground is there. Eight phases of three minutes. Nothing is stored: whether a block of moonstone is solid is
 * worked out from where it is, the cycle and the hour, the same on the server and on every client, and shadowstone is there exactly where
 * moonstone would not be.
 *
 * <p>The ground is divided into plates, each round a point of its own. As the Moon wanes the cracks between plates widen, so an island comes
 * apart into plates, the plates shrink to clumps and the clumps to a few rocks. The points are drawn afresh for every cycle, while the Moon is
 * full and there's nothing to be seen of it, so no two are alike.
 */
public final class Moon {
    private Moon() {}

    /** How long a phase is, a whole cycle, and the last part of a phase in which the ground changes and warns that it's about to. */
    public static final int PHASE = 3600, CYCLE = PHASE * 8, TURNING = 400;

    /** The phases, in the game's own order. */
    public static final int FULL = 0, HALF = 2, NEW = 4;

    /** How far in from the cracks the ground has gone, for each phase: blocks from the edge of an ordinary plate. */
    private static final double[] GONE = {-100, 0.7, 2.2, 4.1, 6.3, 4.1, 2.2, 0.7};

    /** What a piece of either stone is doing. */
    public enum State {
        /** Not there. */
        GONE,
        /** Not there, and about to be. */
        COMING,
        /** There. */
        SOLID,
        /** There, and about not to be. */
        GOING;

        public boolean solid() {
            return this == SOLID || this == GOING;
        }
    }

    /** How a piece of moonstone lies in its island: near the edge it's the first to go, and a knot is the last. */
    public static final int RIM = 0, BODY = 1, KNOT = 2;
    /** Not part of the ground at all: a door, which comes and goes in one piece. */
    public static final int DOOR = 3;
    private static final double[] LEAN = {-1.6, 0, 3.1};

    /** The phase at a time by the Moon's clock, 0 (full) to 7. */
    public static int phase(long time) {
        return (int) (Math.floorMod(time, (long) CYCLE) / PHASE);
    }

    /** How long until the phase turns. */
    public static int left(long time) {
        return PHASE - (int) Math.floorMod(time, (long) PHASE);
    }

    /** How much of the Moon is lit, 0 to 1, smoothly. */
    public static double light(double time) {
        return 0.5 + 0.5 * Math.cos((time - PHASE / 2.0) / CYCLE * Math.PI * 2);
    }

    /** The drawing of the cracks a time belongs to. It changes in the middle of the full Moon. */
    static long drawing(long time) {
        return Math.floorDiv(time - PHASE / 2, (long) CYCLE);
    }

    /** The top of the tide: highest at the full Moon and lowest at the new. */
    public static double tide(double time) {
        return LOW_TIDE + (HIGH_TIDE - LOW_TIDE) * light(time);
    }

    public static final double LOW_TIDE = Slabs.LAND_MAX_Y - 262, HIGH_TIDE = Slabs.LAND_MAX_Y - 178;

    /** The underside of the tide. There's open air beneath it, and then the cloud: it's a sea with no bed, deeper the more of the Moon there is. */
    public static double bed(double time) {
        return tide(time) - 34 - 32 * light(time);
    }

    // ---- The turn of a phase ----

    /** How wide a piece of country turns together, and in how many steps. */
    public static final int COUNTRY = 96, STEPS = 4;
    /** How much of the turning is one country's own, once it starts. */
    private static final int OWN = 60;

    /** When in the turning a country's ground starts to change, for the phase a time is in: ticks after the turning begins. */
    static int turns(long time, int cx, int cz) {
        return (int) (AbyssMap.unit(AbyssMap.mix(0x4D6F6F6EL, cx, Math.floorDiv(time, (long) PHASE), cz), 0) * (TURNING - OWN));
    }

    /** What a piece of ground is doing, given how far in from the cracks it is (see {@link #inside}). */
    static State state(double in, long time, int x, int z, int step) {
        int now = phase(time), next = now + 1 & 7, since = PHASE - left(time) - (PHASE - TURNING);
        boolean is = in > GONE[now], will = in > GONE[next];
        if (is == will || since < -TURNING) return is ? State.SOLID : State.GONE;
        int at = turns(time, Math.floorDiv(x, COUNTRY), Math.floorDiv(z, COUNTRY)) + step * OWN / STEPS;
        if (since >= at) return will ? State.SOLID : State.GONE;
        // Twenty seconds' notice.
        if (since >= at - TURNING) return is ? State.GOING : State.COMING;
        return is ? State.SOLID : State.GONE;
    }

    // ---- Plates ----

    private static final double WIDE = 23, TALL = 15;
    /** Up and down counts for more, or a plate would be a ball and not a slab. */
    private static final double SQUASH = 1.35;

    private record Key(long section, long drawing) {}

    /** How far in from the cracks each block of a section is, in sixteenths, with the step it turns in above that. */
    private static final ConcurrentHashMap<Key, short[]> PLATES = new ConcurrentHashMap<>();
    /** The last few sections each thread asked about. Neighbouring blocks are nearly always asked about together. */
    private static final ThreadLocal<Recent> RECENT = ThreadLocal.withInitial(Recent::new);

    private static final class Recent {
        final Key[] keys = new Key[16];
        final short[][] plates = new short[16][];
    }

    private static short[] plates(int sx, int sy, int sz, long drawing) {
        long section = (sx & 0x3FFFFFL) << 42 | (sz & 0x3FFFFFL) << 20 | sy & 0xFFFFFL;
        Recent recent = RECENT.get();
        int slot = (sx & 1) | (sy & 3) << 1 | (sz & 1) << 3;
        Key k = recent.keys[slot];
        if (k != null && k.section == section && k.drawing == drawing) return recent.plates[slot];
        k = new Key(section, drawing);
        short[] out = PLATES.get(k);
        if (out == null) {
            if (PLATES.size() > 6000) PLATES.clear();
            out = draw(sx, sy, sz, drawing);
            PLATES.put(k, out);
        }
        recent.keys[slot] = k;
        recent.plates[slot] = out;
        return out;
    }

    private static short[] draw(int sx, int sy, int sz, long drawing) {
        int x0 = sx << 4, y0 = sy << 4, z0 = sz << 4;
        int ax = (int) Math.floor(x0 / WIDE) - 1, bx = (int) Math.floor((x0 + 15) / WIDE) + 1, ay = (int) Math.floor(y0 / TALL) - 1, by = (int) Math.floor((y0 + 15) / TALL) + 1, az = (int) Math.floor(z0 / WIDE) - 1, bz = (int) Math.floor((z0 + 15) / WIDE) + 1;
        int n = (bx - ax + 1) * (by - ay + 1) * (bz - az + 1), k = 0;
        double[] px = new double[n], py = new double[n], pz = new double[n], strong = new double[n], to = new double[n];
        int[] step = new int[n];
        for (int i = ax; i <= bx; i++) for (int j = ay; j <= by; j++) for (int m = az; m <= bz; m++) {
            long h = AbyssMap.mix(0x506C617465L ^ drawing * 0x9E3779B97F4A7C15L, i, j, m);
            px[k] = (i + AbyssMap.range(h, 0, 0.12, 0.88)) * WIDE;
            py[k] = (j + AbyssMap.range(h, 1, 0.12, 0.88)) * TALL * SQUASH;
            pz[k] = (m + AbyssMap.range(h, 2, 0.12, 0.88)) * WIDE;
            strong[k] = AbyssMap.range(h, 3, 0.62, 1.55);
            step[k++] = (int) (AbyssMap.unit(h, 4) * STEPS);
        }
        short[] out = new short[4096];
        for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            // The cracks wander a little, or they'd be ruled lines.
            double wx = x0 + x + 0.5, wz = z0 + z + 0.5, wy = y0 + y + 0.5, bend = AbyssMap.noise(0x637261636BL, wx / 4.5 + wy * 0.13, wz / 4.5 - wy * 0.13) - 0.5;
            double qx = wx + bend * 3, qy = wy * SQUASH, qz = wz - bend * 3;
            int best = 0;
            for (int i = 0; i < n; i++) {
                double dx = qx - px[i], dy = qy - py[i], dz = qz - pz[i];
                to[i] = dx * dx + dy * dy + dz * dz;
                if (to[i] < to[best]) best = i;
            }
            double in = 40;
            for (int i = 0; i < n; i++) {
                if (i == best) continue;
                // No crack further off than the one already found can be nearer than half the way to the other point.
                double gap = to[i] - to[best];
                if (gap > 4 * in * in + 4 * in * Math.sqrt(to[best])) continue;
                double dx = px[i] - px[best], dy = py[i] - py[best], dz = pz[i] - pz[best];
                in = Math.min(in, gap / (2 * Math.sqrt(dx * dx + dy * dy + dz * dz)));
            }
            out[y << 8 | z << 4 | x] = (short) (Math.min(1023, (int) (in * strong[best] * 16)) << 3 | step[best]);
        }
        return out;
    }

    /** How far in from the cracks a block is, in blocks of an ordinary plate, and in the low bits the step it turns in. */
    private static int at(int x, int y, int z, long time) {
        return plates(x >> 4, y >> 4, z >> 4, drawing(time))[(y & 15) << 8 | (z & 15) << 4 | x & 15];
    }

    /** What moonstone is doing at a place and time. */
    public static State moonstone(int x, int y, int z, int lies, long time) {
        int now = phase(time);
        // The whole of it is there for all but the edges of the full Moon.
        if (now == FULL && left(time) > TURNING * 2) return State.SOLID;
        int a = at(x, y, z, time);
        return state((a >> 3) / 16.0 + LEAN[lies], time, x, z, a & 7);
    }

    /** Shadowstone is there when the moonstone at a place isn't: the top of the island over it, so that a hole in the one is never over a hole in the other. */
    public static State shadowstone(int x, int y, int z, int lies, long time) {
        return switch (moonstone(x, y, z, lies, time)) {
            case GONE -> State.SOLID;
            case COMING -> State.GOING;
            case SOLID -> State.GONE;
            case GOING -> State.COMING;
        };
    }

    /** Whether any of a country looks different at a moment from how it did a tick before. */
    public static boolean changes(long time, int cx, int cz) {
        int since = PHASE - left(time);
        return since >= PHASE - TURNING * 2 && moments(time, cx, cz).contains(since);
    }

    /** A door of moonstone is shut round the full Moon and open from the one half to the other. One of shadowstone, which goes as the Pit does, is open only outside that, and at the halves. */
    public static State door(int x, int z, long time) {
        return state(1.5, time, x, z, 0);
    }

    /** The Pit is all there or not at all: through both crescents and the new Moon between them. */
    public static State pit(int x, int z, long time) {
        return switch (state(3, time, x, z, 0)) {
            case GONE -> State.SOLID;
            case COMING -> State.GOING;
            case SOLID -> State.GONE;
            case GOING -> State.COMING;
        };
    }

    /** Every moment in a turning at which some of a country changes, as ticks since the phase began: when it warns, and when it goes. */
    static List<Integer> moments(long time, int cx, int cz) {
        int at = turns(time, cx, cz) + PHASE - TURNING;
        List<Integer> out = new java.util.ArrayList<>();
        for (int k = 0; k < STEPS; k++) {
            out.add(at + k * OWN / STEPS - TURNING);
            out.add(at + k * OWN / STEPS);
        }
        return out;
    }
}
