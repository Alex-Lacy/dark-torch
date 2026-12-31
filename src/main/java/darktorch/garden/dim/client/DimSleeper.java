package darktorch.garden.dim.client;

import darktorch.garden.dim.Dim;
import darktorch.garden.dim.Kind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Who lies in the one long sleeper (the Dark Room spec, section 9), worked out from the Dims every client already has. The server only tells each
 * its place in the heap; whoever is the head draws the whole, and the rest melt into it a moment after they lie down.
 */
final class DimSleeper {
    private DimSleeper() {}

    /** The longest a window is, in cells. */
    private static final int LONGEST = 16;
    /** How long after it lies down one is gone into the sleeper. */
    private static final float MELTS = 9;

    /** One Dim of it: how many cells along it lies from the head, in which layer, how long it has, how far that has come from 0 to 1, and its lights. */
    record Length(float along, int layer, float into, float come, Kind kind, int stage, int belly, int tuft, float bright) {}

    static boolean head(Dim d) {
        return lies(d) && (d.actArg() & DimPose.ITS_HEAD) != 0;
    }

    private static boolean lies(Dim d) {
        return d.act() == Dim.HEAP && (d.actArg() & DimPose.LONG_ONE) != 0;
    }

    private static List<Dim> near(Dim d) {
        return d.level().getEntitiesOfClass(Dim.class, new AABB(DimRenderer.cell(d)).inflate(LONGEST, 0, LONGEST), o -> lies(o) && o.front() == d.front() && DimRenderer.cell(o).getY() == DimRenderer.cell(d).getY());
    }

    private static float into(Dim d, float partial) {
        return Math.max(0, d.now() - d.actTick() + partial);
    }

    /** Everyone in the sleeper this Dim is the head of, or nobody. */
    static List<Length> lengths(Dim e, float partial) {
        if (!head(e)) return List.of();
        Vec3 right = Vec3.atLowerCornerOf(e.front().getCounterClockWise().getUnitVec3i());
        List<Length> out = new ArrayList<>();
        for (Dim d : near(e)) {
            BlockPos far = DimRenderer.cell(d).subtract(DimRenderer.cell(e));
            float into = into(d, partial), k = Mth.clamp((into - 2) / 9, 0, 1);
            out.add(new Length((float) (far.getX() * right.x + far.getZ() * right.z) + ((d.actArg() & DimPose.HALF) != 0 ? 0.5f : 0), d.actArg() & 3, into, k * k * (3 - 2 * k), d.kind(), d.stage(), d.belly(), d.tuft(), d.bright()));
        }
        return out;
    }

    /** Whether one is in the sleeper already, so that its head draws it. */
    static boolean taken(Dim d, float partial) {
        if (!lies(d) || into(d, partial) < MELTS) return false;
        for (Dim o : near(d)) if (head(o)) return true;
        return false;
    }
}
