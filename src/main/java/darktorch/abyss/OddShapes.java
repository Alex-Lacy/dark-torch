package darktorch.abyss;

import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.AbyssMap.Form;
import darktorch.abyss.AbyssMap.Island;

/**
 * Islands of Keter and Chokmah that are a little wrong: the ground itself, with nothing on it, and only noticed on a second look. This is the
 * shape of each, as {@link AbyssMap#column} has it for the rest; {@link Oddities} sees to what they're made of. No Minecraft classes here.
 */
final class OddShapes {
    private OddShapes() {}

    private static final Form[] KETER = {Form.SPLIT, Form.RINGS, Form.WAFER, Form.SAME, Form.THORN, Form.EYE, Form.BARE, Form.STAIR, Form.TRAIL, Form.UNDERASH, Form.WAVE, Form.DISH};
    private static final Form[] CHOKMAH = {Form.RUT, Form.LINE, Form.GLAZED, Form.ARCH, Form.SLICE, Form.BEADS, Form.NEEDLE, Form.LENS, Form.MELTED, Form.TILT, Form.SHADE, Form.TERRACE};

    static Form[] of(int slab) {
        return slab == AbyssMap.KETER ? KETER : slab == AbyssMap.CHOKMAH ? CHOKMAH : new Form[0];
    }

    /**
     * Which of them the island of a cell is, if it's ordinary otherwise, or null for most. Each has its own places in a pattern that comes round every
     * 58 cells or 62, picked so that two alike are never within 240 blocks of each other in Keter, or 300 in Chokmah. About one island in six of
     * all Keter's is one of these, and one in eight of Chokmah's.
     */
    static @org.jspecify.annotations.Nullable Form at(int slab, long ix, int row, long iz) {
        if (slab != AbyssMap.KETER && slab != AbyssMap.CHOKMAH) return null;
        boolean keter = slab == AbyssMap.KETER;
        int all = keter ? 58 : 62, n = (int) Math.floorMod(keter ? ix + iz * 4 + row * 46L : ix + iz * 2 + row * 24L, (long) all);
        // Every third of the first ones, so that they don't come in rows.
        return n % 3 != 0 || n >= 36 ? null : of(slab)[n / 3];
    }

    /** Whether it's turned towards the nearest star. */
    static boolean faces(Form form) {
        return form == Form.LENS || form == Form.TERRACE || form == Form.GLAZED;
    }

    /** The way an island is turned, in radians. */
    static double turn(long hash) {
        return unit(hash, 42) * Math.PI * 2;
    }

    /** A hash that turns an island that way, near enough. */
    static long turned(long hash, double a) {
        for (int k = 0; k < 200; k++) {
            long h = AbyssMap.mix(hash, k, 0x54757274L, 0);
            if (Math.abs(Math.IEEEremainder(turn(h) - a, Math.PI * 2)) < 0.12) return h;
        }
        return hash;
    }

    /** How big the hole is through the eye of the needle, or where something burned through. */
    static double hole(Island i) {
        return Math.max(3.4, i.r() * (i.form() == Form.EYE ? 0.17 : 0.2));
    }

    /** Which half of a pair a place is in, as how far to move it to have it over the middle: the same for both, so the two are the same. */
    static int[] same(Island i, double x, double z) {
        boolean byX = unit(i.hash(), 42) < 0.5;
        double d = byX ? x - i.x() : z - i.z();
        int off = (int) Math.round(i.r() * 0.68) * (d > 0 ? -1 : 1);
        return byX ? new int[] {off, 0} : new int[] {0, off};
    }

    /** Three of the constellations in Chokmah's sky, as AbyssSky.firmament draws them: someone who knows the sky can tell which. */
    private static final double[][][] STARS = {
            {{0.59, -0.75}, {0.66, -0.22}, {0.28, -0.15}, {-0.14, -0.24}, {-0.61, 0.08}, {-0.66, 0.75}},
            {{-0.78, -0.61}, {-0.8, -0.05}, {-0.36, 0.15}, {-0.06, -0.27}, {0.55, 0.01}, {0.8, 0.61}},
            {{-0.33, 0.94}, {0.05, 0.65}, {0.82, 0.34}, {0.77, -0.55}, {-0.12, -0.94}, {-0.82, -0.51}}};
    private static final int DOWN = 8;

    /** How far out from the middle a place is, where 1 is the brink. */
    static double out(Island i, double x, double z, double r) {
        double dx = x - i.x(), dz = z - i.z();
        double edge = r * (0.74 + 0.5 * noise(i.hash(), 40 + dx / r * 1.6, 40 + dz / r * 1.6)) + (noise(i.hash() + 1, x / 5, z / 5) - 0.5) * 3;
        return Math.sqrt(dx * dx + dz * dz) / Math.max(2, edge);
    }

