package darktorch.garden.makeshift;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A knock is a push with a strength: a headbutt, a nudge from a hand, a thrown head landing, a fall. The makeshift that is hit answers by its
 * belly, moves as far as the ground lets it, and knocks whatever it hits with what is left.
 */
public final class Knocks {
    private Knocks() {}

    /** {@code along} is the way the push goes, flat. {@code by} is who began it, if anyone. Server only. */
    public static void knock(Makeshift hit, Vec3 along, float strength, @Nullable Entity by) {
        darktorch.garden.makeshift.play.Knocked.knock(hit, along, strength, by);
    }
}
