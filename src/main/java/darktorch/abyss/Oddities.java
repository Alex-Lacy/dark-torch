package darktorch.abyss;

import darktorch.abyss.AbyssMap.Form;
import darktorch.abyss.AbyssMap.Island;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the odd islands of {@link OddShapes} are made of: their floor's own ground, put where it has no business being. */
final class Oddities {
    private Oddities() {}

    /** Whether grass and the like comes up on one as it does anywhere. */
    static boolean grown(Form form) {
        return switch (form) {
            case SPLIT, EYE, TRAIL, THORN, DISH, RUT, TILT, NEEDLE, ARCH, LINE -> true;
            default -> !form.odd();
        };
    }

    /** How deep the ash lies in Keter, in eighths of a block. */
    static int ash(Island i, long x, long z, double n) {
        double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), d = AbyssMap.hypot(dx, dz);
        return switch (i.form()) {
            case BARE, UNDERASH, WAFER -> 0;
            case RINGS -> {
                // Every ring the same depth and the same way from the next.
                double at = (d + 0.6) % 6;
                yield d > 3 && at < 1.3 ? 6 : 0;
            }
            case SAME -> {
                int[] by = OddShapes.same(i, x + 0.5, z + 0.5);
                double m = AbyssMap.noise(i.hash() + 7, (x + by[0]) / 9.0, (z + by[1]) / 9.0);
                yield (int) Math.round(Math.max(0, m * m * 7 - 0.1) * 8);
            }
            case DISH -> OddShapes.out(i, x + 0.5, z + 0.5, i.r()) < 0.6 ? 0 : 2 + (int) (n * n * 40);
            case TRAIL -> 2 + (int) (n * 4);
            case WAVE, THORN -> 1 + (int) (n * n * 14);
            default -> (int) Math.max(0, Math.round((n * n * 6 - 0.1) * 8));
        };
    }

    /** Whether somebody trod here. They came in off one brink, and got as far as the middle. */
    static boolean trod(Island i, long x, long z) {
        if (i.form() != Form.TRAIL) return false;
        double a = OddShapes.turn(i.hash()), dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), along = dx * Math.cos(a) + dz * Math.sin(a), side = dz * Math.cos(a) - dx * Math.sin(a);
        return along < 0.5 && Math.abs(side) < 0.75 && Math.floorMod((long) Math.floor(along * 0.9), 2) == 0;
    }

    /** What's done to one once its ground is there. */
    static void dress(AbyssGenerator.Builder b, Island i) {
        BlockState packed = AbyssBlocks.PACKED_ASH.get().defaultBlockState(), pale = AbyssBlocks.PALE_ASH.get().defaultBlockState(), glass = AbyssBlocks.STAR_GLASS.get().defaultBlockState();
        double r = i.r(), a = OddShapes.turn(i.hash()), cos = Math.cos(a), sin = Math.sin(a);
        switch (i.form()) {
            case UNDERASH -> b.columns(i, (x, z, hi, lo, n) -> {
                int deep = 1 + (int) (n * n * 7);
                for (int k = 1; k <= deep; k++) b.put(x, lo - k, z, k == deep ? pale : packed);
            });
            case WAVE -> wave(b, i, packed, pale);
            case THORN -> thorn(b, i);
            case RUT -> b.columns(i, (x, z, hi, lo, n) -> {
                double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), u = dx * cos + dz * sin, v = dz * cos - dx * sin;
                if (Math.abs(v + Math.sin(u / 16) * 3) < 2.4) b.put(x, hi, z, AbyssBlocks.SAGESTONE.get().defaultBlockState());
            });
            case MELTED -> b.columns(i, (x, z, hi, lo, n) -> {
                double d = AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z()) - OddShapes.hole(i);
                if (d < 1.5) for (int y = lo; y <= hi; y++) b.put(x, y, z, glass);
                else if (d < 3 + n * 4) b.put(x, hi, z, b.hash(x, hi, z, 620) < 0.3 ? glass : AbyssBlocks.SCORCHED_SAGESTONE.get().defaultBlockState());
            });
            case BEADS -> b.columns(i, (x, z, hi, lo, n) -> {
                double d = AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z());
                if (d < 2.4) b.put(x, hi, z, glass);
                else if (b.hash(x, 0, z, 620) < 0.13 * (1 - d / r) && hi - lo > 1) b.put(x, hi + 1, z, glass);
            });
            case GLAZED -> b.columns(i, (x, z, hi, lo, n) -> {
                double u = (x + 0.5 - i.x()) * cos + (z + 0.5 - i.z()) * sin;
                if (u < r * (0.2 + n * 0.2)) return;
                for (int y = OddShapes.out(i, x + 0.5 + cos * 1.6, z + 0.5 + sin * 1.6, r) >= 1 ? lo : hi - 1; y <= hi; y++) b.put(x, y, z, glass);
            });
            case SHADE -> face(b, i, AbyssBlocks.STAR_DUST.get().defaultBlockState());
            default -> {}
        }
    }

    /** The side of an island that's away from the nearest star, turned to something else. */
    private static void face(AbyssGenerator.Builder b, Island i, BlockState of) {
        AbyssMap.Star s = b.map.nearestStar(i.slab(), i.x(), i.y(), i.z(), 700);
        double a = s == null ? OddShapes.turn(i.hash()) : Math.atan2(i.z() - s.z(), i.x() - s.x());
        double cos = Math.cos(a), sin = Math.sin(a);
        b.columns(i, (x, z, hi, lo, n) -> {
            double u = (x + 0.5 - i.x()) * cos + (z + 0.5 - i.z()) * sin;
            if (u < i.r() * 0.08) return;
            int[] past = AbyssMap.column(i, x + 0.5 + cos * 1.6, z + 0.5 + sin * 1.6);
            for (int y = lo; y <= hi; y++) if (past == null || y > past[0] || y < past[1]) b.put(x, y, z, of);
        });
    }

    /** A drift blown up into a curl over its own foot, that never came down. */
    private static void wave(AbyssGenerator.Builder b, Island i, BlockState packed, BlockState pale) {
        double a = OddShapes.turn(i.hash()), cos = Math.cos(a), sin = Math.sin(a), most = 5.5 + 3 * AbyssMap.unit(i.hash(), 43), wide = i.r() * 0.72, foot = -i.r() * 0.12;
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), v = dz * cos - dx * sin, k = v / wide;
            if (Math.abs(k) >= 1) continue;
            double from = foot + 3 * k * k, u = dx * cos + dz * sin - from, size = most * Math.sqrt(1 - k * k);
            if (size < 1.2 || Math.abs(u) > size + 3) continue;
            int[] ground = AbyssMap.column(i, i.x() + from * cos - v * sin, i.z() + from * sin + v * cos);
            if (ground == null) continue;
            for (int y = ground[0]; y <= ground[0] + size * 2 + 2; y++) {
                double dy = y - ground[0] - size, at = Math.sqrt(u * u + dy * dy);
                // Round from under its foot, up its back and over: 0 at the foot and 1 at the lip.
                double turn = Math.atan2(-u, -dy) / Math.PI;
                if (turn < 0) turn += 2;
                if (turn > 1.45) {
                    // The long slope behind it.
                    continue;
                }
                double thick = 0.25 * size * (1 - turn / 1.75) + 0.35;
                if (Math.abs(at - size + thick * 0.5) < thick * 0.5 + 0.45 && b.get(x, y, z).isAir()) b.put(x, y, z, at > size - 0.6 ? pale : packed);
            }
        }
    }

    /** The head of a trunk that grew along the ground instead of up. */
    private static void thorn(AbyssGenerator.Builder b, Island i) {
        double a = OddShapes.turn(i.hash()), cos = Math.cos(a), sin = Math.sin(a), r = i.r();
        BlockState log = AbyssBlocks.CROWNWOOD_LOG.get().defaultBlockState();
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), u = dx * cos + dz * sin, v = dz * cos - dx * sin;
            if (Math.abs(u) > r * 1.1 || Math.abs(v) > r * 0.5) continue;
            for (int up = 0; up <= 6; up++) {
                double y = up - 1.6, t = Math.clamp((u + r * 0.9) / (r * 1.8), 0, 1), bend = Math.sin(t * 5) * 2.2;
                boolean stem = Math.abs(u) <= r * 0.92 && AbyssMap.hypot(v - bend, y) < 3 * (1 - t) + 0.55, spike = false;
                for (int n = 0; n < 7 && !stem && !spike; n++) {
                    // Its thorns lie flat too, to one side and the other, each a little shorter.
                    double s = (n + 1.2) / 8.5, from = -r * 0.9 + s * r * 1.8, side = n % 2 == 0 ? 1 : -1, out = (v - Math.sin(s * 5) * 2.2) * side, length = (r * 0.34) * (1.15 - s);
                    if (out > 0 && out < length) spike = AbyssMap.hypot(u - from - out * 0.55, y) < 1.3 * (1 - out / length) + 0.35;
                }
                if (stem || spike) b.put(x, (int) i.y() + up, z, log.setValue(RotatedPillarBlock.AXIS, stem == Math.abs(cos) > 0.7 ? Direction.Axis.X : Direction.Axis.Z));
            }
        }
    }
}
