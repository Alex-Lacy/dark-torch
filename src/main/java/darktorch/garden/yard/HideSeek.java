package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Hide and seek (The Yard, sections 7 and 8). One counts with her face hidden, up to three get behind something, on the side away from her, and she
 * goes and looks. How soon each is found is for how good her place is and what she has on; there's no luck in it. The last one found has won.
 */
final class HideSeek {
    static final int HIDERS = 3;
    /** Ticks: counting, before the first is found, between one and the next, and what each trick's good for; then for all of it. */
    static final int COUNTS = 100, FIRST = 140, EACH = 90, DARK = 200, UP = 120, PRINTS = 70, ENOUGH = 2400;
    private static final double INTO = 4, NEAR = 4, CANDLE = 3, HIGH = 2;
    private static final List<HideSeek> ALL = new ArrayList<>();

    static final class Hider {
        final YardChild child;
        final Vec3 spot;
        final Things.@Nullable Hide by;
        /** In the dark, or up on top of it. */
        final boolean dark, up;
        final List<Scratch> prints = new ArrayList<>();
        /** By the game's own clock, once counting's done. */
        int when;
        boolean there, found;

        Hider(YardChild child, Vec3 spot, Things.@Nullable Hide by, boolean dark, boolean up) {
            this.child = child;
            this.spot = spot;
            this.by = by;
            this.dark = dark;
            this.up = up;
        }
    }

    final ServerLevel level;
    final YardChild seeker;
    private final Vec3 counts;
    final List<Hider> hiders = new ArrayList<>();
    /** In the order they were. */
    final List<YardChild> found = new ArrayList<>();
    private int t;
    private boolean over;

    private HideSeek(ServerLevel level, YardChild seeker) {
        this.level = level;
        this.seeker = seeker;
        counts = seeker.position();
    }

    static @Nullable HideSeek of(YardChild c) {
        for (HideSeek g : ALL) if (g.seeker == c || g.hiders.stream().anyMatch(h -> h.child == c)) return g;
        return null;
    }

    static void clear() {
        ALL.clear();
    }

    /** Block light under what the others will go into. */
    static boolean unlit(ServerLevel level, Vec3 at) {
        return level.getBrightness(LightLayer.BLOCK, BlockPos.containing(at.x, at.y + 0.1, at.z)) < YardChild.LIT;
    }

    static boolean night(ServerLevel level) {
        return !Arrival.day(level);
    }

    /** The steps of it for whoever counts, or null if there's nowhere to hide or nobody to. first: who has to be among those who hide. */
    static @Nullable List<Step> choose(YardChild seeker, ServerLevel level, @Nullable YardChild first) {
        if (of(seeker) != null || Plays.things(seeker, level).hides().isEmpty()) return null;
        List<YardChild> all = new ArrayList<>(Plays.friends(seeker, level, Plays.FRIENDS).stream().filter(c -> c.freed() && c != first).sorted(Comparator.comparingInt(Joins::turn)).toList());
        if (first != null) all.addFirst(first);
        if (all.isEmpty()) return null;
        return List.of(Steps.then(() -> begin(level, seeker, all, true)));
    }

    static @Nullable HideSeek begin(ServerLevel level, YardChild seeker, List<YardChild> all) {
        return begin(level, seeker, all, false);
    }

    /** on: it's one of the seeker's own steps that's asking, and it's the rest of that. */
    private static @Nullable HideSeek begin(ServerLevel level, YardChild seeker, List<YardChild> all, boolean on) {
        HideSeek g = new HideSeek(level, seeker);
        boolean night = night(level);
        List<Things.Hide> hides = new ArrayList<>(Plays.things(seeker, level).hides());
        YardChild scarf = null;
        for (YardChild c : all) {
            if (g.hiders.size() == HIDERS || c == seeker || c.airborne() || of(c) != null) continue;
            Hider h = null;
            // She's the only one who'll go where it's dark.
            if (night && c.wears(Part.SCARF)) h = g.dark(c, hides);
            if (h != null) scarf = c;
            // One she can be drawn up on top of, if she can be.
            if (c.wears(Part.SMALL_SERPENT)) hides.sort(Comparator.comparingInt(by -> Hops.stands(level, Vec3.atBottomCenterOf(by.foot()).add(0, HIGH, 0)) ? 0 : 1));
            for (Things.Hide by : List.copyOf(hides)) {
                if (h != null) break;
                Vec3 spot = by.one().distanceToSqr(g.counts) > by.other().distanceToSqr(g.counts) ? by.one() : by.other();
                if (!Moves.taken(level, spot, c) && Moves.reaches(level, c, spot)) {
                    h = new Hider(c, spot, by, false, c.wears(Part.SMALL_SERPENT));
                    hides.remove(by);
                }
            }
            if (h != null) g.hiders.add(h);
        }
        if (g.hiders.isEmpty()) return null;
        g.times(night);
        ALL.add(g);
        // One friend goes with whoever's in the dark, as far as the light does.
        if (scarf != null) {
            Vec3 in = g.hiders.stream().filter(h -> h.dark).findFirst().orElseThrow().spot;
            for (YardChild c : all) if (of(c) == null && c != seeker && c.free()) {
                c.starts(List.of(Moves.beside(x -> in, 1.5, 7), Steps.doing(Acts.PEEK, 200, in)), null);
                break;
            }
        }
        List<Step> looks = List.of(g.new Counts(), g.new Seeks());
        if (on) seeker.next(looks);
        else seeker.startsSoon(looks);
        for (Hider h : g.hiders) {
            List<Step> steps = new ArrayList<>();
            if (Costs.late(h.child) > 0) steps.add(Steps.doing(Acts.IDLE, Costs.late(h.child), null));
            if (h.child.wears(Part.ASH_CAP)) steps.addAll(g.prints(h));
            steps.add(Steps.goTo(h.spot));
            if (h.up) steps.add(Moves.flies(x -> g.up(h), Acts.HOLD));
            steps.add(Steps.then(() -> h.there = true));
            steps.add(g.new Hidden(h));
            h.child.startsSoon(steps);
            seeker.met(h.child);
            h.child.met(seeker);
        }
        return g;
    }

