package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A glass belly's head rests turned to one side, and that is the way it bends a knock: off to that side, with all of it. A pat turns its head to the other. */
public final class GlassHead {
    private GlassHead() {}

    /** Ticks after a pat that its head goes over, once it has rung. */
    public static final int TURNS = 12;
    private static final String FLIPS = "head goes over";

    /** The way its head rests, on the ground: square to its left, or to its right. */
    static Vec3 side(Makeshift m) {
        return Vec3.directionFromRotation(0, m.yBodyRot + (FamiliesOneSent.right(m) ? 90 : -90));
    }

    public static void knocked(Makeshift m, float strength, @Nullable Makeshift hitter, @Nullable Entity by, FamiliesOneKnocks.Launch launch) {
        launch.go(m, side(m), strength, true, hitter, by);
    }

    static void patted(Makeshift m) {
        m.notes.put(FLIPS, m.level().getGameTime() + TURNS);
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(FLIPS) instanceof Long at) || m.level().getGameTime() < at) return;
        m.notes.remove(FLIPS);
        if (m.family(Makeshift.BELLY) == Family.GLASS) FamiliesOneSent.right(m, !FamiliesOneSent.right(m));
    }
}
