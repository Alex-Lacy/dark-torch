package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The lick: a goat takes a trouble off its owner, shivers, and wears it (goat concept, section 4). Nothing's taken until the mark pops out, so
 * a goat or an owner that goes away in the middle has lost nothing.
 */
final class Lick {
    private Lick() {}

    /** Ticks from the start of the shiver to the mark popping out. */
    static final int POPS = 20;
    /** Blocks: how near a goat notices what its owner carries, and one look in so many that it licks its lips. */
    private static final int NOTICES = 12, SELDOM = 12;

    private enum Step {
        LICK(Kid.Act.LICK), SHIVER(Kid.Act.SHIVER_POP), STAGGER(Kid.Act.STAGGER), PROUD(Kid.Act.PROUD), FLARE(Kid.Act.FLARE);

        final Kid.Act act;

        Step(Kid.Act act) {
            this.act = act;
        }
    }

    /** One lick, from beginning to end. */
    private static final class Ceremony {
        final Kid kid;
        final ServerPlayer owner;
        final Mark mark;
        final boolean again;
        Step step = Step.LICK;
        int at;
        boolean popped, started;
        /** What it wore there before, given back at the end: its owner chose it. */
        @Nullable Mark wore;

        Ceremony(Kid kid, ServerPlayer owner, Mark mark) {
            this.kid = kid;
            this.owner = owner;
            this.mark = mark;
            again = kid.goat().carried.contains(mark);
        }

        void begins(Step s) {
            step = s;
            at = 0;
            if (s == Step.LICK) kid.face(owner);
            kid.play(s.act);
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
            at++;
            if (step == Step.SHIVER && at == POPS) {
                popped = true;
                wore = g.worn.get(mark.place);
                takes(owner, kid, g, mark);
                if (wore != null) {
                    g.worn.put(mark.place, mark);
                    kid.refresh();
                }
            }
            if (at < step.act.ticks) return true;
            switch (step) {
                case LICK -> {
                    if (again) {
                        popped = true;
                        takes(owner, kid, g, mark);
                    }
                    begins(again ? Step.FLARE : Step.SHIVER);
                }
                case SHIVER -> begins(Step.STAGGER);
                case STAGGER -> begins(Step.PROUD);
                default -> {
                    ends(g);
                    return false;
                }
            }
            return true;
        }

        /** However it ended, it wears what it did. If the card has been used meanwhile, that stands. */
        void restores() {
            GoatRecord g = wore == null ? null : Fold.of(owner.level().getServer()).get(kid.of());
            if (g == null || g.worn.get(mark.place) != mark) return;
            g.worn.put(mark.place, wore);
            if (!kid.isRemoved()) kid.refresh();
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
    /** The bodies met away from home that have licked. Another meeting is another body. */
    private static final Set<Kid> MET = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    /** The server's stopping, and about to save. */
    static void stopping() {
        NOW.values().forEach(Ceremony::restores);
    }

    static void clear() {
        NOW.clear();
        MET.clear();
    }

    static boolean licking(Kid kid) {
        return NOW.containsKey(kid);
    }

    /** Whether it could take something off its owner now: they carry something, and it hasn't licked since they came home. */
    static boolean could(ServerPlayer p, Kid kid) {
        GoatRecord g = kid.goat();
        if (g == null || g.old || !g.owner.equals(p.getUUID()) || NOW.containsKey(kid) || body(Fold.of(p.level().getServer()), g.id) != kid || pick(p, g) == null) return false;
        return g.home() ? !Kept.of(p).licked().containsKey(g.id) : !MET.contains(kid);
    }

    /** The worst trouble it hasn't had yet, or the worst of all if it has had each of them. Not one that another goat's licking off. */
    static @Nullable Mark pick(ServerPlayer p, GoatRecord g) {
        List<Mark> all = new ArrayList<>(Kept.marks(p));
        for (Ceremony c : NOW.values()) if (c.owner == p && !c.popped) all.remove(c.mark);
        return all.stream().filter(m -> !g.carried.contains(m)).findFirst().orElse(all.isEmpty() ? null : all.getFirst());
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

    /** The trouble leaves its owner and shows on the goat. */
    static void takes(ServerPlayer p, Kid kid, GoatRecord g, Mark mark) {
        Kept.taken(p, mark);
        if (g.home()) Kept.licked(p, g.id, false);
        else MET.add(kid);
        if (!g.carried.add(mark)) return;
        g.worn.putIfAbsent(mark.place, mark);
        if (g.lead < 0) g.lead = mark.place.ordinal();
        Fold.of(p.level().getServer()).setDirty();
        kid.refresh();
    }

    static void tick(MinecraftServer server) {
        for (Iterator<Ceremony> i = NOW.values().iterator(); i.hasNext(); ) {
            Ceremony c = i.next();
            if (c.tick()) continue;
            c.restores();
            c.kid.release(c);
            i.remove();
        }
    }

    /** Every half second: goats that could take something off their owner lick their lips at them now and then. */
    static void notices(ServerPlayer p) {
        if (Kept.of(p).waiting().isEmpty()) return;
        for (Kid kid : bodies(p)) {
            if (kid.busy() || kid.heldBy() != null || kid.level() != p.level() || kid.distanceTo(p) > NOTICES || !could(p, kid)) continue;
            if (kid.getRandom().nextInt(SELDOM) != 0 || kid.goat().carried.containsAll(Kept.marks(p))) continue;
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
