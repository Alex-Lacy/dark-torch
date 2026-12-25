package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Yesod's ground. Three rows of islands, each moonstone round a core of violet rock that never goes; the low islands beneath, all of violet rock,
 * which the tide covers and uncovers; and the last trunks, which are moonstone too. Nothing lies under any of it.
 */
final class YesodLand {
    private YesodLand() {}

    private static BlockState moon(int lies) {
        return AbyssBlocks.MOONSTONE.get().defaultBlockState().setValue(MoonBlock.LIES, lies);
    }

    // ---- The low islands ----

    static void lowland(Builder b) {
        BlockState rock = AbyssBlocks.VIOLET_ROCK.get().defaultBlockState(), silt = AbyssBlocks.VIOLET_SILT.get().defaultBlockState(), salt = AbyssBlocks.MOON_SALT.get().defaultBlockState();
        var all = YesodMap.blobs(b.map, b.vx, b.vz, b.vx + 16, b.vz + 16);
        if (all.isEmpty()) return;
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            YesodMap.Blob i = YesodMap.best(all, x + 0.5, z + 0.5);
            if (i == null) continue;
            double in = YesodMap.land(i, x + 0.5, z + 0.5);
            int top = YesodMap.low(b.map, i, x + 0.5, z + 0.5) - (int) (Math.pow(Math.max(0, 1 - in / 0.22), 2) * 4), end = top - 2 - (int) (Math.pow(in, 0.8) * (17 + 15 * AbyssMap.noise(b.map.seed() + 304, x / 6.0, z / 6.0)));
            boolean pan = YesodMap.pan(i);
            double bare = AbyssMap.noise(b.map.seed() + 305, x / 11.0, z / 11.0);
            for (int y = end; y <= top; y++) b.put(x, y, z, pan && y > top - 2 ? salt : y > top - 2 && bare > 0.36 ? silt : rock);
        }
    }

    // ---- Islands ----

    static void island(Builder b, Island i) {
        double level = AbyssMap.flat(i), wide = i.kind() == Kind.WELL && YesodMap.on(i) == YesodMap.On.MOON ? -9 : level > 0 ? level + 1.5 : 4 + 4 * AbyssMap.unit(i.hash(), 70);
        BlockState rock = AbyssBlocks.VIOLET_ROCK.get().defaultBlockState(), rim = moon(Moon.RIM), body = moon(Moon.BODY), knot = moon(Moon.KNOT);
        boolean spire = level == 0 && AbyssMap.unit(i.hash(), 71) < 0.6;
        double high = AbyssMap.range(i.hash(), 72, 9, 30), leanX = AbyssMap.range(i.hash(), 73, -0.25, 0.25), leanZ = AbyssMap.range(i.hash(), 74, -0.25, 0.25);
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), d = AbyssMap.hypot(dx, dz);
            if (d > i.r() * 1.55 + 2) continue;
            int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
            double rough = AbyssMap.noise(i.hash() + 75, x / 5.0, z / 5.0);
            if (c != null) {
                for (int y = c[1]; y <= c[0]; y++) {
                    int deep = c[0] - y;
                    double core = wide * (1 - 0.6 * Math.min(1, deep / 22.0)) + (rough - 0.5) * 3;
                    BlockState s;
                    if (d < core) s = rock;
                    else if (c[0] - c[1] < 5) s = rim;
                    else {
                        double a = AbyssMap.noise(i.hash() + 76, (x + y * 0.7) / 7.0, (z - y * 0.7) / 7.0), e = AbyssMap.noise(i.hash() + 77, (x - y * 0.6) / 7.0, (z + y * 0.6) / 7.0);
                        boolean in = deep > 2 && a > 0.58 && e > 0.55;
                        s = !in ? body : a > 0.69 && e > 0.66 && b.hash(x, y, z, 78) < 0.42 ? (AbyssMap.unit(i.hash(), 79) < 0.35 ? AbyssBlocks.MOONSTONE_DIAMOND_ORE : AbyssBlocks.MOONSTONE_LAPIS_ORE).get().defaultBlockState() : knot;
                    }
                    b.put(x, y, z, s);
                }
                // The core goes on down below the rest: a stalk, or a hanging root of rock.
                double stalk = wide * 0.45 + (rough - 0.5) * 2;
                if (d < stalk) for (int y = c[1] - 1, end = (int) (c[1] - 22 * (1 - d / stalk) - 3); y > end; y--) b.put(x, y, z, rock);
                if (spire) for (int y = c[0] + 1; y < c[0] + high; y++) {
                    double t = (y - c[0]) / high, r = (wide * 0.62) * Math.pow(1 - t, 0.8) + (AbyssMap.noise(i.hash() + 80, x / 3.0 + y * 0.2, z / 3.0) - 0.5) * 1.6;
                    if (AbyssMap.hypot(dx - leanX * t * high, dz - leanZ * t * high) < r) b.put(x, y, z, rock);
                }
            }
        }
    }

    // ---- The trunks ----

    private static final double GIRTH = 14;
    /** Far enough from the middle of a trunk to fall past it. */
    static final double CLEAR = GIRTH + 12;

    /** How far up the trunk things of the sea have grown. */
    private static final int TIDE_MARK = YesodMap.LOW + 62;

    static void trunk(Builder b, Hearts.Heart h) {
        long cx = (long) Math.floor(h.x()), cz = (long) Math.floor(h.z());
        if (cx + 40 < b.vx || cx - 40 > b.vx + 16 || cz + 40 < b.vz || cz - 40 > b.vz + 16) return;
        BlockState bark = AbyssBlocks.VEILBARK.get().defaultBlockState(), knot = moon(Moon.KNOT), body = moon(Moon.BODY);
        BlockState grey = AbyssBlocks.TIDEWOOD.get().defaultBlockState(), lined = AbyssBlocks.LINED_TIDEWOOD.get().defaultBlockState(), shells = AbyssBlocks.BARNACLED_TIDEWOOD.get().defaultBlockState();
        int top = YesodMap.LOW + 2, foot = top + 26;
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x - cx, dz = z - cz, d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx);
            double lump = 1.4 * Math.sin(a * 5) + Math.sin(a * 9 + 1);
            if (d < GIRTH + 5) for (int y = foot - 12; y <= Slabs.MAX_Y; y++) {
                double r = GIRTH + lump + Math.sin(y * 0.05 + a * 3) * 0.8;
                // It ends in hanging roots, over nothing.
                if (y < foot) r = (GIRTH + lump) * Math.max(0, 0.42 + 0.5 * Math.cos(a * 4)) * (1 - (foot - y) / 13.0);
                if (d > r) continue;
                boolean skin = d > r - 1.5;
                b.put(x, y, z, skin ? Builder.veilbark(b.slab, y) ? bark : y < TIDE_MARK + b.hash(x, y, z, 41) * 6 ? shells : AbyssMap.unit(y * 7919L, 3) < 0.16 ? lined : grey : d < 4.5 ? knot : body);
                // Bare twigs, like coral, stand out of it here and there.
                if (skin && y > TIDE_MARK + 6 && !Builder.veilbark(b.slab, y) && b.hash(x, y, z, 42) < 0.035) {
                    net.minecraft.core.Direction side = net.minecraft.core.Direction.getApproximateNearest(dx, 0, dz);
                    long tx = x + side.getStepX(), tz = z + side.getStepZ();
                    if (b.inside(tx, tz) && AbyssMap.hypot(tx - cx, tz - cz) > r + 0.4 && b.get(tx, y, tz).isAir()) b.put(tx, y, tz, AbyssBlocks.CORAL_TWIG.get().defaultBlockState().setValue(ThornBlock.FACING, side));
                }
            }
        }
    }
}
