package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** The prints that feet of ash leave: soot grey, a pair for each step, gone in ten seconds. They are only to be seen, and to be stepped along. */
public final class AshPrints {
    private AshPrints() {}

    public static final int LASTS = 200;
    /** Ticks between one drawing of them and the next, and how far each foot is to its side. */
    private static final int DRAWN = 5;
    private static final double APART = 0.11;
    private static final DustParticleOptions SOOT = new DustParticleOptions(0x57565a, 0.7f);
    private static final String TRAIL = "ash prints";

    /** Where it stepped, facing which way, when, and how many it had left before this. */
    record Print(Vec3 at, float yaw, long when, int number) {}

    @SuppressWarnings("unchecked")
    private static List<Print> trail(Makeshift m) {
        return (List<Print>) m.notes.computeIfAbsent(TRAIL, k -> new ArrayList<Print>());
    }

    /** Those it has left that can still be seen, oldest first. */
    static List<Print> left(Makeshift m) {
        return m.notes.containsKey(TRAIL) ? List.copyOf(trail(m)) : List.of();
    }

    static void leave(Makeshift m, Vec3 at, float yaw) {
        List<Print> all = trail(m);
        all.add(new Print(at, yaw, m.level().getGameTime(), all.isEmpty() ? 0 : all.getLast().number + 1));
    }

    /** One here and now, with a puff off its feet. */
    public static void leave(Makeshift m) {
        leave(m, m.position(), m.yBodyRot);
        if (m.block(Makeshift.FEET) != null)
            ((ServerLevel) m.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.FEET)), m.getX(), m.getY() + 0.15, m.getZ(), 6, 0.15, 0.05, 0.15, 0.03);
    }

    static void tick(Makeshift m) {
        if (!m.notes.containsKey(TRAIL)) return;
        List<Print> all = trail(m);
        long now = m.level().getGameTime();
        all.removeIf(p -> now - p.when >= LASTS);
        if (all.isEmpty()) m.notes.remove(TRAIL);
        for (Print p : all) if ((now - p.when) % DRAWN == 0) {
            Vec3 left = Vec3.directionFromRotation(0, p.yaw - 90).scale(APART);
            // A little smaller toward the end would say it better, but a mote of dust has only the one size.
            for (int k = -1; k <= 1; k += 2) ((ServerLevel) m.level()).sendParticles(SOOT, p.at.x + left.x * k, p.at.y + 0.03, p.at.z + left.z * k, 1, 0.01, 0, 0.01, 0);
        }
    }
}
