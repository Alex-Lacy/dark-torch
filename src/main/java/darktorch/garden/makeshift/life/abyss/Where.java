package darktorch.garden.makeshift.life.abyss;

import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.life.Bodies;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Where each of a player's makeshifts is. */
public final class Where {
    private Where() {}

    /** One of them: no place at all while it is in their pack. The floor is an {@code AbyssMap} number, or -1 anywhere but the Abyss. */
    public record Place(UUID record, ResourceKey<Level> dimension, @Nullable Vec3 at, int floor) {}

    /** Theirs, and the wild ones that have woken to them. */
    public static List<Place> where(ServerPlayer p) {
        List<Place> all = new ArrayList<>();
        UUID me = p.getUUID();
        ResourceKey<Level> here = p.level().dimension();
        for (Record r : Records.book(p.level().getServer()).everybody()) {
            if (!me.equals(r.owner) && !(r.owner == null && r.woken && me.equals(r.meant))) continue;
            Makeshift m = Bodies.body(r.id);
            if (r.state == Record.POCKETED) all.add(new Place(r.id, here, null, floor(here, p.getX(), p.getZ())));
            else if (m != null) all.add(new Place(r.id, m.level().dimension(), m.position(), floor(m.level().dimension(), m.getX(), m.getZ())));
            else if (r.home != null) all.add(new Place(r.id, r.home.dimension(), Vec3.atBottomCenterOf(r.home.pos()), floor(r.home.dimension(), r.home.pos().getX(), r.home.pos().getZ())));
        }
        return all;
    }

    /** The floors lie side by side in the one dimension, each far from the next. */
    public static int floor(ResourceKey<Level> dimension, double x, double z) {
        return dimension == Abyss.LEVEL ? Slabs.slabAt(Mth.lfloor(x), Mth.lfloor(z)) : -1;
    }
}
