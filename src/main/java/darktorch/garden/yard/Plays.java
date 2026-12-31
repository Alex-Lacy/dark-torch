package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What a yard child does with each plaything (The Yard, section 7), with each part she can be given before Abaddon (section 8), and with the
 * way she's built (section 3). Every one is worked out by {@link Things} and done by {@link Steps} and {@link Moves}.
 */
final class Plays {
    private Plays() {}

    /** Every one by name, for commands and tests. */
    static final Map<String, Activities.Activity> ALL = new LinkedHashMap<>();

    /** Riding on a friend's back: an act of its own, since the movement's there already. */
    static final int RIDE = Acts.OTHERS;

    private static final int WAVES = 24, PICKS = 16, WET = 4;
    /** Blocks: how far a hat glides, a boat sails and a snail races, how near friends have to be, and how much further the next goes for a slide a rain hat has wetted. */
    static final double HAT = 2, SAILS = 4, RACES = 2, FRIENDS = 12, SLICK = 1;

    /** Slides that have had a bucket tipped down them, and how many goes that's good for. */
    private static final Map<Object, Integer> WETTED = new HashMap<>();
    /** The last mark each landed on with each part, and how far she could reach then. */
    /** Slides a rain hat has been down, and how much further whoever's next will go. */
    private static final Map<Object, Double> LIFTED = new HashMap<>();

    private record Mark(Vec3 at, int gifts, Scratch line) {}

    private static final Map<String, Mark> MARKS = new HashMap<>();
    /** What each has asked for and hasn't got yet. */
    private static final Map<UUID, Scratch> ASKED = new HashMap<>();

    static void clear() {
        WETTED.clear();
        LIFTED.clear();
        MARKS.clear();
        ASKED.clear();
        Things.clear();
    }

    static void add(String name, @Nullable Part suits, int weight, Activities.Activity what) {
        // Out of her block, and with the part it takes.
        Activities.Activity a = (c, level) -> {
            List<Step> steps = !c.freed() || suits != null && !c.wears(suits) ? null : what.choose(c, level);
            if (steps == null) return null;
            // To the end of it counts as having done it, and as knowing it if it takes a part.
            steps = new ArrayList<>(steps);
            steps.add(now(() -> {
                if (suits == null) c.did(name);
                else shown(level, c, name);
            }));
            return steps;
        };
        ALL.put(name, a);
        Activities.add(a, weight, suits);
    }

    /** She has done something it takes knowing how to do. Whoever saw has seen it once more. */
    static void shown(ServerLevel level, YardChild c, String name) {
        c.learns(name);
        Teach.seen(level, c, name, c.position(), LOOKS.getOrDefault(name, Acts.CHEER));
    }

    /** What somebody trying it for the first time is seen doing, before she falls over. */
    static final Map<String, Integer> LOOKS = new HashMap<>(Map.of("tickle", Acts.TICKLE, "glide", Acts.FEEL, "tip", Acts.REACH, "sail", Acts.REACH, "chase", Acts.PEEK, "bloom", Acts.SIT, "dark", Acts.PEEK, "race", Acts.AIM));

    /** Sets her on scratching a picture of something that's wanted. False if she can't. */
    static boolean draws(YardChild c, ServerLevel level, Scratch.Of of) {
        Vec3 at = c.airborne() ? null : ground(c, level);
        if (at == null) return false;
        long until = level.getGameTime() + 600;
        return c.starts(List.of(Moves.beside(x -> at, 0.8, 1.6), now(() -> Scratch.put(level, c, of, at, c.getYRot(), () -> level.getGameTime() > until, null)), Steps.doing(Acts.DRAW, Scratch.DRAWS, at), Steps.doing(Acts.TEACH, 30, at)), null);
    }

    static void register() {
        add("pond", null, 1, (c, level) -> pond(c, level, false));
        add("hide", null, 1, Plays::hide);
        add("climb", null, 1, Plays::climbs);
        add("bell", null, 1, Plays::bell);
        add("flowers", null, 1, Plays::flowers);
        add("sand", null, 1, Plays::scratches);
        add("wet_slide", null, 3, Plays::wetSlide);
        add("tickle", Part.FEATHER, 5, Plays::tickle);
        add("glide", Part.LEAF_HAT, 5, Plays::glide);
        add("tip", Part.BUCKET, 5, Plays::tips);
        add("sail", Part.BOAT, 5, Plays::sails);
        add("ring", Part.BELL, 4, (c, level) -> about(level, Moves.home(c), 2 * FRIENDS, c).isEmpty() ? null : rings(c, level));
        add("chase", Part.MASK, 5, Plays::chases);
        add("bloom", Part.POT, 5, Plays::blooms);
        add("dark", Part.SCARF, 5, Plays::dark);
        add("race", Part.SNAIL, 5, Plays::races);
        add("gate", null, 1, Plays::gate);
        Floors.register();
        CampGames.register();
        add("cannonball", null, 4, (c, level) -> c.leaning() == -3 ? pond(c, level, true) : null);
        add("fence_walk", null, 3, (c, level) -> c.leaning() == 3 ? fenceWalk(c, level) : null);
        add("long_glide", null, 3, (c, level) -> c.leaning() == 3 ? soars(c, level) : null);
        add("piggyback", null, 2, (c, level) -> c.leaning() == 0 || c.has(Raising.Tally.COMPANY) ? piggyback(c, level) : null);
        // Built nearly that way, she tries it all the same, and it goes wrong.
        add("tries_fence_walk", null, 1, (c, level) -> c.leaning() != 3 ? fenceFall(c, level) : null);
        add("tries_cannonball", null, 1, (c, level) -> c.leaning() != -3 ? plop(c, level) : null);
        add("tries_piggyback", null, 1, (c, level) -> c.leaning() != 0 && !c.has(Raising.Tally.COMPANY) ? dropsHer(c, level) : null);
        // Last for each part, so that she only asks for something when nothing she has suits it.
        for (Part p : Part.values()) Activities.add((c, level) -> c.wears(p) ? asks(c, level, p) : null, 1, p);
        Activities.add((c, level) -> asks(c, level, null), 1);
        // Till she's out of her block there's only one thing in the world she wants.
        Activities.add((c, level) -> c.freed() ? null : asks(c, level, null), 12);
    }

    // ---- Common to them ----

    static Things things(YardChild c, ServerLevel level) {
        return Things.round(level, c);
    }

    static List<YardChild> friends(YardChild c, ServerLevel level, double within) {
        return level.getEntitiesOfClass(YardChild.class, c.getBoundingBox().inflate(within, 5, within), o -> o != c && o.free() && o.distanceTo(c) <= within).stream()
                .sorted(Comparator.comparingDouble(o -> o.distanceToSqr(c))).toList();
    }

    static List<YardChild> about(ServerLevel level, Vec3 at, double within, YardChild but) {
        return level.getEntitiesOfClass(YardChild.class, new net.minecraft.world.phys.AABB(at, at).inflate(within, 3, within), o -> o != but && o.awake() && o.position().distanceTo(at) <= within);
    }

