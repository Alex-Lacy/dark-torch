package darktorch.abyss;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Where the long tables of the first floor stand: ten chairs each, and room at the end for one more. */
public final class LongTable {
    private LongTable() {}

    private static final int TABLE = 3;

    /** The empty place at the end of the nearest table within reach that will do, or null. Tables overhead count as further off, since the way is down. */
    public static @Nullable BlockPos nearest(ServerLevel abyss, Vec3 from, double reach, Predicate<BlockPos> wanted) {
        AbyssMap map = AbyssLight.map(abyss);
        long bx = (long) Math.floor(from.x), bz = (long) Math.floor(from.z);
        if (map == null || Slabs.slabAt(bx, bz) != AbyssMap.KETER) return null;
        double x = Slabs.virtualX(bx), z = Slabs.virtualZ(bz), least = reach * reach;
        BlockPos best = null;
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, x - reach, z - reach, x + reach, z + reach, Slabs.MIN_Y, Slabs.MAX_Y)) {
            if (i.kind() != AbyssMap.Kind.REMNANT || AbyssPlaces.remnant(i) != TABLE) continue;
            double up = i.y() - from.y, d = Math.pow(i.x() - x, 2) + Math.pow(up > 16 ? up * 3 : up, 2) + Math.pow(i.z() - z, 2);
            if (d >= least) continue;
            BlockPos at = end(i);
            if (!wanted.test(at)) continue;
            least = d;
            best = at;
        }
        return best;
    }

    /** On the table's far end, by the same turn AbyssSites builds it with. */
    private static BlockPos end(AbyssMap.Island i) {
        AbyssSites.Site s = new AbyssSites.Site(null, i);
        return new BlockPos((int) Slabs.realX(i.slab(), s.wx(0, 5)), s.y + 3, (int) Slabs.realZ(i.slab(), s.wz(0, 5)));
    }
}