    /** As far into the dark round somewhere to hide as she dares. */
    private @Nullable Hider dark(YardChild c, List<Things.Hide> hides) {
        for (Things.Hide by : hides) {
            Vec3 best = null;
            for (int i = 0; i < 16; i++) {
                Vec3 v = Hops.nearest(level, by.one().add(Vec3.directionFromRotation(0, i * 45).scale(i < 8 ? INTO : INTO / 2)), 1, x -> unlit(level, x));
                if (v != null && v.distanceTo(by.one()) <= INTO + c.reach(Part.SCARF) + 0.5 && (best == null || v.distanceTo(counts) > best.distanceTo(counts)) && Moves.reaches(level, c, v)) best = v;
            }
            if (best != null) return new Hider(c, best, null, true, false);
        }
        return null;
    }

    /** When each will be found: nearest first, and then for what she has on. */
    private void times(boolean night) {
        List<Hider> order = hiders.stream().sorted(Comparator.comparingDouble(h -> h.spot.distanceTo(counts))).toList();
        for (int i = 0; i < order.size(); i++) {
            Hider h = order.get(i);
            h.when = FIRST + EACH * i - Costs.found(h.child, !night) + (h.dark ? DARK : 0) + (h.up ? UP + (int) (40 * h.child.reach(Part.SMALL_SERPENT)) : 0) + (h.child.wears(Part.ASH_CAP) ? PRINTS * 2 + (int) (40 * h.child.reach(Part.ASH_CAP)) : 0);
        }
    }

