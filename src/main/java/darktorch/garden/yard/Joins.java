package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** How each temperament joins in (The Yard, section 3). How she's built decides what she does once she has. */
final class Joins {
    private Joins() {}

    /** Ticks: a shy one watches for, a careful one lines herself up for, and before a kind one goes to the same friend again. */
    static final int WATCHES = 80, LINES_UP = 40, AGAIN = 200;
    private static final double KIND = 10;

    private static final Map<YardChild, Integer> PATTED = new WeakHashMap<>();

    /** What comes before a game that's there. A bold one has nothing to wait for. */
    static List<Step> first(YardChild c, ServerLevel level, Vec3 at) {
        List<Step> steps = new ArrayList<>();
        // Whatever's on her has to be seen to first.
        if (Costs.late(c) > 0) steps.add(Steps.doing(Acts.PAT, Costs.late(c), null));
        steps.addAll(manner(c, level, at));
        return steps;
    }

    private static List<Step> manner(YardChild c, ServerLevel level, Vec3 at) {
        return switch (c.temperament()) {
            case SHY -> {
                List<Step> s = new ArrayList<>();
                Vec3 behind = behind(c, level, at);
                if (behind != null) s.add(Steps.goTo(behind));
                s.add(Steps.doing(Acts.PEEK, WATCHES, at));
                yield s;
            }
            case CAREFUL -> List.of(Steps.doing(Acts.AIM, LINES_UP, at));
            case SILLY -> List.of(Moves.falls(at), Steps.doing(Acts.LAUGH, 16, at));
            default -> List.of();
        };
    }

    /** The far side of something two high, from there. */
    private static @org.jspecify.annotations.Nullable Vec3 behind(YardChild c, ServerLevel level, Vec3 at) {
        for (Things.Hide h : Things.round(level, c).hides().stream().sorted(Comparator.comparingDouble(h -> h.one().distanceToSqr(c.position()))).toList()) {
            Vec3 far = h.one().distanceToSqr(at) > h.other().distanceToSqr(at) ? h.one() : h.other();
            if (far.distanceTo(c.position()) < 8 && !Moves.taken(level, far, c) && Hops.route(level, c.position(), far, Moves.home(c), List.of()) != null) return far;
        }
        return null;
    }

    /** The bold ones before the others, and the shy ones last. */
    static int turn(YardChild c) {
        return switch (c.temperament()) {
            case BOLD -> 0;
            case SHY -> 3;
            case CAREFUL -> 2;
            default -> 1;
        };
    }

    /** Whoever has fallen over is patted by a kind one, if there's one with nothing better to do. */
    static void tick(ServerLevel level, List<YardChild> all) {
        // Not that near a serpent, thank you.
        for (YardChild c : all) if (c.temperament() == Temperament.SHY && c.free()) all.stream().filter(o -> o != c && o.cost(Part.Cost.SHY_OFF) > 0 && o.distanceTo(c) < o.cost(Part.Cost.SHY_OFF)).findFirst().ifPresent(o -> c.starts(List.of(Steps.doing(Acts.WOBBLE, 8, o.position()), new Plays.Runs(o, 2)), null));
        for (YardChild down : all) {
            if (down.act() != Acts.TUMBLE && down.act() != Acts.WOBBLE || PATTED.getOrDefault(down, -AGAIN) > down.tickCount - AGAIN) continue;
            all.stream().filter(k -> k != down && k.temperament() == Temperament.KIND && k.freed() && k.free() && !Caps.sits(k) && k.distanceTo(down) < KIND).min(Comparator.comparingDouble(k -> k.distanceToSqr(down))).ifPresent(k -> {
                PATTED.put(down, down.tickCount);
                k.starts(List.of(Moves.beside(x -> down.position(), 0.7, 1.8), Steps.doing(Acts.PAT, 30, down.position()), Steps.then(() -> {
                    k.did("pat");
                    if (!down.isRemoved() && down.free()) down.starts(List.of(Steps.doing(Acts.GLAD, YardChild.GLADDENS, k.position())), null);
                })), null);
            });
        }
    }
}
