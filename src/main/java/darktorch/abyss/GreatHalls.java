package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** The great halls of Hod that have nothing in the middle of them but a lamp a long way up, for what's put there by somebody else. */
public final class GreatHalls {
    private GreatHalls() {}

    /** Where the middle of its floor is, to stand on, and the hall's own number. */
    public record Bare(Vec3 at, long hash) {}

    /** Those whose floor is near a place. Not the topmost, which is where whoever falls into Hod comes down, and not where it's burnt or sealed. */
    public static List<Bare> near(HodMap hod, Vec3 real, double within) {
        List<Bare> out = new ArrayList<>();
        Vec3 v = Slabs.virtual(real);
        int region = HodMap.CELL * HodMap.N, band = HodMap.storey((int) Math.floor(real.y));
        int rx = Math.floorDiv(HodMap.cell((long) Math.floor(v.x)), HodMap.N), rz = Math.floorDiv(HodMap.cell((long) Math.floor(v.z)), HodMap.N), reach = (int) Math.ceil(within / region);
        if (band < 0 || band >= HodMap.STOREYS) return out;
        for (int x = rx - reach; x <= rx + reach; x++) for (int z = rz - reach; z <= rz + reach; z++) for (int b = band / HodMap.BAND - 1; b <= band / HodMap.BAND + 1; b++) {
            HodMap.Room r = b < 1 ? null : hod.hall(x, z, b);
            if (r == null || r.bottom() - r.top() < 7) continue;
            HodMap.Section of = hod.section(x, r.bottom(), z);
            // One in three has a tower of shelves in the middle.
            if (of == HodMap.Section.BURNT || of == HodMap.Section.SEALED || HodHalls.hall(of, r) != null || HodMap.pick(r.hash(), 70, 3) == 1) continue;
            double[] m = HodLand.middle((long) x * HodMap.N, (long) z * HodMap.N, r);
            Vec3 at = new Vec3(Slabs.realX(AbyssMap.HOD, (long) Math.floor(m[0])) + 0.5, HodMap.floorY(r.bottom()) + 1, Slabs.realZ(AbyssMap.HOD, (long) Math.floor(m[1])) + 0.5);
            if (at.subtract(real).horizontalDistance() <= within && Math.abs(at.y - real.y) <= 40) out.add(new Bare(at, r.hash()));
        }
        return out;
    }
}
