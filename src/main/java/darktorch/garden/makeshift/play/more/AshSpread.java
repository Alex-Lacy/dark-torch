package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Clasps;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A belly of ash spreads a knock thin: it stays where it is, and everyone near it gets a little, outward. A knock that has been spread once only raises a puff. */
public final class AshSpread {
    private AshSpread() {}

    private static final double WIDE = 2;
    private static final float SHARE = 0.25f, LEAST = 1;

    public static void knocked(Makeshift m, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by, FamiliesOneKnocks.Pass pass) {
        int flags = FamiliesOneFlags.of(m, hitter, way);
        puff(m, 18, 0.12);
        if ((flags & FamiliesOneFlags.SPREAD) != 0) return;
        flags |= FamiliesOneFlags.SPREAD;
        FamiliesOneFlags.give(m, flags);
        List<Makeshift> near = m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(WIDE), o -> o != m && o.distanceTo(m) <= WIDE && !o.isRemoved());
        for (Makeshift o : near) {
            Vec3 out = o.position().subtract(m.position()).multiply(1, 0, 1);
            if (o != hitter) Clasps.touched(m, o);
            FamiliesOneFlags.give(o, flags);
            pass.on(o, out.lengthSqr() < 1.0e-4 ? way : out.normalize(), Math.max(LEAST, strength * SHARE), m, by);
        }
        // Some would throw it straight back, and there is nothing standing there to be thrown.
        m.notes.remove(FamiliesOneFlags.SLIDE);
    }

    /** Flakes of its own ash. */
    static void puff(Makeshift m, int many, double fast) {
        if (m.block(Makeshift.BELLY) != null)
            ((ServerLevel) m.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, m.block(Makeshift.BELLY)), m.getX(), m.getY() + 0.5, m.getZ(), many, 0.2, 0.25, 0.2, fast);
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.WHITE_ASH, m.getX(), m.getY() + 0.7, m.getZ(), many, 0.35, 0.3, 0.35, 0);
    }
}
