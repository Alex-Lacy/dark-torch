package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Dusk in the yard. The child with the bell lifts it, and rings it with all of her: the others go home to their plinths, and she goes last. Hoops
 * and boats that were left lying about are carried home by a careful one. The bell's for nothing else: she waves to a visitor.
 */
final class Evening {
    private Evening() {}

    /** Ticks: how late into the dusk she'll still ring, the whole of the ringing, the last stroke of it, for the others to get home in, and till a thing that was left is given up on. */
    private static final int LATE = 1000, RINGS = 50, LAST = 41, HOME = 400, GIVES_UP = 1500, WAVES = 24, AGAIN = 1200, BEGINS = 30;
    private static final int[] STROKES = {26, 31, 36, 41};
    /** The bell of a note block by another name, so that quiet sounds can make it soft. */
    private static final net.minecraft.sounds.SoundEvent BELL = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.fromNamespaceAndPath(Tunes.SPACE, "garden_yard.ring"));
    private static final double LEFT = 2.5, SEES = 5;

    /** The last evening it was rung, for each yard's owner. */
    private static final Map<UUID, Long> RUNG = new HashMap<>();
    private static final Map<YardChild, Integer> WAVED = new WeakHashMap<>();

    /** Something of a child's lying where she left it. */
    private static final class Out {
        final YardChild owner;
        final Part part;
        final int size;
        final long since;
        Toy toy;
        @Nullable YardChild carrier;

        Out(YardChild owner, Part part, int size, Toy toy, long since) {
            this.owner = owner;
            this.part = part;
            this.size = size;
            this.toy = toy;
            this.since = since;
        }
    }

    private static final List<Out> OUT = new ArrayList<>();
    /** What a careful one had in her own hands. */
    private static final Map<YardChild, int[]> HANDS = new HashMap<>();

    static void clear() {
        RUNG.clear();
        WAVED.clear();
        OUT.clear();
        HANDS.clear();
    }

    static int out() {
        return OUT.size();
    }

    /** In something with a player, which the evening doesn't break up. */
    private static boolean played(YardChild c) {
        HoopGame g = HoopGame.of(c);
        return g != null && g.played() || Statues.in(c) || FieldDay.in(c) || Guest.with(c);
    }

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 0) return;
        long clock = level.getOverworldClockTime(), time = Math.floorMod(clock, (long) Arrival.DAY), day = Math.floorDiv(clock, (long) Arrival.DAY);
        if (time < Arrival.DUSK || time > Arrival.DUSK + LATE || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        Lives lives = Lives.of(level.getServer());
        for (UUID owner : lives.all().stream().map(l -> l.owner).distinct().toList()) {
            if (RUNG.getOrDefault(owner, -1L) == day) continue;
            List<YardChild> all = lives.ofOwner(owner).stream().filter(l -> l.freed && l.where() == Life.Where.HOME).map(lives::body).filter(c -> c != null && c.level() == level && c.awake()).toList();
            // Hoops and boats are seen to by whoever's careful, bell or no bell; and if she with the bell hasn't been free for it by now, without her.
            boolean bell = all.stream().anyMatch(c -> c.wears(Part.BELL)) && time <= Arrival.DUSK + LATE - 60;
            if (bell ? rings(level, all) : leaves(level, all)) RUNG.put(owner, day);
        }
    }

    /** False if there's nobody with a bell, or she's in the middle of something. */
    static boolean rings(ServerLevel level, List<YardChild> all) {
        YardChild c = all.stream().filter(x -> x.wears(Part.BELL) && !x.airborne() && Jobs.asked(x) && !played(x)).findFirst().orElse(null);
        if (c == null) return false;
        List<YardChild> others = all.stream().filter(x -> x != c).toList();
        return c.starts(List.of(new Rings(others), Moves.until(Acts.IDLE, () -> others.stream().allMatch(o -> o.isRemoved() || played(o) || home(o)), HOME), Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Plays.now(c::comesHome)), null);
    }

    private static boolean home(YardChild c) {
        return !c.airborne() && c.position().distanceTo(Moves.home(c)) < 1.2;
    }

    private static final class Rings implements Step {
        private final List<YardChild> others;
        private int t;

        Rings(List<YardChild> others) {
            this.others = others;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (t == 0) c.does(Poses.RING);
            for (int s : STROKES) if (t == s) level.playSound(null, c.getX(), c.getY(), c.getZ(), BELL, SoundSource.NEUTRAL, 0.6f, 0.9f);
            if (t == LAST) calls(level, others.stream().filter(o -> !o.isRemoved() && !played(o)).toList());
            return ++t < RINGS ? How.GOING : How.DONE;
        }
    }

    /** Home, all of them. What was in their hands is left where it is if there's somebody who'll see to it. */
    private static void calls(ServerLevel level, List<YardChild> all) {
        // What they were playing at among themselves is over, and what was in their hands is in them again.
        for (YardChild c : all) if (HoopGame.of(c) != null) HoopGame.of(c).finish();
        YardChild tidies = careful(all, false);
        boolean left = leaves(level, all, tidies);
        for (YardChild c : all) if (!left || c != tidies) c.comesHome();
    }

    /** @param free only if she isn't in the middle of something */
    private static @Nullable YardChild careful(List<YardChild> all, boolean free) {
        return all.stream().filter(c -> c.temperament() == Temperament.CAREFUL && !c.wears(Part.HOOP) && !c.wears(Part.BOAT) && (!free || c.free() || Jobs.on(c)) && !played(c)).findFirst().orElse(null);
    }

    /** Whoever's away from her plinth with a hoop or a boat puts it down where she is, and a careful one starts seeing to them. False if there's nobody to, or nothing. */
    static boolean leaves(ServerLevel level, List<YardChild> all) {
        return leaves(level, all, careful(all, true));
    }

    private static boolean leaves(ServerLevel level, List<YardChild> all, @Nullable YardChild careful) {
        List<Out> left = new ArrayList<>();
        if (careful != null) for (YardChild c : all) {
            Part p = c.worn(Part.Place.HANDS);
            if (c == careful || p != Part.HOOP && p != Part.BOAT || c.position().distanceTo(Moves.home(c)) < LEFT || HoopGame.of(c) != null || played(c) || left.size() >= 3) continue;
            Vec3 at = c.position().add(Vec3.directionFromRotation(0, c.getYRot()).scale(0.5));
            Out o = new Out(c, p, c.size(Part.Place.HANDS), null, level.getGameTime());
            o.toy = toy(level, c, p, Hops.stands(level, at) ? at : java.util.Objects.requireNonNullElse(Hops.nearest(level, c.position(), 2, v -> true), c.position()));
            c.shows(Part.Place.HANDS, null, 0);
            left.add(o);
        }
        OUT.addAll(left);
        if (left.isEmpty()) return false;
        tidies(careful, level, left);
        return true;
    }

    private static Toy toy(ServerLevel level, YardChild c, Part p, Vec3 at) {
        Toy t = p == Part.BOAT ? Toy.put(level, c, Toy.What.BOAT, at) : Toy.part(level, c, p, at);
        t.lasts(GIVES_UP + 200);
        return t;
    }

    /** One after another, each to its owner's plinth. */
    private static void tidies(YardChild c, ServerLevel level, List<Out> all) {
        List<Step> steps = new ArrayList<>(List.of(Steps.doing(Acts.LOOK, YardChild.LOOKS, all.getFirst().toy.position())));
        Part had = c.worn(Part.Place.HANDS);
        HANDS.put(c, new int[] {had == null ? -1 : had.ordinal(), c.size(Part.Place.HANDS)});
        for (Out o : all) {
            o.carrier = c;
            Vec3 by = Moves.home(o.owner);
            steps.add(Floors.ifCan(o.toy.position(), 0.5, 1.8));
            steps.add(Steps.doing(Acts.REACH, 10, o.toy.position()));
            steps.add(Plays.now(() -> {
                if (!OUT.contains(o) || o.toy.isRemoved() || c.distanceTo(o.toy) > 2.6) return;
                o.toy.discard();
                c.shows(Part.Place.HANDS, o.part, o.size);
                c.minds(true);
            }));
            steps.add(Floors.ifCan(by, 0.7, 2));
            steps.add(Steps.doing(Acts.REACH, 10, by));
            steps.add(Plays.now(() -> {
                hands(c);
                if (!OUT.remove(o)) return;
                gives(level, o, c);
            }));
        }
        steps.add(Steps.doing(Acts.PAT, 20, null));
        steps.add(Plays.now(() -> {
            HANDS.remove(c);
            c.did("tidies");
            c.comesHome();
        }));
        c.startsSoon(steps);
    }

    /** Whether she's seeing to things that were left. It's hardly dark yet, and she goes wherever they are. */
    static boolean tidying(YardChild c) {
        return HANDS.containsKey(c);
    }

    private static void hands(YardChild c) {
        c.minds(false);
        int[] had = HANDS.get(c);
        if (had != null) c.shows(Part.Place.HANDS, had[0] < 0 ? null : Part.values()[had[0]], had[1]);
    }

    /** Hers again, wherever she is. */
    private static void gives(ServerLevel level, Out o, @Nullable YardChild by) {
        o.toy.discard();
        if (o.owner.isRemoved() || o.owner.worn(Part.Place.HANDS) != null) return;
        o.owner.shows(Part.Place.HANDS, o.part, o.size);
        if (by == null || !o.owner.free()) return;
        o.owner.starts(List.of(Steps.doing(Acts.GLAD, YardChild.GLADDENS, by.position())), null);
        o.owner.met(by);
    }

    /** Whatever's become of whoever was seeing to it, nobody's without her own things for long; and a visitor's waved to. */
    static void tick(ServerLevel level, List<YardChild> all) {
        long now = level.getGameTime();
        for (Out o : List.copyOf(OUT)) {
            if (o.owner.level() != level) continue;
            boolean off = o.carrier == null || o.carrier.isRemoved() || o.carrier.playing() != YardChild.Play.GAME && now - o.since > BEGINS;
            if (!off && now - o.since < GIVES_UP && !o.owner.isRemoved() && o.owner.worn(Part.Place.HANDS) == null) continue;
            OUT.remove(o);
            gives(level, o, null);
        }
        HANDS.keySet().removeIf(c -> {
            if (c.level() != level || !c.isRemoved() && (c.airborne() || OUT.stream().anyMatch(o -> o.carrier == c) || c.playing() == YardChild.Play.GAME)) return false;
            hands(c);
            return true;
        });
        if (now % 20 != 0) return;
        for (YardChild c : all) {
            if (!c.wears(Part.BELL) || !c.freed() || !c.free() || Tricks.passing(c) || WAVED.getOrDefault(c, -AGAIN) > c.tickCount - AGAIN) continue;
            Vec3 way = Vec3.directionFromRotation(0, c.getYRot());
            for (ServerPlayer p : level.players()) {
                Vec3 to = p.position().subtract(c.position()).multiply(1, 0, 1);
                if (p.isSpectator() || p.getUUID().equals(c.owner()) || c.owner() == null || p.distanceTo(c) > SEES || to.lengthSqr() > 0.01 && to.normalize().dot(way) < 0.4) continue;
                WAVED.put(c, c.tickCount);
                c.starts(List.of(Steps.doing(Poses.WAVE_LEFT, WAVES, p.position())), null);
                break;
            }
        }
    }
}
