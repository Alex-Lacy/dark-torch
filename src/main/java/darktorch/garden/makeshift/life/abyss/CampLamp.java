package darktorch.garden.makeshift.life.abyss;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.life.Arrivals;
import darktorch.garden.makeshift.life.Country;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A lamp that somebody left burning at a camp, and who is standing by it. */
final class CampLamp {
    private CampLamp() {}

    /** Blocks from which a lamp is found. */
    static final int FOUND = 8;
    /** How far over or under a camp's ground its lamp can be. */
    private static final double LEVEL = 4;
    /** Blocks from the lamp that somebody stands. */
    private static final double LEAST = 2, MOST = 4;
    /** Gevurah's lamp hangs in a cage with a broken wall round it. Somebody stands between the two: so far from the lamp, and farther than the cage along one side of it or the other. */
    private static final double OUTSIDE = 5, WITHIN = 6;
    private static final int CAGE = 4;
    /** Blocks from whoever found the lamp: any nearer, and it would be awake before they had seen it asleep. */
    private static final double ROOM = 3.5;

    static void look(ServerPlayer p, AbyssMap map, int floor, Country who) {
        BlockPos lamp = lamp(p.level(), map, floor, p.position());
        BlockPos at = lamp == null ? null : spot(p, lamp, who);
        if (at != null) Arrivals.comes(p, who, who, at, Vec3.atCenterOf(lamp));
    }

    /** The nearest lamp within reach that belongs to a camp, or null. There are others: in fights, in temples, in lodges. */
    static @Nullable BlockPos lamp(ServerLevel level, AbyssMap map, int floor, Vec3 from) {
        List<AbyssMap.Island> camps = Lands.near(map, floor, from, FOUND).stream().filter(i -> i.kind() == AbyssMap.Kind.CAMP).toList();
        if (camps.isEmpty()) return null;
        BlockPos middle = BlockPos.containing(from), best = null;
        double nearest = FOUND;
        for (BlockPos q : BlockPos.betweenClosed(middle.offset(-FOUND, -FOUND, -FOUND), middle.offset(FOUND, FOUND, FOUND))) {
            double d = Vec3.atCenterOf(q).distanceTo(from);
            if (d > nearest || !level.isLoaded(q) || !level.getBlockState(q).is(AbyssBlocks.VIGIL_LAMP.get()) || !belongs(q, camps)) continue;
            nearest = d;
            best = q.immutable();
        }
        return best;
    }

    private static boolean belongs(BlockPos lamp, List<AbyssMap.Island> camps) {
        double x = Slabs.virtualX(lamp.getX()) + 0.5, z = Slabs.virtualZ(lamp.getZ()) + 0.5;
        for (AbyssMap.Island i : camps) if (Math.hypot(i.x() - x, i.z() - z) <= AbyssMap.flat(i) && Math.abs(lamp.getY() - i.y()) <= LEVEL) return true;
        return false;
    }

    /** Where it stands, or null: as near the lamp as it may, and where nobody is looking just then if there is such a place, so that it was there all along. */
    static @Nullable BlockPos spot(ServerPlayer p, BlockPos lamp, Country who) {
        boolean caged = who == Country.GEVURAH;
        return Arrivals.spot(p.level(), lamp, caged ? OUTSIDE : LEAST, caged ? WITHIN : MOST, q -> {
            if (caged && Math.max(Math.abs(q.getX() - lamp.getX()), Math.abs(q.getZ() - lamp.getZ())) <= CAGE) return Arrivals.NEVER;
            return (Vec3.atBottomCenterOf(q).distanceTo(p.position()) < ROOM ? Arrivals.RATHER_NOT : 0) + (Views.sees(p.level(), Views.three(q)) ? Arrivals.RATHER_NOT / 2 : 0);
        });
    }
}
