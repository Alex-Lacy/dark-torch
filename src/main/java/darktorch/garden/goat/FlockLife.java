package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What two goats or more get up to in one fold: king of the hill, naps in a pile, chewing the fence, and crowding round an owner who has come home by dying. */
final class FlockLife {
    private FlockLife() {}

    enum Kind { HILL, NAP, CHEW, PILE }

    /** Ticks between one thing and the next: at least this, and up to as much again. Then how soon they look again if they can't just now. */
    private static final int BETWEEN = 600, AGAIN = 100;
    /** Blocks: how far off an owner has to be for a nap, and how near they come before it's over. */
    private static final int AWAY = 8, WAKES = 4;
    /** Ticks: how long an owner has to have stood still for a nap with them there, how long a nap is at most, and a game of king of the hill. */
    private static final int STILL = 600, NAPS = 1200, GAME = 700;
    /** Ticks into a butt that it lands. */
    private static final int BUTTS = 7;
    /** The same for one that hops up at whoever it is. */
    private static final int BARGES = 6;
    /** Ticks after somebody has come back that the goats set off, and by when they've given up if there's nowhere to stand yet. */
    private static final int SETS_OFF = 10, GIVES_UP = 400;

    /** One owner's goats at one post. */
    private record Flock(UUID owner, GlobalPos post) {
        UUID id() {
            return new UUID(owner.getMostSignificantBits(), owner.getLeastSignificantBits() ^ post.pos().asLong());
        }
    }

    private record Stood(Vec3 at, int since) {}

    /** When somebody came back, the goats that have got to them since, and where those that are on their way are going. */
    private record Back(int when, Set<UUID> came, Map<UUID, BlockPos> comes) {
        Back(int when) {
            this(when, new HashSet<>(), new HashMap<>());
        }
    }

    private static final Map<Flock, Integer> DUE = new HashMap<>(), TIMES = new HashMap<>();
    private static final Map<UUID, Stood> STOOD = new HashMap<>();
    /** Those who've just come back from the dead. */
    private static final Map<UUID, Back> BACK = new HashMap<>();

    static void clear() {
        DUE.clear();
        TIMES.clear();
        STOOD.clear();
        BACK.clear();
    }

    static void left(UUID who) {
        STOOD.remove(who);
        BACK.remove(who);
    }

    static void respawned(ServerPlayer p) {
        BACK.put(p.getUUID(), new Back(p.level().getServer().getTickCount()));
    }

    // ---- When ----

