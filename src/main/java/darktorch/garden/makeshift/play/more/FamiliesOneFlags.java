package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;

/**
 * What a knock has already been through, handed on at every pass, so that two who each make something new of a knock can't keep one going between
 * them. A makeshift has them on it for as long as the knock has hold of it, and gives them to whoever it knocks.
 */
public final class FamiliesOneFlags {
    private FamiliesOneFlags() {}

    /** An answer to a knock, given back by wrath; and one that ash has spread. */
    public static final int ANSWERED = 1, SPREAD = 2;

    /** Under these names {@code Knocked} keeps a knock on its way, and one about to go three ways. */
    static final String SLIDE = "slide", SPLIT = "split";
    private static final String FLAGS = "knock flags", KNOWN = "knocks known";
    /** Ticks they last on one who only stands there, long enough to be passed straight on. */
    private static final int LASTS = 2;
    /** How far a knock goes in the tick it is passed on, through somebody or by the blocks of a split one, and how nearly behind whoever it hits the last one is. */
    private static final double REACH = 4, STRAIGHT = 0.6;

    private record On(int flags, long at) {}

    private record Known(@Nullable Object slide, @Nullable Object split) {}

    /** What the knock that has hold of it, or has only just gone through it, has been through. */
    public static int on(Makeshift m) {
        return m.notes.get(FLAGS) instanceof On o ? o.flags : 0;
    }

    /** Adds to them. */
    public static void give(Makeshift m, int flags) {
        if (flags != 0) m.notes.put(FLAGS, new On(on(m) | flags, m.level().getGameTime()));
    }

    /** What the knock that is just hitting it has been through: on whoever ran into it, or else on whoever is behind it, that way. */
    static int of(Makeshift hit, @Nullable Makeshift hitter, Vec3 way) {
        if (hitter != null) return on(hitter);
        int all = 0;
        for (Makeshift o : hit.level().getEntitiesOfClass(Makeshift.class, hit.getBoundingBox().inflate(REACH), o -> o != hit && on(o) != 0)) {
            Vec3 from = hit.position().subtract(o.position()).multiply(1, 0, 1);
            if (from.lengthSqr() < 0.01 || from.normalize().dot(way) > STRAIGHT) all |= on(o);
        }
        return all;
    }

    private static boolean struck(Makeshift o) {
        if ((o.act() == PlayActs.KNOCKED || o.act() == PlayActs.KNOCKED_ON) && o.into(0) == 0) return true;
        Known known = o.notes.get(KNOWN) instanceof Known k ? k : new Known(null, null);
        Object slide = o.notes.get(SLIDE), split = o.notes.get(SPLIT);
        return slide != null && slide != known.slide || split != null && split != known.split;
    }

    /** Just after what it was knocked into: whoever has been struck in this same tick was struck by it. */
    static void tick(Makeshift m) {
        m.notes.put(KNOWN, new Known(m.notes.get(SLIDE), m.notes.get(SPLIT)));
        if (!(m.notes.get(FLAGS) instanceof On on)) return;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(REACH), o -> o != m && struck(o))) give(o, on.flags);
        boolean goes = Knocked.sliding(m) || m.notes.containsKey(SPLIT) || FamiliesOneFlights.flies(m) || SlimeCatch.stuck(m);
        if (!goes && m.level().getGameTime() - on.at > LASTS) m.notes.remove(FLAGS);
    }
}