    static <T> @Nullable T nearest(YardChild c, List<T> of, Function<T, Vec3> where) {
        return of.stream().min(Comparator.comparingDouble(t -> where.apply(t).distanceToSqr(Calls.wanted == null ? c.position() : Calls.wanted))).orElse(null);
    }

    static @Nullable Vec3 nearest(YardChild c, List<Vec3> of) {
        return nearest(c, of, v -> v);
    }

    static void splash(ServerLevel level, Vec3 at, int much) {
        level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 1, at.z, 20 * much, 0.3 * much, 0.1, 0.3 * much, 0.2);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.NEUTRAL, 0.2f + 0.1f * much, 1.4f - 0.2f * much);
    }

    static Step now(Runnable what) {
        return Steps.then(what);
    }

    // ---- The pond ----

    /** Off the bank and in, and out again. The heaviest child goes in like a stone and has everybody over. */
    static @Nullable List<Step> pond(YardChild c, ServerLevel level, boolean cannon) {
        return pond(c, level, cannon, false);
    }

    static @Nullable List<Step> pond(YardChild c, ServerLevel level, boolean cannon, boolean high) {
        Things.Pond p = nearest(c, things(c, level).ponds(), Things.Pond::shallows);
        Vec3 bank = p == null ? null : nearest(c, p.bank());
        if (bank == null) return null;
        Vec3 floor = p.floor(bank), way = floor.subtract(bank).multiply(1, 0, 1);
        // A little further in, if there's more of it.
        Vec3 in = p.holds(floor.add(way)) ? floor.add(way) : floor;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(bank), Steps.doing(Acts.LOOK, 14, in)));
        steps.addAll(into(c, level, p, in, cannon, cannon || high ? 1.3 : 0.6, cannon || high ? 14 : 9));
        return steps;
    }

    /** From wherever she is, and so far up over the straight way there. */
    static List<Step> into(YardChild c, ServerLevel level, Things.Pond p, Vec3 in, boolean cannon, double rise, int ticks) {
        Vec3 bank = nearest(c, p.bank());
        double floats = c.leaning() > 0 ? 0.5 : c.leaning() < 0 ? 0 : 0.2;
        Vec3 wet = in.add(0, floats, 0);
        List<Step> steps = new ArrayList<>();
        steps.add(Moves.flies(x -> Moves.arc(x.position(), wet, rise, ticks), cannon ? Acts.SIT : Acts.GLAD));
        steps.add(now(() -> {
            splash(level, wet, cannon ? 4 : 2);
            for (YardChild o : about(level, wet, cannon ? 4 : 2.5, c)) {
                if (cannon) o.startsSoon(List.of(Moves.falls(null)));
                else if (o.free()) o.starts(List.of(Steps.doing(Acts.LAUGH, 24, wet)), null);
            }
        }));
        steps.add(Moves.stays(Acts.SPLASH, 16, bank));
        steps.add(now(() -> splash(level, wet, 1)));
        steps.add(Moves.stays(Acts.SPLASH, 16, bank));
        // The heavy walk about on the bottom.
        if (c.leaning() < 0) {
            Vec3 on = p.water().stream().map(Vec3::atBottomCenterOf).max(Comparator.comparingDouble(v -> v.distanceToSqr(in))).orElse(in);
            List<Vec3> walk = straight(p, wet, on);
            if (walk.size() > 1) steps.add(Moves.flies(Moves.along(0.09, walk), Acts.HOP, 11));
        }
        // With a bucket or horns on her head she's a while getting out.
        if (Costs.sinks(c) > 0) steps.add(Moves.stays(Acts.IDLE, Costs.sinks(c), bank));
        steps.add(now(() -> Costs.soaks(c)));
        steps.add(Moves.flies(x -> out(level, x, p), Acts.HOP));
        steps.add(Steps.doing(Acts.SHAKE, 16, null));
        return steps;
    }

    /** As far toward somewhere as it's all water. */
    static List<Vec3> straight(Things.Pond p, Vec3 from, Vec3 to) {
        Vec3 way = to.subtract(from).multiply(1, 0, 1);
        double far = way.length(), d = 0;
        if (far < 0.5) return List.of(from);
        way = way.normalize();
        // Room for the width of her too.
        while (d + 0.1 <= far && p.holds(from.add(way.scale(d + 0.4))) && p.holds(from.add(way.scale(d + 0.1)).add(-way.z * 0.25, 0, way.x * 0.25)) && p.holds(from.add(way.scale(d + 0.1)).add(way.z * 0.25, 0, -way.x * 0.25))) d += 0.1;
        return d < 0.3 ? List.of(from) : List.of(from, from.add(way.scale(d)));
    }

    /** Up to a gate and through it. */
    private static @Nullable List<Step> gate(YardChild c, ServerLevel level) {
        Gate g = nearest(c, things(c, level).gates(), Gate::middle);
        if (g == null || HoopGame.at(level, g) != null) return null;
        Vec3 way = g.through().scale(g.side(c.position()));
        Vec3 here = Hops.nearest(level, g.middle().add(way), 0, v -> true), mid = Hops.nearest(level, g.middle(), 0, v -> true), there = Hops.nearest(level, g.middle().subtract(way), 0, v -> true);
        if (here == null || mid == null || there == null) return null;
        return List.of(Steps.goTo(here), Steps.hopTo(mid), Steps.hopTo(there), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
    }

    /** To the nearest bank there's a way out onto. */
    private static Vec3 @Nullable [] out(ServerLevel level, YardChild c, Things.Pond p) {
        List<Vec3> all = new ArrayList<>(p.bank());
        for (BlockPos w : p.water()) for (Direction d : Direction.Plane.HORIZONTAL) all.add(Vec3.atBottomCenterOf(w.relative(d)).add(0, 1, 0));
        for (Vec3 v : all.stream().distinct().filter(v -> !p.holds(v)).sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).toList()) {
            if (!Hops.stands(level, v) || Moves.taken(level, v, c)) continue;
            // Through the water to the edge there, up, and over it.
            Vec3 at = c.position(), edge = p.floor(v).multiply(1, 0, 1).add(0, at.y, 0);
            Vec3[] a = Moves.along(0.16, List.of(at, edge, new Vec3(edge.x, v.y + 0.05, edge.z), v));
            if (Moves.clear(level, a)) return a;
        }
        return null;
    }

    // ---- Hiding, climbing, bells and flowers ----

    static @Nullable List<Step> hide(YardChild c, ServerLevel level) {
        Things.Hide h = nearest(c, things(c, level).hides(), Things.Hide::one);
        if (h == null) return null;
        Vec3 by = c.getRandom().nextBoolean() ? h.one() : h.other();
        return List.of(Steps.goTo(by), Steps.doing(Acts.PEEK, 80, Vec3.atBottomCenterOf(h.foot())), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
    }

    static Step up(Things.Climb k) {
        return Moves.flies(Moves.along(0.12, k.way()), Acts.HOP, 9);
    }

    /** Of her own accord, in her own manner. Asked to one she has been through all that already. */
    private static @Nullable List<Step> climbs(YardChild c, ServerLevel level) {
        List<Step> steps = climb(c, level);
        Things.Climb k = steps == null || Calls.wanted != null ? null : nearest(c, things(c, level).climbs(), Things.Climb::foot);
        return k == null ? steps : Joins.comes(c, level, k.foot(), k.top(), steps, () -> climb(c, level));
    }

    static @Nullable List<Step> climb(YardChild c, ServerLevel level) {
        Things.Climb k = !Costs.climbs(c) ? null : nearest(c, things(c, level).climbs(), Things.Climb::foot);
        if (k == null) return null;
        return List.of(Steps.goTo(k.foot()), up(k), Steps.doing(Acts.WAVE, WAVES, null),
                k.landing() != null ? Steps.hopTo(k.landing()) : Moves.flies(Moves.along(0.12, k.way().reversed()), Acts.HOP, 9), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
    }

    static @Nullable List<Step> bell(YardChild c, ServerLevel level) {
        Things.Bell b = nearest(c, things(c, level).bells(), x -> Vec3.atCenterOf(x.at()));
        Vec3 by = b == null ? null : nearest(c, b.beside());
        if (by == null) return null;
        return List.of(Steps.goTo(by), Steps.doing(Acts.REACH, 8, Vec3.atCenterOf(b.at())), now(() -> {
            if (level.getBlockState(b.at()).getBlock() instanceof BellBlock bell) {
                Asks.RINGS = b.at();
                bell.attemptToRing(level, b.at(), null);
                Asks.RINGS = BlockPos.ZERO.below(9999);
            }
            gathers(level, c, 16);
        }), Steps.doing(Acts.CHEER, 40, null));
    }

    /** Everybody who isn't busy comes to see what it is. The shy ones hide first. */
    static void gathers(ServerLevel level, YardChild c, double within) {
        for (YardChild o : friends(c, level, within)) {
            List<Step> comes = new ArrayList<>();
            // Not all in the one tick, so that no more than may be about at once set off.
            comes.add(Steps.doing(Acts.LOOK, 4, c.position()));
            // It's louder than a shy one likes.
            if (o.temperament() == Temperament.SHY && c.cost(Part.Cost.SHY) > 0) comes.add(Steps.doing(Acts.PEEK, (int) (20 * c.cost(Part.Cost.SHY)), c.position()));
            comes.addAll(Joins.first(o, level, c.position()));
            comes.add(Moves.beside(x -> c.position(), 1.2, 3.2));
            comes.add(Steps.doing(Acts.CHEER, 16, c.position()));
            comes.add(Steps.doing(Acts.CLAP, 20, c.position()));
            o.starts(comes, null);
        }
    }

    static @Nullable List<Step> flowers(YardChild c, ServerLevel level) {
        Things.Flowers f = nearest(c, things(c, level).flowers(), x -> Vec3.atCenterOf(x.one()));
        Vec3 by = f == null ? null : nearest(c, f.beside());
        if (by == null) return null;
        YardChild friend = friends(c, level, FRIENDS).stream().findFirst().orElse(null);
        Toy[] flower = {null};
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(by), Steps.doing(Acts.REACH, PICKS, Vec3.atBottomCenterOf(f.one())), now(() -> flower[0] = Toy.flower(level, c, f.kind(), 1.15))));
        if (friend != null) {
            steps.add(now(() -> {
                if (friend.free()) friend.starts(List.of(Steps.until(Acts.IDLE, () -> flower[0] == null || flower[0].isRemoved() || friend.distanceTo(c) < 2.2, 200), Steps.doing(Acts.IDLE, 40, by)), null);
            }));
            steps.add(Moves.beside(x -> friend.position(), 0.9, 2));
            steps.add(Steps.doing(Acts.HOLD, 24, friend.position()));
            steps.add(now(() -> {
                if (flower[0] != null) flower[0].over(friend, 1.15);
                friend.startsSoon(List.of(Steps.doing(Acts.GLAD, YardChild.GLADDENS, c.position()), Steps.doing(Acts.IDLE, 40, null)));
            }));
        }
        steps.add(Steps.doing(Acts.GLAD, 60, null));
        steps.add(now(() -> {
            if (flower[0] != null) flower[0].discard();
        }));
        return steps;
    }

    // ---- Slides ----

    static Object key(ServerLevel level, Playthings.Slide s) {
        return List.of(level.dimension(), s.head(), s.down());
    }

    static boolean wet(ServerLevel level, Playthings.Slide s) {
        return WETTED.getOrDefault(key(level, s), 0) > 0;
    }

    /** Whoever comes down after a rain hat goes further, once. */
    static double lifted(ServerLevel level, Playthings.Slide s) {
        Double more = LIFTED.remove(key(level, s));
        return more == null ? 0 : more;
    }

    static void lifts(ServerLevel level, Playthings.Slide s, double more) {
        LIFTED.put(key(level, s), more);
    }

    /** How far past the foot she's built to fly. */
    static double built(YardChild c) {
        int lean = Costs.build(c);
        return lean <= 0 ? 0 : lean == 3 ? 2 : lean * 0.5;
    }

    /** Whether it's wet for whoever's at the top of it now. One less will find it so. */
    static boolean slips(ServerLevel level, Playthings.Slide s, Vec3 from) {
        Object key = key(level, s);
        if (!WETTED.containsKey(key)) return false;
        WETTED.computeIfPresent(key, (k, n) -> n > 1 ? n - 1 : null);
        splash(level, from.add(0, -1, 0), 1);
        return true;
    }

    /** The same way, twice as fast. */
    static Vec3[] fast(ServerLevel level, Vec3[] down) {
        List<Vec3> fast = new ArrayList<>();
        for (int i = 0; i < down.length; i += 2) fast.add(down[i]);
        if (down.length % 2 == 0) fast.add(down[down.length - 1]);
        return Moves.lifted(level, fast.toArray(Vec3[]::new));
    }

    static @Nullable List<Step> slides(YardChild c, ServerLevel level, double past) {
        Playthings.Slide s = nearest(c, things(c, level).first().slides(), Playthings.Slide::base);
        return s == null ? null : slides(c, level, s, past, null);
    }

    /** Up it, down it and off the end of it, as far past the foot as is asked for or there's room. */
    static List<Step> slides(YardChild c, ServerLevel level, Playthings.Slide s, double goes, @Nullable Runnable atTheTop) {
        Vec3 way = new Vec3(s.down().getStepX(), 0, s.down().getStepZ());
        List<Step> steps = new ArrayList<>();
        steps.add(Steps.goTo(s.base()));
        s.steps().forEach(v -> steps.add(Steps.hopTo(v)));
        if (atTheTop != null) {
            steps.add(Steps.doing(Acts.ROLL, 14, s.foot()));
            steps.add(now(atTheTop));
        }
        steps.add(Steps.doing(Acts.SIT, YardChild.SITS, s.foot()));
        Vec3[] lands = {null};
        steps.add(Moves.flies(x -> {
            Hops.Arc arc = s.path(level, false);
            if (arc == null) return null;
            Vec3[] all = arc.at();
            int last = all.length - 1;
            double past = goes + Costs.flies(c, level, s) - c.cost(Part.Cost.FLIES);
            if (past > 0) for (int i = 0; i < all.length; i++) if (all[i].y > s.foot().y + 0.45) last = i;
            if (past > 0) lands[0] = Moves.lands(level, x, all[last], way, s.foot(), 0.25, past);
            if (lands[0] == null) last = all.length - 1;
            Vec3[] down = Moves.part(all, 0, last);
            return slips(level, s, x.position()) ? fast(level, down) : down;
        }, Acts.SLIDE));
        steps.add(Moves.flies(x -> lands[0] == null ? new Vec3[0] : Moves.glide(x.position(), lands[0]), c.wears(Part.LEAF_HAT) ? Acts.FEEL : Acts.GLAD));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    /** The length of the yard. */
    private static @Nullable List<Step> soars(YardChild c, ServerLevel level) {
        List<Step> steps = slides(c, level, 2 * Hops.REACH);
        if (steps != null) steps.addFirst(now(() -> Marks.soars(c)));
        return steps;
    }

    private static @Nullable List<Step> wetSlide(YardChild c, ServerLevel level) {
        Playthings.Slide s = nearest(c, things(c, level).first().slides().stream().filter(x -> wet(level, x)).toList(), Playthings.Slide::base);
        return s == null ? null : slides(c, level, s, built(c), null);
    }

    // ---- Marks ----

    /**
     * She has come down further than she used to, for what she's been given. From the fourth gift on she goes and scratches the mark she last
     * landed on, and then does the thing, and lands past it.
     */
    static List<Step> marked(YardChild c, ServerLevel level, Part part, List<Step> steps, Supplier<@Nullable Vec3> landed) {
        String key = Tricks.id(c) + " " + part;
        List<Step> all = new ArrayList<>();
        Mark old = MARKS.get(key);
        int gifts = c.gifts(part);
        if (old != null && !old.line.isRemoved() && gifts > old.gifts && gifts > Part.LARGEST && Hops.stands(level, old.at)) {
            all.add(Moves.beside(x -> old.at, 0.8, 2));
            all.add(Steps.doing(Acts.DRAW, 30, old.at));
        }
        all.addAll(steps);
        all.add(now(() -> {
            Vec3 at = landed.get();
            Mark was = MARKS.get(key);
            if (at == null || was != null && was.gifts >= gifts && !was.line.isRemoved()) return;
            if (was != null) was.line.fades();
            MARKS.put(key, new Mark(at, gifts, Scratch.put(level, c, Scratch.Of.MARK, at, c.getYRot(), null, null)));
        }));
        return all;
    }

    static @Nullable Vec3 mark(YardChild c, Part part) {
        Mark m = MARKS.get(Tricks.id(c) + " " + part);
        return m == null ? null : m.at;
    }

    // ---- The parts ----

    /** Whoever's on a perch laughs till she falls off, and so does she who did it. The heaviest only giggle. */
    private static @Nullable List<Step> tickle(YardChild c, ServerLevel level) {
        List<Playthings.Perch> all = things(c, level).first().perches();
        YardChild sits = null;
        Playthings.Perch perch = null;
        for (Playthings.Perch p : all) for (YardChild o : about(level, p.top(), 0.1, c)) if (!o.airborne() && sits == null) {
            sits = o;
            perch = p;
        }
        if (sits == null) {
            // Nobody's on one. A friend who'll go up will do.
            perch = nearest(c, all, Playthings.Perch::top);
            if (perch == null) return null;
            Vec3 top = perch.top();
            Vec3 side = nearest(c, perch.beside());
            for (YardChild o : friends(c, level, FRIENDS)) {
                Vec3 there = perch.beside().stream().filter(v -> !v.equals(side)).min(Comparator.comparingDouble(v -> v.distanceToSqr(o.position()))).orElse(side);
                if (Hops.route(level, o.position(), there, Moves.home(o), List.of()) == null) continue;
                o.starts(List.of(Steps.goTo(there), Steps.hopTo(top), Steps.doing(Acts.LOOK, YardChild.LOOKS, null), Steps.doing(Acts.SIT, 160, null)), null);
                sits = o;
                break;
            }
            if (sits == null) return List.of(Steps.goTo(side), Steps.doing(Acts.TICKLE, 20, top), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        }
        YardChild on = sits;
        Playthings.Perch p = perch;
        double reach = 1.6 + c.reach(Part.FEATHER);
        List<Step> steps = new ArrayList<>();
        steps.add(Moves.beside(x -> p.top(), 0.9, reach));
        steps.add(Steps.until(Acts.LOOK, () -> on.isRemoved() || on.position().distanceTo(p.top()) < 0.1 && !on.airborne(), 200));
        steps.add(Steps.doing(Acts.TICKLE, 20, p.top()));
        steps.add(now(() -> {
            if (on.isRemoved() || on.airborne() || on.position().distanceTo(p.top()) > 0.1) return;
            on.starts(List.of(Steps.doing(Acts.LAUGH, 24, c.position())), null);
            if (on.leaning() == -3) return;
            Hops.Arc off = p.off(level, c.position());
            if (off == null) return;
            on.then(new Moves.Flight(x -> off.at(), Acts.TUMBLE, 0, c.position()));
            on.then(Moves.stays(Acts.LAUGH, 24, null));
        }));
        // She laughs as well, for longer the better she is at it.
        steps.add(Steps.doing(Acts.LAUGH, (int) (20 * c.cost(Part.Cost.LAUGHS)), p.top()));
        steps.add(now(() -> c.met(on)));
        return steps;
    }

    /** Holding on to the brim, off the end of a slide or off the top of a climb. */
    private static @Nullable List<Step> glide(YardChild c, ServerLevel level) {
        double far = HAT + built(c) + c.reach(Part.LEAF_HAT);
        Vec3[] at = {null};
        List<Step> steps = slides(c, level, far);
        Things.Climb k = nearest(c, things(c, level).climbs(), Things.Climb::foot);
        if (k != null && Costs.climbs(c) && (steps == null || c.getRandom().nextInt(3) == 0)) {
            Vec3 off = null, foot = new Vec3(k.top().x, k.foot().y, k.top().z);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                Vec3 v = Moves.lands(level, c, k.top(), new Vec3(d.getStepX(), 0, d.getStepZ()), foot, 1, 2 + far);
                if (v != null && (off == null || v.distanceTo(foot) > off.distanceTo(foot))) off = v;
            }
            if (off != null) {
                Vec3 to = off;
                steps = new ArrayList<>(List.of(Steps.goTo(k.foot()), up(k), Steps.doing(Acts.WAVE, WAVES, to), Moves.flies(x -> Moves.glide(x.position(), to), Acts.FEEL), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)));
            }
        }
        if (steps == null) return null;
        steps = new ArrayList<>(steps);
        steps.add(steps.size() - 1, now(() -> at[0] = c.position()));
        return marked(c, level, Part.LEAF_HAT, steps, () -> at[0]);
    }

    /** Fills it at the pond and tips it down the slide, which is quick after it for four goes, hers the first. */
    private static @Nullable List<Step> tips(YardChild c, ServerLevel level) {
        Things t = things(c, level);
        Things.Pond p = nearest(c, t.ponds(), Things.Pond::shallows);
        Playthings.Slide s = nearest(c, t.first().slides(), Playthings.Slide::base);
        Vec3 bank = p == null ? null : nearest(c, p.bank());
        if (bank == null || s == null) return null;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(bank), Steps.doing(Acts.REACH, 16, p.floor(bank)), now(() -> splash(level, p.floor(bank), 1))));
        steps.addAll(slides(c, level, s, 0, () -> {
            WETTED.put(key(level, s), WET + (int) Math.round(c.reach(Part.BUCKET) * 2));
            for (Vec3 v : s.steps()) level.sendParticles(ParticleTypes.SPLASH, v.x, v.y + 0.2, v.z, 14, 0.3, 0.1, 0.3, 0.1);
            c.playSound(SoundEvents.BUCKET_EMPTY, 0.5f, 1.2f);
        }));
        return steps;
    }

    /** Over the pond it goes, and she's round the other side to meet it. */
    private static @Nullable List<Step> sails(YardChild c, ServerLevel level) {
        Things.Pond p = nearest(c, things(c, level).ponds(), Things.Pond::shallows);
        Vec3 bank = p == null ? null : nearest(c, p.bank());
        if (bank == null) return null;
        double top = p.water().getFirst().getY() + 0.85;
        Vec3 from = p.floor(bank).multiply(1, 0, 1).add(0, top, 0);
        // As long a way over as there is, up to what she can send it.
        List<Vec3> best = List.of(from);
        for (BlockPos w : p.water()) {
            Vec3 to = Vec3.atBottomCenterOf(w).multiply(1, 0, 1).add(0, top, 0);
            if (to.distanceTo(from) > SAILS + c.reach(Part.BOAT)) continue;
            List<Vec3> way = straight(p, from, to);
            if (way.getLast().distanceTo(from) > best.getLast().distanceTo(from)) best = way;
        }
        if (best.size() < 2) return null;
        Vec3[] sails = Moves.along(0.06, best);
        Vec3 there = best.getLast();
        Toy[] boat = {null};
        int size = c.size(Part.Place.HANDS);
        List<Step> steps = List.of(Steps.goTo(bank), Steps.doing(Acts.REACH, PICKS, from), now(() -> {
            c.shows(Part.Place.HANDS, null, 0);
            boat[0] = Toy.put(level, c, Toy.What.BOAT, from);
            boat[0].goes(sails);
            c.playSound(SoundEvents.BOAT_PADDLE_WATER, 0.3f, 1.4f);
        }), Steps.doing(Acts.WAVE, WAVES, there), Moves.beside(x -> there, 0.6, 2.2), Steps.until(Acts.IDLE, () -> boat[0].isRemoved() || boat[0].there(), 200), Steps.doing(Acts.REACH, PICKS, there), now(() -> {
            boat[0].discard();
            c.shows(Part.Place.HANDS, Part.BOAT, size);
        }), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return whole(c, Part.Place.HANDS, Part.BOAT, size, () -> {
            if (boat[0] != null) boat[0].discard();
        }, steps);
    }

    /** Whatever happens to these, she has her own thing back after: anything that isn't there any more is looked for each second. */
    static List<Step> whole(YardChild c, Part.Place place, Part part, int size, Runnable tidies, List<Step> steps) {
        LENT.add(new Lent(c, place, part, size, tidies));
        return steps;
    }

    private record Lent(YardChild who, Part.Place place, Part part, int size, Runnable tidies) {}

    private static final List<Lent> LENT = new ArrayList<>();

    /** Once a tick: anybody who was called away in the middle of a game has what was out of her hands back. */
    static void tick() {
        LENT.removeIf(l -> {
            if (l.who.isRemoved()) {
                l.tidies.run();
                return true;
            }
            if (l.who.playing() == YardChild.Play.GAME || l.who.airborne() || l.who.tickCount % 20 != 0) return false;
            l.tidies.run();
            if (l.who.worn(l.place) == null) l.who.shows(l.place, l.part, l.size);
            return true;
        });
    }

    private static List<Step> rings(YardChild c, ServerLevel level) {
        return List.of(Steps.doing(Acts.CHEER, 16, null), now(() -> {
            level.playSound(null, c.getX(), c.getY(), c.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), net.minecraft.sounds.SoundSource.NEUTRAL, 0.6f, 1.2f);
            gathers(level, c, 6 + c.reach(Part.BELL));
        }), Steps.doing(Acts.CHEER, 40, null), Steps.doing(Acts.CLAP, 20, null));
    }

    /** Out from behind it she jumps, and after somebody. */
    private static @Nullable List<Step> chases(YardChild c, ServerLevel level) {
        Things.Hide h = nearest(c, things(c, level).hides(), Things.Hide::one);
        if (h == null) return null;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(nearest(c, List.of(h.one(), h.other()))), Steps.doing(Acts.PEEK, 40, Vec3.atBottomCenterOf(h.foot()))));
        steps.add((x, l) -> {
            YardChild runs = friends(c, level, FRIENDS).stream().findFirst().orElse(null);
            c.does(Acts.CHEER);
            c.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.4f, 0.7f);
            if (runs != null) {
                runs.starts(List.of(Steps.doing(Acts.WOBBLE, 12, c.position()), new Runs(c, 4)), null);
                c.next(List.of(Steps.doing(Acts.CHEER, 12, runs.position()), new Chases(runs, 4 + (int) (2 * c.reach(Part.MASK)))));
            }
            return Step.How.DONE;
        });
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    /** A hop at a time after somebody, wherever she's got to by then. */
    private record Chases(YardChild who, int hops) implements Step {
        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (who.isRemoved() || hops == 0) return How.DONE;
            if (c.distanceTo(who) < 1.7) {
                // Got her.
                who.startsSoon(List.of(Steps.doing(Acts.LAUGH, 24, c.position())));
                c.next(List.of(Steps.doing(Acts.LAUGH, 24, who.position())));
                return How.DONE;
            }
            Vec3 to = Moves.near(level, c, who.position(), 0.9, 2.2);
            List<Vec3> way = to == null ? null : Hops.route(level, c.position(), to, Moves.home(c), List.of());
            if (way != null && !way.isEmpty()) c.next(List.of(Steps.hopTo(way.getFirst()), new Chases(who, hops - 1)));
            return How.DONE;
        }
    }

    /** And away from somebody. */
    record Runs(YardChild from, int hops) implements Step {
        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (from.isRemoved() || hops == 0) return How.DONE;
            Vec3 away = c.position().subtract(from.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
            for (int turn : new int[] {0, 40, -40, 80, -80}) {
                Vec3 at = Hops.nearest(level, c.position().add(Aim.turned(away, turn).scale(1.6)), 1, v -> Moves.inYard(c, v) && !Moves.taken(level, v, c));
                if (at == null || at.distanceTo(from.position()) < c.distanceTo(from) || Hops.hop(level, c.position(), at) == null) continue;
                c.next(List.of(Steps.hopTo(at), new Runs(from, hops - 1)));
                break;
            }
            return How.DONE;
        }
    }

    /** She sits among the flowers, and flowers. Friends come to look. */
    private static @Nullable List<Step> blooms(YardChild c, ServerLevel level) {
        Things.Flowers f = nearest(c, things(c, level).flowers(), x -> Vec3.atCenterOf(x.one()));
        Vec3 by = f == null ? null : nearest(c, f.beside());
        if (by == null) return null;
        Toy[] flower = {null};
        return List.of(Steps.goTo(by), Steps.doing(Acts.SIT, 40, null), now(() -> {
            flower[0] = Toy.flower(level, c, f.kind(), 1.25);
            for (YardChild o : friends(c, level, 4 + c.reach(Part.POT)))
                o.starts(List.of(Moves.beside(x -> c.position(), 1.1, 2.6), Steps.doing(Acts.LOOK, YardChild.LOOKS, c.position()), Steps.doing(Acts.CLAP, 20, c.position())), null);
        }), Steps.doing(Acts.SIT, 140, null), now(() -> {
            if (flower[0] != null) flower[0].discard();
        }));
    }

    /** By night, off into the dark round a dark torch. One friend comes as far as the edge of it and waits. By day she only hides. */
    private static @Nullable List<Step> dark(YardChild c, ServerLevel level) {
        return dark(c, level, level.isDarkOutside());
    }

    static @Nullable List<Step> dark(YardChild c, ServerLevel level, boolean night) {
        Things t = things(c, level);
        if (!night) return hide(c, level);
        // From behind something, and on out of the light.
        for (Things.Hide h : t.hides().stream().sorted(Comparator.comparingDouble(h -> h.one().distanceToSqr(c.position()))).toList()) {
            double far = 4 + c.reach(Part.SCARF);
            Vec3 at = null;
            for (int i = 0; i < 16; i++) {
                Vec3 v = Hops.nearest(level, h.one().add(Vec3.directionFromRotation(0, i * 45).scale(i < 8 ? far - 0.5 : far / 2)), 1, x -> Moves.inYard(c, x) && x.distanceTo(h.one()) <= far && HideSeek.unlit(level, x) && !Moves.taken(level, x, c));
                if (v != null && Moves.reaches(level, c, v) && (at == null || v.distanceTo(h.one()) > at.distanceTo(h.one()) + 0.1)) at = v;
            }
            if (at == null || !Moves.reaches(level, c, h.one())) continue;
            Vec3 out = at;
            for (YardChild o : friends(c, level, FRIENDS)) {
                // As far as the light goes, and no further.
                o.starts(List.of(Moves.beside(x -> h.one(), 0, 2.5), Steps.doing(Acts.PEEK, 160, out), Steps.doing(Acts.WAVE, WAVES, out)), null);
                break;
            }
            return List.of(Steps.goTo(h.one()), Steps.doing(Acts.PEEK, 30, out), Steps.goTo(out), Steps.doing(Acts.CHEER, 32, null), Moves.beside(x -> out, 0.6, 2), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null), Steps.doing(Acts.SIT, 60, null), Steps.goTo(h.one()));
        }
        Vec3 torch = nearest(c, t.torches());
        if (torch == null) return null;
        Vec3 in = Hops.nearest(level, torch.add(c.getRandom().nextInt(3) - 1, 0, c.getRandom().nextInt(3) - 1), 3, v -> Moves.inYard(c, v) && v.distanceTo(torch) < 4 + c.reach(Part.SCARF));
        if (in == null) return null;
        for (YardChild o : friends(c, level, FRIENDS)) {
            o.starts(List.of(Moves.beside(x -> torch, 6, 8), Steps.doing(Acts.PEEK, 120, torch), Steps.doing(Acts.WAVE, WAVES, torch)), null);
            break;
        }
        return List.of(Steps.goTo(in), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null), Moves.beside(x -> torch, 1, 4), Steps.doing(Acts.CHEER, 32, null), Moves.beside(x -> torch, 1, 4), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null), Steps.doing(Acts.SIT, 60, null));
    }

    /** It gets down and races. She lies and watches: it takes a while. */
    private static @Nullable List<Step> races(YardChild c, ServerLevel level) {
        Things.Sand s = nearest(c, things(c, level).sands(), Things.Sand::edge);
        if (s == null) return null;
        Vec3 way = s.middle().subtract(s.edge()).multiply(1, 0, 1).normalize();
        Vec3 from = s.edge().add(way.scale(0.7)), to = null;
        for (double d = RACES + c.reach(Part.SNAIL); d >= 0.5 && to == null; d -= 0.25) {
            Vec3 v = from.add(way.scale(d));
            if (Hops.stands(level, v) && Hops.inTheWay(level, Hops.box(v).minmax(Hops.box(from)), null) == null) to = v;
        }
        if (to == null) return null;
        Vec3 ends = to;
        Toy[] snail = {null};
        int size = c.size(Part.Place.RIDER);
        List<Step> steps = List.of(Steps.goTo(s.edge()), Steps.doing(Acts.REACH, PICKS, from), now(() -> {
            c.shows(Part.Place.RIDER, null, 0);
            snail[0] = Toy.put(level, c, Toy.What.SNAIL, from);
            snail[0].goes(Moves.along(0.02, List.of(from, ends)));
        }), Steps.doing(Acts.SIT, (int) (ends.distanceTo(from) / 0.02) + 10, ends), Steps.doing(Acts.CLAP, 20, ends), now(() -> {
            c.shows(Part.Place.RIDER, Part.SNAIL, size);
            snail[0].discard();
        }), Steps.doing(Acts.PAT, 20, null));
        return whole(c, Part.Place.RIDER, Part.SNAIL, size, () -> {
            if (snail[0] != null) snail[0].discard();
        }, marked(c, level, Part.SNAIL, steps, () -> ends));
    }

    // ---- Only for how she's built ----

    /** Along the tops of the posts, a little hop from each to the next. */
    static @Nullable List<Step> fenceWalk(YardChild c, ServerLevel level) {
        Things.Fence f = nearest(c, things(c, level).fences(), Things.Fence::up);
        if (f == null) return null;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(f.up()), Steps.doing(Acts.AIM, 24, f.down())));
        steps.add(Moves.flies(x -> Moves.arc(x.position(), f.tops().getFirst(), 0.6, 10), Acts.HOP));
        steps.add(Moves.stays(Acts.WOBBLE, 14, f.down()));
        for (int i = 1; i < f.tops().size(); i++) {
            Vec3 to = f.tops().get(i);
            steps.add(Moves.flies(x -> Moves.arc(x.position(), to, 0.25, 8), Acts.HOP));
            steps.add(Moves.stays(Acts.IDLE, 3, f.down()));
        }
        steps.add(Moves.stays(Acts.GLAD, YardChild.GLADDENS, f.down()));
        steps.add(Moves.flies(x -> Moves.glide(x.position(), f.down()), Acts.GLAD));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    /** Up onto the first post, and off it again. */
    private static @Nullable List<Step> fenceFall(YardChild c, ServerLevel level) {
        Things.Fence f = nearest(c, things(c, level).fences(), Things.Fence::up);
        if (f == null) return null;
        return List.of(Steps.goTo(f.up()), Steps.doing(Acts.AIM, 24, f.down()), Moves.flies(x -> Moves.arc(x.position(), f.tops().getFirst(), 0.6, 10), Acts.HOP), Moves.stays(Acts.WOBBLE, 20, f.down()),
                Moves.flies(x -> Moves.arc(x.position(), f.up(), 0.9, 12), Acts.TUMBLE), Moves.stays(Acts.TUMBLE, YardChild.TUMBLES, null), Steps.doing(Acts.LAUGH, 24, null));
    }

    /** A run up, a great leap, and hardly a splash. */
    private static @Nullable List<Step> plop(YardChild c, ServerLevel level) {
        List<Step> steps = pond(c, level, false);
        if (steps == null) return null;
        steps.add(1, Steps.doing(Acts.CHEER, 16, null));
        steps.add(Steps.doing(Acts.SHAKE, 16, null));
        return steps;
    }

    /** She can't lift her. */
    private static @Nullable List<Step> dropsHer(YardChild c, ServerLevel level) {
        YardChild o = friends(c, level, FRIENDS).stream().findFirst().orElse(null);
        if (o == null) return null;
        return List.of(now(() -> o.startsSoon(List.of(Steps.doing(Acts.HOLD, 100, c.position())))), Moves.beside(x -> o.position(), 0.8, 1.6), Steps.doing(Acts.SIT, 16, null), Steps.doing(Acts.WOBBLE, 20, null),
                Moves.falls(null), now(() -> {
                    if (!o.isRemoved()) o.startsSoon(List.of(Steps.doing(Acts.LAUGH, 24, c.position())));
                }), Steps.doing(Acts.LAUGH, 24, null));
    }

    /** Up on her back and round the yard, and if they're both that way built, the other way about after. */
    static @Nullable List<Step> piggyback(YardChild c, ServerLevel level) {
        for (YardChild o : friends(c, level, FRIENDS)) {
            if (!o.freed()) continue;
            // Two at once, if minding's in her from both sides.
            if (c.further(Raising.Tally.COMPANY)) {
                YardChild two = friends(c, level, FRIENDS).stream().filter(x -> x != o && x.freed()).findFirst().orElse(null);
                if (two != null) return carries(c, o, two);
            }
            List<Step> steps = new ArrayList<>(carries(c, o, null));
            if (o.leaning() == 0) steps.add(now(() -> {
                // Once she's done herself.
                List<Step> back = new ArrayList<>(List.of(Steps.doing(Acts.IDLE, 6, c.position())));
                back.addAll(carries(o, c, null));
                o.startsSoon(back);
            }));
            return steps;
        }
        return null;
    }

    /** two: somebody to sit on top of her, or null. */
    static List<Step> carries(YardChild c, YardChild up, @Nullable YardChild two) {
        boolean[] on = {false}, down = {false};
        Step lets = now(() -> down[0] = true);
        List<Step> steps = new ArrayList<>();
        steps.add(now(() -> up.startsSoon(List.of(Steps.until(Acts.HOLD, () -> on[0] || c.playing() != YardChild.Play.GAME, 200), new Rides(c, down, lets, 1)))));
        if (two != null) steps.add(now(() -> two.startsSoon(List.of(Moves.beside(x -> up.position(), 1, 2.4), Steps.until(Acts.HOLD, () -> on[0] || c.playing() != YardChild.Play.GAME, 200), new Rides(c, down, lets, 2)))));
        steps.add(Moves.beside(x -> up.position(), 0.8, 1.8));
        steps.add(Steps.doing(Acts.SIT, 12, null));
        steps.add(now(() -> on[0] = true));
        steps.add(Steps.doing(Acts.HOLD, 16, null));
        for (int i = 0; i < 2; i++) steps.add((x, level) -> {
            Vec3 home = Moves.home(x);
            for (int n = 0; n < 6; n++) {
                Vec3 to = Hops.nearest(level, home.add(x.getRandom().nextInt(11) - 5, 0, x.getRandom().nextInt(11) - 5), 1, v -> v.distanceTo(x.position()) > 2.5);
                if (to != null && x.goes(level, to)) break;
            }
            return Step.How.DONE;
        });
        steps.add(Steps.doing(Acts.SIT, 12, null));
        steps.add(lets);
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return steps;
    }

    /** On somebody's back, till she's let down. */
    private static final class Rides implements Step {
        private static final double UP = 0.6, BACK = 0.34;
        private static final int CLIMBS = 8;
        private final YardChild on;
        private final boolean[] down;
        /** What lets her down at the end. */
        private final Step lets;
        private boolean begun;
        private int t;

        /** How far up she is: 1, or 2 on top of somebody else. */
        private final int high;

        Rides(YardChild on, boolean[] down, Step lets, int high) {
            this.high = high;
            this.on = on;
            this.down = down;
            this.lets = lets;
        }

        @Override
        public boolean moving() {
            return begun;
        }

        @Override
        public boolean waits() {
            return true;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            if (!begun) c.does(RIDE);
            begun = true;
            Vec3 at = on.position().add(Vec3.directionFromRotation(0, on.getYRot()).scale(-BACK)).add(0, UP * high + (high > 1 ? 0.35 : 0), 0);
            if (down[0] || on.isRemoved() || !on.means(lets) || Hops.inTheWay(level, Hops.box(at), null) != null) {
                Vec3 here = c.position();
                Vec3 to = Hops.nearest(level, new Vec3(here.x, on.getY(), here.z), 2, v -> v.distanceTo(on.position()) > 0.8 && !Moves.taken(level, v, c) && Hops.hop(level, here, v) != null);
                if (to == null) {
                    c.placeHome(level);
                    return How.GOING;
                }
                c.next(List.of(Moves.flies(x -> Moves.arc(x.position(), to, 0.4, 9), Acts.HOP), Steps.doing(Acts.GLAD, YardChild.GLADDENS, on.position())));
                return How.DONE;
            }
            // Up onto it, and then wherever it goes.
            Moves.put(c, ++t < CLIMBS ? c.position().lerp(at, 1.0 / (CLIMBS + 1 - t)) : at);
            c.faces(c.position().add(Vec3.directionFromRotation(0, on.getYRot()).scale(5)), 90);
            return How.GOING;
        }
    }

    // ---- Asking ----

    /** What she'd like for a part, or for anything at all, if it isn't here; null if it is, or if there's no picture of it yet. */
    static Scratch.@Nullable Of wants(YardChild c, ServerLevel level, @Nullable Part part) {
        Things t = things(c, level);
        Scratch.Of of = null;
        // A tree or a bank's a hiding place too, so those don't count as something built.
        if (part == null) {
            if (t.first().slides().isEmpty() && !c.freed() || t.first().slides().isEmpty() && t.first().perches().isEmpty() && t.gates().isEmpty() && t.ponds().isEmpty() && t.climbs().isEmpty() && t.bells().isEmpty() && t.flowers().isEmpty()) of = Scratch.Of.STEPS;
        } else switch (part) {
            case HOOP, TONGS -> of = t.gates().isEmpty() ? Scratch.Of.POSTS : null;
            case BOAT, SKIPPING_STONE, FROG -> of = t.ponds().isEmpty() ? Scratch.Of.WATER : null;
            case BUCKET -> of = t.ponds().isEmpty() && !Watering.cauldron(c, level) ? Scratch.Of.WATER : t.first().slides().isEmpty() ? Scratch.Of.STEPS : null;
            case LEAF_HAT -> of = t.first().slides().isEmpty() && t.climbs().isEmpty() ? Scratch.Of.STEPS : null;
            case STAR_WREATH, RAIN_HAT, PAPER_HAT, MOON_BALL -> of = t.first().slides().isEmpty() ? Scratch.Of.STEPS : null;
            // Nearly anything in the yard is a perch, her own plinth first, but these are for one of those.
            case HORNS, FEATHER, RAVEN, GILT_CIRCLET, SHELL_HAT -> of = t.first().perches().isEmpty() ? Scratch.Of.PERCH : null;
            case SNAIL, BROKEN_TOY, HAND_MIRROR, SKIPPING_VINE, CLOD -> of = t.sands().isEmpty() ? Scratch.Of.SAND : null;
            case MASK, SCARF, ASH_CAP, GLIMMER_BEETLE, SMALL_SERPENT, MINERS_CANDLE -> of = t.hides().isEmpty() ? Scratch.Of.COLUMN : null;
            case POT, GREY_APPLE, BEE -> of = t.flowers().isEmpty() ? Scratch.Of.FLOWERS : null;
            case PAPER_BIRD -> of = t.climbs().isEmpty() ? Scratch.Of.LADDER : null;
            // Nobody to ring it for.
            case BELL -> of = about(level, Moves.home(c), 2 * FRIENDS, c).isEmpty() ? Scratch.Of.CHILDREN : null;
            default -> {}
        }
        return of != null && of.drawn ? of : null;
    }

    static @Nullable Scratch asked(YardChild c) {
        Scratch s = ASKED.get(c.getUUID());
        return s == null || s.isRemoved() || s.fading() ? null : s;
    }

    static @Nullable List<Step> asks(YardChild c, ServerLevel level, @Nullable Part part) {
        Scratch.Of of = wants(c, level, part);
        Scratch before = asked(c);
        if (of == null || before != null && before.of() == of) return null;
        Vec3 at = ground(c, level);
        if (at == null) return null;
        return List.of(Moves.beside(x -> at, 0.8, 1.6), (x, l) -> {
            if (before != null) before.fades();
            // Its foot is toward her, so that anybody standing where she does can read it.
            Vec3 way = at.subtract(c.position());
            float yaw = Math.round((float) Math.toDegrees(Math.atan2(-way.x, way.z)) / 90) * 90;
            ASKED.put(c.getUUID(), Scratch.put(level, c, of, at, yaw, () -> wants(c, level, part) != of && (part == null || c.wears(part)), () -> goesTo(c, level, part)));
            return Step.How.DONE;
        }, Steps.doing(Acts.DRAW, Scratch.DRAWS, at), Steps.doing(Acts.TEACH, 30, at));
    }

    /** It's been built: straight there. */
    private static void goesTo(YardChild c, ServerLevel level, @Nullable Part part) {
        if (!c.awake()) return;
        c.startsSoon(List.of(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null), now(() -> {
            if (part != null) c.tries(level, part);
            else if (!c.play(level, YardChild.Play.SLIDE)) c.play(level, YardChild.Play.PERCH);
        })));
    }

    /** Bare ground to scratch on, or grass if there's none, or whatever there is. */
    static @Nullable Vec3 ground(YardChild c, ServerLevel level) {
        List<Vec3> all = new ArrayList<>();
        BlockPos here = c.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(here.offset(-7, -2, -7), here.offset(7, 1, 7))) {
            BlockState s = level.getBlockState(p);
            if (!level.getBlockState(p.above()).isAir() || !s.isFaceSturdy(level, p, Direction.UP)) continue;
            Vec3 v = Vec3.atBottomCenterOf(p).add(0, 1, 0);
            if (Moves.inYard(c, v) && v.distanceTo(c.position()) > 0.8 && level.getEntitiesOfClass(Scratch.class, new net.minecraft.world.phys.AABB(p.above())).isEmpty()) all.add(v);
        }
        Function<Vec3, Integer> kind = v -> {
            BlockState s = level.getBlockState(BlockPos.containing(v).below());
            return Things.bare(s) ? 0 : s.is(Blocks.GRASS_BLOCK) ? 1 : 2;
        };
        for (Vec3 v : all.stream().sorted(Comparator.<Vec3>comparingInt(kind::apply).thenComparingDouble(v -> v.distanceToSqr(c.position()))).limit(6).toList()) if (Moves.near(level, c, v, 0.8, 1.6) != null) return v;
        return null;
    }

    /** With nothing better to do she scratches at the sand anyway: a hoop, or whatever else she's thinking of. */
    private static @Nullable List<Step> scratches(YardChild c, ServerLevel level) {
        Things.Sand s = nearest(c, things(c, level).sands(), Things.Sand::middle);
        if (s == null || asked(c) != null) return null;
        Scratch.Of of = c.getRandom().nextBoolean() ? Scratch.Of.HOOP : Scratch.Of.BELL;
        long[] until = {0};
        return List.of(Moves.beside(x -> s.middle(), 0.8, 1.6), now(() -> {
            until[0] = level.getGameTime() + 400;
            Vec3 way = s.middle().subtract(c.position());
            Scratch.put(level, c, of, s.middle(), Math.round((float) Math.toDegrees(Math.atan2(-way.x, way.z)) / 90) * 90, () -> level.getGameTime() > until[0], null);
        }), Steps.doing(Acts.DRAW, Scratch.DRAWS, s.middle()), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
    }
}
