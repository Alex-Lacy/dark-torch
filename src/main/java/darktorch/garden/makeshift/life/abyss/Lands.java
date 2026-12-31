package darktorch.garden.makeshift.life.abyss;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** The islands of a floor, asked about by where they are in the world. */
final class Lands {
    private Lands() {}

    /** Blocks over an island's ground, and under it, that something on it can be. */
    private static final int OVER = 24, UNDER = 8;

    /** Every island whose land might come within so many blocks. */
    static List<AbyssMap.Island> near(AbyssMap map, int floor, Vec3 at, double within) {
        Vec3 v = Slabs.virtual(at);
        return map.islands(floor, v.x - within, v.z - within, v.x + within, v.z + within, v.y - within, v.y + within);
    }

    /** Whether a place is on one: over its land, and not far over it. */
    static boolean on(AbyssMap.Island i, Vec3 at) {
        Vec3 v = Slabs.virtual(at);
        int[] land = AbyssMap.column(i, Math.floor(v.x), Math.floor(v.z));
        return land != null && v.y >= land[0] - UNDER && v.y <= land[0] + OVER;
    }

    /** The middle of one, on its ground, in the world. */
    static Vec3 middle(AbyssMap.Island i) {
        return new Vec3(Slabs.realX(i.slab(), (long) Math.floor(i.x())) + 0.5, Math.floor(i.y()) + 1, Slabs.realZ(i.slab(), (long) Math.floor(i.z())) + 0.5);
    }
}
