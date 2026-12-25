package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.Kingdom.Pit;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Where the rivers of pitch end: square pits with fire at the bottom, the great one with its terraces and its broken seal, and the bridges over the rivers on the way there. */
final class KingdomPits {
    private KingdomPits() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final int LEVEL = Kingdom.LEVEL;

    static void build(Builder b, Pit p, int[] tops) {
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            long x = b.vx + lx, z = b.vz + lz;
            int dx = (int) (x - p.x()), dz = (int) (z - p.z()), far = Math.max(Math.abs(dx), Math.abs(dz)), from = p.half() - far;
            if (from < -3) continue;
            boolean pitch = b.map.kingdom.ground(x + 0.5, z + 0.5).pitch();
            if (p.great()) great(b, p, x, z, dx, dz, far, pitch);
            else lesser(b, p, x, z, dx, dz, far, pitch);
            if (!pitch || from >= 0) for (int y = LEVEL + 2; y < LEVEL + 24; y++) if (!b.get(x, y, z).isAir()) b.put(x, y, z, AIR);
            tops[lz * 16 + lx] = Integer.MIN_VALUE;
        }
        if (p.great()) seal(b, p);
        else if (b.inside(p.x(), p.z())) b.chest(p.x(), LEVEL - Kingdom.DEEP + 2, p.z(), Direction.SOUTH, "malkuth_pit");
    }

    private static BlockState brick(Builder b, long x, int y, long z) {
        return block(b.hash(x, y, z, 61) < 0.28 ? "cracked_kingdomstone_bricks" : "kingdomstone_bricks");
    }

    private static BlockState burning(Builder b, long x, long z, double share) {
        return block(b.hash(x, 3, z, 62) < share ? "burning_pitch" : "pitch");
    }

    /** The edge of either sort: paved, with a kerb, open where the river goes in and where the way down is. */
    private static void lip(Builder b, long x, long z, int from, boolean open) {
        b.put(x, LEVEL, z, from == -3 ? block("chiseled_kingdomstone") : brick(b, x, LEVEL, z));
        b.put(x, LEVEL + 1, z, from == -1 && !open ? KingdomLand.slab("kingdomstone_brick", false) : AIR);
    }

    private static void lesser(Builder b, Pit p, long x, long z, int dx, int dz, int far, boolean pitch) {
        int from = p.half() - far, floor = LEVEL - Kingdom.DEEP, m = p.half() - 1;
        // The way down starts across from where the river comes in.
        int side = Math.abs(p.inX()) > Math.abs(p.inZ()) ? p.inX() > 0 ? 1 : 3 : p.inZ() > 0 ? 2 : 0;
        if (from <= 0) {
            if (!pitch && from < 0) lip(b, x, z, from, turned(dx, dz, side) >= 0 && Math.abs(turned(dx, dz, side)) <= 2);
            // The wall, two thick, with the river coming down it.
            if (from >= -1) for (int y = floor - 2; y < LEVEL + (from == 0 ? 1 : 0); y++) if (!(pitch && y >= LEVEL - 2 && from < 0)) b.put(x, y, z, pitch && from == 0 && y < LEVEL ? block("burning_pitch") : (LEVEL - y) % 12 == 8 ? block("polished_kingdomstone") : brick(b, x, y, z));
            if (from == 0 && !pitch) b.put(x, LEVEL, z, brick(b, x, LEVEL, z));
            return;
        }
        for (int y = floor - 2; y <= LEVEL + 1; y++) b.put(x, y, z, y == floor - 2 ? block("kingdomstone") : y == floor - 1 ? burning(b, x, z, 0.8) : AIR);
        // A shelf round the bottom, a stone to stand on in the middle, and what's left of the ways between.
        boolean way = (dx == 0 || dz == 0) && (far % 3 != 0), stone = far <= 2;
        if (from <= 2 || way || stone) {
            b.put(x, floor - 1, z, brick(b, x, floor - 1, z));
            b.put(x, floor, z, stone || from <= 2 ? brick(b, x, floor, z) : KingdomLand.slab("kingdomstone_brick", false));
            if (far <= 1) b.put(x, floor + 1, z, far == 0 ? block("chiseled_kingdomstone") : KingdomLand.slab("kingdomstone_brick", false));
        }
        if (from > 2) return;
        // The way down goes once round the walls, half a block at a time.
        int t = dz == -far ? dx + far : dx == far ? 2 * far + dz + far : dz == far ? 4 * far + far - dx : 6 * far + far - dz;
        int s = Math.floorMod((int) Math.round(t * (double) m / far) - (2 * side + 1) * m, 8 * m), y = LEVEL - s / 2;
        if (y <= floor) return;
        b.put(x, y, z, s % 2 == 0 ? brick(b, x, y, z) : KingdomLand.slab("kingdomstone_brick", false));
        b.put(x, y - 1, z, brick(b, x, y - 1, z));
    }

    /** How far along a side of the square a place is from the side's middle, or a great way off if it's on another side. */
    private static int turned(int dx, int dz, int side) {
        int out = switch (side) { case 0 -> -dz; case 1 -> dx; case 2 -> dz; default -> -dx; }, along = switch (side) { case 0 -> dx; case 1 -> dz; case 2 -> -dx; default -> -dz; };
        return out == Math.max(Math.abs(dx), Math.abs(dz)) ? Math.abs(along) : 9999;
    }

    /** Down in square terraces, like a mine: fourteen blocks to each and a stair from every one to the next. The bottom is deeper than the rest of the ground is, so it has a bowl of its own. */
    private static void great(Builder b, Pit p, long x, long z, int dx, int dz, int far, boolean pitch) {
        int from = p.half() - far, ring = from < 0 ? -1 : Math.min(Kingdom.TERRACES, from / Kingdom.LEDGE);
        int here = LEVEL - Kingdom.DROP * (ring + 1), next = here - Kingdom.DROP;
        boolean bottom = ring == Kingdom.TERRACES;
        if (bottom) here = LEVEL - Kingdom.DROP * Kingdom.TERRACES - 5;
        int least = (bottom ? here : ring == Kingdom.TERRACES - 1 ? here - 5 : next) - 5;
        for (int y = least; y <= LEVEL + 1; y++) {
            BlockState s;
            if (ring < 0) {
                if (y > LEVEL - 2 && pitch || from < -1 && y < LEVEL || y > LEVEL) continue;
                s = brick(b, x, y, z);
            } else if (y > here) s = AIR;
            else if (y < Kingdom.BED && y < least + 2) s = block("sealed_kingdomstone");
            else if (y == here && bottom) s = burning(b, x, z, 0.12 + 0.7 * Math.pow(far / 14.0, 3));
            else if (y == here) s = from % Kingdom.LEDGE == Kingdom.LEDGE - 1 ? block("chiseled_kingdomstone") : b.hash(x, y, z, 63) < 0.6 ? block("polished_kingdomstone") : brick(b, x, y, z);
            else s = (here - y) % 7 == 5 ? block("polished_kingdomstone") : brick(b, x, y, z);
            b.put(x, y, z, s);
        }
        if (ring < 0) {
            if (!pitch) lip(b, x, z, from, turned(dx, dz, 0) <= 9);
            return;
        }
        // The river goes on down, over one edge after another.
        if (pitch && !bottom) {
            b.put(x, here, z, block("burning_pitch"));
            if (from % Kingdom.LEDGE == 0) for (int y = here + 1; y < here + Kingdom.DROP; y++) b.put(x, y, z, block("burning_pitch"));
            return;
        }
        // The stair down onto this one, against its wall, on each side of the square in turn.
        int along = switch (ring & 3) { case 0 -> dz == -far ? dx : 99; case 1 -> dx == far ? dz : 99; case 2 -> dz == far ? -dx : 99; default -> dx == -far ? -dz : 99; } + 7;
        if (bottom || from % Kingdom.LEDGE > 2 || along < 0 || along >= Kingdom.DROP) return;
        Direction up = switch (ring & 3) { case 0 -> Direction.WEST; case 1 -> Direction.NORTH; case 2 -> Direction.EAST; default -> Direction.SOUTH; };
        int y = here + Kingdom.DROP - along;
        for (int k = here + 1; k < y; k++) b.put(x, k, z, brick(b, x, k, z));
        b.put(x, y, z, KingdomLand.stairs("kingdomstone_brick", up, false));
    }

    /** On the lip, across from the river: a round seal as wide as a house, broken, and a chain that goes from it over the edge and ends. */
    private static void seal(Builder b, Pit p) {
        double[] in = {p.inX(), p.inZ()};
        double far = (p.half() + 15) / Math.max(Math.abs(in[0]), Math.abs(in[1]));
        long cx = p.x() + Math.round(in[0] * far), cz = p.z() + Math.round(in[1] * far);
        double crack = AbyssMap.unit(p.hash(), 1) * Math.PI * 2;
        if (KingdomLand.touches(b, cx, cz, 12)) for (int dx = -11; dx <= 11; dx++) for (int dz = -11; dz <= 11; dz++) {
            double d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx) - crack;
            if (d > 10.6) continue;
            int y = b.map.kingdom.top(cx + dx + 0.5, cz + dz + 0.5);
            // It's in three pieces, and one of them is tipped up out of the ground.
            double turn = a - Math.PI * 2 * Math.floor(a / (Math.PI * 2));
            int piece = turn < 2.3 ? 0 : turn < 4 ? 1 : 2;
            if (Math.min(Math.min(Math.abs(turn), Math.abs(turn - 2.3)), Math.min(Math.abs(turn - 4), Math.abs(turn - Math.PI * 2))) * d < 0.8) continue;
            int lift = piece == 1 ? (int) Math.max(0, d * 0.55 * Math.cos(turn - 3.15)) : 0;
            boolean line = Math.abs(d - 9.8) < 0.9 || Math.abs(d - 6) < 0.6 || d < 1.6 || d < 6 && (Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0);
            BlockState s = block(line ? "chiseled_kingdomstone" : "polished_kingdomstone");
            b.put(cx + dx, y + lift, cz + dz, s);
            b.put(cx + dx, y + lift + 1, cz + dz, line && d > 9 && piece != 1 ? KingdomLand.slab("polished_kingdomstone", false) : AIR);
        }
        // Links as long as a boat, flat and upright by turns.
        double[] at = {cx + 0.5 - in[0] * 9, LEVEL + 1.2, cz + 0.5 - in[1] * 9};
        BlockState iron = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int link = 0; link < 8; link++) {
            // Over the lip and down the first terraces.
            double out = p.half() - Math.max(Math.abs(at[0] - p.x()), Math.abs(at[2] - p.z()));
            double down = out > 1 ? 0.92 : 0, on = Math.sqrt(1 - down * down);
            double[] way = {-in[0] * on, -down, -in[1] * on};
            for (double t = 0; t < 6.5; t += 0.4) for (int s = -1; s <= 1; s += 2) {
                double wide = t < 0.8 || t > 5.6 ? 0.6 : 1.4;
                double ox = link % 2 == 0 ? -in[1] * wide * s : 0, oy = link % 2 == 0 ? 0 : wide * s * (down > 0 ? 0 : 1), oz = link % 2 == 0 ? in[0] * wide * s : 0;
                if (link % 2 == 1 && down > 0) {
                    ox = in[0] * wide * s;
                    oz = in[1] * wide * s;
                }
                b.put((long) Math.floor(at[0] + way[0] * t + ox), (int) Math.floor(at[1] + way[1] * t + oy + (link % 2 == 1 && down == 0 ? 1.2 : 0)), (long) Math.floor(at[2] + way[2] * t + oz), iron);
            }
            for (int k = 0; k < 3; k++) at[k] += way[k] * 5.6;
        }
    }

    /** The middle of a river's bridge, or null. */
    static double[] bridge(Kingdom.Altar a, int river) {
        return AbyssMap.unit(a.hash(), 70 + river) > 0.75 ? null : Kingdom.river(a, river, AbyssMap.range(a.hash(), 74 + river, 380, 640));
    }

    /** One bridge or none over each river, some with their middles gone. */
    static void bridges(Builder b, Kingdom.Altar a) {
        for (int river = 0; river < 4; river++) {
            double[] at = bridge(a, river);
            if (at == null || !KingdomLand.touches(b, at[0], at[1], 16)) continue;
            Kingdom.Ground g = b.map.kingdom.ground(at[0], at[1]);
            if (g.altar() != a || !g.pitch()) continue;
            boolean byX = Math.abs(g.flowZ()) > Math.abs(g.flowX()), broken = AbyssMap.unit(a.hash(), 78 + river) < 0.3;
            long cx = (long) Math.floor(at[0]), cz = (long) Math.floor(at[1]);
            for (int t = -13; t <= 13; t++) for (int w = -2; w <= 2; w++) {
                long x = byX ? cx + t : cx + w, z = byX ? cz + w : cz + t;
                if (!b.inside(x, z)) continue;
                int off = Math.abs(t);
                if (broken && off <= 1 + (int) (b.hash(x, 0, z, 64) * 2)) continue;
                // Up in half steps to the middle.
                int half = Math.max(0, Math.min(6, 13 - off)), y = LEVEL + half / 2;
                boolean rail = Math.abs(w) == 2;
                for (int k = 1; k <= 4; k++) b.put(x, y + k, z, AIR);
                b.put(x, y, z, brick(b, x, y, z));
                if (half % 2 == 1) b.put(x, y + 1, z, KingdomLand.slab("kingdomstone_brick", false));
                if (rail) {
                    b.put(x, y + 1, z, block("kingdomstone_brick_wall"));
                    b.join(x, y + 1, z);
                    if (off == 10 || off == 0) b.put(x, y + 2, z, block("spent_torch"));
                }
                // Two piers, and the banks made up under the ends.
                if (off >= 8 || off == 6) for (int k = y - 1; k >= LEVEL - 5; k--) {
                    BlockState was = b.get(x, k, z);
                    if (was.isAir() || was.getBlock() instanceof PitchBlock) b.put(x, k, z, brick(b, x, k, z));
                    else if (off != 6) break;
                }
            }
        }
    }
}
