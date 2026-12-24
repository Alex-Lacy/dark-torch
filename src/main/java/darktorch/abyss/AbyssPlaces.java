package darktorch.abyss;

import java.util.List;
import net.minecraft.world.phys.Vec3;

/** Finds the nearest of something in the Abyss, for the /darktorch abyss goto command. */
final class AbyssPlaces {
    private AbyssPlaces() {}

    /** The middle of a place, and somewhere to stand that looks at it (real coordinates). */
    record Place(Vec3 middle, Vec3 stand, float yaw, float pitch) {}

    /** Remnants in the order AbyssSites picks them by. */
    private static final List<String> REMNANTS = List.of("throne", "doorway", "stair", "table", "colonnade", "casts");
    static final List<String> NAMES = List.of("throne", "doorway", "stair", "table", "colonnade", "casts", "pool", "shard", "crown", "thorns", "star", "starfield", "scorched", "wheel", "stacks", "camp", "night", "tarn", "graveyard", "weeping", "barrow", "colonnade_drowned", "vigil", "loam", "rain", "thunder", "ice", "meadow", "scar", "shrine", "hospice", "campfire", "storm", "landing", "rock", "doubt", "doubt_camp", "doubt_wood", "deep", "scorched_island", "cinder", "vent", "blades", "soul", "slag", "cell");
    private static final int REACH = 1600;

    static int slabOf(String name) {
        return NAMES.indexOf(name) <= NAMES.indexOf("thorns") ? AbyssMap.KETER : NAMES.indexOf(name) <= NAMES.indexOf("camp") ? AbyssMap.CHOKMAH : NAMES.indexOf(name) <= NAMES.indexOf("vigil") || name.equals("landing") ? AbyssMap.BINAH : NAMES.indexOf(name) <= NAMES.indexOf("storm") ? AbyssMap.CHESED : NAMES.indexOf(name) <= NAMES.indexOf("deep") ? AbyssMap.DAAT : AbyssMap.GEVURAH;
    }

    private static boolean is(AbyssMap.Island i, String name) {
        return switch (i.kind()) {
            case REMNANT -> REMNANTS.indexOf(name) == remnant(i);
            case POOL -> name.equals("pool");
            case SHARD_ISLET -> name.equals("shard");
            case STARFIELD -> name.equals("starfield");
            case WHEEL -> name.equals("wheel");
            case STACKS -> name.equals("stacks");
            case CAMP -> name.equals(i.slab() == AbyssMap.BINAH ? "vigil" : i.slab() == AbyssMap.CHESED ? "campfire" : i.slab() == AbyssMap.GEVURAH ? "cell" : "camp");
            case NIGHT, TARN, GRAVEYARD, WEEPING, BARROW, LOAM, RAIN, THUNDER, ICE, MEADOW, SCAR, SHRINE, HOSPICE, DOUBT, DOUBT_CAMP, DOUBT_WOOD, CINDER, VENT, BLADES, SOUL, SLAG -> name.equals(i.kind().name().toLowerCase(java.util.Locale.ROOT));
            case SCORCHED -> name.equals("scorched_island");
            case DUST -> i.scorched() && name.equals("scorched");
            default -> false;
        };
    }

    /** Which remnant stands on a remnant island. */
    static int remnant(AbyssMap.Island i) {
        return (int) (AbyssMap.unit(i.hash(), 60) * REMNANTS.size());
    }

