package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The lick: a goat takes a trouble off its owner, shivers, and wears it (goat concept, section 4). Nothing's taken until the mark pops out, so
 * a goat or an owner that goes away in the middle has lost nothing.
 */
final class Lick {
    private Lick() {}

    /** Ticks from the start of the shiver to the mark popping out. */
    static final int POPS = 20;
    /** How long each part goes on before the next breaks in on it: the second lap of the tongue, the landing after the pop, the last of the three hops, and as much pride as it has time for. */
    static final int LICKS = 29, SHIVERS = 27, STAGGERS = 32, PRIDE = 38, ALL = LICKS + SHIVERS + STAGGERS + PRIDE;
    /** Blocks: how near a goat notices what its owner carries, and one look in so many that it licks its lips. */
    private static final int NOTICES = 12, SELDOM = 12;

    /** Blocks: how far off a fence is worth showing. Ticks: how long its nose is against it, and how long it takes over that at most. */
    private static final int FENCE = 10, NOSES = 50, GOES = 260;

    private enum Step {
        LICK(Kid.Act.LICK, LICKS), SHIVER(Kid.Act.SHIVER_POP, SHIVERS), STAGGER(Kid.Act.STAGGER, STAGGERS), PROUD(Kid.Act.PROUD, PRIDE), FLARE(Kid.Act.FLARE, Kid.Act.FLARE.ticks);

        final Kid.Act act;
        final int ticks;

        Step(Kid.Act act, int ticks) {
            this.act = act;
            this.ticks = ticks;
        }
    }

    /** One lick, from beginning to end. */
    private static final class Ceremony {
        final Kid kid;
        final ServerPlayer owner;
        final Mark mark;
        /** It has had this one before; and it befell its owner far from home. Both as they were when it began. */
        final boolean again, far;
        Step step = Step.LICK;
        int at, nosed;
        boolean popped, started, rose;
        /** What it noses at last, the first time, and where it stands to. */
        @Nullable BlockPos fence, beside;

        Ceremony(Kid kid, ServerPlayer owner, Mark mark) {
            this.kid = kid;
            this.owner = owner;
            this.mark = mark;
            again = kid.goat().carried.contains(mark);
            far = Kept.far(owner, mark);
        }

        void begins(Step s) {
            step = s;
            at = 0;
            if (s == Step.LICK) kid.face(owner);
            if (s == Step.FLARE) kid.flares(mark);
            else kid.play(s.act);
        }

        /** False once it's over. */
        boolean tick() {
            GoatRecord g = kid.isRemoved() ? null : kid.goat();
            if (g == null) return false;
            // Its owner left before it had taken anything. It has nothing to be proud of.
            if (!popped && (owner.hasDisconnected() || !owner.isAlive() || owner.level() != kid.level())) {
                kid.play(Kid.Act.IDLE);
                return false;
            }
            // In the air when it was asked, it comes down first.
            if (!started) {
                if (kid.hopping()) return true;
                started = true;
                begins(Step.LICK);
                return true;
            }
            if (fence != null) return nosing(g);
            at++;
            if (step == Step.SHIVER && at == POPS) {
                popped = true;
                takes(owner, kid, g, mark, far);
                // Whatever its owner has chosen for that place comes back at the end.
                if (g.worn.get(mark.place) != mark) kid.wearsForNow(mark);
            }
            if (at < step.ticks) return true;
            switch (step) {
                case LICK -> {
                    if (again) {
                        popped = true;
                        int was = g.ripeness(mark);
                        takes(owner, kid, g, mark, far);
                        rose = g.ripeness(mark) > was;
                    }
                    // It's seen where it belongs while it swells, even if something else is worn there.
                    if (again && g.worn.get(mark.place) != mark) kid.wearsForNow(mark);
                    begins(again ? Step.FLARE : Step.SHIVER);
                }
                case SHIVER -> begins(Step.STAGGER);
                case STAGGER -> begins(Step.PROUD);
                default -> {
                    // It has ripened: there's more of it to be seen, and to be proud of.
                    if (rose) {
                        rose = false;
                        begins(Step.PROUD);
                        return true;
                    }
                    boolean first = g.waits != null;
                    ends(g);
                    return first && noses();
                }
            }
            return true;
        }