    /** Three white ones, going somewhere she isn't. */
    private List<Step> prints(Hider h) {
        List<Step> steps = new ArrayList<>();
        Vec3 away = h.child.position().subtract(h.spot).multiply(1, 0, 1);
        Vec3 way = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
        for (int i = 1; i <= 3; i++) {
            Vec3 at = Hops.nearest(level, h.child.position().add(way.scale(1.2 * i)), 1, v -> Moves.inYard(h.child, v));
            if (at == null) continue;
            steps.add((c, l) -> {
                c.goes(l, at);
                return Step.How.DONE;
            });
            steps.add(Steps.then(() -> h.prints.add(Scratch.put(level, h.child, Scratch.Of.PRINT, at, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), () -> over, null))));
        }
        return steps;
    }

    /** Up the side of it, drawn by her serpent. */
    private Vec3 @Nullable [] up(Hider h) {
        Vec3 top = Vec3.atBottomCenterOf(h.by.foot()).add(0, HIGH, 0), edge = new Vec3(h.child.getX(), top.y + 0.02, h.child.getZ());
        Vec3[] way = Moves.along(0.1, List.of(h.child.position(), edge, top));
        return Hops.stands(level, top) && Moves.clear(level, way) ? way : new Vec3[0];
    }

    // ---- What they do ----

    private final class Counts implements Step {
        private int n;

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (n++ == 0) c.does(Acts.COUNT);
            // Nobody's looked for till they're all in, or have had long enough.
            boolean in = hiders.stream().allMatch(h -> h.there || h.child.playing() != YardChild.Play.GAME);
            if (n < COUNTS || !in && n < 4 * COUNTS) return How.GOING;
            c.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.4f, 1);
            return How.DONE;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    private final class Hidden implements Step {
        private final Hider h;
        private boolean begun;

        Hidden(Hider h) {
            this.h = h;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (!begun) c.does(h.up ? Acts.SIT : Acts.PEEK);
            begun = true;
            c.faces(seeker.position(), 10);
            if (!h.found && !over) return How.GOING;
            boolean won = !found.isEmpty() && found.getLast() == c && over;
            List<Step> steps = new ArrayList<>();
            if (h.up) steps.add((x, l) -> {
                x.goes(l, h.spot);
                return How.DONE;
            });
            steps.add(Steps.doing(won ? Acts.CHEER : Acts.LAUGH, 30, seeker.position()));
            c.next(steps);
            return How.DONE;
        }
    }

    /** A look at each place in turn, some of them wrong, till it's time to find somebody. */
    private final class Seeks implements Step {
        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (since < 0) since = level.getGameTime();
            t++;
            hiders.removeIf(h -> h.child.isRemoved() || !h.found && h.there && h.child.playing() != YardChild.Play.GAME);
            Hider next = hiders.stream().filter(h -> !h.found).min(Comparator.comparingInt(h -> h.when)).orElse(null);
            if (next == null || level.getGameTime() - since > ENOUGH) {
                ends(c);
                return How.DONE;
            }
            int now = (int) (level.getGameTime() - since);
            for (Hider h : hiders) if (!h.found && sniffs(c, h)) {
                finds(c, h, h.dark ? Acts.TEACH : Acts.LOOK);
                c.next(List.of(new Seeks()));
                return How.DONE;
            }
            if (now < next.when) {
                c.next(List.of(looks(c, next), new Seeks()));
                return How.DONE;
            }
            // It's time, and she goes straight to her.
            c.next(List.of((x, l) -> {
                Vec3 to = Moves.near(l, x, next.spot, 0.8, 2.4);
                if (to != null) x.goes(l, to);
                return How.DONE;
            }, Steps.then(() -> finds(c, next, Acts.REACH)), Steps.doing(Acts.REACH, 16, next.spot), new Seeks()));
            return How.DONE;
        }

    }

    /** When she'd done counting. */
    private long since = -1;

    /** A beetle finds anybody near, and a candle anybody near in the dark. */
    private boolean sniffs(YardChild c, Hider h) {
        double far = c.position().distanceTo(h.child.position());
        return h.there && (c.wears(Part.GLIMMER_BEETLE) && far <= NEAR + c.reach(Part.GLIMMER_BEETLE) || c.wears(Part.MINERS_CANDLE) && night(level) && unlit(level, h.child.position()) && far <= CANDLE + c.reach(Part.MINERS_CANDLE));
    }

    /** False prints first, and then places with nobody behind them. */
    private Step looks(YardChild c, Hider next) {
        Vec3 at = hiders.stream().flatMap(h -> h.prints.stream()).filter(p -> !p.isRemoved() && !p.fading()).findFirst().map(p -> {
            p.fades();
            return p.position();
        }).orElse(null);
        if (at == null) {
            List<Things.Hide> hides = Plays.things(c, level).hides();
            Things.Hide by = hides.get(Math.floorMod(t, hides.size()));
            at = by.one().distanceToSqr(c.position()) < by.other().distanceToSqr(c.position()) ? by.one() : by.other();
        }
        Vec3 to = at;
        return (x, l) -> {
            Vec3 v = Moves.near(l, x, to, 0.6, 2);
            List<Step> steps = new ArrayList<>();
            if (v != null && hiders.stream().allMatch(h -> h.found || h.child.position().distanceTo(v) > 1.4)) steps.add((y, m) -> {
                y.goes(m, v);
                return Step.How.DONE;
            });
            steps.add(Steps.doing(Acts.LOOK, YardChild.LOOKS, to));
            x.next(steps);
            return Step.How.DONE;
        };
    }

    void finds(YardChild by, Hider h, int act) {
        if (h.found) return;
        h.found = true;
        found.add(h.child);
        by.playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.4f, 0.8f + 0.2f * found.size());
        if (by.wears(Part.GLIMMER_BEETLE) && act == Acts.LOOK) {
            Toy beetle = Toy.part(level, by, Part.GLIMMER_BEETLE, by.position().add(0, 1, 0));
            beetle.goes(Moves.along(0.2, List.of(by.position().add(0, 1, 0), h.child.position().add(0, 1.2, 0))));
            beetle.lasts(60);
            Plays.shown(level, by, "finds");
        }
        if (by.wears(Part.MINERS_CANDLE) && h.dark) Plays.shown(level, by, "lamp");
        if (hiders.stream().allMatch(x -> x.found)) over = true;
    }

    private void ends(YardChild c) {
        over = true;
        ALL.remove(this);
        for (Hider h : hiders) {
            h.prints.forEach(Scratch::fades);
            h.child.did("hide");
            // Whoever wasn't found at all has won by more.
            if (!h.found) found.add(h.child);
            if (h.child.wears(Part.ASH_CAP)) Plays.shown(level, h.child, "prints");
            if (h.up) Plays.shown(level, h.child, "up");
            if (h.dark) Plays.shown(level, h.child, "dark");
        }
        c.did("seek");
        c.next(List.of(Steps.doing(Acts.CLAP, 24, found.isEmpty() ? null : found.getLast().position())));
    }

    static void tick(ServerLevel level) {
        // Somebody called the one who was looking away.
        ALL.removeIf(g -> {
            if (g.level != level || !g.seeker.isRemoved() && g.seeker.playing() == YardChild.Play.GAME && !Jobs.called(g.seeker)) return false;
            g.over = true;
            g.hiders.forEach(h -> h.prints.forEach(Scratch::fades));
            return true;
        });
    }
}
