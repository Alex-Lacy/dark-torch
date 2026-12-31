package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Two players' children who meet, at a camp or in one of their yards, each show the other something. It's once for any two of them, and so a visitor has one trick to take home. */
final class Meets {
    private Meets() {}

    private static final double NEAR = 8;

    /** The visit on which each last took a trick home with her: it's one to a visit, however many she meets. */
    private static final java.util.Map<Life, Life.Spot> TOOK = new java.util.WeakHashMap<>();

    /** Asked now and then of whoever's visiting. */
    static void look(ServerLevel level, YardChild c, Life l) {
        if (!c.free()) return;
        Lives lives = Lives.of(level.getServer());
        for (YardChild o : Plays.about(level, c.position(), NEAR, c)) {
            Life other = lives.get(o.life());
            if (other == null || other.owner.equals(l.owner) || !o.free() || l.done.contains(name(other)) || Moves.near(level, c, o.position(), 0.9, 1.9) == null) continue;
            String gives = trick(level, l, other), gets = TOOK.get(l) == l.visit ? null : trick(level, other, l);
            if (gets != null) TOOK.put(l, l.visit);
            c.starts(show(level, c, o, gives, true), null);
            o.starts(show(level, o, c, gets, false), null);
            c.met(o);
            o.met(c);
            return;
        }
    }

    static String name(Life l) {
        return "with_" + l.id;
    }

    /** Something one knows that the other doesn't, or null. */
    static @Nullable String trick(ServerLevel level, Life from, Life to) {
        List<String> all = new ArrayList<>(from.tricks);
        all.removeIf(t -> to.tricks.contains(t) || Tricks.of(level.getServer()).knows(to.id, t));
        // The newest is what she's proudest of.
        return all.isEmpty() ? null : all.getLast();
    }

    private static List<Step> show(ServerLevel level, YardChild c, YardChild o, @Nullable String trick, boolean comes) {
        List<Step> all = new ArrayList<>();
        if (comes) all.add(Moves.beside(x -> o.position(), 0.9, 1.9));
        else all.add(Steps.doing(Acts.WAVE, 60, c.position().add(o.position().subtract(c.position()))));
        Vec3 at = o.position();
        all.add(Steps.doing(Acts.WAVE, 24, at));
        // One shows while the other watches, and then the other way about.
        List<Step> shows = List.of(Steps.doing(Acts.TEACH, 60, at), Steps.then(() -> {
            if (trick != null && !o.isRemoved()) Teach.learnt(level, c, o, trick);
        })), looks = List.of(Steps.doing(Acts.LOOK, 48, at), Steps.doing(Acts.CLAP, 12, at));
        all.addAll(comes ? shows : looks);
        all.addAll(comes ? looks : shows);
        all.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, at));
        return all;
    }
}
