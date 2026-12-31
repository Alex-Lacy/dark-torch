package darktorch.garden.goat;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Which floor of the Abyss a place is on, and where its camps are. */
public final class Floors {
    private Floors() {}

    /** Not in the Abyss. */
    public static final int NONE = -1;
    /** Every floor with camps that have a Vigil Lamp. Da'at's camps have a lantern that may not be there, Malkuth's fire temples have a bowl of fire, and nobody stays in Keter. */
    public static final Set<Integer> CAMPED = Set.of(AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.HOD, AbyssMap.YESOD);

    /** A place that counts as a floor of the Abyss. The game test server has no other dimensions. */
    record StandIn(ServerLevel level, AABB box, int floor) {}

    static @Nullable StandIn standIn;

    /** The floor, as {@link AbyssMap} numbers them, or {@link #NONE}. */
    public static int at(ServerLevel level, Vec3 pos) {
        if (level.dimension() == Abyss.LEVEL) return Slabs.slabAt((long) Math.floor(pos.x), (long) Math.floor(pos.z));
        StandIn s = standIn;
        return s != null && s.level == level && s.box.contains(pos) ? s.floor : NONE;
    }

    /** The nearest Vigil Lamp within a distance, in land that's loaded, or null. A covered one is another block, and doesn't count. */
    static @Nullable BlockPos lamp(ServerLevel level, Vec3 from, int within) {
        BlockPos mid = BlockPos.containing(from), best = null;
        double near = within * within;
        var lamp = AbyssBlocks.VIGIL_LAMP.get();
        for (int cx = mid.getX() - within >> 4; cx <= mid.getX() + within >> 4; cx++)
            for (int cz = mid.getZ() - within >> 4; cz <= mid.getZ() + within >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (int cy = Math.max(level.getMinSectionY(), mid.getY() - within >> 4); cy <= Math.min(level.getMaxSectionY(), mid.getY() + within >> 4); cy++) {
                    LevelChunkSection s = chunk.getSection(level.getSectionIndexFromSectionY(cy));
                    // Asked of its palette first, so that almost no section is ever gone through.
                    if (s.hasOnlyAir() || !s.maybeHas(b -> b.is(lamp))) continue;
                    for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                        if (!s.getBlockState(x, y, z).is(lamp)) continue;
                        BlockPos at = new BlockPos(SectionPos.sectionToBlockCoord(cx, x), SectionPos.sectionToBlockCoord(cy, y), SectionPos.sectionToBlockCoord(cz, z));
                        double d = Vec3.atCenterOf(at).distanceToSqr(from);
                        if (d > near) continue;
                        near = d;
                        best = at;
                    }
                }
            }
        return best;
    }
}
