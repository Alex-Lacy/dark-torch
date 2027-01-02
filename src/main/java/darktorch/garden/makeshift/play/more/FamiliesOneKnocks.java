package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The two things {@code Knocked} does that these bellies' answers are made of, handed to them as they answer, and who a knock finds. */
public final class FamiliesOneKnocks {
    private FamiliesOneKnocks() {}

    /** Sends one sliding. {@code off} is still touching it, and isn't hit. */
    public interface Launch {
        void go(Makeshift m, Vec3 way, float strength, boolean ice, @Nullable Makeshift off, @Nullable Entity by);
    }

    /** Knocks another. {@code hitter} is whoever did it, and {@code by} whoever began it all. */
    public interface Pass {
        void on(Makeshift hit, Vec3 way, float strength, @Nullable Makeshift hitter, @Nullable Entity by);
    }

    /** The nearest makeshift within so many blocks that way, with nothing solid between. */
    static @Nullable Makeshift ahead(Makeshift m, Vec3 way, double far) {
        Makeshift nearest = null;
        double least = far;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(far), o -> o != m && !o.isRemoved())) {
            Vec3 to = o.position().subtract(m.position());
            double on = to.x * way.x + to.z * way.z, off = Math.abs(to.x * way.z - to.z * way.x);
            if (on <= 0 || on > least || off > 0.6 || Math.abs(to.y) > 1.2 || !open(m, o)) continue;
            least = on;
            nearest = o;
        }
        return nearest;
    }

    private static boolean open(Makeshift m, Makeshift o) {
        Vec3 from = m.position().add(0, 0.5, 0), to = o.position().add(0, 0.5, 0);
        return m.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m)).getType() == HitResult.Type.MISS;
    }
}