    /** Every second. */
    static void pass(MinecraftServer server) {
        int now = server.getTickCount();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Stood s = STOOD.get(p.getUUID());
            if (s == null || s.at.distanceToSqr(p.position()) > 0.01) STOOD.put(p.getUUID(), new Stood(p.position(), now));
        }
        BACK.entrySet().removeIf(e -> {
            int since = now - e.getValue().when;
            if (since < SETS_OFF) return false;
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            // One that was in the middle of a hop sets off a little later.
            if (p != null && p.onGround()) piles(p, e.getValue());
            return p == null || since > GIVES_UP;
        });
        Map<Flock, List<Kid>> all = flocks(Fold.of(server));
        DUE.keySet().retainAll(all.keySet());
        all.forEach((flock, kids) -> {
            int due = DUE.computeIfAbsent(flock, k -> now + between(k));
            if (kids.size() < 2 || now < due) return;
            // A little of everything, and with nobody to see to them they sleep as often as not.
            int n = TIMES.getOrDefault(flock, 0), pick = GoatHabits.own(flock.id(), -1 - n, 4);
            Kind first = pick < 2 && sleepy(kids) ? Kind.NAP : pick % 2 == 0 ? Kind.HILL : Kind.CHEW;
            List<Kid> free = new ArrayList<>(kids.stream().filter(GoatHabits::bored).toList());
            if (begins(first, free) || first != Kind.HILL && begins(Kind.HILL, free) || first != Kind.CHEW && begins(Kind.CHEW, free)) {
                TIMES.merge(flock, 1, Integer::sum);
                DUE.put(flock, now + between(flock));
            } else DUE.put(flock, now + AGAIN);
        });
    }

    private static int between(Flock flock) {
        return BETWEEN + GoatHabits.own(flock.id(), TIMES.getOrDefault(flock, 0), BETWEEN);
    }

    private static Map<Flock, List<Kid>> flocks(Fold fold) {
        Map<Flock, List<Kid>> out = new HashMap<>();
        for (GoatRecord g : fold.goats()) if (GoatHabits.home(fold, g) instanceof Kid kid) out.computeIfAbsent(new Flock(g.owner, g.post), k -> new ArrayList<>()).add(kid);
        return out;
    }

    /** Its owner's nowhere near, or hasn't stirred for a long while. */
    private static boolean sleepy(List<Kid> kids) {
        return kids.stream().allMatch(k -> !(GoatHabits.near(k, AWAY) instanceof ServerPlayer p) || still(p) >= STILL);
    }

    private static int still(ServerPlayer p) {
        Stood s = STOOD.get(p.getUUID());
        return s == null || s.at.distanceToSqr(p.position()) > 0.01 ? 0 : p.level().getServer().getTickCount() - s.since;
    }

    /** For the camera: at once, with this player's own goats. */
    static boolean now(ServerPlayer p, Kind kind) {
        if (kind == Kind.PILE) return piles(p, new Back(0));
        Fold fold = Fold.of(p.level().getServer());
        List<Kid> all = new ArrayList<>();
        for (GoatRecord g : fold.of(p.getUUID())) if (GoatHabits.home(fold, g) instanceof Kid kid && kid.level() == p.level()) all.add(kid);
        for (Kid k : all) if (k.heldBy() instanceof GoatHabits.Routine r) r.ends();
        all.removeIf(k -> !GoatHabits.free(k));
        return begins(kind, all);
    }

    private static boolean begins(Kind kind, List<Kid> free) {
        return switch (kind) {
            case HILL -> free.size() > 1 && hill(free);
            case NAP -> free.size() > 1 && naps(free);
            case CHEW -> !free.isEmpty() && chews(free);
            case PILE -> false;
        };
    }

    // ---- What ----

    /** One goes up to the top, another butts it off, and it hops down laughing. */
    private static boolean hill(List<Kid> free) {
        int first = free.getFirst().getRandom().nextInt(free.size());
        Kid king = free.get(first), other = free.get((first + 1) % free.size());
        ServerLevel level = (ServerLevel) king.level();
        BlockPos top = GoatHabits.seek(king, Idle.FOLD, p -> Perches.raised(level, p) && !foot(level, p, other).isEmpty(), p -> -p.getY() * 10 + Math.sqrt(p.distSqr(king.standing())));
        if (top == null) return false;
        BlockPos by = foot(level, top, other).stream().filter(p -> Perches.path(other, p) != null).findFirst().orElse(null);
        if (by == null) return false;
        GoatHabits.Routine r = GoatHabits.Routine.takes("hill", List.of(king, other), GAME);
        r.goes(king, top).plays(king, Kid.Act.PROUD).goes(other, by).then(() -> {
            king.face(other);
            other.face(king);
        }).rests(8).then(() -> {
            // From a step below its head would only meet the block, so it barges in on top, and butts after whoever was there.
            boolean below = by.getY() < top.getY() && Habits.lead(king.goat()) != Mark.GEVURAH && other.hop(top, 0, Hop.UP);
            other.play(Kid.Act.BUTT);
            r.in(below ? BARGES : BUTTS, () -> {
                // Nobody butts that one off anything. It's the other that goes down again.
                if (Habits.lead(king.goat()) == Mark.GEVURAH) return;
                Vec3 off = king.position().subtract(other.position()).multiply(1, 0, 1).normalize();
                // A hop like any other, the way it was sent.
                if (!GoatHabits.hops(king, Hop.PLAIN, p -> p.getY() < top.getY() && !p.equals(by), p -> {
                    Vec3 way = Vec3.atBottomCenterOf(p).subtract(king.position()).multiply(1, 0, 1);
                    return Math.abs(way.length() - 2) - way.normalize().dot(off) * 2;
                })) r.ends();
            });
        });
        if (Habits.lead(king.goat()) == Mark.GEVURAH) {
            r.then(() -> GoatHabits.hops(other, Hop.PLAIN, p -> p.getY() < top.getY() && !p.equals(by), p -> Math.abs(Vec3.atBottomCenterOf(p).subtract(other.position()).horizontalDistance() - 2) - Math.sqrt(p.distSqr(top)))).then(() -> {
                other.face(king);
                other.play(Kid.Act.LAUGH);
                king.play(Kid.Act.PROUD);
            });
            return true;
        }
        r.goes(other, top).then(() -> {
            king.face(other);
            king.play(Kid.Act.LAUGH);
            other.play(Kid.Act.PROUD);
        });
        return true;
    }

    /** Where another goat could stand to butt whoever's on top, the nearest to it first. */
    private static List<BlockPos> foot(ServerLevel level, BlockPos top, Kid other) {
        List<BlockPos> out = new ArrayList<>();
        for (Direction d : Direction.Plane.HORIZONTAL) for (int down = 0; down <= 1; down++) {
            BlockPos p = top.relative(d).below(down);
            if (Perches.stands(level, p)) out.add(p);
        }
        // On a level with it if there is such a place.
        out.sort(Comparator.comparingDouble(p -> p.distSqr(other.standing()) + (p.getY() < top.getY() ? 1000 : 0)));
        return out;
    }

    /** All of them against one that lies down in the middle, until their owner comes. */
    private static boolean naps(List<Kid> free) {
        List<Kid> kids = List.copyOf(free.subList(0, Math.min(5, free.size())));
        Kid middle = kids.getFirst();
        ServerLevel level = (ServerLevel) middle.level();
        BlockPos at = GoatHabits.seek(middle, Idle.FOLD, p -> round(level, p).size() >= kids.size() - 1, p -> p.distSqr(middle.standing()));
        if (at == null) return false;
        List<BlockPos> to = new ArrayList<>(List.of(at));
        to.addAll(round(level, at).subList(0, kids.size() - 1));
        GoatHabits.Routine r = GoatHabits.Routine.takes("nap", kids, NAPS + GAME);
        r.goes(kids, to).then(() -> {
            for (Kid k : kids) k.face(k == middle ? kids.get(1) : middle);
        }).rests(5).then(() -> {
            for (Kid k : kids) k.play(Kid.Act.NAP);
        }).rests(10).then(new Runnable() {
            /** Somebody who was there already has to stir before it wakes them. */
            boolean there = GoatHabits.near(middle, WAKES) != null;
            int slept;

            @Override
            public void run() {
                ServerPlayer p = GoatHabits.near(middle, WAKES);
                if (p != null && (!there || still(p) < 20)) {
                    for (Kid k : kids) {
                        k.face(p);
                        k.play(Kid.Act.GREET);
                    }
                    return;
                }
                there = p != null;
                if ((slept += 10) < NAPS) r.rests(10).then(this);
            }
        });
        return true;
    }

    /** The blocks beside this one, on a level with it, with room for a goat. */
    private static List<BlockPos> round(ServerLevel level, BlockPos p) {
        return Direction.Plane.HORIZONTAL.stream().map(p::relative).filter(q -> Perches.stands(level, q)).toList();
    }

    /** One of them has a go at a fence, which is none the worse for it. */
    private static boolean chews(List<Kid> free) {
        Kid kid = free.get(free.getFirst().getRandom().nextInt(free.size()));
        ServerLevel level = (ServerLevel) kid.level();
        BlockPos at = GoatHabits.seek(kid, Idle.FOLD, p -> fence(level, p) != null, p -> p.distSqr(kid.standing()));
        if (at == null) return false;
        GoatHabits.Routine.takes("chew", List.of(kid), GAME).goes(kid, at).then(() -> {
            Direction d = fence(level, at);
            if (d == null) return;
            kid.setYRot(d.toYRot());
            kid.play(Kid.Act.MUNCH);
        }).rests(80);
        return true;
    }

    /** Which way there's a fence, for somebody standing on top of this block, or null. */
    private static @Nullable Direction fence(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.above().relative(d)).is(BlockTags.FENCES)) return d;
        return null;
    }

    private static boolean piling(Kid kid) {
        return kid.heldBy() instanceof GoatHabits.Routine r && r.name.equals("pile");
    }

    /** Its owner has put a hand on one that was coming. That's what it came for. */
    static void met(Kid kid) {
        for (Back b : BACK.values()) b.came.add(kid.of());
    }

    /** Every goat of theirs at a post near here comes up to them, each by itself so that one can be used without the others minding. */
    private static boolean piles(ServerPlayer p, Back back) {
        if (!p.isAlive() || p.isSpectator()) return false;
        ServerLevel level = p.level();
        Fold fold = Fold.of(level.getServer());
        BlockPos on = Follow.support(p);
        List<BlockPos> round = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(on.offset(-2, -1, -2), on.offset(2, 1, 2)))
            if ((q.getX() != on.getX() || q.getZ() != on.getZ()) && Perches.stands(level, q)) round.add(q.immutable());
        for (GoatRecord g : fold.of(p.getUUID())) if (GoatHabits.home(fold, g) instanceof Kid kid) {
            round.remove(kid.standing());
            if (piling(kid)) round.remove(back.comes.get(g.id));
        }
        round.sort(Comparator.comparingDouble(q -> q.distSqr(on)));
        boolean any = false;
        for (GoatRecord g : fold.of(p.getUUID())) {
            if (back.came.contains(g.id) || !(GoatHabits.home(fold, g) instanceof Kid kid) || kid.level() != level || !g.post.pos().closerThan(p.blockPosition(), Idle.FOLD)) continue;
            if (piling(kid)) {
                any = true;
                continue;
            }
            if (kid.heldBy() instanceof GoatHabits.Routine r) r.ends();
            if (!GoatHabits.free(kid)) continue;
            BlockPos to = round.stream().filter(q -> Perches.path(kid, q) != null).findFirst().orElse(null);
            if (to == null) continue;
            round.remove(to);
            GoatHabits.Routine.takes("pile", List.of(kid), GAME).goes(kid, to).then(() -> {
                // Only now. One that couldn't get there sets off again.
                back.came.add(g.id);
                kid.face(p);
                kid.play(Kid.Act.GREET);
            }).then(() -> {
                kid.face(p);
                kid.play(Kid.Act.GREET);
            });
            back.comes.put(g.id, to);
            any = true;
        }
        return any;
    }
}
