package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * The old goat, that walks up to a fold once there's a grown goat in it and leads a route of its own until somebody has followed all of it by
 * jumping. It has a record like any other, one to an owner, with no post while it's gone and the length of the last route it led in its
 * {@link GoatRecord#best}. It has {@link GoatRecord#went} if it was beaten, and then {@link GoatRecord#best} is
 * what its owner's goats have to pass before it comes again.
 */
final class OldGoat {
    private OldGoat() {}

    /** Perches in its first route; how many more each time it comes back; routes it thinks of before it gives a fold up; and ticks before it looks at that fold again. */
    static final int FIRST = 6, MORE = 2, THINKS = 24, AGAIN = 200;

    static @Nullable GoatRecord of(Fold fold, UUID owner) {
        return fold.goats().stream().filter(g -> g.old && g.owner.equals(owner)).findFirst().orElse(null);
    }

    static @Nullable Kid body(ServerPlayer p) {
        if (Elders.body(p) instanceof Kid kid) return kid;
        Fold fold = Fold.of(p.level().getServer());
        return of(fold, p.getUUID()) instanceof GoatRecord g && g.post != null ? Lick.body(fold, g.id) : null;
    }

    /** Somebody's by their post. It comes if it has a reason to and there's enough here to hop on. */
    static void pass(Fold fold, ServerPlayer p, GlobalPos post) {
        if (p.level().getGameTime() % AGAIN >= Views.EVERY || !p.position().closerThan(net.minecraft.world.phys.Vec3.atCenterOf(post.pos()), Idle.FOLD)) return;
        List<GoatRecord> own = fold.of(p.getUUID());
        GoatRecord g = of(fold, p.getUUID());
        if (g == null ? own.stream().anyMatch(o -> o.grew) : g.post == null && again(g, best(own))) comes(fold, p, post);
    }

    /** Whether one that has gone comes back: if it was never beaten, or they've done more since than they had then. */
    static boolean again(GoatRecord g, int best) {
        return !g.went || best > g.best;
    }

    private static int best(List<GoatRecord> own) {
        return own.stream().mapToInt(o -> o.best).max().orElse(0);
    }

    /** How long a route it leads next. */
    static int length(@Nullable GoatRecord last, int best) {
        return Math.min(Follow.LONGEST, Math.max(best + 1, last == null ? FIRST : Math.max(FIRST, last.best + (last.went ? MORE : 0))));
    }

    /** False if there aren't perches enough. */
    static boolean comes(Fold fold, ServerPlayer p, GlobalPos post) {
        GoatRecord g = of(fold, p.getUUID());
        if (g != null && (g.post != null || fold.views.body(g.id) != null)) return false;
        List<BlockPos> route = route(p.level(), post.pos(), length(g, best(fold.of(p.getUUID()))));
        if (route == null) return false;
        if (g == null) {
            g = Fold.blank(p);
            g.name = "Old Goat";
            g.old = true;
        }
        g.post = post;
        g.route.clear();
        g.route.addAll(route);
        g.best = route.size();
        g.went = false;
        fold.add(g);
        fold.views.enters(g, p);
        return true;
    }

    /** So many different perches, each a jump from the last, with as many kinds of hop among them as it can find. */
    static @Nullable List<BlockPos> route(ServerLevel level, BlockPos middle, int length) {
        return route(level, middle, length, level.getRandom());
    }

    static @Nullable List<BlockPos> route(ServerLevel level, BlockPos middle, int length, RandomSource random) {
        List<BlockPos> starts = new ArrayList<>(), most = null;
        for (BlockPos q : BlockPos.betweenClosed(middle.offset(-9, -2, -9), middle.offset(9, 4, 9)))
            if (Perches.within(q, middle, Follow.FOLD) && Perches.perch(level, q, null) && Perches.raised(level, q)) starts.add(q.immutable());
        if (starts.isEmpty()) return null;
        int kinds = -1;
        for (int k = 0; k < THINKS; k++) {
            List<BlockPos> way = new ArrayList<>(List.of(starts.get(random.nextInt(starts.size()))));
            Set<HopKind> has = EnumSet.noneOf(HopKind.class);
            while (way.size() < length) {
                BlockPos from = way.getLast(), before = way.size() < 2 ? null : HopKind.way(way.get(way.size() - 2), from);
                BlockPos to = null;
                for (BlockPos q : Perches.next(level, from, before, middle, Follow.FOLD, 3, way, Set.of(), null, random)) {
                    // Only what somebody has to jump up onto, or the grass would do.
                    if (!Perches.raised(level, q)) continue;
                    if (to == null) to = q;
                    HopKind kind = HopKind.of(from, q, before);
                    if (kind == HopKind.PLAIN || has.contains(kind)) continue;
                    to = q;
                    break;
                }
                if (to == null) break;
                has.add(HopKind.of(from, to, before));
                way.add(to);
            }
            has.remove(HopKind.PLAIN);
            if (way.size() < length || has.size() <= kinds) continue;
            most = way;
            kinds = has.size();
            if (kinds == HopKind.values().length - 1) break;
        }
        return most;
    }

    /** Whether it would lead somebody. If anything in its route has been moved or broken it finds another as long, so that nobody beats it by digging. */
    static boolean leads(ServerPlayer p, Kid kid) {
        if (kid.goat() instanceof GoatRecord b && b.fixed()) return kid.level() == p.level() && Lick.body(Fold.of(p.level().getServer()), b.id) == kid && led(kid).size() > 1;
        if (body(p) != kid) return false;
        GoatRecord g = kid.goat();
        ServerLevel level = p.level();
        if (g.route.stream().allMatch(q -> Perches.stands(level, q))) return true;
        Fold fold = Fold.of(level.getServer());
        BlockPos middle = fold.views.anchor(kid);
        if (middle != null && route(level, middle, g.best) instanceof List<BlockPos> other) {
            g.route.clear();
            g.route.addAll(other);
            fold.setDirty();
        }
        return true;
    }

    /** The perches one leads over now. With the bell on, its route is what it was that day for good: where its blocks have gone, or it's in another place, its shape's laid out again there. */
    static List<BlockPos> led(Kid kid) {
        GoatRecord g = kid.goat();
        ServerLevel level = (ServerLevel) kid.level();
        if (!g.fixed() || g.home() && g.route.stream().allMatch(q -> !level.isPositionEntityTicking(q) || Perches.stands(level, q))) return List.copyOf(g.route);
        BlockPos anchor = Fold.of(level.getServer()).views.anchor(kid);
        // The same every time, on the same blocks.
        return again(level, g.route, anchor == null ? kid.standing() : anchor, RandomSource.create(g.id.getLeastSignificantBits()));
    }

    /** A route of the same kinds of hop in the same order, as near as there are blocks for. Empty if there's nothing to hop on. */
    private static List<BlockPos> again(ServerLevel level, List<BlockPos> shape, BlockPos middle, RandomSource random) {
        List<BlockPos> starts = new ArrayList<>(), most = List.of();
        for (BlockPos q : BlockPos.betweenClosed(middle.offset(-9, -2, -9), middle.offset(9, 4, 9)))
            if (Perches.within(q, middle, Follow.FOLD) && Perches.perch(level, q, null) && Perches.raised(level, q)) starts.add(q.immutable());
        int best = -1;
        for (int n = 0; n < THINKS && !starts.isEmpty(); n++) {
            List<BlockPos> way = new ArrayList<>(List.of(starts.get(random.nextInt(starts.size()))));
            int like = 0;
            for (int k = 1; k < shape.size(); k++) {
                HopKind kind = HopKind.of(shape.get(k - 1), shape.get(k), k < 2 ? null : HopKind.way(shape.get(k - 2), shape.get(k - 1)));
                BlockPos from = way.getLast(), before = way.size() < 2 ? null : HopKind.way(way.get(way.size() - 2), from);
                List<BlockPos> could = Perches.next(level, from, before, middle, Follow.FOLD, Perches.MOST, way, Set.of(), null, random).stream().filter(q -> Perches.raised(level, q)).toList();
                if (could.isEmpty()) break;
                BlockPos to = could.stream().filter(q -> HopKind.of(from, q, before) == kind).findFirst().orElse(null);
                if (to != null) like++;
                way.add(to != null ? to : could.getFirst());
            }
            if (way.size() * 2 + like <= best) continue;
            best = way.size() * 2 + like;
            most = way;
        }
        return List.copyOf(most);
    }

    /** All of it, and never a foot on the ground. It shows what it can do, whichever of their goats are here copy that, and it bows out. */
    static void beaten(Fold fold, GoatRecord g, Kid kid, ServerPlayer p) {
        Flourish f = Flourish.of(g.floor);
        fold.learns(p.getUUID(), f);
        for (Kid k : Lick.bodies(p)) if (k.level() == kid.level() && k.distanceTo(kid) < 24) k.idle.copies(f, kid);
        if (Elders.is(g)) {
            fold.views.beaten(p, g.floor);
            fold.views.bounds(g);
            kid.flourishes(f);
            kid.play(Kid.Act.LEAVE);
            return;
        }
        g.post = null;
        g.went = true;
        // It comes back when they've outdone themselves, not at once because they already had.
        g.best = Math.max(g.best, best(fold.of(g.owner)));
        fold.setDirty();
        fold.views.bounds(g);
        kid.flourishes(f);
        kid.play(Kid.Act.LEAVE);
    }

    /** The post has gone, and there's nothing here for it. The same route is still to be beaten. */
    static void undone(Fold fold, UUID owner) {
        GoatRecord g = of(fold, owner);
        if (g == null || g.post == null) return;
        g.post = null;
        fold.views.bounds(g);
        fold.setDirty();
    }
}