    static Place find(AbyssMap map, long time, String name, Vec3 from) {
        if (!NAMES.contains(name)) return null;
        int slab = slabOf(name), at = Slabs.slabAt((long) Math.floor(from.x), (long) Math.floor(from.z));
        double x = Slabs.virtualX((long) Math.floor(from.x)), z = Slabs.virtualZ((long) Math.floor(from.z)), y = at == slab ? from.y : Slabs.LAND_MAX_Y;
        if (name.equals("thorns")) {
            double[] best = null;
            for (long tx = -2; tx <= 2; tx++)
                for (long tz = -2; tz <= 2; tz++) {
                    double[] c = map.crown((long) Math.floor(x / 1024) + tx, (long) Math.floor(z / 1024) + tz);
                    if (c != null && (best == null || Math.hypot(c[0] - x, c[2] - z) < Math.hypot(best[0] - x, best[2] - z))) best = c;
                }
            return best == null ? null : look(slab, best[0], Slabs.exactDepth(slab, 0) - best[1] + 14, best[2], 52, 16);
        }
        if (name.equals("star")) {
            AbyssMap.Star best = map.nearestStar(slab, x, y, z, REACH);
            return best == null ? null : look(slab, best.x(), best.y(), best.z(), 60, 4);
        }
        if (name.equals("landing") || name.equals("rock")) {
            Daat.Landing l = Daat.nearest(map, slab, x, z, 6000);
            return l == null ? null : new Place(l.real(Daat.BOAT, 1), l.real(1.5, 4), l.yaw(), 12);
        }
        if (name.equals("deep")) {
            AbyssMap.Trunk t = map.trunk(slab, Daat.DEEP_Y + 2, x, z, 6000);
            return t == null ? null : look(slab, t.x(), Daat.DEEP_Y + 3, t.z(), t.r() + 22, 5);
        }
        if (name.equals("storm")) {
            // The land under the nearest storm, since the storm itself is only cloud.
            AbyssMap.Storm best = map.storms(slab, time, x, y, z, 600).stream().min(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - x, s.z() - z) + Math.abs(s.y() - y) * 0.3)).orElse(null);
            return best == null ? null : look(slab, best.x(), best.y() - 30, best.z(), best.r() + 25, 12);
        }
        if (name.equals("colonnade_drowned")) {
            AbyssMap.Colonnade best = null;
            for (AbyssMap.Colonnade c : map.colonnades(x - 500, z - 500, x + 500, z + 500)) if (best == null || Math.hypot(c.x() - x, c.z() - z) < Math.hypot(best.x() - x, best.z() - z)) best = c;
            return best == null ? null : look(slab, best.x(), AbyssMap.SEA_Y + 3, best.z(), 34, 8);
        }
        if (name.equals("crown")) {
            double[] best = null;
            for (AbyssMap.Arc a : map.shards(slab, x - 900, z - 900, x + 900, z + 900, map.islands(slab, x - 900, z - 900, x + 900, z + 900, Slabs.MIN_Y, Slabs.MAX_Y))) {
                double[] tip = a.upperTip();
                if (a.crowned() && (best == null || Vec3.ZERO.add(tip[0], tip[1], tip[2]).distanceToSqr(x, y, z) < Vec3.ZERO.add(best[0], best[1], best[2]).distanceToSqr(x, y, z))) best = tip;
            }
            return best == null ? null : look(slab, best[0], best[1] + 1, best[2], 4, 2.5);
        }
        AbyssMap.Island best = null;
        double least = Double.MAX_VALUE;
        for (int reach = 300; reach <= REACH && best == null; reach *= 2)
            for (AbyssMap.Island i : map.islands(slab, x - reach, z - reach, x + reach, z + reach, Slabs.MIN_Y, Slabs.MAX_Y)) {
                double d = Math.pow(i.x() - x, 2) + Math.pow(i.y() - y, 2) + Math.pow(i.z() - z, 2);
                if (is(i, name) && d < least) {
                    least = d;
                    best = i;
                }
            }
        if (best == null) return null;
        double back = best.kind() == AbyssMap.Kind.WHEEL ? 34 : best.kind() == AbyssMap.Kind.STACKS || best.kind() == AbyssMap.Kind.STARFIELD || best.kind() == AbyssMap.Kind.SHARD_ISLET || best.kind() == AbyssMap.Kind.GRAVEYARD || best.kind() == AbyssMap.Kind.BARROW || slab == AbyssMap.CHESED || slab == AbyssMap.GEVURAH ? best.r() * 1.2 : 12;
        return look(slab, best.x(), best.y() + 3, best.z(), back, back * 0.35 + 2);
    }

    private static Place look(int slab, double x, double y, double z, double back, double up) {
        double dx = Slabs.realX(slab, 0), dz = Slabs.realZ(slab, 0);
        return new Place(new Vec3(x + dx, y, z + dz), new Vec3(x + dx, y + up, z + dz - back), 0, (float) Math.toDegrees(Math.atan2(up, back)));
    }
}
