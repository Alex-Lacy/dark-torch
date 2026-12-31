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
    /** When each last showed somebody something at the first time of asking. */
    private static final java.util.Map<YardChild, Long> SHOWED = new java.util.WeakHashMap<>();

    /** She has done it, there, or somebody who isn't a child has. Everyone who saw has seen it once more. */
    static void seen(ServerLevel level, @org.jspecify.annotations.Nullable YardChild by, String trick, Vec3 at, int act) {
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, AABB.ofSize(at, 2 * WATCHING, 12, 2 * WATCHING), c -> c != by && c.isAlive() && c.awake() && !Tricks.passing(c))) watched(level, by, c, trick, at, act, List.of());
    }

    /** One of them has, if she could see it. after: what she does if there's nothing to try. True if she's off trying it. */
    static boolean watched(ServerLevel level, @org.jspecify.annotations.Nullable YardChild by, YardChild c, String trick, Vec3 at, int act, List<Step> after) {
        if (level.clip(new ClipContext(c.getEyePosition(), at.add(0, 0.6, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, c)).getType() != HitResult.Type.MISS) return false;
        // Once is enough from one who minds the rest: for whoever's first to see it, or for them all.
        boolean quick = by != null && by.has(Raising.Tally.COMPANY) && !c.knows(trick) && c.freed() && c.free() && (by.further(Raising.Tally.COMPANY) || !Long.valueOf(level.getGameTime()).equals(SHOWED.put(by, level.getGameTime())));
        if (quick) for (int i = 1; i < Tricks.WATCHES; i++) Tricks.of(level.getServer()).watches(Tricks.id(c), trick);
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