        /** Whether there's a fence it can show its owner what the thread's for on. */
        private boolean noses() {
            ServerLevel level = (ServerLevel) kid.level();
            BlockPos here = kid.standing();
            List<BlockPos> all = new ArrayList<>();
            for (BlockPos q : BlockPos.betweenClosed(here.offset(-FENCE, -3, -FENCE), here.offset(FENCE, 4, FENCE))) if (level.getBlockState(q).is(BlockTags.FENCES)) all.add(q.immutable());
            all.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(here)));
            int tries = 0;
            for (BlockPos q : all) for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos by = q.relative(d).below();
                if (!Perches.stands(level, by)) continue;
                if (++tries > 6) return false;
                if (Perches.path(kid, by) == null) continue;
                fence = q;
                beside = by;
                at = 0;
                return true;
            }
            return false;
        }

        /** To it, and its nose against it for a while. False once that's over, or it has been tied. */
        private boolean nosing(GoatRecord g) {
            if (++at > GOES || g.post != null || owner.hasDisconnected() || owner.level() != kid.level()) return false;
            if (kid.busy() || !kid.onGround()) return true;
            if (nosed > 0) return --nosed > 0;
            if (!kid.standing().equals(beside)) {
                List<BlockPos> way = Perches.path(kid, beside);
                return way != null && !way.isEmpty() && (kid.hop(way.getFirst(), 0) || kid.hop(way.getFirst(), 0, Hop.PLAIN));
            }
            Vec3 to = Vec3.atCenterOf(fence).subtract(kid.position());
            kid.setYRot((float) (net.minecraft.util.Mth.atan2(-to.x, to.z) * net.minecraft.util.Mth.RAD_TO_DEG));
            kid.play(Kid.Act.MUNCH);
            nosed = NOSES;
            return true;
        }

        private void ends(GoatRecord g) {
            // The first time, the red thread to tie it with.
            if (g.waits != null) {
                g.waits = null;
                Fold fold = Fold.of(owner.level().getServer());
                fold.setDirty();
                // From now on it goes about with them.
                if (g.post == null) fold.views.untied(g);
                owner.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(owner.level(), owner.getX(), owner.getY() + 0.2, owner.getZ(), new ItemStack(Scapegoats.THREAD.get())));
            }
        }
    }

    private static final Map<Kid, Ceremony> NOW = new HashMap<>();

    static void clear() {
        NOW.clear();
    }

    static boolean licking(Kid kid) {
        return NOW.containsKey(kid);
    }

    /** Whether it could take something off its owner now: they carry something, and it hasn't licked since they came home, or since they went down if it's met there. */
    static boolean could(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        if (g == null || g.old || !g.owner.equals(p.getUUID()) || NOW.containsKey(kid) || body(Fold.of(p.level().getServer()), g.id) != kid || pick(p, g) == null) return false;
        return g.home() ? !Kept.of(p).licked().containsKey(g.id) : !Fold.of(p.level().getServer()).views.licked(p, g.id);
    }

    /**
     * The worst trouble it hasn't had yet. If it has had each of them, the worst that will ripen it: one that befell them far from the post, whose mark
     * isn't as ripe as it gets. Then the worst of all. Not one that another goat's licking off.
     */
    static @Nullable Mark pick(ServerPlayer p, GoatRecord g) {
        List<Mark> all = new ArrayList<>(Kept.marks(p));
        for (Ceremony c : NOW.values()) if (c.owner == p && !c.popped) all.remove(c.mark);
        return all.stream().filter(m -> !g.carried.contains(m)).findFirst()
                .or(() -> all.stream().filter(m -> Kept.far(p, m) && g.ripeness(m) < 2).findFirst()).orElse(all.isEmpty() ? null : all.getFirst());
    }

    /** It licks, if it may. */
    static boolean licks(ServerPlayer p, Kid kid) {
        return could(p, kid) && begins(p, kid);
    }

    /** It licks whether or not it has already: for the camera. */
    static boolean begins(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        Mark mark = g == null || g.old || !g.owner.equals(p.getUUID()) || NOW.containsKey(kid) ? null : pick(p, g);
        if (mark == null) return false;
        Follow.stops(kid);
        Ceremony c = new Ceremony(kid, p, mark);
        NOW.put(kid, c);
        kid.hold(c);
        return true;
    }

    /**
     * The trouble leaves its owner and shows on the goat.
     *
     * @param far whether it befell them far from the post: only those will deepen a mark that it has already
     */
    static void takes(ServerPlayer p, Kid kid, GoatRecord g, Mark mark, boolean far) {
        Kept.taken(p, mark);
        if (g.home()) Kept.licked(p, g.id, false);
        else Fold.of(p.level().getServer()).views.licks(p, g.id);
        if (!g.carried.add(mark)) {
            // Another of what it has: only one from far off goes any deeper. The first is the one it carries.
            if (!far) return;
            g.family.licks.merge(mark, 2, (n, two) -> n + 1);
            Fold.of(p.level().getServer()).setDirty();
            kid.refresh();
            return;
        }
        g.worn.putIfAbsent(mark.place, mark);
        if (g.lead < 0) g.lead = mark.place.ordinal();
        Fold.of(p.level().getServer()).setDirty();
        kid.refresh();
    }

    static void tick(MinecraftServer server) {
        for (Iterator<Ceremony> i = NOW.values().iterator(); i.hasNext(); ) {
            Ceremony c = i.next();
            if (c.tick()) continue;
            if (!c.kid.isRemoved()) c.kid.wearsForNow(null);
            if (!c.kid.isRemoved() && c.fence != null && c.kid.playing() == Kid.Act.MUNCH) c.kid.play(Kid.Act.IDLE);
            c.kid.release(c);
            i.remove();
        }
    }

    /** Every half second: goats that could take something off their owner lick their lips at them now and then. */
    static void notices(ServerPlayer p) {
        if (Kept.of(p).waiting().isEmpty()) return;
        for (Kid kid : bodies(p)) {
            if (kid.busy() || kid.heldBy() != null || kid.level() != p.level() || kid.distanceTo(p) > NOTICES || !could(p, kid)) continue;
            // It hardly takes its eyes off them.
            if (kid.getRandom().nextInt(3) == 0) kid.face(p);
            if (kid.getRandom().nextInt(SELDOM) != 0) continue;
            kid.face(p);
            kid.play(Kid.Act.LIP_LICK);
        }
    }

    /** The bodies that somebody's own goats have just now. */
    static List<Kid> bodies(ServerPlayer p) {
        Fold fold = Fold.of(p.level().getServer());
        List<Kid> out = new ArrayList<>();
        for (GoatRecord g : fold.of(p.getUUID())) if (body(fold, g.id) instanceof Kid k) out.add(k);
        return out;
    }

    static @Nullable Kid body(Fold fold, UUID goat) {
        Views.Body b = fold.views.body(goat);
        // One that has been sent is on its way out.
        return b == null || !b.stands() || b.why() == Views.Why.GOING ? null : b.kid();
    }

    /** The nearest of somebody's own goats that can be seen, or null. */
    static @Nullable Kid nearest(ServerPlayer p) {
        return bodies(p).stream().filter(k -> k.level() == p.level()).min(java.util.Comparator.comparingDouble(k -> k.distanceToSqr(p))).orElse(null);
    }
}
