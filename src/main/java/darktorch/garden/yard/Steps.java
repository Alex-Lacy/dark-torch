package darktorch.garden.yard;

import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The steps most things are made of. */
public final class Steps {
    private Steps() {}

    /** One hop to a place within reach of the last (see {@link Hops}). It's tried for room, and refused if there isn't any. */
    public static Step hopTo(Vec3 to) {
        return new YardChild.Hop(to);
    }

    /** All the way to a place, by as many hops as it takes, worked out when its turn comes. Refused if there's no way. */
    public static Step goTo(Vec3 to) {
        return (child, level) -> child.goes(level, to) ? Step.How.DONE : Step.How.REFUSED;
    }

    /** A movement from {@link Acts}, for so many ticks, turned to something if it's given. She may be kept at it as long as is liked. */
    public static Step doing(int act, int ticks, @Nullable Vec3 facing) {
        return new YardChild.Doing(act, ticks, facing);
    }

    /** Something that happens at once. */
    public static Step then(Runnable what) {
        return (child, level) -> {
            what.run();
            return Step.How.DONE;
        };
    }

    /** A movement until something is so, or until she has waited long enough, which is refused. */
    public static Step until(int act, BooleanSupplier so, int most) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild child, ServerLevel level) {
                if (so.getAsBoolean()) return How.DONE;
                if (t == 0) child.does(act);
                return ++t > most ? How.REFUSED : How.GOING;
            }

            @Override
            public boolean waits() {
                return true;
            }
        };
    }
}
