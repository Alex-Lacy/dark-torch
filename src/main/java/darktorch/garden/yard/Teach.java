package darktorch.garden.yard;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Children teach each other by being watched (The Yard, section 10): whoever has seen a trick done three times tries it, falls over, and knows it. It never changes how she's built. */
final class Teach {
    private Teach() {}

    static final double WATCHING = 12;

    /** She has done it, there, or somebody who isn't a child has. Everyone who saw has seen it once more. */
    static void seen(ServerLevel level, @org.jspecify.annotations.Nullable YardChild by, String trick, Vec3 at, int act) {
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, AABB.ofSize(at, 2 * WATCHING, 12, 2 * WATCHING), c -> c != by && c.isAlive() && c.awake() && !Tricks.passing(c))) watched(level, by, c, trick, at, act, List.of());
    }

    /** One of them has, if she could see it. after: what she does if there's nothing to try. True if she's off trying it. */
    static boolean watched(ServerLevel level, @org.jspecify.annotations.Nullable YardChild by, YardChild c, String trick, Vec3 at, int act, List<Step> after) {
        if (level.clip(new ClipContext(c.getEyePosition(), at.add(0, 0.6, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, c)).getType() != HitResult.Type.MISS) return false;
        boolean tries = !c.knows(trick) && Tricks.of(level.getServer()).watches(Tricks.id(c), trick);
        if (!c.freed() || !c.free()) return false;
        if (tries) c.starts(List.of(Steps.doing(act, 24, at), Moves.falls(null), Steps.then(() -> learnt(level, by, c, trick)), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)), null);
        else if (!after.isEmpty()) c.starts(after, null);
        return tries;
    }

    /** She has it from another child, if by is one: it's something each of them has done for the other. */
    static void learnt(ServerLevel level, @org.jspecify.annotations.Nullable YardChild by, YardChild c, String trick) {
        Tricks.learnt(level, c, trick);
        if (by == null) return;
        c.taughtBy();
        by.taught(trick);
    }
}