    static int[] column(Island i, double x, double z) {
        double r = i.r(), a = turn(i.hash()), dx = x - i.x(), dz = z - i.z(), u = dx * Math.cos(a) + dz * Math.sin(a), v = dz * Math.cos(a) - dx * Math.sin(a), d = Math.sqrt(dx * dx + dz * dz);
        double wander = noise(i.hash() + 5, x / 9, z / 9) - 0.5;
        switch (i.form()) {
            case SAME -> {
                boolean byX = unit(i.hash(), 42) < 0.5;
                if (Math.abs(byX ? dx : dz) < 1.5) return null;
                int[] by = same(i, x, z);
                x += by[0];
                z += by[1];
                return body(i, x, z, out(i, x, z, r * 0.56), 0, 0.7);
            }
            case STAIR -> {
                double each = r * 2.3 / DOWN;
                int n = (int) Math.floor((u + r * 1.15) / each);
                return n < 0 || n >= DOWN ? null : islet(i, u + r * 1.15 - (n + 0.5) * each, v - Math.sin(n * 0.55 + i.hash() % 5) * 4, r * 0.1 + 0.6, 10 - n * 4, n);
            }
            case LINE -> {
                double[][] stars = STARS[(int) Math.floorMod(i.hash() >>> 9, (long) STARS.length)];
                for (int n = 0; n < stars.length; n++) {
                    int[] c = islet(i, u - stars[n][0] * r, v - stars[n][1] * r, r * (n == 3 ? 0.09 : 0.12) + 0.4, 0, n);
                    if (c != null) return c;
                }
                return null;
            }
            default -> {}
        }
        double k = out(i, x, z, r);
        if (k >= 1) return null;
        return switch (i.form()) {
            // Cut clean across: the two faces would fit.
            case SPLIT -> Math.abs(u) < 1.6 ? null : body(i, x, z, k, 0, 0.6);
            case EYE, MELTED -> d < hole(i) ? null : body(i, x, z, k, 0, 0.6);
            case WAFER -> new int[] {(int) i.y(), (int) i.y()};
            case DISH -> body(i, x, z, k, k < 0.55 ? -r * 0.2 * (1 - k * k / 0.3025) : 0, 0.5);
            case THORN, TRAIL, RINGS, WAVE -> body(i, x, z, k, 0, 0.35);
            case RUT -> {
                double across = Math.abs(v + Math.sin(u / 16) * 3) / 3;
                yield body(i, x, z, k, across < 1 ? -3.4 * Math.sqrt(1 - across * across) : across < 1.6 ? 0.9 : 0, 0.5);
            }
            case SLICE -> {
                int[] c = body(i, x, z, k, 0, 0);
                yield new int[] {(int) i.y(), Math.min(c[1], (int) i.y() - 3)};
            }
            // Run smooth on the side that faced the star, and all one slope down to the brink.
            case GLAZED -> body(i, x, z, k, -Math.max(0, u - r * 0.2) * 0.3, Math.clamp(1 - u / (r * 0.3), 0, 1));
            case TILT -> body(i, x, z, k, u * 0.62, 0.3);
            case LENS -> body(i, x, z, k, (k < 0.88 ? r * 0.4 * (k * k / 0.7744 - 1) : 0) - u * 0.2, 0.1);
            case NEEDLE -> {
                double wide = 2.3, high = wide * 20;
                yield body(i, x, z, k, d < wide + 2.5 ? d < wide ? high * Math.min(1, (1 - d / wide) * 1.5 + 0.08) : 2.5 + wide - d : 0, 0.5);
            }
            case ARCH -> {
                double across = Math.abs(v) / (r * 0.44) + wander * 0.15, wide = r * 0.52;
                if (across >= 1 || k > 0.97) yield null;
                double top = i.y() + 3 * (1 - u * u / (r * r)) + wander * 2 - Math.pow(across, 6) * 2, leg = Math.abs(u) / wide;
                double under = leg < 1 ? 4 + (i.thick() * 0.95) * (1 - Math.sqrt(1 - leg * leg)) : i.thick() * (1.05 - 0.5 * Math.pow(k, 3)) + wander * 6;
                yield new int[] {(int) Math.floor(top), (int) Math.floor(top - under * (1 - 0.3 * across * across))};
            }
            case TERRACE -> {
                // Seats round a hollow, with the side towards the star left open.
                double way = Math.abs(Math.atan2(v, u));
                int row = k > 0.86 ? 5 : (int) (k / 0.86 * 5);
                yield body(i, x, z, k, (way < 0.55 ? 0 : row) * 2 - 6, 0);
            }
            default -> body(i, x, z, k, 0, 1);
        };
    }

    /** Ground like any other island's, lifted by so much, and as much less rough as it's told. */
    private static int[] body(Island i, double x, double z, double k, double lift, double rough) {
        if (k >= 1) return null;
        double top = i.y() + 0.5 + lift + (noise(i.hash() + 2, x / 13, z / 13) - 0.5) * 2 * rough * Math.min(5, i.r() * 0.2) - Math.pow(k, 6) * 2 * Math.min(1, rough * 3), spur = noise(i.hash() + 3, x / 6, z / 6);
        double under = 2 + i.thick() * Math.pow(1 - k, 1.2) * (0.55 + 0.6 * spur * spur) + (spur > 0.72 ? (spur - 0.72) * i.thick() * 0.9 : 0);
        return new int[] {(int) Math.floor(top), (int) Math.floor(top - under)};
    }

    private static int[] islet(Island i, double u, double v, double r, int up, int n) {
        double k = Math.sqrt(u * u + v * v) / (r * (0.85 + 0.3 * noise(i.hash() + n, u / 3 + 50, v / 3 + 50)));
        if (k >= 1) return null;
        int top = (int) i.y() + up;
        return new int[] {top, (int) Math.floor(top - 1 - r * 1.5 * (1 - k * k))};
    }
}
